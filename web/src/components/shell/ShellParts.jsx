/**
 * Building blocks for pages rendered inside <AppLayout>: page hero, stat tile, card.
 * Styles live in src/styles/app-shell.css (imported by AppLayout).
 */
import { Skeleton } from 'antd'

/**
 * Compact page header: small icon, title, one-line subtitle, actions on the right.
 * (Replaces the old navy hero box — kept the same props so every page switches at once.)
 * `eyebrow` is accepted for compatibility but no longer shown; `children` renders below.
 */
// eslint-disable-next-line no-unused-vars
export function PageHero({ eyebrow, title, subtitle, icon, extra, children }) {
  return (
    <section className="bk-pagehead">
      <div className="bk-pagehead-row">
        <div style={{ display: 'flex', gap: 12, alignItems: 'center', minWidth: 0, flex: 1 }}>
          {icon && <div className="bk-pagehead-icon">{icon}</div>}
          <div style={{ minWidth: 0 }}>
            <h1 className="bk-pagehead-title">{title}</h1>
            {subtitle && <div className="bk-pagehead-sub">{subtitle}</div>}
          </div>
        </div>
        {extra && <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>{extra}</div>}
      </div>
      {children && <div style={{ marginTop: 14 }}>{children}</div>}
    </section>
  )
}

/**
 * Stat tile. variant 'dark' (on the hero) or 'light' (on the page background).
 * value === null → loading skeleton; numbers render in monospace.
 */
export function StatTile({ icon, label, value, hint, variant = 'light', accent = '#1565C0', onClick }) {
  const light = variant === 'light'
  return (
    <div
      className={`bk-stat ${light ? 'is-light' : 'is-dark'}`}
      onClick={onClick}
      style={onClick ? { cursor: 'pointer' } : undefined}
    >
      <div
        className="bk-stat-icon"
        style={light ? { background: `${accent}14`, color: accent } : undefined}
      >
        {icon}
      </div>
      <div style={{ minWidth: 0 }}>
        <div className="bk-stat-label">{label}</div>
        <div className={`bk-stat-value${typeof value === 'string' && /[^\d.,\s—-]/.test(value) ? ' is-text' : ''}`}>
          {value === null || value === undefined
            ? <Skeleton.Button active size="small" style={{ width: 44, height: 22, marginTop: 4 }} />
            : value}
        </div>
        {hint && <div className="bk-stat-hint">{hint}</div>}
      </div>
    </div>
  )
}

/** Plain card with an icon title row, used by the dashboard widgets. */
export function ShellCard({ icon, title, extra, children, bodyStyle, style, iconStyle }) {
  return (
    <div className="bk-card" style={style}>
      {(title || extra) && (
        <div className="bk-card-head">
          <div className="bk-card-title">
            {icon && <span className="bk-card-icon" style={iconStyle}>{icon}</span>}
            <span>{title}</span>
          </div>
          {extra}
        </div>
      )}
      <div style={bodyStyle}>{children}</div>
    </div>
  )
}
