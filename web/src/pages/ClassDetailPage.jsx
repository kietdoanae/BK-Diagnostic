import { useCallback, useEffect, useState } from 'react'
import { useParams, useNavigate, useSearchParams } from 'react-router-dom'
import { Tabs, Button, Dropdown, Modal, Spin, Result, message } from 'antd'
import { ArrowLeftOutlined, EditOutlined, DeleteOutlined, MoreOutlined, TeamOutlined } from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import AppLayout from '../components/AppLayout'
import { PageHero } from '../components/shell/ShellParts'
import { getClass, deleteClass } from '../services/labV3Api'
import { ClassFormModal } from './ClassesPage'
import RosterPanel from '../components/teach/RosterPanel'
import ClassLabsPanel from '../components/teach/ClassLabsPanel'
import ClassGradesPanel from '../components/teach/ClassGradesPanel'

const TABS = ['students', 'labs', 'grades']

/** /classes/:id — Students · Labs · Grades of one class. */
export default function ClassDetailPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [params, setParams] = useSearchParams()
  const { t } = useTranslation()
  const [cls, setCls] = useState(undefined)
  const [editOpen, setEditOpen] = useState(false)

  const tab = TABS.includes(params.get('tab')) ? params.get('tab') : 'students'
  const labId = params.get('lab')

  const reload = useCallback(async () => {
    const { data, error } = await getClass(id)
    if (error && error.code !== 'PGRST116') message.error(error.message)
    setCls(data || null)
  }, [id])

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    reload()
  }, [reload])

  function go(nextTab, nextLab) {
    const p = new URLSearchParams()
    if (nextTab !== 'students') p.set('tab', nextTab)
    if (nextLab) p.set('lab', nextLab)
    setParams(p, { replace: true })
  }

  function confirmDelete() {
    Modal.confirm({
      title: t('lab3.class.deleteConfirm'),
      okText: t('common.delete'),
      okButtonProps: { danger: true },
      cancelText: t('common.cancel'),
      onOk: async () => {
        const { error } = await deleteClass(id)
        if (error) { message.error(error.message); return }
        message.success(t('lab3.class.deleted'))
        navigate('/classes')
      },
    })
  }

  if (cls === undefined) return <AppLayout><div style={{ padding: 80, textAlign: 'center' }}><Spin /></div></AppLayout>
  if (cls === null) {
    return (
      <AppLayout>
        <Result status="404" title={t('cls.notFound')}
          extra={<Button type="primary" onClick={() => navigate('/classes')}>{t('cls.backToClasses')}</Button>} />
      </AppLayout>
    )
  }

  const students = cls.class_students?.[0]?.count ?? 0
  const subtitle = [cls.semester, t('cls.nStudents', { count: students }), t('overview.groupsFmt', { count: cls.group_count })]
    .filter(Boolean).join(' · ')

  return (
    <AppLayout>
      <div style={{ maxWidth: 1200, margin: '0 auto', width: '100%' }}>
        <Button type="link" icon={<ArrowLeftOutlined />} style={{ paddingInline: 0, marginBottom: 6 }} onClick={() => navigate('/classes')}>
          {t('cls.title')}
        </Button>
        <PageHero
          icon={<TeamOutlined />}
          title={<><span className="bk-tile-code" style={{ fontSize: 14, marginRight: 10 }}>{cls.code}</span>{cls.name}</>}
          subtitle={subtitle}
          extra={(
            <Dropdown
              trigger={['click']}
              menu={{
                items: [
                  { key: 'edit', icon: <EditOutlined />, label: t('cls.editClass') },
                  { key: 'delete', icon: <DeleteOutlined />, label: t('cls.deleteClass'), danger: true },
                ],
                onClick: ({ key }) => (key === 'edit' ? setEditOpen(true) : confirmDelete()),
              }}
            >
              <Button icon={<MoreOutlined />} />
            </Dropdown>
          )}
        />
        <div className="bk-card" style={{ padding: '4px 20px 20px' }}>
          <Tabs
            activeKey={tab}
            onChange={(k) => go(k, null)}
            items={[
              { key: 'students', label: t('cls.tab.students'), children: <RosterPanel classRow={cls} onChanged={reload} /> },
              { key: 'labs', label: t('cls.tab.labs'), children: <ClassLabsPanel classRow={cls} onGrade={(lab) => go('grades', lab)} /> },
              { key: 'grades', label: t('cls.tab.grades'), children: <ClassGradesPanel classRow={cls} labId={labId} onLabChange={(lab) => go('grades', lab)} /> },
            ]}
          />
        </div>
      </div>
      <ClassFormModal open={editOpen} classRow={cls} onClose={() => setEditOpen(false)} onSaved={() => { setEditOpen(false); reload() }} />
    </AppLayout>
  )
}
