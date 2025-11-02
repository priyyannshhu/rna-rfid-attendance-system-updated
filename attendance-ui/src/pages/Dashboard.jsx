// src/pages/Dashboard.jsx
import React, { useState, useEffect } from 'react';
import { Users, CheckCircle, XCircle, DollarSign } from 'lucide-react';
import StatCard from '../components/StatCard';
import LoadingSpinner from '../components/LoadingSpinner';
import studentService from '../services/studentService';
import attendanceService from '../services/attendanceService';

const Dashboard = () => {
  const [loading, setLoading] = useState(true);
  const [stats, setStats] = useState({
    totalStudents: 0,
    todayPresent: 0,
    unpaidFees: 0,
    attendancePercentage: 0,
  });
  const [recentAttendance, setRecentAttendance] = useState([]);

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    try {
      setLoading(true);
      
      // Fetch all data in parallel
      const [students, todayAttendance, unpaidCount] = await Promise.all([
        studentService.getAllStudents(),
        attendanceService.getTodaysAttendance(),
        studentService.getUnpaidFeesCount(),
      ]);

      const attendancePercent = students.length > 0 
        ? Math.round((todayAttendance.length / students.length) * 100)
        : 0;

      setStats({
        totalStudents: students.length,
        todayPresent: todayAttendance.length,
        unpaidFees: unpaidCount,
        attendancePercentage: attendancePercent,
      });

      // Get recent 5 attendance records
      setRecentAttendance(todayAttendance.slice(0, 5));
    } catch (error) {
      console.error('Error fetching dashboard data:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <LoadingSpinner message="Loading dashboard..." />;
  }

  const containerStyle = {
    padding: '2rem',
  };

  const headerStyle = {
    marginBottom: '2rem',
  };

  const statsGridStyle = {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fit, minmax(250px, 1fr))',
    gap: '1.5rem',
    marginBottom: '2rem',
  };

  const cardStyle = {
    backgroundColor: 'white',
    borderRadius: '0.75rem',
    padding: '1.5rem',
    boxShadow: '0 1px 3px 0 rgba(0, 0, 0, 0.1)',
    border: '1px solid #e5e7eb',
  };

  const tableStyle = {
    width: '100%',
    borderCollapse: 'collapse',
  };

  return (
    <div style={containerStyle}>
      <div style={headerStyle}>
        <h1 style={{ fontSize: '2rem', fontWeight: '700', marginBottom: '0.5rem' }}>
          Dashboard
        </h1>
        <p style={{ color: '#6b7280', fontSize: '0.875rem' }}>
          Welcome back! Here's what's happening today.
        </p>
      </div>

      {/* Statistics Cards */}
      <div style={statsGridStyle}>
        <StatCard
          title="Total Students"
          value={stats.totalStudents}
          icon={<Users />}
          color="primary"
        />
        <StatCard
          title="Present Today"
          value={stats.todayPresent}
          icon={<CheckCircle />}
          color="success"
          trend={`${stats.attendancePercentage}% attendance`}
        />
        <StatCard
          title="Unpaid Fees"
          value={stats.unpaidFees}
          icon={<XCircle />}
          color="danger"
        />
        <StatCard
          title="Attendance Rate"
          value={`${stats.attendancePercentage}%`}
          icon={<DollarSign />}
          color="info"
        />
      </div>

      {/* Recent Attendance */}
      <div style={cardStyle}>
        <h2 style={{ fontSize: '1.25rem', fontWeight: '600', marginBottom: '1.5rem' }}>
          Recent Attendance (Today)
        </h2>
        
        {recentAttendance.length === 0 ? (
          <p style={{ color: '#6b7280', textAlign: 'center', padding: '2rem' }}>
            No attendance records yet today
          </p>
        ) : (
          <div style={{ overflowX: 'auto' }}>
            <table style={tableStyle}>
              <thead>
                <tr style={{ backgroundColor: '#f9fafb', borderBottom: '2px solid #e5e7eb' }}>
                  <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.75rem', fontWeight: '600', textTransform: 'uppercase', color: '#6b7280' }}>
                    Student Name
                  </th>
                  <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.75rem', fontWeight: '600', textTransform: 'uppercase', color: '#6b7280' }}>
                    RFID UID
                  </th>
                  <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.75rem', fontWeight: '600', textTransform: 'uppercase', color: '#6b7280' }}>
                    Check-in Time
                  </th>
                  <th style={{ padding: '1rem', textAlign: 'left', fontSize: '0.75rem', fontWeight: '600', textTransform: 'uppercase', color: '#6b7280' }}>
                    Status
                  </th>
                </tr>
              </thead>
              <tbody>
                {recentAttendance.map((record, index) => (
                  <tr key={index} style={{ borderBottom: '1px solid #e5e7eb' }}>
                    <td style={{ padding: '1rem' }}>
                      {record.student?.studentName || 'N/A'}
                    </td>
                    <td style={{ padding: '1rem', fontFamily: 'monospace', fontSize: '0.875rem' }}>
                      {record.rfidUid}
                    </td>
                    <td style={{ padding: '1rem' }}>
                      {record.checkInTime}
                    </td>
<td style={{ padding: '1rem' }}>
  <span
    className={`badge ${
      record.status === 'PRESENT' ? 'badge-success' : 'badge-warning'
    }`}
  >
    {record.status}
  </span>
</td>

                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

export default Dashboard;