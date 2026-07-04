import { useState } from 'react'
import { X, Calendar, Car, MessageSquare, MapPin } from 'lucide-react'
import { createBooking } from '../services/api'
import { useStore } from '../store/useStore'

export default function BookingModal({ room, accommodation, onClose }) {
  const addBooking = useStore((s) => s.addBooking)

  const [form, setForm] = useState({
    roomId: room.roomId,
    checkInDate: new Date(Date.now() + 86400000).toISOString().split('T')[0],
    checkOutDate: new Date(Date.now() + 2 * 86400000).toISOString().split('T')[0],
    numberOfAdults: 1,
    numberOfChildren: 0,
    numberOfRooms: 1,
    transportRequired: false,
    pickupLocation: '',
    specialRequests: '',
    transportFareTzs: 0,
  })

  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState(null)

  const handleSubmit = async (e) => {
    e.preventDefault()
    setLoading(true)
    setError('')
    try {
      const result = await createBooking(form)
      setSuccess(result)
      addBooking(result)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  const nights = Math.max(1,
    (new Date(form.checkOutDate) - new Date(form.checkInDate)) / (86400000)
  )
  const estimatedTotal = room.priceTzs * form.numberOfRooms * nights

  if (success) {
    return (
      <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-sm" onClick={onClose}>
        <div className="bg-white rounded-2xl shadow-2xl max-w-md w-full mx-4 p-6" onClick={(e) => e.stopPropagation()}>
          <div className="text-center py-6">
            <div className="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-4">
              <svg className="w-8 h-8 text-green-600" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" /></svg>
            </div>
            <h3 className="text-lg font-bold text-gray-900 mb-1">Booking Confirmed!</h3>
            <p className="text-sm text-gray-500">Booking #{success.bookingId}</p>
            <p className="text-sm text-gray-500 mt-1">Status: <span className="font-semibold text-green-600">{success.status}</span></p>
            {success.totalAmountTzs && (
              <p className="text-xl font-bold text-gray-900 mt-2">TZS {Number(success.totalAmountTzs).toLocaleString()}</p>
            )}
            <button onClick={onClose} className="mt-5 w-full bg-indigo-600 text-white py-2.5 rounded-xl font-semibold hover:bg-indigo-700 transition">
              Done
            </button>
          </div>
        </div>
      </div>
    )
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-sm" onClick={onClose}>
      <div className="bg-white rounded-2xl shadow-2xl max-w-lg w-full mx-4 max-h-[90vh] overflow-y-auto" onClick={(e) => e.stopPropagation()}>
        <div className="sticky top-0 bg-white border-b border-gray-100 px-6 py-4 flex items-center justify-between rounded-t-2xl">
          <div>
            <h3 className="font-bold text-gray-900">Book a Room</h3>
            <p className="text-sm text-gray-500">{accommodation?.accommodation_name} — {room.roomName || room.roomType}</p>
          </div>
          <button onClick={onClose} className="p-1.5 hover:bg-gray-100 rounded-lg transition">
            <X className="w-5 h-5 text-gray-400" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="p-6 space-y-4">
          {error && (
            <div className="bg-red-50 border border-red-200 text-red-700 text-sm rounded-xl px-4 py-3">
              {error}
            </div>
          )}

          <div className="flex gap-3">
            <div className="flex-1">
              <label className="text-xs font-semibold text-gray-500 uppercase tracking-wide flex items-center gap-1 mb-1.5">
                <Calendar className="w-3.5 h-3.5" /> Check In
              </label>
              <input type="date" required value={form.checkInDate}
                onChange={(e) => setForm({ ...form, checkInDate: e.target.value })}
                className="w-full border border-gray-200 rounded-xl px-3 py-2.5 text-sm focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500" />
            </div>
            <div className="flex-1">
              <label className="text-xs font-semibold text-gray-500 uppercase tracking-wide flex items-center gap-1 mb-1.5">
                <Calendar className="w-3.5 h-3.5" /> Check Out
              </label>
              <input type="date" required value={form.checkOutDate}
                onChange={(e) => setForm({ ...form, checkOutDate: e.target.value })}
                className="w-full border border-gray-200 rounded-xl px-3 py-2.5 text-sm focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500" />
            </div>
          </div>

          <div className="flex gap-3">
            <div className="flex-1">
              <label className="text-xs font-semibold text-gray-500 uppercase tracking-wide mb-1.5">Adults</label>
              <input type="number" min="1" max="20" value={form.numberOfAdults}
                onChange={(e) => setForm({ ...form, numberOfAdults: parseInt(e.target.value) || 1 })}
                className="w-full border border-gray-200 rounded-xl px-3 py-2.5 text-sm focus:ring-2 focus:ring-indigo-500" />
            </div>
            <div className="flex-1">
              <label className="text-xs font-semibold text-gray-500 uppercase tracking-wide mb-1.5">Children</label>
              <input type="number" min="0" max="20" value={form.numberOfChildren}
                onChange={(e) => setForm({ ...form, numberOfChildren: parseInt(e.target.value) || 0 })}
                className="w-full border border-gray-200 rounded-xl px-3 py-2.5 text-sm focus:ring-2 focus:ring-indigo-500" />
            </div>
            <div className="flex-1">
              <label className="text-xs font-semibold text-gray-500 uppercase tracking-wide mb-1.5">Rooms</label>
              <input type="number" min="1" max={room.availableUnits || 10} value={form.numberOfRooms}
                onChange={(e) => setForm({ ...form, numberOfRooms: parseInt(e.target.value) || 1 })}
                className="w-full border border-gray-200 rounded-xl px-3 py-2.5 text-sm focus:ring-2 focus:ring-indigo-500" />
            </div>
          </div>

          <div className="flex items-center gap-2">
            <input type="checkbox" id="transport" checked={form.transportRequired}
              onChange={(e) => setForm({ ...form, transportRequired: e.target.checked })}
              className="rounded border-gray-300 text-indigo-600 focus:ring-indigo-500" />
            <label htmlFor="transport" className="text-sm text-gray-700 flex items-center gap-1">
              <Car className="w-4 h-4" /> Need transport?
            </label>
          </div>

          {form.transportRequired && (
            <div>
              <label className="text-xs font-semibold text-gray-500 uppercase tracking-wide flex items-center gap-1 mb-1.5">
                <MapPin className="w-3.5 h-3.5" /> Pickup Location
              </label>
              <input type="text" value={form.pickupLocation} placeholder="e.g. Julius Nyerere Airport"
                onChange={(e) => setForm({ ...form, pickupLocation: e.target.value })}
                className="w-full border border-gray-200 rounded-xl px-3 py-2.5 text-sm focus:ring-2 focus:ring-indigo-500" />
            </div>
          )}

          <div>
            <label className="text-xs font-semibold text-gray-500 uppercase tracking-wide flex items-center gap-1 mb-1.5">
              <MessageSquare className="w-3.5 h-3.5" /> Special Requests
            </label>
            <textarea rows="2" value={form.specialRequests} placeholder="Any special requests..."
              onChange={(e) => setForm({ ...form, specialRequests: e.target.value })}
              className="w-full border border-gray-200 rounded-xl px-3 py-2.5 text-sm focus:ring-2 focus:ring-indigo-500" />
          </div>

          <div className="bg-gray-50 rounded-xl p-4 border border-gray-100">
            <div className="flex justify-between text-sm text-gray-600">
              <span>TZS {Number(room.priceTzs).toLocaleString()} × {form.numberOfRooms} room(s) × {nights} night(s)</span>
              <span>TZS {estimatedTotal.toLocaleString()}</span>
            </div>
            <div className="border-t border-gray-200 mt-2 pt-2 flex justify-between font-bold text-gray-900">
              <span>Estimated Total</span>
              <span>TZS {estimatedTotal.toLocaleString()}</span>
            </div>
          </div>

          <button type="submit" disabled={loading}
            className="w-full bg-indigo-600 text-white py-3 rounded-xl font-bold hover:bg-indigo-700 transition disabled:opacity-50 disabled:cursor-not-allowed">
            {loading ? 'Processing...' : `Confirm Booking — TZS ${estimatedTotal.toLocaleString()}`}
          </button>
        </form>
      </div>
    </div>
  )
}
