import React, { useEffect, useState } from 'react';
import { createRoom, fetchRooms } from '../api';
import './RoomPage.css';

function RoomPage() {
  const [form, setForm] = useState({ roomNumber: '', roomType: 'STANDARD', pricePerNight: '', isAvailable: true, hotelId: '' });
  const [rooms, setRooms] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    loadRooms();
  }, []);

  const loadRooms = () => {
    fetchRooms()
      .then((response) => setRooms(response.data))
      .catch(() => setError('Unable to load rooms'));
  };

  const handleChange = (event) => {
    const { name, value, type, checked } = event.target;
    setForm({
      ...form,
      [name]: type === 'checkbox' ? checked : value,
    });
  };

  const handleSubmit = (event) => {
    event.preventDefault();
    if (!form.roomNumber || !form.pricePerNight || !form.hotelId) {
      setError('Room number, price, and hotel ID are required');
      return;
    }

    setError('');
    createRoom({
      roomNumber: form.roomNumber,
      roomType: form.roomType,
      pricePerNight: Number(form.pricePerNight),
      isAvailable: form.isAvailable,
      hotelId: Number(form.hotelId),
    })
      .then(() => {
        setForm({ roomNumber: '', roomType: 'STANDARD', pricePerNight: '', isAvailable: true, hotelId: '' });
        loadRooms();
      })
      .catch(() => setError('Could not save room'));
  };

  return (
    <div className="room-page">
      <h2>Room Management</h2>
      <form className="room-form" onSubmit={handleSubmit}>
        <label>
          Room Number
          <input name="roomNumber" value={form.roomNumber} onChange={handleChange} />
        </label>
        <label>
          Room Type
          <select name="roomType" value={form.roomType} onChange={handleChange}>
            <option value="STANDARD">STANDARD</option>
            <option value="DELUXE">DELUXE</option>
            <option value="SUITE">SUITE</option>
          </select>
        </label>
        <label>
          Price per Night
          <input name="pricePerNight" type="number" min="0" step="0.01" value={form.pricePerNight} onChange={handleChange} />
        </label>
        <label className="checkbox-label">
          <input name="isAvailable" type="checkbox" checked={form.isAvailable} onChange={handleChange} />
          Available
        </label>
        <label>
          Hotel ID
          <input name="hotelId" type="number" value={form.hotelId} onChange={handleChange} />
        </label>
        <button type="submit">Add Room</button>
      </form>
      {error && <div className="page-error">{error}</div>}
      <table className="room-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>Number</th>
            <th>Type</th>
            <th>Price</th>
            <th>Available</th>
            <th>Hotel ID</th>
          </tr>
        </thead>
        <tbody>
          {rooms.map((room) => (
            <tr key={room.roomId}>
              <td>{room.roomId}</td>
              <td>{room.roomNumber}</td>
              <td>{room.roomType}</td>
              <td>{room.pricePerNight}</td>
              <td>{room.isAvailable ? 'Yes' : 'No'}</td>
              <td>{room.hotelId}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default RoomPage;
