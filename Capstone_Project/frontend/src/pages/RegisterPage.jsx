import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useStore } from '../context/StoreContext';

export default function RegisterPage() {
  const { register, loading } = useAuth();
  const { notify } = useStore();
  const navigate = useNavigate();
  const [form, setForm] = useState({ fullName: '', email: '', password: '' });
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const user = await register(form.fullName, form.email, form.password);
      notify(`Welcome to NovaCart, ${user.fullName}!`);
      navigate('/');
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="container section">
      <div className="panel" style={{ maxWidth: 460, margin: '0 auto', padding: 36 }}>
        <span className="eyebrow">Join NovaCart</span>
        <h1 style={{ fontSize: 36, color: 'var(--forest)', marginBottom: 8 }}>Create Account</h1>
        <p style={{ color: 'var(--ink-muted)', fontSize: 14, marginBottom: 24 }}>
          Enjoy persistent wishlists, express checkout, and live delivery updates.
        </p>

        {error && <div className="alert alert-error">{error}</div>}

        <form onSubmit={handleSubmit}>
          <div className="field">
            <label htmlFor="fullName">Full Name</label>
            <input id="fullName" className="input" required value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} placeholder="Vamsi Merla" />
          </div>
          <div className="field">
            <label htmlFor="email">Email Address</label>
            <input id="email" type="email" className="input" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} placeholder="you@example.com" />
          </div>
          <div className="field">
            <label htmlFor="password">Password (min 6 characters)</label>
            <input id="password" type="password" className="input" minLength={6} required value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} placeholder="Create a secure password" />
          </div>
          <button type="submit" className="btn btn-primary btn-block btn-lg" disabled={loading}>
            {loading ? 'Creating account...' : 'Create Account'}
          </button>
        </form>

        <p style={{ textAlign: 'center', fontSize: 14, marginTop: 18, color: 'var(--ink-muted)' }}>
          Already have an account? <Link to="/login" style={{ color: 'var(--forest)', fontWeight: 600 }}>Sign in</Link>
        </p>
      </div>
    </div>
  );
}
