import React from 'react';

const StatCard = ({ title, value, icon, color = 'primary', trend }) => {
  // Renamed to avoid conflicts with any global `colors` variable
  const colorMap = {
    primary: '#3b82f6',
    success: '#10b981',
    danger: '#ef4444',
    warning: '#f59e0b',
    info: '#06b6d4',
  };

  const cardStyle = {
    backgroundColor: 'white',
    borderRadius: '0.75rem',
    padding: '1.5rem',
    boxShadow: '0 1px 3px 0 rgba(0, 0, 0, 0.1)',
    border: '1px solid #e5e7eb',
    transition: 'transform 0.2s',
  };

  const iconContainerStyle = {
    width: '3rem',
    height: '3rem',
    borderRadius: '0.75rem',
    backgroundColor: `${colorMap[color]}15`, // ✅ Corrected template literal usage
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    marginBottom: '1rem',
  };

  const iconStyle = {
    color: colorMap[color],
    fontSize: '1.5rem',
  };

  return (
    <div style={cardStyle} className="stat-card">
      <div style={iconContainerStyle}>
        <span style={iconStyle}>{icon}</span>
      </div>
      <div>
        <p style={{ fontSize: '0.875rem', color: '#6b7280', marginBottom: '0.25rem' }}>
          {title}
        </p>
        <h3 style={{ fontSize: '1.875rem', fontWeight: '700', color: '#111827', margin: 0 }}>
          {value}
        </h3>
        {trend && (
          <p style={{ fontSize: '0.75rem', color: '#10b981', marginTop: '0.5rem' }}>
            {trend}
          </p>
        )}
      </div>
    </div>
  );
};

export default StatCard;
