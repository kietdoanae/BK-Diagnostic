import { useState } from 'react'
import { useTranslation } from 'react-i18next'
import SectionHeader from '../shared/SectionHeader'
import PlaceholderImage from '../shared/PlaceholderImage'

// Ảnh chụp thật của web portal (giao diện tiếng Anh), xem public/landing/web/
const TAB_IMG_MAP = {
  live: 'web/live-view.webp',
  classes: 'web/classes.webp',
  grading: 'web/grading.webp',
  library: 'web/lab-library.webp',
  questions: 'web/question-bank.webp',
}

const h3 = { margin: '0 0 10px', fontSize: 16, color: 'var(--ink-900)' }
const ul = { margin: 0, paddingLeft: 20, display: 'flex', flexDirection: 'column', gap: 8, fontSize: 14.5, lineHeight: 1.6, color: 'var(--ink-700)' }

export default function WebPillar() {
  const [activeTab, setActiveTab] = useState('live')
  const { t } = useTranslation()

  const FOR_TEACHER = t('landing.webPillar.forTeacher', { returnObjects: true })
  const FOR_ADMIN = t('landing.webPillar.forAdmin', { returnObjects: true })
  const TABS = t('landing.webPillar.tabs', { returnObjects: true })
  const tab = TABS.find(x => x.key === activeTab) ?? TABS[0]

  return (
    <section id="web" className="landing-section" style={{ background: 'var(--paper-soft)' }}>
      <div className="landing-container">
        <SectionHeader title={t('landing.webPillar.title')} sub={t('landing.webPillar.sub')} />

        <div className="responsive-grid" style={{ display: 'grid', gridTemplateColumns: '4fr 8fr', gap: 40, alignItems: 'start' }}>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 24 }}>
            <div>
              <h3 style={h3}>{t('landing.webPillar.forTeacherLabel')}</h3>
              <ul style={ul}>{FOR_TEACHER.map((item, i) => <li key={i}>{item}</li>)}</ul>
            </div>
            <div>
              <h3 style={h3}>{t('landing.webPillar.forAdminLabel')}</h3>
              <ul style={ul}>{FOR_ADMIN.map((item, i) => <li key={i}>{item}</li>)}</ul>
            </div>
          </div>

          <div style={{ minWidth: 0 }}>
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: 4, borderBottom: '1px solid var(--rule)', marginBottom: 16 }}>
              {TABS.map(tb => (
                <button
                  key={tb.key}
                  type="button"
                  aria-pressed={activeTab === tb.key}
                  onClick={() => setActiveTab(tb.key)}
                  style={{
                    padding: '8px 12px',
                    background: 'none',
                    border: 'none',
                    cursor: 'pointer',
                    fontSize: 14,
                    fontWeight: activeTab === tb.key ? 600 : 400,
                    color: activeTab === tb.key ? 'var(--ink-900)' : 'var(--ink-500)',
                    borderBottom: activeTab === tb.key ? '2px solid var(--bk-navy-700)' : '2px solid transparent',
                    whiteSpace: 'nowrap',
                  }}
                >{tb.label}</button>
              ))}
            </div>
            <PlaceholderImage path={TAB_IMG_MAP[activeTab] || TAB_IMG_MAP.live} alt={tab.label} ratio="16/10" />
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
