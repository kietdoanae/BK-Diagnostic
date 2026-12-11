import { useEffect, useState } from 'react'
import { Tabs, Card, Typography, Space, Statistic, Row, Col } from 'antd'
import {
  ReadOutlined,
  FileDoneOutlined,
  TeamOutlined,
  ExperimentOutlined,
  PlayCircleOutlined,
  UserOutlined,
} from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import AppLayout from '../components/AppLayout'
import LabsAdminTab from './admin/LabsAdminTab'
import ClassesTab from './teach/ClassesTab'
import SessionsTab from './teach/SessionsTab'
import GradingTab from './teach/GradingTab'
import { useAuth } from '../hooks/useAuth'
import { listLabs, listClasses, listSessions } from '../services/labV3Api'

const { Title, Text } = Typography

/**
 * Hero stats — số liệu tổng quan ở đầu trang
 * Mục đích: cho giảng viên thấy ngay quy mô đang quản lý.
 */
function TeachStatsHero({ profile }) {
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
    { label: t('lab3.stats.classes'),      value: stats.classes,      icon: <TeamOutlined /> },
    { label: t('lab3.stats.students'),     value: stats.students,     icon: <UserOutlined /> },
    { label: t('teach.stats.labs'),        value: stats.labs,         icon: <ExperimentOutlined /> },
    { label: t('lab3.stats.openSessions'), value: stats.openSessions, icon: <PlayCircleOutlined /> },
  ]

  return (
    <Card
      style={{
        background: 'linear-gradient(135deg, #0A1E6E 0%, #1565C0 50%, #1E88E5 100%)',
        border: 'none',
        borderRadius: 20,
        marginBottom: 24,
      }}
      styles={{ body: { padding: '24px 28px' } }}
    >
      <Space direction="vertical" size={4} style={{ marginBottom: 18 }}>
        <Text style={{ color: 'rgba(255,255,255,0.65)', fontSize: 12, letterSpacing: 1 }}>
          {t('teach.instructorRole')} ·{' '}
          <span style={{ fontWeight: 600 }}>
            {profile?.full_name || profile?.username || 'Instructor'}
          </span>
        </Text>
        <Title level={2} style={{ color: 'white', margin: 0, fontWeight: 800 }}>
          {t('teach.title')}
        </Title>
        <Text style={{ color: 'rgba(255,255,255,0.78)' }}>
          {t('teach.subtitle')}
        </Text>
      </Space>

      <Row gutter={[16, 16]}>
        {items.map((it) => (
          <Col xs={12} sm={12} md={6} key={it.label}>
            <div
              style={{
                background: 'rgba(255,255,255,0.10)',
                border: '1px solid rgba(255,255,255,0.18)',
                borderRadius: 14,
                padding: '14px 16px',
                backdropFilter: 'blur(8px)',
              }}
            >
              <Space size={10} style={{ width: '100%' }}>
                <div
                  style={{
                    width: 38,
                    height: 38,
                    borderRadius: 10,
                    background: 'rgba(255,255,255,0.18)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    color: 'white',
                    fontSize: 18,
                  }}
                >
                  {it.icon}
                </div>
                <div>
                  <div style={{ color: 'rgba(255,255,255,0.65)', fontSize: 11, letterSpacing: 0.5 }}>
                    {it.label.toUpperCase()}
                  </div>
                  <div style={{ color: 'white', fontSize: 22, fontWeight: 800, lineHeight: 1.1 }}>
                    {it.value === null ? '…' : it.value}
                  </div>
                </div>
              </Space>
            </div>
          </Col>
        ))}
      </Row>
    </Card>
  )
}

export default function TeachPage() {
  const { profile } = useAuth()
  const { t } = useTranslation()
  const [activeKey, setActiveKey] = useState('classes')
  const [gradingSessionId, setGradingSessionId] = useState(null)

  function goGrading(sessionId) {
    setGradingSessionId(sessionId)
    setActiveKey('grading')
  }

  const items = [
    {
      key: 'classes',
      label: <Space><TeamOutlined /> {t('lab3.tab.classes')}</Space>,
      children: <ClassesTab />,
    },
    {
      key: 'labs',
      label: <Space><ReadOutlined /> {t('lab3.tab.labs')}</Space>,
      children: <LabsAdminTab />,
    },
    {
      key: 'sessions',
      label: <Space><PlayCircleOutlined /> {t('lab3.tab.sessions')}</Space>,
      children: <SessionsTab onGoGrading={goGrading} />,
    },
    {
      key: 'grading',
      label: <Space><FileDoneOutlined /> {t('lab3.tab.grading')}</Space>,
      children: <GradingTab initialSessionId={gradingSessionId} />,
    },
  ]

  return (
    <AppLayout>
      <div style={{ maxWidth: 1400, margin: '0 auto', padding: '20px 24px' }}>
        <TeachStatsHero profile={profile} />
        <Tabs
          activeKey={activeKey}
          onChange={setActiveKey}
          items={items}
          size="large"
          tabBarStyle={{
            marginBottom: 16,
            paddingLeft: 4,
          }}
        />
      </div>
    </AppLayout>
  )
}
