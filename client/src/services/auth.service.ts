import { API_CONFIG } from "../config";

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  type: string;
  role: string;
  email?: string; 
}

export interface RegisterData {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  phoneNumber: string; 
  role: 'ROLE_TRAVELER' | 'ROLE_GUIDE'; 
}

export interface LoginData {
  email: string;
  password: string;
}

export const AuthService = {
  async register(userData: RegisterData) {
    const response = await fetch(`${API_CONFIG.AUTH.BASE}/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(userData),
    });

    const data = await response.json();
    if (!response.ok) throw new Error(data.message || 'Ошибка при регистрации');
    return data;
  },

  async login(credentials: LoginData): Promise<AuthResponse> {
    const response = await fetch(`${API_CONFIG.AUTH.BASE}/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(credentials),
    });

    const data = await response.json();

    if (!response.ok) {
      throw new Error(data.message || 'Неверный email или пароль');
    }

    if (data.accessToken) {
      localStorage.setItem('accessToken', data.accessToken);
      localStorage.setItem('refreshToken', data.refreshToken);
      localStorage.setItem('userRole', data.role);
      
      const emailToSave = data.email || credentials.email;
      localStorage.setItem('userEmail', emailToSave);
    }

    return data;
  },

  logout() {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('userRole');
    localStorage.removeItem('userEmail');
  },

  getToken() {
    return localStorage.getItem('accessToken');
  },

  getRole() {
    return localStorage.getItem('userRole');
  },

  getEmail() {
    return localStorage.getItem('userEmail');
  },

  isAuthenticated(): boolean {
    const token = this.getToken();
    if (!token) return false;

    try {
      const tokenParts = token.split('.');
      if (tokenParts.length < 2) {
        this.logout();
        return false;
      }

      const payloadBase64 = tokenParts[1].replace(/-/g, '+').replace(/_/g, '/');
      const payloadJson = decodeURIComponent(
        atob(payloadBase64)
          .split('')
          .map((char) => `%${(`00${char.charCodeAt(0).toString(16)}`).slice(-2)}`)
          .join('')
      );
      const payload = JSON.parse(payloadJson);

      if (!payload?.exp) return true;

      const nowInSeconds = Math.floor(Date.now() / 1000);
      const isExpired = nowInSeconds >= payload.exp;

      if (isExpired) {
        this.logout();
        return false;
      }

      return true;
    } catch {
      this.logout();
      return false;
    }
  },

  async refreshToken(): Promise<string> {
    const refreshToken = localStorage.getItem('refreshToken');
    if (!refreshToken) throw new Error('Refresh token отсутствует');

    const response = await fetch(API_CONFIG.AUTH.REFRESH, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ refreshToken }),
    });

    const data = await response.json();

    if (!response.ok) {
      this.logout();
      throw new Error('Сессия истекла');
    }

    localStorage.setItem('accessToken', data.accessToken);
    return data.accessToken;
  },
};