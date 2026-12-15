// Wires as tubes along CatmullRom curves; CAN as a twisted CAN_H/CAN_L pair.
import { useEffect, useMemo } from 'react'
import * as THREE from 'three'
import { useBench, interactHandlers } from './context'
import { WIRES, COLORS } from './data'

const UP = new THREE.Vector3(0, 1, 0)
const X = new THREE.Vector3(1, 0, 0)
const noRaycast = () => null

function tube(curve, r, segs) {
  return new THREE.TubeGeometry(curve, segs, r, 8, false)
}

// Two helical curves twisted around a centre line
function twistedCurves(center, offset, turnsPerUnit = 2.2) {
  const len = center.getLength()
  const n = Math.max(24, Math.ceil(len * 28))
  const h = [], l = []
  const p = new THREE.Vector3(), t = new THREE.Vector3(), nrm = new THREE.Vector3(), bin = new THREE.Vector3()
  for (let i = 0; i <= n; i++) {
    const u = i / n
    center.getPointAt(u, p)
    center.getTangentAt(u, t)
    nrm.crossVectors(Math.abs(t.dot(UP)) > 0.95 ? X : UP, t).normalize()
    bin.crossVectors(t, nrm).normalize()
    const a = u * len * turnsPerUnit * Math.PI * 2
    const fade = Math.min(1, i / 3, (n - i) / 3) // pair converges at the ends
    const o = offset * (0.35 + 0.65 * fade)
    h.push(p.clone().addScaledVector(nrm, Math.cos(a) * o).addScaledVector(bin, Math.sin(a) * o))
    l.push(p.clone().addScaledVector(nrm, -Math.cos(a) * o).addScaledVector(bin, -Math.sin(a) * o))
  }
  return [new THREE.CatmullRomCurve3(h), new THREE.CatmullRomCurve3(l), n]
}

function useWireGeometry(w) {
  const geo = useMemo(() => {
    const center = new THREE.CatmullRomCurve3(w.pts, false, 'catmullrom', 0.5)
    const len = center.getLength()
    const hit = tube(center, Math.max(w.r * 2.6, 0.08), Math.max(16, Math.ceil(len * 6)))
    if (w.kind === 'pair') {
      const [ch, cl, n] = twistedCurves(center, w.r * 1.15)
      return { hit, h: tube(ch, w.r, n * 2), l: tube(cl, w.r, n * 2) }
    }
    return { hit, main: tube(center, w.r, Math.max(24, Math.ceil(len * 14))) }
  }, [w])
  useEffect(() => () => Object.values(geo).forEach((g) => g.dispose()), [geo])
  return geo
}

function WireMaterial({ color, glow, dim, glowColor }) {
  return (
    <meshStandardMaterial
      color={color}
      roughness={0.42}
      metalness={0.05}
      emissive={glowColor || color}
      emissiveIntensity={glow}
      transparent={dim}
      opacity={dim ? 0.25 : 1}
    />
  )
}

function Wire({ w }) {
  const bench = useBench()
  const geo = useWireGeometry(w)
  const isSel = bench.selected === w.id
  const isHover = bench.hovered === w.id
  const layerSel = bench.selected == null && bench.hoveredLayer === w.layer
  const off = w.ign && !bench.ignOn
  let glow = isSel ? 1.3 : isHover ? 0.75 : layerSel ? 0.6 : (w.inner || w.layer === 'spi' || w.layer === 'uart') ? 0.18 : 0.06
  if (w.ign && bench.ignOn && !isSel && !isHover) glow = 0.55
  const dim = bench.focusLayer != null && bench.focusLayer !== w.layer && !isSel
  const handlers = interactHandlers(bench, w.id)
  const dupont = w.kind !== 'cable' && !w.harness && (w.inner || w.layer === 'spi' || w.layer === 'uart' || ['v33', 'gnd_spi', 'gnd_uart'].includes(w.id))
  return (
    <group>
      <mesh geometry={geo.hit} {...handlers}>
        <meshBasicMaterial visible={false} />
      </mesh>
      {w.kind === 'pair' ? (
        <>
          <mesh geometry={geo.h} castShadow raycast={noRaycast}>
            <WireMaterial color={w.cable ? w.cable[0] : COLORS.canh} glow={glow} dim={dim} />
          </mesh>
          <mesh geometry={geo.l} castShadow raycast={noRaycast}>
            <WireMaterial color={w.cable ? w.cable[1] : COLORS.canl} glow={glow} dim={dim} />
          </mesh>
        </>
      ) : (
        <mesh geometry={geo.main} castShadow raycast={noRaycast}>
          {/* inside the VCI the real box uses white ribbon wires; the signal colour glows on hover/select */}
          <WireMaterial color={off ? '#9f4b57' : dupont ? '#eef2f7' : w.color} glow={glow} dim={dim} glowColor={w.glowColor || w.color} />
        </mesh>
      )}
      {dupont && [w.pts[0], w.pts[w.pts.length - 1]].map((p, i) => (
        <mesh key={i} position={[p.x, p.y + 0.06, p.z]} raycast={noRaycast}>
          <boxGeometry args={[0.07, 0.2, 0.07]} />
          <meshStandardMaterial color={w.color} roughness={0.5} />
        </mesh>
      ))}
    </group>
  )
}

export default function Wires() {
  const bench = useBench()
  return WIRES.filter((w) => bench.layers[w.layer]).map((w) => <Wire key={w.id} w={w} />)
}
