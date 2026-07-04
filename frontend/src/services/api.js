const TOKEN_KEY = 'navcomAuthToken'

function authHeaders() {
  const token =
    localStorage.getItem(TOKEN_KEY) || sessionStorage.getItem(TOKEN_KEY)
  const headers = { 'Accept': 'application/json', 'Content-Type': 'application/json' }
  if (token) headers['Authorization'] = `Bearer ${token}`
  return headers
}

export async function login(email, password) {
  const res = await fetch('/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
    body: JSON.stringify({ email, password }),
  })
  if (!res.ok) throw new Error('Login failed')
  return res.json()
}

export async function logout() {
  await fetch('/logout', { method: 'POST', headers: authHeaders() })
}

export async function fetchMapData() {
  const res = await fetch('/api/map/full', { headers: authHeaders(), credentials: 'same-origin' })
  if (!res.ok) throw new Error('Failed to load map data')
  return res.json()
}

export async function fetchDrivers() {
  const res = await fetch('/api/map/full', { headers: authHeaders(), credentials: 'same-origin' })
  if (!res.ok) return []
  const data = await res.json()
  return data.drivers || []
}

export async function fetchBookings() {
  const res = await fetch('/admin/dashboard/bookings/latest', { headers: authHeaders(), credentials: 'same-origin' })
  if (!res.ok) return []
  return res.json()
}

export async function fetchMetrics() {
  const res = await fetch('/admin/dashboard/metrics', { headers: authHeaders(), credentials: 'same-origin' })
  if (!res.ok) return {}
  return res.json()
}

export async function fetchRooms(accommodationId) {
  const res = await fetch(`/api/accommodations/${accommodationId}/rooms`, { headers: authHeaders(), credentials: 'same-origin' })
  if (!res.ok) return []
  return res.json()
}

export async function createBooking(data) {
  const res = await fetch('/api/bookings', {
    method: 'POST',
    headers: authHeaders(),
    credentials: 'same-origin',
    body: JSON.stringify(data),
  })
  if (!res.ok) {
    const err = await res.json().catch(() => ({ message: 'Booking failed' }))
    throw new Error(err.message || 'Booking failed')
  }
  return res.json()
}

export async function fetchUserBookings() {
  const res = await fetch('/api/bookings/user/me', { headers: authHeaders(), credentials: 'same-origin' })
  if (!res.ok) return []
  return res.json()
}
