import { createContext, useContext } from 'react'

// Shared scene state: selection / hover / toggles / ignition key position.
export const BenchContext = createContext(null)
export const useBench = () => useContext(BenchContext)

// Pointer handlers for a selectable object (part or wire).
export function interactHandlers(bench, id) {
  return {
    onPointerOver: (e) => {
      e.stopPropagation()
      bench.setHovered(id)
      document.body.style.cursor = 'pointer'
    },
    onPointerOut: (e) => {
      e.stopPropagation()
      bench.setHovered((h) => (h === id ? null : h))
      document.body.style.cursor = ''
    },
    onClick: (e) => {
      e.stopPropagation()
      bench.select(id)
    },
  }
}
