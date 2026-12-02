const API = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

export async function request(path, { method = 'GET', body, auth } = {}) {
  const token = auth ?? sessionStorage.getItem('auth');
  const res = await fetch(`${API}${path}`, {
    method,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Basic ${token}` } : {}),
    },
    body: body ? JSON.stringify(body) : undefined,
  });

  if (res.status === 401) throw new Error('Login ou senha inválidos');
  if (res.status === 403) throw new Error('Acesso negado');
  if (!res.ok) {
    let msg = 'Erro ao processar a requisição';
    try { msg = (await res.json()).erro || msg; } catch { /* sem corpo */ }
    throw new Error(msg);
  }
  if (res.status === 204) return null;
  return res.json();
}