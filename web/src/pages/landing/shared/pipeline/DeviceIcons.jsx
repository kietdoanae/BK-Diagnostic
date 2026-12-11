/**
 * Inline SVG device illustrations for the landing-page pipeline diagram.
 * Line-art "blueprint" style on a dark plate: cyan strokes, navy fills.
 * All share viewBox 0 0 120 80 and are decorative (aria-hidden).
 */

const C = {
  line: '#67E8F9',      // cyan-300 — main stroke
  line2: '#38BDF8',     // sky-400 — secondary stroke
  body: '#0B1B4D',      // chip / device body
  body2: '#123275',     // lighter body
  pin: '#A5B4FC',       // metallic pins
  text: '#E0F2FE',
  accent: '#FBBF24',    // amber — small highlights (crystal, LEDs)
}

const svgProps = {
  viewBox: '0 0 120 80',
  width: '100%',
  height: '100%',
  'aria-hidden': true,
  focusable: 'false',
}

const mono = { fontFamily: "'JetBrains Mono', monospace" }

/* ── Vehicle: pickup (Ford Ranger) with IPC + BCM on the CAN bus ───────── */
export function VehicleIcon() {
  return (
    <svg {...svgProps}>
      {/* ground shadow */}
      <ellipse cx="60" cy="66" rx="52" ry="4" fill="#000" opacity="0.25" />
      {/* body */}
      <path
        d="M8 54 V42 Q8 37 13 37 H32 L43 22 Q45 19 49 19 H72 Q75 19 76 22 L80 37 H110 Q113 37 113 40 V54 Q113 57 110 57 H11 Q8 57 8 54 Z"
        fill={C.body2} stroke={C.line} strokeWidth="1.6" strokeLinejoin="round"
      />
      {/* windows */}
      <path d="M45 23 H57 V35 H36 Z" fill={C.body} stroke={C.line2} strokeWidth="1" />
      <path d="M60 23 H72 L76 35 H60 Z" fill={C.body} stroke={C.line2} strokeWidth="1" />
      {/* bed rail */}
      <path d="M80 37 V30 H112" fill="none" stroke={C.line2} strokeWidth="1" opacity="0.6" />
      {/* headlight / taillight */}
      <rect x="8.5" y="40" width="5" height="4" rx="1" fill={C.accent} />
      <rect x="109" y="40" width="3.5" height="5" rx="1" fill="#F87171" />
      {/* CAN bus inside the body */}
      <path d="M26 46.5 H92" stroke={C.line} strokeWidth="1" strokeDasharray="2 2" />
      <path d="M26 49 H92" stroke={C.line2} strokeWidth="1" strokeDasharray="2 2" />
      {/* ECU tags */}
      <rect x="17" y="43" width="20" height="9" rx="2" fill={C.body} stroke={C.line} strokeWidth="1" />
      <text x="27" y="49.6" textAnchor="middle" fontSize="5.6" fontWeight="700" fill={C.text} style={mono}>IPC</text>
      <rect x="83" y="43" width="20" height="9" rx="2" fill={C.body} stroke={C.line} strokeWidth="1" />
      <text x="93" y="49.6" textAnchor="middle" fontSize="5.6" fontWeight="700" fill={C.text} style={mono}>BCM</text>
      {/* wheels */}
      {[30, 92].map((cx) => (
        <g key={cx}>
          <circle cx={cx} cy="57" r="9" fill="#050E2E" stroke={C.line} strokeWidth="1.6" />
          <circle cx={cx} cy="57" r="3.4" fill="none" stroke={C.line2} strokeWidth="1.2" />
        </g>
      ))}
    </svg>
  )
}

/* ── MCP2515 (SOIC-18) + TJA1050 transceiver + 8 MHz crystal ────────────── */
export function CanControllerIcon() {
  const pins = Array.from({ length: 9 }, (_, i) => 19 + i * 5)
  return (
    <svg {...svgProps}>
      <rect x="34" y="17" width="44" height="50" rx="3" fill="#000" opacity="0.3" transform="translate(3 3)" />
      {pins.map((y) => (
        <g key={y}>
          <rect x="27" y={y} width="7" height="2.4" rx="0.6" fill={C.pin} />
          <rect x="78" y={y} width="7" height="2.4" rx="0.6" fill={C.pin} />
        </g>
      ))}
      <rect x="34" y="15" width="44" height="50" rx="3" fill={C.body} stroke={C.line} strokeWidth="1.4" />
      <path d="M51 15 A5 5 0 0 0 61 15" fill="none" stroke={C.line2} strokeWidth="1.2" />
      <text x="56" y="38" textAnchor="middle" fontSize="7" fontWeight="700" fill={C.text} style={mono}>MCP</text>
      <text x="56" y="47" textAnchor="middle" fontSize="7" fontWeight="700" fill={C.text} style={mono}>2515</text>
      <circle cx="40" cy="59" r="1.6" fill={C.line2} />
      {/* TJA1050 transceiver (SOIC-8) */}
      {[30, 36, 42, 48].map((y) => (
        <g key={y}>
          <rect x="3" y={y} width="4" height="2" fill={C.pin} />
          <rect x="19" y={y} width="4" height="2" fill={C.pin} />
        </g>
      ))}
      <rect x="7" y="27" width="12" height="26" rx="2" fill={C.body2} stroke={C.line2} strokeWidth="1" />
      <text x="13" y="42" textAnchor="middle" fontSize="4" fill={C.text} style={mono} transform="rotate(-90 13 40)">TJA</text>
      {/* crystal */}
      <rect x="90" y="56" width="24" height="11" rx="5.5" fill="#3B2F0B" stroke={C.accent} strokeWidth="1.2" />
      <text x="102" y="63.6" textAnchor="middle" fontSize="5" fontWeight="700" fill={C.accent} style={mono}>8MHz</text>
    </svg>
  )
}

/* ── STM32F103 (LQFP-48, Cortex-M3) ─────────────────────────────────────── */
export function McuIcon() {
  const pos = Array.from({ length: 8 }, (_, i) => 20 + i * 5.6)
  return (
    <svg {...svgProps}>
      <rect x="34" y="14" width="52" height="52" rx="3" fill="#000" opacity="0.3" transform="translate(3 3)" />
      {pos.map((p) => (
        <g key={p} fill={C.pin}>
          <rect x={p - 1} y="8" width="2.2" height="6" />
          <rect x={p - 1} y="66" width="2.2" height="6" />
          <rect x="28" y={p - 1} width="6" height="2.2" />
          <rect x="86" y={p - 1} width="6" height="2.2" />
        </g>
      ))}
      <rect x="34" y="14" width="52" height="52" rx="3" fill={C.body} stroke={C.line} strokeWidth="1.4" />
      <rect x="42" y="22" width="36" height="36" rx="2" fill="none" stroke={C.line2} strokeWidth="0.8" strokeDasharray="2 2" opacity="0.6" />
      <circle cx="40" cy="20" r="1.8" fill={C.line2} />
      <text x="60" y="40" textAnchor="middle" fontSize="8.5" fontWeight="800" fill={C.text} style={mono}>STM32</text>
      <text x="60" y="49" textAnchor="middle" fontSize="6" fill={C.line} style={mono}>F103C8</text>
    </svg>
  )
}

/* ── CP2102 USB-UART bridge (QFN-28) + USB connector ───────────────────── */
export function BridgeIcon() {
  return (
    <svg {...svgProps}>
      {/* UART traces in */}
      <path d="M6 33 H40" stroke={C.line} strokeWidth="1.4" />
      <path d="M6 47 H40" stroke={C.line2} strokeWidth="1.4" />
      <text x="8" y="30" fontSize="5" fill={C.text} style={mono}>TX</text>
      <text x="8" y="44" fontSize="5" fill={C.text} style={mono}>RX</text>
      {/* QFN body */}
      <rect x="40" y="24" width="32" height="32" rx="3" fill="#000" opacity="0.3" transform="translate(2.5 2.5)" />
      <rect x="40" y="24" width="32" height="32" rx="3" fill={C.body} stroke={C.line} strokeWidth="1.4" />
      {[30, 36, 42, 48].map((p) => (
        <g key={p} fill={C.pin}>
          <rect x={p + 13} y="21.5" width="2" height="2.5" />
          <rect x={p + 13} y="56" width="2" height="2.5" />
        </g>
      ))}
      <text x="56" y="38.5" textAnchor="middle" fontSize="6.4" fontWeight="700" fill={C.text} style={mono}>CP</text>
      <text x="56" y="46" textAnchor="middle" fontSize="6.4" fontWeight="700" fill={C.text} style={mono}>2102</text>
      {/* USB D+/D- traces out */}
      <path d="M72 36 H86" stroke={C.line} strokeWidth="1.4" />
      <path d="M72 44 H86" stroke={C.line2} strokeWidth="1.4" />
      {/* USB connector */}
      <rect x="86" y="27" width="28" height="26" rx="3" fill="#C7D2FE" opacity="0.18" stroke={C.pin} strokeWidth="1.4" />
      <rect x="92" y="33" width="16" height="14" rx="1.5" fill={C.body} stroke={C.line} strokeWidth="1" />
      <rect x="95" y="36" width="10" height="3" fill={C.pin} />
      <text x="100" y="64" textAnchor="middle" fontSize="5" fill={C.text} style={mono}>USB</text>
    </svg>
  )
}

/* ── Android tablet with a live gauge ──────────────────────────────────── */
export function TabletIcon() {
  return (
    <svg {...svgProps}>
      <rect x="15" y="12" width="92" height="60" rx="7" fill="#000" opacity="0.3" transform="translate(3 3)" />
      <rect x="14" y="10" width="92" height="60" rx="7" fill={C.body} stroke={C.line} strokeWidth="1.6" />
      <rect x="21" y="16" width="78" height="48" rx="3" fill="#0E2A6B" />
      <circle cx="17.5" cy="40" r="1.2" fill={C.line2} />
      {/* status bar */}
      <rect x="25" y="20" width="26" height="3" rx="1.5" fill={C.line2} opacity="0.7" />
      <circle cx="93" cy="21.5" r="1.8" fill="#34D399" />
      {/* gauge */}
      <path d="M32 54 A14 14 0 1 1 60 54" fill="none" stroke="#1E3A8A" strokeWidth="4" strokeLinecap="round" />
      <path d="M32 54 A14 14 0 0 1 52 41.5" fill="none" stroke={C.line} strokeWidth="4" strokeLinecap="round" />
      <path d="M46 52 L53 42" stroke={C.accent} strokeWidth="1.6" strokeLinecap="round" />
      <circle cx="46" cy="52" r="2" fill={C.accent} />
      {/* bars */}
      {[[68, 14], [75, 22], [82, 10], [89, 18]].map(([x, h]) => (
        <rect key={x} x={x} y={58 - h} width="4.5" height={h} rx="1" fill={C.line2} opacity="0.85" />
      ))}
      <path d="M66 58 H96" stroke={C.pin} strokeWidth="0.6" opacity="0.6" />
    </svg>
  )
}

/* ── Cloud (Supabase: Auth + Postgres) + web dashboard ─────────────────── */
export function CloudIcon() {
  return (
    <svg {...svgProps}>
      {/* cloud */}
      <g fill={C.body2} stroke="none">
        <circle cx="40" cy="28" r="11" />
        <circle cx="56" cy="21" r="14" />
        <circle cx="72" cy="29" r="10" />
        <rect x="29" y="27" width="53" height="13" rx="6.5" />
      </g>
      <path
        d="M35 40 A11 11 0 0 1 32 20.5 A14 14 0 0 1 68 17 A10 10 0 0 1 76 39.5"
        fill="none" stroke={C.line} strokeWidth="1.5" strokeLinecap="round"
      />
      <path d="M35 40 H76" stroke={C.line} strokeWidth="1.5" strokeLinecap="round" />
      {/* lock (HTTPS / auth) */}
      <rect x="51" y="27" width="10" height="8" rx="1.5" fill={C.body} stroke={C.accent} strokeWidth="1" />
      <path d="M53 27 V24.5 A3 3 0 0 1 59 24.5 V27" fill="none" stroke={C.accent} strokeWidth="1" />
      {/* database */}
      <path d="M26 50 V66 A14 4 0 0 0 54 66 V50" fill={C.body} stroke={C.line2} strokeWidth="1.3" />
      <path d="M26 58 A14 4 0 0 0 54 58" fill="none" stroke={C.line2} strokeWidth="1" opacity="0.8" />
      <ellipse cx="40" cy="50" rx="14" ry="4" fill={C.body2} stroke={C.line} strokeWidth="1.3" />
      <path d="M40 40 V46" stroke={C.line2} strokeWidth="1" strokeDasharray="2 1.5" />
      {/* web dashboard window */}
      <rect x="64" y="47" width="48" height="27" rx="3" fill={C.body} stroke={C.line} strokeWidth="1.3" />
      <path d="M64 53 H112" stroke={C.line2} strokeWidth="0.8" />
      {[68, 72, 76].map((x) => <circle key={x} cx={x} cy="50" r="1" fill={C.pin} />)}
      <path d="M68 69 L76 63 L83 66 L92 58 L100 61 L108 56" fill="none" stroke={C.line} strokeWidth="1.3" strokeLinejoin="round" />
      <path d="M72 40 L80 46" stroke={C.line2} strokeWidth="1" strokeDasharray="2 1.5" />
    </svg>
  )
}
