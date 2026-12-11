import { supabase } from './supabase'
import { logEvent, flushActivityLog, defaultCategory } from './activityLog'

/**
 * Tương thích ngược: ghi qua hàng đợi activity log mới (category/level/session/device).
 * Trả về promise flush — `await logActivity('LOGOUT')` đảm bảo log đã gửi trước khi mất session.
 */
export async function logActivity(action, details = {}) {
  const level = action === 'LOGIN_FAILED' ? 'WARN' : 'INFO'
  logEvent(defaultCategory(action), action, details, level)
  await flushActivityLog()
}

export async function getUsers() {
  return supabase.rpc('admin_get_users')
}

export async function updateUserStatus(userId, status) {
  return supabase.rpc('admin_update_user', { target_id: userId, new_status: status })
}

export async function updateUserRole(userId, role) {
  return supabase.rpc('admin_update_user', { target_id: userId, new_role: role })
}

export async function getLogs({ limit = 50, offset = 0, action = null, platform = null } = {}) {
  return supabase.rpc('get_activity_logs', {
    p_limit: limit,
    p_offset: offset,
    p_action: action,
    p_platform: platform,
  })
}

export async function getLogStats() {
  return supabase.rpc('get_log_stats')
}

// ── Activity log v2 (viewer Admin) ───────────────────────────────────────────
export async function getActivityLogsV2({
  from = null, to = null, user = null, category = null, levels = null,
  action = null, platform = null, session = null, search = null, limit = 50, offset = 0,
} = {}) {
  return supabase.rpc('get_activity_logs_v2', {
    p_from: from, p_to: to, p_user: user || null, p_category: category || null,
    p_levels: levels && levels.length ? levels : null, p_action: action || null,
    p_platform: platform || null, p_session: session || null, p_search: search || null,
    p_limit: limit, p_offset: offset,
  })
}

export async function getLogStatsV2({ from = null, to = null } = {}) {
  return supabase.rpc('get_log_stats_v2', { p_from: from, p_to: to })
}

export async function getSessionTimeline(sessionId) {
  return supabase.rpc('get_session_timeline', { p_session: sessionId })
}

export async function getLogFacets() {
  return supabase.rpc('get_log_facets')
}
