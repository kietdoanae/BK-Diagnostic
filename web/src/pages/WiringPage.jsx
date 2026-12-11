import { lazy, Suspense, useState } from 'react'
import { Segmented, Spin, Result, Button } from 'antd'
import { useTranslation } from 'react-i18next'
import AppLayout from '../components/AppLayout'
import Wiring3DErrorBoundary from '../components/wiring3d/Wiring3DErrorBoundary'
import { isWebGLAvailable } from '../components/wiring3d/webgl'

// three.js / R3F / drei live only in this lazily-loaded chunk
const Wiring3DView = lazy(() => import('../components/wiring3d/Wiring3DView'))

const MODE_KEY = 'bk_wiring_mode'

export default function WiringPage() {
  const { t, i18n } = useTranslation()
  const [webgl] = useState(isWebGLAvailable)
  const [mode, setMode] = useState(() => {
    const saved = localStorage.getItem(MODE_KEY)
    return saved === '2d' || saved === '3d' ? saved : '3d'
  })
  const changeMode = (m) => {
    setMode(m)
    localStorage.setItem(MODE_KEY, m)
  }
  const lang = i18n.language?.startsWith('en') ? 'en' : 'vi'

  const fallback2d = (title, sub) => (
    <Result
      status="warning"
      title={title}
      subTitle={sub}
      extra={<Button type="primary" onClick={() => changeMode('2d')}>{t('wiring3d.open2d')}</Button>}
    />
  )

  return (
    <AppLayout>
      <div style={{
        height: 'calc(100vh - 112px)',
        display: 'flex',
        flexDirection: 'column',
        borderRadius: 16,
        overflow: 'hidden',
        border: '1px solid #e8edf5',
        background: '#fff',
        boxShadow: '0 2px 12px rgba(0,0,0,0.06)',
      }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 12, padding: '8px 12px', borderBottom: '1px solid #e8edf5' }}>
          <Segmented
            value={mode}
            onChange={changeMode}
            options={[
              { label: t('wiring3d.mode3d'), value: '3d' },
              { label: t('wiring3d.mode2d'), value: '2d' },
            ]}
          />
          <span style={{ color: '#64748b', fontSize: 13 }}>
            {mode === '3d' ? t('wiring3d.subtitle3d') : t('wiring3d.subtitle2d')}
          </span>
        </div>
        <div style={{ flex: 1, minHeight: 0, position: 'relative' }}>
          {mode === '2d' ? (
            <iframe
              src={`/wiring_diagram.html?lang=${lang}`}
              style={{ width: '100%', height: '100%', border: 'none' }}
              title="Wiring Diagram"
            />
          ) : !webgl ? (
            fallback2d(t('wiring3d.noWebgl'), t('wiring3d.noWebglHint'))
          ) : (
            <Wiring3DErrorBoundary fallback={fallback2d(t('wiring3d.crashed'), t('wiring3d.noWebglHint'))}>
              <Suspense fallback={
                <div style={{ height: '100%', display: 'grid', placeItems: 'center', background: '#0b1220' }}>
                  <Spin size="large" description={t('wiring3d.loading')} />
                </div>
              }>
                <Wiring3DView />
              </Suspense>
            </Wiring3DErrorBoundary>
          )}
        </div>
      </div>
    </AppLayout>
  )
}
