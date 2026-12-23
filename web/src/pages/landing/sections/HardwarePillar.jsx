import { useTranslation } from 'react-i18next'
import SectionHeader from '../shared/SectionHeader'
import PlaceholderImage from '../shared/PlaceholderImage'

const h3 = { margin: '0 0 12px', fontSize: 17, color: 'var(--ink-900)' }
const ul = { margin: 0, paddingLeft: 20, display: 'flex', flexDirection: 'column', gap: 8, fontSize: 14.5, lineHeight: 1.6, color: 'var(--ink-700)' }

export default function HardwarePillar() {
  const { t } = useTranslation()

  const COMPONENTS = t('landing.hardware.components', { returnObjects: true })
  const PROTOCOLS = t('landing.hardware.protocols', { returnObjects: true })
  // [nhãn, giá trị, chữ đơn cách?]
  const SPECS = ['canBus', 'uart', 'frameFormat', 'power', 'termination'].map((k) => [
    t(`landing.hardware.specs.${k}`),
    t(`landing.hardware.specs.${k}Val`),
    k === 'frameFormat',
  ])

  return (
    <section className="landing-section" style={{ background: 'var(--paper-soft)' }}>
      <div className="landing-container">
        <SectionHeader title={t('landing.hardware.title')} sub={t('landing.hardware.sub')} />

        <div className="responsive-grid" style={{ display: 'grid', gridTemplateColumns: '5fr 7fr', gap: 40, alignItems: 'start' }}>
          <PlaceholderImage
            path="hardware/vci-box.webp"
            alt={t('landing.hardware.imgAlt')}
            ratio="4/3"
            caption={t('landing.hardware.imgCaption')}
          />

          <div style={{ display: 'flex', flexDirection: 'column', gap: 28 }}>
            <div>
              <h3 style={h3}>{t('landing.hardware.componentsTitle')}</h3>
              <ul style={ul}>{COMPONENTS.map((c, i) => <li key={i}>{c}</li>)}</ul>
            </div>

            <div>
              <h3 style={h3}>{t('landing.hardware.specsTitle')}</h3>
              <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 14 }}>
                <tbody>
                  {SPECS.map(([k, v, mono], i) => (
                    <tr key={i} style={{ borderTop: '1px solid var(--rule)' }}>
                      <td style={{ padding: '9px 12px 9px 0', color: 'var(--ink-500)', width: '32%', verticalAlign: 'top' }}>{k}</td>
                      <td style={{ padding: '9px 0', color: 'var(--ink-900)', fontFamily: mono ? 'var(--font-mono)' : 'inherit', fontSize: mono ? 13 : 14, overflowWrap: 'anywhere' }}>{v}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div>
              <h3 style={h3}>{t('landing.hardware.protocolsTitle')}</h3>
              <ul style={ul}>{PROTOCOLS.map((p, i) => <li key={i}>{p}</li>)}</ul>
            </div>
          </div>
        </div>
      </div>

      <style>{`
        @media (max-width: 767px) {
          .landing-container .responsive-grid { grid-template-columns: 1fr !important; }
        }
      `}</style>
    </section>
  )
}
