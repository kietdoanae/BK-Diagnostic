/**
 * Profile & account tab of the Dashboard (moved from the old DashboardPage, logic unchanged):
 * one-time full name / MSSV update, identity tiles, change password, CAN export history.
 */
import { useState } from 'react'
import { Avatar, Typography, Tag, Row, Col, Form, Input, Button, Alert, Table, Space, Tooltip } from 'antd'
import {
  UserOutlined, CalendarOutlined, SafetyOutlined, MailOutlined, LockOutlined, DownloadOutlined,
  FileTextOutlined, ReloadOutlined, IdcardOutlined, CheckCircleOutlined, ContactsOutlined,
} from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import { useAuth } from '../../hooks/useAuth'
import { supabase } from '../../services/supabase'
import { useMyExports } from '../../hooks/useExports'
import { ShellCard } from '../../components/shell/ShellParts'
import { avatarColor, formatBytes, roleMeta } from '../../components/shell/shellUtils'
import { useFillHeight } from '../../hooks/useFillHeight'

const { Text } = Typography

const STATUS_COLOR = { active: 'success', inactive: 'default', banned: 'error', suspended: 'warning', pending: 'processing' }

// ── Shared one-time update card ───────────────────────────────────────────────
function OnceUpdateCard({ icon, accentColor, title, subtitle, fieldName, inputPlaceholder, inputRules, currentValue, onSave }) {
  const { t } = useTranslation()
  const [msg, setMsg] = useState(null)
  const [loading, setLoading] = useState(false)
  const [form] = Form.useForm()

  async function handleSubmit(values) {
    setMsg(null)
    setLoading(true)
    const err = await onSave(values[fieldName].trim())
    setLoading(false)
    if (err) {
      setMsg({ type: 'error', text: err })
    } else {
      setMsg({ type: 'success', text: t('dashboardPage.updateSuccess') })
      form.resetFields()
    }
  }

  if (currentValue) return null

  return (
    <div
      className="bk-card"
      style={{ borderColor: `${accentColor}66`, borderLeft: `4px solid ${accentColor}`, padding: '16px 18px', marginBottom: 16 }}
    >
      <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 14 }}>
        <span className="bk-card-icon" style={{ background: `${accentColor}1A`, color: accentColor, width: 36, height: 36 }}>{icon}</span>
        <div>
          <Text strong style={{ display: 'block', fontSize: 14.5 }}>{title}</Text>
          <Text type="secondary" style={{ fontSize: 12 }}>{subtitle}</Text>
        </div>
      </div>
      {msg && <Alert title={msg.text} type={msg.type} showIcon style={{ marginBottom: 12 }} />}
      <Form form={form} layout="inline" onFinish={handleSubmit} style={{ rowGap: 8 }}>
        <Form.Item name={fieldName} rules={inputRules} style={{ flex: 1, minWidth: 200 }}>
          {inputPlaceholder}
        </Form.Item>
        <Form.Item style={{ marginInlineEnd: 0 }}>
          <Button type="primary" htmlType="submit" loading={loading} icon={<CheckCircleOutlined />}
            style={{ background: accentColor, borderColor: accentColor }}>
            {t('common.confirm')}
          </Button>
        </Form.Item>
      </Form>
    </div>
  )
}

// ── Export history ────────────────────────────────────────────────────────────
function ExportHistoryCard({ session }) {
  const { t } = useTranslation()
  // Profile forms sit above this card, so the page may scroll; the header still stays fixed over the rows.
  const [fillRef, fillY] = useFillHeight({ min: 320 })
  const userId = session?.user?.id
  const { records, loading, error, reload, getDownloadUrl } = useMyExports(userId)
  const [downloading, setDownloading] = useState({})

  async function handleDownload(storagePath, filename) {
    setDownloading(d => ({ ...d, [storagePath]: true }))
    const url = await getDownloadUrl(storagePath)
    if (url) {
      const a = document.createElement('a')
      a.href = url
      a.download = filename
      a.click()
    }
    setDownloading(d => ({ ...d, [storagePath]: false }))
  }

  const columns = [
    {
      title: t('dashboardPage.export.brandModel'),
      dataIndex: 'display_name',
      key: 'display_name',
      render: v => <Text style={{ fontWeight: 600 }}>{v || '—'}</Text>,
    },
    {
      title: t('dashboardPage.export.filename'),
      dataIndex: 'filename',
      key: 'filename',
      render: v => <span className="bk-mono" style={{ fontSize: 12.5 }}>{v}</span>,
    },
    { title: t('dashboardPage.export.frames'), dataIndex: 'frame_count', key: 'frame_count', align: 'right',
      render: v => <span className="bk-mono">{v != null ? v.toLocaleString() : '—'}</span> },
    { title: t('dashboardPage.export.size'), dataIndex: 'file_size_bytes', key: 'file_size_bytes', align: 'right',
      render: v => <span className="bk-mono">{formatBytes(v)}</span> },
    {
      title: t('dashboardPage.export.time'),
      dataIndex: 'created_at',
      key: 'created_at',
      render: v => <span className="bk-mono" style={{ fontSize: 12 }}>{v ? new Date(v).toLocaleString('vi-VN', { timeZone: 'Asia/Ho_Chi_Minh' }) : '—'}</span>,
    },
    {
      title: '',
      key: 'action',
      align: 'right',
      render: (_, row) => (
        <Button type="primary" size="small" icon={<DownloadOutlined />}
          loading={downloading[row.storage_path]}
          onClick={() => handleDownload(row.storage_path, row.filename)}>
          {t('common.download')}
        </Button>
      ),
    },
  ]

  return (
    <ShellCard
      icon={<FileTextOutlined />}
      title={
        <Space size={8}>
          <span>{t('dashboardPage.export.title')}</span>
          <span className="bk-code-chip">{t('dashboardPage.export.fileCount', { count: records.length })}</span>
        </Space>
      }
      extra={<Button icon={<ReloadOutlined />} size="small" onClick={reload} loading={loading}>{t('common.refresh')}</Button>}
      style={{ marginTop: 16 }}
    >
      {error && <Alert type="error" title={error} style={{ margin: 12 }} />}
      <div ref={fillRef} className="bk-fill">
        <Table dataSource={records} columns={columns} rowKey="id" loading={loading} size="small"
          scroll={{ x: 720, y: fillY }}
          pagination={{ pageSize: 10, showTotal: (n) => t('dashboardPage.export.totalFmt', { count: n }) }}
          locale={{ emptyText: t('dashboardPage.export.empty') }} />
      </div>
    </ShellCard>
  )
}

// ── Reusable info tile ────────────────────────────────────────────────────────
function InfoTile({ icon, label, value, accent, missing = false, missingText = '—', mono = false }) {
  const { t } = useTranslation()
  return (
    <div style={{
      background: missing ? `${accent}0D` : '#F8FAFD',
      border: `1px solid ${missing ? `${accent}66` : '#EDF1F7'}`,
      borderRadius: 6, padding: '12px 14px', display: 'flex', gap: 12, height: '100%',
    }}>
      <span className="bk-card-icon" style={{ background: `${accent}14`, color: accent }}>{icon}</span>
      <div style={{ minWidth: 0 }}>
        <div style={{ fontSize: 10.5, color: '#6B7280', fontWeight: 700, textTransform: 'uppercase', letterSpacing: 0.8 }}>{label}</div>
        <div
          className={mono && !missing ? 'bk-mono' : undefined}
          style={{ fontWeight: 600, fontSize: 14, marginTop: 2, color: missing ? accent : '#111827', overflowWrap: 'anywhere' }}
        >
          {missing
            ? <Tooltip title={t('dashboardPage.scrollUpToUpdate')}><span style={{ cursor: 'help' }}>{missingText}</span></Tooltip>
            : value}
        </div>
      </div>
    </div>
  )
}

export default function ProfilePanel() {
  const { t, i18n } = useTranslation()
  const { session, profile, role } = useAuth()
  const [pwMsg, setPwMsg] = useState(null)
  const [pwLoading, setPwLoading] = useState(false)
  const [form] = Form.useForm()

  // Local state for mssv + full_name (synced from profile after save)
  const [mssv, setMssv] = useState(null)
  const [fullName, setFullName] = useState(null)

  const displayMssv = mssv ?? profile?.mssv ?? null
  const displayFull = fullName ?? profile?.full_name ?? null

  const lang = (i18n.language || 'vi').slice(0, 2)
  const username = profile?.username ?? session?.user?.email?.split('@')[0] ?? 'User'
  const email    = session?.user?.email ?? '—'
  const joined   = profile?.created_at
    ? new Date(profile.created_at).toLocaleDateString(lang === 'en' ? 'en-US' : 'vi-VN', { year: 'numeric', month: 'long', day: 'numeric' })
    : '—'
  const status   = profile?.status ?? 'active'
  const initial  = username[0]?.toUpperCase() ?? 'U'
  const meta     = roleMeta(role)

  async function reloadField(field, setter) {
    const { data } = await supabase.from('profiles').select(field).eq('id', session?.user?.id).maybeSingle()
    if (data?.[field]) setter(data[field])
  }

  // SECURITY DEFINER RPC — bypasses RLS
  async function saveMssv(value) {
    const { error } = await supabase.rpc('update_profile_fields', { p_mssv: value })
    if (error) return error.message.includes('MSSV cannot be changed') ? t('dashboardPage.errMssvLocked') : error.message
    await reloadField('mssv', setMssv)
    return null
  }

  async function saveFullName(value) {
    const { error } = await supabase.rpc('update_profile_fields', { p_full_name: value })
    if (error) return error.message.includes('Full name cannot be changed') ? t('dashboardPage.errFullNameLocked') : error.message
    await reloadField('full_name', setFullName)
    return null
  }

  async function handleChangePassword({ current, newPw }) {
    setPwMsg(null)
    setPwLoading(true)
    const { error: reAuthErr } = await supabase.auth.signInWithPassword({ email, password: current })
    if (reAuthErr) { setPwLoading(false); setPwMsg({ type: 'error', text: t('dashboard.errCurrentPassword') }); return }
    const { error } = await supabase.auth.updateUser({ password: newPw })
    setPwLoading(false)
    if (error) setPwMsg({ type: 'error', text: error.message })
    else { setPwMsg({ type: 'success', text: t('dashboard.passwordChanged') }); form.resetFields() }
  }

  return (
    <div>
      <OnceUpdateCard
        icon={<ContactsOutlined />}
        accentColor="#059669"
        title={t('dashboard.fullNameUpdate')}
        subtitle={t('dashboard.fullNameSubtitle')}
        fieldName="full_name"
        inputPlaceholder={<Input prefix={<ContactsOutlined style={{ color: '#059669' }} />} placeholder={t('dashboard.fullNamePlaceholder')} />}
        inputRules={[
          { required: true, message: t('dashboardPage.errFullNameRequired') },
          { min: 3, message: t('dashboardPage.errFullNameMin') },
        ]}
        currentValue={displayFull}
        onSave={saveFullName}
      />

      <OnceUpdateCard
        icon={<IdcardOutlined />}
        accentColor="#d97706"
        title={t('dashboard.updateMssv')}
        subtitle={t('dashboard.updateMssvSubtitle')}
        fieldName="mssv"
        inputPlaceholder={<Input prefix={<IdcardOutlined style={{ color: '#d97706' }} />} placeholder={t('dashboard.mssvPlaceholder')} maxLength={7} />}
        inputRules={[
          { required: true, message: t('dashboard.mssvErrRequired') },
          { pattern: /^\d{7}$/, message: t('dashboard.mssvErrPattern') },
        ]}
        currentValue={displayMssv}
        onSave={saveMssv}
      />

      <Row gutter={[16, 16]}>
        {/* Identity card */}
        <Col xs={24} xl={10}>
          <div className="bk-card" style={{ overflow: 'hidden', height: '100%' }}>
            <div className="bk-hero" style={{ borderRadius: 0, margin: 0, boxShadow: 'none', padding: '22px 22px 20px' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 16 }}>
                <Avatar size={72} style={{
                  background: avatarColor(username), fontWeight: 900, fontSize: 30, flexShrink: 0,
                  border: '3px solid rgba(255,255,255,0.9)', boxShadow: '0 0 0 4px rgba(0,176,255,0.25), 0 8px 20px rgba(0,0,0,0.25)',
                }}>
                  {initial}
                </Avatar>
                <div style={{ minWidth: 0 }}>
                  <div style={{ fontSize: 19, fontWeight: 800, color: '#111827', lineHeight: 1.25, overflowWrap: 'anywhere' }}>{displayFull ?? username}</div>
                  <div className="bk-mono" style={{ color: '#4B5563', fontSize: 12, marginTop: 2 }}>@{username}</div>
                  <Space size={6} style={{ marginTop: 8 }} wrap>
                    <span className="bk-role-badge" style={{ background: 'rgba(255,255,255,0.14)', color: '#fff', margin: 0 }}>
                      <meta.Icon /> {t(meta.labelKey)}
                    </span>
                    <Tag color={STATUS_COLOR[status]} style={{ margin: 0, fontWeight: 600, fontSize: 11 }}>
                      {status.charAt(0).toUpperCase() + status.slice(1)}
                    </Tag>
                  </Space>
                </div>
              </div>
            </div>
            <div style={{ padding: 18 }}>
              <div className="bk-section-label">{t('dashboard.section.identity')}</div>
              <Row gutter={[10, 10]}>
                <Col xs={24}>
                  <InfoTile icon={<ContactsOutlined />} accent="#059669" label={t('dashboard.field.fullName')}
                    value={displayFull} missing={!displayFull} missingText={`${t('dashboard.missing')} ⚠`} />
                </Col>
                <Col xs={24} sm={12}>
                  <InfoTile icon={<IdcardOutlined />} accent="#d97706" label={t('dashboard.field.mssv')} mono
                    value={displayMssv} missing={!displayMssv} missingText={`${t('dashboard.missing')} ⚠`} />
                </Col>
                <Col xs={24} sm={12}>
                  <InfoTile icon={<UserOutlined />} accent="#1565C0" label={t('dashboard.field.username')} value={username} mono />
                </Col>
              </Row>
              <div className="bk-section-label" style={{ marginTop: 16 }}>{t('dashboard.section.account')}</div>
              <Row gutter={[10, 10]}>
                <Col xs={24}>
                  <InfoTile icon={<MailOutlined />} accent="#0284c7" label={t('dashboard.field.email')} value={email} mono />
                </Col>
                <Col xs={24} sm={12}>
                  <InfoTile icon={<CalendarOutlined />} accent="#059669" label={t('dashboard.field.joined')} value={joined} />
                </Col>
                <Col xs={24} sm={12}>
                  <InfoTile icon={<SafetyOutlined />} accent="#7c3aed" label={t('dashboard.field.status')}
                    value={status.charAt(0).toUpperCase() + status.slice(1)} />
                </Col>
              </Row>
            </div>
          </div>
        </Col>

        {/* Change password */}
        <Col xs={24} xl={14}>
          <ShellCard
            icon={<LockOutlined />}
            title={
              <div style={{ lineHeight: 1.25 }}>
                <div>{t('dashboard.changePassword')}</div>
                <div style={{ fontSize: 12, fontWeight: 400, color: '#374151' }}>{t('dashboard.changePasswordDesc')}</div>
              </div>
            }
            style={{ height: '100%' }}
            bodyStyle={{ padding: 18 }}
          >
            {pwMsg && <Alert title={pwMsg.text} type={pwMsg.type} showIcon style={{ marginBottom: 16 }} />}
            <Form form={form} layout="vertical" onFinish={handleChangePassword} requiredMark={false}>
              <Form.Item label={t('auth.currentPassword')} name="current" rules={[{ required: true, message: t('common.required') }]}>
                <Input.Password prefix={<LockOutlined style={{ color: '#6B7280' }} />} placeholder={t('dashboardPage.currentPwPlaceholder')} />
              </Form.Item>
              <Row gutter={12}>
                <Col xs={24} md={12}>
                  <Form.Item label={t('auth.newPassword')} name="newPw" rules={[{ required: true, min: 6, message: t('auth.errShort') }]}>
                    <Input.Password placeholder={t('dashboardPage.newPwPlaceholder')} />
                  </Form.Item>
                </Col>
                <Col xs={24} md={12}>
                  <Form.Item label={t('auth.confirmNewPassword')} name="confirmPw"
                    rules={[{ required: true, message: t('common.required') },
                      ({ getFieldValue }) => ({ validator(_, v) { return !v || getFieldValue('newPw') === v ? Promise.resolve() : Promise.reject(t('auth.errMismatch')) } })]}>
                    <Input.Password placeholder={t('dashboardPage.confirmPwPlaceholder')} />
                  </Form.Item>
                </Col>
              </Row>
              <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
                <Button type="primary" htmlType="submit" loading={pwLoading} icon={<CheckCircleOutlined />} style={{ minWidth: 180, height: 40 }}>
                  {t('dashboard.btnUpdate')}
                </Button>
              </div>
            </Form>
          </ShellCard>
        </Col>
      </Row>

      <ExportHistoryCard session={session} />
    </div>
  )
}
