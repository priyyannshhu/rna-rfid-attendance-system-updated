// src/components/Navbar.jsx
import React from 'react';
import { Bell, User, Search } from 'lucide-react';

const Navbar = () => {
  const navbarStyle = {
    backgroundColor: 'white',
    borderBottom: '1px solid #e5e7eb',
    padding: '1rem 2rem',
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    position: 'sticky',
    top: 0,
    zIndex: 50,
    boxShadow: '0 1px 3px 0 rgba(0, 0, 0, 0.1)',
  };

  const searchContainerStyle = {
    display: 'flex',
    alignItems: 'center',
    backgroundColor: '#f9fafb',
    borderRadius: '0.5rem',
    padding: '0.5rem 1rem',
    flex: 1,
    maxWidth: '400px',
    marginLeft: '2rem',
  };

  const searchInputStyle = {
    border: 'none',
    backgroundColor: 'transparent',
    marginLeft: '0.5rem',
    outline: 'none',
    width: '100%',
    fontSize: '0.875rem',
  };

  const rightSectionStyle = {
    display: 'flex',
    alignItems: 'center',
    gap: '1.5rem',
  };

  const iconButtonStyle = {
    width: '2.5rem',
    height: '2.5rem',
    borderRadius: '50%',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    cursor: 'pointer',
    transition: 'background-color 0.2s',
    backgroundColor: 'transparent',
  };

  return (
    <nav style={navbarStyle}>
      <div style={{ display: 'flex', alignItems: 'center', flex: 1 }}>
        <h1 style={{ fontSize: '1.5rem', fontWeight: '700', color: '#3b82f6', margin: 0 }}>
          🎓 Attendance System
        </h1>
        
        <div style={searchContainerStyle}>
          <Search size={18} color="#6b7280" />
          <input
            type="text"
            placeholder="Search students, classes..."
            style={searchInputStyle}
          />
        </div>
      </div>

      <div style={rightSectionStyle}>
        <div style={iconButtonStyle}>
          <Bell size={20} color="#6b7280" />
        </div>
        <div style={iconButtonStyle}>
          <User size={20} color="#6b7280" />
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
          <div>
            <p style={{ fontSize: '0.875rem', fontWeight: '500', margin: 0 }}>Admin User</p>
            <p style={{ fontSize: '0.75rem', color: '#6b7280', margin: 0 }}>admin@school.com</p>
          </div>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;