const TOKEN_KEY = 'lf_token'

export const getToken = () => localStorage.getItem(TOKEN_KEY)
export const setToken = (t) => (t ? localStorage.setItem(TOKEN_KEY, t) : localStorage.removeItem(TOKEN_KEY))

async function request(path, { method = 'GET', body, form } = {}) {
  const headers = {}
  const token = getToken()
  if (token) headers.Authorization = `Bearer ${token}`
  if (body) headers['Content-Type'] = 'application/json'

  const res = await fetch(path, {
    method,
    headers,
    body: form ? form : body ? JSON.stringify(body) : undefined,
  })

  if (res.status === 204) return null
  const data = await res.json().catch(() => null)
  if (!res.ok) {
    const err = new Error(data?.message || `Request failed (${res.status})`)
    err.status = res.status
    throw err
  }
  return data
}

export const api = {
  register: (b) => request('/api/auth/register', { method: 'POST', body: b }),
  login: (b) => request('/api/auth/login', { method: 'POST', body: b }),
  stats: () => request('/api/stats'),
  items: (params = {}) => {
    const qs = new URLSearchParams(Object.entries(params).filter(([, v]) => v)).toString()
    return request(`/api/items${qs ? `?${qs}` : ''}`)
  },
  item: (id) => request(`/api/items/${id}`),
  createItem: (b) => request('/api/items', { method: 'POST', body: b }),
  deleteItem: (id) => request(`/api/items/${id}`, { method: 'DELETE' }),
  upload: (file) => {
    const form = new FormData()
    form.append('file', file)
    return request('/api/files', { method: 'POST', form })
  },
  myItems: () => request('/api/me/items'),
  myClaims: () => request('/api/me/claims'),
  claim: (id, message) => request(`/api/items/${id}/claims`, { method: 'POST', body: { message } }),
  itemClaims: (id) => request(`/api/items/${id}/claims`),
  decide: (claimId, approve) =>
    request(`/api/claims/${claimId}/${approve ? 'approve' : 'reject'}`, { method: 'PUT' }),
}
