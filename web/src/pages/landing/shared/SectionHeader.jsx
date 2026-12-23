/**
 * Tiêu đề mục: một dòng tiêu đề và đoạn mô tả ngắn, canh trái.
 * eyebrow vẫn nhận để không phải sửa nơi gọi, nhưng không hiển thị.
 *
 * @param title Tiêu đề mục
 * @param sub   Mô tả ngắn (không bắt buộc)
 */
// eslint-disable-next-line no-unused-vars
export default function SectionHeader({ eyebrow, title, sub, align = 'left' }) {
  return (
    <div style={{ textAlign: align, marginBottom: 32, maxWidth: 760, marginLeft: align === 'center' ? 'auto' : 0, marginRight: align === 'center' ? 'auto' : 0 }}>
      <h2 style={{
        fontSize: 'clamp(24px, 3.2vw, 32px)',
        fontWeight: 700,
        margin: '0 0 10px',
        color: 'var(--ink-900)',
        letterSpacing: '-0.01em',
        lineHeight: 1.25,
      }}>
        {title}
      </h2>
      {sub && (
        <p style={{ fontSize: 16, lineHeight: 1.7, color: 'var(--ink-500)', margin: 0 }}>
          {sub}
        </p>
      )}
    </div>
  )
}
