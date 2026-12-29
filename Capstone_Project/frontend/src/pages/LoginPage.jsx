import React, { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useStore } from '../context/StoreContext';

export default function LoginPage() {
  const { login, loading } = useAuth();
  const { notify } = useStore();
  const navigate = useNavigate();
  const location = useLocation();
  const [form, setForm] = useState({ email: '', password: '' });
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const user = await login(form.email, form.password);
      notify(`Welcome back, ${user.fullName}!`);
      navigate(location.state?.from || (user.role === 'ROLE_ADMIN' ? '/admin' : '/'));
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="container section">
      <div className="panel" style={{ maxWidth: 460, margin: '0 auto', padding: 36 }}>
        <span className="eyebrow">Welcome Back</span>
        <h1 style={{ fontSize: 36, color: 'var(--forest)', marginBottom: 8 }}>Sign in to NovaCart</h1>
        <p style={{ color: 'var(--ink-muted)', fontSize: 14, marginBottom: 24 }}>
          Access your saved wishlist, shopping bag, and order tracking.
        </p>

        {error && <div className="alert alert-error">{error}</div>}

        <form onSubmit={handleSubmit}>
          <div className="field">
            <label htmlFor="email">Email Address</label>
            <input id="email" type="email" className="input" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} placeholder="you@example.com" />
          </div>
          <div className="field">
            <label htmlFor="password">Password</label>
            <input id="password" type="password" className="input" required value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} placeholder="Enter your password" />
          </div>
          <button type="submit" className="btn btn-primary btn-block btn-lg" disabled={loading}>
            {loading ? 'Signing in...' : 'Sign In'}
          </button>
        </form>

        <div className="alert alert-info" style={{ marginTop: 20, fontSize: 12 }}>
          <strong>Academic Demo Accounts:</strong><br />
          Customer: <code>vamsi@novacart.local</code> / <code>Customer@123</code><br />
          Admin: <code>admin@novacart.local</code> / <code>Admin@123</code>
        </div>

        <p style={{ textAlign: 'center', fontSize: 14, marginTop: 18, color: 'var(--ink-muted)' }}>
          New to NovaCart? <Link to="/register" style={{ color: 'var(--forest)', fontWeight: 600 }}>Create an account</Link>
        </p>
      </div>
    </div>
  );
}
