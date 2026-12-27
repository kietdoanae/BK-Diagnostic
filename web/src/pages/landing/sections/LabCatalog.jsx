import { useTranslation } from 'react-i18next'
import SectionHeader from '../shared/SectionHeader'

// Bốn phần của buổi thí nghiệm 4 giờ, học phần TR4021.
export default function LabCatalog() {
  const { t } = useTranslation()
  const items = t('landing.labCatalog.items', { returnObjects: true })

  return (
    <section id="lab" className="landing-section" style={{ background: 'var(--paper)' }}>
      <div className="landing-container">
        <SectionHeader title={t('landing.labCatalog.title')} sub={t('landing.labCatalog.sub')} />

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(260px, 1fr))', gap: 16 }}>
          {items.map((lab) => (
            <article key={lab.code} style={{ border: '1px solid var(--rule)', borderRadius: 10, padding: 20, background: 'var(--paper)' }}>
              <div style={{ fontSize: 13, color: 'var(--ink-500)', marginBottom: 4 }}>{lab.code}</div>
              <h3 style={{ margin: '0 0 8px', fontSize: 16, lineHeight: 1.35, color: 'var(--ink-900)' }}>{lab.title}</h3>
              <p style={{ margin: 0, fontSize: 14, lineHeight: 1.6, color: 'var(--ink-700)' }}>{lab.desc}</p>
            </article>
          ))}
        </div>
      </div>
    </section>
  )
}
