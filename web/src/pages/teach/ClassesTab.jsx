import { useCallback, useEffect, useState } from 'react'
import {
  Card, Table, Button, Space, Input, InputNumber, Modal, Form, Popconfirm, Typography, Tag, message,
} from 'antd'
import { PlusOutlined, EditOutlined, DeleteOutlined, ReloadOutlined, TeamOutlined, SearchOutlined } from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import { listClasses, createClass, updateClass, deleteClass } from '../../services/labV3Api'
import RosterDrawer from '../../components/teach/RosterDrawer'

const { Text } = Typography

function ClassFormModal({ open, classRow, onClose, onSaved }) {
  const { t } = useTranslation()
  const [form] = Form.useForm()
  const isEdit = !!classRow

  useEffect(() => {
    if (!open) return
    form.resetFields()
    form.setFieldsValue(classRow
      ? { code: classRow.code, name: classRow.name, semester: classRow.semester, group_count: classRow.group_count }
      : { group_count: 4 })
  }, [open, classRow, form])

  async function handleOk() {
    const v = await form.validateFields()
    const payload = { code: v.code.trim(), name: v.name.trim(), semester: v.semester?.trim() || null, group_count: v.group_count }
    const { error } = isEdit ? await updateClass(classRow.id, payload) : await createClass(payload)
    if (error) {
      message.error(error.code === '23505' ? t('lab3.class.dupCode') : error.message)
      return
    }
    message.success(isEdit ? t('lab3.class.updated') : t('lab3.class.created'))
    onSaved?.()
  }

  return (
    <Modal
      open={open}
      title={isEdit ? t('lab3.class.editTitle', { code: classRow.code }) : t('lab3.class.createTitle')}
      onCancel={onClose}
      onOk={handleOk}
      okText={t('common.save')}
      cancelText={t('common.cancel')}
      destroyOnHidden
    >
      <Form form={form} layout="vertical">
        <Form.Item name="code" label={t('lab3.class.code')} rules={[{ required: true, whitespace: true }]}>
          <Input placeholder="L01-CO3053" />
        </Form.Item>
        <Form.Item name="name" label={t('lab3.class.name')} rules={[{ required: true, whitespace: true }]}>
          <Input placeholder={t('lab3.class.namePlaceholder')} />
        </Form.Item>
        <Form.Item name="semester" label={t('lab3.class.semester')}>
          <Input placeholder="HK1 2026-2027" />
        </Form.Item>
        <Form.Item name="group_count" label={t('lab3.class.groupCount')} rules={[{ required: true }]}
          extra={t('lab3.class.groupCountHint')}>
          <InputNumber min={1} max={20} style={{ width: 120 }} />
        </Form.Item>
      </Form>
    </Modal>
  )
}

export default function ClassesTab() {
  const { t } = useTranslation()
  const [classes, setClasses] = useState([])
  const [loading, setLoading] = useState(false)
  const [search, setSearch] = useState('')
  const [formOpen, setFormOpen] = useState(false)
  const [editing, setEditing] = useState(null)
  const [rosterClass, setRosterClass] = useState(null)

  const reload = useCallback(async () => {
    setLoading(true)
    const { data, error } = await listClasses()
    setLoading(false)
    if (error) message.error(error.message)
    else setClasses(data || [])
  }, [])

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    reload()
  }, [reload])

  async function handleDelete(c) {
    const { error } = await deleteClass(c.id)
    if (error) message.error(error.message)
    else { message.success(t('lab3.class.deleted')); reload() }
  }

  const filtered = classes.filter((c) => {
    if (!search) return true
    const q = search.toLowerCase()
    return [c.code, c.name, c.semester].some((x) => (x || '').toLowerCase().includes(q))
  })

  const columns = [
    { title: t('lab3.class.code'), dataIndex: 'code', render: (v) => <Text code>{v}</Text> },
    { title: t('lab3.class.name'), dataIndex: 'name' },
    { title: t('lab3.class.semester'), dataIndex: 'semester', render: (v) => v || '—' },
    { title: t('lab3.class.groupCount'), dataIndex: 'group_count', width: 90, align: 'center' },
    {
      title: t('lab3.class.studentCount'), key: 'n', width: 100, align: 'center',
      render: (_, c) => <Tag color="blue">{c.class_students?.[0]?.count ?? 0}</Tag>,
    },
    {
      title: t('common.actions'), key: 'act', align: 'right',
      render: (_, c) => (
        <Space>
          <Button size="small" type="primary" ghost icon={<TeamOutlined />} onClick={() => setRosterClass(c)}>
            {t('lab3.class.rosterBtn')}
          </Button>
          <Button size="small" icon={<EditOutlined />} onClick={() => { setEditing(c); setFormOpen(true) }}>
            {t('common.edit')}
          </Button>
          <Popconfirm
            title={t('lab3.class.deleteConfirm')}
            okText={t('common.delete')}
            cancelText={t('common.cancel')}
            okButtonProps={{ danger: true }}
            onConfirm={() => handleDelete(c)}
          >
            <Button size="small" danger icon={<DeleteOutlined />} />
          </Popconfirm>
        </Space>
      ),
    },
  ]

  return (
    <Card style={{ borderRadius: 16 }} styles={{ body: { padding: 0 } }}>
      <div style={{ padding: '12px 16px', borderBottom: '1px solid #f0f0f0', display: 'flex', gap: 12, alignItems: 'center', flexWrap: 'wrap' }}>
        <Input
          prefix={<SearchOutlined />}
          placeholder={t('lab3.class.searchPlaceholder')}
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          style={{ width: 280 }}
          allowClear
        />
        <Button icon={<ReloadOutlined />} onClick={reload}>{t('common.refresh')}</Button>
        <Button type="primary" icon={<PlusOutlined />} style={{ marginLeft: 'auto' }}
          onClick={() => { setEditing(null); setFormOpen(true) }}>
          {t('lab3.class.createBtn')}
        </Button>
      </div>
      <Table
        rowKey="id"
        size="small"
        loading={loading}
        columns={columns}
        dataSource={filtered}
        pagination={{ pageSize: 20, hideOnSinglePage: true }}
        scroll={{ x: 'max-content' }}
        locale={{ emptyText: t('lab3.class.empty') }}
      />
      <ClassFormModal
        open={formOpen}
        classRow={editing}
        onClose={() => setFormOpen(false)}
        onSaved={() => { setFormOpen(false); reload() }}
      />
      <RosterDrawer classRow={rosterClass} onClose={() => setRosterClass(null)} onChanged={reload} />
    </Card>
  )
}
