import React from 'react';
import { useAuth } from '../context/AuthContext';
import { LogOut, User, School } from 'lucide-react';

const Navbar = () => {
  const { user, logout, getSchoolName } = useAuth();

  const navbarStyle = {
    backgroundColor: 'white',
    borderBottom: '1px solid var(--gray-200)',
    padding: '1rem 2rem',
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    position: 'sticky',
    top: 0,
    zIndex: 50,
    boxShadow: 'var(--shadow)',
    fontFamily: 'Poppins, sans-serif',
  };

  const schoolBadgeStyle = {
    display: 'flex',
    alignItems: 'center',
    gap: '0.5rem',
    padding: '0.5rem 1rem',
    background: 'linear-gradient(135deg, var(--primary-bg) 0%, var(--info-bg) 100%)',
    borderRadius: 'var(--radius-full)',
    fontSize: '0.875rem',
    fontWeight: '600',
    color: 'var(--primary-dark)',
  };

  const userSectionStyle = {
    display: 'flex',
    alignItems: 'center',
    gap: '1.5rem',
  };

  const userInfoStyle = {
    textAlign: 'right',
  };

  const logoutButtonStyle = {
    padding: '0.625rem 1.25rem',
    background: 'linear-gradient(135deg, var(--danger) 0%, var(--danger-dark) 100%)',
    color: 'white',
    border: 'none',
    borderRadius: 'var(--radius-md)',
    cursor: 'pointer',
    display: 'flex',
    alignItems: 'center',
    gap: '0.5rem',
    fontSize: '0.875rem',
    fontWeight: '600',
    transition: 'var(--transition)',
  };

  return (
    <nav style={navbarStyle}>
      <div style={{ display: 'flex', alignItems: 'center', gap: '1.5rem' }}>
        <h1 style={{
          fontSize: '1.5rem',
          fontWeight: '700',
          background: 'linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%)',
          WebkitBackgroundClip: 'text',
          WebkitTextFillColor: 'transparent',
          margin: 0,
        }}>
          🎓 Attendance System
        </h1>
        
        <div style={schoolBadgeStyle}>
          <School size={16} />
          <span>{getSchoolName()}</span>
        </div>
      </div>

      <div style={userSectionStyle}>
        <div style={userInfoStyle}>
          <p style={{
            fontSize: '0.875rem',
            fontWeight: '600',
            margin: 0,
            color: 'var(--gray-900)',
          }}>
            {user?.fullName}
          </p>
          <p style={{
            fontSize: '0.75rem',
            color: 'var(--gray-600)',
            margin: 0,
          }}>
            {user?.role === 'SUPER_ADMIN' ? '👑 Super Admin' : '🏫 School Admin'}
          </p>
        </div>

        <button
          onClick={logout}
          style={logoutButtonStyle}
          onMouseOver={(e) => {
            e.target.style.transform = 'translateY(-2px)';
            e.target.style.boxShadow = 'var(--shadow-lg)';
          }}
          onMouseOut={(e) => {
            e.target.style.transform = 'translateY(0)';
            e.target.style.boxShadow = 'none';
          }}
        >
          <LogOut size={16} />
          Logout
        </button>
      </div>
    </nav>
  );
};

export default Navbar;