import React, { useEffect, useState } from 'react';
import { createCustomer, fetchCustomers } from '../api';
import './CustomerPage.css';

function CustomerPage() {
  const [form, setForm] = useState({ name: '', email: '', phoneNumber: '' });
  const [customers, setCustomers] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    loadCustomers();
  }, []);

  const loadCustomers = () => {
    fetchCustomers()
      .then((response) => setCustomers(response.data))
      .catch(() => setError('Unable to load customers'));
  };

  const handleChange = (event) => {
    setForm({ ...form, [event.target.name]: event.target.value });
  };

  const handleSubmit = (event) => {
    event.preventDefault();
    if (!form.name || !form.email || !form.phoneNumber) {
      setError('All customer fields are required');
      return;
    }

    setError('');
    createCustomer(form)
      .then(() => {
        setForm({ name: '', email: '', phoneNumber: '' });
        loadCustomers();
      })
      .catch(() => setError('Could not save customer'));
  };

  return (
    <div className="customer-page">
      <h2>Customer Management</h2>
      <form className="customer-form" onSubmit={handleSubmit}>
        <label>
          Name
          <input name="name" value={form.name} onChange={handleChange} />
        </label>
        <label>
          Email
          <input name="email" type="email" value={form.email} onChange={handleChange} />
        </label>
        <label>
          Phone Number
          <input name="phoneNumber" value={form.phoneNumber} onChange={handleChange} />
        </label>
        <button type="submit">Add Customer</button>
      </form>
      {error && <div className="page-error">{error}</div>}
      <table className="customer-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Email</th>
            <th>Phone</th>
          </tr>
        </thead>
        <tbody>
          {customers.map((customer) => (
            <tr key={customer.customerId}>
              <td>{customer.customerId}</td>
              <td>{customer.name}</td>
              <td>{customer.email}</td>
              <td>{customer.phoneNumber}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default CustomerPage;
