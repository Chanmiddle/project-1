import { useMemo } from 'react'
import { useStore } from '../store/useStore'
import { CircleMarker, Popup, Tooltip } from 'react-leaflet'

const HOTEL_COLOR = '#2563eb'
const GUEST_HOUSE_COLOR = '#059669'
const DRIVER_AVAILABLE = '#7c3aed'
const DRIVER_ASSIGNED = '#f59e0b'
const DRIVER_OFFLINE = '#6b7280'
const DEVICE_ONLINE = '#3ea175'
const DEVICE_WARNING = '#f59e0b'
const DEVICE_OFFLINE = '#6b7280'

function getDriverColor(status) {
  const s = (status || '').toLowerCase()
  if (s === 'available') return DRIVER_AVAILABLE
  if (s === 'assigned') return DRIVER_ASSIGNED
  return DRIVER_OFFLINE
}

function getDeviceColor(status) {
  const s = (status || '').toLowerCase()
  if (s.includes('online')) return DEVICE_ONLINE
  if (s.includes('warning')) return DEVICE_WARNING
  return DEVICE_OFFLINE
}

export default function MarkerLayer() {
  const { accommodations, drivers, devices } = useStore((s) => s.getVisibleMarkers())
  const role = useStore((s) => s.role)

  const accommodationMarkers = useMemo(
    () =>
      accommodations
        .filter((a) => a.latitude && a.longitude)
        .map((a) => ({
          key: `acc-${a.accommodation_id}`,
          position: [Number(a.latitude), Number(a.longitude)],
          color: a.accommodation_type === 'HOTEL' ? HOTEL_COLOR : GUEST_HOUSE_COLOR,
          radius: a.accommodation_type === 'HOTEL' ? 10 : 9,
          name: a.accommodation_name || 'Property',
          type: a.accommodation_type || '',
          address: a.street_address || a.district || a.region || '',
          phone: a.contact_phone || '',
        })),
    [accommodations]
  )

  const driverMarkers = useMemo(
    () =>
      drivers
        .filter((d) => d.current_latitude && d.current_longitude)
        .map((d) => ({
          key: `drv-${d.driver_id}`,
          position: [Number(d.current_latitude), Number(d.current_longitude)],
          color: getDriverColor(d.availability_status),
          radius: 8,
          name: `${d.first_name || ''} ${d.last_name || ''}`.trim() || 'Driver',
          vehicle: d.vehicle_type || '',
          plate: d.vehicle_registration_number || '',
          status: d.availability_status || 'Unknown',
          phone: d.phone_number || '',
        })),
    [drivers]
  )

  const deviceMarkers = useMemo(
    () =>
      devices
        .filter((d) => d.latitude && d.longitude)
        .map((d) => ({
          key: `dev-${d.id}`,
          position: [Number(d.latitude), Number(d.longitude)],
          color: getDeviceColor(d.status),
          radius: 7,
          name: d.device_name || 'Device',
          status: d.status || 'Unknown',
        })),
    [devices]
  )

  const allMarkers = [...accommodationMarkers, ...driverMarkers, ...deviceMarkers]

  return allMarkers.map((m) => (
    <CircleMarker key={m.key} center={m.position} radius={m.radius}
      pathOptions={{ fillColor: m.color, fillOpacity: 0.9, color: '#ffffff', weight: 3 }}>
      <Tooltip direction="top" offset={[0, -8]}>{m.name}</Tooltip>
      <Popup>
        <div style={{ minWidth: '160px', fontFamily: 'Inter, sans-serif' }}>
          <div style={{ fontWeight: 700, fontSize: '14px', marginBottom: '4px', color: m.color }}>{m.name}</div>
          {m.type && <p style={{ margin: '2px 0', color: '#475569', fontSize: '13px' }}>{m.type.replace('_', ' ')}</p>}
          {m.address && <p style={{ margin: '2px 0', color: '#64748b', fontSize: '12px' }}>📍 {m.address}</p>}
          {m.phone && <p style={{ margin: '2px 0', color: '#64748b', fontSize: '12px' }}>📞 {m.phone}</p>}
          {m.vehicle && <p style={{ margin: '4px 0 0', color: '#475569', fontSize: '13px' }}>🚗 {m.vehicle} · {m.plate}</p>}
          {m.status && <p style={{ margin: '2px 0', color: '#64748b', fontSize: '12px' }}>Status: {m.status}</p>}
        </div>
      </Popup>
    </CircleMarker>
  ))
}
