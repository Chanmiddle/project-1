import { useEffect, useRef } from 'react'
import { useStore } from '../store/useStore'
const SockJS = window.SockJS
const Stomp = window.Stomp

export default function useWebSocket() {
  const clientRef = useRef(null)
  const token = useStore((s) => s.token)
  const setAccommodations = useStore((s) => s.setAccommodations)
  const setDrivers = useStore((s) => s.setDrivers)
  const setDevices = useStore((s) => s.setDevices)
  const addBooking = useStore((s) => s.addBooking)
  const setBookings = useStore((s) => s.setBookings)

  const fetchInitialData = async () => {
    try {
      const headers = { Accept: 'application/json' }
      if (token) headers.Authorization = `Bearer ${token}`

      const [mapRes, bookingRes] = await Promise.all([
        fetch('/api/map/full', { headers, credentials: 'same-origin' }),
        fetch('/admin/dashboard/bookings/latest', { headers, credentials: 'same-origin' }),
      ])

      if (mapRes.ok) {
        const data = await mapRes.json()
        if (data.accommodations) setAccommodations(data.accommodations)
        if (data.drivers) setDrivers(data.drivers)
        if (data.devices) setDevices(data.devices)
      }

      if (bookingRes.ok) {
        const data = await bookingRes.json()
        if (Array.isArray(data)) setBookings(data)
      }
    } catch { /* silent */ }
  }

  useEffect(() => {
    fetchInitialData()

    const socket = new SockJS('/ws-realtime')
    const client = Stomp.over(socket)
    clientRef.current = client

    client.connect({}, () => {
      client.subscribe('/topic/admin/bookings', (msg) => {
        try {
          const data = JSON.parse(msg.body)
          if (data.type === 'NEW_BOOKING') addBooking(data)
          fetchInitialData()
        } catch { /* ignore */ }
      })

      client.subscribe('/topic/admin/metrics/refresh', () => {
        fetchInitialData()
      })

      client.subscribe('/topic/admin/accommodations', () => {
        fetchInitialData()
      })
    }, () => {
      setTimeout(() => { window.location.reload() }, 15000)
    })

    const interval = setInterval(fetchInitialData, 30000)

    return () => {
      if (client.connected) client.disconnect()
      clearInterval(interval)
    }
  }, [token])
}
