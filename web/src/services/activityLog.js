// ════════════════════════════════════════════════════════════════════════════
//  Activity log (web) — ghi vào public.activity_logs, cùng định dạng với app
//
//  Dùng:
//    import { logEvent, logError } from '../services/activityLog'
//    logEvent('lab', 'LAB_REPORT_EXPORT', { session_id, format: 'pdf' })
//    logError('lab', 'LAB_GRADE_FAILED', err, { submission_id })
//
//  - Hàng đợi theo tab (sessionStorage) — sống qua reload, gửi theo lô mỗi ~5 s
//    hoặc khi đủ 50 sự kiện; lỗi mạng → thử lại với backoff.
//  - app_session_id: 1 id / tab trình duyệt (replay phiên trong trang Admin).
//  - Sự kiện trước đăng nhập (vd LOGIN_FAILED) được giữ lại và gửi kèm lần flush
//    đầu tiên sau khi đăng nhập (details.pre_login = true). RLS: user chỉ ghi
//    dòng của chính mình.
//  - KHÔNG ghi mật khẩu / token.
// ════════════════════════════════════════════════════════════════════════════

import { supabase } from './supabase'

const QUEUE_KEY = 'bk_activity_queue_v2'
const SESSION_KEY = 'bk_app_session_id'
const BATCH_SIZE = 50
const INTERVAL_MS = 5000
const MAX_BACKOFF_MS = 5 * 60 * 1000
const MAX_QUEUE = 1000
const MAX_STRING = 2000
const LEVELS = ['DEBUG', 'INFO', 'WARN', 'ERROR']

// ── Session id (1 / tab) ─────────────────────────────────────────────────────
function makeId() {
  try {
    return crypto.randomUUID().replace(/-/g, '').slice(0, 16)
  } catch {
    return (Date.now().toString(36) + Math.random().toString(36).slice(2, 10)).slice(0, 16)
  }
}

function readSessionId() {
  try {
    let id = sessionStorage.getItem(SESSION_KEY)
    if (!id) { id = 'w' + makeId(); sessionStorage.setItem(SESSION_KEY, id) }
    return id
  } catch {
    return 'w' + makeId()
  }
}

export const appSessionId = readSessionId()

// ── Trạng thái ───────────────────────────────────────────────────────────────
let queue = loadQueue()
let counter = 0
let currentRoute = typeof window !== 'undefined' ? normalizeRoute(window.location.pathname) : null
let routeSince = Date.now()
let currentUserId = null
let flushing = null
let failures = 0
let timer = null
let initialized = false

function loadQueue() {
  try {
    const raw = sessionStorage.getItem(QUEUE_KEY)
    const arr = raw ? JSON.parse(raw) : []
    return Array.isArray(arr) ? arr : []
  } catch {
    return []
  }
}

function saveQueue() {
  try { sessionStorage.setItem(QUEUE_KEY, JSON.stringify(queue)) } catch { /* quota / private mode */ }
}

function device() {
  const nav = typeof navigator !== 'undefined' ? navigator : {}
  const scr = typeof screen !== 'undefined' ? screen : {}
  return {
    os: 'web',
    user_agent: (nav.userAgent || '').slice(0, 300),
    language: nav.language,
    screen: scr.width ? `${scr.width}x${scr.height}` : undefined,
    viewport: typeof window !== 'undefined' ? `${window.innerWidth}x${window.innerHeight}` : undefined,
    app_version: import.meta.env.VITE_APP_VERSION || import.meta.env.MODE,
  }
}

/** /labs/3f2a…-…/session/12 → /labs/:id/session/:id (không log id). */
export function normalizeRoute(path) {
  if (!path) return path
  return path
    .split('/')
    .map(seg => (/^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(seg) || /^\d+$/.test(seg) || /^[0-9a-f]{20,}$/i.test(seg)) ? ':id' : seg)
    .join('/')
    .slice(0, 200)
}

function sanitize(v, depth = 0) {
  if (v == null) return v ?? null
  if (depth > 4) return String(v).slice(0, MAX_STRING)
  if (typeof v === 'string') return v.slice(0, MAX_STRING)
  if (typeof v === 'number') return Number.isFinite(v) ? v : String(v)
  if (typeof v === 'boolean') return v
  if (v instanceof Error) return `${v.name}: ${v.message}`.slice(0, MAX_STRING)
  if (v instanceof Date) return v.toISOString()
  if (Array.isArray(v)) return v.slice(0, 100).map(x => sanitize(x, depth + 1))
  if (typeof v === 'object') {
    const out = {}
    Object.keys(v).slice(0, 100).forEach(k => {
      if (/pass(word)?|token|secret/i.test(k)) return   // không bao giờ ghi bí mật
      out[k.slice(0, 64)] = sanitize(v[k], depth + 1)
    })
    return out
  }
  return String(v).slice(0, MAX_STRING)
}

function trimQueue() {
  while (queue.length > MAX_QUEUE) {
    let idx = -1
    for (const lvl of LEVELS) {
      idx = queue.findIndex(e => e.level === lvl)
      if (idx >= 0) break
    }
    queue.splice(idx >= 0 ? idx : 0, 1)
  }
}

// ════════════════════════════════════════════════════════════════════════════
//  API
// ════════════════════════════════════════════════════════════════════════════

/**
 * Ghi 1 sự kiện.
 * @param {string} category  auth | nav | lab | admin | system | …
 * @param {string} action    UPPER_SNAKE, vd 'LAB_REPORT_EXPORT'
 * @param {object} details   dữ liệu đơn giản — không chứa mật khẩu/token
 * @param {'DEBUG'|'INFO'|'WARN'|'ERROR'} level
 * @param {string} [error]   stack trace
 */
export function logEvent(category, action, details = {}, level = 'INFO', error = null) {
  try {
    const lvl = LEVELS.includes(level) ? level : 'INFO'
    queue.push({
      id: `${appSessionId}-${++counter}-${Date.now()}`,
      category: String(category || 'other').toLowerCase().slice(0, 40),
      action: String(action || 'UNKNOWN').slice(0, 120),
      level: lvl,
      details: sanitize(details) || {},
      screen: currentRoute,
      client_ts: new Date().toISOString(),
      uid: currentUserId,
      error: error ? String(error).slice(0, 16000) : null,
    })
    trimQueue()
    saveQueue()
    if (queue.length >= BATCH_SIZE) flushActivityLog()
  } catch (e) {
    console.warn('[activityLog] enqueue failed', e)
  }
}

/** Ghi lỗi (level ERROR) kèm stack. */
export function logError(category, action, err, details = {}) {
  const e = err instanceof Error ? err : null
  logEvent(category, action, {
    ...details,
    exception: e?.name ?? typeof err,
    message: e?.message ?? (err != null ? String(err) : null),
  }, 'ERROR', e?.stack ?? null)
}

/** Đổi route (gọi từ RouteTracker). Ghi nav/SCREEN_VIEW. */
export function setRoute(pathname) {
  const r = normalizeRoute(pathname)
  if (!r || r === currentRoute) return
  const prev = currentRoute
  const now = Date.now()
  currentRoute = r
  logEvent('nav', 'SCREEN_VIEW', { route: r, from: prev, prev_dwell_ms: prev ? now - routeSince : null })
  routeSince = now
}

/** Gửi ngay những gì đang chờ (vd trước khi đăng xuất). */
export function flushActivityLog() {
  if (flushing) return flushing
  flushing = doFlush().finally(() => { flushing = null })
  return flushing
}

async function doFlush() {
  if (queue.length === 0) return true
  let userId = null
  try {
    const { data } = await supabase.auth.getSession()
    userId = data?.session?.user?.id ?? null
  } catch { /* offline */ }
  if (!userId) return true            // chưa đăng nhập → giữ lại
  currentUserId = userId

  while (queue.length > 0) {
    const batch = queue.slice(0, BATCH_SIZE)
    const dev = device()
    const rows = batch.map(e => {
      const details = { ...(e.details || {}) }
      if (!e.uid) details.pre_login = true
      else if (e.uid !== userId) details.orig_user_id = e.uid
      return {
        user_id: userId,
        username: 'unknown',              // trigger DB tự lấy từ profiles
        action: e.action,
        category: e.category,
        level: e.level,
        details,
        platform: 'web',
        app_session_id: appSessionId,
        device: dev,
        screen: e.screen,
        client_ts: e.client_ts,
        error: e.error,
      }
    })
    const { error } = await supabase.from('activity_logs').insert(rows)
    if (error) {
      const status = Number(error.code) || 0
      console.warn('[activityLog] flush failed:', error.message)
      // 4xx dữ liệu sai (không phải quyền) → bỏ lô để không kẹt hàng đợi
      if (/^(22|23)/.test(String(error.code)) || (status >= 400 && status < 500 && ![401, 403, 408, 429].includes(status))) {
        const ids = new Set(batch.map(b => b.id))
        queue = queue.filter(e => !ids.has(e.id))
        saveQueue()
      }
      failures++
      return false
    }
    const ids = new Set(batch.map(b => b.id))
    queue = queue.filter(e => !ids.has(e.id))
    saveQueue()
  }
  failures = 0
  return true
}

function schedule() {
  clearTimeout(timer)
  const wait = failures === 0 ? INTERVAL_MS : Math.min(INTERVAL_MS * 2 ** (failures - 1), MAX_BACKOFF_MS)
  timer = setTimeout(async () => {
    await flushActivityLog()
    schedule()
  }, wait)
}

/** Gọi 1 lần khi khởi động app (main.jsx). */
export function initActivityLog() {
  if (initialized || typeof window === 'undefined') return
  initialized = true

  window.addEventListener('error', (ev) => {
    // Lỗi tải tài nguyên (img/script) không có ev.error — bỏ qua bớt nhiễu
    if (!ev.error && !ev.message) return
    logEvent('system', 'JS_ERROR', {
      message: ev.message,
      source: ev.filename ? normalizeRoute(String(ev.filename).replace(window.location.origin, '')) : null,
      line: ev.lineno, col: ev.colno,
    }, 'ERROR', ev.error?.stack ?? null)
  })
  window.addEventListener('unhandledrejection', (ev) => {
    const r = ev.reason
    logEvent('system', 'UNHANDLED_REJECTION', {
      message: r instanceof Error ? r.message : String(r).slice(0, 500),
      exception: r?.name,
    }, 'ERROR', r?.stack ?? null)
  })
  document.addEventListener('visibilitychange', () => {
    if (document.visibilityState === 'hidden') flushActivityLog()
  })

  supabase.auth.onAuthStateChange((_event, session) => {
    currentUserId = session?.user?.id ?? null
    if (currentUserId) setTimeout(() => flushActivityLog(), 0)
  })

  logEvent('system', 'APP_START', {
    restored_events: queue.length,
    referrer: document.referrer ? new URL(document.referrer).host : null,
  }, 'DEBUG')
  schedule()
}

/** Category mặc định cho action cũ (giống SQL activity_log_default_category). */
export function defaultCategory(action) {
  if (['LOGIN', 'LOGIN_FAILED', 'LOGOUT', 'REGISTER', 'PASSWORD_RESET'].includes(action)) return 'auth'
  if (/^VIEW_.*_TAB$/.test(action) || action.startsWith('USER_')) return 'admin'
  if (action.startsWith('LAB_')) return 'lab'
  return 'other'
}
