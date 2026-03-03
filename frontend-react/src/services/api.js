const API_BASE = 'http://localhost/api';
export const AUTH_API = `${API_BASE}/auth/auth`;
export const ADMIN_API = `${API_BASE}/admin/admin`;
export const DEVICE_API = `${API_BASE}/devices/devices`;
export const USER_API = `${API_BASE}/users/people`;
export const USER_DEVICE_API = `${API_BASE}/user-devices/user-device`;
export const MONITORING_API = `${API_BASE}/monitoring`;

export const getAuthHeaders = () => {
    const token = localStorage.getItem('token');
    return token
        ? { 'Authorization': `Bearer ${token}`, 'Content-Type': 'application/json' }
        : { 'Content-Type': 'application/json' };
};
