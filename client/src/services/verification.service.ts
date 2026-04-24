import { AuthService } from "./auth.service";
import { API_CONFIG } from "../config";

export interface VerificationRequest {
  id: number;
  guideId: number;
  guideName: string;
  experience: string;
  clubCertificates: string;
  mainDirection: string;
  skills: string[];
  status: 'PENDING' | 'APPROVED' | 'REJECTED';
  adminComment: string;

  email?: string; 
  phoneNumber?: string;
}

export type TripDirection = 'MOUNTAIN' | 'WATER' | 'HIKING';

export interface CreateVerificationDTO {
  experience: string;
  clubCertificates: string;
  mainDirection: TripDirection;
  skills: string[];
}

async function authenticatedFetch(url: string, options: RequestInit = {}): Promise<Response> {
  const token = localStorage.getItem('accessToken');
  const headers = {
    ...options.headers,
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  };

  let response = await fetch(url, { ...options, headers });

  if (response.status === 401 || response.status === 403) {
    try {
      const newToken = await AuthService.refreshToken();
      response = await fetch(url, {
        ...options,
        headers: {
          ...headers,
          'Authorization': `Bearer ${newToken}`
        }
      });
    } catch (refreshError) {
      window.location.href = '/login';
      return Promise.reject(refreshError);
    }
  }

  return response;
}

export const VerificationService = {
  async submitRequest(data: CreateVerificationDTO): Promise<void> {
    const response = await authenticatedFetch(API_CONFIG.GUIDE.VERIFY, {
      method: 'POST',
      body: JSON.stringify(data)
    });

    if (!response.ok) {
      const errorData = await response.json().catch(() => ({}));
      throw new Error(errorData.message || 'Ошибка при отправке запроса на верификацию');
    }
  },

  async getRequests(status: 'pending' | 'approved' | 'rejected'): Promise<VerificationRequest[]> {
    const response = await authenticatedFetch(`${API_CONFIG.VERIFICATION.REQUESTS}/${status}`);
    if (!response.ok) throw new Error('Ошибка загрузки данных');
    return response.json();
  },

  async approveGuide(guideId: number): Promise<void> {
    const response = await authenticatedFetch(`${API_CONFIG.VERIFICATION.GUIDES}/${guideId}/approve`, {
      method: 'POST'
    });
    if (!response.ok) throw new Error('Не удалось одобрить верификацию');
  },

  async rejectGuide(guideId: number, comment: string): Promise<void> {
    const response = await authenticatedFetch(`${API_CONFIG.VERIFICATION.GUIDES}/${guideId}/reject`, {
      method: 'POST',
      body: JSON.stringify({ adminComment: comment })
    });
    if (!response.ok) throw new Error('Не удалось отклонить верификацию');
  },

  async getGuideDetails(guideId: number) {
    const response = await authenticatedFetch(`${API_CONFIG.VERIFICATION.GUIDES}/${guideId}`); //
    if (!response.ok) throw new Error('Не удалось загрузить контакты гида');
    return response.json();
  }
};