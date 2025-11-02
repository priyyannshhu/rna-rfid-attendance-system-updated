// src/components/Sidebar.jsx
import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import { 
  LayoutDashboard, 
  School, 
  Users, 
  ClipboardList, 
  FileText, 
  DollarSign,
  Settings
} from 'lucide-react';

const Sidebar = () => {
  const location = useLocation();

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

  const menuItems = [
    { path: '/', icon: LayoutDashboard, label: 'Dashboard' },
    { path: '/schools', icon: School, label: 'Schools' },
    { path: '/students', icon: Users, label: 'Students' },
    { path: '/attendance', icon: ClipboardList, label: 'Attendance' },
    { path: '/reports', icon: FileText, label: 'Reports' },
    { path: '/fees', icon: DollarSign, label: 'Fee Management' },
  ];

  const MenuItem = ({ item }) => {
    const isActive = location.pathname === item.path;
    const Icon = item.icon;

    const menuItemStyle = {
      display: 'flex',
      alignItems: 'center',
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

    return (
      <Link to={item.path} style={menuItemStyle}>
        <Icon size={20} />
        <span>{item.label}</span>
      </Link>
    );
  };

  return (
    <aside style={sidebarStyle}>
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
            backgroundColor: '#3b82f6',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            color: 'white',
            fontWeight: '700',
          }}>
            AS
          </div>
          <div>
            <p style={{ fontSize: '0.875rem', fontWeight: '600', margin: 0 }}>
              Attendance
            </p>
            <p style={{ fontSize: '0.75rem', color: '#6b7280', margin: 0 }}>
              Management
            </p>
          </div>
        </div>
      </div>

      <nav style={{ flex: 1 }}>
        {menuItems.map((item) => (
          <MenuItem key={item.path} item={item} />
        ))}
      </nav>

      <div style={{ padding: '1.5rem', borderTop: '1px solid #e5e7eb' }}>
        <div style={{
          display: 'flex',
          alignItems: 'center',
          gap: '0.75rem',
          cursor: 'pointer',
          color: '#6b7280',
          fontSize: '0.875rem',
        }}>
          <Settings size={20} />
          <span>Settings</span>
        </div>
      </div>
    </aside>
  );
};

export default Sidebar;