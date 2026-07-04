import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useStore } from '../store/useStore'
import { Map, LogIn } from 'lucide-react'

export default function LoginPage() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const { setUser, setRole, setToken } = useStore()
  const navigate = useNavigate()

  const handleSubmit = async (e) => {
    e.preventDefault()
    setLoading(true)
    setError('')
    try {
      const res = await fetch('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
        body: JSON.stringify({ email, password }),
      })
      const data = await res.json()
      if (!res.ok) throw new Error(data.message || 'Login failed')
      setUser(data.user)
      setRole(data.user.userType || 'enduser')
      setToken(data.token)
      navigate('/welcome')
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-indigo-900 via-indigo-800 to-blue-900 flex items-center justify-center p-4">
      <div className="bg-white/10 backdrop-blur-xl rounded-3xl p-8 w-full max-w-md border border-white/20 shadow-2xl">
        <div className="text-center mb-8">
          <div className="flex items-center justify-center gap-2 mb-2">
            <Map className="w-8 h-8 text-yellow-400" />
            <span className="text-2xl font-black text-white tracking-tight">NAVCOM</span>
          </div>
          <p className="text-white/60 text-sm">Real-time accommodation tracking</p>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4">
          {error && (
            <div className="bg-red-500/20 border border-red-400/30 rounded-xl px-4 py-3 text-sm text-red-200 text-center">
              {error}
            </div>
          )}

          <div>
            <input type="email" value={email} onChange={(e) => setEmail(e.target.value)}
              placeholder="Email" required
              className="w-full bg-white/10 border border-white/20 rounded-xl px-4 py-3 text-white placeholder:text-white/50 outline-none focus:border-yellow-400/50 focus:ring-2 focus:ring-yellow-400/20 transition text-sm" />
          </div>

          <div>
            <input type="password" value={password} onChange={(e) => setPassword(e.target.value)}
              placeholder="Password" required
              className="w-full bg-white/10 border border-white/20 rounded-xl px-4 py-3 text-white placeholder:text-white/50 outline-none focus:border-yellow-400/50 focus:ring-2 focus:ring-yellow-400/20 transition text-sm" />
          </div>

          <button type="submit" disabled={loading}
            className="w-full bg-yellow-500 hover:bg-yellow-400 text-indigo-900 font-bold py-3 rounded-xl transition flex items-center justify-center gap-2 disabled:opacity-50">
            <LogIn className="w-4 h-4" />
            {loading ? 'Signing in...' : 'Sign In'}
          </button>
        </form>

        <div className="mt-6 text-center space-y-2">
          <a href="/forgot-password" className="text-white/50 hover:text-white/80 text-sm underline-offset-2 hover:underline block">Forgot password?</a>
          <a href="/register" className="text-white/50 hover:text-white/80 text-sm underline-offset-2 hover:underline block">Create an account</a>
        </div>
      </div>
    </div>
  )
}
