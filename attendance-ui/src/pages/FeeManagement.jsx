// src/pages/FeeManagement.jsx
import React, { useState, useEffect } from 'react';
import { DollarSign, CheckCircle } from 'lucide-react';
import LoadingSpinner from '../components/LoadingSpinner';
import studentService from '../services/studentService';

const FeeManagement = () => {
  const [unpaidStudents, setUnpaidStudents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [updating, setUpdating] = useState(null);

  useEffect(() => {
    fetchUnpaidStudents();
  }, []);

  const fetchUnpaidStudents = async () => {
    try {
      setLoading(true);
      const data = await studentService.getUnpaidFees();
      setUnpaidStudents(data);
    } catch (error) {
      console.error('Error fetching unpaid fees:', error);
    } finally {
      setLoading(false);
    }
  };

const calculateDaysOverdue = (dueDate) => {
  if (!dueDate) return 'N/A';
  const due = new Date(dueDate);
  const today = new Date();
  const diffTime = today - due;
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
  return diffDays > 0 ? `${diffDays} days` : 'Not overdue';
};

const handleMarkAsPaid = async (studentId, studentName) => {
  if (window.confirm(`Mark fee as PAID for ${studentName}?`)) {
    try {
      setUpdating(studentId);
      await studentService.updateFeeStatus(studentId, 'YES');
      alert('Fee status updated successfully!');
      fetchUnpaidStudents();
    } catch (error) {
      console.error('Error updating fee status:', error);
      alert('Failed to update fee status');
    } finally {
      setUpdating(null);
    }
  }
};


  if (loading) {
    return <LoadingSpinner message="Loading fee management..." />;
  }

  const containerStyle = {
    padding: '2rem',
  };

  const headerStyle = {
    marginBottom: '2rem',
  };

  const statsBoxStyle = {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))',
    gap: '1.5rem',
    marginBottom: '2rem',
  };

  const statCardStyle = {
    backgroundColor: 'white',
    borderRadius: '0.75rem',
    padding: '1.5rem',
    boxShadow: '0 1px 3px 0 rgba(0, 0, 0, 0.1)',
    border: '1px solid #e5e7eb',
  };

  const cardStyle = {
    backgroundColor: 'white',
    borderRadius: '0.75rem',
    padding: '1.5rem',
    boxShadow: '0 1px 3px 0 rgba(0, 0, 0, 0.1)',
    border: '1px solid #e5e7eb',
  };

  const totalAmount = unpaidStudents.reduce((sum, student) => 
    sum + parseFloat(student.feeAmount || 0), 0
  );

  return (
    <div style={containerStyle}>
      <div style={headerStyle}>
        <h1 style={{ fontSize: '2rem', fontWeight: '700', marginBottom: '0.5rem' }}>
          Fee Management
        </h1>
        <p style={{ color: '#6b7280', fontSize: '0.875rem' }}>
          Manage student fee payments and track outstanding dues
        </p>
      </div>

      {/* Statistics */}
      <div style={statsBoxStyle}>
        <div style={statCardStyle}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', marginBottom: '0.5rem' }}>
            <DollarSign size={24} color="#ef4444" />
            <span style={{ fontSize: '0.875rem', color: '#6b7280' }}>Unpaid Students</span>
          </div>
          <h2 style={{ fontSize: '2rem', fontWeight: '700', color: '#ef4444', margin: 0 }}>
            {unpaidStudents.length}
          </h2>
        </div>

        <div style={statCardStyle}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', marginBottom: '0.5rem' }}>
            <DollarSign size={24} color="#f59e0b" />
            <span style={{ fontSize: '0.875rem', color: '#6b7280' }}>Total Outstanding</span>
          </div>
          <h2 style={{ fontSize: '2rem', fontWeight: '700', color: '#f59e0b', margin: 0 }}>
            ₹{totalAmount.toLocaleString()}
          </h2>
        </div>
      </div>

      {/* Unpaid Students Table */}
      <div style={cardStyle}>
        <h2 style={{ fontSize: '1.25rem', fontWeight: '600', marginBottom: '1.5rem' }}>
          Students with Unpaid Fees
        </h2>

        {unpaidStudents.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '3rem', color: '#6b7280' }}>
            <CheckCircle size={48} color="#10b981" style={{ margin: '0 auto 1rem' }} />
            <p style={{ fontSize: '1.25rem', marginBottom: '0.5rem' }}>
              All fees are paid!
            </p>
            <p style={{ fontSize: '0.875rem' }}>
              There are no outstanding fee payments
            </p>
          </div>
        ) : (
          <div style={{ overflowX: 'auto' }}>
            <table className="table">
              <thead>
                <tr>
                  <th>Student Name</th>
                  <th>Class & Section</th>
                  <th>Roll No.</th>
                  <th>Fee Amount</th>
                  <th>Due Date</th>
                  <th>Days Overdue</th>
                  <th>Parent Phone</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {unpaidStudents.map((student) => {
                  const daysOverdue = calculateDaysOverdue(student.feeDueDate);
                  const isOverdue = daysOverdue !== 'N/A' && daysOverdue !== 'Not overdue';
                  
                  return (
                    <tr key={student.id}>
                      <td style={{ fontWeight: '500' }}>{student.studentName}</td>
                      <td>
                        {student.classEntity?.className} - {student.section?.sectionName}
                      </td>
                      <td>{student.rollNumber}</td>
                      <td style={{ fontWeight: '600', color: '#ef4444' }}>
                        ₹{parseFloat(student.feeAmount || 0).toLocaleString()}
                      </td>
                      <td>{student.feeDueDate || 'Not set'}</td>
<td>
  <span className={`badge ${isOverdue ? 'badge-danger' : 'badge-warning'}`}>
    {daysOverdue}
  </span>
</td>

                      <td>{student.parentPhone}</td>
                      <td>
                        <button
                          className="btn btn-success"
                          onClick={() => handleMarkAsPaid(student.id, student.studentName)}
                          disabled={updating === student.id}
                          style={{ padding: '0.5rem 1rem', fontSize: '0.75rem' }}
                        >
                          <CheckCircle size={14} />
                          {updating === student.id ? 'Updating...' : 'Mark Paid'}
                        </button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

export default FeeManagement;