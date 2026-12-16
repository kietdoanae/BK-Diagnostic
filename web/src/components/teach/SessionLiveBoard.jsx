import { useEffect, useMemo, useState } from 'react'
import {
  Card, Row, Col, Tag, Space, Switch, Button, Typography, Progress, Tooltip, Modal, Alert, Spin, Empty, Badge, message,
} from 'antd'
import {
  CheckCircleFilled, CloseCircleFilled, MinusOutlined, StopOutlined, UserOutlined, PaperClipOutlined, FileDoneOutlined,
} from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import { useSessionBoard, quizStatusByStudent } from '../../hooks/useSessionBoard'
import { updateSession, closeSession, listQuestions, RUN_STATUS_COLOR } from '../../services/labV3Api'

const { Text, Title } = Typography

function PreQuizIcon({ st }) {
  const { t } = useTranslation()
  if (!st) return <Tooltip title={t('lab3.board.quizNotYet')}><MinusOutlined style={{ color: '#9ca3af' }} /></Tooltip>
  if (st.passed) return <Tooltip title={t('lab3.board.quizPassed', { best: st.best, n: st.attempts })}><CheckCircleFilled style={{ color: '#2E7D32' }} /></Tooltip>
  return <Tooltip title={t('lab3.board.quizFailed', { best: st.best, n: st.attempts })}><CloseCircleFilled style={{ color: '#C62828' }} /></Tooltip>
}

function GroupCard({ groupNo, members, run, steps, evidenceCount, preMap, postMap, maxAttempts }) {
  const { t } = useTranslation()
  const status = run?.status || 'NOT_STARTED'
  const done = run?.completed_step_ids?.length || 0
  const total = steps.length
  const current = steps.find((s) => s.id === run?.current_step_id)
  const present = new Set(run?.present_student_ids || [])
  const passedCount = members.filter((m) => preMap[m.id]?.passed).length

  return (
    <Card
      size="small"
      style={{ borderRadius: 6, height: '100%', borderTop: '3px solid #1565C0' }}
      title={<Space><b>{groupNo ? t('lab3.common.groupN', { n: groupNo }) : t('lab3.roster.unassigned')}</b>
        <Tag color={RUN_STATUS_COLOR[status]}>{t(`lab3.runStatus.${status}`)}</Tag></Space>}
    >
      {groupNo ? (
        <>
          <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 12 }}>
            <Text>{t('lab3.board.stepsFmt', { k: done, n: total })}</Text>
            <Text type="secondary"><PaperClipOutlined /> {t('lab3.board.evidenceFmt', { n: evidenceCount })}</Text>
          </div>
          <Progress aria-label="Progress" percent={total ? Math.round((done * 100) / total) : 0} size="small" showInfo={false} />
          <div style={{ fontSize: 12, minHeight: 18, marginBottom: 6 }}>
            {current
              ? <Text ellipsis={{ tooltip: current.title }}>▶ {t('lab3.board.currentStep')}: <b>{current.step_order}. {current.title}</b></Text>
              : <Text type="secondary">{status === 'DONE' ? t('lab3.board.finished') : '—'}</Text>}
          </div>
        </>
      ) : null}
      <div style={{ borderTop: '1px solid #f0f0f0', paddingTop: 6 }}>
        {/* Quiz count sits here, not in the card header: in a 4-column board the header is too narrow
            and antd cut the status tag ("Not starte…"). */}
        <Text type="secondary" style={{ fontSize: 12, display: 'block', marginBottom: 2 }}>
          {t('lab3.board.quizPassedFmt', { a: passedCount, b: members.length })}
        </Text>
        {members.length === 0 && <Text type="secondary">{t('lab3.board.noMembers')}</Text>}
        {members.map((m) => {
          const pre = preMap[m.id]
          const post = postMap[m.id]
          return (
            <div key={m.id} style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: 13, padding: '2px 0' }}>
              <PreQuizIcon st={pre} />
              <span style={{ flex: 1, fontWeight: present.has(m.id) ? 600 : 400 }}>
                {present.has(m.id) && <Tooltip title={t('lab3.board.present')}><UserOutlined style={{ color: '#1565C0', marginRight: 4 }} /></Tooltip>}
                {m.full_name}
              </span>
              <Text type="secondary" style={{ fontSize: 11 }}>
                {pre ? `${pre.attempts}/${maxAttempts}` : ''}
              </Text>
              {post && <Tooltip title={t('lab3.board.postScore')}><Tag color="purple" style={{ marginInlineEnd: 0 }}>{post.best}</Tag></Tooltip>}
            </div>
          )
        })}
      </div>
    </Card>
  )
}

export default function SessionLiveBoard({ sessionId, onClosed, onGoGrading }) {
  const { t } = useTranslation()
  const board = useSessionBoard(sessionId)
  const { session, students, steps, runs, evidence, attempts, loading } = board
  const [qCounts, setQCounts] = useState(null)

  const isOpen = session?.status === 'OPEN'

  const labId = session?.lab_id
  useEffect(() => {
    if (!labId) return
    let alive = true
    Promise.all([listQuestions(labId, 'pre_lab'), listQuestions(labId, 'post_lab')]).then(([pre, post]) => {
      if (!alive) return
      const mc = (r) => (r.data || []).filter((q) => q.question_type === 'multiple_choice' && q.correct_answer).length
      setQCounts({ pre: mc(pre), post: mc(post) })
    })
    return () => { alive = false }
  }, [labId])

  const preMap = useMemo(() => quizStatusByStudent(attempts, 'pre'), [attempts])
  const postMap = useMemo(() => quizStatusByStudent(attempts, 'post'), [attempts])
  const evByRun = useMemo(() => {
    const m = {}
    for (const e of evidence) m[e.run_id] = (m[e.run_id] || 0) + 1
    return m
  }, [evidence])

  if (!session) return <div style={{ padding: 40, textAlign: 'center' }}>{loading ? <Spin /> : <Empty />}</div>

  const groupCount = session.class?.group_count || 1
  const groups = Array.from({ length: groupCount }, (_, i) => i + 1)
  const unassigned = students.filter((s) => !s.group_no || s.group_no > groupCount)

  async function toggle(field, value) {
    const { error } = await updateSession(session.id, { [field]: value })
    if (error) message.error(error.message)
    else board.reload()
  }

  function confirmClose() {
    Modal.confirm({
      title: t('lab3.session.closeConfirmTitle'),
      content: t('lab3.session.closeConfirmBody'),
      okText: t('lab3.session.closeBtn'),
      okButtonProps: { danger: true },
      cancelText: t('common.cancel'),
      onOk: async () => {
        const { error } = await closeSession(session.id)
        if (error) { message.error(error.message); return }
        message.success(t('lab3.session.closed'))
        onClosed?.()
      },
    })
  }

  const totalPassed = students.filter((s) => preMap[s.id]?.passed).length

  return (
    <Space direction="vertical" size={12} style={{ width: '100%' }}>
      <Card size="small" style={{ borderRadius: 6, background: '#F5F9FF' }}>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 16, alignItems: 'center' }}>
          <div style={{ flex: '1 1 320px' }}>
            <Title level={5} style={{ margin: 0 }}>
              {session.class?.code} — {session.class?.name} · <span style={{ color: '#1565C0' }}>{session.lab?.code}</span> {session.lab?.title}
            </Title>
            <Space size={8} wrap style={{ marginTop: 4 }}>
              {isOpen ? <Badge status="processing" text={t('lab3.sessionStatus.OPEN')} /> : <Tag>{t('lab3.sessionStatus.CLOSED')}</Tag>}
              <Text type="secondary">{t('lab3.session.openedAt')}: {new Date(session.opened_at).toLocaleString('vi-VN')}</Text>
              <Text type="secondary">· {t('lab3.session.thresholdFmt', { n: session.pre_quiz_threshold })}</Text>
              <Text type="secondary">· {t('lab3.board.totalPassedFmt', { a: totalPassed, b: students.length })}</Text>
            </Space>
          </div>
          {isOpen && (
            <Space size={16} wrap>
              <Space size={6}><Switch aria-label="Pre-lab quiz open" checked={session.pre_quiz_open} onChange={(v) => toggle('pre_quiz_open', v)} /><Text>{t('lab3.session.preQuizOpen')}</Text></Space>
              <Space size={6}><Switch aria-label="Post-lab quiz open" checked={session.post_quiz_open} onChange={(v) => toggle('post_quiz_open', v)} /><Text>{t('lab3.session.postQuizOpen')}</Text></Space>
              <Button danger icon={<StopOutlined />} onClick={confirmClose}>{t('lab3.session.closeBtn')}</Button>
            </Space>
          )}
          {onGoGrading && (
            <Button icon={<FileDoneOutlined />} onClick={() => onGoGrading(session.id)}>{t('lab3.session.goGrading')}</Button>
          )}
        </div>
        {qCounts && (qCounts.pre === 0 || qCounts.post === 0) && (
          <Alert
            style={{ marginTop: 10 }}
            type="warning"
            showIcon
            message={[qCounts.pre === 0 && t('lab3.session.noPreQuestions'), qCounts.post === 0 && t('lab3.session.noPostQuestions')].filter(Boolean).join(' ')}
          />
        )}
        {board.error && <Alert style={{ marginTop: 10 }} type="error" showIcon message={board.error.message} />}
      </Card>

      {students.length === 0 ? (
        <Empty description={t('lab3.board.emptyRoster')} />
      ) : (
        <Row gutter={[12, 12]}>
          {groups.map((g) => {
            const run = runs.find((r) => r.group_no === g)
            return (
              <Col xs={24} sm={12} lg={8} xl={6} key={g}>
                <GroupCard
                  groupNo={g}
                  members={students.filter((s) => s.group_no === g)}
                  run={run}
                  steps={steps}
                  evidenceCount={run ? evByRun[run.id] || 0 : 0}
                  preMap={preMap}
                  postMap={postMap}
                  maxAttempts={session.lab?.max_quiz_attempts ?? 3}
                />
              </Col>
            )
          })}
          {unassigned.length > 0 && (
            <Col xs={24} sm={12} lg={8} xl={6}>
              <GroupCard groupNo={null} members={unassigned} steps={steps} evidenceCount={0}
                preMap={preMap} postMap={postMap} maxAttempts={session.lab?.max_quiz_attempts ?? 3} />
            </Col>
          )}
        </Row>
      )}
      <Text type="secondary" style={{ fontSize: 12 }}>
        {isOpen ? t('lab3.board.liveHint') : ''}
      </Text>
    </Space>
  )
}
