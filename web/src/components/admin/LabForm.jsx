import { useEffect } from 'react'
import { Modal, Form, Input, InputNumber, Switch, Typography, message } from 'antd'
import MarkdownEditor from './MarkdownEditor'
import { createLab, updateLab } from '../../services/labV3Api'
import { FORM_MODAL_PROPS, FORM_ROW } from './formLayout'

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
const RUBRIC_LABEL = { pre_quiz: 'Pre-lab quiz', practice: 'Practice', post_quiz: 'Post-lab quiz', report: 'Group report' }

export default function LabForm({ open, lab, onClose, onSaved }) {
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
          pre_quiz_pass_threshold: lab.pre_quiz_pass_threshold ?? 60,
          max_quiz_attempts: lab.max_quiz_attempts ?? 3,
          quiz_pre_count: lab.quiz_pre_count ?? 10,
          quiz_post_count: lab.quiz_post_count ?? 10,
          rubric: { ...DEFAULT_RUBRIC, ...(lab.rubric || {}) },
          is_published: !!lab.is_published,
        })
      } else {
        form.setFieldsValue({
          order_index: 0,
          pre_quiz_pass_threshold: 60,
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
      message.error(`Score weights must add up to 100% (now ${sum}%)`)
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
    message.success(isEdit ? 'Lab updated' : 'Lab created')
    onSaved?.(data)
  }

  return (
    <Modal
      {...FORM_MODAL_PROPS}
      open={open}
      title={isEdit ? `Edit lab ${lab.code}` : 'Create lab'}
      onCancel={onClose}
      onOk={handleOk}
      okText="Save"
      cancelText="Cancel"
      width={900}
    >
      <Form form={form} layout="vertical" requiredMark={false}>
        <div style={FORM_ROW}>
          <Form.Item name="code" label="Code" rules={[{ required: true, message: 'Required' }]} style={{ width: 150 }}>
            <Input placeholder="LAB-05" />
          </Form.Item>
          <Form.Item name="title" label="Title" rules={[{ required: true, message: 'Required' }]} style={{ flex: 1, minWidth: 260 }}>
            <Input />
          </Form.Item>
          <Form.Item name="order_index" label="Order" style={{ width: 90 }}>
            <InputNumber min={0} style={{ width: '100%' }} />
          </Form.Item>
        </div>
        <Form.Item name="description" label="Description">
          <MarkdownEditor height={220} />
        </Form.Item>
        <div style={FORM_ROW}>
          <Form.Item name="pre_quiz_pass_threshold" label="Pre-lab pass mark (%)" rules={[{ required: true }]}>
            <InputNumber min={0} max={100} style={{ width: 150 }} />
          </Form.Item>
          <Form.Item name="max_quiz_attempts" label="Max quiz attempts" rules={[{ required: true }]}>
            <InputNumber min={1} max={20} style={{ width: 150 }} />
          </Form.Item>
          <Form.Item name="quiz_pre_count" label="Pre-lab questions per attempt" rules={[{ required: true }]}
            tooltip="The tablet draws this many random questions from the Question Bank">
            <InputNumber min={1} max={50} style={{ width: 150 }} />
          </Form.Item>
          <Form.Item name="quiz_post_count" label="Post-lab questions per attempt" rules={[{ required: true }]}>
            <InputNumber min={1} max={50} style={{ width: 150 }} />
          </Form.Item>
        </div>
        <Form.Item
          label="Score weights"
          required
          tooltip="How the lab score is made up. The four parts must add up to 100%."
          help={
            <Typography.Text type={rubricSum === 100 ? 'secondary' : 'danger'}>
              Total {rubricSum}% (must be 100%)
            </Typography.Text>
          }
        >
          <div style={FORM_ROW}>
            {RUBRIC_KEYS.map((k) => (
              <Form.Item key={k} name={['rubric', k]} label={RUBRIC_LABEL[k]} rules={[{ required: true }]} style={{ marginBottom: 0 }}>
                <InputNumber min={0} max={100} suffix="%" style={{ width: 150 }} />
              </Form.Item>
            ))}
          </div>
        </Form.Item>
        <Form.Item name="is_published" label="Published" valuePropName="checked" style={{ marginBottom: 0 }}>
          <Switch />
        </Form.Item>
      </Form>
    </Modal>
  )
}
