import React, { useEffect, useState } from 'react';
import { createHotel, fetchHotels } from '../api';
import './HotelPage.css';

function HotelPage() {
  const [form, setForm] = useState({ name: '', location: '', rating: '' });
  const [hotels, setHotels] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    loadHotels();
  }, []);

  const loadHotels = () => {
    fetchHotels()
      .then((response) => setHotels(response.data))
      .catch(() => setError('Unable to load hotels'));
  };

  const handleChange = (event) => {
    setForm({ ...form, [event.target.name]: event.target.value });
  };

  const handleSubmit = (event) => {
    event.preventDefault();
    if (!form.name || !form.location || !form.rating) {
      setError('All hotel fields are required');
      return;
    }

    setError('');
    createHotel({
      name: form.name,
      location: form.location,
      rating: Number(form.rating),
    })
      .then(() => {
        setForm({ name: '', location: '', rating: '' });
        loadHotels();
      })
      .catch(() => setError('Could not save hotel'));
  };

  return (
    <div className="hotel-page">
      <h2>Hotel Management</h2>
      <form className="hotel-form" onSubmit={handleSubmit}>
        <label>
          Name
          <input name="name" value={form.name} onChange={handleChange} />
        </label>
        <label>
          Location
          <input name="location" value={form.location} onChange={handleChange} />
        </label>
        <label>
          Rating
          <input name="rating" type="number" min="0" max="5" value={form.rating} onChange={handleChange} />
        </label>
        <button type="submit">Add Hotel</button>
      </form>
      {error && <div className="page-error">{error}</div>}
      <table className="hotel-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Location</th>
            <th>Rating</th>
          </tr>
        </thead>
        <tbody>
          {hotels.map((hotel) => (
            <tr key={hotel.hotelId}>
              <td>{hotel.hotelId}</td>
              <td>{hotel.name}</td>
              <td>{hotel.location}</td>
              <td>{hotel.rating}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default HotelPage;
