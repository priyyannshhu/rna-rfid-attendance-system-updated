// src/services/schoolService.js
import api from './api';

const schoolService = {
  // ========== SCHOOL APIs ==========

  getAllSchools: async () => {
    const response = await api.get('/schools');
    return response.data;
  },

  getSchoolById: async (id) => {
    const response = await api.get(`/schools/${id}`);
    return response.data;
  },

  createSchool: async (schoolData) => {
    const response = await api.post('/schools', schoolData);
    return response.data;
  },

  updateSchool: async (id, schoolData) => {
    const response = await api.put(`/schools/${id}`, schoolData);
    return response.data;
  },

  deleteSchool: async (id) => {
    const response = await api.delete(`/schools/${id}`);
    return response.data;
  },

  // ========== CLASS APIs ==========

  getClassesBySchool: async (schoolId) => {
    const response = await api.get(`/schools/${schoolId}/classes`);
    return response.data;
  },

  addClassToSchool: async (schoolId, classData) => {
    const response = await api.post(`/schools/${schoolId}/classes`, classData);
    return response.data;
  },

  getClassById: async (classId) => {
    const response = await api.get(`/schools/classes/${classId}`);
    return response.data;
  },

  updateClass: async (classId, classData) => {
    const response = await api.put(`/schools/classes/${classId}`, classData);
    return response.data;
  },

  deleteClass: async (classId) => {
    const response = await api.delete(`/schools/classes/${classId}`);
    return response.data;
  },

  // ========== SECTION APIs ==========

  getSectionsByClass: async (classId) => {
    const response = await api.get(`/schools/classes/${classId}/sections`);
    return response.data;
  },

  addSectionToClass: async (classId, sectionData) => {
    const response = await api.post(`/schools/classes/${classId}/sections`, sectionData);
    return response.data;
  },

  getSectionById: async (sectionId) => {
    const response = await api.get(`/schools/sections/${sectionId}`);
    return response.data;
  },

  updateSection: async (sectionId, sectionData) => {
    const response = await api.put(`/schools/sections/${sectionId}`, sectionData);
    return response.data;
  },

  deleteSection: async (sectionId) => {
    const response = await api.delete(`/schools/sections/${sectionId}`);
    return response.data;
  },
};

export default schoolService;
