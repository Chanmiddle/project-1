import { Routes, Route, Navigate } from 'react-router-dom'
import { useStore } from './store/useStore'
import Navbar from './components/Navbar'
import MapView from './components/MapView'
import Sidebar from './components/Sidebar'
import HostelPage from './pages/HostelPage'
import DriverPage from './pages/DriverPage'
import AdminPage from './pages/AdminPage'
import LoginPage from './pages/LoginPage'
import WelcomePage from './pages/WelcomePage'
import useWebSocket from './hooks/useWebSocket'
import { useEffect } from 'react'

export default function App() {
  const { user, token, setUser, setRole } = useStore()

  useEffect(() => {
    const stored = localStorage.getItem('navcomAuthUser')
    if (stored && !user) {
      try {
        const u = JSON.parse(stored)
        setUser(u)
        setRole(u.userType || 'enduser')
      } catch { /* ignore */ }
    }
  }, [])

  useWebSocket()

  const isLoggedIn = !!token
  const role = user?.userType || 'enduser'

  if (!isLoggedIn) {
    return (
      <Routes>
        <Route path="*" element={<LoginPage />} />
      </Routes>
    )
  }

  return (
    <div className="h-screen flex flex-col">
      <Navbar />
      <div className="flex-1 flex overflow-hidden">
        <Sidebar />
        <div className="flex-1 flex flex-col relative">
          <div className="absolute inset-0 z-0">
            <MapView />
          </div>
          <div className="relative z-10 pointer-events-none">
            <div className="pointer-events-auto max-w-lg mx-auto mt-4 px-4">
              <Routes>
                <Route path="/" element={<Navigate to="/welcome" />} />
                <Route path="/welcome" element={<WelcomePage />} />
                <Route path="/hostel" element={<HostelPage />} />
                <Route path="/driver" element={<DriverPage />} />
                <Route path="/admin" element={<AdminPage />} />
              </Routes>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
