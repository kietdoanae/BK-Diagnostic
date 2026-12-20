import { useCallback, useEffect, useMemo, useState } from 'react'
import { Button, Tag, Dropdown, Modal, Checkbox, Empty, Drawer, Tooltip, Spin, message } from 'antd'
import { PlusOutlined, MoreOutlined, EyeOutlined, FileDoneOutlined, PlayCircleOutlined } from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import {
  listLabs, listClassLabs, addClassLabs, removeClassLab, listSessions, openSession, closeSession,
} from '../../services/labV3Api'
import SessionLiveBoard from './SessionLiveBoard'
import { useFillHeight } from '../../hooks/useFillHeight'
import PageToolbar from '../shell/PageToolbar'

function fmtDate(v, lang) {
  return v ? new Date(v).toLocaleDateString(lang === 'vi' ? 'vi-VN' : 'en-GB') : ''
}

/**
 * Class → Labs: which labs this class does. The lab itself runs on the test bench;
 * here the instructor only adds labs, makes one available on the bench, and grades it.
 */
export default function ClassLabsPanel({ classRow, onGrade, onChanged }) {
  const { t, i18n } = useTranslation()
  const [fillRef, fillY] = useFillHeight({ selector: null })
  const lang = (i18n.language || 'en').slice(0, 2)
  const [allLabs, setAllLabs] = useState([])
  const [assigned, setAssigned] = useState([])
  const [sessions, setSessions] = useState([])
  const [loading, setLoading] = useState(true)
  const [addOpen, setAddOpen] = useState(false)
  const [picked, setPicked] = useState([])
  const [liveId, setLiveId] = useState(null)
  const [busy, setBusy] = useState(null)

  const reload = useCallback(async () => {
    const [l, a, s] = await Promise.all([listLabs(), listClassLabs(classRow.id), listSessions({ classId: classRow.id })])
    setLoading(false)
    const err = l.error || a.error || s.error
    if (err) message.error(err.message)
    setAllLabs(l.data || [])
    setAssigned((a.data || []).filter((r) => r.lab).sort((x, y) => (x.lab.order_index ?? 0) - (y.lab.order_index ?? 0)))
    setSessions(s.data || [])
  }, [classRow.id])

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    reload()
  }, [reload])

  const openSessionRow = sessions.find((s) => s.status === 'OPEN')
  /** latest session per lab (sessions come newest first) */
  const lastByLab = useMemo(() => {
    const m = {}
    for (const s of sessions) if (!m[s.lab_id]) m[s.lab_id] = s
    return m
  }, [sessions])
  const assignedIds = new Set(assigned.map((a) => a.lab_id))
  const addable = allLabs.filter((l) => !assignedIds.has(l.id))

  async function handleAdd() {
    const { error } = await addClassLabs(classRow.id, picked)
    if (error) { message.error(error.message); return }
    message.success(t('cls.labsAdded', { count: picked.length }))
    setAddOpen(false)
    setPicked([])
    reload()
    onChanged?.()
  }

  async function start(lab) {
    setBusy(lab.id)
    const { data, error } = await openSession({ class_id: classRow.id, lab_id: lab.id, pre_quiz_threshold: lab.pre_quiz_pass_threshold ?? 70 })
    setBusy(null)
    if (error) { message.error(error.code === '23505' ? t('lab3.session.alreadyOpen') : error.message); return }
    message.success(t('cls.startedOnBench', { lab: lab.code }))
    setLiveId(data.id)
    reload()
  }

  function finish(session) {
    Modal.confirm({
      title: t('cls.finishConfirm', { lab: session.lab?.code }),
      content: t('cls.finishHint'),
      okText: t('cls.finish'),
      cancelText: t('common.cancel'),
      onOk: async () => {
        const { error } = await closeSession(session.id)
        if (error) { message.error(error.message); return }
        reload()
      },
    })
  }

  async function remove(lab) {
    const { error } = await removeClassLab(classRow.id, lab.id)
    if (error) { message.error(error.message); return }
    reload()
    onChanged?.()
  }

  if (loading) return <div style={{ padding: 40, textAlign: 'center' }}><Spin /></div>

  return (
    <div>
      <PageToolbar
        right={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => setAddOpen(true)} disabled={!addable.length}>
            {t('common.add')}
          </Button>
        }
      />

      {!assigned.length && <Empty description={t('cls.noLabs')} style={{ padding: 32 }} />}

      <div ref={fillRef} className="bk-fill"
        style={{ display: 'flex', flexDirection: 'column', gap: 8, maxHeight: fillY, overflowY: 'auto' }}>
        {assigned.map(({ lab }) => {
          const s = lastByLab[lab.id]
          const running = s?.status === 'OPEN'
          const done = s?.status === 'CLOSED'
          const status = running
            ? <Tag color="processing" bordered={false}>{t('cls.status.running')}</Tag>
            : done
              ? <Tag color="success" bordered={false}>{t('cls.status.done', { date: fmtDate(s.closed_at || s.opened_at, lang) })}</Tag>
              : <Tag bordered={false}>{t('cls.status.notStarted')}</Tag>
          const moreItems = [
            done && { key: 'again', label: t('cls.runAgain'), disabled: !!openSessionRow },
            { key: 'remove', label: t('cls.removeLab'), danger: true, disabled: !!s },
          ].filter(Boolean)
          return (
            <div key={lab.id} className="bk-tile" style={{ display: 'flex', alignItems: 'center', gap: 14, padding: '12px 16px' }}>
              <div style={{ minWidth: 0, flex: 1 }}>
                <span className="bk-tile-code">{lab.code}</span>
                <div className="bk-tile-title" style={{ fontSize: 14.5 }}>{lab.title}</div>
              </div>
              {status}
              <div style={{ display: 'flex', gap: 6 }}>
                {running && <Button icon={<EyeOutlined />} onClick={() => setLiveId(s.id)}>{t('cls.liveView')}</Button>}
                {running && <Button onClick={() => finish(s)}>{t('cls.finish')}</Button>}
                {done && <Button type="primary" ghost icon={<FileDoneOutlined />} onClick={() => onGrade?.(lab.id)}>{t('cls.grade')}</Button>}
                {!s && (
                  <Tooltip title={openSessionRow ? t('cls.oneAtATime', { lab: openSessionRow.lab?.code }) : t('cls.startHint')}>
                    <Button icon={<PlayCircleOutlined />} loading={busy === lab.id} disabled={!!openSessionRow} onClick={() => start(lab)}>
                      {t('cls.start')}
                    </Button>
                  </Tooltip>
                )}
                <Dropdown
                  trigger={['click']}
                  menu={{
                    items: moreItems,
                    onClick: ({ key }) => (key === 'again' ? start(lab) : remove(lab)),
                  }}
                >
                  <Button type="text" icon={<MoreOutlined />} />
                </Dropdown>
              </div>
            </div>
          )
        })}
      </div>

      <Modal
        open={addOpen}
        title={t('cls.addLab')}
        onCancel={() => setAddOpen(false)}
        onOk={handleAdd}
        okText={t('cls.addSelected', { count: picked.length })}
        okButtonProps={{ disabled: !picked.length }}
        cancelText={t('common.cancel')}
        destroyOnHidden
      >
        <Checkbox.Group value={picked} onChange={setPicked} style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
          {addable.map((l) => (
            <Checkbox key={l.id} value={l.id}>
              <span className="bk-tile-code" style={{ marginRight: 8 }}>{l.code}</span>{l.title}
            </Checkbox>
          ))}
        </Checkbox.Group>
      </Modal>

      <Drawer open={!!liveId} onClose={() => { setLiveId(null); reload() }} width={1100} destroyOnHidden title={t('cls.liveView')}>
        {liveId && (
          <SessionLiveBoard
            sessionId={liveId}
            onClosed={() => { setLiveId(null); reload() }}
            onGoGrading={() => {
              const s = sessions.find((x) => x.id === liveId)
              setLiveId(null)
              if (s) onGrade?.(s.lab_id)
            }}
          />
        )}
      </Drawer>
    </div>
  )
}
