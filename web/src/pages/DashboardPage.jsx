import { Segmented } from 'antd'
import { AppstoreOutlined, UserOutlined } from '@ant-design/icons'
import { useSearchParams } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import AppLayout from '../components/AppLayout'
import OverviewPanel from './dashboard/OverviewPanel'
import ProfilePanel from './dashboard/ProfilePanel'

/**
 * /dashboard — two views selected by ?tab= (no new route):
 *   (default) overview  → role-aware overview (pages/dashboard/OverviewPanel)
 *   ?tab=profile        → profile, password, CAN export history (pages/dashboard/ProfilePanel)
 */
export default function DashboardPage({ embedded = false }) {
  const { t } = useTranslation()
  const [params, setParams] = useSearchParams()
  const tab = params.get('tab') === 'profile' ? 'profile' : 'overview'

  function setTab(next) {
    const p = new URLSearchParams(params)
    if (next === 'overview') p.delete('tab')
    else p.set('tab', next)
    setParams(p)
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const content = (
    <div style={{ maxWidth: 1280, margin: '0 auto', width: '100%' }}>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: 12 }}>
        <Segmented
          value={tab}
          onChange={setTab}
          options={[
            { value: 'overview', label: t('overview.tabOverview'), icon: <AppstoreOutlined /> },
            { value: 'profile', label: t('overview.tabProfile'), icon: <UserOutlined /> },
          ]}
        />
      </div>
      {tab === 'profile'
        ? <ProfilePanel />
        : <OverviewPanel onOpenProfile={() => setTab('profile')} />}
    </div>
  )

  if (embedded) return content
  return <AppLayout>{content}</AppLayout>
}
