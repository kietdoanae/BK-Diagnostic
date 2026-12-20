import { useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'
import {
  Alert, Button, Card, Col, DatePicker, Drawer, Dropdown, Empty, Input, Progress, Row, Select, Space,
  Spin, Statistic, Switch, Table, Tag, Timeline, Tooltip, Typography, message,
} from 'antd'
import {
  DownloadOutlined, ReloadOutlined, FieldTimeOutlined, ClearOutlined, BugOutlined,
  TeamOutlined, ThunderboltOutlined, WarningOutlined, DownOutlined, SearchOutlined,
} from '@ant-design/icons'
import { useActivityLogs, fetchAllForExport, fetchSessionTimeline } from '../../hooks/useActivityLogs'
import { logEvent } from '../../services/activityLog'
import { useFillHeight } from '../../hooks/useFillHeight'
import PageToolbar from '../../components/shell/PageToolbar'

const { Text } = Typography
const { RangePicker } = DatePicker

const LEVEL_COLOR = { DEBUG: 'default', INFO: 'blue', WARN: 'orange', ERROR: 'red' }
const LEVEL_DOT = { DEBUG: 'gray', INFO: 'blue', WARN: 'orange', ERROR: 'red' }
const CATEGORY_COLOR = {
  auth: 'green', nav: 'default', diagnostic: 'cyan', active_test: 'purple', raw_monitor: 'geekblue',
  obd: 'gold', lab: 'magenta', settings: 'lime', usb: 'volcano', system: 'red', admin: 'purple', other: 'default',
}
const EXPORT_CAP = 50000

function fmtTime(v, withMs = false) {
  if (!v) return '—'
  const d = new Date(v.endsWith?.('Z') || v.includes?.('+') ? v : v + 'Z')
  const s = d.toLocaleString('vi-VN', {
    timeZone: 'Asia/Ho_Chi_Minh', hour12: false, year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', second: '2-digit',
  })
  return withMs ? `${s}.${String(d.getMilliseconds()).padStart(3, '0')}` : s
}

function shortJson(v, max = 140) {
  if (!v || (typeof v === 'object' && Object.keys(v).length === 0)) return ''
  const s = JSON.stringify(v)
  return s.length > max ? s.slice(0, max) + '…' : s
}

function csvCell(v) {
  if (v == null) return ''
  const s = typeof v === 'object' ? JSON.stringify(v) : String(v)
  return /[",\n\r]/.test(s) ? `"${s.replace(/"/g, '""')}"` : s
}

const EXPORT_COLS = ['id', 'created_at', 'client_ts', 'level', 'category', 'action', 'username', 'user_id',
  'platform', 'screen', 'app_session_id', 'details', 'device', 'error']

async function downloadXlsx(rows, filename) {
  const XLSX = await import('xlsx')
  const cell = v => {
    if (v == null) return ''
    const s = typeof v === 'object' ? JSON.stringify(v) : v
    return typeof s === 'string' ? s.slice(0, 32000) : s   // giới hạn ô Excel 32 767 ký tự
  }
  const data = rows.map(r => Object.fromEntries(EXPORT_COLS.map(c => [c, cell(r[c])])))
  const ws = XLSX.utils.json_to_sheet(data, { header: EXPORT_COLS })
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, 'activity_logs')
  XLSX.writeFile(wb, filename)
}

function downloadCsv(rows, filename) {
  const cols = EXPORT_COLS
  const body = rows.map(r => cols.map(c => csvCell(r[c])).join(','))
  // BOM để Excel mở đúng UTF-8 (tiếng Việt)
  const blob = new Blob(['﻿' + [cols.join(','), ...body].join('\r\n')], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  a.click()
  setTimeout(() => URL.revokeObjectURL(url), 2000)
}

function JsonBlock({ title, value }) {
  if (value == null || (typeof value === 'object' && Object.keys(value).length === 0)) return null
  return (
    <div style={{ marginBottom: 12 }}>
      <Text strong style={{ fontSize: 12 }}>{title}</Text>
      <pre style={{ background: '#F3F6FB', border: '1px solid #e5e7eb', borderRadius: 8, padding: 10, fontSize: 12, maxHeight: 320, overflow: 'auto', margin: '4px 0 0', whiteSpace: 'pre-wrap', wordBreak: 'break-word' }}>
        {typeof value === 'string' ? value : JSON.stringify(value, null, 2)}
      </pre>
    </div>
  )
}

function RowDetail({ row, t }) {
  return (
    <div style={{ padding: '4px 8px' }}>
      <Space size={24} wrap style={{ marginBottom: 8, fontSize: 12 }}>
        <span><Text type="secondary">{t('activityLog.colServerTime')}:</Text> {fmtTime(row.created_at, true)}</span>
        <span><Text type="secondary">{t('activityLog.colClientTime')}:</Text> {fmtTime(row.client_ts, true)}</span>
        <span><Text type="secondary">{t('activityLog.colScreen')}:</Text> <Text code>{row.screen || '—'}</Text></span>
        <span><Text type="secondary">user_id:</Text> <Text code copyable>{row.user_id || '—'}</Text></span>
      </Space>
      <Row gutter={16}>
        <Col xs={24} lg={12}><JsonBlock title={t('activityLog.details')} value={row.details} /></Col>
        <Col xs={24} lg={12}><JsonBlock title={t('activityLog.device')} value={row.device} /></Col>
      </Row>
      <JsonBlock title={t('activityLog.errorStack')} value={row.error} />
    </div>
  )
}

function MiniBars({ data, t }) {
  if (!data?.length) return <Text type="secondary" style={{ fontSize: 12 }}>{t('activityLog.noData')}</Text>
  const max = Math.max(...data.map(d => d.count), 1)
  return (
    <div style={{ display: 'flex', alignItems: 'flex-end', gap: 3, height: 64 }}>
      {data.map(d => (
        <Tooltip key={d.day} title={`${d.day}: ${d.count} ${t('activityLog.events')} · ${d.errors} ERROR · ${d.users} user`}>
          <div style={{ flex: 1, minWidth: 4, display: 'flex', flexDirection: 'column', justifyContent: 'flex-end', height: '100%' }}>
            <div style={{ height: `${Math.max(2, (d.errors / max) * 60)}px`, background: d.errors ? '#ef4444' : 'transparent', borderRadius: '2px 2px 0 0' }} />
            <div style={{ height: `${Math.max(2, ((d.count - d.errors) / max) * 60)}px`, background: '#3b82f6', borderRadius: d.errors ? 0 : '2px 2px 0 0' }} />
          </div>
        </Tooltip>
      ))}
    </div>
  )
}

function StatsHeader({ stats, t, onCategory }) {
  if (!stats) return null
  const cats = stats.by_category ?? []
  const totalRange = stats.range_total || 1
  return (
    <Row gutter={[12, 12]} style={{ marginBottom: 16 }}>
      <Col xs={12} md={6}>
        <Card size="small" style={{ borderRadius: 6 }}>
          <Statistic title={t('activityLog.statToday')} value={stats.events_today ?? 0} prefix={<ThunderboltOutlined />} />
        </Card>
      </Col>
      <Col xs={12} md={6}>
        <Card size="small" style={{ borderRadius: 6 }}>
          <Statistic title={t('activityLog.statErrors24h')} value={stats.errors_24h ?? 0}
            styles={{ content: { color: stats.errors_24h ? '#dc2626' : undefined } }} prefix={<BugOutlined />}
            suffix={<Text type="secondary" style={{ fontSize: 12 }}>· {stats.warnings_24h ?? 0} WARN · {stats.crashes_7d ?? 0} crash/7d</Text>} />
        </Card>
      </Col>
      <Col xs={12} md={6}>
        <Card size="small" style={{ borderRadius: 6 }}>
          <Statistic title={t('activityLog.statActiveUsers')} value={stats.active_users_7d ?? 0} prefix={<TeamOutlined />}
            suffix={<Text type="secondary" style={{ fontSize: 12 }}>· {stats.active_users_today ?? 0} {t('activityLog.today')}</Text>} />
        </Card>
      </Col>
      <Col xs={12} md={6}>
        <Card size="small" style={{ borderRadius: 6 }}>
          <Statistic title={t('activityLog.statRangeTotal')} value={stats.range_total ?? 0} prefix={<FieldTimeOutlined />}
            suffix={<Text type="secondary" style={{ fontSize: 12 }}>· {stats.range_users ?? 0} user</Text>} />
        </Card>
      </Col>
      <Col xs={24} md={12}>
        <Card size="small" style={{ borderRadius: 6 }} title={<Text style={{ fontSize: 13 }}>{t('activityLog.topCategories')}</Text>}>
          {cats.length === 0 && <Text type="secondary" style={{ fontSize: 12 }}>{t('activityLog.noData')}</Text>}
          {cats.slice(0, 6).map(c => (
            <div key={c.category} style={{ display: 'flex', alignItems: 'center', gap: 8, cursor: 'pointer' }} onClick={() => onCategory(c.category)}>
              <Tag color={CATEGORY_COLOR[c.category] || 'default'} style={{ width: 96, textAlign: 'center', margin: 0 }}>{c.category}</Tag>
              <Progress aria-label={c.category} percent={Math.round((c.count / totalRange) * 100)} size="small" style={{ flex: 1, margin: 0 }}
                format={() => c.count} />
            </div>
          ))}
        </Card>
      </Col>
      <Col xs={24} md={12}>
        <Card size="small" style={{ borderRadius: 6 }} title={<Text style={{ fontSize: 13 }}>{t('activityLog.perDay')}</Text>}
          extra={<Space size={4} wrap>{(stats.top_actions ?? []).slice(0, 3).map(a => <Tag key={a.action} style={{ fontSize: 11 }}>{a.action} · {a.count}</Tag>)}</Space>}>
          <MiniBars data={stats.by_day} t={t} />
        </Card>
      </Col>
    </Row>
  )
}

function SessionTimelineBody({ sessionId, t }) {
  const [state, setState] = useState({ loading: true, rows: [], error: null })
  useEffect(() => {
    let cancelled = false
    fetchSessionTimeline(sessionId)
      .then(rows => { if (!cancelled) setState({ loading: false, rows, error: null }) })
      .catch(e => { if (!cancelled) setState({ loading: false, rows: [], error: e.message }) })
    return () => { cancelled = true }
  }, [sessionId])

  const { rows } = state
  const first = rows[0]
  const last = rows[rows.length - 1]
  const durMs = first && last ? new Date(last.client_ts || last.created_at) - new Date(first.client_ts || first.created_at) : 0
  if (state.loading) return <Spin />
  if (state.error) return <Alert type="error" message={state.error} />
  if (rows.length === 0) return <Empty />
  return (
    <>
      <Space wrap style={{ marginBottom: 12, fontSize: 12 }}>
        <Tag>{first.platform}</Tag>
        <Text code>{first.username}</Text>
        <Text type="secondary">{rows.length} {t('activityLog.events')} · {Math.round(durMs / 1000)} s</Text>
        {first.device?.model && <Tag>{first.device.manufacturer} {first.device.model}</Tag>}
        {first.device?.app_version && <Tag>v{first.device.app_version}</Tag>}
      </Space>
      <Timeline
        items={rows.map(r => ({
          key: r.id,
          color: LEVEL_DOT[r.level] || 'gray',
          children: (
            <div style={{ fontSize: 12 }}>
              <Space size={6} wrap>
                <Text type="secondary">{fmtTime(r.client_ts || r.created_at, true)}</Text>
                <Tag color={CATEGORY_COLOR[r.category] || 'default'} style={{ margin: 0 }}>{r.category}</Tag>
                <Text strong>{r.action}</Text>
                {r.screen && <Text type="secondary" code>{r.screen}</Text>}
              </Space>
              {shortJson(r.details, 300) && <div style={{ color: '#6b7280', wordBreak: 'break-all' }}>{shortJson(r.details, 300)}</div>}
              {r.error && <pre style={{ color: '#b91c1c', fontSize: 11, whiteSpace: 'pre-wrap', maxHeight: 160, overflow: 'auto', margin: '4px 0 0' }}>{r.error}</pre>}
            </div>
          ),
        }))}
      />
    </>
  )
}

function SessionDrawer({ sessionId, onClose, onFilter, t }) {
  return (
    <Drawer open={!!sessionId} onClose={onClose} width={640} destroyOnHidden
      title={<div>
        <div>{t('activityLog.sessionTimeline')}</div>
        {sessionId && <Text type="secondary" style={{ fontSize: 12 }} copyable={{ text: sessionId }}>{sessionId}</Text>}
      </div>}
      extra={<Button size="small" onClick={() => onFilter(sessionId)}>{t('activityLog.filterBySession')}</Button>}>
      {sessionId && <SessionTimelineBody key={sessionId} sessionId={sessionId} t={t} />}
    </Drawer>
  )
}

export default function ActivityLogTab() {
  const { t } = useTranslation()
  const [fillRef, fillY] = useFillHeight()
  const {
    filters, updateFilters, resetFilters, page, setPage, pageSize, setPageSize,
    rows, total, loading, error, stats, facets, live, setLive, reload,
  } = useActivityLogs()
  const [searchInput, setSearchInput] = useState('')
  const [userInput, setUserInput] = useState('')
  // Filter as you type: the log is queried on the server, so wait 300 ms after the last key.
  useEffect(() => {
    const h = setTimeout(() => {
      if ((filters.search || '') !== searchInput) updateFilters({ search: searchInput })
    }, 300)
    return () => clearTimeout(h)
  }, [searchInput]) // eslint-disable-line react-hooks/exhaustive-deps
  useEffect(() => {
    const h = setTimeout(() => {
      if ((filters.user || '') !== userInput) updateFilters({ user: userInput })
    }, 300)
    return () => clearTimeout(h)
  }, [userInput]) // eslint-disable-line react-hooks/exhaustive-deps
  const [timelineSession, setTimelineSession] = useState(null)
  const [exporting, setExporting] = useState(false)

  async function handleExport(format = 'csv') {
    setExporting(true)
    const key = 'activity-export'
    try {
      message.loading({ content: t('activityLog.exporting', { n: 0 }), key, duration: 0 })
      const all = await fetchAllForExport(filters, EXPORT_CAP, (n, tot) =>
        message.loading({ content: t('activityLog.exporting', { n: `${n}/${Math.min(tot, EXPORT_CAP)}` }), key, duration: 0 }))
      const stamp = new Date().toISOString().slice(0, 19).replace(/[:T]/g, '-')
      if (format === 'xlsx') await downloadXlsx(all, `activity_logs_${stamp}.xlsx`)
      else downloadCsv(all, `activity_logs_${stamp}.csv`)
      logEvent('admin', 'ACTIVITY_LOG_EXPORT', { rows: all.length, format, filters: { ...filters } })
      message.success({ content: t('activityLog.exported', { n: all.length }), key })
    } catch (e) {
      message.error({ content: `${t('activityLog.exportFailed')}: ${e.message}`, key })
    } finally {
      setExporting(false)
    }
  }

  const columns = [
    { title: t('activityLog.colTime'), dataIndex: 'created_at', key: 'time', width: 165,
      render: (v, r) => (
        <Tooltip title={r.client_ts ? `${t('activityLog.colClientTime')}: ${fmtTime(r.client_ts, true)}` : null}>
          <span style={{ fontSize: 12, whiteSpace: 'nowrap' }}>{fmtTime(v)}</span>
        </Tooltip>
      ) },
    { title: t('activityLog.colLevel'), dataIndex: 'level', key: 'level', width: 80,
      render: v => <Tag color={LEVEL_COLOR[v] || 'default'} style={{ fontWeight: 600, margin: 0 }}>{v}</Tag> },
    { title: t('activityLog.colCategory'), dataIndex: 'category', key: 'category', width: 110,
      render: v => <Tag color={CATEGORY_COLOR[v] || 'default'} style={{ margin: 0, cursor: 'pointer' }}
        onClick={() => updateFilters({ category: v })}>{v}</Tag> },
    { title: t('activityLog.colAction'), dataIndex: 'action', key: 'action',
      render: v => <Text strong style={{ fontSize: 12 }}>{v}</Text> },
    { title: t('activityLog.colUser'), dataIndex: 'username', key: 'user', width: 130,
      render: v => <Text code style={{ fontSize: 12, cursor: 'pointer' }} onClick={() => { setUserInput(v); updateFilters({ user: v }) }}>{v}</Text> },
    { title: t('activityLog.colPlatform'), dataIndex: 'platform', key: 'platform', width: 70,
      render: v => <Tag color={v === 'web' ? 'blue' : 'green'} style={{ margin: 0 }}>{v}</Tag> },
    { title: t('activityLog.colScreen'), dataIndex: 'screen', key: 'screen', width: 150, ellipsis: true,
      render: v => v ? <Text type="secondary" style={{ fontSize: 12 }}>{v}</Text> : '—' },
    { title: t('activityLog.colSession'), dataIndex: 'app_session_id', key: 'session', width: 110,
      render: v => v ? (
        <Tooltip title={t('activityLog.openTimeline')}>
          <Button type="link" size="small" style={{ padding: 0, fontFamily: 'monospace', fontSize: 12 }} onClick={() => setTimelineSession(v)}>
            {v.slice(0, 8)}…
          </Button>
        </Tooltip>
      ) : '—' },
    { title: t('activityLog.colDetails'), dataIndex: 'details', key: 'details', ellipsis: true,
      render: (v, r) => (
        <Text type={r.error ? 'danger' : 'secondary'} style={{ fontSize: 12 }}>
          {r.error ? <WarningOutlined style={{ marginRight: 4 }} /> : null}{shortJson(v) || '—'}
        </Text>
      ) },
  ]

  return (
    <>
      <StatsHeader stats={stats} t={t} onCategory={c => updateFilters({ category: c })} />

      <Card style={{ borderRadius: 6 }} styles={{ body: { padding: 0 } }}>
        <PageToolbar bordered left={<>
          <Input prefix={<SearchOutlined />} allowClear placeholder={t('activityLog.searchPlaceholder')} style={{ width: 220 }}
            value={searchInput} onChange={e => setSearchInput(e.target.value)} />
          <Select aria-label="Time range" value={filters.preset} style={{ width: 130 }} onChange={v => updateFilters({ preset: v })}
            options={[
              { value: '1h', label: t('activityLog.range1h') },
              { value: '24h', label: t('activityLog.range24h') },
              { value: '7d', label: t('activityLog.range7d') },
              { value: '30d', label: t('activityLog.range30d') },
              { value: 'all', label: t('activityLog.rangeAll') },
              { value: 'custom', label: t('activityLog.rangeCustom') },
            ]} />
          {filters.preset === 'custom' && (
            <RangePicker showTime size="middle"
              onChange={v => updateFilters({
                customFrom: v?.[0] ? v[0].toDate().toISOString() : null,
                customTo: v?.[1] ? v[1].toDate().toISOString() : null,
              })} />
          )}
          <Input prefix={<SearchOutlined />} allowClear placeholder={t('activityLog.userPlaceholder')} style={{ width: 170 }}
            value={userInput} onChange={e => setUserInput(e.target.value)} />
          <Select aria-label={t('activityLog.allCategories')} allowClear placeholder={t('activityLog.allCategories')} style={{ width: 140 }}
            value={filters.category ?? undefined} onChange={v => updateFilters({ category: v ?? null })}
            options={facets.categories.map(c => ({ value: c, label: c }))} />
          <Select aria-label={t('activityLog.allLevels')} mode="multiple" allowClear placeholder={t('activityLog.allLevels')} style={{ minWidth: 150 }}
            value={filters.levels} onChange={v => updateFilters({ levels: v })} maxTagCount="responsive"
            options={['DEBUG', 'INFO', 'WARN', 'ERROR'].map(l => ({ value: l, label: <Tag color={LEVEL_COLOR[l]} style={{ margin: 0 }}>{l}</Tag> }))} />
          <Select aria-label={t('activityLog.allPlatforms')} allowClear placeholder={t('activityLog.allPlatforms')} style={{ width: 110 }}
            value={filters.platform ?? undefined} onChange={v => updateFilters({ platform: v ?? null })}
            options={[{ value: 'app', label: 'App' }, { value: 'web', label: 'Web' }]} />
          <Select aria-label={t('activityLog.allActions')} allowClear showSearch placeholder={t('activityLog.allActions')} style={{ width: 190 }}
            value={filters.action ?? undefined} onChange={v => updateFilters({ action: v ?? null })}
            options={facets.actions.map(a => ({ value: a, label: a }))} />
          {filters.session && (
            <Tag closable color="processing" onClose={() => updateFilters({ session: null })}>
              {t('activityLog.colSession')}: {filters.session.slice(0, 10)}…
            </Tag>
          )}
          <Button icon={<ClearOutlined />} onClick={() => { setSearchInput(''); setUserInput(''); resetFilters() }}>{t('activityLog.clearFilters')}</Button>
        </>} right={<>
            <Tooltip title={t('activityLog.liveTailHint')}>
              <Space size={4}><Switch size="small" checked={live} onChange={setLive} aria-label={t('activityLog.liveTail')} /><Text style={{ fontSize: 12 }}>{t('activityLog.liveTail')}</Text></Space>
            </Tooltip>
            <Button icon={<ReloadOutlined />} onClick={reload}>{t('common.refresh')}</Button>
            <Tooltip title={t('activityLog.exportHint', { n: EXPORT_CAP.toLocaleString() })}>
              <Space.Compact>
                <Button type="primary" icon={<DownloadOutlined />} loading={exporting} onClick={() => handleExport('xlsx')}>
                  {t('common.export')}
                </Button>
                <Dropdown disabled={exporting} menu={{ items: [
                  { key: 'xlsx', label: 'Excel (.xlsx)' },
                  { key: 'csv', label: 'CSV (UTF-8)' },
                ], onClick: ({ key }) => handleExport(key) }}>
                  <Button type="primary" icon={<DownOutlined />} />
                </Dropdown>
              </Space.Compact>
            </Tooltip>
        </>} />
        {error && <Alert type="error" message={error} style={{ margin: '8px 16px' }} />}
        <div ref={fillRef} className="bk-fill">
        <Table
          columns={columns}
          dataSource={rows}
          rowKey="id"
          loading={loading}
          size="small"
          scroll={{ x: 1200, y: fillY }}
          expandable={{ expandedRowRender: r => <RowDetail row={r} t={t} /> }}
          onRow={r => ({ style: r.level === 'ERROR' ? { background: '#fef2f2' } : r.level === 'WARN' ? { background: '#fffbeb' } : undefined })}
          locale={{ emptyText: t('activityLog.noData') }}
          pagination={{
            current: page, pageSize, total,
            showSizeChanger: true, pageSizeOptions: ['10', '25', '50', '100', '200'],
            showTotal: n => t('activityLog.totalRows', { n: n.toLocaleString() }),
            onChange: (p, ps) => { if (ps !== pageSize) { setPageSize(ps); setPage(1) } else setPage(p) },
          }}
        />
        </div>
      </Card>

      <SessionDrawer sessionId={timelineSession} onClose={() => setTimelineSession(null)} t={t}
        onFilter={s => { updateFilters({ session: s }); setTimelineSession(null) }} />
    </>
  )
}
