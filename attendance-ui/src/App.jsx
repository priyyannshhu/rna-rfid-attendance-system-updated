// src/App.jsx
import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Navbar from './components/Navbar';
import Sidebar from './components/Sidebar';
import Dashboard from './pages/Dashboard';
import Schools from './pages/Schools';
import Students from './pages/Students';
import AddStudent from './pages/AddStudent';
import Attendance from './pages/Attendance';
import AttendanceReports from './pages/AttendanceReports';
import FeeManagement from './pages/FeeManagement';

function App() {
  const appStyle = {
    display: 'flex',
    minHeight: '100vh',
    backgroundColor: '#f9fafb',
  };

  const mainContentStyle = {
    flex: 1,
    display: 'flex',
    flexDirection: 'column',
  };

  return (
    <Router>
      <div style={appStyle}>
        <Sidebar />
        <div style={mainContentStyle}>
          <Navbar />
          <main style={{ flex: 1, overflow: 'auto' }}>
            <Routes>
              <Route path="/" element={<Dashboard />} />
              <Route path="/schools" element={<Schools />} />
              <Route path="/students" element={<Students />} />
              <Route path="/students/add" element={<AddStudent />} />
              <Route path="/students/edit/:id" element={<AddStudent />} />
              <Route path="/attendance" element={<Attendance />} />
              <Route path="/reports" element={<AttendanceReports />} />
              <Route path="/fees" element={<FeeManagement />} />
            </Routes>
          </main>
        </div>
      </div>
    </Router>
  );
}

export default App;