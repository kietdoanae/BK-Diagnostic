import { useEffect, useState } from 'react'
import { Tabs, Row, Col } from 'antd'
import {
  ReadOutlined,
  FileDoneOutlined,
  TeamOutlined,
  ExperimentOutlined,
  PlayCircleOutlined,
  UserOutlined,
  DatabaseOutlined,
} from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import AppLayout from '../components/AppLayout'
import LabsAdminTab from './admin/LabsAdminTab'
import ClassesTab from './teach/ClassesTab'
import SessionsTab from './teach/SessionsTab'
import GradingTab from './teach/GradingTab'
import QuestionBankTab from './teach/QuestionBankTab'
import { useAuth } from '../hooks/useAuth'
import { useSearchParams } from 'react-router-dom'
import { PageHero, StatTile } from '../components/shell/ShellParts'
import { listLabs, listClasses, listSessions } from '../services/labV3Api'

/**
 * Hero stats — số liệu tổng quan ở đầu trang
 * Mục đích: cho giảng viên thấy ngay quy mô đang quản lý.
 */
function TeachStatsHero({ profile, onJump }) {
  const { t } = useTranslation()
  const [stats, setStats] = useState({
    labs: null,
    classes: null,
    students: null,
    openSessions: null,
  })

  useEffect(() => {
    let cancelled = false
    async function load() {
      const [labsRes, classesRes, sessionsRes] = await Promise.all([
        listLabs(),
        listClasses(),
        listSessions({ status: 'OPEN' }),
      ])
      if (cancelled) return
      const classes = classesRes.data || []
      setStats({
        labs:         labsRes.data?.length ?? 0,
        classes:      classes.length,
        students:     classes.reduce((acc, c) => acc + (c.class_students?.[0]?.count || 0), 0),
        openSessions: sessionsRes.data?.length ?? 0,
      })
    }
    load()
    return () => { cancelled = true }
  }, [])

  const items = [
    { label: t('lab3.stats.classes'),      value: stats.classes,      icon: <TeamOutlined />,       tab: 'classes' },
    { label: t('lab3.stats.students'),     value: stats.students,     icon: <UserOutlined />,       tab: 'classes' },
    { label: t('teach.stats.labs'),        value: stats.labs,         icon: <ExperimentOutlined />, tab: 'labs' },
    { label: t('lab3.stats.openSessions'), value: stats.openSessions, icon: <PlayCircleOutlined />, tab: 'sessions' },
  ]

  return (
    <PageHero
      eyebrow={<>{t('teach.instructorRole')} · <span style={{ fontWeight: 600 }}>{profile?.full_name || profile?.username || 'Instructor'}</span></>}
      title={t('teach.title')}
      subtitle={t('teach.subtitle')}
      icon={<ReadOutlined />}
    >
      <Row gutter={[12, 12]}>
        {items.map((it) => (
          <Col xs={12} md={6} key={it.label}>
            <StatTile variant="dark" icon={it.icon} label={it.label} value={it.value} onClick={() => onJump(it.tab)} />
          </Col>
        ))}
      </Row>
    </PageHero>
  )
}

const TAB_KEYS = ['classes', 'labs', 'qbank', 'sessions', 'grading']

export default function TeachPage() {
  const { profile } = useAuth()
  const { t } = useTranslation()
  const [params] = useSearchParams()
  const [activeKey, setActiveKey] = useState(() => (TAB_KEYS.includes(params.get('tab')) ? params.get('tab') : 'classes'))
  const [gradingSessionId, setGradingSessionId] = useState(null)

  function goGrading(sessionId) {
    setGradingSessionId(sessionId)
    setActiveKey('grading')
  }

  const items = [
    {
      key: 'classes',
      icon: <TeamOutlined />,
      label: t('lab3.tab.classes'),
      children: <ClassesTab />,
    },
    {
      key: 'labs',
      icon: <ReadOutlined />,
      label: t('lab3.tab.labs'),
      children: <LabsAdminTab />,
    },
    {
      key: 'qbank',
      icon: <DatabaseOutlined />,
      label: t('qbank.tab'),
      children: <QuestionBankTab />,
    },
    {
      key: 'sessions',
      icon: <PlayCircleOutlined />,
      label: t('lab3.tab.sessions'),
      children: <SessionsTab onGoGrading={goGrading} />,
    },
    {
      key: 'grading',
      icon: <FileDoneOutlined />,
      label: t('lab3.tab.grading'),
      children: <GradingTab initialSessionId={gradingSessionId} />,
    },
  ]

  return (
    <AppLayout>
      <div style={{ maxWidth: 1400, margin: '0 auto', width: '100%' }}>
        <TeachStatsHero profile={profile} onJump={setActiveKey} />
        <Tabs
          className="bk-page-tabs"
          activeKey={activeKey}
          onChange={setActiveKey}
          items={items}
        />
      </div>
    </AppLayout>
  )
}
