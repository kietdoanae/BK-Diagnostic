import { useCallback, useLayoutEffect, useRef, useState } from 'react'
import '../styles/fill-height.css'

/**
 * Fixed toolbar + fixed column headers, only the rows scroll (same behaviour as the Question Bank).
 *
 * Put the returned ref on a wrapper around the list (an antd <Table> or any list), and give the list the
 * returned height:
 *   const [fillRef, fillY] = useFillHeight()
 *   <div ref={fillRef} className="bk-fill"><Table scroll={{ y: fillY }} … /></div>
 *   // plain list: <div ref={fillRef} className="bk-fill" style={{ maxHeight: fillY, overflowY: 'auto' }}>…</div>
 *
 * `y` = the room left between the top of the scroll element and the bottom of the viewport (or of the
 * drawer body when the list sits inside a Drawer), minus everything that sits below it — the pagination
 * bar, card/page bottom paddings, following siblings. It is re-measured on mount, on window resize and
 * whenever the wrapper or any of its ancestors changes size (content above it changed).
 * Below `mobileBreakpoint` px wide it returns undefined so the page falls back to normal scrolling.
 *
 * @param {object}  [opts]
 * @param {string?} [opts.selector='.ant-table-body'] scroll element inside the wrapper; null = the wrapper itself
 * @param {number}  [opts.min=240] smallest height; the page scrolls if even this does not fit
 * @param {number}  [opts.mobileBreakpoint=768]
 */
export function useFillHeight({ selector = '.ant-table-body', min = 240, mobileBreakpoint = 768 } = {}) {
  const ref = useRef(null)
  // Callback ref: the wrapper may mount after a loading state, so (re)attach observers when it does.
  const [node, setNode] = useState(null)
  const setRef = useCallback((n) => { ref.current = n; setNode(n) }, [])
  const [y, setY] = useState(() => (typeof window !== 'undefined' && window.innerWidth < mobileBreakpoint ? undefined : min))

  const measure = useCallback(() => {
    const el = ref.current
    if (!el) return
    if (window.innerWidth < mobileBreakpoint) { setY(undefined); return }
    if (!el.getClientRects().length) return // hidden (inactive tab / closed drawer): keep the last value

    const target = selector ? el.querySelector(selector) : el
    if (!target) { setY((v) => (v === undefined ? min : v)); return }

    const boundary = el.closest('.ant-drawer-body, .bk-content')
    const inDrawer = !!boundary && boundary.classList.contains('ant-drawer-body')
    const px = (node, prop) => parseFloat(getComputedStyle(node)[prop]) || 0

    // Bottom edge the list may reach, and how far the boundary is scrolled.
    let limit
    let scrolled
    if (inDrawer) {
      limit = boundary.getBoundingClientRect().bottom - px(boundary, 'borderBottomWidth') - px(boundary, 'paddingBottom')
      scrolled = boundary.scrollTop
    } else {
      limit = window.innerHeight - (boundary ? px(boundary, 'paddingBottom') : 0)
      scrolled = window.scrollY
    }

    const tRect = target.getBoundingClientRect()
    // Everything inside the wrapper below the scroll element (pagination bar, footer…).
    let below = el.getBoundingClientRect().bottom - tRect.bottom
    // Then walk up to the boundary: margins, following siblings, parents' bottom padding/border.
    let node = el
    while (node && node !== boundary && node !== document.body) {
      below += px(node, 'marginBottom')
      const parent = node.parentElement
      if (!parent) break
      const pcs = getComputedStyle(parent)
      const gap = pcs.display.includes('flex') || pcs.display.includes('grid') ? parseFloat(pcs.rowGap) || 0 : 0
      for (let s = node.nextElementSibling; s; s = s.nextElementSibling) {
        const cs = getComputedStyle(s)
        if (cs.display === 'none' || cs.position === 'absolute' || cs.position === 'fixed') continue
        if (!s.getClientRects().length) continue
        below += s.getBoundingClientRect().height + (parseFloat(cs.marginTop) || 0) + (parseFloat(cs.marginBottom) || 0) + gap
      }
      if (parent === boundary) break
      below += (parseFloat(pcs.paddingBottom) || 0) + (parseFloat(pcs.borderBottomWidth) || 0)
      node = parent
    }

    const avail = Math.floor(limit - (tRect.top + scrolled) - below - 2)
    const next = Math.max(min, avail)
    setY((v) => (v !== undefined && Math.abs(v - next) <= 1 ? v : next))
  }, [selector, min, mobileBreakpoint])

  useLayoutEffect(() => {
    const el = node
    if (!el) return undefined
    // Measure before paint (layout effect) so the list does not jump; the observers keep it current.
    // eslint-disable-next-line react-hooks/set-state-in-effect
    measure()
    let raf = 0
    const schedule = () => { cancelAnimationFrame(raf); raf = requestAnimationFrame(measure) }
    const ro = new ResizeObserver(schedule)
    const boundary = el.closest('.ant-drawer-body, .bk-content')
    for (let n = el; n && n !== document.body; n = n.parentElement) {
      ro.observe(n)
      if (n === boundary) break
    }
    window.addEventListener('resize', schedule)
    return () => { cancelAnimationFrame(raf); ro.disconnect(); window.removeEventListener('resize', schedule) }
  }, [measure, node])

  return [setRef, y]
}

export default useFillHeight
