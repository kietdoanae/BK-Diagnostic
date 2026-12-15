import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  Table, Button, Space, Select, Input, Tag, Popconfirm, Dropdown, Typography, Modal, Form, InputNumber, Empty, message,
} from 'antd'
import { UploadOutlined, PlusOutlined, DeleteOutlined, ThunderboltOutlined, SearchOutlined } from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import {
  listStudents, upsertStudents, updateStudent, deleteStudent, saveGroupAssignments,
} from '../../services/labV3Api'
import { autoAssignGroups, groupSizes } from '../../services/labV3Roster'
import RosterImportModal from './RosterImportModal'
import { useFillHeight } from '../../hooks/useFillHeight'
import PageToolbar from '../shell/PageToolbar'

const { Text } = Typography

/** Class → Students: add one, import Excel, split into groups. */
export default function RosterPanel({ classRow, onChanged }) {
  const { t } = useTranslation()
  const [fillRef, fillY] = useFillHeight()
  const [students, setStudents] = useState([])
  const [loading, setLoading] = useState(false)
  const [search, setSearch] = useState('')
  const [importOpen, setImportOpen] = useState(false)
  const [addOpen, setAddOpen] = useState(false)
  const [addForm] = Form.useForm()
  const groupCount = classRow?.group_count || 1

  const reload = useCallback(async () => {
    setLoading(true)
    const { data, error } = await listStudents(classRow.id)
    setLoading(false)
    if (error) message.error(error.message)
    else setStudents(data || [])
  }, [classRow.id])

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    reload()
  }, [reload])

  const { sizes, unassigned } = useMemo(() => groupSizes(students, groupCount), [students, groupCount])

  async function changeGroup(id, groupNo) {
    const prev = students
    setStudents((list) => list.map((s) => (s.id === id ? { ...s, group_no: groupNo } : s)))
    const { error } = await updateStudent(id, { group_no: groupNo })
    if (error) { message.error(error.message); setStudents(prev) }
  }

  async function handleDelete(id) {
    const { error } = await deleteStudent(id)
    if (error) message.error(error.message)
    else { reload(); onChanged?.() }
  }

  function handleAuto(mode) {
    Modal.confirm({
      title: t('lab3.roster.autoConfirmTitle'),
      content: t('lab3.roster.autoConfirmBody', { n: students.length, g: groupCount }),
      okText: t('lab3.roster.autoBtn'),
      cancelText: t('common.cancel'),
      onOk: async () => {
        const { error } = await saveGroupAssignments(autoAssignGroups(students, groupCount, mode))
        if (error) { message.error(error.message); return }
        message.success(t('lab3.roster.autoDone'))
        reload()
      },
    })
  }

  async function handleAdd() {
    const v = await addForm.validateFields()
    const { error } = await upsertStudents(classRow.id, [{ mssv: v.mssv, full_name: v.full_name, group_no: v.group_no ?? null }])
    if (error) { message.error(error.message); return }
    message.success(t('cls.studentAdded', { name: v.full_name }))
    addForm.resetFields()
    reload()
    onChanged?.()
  }

  const groupOptions = [
    { value: 0, label: '—' },
    ...Array.from({ length: groupCount }, (_, i) => ({ value: i + 1, label: t('lab3.common.groupN', { n: i + 1 }) })),
  ]

  const q = search.toLowerCase()
  const filtered = students.filter((s) => !q || s.mssv.toLowerCase().includes(q) || s.full_name.toLowerCase().includes(q))

  const columns = [
    { title: t('cls.studentId'), dataIndex: 'mssv', width: 130, sorter: (a, b) => a.mssv.localeCompare(b.mssv) },
    { title: t('lab3.roster.fullName'), dataIndex: 'full_name', sorter: (a, b) => a.full_name.localeCompare(b.full_name, 'vi') },
    {
      title: t('lab3.common.group'), dataIndex: 'group_no', width: 130,
      sorter: (a, b) => (a.group_no || 99) - (b.group_no || 99),
      render: (v, r) => (
        <Select aria-label={`Group, ${r.full_name || r.mssv || ''}`} size="small" variant="borderless" style={{ width: 110 }}
          value={v && v <= groupCount ? v : 0} options={groupOptions} onChange={(g) => changeGroup(r.id, g || null)} />
      ),
    },
    {
      title: '', key: 'act', width: 48, align: 'right',
      render: (_, r) => (
        <Popconfirm title={t('lab3.roster.deleteConfirm')} okText={t('common.delete')} cancelText={t('common.cancel')}
          okButtonProps={{ danger: true }} onConfirm={() => handleDelete(r.id)}>
          <Button size="small" type="text" icon={<DeleteOutlined />} style={{ color: '#6B7280' }} />
        </Popconfirm>
      ),
    },
  ]

  return (
    <div>
      <PageToolbar
        left={
          <Input prefix={<SearchOutlined />} allowClear placeholder={t('lab3.roster.searchPlaceholder')}
            value={search} onChange={(e) => setSearch(e.target.value)} style={{ width: 240 }} />
        }
        right={<>
        <Dropdown
          disabled={!students.length}
          menu={{
            items: [
              { key: 'random', label: t('lab3.roster.autoRandom') },
              { key: 'alpha', label: t('lab3.roster.autoAlpha') },
            ],
            onClick: ({ key }) => handleAuto(key),
          }}
        >
          <Button icon={<ThunderboltOutlined />}>{t('cls.splitGroups')}</Button>
        </Dropdown>
        <Button icon={<UploadOutlined />} onClick={() => setImportOpen(true)}>{t('cls.importExcel')}</Button>
        <Button type="primary" icon={<PlusOutlined />} onClick={() => setAddOpen(true)}>{t('cls.addStudent')}</Button>
        </>}
      />

      {students.length > 0 && (
        <div style={{ marginBottom: 10, display: 'flex', gap: 6, flexWrap: 'wrap', alignItems: 'center' }}>
          <Text type="secondary">{t('lab3.roster.totalFmt', { count: students.length })} ·</Text>
          {Object.entries(sizes).map(([g, n]) => <Tag key={g} bordered={false}>{t('lab3.common.groupN', { n: g })}: {n}</Tag>)}
          {unassigned > 0 && <Tag bordered={false} color="warning">{t('lab3.roster.unassigned')}: {unassigned}</Tag>}
        </div>
      )}

      <div ref={fillRef} className="bk-fill">
        <Table
          rowKey="id"
          size="middle"
          loading={loading}
          columns={columns}
          dataSource={filtered}
          pagination={{ pageSize: 10, hideOnSinglePage: true }}
          scroll={{ y: fillY }}
          locale={{ emptyText: <Empty description={t('cls.noStudents')} /> }}
        />
      </div>

      <RosterImportModal
        open={importOpen}
        classRow={classRow}
        existing={students}
        onClose={() => setImportOpen(false)}
        onImported={() => { setImportOpen(false); reload(); onChanged?.() }}
      />

      <Modal
        open={addOpen}
        title={t('cls.addStudent')}
        onCancel={() => setAddOpen(false)}
        footer={[
          <Button key="c" onClick={() => setAddOpen(false)}>{t('common.close')}</Button>,
          <Button key="a" type="primary" onClick={handleAdd}>{t('cls.addAndNext')}</Button>,
        ]}
        destroyOnHidden
      >
        <Form form={addForm} layout="vertical" onFinish={handleAdd}>
          <Form.Item name="mssv" label={t('cls.studentId')} rules={[{ required: true, whitespace: true }]}>
            <Input autoFocus />
          </Form.Item>
          <Form.Item name="full_name" label={t('lab3.roster.fullName')} rules={[{ required: true, whitespace: true }]}>
            <Input onPressEnter={handleAdd} />
          </Form.Item>
          <Form.Item name="group_no" label={t('lab3.common.group')}>
            <InputNumber min={1} max={groupCount} style={{ width: 120 }} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
