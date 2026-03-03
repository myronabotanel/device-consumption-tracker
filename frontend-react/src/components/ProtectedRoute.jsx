import { Navigate } from "react-router-dom";

export default function ProtectedRoute({ children }) {
    const token = localStorage.getItem("token");

    // Dacă nu există token, redirect la login
    if (!token) {
        return <Navigate to="/login" replace />;
    }

    return children;
}