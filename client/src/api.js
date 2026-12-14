const API_BASE = import.meta.env.VITE_API_BASE || '/api'

async function request(path, options = {}) {
  const res = await fetch(`${API_BASE}${path}`, {
    credentials: 'include',
    headers: {
      'Content-Type': 'application/json',
      ...options.headers,
    },
    ...options,
  })

  const data = await res.json().catch(() => ({}))
  if (!res.ok) {
    throw new Error(data.error || `Request failed (${res.status})`)
  }
  return data
}

export function registerUser(username, password) {
  return request('/register', {
    method: 'POST',
    body: JSON.stringify({ username, password }),
  })
}

export function loginUser(username, password) {
  return request('/login', {
    method: 'POST',
    body: JSON.stringify({ username, password }),
  })
}

export function getCurrentUser() {
  return request('/me', { method: 'GET' })
}

export function logoutUser() {
  return request('/logout', { method: 'POST' })
}

export function getTests() {
  return request('/tests', { method: 'GET' })
}

export function getTest(testId) {
  return request(`/tests/${testId}`, { method: 'GET' })
}

export function getQuestions(testId) {
  const query = testId != null ? `?testId=${encodeURIComponent(testId)}` : ''
  return request(`/questions${query}`, { method: 'GET' })
}

export function getQuestionComments(questionId) {
  return request(`/questions/${questionId}/comments`, { method: 'GET' })
}

export function createQuestionComment(questionId, content) {
  return request(`/questions/${questionId}/comments`, {
    method: 'POST',
    body: JSON.stringify({ content }),
  })
}
