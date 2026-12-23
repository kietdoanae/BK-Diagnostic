import { useTranslation } from 'react-i18next'
import SectionHeader from '../shared/SectionHeader'

const LABEL = { fontSize: 13, color: 'var(--ink-500)', marginBottom: 4 }
const NAME = { fontSize: 17, fontWeight: 600, color: 'var(--ink-900)', marginBottom: 4 }
const TEXT = { fontSize: 15, lineHeight: 1.6, color: 'var(--ink-700)' }

// Tác giả, giảng viên hướng dẫn và đồ án trước được kế thừa.
export default function Team() {
  const { t } = useTranslation()
  const members = t('landing.team.members', { returnObjects: true })
  const prior = t('landing.team.prior', { returnObjects: true })

  return (
    <section id="team" className="landing-section" style={{ background: 'var(--paper-soft)' }}>
      <div className="landing-container">
        <SectionHeader title={t('landing.team.title')} sub={t('landing.team.sub')} />

        <div className="team-grid">
          {members.map((m) => (
            <div key={m.name}>
              <div style={LABEL}>{m.role}</div>
              <div style={NAME}>{m.name}</div>
              {m.mssv && <div style={TEXT}>{t('landing.team.mssvLabel')}: {m.mssv}</div>}
              <div style={TEXT}>{m.work}</div>
            </div>
          ))}
          <div>
            <div style={LABEL}>{t('landing.team.advisorLabel')}</div>
            <div style={NAME}>{t('landing.team.advisorName')}</div>
            <div style={TEXT}>{t('landing.team.advisorAffiliation')}</div>
          </div>
          <div>
            <div style={LABEL}>{prior.role}</div>
            <div style={TEXT}>{prior.text}</div>
          </div>
        </div>
      </div>
      <style>{`
        .team-grid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 32px; }
        @media (max-width: 900px) { .team-grid { grid-template-columns: 1fr; gap: 20px; } }
      `}</style>
    </section>
  )
}
