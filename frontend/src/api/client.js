
import axios from 'axios';

const baseURL = (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/+$/, '');
const TOKEN_KEY = 'ms27_auth';

export const api = axios.create({ baseURL, timeout: 30000 });

// ---- token storage ----
export function loadAuth() {
  try {
    const raw = localStorage.getItem(TOKEN_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function saveAuth(auth) {
  try {
    if (auth) localStorage.setItem(TOKEN_KEY, JSON.stringify(auth));
    else localStorage.removeItem(TOKEN_KEY);
  } catch {
    // Ignore localStorage errors
  }
}

api.interceptors.request.use((config) => {
  const auth = loadAuth();
  if (auth?.token) {
    config.headers.Authorization = `Bearer ${auth.token}`;
  }
  return config;
});

let onUnauthorized = () => {};

export function setUnauthorizedHandler(fn) {
  onUnauthorized = fn;
}

api.interceptors.response.use(
  (r) => r,
  (error) => {
    const url = error.config?.url || '';
    const isLoginCall = url.includes('/api/auth/');

    if (error.response?.status === 401 && !isLoginCall) {
      onUnauthorized();
    }

    return Promise.reject(error);
  }
);

/** Converts Axios errors into a safe message and field errors. */
export function parseError(error) {
  if (!error.response) {
    return {
      message: 'Cannot reach the server. Please check your internet connection and try again.',
      fieldErrors: {},
    };
  }

  const data = error.response.data;

  const message =
    (data && typeof data === 'object' && data.message) ||
    'Something went wrong. Please try again.';

  return {
    message,
    fieldErrors: (data && data.fieldErrors) || {},
  };
}

// ---- endpoints ----

export const AuthApi = {
  login: (username, password) =>
    api.post('/api/auth/login', { username, password }).then((r) => r.data),

  adminLogin: (username, password) =>
    api.post('/api/auth/admin/login', { username, password }).then((r) => r.data),

  register: (data, photo, paymentReceipt) => {
    const form = new FormData();

    form.append(
      'data',
      new Blob([JSON.stringify(data)], { type: 'application/json' })
    );

    form.append('photo', photo);
    form.append('paymentReceipt', paymentReceipt);

    return api.post('/api/auth/register', form).then((r) => r.data);
  },
};

export const PlayerApi = {
  myRegistration: () =>
    api.get('/api/registrations/me').then((r) => r.data),

  publicList: (params) =>
    api.get('/api/players', { params }).then((r) => r.data),
};

export const PublicApi = {
  settings: () =>
    api.get('/api/public/settings').then((r) => r.data),
};

export const AdminApi = {
  dashboard: () =>
    api.get('/api/admin/dashboard').then((r) => r.data),

  players: (params) =>
    api.get('/api/admin/players', { params }).then((r) => r.data),

  approve: (id) =>
    api.put(`/api/admin/registrations/${id}/approve`).then((r) => r.data),

  reject: (id, reason) =>
    api.put(`/api/admin/registrations/${id}/reject`, { reason }).then((r) => r.data),

  eligibility: (id, eligibility) =>
    api.put(`/api/admin/registrations/${id}/eligibility`, { eligibility }).then((r) => r.data),

  payment: (paymentId, status, reference) =>
    api.put(`/api/admin/payments/${paymentId}/status`, { status, reference }).then((r) => r.data),

  settings: () =>
    api.get('/api/admin/settings').then((r) => r.data),

  saveSettings: (body) =>
    api.put('/api/admin/settings', body).then((r) => r.data),

  uploadPaymentQr: (file) => {
    const form = new FormData();
    form.append('file', file);

    return api.post('/api/admin/settings/payment-qr', form)
      .then((r) => r.data);
  },

  exportExcel: (params) =>
    api.get('/api/admin/players/export', {
      params,
      responseType: 'blob',
    }).then((r) => r.data),
};
