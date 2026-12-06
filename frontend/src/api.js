// Spring Boot REST API'sine istek atan küçük yardımcı.
// - credentials: 'same-origin' -> oturum çerezi (JSESSIONID) her istekte gönderilir
// - CSRF: Spring'in yazdığı XSRF-TOKEN çerezini okuyup X-XSRF-TOKEN başlığına koyar

function getCookie(name) {
  const match = document.cookie.match(new RegExp('(^|;\\s*)' + name + '=([^;]*)'))
  return match ? decodeURIComponent(match[2]) : null
}

export class ApiError extends Error {
  constructor(message, status) {
    super(message)
    this.status = status
  }
}

async function request(method, url, body) {
  const headers = { Accept: 'application/json' }
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  const token = getCookie('XSRF-TOKEN')
  if (token && method !== 'GET') headers['X-XSRF-TOKEN'] = token

  const res = await fetch(url, {
    method,
    headers,
    credentials: 'same-origin',
    body: body !== undefined ? JSON.stringify(body) : undefined,
  })

  if (res.status === 204) return null
  const data = await res.json().catch(() => null)
  if (!res.ok) {
    const message = data?.error || (res.status === 401 ? 'Oturum açmanız gerekiyor' : `Hata (${res.status})`)
    throw new ApiError(message, res.status)
  }
  return data
}

export const api = {
  get: (url) => request('GET', url),
  post: (url, body) => request('POST', url, body),
  put: (url, body) => request('PUT', url, body),
  del: (url) => request('DELETE', url),
}

export function formatDuration(sec) {
  if (!sec && sec !== 0) return ''
  const m = Math.floor(sec / 60)
  const s = String(sec % 60).padStart(2, '0')
  return `${m}:${s}`
}
