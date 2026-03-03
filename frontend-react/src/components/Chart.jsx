import React, { useState, useEffect } from 'react';
import WebSocketManager from "./WebSocketManager";
import { MONITORING_API } from '../services/api';

import {
    LineChart, Line,
    BarChart, Bar,
    XAxis, YAxis, CartesianGrid, Tooltip,
    ResponsiveContainer
} from 'recharts';

export default function Chart({ device }) {

    const [selectedDate, setSelectedDate] = useState(
        new Date().toISOString().split('T')[0]
    );

    const [chartData, setChartData] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [chartType, setChartType] = useState('line'); // 'line' | 'bar'

    const fetchConsumption = async () => {
        if (!device?.id) return;

        setLoading(true);
        setError(null);

        try {
            const token = localStorage.getItem('token');

            const res = await fetch(
                `${MONITORING_API}/devices/${device.id}/consumption?date=${selectedDate}`,
                {
                    headers: {
                        'Authorization': `Bearer ${token}`,
                        'Content-Type': 'application/json'
                    }
                }
            );

            if (!res.ok) {
                const body = await res.json().catch(() => ({}));
                throw new Error(body.message || 'Failed to load consumption data');
            }

            const data = await res.json();

            // Normalizare: folosim ora din timestamp si totalConsumption din backend
            const normalized = (Array.isArray(data) ? data : []).map((item) => {
                const ts = item.timestamp || '';
                const hourFromTs = ts ? ts.substring(11, 13) : null;
                const hour = hourFromTs ?? String(item.hour ?? '00').padStart(2, '0');
                const consumption = item.totalConsumption ?? item.value ?? item.consumption ?? 0;

                return {
                    time: `${hour}:00`,
                    consumption,
                };
            }).sort((a, b) => a.time.localeCompare(b.time));

            setChartData(normalized);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchConsumption();
    }, [device, selectedDate]);

    return (
        <div style={{ marginTop: 30, padding: 20, background: '#fff', borderRadius: 12 }}>
            <h2 style={{ marginBottom: 20 }}>
                Energy Consumption – {device?.name}
            </h2>

            {/* Controls */}
            <div style={{ display: 'flex', gap: 20, marginBottom: 20 }}>
                <div>
                    <label>Select Date:</label>
                    <input
                        type="date"
                        value={selectedDate}
                        onChange={(e) => setSelectedDate(e.target.value)}
                        style={{ marginLeft: 10 }}
                    />
                </div>

                <div>
                    <label>Chart Type:</label>
                    <select
                        value={chartType}
                        onChange={(e) => setChartType(e.target.value)}
                        style={{ marginLeft: 10 }}
                    >
                        <option value="line">Line Chart</option>
                        <option value="bar">Bar Chart</option>
                    </select>
                </div>

                <button onClick={fetchConsumption} className="btn-add">
                    Refresh
                </button>
            </div>

            {/* 🔌 WebSocket Real-Time Updates */}
            <WebSocketManager
                key={device?.id}
                deviceId={device?.id}
                onMeasurement={(data) => {
                    // Expected data:
                    // { deviceId, timestamp, measurementValue, hourlyTotal }

                    const hour = data.timestamp.substring(11, 13) + ":00";

                    setChartData(prev => {
                        const exists = prev.find(p => p.time === hour);
                        if (exists) {
                            return prev.map(p =>
                                p.time === hour
                                    ? { ...p, consumption: data.hourlyTotal }
                                    : p
                            );
                        } else {
                            return [
                                ...prev,
                                { time: hour, consumption: data.hourlyTotal }
                            ].sort((a, b) => a.time.localeCompare(b.time));
                        }
                    });
                }}

                onAlert={(msg) => {
                    // ALERT FIX → folosim window.alert ca să nu suprascriem variabila
                    window.alert(
                        `⚠️ ALERTĂ: Device-ul a depășit consumul maxim!
Ora: ${msg.timestamp}
Current: ${msg.currentConsumption}`
                    );
                }}
            />

            {/* Messages */}
            {loading && <p>Loading data...</p>}
            {error && <p style={{ color: 'red' }}>❌ {error}</p>}

            {/* Chart */}
            {!loading && !error && chartData.length > 0 && (
                <div style={{ width: '100%', height: 350 }}>
                    <ResponsiveContainer>
                        {chartType === 'line' ? (
                            <LineChart data={chartData}>
                                <CartesianGrid strokeDasharray="3 3" />
                                <XAxis dataKey="time" />
                                <YAxis />
                                <Tooltip />
                                <Line type="monotone" dataKey="consumption" stroke="#3b82f6" strokeWidth={3} />
                            </LineChart>
                        ) : (
                            <BarChart data={chartData}>
                                <CartesianGrid strokeDasharray="3 3" />
                                <XAxis dataKey="time" />
                                <YAxis />
                                <Tooltip />
                                <Bar dataKey="consumption" fill="#3b82f6" />
                            </BarChart>
                        )}
                    </ResponsiveContainer>
                </div>
            )}

            {(!loading && !error && chartData.length === 0) && (
                <p>No data available for this date.</p>
            )}
        </div>
    );
}
