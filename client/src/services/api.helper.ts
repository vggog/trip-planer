import { AuthService } from "./auth.service";

export async function authenticatedFetch(url: string, options: RequestInit = {}): Promise<Response> {
  const token = localStorage.getItem('accessToken');
  const isFormData = options.body instanceof FormData;

  const headers: Record<string, string> = {
    ...Object.fromEntries(Object.entries(options.headers || {})),
  };

  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  if (!isFormData) {
    headers['Content-Type'] = 'application/json';
  }

  let response = await fetch(url, { ...options, headers });

  if ((response.status === 401 || response.status === 403) && token) {
    try {
      const newToken = await AuthService.refreshToken();
      headers['Authorization'] = `Bearer ${newToken}`;
      response = await fetch(url, { ...options, headers });
    } catch (refreshError) {
      AuthService.logout();
      window.location.href = '/login';
      return Promise.reject(refreshError);
    }
  }

  return response;
}

export async function smartFetch(url: string, options: RequestInit = {}): Promise<Response> {
  const token = localStorage.getItem('accessToken');
  const isFormData = options.body instanceof FormData;

  const headers: Record<string, string> = {
    ...Object.fromEntries(Object.entries(options.headers || {})),
  };

  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  if (!isFormData) {
    headers['Content-Type'] = 'application/json';
  }

  let response = await fetch(url, { ...options, headers });

  // Public endpoints should still work for guests when a stale token was sent.
  if (response.status === 401 && token) {
    AuthService.logout();
    delete headers['Authorization'];
    response = await fetch(url, { ...options, headers });
  }

  return response;
}
