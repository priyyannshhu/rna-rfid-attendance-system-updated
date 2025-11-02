// src/services/attendanceService.js
import api from './api';

const attendanceService = {
  // Get today's attendance
  getTodaysAttendance: async () => {
    const response = await api.get('/attendance/today');
    return response.data;
  },

  // Get attendance by date
  getAttendanceByDate: async (date) => {
    const response = await api.get(`/attendance/date/${date}`);
    return response.data;
  },

  // Get student's attendance history
  getStudentAttendance: async (studentId) => {
    const response = await api.get(`/attendance/student/${studentId}`);
    return response.data;
  },

  // Get today's attendance count
  getTodaysCount: async () => {
    const response = await api.get('/attendance/count/today');
    return response.data;
  },

  // Get attendance by date range
  getAttendanceByRange: async (startDate, endDate) => {
    const response = await api.get('/attendance/range', {
      params: { startDate, endDate },
    });
    return response.data;
  },

  // Get today's attendance by school
  getTodaysAttendanceBySchool: async (schoolId) => {
    const response = await api.get(`/attendance/school/${schoolId}/today`);
    return response.data;
  },

  // Health check
  healthCheck: async () => {
    const response = await api.get('/attendance/health');
    return response.data;
  },
};

export default attendanceService;
