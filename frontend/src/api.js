// functii pentru apelurile catre backend; tokenul JWT il tinem in localStorage

export function getToken() {
  return localStorage.getItem('token');
}

export function saveToken(token) {
  localStorage.setItem('token', token);
}

export function removeToken() {
  localStorage.removeItem('token');
}

async function request(method, url, body) {
  const headers = { 'Content-Type': 'application/json' };
  const token = getToken();
  if (token) {
    headers.Authorization = 'Bearer ' + token;
  }

  let res;
  try {
    res = await fetch('/api' + url, {
      method,
      headers,
      body: body ? JSON.stringify(body) : undefined,
    });
  } catch {
    throw new Error('Serverul nu poate fi contactat.');
  }

  // tokenul a expirat -> trimitem utilizatorul la login
  if (res.status === 401 && token) {
    removeToken();
    window.location.href = '/login';
  }

  let data = null;
  try {
    data = await res.json();
  } catch {
    // raspuns fara continut (ex. 204)
  }

  if (!res.ok) {
    const error = new Error(data?.message || 'A aparut o eroare.');
    error.status = res.status;
    error.fields = data?.fields || {};
    throw error;
  }
  return data;
}

export const api = {
  get: (url) => request('GET', url),
  post: (url, body) => request('POST', url, body),
  put: (url, body) => request('PUT', url, body),
  del: (url) => request('DELETE', url),
};
