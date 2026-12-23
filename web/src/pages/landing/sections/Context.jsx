import { useTranslation } from 'react-i18next'
import SectionHeader from '../shared/SectionHeader'

export default function Context() {
  const { t } = useTranslation()
  const p = { fontSize: 16, lineHeight: 1.75, color: 'var(--ink-700)', margin: 0 }

  return (
    <section className="landing-section" style={{ background: 'var(--paper-soft)' }}>
      <div className="landing-container">
        <SectionHeader title={t('landing.context.title')} />
        <div style={{ display: 'flex', flexDirection: 'column', gap: 16, maxWidth: 820 }}>
          <p style={p}>{t('landing.context.p1')}</p>
          <p style={p}>{t('landing.context.p2')}</p>
          <p style={p}>{t('landing.context.p3')}</p>
        </div>
      </div>
    </section>
  )
}
