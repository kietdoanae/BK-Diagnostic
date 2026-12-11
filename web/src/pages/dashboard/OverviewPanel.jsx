/**
 * Dashboard overview — role-aware.
 *  - instructor / moderator / admin: lab stats, open sessions, classes, recent sessions
 *  - moderator / admin: + system activity (activity log v2 RPCs, admin-only on the server)
 *  - student / user: CAN export stats, Android app how-to, recent exports
 * Data: services/labV3Api.js (classes, class_sessions, labs), services/api.js (get_log_stats_v2,
 * get_activity_logs_v2), hooks/useExports (export_records). No new tables.
 */
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { Row, Col, Button, Tag, Empty, Skeleton, Alert } from 'antd'
import {
  TeamOutlined, UserOutlined, ExperimentOutlined, PlayCircleOutlined, ApartmentOutlined,
  FileDoneOutlined, CrownOutlined, ProfileOutlined, RightOutlined, ThunderboltOutlined,
  WarningOutlined, LineChartOutlined, HistoryOutlined, AndroidOutlined, FileTextOutlined,
  DatabaseOutlined, ClockCircleOutlined, IdcardOutlined, LoginOutlined,
} from '@ant-design/icons'
import { useAuth } from '../../hooks/useAuth'
import { useMyExports } from '../../hooks/useExports'
import { listLabs, listClasses, listSessions } from '../../services/labV3Api'
import { getLogStatsV2, getActivityLogsV2 } from '../../services/api'
import { PageHero, StatTile, ShellCard } from '../../components/shell/ShellParts'
import { TEACH_PLUS, ADMIN_PLUS, roleMeta, timeAgo, formatNumber } from '../../components/shell/shellUtils'

const LEVEL_COLOR = { INFO: 'blue', WARN: 'orange', ERROR: 'red', DEBUG: 'default' }

function greetingKey() {
  const h = new Date().getHours()
  if (h < 12) return 'dashboard.greetingMorning'
  if (h < 18) return 'dashboard.greetingAfternoon'
  return 'dashboard.greetingEvening'
}

function QuickAction({ icon, color, title, desc, onClick }) {
  return (
    <button type="button" className="bk-action" onClick={onClick}>
      <span className="bk-action-icon" style={{ background: `${color}14`, color }}>{icon}</span>
      <span style={{ minWidth: 0 }}>
        <span className="bk-action-title" style={{ display: 'block' }}>{title}</span>
        <span className="bk-action-desc" style={{ display: 'block' }}>{desc}</span>
      </span>
      <RightOutlined className="bk-action-arrow" />
    </button>
  )
}

function ListSkeleton({ rows = 3 }) {
  return (
    <div style={{ padding: '12px 18px' }}>
      <Skeleton active title={false} paragraph={{ rows, width: '100%' }} />
    </div>
  )
}

function ViewAll({ onClick }) {
  const { t } = useTranslation()
  return (
    <Button type="link" size="small" onClick={onClick} style={{ paddingInline: 0 }}>
      {t('overview.viewAll')} <RightOutlined style={{ fontSize: 10 }} />
    </Button>
  )
}

// ── Teacher widgets ──────────────────────────────────────────────────────────
function SessionRow({ s, lang, onClick }) {
  const { t } = useTranslation()
  const open = s.status === 'OPEN'
  return (
    <div className="bk-list-row is-click" onClick={onClick}>
      {open ? <span className="bk-live-dot" /> : <ClockCircleOutlined style={{ color: '#A0AEC0' }} />}
      <div style={{ minWidth: 0, flex: 1 }}>
        <div style={{ display: 'flex', gap: 6, alignItems: 'center', flexWrap: 'wrap' }}>
          <span className="bk-code-chip">{s.class?.code ?? '—'}</span>
          <span className="bk-code-chip" style={{ background: 'rgba(0,176,255,0.10)', color: '#0277BD' }}>{s.lab?.code ?? '—'}</span>
          <span style={{ fontWeight: 600, color: '#0F172A', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', maxWidth: '100%' }}>
            {s.lab?.title ?? ''}
          </span>
        </div>
        <div style={{ fontSize: 12, color: '#64748B', marginTop: 3 }}>
          {s.class?.name}
          {' · '}
          <span className="bk-mono">{open ? t('overview.openedAgo', { time: timeAgo(s.opened_at, lang) }) : timeAgo(s.closed_at || s.opened_at, lang)}</span>
        </div>
      </div>
      <div style={{ display: 'flex', gap: 4, flexWrap: 'wrap', justifyContent: 'flex-end' }}>
        {open && s.pre_quiz_open && <Tag color="cyan" style={{ margin: 0 }}>{t('overview.preQuizOpen')}</Tag>}
        {open && s.post_quiz_open && <Tag color="geekblue" style={{ margin: 0 }}>{t('overview.postQuizOpen')}</Tag>}
        {!open && <Tag style={{ margin: 0 }}>{t('overview.closed')}</Tag>}
      </div>
    </div>
  )
}

function ClassRow({ c, onClick }) {
  const { t } = useTranslation()
  const students = c.class_students?.[0]?.count ?? 0
  return (
    <div className="bk-list-row is-click" onClick={onClick}>
      <span className="bk-card-icon" style={{ background: '#EEF4FC' }}><TeamOutlined /></span>
      <div style={{ minWidth: 0, flex: 1 }}>
        <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
          <span className="bk-code-chip">{c.code}</span>
          {c.semester && <span className="bk-mono" style={{ fontSize: 11, color: '#94A3B8' }}>{c.semester}</span>}
        </div>
        <div style={{ fontWeight: 600, color: '#0F172A', marginTop: 2, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{c.name}</div>
      </div>
      <div style={{ textAlign: 'right', flexShrink: 0 }}>
        <div className="bk-mono" style={{ fontWeight: 600, color: '#0F172A' }}>{students}</div>
        <div style={{ fontSize: 11, color: '#94A3B8' }}>{t('overview.groupsFmt', { count: c.group_count })}</div>
      </div>
    </div>
  )
}

function ActivityRow({ e, lang, onClick }) {
  return (
    <div className="bk-list-row is-click" onClick={onClick}>
      <Tag color={LEVEL_COLOR[e.level] || 'default'} style={{ margin: 0, minWidth: 52, textAlign: 'center' }} className="bk-mono">
        {e.level}
      </Tag>
      <div style={{ minWidth: 0, flex: 1 }}>
        <div className="bk-mono" style={{ fontSize: 12.5, fontWeight: 500, color: '#0F172A', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
          {e.action}
        </div>
        <div style={{ fontSize: 12, color: '#64748B', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
          {e.username || '—'}{e.category ? ` · ${e.category}` : ''}{e.platform ? ` · ${e.platform}` : ''}
        </div>
      </div>
      <span className="bk-mono" style={{ fontSize: 11.5, color: '#94A3B8', flexShrink: 0 }}>{timeAgo(e.created_at, lang)}</span>
    </div>
  )
}

// ── Student widgets ──────────────────────────────────────────────────────────
function AppHowTo() {
  const { t } = useTranslation()
  return (
    <ShellCard
      icon={<AndroidOutlined />}
      iconStyle={{ background: 'rgba(61,220,132,0.14)', color: '#16A34A' }}
      title={t('overview.app.title')}
      bodyStyle={{ padding: '16px 18px 6px' }}
      style={{ height: '100%' }}
    >
      <p style={{ color: '#475569', marginTop: 0, marginBottom: 16, fontSize: 13.5 }}>{t('overview.app.desc')}</p>
      <ol className="bk-steps">
        <li>{t('overview.app.step1')}</li>
        <li>{t('overview.app.step2')}</li>
        <li>{t('overview.app.step3')}</li>
        <li>{t('overview.app.step4')}</li>
      </ol>
    </ShellCard>
  )
}

function RecentExports({ records, loading, lang, onViewAll }) {
  const { t } = useTranslation()
  return (
    <ShellCard
      icon={<FileTextOutlined />}
      title={t('overview.recentExports')}
      extra={<ViewAll onClick={onViewAll} />}
      style={{ height: '100%' }}
    >
      {loading && records.length === 0 ? <ListSkeleton /> : records.length === 0 ? (
        <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} description={t('overview.noExports')} style={{ padding: '18px 0' }} />
      ) : records.slice(0, 5).map((r) => (
        <div key={r.id} className="bk-list-row">
          <span className="bk-card-icon"><DatabaseOutlined /></span>
          <div style={{ minWidth: 0, flex: 1 }}>
            <div style={{ fontWeight: 600, color: '#0F172A' }}>{r.display_name || r.brand_id || '—'}</div>
            <div className="bk-mono" style={{ fontSize: 11.5, color: '#64748B', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{r.filename}</div>
          </div>
          <div style={{ textAlign: 'right', flexShrink: 0 }}>
            <div className="bk-mono" style={{ fontSize: 12, color: '#0F172A' }}>{formatNumber(r.frame_count ?? 0, lang)}</div>
            <div className="bk-mono" style={{ fontSize: 11, color: '#94A3B8' }}>{timeAgo(r.created_at, lang)}</div>
          </div>
        </div>
      ))}
    </ShellCard>
  )
}

// ── Main ─────────────────────────────────────────────────────────────────────
export default function OverviewPanel({ onOpenProfile }) {
  const { t, i18n } = useTranslation()
  const navigate = useNavigate()
  const { session, profile, role } = useAuth()
  const lang = (i18n.language || 'vi').slice(0, 2)

  const isTeach = TEACH_PLUS.includes(role)
  const isAdmin = ADMIN_PLUS.includes(role)

  const [teach, setTeach] = useState(null) // { labs, classes, sessions }
  const [logs, setLogs] = useState(null)   // { stats, recent }
  const [loadError, setLoadError] = useState(null)
  const exports = useMyExports(isTeach ? null : session?.user?.id)

  useEffect(() => {
    if (!isTeach) return undefined
    let cancelled = false
    ;(async () => {
      const [labsRes, classesRes, sessionsRes] = await Promise.all([listLabs(), listClasses(), listSessions()])
      if (cancelled) return
      const err = labsRes.error || classesRes.error || sessionsRes.error
      if (err) setLoadError(err.message)
      setTeach({ labs: labsRes.data || [], classes: classesRes.data || [], sessions: sessionsRes.data || [] })
    })()
    return () => { cancelled = true }
  }, [isTeach])

  useEffect(() => {
    if (!isAdmin) return undefined
    let cancelled = false
    ;(async () => {
      const [statsRes, recentRes] = await Promise.all([getLogStatsV2(), getActivityLogsV2({ limit: 7 })])
      if (cancelled) return
      if (statsRes.error || recentRes.error) setLoadError((statsRes.error || recentRes.error).message)
      setLogs({ stats: statsRes.data || {}, recent: recentRes.data || [] })
    })()
    return () => { cancelled = true }
  }, [isAdmin])

  const fullName = profile?.full_name || profile?.username || ''
  const meta = roleMeta(role)
  const today = new Date().toLocaleDateString(lang === 'en' ? 'en-GB' : 'vi-VN', {
    weekday: 'long', day: '2-digit', month: '2-digit', year: 'numeric',
  })
  const missingName = !profile?.full_name
  const missingMssv = !isTeach && !profile?.mssv

  // ── Derived numbers ──
  const openSessions = teach?.sessions.filter((s) => s.status === 'OPEN') ?? []
  const students = teach ? teach.classes.reduce((acc, c) => acc + (c.class_students?.[0]?.count || 0), 0) : null
  const exportRecords = exports.records
  const exportsReady = !exports.loading || exportRecords.length > 0
  const totalFrames = exportRecords.reduce((acc, r) => acc + (r.frame_count || 0), 0)
  const lastExport = exportRecords[0]?.created_at

  const heroStats = isTeach
    ? [
        { icon: <TeamOutlined />, label: t('lab3.stats.classes'), value: teach ? formatNumber(teach.classes.length, lang) : null, to: '/teach?tab=classes' },
        { icon: <UserOutlined />, label: t('lab3.stats.students'), value: teach ? formatNumber(students, lang) : null, to: '/teach?tab=classes' },
        { icon: <ExperimentOutlined />, label: t('overview.stat.labs'), value: teach ? formatNumber(teach.labs.length, lang) : null, to: '/teach?tab=labs' },
        { icon: <PlayCircleOutlined />, label: t('lab3.stats.openSessions'), value: teach ? formatNumber(openSessions.length, lang) : null, to: '/teach?tab=sessions' },
      ]
    : [
        { icon: <DatabaseOutlined />, label: t('overview.stat.exports'), value: exportsReady ? formatNumber(exportRecords.length, lang) : null },
        { icon: <LineChartOutlined />, label: t('overview.stat.frames'), value: exportsReady ? formatNumber(totalFrames, lang) : null },
        { icon: <HistoryOutlined />, label: t('overview.stat.lastExport'), value: exportsReady ? (lastExport ? timeAgo(lastExport, lang) : '—') : null },
        {
          icon: <IdcardOutlined />, label: t('overview.stat.profile'), onClick: onOpenProfile,
          value: (missingName || missingMssv)
            ? t('overview.profileIncomplete', { count: (missingName ? 1 : 0) + (missingMssv ? 1 : 0) })
            : t('overview.profileComplete'),
        },
      ]

  const actions = [
    isTeach && { key: 'sessions', icon: <PlayCircleOutlined />, color: '#16A34A', title: t('overview.qa.sessions'), desc: t('overview.qa.sessionsDesc'), to: '/teach?tab=sessions' },
    isTeach && { key: 'classes', icon: <TeamOutlined />, color: '#1565C0', title: t('overview.qa.classes'), desc: t('overview.qa.classesDesc'), to: '/teach?tab=classes' },
    isTeach && { key: 'grading', icon: <FileDoneOutlined />, color: '#7C3AED', title: t('overview.qa.grading'), desc: t('overview.qa.gradingDesc'), to: '/teach?tab=grading' },
    isAdmin && { key: 'admin', icon: <CrownOutlined />, color: '#D4A017', title: t('overview.qa.admin'), desc: t('overview.qa.adminDesc'), to: '/admin' },
    { key: 'wiring', icon: <ApartmentOutlined />, color: '#0091EA', title: t('overview.qa.wiring'), desc: t('overview.qa.wiringDesc'), to: '/wiring' },
    { key: 'profile', icon: <ProfileOutlined />, color: '#0F766E', title: t('overview.qa.profile'), desc: t('overview.qa.profileDesc'), onClick: onOpenProfile },
  ].filter(Boolean).slice(0, 4)

  return (
    <div>
      <PageHero
        eyebrow={<><span>{t(meta.labelKey)}</span><span style={{ opacity: 0.5 }}>·</span><span>{today}</span></>}
        title={`${t(greetingKey())}${fullName ? `, ${fullName}` : ''}`}
        subtitle={isTeach ? t('overview.heroSubtitle') : t('overview.heroSubtitleStudent')}
        icon={<ThunderboltOutlined />}
      >
        <Row gutter={[12, 12]}>
          {heroStats.map((s) => (
            <Col xs={12} md={6} key={s.label}>
              <StatTile variant="dark" icon={s.icon} label={s.label} value={s.value}
                onClick={s.onClick || (s.to ? () => navigate(s.to) : undefined)} />
            </Col>
          ))}
        </Row>
      </PageHero>


      {(missingName || missingMssv) && (
        <Alert
          type="warning"
          showIcon
          style={{ marginBottom: 16, borderRadius: 12 }}
          title={t('overview.completeProfile')}
          description={t('overview.completeProfileDesc')}
          action={<Button size="small" type="primary" onClick={onOpenProfile}>{t('overview.completeProfileBtn')}</Button>}
        />
      )}
      {loadError && (
        <Alert type="error" showIcon closable style={{ marginBottom: 16, borderRadius: 12 }} title={t('overview.loadError')} description={loadError} />
      )}

      <div className="bk-section-label">{t('overview.quickActions')}</div>
      <Row gutter={[12, 12]} style={{ marginBottom: 20 }}>
        {actions.map((a) => (
          <Col xs={24} sm={12} xl={6} key={a.key}>
            <QuickAction icon={a.icon} color={a.color} title={a.title} desc={a.desc}
              onClick={a.onClick || (() => navigate(a.to))} />
          </Col>
        ))}
      </Row>

      {isAdmin && (
        <Row gutter={[12, 12]} style={{ marginBottom: 20 }}>
          {[
            { icon: <LineChartOutlined />, accent: '#1565C0', label: t('activityLog.statToday'), value: logs?.stats?.events_today },
            { icon: <WarningOutlined />, accent: '#DC2626', label: t('activityLog.statErrors24h'), value: logs?.stats?.errors_24h },
            { icon: <UserOutlined />, accent: '#0891B2', label: t('activityLog.statActiveUsers'), value: logs?.stats?.active_users_7d },
            { icon: <LoginOutlined />, accent: '#D97706', label: t('overview.stat.failedLogins'), value: logs?.stats?.failed_logins_today },
          ].map((s) => (
            <Col xs={12} xl={6} key={s.label}>
              <StatTile variant="light" accent={s.accent} icon={s.icon} label={s.label}
                value={logs ? formatNumber(s.value ?? 0, lang) : null}
                onClick={() => navigate('/admin?tab=logs')} />
            </Col>
          ))}
        </Row>
      )}

      {isTeach ? (
        <Row gutter={[16, 16]}>
          <Col xs={24} lg={14}>
            <ShellCard
              icon={<PlayCircleOutlined />}
              iconStyle={{ background: 'rgba(34,197,94,0.12)', color: '#16A34A' }}
              title={t('overview.openSessions')}
              extra={<ViewAll onClick={() => navigate('/teach?tab=sessions')} />}
              style={{ marginBottom: 16 }}
            >
              {!teach ? <ListSkeleton rows={2} /> : openSessions.length === 0 ? (
                <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} description={t('overview.noOpenSessions')} style={{ padding: '14px 0' }}>
                  <Button type="primary" icon={<PlayCircleOutlined />} onClick={() => navigate('/teach?tab=sessions')}>{t('overview.qa.sessions')}</Button>
                </Empty>
              ) : openSessions.slice(0, 6).map((s) => (
                <SessionRow key={s.id} s={s} lang={lang} onClick={() => navigate('/teach?tab=sessions')} />
              ))}
            </ShellCard>

            {isAdmin ? (
              <ShellCard
                icon={<HistoryOutlined />}
                title={t('overview.recentActivity')}
                extra={<ViewAll onClick={() => navigate('/admin?tab=logs')} />}
              >
                {!logs ? <ListSkeleton rows={4} /> : logs.recent.length === 0 ? (
                  <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} description={t('overview.noActivity')} style={{ padding: '14px 0' }} />
                ) : logs.recent.map((e) => (
                  <ActivityRow key={e.id} e={e} lang={lang} onClick={() => navigate('/admin?tab=logs')} />
                ))}
              </ShellCard>
            ) : (
              <ShellCard
                icon={<HistoryOutlined />}
                title={t('overview.recentSessions')}
                extra={<ViewAll onClick={() => navigate('/teach?tab=sessions')} />}
              >
                {!teach ? <ListSkeleton rows={4} /> : teach.sessions.length === 0 ? (
                  <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} description={t('overview.noActivity')} style={{ padding: '14px 0' }} />
                ) : teach.sessions.slice(0, 6).map((s) => (
                  <SessionRow key={s.id} s={s} lang={lang} onClick={() => navigate('/teach?tab=sessions')} />
                ))}
              </ShellCard>
            )}
          </Col>
          <Col xs={24} lg={10}>
            <ShellCard
              icon={<TeamOutlined />}
              title={t('overview.myClasses')}
              extra={<ViewAll onClick={() => navigate('/teach?tab=classes')} />}
            >
              {!teach ? <ListSkeleton rows={4} /> : teach.classes.length === 0 ? (
                <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} description={t('overview.noClasses')} style={{ padding: '14px 0' }}>
                  <Button icon={<TeamOutlined />} onClick={() => navigate('/teach?tab=classes')}>{t('overview.qa.classes')}</Button>
                </Empty>
              ) : teach.classes.slice(0, 8).map((c) => (
                <ClassRow key={c.id} c={c} onClick={() => navigate('/teach?tab=classes')} />
              ))}
            </ShellCard>
          </Col>
        </Row>
      ) : (
        <Row gutter={[16, 16]}>
          <Col xs={24} lg={13}><AppHowTo /></Col>
          <Col xs={24} lg={11}>
            <RecentExports records={exportRecords} loading={exports.loading} lang={lang} onViewAll={onOpenProfile} />
          </Col>
        </Row>
      )}

    </div>
  )
}
