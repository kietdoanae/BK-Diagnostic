import { useState } from 'react'
import { Layout, Avatar, Dropdown, Button, Drawer, Grid, Tooltip, ConfigProvider } from 'antd'
import {
  DashboardOutlined,
  CrownOutlined,
  LogoutOutlined,
  MenuOutlined,
  ApartmentOutlined,
  HomeOutlined,
  UserOutlined,
  DoubleLeftOutlined,
  DoubleRightOutlined,
  DownOutlined,
  TeamOutlined,
  PlayCircleOutlined,
  ExperimentOutlined,
  DatabaseOutlined,
  ProfileOutlined,
  FolderOpenOutlined,
} from '@ant-design/icons'
import { motion } from 'framer-motion'
import { useNavigate, useLocation } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { useAuth } from '../hooks/useAuth'
import { logActivity } from '../services/api'
import LanguageSwitcher from './LanguageSwitcher'
import { TEACH_PLUS, ADMIN_PLUS, avatarColor, roleMeta } from './shell/shellUtils'
import '../styles/app-shell.css'

const { Sider, Header, Content } = Layout

const SIDER_W = 240
const SIDER_COLLAPSED_W = 72
const COLLAPSE_PREF_KEY = 'bk.sidebarCollapsed'

/** Theme tokens for the post-login area only (the landing page keeps the root theme in App.jsx). */
const SHELL_THEME = {
  token: {
    colorPrimary: '#1565C0',
    colorInfo: '#1565C0',
    colorLink: '#1565C0',
    colorBgLayout: '#F3F6FB',
    colorBorderSecondary: '#E9EEF5',
    borderRadius: 8,
    borderRadiusLG: 12,
    fontFamily: "'Be Vietnam Pro', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif",
    fontFamilyCode: "'JetBrains Mono', 'Courier New', monospace",
  },
  components: {
    Layout: { bodyBg: '#F3F6FB', headerBg: 'transparent', siderBg: '#0A1E6E' },
    Card: { borderRadiusLG: 12, headerFontSize: 15 },
    Table: { headerBg: '#F6F8FC', headerColor: '#475569', headerSplitColor: 'transparent', rowHoverBg: '#F5F9FF', borderColor: '#EEF2F7' },
    Button: { fontWeight: 600, primaryShadow: '0 2px 8px rgba(21,101,192,0.25)' },
    Tabs: { itemSelectedColor: '#1565C0', itemHoverColor: '#1565C0', inkBarColor: '#00B0FF' },
    Tag: { borderRadiusSM: 6 },
  },
}

function readCollapsePref() {
  try {
    const v = localStorage.getItem(COLLAPSE_PREF_KEY)
    return v === null ? null : v === '1'
  } catch {
    return null
  }
}

/** Navigation model — `show` decides visibility by role. Keys are routes (one page per item, no tabs). */
function buildNav(role, t) {
  const teach = TEACH_PLUS.includes(role)
  const admin = ADMIN_PLUS.includes(role)
  return [
    {
      section: t('nav.section.overview'),
      items: [{ key: '/dashboard', Icon: DashboardOutlined, label: t('nav.dashboard'), show: true }],
    },
    {
      section: t('nav.section.practice'),
      items: [{ key: '/wiring', Icon: ApartmentOutlined, label: t('nav.wiringDiagram'), show: true }],
    },
    {
      section: t('nav.section.teach'),
      items: [
        { key: '/classes', Icon: TeamOutlined, label: t('cls.title'), show: teach },
        { key: '/teach/labs', Icon: ExperimentOutlined, label: t('nav.labLibrary'), show: teach },
        { key: '/teach/qbank', Icon: DatabaseOutlined, label: t('nav.qbank'), show: teach },
      ],
    },
    {
      section: t('nav.section.admin'),
      items: [{ key: '/admin/users', Icon: CrownOutlined, label: t('nav.users'), show: admin }],
    },
    {
      section: t('nav.section.debug'),
      debug: true,
      items: [
        { key: '/debug/logs', Icon: ProfileOutlined, label: t('nav.activityLog'), show: admin },
        { key: '/debug/exports', Icon: FolderOpenOutlined, label: t('nav.canExports'), show: admin },
        { key: '/debug/sessions', Icon: PlayCircleOutlined, label: t('nav.benchSessions'), show: admin },
      ],
    },
  ]
    .map((g) => ({ ...g, items: g.items.filter((it) => it.show) }))
    .filter((g) => g.items.length > 0)
}

function RoleBadge({ role }) {
  const { t } = useTranslation()
  const meta = roleMeta(role)
  const { Icon } = meta
  return (
    <span className="bk-role-badge" style={{ background: meta.soft, color: meta.text }}>
      <Icon /> {t(meta.labelKey)}
    </span>
  )
}

function SidebarContent({ collapsed, nav, activeKey, onNavigate, onToggle, profile, role, layoutGroup }) {
  const { t } = useTranslation()
  const username = profile?.username ?? '…'
  const fullName = profile?.full_name || profile?.username || '…'
  const initial = (fullName[0] || 'U').toUpperCase()
  const meta = roleMeta(role)

  return (
    <div className={`bk-sidebar${collapsed ? ' is-collapsed' : ''}`}>
      <div className="bk-brand" onClick={() => onNavigate('/')} title={t('nav.home')} role="link">
        <div className="bk-brand-logo">
          <img src="/icon-on-light.svg" alt="BK Diagnostic" onError={(e) => { e.currentTarget.src = '/icon.svg' }} />
        </div>
        {!collapsed && (
          <div className="bk-brand-text">
            <div className="bk-brand-name">{t('app.name')}</div>
            <div className="bk-brand-tag">{t('app.tagline')}</div>
          </div>
        )}
      </div>

      <nav className="bk-nav">
        {nav.map((group, gi) => (
          <div key={group.section} className={group.debug ? 'bk-nav-group-debug' : undefined}>
            {collapsed
              ? gi > 0 && <div className="bk-nav-divider" />
              : <div className="bk-nav-section">{group.section}</div>}
            {group.items.map((item) => {
              const { key, Icon, label } = item
              const active = activeKey === key
              const btn = (
                <button
                  type="button"
                  className={`bk-nav-item${active ? ' is-active' : ''}`}
                  onClick={() => onNavigate(key)}
                  aria-current={active ? 'page' : undefined}
                  aria-label={label}
                >
                  {active && (
                    <motion.span
                      layoutId={`bk-nav-active-${layoutGroup}`}
                      className="bk-nav-active-bg"
                      transition={{ type: 'spring', stiffness: 500, damping: 38 }}
                    >
                      <span className="bk-nav-active-bar" />
                    </motion.span>
                  )}
                  <Icon />
                  {!collapsed && <span className="bk-nav-label">{label}</span>}
                </button>
              )
              return collapsed
                ? <Tooltip key={key} title={label} placement="right">{btn}</Tooltip>
                : <div key={key}>{btn}</div>
            })}
          </div>
        ))}
      </nav>

      <div className="bk-side-foot">
        <div className="bk-side-user">
          <Tooltip title={collapsed ? `${fullName} · ${t(meta.labelKey)}` : null} placement="right">
            <div className="bk-avatar-wrap">
              <Avatar size={34} style={{ background: avatarColor(username), fontWeight: 800, border: '2px solid rgba(255,255,255,0.25)' }}>
                {initial}
              </Avatar>
              <span className="bk-online-dot" />
            </div>
          </Tooltip>
          {!collapsed && (
            <div style={{ minWidth: 0, flex: 1 }}>
              <div className="bk-side-user-name">{fullName}</div>
              <div className="bk-side-user-sub">@{username}</div>
            </div>
          )}
          {!collapsed && (
            <span
              className="bk-role-badge"
              style={{ background: 'rgba(0,176,255,0.14)', color: '#9FE3FF', marginTop: 0, alignSelf: 'center' }}
              title={t(meta.labelKey)}
            >
              <meta.Icon />
            </span>
          )}
        </div>
        {onToggle && (
          <button
            type="button"
            className="bk-collapse-btn"
            onClick={onToggle}
            aria-label={collapsed ? t('shell.expand') : t('shell.collapse')}
            title={collapsed ? t('shell.expand') : t('shell.collapse')}
          >
            {collapsed ? <DoubleRightOutlined /> : <><DoubleLeftOutlined /> {t('shell.collapse')}</>}
          </button>
        )}
      </div>
    </div>
  )
}

/**
 * Post-login shell: navy sidebar (collapsible; drawer on mobile) + sticky top bar + content.
 * API unchanged: <AppLayout>{children}</AppLayout>.
 * Content box: 24px padding under a 64px top bar → full-height pages can use
 * `height: calc(100vh - 112px)` (also exposed as CSS var --bk-content-h).
 */
export default function AppLayout({ children }) {
  const { profile, role, logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const { t } = useTranslation()
  const screens = Grid.useBreakpoint()
  const [collapsePref, setCollapsePref] = useState(readCollapsePref)
  const [drawerOpen, setDrawerOpen] = useState(false)

  const screensReady = Object.keys(screens).length > 0
  const isMobile = screensReady && !screens.md
  const autoCollapsed = screensReady && !screens.lg
  const collapsed = collapsePref ?? autoCollapsed

  const nav = buildNav(role, t)
  const activeKey = location.pathname.startsWith('/classes') ? '/classes' : location.pathname
  const current = nav.flatMap((g) => g.items.map((it) => ({ ...it, section: g.section }))).find((it) => it.key === activeKey)
  const onProfile = activeKey === '/profile'

  const username = profile?.username ?? '…'
  const fullName = profile?.full_name || profile?.username || '…'
  const initial = (fullName[0] || 'U').toUpperCase()

  function toggleCollapsed() {
    const next = !collapsed
    setCollapsePref(next)
    try { localStorage.setItem(COLLAPSE_PREF_KEY, next ? '1' : '0') } catch { /* private mode */ }
  }

  function go(key) {
    setDrawerOpen(false)
    navigate(key)
  }

  const userMenuItems = [
    {
      key: 'me',
      disabled: true,
      label: (
        <div style={{ lineHeight: 1.3, padding: '2px 0', cursor: 'default' }}>
          <div style={{ fontSize: 11, color: '#94A3B8' }}>{t('shell.signedInAs')}</div>
          <div style={{ fontWeight: 700, color: '#0F172A' }}>{fullName}</div>
          <div className="bk-mono" style={{ fontSize: 11, color: '#64748B' }}>@{username}</div>
        </div>
      ),
    },
    { type: 'divider' },
    { key: 'profile', icon: <UserOutlined />, label: t('shell.profile') },
    { key: 'home', icon: <HomeOutlined />, label: t('nav.home') },
    { type: 'divider' },
    { key: 'logout', icon: <LogoutOutlined />, label: t('nav.logout'), danger: true },
  ]

  async function handleUserMenu({ key }) {
    if (key === 'profile') { navigate('/profile'); return }
    if (key === 'home') { navigate('/'); return }
    if (key === 'logout') { await logActivity('LOGOUT'); await logout(); navigate('/') }
  }

  const sidebarProps = { nav, activeKey, onNavigate: go, profile, role }
  const PageIcon = onProfile ? UserOutlined : current?.Icon
  const pageTitle = onProfile ? t('shell.profile') : (current?.label ?? t('app.name'))

  return (
    <ConfigProvider theme={SHELL_THEME}>
      <Layout className="bk-shell">
        {!isMobile && (
          <Sider
            className="bk-sider"
            collapsed={collapsed}
            trigger={null}
            width={SIDER_W}
            collapsedWidth={SIDER_COLLAPSED_W}
          >
            <SidebarContent {...sidebarProps} collapsed={collapsed} onToggle={toggleCollapsed} layoutGroup="sider" />
          </Sider>
        )}

        {isMobile && (
          <Drawer
            open={drawerOpen}
            onClose={() => setDrawerOpen(false)}
            placement="left"
            size={SIDER_W + 24}
            closable={false}
            rootClassName="bk-drawer"
            styles={{ body: { padding: 0 } }}
          >
            <SidebarContent {...sidebarProps} collapsed={false} layoutGroup="drawer" />
          </Drawer>
        )}

        <Layout style={{ background: 'transparent', minWidth: 0 }}>
          <Header className="bk-topbar" style={{ height: 'var(--bk-header-h)', lineHeight: 'normal' }}>
            {isMobile && (
              <Button type="text" icon={<MenuOutlined />} onClick={() => setDrawerOpen(true)} aria-label={t('shell.openMenu')} />
            )}
            <div className="bk-topbar-title">
              <div className="bk-crumbs">
                <span>{t('app.name')}</span>
                {current?.section && <><span className="sep">/</span><span>{current.section}</span></>}
                              </div>
              <div className="bk-page-title">
                {PageIcon && <PageIcon />}
                <span style={{ overflow: 'hidden', textOverflow: 'ellipsis' }}>{pageTitle}</span>
              </div>
            </div>

            <div className="bk-topbar-actions">
              <LanguageSwitcher compact />
              <Dropdown menu={{ items: userMenuItems, onClick: handleUserMenu }} placement="bottomRight" trigger={['click']}>
                <div className="bk-user-chip" role="button" tabIndex={0} aria-label={t('shell.profile')}>
                  <div className="bk-avatar-wrap">
                    <Avatar size={36} style={{ background: avatarColor(username), fontWeight: 800 }}>{initial}</Avatar>
                    <span className="bk-online-dot" style={{ borderColor: '#fff' }} />
                  </div>
                  <div className="bk-user-chip-text">
                    <span className="bk-user-chip-name">{fullName}</span>
                    <RoleBadge role={role} />
                  </div>
                  {!isMobile && <DownOutlined style={{ fontSize: 10, color: '#94A3B8' }} />}
                </div>
              </Dropdown>
            </div>
          </Header>

          <Content className="bk-content">
            <motion.div
              key={location.pathname}
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              transition={{ duration: 0.22, ease: 'easeOut' }}
            >
              {children}
            </motion.div>
          </Content>
        </Layout>
      </Layout>
    </ConfigProvider>
  )
}
