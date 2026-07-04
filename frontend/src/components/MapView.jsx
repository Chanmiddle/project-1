import { useEffect, useRef } from 'react'
import { MapContainer, TileLayer, ZoomControl, useMap, useMapEvents } from 'react-leaflet'
import { useStore } from '../store/useStore'
import MarkerLayer from './MarkerLayer'
import L from 'leaflet'

function MapEventHandler() {
  const setMapInstance = useStore((s) => s.setMapInstance)
  const setMapCenter = useStore((s) => s.setMapCenter)
  const setMapZoom = useStore((s) => s.setMapZoom)
  const map = useMap()

  useEffect(() => {
    setMapInstance(map)
  }, [map])

  useMapEvents({
    moveend: () => {
      setMapCenter([map.getCenter().lat, map.getCenter().lng])
      setMapZoom(map.getZoom())
    },
  })

  return null
}

function LocationTracker() {
  const map = useMap()
  const markerRef = useRef(null)
  const pulseRef = useRef(null)

  useEffect(() => {
    if (!navigator.geolocation) return
    let watchId = navigator.geolocation.watchPosition(
      (pos) => {
        const lat = pos.coords.latitude
        const lng = pos.coords.longitude
        if (markerRef.current) {
          markerRef.current.setLatLng([lat, lng])
          pulseRef.current?.setLatLng([lat, lng])
        } else {
          const pulse = L.circleMarker([lat, lng], {
            radius: 18,
            fillColor: '#4f46e5',
            fillOpacity: 0.2,
            color: '#4f46e5',
            weight: 2,
            dashArray: '4',
          }).addTo(map)
          pulseRef.current = pulse

          const marker = L.circleMarker([lat, lng], {
            radius: 8,
            fillColor: '#4f46e5',
            fillOpacity: 1,
            color: '#ffffff',
            weight: 3,
          }).addTo(map).bindTooltip('You are here', { permanent: true, direction: 'top', offset: [0, -12] })
          markerRef.current = marker

          let growing = true
          const animate = () => {
            const r = pulse.getRadius()
            if (growing) {
              if (r < 24) pulse.setRadius(r + 0.3)
              else growing = false
            } else {
              if (r > 16) pulse.setRadius(r - 0.3)
              else growing = true
            }
          }
          setInterval(animate, 50)
        }
      },
      () => {},
      { enableHighAccuracy: true, timeout: 10000, maximumAge: 5000 }
    )
    return () => {
      navigator.geolocation.clearWatch(watchId)
      if (markerRef.current) map.removeLayer(markerRef.current)
      if (pulseRef.current) map.removeLayer(pulseRef.current)
    }
  }, [map])

  return null
}

export default function MapView() {
  const mapCenter = useStore((s) => s.mapCenter)
  const mapZoom = useStore((s) => s.mapZoom)

  return (
    <MapContainer
      center={mapCenter}
      zoom={mapZoom}
      zoomControl={false}
      className="h-full w-full"
      scrollWheelZoom={true}
      doubleClickZoom={true}
    >
      <ZoomControl position="bottomright" />
      <TileLayer
        attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
        url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
      />
      <MapEventHandler />
      <LocationTracker />
      <MarkerLayer />
    </MapContainer>
  )
}
