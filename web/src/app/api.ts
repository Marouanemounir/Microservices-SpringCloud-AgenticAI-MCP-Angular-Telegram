import Keycloak from 'keycloak-js';

export const keycloak = new Keycloak({ url: 'http://localhost:8280', realm: 'ebank', clientId: 'ebank-web' });
const gateway = localStorage.getItem('gateway') ?? 'http://localhost:9999';

export async function api<T>(path: string, method = 'GET', body?: unknown): Promise<T> {
  await keycloak.updateToken(30);
  const response = await fetch(gateway + path, {
    method,
    headers: { Authorization: `Bearer ${keycloak.token}`, 'Content-Type': 'application/json' },
    body: body ? JSON.stringify(body) : undefined,
  });
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data.message ?? `Erreur ${response.status}`);
  return data as T;
}
