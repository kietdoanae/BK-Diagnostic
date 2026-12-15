import { useState } from 'react'
import { Modal, Upload, Table, Tag, Alert, Space, Typography, Switch, message } from 'antd'
import { InboxOutlined } from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import { parseRosterFile, classifyRosterRows } from '../../services/labV3Roster'
import { upsertStudents } from '../../services/labV3Api'

const { Text } = Typography

const STATUS_COLOR = { new: 'success', update: 'processing', same: 'default', dupFile: 'warning', invalid: 'error' }

export default function RosterImportModal({ open, classRow, existing, onClose, onImported }) {
  const { t } = useTranslation()
  const [rows, setRows] = useState([])
  const [fileName, setFileName] = useState('')
  const [useGroups, setUseGroups] = useState(true)
  const [saving, setSaving] = useState(false)

  function reset() {
    setRows([])
    setFileName('')
  }

  async function handleFile(file) {
    try {
      const parsed = await parseRosterFile(file)
      setRows(classifyRosterRows(parsed, existing))
      setFileName(file.name)
      if (!parsed.length) message.warning(t('lab3.roster.importEmpty'))
    } catch (e) {
      message.error(t('lab3.roster.importReadError', { msg: e.message }))
    }
    return false
  }

  const toWrite = rows.filter((r) => r.status === 'new' || r.status === 'update')
  const hasGroupCol = rows.some((r) => r.group_no)
  const counts = rows.reduce((acc, r) => ({ ...acc, [r.status]: (acc[r.status] || 0) + 1 }), {})

  async function handleOk() {
    if (!toWrite.length) { onClose(); return }
    setSaving(true)
    const payload = toWrite.map((r) => ({
      mssv: r.mssv,
      full_name: r.full_name,
      ...(useGroups && r.group_no && r.group_no <= classRow.group_count ? { group_no: r.group_no } : {}),
    }))
    const { error } = await upsertStudents(classRow.id, payload)
    setSaving(false)
    if (error) { message.error(error.message); return }
    message.success(t('lab3.roster.importDone', { count: payload.length }))
    reset()
    onImported?.()
  }

  const columns = [
    { title: '#', dataIndex: 'row', width: 60 },
    { title: 'MSSV', dataIndex: 'mssv', render: (v) => <Text code>{v || '—'}</Text> },
    {
      title: t('lab3.roster.fullName'), dataIndex: 'full_name',
      render: (v, r) => (
        <span>
          {v || '—'}
          {r.oldName && r.oldName !== v && <Text type="secondary" style={{ fontSize: 12 }}> ({t('lab3.roster.was')}: {r.oldName})</Text>}
        </span>
      ),
    },
    ...(hasGroupCol ? [{ title: t('lab3.common.group'), dataIndex: 'group_no', width: 70 }] : []),
    {
      title: t('common.status'), dataIndex: 'status', width: 150,
      render: (v) => <Tag color={STATUS_COLOR[v]}>{t(`lab3.roster.status.${v}`)}</Tag>,
    },
  ]

  return (
    <Modal
      open={open}
      title={t('lab3.roster.importTitle', { code: classRow?.code })}
      onCancel={() => { reset(); onClose() }}
      onOk={handleOk}
      okText={t('lab3.roster.importBtn', { count: toWrite.length })}
      okButtonProps={{ disabled: !toWrite.length, loading: saving }}
      cancelText={t('common.cancel')}
      width={820}
      destroyOnHidden
    >
      <Space direction="vertical" style={{ width: '100%' }}>
        <Alert type="info" showIcon message={t('lab3.roster.importHint')} />
        <Upload.Dragger
          accept=".xlsx,.xls,.csv"
          maxCount={1}
          showUploadList={false}
          beforeUpload={handleFile}
        >
          <p className="ant-upload-drag-icon"><InboxOutlined /></p>
          <p>{fileName || t('lab3.roster.importDrop')}</p>
        </Upload.Dragger>
        {rows.length > 0 && (
          <>
            <Space wrap>
              {Object.entries(counts).map(([k, v]) => (
                <Tag key={k} color={STATUS_COLOR[k]}>{t(`lab3.roster.status.${k}`)}: {v}</Tag>
              ))}
              {hasGroupCol && (
                <Space size={6}>
                  <Switch size="small" checked={useGroups} onChange={setUseGroups} aria-label="Use groups from file" />
                  <Text>{t('lab3.roster.useGroupCol')}</Text>
                </Space>
              )}
            </Space>
            <Table
              rowKey={(r) => `${r.row}-${r.mssv}`}
              size="small"
              columns={columns}
              dataSource={rows}
              pagination={{ pageSize: 10, size: 'small' }}
            />
          </>
        )}
      </Space>
    </Modal>
  )
}
