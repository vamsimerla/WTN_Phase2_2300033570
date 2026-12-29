import React from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function ProtectedRoute({ children, adminOnly = false }) {
  const { user, isAdmin } = useAuth();
  const location = useLocation();

  if (!user) {
    return <Navigate to="/login" state={{ from: location.pathname }} replace />;
  }
  if (adminOnly && !isAdmin) {
    return (
      <div className="container section">
        <div className="empty-state">
          <h3>Administrator Access Required</h3>
          <p>This area is restricted to NovaCart administrators. Sign in with an admin account to manage the catalog, inventory, and orders.</p>
        </div>
      </div>
    );
  }
  return children;
}
