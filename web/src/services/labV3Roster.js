// Roster helpers: parse Excel/CSV class lists and split students into groups.

const MSSV_RE = /^(mssv|ma\s*so|mã\s*số|ma\s*sv|mã\s*sv|student\s*id|id)/i
const NAME_RE = /(h[oọ]\s*(v[aà]\s*)?t[eê]n|full\s*name|name|t[eê]n)/i
const GROUP_RE = /^(nh[oó]m|group)/i

function norm(v) {
  return String(v ?? '').replace(/\s+/g, ' ').trim()
}

/**
 * Parse an .xlsx/.xls/.csv File into [{ mssv, full_name, group_no? , row }].
 * Header row is auto-detected (MSSV / Họ tên / Nhóm); without a header the
 * first column is MSSV and the second is the full name.
 */
export async function parseRosterFile(file) {
  const XLSX = await import('xlsx')
  const buf = await file.arrayBuffer()
  const head = new Uint8Array(buf.slice(0, 4))
  const isBinary = (head[0] === 0x50 && head[1] === 0x4b) || (head[0] === 0xd0 && head[1] === 0xcf) // xlsx (zip) / xls (OLE)
  // CSV: decode as UTF-8 ourselves so Vietnamese names survive (TextDecoder strips the BOM)
  const wb = isBinary
    ? XLSX.read(buf, { type: 'array', raw: false })
    : XLSX.read(new TextDecoder('utf-8').decode(buf), { type: 'string', raw: true })
  const ws = wb.Sheets[wb.SheetNames[0]]
  const rows = XLSX.utils.sheet_to_json(ws, { header: 1, defval: '', raw: false, blankrows: true })

  let headerIdx = -1
  let cMssv = 0
  let cName = 1
  let cGroup = -1
  for (let i = 0; i < Math.min(rows.length, 10); i++) {
    const cells = rows[i].map(norm)
    const m = cells.findIndex((c) => MSSV_RE.test(c))
    const n = cells.findIndex((c, idx) => idx !== m && NAME_RE.test(c))
    if (m >= 0 && n >= 0) {
      headerIdx = i
      cMssv = m
      cName = n
      cGroup = cells.findIndex((c) => GROUP_RE.test(c))
      break
    }
  }

  const out = []
  for (let i = headerIdx + 1; i < rows.length; i++) {
    const r = rows[i]
    const mssv = norm(r[cMssv]).replace(/\.0$/, '')
    const full_name = norm(r[cName])
    if (!mssv && !full_name) continue
    const item = { mssv, full_name, row: i + 1 }
    if (cGroup >= 0) {
      const g = parseInt(norm(r[cGroup]).replace(/\D/g, ''), 10)
      if (Number.isFinite(g) && g >= 1) item.group_no = g
    }
    out.push(item)
  }
  return out
}

/**
 * Mark each parsed row: 'new' | 'update' | 'same' | 'dupFile' | 'invalid'.
 * existing: current roster rows of the class.
 */
export function classifyRosterRows(parsed, existing) {
  const byMssv = new Map(existing.map((s) => [s.mssv, s]))
  const seen = new Set()
  return parsed.map((p) => {
    if (!p.mssv || !p.full_name) return { ...p, status: 'invalid' }
    if (seen.has(p.mssv)) return { ...p, status: 'dupFile' }
    seen.add(p.mssv)
    const ex = byMssv.get(p.mssv)
    if (!ex) return { ...p, status: 'new' }
    if (ex.full_name !== p.full_name || (p.group_no && p.group_no !== ex.group_no)) {
      return { ...p, status: 'update', oldName: ex.full_name }
    }
    return { ...p, status: 'same' }
  })
}

/** Vietnamese-aware sort key: by given name (last word) then full name. */
function nameKey(fullName) {
  const parts = norm(fullName).split(' ')
  return `${parts[parts.length - 1]} ${fullName}`
}

/**
 * Return students with a new group_no, balanced into `groupCount` groups.
 * mode: 'random' | 'alpha' (by given name, consecutive blocks).
 */
export function autoAssignGroups(students, groupCount, mode = 'random') {
  const list = [...students]
  if (mode === 'alpha') {
    list.sort((a, b) => nameKey(a.full_name).localeCompare(nameKey(b.full_name), 'vi'))
    const n = list.length
    const base = Math.floor(n / groupCount)
    const extra = n % groupCount
    const out = []
    let idx = 0
    for (let g = 1; g <= groupCount; g++) {
      const size = base + (g <= extra ? 1 : 0)
      for (let k = 0; k < size; k++) out.push({ ...list[idx++], group_no: g })
    }
    return out
  }
  for (let i = list.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1))
    ;[list[i], list[j]] = [list[j], list[i]]
  }
  return list.map((s, i) => ({ ...s, group_no: (i % groupCount) + 1 }))
}

export function groupSizes(students, groupCount) {
  const sizes = {}
  for (let g = 1; g <= groupCount; g++) sizes[g] = 0
  let unassigned = 0
  for (const s of students) {
    if (s.group_no && s.group_no <= groupCount) sizes[s.group_no] = (sizes[s.group_no] || 0) + 1
    else unassigned++
  }
  return { sizes, unassigned }
}
