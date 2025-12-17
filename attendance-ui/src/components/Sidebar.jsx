// ============================================
// Sidebar.jsx - ENHANCED with Role-Based Menu
// Location: src/components/Sidebar.jsx
// ============================================
import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import { 
  LayoutDashboard, 
  School, 
  Users, 
  ClipboardList, 
  FileText, 
  DollarSign,
  Settings,
  Shield,
  Building2
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const Sidebar = () => {
  const location = useLocation();
  const { user, isSuperAdmin } = useAuth();

  const sidebarStyle = {
    width: '260px',
    backgroundColor: 'white',
    borderRight: '1px solid #e5e7eb',
    height: '100vh',
    position: 'sticky',
    top: 0,
    display: 'flex',
    flexDirection: 'column',
  };

  // Define menu items with role restrictions
  const menuItems = [
    { 
      path: '/', 
      icon: LayoutDashboard, 
      label: 'Dashboard',
      roles: ['SUPER_ADMIN', 'SCHOOL_ADMIN']
    },
    { 
      path: '/schools', 
      icon: Building2, 
      label: 'Schools',
      roles: ['SUPER_ADMIN'], // Only Super Admin
      badge: 'Admin'
    },
    { 
      path: '/students', 
      icon: Users, 
      label: 'Students',
      roles: ['SUPER_ADMIN', 'SCHOOL_ADMIN']
    },
    { 
      path: '/attendance', 
      icon: ClipboardList, 
      label: 'Attendance',
      roles: ['SUPER_ADMIN', 'SCHOOL_ADMIN']
    },
    { 
      path: '/reports', 
      icon: FileText, 
      label: 'Reports',
      roles: ['SUPER_ADMIN', 'SCHOOL_ADMIN']
    },
    { 
      path: '/fees', 
      icon: DollarSign, 
      label: 'Fee Management',
      roles: ['SUPER_ADMIN', 'SCHOOL_ADMIN']
    },
  ];

  // Filter menu items based on user role
  const visibleMenuItems = menuItems.filter(item => 
    item.roles.includes(user?.role)
  );

  const MenuItem = ({ item }) => {
    const isActive = location.pathname === item.path;
    const Icon = item.icon;

    const menuItemStyle = {
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'space-between',
      gap: '0.75rem',
      padding: '0.875rem 1.5rem',
      color: isActive ? '#3b82f6' : '#6b7280',
      backgroundColor: isActive ? '#eff6ff' : 'transparent',
      borderLeft: isActive ? '3px solid #3b82f6' : '3px solid transparent',
      textDecoration: 'none',
      fontSize: '0.875rem',
      fontWeight: isActive ? '600' : '500',
      transition: 'all 0.2s',
      cursor: 'pointer',
    };

    const badgeStyle = {
      fontSize: '0.625rem',
      padding: '0.125rem 0.5rem',
      borderRadius: '9999px',
      backgroundColor: '#dbeafe',
      color: '#1e40af',
      fontWeight: '600',
    };

    return (
      <Link to={item.path} style={menuItemStyle}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
          <Icon size={20} />
          <span>{item.label}</span>
        </div>
        {item.badge && <span style={badgeStyle}>{item.badge}</span>}
      </Link>
    );
  };

  return (
    <aside style={sidebarStyle}>
      {/* Logo Section */}
      <div style={{ padding: '1.5rem' }}>
        <div style={{ 
          display: 'flex', 
          alignItems: 'center', 
          gap: '0.75rem',
          marginBottom: '2rem'
        }}>
          <div style={{
            width: '40px',
            height: '40px',
            borderRadius: '0.5rem',
            backgroundColor: isSuperAdmin() ? '#3b82f6' : '#10b981',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            color: 'white',
            fontWeight: '700',
            fontSize: '1.25rem',
          }}>
            {isSuperAdmin() ? '👑' : '🏫'}
          </div>
          <div>
            <p style={{ fontSize: '0.875rem', fontWeight: '600', margin: 0 }}>
              {isSuperAdmin() ? 'Super Admin' : user?.schoolName?.substring(0, 15)}
            </p>
            <p style={{ fontSize: '0.75rem', color: '#6b7280', margin: 0 }}>
              {isSuperAdmin() ? 'All Schools' : 'School Panel'}
            </p>
          </div>
        </div>

        {/* Role Badge */}
        <div style={{
          padding: '0.75rem',
          borderRadius: '0.5rem',
          backgroundColor: isSuperAdmin() ? '#eff6ff' : '#d1fae5',
          border: `1px solid ${isSuperAdmin() ? '#bfdbfe' : '#a7f3d0'}`,
          marginBottom: '1rem',
        }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            {isSuperAdmin() ? (
              <Shield size={16} color="#3b82f6" />
            ) : (
              <School size={16} color="#10b981" />
            )}
            <span style={{ 
              fontSize: '0.75rem', 
              fontWeight: '600',
              color: isSuperAdmin() ? '#1e40af' : '#065f46'
            }}>
              {isSuperAdmin() ? 'Full Access' : `${user?.username}`}
            </span>
          </div>
        </div>
      </div>

      {/* Navigation Menu */}
      <nav style={{ flex: 1 }}>
        <div style={{ 
          padding: '0 1.5rem', 
          marginBottom: '0.5rem',
          fontSize: '0.75rem',
          fontWeight: '600',
          textTransform: 'uppercase',
          color: '#9ca3af',
          letterSpacing: '0.05em'
        }}>
          Menu
        </div>
        {visibleMenuItems.map((item) => (
          <MenuItem key={item.path} item={item} />
        ))}
      </nav>

      {/* Footer Section */}
      <div style={{ padding: '1.5rem', borderTop: '1px solid #e5e7eb' }}>
        <div style={{
          display: 'flex',
          alignItems: 'center',
          gap: '0.75rem',
          cursor: 'pointer',
          color: '#6b7280',
          fontSize: '0.875rem',
          padding: '0.5rem',
          borderRadius: '0.5rem',
          transition: 'background-color 0.2s',
        }}
        onMouseEnter={(e) => e.currentTarget.style.backgroundColor = '#f3f4f6'}
        onMouseLeave={(e) => e.currentTarget.style.backgroundColor = 'transparent'}
        >
          <Settings size={20} />
          <span>Settings</span>
        </div>

        {/* System Info */}
        <div style={{ 
          marginTop: '1rem',
          padding: '0.75rem',
          backgroundColor: '#f9fafb',
          borderRadius: '0.5rem',
          fontSize: '0.75rem',
          color: '#6b7280'
        }}>
          <p style={{ margin: 0, marginBottom: '0.25rem' }}>
            <strong>System:</strong> v2.0 Enhanced
          </p>
          <p style={{ margin: 0 }}>
            <strong>User:</strong> {user?.username}
          </p>
        </div>
      </div>
    </aside>
  );
};

export default Sidebar;