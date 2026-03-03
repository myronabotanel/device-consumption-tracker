import React, { useEffect } from 'react';
import { connectWebSocket, subscribeToDevice, subscribeToDeviceAlerts } from '../services/websocket';

export default function WebSocketManager({ deviceId, onMeasurement, onAlert }) {

    useEffect(() => {
        if (!deviceId) return;

        let measurementSub = null;
        let alertSub = null;

        connectWebSocket((client) => {
            measurementSub = subscribeToDevice(deviceId, (data) => {
                console.log("📩 Live measurement:", data);
                onMeasurement(data);
            });

            // ⚠️ Alerte live (maxConsumption exceeded)
            alertSub = subscribeToDeviceAlerts(deviceId, (alert) => {
                console.log("⚠️ Live alert:", alert);
                onAlert(alert);
            });
        });

        return () => {
            if (measurementSub) measurementSub.unsubscribe();
            if (alertSub) alertSub.unsubscribe();
        };

    }, [deviceId]);

    return null; // Nu afișează nimic în UI
}
