/**
 * Dashboard — kept deliberately small.
 *  - instructor / admin: 3 numbers, labs running on the bench now, my classes (cards), new class.
 *  - student: Android app how-to + recent CAN exports.
 * Logs and errors live under Debug & logs in the sidebar, not here.
 */
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { Row, Col, Button, Empty, Skeleton, Alert } from 'antd'
import {
  TeamOutlined, UserOutlined, PlayCircleOutlined, PlusOutlined, RightOutlined, ExperimentOutlined,
  AndroidOutlined, FileTextOutlined, DatabaseOutlined, WarningOutlined,
} from '@ant-design/icons'
import { useAuth } from '../../hooks/useAuth'
import { useMyExports } from '../../hooks/useExports'
import { listClasses, listSessions, countClassLabs } from '../../services/labV3Api'
import { getLogStatsV2 } from '../../services/api'
import { PageHero, ShellCard } from '../../components/shell/ShellParts'
import { TEACH_PLUS, ADMIN_PLUS, timeAgo, formatNumber } from '../../components/shell/shellUtils'

function greetingKey() {
  const h = new Date().getHours()
  if (h < 12) return 'dashboard.greetingMorning'
  if (h < 18) return 'dashboard.greetingAfternoon'
  return 'dashboard.greetingEvening'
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
            <div style={{ fontWeight: 600, color: '#111827' }}>{r.display_name || r.brand_id || '—'}</div>
            <div className="bk-mono" style={{ fontSize: 11.5, color: '#374151', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{r.filename}</div>
          </div>
          <div style={{ textAlign: 'right', flexShrink: 0 }}>
            <div className="bk-mono" style={{ fontSize: 12, color: '#111827' }}>{formatNumber(r.frame_count ?? 0, lang)}</div>
            <div className="bk-mono" style={{ fontSize: 11, color: '#6B7280' }}>{timeAgo(r.created_at, lang)}</div>
          </div>
        </div>
      ))}
    </ShellCard>
  )
}

function Num({ icon, label, value, onClick }) {
  return (
    <div className="bk-tile is-click" role="button" tabIndex={0} onClick={onClick} style={{ display: 'flex', gap: 14, alignItems: 'center' }}>
      <span className="bk-pagehead-icon">{icon}</span>
      <div>
        <div className="bk-num">{value === null ? <Skeleton.Button active size="small" /> : value}</div>
        <div className="bk-num-label">{label}</div>
      </div>
    </div>
  )
}

function TeachHome({ lang }) {
  const { t } = useTranslation()
  const navigate = useNavigate()
  const { role } = useAuth()
  const [data, setData] = useState(null)
  const [errors24h, setErrors24h] = useState(0)

  useEffect(() => {
    let cancelled = false
    ;(async () => {
      const [c, s, n] = await Promise.all([listClasses(), listSessions({ status: 'OPEN' }), countClassLabs()])
      if (!cancelled) setData({ classes: c.data || [], open: s.data || [], labCounts: n.data || {}, error: c.error || s.error })
    })()
    if (ADMIN_PLUS.includes(role)) {
      getLogStatsV2().then(({ data: st }) => { if (!cancelled) setErrors24h(st?.errors_24h || 0) })
    }
    return () => { cancelled = true }
  }, [role])

  const students = data ? data.classes.reduce((acc, c) => acc + (c.class_students?.[0]?.count || 0), 0) : null

  return (
    <>
      {data?.error && <Alert type="error" showIcon style={{ marginBottom: 16 }} title={data.error.message} />}
      {errors24h > 0 && (
        <Alert type="warning" showIcon icon={<WarningOutlined />} style={{ marginBottom: 16 }}
          title={t('home.errorsAlert', { count: errors24h })}
          action={<Button size="small" onClick={() => navigate('/debug/logs')}>{t('home.openLogs')}</Button>} />
      )}

      <Row gutter={[14, 14]} style={{ marginBottom: 22 }}>
        <Col xs={24} sm={8}><Num icon={<TeamOutlined />} label={t('home.classes')} value={data ? formatNumber(data.classes.length, lang) : null} onClick={() => navigate('/classes')} /></Col>
        <Col xs={24} sm={8}><Num icon={<UserOutlined />} label={t('home.students')} value={data ? formatNumber(students, lang) : null} onClick={() => navigate('/classes')} /></Col>
        <Col xs={24} sm={8}><Num icon={<PlayCircleOutlined />} label={t('home.running')} value={data ? formatNumber(data.open.length, lang) : null} onClick={() => navigate('/classes')} /></Col>
      </Row>

      {data?.open.length > 0 && (
        <>
          <div className="bk-section-label">{t('home.runningNow')}</div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 8, marginBottom: 22 }}>
            {data.open.map((s) => (
              <div key={s.id} className="bk-tile is-click" role="button" tabIndex={0}
                onClick={() => navigate(`/classes/${s.class_id}?tab=labs`)}
                style={{ display: 'flex', alignItems: 'center', gap: 12, padding: '12px 16px' }}>
                <span className="bk-live-dot" />
                <span className="bk-tile-code">{s.lab?.code}</span>
                <span style={{ fontWeight: 600, flex: 1, minWidth: 0 }}>{s.lab?.title}</span>
                <span style={{ color: '#374151', fontSize: 13 }}>{s.class?.code} · {t('overview.openedAgo', { time: timeAgo(s.opened_at, lang) })}</span>
                <RightOutlined style={{ color: '#6B7280', fontSize: 11 }} />
              </div>
            ))}
          </div>
        </>
      )}

      <div style={{ display: 'flex', alignItems: 'center', marginBottom: 10 }}>
        <div className="bk-section-label" style={{ margin: 0 }}>{t('home.myClasses')}</div>
        <Button type="link" size="small" style={{ marginLeft: 'auto' }} onClick={() => navigate('/classes')}>
          {t('overview.viewAll')} <RightOutlined style={{ fontSize: 10 }} />
        </Button>
      </div>
      {!data ? <ListSkeleton /> : (
        <Row gutter={[14, 14]}>
          {data.classes.slice(0, 5).map((c) => (
            <Col xs={24} sm={12} lg={8} key={c.id}>
              <div className="bk-tile is-click" role="button" tabIndex={0} onClick={() => navigate(`/classes/${c.id}`)}>
                <span className="bk-tile-code">{c.code}</span>
                <div className="bk-tile-title">{c.name}</div>
                <div className="bk-tile-meta">
                  <span><UserOutlined /> {t('cls.nStudents', { count: c.class_students?.[0]?.count ?? 0 })}</span>
                  <span><ExperimentOutlined /> {t('cls.nLabs', { count: data.labCounts[c.id] || 0 })}</span>
                </div>
              </div>
            </Col>
          ))}
          <Col xs={24} sm={12} lg={8}>
            <div className="bk-tile is-click bk-tile-new" role="button" tabIndex={0} onClick={() => navigate('/classes?new=1')}>
              <PlusOutlined /> {t('cls.newClass')}
            </div>
          </Col>
        </Row>
      )}
    </>
  )
}

export default function OverviewPanel({ onOpenProfile }) {
  const { t, i18n } = useTranslation()
  const navigate = useNavigate()
  const { session, profile, role } = useAuth()
  const lang = (i18n.language || 'en').slice(0, 2)
  const isTeach = TEACH_PLUS.includes(role)
  const exports = useMyExports(isTeach ? null : session?.user?.id)

  const fullName = profile?.full_name || profile?.username || ''
  const today = new Date().toLocaleDateString(lang === 'vi' ? 'vi-VN' : 'en-GB', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' })
  const missingProfile = !profile?.full_name || (!isTeach && !profile?.mssv)

  return (
    <div>
      <PageHero title={`${t(greetingKey())}${fullName ? `, ${fullName}` : ''}`} subtitle={today} />

      {missingProfile && (
        <Alert type="info" showIcon style={{ marginBottom: 16 }} title={t('overview.completeProfile')}
          action={<Button size="small" type="primary" onClick={onOpenProfile}>{t('overview.completeProfileBtn')}</Button>} />
      )}

      {isTeach ? <TeachHome lang={lang} /> : (
        <Row gutter={[16, 16]}>
          <Col xs={24} lg={12}><AppHowTo /></Col>
          <Col xs={24} lg={12}>
            <RecentExports records={exports.records} loading={exports.loading} lang={lang} onViewAll={() => navigate('/profile')} />
          </Col>
        </Row>
      )}
    </div>
  )
}
