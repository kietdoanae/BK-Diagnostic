import { useState } from 'react'
import { Modal, Form, Input, message } from 'antd'
import { useTranslation } from 'react-i18next'
import { supabase } from '../services/supabase'

export default function UpdateMSSVModal({ open, onSuccess }) {
  const { t } = useTranslation()
  const [form] = Form.useForm()
  const [loading, setLoading] = useState(false)

  async function handleSubmit() {
    try {
      const values = await form.validateFields()
      setLoading(true)
      const { error } = await supabase.rpc('update_profile_fields', {
        p_mssv: values.mssv,
        p_full_name: values.full_name || ''
      })
      if (error) {
        message.error(t('mssvModal.errorFmt', { msg: error.message }))
        return
      }
      message.success(t('mssvModal.success'))
      form.resetFields()
      onSuccess?.()
    } catch (_err) {
      // form validation error
    } finally {
      setLoading(false)
    }
  }

  return (
    <Modal
      open={open}
      title={t('mssvModal.title')}
      okText={t('mssvModal.ok')}
      cancelButtonProps={{ style: { display: 'none' } }}
      closable={false}
      maskClosable={false}
      confirmLoading={loading}
      onOk={handleSubmit}
    >
      <p style={{ marginBottom: 16, color: '#6B7280' }}>
        {t('mssvModal.intro')} <strong>{t('mssvModal.introStrong')}</strong>
      </p>
      <Form form={form} layout="vertical">
        <Form.Item
          name="mssv"
          label={t('mssvModal.label')}
          rules={[
            { required: true, message: t('mssvModal.required') },
            { pattern: /^\d{7,8}$/, message: t('mssvModal.pattern') }
          ]}
        >
          <Input placeholder={t('mssvModal.idPlaceholder')} maxLength={8} />
        </Form.Item>
        <Form.Item
          name="full_name"
          label={t('mssvModal.fullName')}
        >
          <Input placeholder={t('mssvModal.fullNamePlaceholder')} />
        </Form.Item>
      </Form>
    </Modal>
  )
}
