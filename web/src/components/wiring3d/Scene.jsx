// The bench scene: lighting, table, parts, wires, signal flow, labels, camera.
import { useEffect, useRef } from 'react'
import * as THREE from 'three'
import { useFrame, useThree } from '@react-three/fiber'
import { OrbitControls, Environment, Lightformer, RoundedBox, Grid, Html, Line } from '@react-three/drei'
import { useTranslation } from 'react-i18next'
import { useBench } from './context'
import { PowerSupply, Ignition, Cluster, Bcm, Terminator, VciBox, Tablet, Cloud, ModelBox, Dlc, PowerJacks } from './models'
import Wires from './Wires'
import SignalFlow from './SignalFlow'
import { POS, BOX, HALOS, PROTOCOL_LABELS, CLOUD_LINK, CAMERA_PRESETS, COLORS } from './data'

// ── Camera preset animation + pan limits ───────────────────────────────────
function CameraRig({ preset }) {
  const { camera, controls, invalidate } = useThree()
  const anim = useRef(null)
  useEffect(() => {
    if (!controls || !preset) return
    const p = CAMERA_PRESETS[preset.id]
    anim.current = {
      t: 0,
      fromPos: camera.position.clone(), toPos: new THREE.Vector3(...p.pos),
      fromTgt: controls.target.clone(), toTgt: new THREE.Vector3(...p.target),
    }
    const stop = () => { anim.current = null }
    controls.addEventListener('start', stop)
    invalidate()
    return () => controls.removeEventListener('start', stop)
  }, [preset, controls, camera, invalidate])
  useFrame((_, dt) => {
    const a = anim.current
    if (!a || !controls) return
    a.t = Math.min(1, a.t + dt / 1.1)
    const e = 1 - Math.pow(1 - a.t, 3)
    camera.position.lerpVectors(a.fromPos, a.toPos, e)
    controls.target.lerpVectors(a.fromTgt, a.toTgt, e)
    controls.update()
    if (a.t >= 1) anim.current = null
    invalidate()
  })
  return null
}

const clampTarget = (e) => {
  const c = e?.target
  if (!c) return
  c.target.x = THREE.MathUtils.clamp(c.target.x, -11, 14)
  c.target.y = THREE.MathUtils.clamp(c.target.y, 0, 5)
  c.target.z = THREE.MathUtils.clamp(c.target.z, -4, 4)
}

// ── Selection halo (pulsing ring on the table) ─────────────────────────────
function Halo({ id, strong }) {
  const ref = useRef()
  const h = HALOS[id]
  useFrame(({ clock }) => {
    if (!ref.current) return
    const s = 1 + Math.sin(clock.elapsedTime * 3) * 0.04
    ref.current.scale.set(s, s, 1)
  })
  if (!h) return null
  return (
    <mesh ref={ref} position={[h.c[0], h.y ?? 0.025, h.c[1]]} rotation={[-Math.PI / 2, 0, 0]} raycast={() => null}>
      <ringGeometry args={[h.r * 0.93, h.r, 64]} />
      <meshBasicMaterial color={strong ? '#38bdf8' : '#93c5fd'} transparent opacity={strong ? 0.95 : 0.5} toneMapped={false} />
    </mesh>
  )
}

// ── DOM labels ─────────────────────────────────────────────────────────────
const PART_LABEL_POS = {
  psu: [POS.psu[0], 1.95, POS.psu[2]],
  box: [POS.box[0] - BOX.W / 2 + 0.2, BOX.H + 0.35, POS.box[2] + BOX.D / 2 + 0.2],
  ipc: [POS.ipc[0], BOX.H + 0.6, POS.ipc[2] - 0.9],
  dlc: [POS.dlc[0] - 0.5, BOX.H + 0.75, POS.dlc[2] + 0.2],
  bcm: [POS.bcm[0], 1.25, POS.bcm[2]],
  ignition: [POS.ignition[0], 1.45, POS.ignition[2] + 0.5],
  term1: [POS.term1[0], 0.85, POS.term1[2]],
  term2: [POS.term2[0] - 0.55, 1.15, POS.term2[2] + 1.05],
  mcp2515: [POS.mcp2515[0] - 0.3, 1.45, POS.mcp2515[2] - 1.1],
  stm32: [POS.stm32[0], 1.45, POS.stm32[2] - 1.4],
  cp2102: [POS.cp2102[0] + 0.3, 1.45, POS.cp2102[2] - 1.1],
  tablet: [POS.tablet[0], 5.0, POS.tablet[2] - 0.3],
  cloud: [POS.cloud[0], POS.cloud[1] + 1.35, POS.cloud[2]],
}

function Tag({ position, text, color, active, onClick, show = true }) {
  const bench = useBench()
  return (
    <Html position={position} center zIndexRange={[20, 0]} portal={bench.labelLayer}>
      <div
        onClick={onClick ? (e) => { e.stopPropagation(); onClick() } : undefined}
        onPointerDown={onClick ? (e) => e.stopPropagation() : undefined}
        onPointerUp={onClick ? (e) => e.stopPropagation() : undefined}
        style={{
          display: show ? 'block' : 'none',
          pointerEvents: onClick ? 'auto' : 'none',
          whiteSpace: 'nowrap', cursor: onClick ? 'pointer' : 'default', userSelect: 'none',
          font: '600 12px/1.1 Inter, "Segoe UI", sans-serif', color: '#f8fafc',
          padding: '4px 9px', borderRadius: 999,
          background: active ? 'rgba(14,165,233,0.92)' : 'rgba(15,23,42,0.78)',
          border: `1px solid ${color || 'rgba(148,163,184,0.45)'}`,
          boxShadow: active ? '0 0 18px rgba(56,189,248,0.7)' : '0 2px 8px rgba(0,0,0,0.35)',
          backdropFilter: 'blur(4px)', transition: 'background .2s, box-shadow .2s',
        }}
      >{text}</div>
    </Html>
  )
}

function Labels() {
  const bench = useBench()
  const { t } = useTranslation()
  // Labels stay mounted and are hidden via CSS (drei <Html> unmounts are racy under React 19)
  return (
    <>
      {Object.entries(PART_LABEL_POS).map(([id, p]) => (
        <Tag key={id} show={bench.labels} position={p} text={t(`wiring3d.parts.${id}.short`)} active={bench.selected === id || bench.hovered === id} onClick={() => bench.select(id)} />
      ))}
      {PROTOCOL_LABELS.map((l) => (
        <Tag key={l.text} show={bench.labels && (l.layer === 'cloud' || bench.layers[l.layer])} position={l.pos} text={l.text} color={l.color} />
      ))}
    </>
  )
}

const CLOUD_POINTS = new THREE.CatmullRomCurve3(CLOUD_LINK).getPoints(40)

function CloudLink() {
  const ref = useRef()
  useFrame((_, dt) => {
    if (ref.current) ref.current.material.dashOffset -= dt * 0.8
  })
  return <Line ref={ref} points={CLOUD_POINTS} color={COLORS.cloud} lineWidth={2.5} dashed dashSize={0.18} gapSize={0.12} transparent opacity={0.9} />
}

// ── Scene root ─────────────────────────────────────────────────────────────
export default function Scene({ preset, onCycleKey }) {
  const bench = useBench()
  const halos = [...new Set([bench.selected, bench.hovered].filter((id) => id && HALOS[id]))]
  return (
    <>
      <color attach="background" args={['#0b1220']} />
      <fog attach="fog" args={['#0b1220', 30, 70]} />
      <hemisphereLight args={['#cfe3ff', '#1b1f2a', 0.55]} />
      <directionalLight
        position={[7, 15, 9]} intensity={2.1} castShadow
        shadow-mapSize={[1024, 1024]} shadow-bias={-0.0004} shadow-normalBias={0.02}
        shadow-camera-left={-15} shadow-camera-right={15} shadow-camera-top={9} shadow-camera-bottom={-9}
        shadow-camera-near={1} shadow-camera-far={45}
      />
      <directionalLight position={[-10, 6, -8]} intensity={0.6} color="#7dd3fc" />
      <Environment resolution={128} frames={1}>
        <Lightformer form="rect" intensity={2.5} position={[0, 8, 0]} rotation-x={Math.PI / 2} scale={[20, 6, 1]} />
        <Lightformer form="rect" intensity={1.2} color="#bae6fd" position={[-10, 3, 6]} rotation-y={Math.PI / 3} scale={[8, 3, 1]} />
        <Lightformer form="rect" intensity={1} color="#fde68a" position={[10, 3, 6]} rotation-y={-Math.PI / 3} scale={[8, 3, 1]} />
        <Lightformer form="ring" intensity={1.5} position={[0, 4, -10]} scale={4} />
      </Environment>

      {/* bench table + ESD mat */}
      <RoundedBox args={[22, 0.5, 11.5]} radius={0.12} smoothness={3} position={[-0.8, -0.26, -0.3]} receiveShadow onClick={() => bench.select(null)}>
        <meshStandardMaterial color="#3b2f2a" roughness={0.75} />
      </RoundedBox>
      <mesh position={[-0.8, 0.004, -0.3]} rotation={[-Math.PI / 2, 0, 0]} receiveShadow onClick={(e) => { e.stopPropagation(); bench.select(null) }}>
        <planeGeometry args={[20.5, 10.5]} />
        <meshStandardMaterial color="#1c3d4f" roughness={0.9} />
      </mesh>
      <Grid position={[-0.8, 0.008, -0.3]} args={[20.5, 10.5]} cellSize={0.5} cellThickness={0.5} cellColor="#2f5d74" sectionSize={2.5} sectionThickness={1} sectionColor="#3f7d99" fadeDistance={60} infiniteGrid={false} />

      <PowerSupply />
      <Ignition onCycle={onCycleKey} />
      <ModelBox />
      <Cluster />
      <Dlc />
      <PowerJacks />
      <Bcm />
      <Terminator id="term1" position={POS.term1} />
      <VciBox />
      <Tablet />
      <Cloud />
      <Wires />
      <CloudLink />
      {bench.flowOn && <SignalFlow />}
      {halos.map((id) => <Halo key={id} id={id} strong={id === bench.selected} />)}
      <Labels />

      <OrbitControls
        makeDefault enableDamping dampingFactor={0.08}
        autoRotate={bench.autoRotate} autoRotateSpeed={0.5}
        minDistance={3} maxDistance={32} maxPolarAngle={Math.PI * 0.47}
        target={CAMERA_PRESETS.overview.target}
        onChange={clampTarget}
      />
      <CameraRig preset={preset} />
    </>
  )
}
