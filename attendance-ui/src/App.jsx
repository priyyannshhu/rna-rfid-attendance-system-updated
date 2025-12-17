// src/App.jsx
import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';

import Login from './pages/Login';
import Navbar from './components/Navbar';
import Sidebar from './components/Sidebar';
import LoadingSpinner from './components/LoadingSpinner';

import Dashboard from './pages/Dashboard';
import Schools from './pages/Schools';
import Students from './pages/Students';
import AddStudent from './pages/AddStudent';
import Attendance from './pages/Attendance';
import AttendanceReports from './pages/AttendanceReports';
import FeeManagement from './pages/FeeManagement';

/* =========================
   Protected Route Component
========================= */
const ProtectedRoute = ({ children }) => {
  const { isAuthenticated, loading } = useAuth();

  if (loading) {
    return <LoadingSpinner message="Loading..." />;
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  return children;
};

/* =========================
   App Layout
========================= */
function AppLayout() {
  const appStyle = {
    display: 'flex',
    minHeight: '100vh',
    backgroundColor: 'var(--gray-50)',
  };

  const mainContentStyle = {
    flex: 1,
    display: 'flex',
    flexDirection: 'column',
  };

  return (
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
  );
}

/* =========================
   Main App Component
========================= */
function App() {
  return (
    <AuthProvider>
      <Router>
        <Routes>
          {/* Public Route */}
          <Route path="/login" element={<Login />} />

          {/* Protected Routes */}
          <Route
            path="/*"
            element={
              <ProtectedRoute>
                <AppLayout />
              </ProtectedRoute>
            }
          />
        </Routes>
      </Router>
    </AuthProvider>
  );
}

export default App;
