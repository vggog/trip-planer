import React, { useEffect, useState, useRef } from 'react';
import { Client, IMessage } from '@stomp/stompjs';
import { ChatService, ChatShortInfo, ChatResponse, MessageResponse } from '../../services/chat.service';
import { AuthService } from '../../services/auth.service';
import './Chats.css';

export default function Chats() {
    const [chatList, setChatList] = useState<ChatShortInfo[]>([]);
    const [activeChat, setActiveChat] = useState<ChatResponse | null>(null);
    const [selectedId, setSelectedId] = useState<string | null>(null);
    const [newMessage, setNewMessage] = useState('');
    const [loading, setLoading] = useState(true);
    const [chatDetailsLoading, setChatDetailsLoading] = useState(false);
    const [isConnected, setIsConnected] = useState(false);

    const stompClient = useRef<Client | null>(null);
    const messagesEndRef = useRef<HTMLDivElement>(null);
    const messageInputRef = useRef<HTMLTextAreaElement>(null);
    const currentUserEmail = localStorage.getItem('userEmail');

    const scrollToBottom = () => {
        messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
    };

    useEffect(() => {
        const client = new Client({
            brokerURL: 'ws://127.0.0.1:9000/ws-chat',
            connectHeaders: {
                Authorization: `Bearer ${localStorage.getItem('accessToken')}`
            },
            reconnectDelay: 5000,
            onConnect: () => {
                console.log('STOMP: Connected');
                setIsConnected(true);
            },
            onDisconnect: () => {
                setIsConnected(false);
            },
            onStompError: async (frame) => {
                const errorMsg = frame.headers['message'];
                if (errorMsg?.includes('401') || errorMsg?.includes('expired')) {
                    try {
                        const newToken = await AuthService.refreshToken();
                        if (stompClient.current) {
                            stompClient.current.connectHeaders = { Authorization: `Bearer ${newToken}` };
                            stompClient.current.deactivate();
                            stompClient.current.activate();
                        }
                    } catch (err) {
                        AuthService.logout();
                        window.location.href = '/login';
                    }
                }
            }
        });

        client.activate();
        stompClient.current = client;

        return () => { client.deactivate(); };
    }, []);

    useEffect(() => { loadChatList(); }, []);

    useEffect(() => {
        if (!selectedId) return;

        loadChatDetails(selectedId);

        if (!isConnected || !stompClient.current) return;

        const subscription = stompClient.current.subscribe(`/topic/chat/${selectedId}`, (message: IMessage) => {
            const receivedMsg: MessageResponse = JSON.parse(message.body);
            
            setActiveChat(prev => {
                if (!prev) return prev;
                return { 
                    ...prev, 
                    messages: [...prev.messages, receivedMsg] 
                };
            });
        });

        return () => { subscription.unsubscribe(); };
    }, [selectedId, isConnected]);

    useEffect(() => { scrollToBottom(); }, [activeChat]);

    useEffect(() => {
        const textarea = messageInputRef.current;
        if (!textarea) return;

        textarea.style.height = 'auto';

        const computedStyle = window.getComputedStyle(textarea);
        const lineHeight = parseFloat(computedStyle.lineHeight) || 20;
        const paddingTop = parseFloat(computedStyle.paddingTop) || 0;
        const paddingBottom = parseFloat(computedStyle.paddingBottom) || 0;
        const borderTop = parseFloat(computedStyle.borderTopWidth) || 0;
        const borderBottom = parseFloat(computedStyle.borderBottomWidth) || 0;
        const maxHeight = (lineHeight * 10) + paddingTop + paddingBottom + borderTop + borderBottom;

        textarea.style.height = `${Math.min(textarea.scrollHeight, maxHeight)}px`;
        textarea.style.overflowY = textarea.scrollHeight > maxHeight ? 'auto' : 'hidden';
    }, [newMessage]);

    const loadChatList = async () => {
        try {
            const data = await ChatService.getUserChats();
            setChatList(data);
            if (data.length > 0) {
                setSelectedId(data[0].id);
            }
        } catch (err) {
            console.error("Ошибка загрузки списка чатов", err);
        } finally {
            setLoading(false);
        }
    };

    const loadChatDetails = async (id: string) => {
        setChatDetailsLoading(true);
        try {
            const data = await ChatService.getChatFullInfo(id);
            setActiveChat(data);
        } catch (e) {
            console.error("Ошибка загрузки деталей чата", e);
            setActiveChat(null);
        } finally {
            setChatDetailsLoading(false);
        }
    };

    const handleSend = (e: React.FormEvent) => {
        e.preventDefault();
        if (!newMessage.trim() || !selectedId || !isConnected) return;

        stompClient.current?.publish({
            destination: `/app/chat/${selectedId}/send`,
            body: JSON.stringify({
                content: newMessage,
                sender: currentUserEmail
            }),
        });

        setNewMessage('');
    };

    const handleMessageKeyDown = (e: React.KeyboardEvent<HTMLTextAreaElement>) => {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            handleSend(e);
        }
    };

    return (
        <div className="chats-page">
            <aside className="chats-sidebar">
                <div className="chats-header">
                    <h2>Чаты</h2>
                    <div className={`status-indicator ${isConnected ? 'online' : 'offline'}`}>
                        {isConnected ? 'В сети' : 'Подключение...'}
                    </div>
                </div>
                <div className="chat-list">
                    {loading ? (
                        <p className="chat-loading">Загрузка...</p>
                    ) : (
                        chatList.map((chat, index) => (
                            <div 
                                key={chat.id || `chat-sidebar-${chat.tripName}-${index}`} 
                                className={`chat-item ${selectedId === chat.id ? 'active' : ''}`}
                                onClick={() => setSelectedId(chat.id)}
                            >
                                <div className="chat-trip-name">{chat.tripName}</div>
                                <div className="chat-info-row">
                                    <span className="chat-guide-email">{chat.guideEmail}</span>
                                    {chat.unreadCount > 0 && (
                                        <span className="unread-badge">{chat.unreadCount}</span>
                                    )}
                                </div>
                            </div>
                        ))
                    )}
                </div>
            </aside>

            <main className="chat-window">
                {chatDetailsLoading ? (
                    <div className="chat-placeholder">
                        <div className="placeholder-icon">⌛</div>
                        <p>Загрузка сообщений...</p>
                    </div>
                ) : activeChat ? (
                    <>
                        <div className="chat-active-header">
                            <h3>{activeChat.tripName}</h3>
                        </div>
                        
                        <div className="messages-container">
                            {activeChat.messages.map((msg, idx) => {
                                const isMine = msg.sender === currentUserEmail;
                                return (
                                    <div 
                                        key={`msg-${msg.serialNumber || idx}-${msg.timestamp}`} 
                                        className={`message-bubble ${isMine ? 'outgoing' : 'incoming'}`}
                                    >
                                        {!isMine && <div className="message-sender-label">{msg.sender}</div>}
                                        <div className="message-content">{msg.content}</div>
                                        <div className="message-info">
                                            <span className="message-time">
                                                {new Date(msg.timestamp).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                                            </span>
                                            {isMine && <span className="read-status">{msg.isRead ? '✓✓' : '✓'}</span>}
                                        </div>
                                    </div>
                                );
                            })}
                            <div ref={messagesEndRef} />
                        </div>

                        <form className="chat-input-area" onSubmit={handleSend}>
                            <textarea
                                ref={messageInputRef}
                                className="chat-input"
                                placeholder="Напишите сообщение..."
                                value={newMessage}
                                onChange={(e) => setNewMessage(e.target.value)}
                                onKeyDown={handleMessageKeyDown}
                                disabled={!isConnected}
                                rows={1}
                            />
                            <button type="submit" className="send-btn" disabled={!isConnected || !newMessage.trim()}>➔</button>
                        </form>
                    </>
                ) : (
                    <div className="chat-placeholder">
                        <div className="placeholder-icon">💬</div>
                        <p>Выберите чат для начала общения</p>
                    </div>
                )}
            </main>
        </div>
    );
}
