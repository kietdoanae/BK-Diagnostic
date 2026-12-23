import { useTranslation } from 'react-i18next'
import SectionHeader from '../shared/SectionHeader'

// Các bước của một buổi học, từ lúc mở bài đến lúc chấm điểm.
export default function UseCase() {
  const { t } = useTranslation()
  const steps = t('landing.useCase.steps', { returnObjects: true })

  return (
    <section id="quy-trinh" className="landing-section" style={{ background: 'var(--paper-soft)' }}>
      <div className="landing-container">
        <SectionHeader title={t('landing.useCase.title')} sub={t('landing.useCase.sub')} />

        <ol className="usecase-list" style={{ listStyle: 'none', margin: 0, padding: 0, maxWidth: 820 }}>
          {steps.map((s) => (
            <li
              key={s.num}
              style={{ display: 'grid', gridTemplateColumns: '32px 1fr', gap: 12, padding: '14px 0', borderTop: '1px solid var(--rule)' }}
            >
              <span style={{ fontSize: 15, fontWeight: 700, color: 'var(--ink-500)' }}>{s.num}.</span>
              <div>
                <div style={{ fontSize: 16, fontWeight: 600, color: 'var(--ink-900)', marginBottom: 2 }}>{s.title}</div>
                <div style={{ fontSize: 15, lineHeight: 1.6, color: 'var(--ink-700)' }}>{s.desc}</div>
              </div>
            </li>
          ))}
        </ol>
      </div>
    </section>
  )
}
