import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  Card, Form, Select, InputNumber, Button, Table, Tag, Space, Typography, Segmented, Popconfirm, Empty, message,
} from 'antd'
import { PlayCircleOutlined, ReloadOutlined, EyeOutlined, DeleteOutlined } from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import { listClasses, listLabs, listSessions, openSession, deleteSession } from '../../services/labV3Api'
import SessionLiveBoard from '../../components/teach/SessionLiveBoard'
import { useFillHeight } from '../../hooks/useFillHeight'

const { Text } = Typography

export default function SessionsTab({ onGoGrading }) {
  const { t } = useTranslation()
  const [fillRef, fillY] = useFillHeight()
  const [form] = Form.useForm()
  const [classes, setClasses] = useState([])
  const [labs, setLabs] = useState([])
  const [sessions, setSessions] = useState([])
  const [loading, setLoading] = useState(false)
  const [opening, setOpening] = useState(false)
  const [selectedId, setSelectedId] = useState(null)

  const reload = useCallback(async () => {
    setLoading(true)
    const [c, l, s] = await Promise.all([listClasses(), listLabs(), listSessions()])
    setLoading(false)
    if (c.error || l.error || s.error) message.error((c.error || l.error || s.error).message)
    setClasses(c.data || [])
    setLabs(l.data || [])
    setSessions(s.data || [])
  }, [])

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    reload()
  }, [reload])

  const openSessions = useMemo(() => sessions.filter((s) => s.status === 'OPEN'), [sessions])
  const openClassIds = useMemo(() => new Set(openSessions.map((s) => s.class_id)), [openSessions])
  const shownId = selectedId && sessions.some((s) => s.id === selectedId) ? selectedId : openSessions[0]?.id

  async function handleOpen() {
    const v = await form.validateFields()
    setOpening(true)
    const { data, error } = await openSession(v)
    setOpening(false)
    if (error) {
      message.error(error.code === '23505' ? t('lab3.session.alreadyOpen') : error.message)
      return
    }
    message.success(t('lab3.session.opened'))
    form.resetFields()
    setSelectedId(data.id)
    reload()
  }

  async function handleDelete(id) {
    const { error } = await deleteSession(id)
    if (error) message.error(error.message)
    else { message.success(t('lab3.session.deleted')); if (selectedId === id) setSelectedId(null); reload() }
  }

  const historyColumns = [
    { title: t('lab3.session.openedAt'), dataIndex: 'opened_at', width: 160, render: (v) => new Date(v).toLocaleString('vi-VN') },
    { title: t('lab3.common.class'), key: 'class', render: (_, s) => <span><Text code>{s.class?.code}</Text> {s.class?.name}</span> },
    { title: 'Lab', key: 'lab', render: (_, s) => <span><Text code>{s.lab?.code}</Text> {s.lab?.title}</span> },
    {
      title: t('common.status'), dataIndex: 'status', width: 120,
      render: (v) => <Tag color={v === 'OPEN' ? 'processing' : 'default'}>{t(`lab3.sessionStatus.${v}`)}</Tag>,
    },
    { title: t('lab3.session.closedAt'), dataIndex: 'closed_at', width: 160, render: (v) => (v ? new Date(v).toLocaleString('vi-VN') : '—') },
    {
      title: t('common.actions'), key: 'act', align: 'right',
      render: (_, s) => (
        <Space>
          <Button size="small" icon={<EyeOutlined />} onClick={() => { setSelectedId(s.id); window.scrollTo({ top: 0, behavior: 'smooth' }) }}>
            {t('common.view')}
          </Button>
          {onGoGrading && <Button size="small" onClick={() => onGoGrading(s.id)}>{t('lab3.session.goGrading')}</Button>}
          <Popconfirm title={t('lab3.session.deleteConfirm')} okText={t('common.delete')} cancelText={t('common.cancel')}
            okButtonProps={{ danger: true }} onConfirm={() => handleDelete(s.id)}>
            <Button size="small" danger icon={<DeleteOutlined />} />
          </Popconfirm>
        </Space>
      ),
    },
  ]

  return (
    <Space direction="vertical" size={16} style={{ width: '100%' }}>
      <Card style={{ borderRadius: 6 }} title={<Space><PlayCircleOutlined style={{ color: '#1565C0' }} />{t('lab3.session.openTitle')}</Space>}
        extra={<Button icon={<ReloadOutlined />} onClick={reload}>{t('common.refresh')}</Button>}>
        <Form form={form} layout="inline" style={{ rowGap: 8 }}>
          <Form.Item name="class_id" label={t('lab3.common.class')} rules={[{ required: true, message: t('common.required') }]}>
            <Select aria-label={t('lab3.session.pickClass')}
              style={{ width: 260 }}
              showSearch
              optionFilterProp="label"
              placeholder={t('lab3.session.pickClass')}
              options={classes.map((c) => ({
                value: c.id,
                label: `${c.code} — ${c.name}`,
                disabled: openClassIds.has(c.id),
              }))}
            />
          </Form.Item>
          <Form.Item name="lab_id" label="Lab" rules={[{ required: true, message: t('common.required') }]}>
            <Select aria-label={t('lab3.session.pickLab')}
              style={{ width: 300 }}
              showSearch
              optionFilterProp="label"
              placeholder={t('lab3.session.pickLab')}
              options={labs.map((l) => ({ value: l.id, label: `${l.code} — ${l.title}` }))}
              onChange={(id) => {
                const lab = labs.find((l) => l.id === id)
                form.setFieldValue('pre_quiz_threshold', lab?.pre_quiz_pass_threshold ?? 70)
              }}
            />
          </Form.Item>
          <Form.Item name="pre_quiz_threshold" label={t('lab3.session.threshold')} initialValue={70} rules={[{ required: true }]}>
            <InputNumber min={0} max={100} addonAfter="%" style={{ width: 110 }} />
          </Form.Item>
          <Form.Item>
            <Button type="primary" icon={<PlayCircleOutlined />} loading={opening} onClick={handleOpen}>
              {t('lab3.session.openBtn')}
            </Button>
          </Form.Item>
        </Form>
        {classes.length === 0 && !loading && <Text type="secondary">{t('lab3.session.noClassHint')}</Text>}
      </Card>

      <Card style={{ borderRadius: 6 }} title={t('lab3.board.title')}
        extra={openSessions.length > 1 && (
          <Segmented
            value={shownId}
            onChange={setSelectedId}
            options={openSessions.map((s) => ({ value: s.id, label: `${s.class?.code} · ${s.lab?.code}` }))}
          />
        )}>
        {shownId
          ? <SessionLiveBoard key={shownId} sessionId={shownId} onClosed={reload} onGoGrading={onGoGrading} />
          : <Empty description={t('lab3.board.noOpen')} />}
      </Card>

      <Card style={{ borderRadius: 6 }} title={t('lab3.session.historyTitle')} styles={{ body: { padding: 0 } }}>
        <div ref={fillRef} className="bk-fill">
          <Table
            rowKey="id"
            size="small"
            loading={loading}
            columns={historyColumns}
            dataSource={sessions}
            pagination={{ pageSize: 10, hideOnSinglePage: true }}
            scroll={{ x: 'max-content', y: fillY }}
            rowClassName={(s) => (s.id === shownId ? 'ant-table-row-selected' : '')}
          />
        </div>
      </Card>
    </Space>
  )
}
