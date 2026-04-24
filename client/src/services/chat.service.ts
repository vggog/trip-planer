import { API_CONFIG } from "../config";
import { authenticatedFetch } from "./api.helper";

export interface ChatShortInfo {
  id: string;
  tripName: string;
  guideEmail: string;
  participantCount: number;
  createdAt: string;
  unreadCount: number;
}

export interface MessageResponse {
  serialNumber: number;
  sender: string;
  content: string;
  timestamp: string;
  isRead: boolean;
}

export interface ChatResponse {
  id: string;
  tripName: string;
  createdAt: string;
  messages: MessageResponse[];
}

export const ChatService = {
  async getUserChats(): Promise<ChatShortInfo[]> {
    const response = await authenticatedFetch(API_CONFIG.CHATS.BASE);
    if (!response.ok) {
      throw new Error('Не удалось загрузить список чатов');
    }
    return response.json();
  },

  async getChatFullInfo(chatId: string): Promise<ChatResponse> {
    const response = await authenticatedFetch(API_CONFIG.CHATS.INFO(chatId)); 
    if (!response.ok) {
      throw new Error('Не удалось загрузить сообщения чата');
    }
    return response.json();
  },

  async sendMessage(chatId: string, content: string) {
    console.log(`Отправка сообщения в чат ${chatId}: ${content}`);
  }
};