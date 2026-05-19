import React, { useEffect, useState } from 'react';
import { cancelBooking, createBooking, fetchBookings } from '../api';
import './BookingPage.css';

function BookingPage() {
  const [form, setForm] = useState({ customerId: '', roomId: '', checkInDate: '', checkOutDate: '' });
  const [bookings, setBookings] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    loadBookings();
  }, []);

  const loadBookings = () => {
    fetchBookings()
      .then((response) => setBookings(response.data))
      .catch(() => setError('Unable to load bookings'));
  };

  const handleChange = (event) => {
    setForm({ ...form, [event.target.name]: event.target.value });
  };

  const handleSubmit = (event) => {
    event.preventDefault();
    if (!form.customerId || !form.roomId || !form.checkInDate || !form.checkOutDate) {
      setError('All booking fields are required');
      return;
    }

    if (form.checkInDate >= form.checkOutDate) {
      setError('Check-out must be after check-in');
      return;
    }

    setError('');
    createBooking({
      customerId: Number(form.customerId),
      roomId: Number(form.roomId),
      checkInDate: form.checkInDate,
      checkOutDate: form.checkOutDate,
    })
      .then(() => {
        setForm({ customerId: '', roomId: '', checkInDate: '', checkOutDate: '' });
        loadBookings();
      })
      .catch(() => setError('Could not create booking'));
  };

  const handleCancel = (bookingId) => {
    cancelBooking(bookingId)
      .then(() => loadBookings())
      .catch(() => setError('Could not cancel booking'));
  };

  return (
    <div className="booking-page">
      <h2>Booking Management</h2>
      <form className="booking-form" onSubmit={handleSubmit}>
        <label>
          Customer ID
          <input name="customerId" type="number" value={form.customerId} onChange={handleChange} />
        </label>
        <label>
          Room ID
          <input name="roomId" type="number" value={form.roomId} onChange={handleChange} />
        </label>
        <label>
          Check-in Date
          <input name="checkInDate" type="date" value={form.checkInDate} onChange={handleChange} />
        </label>
        <label>
          Check-out Date
          <input name="checkOutDate" type="date" value={form.checkOutDate} onChange={handleChange} />
        </label>
        <button type="submit">Create Booking</button>
      </form>
      {error && <div className="page-error">{error}</div>}
      <table className="booking-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>Customer</th>
            <th>Room</th>
            <th>Check In</th>
            <th>Check Out</th>
            <th>Status</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          {bookings.map((booking) => (
            <tr key={booking.bookingId}>
              <td>{booking.bookingId}</td>
              <td>{booking.customerId}</td>
              <td>{booking.roomNumber || booking.roomId}</td>
              <td>{booking.checkInDate}</td>
              <td>{booking.checkOutDate}</td>
              <td>{booking.bookingStatus}</td>
              <td>
                {booking.bookingStatus !== 'CANCELLED' ? (
                  <button className="cancel-button" type="button" onClick={() => handleCancel(booking.bookingId)}>
                    Cancel
                  </button>
                ) : (
                  '—'
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default BookingPage;
