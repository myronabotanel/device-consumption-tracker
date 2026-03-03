import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

let stompClient = null;
let pendingCallbacks = [];

export function connectWebSocket(onConnect) {
    if (stompClient && stompClient.active) {
        if (onConnect) onConnect(stompClient);
        return;
    }
    if (onConnect) pendingCallbacks.push(onConnect);

    const socket = new SockJS('http://localhost/api/websocket/ws');

    stompClient = new Client({
        webSocketFactory: () => socket,
        reconnectDelay: 5000,
        debug: () => {},
    });

    stompClient.onConnect = () => {
        console.log('WS connected');
        pendingCallbacks.forEach(cb => cb(stompClient));
        pendingCallbacks = [];
    };

    stompClient.onStompError = (err) => {
        console.error('STOMP error:', err);
    };

    stompClient.activate();
}

export function subscribeToDevice(deviceId, onMessage) {
    if (!stompClient) return;
    return stompClient.subscribe(`/topic/device/${deviceId}`, (msg) => {
        const body = JSON.parse(msg.body);
        onMessage(body);
    });
}

export function subscribeToDeviceAlerts(deviceId, onAlert) {
    if (!stompClient) return;
    return stompClient.subscribe(`/topic/device/${deviceId}/alert`, (msg) => {
        const body = JSON.parse(msg.body);
        onAlert(body);
    });
}

export function subscribeToChat(sessionId, onMessage) {
    if (!stompClient) return;
    return stompClient.subscribe(`/topic/chat/${sessionId}`, (msg) => {
        const body = JSON.parse(msg.body);
        onMessage(body);
    });
}

export function subscribeToAdminMessages(onMessage) {
    if (!stompClient) return;
    return stompClient.subscribe(`/topic/admin/messages`, (msg) => {
        const body = JSON.parse(msg.body);
        onMessage(body);
    });
}

export function disconnectWebSocket() {
    if (stompClient) {
        stompClient.deactivate();
        console.log("WebSocket disconnected");
    }
}
