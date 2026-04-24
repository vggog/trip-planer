import { API_CONFIG } from "../config";
import { authenticatedFetch, smartFetch } from "./api.helper";

export interface TripReview {
  text: string;
  rating: number;
  travelerId: number;
  travelerName: string;
}

export const TripService = {
  async createTrip(tripData: any, photos: File[]): Promise<any> {
    const formData = new FormData();

    formData.append('request', JSON.stringify(tripData));

    photos.forEach((file) => {
      formData.append('photos', file);
    });

    const response = await authenticatedFetch(API_CONFIG.TRIPS.CREATE, {
      method: 'POST',
      body: formData,
    });

    if (!response.ok) {
      const error = await response.json().catch(() => ({}));
      throw new Error(error.message || 'Ошибка при создании путешествия');
    }

    return response.json();
  },

  async getAllTrips(params: any): Promise<any> {
        // Очищаем пустые параметры и формируем строку запроса
        const searchParams = new URLSearchParams();
        Object.entries(params).forEach(([key, value]) => {
            if (value !== undefined && value !== null && value !== '') {
                searchParams.append(key, value.toString());
            }
        });

        const response = await smartFetch(`${API_CONFIG.TRIPS.GET_ALL}?${searchParams.toString()}`, {
            method: 'GET'
        });

        if (!response.ok) throw new Error('Ошибка при загрузке маршрутов');
        return response.json();
    },

  async getById(id: string): Promise<any> {
    const response = await smartFetch(`${API_CONFIG.TRIPS.GET_ALL}/${id}`, {
      method: 'GET',
    });

    if (!response.ok) throw new Error('Маршрут не найден');
    return response.json();
  },

  async getReviewsForTrip(tripId: string): Promise<TripReview[]> {
    const response = await smartFetch(API_CONFIG.REVIEWS(tripId), { method: 'GET' });
    if (!response.ok) throw new Error('Не удалось загрузить отзывы');
    const data = await response.json();
    return Array.isArray(data) ? data : [];
  },

  async addReview(payload: { tripId: number; text: string; rating: number }): Promise<void> {
    const response = await authenticatedFetch(API_CONFIG.REVIEWS_ADD, {
      method: 'POST',
      body: JSON.stringify({
        tripId: payload.tripId,
        text: payload.text.trim(),
        rating: Math.min(5, Math.max(1, Math.round(payload.rating))),
      }),
    });
    if (!response.ok) {
      const err = await response.json().catch(() => ({}));
      throw new Error((err as { message?: string }).message || 'Не удалось отправить отзыв');
    }
  },

  async getTravelerTrips(): Promise<any[]> {
    const response = await smartFetch(API_CONFIG.TRIPS.GET_TRAVELER, {
      method: 'GET',
    });

    if (!response.ok) throw new Error('Ошибка при загрузке ваших путешествий');

    const data = await response.json();

    if (Array.isArray(data)) return data;
    if (Array.isArray(data?.content)) return data.content;
    return [];
  },

  async getGuideTrips(): Promise<any[]> {
    const response = await smartFetch(`${API_CONFIG.BASE_URL}/api/trips/guide`, {
      method: 'GET',
    });

    if (!response.ok) throw new Error('Ошибка при загрузке ваших путешествий');

    const data = await response.json();

    if (Array.isArray(data)) return data;
    if (Array.isArray(data?.content)) return data.content;
    return [];
  },

  async getTripsByGuideId(guideId: string | number): Promise<any[]> {
    const response = await smartFetch(API_CONFIG.GUIDE.TRIPS(guideId), {
      method: 'GET',
    });

    if (!response.ok) throw new Error('Ошибка при загрузке путешествий гида');

    const data = await response.json();

    if (Array.isArray(data)) return data;
    if (Array.isArray(data?.content)) return data.content;
    return [];
  },

  async getPhotoForTrip(url: string): Promise<string> {
    const response = await smartFetch(url);
    if (!response.ok) throw new Error('Ошибка загрузки фотографий');
    
    const blob = await response.blob();
    return URL.createObjectURL(blob);
  },

  async createBooking(tripId: number): Promise<any> {
    const response = await smartFetch(`${API_CONFIG.BASE_URL}/api/travelers/bookings`, {
        method: 'POST',
        body: JSON.stringify({ tripId })
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.message || 'Ошибка при бронировании');
    }

    return response.json();
}
};
