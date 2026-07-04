import { useEffect, useState } from 'react'
import { X, Users, Home, Bed } from 'lucide-react'
import { fetchRooms } from '../services/api'
import BookingModal from './BookingModal'

export default function RoomsModal({ accommodation, onClose }) {
  const [rooms, setRooms] = useState([])
  const [loading, setLoading] = useState(true)
  const [selectedRoom, setSelectedRoom] = useState(null)

  useEffect(() => {
    fetchRooms(accommodation.accommodation_id)
      .then(setRooms)
      .catch(() => {})
      .finally(() => setLoading(false))
  }, [accommodation.accommodation_id])

  if (selectedRoom) {
    return (
      <BookingModal
        room={selectedRoom}
        accommodation={accommodation}
        onClose={() => setSelectedRoom(null)}
      />
    )
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-sm" onClick={onClose}>
      <div className="bg-white rounded-2xl shadow-2xl max-w-lg w-full mx-4 max-h-[85vh] flex flex-col" onClick={(e) => e.stopPropagation()}>
        <div className="sticky top-0 bg-white border-b border-gray-100 px-6 py-4 flex items-center justify-between rounded-t-2xl">
          <div>
            <h3 className="font-bold text-gray-900">{accommodation.accommodation_name}</h3>
            <p className="text-sm text-gray-500">{accommodation.accommodation_type?.replace('_', ' ')}</p>
          </div>
          <button onClick={onClose} className="p-1.5 hover:bg-gray-100 rounded-lg transition">
            <X className="w-5 h-5 text-gray-400" />
          </button>
        </div>
        <div className="flex-1 overflow-y-auto p-6 space-y-3">
          {loading ? (
            <p className="text-gray-400 text-sm text-center py-8">Loading rooms...</p>
          ) : rooms.length === 0 ? (
            <p className="text-gray-400 text-sm text-center py-8">No rooms available.</p>
          ) : (
            rooms.map((room) => (
              <div key={room.roomId}
                className="border border-gray-200 rounded-xl p-4 hover:border-indigo-300 hover:shadow-md transition cursor-pointer"
                onClick={() => setSelectedRoom(room)}
              >
                <div className="flex items-start justify-between">
                  <div>
                    <p className="font-semibold text-gray-900">{room.roomName || room.roomType}</p>
                    <p className="text-xs text-gray-500 mt-0.5 capitalize">{room.roomType?.replace('_', ' ')}</p>
                  </div>
                  <p className="text-lg font-bold text-indigo-600">TZS {Number(room.priceTzs).toLocaleString()}</p>
                </div>
                <div className="flex items-center gap-4 mt-2 text-xs text-gray-500">
                  <span className="flex items-center gap-1"><Users className="w-3 h-3" /> {room.capacityAdults} adults</span>
                  <span className="flex items-center gap-1"><Bed className="w-3 h-3" /> {room.availableUnits} left</span>
                </div>
                {room.description && (
                  <p className="text-xs text-gray-400 mt-2 line-clamp-2">{room.description}</p>
                )}
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  )
}
