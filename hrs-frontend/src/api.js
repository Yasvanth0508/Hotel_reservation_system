import axios from 'axios';

const BASE_URL = '/api';

export const fetchHotels = () => axios.get(`${BASE_URL}/hotels`);
export const createHotel = (hotel) => axios.post(`${BASE_URL}/hotels`, hotel);

export const fetchRooms = () => axios.get(`${BASE_URL}/rooms`);
export const createRoom = (room) => axios.post(`${BASE_URL}/rooms`, room);

export const fetchCustomers = () => axios.get(`${BASE_URL}/customers`);
export const createCustomer = (customer) => axios.post(`${BASE_URL}/customers`, customer);

export const fetchBookings = () => axios.get(`${BASE_URL}/bookings`);
export const createBooking = (booking) => axios.post(`${BASE_URL}/bookings`, booking);
export const cancelBooking = (bookingId) => axios.post(`${BASE_URL}/bookings/${bookingId}/cancel`);
