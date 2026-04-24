import { API_CONFIG } from "../config";
import { authenticatedFetch } from "./api.helper";

export interface ProfileResponse {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  phoneNumber: string;
  verified: boolean;
  avatarUrl: string;
  status: string;
}

export interface TravelerProfileResponse {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  phoneNumber: string;
  avatarUrl: string;
}

export const ProfileService = {
  async getProfile(): Promise<ProfileResponse> {
    const response = await authenticatedFetch(`${API_CONFIG.BASE_URL}/api/guides/profile`);
    if (!response.ok) throw new Error('Не удалось загрузить профиль');
    return response.json();
  },

  async updateGuideAvatar(file: File): Promise<void> {
    const formData = new FormData();
    formData.append('file', file);

    const response = await authenticatedFetch(`${API_CONFIG.BASE_URL}/api/guides/profile/add-avatar`, {
      method: 'POST',
      headers: {},
      body: formData
    });

    if (!response.ok) throw new Error('Ошибка при загрузке аватара гида');
  },

  async getTravelerProfile(): Promise<TravelerProfileResponse> {
    const response = await authenticatedFetch(`${API_CONFIG.BASE_URL}/api/travelers/profile`);
    if (!response.ok) throw new Error('Не удалось загрузить профиль путешественника');
    return response.json();
  },

  async updateTravelerAvatar(file: File): Promise<void> {
    const formData = new FormData();
    formData.append('avatar', file);

    const response = await authenticatedFetch(`${API_CONFIG.BASE_URL}/api/travelers/profile/add-avatar`, {
      method: 'POST',
      headers: {},
      body: formData
    });

    if (!response.ok) throw new Error('Ошибка при загрузке аватара путешественника');
  },

  async getAvatarWithAuth(url: string): Promise<string> {
    const response = await authenticatedFetch(url);
    if (!response.ok) throw new Error('Ошибка загрузки аватара');
    
    const blob = await response.blob();
    return URL.createObjectURL(blob);
  }
};