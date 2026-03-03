import React from "react";
import { BrowserRouter as Router, Routes, Route, Navigate } from "react-router-dom";
import AuthPage from "./pages/AuthPage.jsx";
import Dashboard from "./pages/Dashboard.jsx";
import ProtectedRoute from "./components/ProtectedRoute.jsx";

export default function App() {
    return (
        <Router>
            <Routes>
                {/* Pagina de login - accesibilă doar dacă NU ești autentificat */}
                <Route path="/login" element={<AuthPage />} />

                {/* Dashboard unic - verifică token și afișează conținut bazat pe rol */}
                <Route
                    path="/"
                    element={
                        <ProtectedRoute>
                            <Dashboard />
                        </ProtectedRoute>
                    }
                />

                {/* Orice alt URL → redirect la / (dashboard sau login) */}
                <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
        </Router>
    );
}