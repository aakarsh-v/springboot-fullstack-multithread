const TOKEN_KEY = 'atm_token';
const USER_KEY = 'atm_user';

function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function getStoredUser() {
  const raw = localStorage.getItem(USER_KEY);
  return raw ? JSON.parse(raw) : null;
}

export function setAuth(token, user) {
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(USER_KEY, JSON.stringify(user));
}

export function clearAuth() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
}

async function request(path, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...options.headers };
  const token = getToken();
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }
  const response = await fetch(path, { ...options, headers });
  if (response.status === 401) {
    clearAuth();
    window.location.href = '/login';
    throw new Error('Session expired. Please log in again.');
  }
  if (!response.ok) {
    let message = `Request failed: ${response.status}`;
    try {
      const body = await response.json();
      if (body.error) message = body.error;
    } catch {
      const text = await response.text();
      if (text) message = text;
    }
    throw new Error(message);
  }
  if (response.status === 204) return null;
  return response.json();
}

export function register(username, email, password) {
  return request('/api/auth/register', {
    method: 'POST',
    body: JSON.stringify({ username, email, password }),
  });
}

export function login(username, password) {
  return request('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify({ username, password }),
  });
}

export function getMyAccount() {
  return request('/api/accounts/me');
}

export function updateMyAccount(balance) {
  return request('/api/accounts/me', {
    method: 'PUT',
    body: JSON.stringify({ balance }),
  });
}

export function getWithdrawals(accountId) {
  const q = accountId != null ? `?accountId=${accountId}` : '';
  return request(`/api/withdrawals${q}`);
}

export function getWithdrawal(id) {
  return request(`/api/withdrawals/${id}`);
}

export function createWithdrawal(customerName, amount) {
  return request('/api/withdrawals', {
    method: 'POST',
    body: JSON.stringify({ customerName, amount: Number(amount) }),
  });
}

export function updateWithdrawal(id, customerName) {
  return request(`/api/withdrawals/${id}`, {
    method: 'PUT',
    body: JSON.stringify({ customerName }),
  });
}

export function deleteWithdrawal(id) {
  return request(`/api/withdrawals/${id}`, { method: 'DELETE' });
}

export function runDemo() {
  return request('/api/demo/run', { method: 'POST' });
}

export function getUsers() {
  return request('/api/users');
}

export function deleteUser(id) {
  return request(`/api/users/${id}`, { method: 'DELETE' });
}
