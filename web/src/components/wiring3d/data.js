// ════════════════════════════════════════════════════════════════════════════
//  3D bench data — positions, wire routes, layers and technical facts.
//
//  Facts come ONLY from the repo:
//    • web/public/wiring_diagram.html  (wire colours, MCP2515/TJA1050, CP2102 VID/PID)
//    • docs/STM32_DEBUG_GUIDE.md, docs/stm32-setup-guide.md, stm32/Core/Src/main.c
//      (SPI1 4.5 MHz, USART1 460800 8N1, PB0 = MCP2515 CS, INT not wired (polling), PC13 LED)
//    • Termination (bench owner, 2026-12-13): only 2 × 120 Ω — R1 built into the model box,
//      R2 on the MCP2515 module inside the VCI. No separate terminator blocks on the bus.
//    • docs/ford-ranger-can-tachometer-guide.md, docs/instructor-guide-tr4021-v2.md
//      (CAN 500 kbps app/fw default, IPC 0x720 / RPM 0x204, BCM 0x7A0/0x7A8, 12 V bench supply)
//  Anything the repo does not state (IPC/BCM/ignition connector pinouts) is labelled
//  generically — no invented pin numbers.
//
//  Units: 1 unit ≈ 10 cm on the bench (boards are drawn enlarged for readability).
// ════════════════════════════════════════════════════════════════════════════
import * as THREE from 'three'

const v = (x, y, z) => new THREE.Vector3(x, y, z)

// ── Wire colours — copied from wiring_diagram.html stroke colours ───────────
export const COLORS = {
  pwr: '#ff5555',     // w_pwr (12 V)
  v33: '#ff8a8a',     // w_33v (dashed red in 2D → lighter red here)
  ign: '#fb7185',     // switched ignition feed (not in 2D → generic pink-red)
  gnd: '#6b7280',     // w_gnd0 / w_gnd1
  canh: '#FFD700',    // w_canh
  canl: '#FFA500',    // w_canl
  cs: '#22C55E',      // w_cs
  sck: '#16a34a',     // w_sck
  miso: '#4ade80',    // w_miso
  mosi: '#86efac',    // w_mosi
  int: '#FB923C',     // w_int
  tx: '#60A5FA',      // w_tx
  rx: '#93c5fd',      // w_rx
  usb: '#A78BFA',     // w_usb
  cloud: '#3ECF8E',   // Supabase green
}

// ── Layers (toggleable wire groups) ────────────────────────────────────────
export const LAYERS = [
  { id: 'power', color: COLORS.pwr },
  { id: 'can', color: COLORS.canh },
  { id: 'spi', color: COLORS.cs },
  { id: 'uart', color: COLORS.tx },
  { id: 'usb', color: COLORS.usb },
]

// ── The model box (bench owner's photo, 2026-12-15) ───────────────────────
//  Rectangular box ≈ 12 cm tall. Top panel: IPC mounted face-up, printed wiring,
//  DLC (OBD-II) socket and two 4 mm power jacks. Inside: BCM, ignition lock, R1 120 Ω.
//  The key sticks out through a round hole in the front face. DLC → VCI by a DLC–DB9 cable;
//  the VCI sits under the tablet. Top-panel texture = the owner's photo (public/wiring3d/box_top.jpg).
export const BOX = { W: 5.6, D: 5.2, H: 1.7 }
const BOX_C = [-4.2, 0, -0.3]
// panel photo pixel (942 × 875 crop) → world point on the box top
const PX = BOX.W / 942
const onTop = (px, py, y = BOX.H) => [BOX_C[0] + (px - 471) * PX, y, BOX_C[2] + (py - 437.5) * PX]

export const POS = {
  psu: [-9.7, 0, -1.3],
  box: BOX_C,
  ipc: onTop(471, 192),                   // cluster centre (face-up on the panel)
  bcm: [-3.85, 0, 0.25],                  // inside the box, under the printed BCM
  ignition: [onTop(851, 0)[0], 0.85, BOX_C[2] + BOX.D / 2 + 0.005], // lock face on the front wall
  dlc: onTop(297, 668),                   // DLC socket on the panel
  jackPos: onTop(297, 574),               // red 4 mm jack (+12 V)
  jackNeg: onTop(244, 577),               // black 4 mm jack (GND)
  term1: [-5.95, 0.06, 1.25],             // R1 inside the box, next to the DLC harness
  term2: [3.42, 0.36, 0.55],              // on the MCP2515 module (world)
  vci: [5.7, 0, 0.8],
  mcp2515: [3.75, 0.3, 0.8],
  stm32: [5.5, 0.3, 0.8],
  cp2102: [7.15, 0.3, 0.8],
  hub: [8.5, 0, 0.8],
  tablet: [5.7, 0, -1.45],                // on its stand right behind/above the VCI
  cloud: [5.7, 6.6, -2.6],
}

// Tablet screen transform (group position + lean-back) → used to find the USB-C port
export const TABLET_TILT = -0.24
export const TABLET_SCREEN_Y = 2.75
function tabletLocalToWorld(x, y, z) {
  const m = new THREE.Matrix4().compose(
    v(POS.tablet[0], TABLET_SCREEN_Y, POS.tablet[2]),
    new THREE.Quaternion().setFromEuler(new THREE.Euler(TABLET_TILT, 0, 0)),
    v(1, 1, 1),
  )
  return v(x, y, z).applyMatrix4(m)
}
export const TABLET_PORT_LOCAL = [1.78, -0.45, 0] // USB-C on the right edge (towards the USB hub)
const TABLET_PORT = tabletLocalToWorld(...TABLET_PORT_LOCAL)
const TABLET_TOP = tabletLocalToWorld(0, 1.15, 0)

// ── Header pin coordinates on the boards (world) ───────────────────────────
// MCP2515 module 7-pin header (right edge), labels as in wiring_diagram.html
export const MCP_HEADER = ['VCC', 'GND', 'CS', 'SO', 'SI', 'SCK', 'INT']
const mcpPin = (name) => v(POS.mcp2515[0] + 0.75, 0.56, POS.mcp2515[2] - 0.45 + MCP_HEADER.indexOf(name) * 0.15)
// MCP2515 screw terminal: CAN_H / CAN_L / GND (left edge, as in 2D diagram)
export const MCP_TERMINAL = ['CAN_H', 'CAN_L', 'GND']
// Green screw-terminal block on the left edge of the perfboard (the DB9 port is wired to it)
export const GTB_X = 2.8
const gtb = (name) => v(GTB_X, 0.5, POS.mcp2515[2] - 0.25 + MCP_TERMINAL.indexOf(name) * 0.25)
const mcpTerm = (name) => v(POS.mcp2515[0] - 0.72, 0.52, POS.mcp2515[2] - 0.2 + MCP_TERMINAL.indexOf(name) * 0.2)
// DB9 port on the left wall of the VCI (the DLC–DB9 cable plugs in here)
export const DB9 = [POS.vci[0] - 3.3, 0.42, 0.68]

// Blue Pill 2×20 headers — only the signals used by the firmware are labelled
export const BP_LEFT = { PA4: 8, PA5: 9, PA6: 10, PA7: 11, PB0: 12, '5V': 16, GND: 17 }
export const BP_RIGHT = { PA9: 5, PA10: 6, GND: 18 }
const bpPin = (side, name) => {
  const idx = side === 'L' ? BP_LEFT[name] : BP_RIGHT[name]
  return v(POS.stm32[0] + (side === 'L' ? -0.36 : 0.36), 0.56, POS.stm32[2] - 0.95 + idx * 0.1)
}
// CP2102 module header (facing the Blue Pill)
export const CP_HEADER = ['DTR', 'RXD', 'TXD', 'GND', '5V', '3V3']
const cpPin = (name) => v(POS.cp2102[0] - 0.6, 0.56, POS.cp2102[2] - 0.25 + CP_HEADER.indexOf(name) * 0.1)

// Dupont jumper arc between two header pins
function jumper(a, b, h) {
  const up = (p) => v(p.x, p.y + 0.25, p.z)
  const mid = v((a.x + b.x) / 2, h, (a.z + b.z) / 2)
  return [a, up(a), mid, up(b), b]
}

// ── Connection points ──────────────────────────────────────────────────────
const H = BOX.H
const PSU_POS = v(POS.psu[0] + 0.35, 0.35, POS.psu[2] + 1.13)
const PSU_NEG = v(POS.psu[0] + 0.75, 0.35, POS.psu[2] + 1.13)
const JACK_P_TOP = v(POS.jackPos[0], H + 0.42, POS.jackPos[2])   // banana plug tails (outside)
const JACK_N_TOP = v(POS.jackNeg[0], H + 0.42, POS.jackNeg[2])
const JACK_P_IN = v(POS.jackPos[0], H - 0.2, POS.jackPos[2])     // jack terminals (inside the box)
const JACK_N_IN = v(POS.jackNeg[0], H - 0.2, POS.jackNeg[2])
const DLC_IN = v(POS.dlc[0], H - 0.2, POS.dlc[2])
const DLC_PLUG = v(POS.dlc[0], H + 0.5, POS.dlc[2])                // top of the cable's OBD plug
const IPC_CONN = v(POS.ipc[0] + 0.9, H - 0.2, POS.ipc[2] + 0.2)  // cluster harness, under the panel
const BCM_PWR = v(POS.bcm[0] - 0.75, 0.36, POS.bcm[2] + 1.2)
const BCM_CAN = v(POS.bcm[0] + 0.7, 0.36, POS.bcm[2] + 1.2)
const BCM_IGN = v(POS.bcm[0] + 1.2, 0.36, POS.bcm[2] + 1.2)
const IGN_IN = v(POS.ignition[0], POS.ignition[1], POS.ignition[2] - 1.05) // back of the lock body
const R1_TOP = v(POS.term1[0], 0.48, POS.term1[2])
const DB9_IN = v(DB9[0] + 0.12, DB9[1], DB9[2])
const DB9_PLUG = v(DB9[0] - 0.42, DB9[1], DB9[2])

// DLC–DB9 cable: up out of the OBD plug, over the front edge, along the table into the VCI
const CABLE_PTS = [
  DLC_PLUG, v(POS.dlc[0] + 0.1, H + 0.85, POS.dlc[2] + 0.6), v(POS.dlc[0] + 0.4, H + 0.55, BOX_C[2] + BOX.D / 2 + 0.3),
  v(POS.dlc[0] + 0.8, 0.7, BOX_C[2] + BOX.D / 2 + 0.8), v(POS.dlc[0] + 1.3, 0.08, BOX_C[2] + BOX.D / 2 + 1.25), v(-0.6, 0.07, 3.3), v(1.3, 0.08, 2.2),
  v(1.75, 0.25, DB9[2]), DB9_PLUG,
]

// ── Wires ──────────────────────────────────────────────────────────────────
//  kind: 'wire' (single tube) | 'pair' (CAN_H/CAN_L twisted pair) | 'cable' (jacketed cable)
//  ign: true → only energised when key is in ACC/RUN/START · harness: true → inside the model box
export const WIRES = [
  // Power — bench supply → 4 mm jacks on the box top
  { id: 'psu_pos', layer: 'power', color: COLORS.pwr, r: 0.05, from: 'PSU +12 V', to: 'Red jack (box top)',
    pts: [PSU_POS, v(PSU_POS.x, 0.08, PSU_POS.z + 0.4), v(-8.2, 0.08, 0.9), v(-7.45, 0.3, 0.75), v(-7.2, H + 0.5, 0.6), v(-6.2, H + 0.9, 0.55), JACK_P_TOP] },
  { id: 'psu_neg', layer: 'power', color: COLORS.gnd, r: 0.05, from: 'PSU GND', to: 'Black jack (box top)',
    pts: [PSU_NEG, v(PSU_NEG.x, 0.08, PSU_NEG.z + 0.25), v(-8.1, 0.08, 0.7), v(-7.4, 0.3, 0.6), v(-7.15, H + 0.4, 0.5), v(-6.3, H + 0.75, 0.5), JACK_N_TOP] },
  // Inside the box (harness)
  { id: 'pwr_bcm', layer: 'power', color: COLORS.pwr, r: 0.035, harness: true, from: 'Red jack', to: 'BCM (C2280A pin 18)',
    pts: [JACK_P_IN, v(JACK_P_IN.x + 0.15, 1.1, JACK_P_IN.z + 0.4), v(BCM_PWR.x - 0.2, 0.6, BCM_PWR.z + 0.5), v(BCM_PWR.x, 0.45, BCM_PWR.z + 0.25), BCM_PWR] },
  { id: 'pwr_ipc', layer: 'power', color: COLORS.pwr, r: 0.035, harness: true, from: 'Red jack', to: 'IPC',
    pts: [JACK_P_IN, v(JACK_P_IN.x + 0.3, 1.35, JACK_P_IN.z - 0.6), v(IPC_CONN.x - 0.8, 1.4, IPC_CONN.z + 0.5), v(IPC_CONN.x - 0.12, IPC_CONN.y, IPC_CONN.z)] },
  { id: 'gnd_ipc', layer: 'power', color: COLORS.gnd, r: 0.033, harness: true, from: 'Black jack', to: 'IPC',
    pts: [JACK_N_IN, v(JACK_N_IN.x + 0.2, 1.3, JACK_N_IN.z - 0.7), v(IPC_CONN.x - 0.9, 1.33, IPC_CONN.z + 0.4), v(IPC_CONN.x + 0.12, IPC_CONN.y, IPC_CONN.z)] },
  { id: 'gnd_bcm', layer: 'power', color: COLORS.gnd, r: 0.033, harness: true, from: 'Black jack', to: 'BCM',
    pts: [JACK_N_IN, v(JACK_N_IN.x - 0.1, 1.0, JACK_N_IN.z + 0.5), v(BCM_PWR.x - 0.4, 0.55, BCM_PWR.z + 0.55), v(BCM_PWR.x + 0.12, 0.45, BCM_PWR.z + 0.25), v(BCM_PWR.x + 0.12, BCM_PWR.y, BCM_PWR.z)] },
  { id: 'pwr_ign', layer: 'power', color: COLORS.pwr, r: 0.035, harness: true, from: 'Red jack', to: 'Ignition lock (B+)',
    pts: [JACK_P_IN, v(JACK_P_IN.x + 0.6, 1.4, JACK_P_IN.z + 1.2), v(-3.0, 1.35, 2.0), v(IGN_IN.x - 0.35, 1.05, IGN_IN.z - 0.1), v(IGN_IN.x - 0.1, IGN_IN.y + 0.08, IGN_IN.z)] },
  { id: 'ign_bcm', layer: 'power', color: COLORS.ign, r: 0.035, harness: true, ign: true, from: 'Ignition lock', to: 'BCM (C2280G/2 · C2280B/J1)',
    pts: [v(IGN_IN.x + 0.1, IGN_IN.y - 0.08, IGN_IN.z), v(IGN_IN.x - 0.2, 0.55, IGN_IN.z - 0.15), v(BCM_IGN.x, 0.5, BCM_IGN.z + 0.4), BCM_IGN] },
  { id: 'v33', layer: 'power', color: COLORS.v33, r: 0.028, from: 'Blue Pill 5V', to: 'MCP2515 VCC',
    pts: jumper(bpPin('L', '5V'), mcpPin('VCC'), 1.05) },
  { id: 'gnd_spi', layer: 'power', color: COLORS.gnd, r: 0.028, from: 'Blue Pill GND', to: 'MCP2515 GND',
    pts: jumper(bpPin('L', 'GND'), mcpPin('GND'), 1.1) },
  { id: 'gnd_uart', layer: 'power', color: COLORS.gnd, r: 0.028, from: 'Blue Pill GND', to: 'CP2102 GND',
    pts: jumper(bpPin('R', 'GND'), cpPin('GND'), 0.95) },

  // CAN — inside the box: IPC + BCM tap the DLC pins 6/14, R1 120 Ω across the pair
  { id: 'can_ipc', kind: 'pair', layer: 'can', r: 0.028, harness: true, from: 'DLC pin 6 / 14', to: 'IPC',
    pts: [DLC_IN, v(DLC_IN.x + 0.3, 1.25, DLC_IN.z - 0.9), v(IPC_CONN.x - 0.4, 1.3, IPC_CONN.z + 0.6), v(IPC_CONN.x + 0.3, IPC_CONN.y, IPC_CONN.z)] },
  { id: 'can_bcm', kind: 'pair', layer: 'can', r: 0.028, harness: true, from: 'DLC pin 6 / 14', to: 'BCM (C2280B/J5 pins 9 · 10)',
    pts: [DLC_IN, v(DLC_IN.x + 0.4, 1.0, DLC_IN.z + 0.7), v(BCM_CAN.x - 0.3, 0.6, BCM_CAN.z + 0.5), v(BCM_CAN.x, 0.45, BCM_CAN.z + 0.25), BCM_CAN] },
  { id: 'can_r1', kind: 'pair', layer: 'can', r: 0.025, harness: true, from: 'DLC pin 6 / 14', to: 'R1 120 Ω (in the box)',
    pts: [DLC_IN, v(DLC_IN.x - 0.35, 1.0, DLC_IN.z + 0.1), v(R1_TOP.x, 0.75, R1_TOP.z), R1_TOP] },
  // CAN — DLC–DB9 cable from the box top to the VCI
  { id: 'dlc_db9', kind: 'cable', layer: 'can', color: '#1b1d22', glowColor: COLORS.canh, r: 0.075, from: 'DLC (box top)', to: 'VCI DB9 port',
    pts: CABLE_PTS },
  { id: 'db9_canh', layer: 'can', color: COLORS.canh, r: 0.024, from: 'DB9', to: 'Terminal block CAN_H',
    pts: [DB9_IN, v(DB9_IN.x + 0.12, 0.5, gtb('CAN_H').z), v(GTB_X - 0.15, 0.5, gtb('CAN_H').z)] },
  { id: 'db9_canl', layer: 'can', color: COLORS.canl, r: 0.024, from: 'DB9', to: 'Terminal block CAN_L',
    pts: [DB9_IN, v(DB9_IN.x + 0.12, 0.46, gtb('CAN_L').z), v(GTB_X - 0.15, 0.5, gtb('CAN_L').z)] },
  { id: 'vci_canh', layer: 'can', color: COLORS.canh, r: 0.025, inner: true, from: 'Terminal block', to: 'MCP2515 CAN_H', pts: jumper(gtb('CAN_H'), mcpTerm('CAN_H'), 0.7) },
  { id: 'vci_canl', layer: 'can', color: COLORS.canl, r: 0.025, inner: true, from: 'Terminal block', to: 'MCP2515 CAN_L', pts: jumper(gtb('CAN_L'), mcpTerm('CAN_L'), 0.65) },

  // SPI — STM32 SPI1 ↔ MCP2515 (Mode 0, 4.5 MHz); CS = PB0; INT not wired (firmware polls)
  { id: 'spi_cs', layer: 'spi', color: COLORS.cs, r: 0.026, from: 'PB0', to: 'MCP2515 CS', pts: jumper(bpPin('L', 'PB0'), mcpPin('CS'), 0.8) },
  { id: 'spi_sck', layer: 'spi', color: COLORS.sck, r: 0.026, from: 'PA5', to: 'MCP2515 SCK', pts: jumper(bpPin('L', 'PA5'), mcpPin('SCK'), 0.86) },
  { id: 'spi_miso', layer: 'spi', color: COLORS.miso, r: 0.026, from: 'MCP2515 SO', to: 'PA6', pts: jumper(mcpPin('SO'), bpPin('L', 'PA6'), 0.92) },
  { id: 'spi_mosi', layer: 'spi', color: COLORS.mosi, r: 0.026, from: 'PA7', to: 'MCP2515 SI', pts: jumper(bpPin('L', 'PA7'), mcpPin('SI'), 0.98) },

  // UART — USART1 ↔ CP2102 (TX/RX crossed)
  { id: 'uart_tx', layer: 'uart', color: COLORS.tx, r: 0.03, from: 'PA9 (USART1_TX)', to: 'CP2102 RXD', pts: jumper(bpPin('R', 'PA9'), cpPin('RXD'), 0.85) },
  { id: 'uart_rx', layer: 'uart', color: COLORS.rx, r: 0.03, from: 'CP2102 TXD', to: 'PA10 (USART1_RX)', pts: jumper(cpPin('TXD'), bpPin('R', 'PA10'), 0.75) },

  // USB — CP2102 → hub → OTG → Android tablet (on its stand above the VCI)
  { id: 'usb', layer: 'usb', color: COLORS.usb, r: 0.06, from: 'USB hub', to: 'Tablet USB-C (OTG)',
    pts: [v(8.8, 0.3, 0.8), v(9.45, 0.3, 0.5), v(9.5, 1.0, -0.6), v(TABLET_PORT.x + 0.9, TABLET_PORT.y - 0.3, TABLET_PORT.z + 0.1), v(TABLET_PORT.x + 0.12, TABLET_PORT.y, TABLET_PORT.z)] },
]

export const WIRE_BY_ID = Object.fromEntries(WIRES.map((w) => [w.id, w]))

// Cloud link (dashed line, always visible)
export const CLOUD_LINK = [TABLET_TOP, v(6.2, 4.9, -2.0), v(POS.cloud[0], POS.cloud[1] - 0.85, POS.cloud[2] + 0.2)]

// ── Technical rows for the info panel (language-neutral strings) ───────────
//  [rowLabelKey, value]  — row labels are i18n keys under wiring3d.rows.*
export const PART_ROWS = {
  psu: [['output', '12 V DC'], ['feeds', 'Model box through the 4 mm jacks on its top (red +12 V · black GND)'], ['note', 'BCM < 11 V → UDS NRC 0x22']],
  box: [['size', 'Rectangular box, ≈ 12 cm tall'], ['top', 'IPC (face-up) · DLC socket · 12 V jacks · printed wiring'], ['inside', 'BCM · ignition lock · R1 120 Ω'], ['key', 'Key comes out through a round hole in the front face']],
  dlc: [['connector', 'SAE J1962 16-pin socket on the box top'], ['pins', '6 = CAN_H · 14 = CAN_L'], ['inside', 'DLC 6/14 → IPC connector and BCM C2280B/J5 pins 9 · 10 (panel print)'], ['cable', 'DLC – DB9 cable → DB9 port of the VCI']],
  ignition: [['positions', 'LOCK · ACC · RUN · START'], ['placement', 'Inside the box; key through the round hole in the front face'], ['feeds', 'Switched ignition → BCM'], ['pins', 'BCM C2280G/2 pins 33 · 37 · 50 · C2280B/J1 pins 12 · 14 (panel print)']],
  ipc: [['placement', 'Mounted face-up on the box top'], ['bus', 'CAN · 500 kbps (DLC pins 6/14)'], ['ids', 'UDS 0x720 · gauges: 0x204 RPM · 0x202 speed · 0x156 coolant'], ['formula', 'RPM raw = RPM × 0.5 (bytes 3–4) · speed raw = km/h × 100 (bytes 6–7)'], ['timing', 'resend 50–100 ms (watchdog 0.5–2 s)'], ['power', '12 V from the box jacks']],
  bcm: [['placement', 'Inside the model box'], ['bus', 'CAN · 500 kbps (C2280B/J5 pins 9 · 10)'], ['ids', 'UDS req 0x7A0 / resp 0x7A8'], ['dids', '0xD000 – 0xDFFF'], ['power', '12 V at C2280A pin 18 (≥ 11 V)']],
  term1: [['value', '120 Ω'], ['placement', 'Inside the model box (IPC/BCM end of the bus)'], ['termination', 'R1 ∥ R2 = 60 Ω across CAN_H–CAN_L'], ['note', 'Built in — no extra resistor needs to be added']],
  term2: [['value', '120 Ω'], ['placement', 'On the MCP2515 module, inside the VCI (VCI end of the bus)'], ['termination', 'R1 ∥ R2 = 60 Ω across CAN_H–CAN_L'], ['note', 'Built in — no extra resistor needs to be added']],
  vci: [['placement', 'Under the tablet'], ['contents', 'Black enclosure · perfboard: MCP2515 + TJA1050 · STM32F103C8T6 · CP2102 · USB hub'], ['can', 'DB9 port (DLC – DB9 cable) → screw terminal CAN_H / CAN_L'], ['frame', 'AA | TYPE | LEN | PAYLOAD | XOR | 55'], ['types', '0x10 SEND_CAN · 0x20 SET_BAUD · 0x21 SET_FILTER · 0x30 PING · 0x01 CAN_RX']],
  mcp2515: [['chip', 'MCP2515 CAN controller + TJA1050 transceiver'], ['clock', '8 MHz crystal'], ['spi', 'Mode 0 · ≤ 10 MHz (runs 4.5 MHz)'], ['power', 'VCC 5 V ← Blue Pill 5V pin'], ['pins', 'CS · SO · SI · SCK → PB0 · PA6 · PA7 · PA5 (INT not wired — polling)'], ['can', 'Terminal CAN_H / CAN_L / GND'], ['termination', 'On-board 120 Ω = R2 (VCI end of the bus)']],
  stm32: [['chip', 'STM32F103C8T6 · Cortex-M3 · 72 MHz'], ['memory', '64 KB Flash / 20 KB RAM'], ['spi', 'SPI1: PA5 SCK · PA6 MISO · PA7 MOSI · PB0 CS'], ['irq', 'MCP2515 INT not wired — polled in main loop'], ['uart', 'USART1: PA9 TX · PA10 RX · 460800 8N1'], ['led', 'PC13 (active-low)'], ['debug', 'SWD PA13 / PA14']],
  cp2102: [['chip', 'Silicon Labs CP2102'], ['usb', 'VID 0x10C4 / PID 0xEA60 · Full Speed 12 Mbps'], ['uart', 'RXD ← PA9 · TXD → PA10 · 3.3 V TTL'], ['speed', '460800 8N1'], ['power', 'USB 5 V from the tablet (OTG)']],
  tablet: [['app', 'BKDiagnostic · Jetpack Compose'], ['placement', 'On a stand above the VCI'], ['usb', 'OTG host · usb-serial-for-android'], ['speed', 'USB CDC/VCP · 460800 8N1'], ['cloud', 'Supabase']],
  cloud: [['service', 'Supabase'], ['data', 'Auth · lab data · activity logs'], ['transport', 'HTTPS']],
}

export const LAYER_ROWS = {
  power: [['voltage', '12 V bench → box jacks · VCI: USB 5 V from the tablet → CP2102 → MCP2515 module 5 V, STM32 logic 3.3 V'], ['note', 'Common GND inside the box']],
  can: [['standard', 'ISO 11898-2 · CAN 2.0A (11-bit)'], ['speed', '500 kbps (app/firmware default) · fw: 125/250/500/1000'], ['levels', 'Dominant H 3.5 V / L 1.5 V · recessive 2.5 V'], ['termination', 'R1 120 Ω (model box) + R2 120 Ω (MCP2515) → 60 Ω'], ['cable', 'DLC pin 6 / 14 → DLC – DB9 cable → VCI']],
  spi: [['mode', 'SPI Mode 0 (CPOL 0, CPHA 0) · MSB first'], ['speed', '4.5 MHz (72 MHz / 16)'], ['cs', 'PB0 software CS, active LOW']],
  uart: [['port', 'USART1 PA9 / PA10'], ['speed', '460800 bps · 8N1 · 3.3 V TTL'], ['note', 'TX ↔ RX crossed']],
  usb: [['class', 'USB CDC virtual COM'], ['speed', 'Full Speed 12 Mbps'], ['ids', 'VID 0x10C4 / PID 0xEA60']],
}

// ── Signal-flow path (packets travel along these, in order) ────────────────
const mcpChip = v(POS.mcp2515[0] + 0.15, 0.45, POS.mcp2515[2] - 0.25)
const stmChip = v(POS.stm32[0], 0.45, POS.stm32[2])
const cpChip = v(POS.cp2102[0], 0.45, POS.cp2102[2])
export const FLOW_SEGMENTS = [
  { layer: 'can', color: COLORS.canh, pts: [BCM_CAN, v(BCM_CAN.x, 0.45, BCM_CAN.z + 0.25), v(BCM_CAN.x - 0.3, 0.6, BCM_CAN.z + 0.5), v(DLC_IN.x + 0.4, 1.0, DLC_IN.z + 0.7), DLC_IN, ...CABLE_PTS.slice(0, -1).map((p) => p.clone().setY(p.y + 0.05)), DB9_PLUG, DB9_IN, v(DB9_IN.x + 0.12, 0.5, gtb('CAN_H').z), ...jumper(gtb('CAN_H'), mcpTerm('CAN_H'), 0.7)] },
  { layer: 'can', color: COLORS.canl, pts: [mcpTerm('CAN_H'), v(POS.mcp2515[0] - 0.35, 0.45, 0.9), mcpChip, v(mcpPin('SO').x - 0.1, 0.5, mcpPin('SO').z)] },
  { layer: 'spi', color: COLORS.miso, pts: jumper(mcpPin('SO'), bpPin('L', 'PA6'), 0.92) },
  { layer: 'spi', color: '#38bdf8', pts: [bpPin('L', 'PA6'), stmChip, bpPin('R', 'PA9')] },
  { layer: 'uart', color: COLORS.tx, pts: jumper(bpPin('R', 'PA9'), cpPin('RXD'), 0.85) },
  { layer: 'uart', color: COLORS.rx, pts: [cpPin('RXD'), cpChip, v(7.97, 0.4, 0.8)] },
  { layer: 'usb', color: COLORS.usb, pts: [v(7.97, 0.4, 0.8), v(8.5, 0.42, 0.8), v(8.8, 0.3, 0.8), v(9.45, 0.3, 0.5), v(9.5, 1.0, -0.6), v(TABLET_PORT.x + 0.9, TABLET_PORT.y - 0.3, TABLET_PORT.z + 0.1), TABLET_PORT] },
  { layer: 'cloud', color: COLORS.cloud, pts: [TABLET_PORT, tabletLocalToWorld(0, 0, 0.1), ...CLOUD_LINK] },
]

// Protocol labels (shown in the scene)
export const PROTOCOL_LABELS = [
  { layer: 'can', color: COLORS.canh, text: 'CAN · 500 kbps · DLC–DB9', pos: [-1.2, 0.5, 3.6] },
  { layer: 'spi', color: COLORS.cs, text: 'SPI · 4.5 MHz', pos: [4.2, 0.25, 2.7] },
  { layer: 'uart', color: COLORS.tx, text: 'UART · 460800', pos: [7.0, 0.25, 2.7] },
  { layer: 'usb', color: COLORS.usb, text: 'USB CDC · 12 Mbps', pos: [10.2, 1.2, -0.2] },
  { layer: 'cloud', color: COLORS.cloud, text: 'HTTPS · Supabase', pos: [7.6, 5.2, -2.2] },
]

// ── Camera presets ─────────────────────────────────────────────────────────
export const CAMERA_PRESETS = {
  overview: { pos: [-0.6, 11.5, 19.5], target: [-0.6, 1.3, 0.2] },
  ipc: { pos: [-3.2, 6.8, 8.6], target: [-4.2, 1.2, 0] },
  can: { pos: [-1.0, 6.0, 9.0], target: [-1.6, 0.8, 1.2] },
  vci: { pos: [5.8, 4.8, 6.6], target: [5.8, 0.6, 0.6] },
  tablet: { pos: [6.6, 5.0, 7.4], target: [5.7, 2.6, -1.2] },
}

// Ignition key positions (angle of the key about the lock axis, radians)
export const KEY_POSITIONS = ['LOCK', 'ACC', 'RUN', 'START']
export const KEY_ANGLES = { LOCK: 0, ACC: -0.6, RUN: -1.2, START: -1.75 }

// Part → which halo radius / centre (for selection ring)
export const HALOS = {
  psu: { c: [POS.psu[0], POS.psu[2]], r: 1.6 },
  box: { c: [BOX_C[0], BOX_C[2]], r: 4.0 },
  ipc: { c: [POS.ipc[0], POS.ipc[2]], r: 2.9, y: BOX.H + 0.02 },
  dlc: { c: [POS.dlc[0], POS.dlc[2]], r: 0.7, y: BOX.H + 0.02 },
  ignition: { c: [POS.ignition[0], POS.ignition[2] + 0.3], r: 0.6 },
  bcm: { c: [POS.bcm[0], POS.bcm[2]], r: 1.8, y: 0.1 },
  term1: { c: [POS.term1[0], POS.term1[2]], r: 0.45, y: 0.1 },
  term2: { c: [POS.term2[0], POS.term2[2]], r: 0.32, y: 0.5 },
  vci: { c: [POS.vci[0], POS.vci[2]], r: 3.6 },
  mcp2515: { c: [POS.mcp2515[0], POS.mcp2515[2]], r: 1.1 },
  stm32: { c: [POS.stm32[0], POS.stm32[2]], r: 1.25 },
  cp2102: { c: [POS.cp2102[0], POS.cp2102[2]], r: 0.85 },
  tablet: { c: [POS.tablet[0], POS.tablet[2]], r: 2.0 },
  cloud: { c: [POS.cloud[0], POS.cloud[2]], r: 1.8, y: POS.cloud[1] - 1.2 },
}
