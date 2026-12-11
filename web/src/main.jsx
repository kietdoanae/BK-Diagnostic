import React from 'react'
import ReactDOM from 'react-dom/client'
import { AuthProvider } from './context/AuthContext'
import App from './App'
import './index.css'
import './styles/design-tokens.css'
import './i18n' // Init i18next — phải import trước khi render App
import { initActivityLog } from './services/activityLog'

// Nhật ký hoạt động: hàng đợi theo tab + window.onerror / unhandledrejection
initActivityLog()

ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <AuthProvider>
      <App />
    </AuthProvider>
  </React.StrictMode>
)
