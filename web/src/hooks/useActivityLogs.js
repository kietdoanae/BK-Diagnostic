import { useCallback, useEffect, useRef, useState } from 'react'
import { getActivityLogsV2, getLogStatsV2, getLogFacets, getSessionTimeline } from '../services/api'
import { supabase } from '../services/supabase'

export const TIME_PRESETS = { '1h': 3600e3, '24h': 86400e3, '7d': 7 * 86400e3, '30d': 30 * 86400e3 }

export const EMPTY_FILTERS = {
  preset: '24h',       // '1h' | '24h' | '7d' | '30d' | 'custom' | 'all'
  customFrom: null,    // ISO
  customTo: null,      // ISO
  user: '',
  category: null,
  levels: [],
  platform: null,
  action: null,
  session: null,
  search: '',
}

/** Bộ lọc → khoảng thời gian ISO (tính tại thời điểm gọi). */
export function rangeOf(f) {
  if (f.preset === 'custom') return { from: f.customFrom, to: f.customTo }
  if (f.preset === 'all' || !TIME_PRESETS[f.preset]) return { from: null, to: null }
  return { from: new Date(Date.now() - TIME_PRESETS[f.preset]).toISOString(), to: null }
}

/** Tham số RPC get_activity_logs_v2 từ bộ lọc. */
export function rpcParams(f) {
  const { from, to } = rangeOf(f)
  return {
    from, to,
    user: f.user?.trim() || null,
    category: f.category || null,
    levels: f.levels,
    platform: f.platform || null,
    action: f.action || null,
    // Khi lọc theo phiên → bỏ giới hạn thời gian để thấy trọn phiên
    session: f.session || null,
    search: f.search?.trim() || null,
  }
}

export function useActivityLogs() {
  const [filters, setFilters] = useState(EMPTY_FILTERS)
  const [page, setPage] = useState(1)
  const [pageSize, setPageSize] = useState(50)
  const [rows, setRows] = useState([])
  const [total, setTotal] = useState(0)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)
  const [stats, setStats] = useState(null)
  const [facets, setFacets] = useState({ categories: [], actions: [] })
  const [live, setLive] = useState(false)
  const reqId = useRef(0)

  const load = useCallback(async (silent = false) => {
    const id = ++reqId.current
    if (!silent) setLoading(true)
    const p = rpcParams(filters)
    if (p.session) { p.from = null; p.to = null }
    const [list, st] = await Promise.all([
      getActivityLogsV2({ ...p, limit: pageSize, offset: (page - 1) * pageSize }),
      getLogStatsV2({ from: rangeOf(filters).from, to: rangeOf(filters).to }),
    ])
    if (id !== reqId.current) return
    setLoading(false)
    if (list.error) {
      setError(list.error.message)
    } else {
      setError(null)
      setRows(list.data ?? [])
      setTotal(list.data?.[0]?.total_count ?? (page === 1 ? 0 : (page - 1) * pageSize))
    }
    if (!st.error) setStats(st.data)
  }, [filters, page, pageSize])

  useEffect(() => {
    let cancelled = false
    ;(async () => { if (!cancelled) await load(false) })()
    return () => { cancelled = true }
  }, [load])

  useEffect(() => {
    let cancelled = false
    ;(async () => {
      const { data } = await getLogFacets()
      if (!cancelled && data) setFacets({ categories: data.categories ?? [], actions: data.actions ?? [] })
    })()
    return () => { cancelled = true }
  }, [])

  // Live tail: realtime INSERT → tải lại (gộp trong 1.5 s)
  useEffect(() => {
    if (!live) return undefined
    let t = null
    const channel = supabase
      .channel('activity_logs_live_tail')
      .on('postgres_changes', { event: 'INSERT', schema: 'public', table: 'activity_logs' }, () => {
        clearTimeout(t)
        t = setTimeout(() => { load(true) }, 1500)
      })
      .subscribe()
    return () => { clearTimeout(t); supabase.removeChannel(channel) }
  }, [live, load])

  const updateFilters = useCallback((patch) => {
    setFilters(f => ({ ...f, ...patch }))
    setPage(1)
  }, [])

  return {
    filters, updateFilters, resetFilters: () => { setFilters(EMPTY_FILTERS); setPage(1) },
    page, setPage, pageSize, setPageSize,
    rows, total, loading, error, stats, facets,
    live, setLive,
    reload: () => load(false),
  }
}

/** Lấy toàn bộ (tối đa [cap]) dòng theo bộ lọc — phân trang 1000 dòng / lần. */
export async function fetchAllForExport(filters, cap = 50000, onProgress) {
  const p = rpcParams(filters)
  if (p.session) { p.from = null; p.to = null }
  // Cố định mốc "to" để phân trang ổn định khi có log mới chen vào
  if (!p.to) p.to = new Date().toISOString()
  const out = []
  const size = 1000
  for (let offset = 0; offset < cap; offset += size) {
    const { data, error } = await getActivityLogsV2({ ...p, limit: Math.min(size, cap - offset), offset })
    if (error) throw error
    out.push(...(data ?? []))
    onProgress?.(out.length, data?.[0]?.total_count ?? out.length)
    if (!data || data.length < size) break
  }
  return out
}

export async function fetchSessionTimeline(sessionId) {
  const { data, error } = await getSessionTimeline(sessionId)
  if (error) throw error
  return data ?? []
}
