// src/pages/Schools.jsx
import React, { useState, useEffect } from 'react';
import { Plus } from 'lucide-react';
import LoadingSpinner from '../components/LoadingSpinner';
import schoolService from '../services/schoolService';

const Schools = () => {
  const [schools, setSchools] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchSchools();
  }, []);

  const fetchSchools = async () => {
    try {
      setLoading(true);
      const data = await schoolService.getAllSchools();
      setSchools(data);
    } catch (error) {
      console.error('Error fetching schools:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <LoadingSpinner message="Loading schools..." />;
  }

  const containerStyle = {
    padding: '2rem',
  };

  const headerStyle = {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: '2rem',
  };

  const gridStyle = {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))',
    gap: '1.5rem',
  };

  const schoolCardStyle = {
    backgroundColor: 'white',
    borderRadius: '0.75rem',
    padding: '1.5rem',
    boxShadow: '0 1px 3px 0 rgba(0, 0, 0, 0.1)',
    border: '1px solid #e5e7eb',
    transition: 'transform 0.2s',
    cursor: 'pointer',
  };

  return (
    <div style={containerStyle}>
      <div style={headerStyle}>
        <div>
          <h1 style={{ fontSize: '2rem', fontWeight: '700', marginBottom: '0.5rem' }}>
            Schools
          </h1>
          <p style={{ color: '#6b7280', fontSize: '0.875rem' }}>
            Total: {schools.length} schools
          </p>
        </div>
        <button className="btn btn-primary">
          <Plus size={18} />
          Add School
        </button>
      </div>

      <div style={gridStyle}>
        {schools.map((school) => (
          <div key={school.id} style={schoolCardStyle}>
            <h3 style={{ fontSize: '1.25rem', fontWeight: '600', marginBottom: '0.5rem' }}>
              {school.schoolName}
            </h3>
            <p style={{ fontSize: '0.875rem', color: '#6b7280', marginBottom: '1rem' }}>
              Code: {school.schoolCode}
            </p>
            <div style={{ fontSize: '0.875rem', color: '#6b7280' }}>
              <p>📍 {school.address}</p>
              <p>📞 {school.phone}</p>
              <p>👤 Principal: {school.principalName}</p>
            </div>
            <div style={{ marginTop: '1rem' }}>
              <span className={`badge ${school.isActive ? 'badge-success' : 'badge-danger'}`}>
                {school.isActive ? 'Active' : 'Inactive'}
              </span>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

export default Schools;