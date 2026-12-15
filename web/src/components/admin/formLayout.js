// Shared layout for the lab-editing modals: the body scrolls inside the dialog so the title and
// the Save / Cancel buttons stay on screen, and short fields sit side by side.
export const FORM_MODAL_PROPS = {
  centered: true,
  destroyOnHidden: true,
  styles: { body: { maxHeight: 'calc(100vh - 190px)', overflowY: 'auto', overflowX: 'hidden', paddingRight: 6 } },
}

export const FORM_ROW = { display: 'flex', gap: 12, flexWrap: 'wrap', alignItems: 'flex-start' }

export const EVIDENCE_TYPES = [
  { value: 'raw_frames', label: 'Raw Monitor snapshot (CSV)' },
  { value: 'active_test', label: 'Active Test commands' },
  { value: 'screenshot', label: 'Screenshot in the app' },
  { value: 'none', label: 'None, tap “Done”' },
]

export const QUESTION_TYPE_LABEL = {
  multiple_choice: 'Single choice',
  free_text: 'Free text',
  image_upload: 'Image upload',
}
