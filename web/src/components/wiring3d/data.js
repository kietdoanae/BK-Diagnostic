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

// ── Part placements (world) ────────────────────────────────────────────────
export const POS = {
  psu: [-9.6, 0, -2.6],
  ignition: [-7.7, 0, 1.9],
  ipc: [-4.6, 0, -2.7],
  bcm: [-0.6, 0, -2.6],
  term1: [-6.4, 0, 0],
  term2: [3.42, 0.36, 0.55], // on the MCP2515 module (world)
  vci: [5.7, 0, 0.8],
  mcp2515: [3.75, 0.3, 0.8],
  stm32: [5.5, 0.3, 0.8],
  cp2102: [7.15, 0.3, 0.8],
  hub: [8.5, 0, 0.8],
  tablet: [12.3, 0, 0.6],
  cloud: [12.3, 5.7, -1.4],
}

// Tablet screen transform (group position + lean-back) → used to find the USB-C port
export const TABLET_TILT = -0.24
export const TABLET_SCREEN_Y = 1.6
function tabletLocalToWorld(x, y, z) {
  const m = new THREE.Matrix4().compose(
    v(POS.tablet[0], TABLET_SCREEN_Y, POS.tablet[2]),
    new THREE.Quaternion().setFromEuler(new THREE.Euler(TABLET_TILT, 0, 0)),
    v(1, 1, 1),
  )
  return v(x, y, z).applyMatrix4(m)
}
const TABLET_PORT = tabletLocalToWorld(-1.78, -0.45, 0)
const TABLET_TOP = tabletLocalToWorld(0, 1.15, 0)

// ── Header pin coordinates on the boards (world) ───────────────────────────
// MCP2515 module 7-pin header (right edge), labels as in wiring_diagram.html
export const MCP_HEADER = ['VCC', 'GND', 'CS', 'SO', 'SI', 'SCK', 'INT']
const mcpPin = (name) => v(POS.mcp2515[0] + 0.75, 0.56, POS.mcp2515[2] - 0.45 + MCP_HEADER.indexOf(name) * 0.15)
// MCP2515 screw terminal: CAN_H / CAN_L / GND (left edge, as in 2D diagram)
export const MCP_TERMINAL = ['CAN_H', 'CAN_L', 'GND']
// Green screw-terminal block on the left edge of the perfboard (CAN pair + GND enter here)
export const GTB_X = 2.8
const gtb = (name) => v(GTB_X, 0.5, POS.mcp2515[2] - 0.25 + MCP_TERMINAL.indexOf(name) * 0.25)
const mcpTerm = (name) => v(POS.mcp2515[0] - 0.72, 0.52, POS.mcp2515[2] - 0.2 + MCP_TERMINAL.indexOf(name) * 0.2)

// Blue Pill 2×20 headers — only the signals used by the firmware are labelled
export const BP_LEFT = { PA4: 8, PA5: 9, PA6: 10, PA7: 11, PB0: 12, '3V3': 16, GND: 17 }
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

// ── Connection points on the bench ─────────────────────────────────────────
const PSU_POS = v(POS.psu[0] + 0.35, 0.35, POS.psu[2] + 1.1)
const PSU_NEG = v(POS.psu[0] + 0.75, 0.35, POS.psu[2] + 1.1)
const IPC_CONN = v(POS.ipc[0] + 0.9, 0.28, POS.ipc[2] + 0.55)
const BCM_PWR = v(POS.bcm[0] - 0.75, 0.36, POS.bcm[2] + 1.2)
const BCM_CAN = v(POS.bcm[0] + 0.7, 0.36, POS.bcm[2] + 1.2)
const IGN_CONN = v(POS.ignition[0], 0.3, POS.ignition[2] - 0.95)
const BUS_Y = 0.1

// CAN backbone + stubs (centre lines — rendered as twisted pairs)
export const CAN_TAPS = { ipc: -3.7, bcm: 0.1, vci: 1.15 }
const BUS_START = v(POS.term1[0], BUS_Y, 0)
const BUS_END = v(CAN_TAPS.vci, BUS_Y, 0) // bus ends at the VCI stub; R2 sits on the MCP2515 board

// ── Wires ──────────────────────────────────────────────────────────────────
//  kind: 'wire' (single tube) | 'pair' (CAN_H/CAN_L twisted pair)
//  ign: true → only energised when key is in ACC/RUN/START
export const WIRES = [
  // Power — 12 V bench supply (docs: "BCM + Cluster cấp 12V từ ắc quy hoặc bench supply")
  { id: 'pwr_ipc', layer: 'power', color: COLORS.pwr, r: 0.045, from: 'PSU +12V', to: 'IPC',
    pts: [PSU_POS, v(PSU_POS.x, 0.06, -1.15), v(-7.2, 0.06, -1.25), v(-4.6, 0.06, -1.6), v(IPC_CONN.x - 0.12, 0.06, IPC_CONN.z + 0.25), v(IPC_CONN.x - 0.12, IPC_CONN.y, IPC_CONN.z)] },
  { id: 'gnd_ipc', layer: 'power', color: COLORS.gnd, r: 0.04, from: 'PSU GND', to: 'IPC',
    pts: [PSU_NEG, v(PSU_NEG.x, 0.06, -1.25), v(-7.2, 0.06, -1.38), v(-4.6, 0.06, -1.75), v(IPC_CONN.x + 0.12, 0.06, IPC_CONN.z + 0.25), v(IPC_CONN.x + 0.12, IPC_CONN.y, IPC_CONN.z)] },
  { id: 'pwr_bcm', layer: 'power', color: COLORS.pwr, r: 0.045, from: 'PSU +12V', to: 'BCM',
    pts: [PSU_POS, v(PSU_POS.x - 0.05, 0.06, -0.95), v(-6.8, 0.06, -0.85), v(-3.0, 0.06, -0.8), v(BCM_PWR.x - 0.1, 0.06, BCM_PWR.z + 0.35), v(BCM_PWR.x - 0.1, BCM_PWR.y, BCM_PWR.z)] },
  { id: 'gnd_bcm', layer: 'power', color: COLORS.gnd, r: 0.04, from: 'PSU GND', to: 'BCM',
    pts: [PSU_NEG, v(PSU_NEG.x, 0.06, -1.05), v(-6.8, 0.06, -0.98), v(-3.0, 0.06, -0.93), v(BCM_PWR.x + 0.1, 0.06, BCM_PWR.z + 0.3), v(BCM_PWR.x + 0.1, BCM_PWR.y, BCM_PWR.z)] },
  { id: 'pwr_ign', layer: 'power', color: COLORS.pwr, r: 0.045, from: 'PSU +12V', to: 'Ignition switch (B+)',
    pts: [PSU_POS, v(PSU_POS.x, 0.06, -0.6), v(-9.0, 0.06, 0.6), v(-8.1, 0.06, 0.95), v(IGN_CONN.x - 0.1, IGN_CONN.y, IGN_CONN.z)] },
  { id: 'ign_ipc', layer: 'power', color: COLORS.ign, r: 0.04, ign: true, from: 'Ignition switch', to: 'IPC',
    pts: [v(IGN_CONN.x + 0.05, IGN_CONN.y, IGN_CONN.z), v(-7.5, 0.06, 0.55), v(-7.05, 0.06, -0.55), v(-5.2, 0.06, -1.5), v(IPC_CONN.x, 0.06, IPC_CONN.z + 0.3), v(IPC_CONN.x, IPC_CONN.y, IPC_CONN.z)] },
  { id: 'ign_bcm', layer: 'power', color: COLORS.ign, r: 0.04, ign: true, from: 'Ignition switch', to: 'BCM',
    pts: [v(IGN_CONN.x + 0.15, IGN_CONN.y, IGN_CONN.z), v(-7.3, 0.06, 0.6), v(-6.9, 0.06, -0.68), v(-3.0, 0.06, -0.67), v(BCM_PWR.x, 0.06, BCM_PWR.z + 0.4), v(BCM_PWR.x, BCM_PWR.y, BCM_PWR.z)] },
  { id: 'gnd_vci', layer: 'power', color: COLORS.gnd, r: 0.035, from: 'Bench GND', to: 'MCP2515 GND (terminal)',
    pts: [v(BCM_PWR.x + 0.1, 0.06, BCM_PWR.z + 0.3), v(-0.4, 0.06, -0.55), v(1.6, 0.06, -0.45), v(2.1, 0.1, 0.3), v(2.3, 0.3, gtb('GND').z), v(GTB_X - 0.15, 0.5, gtb('GND').z)] },
  { id: 'gnd_term', layer: 'power', color: COLORS.gnd, r: 0.025, inner: true, from: 'Terminal block GND', to: 'MCP2515 GND (terminal)',
    pts: jumper(gtb('GND'), mcpTerm('GND'), 0.75) },
  { id: 'v33', layer: 'power', color: COLORS.v33, r: 0.028, from: 'Blue Pill 3V3', to: 'MCP2515 VCC',
    pts: jumper(bpPin('L', '3V3'), mcpPin('VCC'), 1.05) },
  { id: 'gnd_spi', layer: 'power', color: COLORS.gnd, r: 0.028, from: 'Blue Pill GND', to: 'MCP2515 GND',
    pts: jumper(bpPin('L', 'GND'), mcpPin('GND'), 1.1) },
  { id: 'gnd_uart', layer: 'power', color: COLORS.gnd, r: 0.028, from: 'Blue Pill GND', to: 'CP2102 GND',
    pts: jumper(bpPin('R', 'GND'), cpPin('GND'), 0.95) },

  // CAN — twisted pair, 500 kbps; R1 120 Ω in the model box, R2 120 Ω on the MCP2515 module
  { id: 'can_bus', kind: 'pair', layer: 'can', r: 0.035, from: 'R1 120 Ω (model box)', to: 'VCI (R2 120 Ω on MCP2515)',
    pts: [BUS_START, v(-4.5, BUS_Y, 0.05), v(-1.5, BUS_Y, -0.05), BUS_END] },
  { id: 'can_ipc', kind: 'pair', layer: 'can', r: 0.03, from: 'CAN bus', to: 'IPC',
    pts: [v(CAN_TAPS.ipc, BUS_Y, 0), v(CAN_TAPS.ipc, 0.08, -0.9), v(IPC_CONN.x + 0.3, 0.08, IPC_CONN.z + 0.5), v(IPC_CONN.x + 0.3, IPC_CONN.y, IPC_CONN.z)] },
  { id: 'can_bcm', kind: 'pair', layer: 'can', r: 0.03, from: 'CAN bus', to: 'BCM',
    pts: [v(CAN_TAPS.bcm, BUS_Y, 0), v(CAN_TAPS.bcm, 0.08, -0.6), v(BCM_CAN.x, 0.08, BCM_CAN.z + 0.3), BCM_CAN] },
  { id: 'can_vci', kind: 'pair', layer: 'can', r: 0.03, from: 'CAN bus', to: 'VCI terminal block', cable: ['#f97316', '#7c3f1d'],
    pts: [v(CAN_TAPS.vci, BUS_Y, 0), v(1.6, 0.1, 0.45), v(2.1, 0.3, 0.68), v(2.4, 0.35, 0.68), v(GTB_X - 0.15, 0.5, 0.68)] },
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

  // USB — CP2102 → OTG → Android tablet
  { id: 'usb', layer: 'usb', color: COLORS.usb, r: 0.06, from: 'USB hub', to: 'Tablet USB-C (OTG)',
    pts: [v(8.8, 0.3, 0.8), v(9.35, 0.2, 1.1), v(10.0, 0.08, 1.5), v(10.6, 0.25, 1.1), v(TABLET_PORT.x - 0.45, TABLET_PORT.y - 0.05, TABLET_PORT.z + 0.1), v(TABLET_PORT.x - 0.12, TABLET_PORT.y, TABLET_PORT.z)] },
]

export const WIRE_BY_ID = Object.fromEntries(WIRES.map((w) => [w.id, w]))

// Cloud link (dashed line, always visible)
export const CLOUD_LINK = [TABLET_TOP, v(12.6, 3.9, -0.4), v(POS.cloud[0], POS.cloud[1] - 0.85, POS.cloud[2] + 0.2)]

// ── Technical rows for the info panel (language-neutral strings) ───────────
//  [rowLabelKey, value]  — row labels are i18n keys under wiring3d.rows.*
export const PART_ROWS = {
  psu: [['output', '12 V DC'], ['feeds', 'IPC · BCM · ignition switch (B+)'], ['note', 'BCM < 11 V → UDS NRC 0x22']],
  ignition: [['positions', 'LOCK · ACC · RUN · START'], ['feeds', 'Switched ignition → BCM, IPC'], ['pins', 'Pinout not documented in repo']],
  ipc: [['bus', 'CAN · 500 kbps'], ['ids', 'UDS 0x720 · gauges: 0x204 RPM · 0x202 speed · 0x156 coolant'], ['formula', 'RPM raw = RPM × 0.5 (bytes 3–4) · speed raw = km/h × 100 (bytes 6–7)'], ['timing', 'resend 50–100 ms (watchdog 0.5–2 s)'], ['power', '12 V bench'], ['pins', 'CAN pinout not documented in repo']],
  bcm: [['bus', 'CAN · 500 kbps'], ['ids', 'UDS req 0x7A0 / resp 0x7A8'], ['dids', '0xD000 – 0xDFFF'], ['power', '12 V bench (≥ 11 V)'], ['pins', 'CAN pinout not documented in repo']],
  term1: [['value', '120 Ω'], ['placement', 'Inside the model box (IPC/BCM end of the bus)'], ['termination', 'R1 ∥ R2 = 60 Ω across CAN_H–CAN_L'], ['note', 'Built in — no extra resistor needs to be added']],
  term2: [['value', '120 Ω'], ['placement', 'On the MCP2515 module, inside the VCI (VCI end of the bus)'], ['termination', 'R1 ∥ R2 = 60 Ω across CAN_H–CAN_L'], ['note', 'Built in — no extra resistor needs to be added']],
  vci: [['contents', 'Black enclosure · perfboard: MCP2515 + TJA1050 · STM32F103C8T6 · CP2102 · USB hub'], ['can', 'Green screw terminal: CAN_H / CAN_L / GND'], ['frame', 'AA | TYPE | LEN | PAYLOAD | XOR | 55'], ['types', '0x10 SEND_CAN · 0x20 SET_BAUD · 0x30 PING · 0x01 CAN_RX']],
  mcp2515: [['chip', 'MCP2515 CAN controller + TJA1050 transceiver'], ['clock', '8 MHz crystal'], ['spi', 'Mode 0 · ≤ 10 MHz (runs 4.5 MHz)'], ['power', 'VCC ← Blue Pill 3V3'], ['pins', 'CS · SO · SI · SCK → PB0 · PA6 · PA7 · PA5 (INT not wired — polling)'], ['can', 'Terminal CAN_H / CAN_L / GND'], ['termination', 'On-board 120 Ω = R2 (VCI end of the bus)']],
  stm32: [['chip', 'STM32F103C8T6 · Cortex-M3 · 72 MHz'], ['memory', '64 KB Flash / 20 KB RAM'], ['spi', 'SPI1: PA5 SCK · PA6 MISO · PA7 MOSI · PB0 CS'], ['irq', 'MCP2515 INT not wired — polled in main loop'], ['uart', 'USART1: PA9 TX · PA10 RX · 460800 8N1'], ['led', 'PC13 (active-low)'], ['debug', 'SWD PA13 / PA14']],
  cp2102: [['chip', 'Silicon Labs CP2102'], ['usb', 'VID 0x10C4 / PID 0xEA60 · Full Speed 12 Mbps'], ['uart', 'RXD ← PA9 · TXD → PA10 · 3.3 V TTL'], ['speed', '460800 8N1']],
  tablet: [['app', 'BKDiagnostic · Jetpack Compose'], ['usb', 'OTG host · usb-serial-for-android'], ['speed', 'USB CDC/VCP · 460800 8N1'], ['cloud', 'Supabase']],
  cloud: [['service', 'Supabase'], ['data', 'Auth · lab data · activity logs'], ['transport', 'HTTPS']],
}

export const LAYER_ROWS = {
  power: [['voltage', '12 V bench · 3.3 V logic'], ['note', 'Common GND for all nodes']],
  can: [['standard', 'ISO 11898-2 · CAN 2.0A (11-bit)'], ['speed', '500 kbps (app/firmware default) · fw: 125/250/500/1000'], ['levels', 'Dominant H 3.5 V / L 1.5 V · recessive 2.5 V'], ['termination', 'R1 120 Ω (model box) + R2 120 Ω (MCP2515) → 60 Ω']],
  spi: [['mode', 'SPI Mode 0 (CPOL 0, CPHA 0) · MSB first'], ['speed', '4.5 MHz (72 MHz / 16)'], ['cs', 'PB0 software CS, active LOW']],
  uart: [['port', 'USART1 PA9 / PA10'], ['speed', '460800 bps · 8N1 · 3.3 V TTL'], ['note', 'TX ↔ RX crossed']],
  usb: [['class', 'USB CDC virtual COM'], ['speed', 'Full Speed 12 Mbps'], ['ids', 'VID 0x10C4 / PID 0xEA60']],
}

// ── Signal-flow path (packets travel along these, in order) ────────────────
const mcpChip = v(POS.mcp2515[0] + 0.15, 0.45, POS.mcp2515[2] - 0.25)
const stmChip = v(POS.stm32[0], 0.45, POS.stm32[2])
const cpChip = v(POS.cp2102[0], 0.45, POS.cp2102[2])
export const FLOW_SEGMENTS = [
  { layer: 'can', color: COLORS.canh, pts: [v(-5.6, 0.18, 0), v(-3.0, 0.18, 0), v(CAN_TAPS.vci, 0.18, 0), v(1.6, 0.18, 0.45), v(2.1, 0.38, 0.68), v(2.5, 0.45, 0.68), ...jumper(gtb('CAN_H'), mcpTerm('CAN_H'), 0.7)] },
  { layer: 'can', color: COLORS.canl, pts: [mcpTerm('CAN_H'), v(POS.mcp2515[0] - 0.35, 0.45, 0.9), mcpChip, v(mcpPin('SO').x - 0.1, 0.5, mcpPin('SO').z)] },
  { layer: 'spi', color: COLORS.miso, pts: jumper(mcpPin('SO'), bpPin('L', 'PA6'), 0.92) },
  { layer: 'spi', color: '#38bdf8', pts: [bpPin('L', 'PA6'), stmChip, bpPin('R', 'PA9')] },
  { layer: 'uart', color: COLORS.tx, pts: jumper(bpPin('R', 'PA9'), cpPin('RXD'), 0.85) },
  { layer: 'uart', color: COLORS.rx, pts: [cpPin('RXD'), cpChip, v(7.97, 0.4, 0.8)] },
  { layer: 'usb', color: COLORS.usb, pts: [v(7.97, 0.4, 0.8), v(8.5, 0.42, 0.8), v(8.8, 0.3, 0.8), v(9.35, 0.2, 1.1), v(10.0, 0.08, 1.5), v(10.6, 0.25, 1.1), v(TABLET_PORT.x - 0.45, TABLET_PORT.y - 0.05, TABLET_PORT.z + 0.1), TABLET_PORT] },
  { layer: 'cloud', color: COLORS.cloud, pts: [TABLET_PORT, tabletLocalToWorld(0, 0, 0.1), ...CLOUD_LINK] },
]

// Protocol labels (shown in the scene)
export const PROTOCOL_LABELS = [
  { layer: 'can', color: COLORS.canh, text: 'CAN · 500 kbps', pos: [-2.2, 0.55, 0.45] },
  { layer: 'spi', color: COLORS.cs, text: 'SPI · 4.5 MHz', pos: [4.2, 0.25, 2.7] },
  { layer: 'uart', color: COLORS.tx, text: 'UART · 460800', pos: [7.0, 0.25, 2.7] },
  { layer: 'usb', color: COLORS.usb, text: 'USB CDC · 12 Mbps', pos: [9.9, 0.7, 1.8] },
  { layer: 'cloud', color: COLORS.cloud, text: 'HTTPS · Supabase', pos: [13.4, 3.8, -0.3] },
]

// ── Camera presets ─────────────────────────────────────────────────────────
export const CAMERA_PRESETS = {
  overview: { pos: [1.9, 11.2, 20.6], target: [1.9, 1.3, 0.4] },
  ipc: { pos: [-4.6, 5.0, 7.4], target: [-6.0, 1.0, -0.6] },
  can: { pos: [-2.4, 5.6, 7.6], target: [-2.4, 0.4, -0.9] },
  vci: { pos: [5.8, 4.8, 6.0], target: [5.8, 0.4, 0.8] },
  tablet: { pos: [11.1, 4.4, 7.4], target: [12.2, 2.4, 0] },
}

// Ignition key positions (angle of the key about the lock axis, radians)
export const KEY_POSITIONS = ['LOCK', 'ACC', 'RUN', 'START']
export const KEY_ANGLES = { LOCK: 0, ACC: -0.6, RUN: -1.2, START: -1.75 }

// Part → which halo radius / centre (for selection ring)
export const HALOS = {
  psu: { c: [POS.psu[0], POS.psu[2]], r: 1.6 },
  ignition: { c: [POS.ignition[0], POS.ignition[2] - 0.2], r: 1.2 },
  ipc: { c: [POS.ipc[0], POS.ipc[2]], r: 2.5 },
  bcm: { c: [POS.bcm[0], POS.bcm[2]], r: 1.9 },
  term1: { c: [POS.term1[0] - 0.25, 0], r: 0.6 },
  term2: { c: [POS.term2[0], POS.term2[2]], r: 0.32, y: 0.5 },
  vci: { c: [POS.vci[0], POS.vci[2]], r: 3.6 },
  mcp2515: { c: [POS.mcp2515[0], POS.mcp2515[2]], r: 1.1 },
  stm32: { c: [POS.stm32[0], POS.stm32[2]], r: 1.25 },
  cp2102: { c: [POS.cp2102[0], POS.cp2102[2]], r: 0.85 },
  tablet: { c: [POS.tablet[0], POS.tablet[2]], r: 2.2 },
  cloud: { c: [POS.cloud[0], POS.cloud[2]], r: 1.8, y: POS.cloud[1] - 1.2 },
}
