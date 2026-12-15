import '../../styles/page-toolbar.css'

/**
 * Shared list toolbar: search + filter selects on the LEFT, action buttons (Add, Import, Export, Refresh…)
 * on the RIGHT. Sits above the list, outside its scroll area, so it stays fixed while the rows scroll.
 * `bordered` = toolbar at the top of a card body with no padding (adds padding + a bottom divider).
 */
export default function PageToolbar({ left, right, bordered = false, className = '', style }) {
  return (
    <div className={`page-toolbar${bordered ? ' is-bordered' : ''}${className ? ` ${className}` : ''}`} style={style}>
      <div className="page-toolbar-left">{left}</div>
      {right && <div className="page-toolbar-right">{right}</div>}
    </div>
  )
}
