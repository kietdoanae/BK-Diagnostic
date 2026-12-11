/**
 * Shared helpers for the post-login app shell (sidebar, top bar, dashboard).
 * Pure JS (no JSX): icons are exported as component types, render with createElement / <Icon />.
 */
import {
  StarFilled,
  SafetyCertificateOutlined,
  ReadOutlined,
  ExperimentOutlined,
  UserOutlined,
} from '@ant-design/icons'

export const TEACH_PLUS = ['instructor', 'teacher', 'moderator', 'admin']
export const ADMIN_PLUS = ['moderator', 'admin']

const AVATAR_COLORS = ['#1565C0', '#0097A7', '#2E7D32', '#6A1B9A', '#AD1457', '#E65100', '#4527A0', '#00695C']

export function avatarColor(seed = '') {
  let h = 0
  for (const c of seed) h = (h * 31 + c.charCodeAt(0)) & 0xffffffff
  return AVATAR_COLORS[Math.abs(h) % AVATAR_COLORS.length]
}

/** Role badge meta. `color` = solid accent, `soft` = tinted background on light surfaces. */
export function roleMeta(role) {
  switch (role) {
    case 'admin':
      return { labelKey: 'role.admin', color: '#F5B700', text: '#9A6B00', soft: 'rgba(245,183,0,0.14)', Icon: StarFilled }
    case 'moderator':
      return { labelKey: 'role.moderator', color: '#42A5F5', text: '#1565C0', soft: 'rgba(66,165,245,0.14)', Icon: SafetyCertificateOutlined }
    case 'instructor':
    case 'teacher':
      return { labelKey: 'role.instructor', color: '#26A69A', text: '#00796B', soft: 'rgba(38,166,154,0.14)', Icon: ReadOutlined }
    case 'student':
      return { labelKey: 'role.student', color: '#00B0FF', text: '#0277BD', soft: 'rgba(0,176,255,0.12)', Icon: ExperimentOutlined }
    default:
      return { labelKey: 'role.user', color: '#90A4AE', text: '#546E7A', soft: 'rgba(120,144,156,0.14)', Icon: UserOutlined }
  }
}

/** Parse a Supabase timestamp that may come without a timezone suffix (treat as UTC). */
export function parseTs(v) {
  if (!v) return null
  const s = String(v)
  return new Date(/Z$|[+-]\d\d:?\d\d$/.test(s) ? s : `${s}Z`)
}

/** "5 minutes ago" in the active UI language. */
export function timeAgo(v, lang = 'vi') {
  const d = v instanceof Date ? v : parseTs(v)
  if (!d || Number.isNaN(d.getTime())) return '—'
  const diff = (d.getTime() - Date.now()) / 1000
  const rtf = new Intl.RelativeTimeFormat(lang, { numeric: 'auto' })
  const abs = Math.abs(diff)
  if (abs < 60) return rtf.format(Math.round(diff), 'second')
  if (abs < 3600) return rtf.format(Math.round(diff / 60), 'minute')
  if (abs < 86400) return rtf.format(Math.round(diff / 3600), 'hour')
  if (abs < 86400 * 30) return rtf.format(Math.round(diff / 86400), 'day')
  return d.toLocaleDateString(lang === 'en' ? 'en-GB' : 'vi-VN', { timeZone: 'Asia/Ho_Chi_Minh' })
}

export function formatBytes(bytes) {
  if (!bytes) return '0 B'
  if (bytes < 1024) return `${bytes} B`
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`
  return `${(bytes / 1024 / 1024).toFixed(2)} MB`
}

export function formatNumber(n, lang = 'vi') {
  if (n === null || n === undefined) return '…'
  return Number(n).toLocaleString(lang === 'en' ? 'en-US' : 'vi-VN')
}
