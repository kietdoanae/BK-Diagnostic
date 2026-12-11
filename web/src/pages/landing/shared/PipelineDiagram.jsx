import { useState } from 'react'
import { motion, useReducedMotion } from 'framer-motion'
import { useTranslation } from 'react-i18next'
import {
  VehicleIcon, CanControllerIcon, McuIcon, BridgeIcon, TabletIcon, CloudIcon,
} from './pipeline/DeviceIcons'
import './pipeline/PipelineDiagram.css'

/*
 * Data path: vehicle CAN bus → MCP2515 → STM32F103 → CP2102 → Android app → Supabase/Web.
 * Spec numbers are taken from the repo (do not edit without checking the source):
 *   - CAN 500 kbps, 11-bit IDs, MCP2515 8 MHz crystal ......... stm32/Core/Inc/mcp2515.h, mcp2515.c
 *   - SPI1 = APB2 72 MHz / prescaler 16 = 4.5 MHz ............. stm32/Core/Src/main.c
 *   - USART1 460800 8N1 ...................................... main.c, app UsbSerialManager.kt
 *   - UART frame 0xAA TYPE LEN PAYLOAD CHK 0x55 .............. app communication/FrameProtocol.kt
 *   - IPC 0x720 / BCM 0x7A0 (Ford Ranger) .................... app protocol/ford/FordProtocol.kt
 */
const NODES = [
  { key: 'vehicle', Icon: VehicleIcon, spec: 'IPC · BCM · 11-bit' },
  { key: 'can', Icon: CanControllerIcon, spec: 'MCP2515 + TJA1050' },
  { key: 'mcu', Icon: McuIcon, spec: 'Cortex-M3 · 72 MHz' },
  { key: 'bridge', Icon: BridgeIcon, spec: 'USB ↔ UART' },
  { key: 'app', Icon: TabletIcon, spec: 'Android · Kotlin' },
  { key: 'cloud', Icon: CloudIcon, spec: 'Supabase · React' },
]

// LINKS[i] joins NODES[i] → NODES[i + 1]
const LINKS = [
  { proto: 'CAN', rate: '500 kbps' },
  { proto: 'SPI', rate: '4.5 MHz' },
  { proto: 'UART', rate: '460800' },
  { proto: 'USB', rate: 'OTG' },
  { proto: 'HTTPS', rate: 'REST' },
]

const FRAME = [
  { label: 'AA', mark: true },
  { label: 'TYPE' },
  { label: 'LEN' },
  { label: 'PAYLOAD', wide: true },
  { label: 'CHK' },
  { label: '55', mark: true },
]

export default function PipelineDiagram() {
  const { t } = useTranslation()
  const reduce = useReducedMotion()
  const [active, setActive] = useState(null)

  const item = {
    hidden: reduce ? { opacity: 0 } : { opacity: 0, y: 18 },
    visible: (i) => ({
      opacity: 1,
      y: 0,
      transition: { delay: reduce ? 0 : i * 0.12, duration: reduce ? 0.2 : 0.5, ease: [0.22, 1, 0.36, 1] },
    }),
  }

  const renderNode = (i) => {
    const { key, Icon, spec } = NODES[i]
    const tipId = `pd-tip-${key}`
    const tipPos = i === 0 ? ' pd-tip--start' : i === NODES.length - 1 ? ' pd-tip--end' : ''
    return (
      <motion.div
        key={key}
        role="listitem"
        tabIndex={0}
        aria-describedby={tipId}
        className={`pd-node${active === i ? ' is-active' : ''}`}
        variants={item}
        custom={i}
        onMouseEnter={() => setActive(i)}
        onMouseLeave={() => setActive(null)}
        onFocus={() => setActive(i)}
        onBlur={() => setActive(null)}
      >
        <div className="pd-plate">
          <span className="pd-step" aria-hidden="true">{i + 1}</span>
          <Icon />
        </div>
        <div className="pd-text">
          <div className="pd-name">{t(`landing.pipeline.nodes.${key}.name`)}</div>
          <div className="pd-role">{t(`landing.pipeline.nodes.${key}.role`)}</div>
          <div className="pd-spec">{spec}</div>
        </div>
        <div id={tipId} role="tooltip" className={`pd-tip${tipPos}`}>
          {t(`landing.pipeline.nodes.${key}.desc`)}
        </div>
      </motion.div>
    )
  }

  const renderLink = (i) => {
    const { proto, rate } = LINKS[i]
    const hot = active === i || active === i + 1
    return (
      <motion.div
        key={`link-${i}`}
        className={`pd-link${hot ? ' is-hot' : ''}`}
        aria-hidden="true"
        variants={item}
        custom={i + 0.5}
      >
        <span className="pd-wire" />
        <span className="pd-pkt" style={{ animationDelay: `${i * 0.35}s` }} />
        <span className="pd-pkt" style={{ animationDelay: `${i * 0.35 + 1.1}s` }} />
        <span className="pd-pkt pd-pkt--tx" style={{ animationDelay: `${i * 0.5 + 0.6}s` }} />
        <span className="pd-pill">{proto}</span>
        <span className="pd-rate">{rate}</span>
      </motion.div>
    )
  }

  const caption = t('landing.pipeline.caption')

  return (
    <motion.figure
      className="pd"
      aria-label={t('landing.pipeline.ariaLabel')}
      initial="hidden"
      whileInView="visible"
      viewport={{ once: true, amount: 0.25 }}
    >
      <div className="pd-head">
        <div className="pd-eyebrow">{t('landing.pipeline.eyebrow')}</div>
        <div className="pd-legend" aria-hidden="true">
          <span><i className="rx" />{t('landing.pipeline.legendRx')}</span>
          <span><i className="tx" />{t('landing.pipeline.legendTx')}</span>
        </div>
      </div>

      <div role="list" className={`pd-flow${active !== null ? ' has-active' : ''}`}>
        {renderNode(0)}
        {renderLink(0)}
        <div className="pd-group" role="presentation">
          <span className="pd-group-label" aria-hidden="true">{t('landing.pipeline.board')}</span>
          {renderNode(1)}
          {renderLink(1)}
          {renderNode(2)}
          {renderLink(2)}
          {renderNode(3)}
        </div>
        {renderLink(3)}
        {renderNode(4)}
        {renderLink(4)}
        {renderNode(5)}
      </div>

      <div className="pd-foot">
        <span>{t('landing.pipeline.frameLabel')}</span>
        <span className="pd-frame" aria-label="0xAA TYPE LEN PAYLOAD CHECKSUM 0x55">
          {FRAME.map((f) => (
            <b key={f.label} className={[f.mark && 'mark', f.wide && 'wide'].filter(Boolean).join(' ')}>
              {f.label}
            </b>
          ))}
        </span>
      </div>

      {caption && <figcaption className="pd-caption">{caption}</figcaption>}
    </motion.figure>
  )
}
