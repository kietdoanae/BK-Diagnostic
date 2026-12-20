import { useCallback, useEffect, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { Row, Col, Input, InputNumber, Modal, Form, Tag, Empty, Spin, Button, Dropdown, message } from 'antd'
import { PlusOutlined, SearchOutlined, UserOutlined, ExperimentOutlined, MoreOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import AppLayout from '../components/AppLayout'
import { listClasses, createClass, updateClass, deleteClass, countClassLabs, listSessions } from '../services/labV3Api'
import PageToolbar from '../components/shell/PageToolbar'

export function ClassFormModal({ open, classRow, onClose, onSaved }) {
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
    const { data, error } = isEdit ? await updateClass(classRow.id, payload) : await createClass(payload)
    if (error) {
      message.error(error.code === '23505' ? t('lab3.class.dupCode') : error.message)
      return
    }
    message.success(isEdit ? t('lab3.class.updated') : t('lab3.class.created'))
    onSaved?.(data)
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

/** /classes — every class as a card. Create → lands on the new class to add students. */
export default function ClassesPage() {
  const { t } = useTranslation()
  const navigate = useNavigate()
  const [classes, setClasses] = useState(null)
  const [labCounts, setLabCounts] = useState({})
  const [running, setRunning] = useState({})
  const [search, setSearch] = useState('')
  const [params] = useSearchParams()
  const [formOpen, setFormOpen] = useState(params.get('new') === '1')
  const [editRow, setEditRow] = useState(null)

  const reload = useCallback(async () => {
    const [c, n, s] = await Promise.all([listClasses(), countClassLabs(), listSessions({ status: 'OPEN' })])
    if (c.error) message.error(c.error.message)
    setClasses(c.data || [])
    setLabCounts(n.data || {})
    const r = {}
    for (const x of s.data || []) r[x.class_id] = x.lab?.code
    setRunning(r)
  }, [])

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    reload()
  }, [reload])

  function confirmDelete(c) {
    Modal.confirm({
      title: t('lab3.class.deleteConfirm'),
      okText: t('common.delete'),
      okButtonProps: { danger: true },
      cancelText: t('common.cancel'),
      onOk: async () => {
        const { error } = await deleteClass(c.id)
        if (error) { message.error(error.message); return }
        message.success(t('lab3.class.deleted'))
        reload()
      },
    })
  }

  const q = search.toLowerCase()
  const shown = (classes || []).filter((c) => !q || [c.code, c.name, c.semester].some((x) => (x || '').toLowerCase().includes(q)))

  return (
    <AppLayout>
      <div style={{ maxWidth: 1200, margin: '0 auto', width: '100%' }}>
        {/* Page title is already in the top bar, so only the search box stays here. */}
        <PageToolbar style={{ marginBottom: 16 }} left={
          <Input prefix={<SearchOutlined />} allowClear placeholder={t('lab3.class.searchPlaceholder')}
            value={search} onChange={(e) => setSearch(e.target.value)} style={{ width: 280 }} />
        } />
        {classes === null ? (
          <div style={{ padding: 60, textAlign: 'center' }}><Spin /></div>
        ) : (
          <Row gutter={[14, 14]}>
            <Col xs={24} sm={12} lg={8}>
              <div className="bk-tile is-click bk-tile-new" role="button" tabIndex={0} onClick={() => setFormOpen(true)}>
                <PlusOutlined /> {t('cls.newClass')}
              </div>
            </Col>
            {shown.map((c) => (
              <Col xs={24} sm={12} lg={8} key={c.id}>
                <div className="bk-tile is-click" role="button" tabIndex={0} onClick={() => navigate(`/classes/${c.id}`)}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8 }}>
                    <span className="bk-tile-code">{c.code}</span>
                    <span style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
                      {running[c.id] && <Tag color="processing" bordered={false} style={{ margin: 0 }}>{t('cls.runningLab', { lab: running[c.id] })}</Tag>}
                      {/* Stop clicks/keys here so opening the menu does not open the class. */}
                      <span onClick={(e) => e.stopPropagation()} onKeyDown={(e) => e.stopPropagation()}>
                        <Dropdown
                          trigger={['click']}
                          menu={{
                            items: [
                              { key: 'edit', icon: <EditOutlined />, label: t('cls.editClass') },
                              { key: 'delete', icon: <DeleteOutlined />, label: t('cls.deleteClass'), danger: true },
                            ],
                            onClick: ({ key, domEvent }) => { domEvent.stopPropagation(); key === 'edit' ? setEditRow(c) : confirmDelete(c) },
                          }}
                        >
                          <Button type="text" size="small" icon={<MoreOutlined />} aria-label={t('common.actions')} style={{ marginTop: -4, marginRight: -6 }} />
                        </Dropdown>
                      </span>
                    </span>
                  </div>
                  <div className="bk-tile-title">{c.name}</div>
                  <div className="bk-tile-meta">
                    <span><UserOutlined /> {t('cls.nStudents', { count: c.class_students?.[0]?.count ?? 0 })}</span>
                    <span><ExperimentOutlined /> {t('cls.nLabs', { count: labCounts[c.id] || 0 })}</span>
                    {c.semester && <span>{c.semester}</span>}
                  </div>
                </div>
              </Col>
            ))}
            {!shown.length && search && <Col span={24}><Empty description={t('common.noData')} /></Col>}
          </Row>
        )}
      </div>
      <ClassFormModal
        open={formOpen}
        classRow={null}
        onClose={() => setFormOpen(false)}
        onSaved={(row) => { setFormOpen(false); if (row?.id) navigate(`/classes/${row.id}`); else reload() }}
      />
      <ClassFormModal
        open={!!editRow}
        classRow={editRow}
        onClose={() => setEditRow(null)}
        onSaved={() => { setEditRow(null); reload() }}
      />
    </AppLayout>
  )
}
