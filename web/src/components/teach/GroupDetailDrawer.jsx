import { useEffect, useMemo, useState } from 'react'
import {
  Drawer, Space, Tag, Typography, InputNumber, Button, Card, Image, Empty, Divider, Tooltip, message,
} from 'antd'
import {
  CheckCircleFilled, ClockCircleOutlined, DownloadOutlined, FilePdfOutlined, PaperClipOutlined, UserOutlined,
} from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import {
  listQuestions, getEvidenceSignedUrls, getEvidenceSignedUrl, upsertGrades, parseReportAnswer, IMAGE_RE, RUN_STATUS_COLOR,
} from '../../services/labV3Api'
import { summarizeEvidence, downloadGroupReportPdf } from '../../services/labV3Export'

const { Text, Paragraph } = Typography

const EV_COLOR = { raw_frames: 'geekblue', active_test: 'purple', screenshot: 'orange', note: 'green' }

async function openFile(path, download) {
  const { data, error } = await getEvidenceSignedUrl(path, 600, download)
  if (error) { message.error(error.message); return }
  window.open(data.signedUrl, '_blank', 'noopener')
}

export default function GroupDetailDrawer({ open, onClose, session, groupNo, students, run, steps, evidence, grades, onSaved }) {
  const { t } = useTranslation()
  const [reportQs, setReportQs] = useState([])
  const [urls, setUrls] = useState({})
  const [score, setScore] = useState(null)
  const [saving, setSaving] = useState(false)
  const [pdfBusy, setPdfBusy] = useState(false)

  const members = useMemo(() => students.filter((s) => s.group_no === groupNo), [students, groupNo])
  const present = useMemo(() => new Set(run?.present_student_ids || []), [run])
  const presentMembers = members.filter((m) => present.has(m.id))
  const gradeBy = useMemo(() => Object.fromEntries(grades.map((g) => [g.student_id, g])), [grades])
  const runEvidence = useMemo(() => evidence.filter((e) => run && e.run_id === run.id), [evidence, run])
  const evidenceByStep = useMemo(() => {
    const m = {}
    for (const e of runEvidence) (m[e.step_id || 'none'] ||= []).push(e)
    return m
  }, [runEvidence])
  const answers = useMemo(() => {
    const raw = run?.report_answers || {}
    const out = {}
    for (const q of reportQs) out[q.id] = parseReportAnswer(raw[q.id], q.question_type)
    return out
  }, [run, reportQs])

  const labId = session?.lab_id
  useEffect(() => {
    if (!open || !labId) return
    let alive = true
    listQuestions(labId, 'report').then(({ data }) => { if (alive) setReportQs(data || []) })
    return () => { alive = false }
  }, [open, labId])

  // Signed URLs for inline images (screenshots + image answers)
  useEffect(() => {
    if (!open) return
    const paths = [
      ...runEvidence.filter((e) => e.storage_path && IMAGE_RE.test(e.storage_path)).map((e) => e.storage_path),
      ...Object.values(answers).filter((a) => a?.path).map((a) => a.path),
    ]
    let alive = true
    getEvidenceSignedUrls(paths).then(({ data }) => { if (alive) setUrls(data || {}) })
    return () => { alive = false }
  }, [open, runEvidence, answers])

  // Prefill score with the common report score of present members (if any)
  useEffect(() => {
    if (!open) return
    const vals = presentMembers.map((m) => gradeBy[m.id]?.report_score).filter((v) => v !== null && v !== undefined)
    setScore(vals.length ? Number(vals[0]) : null)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [open, groupNo])

  async function applyScore() {
    if (!presentMembers.length) return
    setSaving(true)
    const { error } = await upsertGrades(session.id, presentMembers.map((m) => ({ student_id: m.id, report_score: score })))
    setSaving(false)
    if (error) { message.error(error.message); return }
    message.success(t('lab3.grade.groupScoreSaved', { count: presentMembers.length }))
    onSaved?.()
  }

  async function handlePdf() {
    setPdfBusy(true)
    try {
      const reportAnswers = {}
      for (const q of reportQs) {
        const a = answers[q.id]
        reportAnswers[q.id] = a?.path ? { url: urls[a.path] } : a
      }
      await downloadGroupReportPdf({
        session,
        groupNo,
        members: members.map((m) => ({ ...m, present: present.has(m.id), grade: gradeBy[m.id] })),
        run,
        steps,
        evidenceByStep,
        reportQuestions: reportQs,
        reportAnswers,
      })
    } catch (e) {
      message.error(e.message)
    } finally {
      setPdfBusy(false)
    }
  }

  const done = new Set(run?.completed_step_ids || [])

  function renderEvidence(e) {
    const isImg = e.storage_path && IMAGE_RE.test(e.storage_path)
    return (
      <div key={e.id} style={{ padding: '4px 0', borderTop: '1px dashed #eee' }}>
        <Space size={6} wrap>
          <Tag color={EV_COLOR[e.evidence_type]}>{t(`lab3.evidenceType.${e.evidence_type}`)}</Tag>
          <Text style={{ fontSize: 12 }}>{summarizeEvidence(e) || '—'}</Text>
          <Text type="secondary" style={{ fontSize: 11 }}>{new Date(e.created_at).toLocaleTimeString('vi-VN')}</Text>
          {e.storage_path && !isImg && (
            <Button size="small" type="link" icon={<DownloadOutlined />} onClick={() => openFile(e.storage_path, true)}>
              {t('common.download')}
            </Button>
          )}
        </Space>
        {isImg && urls[e.storage_path] && (
          <div style={{ marginTop: 4 }}><Image src={urls[e.storage_path]} height={140} style={{ objectFit: 'contain', borderRadius: 6 }} /></div>
        )}
      </div>
    )
  }

  return (
    <Drawer
      open={open}
      onClose={onClose}
      width={900}
      destroyOnHidden
      title={
        <Space>
          {t('lab3.common.groupN', { n: groupNo })}
          <Tag color={RUN_STATUS_COLOR[run?.status || 'NOT_STARTED']}>{t(`lab3.runStatus.${run?.status || 'NOT_STARTED'}`)}</Tag>
          <Text type="secondary" style={{ fontWeight: 400 }}>{session?.lab?.code} · {session?.class?.code}</Text>
        </Space>
      }
      extra={<Button icon={<FilePdfOutlined />} loading={pdfBusy} onClick={handlePdf}>{t('lab3.grade.pdfBtn')}</Button>}
    >
      <Card size="small" title={t('lab3.grade.groupScoreTitle')} style={{ borderRadius: 12, marginBottom: 16, borderColor: '#1565C0' }}>
        <Space wrap>
          <InputNumber min={0} max={100} value={score} onChange={setScore} addonAfter="/100" style={{ width: 140 }} />
          <Button type="primary" loading={saving} disabled={!presentMembers.length} onClick={applyScore}>
            {t('lab3.grade.applyPresent', { count: presentMembers.length })}
          </Button>
          {!presentMembers.length && <Text type="warning">{t('lab3.grade.noPresent')}</Text>}
        </Space>
        <div style={{ marginTop: 8 }}>
          {members.map((m) => (
            <Tag key={m.id} color={present.has(m.id) ? 'blue' : 'default'} icon={present.has(m.id) ? <UserOutlined /> : null}>
              {m.full_name} ({m.mssv}){gradeBy[m.id]?.report_score != null ? ` · ${gradeBy[m.id].report_score}` : ''}
            </Tag>
          ))}
        </div>
        <Text type="secondary" style={{ fontSize: 12 }}>{t('lab3.grade.overrideHint')}</Text>
      </Card>

      <Divider orientation="left">{t('lab3.grade.stepsTitle', { k: done.size, n: steps.length })}</Divider>
      {steps.map((s) => {
        const evs = evidenceByStep[s.id] || []
        return (
          <Card key={s.id} size="small" style={{ marginBottom: 8, borderRadius: 10 }}>
            <Space>
              {done.has(s.id) ? <CheckCircleFilled style={{ color: '#2E7D32' }} /> : <ClockCircleOutlined style={{ color: '#9ca3af' }} />}
              <b>{s.step_order}. {s.title}</b>
              <Tag>{t(`lab3.evidenceType.${s.evidence_type}`, s.evidence_type)}</Tag>
              {evs.length > 0 && <Tooltip title={t('lab3.board.evidenceFmt', { n: evs.length })}><Text type="secondary"><PaperClipOutlined /> {evs.length}</Text></Tooltip>}
            </Space>
            {evs.map(renderEvidence)}
          </Card>
        )
      })}
      {evidenceByStep.none?.length > 0 && (
        <Card size="small" title={t('lab3.grade.otherEvidence')} style={{ marginBottom: 8, borderRadius: 10 }}>
          {evidenceByStep.none.map(renderEvidence)}
        </Card>
      )}

      <Divider orientation="left">{t('lab3.grade.answersTitle')}</Divider>
      {reportQs.length === 0 && <Empty description={t('lab3.grade.noReportQuestions')} />}
      {reportQs.map((q, i) => {
        const a = answers[q.id]
        return (
          <Card key={q.id} size="small" style={{ marginBottom: 8, borderRadius: 10 }}>
            <Text strong>{i + 1}. {q.question_text}</Text>
            <div style={{ marginTop: 6 }}>
              {!a && <Text type="secondary" italic>{t('lab3.grade.noAnswer')}</Text>}
              {a?.text && <Paragraph style={{ whiteSpace: 'pre-wrap', marginBottom: 0 }}>{a.text}</Paragraph>}
              {a?.path && (urls[a.path]
                ? <Image src={urls[a.path]} height={200} style={{ objectFit: 'contain', borderRadius: 6 }} />
                : <Button size="small" icon={<DownloadOutlined />} onClick={() => openFile(a.path, false)}>{t('common.open')}</Button>)}
            </div>
          </Card>
        )
      })}
    </Drawer>
  )
}
