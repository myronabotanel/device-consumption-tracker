import React, { useEffect, useState, useRef } from 'react';
import { connectWebSocket, subscribeToChat, subscribeToAdminMessages } from '../services/websocket';
import { sendChatMessage, sendAdminReply } from '../services/chat';

export default function ChatWidget({ userId, role }) {
    const [sessionId, setSessionId] = useState(role === 'ADMIN' ? '' : (userId || 'guest-session'));
    const [messages, setMessages] = useState([]);
    const [input, setInput] = useState('');
    const [useAi, setUseAi] = useState(() => localStorage.getItem('chat-useAi') === 'true');
    const [sendToAdmin, setSendToAdmin] = useState(() => localStorage.getItem('chat-sendToAdmin') === 'true');
    const [targetSession, setTargetSession] = useState('');
    const listRef = useRef(null);

    // Subscriptions
    useEffect(() => {
        let subChat;
        let subAdmin;

        connectWebSocket(() => {
            if (role === 'ADMIN') {
                subAdmin = subscribeToAdminMessages((msg) => {
                    const incomingSession = msg.sessionId;
                    if (incomingSession && incomingSession !== sessionId) {
                        setSessionId(incomingSession);
                        setTargetSession(incomingSession);
                        setMessages([]);
                    }
                    setMessages((prev) => [...prev, msg]);
                });
            } else {
                subChat = subscribeToChat(sessionId, (msg) => {
                    setMessages((prev) => [...prev, msg]);
                });
            }
        });

        return () => {
            if (subChat) subChat.unsubscribe();
            if (subAdmin) subAdmin.unsubscribe();
        };
    }, [sessionId, role]);

    // Auto scroll
    useEffect(() => {
        if (listRef.current) {
            listRef.current.scrollTop = listRef.current.scrollHeight;
        }
    }, [messages]);

    const handleUseAiChange = (checked) => {
        setUseAi(checked);
        localStorage.setItem('chat-useAi', checked);
        if (checked) {
            setSendToAdmin(false);
            localStorage.setItem('chat-sendToAdmin', 'false');
        }
    };

    const handleSendToAdminChange = (checked) => {
        setSendToAdmin(checked);
        localStorage.setItem('chat-sendToAdmin', checked);
        if (checked) {
            setUseAi(false);
            localStorage.setItem('chat-useAi', 'false');
        }
    };

    const sendMessage = async () => {
        if (!input.trim()) return;
        try {
            if (role === 'ADMIN') {
                if (!targetSession) {
                    alert('Selectează un SessionId de client');
                    return;
                }
                await sendAdminReply(targetSession, userId, input.trim());
            } else {
                await sendChatMessage(sessionId, userId, input.trim(), useAi, sendToAdmin);
            }
            setInput('');
        } catch (err) {
            console.error(err);
            alert('Nu s-a putut trimite mesajul');
        }
    };

    const switchToSession = () => {
        if (targetSession && targetSession !== sessionId) {
            setMessages([]);
            setSessionId(targetSession);
        }
    };

    return (
        <div style={{ border: '1px solid #ddd', borderRadius: 10, padding: 16, background: '#fff' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 12 }}>
                <div>
                    <strong>Support Chat</strong>
                    <div style={{ fontSize: 12, color: '#666' }}>
                        {role === 'ADMIN'
                            ? `Admin Panel`
                            : 'Rule-based bot + AI la cerere'}
                    </div>
                </div>

                <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
                    {role === 'ADMIN' && (
                        <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
                            <input
                                type="text"
                                value={targetSession}
                                onChange={(e) => setTargetSession(e.target.value)}
                                placeholder="SessionId client"
                                style={{ width: 200, padding: 6, borderRadius: 6, border: '1px solid #ccc', fontSize: 12 }}
                            />
                            <button className="btn-add" style={{ padding: '6px 12px', fontSize: 12 }} onClick={switchToSession}>
                                Conectează
                            </button>
                        </div>
                    )}

                    {role !== 'ADMIN' && (
                        <>
                            <label style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: 12, cursor: 'pointer' }}>
                                <input
                                    type="checkbox"
                                    checked={sendToAdmin}
                                    onChange={(e) => handleSendToAdminChange(e.target.checked)}
                                />
                                Consultă un admin
                            </label>
                            <label style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: 12, cursor: 'pointer' }}>
                                <input
                                    type="checkbox"
                                    checked={useAi}
                                    onChange={(e) => handleUseAiChange(e.target.checked)}
                                    disabled={sendToAdmin}
                                />
                                Folosește AI
                            </label>
                        </>
                    )}
                </div>
            </div>

            <div
                ref={listRef}
                style={{ height: 300, overflowY: 'auto', background: '#f8f9fa', padding: 12, borderRadius: 8, marginBottom: 12 }}
            >
                {messages.length === 0 && (
                    <div style={{ color: '#999', textAlign: 'center', paddingTop: 40 }}>
                        {role === 'ADMIN'
                            ? 'Așteaptă mesaje sau conectează-te la un SessionId'
                            : 'Începe o conversație...'}
                    </div>
                )}

                {messages.map((m, idx) => {
                    const isUser = !m.automated && m.sender === userId;
                    const isAdmin = m.sender && m.sender.startsWith('admin-');
                    const isSystem = m.type === 'SYSTEM_MESSAGE';
                    return (
                        <div key={idx} style={{ marginBottom: 10, textAlign: isUser ? 'right' : 'left' }}>
                            <div style={{ fontSize: 11, color: '#666', marginBottom: 2 }}>
                                {m.sessionId && <span>{m.sessionId} </span>}
                                {m.sender} {m.ruleMatched && ` [${m.ruleMatched}]`} {m.type && ` (${m.type})`}
                            </div>
                            <div
                                style={{
                                    display: 'inline-block',
                                    padding: '10px 14px',
                                    borderRadius: 12,
                                    maxWidth: '75%',
                                    background: isUser
                                        ? '#d1f7c4'
                                        : isAdmin
                                            ? '#fff3cd'
                                            : isSystem
                                                ? '#f0f0f0'
                                                : '#eef2ff',
                                    border: isAdmin ? '1px solid #ffc107' : 'none',
                                    wordWrap: 'break-word'
                                }}
                            >
                                {m.content}
                            </div>
                        </div>
                    );
                })}
            </div>

            <div style={{ display: 'flex', gap: 8 }}>
                <input
                    value={input}
                    onChange={(e) => setInput(e.target.value)}
                    onKeyDown={(e) => e.key === 'Enter' && sendMessage()}
                    placeholder={role === 'ADMIN' ? 'Răspunde user-ului...' : 'Scrie mesajul tău...'}
                    style={{ flex: 1, padding: 10, borderRadius: 8, border: '1px solid #ccc', fontSize: 14 }}
                />
                <button
                    onClick={sendMessage}
                    className="btn-add"
                    disabled={!input.trim() || (role === 'ADMIN' && !targetSession)}
                >
                    Send
                </button>
            </div>

            {role !== 'ADMIN' && (
                <div style={{ marginTop: 8, fontSize: 11, color: '#666' }}>
                    <strong>Mod activ:</strong>{' '}
                    {sendToAdmin ? 'Conversație cu admin' : useAi ? 'Răspunsuri AI' : 'Răspunsuri automate (reguli)'}
                </div>
            )}
        </div>
    );
}
