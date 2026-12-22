import { motion } from 'framer-motion'

/**
 * Divider trang trí giữa hai section có màu nền khác nhau.
 * `from` = nền section phía trên, `to` = nền section phía dưới.
 * Nếu hai màu giống nhau thì không vẽ gì (tránh dải màu thừa).
 */
export default function SectionDivider({ variant = 'wave', flip = false, from = 'var(--paper)', to = 'var(--paper-soft)' }) {
  if (from === to) return null

  // flip: hình lượn treo từ trên xuống, nên phần hình mang màu section trên
  const fill = flip ? from : to
  const bg = flip ? to : from
  const tf = flip ? 'scaleY(-1)' : 'none'

  const dividers = {
    wave: (
      <svg viewBox="0 0 1440 80" fill="none" preserveAspectRatio="none" aria-hidden="true" style={{ width: '100%', height: 80, display: 'block', transform: tf }}>
        <path d="M0,40 C360,80 720,0 1080,40 C1260,60 1380,50 1440,40 L1440,80 L0,80 Z" fill={fill} opacity="0.5" />
        <path d="M0,50 C360,80 720,10 1080,50 C1260,70 1380,60 1440,50 L1440,80 L0,80 Z" fill={fill} />
      </svg>
    ),
    tilt: (
      <svg viewBox="0 0 1440 60" fill="none" preserveAspectRatio="none" aria-hidden="true" style={{ width: '100%', height: 60, display: 'block', transform: tf }}>
        <path d="M0,0 L1440,60 L1440,60 L0,60 Z" fill={fill} />
      </svg>
    ),
    curve: (
      <svg viewBox="0 0 1440 80" fill="none" preserveAspectRatio="none" aria-hidden="true" style={{ width: '100%', height: 80, display: 'block', transform: tf }}>
        <path d="M0,80 Q720,0 1440,80 L1440,80 L0,80 Z" fill={fill} />
      </svg>
    ),
  }

  return (
    <motion.div
      initial={{ opacity: 0 }}
      whileInView={{ opacity: 1 }}
      viewport={{ once: true }}
      transition={{ duration: 0.6 }}
      style={{ lineHeight: 0, marginTop: -1, marginBottom: -1, background: bg }}
    >
      {dividers[variant] || dividers.wave}
    </motion.div>
  )
}
