// Procedural CanvasTextures (no external images / fonts → no network requests).
import * as THREE from 'three'
import { KEY_ANGLES, KEY_POSITIONS } from './data'

const FONT = '"Segoe UI", "Helvetica Neue", Arial, sans-serif'

function canvasTexture(w, h, draw) {
  const c = document.createElement('canvas')
  c.width = w
  c.height = h
  const ctx = c.getContext('2d')
  draw(ctx, w, h)
  const tex = new THREE.CanvasTexture(c)
  tex.colorSpace = THREE.SRGBColorSpace
  tex.anisotropy = 4
  return tex
}

// ── Instrument cluster face (2000×800 px ↔ 4.0×1.6 units) ──────────────────
export const IPC_FACE = { w: 4.0, h: 1.6, cy: 1.35 }
export const IPC_GAUGES = {
  tach: { x: -1.25, y: 1.42, r: 0.62, max: 7 },
  speed: { x: 1.25, y: 1.42, r: 0.62, max: 220 },
}
// value 0..1 → angle (radians, CCW from +x): 225° → −45°
export const gaugeAngle = (t) => ((225 - 270 * t) * Math.PI) / 180

export function makeClusterFace() {
  const S = 500 // px per unit
  const toPx = (x, y) => [(x + IPC_FACE.w / 2) * S, (IPC_FACE.cy + IPC_FACE.h / 2 - y) * S]
  return canvasTexture(2000, 800, (ctx, W, H) => {
    const bg = ctx.createLinearGradient(0, 0, 0, H)
    bg.addColorStop(0, '#0c0f14')
    bg.addColorStop(1, '#050608')
    ctx.fillStyle = bg
    ctx.fillRect(0, 0, W, H)

    const dial = (g, labels, unit, redFrom) => {
      const [cx, cy] = toPx(g.x, g.y)
      const R = g.r * S
      const face = ctx.createRadialGradient(cx, cy - R * 0.3, R * 0.1, cx, cy, R)
      face.addColorStop(0, '#1b2130')
      face.addColorStop(1, '#07090d')
      ctx.fillStyle = face
      ctx.beginPath(); ctx.arc(cx, cy, R, 0, Math.PI * 2); ctx.fill()
      // red zone
      if (redFrom != null) {
        ctx.strokeStyle = '#e11d48'
        ctx.lineWidth = 16
        ctx.beginPath()
        ctx.arc(cx, cy, R * 0.86, -gaugeAngle(redFrom), -gaugeAngle(1), false)
        ctx.stroke()
      }
      // ticks
      const majors = labels.length - 1
      const minorsPer = 5
      for (let i = 0; i <= majors * minorsPer; i++) {
        const t = i / (majors * minorsPer)
        const a = gaugeAngle(t)
        const major = i % minorsPer === 0
        const r1 = R * (major ? 0.74 : 0.8)
        const r2 = R * 0.9
        ctx.strokeStyle = redFrom != null && t >= redFrom ? '#fb7185' : '#f1f5f9'
        ctx.lineWidth = major ? 7 : 3
        ctx.beginPath()
        ctx.moveTo(cx + r1 * Math.cos(a), cy - r1 * Math.sin(a))
        ctx.lineTo(cx + r2 * Math.cos(a), cy - r2 * Math.sin(a))
        ctx.stroke()
        if (major) {
          const lr = R * 0.58
          ctx.fillStyle = '#f8fafc'
          ctx.font = `600 ${R * 0.15}px ${FONT}`
          ctx.textAlign = 'center'
          ctx.textBaseline = 'middle'
          ctx.fillText(labels[i / minorsPer], cx + lr * Math.cos(a), cy - lr * Math.sin(a))
        }
      }
      ctx.fillStyle = '#94a3b8'
      ctx.font = `500 ${R * 0.09}px ${FONT}`
      ctx.textAlign = 'center'
      ctx.fillText(unit, cx, cy + R * 0.32)
    }
    dial(IPC_GAUGES.tach, ['0', '1', '2', '3', '4', '5', '6', '7'], 'x1000 r/min', 6 / 7)
    dial(IPC_GAUGES.speed, ['0', '', '40', '', '80', '', '120', '', '160', '', '200', ''].slice(0, 12), 'km/h', null)

    // centre TFT
    const [tx, ty] = toPx(-0.45, 1.85)
    const tw = 0.9 * S, th = 0.8 * S
    const tft = ctx.createLinearGradient(tx, ty, tx, ty + th)
    tft.addColorStop(0, '#0b2545')
    tft.addColorStop(1, '#030b17')
    ctx.fillStyle = tft
    ctx.fillRect(tx, ty, tw, th)
    ctx.strokeStyle = '#1e3a5f'; ctx.lineWidth = 4; ctx.strokeRect(tx, ty, tw, th)
    ctx.fillStyle = '#e2e8f0'
    ctx.textAlign = 'center'
    ctx.font = `700 52px ${FONT}`
    ctx.fillText('RANGER', tx + tw / 2, ty + 90)
    ctx.font = `500 30px ${FONT}`
    ctx.fillStyle = '#7dd3fc'
    ctx.fillText('CAN 500 kbps', tx + tw / 2, ty + 160)
    ctx.fillStyle = '#cbd5e1'
    ctx.font = `600 40px ${FONT}`
    ctx.fillText('ODO  012345 km', tx + tw / 2, ty + 250)
    // fuel/temp bars
    for (let i = 0; i < 8; i++) {
      ctx.fillStyle = i < 5 ? '#38bdf8' : '#1e293b'
      ctx.fillRect(tx + 40 + i * 46, ty + 310, 38, 30)
    }

    // turn indicators between gauges (top)
    const arrow = (x, dir) => {
      const [ax, ay] = toPx(x, 2.0)
      ctx.fillStyle = '#22c55e'
      ctx.beginPath()
      ctx.moveTo(ax + dir * 28, ay)
      ctx.lineTo(ax - dir * 10, ay - 22)
      ctx.lineTo(ax - dir * 10, ay + 22)
      ctx.closePath(); ctx.fill()
    }
    arrow(-0.62, -1); arrow(0.62, 1)

    // warning-icon strip (bottom)
    const icons = [
      ['#ef4444', 'batt'], ['#f59e0b', 'eng'], ['#ef4444', '!'], ['#f59e0b', 'ABS'],
      ['#ef4444', 'oil'], ['#f59e0b', 'gl'], ['#ef4444', 'belt'], ['#3b82f6', 'beam'],
    ]
    icons.forEach(([col, kind], i) => {
      const [ix, iy] = toPx(-0.95 + i * 0.27, 0.72)
      ctx.strokeStyle = col; ctx.fillStyle = col; ctx.lineWidth = 6
      ctx.font = `800 34px ${FONT}`; ctx.textAlign = 'center'; ctx.textBaseline = 'middle'
      if (kind === 'batt') { ctx.strokeRect(ix - 30, iy - 18, 60, 38); ctx.fillRect(ix - 20, iy - 26, 10, 8); ctx.fillRect(ix + 10, iy - 26, 10, 8) }
      else if (kind === '!') { ctx.beginPath(); ctx.arc(ix, iy, 26, 0, Math.PI * 2); ctx.stroke(); ctx.fillText('!', ix, iy + 2) }
      else if (kind === 'eng') { ctx.strokeRect(ix - 28, iy - 16, 56, 34); ctx.fillRect(ix - 10, iy - 26, 20, 10) }
      else if (kind === 'oil') { ctx.beginPath(); ctx.ellipse(ix, iy, 30, 16, 0, 0, Math.PI * 2); ctx.stroke(); ctx.fillRect(ix + 26, iy - 12, 14, 6) }
      else if (kind === 'gl') { ctx.beginPath(); ctx.moveTo(ix - 22, iy + 18); ctx.quadraticCurveTo(ix - 22, iy - 20, ix, iy - 20); ctx.quadraticCurveTo(ix + 22, iy - 20, ix + 22, iy + 18); ctx.stroke() }
      else if (kind === 'belt') { ctx.beginPath(); ctx.arc(ix, iy - 14, 9, 0, Math.PI * 2); ctx.fill(); ctx.beginPath(); ctx.moveTo(ix - 18, iy + 24); ctx.lineTo(ix + 18, iy - 2); ctx.stroke() }
      else if (kind === 'beam') { ctx.beginPath(); ctx.arc(ix - 6, iy, 18, -Math.PI / 2, Math.PI / 2); ctx.closePath(); ctx.fill(); for (let k = -1; k <= 1; k++) ctx.fillRect(ix + 16, iy + k * 12 - 2, 18, 5) }
      else ctx.fillText(kind, ix, iy + 2)
    })
  })
}

// ── Ignition lock bezel ring with LOCK / ACC / RUN / START ─────────────────
export function makeKeyRing() {
  return canvasTexture(512, 512, (ctx, W) => {
    const c = W / 2
    const g = ctx.createRadialGradient(c, c, 60, c, c, 250)
    g.addColorStop(0, '#2b2f36')
    g.addColorStop(1, '#0d0f12')
    ctx.fillStyle = g
    ctx.beginPath(); ctx.arc(c, c, 250, 0, Math.PI * 2); ctx.fill()
    ctx.fillStyle = '#f8fafc'
    ctx.textAlign = 'center'
    ctx.textBaseline = 'middle'
    KEY_POSITIONS.forEach((p) => {
      // key angle is about +z (CCW positive); texture faces +z so screen angle matches
      const a = Math.PI / 2 + KEY_ANGLES[p]
      const r = 190
      ctx.save()
      ctx.translate(c + r * Math.cos(a), c - r * Math.sin(a))
      ctx.rotate(-(a - Math.PI / 2))
      ctx.font = `700 ${p === 'START' ? 38 : 42}px ${FONT}`
      ctx.fillStyle = p === 'START' ? '#fca5a5' : '#f8fafc'
      ctx.fillText(p, 0, 0)
      ctx.restore()
      ctx.fillStyle = '#e2e8f0'
      ctx.beginPath(); ctx.arc(c + 140 * Math.cos(a), c - 140 * Math.sin(a), 7, 0, Math.PI * 2); ctx.fill()
    })
  })
}

// ── Ford-style key head badge (blue oval) ──────────────────────────────────
export function makeKeyBadge() {
  return canvasTexture(256, 256, (ctx, W, H) => {
    ctx.fillStyle = '#111316'
    ctx.fillRect(0, 0, W, H)
    const g = ctx.createLinearGradient(0, 70, 0, 186)
    g.addColorStop(0, '#2b5fb4')
    g.addColorStop(1, '#0b2a6b')
    ctx.fillStyle = g
    ctx.beginPath(); ctx.ellipse(W / 2, H / 2, 104, 52, 0, 0, Math.PI * 2); ctx.fill()
    ctx.strokeStyle = '#dbe4f5'; ctx.lineWidth = 6; ctx.stroke()
    ctx.fillStyle = '#ffffff'
    ctx.font = `italic 700 58px Georgia, "Times New Roman", serif`
    ctx.textAlign = 'center'; ctx.textBaseline = 'middle'
    ctx.fillText('Ford', W / 2, H / 2 + 4)
  })
}

// ── Android tablet screen (BKDiagnostic app) ───────────────────────────────
export function makeTabletScreen() {
  return canvasTexture(1024, 660, (ctx, W, H) => {
    const bg = ctx.createLinearGradient(0, 0, W, H)
    bg.addColorStop(0, '#0f172a'); bg.addColorStop(1, '#111c35')
    ctx.fillStyle = bg; ctx.fillRect(0, 0, W, H)
    ctx.fillStyle = '#1e3a8a'; ctx.fillRect(0, 0, W, 78)
    ctx.fillStyle = '#fff'; ctx.font = `700 38px ${FONT}`; ctx.textBaseline = 'middle'
    ctx.fillText('BK Diagnostic', 32, 40)
    ctx.fillStyle = '#4ade80'; ctx.beginPath(); ctx.arc(W - 300, 40, 10, 0, Math.PI * 2); ctx.fill()
    ctx.fillStyle = '#d1fae5'; ctx.font = `500 26px ${FONT}`; ctx.fillText('USB · 460800', W - 280, 41)
    // RPM gauge card
    const card = (x, y, w, h) => { ctx.fillStyle = '#16213d'; ctx.beginPath(); ctx.roundRect(x, y, w, h, 18); ctx.fill() }
    card(28, 100, 440, 300)
    ctx.strokeStyle = '#1e293b'; ctx.lineWidth = 26
    ctx.beginPath(); ctx.arc(248, 290, 150, Math.PI * 0.8, Math.PI * 2.2); ctx.stroke()
    const arc = ctx.createLinearGradient(100, 0, 400, 0)
    arc.addColorStop(0, '#22d3ee'); arc.addColorStop(1, '#a78bfa')
    ctx.strokeStyle = arc
    ctx.beginPath(); ctx.arc(248, 290, 150, Math.PI * 0.8, Math.PI * 1.55); ctx.stroke()
    ctx.fillStyle = '#fff'; ctx.textAlign = 'center'; ctx.font = `700 70px ${FONT}`
    ctx.fillText('3000', 248, 290)
    ctx.fillStyle = '#94a3b8'; ctx.font = `500 26px ${FONT}`; ctx.fillText('RPM · 0x204', 248, 350)
    // raw monitor list
    card(492, 100, 504, 300)
    ctx.textAlign = 'left'; ctx.fillStyle = '#cbd5e1'; ctx.font = `600 26px ${FONT}`
    ctx.fillText('Raw Monitor · CAN 500k', 516, 134)
    const rows = [['0x204', '00 00 00 05 DC 00 00 00'], ['0x7A0', '03 22 D0 xx 00 00 00 00'], ['0x7A8', '05 62 D0 xx .. .. 00 00'], ['0x202', '00 00 00 00 F0 00 1F 40']]
    ctx.font = `500 24px Consolas, "Courier New", monospace`
    rows.forEach(([id, data], i) => {
      ctx.fillStyle = '#facc15'; ctx.fillText(id, 516, 186 + i * 52)
      ctx.fillStyle = '#e2e8f0'; ctx.fillText(data, 616, 186 + i * 52)
    })
    // bottom tiles
    const tiles = [['CAN', '500 kbps', '#facc15'], ['SPI', '4.5 MHz', '#4ade80'], ['UART', '460800', '#60a5fa'], ['Cloud', 'Supabase', '#3ecf8e']]
    tiles.forEach(([k, val, col], i) => {
      const x = 28 + i * 246
      card(x, 424, 226, 196)
      ctx.fillStyle = col; ctx.font = `700 30px ${FONT}`; ctx.fillText(k, x + 22, 470)
      ctx.fillStyle = '#fff'; ctx.font = `600 34px ${FONT}`; ctx.fillText(val, x + 22, 540)
    })
  })
}

// ── Bench PSU display ──────────────────────────────────────────────────────
export function makePsuDisplay() {
  return canvasTexture(512, 192, (ctx, W, H) => {
    ctx.fillStyle = '#100404'; ctx.fillRect(0, 0, W, H)
    ctx.fillStyle = '#ff3b30'
    ctx.font = `700 120px Consolas, "Courier New", monospace`
    ctx.textBaseline = 'middle'
    ctx.fillText('12.00', 24, H / 2 + 6)
    ctx.font = `700 64px ${FONT}`
    ctx.fillText('V', 420, H / 2 + 14)
  })
}

// ── Generic label (chip markings, stickers) ────────────────────────────────
export function makeLabel(lines, { w = 512, h = 256, bg = '#111', fg = '#e5e7eb', size = 64, weight = 700, align = 'center', border } = {}) {
  return canvasTexture(w, h, (ctx) => {
    ctx.fillStyle = bg; ctx.fillRect(0, 0, w, h)
    if (border) { ctx.strokeStyle = border; ctx.lineWidth = 8; ctx.strokeRect(6, 6, w - 12, h - 12) }
    ctx.fillStyle = fg
    ctx.textAlign = align
    ctx.textBaseline = 'middle'
    const n = lines.length
    lines.forEach((line, i) => {
      const s = i === 0 ? size : size * 0.6
      ctx.font = `${i === 0 ? weight : 500} ${s}px ${FONT}`
      ctx.fillText(line, align === 'center' ? w / 2 : 24, (h / (n + 1)) * (i + 1))
    })
  })
}

// ── Yellow perfboard (prototype board) with a plated-hole grid ─────────────
export function makePerfboard() {
  return canvasTexture(1024, 512, (ctx, W, H) => {
    ctx.fillStyle = '#d9b44a'
    ctx.fillRect(0, 0, W, H)
    const p = 16
    for (let y = p / 2; y < H; y += p) {
      for (let x = p / 2; x < W; x += p) {
        ctx.fillStyle = '#b9873a'
        ctx.beginPath(); ctx.arc(x, y, 5.2, 0, Math.PI * 2); ctx.fill()
        ctx.fillStyle = '#4a3410'
        ctx.beginPath(); ctx.arc(x, y, 2.2, 0, Math.PI * 2); ctx.fill()
      }
    }
  })
}
