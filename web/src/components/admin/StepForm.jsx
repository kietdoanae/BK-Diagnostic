import { useEffect } from 'react'
import { Modal, Form, Input, InputNumber, Select, message } from 'antd'
import MarkdownEditor from './MarkdownEditor'
import { createStep, updateStep } from '../../services/labV3Api'
import { FORM_MODAL_PROPS, FORM_ROW, EVIDENCE_TYPES } from './formLayout'

export default function StepForm({ open, labId, step, nextOrder, onClose, onSaved }) {
  const [form] = Form.useForm()
  const isEdit = !!step

  useEffect(() => {
    if (open) {
      form.resetFields()
      if (step) {
        form.setFieldsValue({
          step_order: step.step_order,
          title: step.title,
          instruction: step.instruction,
          evidence_type: step.evidence_type,
          required_count: step.required_count ?? 0,
          hint: step.hint || '',
        })
      } else {
        form.setFieldsValue({
          step_order: nextOrder,
          evidence_type: 'raw_frames',
          required_count: 0,
        })
      }
    }
  }, [open, step, nextOrder, form])

  async function handleOk() {
    const values = await form.validateFields()
    const payload = { ...values, lab_id: labId }
    const { data, error } = isEdit
      ? await updateStep(step.id, values)
      : await createStep(payload)
    if (error) {
      message.error(error.message)
      return
    }
    message.success(isEdit ? 'Step updated' : 'Step created')
    onSaved?.(data)
  }

  return (
    <Modal
      {...FORM_MODAL_PROPS}
      open={open}
      title={isEdit ? `Edit step #${step.step_order}` : 'Add step'}
      onCancel={onClose}
      onOk={handleOk}
      okText="Save"
      cancelText="Cancel"
      width={900}
    >
      <Form form={form} layout="vertical" requiredMark={false}>
        <div style={FORM_ROW}>
          <Form.Item name="step_order" label="Order" rules={[{ required: true }]} style={{ width: 90 }}
            tooltip="You can also drag steps in the list to reorder them">
            <InputNumber min={1} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="title" label="Title" rules={[{ required: true, message: 'Required' }]} style={{ flex: 1 }}>
            <Input />
          </Form.Item>
        </div>
        <Form.Item name="instruction" label="Instructions" rules={[{ required: true, message: 'Required' }]}>
          <MarkdownEditor height={260} />
        </Form.Item>
        <div style={FORM_ROW}>
          <Form.Item name="evidence_type" label="Evidence" rules={[{ required: true }]} style={{ flex: 1 }}>
            <Select options={EVIDENCE_TYPES} />
          </Form.Item>
          <Form.Item name="required_count" label="Minimum count" style={{ width: 150 }}
            tooltip="Raw Monitor: minimum frames. Active Test or screenshot: minimum times. Use 0 for None.">
            <InputNumber min={0} style={{ width: '100%' }} />
          </Form.Item>
        </div>
        <Form.Item name="hint" label="Hint (optional)" style={{ marginBottom: 0 }}>
          <Input.TextArea autoSize={{ minRows: 1, maxRows: 3 }} />
        </Form.Item>
      </Form>
    </Modal>
  )
}
