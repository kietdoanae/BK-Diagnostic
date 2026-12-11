// Excel export of grade tables + printable group report (PDF via html2pdf.js).
import i18n from '../i18n'

const t = (k, o) => i18n.t(k, o)

function num(v) {
  return v === null || v === undefined || v === '' ? '' : Number(v)
}

function gradeSheetRows(rows) {
  const header = [
    t('lab3.grade.col.mssv'),
    t('lab3.grade.col.name'),
    t('lab3.grade.col.group'),
    t('lab3.grade.col.present'),
    t('lab3.grade.col.pre'),
    t('lab3.grade.col.prePassed'),
    t('lab3.grade.col.practice'),
    t('lab3.grade.col.post'),
    t('lab3.grade.col.report'),
    t('lab3.grade.col.total'),
    t('lab3.grade.col.note'),
  ]
  const body = rows.map((r) => [
    r.mssv,
    r.full_name,
    r.group_no ?? '',
    r.was_present ? t('common.yes') : t('common.no'),
    num(r.pre_score),
    r.pre_passed ? t('common.yes') : t('common.no'),
    num(r.practice_percent),
    num(r.post_score),
    num(r.report_score),
    num(r.total_score),
    r.teacher_note || '',
  ])
  return [header, ...body]
}

function rubricLine(lab) {
  const r = lab?.rubric || {}
  return t('lab3.grade.rubricLine', {
    pre: r.pre_quiz ?? 0, practice: r.practice ?? 0, post: r.post_quiz ?? 0, report: r.report ?? 0,
  })
}

function safeSheetName(name, used) {
  let base = String(name).replace(/[\\/?*[\]:]/g, '-').slice(0, 28) || 'Sheet'
  let n = base
  let i = 2
  while (used.has(n)) n = `${base}-${i++}`
  used.add(n)
  return n
}

function slug(s) {
  return String(s || '').normalize('NFD').replace(/[̀-ͯ]/g, '').replace(/đ/g, 'd').replace(/Đ/g, 'D')
    .replace(/[^A-Za-z0-9_-]+/g, '_').replace(/^_+|_+$/g, '')
}

function addSheet(XLSX, wb, used, session, rows) {
  const title = [
    [`${session.class?.code || ''} — ${session.class?.name || ''}`],
    [`${session.lab?.code || ''} — ${session.lab?.title || ''}`],
    [`${t('lab3.session.openedAt')}: ${new Date(session.opened_at).toLocaleString('vi-VN')}`],
    [rubricLine(session.lab)],
    [],
  ]
  const ws = XLSX.utils.aoa_to_sheet([...title, ...gradeSheetRows(rows)])
  ws['!cols'] = [{ wch: 12 }, { wch: 28 }, { wch: 6 }, { wch: 8 }, { wch: 10 }, { wch: 10 }, { wch: 12 }, { wch: 10 }, { wch: 10 }, { wch: 10 }, { wch: 30 }]
  XLSX.utils.book_append_sheet(wb, ws, safeSheetName(session.lab?.code || 'Lab', used))
}

/** sessions: [{ session, rows }] — one sheet per session. */
export async function exportGradesXlsx(sessions, filenameHint) {
  const XLSX = await import('xlsx')
  const wb = XLSX.utils.book_new()
  const used = new Set()
  for (const { session, rows } of sessions) addSheet(XLSX, wb, used, session, rows)
  const first = sessions[0]?.session
  const name = filenameHint || `BangDiem_${slug(first?.class?.code)}_${slug(first?.lab?.code)}`
  XLSX.writeFile(wb, `${name}.xlsx`)
}

// ─── Group report PDF ────────────────────────────────────────────────────────

function esc(s) {
  return String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]))
}

export function summarizeEvidence(ev) {
  const s = ev.summary || {}
  const parts = []
  if (s.frames != null) parts.push(`${s.frames} frames`)
  if (s.unique_ids != null) parts.push(`${Array.isArray(s.unique_ids) ? s.unique_ids.length : s.unique_ids} ID`)
  if (s.duration_ms != null) parts.push(`${(Number(s.duration_ms) / 1000).toFixed(1)} s`)
  if (s.can_id) parts.push(`CAN ${s.can_id}`)
  if (s.command) parts.push(String(s.command))
  if (s.data) parts.push(String(s.data))
  if (s.text) parts.push(String(s.text))
  if (!parts.length) {
    const keys = Object.keys(s)
    if (keys.length) parts.push(keys.slice(0, 4).map((k) => `${k}: ${typeof s[k] === 'object' ? JSON.stringify(s[k]) : s[k]}`).join(', '))
  }
  return parts.join(' · ')
}

/**
 * data: { session, groupNo, members:[{mssv,full_name,present,grade}], run, steps,
 *         evidenceByStep: {stepId:[ev]}, reportQuestions, reportAnswers:{qid:{text|url}} }
 */
export async function downloadGroupReportPdf(data) {
  const { session, groupNo, members, run, steps, evidenceByStep, reportQuestions, reportAnswers } = data
  const done = new Set(run?.completed_step_ids || [])
  const stepRows = steps.map((s) => {
    const evs = evidenceByStep[s.id] || []
    return `<tr><td>${s.step_order}</td><td>${esc(s.title)}</td><td style="text-align:center">${done.has(s.id) ? '✔' : '—'}</td>
      <td>${evs.map((e) => `<div>[${esc(e.evidence_type)}] ${esc(summarizeEvidence(e))}</div>`).join('') || '—'}</td></tr>`
  }).join('')
  const memberRows = members.map((m) => `<tr><td>${esc(m.mssv)}</td><td>${esc(m.full_name)}</td>
    <td style="text-align:center">${m.present ? '✔' : '—'}</td>
    <td style="text-align:right">${m.grade?.pre_score ?? '—'}</td><td style="text-align:right">${m.grade?.post_score ?? '—'}</td>
    <td style="text-align:right">${m.grade?.practice_percent ?? '—'}</td><td style="text-align:right">${m.grade?.report_score ?? '—'}</td>
    <td style="text-align:right"><b>${m.grade?.total_score ?? '—'}</b></td></tr>`).join('')
  const answers = reportQuestions.map((q, i) => {
    const a = reportAnswers[q.id]
    let body = '<i>—</i>'
    if (a?.url) body = `<img src="${esc(a.url)}" crossorigin="anonymous" style="max-width:100%;max-height:320px;border:1px solid #ddd"/>`
    else if (a?.text) body = `<div style="white-space:pre-wrap">${esc(a.text)}</div>`
    return `<div style="margin-bottom:10px;page-break-inside:avoid"><b>${i + 1}. ${esc(q.question_text)}</b><div style="margin-top:4px">${body}</div></div>`
  }).join('')

  const html = `<div style="font-family:Arial,sans-serif;font-size:11px;color:#111;padding:8px">
    <div style="border-bottom:3px solid #1565C0;padding-bottom:6px;margin-bottom:10px">
      <div style="font-size:18px;font-weight:bold;color:#1565C0">${esc(t('lab3.pdf.title'))} — ${esc(t('lab3.common.groupN', { n: groupNo }))}</div>
      <div>${esc(session.lab?.code)} — ${esc(session.lab?.title)}</div>
      <div>${esc(t('lab3.common.class'))}: ${esc(session.class?.code)} — ${esc(session.class?.name)} ${session.class?.semester ? `(${esc(session.class.semester)})` : ''}</div>
      <div>${esc(t('lab3.session.openedAt'))}: ${new Date(session.opened_at).toLocaleString('vi-VN')} · ${esc(t('lab3.pdf.runStatus'))}: ${esc(t(`lab3.runStatus.${run?.status || 'NOT_STARTED'}`))}</div>
    </div>
    <h3 style="color:#1565C0;margin:8px 0 4px">${esc(t('lab3.pdf.members'))}</h3>
    <table style="width:100%;border-collapse:collapse" border="1" cellpadding="3">
      <tr style="background:#E3F2FD"><th>MSSV</th><th>${esc(t('lab3.grade.col.name'))}</th><th>${esc(t('lab3.grade.col.present'))}</th><th>${esc(t('lab3.grade.col.pre'))}</th><th>${esc(t('lab3.grade.col.post'))}</th><th>${esc(t('lab3.grade.col.practice'))}</th><th>${esc(t('lab3.grade.col.report'))}</th><th>${esc(t('lab3.grade.col.total'))}</th></tr>
      ${memberRows}
    </table>
    <div style="margin-top:4px;color:#555">${esc(rubricLine(session.lab))}</div>
    <h3 style="color:#1565C0;margin:12px 0 4px">${esc(t('lab3.pdf.steps'))}</h3>
    <table style="width:100%;border-collapse:collapse" border="1" cellpadding="3">
      <tr style="background:#E3F2FD"><th>#</th><th>${esc(t('lab3.pdf.step'))}</th><th>${esc(t('lab3.pdf.done'))}</th><th>${esc(t('lab3.pdf.evidence'))}</th></tr>
      ${stepRows}
    </table>
    <h3 style="color:#1565C0;margin:12px 0 4px">${esc(t('lab3.pdf.answers'))}</h3>
    ${answers || '<i>—</i>'}
  </div>`

  const mod = await import('html2pdf.js')
  const html2pdf = mod.default || mod
  const filename = `BaoCao_${slug(session.class?.code)}_${slug(session.lab?.code)}_Nhom${groupNo}.pdf`
  await html2pdf()
    .set({
      margin: [10, 10, 12, 10],
      filename,
      image: { type: 'jpeg', quality: 0.92 },
      html2canvas: { scale: 2, useCORS: true },
      jsPDF: { unit: 'mm', format: 'a4', orientation: 'portrait' },
      pagebreak: { mode: ['css', 'legacy'] },
    })
    .from(html, 'string')
    .save()
}
