// src/pages/AttendanceReports.jsx
import React, { useState } from 'react';
import { Calendar, Download, Search } from 'lucide-react';
import attendanceService from '../services/attendanceService';

const AttendanceReports = () => {
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [reports, setReports] = useState([]);
  const [loading, setLoading] = useState(false);

  const handleSearch = async () => {
    if (!startDate || !endDate) {
      alert('Please select both start and end dates');
      return;
    }

    try {
      setLoading(true);
      const data = await attendanceService.getAttendanceByRange(startDate, endDate);
      setReports(data);
    } catch (error) {
      console.error('Error fetching reports:', error);
      alert('Failed to fetch reports');
    } finally {
      setLoading(false);
    }
  };

  const handleExport = () => {
    if (reports.length === 0) return;

    const headers = ['Date', 'Student Name', 'RFID UID', 'Check-in Time', 'Status'];
    const rows = reports.map(record => [
      record.attendanceDate,
      record.student?.studentName || 'N/A',
      record.rfidUid,
      record.checkInTime,
      record.status,
    ]);

    const csvContent = [
      headers.join(','),
      ...rows.map(row => row.join(','))
    ].join('\n');

    const blob = new Blob([csvContent], { type: 'text/csv' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `attendance_report_${startDate}_to_${endDate}.csv`;
    a.click();
  };

  const containerStyle = {
    padding: '2rem',
  };

  const cardStyle = {
    backgroundColor: 'white',
    borderRadius: '0.75rem',
    padding: '1.5rem',
    boxShadow: '0 1px 3px 0 rgba(0, 0, 0, 0.1)',
    border: '1px solid #e5e7eb',
    marginBottom: '2rem',
  };

  const filterBoxStyle = {
    display: 'flex',
    gap: '1rem',
    alignItems: 'end',
    flexWrap: 'wrap',
  };

  return (
    <div style={containerStyle}>
      <div style={{ marginBottom: '2rem' }}>
        <h1 style={{ fontSize: '2rem', fontWeight: '700', marginBottom: '0.5rem' }}>
          Attendance Reports
        </h1>
        <p style={{ color: '#6b7280', fontSize: '0.875rem' }}>
          Generate and download attendance reports by date range
        </p>
      </div>

      {/* Filter Section */}
      <div style={cardStyle}>
        <h3 style={{ fontSize: '1.125rem', fontWeight: '600', marginBottom: '1rem' }}>
          Select Date Range
        </h3>
        
        <div style={filterBoxStyle}>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label className="form-label">Start Date</label>
            <input
              type="date"
              value={startDate}
              onChange={(e) => setStartDate(e.target.value)}
              className="form-input"
              style={{ width: '200px' }}
            />
          </div>

          <div className="form-group" style={{ marginBottom: 0 }}>
            <label className="form-label">End Date</label>
            <input
              type="date"
              value={endDate}
              onChange={(e) => setEndDate(e.target.value)}
              className="form-input"
              style={{ width: '200px' }}
            />
          </div>

          <button
            className="btn btn-primary"
            onClick={handleSearch}
            disabled={loading}
          >
            <Search size={18} />
            {loading ? 'Searching...' : 'Search'}
          </button>

          <button
            className="btn btn-success"
            onClick={handleExport}
            disabled={reports.length === 0}
          >
            <Download size={18} />
            Export CSV
          </button>
        </div>
      </div>

      {/* Results */}
      {reports.length > 0 && (
        <div style={cardStyle}>
          <h3 style={{ fontSize: '1.125rem', fontWeight: '600', marginBottom: '1rem' }}>
            Results ({reports.length} records)
          </h3>

          <div style={{ overflowX: 'auto' }}>
            <table className="table">
              <thead>
                <tr>
                  <th>Date</th>
                  <th>Student Name</th>
                  <th>RFID UID</th>
                  <th>Class & Section</th>
                  <th>Check-in Time</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {reports.map((record, index) => (
                  <tr key={index}>
                    <td>{record.attendanceDate}</td>
                    <td style={{ fontWeight: '500' }}>
                      {record.student?.studentName || 'N/A'}
                    </td>
                    <td style={{ fontFamily: 'monospace', fontSize: '0.875rem' }}>
                      {record.rfidUid}
                    </td>
                    <td>
                      {record.student?.classEntity?.className} - {record.student?.section?.sectionName}
                    </td>
                    <td>{record.checkInTime}</td>
                    <td>
                      <span className={`badge ${
                        record.status === 'PRESENT' ? 'badge-success' :
                        record.status === 'LATE' ? 'badge-warning' : 'badge-danger'
                      }`}>
                        {record.status}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
};

export default AttendanceReports;