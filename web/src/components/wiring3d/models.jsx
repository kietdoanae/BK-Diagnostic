// Stylised but recognisable models of the bench parts, built from primitives.
import { useEffect, useMemo, useRef } from 'react'
import * as THREE from 'three'
import { useFrame } from '@react-three/fiber'
import { RoundedBox, Float, Html, useTexture as useImageTexture } from '@react-three/drei'
import { useBench, interactHandlers } from './context'
import { Pcb, Chip, PinHeader, Resistor, Connector, LabelPlane } from './primitives'
import { MAT } from './materials'
import {
  makeClusterFace, makeKeyRing, makeKeyBadge, makeTabletScreen, makePsuDisplay, makePerfboard,
  IPC_FACE, IPC_GAUGES, gaugeAngle,
} from './textures'
import {
  POS, KEY_ANGLES, TABLET_TILT, TABLET_SCREEN_Y, MCP_HEADER, MCP_TERMINAL,
  BP_LEFT, BP_RIGHT, CP_HEADER, GTB_X, BOX, DB9, TABLET_PORT_LOCAL,
} from './data'

function useTexture(factory) {
  const tex = useMemo(() => factory(), [factory])
  useEffect(() => () => tex.dispose(), [tex])
  return tex
}

function Selectable({ id, children, onClickOverride, ...props }) {
  const bench = useBench()
  const h = interactHandlers(bench, id)
  if (onClickOverride) {
    h.onClick = (e) => { e.stopPropagation(); onClickOverride() }
  }
  return <group {...h} {...props}>{children}</group>
}

// Tiny pin-name tags shown when a board is selected
// Always mounted (hidden via CSS) — avoids drei <Html> unmount races under React 19.
function PinTags({ pins, show, color = '#e2e8f0' }) {
  const bench = useBench()
  return pins.map(([name, p], i) => (
    <Html key={name + p.join(',')} position={[p[0] + (i % 2 ? Math.sign(p[0]) * 0.28 : 0), p[1], p[2]]} center zIndexRange={[30, 0]} portal={bench.labelLayer} style={{ pointerEvents: 'none' }}>
      <div style={{
        display: show ? 'block' : 'none',
        font: '600 9.5px/1 ui-monospace, Consolas, monospace', color, whiteSpace: 'nowrap',
        background: 'rgba(15,23,42,0.85)', padding: '2px 4px', borderRadius: 4, border: '1px solid rgba(148,163,184,0.35)',
      }}>{name}</div>
    </Html>
  ))
}

// ── 12 V bench power supply ────────────────────────────────────────────────
export function PowerSupply() {
  const display = useTexture(makePsuDisplay)
  return (
    <Selectable id="psu" position={POS.psu}>
      <RoundedBox args={[2.4, 1.5, 1.9]} radius={0.08} smoothness={3} position={[0, 0.78, 0]} castShadow receiveShadow>
        <meshStandardMaterial color="#cfd5dd" metalness={0.35} roughness={0.45} />
      </RoundedBox>
      <mesh position={[0, 0.78, 0.952]}>
        <planeGeometry args={[2.25, 1.35]} />
        <meshStandardMaterial color="#2b3038" roughness={0.6} />
      </mesh>
      <mesh position={[-0.45, 1.08, 0.956]}>
        <planeGeometry args={[1.1, 0.41]} />
        <meshStandardMaterial map={display} emissiveMap={display} emissive="#ffffff" emissiveIntensity={1.4} toneMapped={false} />
      </mesh>
      {[[0.5, 1.08], [0.85, 1.08], [0.5, 0.68], [0.85, 0.68]].map(([x, y], i) => (
        <mesh key={i} position={[x, y, 1.0]} rotation={[Math.PI / 2, 0, 0]} castShadow>
          <cylinderGeometry args={[0.11, 0.12, 0.12, 24]} />
          <meshStandardMaterial color={i < 2 ? '#111827' : '#374151'} metalness={0.3} roughness={0.4} />
        </mesh>
      ))}
      {[[0.35, '#dc2626'], [0.75, '#111111']].map(([x, c]) => (
        <group key={x} position={[x, 0.35, 0.95]}>
          <mesh rotation={[Math.PI / 2, 0, 0]} position={[0, 0, 0.08]} castShadow>
            <cylinderGeometry args={[0.08, 0.09, 0.16, 20]} />
            <meshStandardMaterial color={c} roughness={0.35} />
          </mesh>
          <mesh rotation={[Math.PI / 2, 0, 0]} position={[0, 0, 0.18]}>
            <cylinderGeometry args={[0.035, 0.035, 0.1, 12]} />
            <meshStandardMaterial {...MAT.gold} />
          </mesh>
        </group>
      ))}
      <LabelPlane lines={['DC POWER SUPPLY', '0–30 V adj.']} size={[0.9, 0.22]} opts={{ w: 512, h: 128, bg: '#2b3038', fg: '#e5e7eb', size: 44 }} position={[-0.45, 0.62, 0.956]} />
      {[[-1, -0.8], [1, -0.8], [-1, 0.8], [1, 0.8]].map(([x, z], i) => (
        <mesh key={i} position={[x, 0.02, z]}>
          <cylinderGeometry args={[0.1, 0.1, 0.04, 12]} />
          <meshStandardMaterial color="#111" />
        </mesh>
      ))}
    </Selectable>
  )
}

// ── Ford Ranger ignition lock cylinder + key ───────────────────────────────
function keyHeadGeometry() {
  const s = new THREE.Shape()
  s.moveTo(0, -0.07)
  s.lineTo(0.1, -0.17)
  s.quadraticCurveTo(0.6, -0.27, 0.6, 0)
  s.quadraticCurveTo(0.6, 0.27, 0.1, 0.17)
  s.lineTo(0, 0.07)
  s.closePath()
  const g = new THREE.ExtrudeGeometry(s, { depth: 0.1, bevelEnabled: true, bevelThickness: 0.025, bevelSize: 0.025, bevelSegments: 3, curveSegments: 16 })
  g.translate(0, 0, -0.05)
  return g
}

export function Ignition({ onCycle }) {
  const bench = useBench()
  const ring = useTexture(makeKeyRing)
  const badge = useTexture(makeKeyBadge)
  const head = useMemo(() => keyHeadGeometry(), [])
  useEffect(() => () => head.dispose(), [head])
  const keyRef = useRef()
  const target = KEY_ANGLES[bench.keyPos]
  useFrame(({ invalidate }, dt) => {
    const k = keyRef.current
    if (!k) return
    const d = target - k.rotation.z
    if (Math.abs(d) > 0.002) {
      k.rotation.z += d * Math.min(1, dt * 10)
      invalidate()
    }
  })
  // Lock assembly sits INSIDE the model box; only the bezel + key show through
  // the round hole in the front face (owner's description, 2026-12-15).
  return (
    <Selectable id="ignition" onClickOverride={onCycle} position={POS.ignition}>
      {/* lock body + switch inside the box */}
      <mesh position={[0, 0, -0.55]} rotation={[Math.PI / 2, 0, 0]} castShadow>
        <cylinderGeometry args={[0.22, 0.22, 1.0, 28]} />
        <meshStandardMaterial color="#3f444c" metalness={0.7} roughness={0.35} />
      </mesh>
      <Connector color="#111827" size={[0.38, 0.22, 0.26]} position={[0, -0.05, -1.12]} />
      {/* round hole rim in the front wall */}
      <mesh position={[0, 0, 0.012]}>
        <ringGeometry args={[0.3, 0.37, 48]} />
        <meshStandardMaterial color="#0b0c0e" roughness={0.6} side={THREE.DoubleSide} />
      </mesh>
      {/* bezel + position ring */}
      <group position={[0, 0, 0.02]}>
        <mesh position={[0, 0, -0.005]}>
          <circleGeometry args={[0.3, 48]} />
          <meshStandardMaterial map={ring} roughness={0.5} />
        </mesh>
        <mesh>
          <torusGeometry args={[0.16, 0.035, 16, 48]} />
          <meshStandardMaterial {...MAT.chrome} />
        </mesh>
        <mesh rotation={[Math.PI / 2, 0, 0]} position={[0, 0, 0.005]}>
          <cylinderGeometry args={[0.14, 0.14, 0.04, 32]} />
          <meshStandardMaterial color="#9ca3af" metalness={0.9} roughness={0.25} />
        </mesh>
        {/* key (rotates about the lock axis) */}
        <group ref={keyRef}>
          <mesh position={[0, 0, 0.05]}>
            <boxGeometry args={[0.03, 0.12, 0.06]} />
            <meshStandardMaterial {...MAT.chrome} />
          </mesh>
          <mesh position={[0, 0, 0.12]} rotation={[Math.PI / 2, 0, 0]}>
            <cylinderGeometry args={[0.06, 0.07, 0.1, 20]} />
            <meshStandardMaterial color="#16181c" roughness={0.6} />
          </mesh>
          <mesh geometry={head} position={[0, 0, 0.15]} rotation={[0, -Math.PI / 2, 0]} castShadow>
            <meshStandardMaterial color="#16181c" roughness={0.55} />
          </mesh>
          {[1, -1].map((s) => (
            <mesh key={s} position={[s * 0.079, 0, 0.5]} rotation={[0, s * Math.PI / 2, 0]}>
              <planeGeometry args={[0.24, 0.24]} />
              <meshStandardMaterial map={badge} roughness={0.4} />
            </mesh>
          ))}
          {[0.3, 0.4].map((z) => (
            <mesh key={z} position={[0.08, 0.1, z]} rotation={[0, 0, Math.PI / 2]}>
              <cylinderGeometry args={[0.035, 0.035, 0.02, 16]} />
              <meshStandardMaterial color="#2a2d33" roughness={0.7} />
            </mesh>
          ))}
        </group>
      </group>
    </Selectable>
  )
}

// ── Ford Ranger instrument cluster (IPC) ───────────────────────────────────
export function Cluster() {
  const bench = useBench()
  const face = useTexture(makeClusterFace)
  const faceMat = useRef()
  const tach = useRef()
  const speed = useRef()
  const state = useRef({ light: 0.03, tach: 0, speed: 0, sweepT: -1, lastKey: 'LOCK' })

  useFrame(({ clock, invalidate }, dt) => {
    const s = state.current
    const key = bench.keyPos
    const on = key === 'RUN' || key === 'START'
    if (on && !(s.lastKey === 'RUN' || s.lastKey === 'START')) s.sweepT = 0 // needle sweep on wake-up
    s.lastKey = key
    const lightTarget = on ? 1.15 : key === 'ACC' ? 0.3 : 0.03
    let tachT = 0, speedT = 0
    if (s.sweepT >= 0) {
      s.sweepT += dt
      const p = Math.min(1, s.sweepT / 1.8)
      tachT = speedT = Math.sin(p * Math.PI)
      if (p >= 1) s.sweepT = -1
    } else if (key === 'START') {
      tachT = (250 + Math.sin(clock.elapsedTime * 40) * 40) / 7000
    } else if (key === 'RUN' && bench.flowOn) {
      tachT = (3000 + Math.sin(clock.elapsedTime * 0.9) * 500) / 7000
      speedT = (60 + Math.sin(clock.elapsedTime * 0.5) * 10) / 220
    }
    const k = Math.min(1, dt * (s.sweepT >= 0 ? 20 : 4))
    s.tach += (tachT - s.tach) * k
    s.speed += (speedT - s.speed) * k
    s.light += (lightTarget - s.light) * Math.min(1, dt * 5)
    if (faceMat.current) faceMat.current.emissiveIntensity = s.light
    if (tach.current) tach.current.rotation.z = gaugeAngle(s.tach) - Math.PI / 2
    if (speed.current) speed.current.rotation.z = gaugeAngle(s.speed) - Math.PI / 2
    const busy = s.sweepT >= 0 || Math.abs(tachT - s.tach) > 0.002 || Math.abs(speedT - s.speed) > 0.002 || Math.abs(lightTarget - s.light) > 0.005
    if (busy) invalidate()
  })

  const fz = 0.41
  const sc = 1.25 // cluster spans almost the whole panel width (photo)
  // Mounted face-up on the box top panel: rotate the upright model so its face points up.
  return (
    <Selectable id="ipc" position={[POS.ipc[0], POS.ipc[1] + 0.12 - fz * sc, POS.ipc[2]]} rotation={[-Math.PI / 2, 0, 0]} scale={sc}>
      <group position={[0, -1.35, 0]}>
      {/* housing */}
      <RoundedBox args={[4.3, 1.8, 0.8]} radius={0.22} smoothness={4} position={[0, 1.35, 0]} castShadow receiveShadow>
        <meshStandardMaterial color="#121418" roughness={0.7} />
      </RoundedBox>
      {/* face (backlit texture) */}
      <mesh position={[0, IPC_FACE.cy, fz]}>
        <planeGeometry args={[IPC_FACE.w, IPC_FACE.h]} />
        <meshStandardMaterial ref={faceMat} map={face} emissiveMap={face} emissive="#ffffff" emissiveIntensity={0.03} roughness={0.35} toneMapped={false} />
      </mesh>
      {/* chrome rings, needles, caps */}
      {[[IPC_GAUGES.tach, tach], [IPC_GAUGES.speed, speed]].map(([g, ref], i) => (
        <group key={i} position={[g.x, g.y, fz]}>
          <mesh position={[0, 0, 0.02]}>
            <torusGeometry args={[g.r + 0.03, 0.04, 16, 64]} />
            <meshStandardMaterial {...MAT.chrome} />
          </mesh>
          <group ref={ref} position={[0, 0, 0.03]} rotation={[0, 0, gaugeAngle(0) - Math.PI / 2]}>
            <mesh position={[0, g.r * 0.36, 0]}>
              <boxGeometry args={[0.028, g.r * 0.95, 0.012]} />
              <meshStandardMaterial color="#ff2d2d" emissive="#ff1a1a" emissiveIntensity={0.9} toneMapped={false} />
            </mesh>
          </group>
          <mesh position={[0, 0, 0.045]} rotation={[Math.PI / 2, 0, 0]}>
            <cylinderGeometry args={[0.07, 0.07, 0.03, 24]} />
            <meshStandardMaterial color="#1f2329" metalness={0.6} roughness={0.3} />
          </mesh>
        </group>
      ))}
      {/* TFT bezel */}
      <mesh position={[0, 1.45, fz + 0.005]}>
        <ringGeometry args={[0.6, 0.63, 4, 1, Math.PI / 4]} />
        <meshStandardMaterial {...MAT.chrome} />
      </mesh>
      </group>
    </Selectable>
  )
}

// ── Ford BCM (black module with coloured plugs) ────────────────────────────
export function Bcm() {
  return (
    <Selectable id="bcm" position={POS.bcm}>
      <RoundedBox args={[2.8, 0.62, 2.0]} radius={0.06} smoothness={3} position={[0, 0.4, 0]} castShadow receiveShadow>
        <meshStandardMaterial color="#1a1c20" roughness={0.65} />
      </RoundedBox>
      {Array.from({ length: 7 }, (_, i) => (
        <mesh key={i} position={[-1.0 + i * 0.22, 0.74, -0.45]} castShadow>
          <boxGeometry args={[0.06, 0.06, 0.9]} />
          <meshStandardMaterial color="#202328" roughness={0.6} />
        </mesh>
      ))}
      <LabelPlane lines={['BCM', 'Body Control Module']} size={[1.0, 0.5]} opts={{ w: 512, h: 256, bg: '#e5e7eb', fg: '#111827', size: 110 }} position={[0.75, 0.712, 0.35]} rotation={[-Math.PI / 2, 0, 0]} />
      {[[-1.55, 0], [1.55, 0]].map(([x, z]) => (
        <mesh key={x} position={[x, 0.12, z]} castShadow>
          <boxGeometry args={[0.35, 0.06, 0.5]} />
          <meshStandardMaterial color="#1f2124" roughness={0.6} />
        </mesh>
      ))}
      <Connector color="#9ca3af" size={[0.5, 0.3, 0.24]} position={[-0.75, 0.36, 1.08]} />
      <Connector color="#111827" size={[0.55, 0.3, 0.24]} position={[-0.05, 0.36, 1.08]} wires={['#16a34a', '#facc15', '#2563eb', '#f97316', '#e5e7eb']} />
      <Connector color="#2563eb" size={[0.45, 0.3, 0.24]} position={[0.7, 0.36, 1.08]} />
      <Connector color="#e5e7eb" size={[0.3, 0.26, 0.24]} position={[1.2, 0.36, 1.08]} wires={['#a855f7', '#0ea5e9']} />
    </Selectable>
  )
}

// ── R1 120 Ω: built into the model box (IPC/BCM end of the bus) ───────────
//  Drawn as the resistor on a terminal block inside a translucent box shell, so it
//  reads as "already inside the box" rather than a part the student adds.
export function Terminator({ id, position }) {
  // R1 sits inside the model box (the box itself is the shell)
  return (
    <Selectable id={id} position={position}>
      <RoundedBox args={[0.35, 0.22, 0.5]} radius={0.03} position={[0, 0.11, 0]} castShadow>
        <meshStandardMaterial color="#15803d" roughness={0.5} />
      </RoundedBox>
      {[-0.12, 0.12].map((z) => (
        <mesh key={z} position={[0, 0.235, z]}>
          <cylinderGeometry args={[0.06, 0.06, 0.03, 16]} />
          <meshStandardMaterial {...MAT.chrome} />
        </mesh>
      ))}
      <Resistor position={[0, 0.36, 0]} rotation={[0, Math.PI / 2, 0]} length={0.36} />
    </Selectable>
  )
}

function setupPhotoTexture(tex) {
  tex.colorSpace = THREE.SRGBColorSpace
  tex.anisotropy = 8
}

// ── Model box (owner's photo): top panel = photo texture, smoked walls show the inside ──
export function ModelBox() {
  const top = useImageTexture('/wiring3d/box_top.jpg', setupPhotoTexture)
  const { W, D, H } = BOX
  const black = { color: '#141518', roughness: 0.6, metalness: 0.1 }
  const smoke = { color: '#1e2530', transparent: true, opacity: 0.32, roughness: 0.15, metalness: 0.1, depthWrite: false }
  return (
    <group position={POS.box}>
      <Selectable id="box">
        {/* top panel: printed photo on the upper face */}
        <mesh position={[0, H - 0.04, 0]} castShadow receiveShadow>
          <boxGeometry args={[W, 0.08, D]} />
          <meshStandardMaterial attach="material-0" {...black} />
          <meshStandardMaterial attach="material-1" {...black} />
          <meshStandardMaterial attach="material-2" map={top} roughness={0.55} />
          <meshStandardMaterial attach="material-3" {...black} />
          <meshStandardMaterial attach="material-4" {...black} />
          <meshStandardMaterial attach="material-5" {...black} />
        </mesh>
        {/* base plate */}
        <mesh position={[0, 0.03, 0]} receiveShadow castShadow>
          <boxGeometry args={[W, 0.06, D]} />
          <meshStandardMaterial {...black} />
        </mesh>
        {/* side walls — drawn see-through so the BCM and the lock inside stay visible */}
        {[[0, -D / 2, W, 0.05], [0, D / 2, W, 0.05], [-W / 2, 0, 0.05, D], [W / 2, 0, 0.05, D]].map(([x, z, w, d], i) => (
          <mesh key={i} position={[x, H / 2, z]}>
            <boxGeometry args={[w, H - 0.12, d]} />
            <meshStandardMaterial {...smoke} />
          </mesh>
        ))}
        <lineSegments position={[0, H / 2, 0]}>
          <edgesGeometry args={[new THREE.BoxGeometry(W, H, D)]} />
          <lineBasicMaterial color="#64748b" transparent opacity={0.8} />
        </lineSegments>
        {/* corner posts */}
        {[[-1, -1], [1, -1], [-1, 1], [1, 1]].map(([sx, sz], i) => (
          <mesh key={i} position={[sx * (W / 2 - 0.05), H / 2, sz * (D / 2 - 0.05)]} castShadow>
            <boxGeometry args={[0.1, H, 0.1]} />
            <meshStandardMaterial {...black} />
          </mesh>
        ))}
      </Selectable>
    </group>
  )
}

// DLC (OBD-II) socket on the box top, with the DLC–DB9 cable's plug inserted
export function Dlc() {
  const [x, y, z] = POS.dlc
  return (
    <Selectable id="dlc" position={[x, y, z]}>
      <RoundedBox args={[1.05, 0.1, 0.5]} radius={0.03} position={[0, 0.05, 0]} castShadow>
        <meshStandardMaterial color="#0f1012" roughness={0.6} />
      </RoundedBox>
      {[-0.62, 0.62].map((dx) => (
        <mesh key={dx} position={[dx, 0.04, 0]}>
          <cylinderGeometry args={[0.07, 0.07, 0.06, 16]} />
          <meshStandardMaterial {...MAT.chrome} />
        </mesh>
      ))}
      {/* OBD plug of the cable */}
      <RoundedBox args={[0.86, 0.34, 0.4]} radius={0.06} position={[0, 0.27, 0]} castShadow>
        <meshStandardMaterial color="#2a2d33" roughness={0.55} />
      </RoundedBox>
      <mesh position={[0, 0.48, 0]}>
        <cylinderGeometry args={[0.1, 0.12, 0.12, 16]} />
        <meshStandardMaterial color="#1b1d22" roughness={0.6} />
      </mesh>
      <LabelPlane lines={['DLC']} size={[0.34, 0.14]} opts={{ w: 256, h: 104, bg: '#2a2d33', fg: '#fde68a', size: 64 }} position={[0, 0.445, 0.05]} rotation={[-Math.PI / 2, 0, 0]} />
    </Selectable>
  )
}

// 4 mm power jacks on the box top (red +12 V, black GND) with banana plugs inserted
export function PowerJacks() {
  return (
    <Selectable id="box">
      {[[POS.jackPos, '#dc2626'], [POS.jackNeg, '#111111']].map(([p, c]) => (
        <group key={c} position={p}>
          <mesh position={[0, 0.04, 0]}>
            <cylinderGeometry args={[0.13, 0.13, 0.08, 20]} />
            <meshStandardMaterial color={c} roughness={0.4} />
          </mesh>
          <mesh position={[0, 0.24, 0]} castShadow>
            <cylinderGeometry args={[0.075, 0.09, 0.34, 16]} />
            <meshStandardMaterial color={c} roughness={0.35} />
          </mesh>
        </group>
      ))}
    </Selectable>
  )
}

// R2 120 Ω: on-board termination of the MCP2515 module (enabled by jumper J1)
function OnboardTerminator() {
  const local = [POS.term2[0] - POS.mcp2515[0], 0.06, POS.term2[2] - POS.mcp2515[2]]
  return (
    <Selectable id="term2" position={local}>
      <Resistor position={[0, 0.05, 0]} length={0.24} />
      <group position={[0, 0, -0.24]}>
        {[-0.05, 0.05].map((x) => (
          <mesh key={x} position={[x, 0.07, 0]}>
            <boxGeometry args={[0.02, 0.14, 0.02]} />
            <meshStandardMaterial {...MAT.tin} />
          </mesh>
        ))}
        <RoundedBox args={[0.16, 0.08, 0.07]} radius={0.01} position={[0, 0.12, 0]} castShadow>
          <meshStandardMaterial color="#111827" roughness={0.6} />
        </RoundedBox>
      </group>
    </Selectable>
  )
}

// ── VCI box: MCP2515 + Blue Pill + CP2102 in an acrylic enclosure ──────────
function Mcp2515Board({ blink }) {
  const bench = useBench()
  return (
    <Selectable id="mcp2515" position={POS.mcp2515}>
      <Pcb size={[1.7, 1.3]} color="#2453c4">
        <Chip size={[0.52, 0.26]} pinsX={9} label={['MCP2515']} labelSize={90} position={[0.12, 0.03, -0.25]} />
        <Chip size={[0.26, 0.18]} pinsX={4} label={['TJA1050']} labelSize={80} position={[-0.3, 0.03, 0.3]} />
        <RoundedBox args={[0.3, 0.12, 0.1]} radius={0.04} position={[0.3, 0.1, 0.3]} castShadow>
          <meshStandardMaterial {...MAT.chrome} />
        </RoundedBox>
        <RoundedBox args={[0.22, 0.2, 0.64]} radius={0.02} position={[-0.72, 0.13, 0]} castShadow>
          <meshStandardMaterial color="#3b82f6" roughness={0.5} />
        </RoundedBox>
        {[-0.2, 0, 0.2].map((z) => (
          <mesh key={z} position={[-0.72, 0.235, z]}>
            <cylinderGeometry args={[0.055, 0.055, 0.03, 16]} />
            <meshStandardMaterial {...MAT.chrome} />
          </mesh>
        ))}
        <PinHeader n={7} pitch={0.15} position={[0.75, 0.03, 0]} />
        <mesh position={[0.45, 0.06, 0.5]}>
          <boxGeometry args={[0.06, 0.04, 0.04]} />
          <meshStandardMaterial color="#ef4444" emissive="#ef4444" emissiveIntensity={blink ? 2 : 0.8} toneMapped={false} />
        </mesh>
      </Pcb>
      <OnboardTerminator />
      {(
        <PinTags show={bench.selected === 'mcp2515'} pins={[
          ...MCP_HEADER.map((n, i) => [n, [0.95, 0.35, -0.45 + i * 0.15]]),
          ...MCP_TERMINAL.map((n, i) => [n, [-0.95, 0.4, -0.2 + i * 0.2]]),
        ]} />
      )}
    </Selectable>
  )
}

function BluePill({ flowOn }) {
  const bench = useBench()
  const led = useRef()
  useFrame(({ clock }) => {
    if (led.current) led.current.emissiveIntensity = flowOn ? (Math.sin(clock.elapsedTime * 12) > 0 ? 3 : 0.2) : 0.2
  })
  return (
    <Selectable id="stm32" position={POS.stm32}>
      <Pcb size={[0.85, 2.2]} color="#1e3a8a">
        <Chip size={[0.42, 0.42]} pinsX={12} pinsZ={12} label={['STM32', 'F103C8T6']} labelSize={110} position={[0, 0.03, 0.1]} rotation={[0, Math.PI / 4, 0]} />
        <PinHeader n={20} position={[-0.36, 0.03, 0]} />
        <PinHeader n={20} position={[0.36, 0.03, 0]} />
        <PinHeader n={4} position={[0, 0.03, 1.05]} rotation={[0, Math.PI / 2, 0]} />
        <RoundedBox args={[0.3, 0.1, 0.22]} radius={0.02} position={[0, 0.08, -1.02]} castShadow>
          <meshStandardMaterial {...MAT.chrome} />
        </RoundedBox>
        <mesh position={[0.15, 0.07, -0.62]}>
          <boxGeometry args={[0.14, 0.08, 0.14]} />
          <meshStandardMaterial color="#d1d5db" />
        </mesh>
        {[-0.08, 0.08].map((x) => (
          <mesh key={x} position={[x, 0.12, 0.72]}>
            <boxGeometry args={[0.07, 0.1, 0.16]} />
            <meshStandardMaterial color="#facc15" roughness={0.5} />
          </mesh>
        ))}
        <RoundedBox args={[0.24, 0.1, 0.09]} radius={0.035} position={[-0.12, 0.08, -0.4]}>
          <meshStandardMaterial {...MAT.chrome} />
        </RoundedBox>
        <mesh position={[0.17, 0.06, -0.4]}>
          <boxGeometry args={[0.06, 0.04, 0.04]} />
          <meshStandardMaterial ref={led} color="#22c55e" emissive="#22c55e" emissiveIntensity={0.2} toneMapped={false} />
        </mesh>
      </Pcb>
      {(
        <PinTags show={bench.selected === 'stm32'} pins={[
          ...Object.entries(BP_LEFT).map(([n, i]) => [n, [-0.62, 0.35, -0.95 + i * 0.1]]),
          ...Object.entries(BP_RIGHT).map(([n, i]) => [n, [0.62, 0.35, -0.95 + i * 0.1]]),
          ['PC13 LED', [0.3, 0.3, -0.25]],
        ]} />
      )}
    </Selectable>
  )
}

function Cp2102Board({ flowOn }) {
  const bench = useBench()
  const tx = useRef()
  const rx = useRef()
  useFrame(({ clock }) => {
    const t = clock.elapsedTime
    if (tx.current) tx.current.emissiveIntensity = flowOn && Math.sin(t * 17) > 0.2 ? 3 : 0.15
    if (rx.current) rx.current.emissiveIntensity = flowOn && Math.sin(t * 11 + 1) > 0.6 ? 3 : 0.15
  })
  return (
    <Selectable id="cp2102" position={POS.cp2102}>
      <Pcb size={[1.3, 0.7]} color="#b91c1c">
        <Chip size={[0.22, 0.22]} label={['CP2102']} labelSize={70} position={[0, 0.03, 0]} />
        <PinHeader n={6} position={[-0.6, 0.03, 0]} />
        <RoundedBox args={[0.5, 0.18, 0.42]} radius={0.015} position={[0.82, 0.12, 0]} castShadow>
          <meshStandardMaterial {...MAT.chrome} />
        </RoundedBox>
        <mesh position={[0.35, 0.06, 0.24]}>
          <boxGeometry args={[0.06, 0.04, 0.04]} />
          <meshStandardMaterial ref={tx} color="#3b82f6" emissive="#3b82f6" emissiveIntensity={0.15} toneMapped={false} />
        </mesh>
        <mesh position={[0.35, 0.06, -0.24]}>
          <boxGeometry args={[0.06, 0.04, 0.04]} />
          <meshStandardMaterial ref={rx} color="#f97316" emissive="#f97316" emissiveIntensity={0.15} toneMapped={false} />
        </mesh>
      </Pcb>
      {(
        <PinTags show={bench.selected === 'cp2102'} pins={CP_HEADER.map((n, i) => [n, [-0.85, 0.35, -0.25 + i * 0.1]])} />
      )}
    </Selectable>
  )
}

export function VciBox() {
  const bench = useBench()
  const perf = useTexture(makePerfboard)
  // Real box (photo): black enclosure, yellow perfboard, blue MCP2515, blue Blue Pill,
  // red CP2102, green screw terminal (CAN pair + GND), white ribbon wires, USB hub.
  const W = 6.6, D = 2.9, H = 0.8, HF = 0.38 // front wall kept low so the boards stay visible
  const black = { color: '#121316', roughness: 0.6, metalness: 0.15 }
  const tbX = GTB_X - POS.vci[0]
  return (
    <group>
      <Selectable id="vci" position={POS.vci}>
        <RoundedBox args={[W, 0.14, D]} radius={0.05} position={[0, 0.07, 0]} receiveShadow castShadow>
          <meshStandardMaterial {...black} />
        </RoundedBox>
        {[[0, H / 2, -D / 2, W, H, 0.08], [W / 2, H / 2, 0, 0.08, H, D], [-W / 2, H / 2, 0, 0.08, H, D], [0, HF / 2, D / 2, W, HF, 0.08]].map(([x, y, z, w, h, d], i) => (
          <mesh key={i} position={[x, y, z]} castShadow receiveShadow>
            <boxGeometry args={[w, h, d]} />
            <meshStandardMaterial {...black} />
          </mesh>
        ))}
        <LabelPlane lines={['BK VCI', 'CAN  ⇄  SPI  ⇄  UART  ⇄  USB']} size={[1.5, 0.27]} opts={{ w: 768, h: 138, bg: '#121316', fg: '#e2e8f0', size: 56 }} position={[0, HF / 2, D / 2 + 0.042]} />
        {/* yellow perfboard */}
        <mesh position={[0, 0.2, 0]} receiveShadow castShadow>
          <boxGeometry args={[W - 0.35, 0.04, D - 0.4]} />
          <meshStandardMaterial attach="material-0" color="#b8913a" />
          <meshStandardMaterial attach="material-1" color="#b8913a" />
          <meshStandardMaterial attach="material-2" map={perf} roughness={0.6} />
          <meshStandardMaterial attach="material-3" color="#b8913a" />
          <meshStandardMaterial attach="material-4" color="#b8913a" />
          <meshStandardMaterial attach="material-5" color="#b8913a" />
        </mesh>
        {/* green screw-terminal block (CAN pair + GND enter here) */}
        <RoundedBox args={[0.32, 0.28, 0.82]} radius={0.02} position={[tbX, 0.36, 0]} castShadow>
          <meshStandardMaterial color="#15803d" roughness={0.45} />
        </RoundedBox>
        {[-0.25, 0, 0.25].map((z) => (
          <group key={z}>
            <mesh position={[tbX, 0.505, z]}>
              <cylinderGeometry args={[0.07, 0.07, 0.03, 16]} />
              <meshStandardMaterial {...MAT.chrome} />
            </mesh>
            <mesh position={[tbX - 0.165, 0.33, z]}>
              <boxGeometry args={[0.02, 0.1, 0.12]} />
              <meshStandardMaterial color="#052e16" />
            </mesh>
          </group>
        ))}
        <PinTags show={bench.selected === 'vci'} pins={MCP_TERMINAL.map((n, i) => [n, [tbX - 0.45, 0.62, -0.25 + i * 0.25]])} />
        {/* DB9 port on the left wall: the DLC–DB9 cable plugs in here */}
        <group position={[DB9[0] - POS.vci[0] - 0.02, DB9[1], DB9[2] - POS.vci[2]]}>
          <RoundedBox args={[0.08, 0.3, 0.62]} radius={0.02} castShadow>
            <meshStandardMaterial {...MAT.chrome} />
          </RoundedBox>
          <RoundedBox args={[0.38, 0.28, 0.56]} radius={0.04} position={[-0.23, 0, 0]} castShadow>
            <meshStandardMaterial color="#2a2d33" roughness={0.55} />
          </RoundedBox>
          {[-0.33, 0.33].map((z) => (
            <mesh key={z} position={[-0.08, 0, z]} rotation={[0, 0, Math.PI / 2]}>
              <cylinderGeometry args={[0.035, 0.035, 0.16, 10]} />
              <meshStandardMaterial {...MAT.chrome} />
            </mesh>
          ))}
        </group>
        <PinTags show={bench.selected === 'vci'} pins={[['DB9', [DB9[0] - POS.vci[0] - 0.4, 0.85, DB9[2] - POS.vci[2]]]]} />
        <mesh position={[W / 2 + 0.06, 0.3, 0]} rotation={[0, 0, Math.PI / 2]}>
          <cylinderGeometry args={[0.1, 0.12, 0.14, 20]} />
          <meshStandardMaterial color="#26282d" roughness={0.5} />
        </mesh>
        {/* USB hub (aluminium, 4 ports facing the CP2102) */}
        <group position={[POS.hub[0] - POS.vci[0], 0.33, POS.hub[2] - POS.vci[2]]}>
          <RoundedBox args={[0.5, 0.22, 1.3]} radius={0.06} smoothness={3} castShadow>
            <meshStandardMaterial color="#8b9099" metalness={0.75} roughness={0.35} />
          </RoundedBox>
          {[-0.45, -0.15, 0.15, 0.45].map((z) => (
            <mesh key={z} position={[-0.251, 0.02, z]} rotation={[0, -Math.PI / 2, 0]}>
              <planeGeometry args={[0.2, 0.08]} />
              <meshStandardMaterial color={z === 0.15 ? '#1d4ed8' : '#0b0c0e'} />
            </mesh>
          ))}
          <LabelPlane lines={['USB HUB']} size={[0.4, 0.14]} opts={{ w: 256, h: 90, bg: '#8b9099', fg: '#1f2937', size: 48 }} position={[0, 0.111, 0.25]} rotation={[-Math.PI / 2, 0, 0]} />
          <mesh position={[0.1, 0.112, -0.45]} rotation={[-Math.PI / 2, 0, 0]}>
            <circleGeometry args={[0.025, 12]} />
            <meshStandardMaterial color="#60a5fa" emissive="#3b82f6" emissiveIntensity={2} toneMapped={false} />
          </mesh>
        </group>
      </Selectable>
      <Mcp2515Board blink={bench.flowOn} />
      <BluePill flowOn={bench.flowOn} />
      <Cp2102Board flowOn={bench.flowOn} />
    </group>
  )
}

// ── Android tablet on a stand ──────────────────────────────────────────────
export function Tablet() {
  const screen = useTexture(makeTabletScreen)
  return (
    <Selectable id="tablet" position={POS.tablet}>
      <RoundedBox args={[1.8, 0.08, 1.2]} radius={0.03} position={[0, 0.04, -0.1]} castShadow receiveShadow>
        <meshStandardMaterial color="#9ca3af" metalness={0.8} roughness={0.3} />
      </RoundedBox>
      <mesh position={[0, 1.35, -0.6]} rotation={[TABLET_TILT, 0, 0]} castShadow>
        <boxGeometry args={[0.5, 2.6, 0.06]} />
        <meshStandardMaterial color="#9ca3af" metalness={0.8} roughness={0.3} />
      </mesh>
      <group position={[0, TABLET_SCREEN_Y, 0]} rotation={[TABLET_TILT, 0, 0]}>
        <RoundedBox args={[3.6, 2.3, 0.12]} radius={0.06} smoothness={3} castShadow>
          <meshStandardMaterial color="#1f2937" metalness={0.5} roughness={0.35} />
        </RoundedBox>
        <mesh position={[0, 0, 0.062]}>
          <planeGeometry args={[3.42, 2.14]} />
          <meshStandardMaterial map={screen} emissiveMap={screen} emissive="#ffffff" emissiveIntensity={0.9} roughness={0.15} toneMapped={false} />
        </mesh>
        <mesh position={[TABLET_PORT_LOCAL[0] + 0.02, TABLET_PORT_LOCAL[1], 0]}>
          <boxGeometry args={[0.04, 0.05, 0.14]} />
          <meshStandardMaterial color="#000" />
        </mesh>
        <mesh position={[TABLET_PORT_LOCAL[0] + 0.12, TABLET_PORT_LOCAL[1], 0]} rotation={[0, 0, Math.PI / 2]}>
          <cylinderGeometry args={[0.07, 0.07, 0.18, 16]} />
          <meshStandardMaterial color="#e5e7eb" metalness={0.4} roughness={0.4} />
        </mesh>
      </group>
    </Selectable>
  )
}

// ── Supabase cloud ─────────────────────────────────────────────────────────
function boltGeometry() {
  const s = new THREE.Shape()
  s.moveTo(0.05, 1)
  s.lineTo(-0.6, -0.12)
  s.lineTo(-0.02, -0.12)
  s.lineTo(-0.1, -1)
  s.lineTo(0.6, 0.15)
  s.lineTo(0.02, 0.15)
  s.closePath()
  const g = new THREE.ExtrudeGeometry(s, { depth: 0.18, bevelEnabled: true, bevelThickness: 0.04, bevelSize: 0.04, bevelSegments: 2 })
  g.translate(0, 0, -0.09)
  return g
}

export function Cloud() {
  const bolt = useMemo(() => boltGeometry(), [])
  useEffect(() => () => bolt.dispose(), [bolt])
  const puffs = [[0, 0, 0, 0.9], [-0.95, -0.2, 0.1, 0.65], [0.95, -0.15, 0, 0.7], [-0.45, 0.45, -0.1, 0.6], [0.5, 0.4, -0.2, 0.62], [0, -0.35, 0.35, 0.6]]
  return (
    <Float speed={1.4} rotationIntensity={0.15} floatIntensity={0.5}>
      <Selectable id="cloud" position={POS.cloud}>
        {puffs.map(([x, y, z, r], i) => (
          <mesh key={i} position={[x, y, z]} castShadow>
            <sphereGeometry args={[r, 32, 24]} />
            <meshStandardMaterial color="#e0f2fe" emissive="#0ea5e9" emissiveIntensity={0.12} roughness={0.8} />
          </mesh>
        ))}
        <mesh geometry={bolt} position={[0, 0, 0.95]} scale={0.55}>
          <meshStandardMaterial color="#3ECF8E" emissive="#3ECF8E" emissiveIntensity={0.9} toneMapped={false} />
        </mesh>
      </Selectable>
    </Float>
  )
}
