// Small reusable 3D building blocks (PCBs, chips, headers, resistors, labels).
import { useLayoutEffect, useMemo, useRef, useEffect } from 'react'
import * as THREE from 'three'
import { RoundedBox } from '@react-three/drei'
import { makeLabel } from './textures'
import { MAT } from './materials'

// Instanced boxes — many identical small parts in one draw call
export function InstancedBoxes({ positions, size, material }) {
  const ref = useRef()
  useLayoutEffect(() => {
    const m = new THREE.Matrix4()
    positions.forEach((p, i) => {
      m.makeTranslation(p[0], p[1], p[2])
      ref.current.setMatrixAt(i, m)
    })
    ref.current.instanceMatrix.needsUpdate = true
  }, [positions])
  return (
    <instancedMesh ref={ref} args={[null, null, positions.length]}>
      <boxGeometry args={size} />
      <meshStandardMaterial {...material} />
    </instancedMesh>
  )
}

// Text label on a plane (canvas texture)
export function LabelPlane({ lines, size = [1, 0.5], opts, ...props }) {
  const key = lines.join('|') + JSON.stringify(opts || {})
  // eslint-disable-next-line react-hooks/exhaustive-deps
  const tex = useMemo(() => makeLabel(lines, opts), [key])
  useEffect(() => () => tex.dispose(), [tex])
  return (
    <mesh {...props}>
      <planeGeometry args={size} />
      <meshStandardMaterial map={tex} roughness={0.6} transparent={!!opts?.transparent} />
    </mesh>
  )
}

// PCB board with solder-mask colour
export function Pcb({ size, color = '#0f6b3a', children, ...props }) {
  return (
    <group {...props}>
      <RoundedBox args={[size[0], 0.06, size[1]]} radius={0.02} smoothness={2} receiveShadow castShadow>
        <meshStandardMaterial color={color} roughness={0.45} metalness={0.1} />
      </RoundedBox>
      {children}
    </group>
  )
}

// SOIC / LQFP chip with gull-wing legs (legs instanced)
export function Chip({ size = [0.5, 0.3], height = 0.08, pinsX = 0, pinsZ = 0, label, labelSize = 40, ...props }) {
  const legs = useMemo(() => {
    const out = []
    const [w, d] = size
    for (let i = 0; i < pinsX; i++) {
      const x = -w / 2 + ((i + 0.5) * w) / pinsX
      out.push([x, 0.015, d / 2 + 0.035], [x, 0.015, -d / 2 - 0.035])
    }
    for (let i = 0; i < pinsZ; i++) {
      const z = -d / 2 + ((i + 0.5) * d) / pinsZ
      out.push([w / 2 + 0.035, 0.015, z], [-w / 2 - 0.035, 0.015, z])
    }
    return out
  }, [size, pinsX, pinsZ])
  const legSize = pinsZ && !pinsX ? [0.07, 0.025, Math.min(0.04, (size[1] / pinsZ) * 0.5)] : [Math.min(0.04, (size[0] / Math.max(pinsX, 1)) * 0.5), 0.025, 0.07]
  return (
    <group {...props}>
      <mesh position={[0, height / 2 + 0.01, 0]} castShadow>
        <boxGeometry args={[size[0], height, size[1]]} />
        <meshStandardMaterial {...MAT.chip} />
      </mesh>
      {legs.length > 0 && pinsX > 0 && pinsZ > 0 ? (
        <>
          <InstancedBoxes positions={legs.slice(0, pinsX * 2)} size={[Math.min(0.03, size[0] / pinsX * 0.5), 0.02, 0.07]} material={MAT.tin} />
          <InstancedBoxes positions={legs.slice(pinsX * 2)} size={[0.07, 0.02, Math.min(0.03, size[1] / pinsZ * 0.5)]} material={MAT.tin} />
        </>
      ) : legs.length > 0 ? (
        <InstancedBoxes positions={legs} size={legSize} material={MAT.tin} />
      ) : null}
      {label && (
        <LabelPlane
          lines={Array.isArray(label) ? label : [label]}
          size={[size[0] * 0.9, size[1] * 0.8]}
          opts={{ w: 512, h: Math.round(512 * (size[1] / size[0])), bg: '#1b1d22', fg: '#9ca3af', size: labelSize }}
          position={[0, height + 0.012, 0]}
          rotation={[-Math.PI / 2, 0, 0]}
        />
      )}
    </group>
  )
}

// Straight male pin header along Z (n pins, 0.1 pitch by default)
export function PinHeader({ n, pitch = 0.1, ...props }) {
  const pins = useMemo(() => Array.from({ length: n }, (_, i) => [0, 0.14, (i - (n - 1) / 2) * pitch]), [n, pitch])
  return (
    <group {...props}>
      <mesh position={[0, 0.04, 0]} castShadow>
        <boxGeometry args={[0.08, 0.08, n * pitch]} />
        <meshStandardMaterial {...MAT.blackPlastic} />
      </mesh>
      <InstancedBoxes positions={pins} size={[0.022, 0.24, 0.022]} material={MAT.gold} />
    </group>
  )
}

// Through-hole resistor with colour bands (120 Ω = brown red brown gold)
export function Resistor({ length = 0.4, ...props }) {
  const bands = ['#7c4a1e', '#dc2626', '#7c4a1e', '#d4af37']
  return (
    <group {...props}>
      <mesh rotation={[0, 0, Math.PI / 2]} castShadow>
        <capsuleGeometry args={[0.07, length * 0.6, 6, 14]} />
        <meshStandardMaterial color="#d9c59a" roughness={0.5} />
      </mesh>
      {bands.map((c, i) => (
        <mesh key={i} position={[-length * 0.22 + i * length * 0.13 + (i === 3 ? 0.03 : 0), 0, 0]} rotation={[0, 0, Math.PI / 2]}>
          <cylinderGeometry args={[0.074, 0.074, 0.035, 16]} />
          <meshStandardMaterial color={c} roughness={0.5} />
        </mesh>
      ))}
      {[-1, 1].map((s) => (
        <mesh key={s} position={[s * (length * 0.5 + 0.12), 0, 0]} rotation={[0, 0, Math.PI / 2]}>
          <cylinderGeometry args={[0.012, 0.012, 0.3, 6]} />
          <meshStandardMaterial {...MAT.tin} />
        </mesh>
      ))}
    </group>
  )
}

// Automotive connector plug (shell + latch + wire stubs)
export function Connector({ color = '#1f2937', size = [0.5, 0.28, 0.3], wires = [], ...props }) {
  return (
    <group {...props}>
      <RoundedBox args={size} radius={0.03} smoothness={2} castShadow>
        <meshStandardMaterial color={color} roughness={0.55} />
      </RoundedBox>
      <mesh position={[0, size[1] / 2 + 0.02, 0]}>
        <boxGeometry args={[size[0] * 0.4, 0.04, size[2] * 0.6]} />
        <meshStandardMaterial color={color} roughness={0.4} />
      </mesh>
      {wires.map((c, i) => (
        <mesh key={i} position={[-size[0] / 2 + ((i + 0.5) * size[0]) / wires.length, 0, size[2] / 2 + 0.08]} rotation={[Math.PI / 2, 0, 0]}>
          <cylinderGeometry args={[0.022, 0.022, 0.18, 6]} />
          <meshStandardMaterial color={c} roughness={0.5} />
        </mesh>
      ))}
    </group>
  )
}
