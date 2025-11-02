// src/services/studentService.js
import api from './api';

const studentService = {
  // Get all students
  getAllStudents: async () => {
    const response = await api.get('/students');
    return response.data;
  },

  // Get student by ID
  getStudentById: async (id) => {
    const response = await api.get(`/students/${id}`);
    return response.data;
  },

  // Get student by RFID UID
  getStudentByRfid: async (rfidUid) => {
    const response = await api.get(`/students/rfid/${rfidUid}`);
    return response.data;
  },

  // Create new student
  createStudent: async (studentData) => {
    const response = await api.post('/students', studentData);
    return response.data;
  },

  // Update student
  updateStudent: async (id, studentData) => {
    const response = await api.put(`/students/${id}`, studentData);
    return response.data;
  },

  // Update fee status
  updateFeeStatus: async (id, feeStatus) => {
    const response = await api.put(`/students/${id}/fee`, {
      feePaid: feeStatus, // "YES" or "NO"
    });
    return response.data;
  },

  // Delete student
  deleteStudent: async (id) => {
    const response = await api.delete(`/students/${id}`);
    return response.data;
  },

  // Get students with unpaid fees
  getUnpaidFees: async () => {
    const response = await api.get('/students/unpaid-fees');
    return response.data;
  },

  // Get students with overdue fees
  getOverdueFees: async () => {
    const response = await api.get('/students/overdue-fees');
    return response.data;
  },

  // Search students by name
  searchStudents: async (name) => {
    const response = await api.get('/students/search', {
      params: { name },
    });
    return response.data;
  },

  // Get unpaid fees count
  getUnpaidFeesCount: async () => {
    const response = await api.get('/students/unpaid-fees/count');
    return response.data.unpaidCount;
  },
};

export default studentService;
