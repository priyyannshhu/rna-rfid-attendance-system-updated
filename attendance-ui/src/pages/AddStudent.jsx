// src/pages/AddStudent.jsx
import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { ArrowLeft, CreditCard, Save } from 'lucide-react';
import schoolService from '../services/schoolService';
import studentService from '../services/studentService';

const AddStudent = () => {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [schools, setSchools] = useState([]);
  const [classes, setClasses] = useState([]);
  const [sections, setSections] = useState([]);
  const [scanning, setScanning] = useState(false);

  const [formData, setFormData] = useState({
    rfidUid: '',
    studentName: '',
    rollNumber: '',
    dateOfBirth: '',
    gender: 'Male',
    phone: '',
    parentPhone: '',
    email: '',
    address: '',
    schoolId: '',
    classId: '',
    sectionId: '',
    admissionDate: new Date().toISOString().split('T')[0],
    feePaid: 'YES',
    feeAmount: '5000',
    feeDueDate: '',
  });

  useEffect(() => {
    fetchSchools();
  }, []);

  const fetchSchools = async () => {
    try {
      const data = await schoolService.getAllSchools();
      setSchools(data);
    } catch (error) {
      console.error('Error fetching schools:', error);
    }
  };

  const fetchClasses = async (schoolId) => {
    try {
      const data = await schoolService.getClassesBySchool(schoolId);
      setClasses(data);
      setSections([]);
    } catch (error) {
      console.error('Error fetching classes:', error);
    }
  };

  const fetchSections = async (classId) => {
    try {
      const data = await schoolService.getSectionsByClass(classId);
      setSections(data);
    } catch (error) {
      console.error('Error fetching sections:', error);
    }
  };

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));

    // Fetch related data when selections change
    if (name === 'schoolId') {
      fetchClasses(value);
      setFormData(prev => ({ ...prev, classId: '', sectionId: '' }));
    } else if (name === 'classId') {
      fetchSections(value);
      setFormData(prev => ({ ...prev, sectionId: '' }));
    }
  };

  const simulateScan = () => {
    setScanning(true);
    // Simulate RFID scan - In real implementation, this would call ESP32
    setTimeout(() => {
      const mockUID = Math.random().toString(16).substr(2, 8).toUpperCase();
      setFormData(prev => ({ ...prev, rfidUid: mockUID }));
      setScanning(false);
      alert('Card scanned successfully!');
    }, 2000);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!formData.rfidUid) {
      alert('RFID UID is required!');
      return;
    }

    try {
      setLoading(true);
      
      // Convert string IDs to objects for backend
      const studentData = {
        ...formData,
        school: { id: parseInt(formData.schoolId) },
        classEntity: { id: parseInt(formData.classId) },
        section: { id: parseInt(formData.sectionId) },
      };

      await studentService.createStudent(studentData);
      alert('Student added successfully!');
      navigate('/students');
    } catch (error) {
      console.error('Error creating student:', error);
      alert('Failed to add student: ' + (error.response?.data?.message || error.message));
    } finally {
      setLoading(false);
    }
  };

  const containerStyle = {
    padding: '2rem',
    maxWidth: '1000px',
    margin: '0 auto',
  };

  const cardStyle = {
    backgroundColor: 'white',
    borderRadius: '0.75rem',
    padding: '2rem',
    boxShadow: '0 1px 3px 0 rgba(0, 0, 0, 0.1)',
    border: '1px solid #e5e7eb',
  };

  const formGridStyle = {
    display: 'grid',
    gridTemplateColumns: 'repeat(2, 1fr)',
    gap: '1.5rem',
  };

  const rfidBoxStyle = {
    gridColumn: '1 / -1',
    padding: '1.5rem',
    backgroundColor: '#f0f9ff',
    border: '2px dashed #3b82f6',
    borderRadius: '0.5rem',
    textAlign: 'center',
  };

  return (
    <div style={containerStyle}>
      <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', marginBottom: '2rem' }}>
        <button
          className="btn btn-secondary"
          onClick={() => navigate('/students')}
        >
          <ArrowLeft size={18} />
        </button>
        <div>
          <h1 style={{ fontSize: '2rem', fontWeight: '700', margin: 0 }}>
            Add New Student
          </h1>
          <p style={{ color: '#6b7280', fontSize: '0.875rem', margin: '0.25rem 0 0 0' }}>
            Fill in student details and scan RFID card
          </p>
        </div>
      </div>

      <form onSubmit={handleSubmit} style={cardStyle}>
        {/* RFID Scanner Section */}
        <div style={rfidBoxStyle}>
          <CreditCard size={40} color="#3b82f6" style={{ margin: '0 auto 1rem' }} />
          <h3 style={{ marginBottom: '1rem', color: '#3b82f6' }}>RFID Card Scanner</h3>
          
          <div style={{ display: 'flex', gap: '1rem', justifyContent: 'center', alignItems: 'center' }}>
            <input
              type="text"
              name="rfidUid"
              value={formData.rfidUid}
              onChange={handleInputChange}
              placeholder="RFID UID (or scan card)"
              className="form-input"
              style={{ maxWidth: '300px' }}
              required
            />
            <button
              type="button"
              className="btn btn-primary"
              onClick={simulateScan}
              disabled={scanning}
            >
              <CreditCard size={18} />
              {scanning ? 'Scanning...' : 'Scan Card'}
            </button>
          </div>
          <p style={{ fontSize: '0.75rem', color: '#6b7280', marginTop: '0.5rem' }}>
            Type manually or click "Scan Card" to read from RFID reader
          </p>
        </div>

        <h3 style={{ marginTop: '2rem', marginBottom: '1rem' }}>Personal Information</h3>
        <div style={formGridStyle}>
          <div className="form-group">
            <label className="form-label">Full Name *</label>
            <input
              type="text"
              name="studentName"
              value={formData.studentName}
              onChange={handleInputChange}
              className="form-input"
              required
            />
          </div>

          <div className="form-group">
            <label className="form-label">Roll Number</label>
            <input
              type="text"
              name="rollNumber"
              value={formData.rollNumber}
              onChange={handleInputChange}
              className="form-input"
            />
          </div>

          <div className="form-group">
            <label className="form-label">Date of Birth</label>
            <input
              type="date"
              name="dateOfBirth"
              value={formData.dateOfBirth}
              onChange={handleInputChange}
              className="form-input"
            />
          </div>

          <div className="form-group">
            <label className="form-label">Gender</label>
            <select
              name="gender"
              value={formData.gender}
              onChange={handleInputChange}
              className="form-select"
            >
              <option value="Male">Male</option>
              <option value="Female">Female</option>
              <option value="Other">Other</option>
            </select>
          </div>

          <div className="form-group">
            <label className="form-label">Phone</label>
            <input
              type="tel"
              name="phone"
              value={formData.phone}
              onChange={handleInputChange}
              className="form-input"
            />
          </div>

          <div className="form-group">
            <label className="form-label">Parent Phone *</label>
            <input
              type="tel"
              name="parentPhone"
              value={formData.parentPhone}
              onChange={handleInputChange}
              className="form-input"
              required
            />
          </div>

          <div className="form-group" style={{ gridColumn: '1 / -1' }}>
            <label className="form-label">Email</label>
            <input
              type="email"
              name="email"
              value={formData.email}
              onChange={handleInputChange}
              className="form-input"
            />
          </div>

          <div className="form-group" style={{ gridColumn: '1 / -1' }}>
            <label className="form-label">Address</label>
            <textarea
              name="address"
              value={formData.address}
              onChange={handleInputChange}
              className="form-input"
              rows="2"
            />
          </div>
        </div>

        <h3 style={{ marginTop: '2rem', marginBottom: '1rem' }}>Academic Information</h3>
        <div style={formGridStyle}>
          <div className="form-group">
            <label className="form-label">School *</label>
            <select
              name="schoolId"
              value={formData.schoolId}
              onChange={handleInputChange}
              className="form-select"
              required
            >
              <option value="">Select School</option>
              {schools.map(school => (
                <option key={school.id} value={school.id}>
                  {school.schoolName}
                </option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label className="form-label">Class *</label>
            <select
              name="classId"
              value={formData.classId}
              onChange={handleInputChange}
              className="form-select"
              required
              disabled={!formData.schoolId}
            >
              <option value="">Select Class</option>
              {classes.map(cls => (
                <option key={cls.id} value={cls.id}>
                  {cls.className}
                </option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label className="form-label">Section *</label>
            <select
              name="sectionId"
              value={formData.sectionId}
              onChange={handleInputChange}
              className="form-select"
              required
              disabled={!formData.classId}
            >
              <option value="">Select Section</option>
              {sections.map(section => (
                <option key={section.id} value={section.id}>
                  {section.sectionName}
                </option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label className="form-label">Admission Date</label>
            <input
              type="date"
              name="admissionDate"
              value={formData.admissionDate}
              onChange={handleInputChange}
              className="form-input"
            />
          </div>
        </div>

        <h3 style={{ marginTop: '2rem', marginBottom: '1rem' }}>Fee Information</h3>
        <div style={formGridStyle}>
          <div className="form-group">
            <label className="form-label">Fee Status</label>
            <select
              name="feePaid"
              value={formData.feePaid}
              onChange={handleInputChange}
              className="form-select"
            >
              <option value="YES">Paid</option>
              <option value="NO">Unpaid</option>
            </select>
          </div>

          <div className="form-group">
            <label className="form-label">Fee Amount (₹)</label>
            <input
              type="number"
              name="feeAmount"
              value={formData.feeAmount}
              onChange={handleInputChange}
              className="form-input"
            />
          </div>

          <div className="form-group">
            <label className="form-label">Fee Due Date</label>
            <input
              type="date"
              name="feeDueDate"
              value={formData.feeDueDate}
              onChange={handleInputChange}
              className="form-input"
            />
          </div>
        </div>

        <div style={{ display: 'flex', gap: '1rem', justifyContent: 'flex-end', marginTop: '2rem' }}>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={() => navigate('/students')}
          >
            Cancel
          </button>
          <button
            type="submit"
            className="btn btn-success"
            disabled={loading}
          >
            <Save size={18} />
            {loading ? 'Saving...' : 'Save Student'}
          </button>
        </div>
      </form>
    </div>
  );
};

export default AddStudent;