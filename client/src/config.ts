// const API_BASE_URL = import.meta.env.VITE_API_URL || ''; 

const API_BASE_URL = 'http://127.0.0.1:5000'; 
const CHAT_SERVICE_URL = "http://127.0.0.1:9000/api";
const BASE_URL = `${API_BASE_URL}/api`; 

export const API_CONFIG = {
  BASE_URL: API_BASE_URL,
  AUTH: {
    BASE: `${BASE_URL}/auth`,
    REFRESH: `${BASE_URL}/auth/refresh-token`,
  },
  VERIFICATION: {
    REQUESTS: `${BASE_URL}/admin/verification/requests`,
    
    GUIDES: `${BASE_URL}/admin/verification/guides`,
  },
  GUIDE: {
    VERIFY: `${BASE_URL}/guide/verification-request`,
    TRIPS: (guideId: string | number) => `${BASE_URL}/guide/${guideId}/trips`,
  },

  TRIPS: {
    CREATE: `${BASE_URL}/trips/create-trip`,
    GET_ALL: `${BASE_URL}/trips`,
    GET_TRAVELER: `${BASE_URL}/trips/traveler`,
  },

  REVIEWS: (tripId: string | number) => `${BASE_URL}/reviews/${tripId}`,
  REVIEWS_ADD: `${BASE_URL}/reviews/add-review`,

  CHATS: {
    BASE: `${CHAT_SERVICE_URL}/chats`,
    INFO: (chatId: string) => `${CHAT_SERVICE_URL}/chats/info/${chatId}`,
    SHORT_INFO: (chatId: string) => `${CHAT_SERVICE_URL}/chats/short-info/${chatId}`,
    PARTICIPANTS: (chatId: string) => `${CHAT_SERVICE_URL}/chats/${chatId}/participants`,
  },
};
