import { BrowserRouter, Routes, Route, Navigate, useLocation } from 'react-router-dom'
import { ConfigProvider } from 'antd'
import ProtectedRoute from './components/ProtectedRoute'
import AdminRoute from './components/AdminRoute'
import TeachRoute from './components/TeachRoute'
import TeachPage from './pages/TeachPage'
import LandingPage from './pages/landing/LandingPage'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import ForgotPasswordPage from './pages/ForgotPasswordPage'
import ResetPasswordPage from './pages/ResetPasswordPage'
import DashboardPage from './pages/DashboardPage'
import AdminPage from './pages/AdminPage'
import WiringPage from './pages/WiringPage'
import DebugPage from './pages/DebugPage'
import ClassesPage from './pages/ClassesPage'
import ClassDetailPage from './pages/ClassDetailPage'
import RouteTracker from './components/RouteTracker'

const theme = {
  token: {
    colorPrimary: '#1565C0',
    colorLink: '#1565C0',
    borderRadius: 8,
    fontFamily: "'Inter', sans-serif",
  },
}

/** Old /admin?tab=x links: teaching tabs → /teach/x, logs/exports → /debug/x, rest → users. */
function AdminRedirect() {
  const tab = new URLSearchParams(useLocation().search).get('tab')
  if (['classes', 'labs', 'qbank', 'sessions', 'grading'].includes(tab)) return <Navigate to={`/teach/${tab}`} replace />
  if (tab === 'logs' || tab === 'exports') return <Navigate to={`/debug/${tab}`} replace />
  if (tab === 'wiring') return <Navigate to="/wiring" replace />
  return <Navigate to="/admin/users" replace />
}

export default function App() {
  return (
    <ConfigProvider theme={theme}>
      <BrowserRouter>
        <RouteTracker />
        <Routes>
          <Route path="/" element={<LandingPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/forgot-password" element={<ForgotPasswordPage />} />
          <Route path="/reset-password" element={<ResetPasswordPage />} />
          <Route path="/dashboard" element={<ProtectedRoute><DashboardPage /></ProtectedRoute>} />
          <Route path="/wiring" element={<ProtectedRoute><WiringPage /></ProtectedRoute>} />
          <Route path="/profile" element={<ProtectedRoute><DashboardPage view="profile" /></ProtectedRoute>} />
          <Route path="/classes" element={<TeachRoute><ClassesPage /></TeachRoute>} />
          <Route path="/classes/:id" element={<TeachRoute><ClassDetailPage /></TeachRoute>} />
          <Route path="/teach" element={<TeachRoute><TeachPage /></TeachRoute>} />
          <Route path="/teach/:section" element={<TeachRoute><TeachPage /></TeachRoute>} />
          <Route path="/admin" element={<AdminRedirect />} />
          <Route path="/admin/users" element={<AdminRoute><AdminPage /></AdminRoute>} />
          <Route path="/debug" element={<Navigate to="/debug/logs" replace />} />
          <Route path="/debug/:section" element={<AdminRoute><DebugPage /></AdminRoute>} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </ConfigProvider>
  )
}
