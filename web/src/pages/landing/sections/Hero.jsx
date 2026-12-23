import { Button } from 'antd'
import { useTranslation } from 'react-i18next'
import PlaceholderImage from '../shared/PlaceholderImage'

function scrollTo(id) {
  document.getElementById(id)?.scrollIntoView({ behavior: 'smooth' })
}

export default function Hero() {
  const { t } = useTranslation()

  return (
    <section id="tong-quan" style={{ paddingTop: 112, paddingBottom: 56, background: 'var(--paper)' }}>
      <div className="landing-container">
        <p style={{ margin: '0 0 12px', fontSize: 14, color: 'var(--ink-500)' }}>
          {t('landing.hero.badge')}
        </p>

        <h1 style={{
          fontSize: 'clamp(28px, 4.2vw, 44px)',
          fontWeight: 700,
          lineHeight: 1.2,
          margin: '0 0 16px',
          letterSpacing: '-0.015em',
          color: 'var(--ink-900)',
          maxWidth: 900,
        }}>
          {t('landing.hero.title').split('\n').map((line, i) => (
            <span key={i} style={{ display: 'block' }}>{line}</span>
          ))}
        </h1>

        <p style={{
          fontSize: 'clamp(15px, 1.8vw, 18px)',
          lineHeight: 1.7,
          color: 'var(--ink-700)',
          maxWidth: 720,
          margin: '0 0 28px',
        }}>
          {t('landing.hero.desc')}
        </p>

        <div style={{ display: 'flex', gap: 12, flexWrap: 'wrap', marginBottom: 40 }}>
          <Button type="primary" size="large" onClick={() => scrollTo('kien-truc')} style={{ fontWeight: 600 }}>
            {t('landing.hero.btnExplore')}
          </Button>
          <Button size="large" onClick={() => scrollTo('lab')} style={{ fontWeight: 600 }}>
            {t('landing.hero.btnLab')}
          </Button>
        </div>

        <PlaceholderImage
          path="hero/bk-diagnostic-system.webp"
          alt={t('landing.hero.imgAlt')}
          ratio="16/9"
          caption={t('landing.hero.imgCaption')}
        />
      </div>
    </section>
  )
}
