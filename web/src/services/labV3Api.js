import { supabase } from './supabase'

// ─── Labs ────────────────────────────────────────────────────────────────────

export async function listLabs() {
  return supabase
    .from('labs')
    .select('*')
    .order('order_index', { ascending: true })
    .order('created_at', { ascending: true })
}

export async function getLab(labId) {
  return supabase.from('labs').select('*').eq('id', labId).single()
}

export async function createLab(payload) {
  // payload: { code, title, description, order_index, pre_quiz_pass_threshold, is_published }
  return supabase.from('labs').insert(payload).select().single()
}

export async function updateLab(labId, patch) {
  return supabase.from('labs').update(patch).eq('id', labId).select().single()
}

export async function deleteLab(labId) {
  // ON DELETE CASCADE removes steps + questions (fails if a class_session references it)
  return supabase.from('labs').delete().eq('id', labId)
}

// ─── Steps ───────────────────────────────────────────────────────────────────

export async function listSteps(labId) {
  return supabase
    .from('lab_steps')
    .select('*')
    .eq('lab_id', labId)
    .order('step_order', { ascending: true })
}

export async function createStep(payload) {
  // payload: { lab_id, step_order, title, instruction, evidence_type, required_count, hint }
  return supabase.from('lab_steps').insert(payload).select().single()
}

export async function updateStep(stepId, patch) {
  return supabase.from('lab_steps').update(patch).eq('id', stepId).select().single()
}

export async function deleteStep(stepId) {
  return supabase.from('lab_steps').delete().eq('id', stepId)
}

export async function reorderSteps(labId, orderedIds) {
  // orderedIds: array of step UUIDs in their new order. Two-phase to avoid
  // tripping the UNIQUE(lab_id, step_order) constraint:
  //  1) bump every row's step_order to a temp value above all current values
  //  2) write the final 1..N order
  const tempBase = 1000
  for (let i = 0; i < orderedIds.length; i++) {
    const { error } = await supabase
      .from('lab_steps')
      .update({ step_order: tempBase + i })
      .eq('id', orderedIds[i])
      .eq('lab_id', labId)
    if (error) return { error }
  }
  for (let i = 0; i < orderedIds.length; i++) {
    const { error } = await supabase
      .from('lab_steps')
      .update({ step_order: i + 1 })
      .eq('id', orderedIds[i])
      .eq('lab_id', labId)
    if (error) return { error }
  }
  return { error: null }
}

// ─── Questions ───────────────────────────────────────────────────────────────

export async function listQuestions(labId, phase /* 'pre_lab' | 'post_lab' | 'report' */) {
  return supabase
    .from('lab_questions')
    .select('*')
    .eq('lab_id', labId)
    .eq('phase', phase)
    .order('question_order', { ascending: true })
}

export async function createQuestion(payload) {
  // payload: { lab_id, phase, question_order, question_type, question_text,
  //            options, correct_answer, points, hint }
  return supabase.from('lab_questions').insert(payload).select().single()
}

export async function updateQuestion(questionId, patch) {
  return supabase
    .from('lab_questions')
    .update(patch)
    .eq('id', questionId)
    .select()
    .single()
}

export async function deleteQuestion(questionId) {
  return supabase.from('lab_questions').delete().eq('id', questionId)
}

export async function reorderQuestions(labId, phase, orderedIds) {
  const tempBase = 1000
  for (let i = 0; i < orderedIds.length; i++) {
    const { error } = await supabase
      .from('lab_questions')
      .update({ question_order: tempBase + i })
      .eq('id', orderedIds[i])
      .eq('lab_id', labId)
      .eq('phase', phase)
    if (error) return { error }
  }
  for (let i = 0; i < orderedIds.length; i++) {
    const { error } = await supabase
      .from('lab_questions')
      .update({ question_order: i + 1 })
      .eq('id', orderedIds[i])
      .eq('lab_id', labId)
      .eq('phase', phase)
    if (error) return { error }
  }
  return { error: null }
}

// ─── Ngân hàng câu hỏi (quiz đầu/cuối buổi) ─────────────────────────────────
// Spec: docs/superpowers/specs/2026-12-13-question-bank-design.md

const BANK_COLS = 'id, code, lab_id, phase, question_order, question_text, options, correct_answer, hint, lo, status, updated_at'

export async function listBankQuestions() {
  return supabase
    .from('lab_questions')
    .select(BANK_COLS)
    .in('phase', ['pre_lab', 'post_lab'])
    .order('code', { ascending: true })
    .range(0, 9999)
}

async function nextOrder(labId, phase) {
  const { data } = await supabase
    .from('lab_questions')
    .select('question_order')
    .eq('lab_id', labId)
    .eq('phase', phase)
    .order('question_order', { ascending: false })
    .limit(1)
  return (data?.[0]?.question_order || 0) + 1
}

function bankPayload(q) {
  return {
    lab_id: q.lab_id,
    phase: q.phase,
    question_type: 'multiple_choice',
    question_text: q.question_text?.trim(),
    options: q.options,
    correct_answer: q.correct_answer,
    hint: q.hint?.trim() || null,
    lo: q.lo?.trim() || null,
    status: q.status || 'active',
    points: 1,
  }
}

/** Thêm câu mới (id rỗng) hoặc cập nhật. Đổi lab/loại thì cấp thứ tự mới ở cuối danh sách. */
export async function saveBankQuestion(q, existing) {
  const payload = bankPayload(q)
  if (!existing) {
    payload.question_order = await nextOrder(payload.lab_id, payload.phase)
    return supabase.from('lab_questions').insert(payload).select(BANK_COLS).single()
  }
  if (existing.lab_id !== payload.lab_id || existing.phase !== payload.phase) {
    payload.question_order = await nextOrder(payload.lab_id, payload.phase)
  }
  return supabase.from('lab_questions').update(payload).eq('id', existing.id).select(BANK_COLS).single()
}

export async function setBankStatus(ids, status) {
  return supabase.from('lab_questions').update({ status }).in('id', ids)
}

/** Xoá an toàn: câu đã có SV làm sẽ được lưu trữ thay vì xoá. Trả { deleted, archived }. */
export async function deleteBankQuestions(ids) {
  return supabase.rpc('delete_lab_questions', { p_ids: ids })
}

export async function moveBankQuestions(ids, labId, phase) {
  let order = await nextOrder(labId, phase)
  for (const id of ids) {
    const { error } = await supabase
      .from('lab_questions')
      .update({ lab_id: labId, phase, question_order: order++ })
      .eq('id', id)
    if (error) return { error }
  }
  return { error: null }
}

/** Import: rows = [{ existing?, ...câu }]. Câu mới được cấp thứ tự cuối danh sách của lab/loại. */
export async function importBankQuestions(rows, onProgress) {
  const orders = {}
  let done = 0
  for (const r of rows) {
    const payload = bankPayload(r)
    let res
    if (r.existing) {
      if (r.existing.lab_id !== payload.lab_id || r.existing.phase !== payload.phase) {
        const k = `${payload.lab_id}|${payload.phase}`
        orders[k] = orders[k] || (await nextOrder(payload.lab_id, payload.phase))
        payload.question_order = orders[k]++
      }
      res = await supabase.from('lab_questions').update(payload).eq('id', r.existing.id)
    } else {
      const k = `${payload.lab_id}|${payload.phase}`
      orders[k] = orders[k] || (await nextOrder(payload.lab_id, payload.phase))
      payload.question_order = orders[k]++
      res = await supabase.from('lab_questions').insert(payload)
    }
    if (res.error) return { error: res.error, done }
    done++
    onProgress?.(done)
  }
  return { error: null, done }
}

// ════════════════════════════════════════════════════════════════════════════
//  Lab v3 — lớp học, buổi học, theo dõi trực tiếp, chấm điểm
//  Schema: sql/migrations/2026-12-11-lab-v3.sql
// ════════════════════════════════════════════════════════════════════════════

export const EVIDENCE_BUCKET = 'lab-evidence'

// ─── Classes ─────────────────────────────────────────────────────────────────

export async function listClasses() {
  return supabase
    .from('classes')
    .select('*, class_students(count)')
    .order('created_at', { ascending: false })
}

export async function createClass(payload) {
  // payload: { code, name, semester, group_count } — teacher_id defaults to auth.uid()
  return supabase.from('classes').insert(payload).select().single()
}

export async function updateClass(classId, patch) {
  return supabase.from('classes').update(patch).eq('id', classId).select().single()
}

export async function deleteClass(classId) {
  return supabase.from('classes').delete().eq('id', classId)
}

export async function getClass(classId) {
  return supabase.from('classes').select('*, class_students(count)').eq('id', classId).single()
}

// ─── Labs assigned to a class ────────────────────────────────────────────────

export async function listClassLabs(classId) {
  return supabase
    .from('class_labs')
    .select('lab_id, added_at, lab:labs(id, code, title, order_index, pre_quiz_pass_threshold)')
    .eq('class_id', classId)
}

/** Assigned-lab counts for every class the user can see: { [class_id]: n } */
export async function countClassLabs() {
  const { data, error } = await supabase.from('class_labs').select('class_id')
  const out = {}
  for (const r of data || []) out[r.class_id] = (out[r.class_id] || 0) + 1
  return { data: out, error }
}

export async function addClassLabs(classId, labIds) {
  if (!labIds.length) return { error: null }
  return supabase
    .from('class_labs')
    .upsert(labIds.map((lab_id) => ({ class_id: classId, lab_id })), { onConflict: 'class_id,lab_id', ignoreDuplicates: true })
}

export async function removeClassLab(classId, labId) {
  return supabase.from('class_labs').delete().eq('class_id', classId).eq('lab_id', labId)
}

// ─── Roster ──────────────────────────────────────────────────────────────────

export async function listStudents(classId) {
  return supabase
    .from('class_students')
    .select('*')
    .eq('class_id', classId)
    .order('mssv', { ascending: true })
}

/** Insert or update (by class_id + mssv) a batch of roster rows. */
export async function upsertStudents(classId, rows) {
  const payload = rows.map((r) => ({
    class_id: classId,
    mssv: String(r.mssv).trim(),
    full_name: String(r.full_name).trim(),
    ...(r.group_no !== undefined ? { group_no: r.group_no } : {}),
  }))
  return supabase
    .from('class_students')
    .upsert(payload, { onConflict: 'class_id,mssv' })
    .select()
}

export async function updateStudent(studentId, patch) {
  return supabase.from('class_students').update(patch).eq('id', studentId).select().single()
}

export async function deleteStudent(studentId) {
  return supabase.from('class_students').delete().eq('id', studentId)
}

/** Bulk-assign groups. assignments: [{ id, class_id, mssv, full_name, group_no }] */
export async function saveGroupAssignments(assignments) {
  if (!assignments.length) return { error: null }
  const payload = assignments.map(({ id, class_id, mssv, full_name, group_no }) => ({
    id, class_id, mssv, full_name, group_no,
  }))
  return supabase.from('class_students').upsert(payload, { onConflict: 'id' })
}

// ─── Sessions ────────────────────────────────────────────────────────────────

const SESSION_SELECT = '*, class:classes(id, code, name, semester, group_count), lab:labs(id, code, title, rubric, max_quiz_attempts, pre_quiz_pass_threshold)'

export async function listSessions({ classId, status } = {}) {
  let q = supabase.from('class_sessions').select(SESSION_SELECT).order('opened_at', { ascending: false })
  if (classId) q = q.eq('class_id', classId)
  if (status) q = q.eq('status', status)
  return q
}

export async function getSession(sessionId) {
  return supabase.from('class_sessions').select(SESSION_SELECT).eq('id', sessionId).single()
}

export async function openSession({ class_id, lab_id, pre_quiz_threshold }) {
  return supabase
    .from('class_sessions')
    .insert({ class_id, lab_id, pre_quiz_threshold })
    .select(SESSION_SELECT)
    .single()
}

export async function updateSession(sessionId, patch) {
  return supabase.from('class_sessions').update(patch).eq('id', sessionId).select(SESSION_SELECT).single()
}

export async function closeSession(sessionId) {
  return updateSession(sessionId, {
    status: 'CLOSED',
    pre_quiz_open: false,
    post_quiz_open: false,
    closed_at: new Date().toISOString(),
  })
}

export async function deleteSession(sessionId) {
  return supabase.from('class_sessions').delete().eq('id', sessionId)
}

// ─── Live data (group runs, evidence, quiz attempts) ─────────────────────────

export async function listGroupRuns(sessionId) {
  return supabase.from('group_runs').select('*').eq('session_id', sessionId).order('group_no')
}

export async function listSessionEvidence(sessionId) {
  return supabase
    .from('run_evidence')
    .select('*, run:group_runs!inner(session_id, group_no)')
    .eq('run.session_id', sessionId)
    .order('created_at', { ascending: true })
}

export async function listQuizAttempts(sessionId) {
  return supabase
    .from('quiz_attempts')
    .select('id, session_id, student_id, phase, score_percent, passed, attempt_no, created_at')
    .eq('session_id', sessionId)
    .order('created_at', { ascending: true })
}

/**
 * Subscribe to realtime changes affecting one session. `onChange` is called
 * (debounced by the caller) whenever any related row changes.
 * Returns an unsubscribe function.
 */
export function subscribeSession(sessionId, onChange) {
  const channel = supabase
    .channel(`lab3-session-${sessionId}-${Math.random().toString(36).slice(2, 8)}`)
    .on('postgres_changes', { event: '*', schema: 'public', table: 'class_sessions', filter: `id=eq.${sessionId}` }, onChange)
    .on('postgres_changes', { event: '*', schema: 'public', table: 'group_runs', filter: `session_id=eq.${sessionId}` }, onChange)
    .on('postgres_changes', { event: '*', schema: 'public', table: 'quiz_attempts', filter: `session_id=eq.${sessionId}` }, onChange)
    // run_evidence has no session_id column → listen to all rows the user may see (RLS-filtered)
    .on('postgres_changes', { event: '*', schema: 'public', table: 'run_evidence' }, onChange)
    .subscribe()
  return () => { supabase.removeChannel(channel) }
}

// ─── Grades ──────────────────────────────────────────────────────────────────

export async function listGrades(sessionId) {
  return supabase
    .from('v_grades')
    .select('*')
    .eq('session_id', sessionId)
    .order('group_no', { ascending: true, nullsFirst: false })
    .order('mssv', { ascending: true })
}

export async function listGradesForClass(classId) {
  return supabase
    .from('v_grades')
    .select('*')
    .eq('class_id', classId)
    .order('group_no', { ascending: true, nullsFirst: false })
    .order('mssv', { ascending: true })
}

/** rows: [{ student_id, report_score?, teacher_note? }] — only given columns are updated. */
export async function upsertGrades(sessionId, rows) {
  if (!rows.length) return { error: null }
  return supabase
    .from('grades')
    .upsert(rows.map((r) => ({ session_id: sessionId, ...r })), { onConflict: 'session_id,student_id' })
}

// ─── Storage (private bucket lab-evidence) ───────────────────────────────────

/** Accepts "lab-evidence/a/b.csv" or "a/b.csv". */
export function normalizeEvidencePath(path) {
  if (!path) return path
  const p = String(path).replace(/^\/+/, '')
  return p.startsWith(`${EVIDENCE_BUCKET}/`) ? p.slice(EVIDENCE_BUCKET.length + 1) : p
}

export async function getEvidenceSignedUrl(path, expiresIn = 600, download = false) {
  return supabase.storage
    .from(EVIDENCE_BUCKET)
    .createSignedUrl(normalizeEvidencePath(path), expiresIn, download ? { download: true } : undefined)
}

/** Batch signed URLs → { [originalPath]: url } */
export async function getEvidenceSignedUrls(paths, expiresIn = 3600) {
  const uniq = [...new Set(paths.filter(Boolean))]
  if (!uniq.length) return { data: {}, error: null }
  const { data, error } = await supabase.storage
    .from(EVIDENCE_BUCKET)
    .createSignedUrls(uniq.map(normalizeEvidencePath), expiresIn)
  if (error) return { data: {}, error }
  const map = {}
  uniq.forEach((p, i) => { if (data?.[i]?.signedUrl) map[p] = data[i].signedUrl })
  return { data: map, error: null }
}

export const IMAGE_RE = /\.(png|jpe?g|webp|gif|bmp)$/i

/**
 * Normalise one report answer value (text, storage path, or {text|path|storage_path}).
 * Returns { text } or { path }.
 */
export function parseReportAnswer(value, questionType) {
  if (value === null || value === undefined || value === '') return null
  if (typeof value === 'object') {
    const path = value.storage_path || value.path
    if (path) return { path }
    if (value.text != null) return { text: String(value.text) }
    return { text: JSON.stringify(value) }
  }
  const s = String(value)
  if (questionType === 'image_upload' || (IMAGE_RE.test(s) && !/\s/.test(s))) return { path: s }
  return { text: s }
}

export const RUN_STATUS_COLOR = { NOT_STARTED: 'default', RUNNING: 'processing', PAUSED: 'warning', DONE: 'success' }
