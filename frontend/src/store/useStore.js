import { create } from 'zustand'

export const useStore = create((set, get) => ({
  // Auth
  user: null,
  role: 'enduser',
  token: localStorage.getItem('navcomAuthToken') || null,

  setUser: (user) => { set({ user }); if (user) localStorage.setItem('navcomAuthUser', JSON.stringify(user)); else localStorage.removeItem('navcomAuthUser') },
  setRole: (role) => set({ role }),
  setToken: (token) => { set({ token }); if (token) localStorage.setItem('navcomAuthToken', token); else localStorage.removeItem('navcomAuthToken') },

  logout: () => {
    localStorage.removeItem('navcomAuthToken');
    localStorage.removeItem('navcomAuthUser');
    set({ user: null, role: 'enduser', token: null, accommodations: [], drivers: [], devices: [], bookings: [] });
  },

  // Real-time data
  accommodations: [],
  drivers: [],
  devices: [],
  bookings: [],

  setAccommodations: (data) => set({ accommodations: data }),
  setDrivers: (data) => set({ drivers: data }),
  setDevices: (data) => set({ devices: data }),
  setBookings: (data) => set({ bookings: data }),

  updateDriverLocation: (driverId, lat, lng) =>
    set((s) => ({
      drivers: s.drivers.map((d) =>
        Number(d.driver_id) === Number(driverId)
          ? { ...d, current_latitude: lat, current_longitude: lng }
          : d
      ),
    })),

  addBooking: (booking) =>
    set((s) => ({ bookings: [booking, ...s.bookings].slice(0, 50) })),

  // Map state (persistent across route changes)
  mapCenter: [-6.7924, 39.2083],
  mapZoom: 12,
  mapInstance: null,

  setMapCenter: (center) => set({ mapCenter: center }),
  setMapZoom: (zoom) => set({ mapZoom: zoom }),
  setMapInstance: (instance) => set({ mapInstance: instance }),

  getVisibleMarkers: () => {
    const { accommodations, drivers, devices } = get()
    return { accommodations, drivers, devices }
  },

  // Metrics (for admin dashboard cards)
  metrics: {
    totalHotels: 0,
    totalDrivers: 0,
    totalDevices: 0,
    totalRevenue: 0,
  },
  setMetrics: (m) => set({ metrics: m }),
}))
