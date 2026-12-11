import { useEffect } from 'react'
import { useLocation } from 'react-router-dom'
import { setRoute } from '../services/activityLog'

/** Ghi nav/SCREEN_VIEW mỗi khi đổi route (id trong URL được thay bằng :id). */
export default function RouteTracker() {
  const { pathname } = useLocation()
  useEffect(() => { setRoute(pathname) }, [pathname])
  return null
}
