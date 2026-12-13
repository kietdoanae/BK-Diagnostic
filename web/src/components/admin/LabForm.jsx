import { useEffect } from 'react'
import { Modal, Form, Input, InputNumber, Switch, Space, Typography, message } from 'antd'
import { useTranslation } from 'react-i18next'
import MarkdownEditor from './MarkdownEditor'
import { createLab, updateLab } from '../../services/labV3Api'

/**
 * Modal form for creating/editing a Lab.
 * Props:
 *   open      — boolean
 *   lab       — existing lab object (for edit) or null (for create)
 *   onClose() — close without saving
 *   onSaved(lab) — called after successful create/update with the saved row
 */
const DEFAULT_RUBRIC = { pre_quiz: 20, practice: 40, post_quiz: 25, report: 15 }
const RUBRIC_KEYS = ['pre_quiz', 'practice', 'post_quiz', 'report']

export default function LabForm({ open, lab, onClose, onSaved }) {
  const { t } = useTranslation()
  const [form] = Form.useForm()
  const isEdit = !!lab
  const rubricWatch = Form.useWatch('rubric', form)
  const rubricSum = RUBRIC_KEYS.reduce((acc, k) => acc + (Number(rubricWatch?.[k]) || 0), 0)

  useEffect(() => {
    if (open) {
      form.resetFields()
      if (lab) {
        form.setFieldsValue({
          code: lab.code,
          title: lab.title,
          description: lab.description || '',
          order_index: lab.order_index ?? 0,
          pre_quiz_pass_threshold: lab.pre_quiz_pass_threshold ?? 70,
          max_quiz_attempts: lab.max_quiz_attempts ?? 3,
          quiz_pre_count: lab.quiz_pre_count ?? 10,
          quiz_post_count: lab.quiz_post_count ?? 10,
          rubric: { ...DEFAULT_RUBRIC, ...(lab.rubric || {}) },
          is_published: !!lab.is_published,
        })
      } else {
        form.setFieldsValue({
          order_index: 0,
          pre_quiz_pass_threshold: 70,
          max_quiz_attempts: 3,
          quiz_pre_count: 10,
          quiz_post_count: 10,
          rubric: { ...DEFAULT_RUBRIC },
          is_published: false,
        })
      }
    }
  }, [open, lab, form])

  async function handleOk() {
    const values = await form.validateFields()
    const sum = RUBRIC_KEYS.reduce((acc, k) => acc + (Number(values.rubric?.[k]) || 0), 0)
    if (sum !== 100) {
      message.error(t('lab3.rubric.sumError', { sum }))
      return
    }
    values.rubric = Object.fromEntries(RUBRIC_KEYS.map((k) => [k, Number(values.rubric[k]) || 0]))
    const { data, error } = isEdit
      ? await updateLab(lab.id, values)
      : await createLab(values)
    if (error) {
      message.error(error.message)
      return
    }
    message.success(isEdit ? 'Đã cập nhật lab' : 'Đã tạo lab')
    onSaved?.(data)
  }

  return (
    <Modal
      open={open}
      title={isEdit ? `Chỉnh sửa lab: ${lab.code}` : 'Tạo lab mới'}
      onCancel={onClose}
      onOk={handleOk}
      okText="Lưu"
      cancelText="Hủy"
      width={760}
      destroyOnClose
    >
      <Form form={form} layout="vertical">
        <Form.Item
          name="code"
          label="Mã lab"
          rules={[{ required: true, message: 'Bắt buộc' }]}
        >
          <Input placeholder="LAB-01-CAN-OBD2" />
        </Form.Item>
        <Form.Item
          name="title"
          label="Tiêu đề"
          rules={[{ required: true, message: 'Bắt buộc' }]}
        >
          <Input placeholder="CAN BUS & OBD2 Fundamentals" />
        </Form.Item>
        <Form.Item name="description" label="Mô tả (markdown)">
          <MarkdownEditor height={200} />
        </Form.Item>
        <Form.Item name="order_index" label="Thứ tự hiển thị">
          <InputNumber min={0} style={{ width: 140 }} />
        </Form.Item>
        <Form.Item
          name="pre_quiz_pass_threshold"
          label="Ngưỡng đậu pre-quiz (%)"
          rules={[{ required: true }]}
        >
          <InputNumber min={0} max={100} style={{ width: 140 }} />
        </Form.Item>
        <Form.Item
          name="max_quiz_attempts"
          label={t('lab3.rubric.maxAttempts')}
          rules={[{ required: true }]}
        >
          <InputNumber min={1} max={20} style={{ width: 140 }} />
        </Form.Item>
        <Form.Item label={t('qbank.drawCount')} extra={t('qbank.drawCountHelp')} style={{ marginBottom: 12 }}>
          <Space size="large">
            <Form.Item name="quiz_pre_count" label={t('qbank.phase.pre')} rules={[{ required: true }]} noStyle={false} style={{ marginBottom: 0 }}>
              <InputNumber min={1} max={50} style={{ width: 120 }} />
            </Form.Item>
            <Form.Item name="quiz_post_count" label={t('qbank.phase.post')} rules={[{ required: true }]} style={{ marginBottom: 0 }}>
              <InputNumber min={1} max={50} style={{ width: 120 }} />
            </Form.Item>
          </Space>
        </Form.Item>
        <Form.Item
          label={t('lab3.rubric.title')}
          required
          help={
            <Typography.Text type={rubricSum === 100 ? 'secondary' : 'danger'}>
              {t('lab3.rubric.sumFmt', { sum: rubricSum })}
            </Typography.Text>
          }
        >
          <Space wrap>
            {RUBRIC_KEYS.map((k) => (
              <Form.Item key={k} name={['rubric', k]} label={t(`lab3.rubric.${k}`)} rules={[{ required: true }]} style={{ marginBottom: 0 }}>
                <InputNumber min={0} max={100} addonAfter="%" style={{ width: 120 }} />
              </Form.Item>
            ))}
          </Space>
        </Form.Item>
        <Form.Item name="is_published" label="Đã publish?" valuePropName="checked">
          <Switch />
        </Form.Item>
      </Form>
    </Modal>
  )
}
