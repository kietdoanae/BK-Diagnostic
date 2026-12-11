import { Component } from 'react'

// Catches chunk-load / WebGL runtime errors from the 3D view and shows a fallback.
export default class Wiring3DErrorBoundary extends Component {
  constructor(props) {
    super(props)
    this.state = { error: null }
  }

  static getDerivedStateFromError(error) {
    return { error }
  }

  componentDidCatch(error) {
    console.error('[Wiring3D]', error)
  }

  render() {
    if (this.state.error) return this.props.fallback
    return this.props.children
  }
}
