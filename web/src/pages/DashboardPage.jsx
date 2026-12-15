import { useNavigate } from 'react-router-dom'
import AppLayout from '../components/AppLayout'
import OverviewPanel from './dashboard/OverviewPanel'
import ProfilePanel from './dashboard/ProfilePanel'

/**
 * /dashboard → role-aware overview; /profile → profile, password, CAN export history.
 * Profile is reached from the user menu (top right), so the overview carries no tab switch.
 */
export default function DashboardPage({ view = 'overview', embedded = false }) {
  const navigate = useNavigate()
  const content = (
    <div style={{ maxWidth: 1280, margin: '0 auto', width: '100%' }}>
      {view === 'profile'
        ? <ProfilePanel />
        : <OverviewPanel onOpenProfile={() => navigate('/profile')} />}
    </div>
  )
  if (embedded) return content
  return <AppLayout>{content}</AppLayout>
}
