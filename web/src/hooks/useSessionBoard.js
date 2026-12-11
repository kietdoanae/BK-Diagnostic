import { useCallback, useEffect, useRef, useState } from 'react'
import {
  getSession,
  listStudents,
  listSteps,
  listGroupRuns,
  listSessionEvidence,
  listQuizAttempts,
  subscribeSession,
} from '../services/labV3Api'

/**
 * Loads everything needed to show one class session (live board / grading)
 * and keeps it fresh through Supabase realtime (debounced full reload).
 */
export function useSessionBoard(sessionId, { live = true } = {}) {
  const [state, setState] = useState({
    session: null, students: [], steps: [], runs: [], evidence: [], attempts: [],
  })
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)
  const timer = useRef(null)
  const reqId = useRef(0)

  const load = useCallback(async () => {
    if (!sessionId) return
    const my = ++reqId.current
    const { data: session, error: e1 } = await getSession(sessionId)
    if (e1) { if (my === reqId.current) setError(e1); return }
    const [st, sp, runs, ev, qa] = await Promise.all([
      listStudents(session.class_id),
      listSteps(session.lab_id),
      listGroupRuns(sessionId),
      listSessionEvidence(sessionId),
      listQuizAttempts(sessionId),
    ])
    if (my !== reqId.current) return
    const err = st.error || sp.error || runs.error || ev.error || qa.error
    setError(err || null)
    setState({
      session,
      students: st.data || [],
      steps: sp.data || [],
      runs: runs.data || [],
      evidence: ev.data || [],
      attempts: qa.data || [],
    })
  }, [sessionId])

  useEffect(() => {
    if (!sessionId) return undefined
    let alive = true
    // eslint-disable-next-line react-hooks/set-state-in-effect
    setLoading(true)
    load().finally(() => { if (alive) setLoading(false) })
    if (!live) return () => { alive = false }
    const unsub = subscribeSession(sessionId, () => {
      clearTimeout(timer.current)
      timer.current = setTimeout(load, 400)
    })
    return () => {
      alive = false
      clearTimeout(timer.current)
      unsub()
    }
  }, [sessionId, live, load])

  return { ...state, loading, error, reload: load }
}

/** Per-student quiz status for one phase: { passed, attempts, best } */
export function quizStatusByStudent(attempts, phase) {
  const map = {}
  for (const a of attempts) {
    if (a.phase !== phase) continue
    const m = map[a.student_id] || { passed: false, attempts: 0, best: null }
    m.attempts += 1
    m.passed = m.passed || a.passed
    m.best = m.best === null ? Number(a.score_percent) : Math.max(m.best, Number(a.score_percent))
    map[a.student_id] = m
  }
  return map
}
