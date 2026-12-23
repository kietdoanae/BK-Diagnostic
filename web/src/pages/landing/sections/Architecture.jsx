import { useTranslation } from 'react-i18next'
import SectionHeader from '../shared/SectionHeader'
import PipelineDiagram from '../shared/PipelineDiagram'

export default function Architecture() {
  const { t } = useTranslation()

  return (
    <section id="kien-truc" className="landing-section" style={{ background: 'var(--paper)' }}>
      <div className="landing-container">
        <SectionHeader
          title={t('landing.architecture.title')}
          sub={t('landing.architecture.sub')}
        />
        <PipelineDiagram />
      </div>
    </section>
  )
}
