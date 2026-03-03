import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { AUTH_API } from '../services/api';

export default function AuthPage() {
    const navigate = useNavigate();
    const [tab, setTab] = useState('login');
    const [msg, setMsg] = useState(null);

    // Login state
    const [login, setLogin] = useState({ username: '', password: '' });

    // Register state
    const [reg, setReg] = useState({
        username: '',
        password: '',
        name: '',
        address: '',
        age: 18,
    });

    // Verifică dacă userul e deja autentificat
    useEffect(() => {
        const token = localStorage.getItem('token');
        if (token) {
            navigate('/', { replace: true });
        }
    }, [navigate]);

    const handleLogin = async (e) => {
        e.preventDefault();
        setMsg(null);

        try {
            const res = await fetch(`${AUTH_API}/login`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(login),
            });

            if (!res.ok) {
                const errorData = await res.json().catch(() => ({}));
                throw new Error(errorData.message || 'Invalid credentials');
            }

            const data = await res.json();

            // Salvează datele în localStorage
            localStorage.setItem('token', data.token);
            localStorage.setItem('username', data.username);

            // Extrage role și userId din JWT token
            const payload = JSON.parse(atob(data.token.split('.')[1]));
            localStorage.setItem('role', payload.role);
            localStorage.setItem('userId', payload.id || payload.userId || payload.sub);

            // Redirect la dashboard
            navigate('/', { replace: true });

        } catch (err) {
            setMsg({ type: 'error', text: err.message });
        }
    };

    const handleRegister = async (e) => {
        e.preventDefault();
        setMsg(null);

        try {
            const res = await fetch(`${AUTH_API}/register`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(reg),
            });

            if (!res.ok) {
                let text = 'Registration failed';
                try {
                    const d = await res.json();
                    if (d?.message) text = d.message;
                } catch {}
                throw new Error(text);
            }

            setMsg({ type: 'success', text: 'Registration successful! Please login.' });
            setTab('login');

        } catch (err) {
            setMsg({ type: 'error', text: err.message });
        }
    };

    return (
        <div className="auth-page">
            <div className="auth-card">
                <h1 className="auth-title">Energy Management System</h1>

                {/* Tabs */}
                <div className="auth-tabs">
                    <button
                        className={`auth-tab ${tab === 'login' ? 'active' : ''}`}
                        onClick={() => setTab('login')}
                    >
                        Login
                    </button>
                    <button
                        className={`auth-tab ${tab === 'register' ? 'active' : ''}`}
                        onClick={() => setTab('register')}
                    >
                        Register
                    </button>
                </div>

                {/* Alert Messages */}
                {msg && (
                    <div className={`alert ${msg.type === 'error' ? 'alert-error' : 'alert-success'}`}>
                        {msg.text}
                    </div>
                )}

                {/* Login Form */}
                {tab === 'login' ? (
                    <form onSubmit={handleLogin}>
                        <div className="form-group">
                            <label className="form-label">Username</label>
                            <input
                                className="form-input"
                                required
                                value={login.username}
                                onChange={(e) => setLogin({ ...login, username: e.target.value })}
                            />
                        </div>
                        <div className="form-group">
                            <label className="form-label">Password</label>
                            <input
                                type="password"
                                className="form-input"
                                required
                                value={login.password}
                                onChange={(e) => setLogin({ ...login, password: e.target.value })}
                            />
                        </div>
                        <button className="btn btn-primary" type="submit">
                            Login
                        </button>
                    </form>
                ) : (
                    /* Register Form */
                    <form onSubmit={handleRegister}>
                        <div className="form-group">
                            <label className="form-label">Username</label>
                            <input
                                className="form-input"
                                required
                                value={reg.username}
                                onChange={(e) => setReg({ ...reg, username: e.target.value })}
                            />
                        </div>
                        <div className="form-group">
                            <label className="form-label">Password</label>
                            <input
                                type="password"
                                className="form-input"
                                required
                                value={reg.password}
                                onChange={(e) => setReg({ ...reg, password: e.target.value })}
                            />
                        </div>
                        <div className="form-group">
                            <label className="form-label">Name</label>
                            <input
                                className="form-input"
                                required
                                value={reg.name}
                                onChange={(e) => setReg({ ...reg, name: e.target.value })}
                            />
                        </div>
                        <div className="form-group">
                            <label className="form-label">Address</label>
                            <input
                                className="form-input"
                                required
                                value={reg.address}
                                onChange={(e) => setReg({ ...reg, address: e.target.value })}
                            />
                        </div>
                        <div className="form-group">
                            <label className="form-label">Age</label>
                            <input
                                type="number"
                                min="18"
                                className="form-input"
                                required
                                value={reg.age}
                                onChange={(e) => setReg({ ...reg, age: Number(e.target.value) })}
                            />
                        </div>
                        <button className="btn btn-primary" type="submit">
                            Register
                        </button>
                    </form>
                )}
            </div>
        </div>
    );
}