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
import { APP_THEME } from './theme/appTheme'
import { LAB_ENABLED } from './features'

const theme = {
  token: {
    colorPrimary: '#1565C0',
    colorLink: '#1565C0',
    borderRadius: 8,
    fontFamily: 'var(--font-sans)',
  },
}

/** Login / register / password pages use the same look as the app shell. */
const Auth = ({ children }) => <ConfigProvider theme={APP_THEME}>{children}</ConfigProvider>

/** Teaching pages: back to the dashboard while LAB is switched off. */
const Teach = ({ children }) => (LAB_ENABLED ? <TeachRoute>{children}</TeachRoute> : <Navigate to="/dashboard" replace />)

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
          <Route path="/login" element={<Auth><LoginPage /></Auth>} />
          <Route path="/register" element={<Auth><RegisterPage /></Auth>} />
          <Route path="/forgot-password" element={<Auth><ForgotPasswordPage /></Auth>} />
          <Route path="/reset-password" element={<Auth><ResetPasswordPage /></Auth>} />
          <Route path="/dashboard" element={<ProtectedRoute><DashboardPage /></ProtectedRoute>} />
          <Route path="/wiring" element={<ProtectedRoute><WiringPage /></ProtectedRoute>} />
          <Route path="/profile" element={<ProtectedRoute><DashboardPage view="profile" /></ProtectedRoute>} />
          <Route path="/classes" element={<Teach><ClassesPage /></Teach>} />
          <Route path="/classes/:id" element={<Teach><ClassDetailPage /></Teach>} />
          <Route path="/teach" element={<Teach><TeachPage /></Teach>} />
          <Route path="/teach/:section" element={<Teach><TeachPage /></Teach>} />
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
