import { motion } from 'framer-motion'
import { useTranslation } from 'react-i18next'
import { useInViewAnimation, fadeUp } from '../shared/useInViewAnimation'
import SectionHeader from '../shared/SectionHeader'

const FLOW = [
  { key: 'problem', icon: '⚠️', border: '#DC2626', bg: '#FEF2F2', title: '#B91C1C' },
  { key: 'solution', icon: '🛠️', border: '#1565C0', bg: '#EFF6FF', title: '#003291' },
  { key: 'goal', icon: '🎯', border: '#16A34A', bg: '#F0FDF4', title: '#15803D' },
]

export default function Context() {
  const { ref, inView } = useInViewAnimation()
  const { t } = useTranslation()

  return (
    <motion.section
      ref={ref}
      initial="hidden"
      animate={inView ? 'visible' : 'hidden'}
      variants={fadeUp}
      className="landing-section"
      style={{ background: 'var(--paper)' }}
    >
      <div className="landing-container">
        <SectionHeader
          eyebrow={t('landing.context.eyebrow')}
          title={t('landing.context.title')}
        />

        <div style={{
          display: 'grid',
          gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))',
          gap: 48,
          alignItems: 'center',
        }}>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
            <p style={{ fontSize: 16, lineHeight: 1.7, color: 'var(--ink-700)', margin: 0 }}>
              {t('landing.context.p1')}
            </p>
            <p style={{ fontSize: 16, lineHeight: 1.7, color: 'var(--ink-700)', margin: 0 }}>
              {t('landing.context.p2')}
            </p>
            <p style={{ fontSize: 16, lineHeight: 1.7, color: 'var(--ink-700)', margin: 0 }}>
              {t('landing.context.p3')}
            </p>
          </div>

          <figure
            className="context-flow"
            style={{ margin: 0, display: 'flex', alignItems: 'stretch', justifyContent: 'center', gap: 10 }}
          >
            {FLOW.map((f, i) => (
              <div key={f.key} style={{ display: 'contents' }}>
                <div style={{
                  flex: '1 1 0',
                  minWidth: 0,
                  background: f.bg,
                  border: `2px solid ${f.border}`,
                  borderRadius: 14,
                  padding: '18px 14px',
                  textAlign: 'center',
                  boxShadow: '0 6px 18px -10px rgba(0,0,0,0.25)',
                }}>
                  <div style={{ fontSize: 26, lineHeight: 1, marginBottom: 8 }} aria-hidden>{f.icon}</div>
                  <div style={{ fontSize: 15, fontWeight: 700, color: f.title, marginBottom: 6 }}>
                    {t(`landing.context.flow.${f.key}.title`)}
                  </div>
                  <div style={{ fontSize: 12.5, lineHeight: 1.5, color: 'var(--ink-700)' }}>
                    {t(`landing.context.flow.${f.key}.desc`)}
                  </div>
                </div>
                {i < FLOW.length - 1 && (
                  <div className="context-flow-arrow" aria-hidden style={{ alignSelf: 'center', color: 'var(--ink-500)', fontSize: 22, fontWeight: 700 }}>→</div>
                )}
              </div>
            ))}
          </figure>
          <style>{`
            @media (max-width: 520px) {
              .context-flow { flex-direction: column; }
              .context-flow-arrow { transform: rotate(90deg); }
            }
          `}</style>
        </div>
      </div>
    </motion.section>
  )
}