import { useParams, useSearchParams, Navigate } from 'react-router-dom'
import { ExperimentOutlined, DatabaseOutlined } from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import AppLayout from '../components/AppLayout'
import { PageHero } from '../components/shell/ShellParts'
import LabsAdminTab from './admin/LabsAdminTab'
import QuestionBankTab from './teach/QuestionBankTab'

const SECTIONS = {
  labs: { Icon: ExperimentOutlined, label: 'nav.labLibrary', Body: LabsAdminTab },
  qbank: { Icon: DatabaseOutlined, label: 'nav.qbank', Body: QuestionBankTab },
}

/** /teach/labs (lab library) and /teach/qbank. Classes, students and grading live under /classes. */
export default function TeachPage() {
  const { section } = useParams()
  const [params] = useSearchParams()
  const { t } = useTranslation()

  // Old links (/teach?tab=x, /teach/classes, /teach/sessions, /teach/grading)
  const want = section || params.get('tab')
  if (!SECTIONS[want]) return <Navigate to={want === 'sessions' ? '/debug/sessions' : '/classes'} replace />
  if (want !== section) return <Navigate to={`/teach/${want}`} replace />

  const { Icon, label, Body } = SECTIONS[section]
  return (
    <AppLayout>
      <div style={{ maxWidth: 1400, margin: '0 auto', width: '100%' }}>
        <PageHero title={t(label)} subtitle={t(`pageSub.${section}`)} icon={<Icon />} />
        <Body />
      </div>
    </AppLayout>
  )
}
