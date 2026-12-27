import { useState } from 'react'
import { useTranslation } from 'react-i18next'
import SectionHeader from '../shared/SectionHeader'
import { LAB_ENABLED } from '../../../features'
import PlaceholderImage from '../shared/PlaceholderImage'

// Ảnh chụp màn hình thật của app trên máy tính bảng, xem public/landing/app/
const SCREEN_IMGS = [
  'app/active-test.webp', 'app/gauge-control.webp',
  ...(LAB_ENABLED ? ['app/lab-station.webp', 'app/prelab-quiz.webp'] : []),
]

export default function MobilePillar() {
  const { t } = useTranslation()
  const [shot, setShot] = useState(0)
  const SCREENS = t('landing.mobile.screens', { returnObjects: true })
  const FEATURES = t('landing.mobile.features', { returnObjects: true })
  const LAB_STEPS = t('landing.mobile.labSteps', { returnObjects: true })

  return (
    <section id="mobile" className="landing-section" style={{ background: 'var(--paper)' }}>
      <div className="landing-container">
        <SectionHeader title={t('landing.mobile.title')} sub={t('landing.mobile.sub')} />

        <div className="responsive-grid" style={{ display: 'grid', gridTemplateColumns: '5fr 7fr', gap: 40, alignItems: 'start', marginBottom: 40 }}>
          <dl style={{ margin: 0, display: 'flex', flexDirection: 'column', gap: 18 }}>
            {FEATURES.map((f, i) => (
              <div key={i}>
                <dt style={{ fontWeight: 600, fontSize: 15, color: 'var(--ink-900)', marginBottom: 2 }}>{f.title}</dt>
                <dd style={{ margin: 0, fontSize: 14.5, lineHeight: 1.6, color: 'var(--ink-700)' }}>{f.desc}</dd>
              </div>
            ))}
          </dl>

          <div style={{ display: 'flex', flexDirection: 'column', gap: 10, minWidth: 0 }}>
            <PlaceholderImage path={SCREEN_IMGS[shot]} alt={SCREENS[shot]?.title} ratio="16/10" />
            <div role="group" aria-label={t('landing.mobile.featuresTitle')} style={{ display: 'grid', gridTemplateColumns: 'repeat(4, minmax(0, 1fr))', gap: 8 }}>
              {SCREEN_IMGS.map((src, i) => (
                <button
                  key={src}
                  type="button"
                  aria-pressed={shot === i}
                  onClick={() => setShot(i)}
                  style={{
                    padding: 0,
                    border: shot === i ? '2px solid var(--bk-blue-500)' : '1px solid var(--rule)',
                    borderRadius: 8,
                    overflow: 'hidden',
                    background: 'var(--paper)',
                    cursor: 'pointer',
                    textAlign: 'left',
                  }}
                >
                  <img src={`/landing/${src}`} alt="" loading="lazy" style={{ display: 'block', width: '100%', aspectRatio: '16/10', objectFit: 'cover' }} />
                  <span style={{
                    display: 'block',
                    padding: '5px 8px',
                    fontSize: 12,
                    fontWeight: shot === i ? 600 : 400,
                    color: 'var(--ink-700)',
                    lineHeight: 1.3,
                  }}>{SCREENS[i]?.title}</span>
                </button>
              ))}
            </div>
          </div>
        </div>

        {LAB_ENABLED && <div style={{ maxWidth: 820 }}>
          <h3 style={{ margin: '0 0 8px', fontSize: 18, color: 'var(--ink-900)' }}>{t('landing.mobile.labTitle')}</h3>
          <p style={{ fontSize: 15, color: 'var(--ink-700)', lineHeight: 1.7, margin: '0 0 12px' }}>
            {t('landing.mobile.labDesc')}
          </p>
          <ol style={{ margin: 0, paddingLeft: 22, display: 'flex', flexDirection: 'column', gap: 6, fontSize: 15, lineHeight: 1.6, color: 'var(--ink-700)' }}>
            {LAB_STEPS.map((s, i) => (
              <li key={i}><strong style={{ color: 'var(--ink-900)', fontWeight: 600 }}>{s.label}</strong>: {s.sub}</li>
            ))}
          </ol>
        </div>}
      </div>

      <style>{`
        @media (max-width: 767px) {
          .landing-container .responsive-grid { grid-template-columns: 1fr !important; }
        }
      `}</style>
    </section>
  )
}
