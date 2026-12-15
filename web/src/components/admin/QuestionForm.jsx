import { useEffect } from 'react'
import {
  Modal,
  Form,
  Input,
  InputNumber,
  Select,
  Radio,
  Button,
  Typography,
  message,
} from 'antd'
import { PlusOutlined, MinusCircleOutlined } from '@ant-design/icons'
import { useTranslation } from 'react-i18next'
import { createQuestion, updateQuestion } from '../../services/labV3Api'
import { FORM_MODAL_PROPS, FORM_ROW, QUESTION_TYPE_LABEL } from './formLayout'

const { Text } = Typography

const QUESTION_TYPES = Object.entries(QUESTION_TYPE_LABEL).map(([value, label]) => ({ value, label }))

// Lab v3: quiz (pre/post) chấm tự động → chỉ trắc nghiệm; báo cáo nhóm → tự luận / ảnh
const TYPES_BY_PHASE = {
  pre_lab: ['multiple_choice'],
  post_lab: ['multiple_choice'],
  report: ['free_text', 'image_upload'],
}

export default function QuestionForm({
  open,
  labId,
  phase,
  question,
  nextOrder,
  onClose,
  onSaved,
}) {
  const { t } = useTranslation()
  const [form] = Form.useForm()
  const isEdit = !!question
  const allowed = TYPES_BY_PHASE[phase] || TYPES_BY_PHASE.pre_lab
  const defaultType = allowed[0]
  const qType = Form.useWatch('question_type', form) ?? defaultType
  const optKeys = (Form.useWatch('options', form) || []).map((o) => o?.key).filter(Boolean)
  // Keep a legacy type selectable when editing an old question
  const typeOptions = QUESTION_TYPES.filter(
    (o) => allowed.includes(o.value) || o.value === question?.question_type
  )
  const phaseLabel = t(`lab3.phase.${phase}`)

  useEffect(() => {
    if (open) {
      form.resetFields()
      if (question) {
        const optsObj = question.options || {}
        const opts = Object.entries(optsObj).map(([k, v]) => ({ key: k, text: v }))
        form.setFieldsValue({
          question_order: question.question_order,
          question_type: question.question_type,
          question_text: question.question_text,
          options: opts.length ? opts : [{ key: 'A', text: '' }],
          correct_answer: question.correct_answer || '',
          points: question.points ?? 1,
          hint: question.hint || '',
        })
      } else {
        form.setFieldsValue({
          question_order: nextOrder,
          question_type: defaultType,
          options: [
            { key: 'A', text: '' },
            { key: 'B', text: '' },
          ],
          points: 1,
        })
      }
    }
  }, [open, question, nextOrder, form, defaultType])

  async function handleOk() {
    const values = await form.validateFields()
    const payload = {
      lab_id: labId,
      phase,
      question_order: values.question_order,
      question_type: values.question_type,
      question_text: values.question_text,
      points: values.points,
      hint: values.hint || null,
      options: null,
      correct_answer: null,
    }
    if (values.question_type === 'multiple_choice') {
      const optsObj = {}
      for (const o of values.options || []) {
        if (o.key && o.text) optsObj[o.key] = o.text
      }
      payload.options = optsObj
      payload.correct_answer = values.correct_answer || null
    }
    const { data, error } = isEdit
      ? await updateQuestion(question.id, payload)
      : await createQuestion(payload)
    if (error) {
      message.error(error.message)
      return
    }
    message.success(isEdit ? 'Question updated' : 'Question created')
    onSaved?.(data)
  }

  return (
    <Modal
      open={open}
      title={
        isEdit
          ? `Edit question #${question.question_order} · ${phaseLabel}`
          : `Add question · ${phaseLabel}`
      }
      onCancel={onClose}
      onOk={handleOk}
      okText="Save"
      cancelText="Cancel"
      width={760}
      {...FORM_MODAL_PROPS}
    >
      <Form form={form} layout="vertical" requiredMark={false}>
        <div style={FORM_ROW}>
          <Form.Item name="question_order" label="Order" rules={[{ required: true }]}>
            <InputNumber min={1} style={{ width: 100 }} />
          </Form.Item>
          <Form.Item name="question_type" label="Type" rules={[{ required: true }]}>
            <Select
              style={{ width: 220 }}
              options={typeOptions}
            />
          </Form.Item>
          <Form.Item name="points" label="Points" rules={[{ required: true }]}>
            <InputNumber min={1} style={{ width: 80 }} />
          </Form.Item>
        </div>

        <Form.Item
          name="question_text"
          label="Question"
          rules={[{ required: true, message: 'Required' }]}
        >
          <Input.TextArea autoSize={{ minRows: 2, maxRows: 5 }} />
        </Form.Item>

        {qType === 'multiple_choice' && (
          <>
            <Text strong>Options</Text>
            <Form.List name="options">
              {(fields, { add, remove }) => (
                <div style={{ marginTop: 8 }}>
                  {fields.map((field) => (
                    <div key={field.key} style={{ display: 'flex', gap: 8, marginBottom: 8 }}>
                      <Form.Item
                        name={[field.name, 'key']}
                        rules={[{ required: true, message: 'Key' }]}
                        style={{ width: 64, marginBottom: 0 }}
                      >
                        <Input placeholder="A" maxLength={4} />
                      </Form.Item>
                      <Form.Item
                        name={[field.name, 'text']}
                        rules={[{ required: true, message: 'Required' }]}
                        style={{ flex: 1, marginBottom: 0 }}
                      >
                        <Input placeholder="Option text" />
                      </Form.Item>
                      <Button
                        type="text"
                        danger
                        icon={<MinusCircleOutlined />}
                        onClick={() => remove(field.name)}
                      />
                    </div>
                  ))}
                  <Button
                    block
                    icon={<PlusOutlined />}
                    onClick={() => add({ key: '', text: '' })}
                  >
                    Add option
                  </Button>
                </div>
              )}
            </Form.List>
            <Form.Item
              name="correct_answer"
              label="Correct answer"
              rules={[{ required: true, message: 'Required' }]}
              style={{ marginTop: 12 }}
            >
              <Radio.Group optionType="button" buttonStyle="solid" options={optKeys} />
            </Form.Item>
          </>
        )}

        <Form.Item name="hint" label="Explanation (optional)" style={{ marginBottom: 0 }}>
          <Input.TextArea autoSize={{ minRows: 1, maxRows: 3 }} />
        </Form.Item>
      </Form>
    </Modal>
  )
}
