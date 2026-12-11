import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  Drawer, Table, Button, Space, Select, Input, Tag, Popconfirm, Segmented, Dropdown,
  Typography, Modal, Form, InputNumber, Card, Empty, message,
} from 'antd'
import {
  UploadOutlined, PlusOutlined, DeleteOutlined, ThunderboltOutlined, SearchOutlined, HolderOutlined,
} from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import {
  listStudents, upsertStudents, updateStudent, deleteStudent, saveGroupAssignments,
} from '../../services/labV3Api'
import { autoAssignGroups, groupSizes } from '../../services/labV3Roster'
import RosterImportModal from './RosterImportModal'

const { Text } = Typography

function GroupBoard({ students, groupCount, onMove }) {
  const { t } = useTranslation()
  const [over, setOver] = useState(null)
  const cols = [...Array.from({ length: groupCount }, (_, i) => i + 1), null]
  return (
    <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(220px, 1fr))', gap: 12 }}>
      {cols.map((g) => {
        const members = students.filter((s) => (g === null ? !s.group_no || s.group_no > groupCount : s.group_no === g))
        if (g === null && !members.length) return null
        const key = g ?? 'none'
        return (
          <Card
            key={key}
            size="small"
            title={g === null ? t('lab3.roster.unassigned') : t('lab3.common.groupN', { n: g })}
            extra={<Tag>{members.length}</Tag>}
            style={{
              borderRadius: 12,
              borderColor: over === key ? '#1565C0' : undefined,
              background: over === key ? '#E3F2FD' : undefined,
            }}
            styles={{ body: { minHeight: 80, padding: 8 } }}
            onDragOver={(e) => { e.preventDefault(); setOver(key) }}
            onDragLeave={() => setOver(null)}
            onDrop={(e) => {
              e.preventDefault()
              setOver(null)
              const id = e.dataTransfer.getData('text/plain')
              if (id) onMove(id, g)
            }}
          >
            {members.map((s) => (
              <div
                key={s.id}
                draggable
                onDragStart={(e) => e.dataTransfer.setData('text/plain', s.id)}
                style={{
                  padding: '4px 8px', marginBottom: 4, borderRadius: 6, background: '#fff',
                  border: '1px solid #e5e7eb', cursor: 'grab', fontSize: 13,
                }}
              >
                <HolderOutlined style={{ color: '#9ca3af', marginRight: 6 }} />
                {s.full_name} <Text type="secondary" style={{ fontSize: 11 }}>{s.mssv}</Text>
              </div>
            ))}
          </Card>
        )
      })}
    </div>
  )
}

export default function RosterDrawer({ classRow, onClose, onChanged }) {
  const { t } = useTranslation()
  const [students, setStudents] = useState([])
  const [loading, setLoading] = useState(false)
  const [view, setView] = useState('table')
  const [search, setSearch] = useState('')
  const [importOpen, setImportOpen] = useState(false)
  const [addOpen, setAddOpen] = useState(false)
  const [addForm] = Form.useForm()
  const groupCount = classRow?.group_count || 1

  const reload = useCallback(async () => {
    if (!classRow) return
    setLoading(true)
    const { data, error } = await listStudents(classRow.id)
    setLoading(false)
    if (error) message.error(error.message)
    else setStudents(data || [])
  }, [classRow])

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    reload()
  }, [reload])

  const { sizes, unassigned } = useMemo(() => groupSizes(students, groupCount), [students, groupCount])

  async function changeGroup(id, groupNo) {
    const prev = students
    setStudents((list) => list.map((s) => (s.id === id ? { ...s, group_no: groupNo } : s)))
    const { error } = await updateStudent(id, { group_no: groupNo })
    if (error) { message.error(error.message); setStudents(prev) } else onChanged?.()
  }

  async function handleDelete(id) {
    const { error } = await deleteStudent(id)
    if (error) message.error(error.message)
    else { reload(); onChanged?.() }
  }

  function handleAuto(mode) {
    if (!students.length) return
    Modal.confirm({
      title: t('lab3.roster.autoConfirmTitle'),
      content: t('lab3.roster.autoConfirmBody', { n: students.length, g: groupCount }),
      okText: t('lab3.roster.autoBtn'),
      cancelText: t('common.cancel'),
      onOk: async () => {
        const next = autoAssignGroups(students, groupCount, mode)
        const { error } = await saveGroupAssignments(next)
        if (error) { message.error(error.message); return }
        message.success(t('lab3.roster.autoDone'))
        reload()
        onChanged?.()
      },
    })
  }

  async function handleAdd() {
    const v = await addForm.validateFields()
    const { error } = await upsertStudents(classRow.id, [{ mssv: v.mssv, full_name: v.full_name, group_no: v.group_no ?? null }])
    if (error) { message.error(error.message); return }
    setAddOpen(false)
    addForm.resetFields()
    reload()
    onChanged?.()
  }

  const groupOptions = [
    { value: 0, label: '—' },
    ...Array.from({ length: groupCount }, (_, i) => ({ value: i + 1, label: t('lab3.common.groupN', { n: i + 1 }) })),
  ]

  const filtered = students.filter((s) => {
    if (!search) return true
    const q = search.toLowerCase()
    return s.mssv.toLowerCase().includes(q) || s.full_name.toLowerCase().includes(q)
  })

  const columns = [
    { title: '#', key: 'idx', width: 50, render: (_, __, i) => i + 1 },
    { title: 'MSSV', dataIndex: 'mssv', sorter: (a, b) => a.mssv.localeCompare(b.mssv), render: (v) => <Text code>{v}</Text> },
    { title: t('lab3.roster.fullName'), dataIndex: 'full_name', sorter: (a, b) => a.full_name.localeCompare(b.full_name, 'vi') },
    {
      title: t('lab3.common.group'), dataIndex: 'group_no', width: 140,
      sorter: (a, b) => (a.group_no || 99) - (b.group_no || 99),
      render: (v, r) => (
        <Select
          size="small"
          style={{ width: 110 }}
          value={v && v <= groupCount ? v : 0}
          options={groupOptions}
          onChange={(g) => changeGroup(r.id, g || null)}
        />
      ),
    },
    {
      title: '', key: 'act', width: 50, align: 'right',
      render: (_, r) => (
        <Popconfirm title={t('lab3.roster.deleteConfirm')} okText={t('common.delete')} cancelText={t('common.cancel')}
          okButtonProps={{ danger: true }} onConfirm={() => handleDelete(r.id)}>
          <Button size="small" danger type="text" icon={<DeleteOutlined />} />
        </Popconfirm>
      ),
    },
  ]

  return (
    <Drawer
      open={!!classRow}
      onClose={onClose}
      width={980}
      destroyOnHidden
      title={classRow ? `${t('lab3.roster.title')}: ${classRow.code} — ${classRow.name}` : ''}
    >
      {classRow && (
        <Space direction="vertical" size={12} style={{ width: '100%' }}>
          <Space wrap>
            <Button icon={<UploadOutlined />} onClick={() => setImportOpen(true)}>{t('lab3.roster.importBtnOpen')}</Button>
            <Button icon={<PlusOutlined />} onClick={() => setAddOpen(true)}>{t('lab3.roster.addBtn')}</Button>
            <Dropdown
              menu={{
                items: [
                  { key: 'random', label: t('lab3.roster.autoRandom') },
                  { key: 'alpha', label: t('lab3.roster.autoAlpha') },
                ],
                onClick: ({ key }) => handleAuto(key),
              }}
            >
              <Button type="primary" icon={<ThunderboltOutlined />} disabled={!students.length}>
                {t('lab3.roster.autoBtn')}
              </Button>
            </Dropdown>
            <Segmented
              value={view}
              onChange={setView}
              options={[
                { value: 'table', label: t('lab3.roster.viewTable') },
                { value: 'board', label: t('lab3.roster.viewBoard') },
              ]}
            />
          </Space>

          <Space wrap size={[6, 6]}>
            <Text type="secondary">{t('lab3.roster.totalFmt', { count: students.length })} ·</Text>
            {Object.entries(sizes).map(([g, n]) => (
              <Tag key={g} color="blue">{t('lab3.common.groupN', { n: g })}: {n}</Tag>
            ))}
            {unassigned > 0 && <Tag color="warning">{t('lab3.roster.unassigned')}: {unassigned}</Tag>}
          </Space>

          {view === 'table' ? (
            <>
              <Input
                prefix={<SearchOutlined />}
                allowClear
                placeholder={t('lab3.roster.searchPlaceholder')}
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                style={{ width: 280 }}
              />
              <Table
                rowKey="id"
                size="small"
                loading={loading}
                columns={columns}
                dataSource={filtered}
                pagination={{ pageSize: 50, hideOnSinglePage: true }}
                locale={{ emptyText: <Empty description={t('lab3.roster.empty')} /> }}
              />
            </>
          ) : (
            <>
              <Text type="secondary">{t('lab3.roster.dragHint')}</Text>
              <GroupBoard students={students} groupCount={groupCount} onMove={changeGroup} />
            </>
          )}
        </Space>
      )}

      <RosterImportModal
        open={importOpen}
        classRow={classRow}
        existing={students}
        onClose={() => setImportOpen(false)}
        onImported={() => { setImportOpen(false); reload(); onChanged?.() }}
      />

      <Modal
        open={addOpen}
        title={t('lab3.roster.addBtn')}
        onCancel={() => setAddOpen(false)}
        onOk={handleAdd}
        okText={t('common.save')}
        cancelText={t('common.cancel')}
        destroyOnHidden
      >
        <Form form={addForm} layout="vertical">
          <Form.Item name="mssv" label="MSSV" rules={[{ required: true, whitespace: true }]}>
            <Input />
          </Form.Item>
          <Form.Item name="full_name" label={t('lab3.roster.fullName')} rules={[{ required: true, whitespace: true }]}>
            <Input />
          </Form.Item>
          <Form.Item name="group_no" label={t('lab3.common.group')}>
            <InputNumber min={1} max={groupCount} style={{ width: 120 }} />
          </Form.Item>
        </Form>
      </Modal>
    </Drawer>
  )
}
