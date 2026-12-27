import { useParams, Navigate } from 'react-router-dom'
import { ProfileOutlined, FolderOpenOutlined, PlayCircleOutlined } from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import AppLayout from '../components/AppLayout'
import { PageHero } from '../components/shell/ShellParts'
import ActivityLogTab from './admin/ActivityLogTab'
import { ExportsTab } from './AdminPage'
import SessionsTab from './teach/SessionsTab'
import { LAB_ENABLED } from '../features'

const SECTIONS = {
  logs: { Icon: ProfileOutlined, label: 'nav.activityLog', Body: ActivityLogTab },
  exports: { Icon: FolderOpenOutlined, label: 'nav.canExports', Body: ExportsTab },
  ...(LAB_ENABLED ? { sessions: { Icon: PlayCircleOutlined, label: 'nav.benchSessions', Body: SessionsTab } } : {}),
}

/** /debug/:section — logs and exported files, kept apart from teaching/admin for troubleshooting. */
export default function DebugPage() {
  const { section } = useParams()
  const { t } = useTranslation()
  if (!SECTIONS[section]) return <Navigate to="/debug/logs" replace />
  const { Icon, label, Body } = SECTIONS[section]
  return (
    <AppLayout>
      <div style={{ maxWidth: 1400, margin: '0 auto', width: '100%' }}>
        <PageHero eyebrow={t('nav.section.debug')} title={t(label)} icon={<Icon />} />
        <Body />
      </div>
    </AppLayout>
  )
}
