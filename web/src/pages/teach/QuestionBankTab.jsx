// Ngân hàng câu hỏi quiz đầu/cuối buổi — xem, lọc, thêm/sửa, import/export Excel, lưu trữ/xoá.
// Mỗi lượt quiz tablet bốc ngẫu nhiên labs.quiz_*_count câu "active" của lab.
// Spec: docs/superpowers/specs/2026-12-13-question-bank-design.md
import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  Card, Table, Button, Space, Input, Select, Tag, Modal, Form, Radio, Typography, Upload, Alert,
  Popconfirm, Tooltip, message,
} from 'antd'
import {
  PlusOutlined, UploadOutlined, DownloadOutlined, FileExcelOutlined, EditOutlined,
  InboxOutlined, DeleteOutlined, RollbackOutlined, SwapOutlined, CheckCircleFilled, RightOutlined, SearchOutlined,
} from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import {
  listLabs, listBankQuestions, saveBankQuestion, setBankStatus, deleteBankQuestions, moveBankQuestions,
  importBankQuestions,
} from '../../services/labV3Api'
import { useFillHeight } from '../../hooks/useFillHeight'
import PageToolbar from '../../components/shell/PageToolbar'

const { Text } = Typography
const KEYS = ['A', 'B', 'C', 'D']
const norm = (s) => String(s ?? '').trim().replace(/\s+/g, ' ').toLowerCase()

// ── Excel ────────────────────────────────────────────────────────────────────
const XL_COLS = ['Mã', 'Lab', 'Loại', 'Câu hỏi', 'A', 'B', 'C', 'D', 'Đáp án', 'Giải thích', 'CĐR', 'Trạng thái']
const PHASE_XL = { pre_lab: 'Đầu buổi', post_lab: 'Cuối buổi' }
const STATUS_XL = { active: 'Đang dùng', archived: 'Lưu trữ' }

function parsePhase(v) {
  const s = norm(v)
  if (['đầu buổi', 'dau buoi', 'pre', 'pre_lab', 'đầu'].includes(s)) return 'pre_lab'
  if (['cuối buổi', 'cuoi buoi', 'post', 'post_lab', 'cuối'].includes(s)) return 'post_lab'
  return null
}
function parseStatus(v) {
  const s = norm(v)
  if (!s || ['đang dùng', 'active'].includes(s)) return 'active'
  if (['lưu trữ', 'archived'].includes(s)) return 'archived'
  return null
}

async function exportXlsx(rows, labsById, fileName) {
  const XLSX = await import('xlsx')
  const aoa = [XL_COLS, ...rows.map((q) => [
    q.code, labsById[q.lab_id]?.code || '', PHASE_XL[q.phase], q.question_text,
    ...KEYS.map((k) => q.options?.[k] ?? ''), q.correct_answer, q.hint || '', q.lo || '', STATUS_XL[q.status],
  ])]
  const ws = XLSX.utils.aoa_to_sheet(aoa)
  ws['!cols'] = [8, 8, 10, 60, 30, 30, 30, 30, 7, 40, 12, 10].map((w) => ({ wch: w }))
  const guide = XLSX.utils.aoa_to_sheet([
    ['Hướng dẫn import ngân hàng câu hỏi'],
    ['Mã', 'Để trống = câu mới. Có mã (vd Q-0012) = cập nhật câu đó.'],
    ['Lab', 'Mã lab, vd LAB-02'],
    ['Loại', 'Đầu buổi hoặc Cuối buổi'],
    ['Câu hỏi, A, B, C, D', 'Bắt buộc, đủ 4 phương án'],
    ['Đáp án', 'Một chữ A, B, C hoặc D'],
    ['Giải thích, CĐR', 'Tuỳ chọn (CĐR vd: CĐR01, CĐR02)'],
    ['Trạng thái', 'Đang dùng (mặc định) hoặc Lưu trữ'],
    ['Mỗi lượt quiz tablet bốc ngẫu nhiên N câu "Đang dùng" của lab (N chỉnh trong phần Sửa lab).'],
  ])
  guide['!cols'] = [{ wch: 22 }, { wch: 80 }]
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, 'Câu hỏi')
  XLSX.utils.book_append_sheet(wb, guide, 'Hướng dẫn')
  XLSX.writeFile(wb, fileName)
}

/** Đọc file Excel → danh sách dòng có kết quả kiểm tra. */
async function parseImport(file, labs, bank, t) {
  const XLSX = await import('xlsx')
  const wb = XLSX.read(await file.arrayBuffer())
  const ws = wb.Sheets[wb.SheetNames[0]]
  const raw = XLSX.utils.sheet_to_json(ws, { header: 1, defval: '' })
  const header = (raw[0] || []).map((h) => norm(h))
  const col = (name) => header.indexOf(norm(name))
  const idx = Object.fromEntries(XL_COLS.map((c) => [c, col(c)]))
  const missing = ['Lab', 'Loại', 'Câu hỏi', 'A', 'B', 'C', 'D', 'Đáp án'].filter((c) => idx[c] < 0)
  if (missing.length) return { error: t('qbank.imp.errMissingCols', { cols: missing.join(', ') }) }

  const labByCode = Object.fromEntries(labs.map((l) => [l.code.toUpperCase(), l]))
  const byCode = Object.fromEntries(bank.map((q) => [q.code, q]))
  const seen = new Map(bank.map((q) => [`${q.lab_id}|${q.phase}|${norm(q.question_text)}`, q.code]))
  const out = []
  raw.slice(1).forEach((r, i) => {
    const get = (c) => (idx[c] >= 0 ? String(r[idx[c]] ?? '').trim() : '')
    if (!r.some((v) => String(v).trim())) return
    const errs = []
    const code = get('Mã').toUpperCase()
    const existing = code ? byCode[code] : null
    if (code && !existing) errs.push(t('qbank.imp.errNoCode', { code }))
    const lab = labByCode[get('Lab').toUpperCase()]
    if (!lab) errs.push(t('qbank.imp.errLab'))
    const phase = parsePhase(get('Loại'))
    if (!phase) errs.push(t('qbank.imp.errPhase'))
    const text = get('Câu hỏi')
    if (!text) errs.push(t('qbank.imp.errQuestion'))
    const options = Object.fromEntries(KEYS.map((k) => [k, get(k)]))
    if (KEYS.some((k) => !options[k])) errs.push(t('qbank.imp.errOptions'))
    const ans = get('Đáp án').toUpperCase()
    if (!KEYS.includes(ans)) errs.push(t('qbank.imp.errAnswer'))
    const status = parseStatus(get('Trạng thái'))
    if (!status) errs.push(t('qbank.imp.errStatus'))
    let state = errs.length ? 'error' : existing ? 'update' : 'new'
    let note = errs.join('; ')
    if (state !== 'error') {
      const key = `${lab.id}|${phase}|${norm(text)}`
      const dup = seen.get(key)
      if (dup && dup !== existing?.code) { state = 'dup'; note = t('qbank.imp.dupOf', { ref: dup }) }
      else seen.set(key, existing?.code || t('qbank.imp.rowRef', { n: i + 2 }))
    }
    if (state === 'update') {
      const same = existing.lab_id === lab.id && existing.phase === phase && existing.question_text === text
        && KEYS.every((k) => (existing.options?.[k] ?? '') === options[k]) && existing.correct_answer === ans
        && (existing.hint || '') === get('Giải thích') && (existing.lo || '') === get('CĐR') && existing.status === status
      if (same) state = 'same'
    }
    out.push({
      key: i, row: i + 2, state, note, existing, code,
      lab_id: lab?.id, labCode: lab?.code, phase, question_text: text, options, correct_answer: ans,
      hint: get('Giải thích'), lo: get('CĐR'), status,
    })
  })
  return { rows: out }
}

// ── Component ────────────────────────────────────────────────────────────────
export default function QuestionBankTab() {
  const { t } = useTranslation()
  const [fillRef, fillY] = useFillHeight()
  const [labs, setLabs] = useState([])
  const [rows, setRows] = useState([])
  const [loading, setLoading] = useState(false)
  const [q, setQ] = useState('')
  const [fLab, setFLab] = useState()
  const [fPhase, setFPhase] = useState()
  const [fStatus, setFStatus] = useState('active')
  const [fLo, setFLo] = useState()
  const [selected, setSelected] = useState([])
  const [editing, setEditing] = useState(null)     // null | {} (mới) | row
  const [moveOpen, setMoveOpen] = useState(false)
  const [importOpen, setImportOpen] = useState(false)

  const load = useCallback(async () => {
    setLoading(true)
    const [l, b] = await Promise.all([listLabs(), listBankQuestions()])
    setLoading(false)
    if (l.error || b.error) { message.error((l.error || b.error).message); return }
    setLabs(l.data || [])
    setRows(b.data || [])
    setSelected([])
  }, [])
  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    load()
  }, [load])

  const labsById = useMemo(() => Object.fromEntries(labs.map((l) => [l.id, l])), [labs])
  const labOptions = labs.map((l) => ({ value: l.id, label: `${l.code} — ${l.title}` }))
  // Bộ lọc dùng nhãn ngắn (mã lab) để cả thanh công cụ nằm trên một hàng; danh sách thả xuống vẫn hiện tên bài.
  const labFilterOptions = labs.map((l) => ({ value: l.id, label: l.code, title: l.title }))
  const loOptions = useMemo(() => [...new Set(rows.map((r) => r.lo).filter(Boolean))].sort()
    .map((v) => ({ value: v, label: v })), [rows])
  const phaseOptions = [
    { value: 'pre_lab', label: t('qbank.phase.pre') },
    { value: 'post_lab', label: t('qbank.phase.post') },
  ]

  const filtered = useMemo(() => {
    const s = norm(q)
    return rows.filter((r) =>
      (!fLab || r.lab_id === fLab) && (!fPhase || r.phase === fPhase) && (!fStatus || r.status === fStatus)
      && (!fLo || r.lo === fLo)
      && (!s || norm(r.code).includes(s) || norm(r.question_text).includes(s)
          || KEYS.some((k) => norm(r.options?.[k]).includes(s))))
  }, [rows, q, fLab, fPhase, fStatus, fLo])


  async function bulkStatus(status) {
    const { error } = await setBankStatus(selected, status)
    if (error) { message.error(error.message); return }
    message.success(t(status === 'archived' ? 'qbank.msg.archived' : 'qbank.msg.restored', { n: selected.length }))
    load()
  }
  async function bulkDelete() {
    const { data, error } = await deleteBankQuestions(selected)
    if (error) { message.error(error.message); return }
    message.success(t('qbank.msg.deleted', { deleted: data.deleted, archived: data.kept }))
    load()
  }

  // Bảng theo kiểu Question Library của mockup: dòng gọn, bấm dòng để xem 4 phương án + giải thích.
  const columns = [
    { title: t('qbank.col.code'), dataIndex: 'code', width: 92, sorter: (a, b) => a.code.localeCompare(b.code),
      render: (v) => <Text type="secondary" style={{ fontFamily: 'var(--font-mono)', fontSize: 12.5 }}>{v}</Text> },
    { title: t('qbank.col.question'), dataIndex: 'question_text', render: (v) => <span>{v}</span> },
    { title: 'Lab', dataIndex: 'lab_id', width: 96,
      sorter: (a, b) => (labsById[a.lab_id]?.code || '').localeCompare(labsById[b.lab_id]?.code || ''),
      render: (v) => <Tooltip title={labsById[v]?.title}><span>{labsById[v]?.code}</span></Tooltip> },
    { title: t('qbank.col.phase'), dataIndex: 'phase', width: 112,
      render: (v) => <Tag variant="outlined" color={v === 'pre_lab' ? 'green' : 'purple'}>
        {v === 'pre_lab' ? t('qbank.phase.pre') : t('qbank.phase.post')}</Tag> },
    { title: 'CĐR', dataIndex: 'lo', width: 84, sorter: (a, b) => (a.lo || '').localeCompare(b.lo || ''),
      render: (v) => v || <Text type="secondary">—</Text> },
    { title: '', key: 'act', width: 48, align: 'center', render: (_, r) => (
      <Tooltip title={t('common.edit')}>
        <Button size="small" type="text" icon={<EditOutlined />} aria-label={`${t('common.edit')} ${r.code}`}
          onClick={(e) => { e.stopPropagation(); setEditing(r) }} />
      </Tooltip>
    ) },
  ]

  const expandedRowRender = (r) => (
    <div className="qbank-expand">
      {KEYS.map((k) => {
        const ok = k === r.correct_answer
        return (
          <div key={k} style={{ display: 'flex', gap: 8, padding: '3px 0', color: ok ? '#15803d' : undefined,
            fontWeight: ok ? 600 : 400 }}>
            <span style={{ width: 18 }}>{k}.</span>
            <span>{r.options?.[k]}</span>
            {ok && <CheckCircleFilled style={{ marginTop: 4 }} aria-label={t('qbank.col.answer')} />}
          </div>
        )
      })}
      {r.hint && <div style={{ marginTop: 6 }}><Text type="secondary">{t('qbank.explainShort')}: {r.hint}</Text></div>}
      {r.status === 'archived' && <Tag style={{ marginTop: 6 }}>{t('qbank.status.archived')}</Tag>}
    </div>
  )

  return (
    <Space orientation="vertical" size="middle" style={{ width: '100%' }}>
      <Card size="small">
        <PageToolbar left={<>
          <Input prefix={<SearchOutlined />} allowClear placeholder={t('qbank.search')} style={{ width: 200 }}
            value={q} onChange={(e) => setQ(e.target.value)} />
          <Select aria-label="Lab" allowClear placeholder="Lab" style={{ width: 96 }} value={fLab} onChange={setFLab}
            options={labFilterOptions} popupMatchSelectWidth={false}
            optionRender={(o) => <span><b>{o.label}</b> <Text type="secondary">{o.data.title}</Text></span>} />
          <Select aria-label={t('qbank.col.phase')} allowClear placeholder={t('qbank.col.phase')} style={{ width: 104 }} value={fPhase} onChange={setFPhase}
            options={phaseOptions} popupMatchSelectWidth={false} />
          <Select aria-label="CĐR" allowClear placeholder="CĐR" style={{ width: 90 }} value={fLo} onChange={setFLo} options={loOptions} />
          <Select aria-label={t('qbank.col.status')} allowClear placeholder={t('qbank.col.status')} style={{ width: 104 }} value={fStatus} onChange={setFStatus}
            popupMatchSelectWidth={false}
            options={[{ value: 'active', label: t('qbank.status.active') }, { value: 'archived', label: t('qbank.status.archived') }]} />
        </>} right={<>
            <Button icon={<UploadOutlined />} onClick={() => setImportOpen(true)}>{t('common.import')}</Button>
            <Button icon={<FileExcelOutlined />}
              onClick={() => exportXlsx(selected.length ? rows.filter((r) => selected.includes(r.id)) : filtered, labsById,
                `NganHangCauHoi_${new Date().toISOString().slice(0, 10)}.xlsx`)}>
              {selected.length ? t('qbank.exportSelected', { n: selected.length }) : t('common.export')}
            </Button>
            <Button type="primary" icon={<PlusOutlined />} onClick={() => setEditing({})}>{t('common.add')}</Button>
        </>} />

        {selected.length > 0 && (
          <Alert type="info" style={{ marginBottom: 12 }} title={
            <Space wrap>
              <b>{t('qbank.selected', { n: selected.length })}</b>
              <Button size="small" icon={<SwapOutlined />} onClick={() => setMoveOpen(true)}>{t('qbank.move')}</Button>
              <Button size="small" icon={<InboxOutlined />} onClick={() => bulkStatus('archived')}>{t('qbank.archive')}</Button>
              <Button size="small" icon={<RollbackOutlined />} onClick={() => bulkStatus('active')}>{t('qbank.restore')}</Button>
              <Popconfirm title={t('qbank.deleteConfirm', { n: selected.length })} description={t('qbank.deleteNote')}
                okButtonProps={{ danger: true }} onConfirm={bulkDelete}>
                <Button size="small" danger icon={<DeleteOutlined />}>{t('common.delete')}</Button>
              </Popconfirm>
              <Button size="small" type="link" onClick={() => setSelected([])}>{t('qbank.clearSel')}</Button>
            </Space>
          } />
        )}

        <div ref={fillRef} className="bk-fill">
        <Table rowKey="id" size="middle" loading={loading} dataSource={filtered} columns={columns}
          className="qbank-table" tableLayout="fixed"
          // Only the question rows scroll; the filters and the table header stay in place.
          scroll={{ x: 900, y: fillY }}
          expandable={{
            expandedRowRender, expandRowByClick: true, columnWidth: 40,
            expandIcon: ({ expanded, onExpand, record }) => (
              <Button size="small" type="text" aria-expanded={expanded} aria-label={record.code}
                icon={<RightOutlined rotate={expanded ? 90 : 0} style={{ fontSize: 11 }} />}
                onClick={(e) => { e.stopPropagation(); onExpand(record, e) }} />
            ),
          }}
          rowSelection={{ selectedRowKeys: selected, onChange: setSelected,
            getCheckboxProps: (r) => ({ 'aria-label': `Select ${r.code}` }) }}
          pagination={{ pageSize: 10, showSizeChanger: false,
            showTotal: (n) => t('qbank.total', { n }) }} />
        </div>
      </Card>

      <QuestionModal open={!!editing} row={editing} labOptions={labOptions} phaseOptions={phaseOptions}
        defaults={{ lab_id: fLab, phase: fPhase }} allRows={rows}
        onClose={() => setEditing(null)} onSaved={() => { setEditing(null); load() }} />
      <MoveModal open={moveOpen} n={selected.length} labOptions={labOptions} phaseOptions={phaseOptions}
        onClose={() => setMoveOpen(false)}
        onOk={async (labId, phase) => {
          const { error } = await moveBankQuestions(selected, labId, phase)
          if (error) { message.error(error.message); return }
          message.success(t('qbank.msg.moved', { n: selected.length })); setMoveOpen(false); load()
        }} />
      <ImportModal open={importOpen} labs={labs} bank={rows} labsById={labsById}
        onClose={() => setImportOpen(false)} onDone={() => { setImportOpen(false); load() }} />
    </Space>
  )
}

function QuestionModal({ open, row, labOptions, phaseOptions, defaults, allRows, onClose, onSaved }) {
  const { t } = useTranslation()
  const [form] = Form.useForm()
  const [saving, setSaving] = useState(false)
  const isEdit = !!row?.id
  useEffect(() => {
    if (!open) return
    form.resetFields()
    form.setFieldsValue(isEdit
      ? { ...row, ...Object.fromEntries(KEYS.map((k) => [`opt_${k}`, row.options?.[k] ?? ''])) }
      : { lab_id: defaults.lab_id, phase: defaults.phase || 'pre_lab', correct_answer: 'A', status: 'active' })
  }, [open]) // eslint-disable-line react-hooks/exhaustive-deps

  async function save() {
    const v = await form.validateFields()
    const dup = allRows.find((r) => r.id !== row?.id && r.lab_id === v.lab_id && r.phase === v.phase
      && norm(r.question_text) === norm(v.question_text))
    if (dup) { message.error(t('qbank.dupError', { code: dup.code })); return }
    setSaving(true)
    const payload = { ...v, options: Object.fromEntries(KEYS.map((k) => [k, v[`opt_${k}`].trim()])) }
    const { error } = await saveBankQuestion(payload, isEdit ? row : null)
    setSaving(false)
    if (error) { message.error(error.message); return }
    message.success(t('qbank.msg.saved'))
    onSaved()
  }

  return (
    <Modal open={open} width={760} onCancel={onClose} onOk={save} confirmLoading={saving} okText={t('common.save')}
      title={isEdit ? t('qbank.editTitle', { code: row.code }) : t('qbank.add')} destroyOnHidden>
      <Form form={form} layout="vertical">
        <Space size="middle" style={{ width: '100%' }} wrap>
          <Form.Item name="lab_id" label="Lab" rules={[{ required: true }]} style={{ width: 300 }}>
            <Select options={labOptions} />
          </Form.Item>
          <Form.Item name="phase" label={t('qbank.col.phase')} rules={[{ required: true }]}>
            <Radio.Group optionType="button" options={phaseOptions} />
          </Form.Item>
          <Form.Item name="status" label={t('qbank.col.status')}>
            <Radio.Group optionType="button"
              options={[{ value: 'active', label: t('qbank.status.active') }, { value: 'archived', label: t('qbank.status.archived') }]} />
          </Form.Item>
        </Space>
        <Form.Item name="question_text" label={t('qbank.col.question')} rules={[{ required: true, whitespace: true }]}>
          <Input.TextArea autoSize={{ minRows: 2, maxRows: 5 }} />
        </Form.Item>
        {KEYS.map((k) => (
          <Form.Item key={k} name={`opt_${k}`} label={`${t('qbank.option')} ${k}`} rules={[{ required: true, whitespace: true }]}
            style={{ marginBottom: 10 }}>
            <Input />
          </Form.Item>
        ))}
        <Space size="large" wrap>
          <Form.Item name="correct_answer" label={t('qbank.col.answer')} rules={[{ required: true }]}>
            <Radio.Group optionType="button" buttonStyle="solid" options={KEYS} />
          </Form.Item>
          <Form.Item name="lo" label="CĐR" style={{ width: 200 }}>
            <Input placeholder="CĐR01, CĐR02" />
          </Form.Item>
        </Space>
        <Form.Item name="hint" label={t('qbank.explain')}>
          <Input.TextArea autoSize={{ minRows: 1, maxRows: 3 }} />
        </Form.Item>
      </Form>
    </Modal>
  )
}

function MoveModal({ open, n, labOptions, phaseOptions, onClose, onOk }) {
  const { t } = useTranslation()
  const [labId, setLabId] = useState()
  const [phase, setPhase] = useState('pre_lab')
  return (
    <Modal open={open} title={t('qbank.moveTitle', { n })} onCancel={onClose}
      okButtonProps={{ disabled: !labId }} onOk={() => onOk(labId, phase)}>
      <Space orientation="vertical" style={{ width: '100%' }}>
        <Select aria-label="Lab" placeholder="Lab" style={{ width: '100%' }} value={labId} onChange={setLabId} options={labOptions} />
        <Radio.Group optionType="button" value={phase} onChange={(e) => setPhase(e.target.value)} options={phaseOptions} />
      </Space>
    </Modal>
  )
}

const STATE_TAG = {
  new: ['green', 'qbank.imp.new'], update: ['blue', 'qbank.imp.update'], same: ['default', 'qbank.imp.same'],
  dup: ['orange', 'qbank.imp.dup'], error: ['red', 'qbank.imp.error'],
}

function ImportModal({ open, labs, bank, labsById, onClose, onDone }) {
  const { t } = useTranslation()
  const [parsed, setParsed] = useState(null)
  const [err, setErr] = useState(null)
  const [busy, setBusy] = useState(false)
  const [progress, setProgress] = useState(0)
  useEffect(() => { if (open) { setParsed(null); setErr(null); setProgress(0) } }, [open])

  const ok = parsed?.filter((r) => r.state === 'new' || r.state === 'update') || []
  const counts = parsed ? Object.fromEntries(Object.keys(STATE_TAG).map((s) => [s, parsed.filter((r) => r.state === s).length])) : {}

  async function onFile(file) {
    setErr(null)
    const res = await parseImport(file, labs, bank, t)
    if (res.error) { setErr(res.error); setParsed(null) } else setParsed(res.rows)
    return false
  }
  async function run() {
    setBusy(true)
    const { error, done } = await importBankQuestions(ok, setProgress)
    setBusy(false)
    if (error) { message.error(`${error.message} (${done}/${ok.length})`); return }
    message.success(t('qbank.msg.imported', { n: done }))
    onDone()
  }
  async function downloadErrors() {
    const XLSX = await import('xlsx')
    const bad = parsed.filter((r) => r.state === 'error' || r.state === 'dup')
    const ws = XLSX.utils.aoa_to_sheet([[...XL_COLS, 'Lỗi'], ...bad.map((r) => [
      r.code, r.labCode || '', PHASE_XL[r.phase] || '', r.question_text, ...KEYS.map((k) => r.options[k]),
      r.correct_answer, r.hint, r.lo, STATUS_XL[r.status] || '', r.note])])
    const wb = XLSX.utils.book_new(); XLSX.utils.book_append_sheet(wb, ws, 'Lỗi')
    XLSX.writeFile(wb, 'NganHangCauHoi_dong_loi.xlsx')
  }

  return (
    <Modal open={open} width={1000} title={t('qbank.import')} onCancel={onClose} destroyOnHidden
      footer={[
        <Button key="tpl" icon={<DownloadOutlined />} onClick={() => exportXlsx([], labsById, 'Template_NganHangCauHoi_V01.xlsx')}>
          {t('qbank.template')}
        </Button>,
        <Button key="c" onClick={onClose}>{t('common.cancel')}</Button>,
        <Button key="ok" type="primary" disabled={!ok.length} loading={busy} onClick={run}>
          {busy ? `${progress}/${ok.length}` : t('qbank.importN', { n: ok.length })}
        </Button>,
      ]}>
      <Space orientation="vertical" style={{ width: '100%' }}>
        <Text type="secondary">{t('qbank.importHelp')}</Text>
        <Upload.Dragger accept=".xlsx,.xls" maxCount={1} showUploadList={false} beforeUpload={onFile}>
          <p className="ant-upload-drag-icon"><InboxOutlined /></p>
          <p>{t('qbank.dropFile')}</p>
        </Upload.Dragger>
        {err && <Alert type="error" title={err} />}
        {parsed && (
          <>
            <Space wrap>
              {Object.entries(STATE_TAG).map(([s, [c, k]]) => <Tag key={s} color={c}>{t(k)}: {counts[s]}</Tag>)}
              {(counts.error > 0 || counts.dup > 0) && <Button size="small" onClick={downloadErrors}>{t('qbank.downloadErrors')}</Button>}
            </Space>
            <Table size="small" rowKey="key" dataSource={parsed} pagination={{ pageSize: 8 }} columns={[
              { title: t('qbank.imp.row'), dataIndex: 'row', width: 60 },
              { title: '', dataIndex: 'state', width: 110, render: (s) => <Tag color={STATE_TAG[s][0]}>{t(STATE_TAG[s][1])}</Tag> },
              { title: t('qbank.col.code'), dataIndex: 'code', width: 80 },
              { title: 'Lab', dataIndex: 'labCode', width: 80 },
              { title: t('qbank.col.phase'), dataIndex: 'phase', width: 90, render: (v) => (v ? t(v === 'pre_lab' ? 'qbank.phase.pre' : 'qbank.phase.post') : '') },
              { title: t('qbank.col.question'), dataIndex: 'question_text', ellipsis: true },
              { title: t('qbank.col.answer'), dataIndex: 'correct_answer', width: 60 },
              { title: t('qbank.imp.note'), dataIndex: 'note', width: 220, render: (v) => <Text type="danger">{v}</Text> },
            ]} />
          </>
        )}
      </Space>
    </Modal>
  )
}
