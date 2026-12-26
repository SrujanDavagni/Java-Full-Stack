const BASE = '/api';

async function request(path, options = {}) {
  const res = await fetch(`${BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...options.headers },
    ...options,
  });
  const data = await res.json().catch(() => null);
  if (!res.ok) {
    throw { status: res.status, data };
  }
  return data;
}

export const api = {
  register: (body) => request('/users/register', { method: 'POST', body: JSON.stringify(body) }),
  login: (body) => request('/users/login', { method: 'POST', body: JSON.stringify(body) }),
  createRequest: (body) => request('/requests', { method: 'POST', body: JSON.stringify(body) }),
  getAllRequests: () => request('/requests'),
  getRiderRequests: (phone) => request(`/requests/rider/${phone}`),
  cancelRequest: (id) => request(`/requests/${id}/cancel`, { method: 'POST' }),
  acceptRequest: (id, mechanicId) => request(`/requests/${id}/accept?mechanicId=${mechanicId}`, { method: 'PUT' }),
  rejectRequest: (id, mechanicId) => request(`/requests/${id}/reject?mechanicId=${mechanicId}`, { method: 'PUT' }),
  completeRequest: (id) => request(`/requests/${id}/complete`, { method: 'PUT' }),
  getMechanics: () => request('/mechanics'),
  createMechanic: (body) => request('/mechanics', { method: 'POST', body: JSON.stringify(body) }),
  chat: (requestId, message) =>
    request('/chat', { method: 'POST', body: JSON.stringify({ requestId, message }) }),
};