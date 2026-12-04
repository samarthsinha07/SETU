import axios from 'axios';

const configuredBase = import.meta.env.VITE_API_BASE_URL?.trim().replace(/\/+$/, '');
const API_BASE = configuredBase
  ? (/\/api$/i.test(configuredBase) ? configuredBase : `${configuredBase}/api`)
  : '/api';

const api = axios.create({
  baseURL: API_BASE,
  headers: { 'Content-Type': 'application/json' },
  timeout: 15000,
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const isAuthRequest = /^\/(auth\/login|auth\/register)(\?|$)/.test(error.config?.url || '');
    if (error.response?.status === 401 && !isAuthRequest) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      if (window.location.pathname !== '/login') window.location.assign('/login');
    }
    return Promise.reject(error);
  },
);

const mapData = (mapper) => (response) => ({
  ...response,
  data: { ...response.data, data: mapper(response.data?.data) },
});
const mapList = (mapper) => mapData((items) => (items || []).map(mapper));
const currentUserId = () => {
  try { return JSON.parse(localStorage.getItem('user') || 'null')?.id; }
  catch { return undefined; }
};

const mapOpportunity = (item) => item && ({
  ...item,
  salaryPackage: item.salaryPackage ?? item.salaryRange ?? '',
  applicationDeadline: item.applicationDeadline ?? item.deadline,
  isBookmarkedByCurrentUser: item.isBookmarkedByCurrentUser ?? item.isBookmarked ?? false,
});
const mapApplication = (item) => item && ({
  ...item,
  status: item.status ?? item.currentStatus,
  history: (item.history || []).map((entry) => ({
    ...entry,
    changedAt: entry.changedAt ?? entry.createdAt,
  })),
});
const mapAlumni = (item) => item && ({
  ...item,
  userFirstName: item.userFirstName ?? item.firstName,
  userLastName: item.userLastName ?? item.lastName,
  companyName: item.companyName ?? item.currentCompany ?? item.alumniCompany,
  experienceYears: item.experienceYears ?? item.totalExperienceYears,
  isAvailableForReferrals: item.isAvailableForReferrals ?? item.isAcceptingReferrals,
  skills: Array.isArray(item.skills) ? item.skills.join(', ') : (item.skills || ''),
});
const mapReferral = (item) => item && ({
  ...item,
  companyName: item.companyName ?? item.alumniCompany,
});
const mapAnalytics = (item) => item && ({
  ...item,
  applicationSuccessRate: item.applicationSuccessRate ?? item.successRatePct ?? 0,
  stageBreakdown: item.stageBreakdown ?? item.statusBreakdown ?? {},
  pendingOpportunityVerifications: item.pendingOpportunityVerifications ?? item.pendingVerifications ?? 0,
  pendingCompanyVerifications: item.pendingCompanyVerifications ?? 0,
  activeOpportunities: item.activeOpportunities ?? item.publishedOpportunities ?? 0,
});

export const authAPI = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
};

export const studentAPI = {
  getProfile: (userId) => api.get(`/student/profile/${userId}`),
  updateProfile: (userId, data) => api.put(`/student/profile/${userId}`, data),
};

export const alumniAPI = {
  getDirectory: (company) => api.get('/alumni/directory', { params: { company } }).then(mapList(mapAlumni)),
  getProfile: (userId) => api.get(`/alumni/profile/${userId}`).then(mapData(mapAlumni)),
  updateProfile: (userId, data) => api.put(`/alumni/profile/${userId}`, {
    ...data,
    currentCompany: data.currentCompany ?? data.companyName,
    totalExperienceYears: data.totalExperienceYears ?? data.experienceYears,
    isAcceptingReferrals: data.isAcceptingReferrals ?? data.isAvailableForReferrals,
    skills: Array.isArray(data.skills) ? data.skills : String(data.skills || '').split(',').map((skill) => skill.trim()).filter(Boolean),
  }).then(mapData(mapAlumni)),
};

export const opportunityAPI = {
  getAll: (filters = {}) => {
    const params = {
      ...filters,
      query: filters.query ?? filters.search,
      mode: filters.mode ?? filters.workMode,
      userId: filters.userId ?? currentUserId(),
    };
    delete params.search;
    delete params.workMode;
    return api.get('/opportunities', { params }).then(mapList(mapOpportunity));
  },
  getById: (id, userId) => api.get(`/opportunities/${id}`, { params: { userId } }).then(mapData(mapOpportunity)),
  create: (data, userId) => api.post('/opportunities', data, { params: { userId } }).then(mapData(mapOpportunity)),
  updateStatus: (id, status) => api.patch(`/opportunities/${id}/status`, null, { params: { status } }).then(mapData(mapOpportunity)),
  toggleBookmark: (id, userId) => api.post(`/opportunities/${id}/bookmark`, null, { params: { userId } }),
  getBookmarks: (userId) => api.get(`/opportunities/bookmarks/${userId}`).then(mapList(mapOpportunity)),
};

export const applicationAPI = {
  getByStudent: (studentId) => api.get(`/applications/student/${studentId}`).then(mapList(mapApplication)),
  getByOpportunity: (oppId) => api.get(`/applications/opportunity/${oppId}`).then(mapList(mapApplication)),
  getById: (id) => api.get(`/applications/${id}`).then(mapData(mapApplication)),
  apply: (studentId, opportunityId, resumeId, coverLetter) => api.post('/applications', coverLetter || '', {
    params: { studentId, opportunityId, resumeId },
    headers: { 'Content-Type': 'text/plain' },
  }).then(mapData(mapApplication)),
  updateStatus: (id, status, notes) => api.patch(`/applications/${id}/status`, null, {
    params: { status, notes },
  }).then(mapData(mapApplication)),
};

export const referralAPI = {
  getByStudent: (studentId) => api.get(`/referrals/student/${studentId}`).then(mapList(mapReferral)),
  getByAlumni: (alumniId) => api.get(`/referrals/alumni/${alumniId}`).then(mapList(mapReferral)),
  create: (studentId, alumniId, opportunityId, message) => api.post('/referrals', message, {
    params: { studentId, alumniId, opportunityId },
    headers: { 'Content-Type': 'text/plain' },
  }).then(mapData(mapReferral)),
  updateStatus: (id, status, feedbackNotes) => api.patch(`/referrals/${id}/status`, null, {
    params: { status, feedbackNotes },
  }).then(mapData(mapReferral)),
};

export const notificationAPI = {
  get: (userId) => api.get(`/notifications/${userId}`),
  getUnreadCount: (userId) => api.get(`/notifications/${userId}/unread-count`),
  markAsRead: (id) => api.patch(`/notifications/${id}/read`),
};

export const analyticsAPI = {
  getStudent: (studentId) => api.get(`/analytics/student/${studentId}`).then(mapData(mapAnalytics)),
  getAdmin: () => api.get('/analytics/admin').then(mapData(mapAnalytics)),
};

export const adminAPI = {
  getUsers: () => api.get('/admin/users'),
  getPendingCompanies: () => api.get('/admin/companies/pending'),
  updateUserStatus: (userId, status) => api.patch(`/admin/users/${userId}/status`, null, { params: { status } }),
  verifyCompany: (companyId, verified) => api.patch(`/admin/companies/${companyId}/verify`, null, { params: { verified } }),
  getPendingOpportunities: () => api.get('/admin/opportunities/pending').then(mapList(mapOpportunity)),
  verifyOpportunity: (id, status) => api.patch(`/admin/opportunities/${id}/verify`, null, { params: { status } }).then(mapData(mapOpportunity)),
  getAuditLogs: () => api.get('/admin/audit-logs'),
};

export default api;
