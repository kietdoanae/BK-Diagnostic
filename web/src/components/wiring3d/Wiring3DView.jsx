// Interactive 3D wiring view (lazy-loaded chunk: three + R3F + drei live here only).
import { Suspense, useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { Canvas } from '@react-three/fiber'
import { PerformanceMonitor } from '@react-three/drei'
import { Button, Switch, Segmented, Tooltip } from 'antd'
import { CloseOutlined } from '@ant-design/icons'
import { AnimatePresence, motion } from 'framer-motion'
import { useTranslation } from 'react-i18next'
import { BenchContext } from './context'
import Scene from './Scene'
import { LAYERS, WIRE_BY_ID, PART_ROWS, LAYER_ROWS, KEY_POSITIONS, CAMERA_PRESETS, COLORS } from './data'

const glass = {
  background: 'rgba(15,23,42,0.72)',
  border: '1px solid rgba(148,163,184,0.25)',
  borderRadius: 14,
  backdropFilter: 'blur(10px)',
  boxShadow: '0 8px 28px rgba(0,0,0,0.35)',
  color: '#e2e8f0',
}

function Rows({ rows, t }) {
  return (
    <div style={{ display: 'grid', gridTemplateColumns: 'auto 1fr', gap: '6px 12px', marginTop: 12, fontSize: 12.5 }}>
      {rows.map(([k, val]) => (
        <div key={k + val} style={{ display: 'contents' }}>
          <span style={{ color: '#94a3b8', whiteSpace: 'nowrap' }}>{t(`wiring3d.rows.${k}`)}</span>
          <span style={{ color: '#f1f5f9', fontFamily: 'ui-monospace, Consolas, monospace', fontSize: 12, wordBreak: 'break-word' }}>{val}</span>
        </div>
      ))}
    </div>
  )
}

function InfoPanel({ id, keyPos, setKey, onClose }) {
  const { t } = useTranslation()
  const wire = WIRE_BY_ID[id]
  const layer = wire?.layer
  const layerColor = layer ? LAYERS.find((l) => l.id === layer)?.color : null
  return (
    <motion.div
      key={id}
      initial={{ opacity: 0, x: 24 }} animate={{ opacity: 1, x: 0 }} exit={{ opacity: 0, x: 24 }}
      transition={{ duration: 0.22 }}
      style={{ ...glass, position: 'absolute', zIndex: 60, top: 64, right: 12, width: 330, maxHeight: 'calc(100% - 128px)', overflowY: 'auto', padding: '14px 16px' }}
    >
      <div style={{ display: 'flex', alignItems: 'flex-start', gap: 8 }}>
        <div style={{ flex: 1 }}>
          {wire ? (
            <>
              <div style={{ display: 'inline-flex', alignItems: 'center', gap: 6, fontSize: 11, fontWeight: 700, letterSpacing: 0.6, textTransform: 'uppercase', color: layerColor }}>
                <span style={{ width: 8, height: 8, borderRadius: 4, background: layerColor }} />
                {t(`wiring3d.layers.${layer}`)}
              </div>
              <div style={{ fontSize: 15, fontWeight: 700, color: '#fff', marginTop: 4 }}>{wire.from} → {wire.to}</div>
            </>
          ) : (
            <>
              <div style={{ fontSize: 11, fontWeight: 700, letterSpacing: 0.6, textTransform: 'uppercase', color: '#7dd3fc' }}>{t('wiring3d.component')}</div>
              <div style={{ fontSize: 16, fontWeight: 700, color: '#fff', marginTop: 2 }}>{t(`wiring3d.parts.${id}.name`)}</div>
            </>
          )}
        </div>
        <Button type="text" size="small" icon={<CloseOutlined style={{ color: '#cbd5e1' }} />} onClick={onClose} aria-label={t('wiring3d.close')} />
      </div>
      <div style={{ fontSize: 13, color: '#cbd5e1', marginTop: 8, lineHeight: 1.5 }}>
        {wire ? t(`wiring3d.layerDesc.${layer}`) : t(`wiring3d.parts.${id}.role`)}
      </div>
      {wire?.cable && (
        <div style={{ display: 'flex', alignItems: 'center', gap: 6, marginTop: 10, fontSize: 12 }}>
          {wire.cable.map((c) => <span key={c} style={{ display: 'inline-block', width: 18, height: 4, borderRadius: 2, background: c }} />)}
          <span>{t('wiring3d.cableNote')}</span>
        </div>
      )}
      {wire?.kind === 'pair' && !wire.cable && (
        <div style={{ display: 'flex', gap: 10, marginTop: 10, fontSize: 12 }}>
          <span><span style={{ display: 'inline-block', width: 18, height: 4, borderRadius: 2, background: COLORS.canh, marginRight: 6, verticalAlign: 'middle' }} />CAN_H</span>
          <span><span style={{ display: 'inline-block', width: 18, height: 4, borderRadius: 2, background: COLORS.canl, marginRight: 6, verticalAlign: 'middle' }} />CAN_L</span>
        </div>
      )}
      {wire?.ign && <div style={{ marginTop: 10, fontSize: 12, color: '#fda4af' }}>{t('wiring3d.ignNote')}</div>}
      <Rows rows={wire ? LAYER_ROWS[layer] : PART_ROWS[id.startsWith('term') ? 'term' : id]} t={t} />
      {id === 'ignition' && (
        <div style={{ marginTop: 14 }}>
          <div style={{ fontSize: 12, color: '#94a3b8', marginBottom: 6 }}>{t('wiring3d.keyPosition')}</div>
          <Segmented size="small" block value={keyPos} onChange={setKey} options={KEY_POSITIONS.map((p) => ({ label: p, value: p }))} />
          <div style={{ fontSize: 11.5, color: '#94a3b8', marginTop: 6 }}>{t('wiring3d.keyHint')}</div>
        </div>
      )}
    </motion.div>
  )
}

export default function Wiring3DView() {
  const { t } = useTranslation()
  const [selected, setSelected] = useState(null)
  const [hovered, setHovered] = useState(null)
  const [hoveredLayer, setHoveredLayer] = useState(null)
  const [layers, setLayers] = useState({ power: true, can: true, spi: true, uart: true, usb: true })
  const [flowOn, setFlowOn] = useState(true)
  const [autoRotate, setAutoRotate] = useState(false)
  const [labels, setLabels] = useState(true)
  const [keyPos, setKeyPos] = useState('RUN')
  const [preset, setPreset] = useState({ id: 'overview', n: 0 })
  const [dpr, setDpr] = useState(1.5)
  const labelLayer = useRef(null)
  const startTimer = useRef(null)
  const afterStart = useRef(false)

  // START is momentary: spring back to RUN
  useEffect(() => {
    clearTimeout(startTimer.current)
    if (keyPos === 'START') {
      afterStart.current = true
      startTimer.current = setTimeout(() => setKeyPos('RUN'), 1100)
    }
    return () => clearTimeout(startTimer.current)
  }, [keyPos])

  const setKey = useCallback((p) => {
    if (p !== 'RUN') afterStart.current = false
    setKeyPos(p)
  }, [])

  const cycleKey = useCallback(() => {
    setSelected('ignition')
    setKeyPos((k) => {
      if (k === 'RUN' && afterStart.current) { afterStart.current = false; return 'LOCK' }
      const i = KEY_POSITIONS.indexOf(k)
      return KEY_POSITIONS[(i + 1) % KEY_POSITIONS.length]
    })
  }, [])

  useEffect(() => () => { document.body.style.cursor = '' }, [])

  const bench = useMemo(() => ({
    selected, hovered, setHovered, hoveredLayer, labelLayer,
    select: (id) => setSelected((cur) => (id && cur === id && !WIRE_BY_ID[id] ? cur : id)),
    layers, flowOn, autoRotate, labels, keyPos,
    ignOn: keyPos !== 'LOCK',
    focusLayer: selected && WIRE_BY_ID[selected] ? WIRE_BY_ID[selected].layer : null,
  }), [selected, hovered, hoveredLayer, layers, flowOn, autoRotate, labels, keyPos])

  const animating = flowOn || autoRotate || selected != null
  const views = Object.keys(CAMERA_PRESETS)

  return (
    <div style={{ position: 'relative', width: '100%', height: '100%', background: 'radial-gradient(ellipse at 50% 30%, #13223d 0%, #0b1220 70%)' }}>
      <BenchContext.Provider value={bench}>
        <Canvas
          shadows="percentage"
          dpr={[1, dpr]}
          frameloop={animating ? 'always' : 'demand'}
          camera={{ position: CAMERA_PRESETS.overview.pos, fov: 40, near: 0.1, far: 150 }}
          gl={{ antialias: true, powerPreference: 'high-performance' }}
          onPointerMissed={() => setSelected(null)}
          style={{ position: 'absolute', inset: 0 }}
        >
          <PerformanceMonitor onDecline={() => setDpr(1)} onIncline={() => setDpr(1.5)} />
          <Suspense fallback={null}>
            <Scene preset={preset} onCycleKey={cycleKey} />
          </Suspense>
        </Canvas>
      </BenchContext.Provider>
      {/* DOM layer for drei <Html> labels: owned by us so Canvas unmount cannot race with label cleanup */}
      <div ref={labelLayer} style={{ position: 'absolute', inset: 0, zIndex: 10, pointerEvents: 'none', overflow: 'hidden' }} />

      {/* top toolbar */}
      <div style={{ ...glass, position: 'absolute', zIndex: 50, top: 12, left: 12, right: 12, display: 'flex', flexWrap: 'wrap', alignItems: 'center', gap: 8, padding: '8px 12px' }}>
        <span style={{ fontSize: 12, color: '#94a3b8', marginRight: 2 }}>{t('wiring3d.view')}</span>
        {views.map((v) => (
          <Button
            key={v} size="small" shape="round"
            type={preset.id === v ? 'primary' : 'default'}
            ghost={preset.id !== v}
            onClick={() => setPreset((p) => ({ id: v, n: p.n + 1 }))}
            style={preset.id === v ? undefined : { color: '#e2e8f0', borderColor: 'rgba(148,163,184,0.45)' }}
          >{t(`wiring3d.views.${v}`)}</Button>
        ))}
        <div style={{ flex: 1 }} />
        <label style={{ display: 'inline-flex', alignItems: 'center', gap: 6, fontSize: 12.5 }}>
          <Switch size="small" checked={flowOn} onChange={setFlowOn} /> {t('wiring3d.signalFlow')}
        </label>
        <label style={{ display: 'inline-flex', alignItems: 'center', gap: 6, fontSize: 12.5 }}>
          <Switch size="small" checked={autoRotate} onChange={setAutoRotate} /> {t('wiring3d.autoRotate')}
        </label>
        <label style={{ display: 'inline-flex', alignItems: 'center', gap: 6, fontSize: 12.5 }}>
          <Switch size="small" checked={labels} onChange={setLabels} /> {t('wiring3d.labels')}
        </label>
      </div>

      {/* layer toggles */}
      <div style={{ ...glass, position: 'absolute', zIndex: 50, left: 12, bottom: 12, padding: '8px 10px', display: 'flex', flexWrap: 'wrap', gap: 6, alignItems: 'center', maxWidth: 'calc(100% - 24px)' }}>
        <span style={{ fontSize: 12, color: '#94a3b8', marginRight: 2 }}>{t('wiring3d.layersTitle')}</span>
        {LAYERS.map((l) => {
          const on = layers[l.id]
          return (
            <Tooltip key={l.id} title={t(`wiring3d.layerDesc.${l.id}`)}>
              <button
                type="button"
                onClick={() => setLayers((s) => ({ ...s, [l.id]: !s[l.id] }))}
                onMouseEnter={() => setHoveredLayer(l.id)}
                onMouseLeave={() => setHoveredLayer(null)}
                aria-pressed={on}
                style={{
                  display: 'inline-flex', alignItems: 'center', gap: 6, cursor: 'pointer',
                  padding: '4px 10px', borderRadius: 999, fontSize: 12.5, fontWeight: 600,
                  color: on ? '#0f172a' : '#cbd5e1',
                  background: on ? l.color : 'transparent',
                  border: `1px solid ${on ? l.color : 'rgba(148,163,184,0.45)'}`,
                  transition: 'all .15s',
                }}
              >
                <span style={{ width: 8, height: 8, borderRadius: 4, background: on ? '#0f172a' : l.color, opacity: on ? 0.55 : 1 }} />
                {t(`wiring3d.layers.${l.id}`)}
              </button>
            </Tooltip>
          )
        })}
        <span style={{ fontSize: 12, color: '#94a3b8', marginLeft: 8 }}>
          {t('wiring3d.keyPosition')}: <b style={{ color: keyPos === 'LOCK' ? '#94a3b8' : '#4ade80' }}>{keyPos}</b>
        </span>
      </div>

      {/* hint */}
      <div style={{ position: 'absolute', right: 14, bottom: 16, fontSize: 11.5, color: 'rgba(203,213,225,0.75)', pointerEvents: 'none', textAlign: 'right' }}>
        {t('wiring3d.hint')}
      </div>

      <AnimatePresence>
        {selected && (
          <InfoPanel key={selected} id={selected} keyPos={keyPos} setKey={setKey} onClose={() => setSelected(null)} />
        )}
      </AnimatePresence>
    </div>
  )
}
