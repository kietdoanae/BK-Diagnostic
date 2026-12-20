import { useCallback, useEffect, useMemo, useState } from 'react'
import { Table, Select, Button, Space, Empty, Spin, message } from 'antd'
import { FileExcelOutlined } from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import { listClassLabs, listSessions, listGradesForClass } from '../../services/labV3Api'
import { exportGradesXlsx } from '../../services/labV3Export'
import GradingTab from '../../pages/teach/GradingTab'
import { useFillHeight } from '../../hooks/useFillHeight'
import PageToolbar from '../shell/PageToolbar'

// Same rounding as the per-lab grade table and the Excel file (2 decimals), separator follows the UI language.
function fmt(v, lang) {
  return v === null || v === undefined ? '—' : Number(v).toLocaleString(lang === 'vi' ? 'vi-VN' : 'en-US', { maximumFractionDigits: 2 })
}

/**
 * Class → Grades. "All labs" = one row per student, one column per lab (total /100 of the
 * latest run of that lab). Pick a lab to grade it (report score, notes, evidence per group).
 */
export default function ClassGradesPanel({ classRow, labId, onLabChange }) {
  const { t, i18n } = useTranslation()
  const lang = (i18n.language || 'en').slice(0, 2)
  const [fillRef, fillY] = useFillHeight()
  /** lab_id → session_id picked in the "Run" select (default = latest run of that lab) */
  const [pickedRun, setPickedRun] = useState({})
  const [labs, setLabs] = useState([])
  const [sessions, setSessions] = useState([])
  const [rows, setRows] = useState([])
  const [loading, setLoading] = useState(true)
  const [exporting, setExporting] = useState(false)

  const reload = useCallback(async () => {
    const [a, s, g] = await Promise.all([listClassLabs(classRow.id), listSessions({ classId: classRow.id }), listGradesForClass(classRow.id)])
    setLoading(false)
    const err = a.error || s.error || g.error
    if (err) message.error(err.message)
    setLabs((a.data || []).map((r) => r.lab).filter(Boolean).sort((x, y) => (x.order_index ?? 0) - (y.order_index ?? 0)))
    setSessions(s.data || [])
    setRows(g.data || [])
  }, [classRow.id])

  useEffect(() => {
    reload()
  }, [reload])

  const lastByLab = useMemo(() => {
    const m = {}
    for (const s of sessions) if (!m[s.lab_id]) m[s.lab_id] = s
    return m
  }, [sessions])

  const matrix = useMemo(() => {
    const wanted = new Set(Object.values(lastByLab).map((s) => s.id))
    const byStudent = {}
    for (const r of rows) {
      if (!wanted.has(r.session_id)) continue
      const st = (byStudent[r.student_id] ||= { key: r.student_id, mssv: r.mssv, full_name: r.full_name, group_no: r.group_no })
      st[r.lab_id] = r.total_score
    }
    return Object.values(byStudent).sort((a, b) => a.mssv.localeCompare(b.mssv))
  }, [rows, lastByLab])

  // One lab: the run shown below (latest run, or the one picked in the Run select).
  async function exportOne() {
    if (!selectedSession) return
    setExporting(true)
    try {
      // Fresh read: scores may have been edited in the grade table below since this panel loaded.
      const { data, error } = await listGradesForClass(classRow.id)
      if (error) throw error
      setRows(data || [])
      await exportGradesXlsx([{ session: selectedSession, rows: (data || []).filter((r) => r.session_id === selectedSession.id) }])
    } catch (e) { message.error(e.message) } finally { setExporting(false) }
  }

  async function exportAll() {
    setExporting(true)
    try {
      const bySession = {}
      for (const r of rows) (bySession[r.session_id] ||= []).push(r)
      const list = labs.map((l) => lastByLab[l.id]).filter(Boolean)
      if (!list.length) { message.info(t('cls.nothingToExport')); return }
      await exportGradesXlsx(
        list.map((s) => ({ session: s, rows: bySession[s.id] || [] })),
        `Grades_${(classRow.code || 'class').replace(/[^A-Za-z0-9_-]+/g, '_')}`,
      )
    } catch (e) { message.error(e.message) } finally { setExporting(false) }
  }

  if (loading) return <div style={{ padding: 40, textAlign: 'center' }}><Spin /></div>
  if (!labs.length) return <Empty description={t('cls.noLabsForGrades')} style={{ padding: 32 }} />

  // A lab can be run more than once ("Run again"); older runs stay gradable through the Run select.
  const labRuns = labId ? sessions.filter((s) => s.lab_id === labId) : []
  const selectedSession = labId ? (labRuns.find((s) => s.id === pickedRun[labId]) || lastByLab[labId]) : null


  return (
    <div>
      <PageToolbar
        left={<>
          {/* No "All labs" option: clicking the selected lab again goes back to the overview. */}
          <Space.Compact>
            {labs.map((l) => (
              <Button
                key={l.id}
                type={labId === l.id ? 'primary' : 'default'}
                aria-pressed={labId === l.id}
                disabled={!lastByLab[l.id]}
                onClick={() => onLabChange(labId === l.id ? null : l.id)}
              >
                {l.code}
              </Button>
            ))}
          </Space.Compact>
          {labRuns.length > 1 && (
            <Select
              aria-label={t('cls.runPick')}
              style={{ minWidth: 220 }}
              value={selectedSession?.id}
              onChange={(v) => setPickedRun((m) => ({ ...m, [labId]: v }))}
              options={labRuns.map((s, i) => ({
                value: s.id,
                label: t('cls.runOption', { n: labRuns.length - i, date: new Date(s.opened_at).toLocaleDateString(lang === 'vi' ? 'vi-VN' : 'en-GB') })
                  + (i === 0 ? ` (${t('cls.runLatest')})` : ''),
              }))}
            />
          )}
        </>}
        right={
          <Button icon={<FileExcelOutlined />} loading={exporting} onClick={labId ? exportOne : exportAll}
            disabled={labId ? !selectedSession : false}>
            {t('common.export')}
          </Button>
        }
      />

      {!labId ? (
        <div ref={fillRef} className="bk-fill">
        <Table
          rowKey="key"
          size="middle"
          dataSource={matrix}
          pagination={false}
          scroll={{ x: 'max-content', y: fillY }}
          locale={{ emptyText: <Empty description={t('cls.noGradesYet')} /> }}
          columns={[
            { title: t('cls.studentId'), dataIndex: 'mssv', width: 120, fixed: 'left' },
            { title: t('lab3.roster.fullName'), dataIndex: 'full_name', width: 220 },
            { title: t('lab3.common.group'), dataIndex: 'group_no', width: 70, align: 'center', render: (v) => v ?? '—' },
            ...labs.map((l) => ({
              title: (
                <Button type="link" size="small" style={{ padding: 0, fontWeight: 600 }} disabled={!lastByLab[l.id]} onClick={() => onLabChange(l.id)}>
                  {l.code}
                </Button>
              ),
              key: l.id,
              dataIndex: l.id,
              width: 90,
              align: 'right',
              render: (v) => (lastByLab[l.id] ? fmt(v, lang) : <span style={{ color: '#CBD5E1' }}>—</span>),
            })),
          ]}
        />
        </div>
      ) : selectedSession ? (
        <GradingTab key={selectedSession.id} fixedSessionId={selectedSession.id} />
      ) : (
        <Empty description={t('cls.labNotRunYet')} style={{ padding: 32 }} />
      )}
    </div>
  )
}
