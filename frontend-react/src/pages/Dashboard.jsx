import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { ADMIN_API, DEVICE_API, USER_DEVICE_API, getAuthHeaders } from '../services/api';
import Chart from '../components/Chart';
import ChatWidget from '../components/ChatWidget';

export default function Dashboard() {
    const navigate = useNavigate();
    const [username] = useState(localStorage.getItem('username') || '');
    const [role] = useState(localStorage.getItem('role') || '');
    const [userId] = useState(localStorage.getItem('userId') || '');

    const [users, setUsers] = useState([]);
    const [devices, setDevices] = useState([]);
    const [myDevices, setMyDevices] = useState([]);
    const [assign, setAssign] = useState({ userId: null, deviceId: '' });

    // Tab activ
    const [activeTab, setActiveTab] = useState(role === 'ADMIN' ? 'users' : 'my-devices');

    // Device selectat pentru monitoring
    const [selectedDeviceForChart, setSelectedDeviceForChart] = useState(null);

    // User Forms (ADMIN)
    const [showUserForm, setShowUserForm] = useState(false);
    const [editingUser, setEditingUser] = useState(null);
    const [userFormData, setUserFormData] = useState({
        username: '',
        password: '',
        role: 'CLIENT',
        name: '',
        address: '',
        age: 18,
    });

    // Device Forms (ADMIN)
    const [showDeviceForm, setShowDeviceForm] = useState(false);
    const [editingDevice, setEditingDevice] = useState(null);
    const [deviceFormData, setDeviceFormData] = useState({
        name: '',
        maxConsumption: '',
    });

    const isAdmin = role === 'ADMIN';
    const isClient = role === 'CLIENT';

    const logout = () => {
        localStorage.clear();
        navigate('/login', { replace: true });
    };

    // ========== LOAD DATA ==========
    const loadUsers = async () => {
        if (!isAdmin) return;
        try {
            const res = await fetch(`${ADMIN_API}/users`, { headers: getAuthHeaders() });
            if (!res.ok) {
                setUsers([]);
                return;
            }
            const data = await res.json();
            setUsers(Array.isArray(data) ? data : []);
        } catch (err) {
            console.error('Users fetch error', err);
            setUsers([]);
        }
    };

    const loadDevices = async () => {
        if (!isAdmin) return;
        try {
            const res = await fetch(`${ADMIN_API}/devices`, { headers: getAuthHeaders() });
            if (!res.ok) {
                setDevices([]);
                return;
            }
            const data = await res.json();
            setDevices(Array.isArray(data) ? data : []);
        } catch (err) {
            console.error('Devices fetch error', err);
            setDevices([]);
        }
    };

    const loadMyDevices = async () => {
        if (!userId) return;
        try {
            const res = await fetch(`${USER_DEVICE_API}/${userId}`, { headers: getAuthHeaders() });
            if (!res.ok) {
                setMyDevices([]);
                return;
            }
            const body = await res.json();
            const list = Array.isArray(body) ? body : [];

            // Normalizează device-urile
            const normalized = list.map((d, i) => ({
                id: d.id || d.deviceId || String(i),
                name: d.name || d.deviceName || '',
                maxConsumption: d.maxConsumption ?? d.max_consumption ?? 0
            }));

            setMyDevices(normalized);
        } catch (err) {
            console.error('My devices fetch error', err);
            setMyDevices([]);
        }
    };

    // ========== USER CRUD (ADMIN) ==========
    const openUserForm = (user = null) => {
        if (!isAdmin) return;
        if (user) {
            setEditingUser(user);
            setUserFormData({
                username: user.username || '',
                password: '',
                role: user.role || 'CLIENT',
                name: user.name || '',
                address: user.address || '',
                age: user.age || 18,
            });
        } else {
            setEditingUser(null);
            setUserFormData({
                username: '',
                password: '',
                role: 'CLIENT',
                name: '',
                address: '',
                age: 18,
            });
        }
        setShowUserForm(true);
    };

    const saveUser = async (e) => {
        e.preventDefault();
        if (!isAdmin) return;

        try {
            if (editingUser) {
                const res = await fetch(`${ADMIN_API}/users/${editingUser.id}`, {
                    method: 'PUT',
                    headers: getAuthHeaders(),
                    body: JSON.stringify({
                        id: editingUser.id,
                        username: userFormData.username || editingUser.username,
                        password: userFormData.password || '',
                        role: userFormData.role || editingUser.role || 'CLIENT',
                        name: userFormData.name,
                        address: userFormData.address,
                        age: userFormData.age,
                    }),
                });

                if (res.ok) {
                    alert('✅ User updated!');
                } else {
                    alert('❌ Failed to update user');
                }
            } else {
                const res = await fetch(`${ADMIN_API}/users`, {
                    method: 'POST',
                    headers: getAuthHeaders(),
                    body: JSON.stringify(userFormData),
                });

                if (res.ok) {
                    alert('✅ User created!');
                } else {
                    alert('❌ Failed to create user');
                }
            }

            setShowUserForm(false);
            setEditingUser(null);
            loadUsers();
        } catch (err) {
            console.error('Save user error', err);
        }
    };

    const deleteUser = async (id) => {
        if (!isAdmin) return;
        if (!confirm('Are you sure you want to delete this user?')) return;

        const res = await fetch(`${ADMIN_API}/users/${id}`, {
            method: 'DELETE',
            headers: getAuthHeaders(),
        });

        if (res.ok) {
            alert('✅ User deleted');
            loadUsers();
        } else {
            alert('❌ Failed to delete user');
        }
    };

    // ========== DEVICE CRUD (ADMIN) ==========
    const openDeviceForm = (device = null) => {
        if (!isAdmin) return;
        if (device) {
            setEditingDevice(device);
            setDeviceFormData({
                name: device.name || '',
                maxConsumption: device.maxConsumption || '',
            });
        } else {
            setEditingDevice(null);
            setDeviceFormData({
                name: '',
                maxConsumption: '',
            });
        }
        setShowDeviceForm(true);
    };

    const saveDevice = async (e) => {
        e.preventDefault();
        if (!isAdmin) return;

        try {
            if (editingDevice) {
                const res = await fetch(`${ADMIN_API}/devices/${editingDevice.id}`, {
                    method: 'PUT',
                    headers: getAuthHeaders(),
                    body: JSON.stringify(deviceFormData),
                });

                if (res.ok) {
                    alert('✅ Device updated!');
                } else {
                    alert('❌ Failed to update device');
                }
            } else {
                const res = await fetch(`${ADMIN_API}/devices`, {
                    method: 'POST',
                    headers: getAuthHeaders(),
                    body: JSON.stringify(deviceFormData),
                });

                if (res.ok) {
                    alert('✅ Device created!');
                } else {
                    alert('❌ Failed to create device');
                }
            }

            setShowDeviceForm(false);
            setEditingDevice(null);
            loadDevices();
        } catch (err) {
            console.error('Save device error', err);
        }
    };

    const deleteDevice = async (id) => {
        if (!isAdmin) return;
        if (!confirm('Are you sure you want to delete this device?')) return;

        const res = await fetch(`${ADMIN_API}/devices/${id}`, {
            method: 'DELETE',
            headers: getAuthHeaders(),
        });

        if (res.ok) {
            alert('✅ Device deleted');
            loadDevices();
        } else {
            alert('❌ Failed to delete device');
        }
    };

    // ========== ASSIGN DEVICE (ADMIN) ==========
    const assignDevice = async () => {
        if (!isAdmin) return;
        if (!assign.userId || !assign.deviceId) return alert('Select user & device');

        const res = await fetch(`${USER_DEVICE_API}/${assign.userId}/${assign.deviceId}`, {
            method: 'POST',
            headers: getAuthHeaders(),
        });

        if (res.ok) {
            alert('✅ Device assigned!');
            setAssign({ userId: null, deviceId: '' });
            loadUsers();
        } else {
            alert('❌ Failed to assign device');
        }
    };

    // ========== LOAD DATA ON MOUNT ==========
    useEffect(() => {
        if (isAdmin) {
            loadUsers();
            loadDevices();
            loadMyDevices();
        } else if (isClient) {
            loadMyDevices();
        }
    }, []);

    // ========== RENDER ==========
    return (
        <div style={{ maxWidth: 1400, margin: '0 auto', padding: 20 }}>
            {/* Header */}
            <div className="dashboard-header">
                <div>
                    <h1 className="dashboard-title">
                        {isAdmin ? 'Admin Dashboard' : 'My Dashboard'}
                    </h1>
                    <div className="user-info">
                        Welcome, <span>{username}</span> ({role})
                    </div>
                </div>
                <button onClick={logout} className="btn-logout">
                    Logout
                </button>
            </div>

            {/* Tabs */}
            {isAdmin && (
                <div className="tabs">
                    <button onClick={() => setActiveTab('users')} className={`tab-btn ${activeTab === 'users' ? 'active' : ''}`}>
                        Users Management
                    </button>
                    <button onClick={() => setActiveTab('devices')} className={`tab-btn ${activeTab === 'devices' ? 'active' : ''}`}>
                        Devices Management
                    </button>
                    <button onClick={() => setActiveTab('my-devices')} className={`tab-btn ${activeTab === 'my-devices' ? 'active' : ''}`}>
                        My Devices & Monitoring
                    </button>
                </div>
            )}

            {/* USERS SECTION (ADMIN) */}
            {isAdmin && activeTab === 'users' && (
                <div className="section-card">
                    <div className="section-header">
                        <h2 className="section-title">Users</h2>
                        <button onClick={() => openUserForm()} className="btn-add">
                            ➕ New User
                        </button>
                    </div>

                    {/* User Form */}
                    {showUserForm && (
                        <form onSubmit={saveUser} style={{ marginBottom: 24, padding: 20, background: '#f8f9fa', borderRadius: 8 }}>
                            <h3>{editingUser ? 'Edit User' : 'Create New User'}</h3>

                            {!editingUser && (
                                <>
                                    <div className="form-group">
                                        <label className="form-label">Username</label>
                                        <input
                                            className="form-input"
                                            value={userFormData.username}
                                            onChange={(e) => setUserFormData({ ...userFormData, username: e.target.value })}
                                            required
                                        />
                                    </div>
                                    <div className="form-group">
                                        <label className="form-label">Password</label>
                                        <input
                                            type="password"
                                            className="form-input"
                                            value={userFormData.password}
                                            onChange={(e) => setUserFormData({ ...userFormData, password: e.target.value })}
                                            required
                                        />
                                    </div>
                                </>
                            )}

                            <div className="form-group">
                                <label className="form-label">Name</label>
                                <input
                                    className="form-input"
                                    value={userFormData.name}
                                    onChange={(e) => setUserFormData({ ...userFormData, name: e.target.value })}
                                />
                            </div>
                            <div className="form-group">
                                <label className="form-label">Address</label>
                                <input
                                    className="form-input"
                                    value={userFormData.address}
                                    onChange={(e) => setUserFormData({ ...userFormData, address: e.target.value })}
                                />
                            </div>
                            <div className="form-group">
                                <label className="form-label">Age</label>
                                <input
                                    type="number"
                                    min="18"
                                    className="form-input"
                                    value={userFormData.age}
                                    onChange={(e) => setUserFormData({ ...userFormData, age: Number(e.target.value) })}
                                />
                            </div>

                            {!editingUser && (
                                <div className="form-group">
                                    <label className="form-label">Role</label>
                                    <select
                                        className="form-select"
                                        value={userFormData.role}
                                        onChange={(e) => setUserFormData({ ...userFormData, role: e.target.value })}
                                    >
                                        <option value="CLIENT">Client</option>
                                        <option value="ADMIN">Admin</option>
                                    </select>
                                </div>
                            )}

                            <div className="modal-actions">
                                <button type="submit" className="btn-save">
                                    {editingUser ? 'Update' : 'Create'}
                                </button>
                                <button type="button" onClick={() => { setShowUserForm(false); setEditingUser(null); }} className="btn-cancel">
                                    Cancel
                                </button>
                            </div>
                        </form>
                    )}

                    {/* Users Table */}
                    <div className="table-container">
                        <table>
                            <thead>
                            <tr>
                                <th>Username</th>
                                <th>Name</th>
                                <th>Role</th>
                                <th>Age</th>
                                <th>Address</th>
                                <th>Actions</th>
                            </tr>
                            </thead>
                            <tbody>
                            {users.map((u) => (
                                <tr key={u.id}>
                                    <td>{u.username}</td>
                                    <td>{u.name || '-'}</td>
                                    <td>
                                            <span className={`badge ${u.role === 'ADMIN' ? 'badge-admin' : 'badge-client'}`}>
                                                {u.role}
                                            </span>
                                    </td>
                                    <td>{u.age || '-'}</td>
                                    <td>{u.address || '-'}</td>
                                    <td>
                                        <button onClick={() => openUserForm(u)} className="action-btn btn-edit">
                                            Edit
                                        </button>
                                        <button onClick={() => deleteUser(u.id)} className="action-btn btn-delete">
                                            Delete
                                        </button>
                                        <button onClick={() => setAssign((a) => ({ ...a, userId: u.id }))} className="action-btn" style={{ background: '#8e44ad', color: 'white' }}>
                                            Assign Device
                                        </button>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    </div>

                    {/* Assign Device */}
                    {assign.userId && (
                        <div style={{ marginTop: 16, display: 'flex', gap: 8, padding: 16, background: '#f8f9fa', borderRadius: 8 }}>
                            <select
                                className="form-select"
                                value={assign.deviceId}
                                onChange={(e) => setAssign({ ...assign, deviceId: e.target.value })}
                            >
                                <option value="">Select device</option>
                                {devices.map((d) => (
                                    <option key={d.id} value={d.id}>
                                        {d.name} ({d.maxConsumption} kWh)
                                    </option>
                                ))}
                            </select>
                            <button onClick={assignDevice} className="btn-add">
                                Assign
                            </button>
                            <button onClick={() => setAssign({ userId: null, deviceId: '' })} className="btn-cancel">
                                Cancel
                            </button>
                        </div>
                    )}
                </div>
            )}

            {/* DEVICES SECTION (ADMIN) */}
            {isAdmin && activeTab === 'devices' && (
                <div className="section-card">
                    <div className="section-header">
                        <h2 className="section-title">Devices</h2>
                        <button onClick={() => openDeviceForm()} className="btn-add">
                            ➕ New Device
                        </button>
                    </div>

                    {/* Device Form */}
                    {showDeviceForm && (
                        <form onSubmit={saveDevice} style={{ marginBottom: 24, padding: 20, background: '#f8f9fa', borderRadius: 8 }}>
                            <h3>{editingDevice ? 'Edit Device' : 'Create New Device'}</h3>
                            <div className="form-group">
                                <label className="form-label">Device Name</label>
                                <input
                                    className="form-input"
                                    value={deviceFormData.name}
                                    onChange={(e) => setDeviceFormData({ ...deviceFormData, name: e.target.value })}
                                    required
                                />
                            </div>
                            <div className="form-group">
                                <label className="form-label">Max Consumption (kWh)</label>
                                <input
                                    type="number"
                                    className="form-input"
                                    value={deviceFormData.maxConsumption}
                                    onChange={(e) => setDeviceFormData({ ...deviceFormData, maxConsumption: e.target.value })}
                                    required
                                />
                            </div>
                            <div className="modal-actions">
                                <button type="submit" className="btn-save">
                                    {editingDevice ? 'Update' : 'Create'}
                                </button>
                                <button type="button" onClick={() => { setShowDeviceForm(false); setEditingDevice(null); }} className="btn-cancel">
                                    Cancel
                                </button>
                            </div>
                        </form>
                    )}

                    {/* Devices Grid */}
                    <div className="device-grid">
                        {devices.map((d) => (
                            <div key={d.id} className="device-card">
                                <div className="device-name">{d.name}</div>
                                <div className="device-consumption">Max: {d.maxConsumption} kWh</div>
                                <div className="device-actions">
                                    <button onClick={() => openDeviceForm(d)} className="action-btn btn-edit">
                                        Edit
                                    </button>
                                    <button onClick={() => deleteDevice(d.id)} className="action-btn btn-delete">
                                        Delete
                                    </button>
                                </div>
                            </div>
                        ))}
                    </div>
                </div>
            )}

            {/* MY DEVICES & MONITORING SECTION */}
            {(activeTab === 'my-devices' || isClient) && (
                <div className="section-card">
                    <h2 className="section-title">
                        {isClient ? 'My Devices & Energy Monitoring' : 'My Devices & Monitoring'}
                    </h2>

                    {myDevices.length === 0 ? (
                        <p>No devices assigned yet.</p>
                    ) : (
                        <>
                            <div className="device-grid" style={{ marginBottom: 30 }}>
                                {myDevices.map((d) => (
                                    <div key={d.id} className="device-card">
                                        <div className="device-name">{d.name}</div>
                                        <div className="device-consumption">Max: {d.maxConsumption} kWh</div>
                                        <button
                                            onClick={() => setSelectedDeviceForChart(d)}
                                            className="btn-add"
                                            style={{ width: '100%', marginTop: 10 }}
                                        >
                                            📊 View Consumption
                                        </button>
                                    </div>
                                ))}
                            </div>

                            {/* Chart și WebSocket */}
                            {selectedDeviceForChart && (
                                <>
                                    <Chart device={selectedDeviceForChart} />
                                </>
                            )}
                        </>
                    )}
                </div>
            )}

            {/* Support Chat (vizibil pentru toti userii logati) */}
            <div className="section-card" style={{ marginTop: 24 }}>
                <h2 className="section-title">Customer Support Chat</h2>
                <ChatWidget userId={userId} role={role} />
            </div>
        </div>
    );
}
