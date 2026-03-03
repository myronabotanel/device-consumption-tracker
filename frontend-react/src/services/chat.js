import { getAuthHeaders } from './api';

const CHAT_API = 'http://localhost/api/websocket/chat';

export async function sendChatMessage(sessionId, userId, message, useAi = false, sendToAdmin = false) {
    const res = await fetch(`${CHAT_API}/message`, {
        method: 'POST',
        headers: getAuthHeaders(),
        body: JSON.stringify({
            sessionId,
            userId,
            message,
            useAi,
            sendToAdmin
        })
    });

    if (!res.ok) {
        const body = await res.json().catch(() => ({}));
        throw new Error(body.error || 'Failed to send chat message');
    }

    return res.json();
}

export async function sendAdminReply(sessionId, adminId, message) {
    const res = await fetch(`${CHAT_API}/admin/reply`, {
        method: 'POST',
        headers: getAuthHeaders(),
        body: JSON.stringify({
            sessionId,
            userId: adminId,
            message
        })
    });

    if (!res.ok) {
        const body = await res.json().catch(() => ({}));
        throw new Error(body.error || 'Failed to send admin reply');
    }
    return res.json();
}
