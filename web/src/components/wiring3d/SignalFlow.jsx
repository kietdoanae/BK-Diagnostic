// Glowing packets travelling CAN → MCP2515 → SPI → STM32 → UART → CP2102 → USB → tablet → cloud
import { useMemo, useRef, useEffect } from 'react'
import * as THREE from 'three'
import { useFrame } from '@react-three/fiber'
import { useBench } from './context'
import { FLOW_SEGMENTS } from './data'

const COUNT = 18
const SPEED = 2.4 // units / s
const WHITE = new THREE.Color('#ffffff')

export default function SignalFlow() {
  const bench = useBench()
  const path = useMemo(() => {
    const segs = FLOW_SEGMENTS.map((s) => {
      const curve = new THREE.CatmullRomCurve3(s.pts, false, 'centripetal')
      return { ...s, curve, len: curve.getLength(), col: new THREE.Color(s.color) }
    })
    let acc = 0
    segs.forEach((s) => { s.start = acc; acc += s.len })
    return { segs, total: acc }
  }, [])
  const geos = useMemo(() => ({ core: new THREE.SphereGeometry(0.065, 16, 12), halo: new THREE.SphereGeometry(0.17, 16, 12) }), [])
  useEffect(() => () => { geos.core.dispose(); geos.halo.dispose() }, [geos])
  const refs = useRef([])
  const tmp = useMemo(() => new THREE.Vector3(), [])

  useFrame(({ clock }) => {
    const t = clock.elapsedTime * SPEED
    for (let i = 0; i < COUNT; i++) {
      const g = refs.current[i]
      if (!g) continue
      const d = (t + (i * path.total) / COUNT) % path.total
      let seg = path.segs[path.segs.length - 1]
      for (const s of path.segs) { if (d < s.start + s.len) { seg = s; break } }
      seg.curve.getPointAt(Math.min(1, (d - seg.start) / seg.len), tmp)
      g.position.copy(tmp)
      const visible = seg.layer === 'cloud' || bench.layers[seg.layer]
      g.visible = visible
      g.children[0].material.color.copy(seg.col).lerp(WHITE, 0.45)
      g.children[1].material.color.copy(seg.col)
      const pulse = 0.85 + Math.sin(clock.elapsedTime * 8 + i) * 0.15
      g.children[1].scale.setScalar(pulse)
    }
  })

  return Array.from({ length: COUNT }, (_, i) => (
    <group key={i} ref={(el) => { refs.current[i] = el }}>
      <mesh geometry={geos.core} raycast={() => null}>
        <meshBasicMaterial toneMapped={false} />
      </mesh>
      <mesh geometry={geos.halo} raycast={() => null}>
        <meshBasicMaterial transparent opacity={0.35} blending={THREE.AdditiveBlending} depthWrite={false} toneMapped={false} />
      </mesh>
    </group>
  ))
}
