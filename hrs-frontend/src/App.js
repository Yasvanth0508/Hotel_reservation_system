import { BrowserRouter, NavLink, Route, Routes } from 'react-router-dom';
import HotelPage from './pages/HotelPage';
import RoomPage from './pages/RoomPage';
import CustomerPage from './pages/CustomerPage';
import BookingPage from './pages/BookingPage';
import './App.css';

function App() {
  return (
    <BrowserRouter>
      <div className="app-shell">
        <header className="app-header">
          <h1>Hotel Reservation Frontend</h1>
          <nav>
            <NavLink to="/hotels">Hotels</NavLink>
            <NavLink to="/rooms">Rooms</NavLink>
            <NavLink to="/customers">Customers</NavLink>
            <NavLink to="/bookings">Bookings</NavLink>
          </nav>
        </header>
        <main className="page-content">
          <Routes>
            <Route path="/hotels" element={<HotelPage />} />
            <Route path="/rooms" element={<RoomPage />} />
            <Route path="/customers" element={<CustomerPage />} />
            <Route path="/bookings" element={<BookingPage />} />
            <Route path="*" element={<HotelPage />} />
          </Routes>
        </main>
      </div>
    </BrowserRouter>
  );
}

export default App;
