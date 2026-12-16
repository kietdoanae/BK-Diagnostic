import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  Card, Select, Table, Button, Space, Tag, Typography, Modal, InputNumber, Input, Empty, Tooltip, message,
} from 'antd'
import {
  FileExcelOutlined, ReloadOutlined, CheckCircleFilled, CloseCircleFilled, EditOutlined, TeamOutlined,
} from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import i18n from '../../i18n'
import {
  listClasses, listSessions, listGrades, listGradesForClass, upsertGrades,
} from '../../services/labV3Api'
import { useSessionBoard } from '../../hooks/useSessionBoard'
import { exportGradesXlsx } from '../../services/labV3Export'
import GroupDetailDrawer from '../../components/teach/GroupDetailDrawer'
import { useFillHeight } from '../../hooks/useFillHeight'
import PageToolbar from '../../components/shell/PageToolbar'

const { Text } = Typography

// Decimal separator follows the UI language (English UI showed "91,25" before).
function fmt(v) {
  const loc = (i18n.language || 'en').startsWith('vi') ? 'vi-VN' : 'en-US'
  return v === null || v === undefined ? '—' : Number(v).toLocaleString(loc, { maximumFractionDigits: 2 })
}

export default function GradingTab({ initialSessionId, fixedSessionId }) {
  const { t } = useTranslation()
  // Rubric + group cards sit above this table, so allow a shorter list before the page itself scrolls.
  const [fillRef, fillY] = useFillHeight({ min: 160 })
  const [classes, setClasses] = useState([])
  const [sessions, setSessions] = useState([])
  const [classId, setClassId] = useState(null)
  const [pickedSessionId, setSessionId] = useState(initialSessionId || null)
  const sessionId = fixedSessionId || pickedSessionId
  const [grades, setGrades] = useState([])
  const [gradesLoading, setGradesLoading] = useState(false)
  const [drawerGroup, setDrawerGroup] = useState(null)
  const [editRow, setEditRow] = useState(null)
  const [editScore, setEditScore] = useState(null)
  const [editNote, setEditNote] = useState('')
  const [exporting, setExporting] = useState(false)

  const board = useSessionBoard(sessionId)
  const { session, students, steps, runs, evidence, attempts } = board

  useEffect(() => {
    if (initialSessionId) setSessionId(initialSessionId)
  }, [initialSessionId])

  const loadLists = useCallback(async () => {
    const [c, s] = await Promise.all([listClasses(), listSessions()])
    if (c.error || s.error) message.error((c.error || s.error).message)
    setClasses(c.data || [])
    setSessions(s.data || [])
  }, [])

  useEffect(() => {
    loadLists()
  }, [loadLists])

  const loadGrades = useCallback(async () => {
    if (!sessionId) { setGrades([]); return }
    setGradesLoading(true)
    const { data, error } = await listGrades(sessionId)
    setGradesLoading(false)
    if (error) message.error(error.message)
    else setGrades(data || [])
  }, [sessionId])

  // Reload grades whenever live data of the session changes
  useEffect(() => {
    loadGrades()
  }, [loadGrades, runs, attempts])

  const visibleSessions = sessions.filter((s) => !classId || s.class_id === classId)
  const groupCount = session?.class?.group_count || 0

  const groupSummary = useMemo(() => {
    const out = []
    for (let g = 1; g <= groupCount; g++) {
      const run = runs.find((r) => r.group_no === g)
      const members = students.filter((s) => s.group_no === g)
      const pct = steps.length ? Math.round(((run?.completed_step_ids?.length || 0) * 100) / steps.length) : 0
      const nEv = run ? evidence.filter((e) => e.run_id === run.id).length : 0
      out.push({ g, run, members, pct, nEv, present: run?.present_student_ids?.length || 0 })
    }
    return out
  }, [groupCount, runs, students, steps, evidence])

  function openEdit(r) {
    setEditRow(r)
    setEditScore(r.report_score === null ? null : Number(r.report_score))
    setEditNote(r.teacher_note || '')
  }

  async function saveEdit() {
    const { error } = await upsertGrades(sessionId, [{ student_id: editRow.student_id, report_score: editScore, teacher_note: editNote || null }])
    if (error) { message.error(error.message); return }
    message.success(t('common.saved'))
    setEditRow(null)
    loadGrades()
  }

  async function exportSession() {
    if (!session) return
    setExporting(true)
    try { await exportGradesXlsx([{ session, rows: grades }]) } catch (e) { message.error(e.message) }
    setExporting(false)
  }

  async function exportClass() {
    const cid = session?.class_id
    if (!cid) return
    setExporting(true)
    try {
      const classSessions = sessions.filter((s) => s.class_id === cid).sort((a, b) => a.opened_at.localeCompare(b.opened_at))
      const { data, error } = await listGradesForClass(cid)
      if (error) throw error
      const bySession = {}
      for (const r of data || []) (bySession[r.session_id] ||= []).push(r)
      await exportGradesXlsx(
        classSessions.map((s) => ({ session: s, rows: bySession[s.id] || [] })),
        `BangDiem_${(session.class?.code || 'lop').replace(/[^A-Za-z0-9_-]+/g, '_')}_tat-ca`,
      )
    } catch (e) { message.error(e.message) }
    setExporting(false)
  }

  const columns = [
    { title: 'MSSV', dataIndex: 'mssv', width: 110, fixed: 'left', render: (v) => <Text code>{v}</Text> },
    { title: t('lab3.grade.col.name'), dataIndex: 'full_name', width: 200 },
    {
      title: t('lab3.grade.col.group'), dataIndex: 'group_no', width: 70, align: 'center',
      filters: Array.from({ length: groupCount }, (_, i) => ({ text: String(i + 1), value: i + 1 })),
      onFilter: (v, r) => r.group_no === v,
      render: (v) => v ?? '—',
    },
    {
      title: t('lab3.grade.col.present'), dataIndex: 'was_present', width: 80, align: 'center',
      render: (v) => (v ? <Tag color="blue">✓</Tag> : <Text type="secondary">—</Text>),
    },
    {
      title: t('lab3.grade.col.pre'), dataIndex: 'pre_score', width: 90, align: 'right',
      sorter: (a, b) => (a.pre_score ?? -1) - (b.pre_score ?? -1),
      render: (v, r) => (v === null ? '—' : (
        <Space size={4}>
          {r.pre_passed ? <CheckCircleFilled style={{ color: '#2E7D32' }} /> : <CloseCircleFilled style={{ color: '#C62828' }} />}
          {fmt(v)}
        </Space>
      )),
    },
    { title: t('lab3.grade.col.post'), dataIndex: 'post_score', width: 90, align: 'right', render: fmt },
    { title: t('lab3.grade.col.practice'), dataIndex: 'practice_percent', width: 100, align: 'right', render: (v) => `${fmt(v)}%` },
    {
      title: t('lab3.grade.col.report'), dataIndex: 'report_score', width: 110, align: 'right',
      render: (v, r) => (
        <Button size="small" type="link" icon={<EditOutlined />} onClick={() => openEdit(r)}>{fmt(v)}</Button>
      ),
    },
    {
      title: t('lab3.grade.col.total'), dataIndex: 'total_score', width: 90, align: 'right',
      sorter: (a, b) => Number(a.total_score) - Number(b.total_score),
      render: (v) => <b style={{ color: '#1565C0' }}>{fmt(v)}</b>,
    },
    {
      title: t('lab3.grade.col.note'), dataIndex: 'teacher_note', ellipsis: true,
      render: (v) => (v ? <Tooltip title={v}><Text>{v}</Text></Tooltip> : ''),
    },
  ]

  const rubric = session?.lab?.rubric || {}
  const drawerRun = drawerGroup ? runs.find((r) => r.group_no === drawerGroup) : null
  const rubricLine = (
    <Text type="secondary">
      {t('lab3.grade.rubricLine', { pre: rubric.pre_quiz ?? 0, practice: rubric.practice ?? 0, post: rubric.post_quiz ?? 0, report: rubric.report ?? 0 })}
    </Text>
  )

  return (
    <Space direction="vertical" size={16} style={{ width: '100%' }}>
      <Card style={{ borderRadius: 6 }}>
        <PageToolbar style={{ marginBottom: 0 }} left={fixedSessionId ? (session && rubricLine) : <>
          <Select aria-label={t('lab3.grade.filterClass')}
            allowClear
            style={{ width: 240 }}
            placeholder={t('lab3.grade.filterClass')}
            value={classId}
            onChange={(v) => setClassId(v ?? null)}
            options={classes.map((c) => ({ value: c.id, label: `${c.code} — ${c.name}` }))}
          />
          <Select aria-label={t('lab3.grade.pickSession')}
            showSearch
            optionFilterProp="label"
            style={{ width: 420 }}
            placeholder={t('lab3.grade.pickSession')}
            value={sessionId}
            onChange={(v) => { setSessionId(v); setDrawerGroup(null) }}
            options={visibleSessions.map((s) => ({
              value: s.id,
              label: `${s.class?.code} · ${s.lab?.code} · ${new Date(s.opened_at).toLocaleDateString('vi-VN')}${s.status === 'OPEN' ? ` (${t('lab3.sessionStatus.OPEN')})` : ''}`,
            }))}
          />
        </>} right={<>
          <Button icon={<ReloadOutlined />} onClick={() => { loadLists(); board.reload(); loadGrades() }}>{t('common.refresh')}</Button>
          <Button type="primary" icon={<FileExcelOutlined />} disabled={!session} loading={exporting} onClick={exportSession}
            style={{ background: '#2E7D32' }}>
            {t('lab3.grade.exportSession')}
          </Button>
          <Button icon={<FileExcelOutlined />} disabled={!session} loading={exporting} onClick={exportClass}>
            {t('lab3.grade.exportClass')}
          </Button>
        </>} />
        {session && !fixedSessionId && <div style={{ marginTop: 10 }}>{rubricLine}</div>}
      </Card>

      {!sessionId ? (
        <Card style={{ borderRadius: 6 }}><Empty description={t('lab3.grade.pickSessionHint')} /></Card>
      ) : (
        <>
          <Card style={{ borderRadius: 6 }} title={<Space><TeamOutlined style={{ color: '#1565C0' }} />{t('lab3.grade.groupsTitle')}</Space>}>
            <Space wrap size={[10, 10]}>
              {groupSummary.map(({ g, run, members, pct, nEv, present }) => (
                <Card
                  key={g}
                  size="small"
                  hoverable
                  onClick={() => setDrawerGroup(g)}
                  style={{ width: 210, borderRadius: 6, borderLeft: '3px solid #1565C0' }}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                    <b>{t('lab3.common.groupN', { n: g })}</b>
                    <Tag style={{ marginInlineEnd: 0 }}>{t(`lab3.runStatus.${run?.status || 'NOT_STARTED'}`)}</Tag>
                  </div>
                  <div style={{ fontSize: 12, color: '#555', marginTop: 4 }}>
                    {t('lab3.grade.groupCardFmt', { present, total: members.length, pct, ev: nEv })}
                  </div>
                  <Button size="small" type="link" style={{ padding: 0 }}>{t('lab3.grade.openGroup')}</Button>
                </Card>
              ))}
            </Space>
          </Card>

          <Card style={{ borderRadius: 6 }} styles={{ body: { padding: 0 } }} title={t('lab3.grade.tableTitle')}>
            <div ref={fillRef} className="bk-fill">
              <Table
                rowKey="student_id"
                size="small"
                loading={gradesLoading}
                columns={columns}
                dataSource={grades}
                pagination={false}
                scroll={{ x: 'max-content', y: fillY }}
              />
            </div>
          </Card>
        </>
      )}

      <GroupDetailDrawer
        open={!!drawerGroup && !!session}
        onClose={() => setDrawerGroup(null)}
        session={session}
        groupNo={drawerGroup}
        students={students}
        run={drawerRun}
        steps={steps}
        evidence={evidence}
        grades={grades}
        onSaved={loadGrades}
      />

      <Modal
        open={!!editRow}
        title={editRow ? `${editRow.full_name} (${editRow.mssv})` : ''}
        onCancel={() => setEditRow(null)}
        onOk={saveEdit}
        okText={t('common.save')}
        cancelText={t('common.cancel')}
        destroyOnHidden
      >
        <Space direction="vertical" style={{ width: '100%' }}>
          <Text>{t('lab3.grade.col.report')}</Text>
          <InputNumber min={0} max={100} value={editScore} onChange={setEditScore} addonAfter="/100" style={{ width: 160 }} />
          <Text>{t('lab3.grade.col.note')}</Text>
          <Input.TextArea rows={3} value={editNote} onChange={(e) => setEditNote(e.target.value)} />
        </Space>
      </Modal>
    </Space>
  )
}
