import React, { useEffect, useState } from 'react';
import { Trash2, Bell } from 'lucide-react';
import { userApi, notificationApi } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useStore } from '../context/StoreContext';
import { formatDate } from '../utils/format';

export default function ProfilePage() {
  const { user } = useAuth();
  const { notify } = useStore();
  const [profile, setProfile] = useState({ fullName: user?.fullName || '', email: user?.email || '', phone: '', bio: '' });
  const [addresses, setAddresses] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [addrForm, setAddrForm] = useState({ label: 'Home', recipientName: user?.fullName || '', phone: '', line1: '', city: '', state: '', postalCode: '', defaultAddress: true });

  const load = () => {
    if (!user?.id) return;
    userApi.getProfile(user.id).then(setProfile).catch(() => {});
    userApi.getAddresses(user.id).then(setAddresses).catch(() => {});
    notificationApi.byUser(user.id).then(setNotifications).catch(() => {});
  };

  useEffect(() => { load(); }, [user?.id]);

  const saveProfile = async (e) => {
    e.preventDefault();
    try {
      await userApi.updateProfile(user.id, profile);
      notify('Profile updated successfully.');
    } catch (err) { notify(err.message, 'error'); }
  };

  const addAddress = async (e) => {
    e.preventDefault();
    try {
      await userApi.addAddress(user.id, addrForm);
      setAddrForm({ label: 'Home', recipientName: user.fullName, phone: '', line1: '', city: '', state: '', postalCode: '', defaultAddress: false });
      notify('Shipping address saved.');
      load();
    } catch (err) { notify(err.message, 'error'); }
  };

  return (
    <div className="container section-tight">
      <div className="section-header" style={{ marginBottom: 24 }}>
        <div>
          <span className="eyebrow">Account Settings</span>
          <h1 className="section-title">Customer Profile</h1>
          <p className="section-subtitle">{user?.email} · <span className="pill pill-info">{user?.role}</span></p>
        </div>
      </div>

      <div className="grid grid-2" style={{ gap: 28, alignItems: 'start' }}>
        <div className="panel">
          <h3 style={{ fontSize: 24, color: 'var(--forest)', marginBottom: 16 }}>Personal Details</h3>
          <form onSubmit={saveProfile}>
            <div className="field"><label>Full Name</label><input className="input" value={profile.fullName || ''} onChange={(e) => setProfile({ ...profile, fullName: e.target.value })} /></div>
            <div className="field"><label>Email</label><input className="input" disabled value={profile.email || ''} /></div>
            <div className="field"><label>Phone</label><input className="input" value={profile.phone || ''} onChange={(e) => setProfile({ ...profile, phone: e.target.value })} placeholder="+91 98765 43210" /></div>
            <div className="field"><label>About</label><textarea className="textarea" value={profile.bio || ''} onChange={(e) => setProfile({ ...profile, bio: e.target.value })} /></div>
            <button type="submit" className="btn btn-primary">Save Changes</button>
          </form>
        </div>

        <div style={{ display: 'flex', flexDirection: 'column', gap: 24 }}>
          <div className="panel">
            <h3 style={{ fontSize: 24, color: 'var(--forest)', marginBottom: 14 }}>Saved Addresses</h3>
            {addresses.length === 0 ? <p style={{ fontSize: 14, color: 'var(--ink-muted)' }}>No saved addresses yet.</p> : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 10, marginBottom: 18 }}>
                {addresses.map((a) => (
                  <div key={a.id} style={{ border: '1px solid var(--border)', borderRadius: 6, padding: 12, display: 'flex', justifyContent: 'space-between', alignItems: 'start' }}>
                    <div style={{ fontSize: 13 }}>
                      <strong>{a.label}</strong> {a.defaultAddress && <span className="pill pill-success">Default</span>}<br />
                      {a.recipientName} · {a.phone}<br />
                      {a.line1}, {a.city}, {a.state} {a.postalCode}
                    </div>
                    <button type="button" className="icon-btn" aria-label="Delete address" onClick={() => userApi.deleteAddress(user.id, a.id).then(load)}>
                      <Trash2 size={15} color="#9f3628" />
                    </button>
                  </div>
                ))}
              </div>
            )}
            <form onSubmit={addAddress} style={{ borderTop: '1px solid var(--border)', paddingTop: 14 }}>
              <div className="form-row">
                <div className="field"><label>Label</label><input className="input" required value={addrForm.label} onChange={(e) => setAddrForm({ ...addrForm, label: e.target.value })} /></div>
                <div className="field"><label>Phone</label><input className="input" required value={addrForm.phone} onChange={(e) => setAddrForm({ ...addrForm, phone: e.target.value })} /></div>
              </div>
              <div className="field"><label>Street Address</label><input className="input" required value={addrForm.line1} onChange={(e) => setAddrForm({ ...addrForm, line1: e.target.value })} /></div>
              <div className="form-row">
                <div className="field"><label>City</label><input className="input" required value={addrForm.city} onChange={(e) => setAddrForm({ ...addrForm, city: e.target.value })} /></div>
                <div className="field"><label>State</label><input className="input" required value={addrForm.state} onChange={(e) => setAddrForm({ ...addrForm, state: e.target.value })} /></div>
              </div>
              <div className="field"><label>Postal Code</label><input className="input" required value={addrForm.postalCode} onChange={(e) => setAddrForm({ ...addrForm, postalCode: e.target.value })} /></div>
              <button type="submit" className="btn btn-outline btn-sm">Add Address</button>
            </form>
          </div>

          <div className="panel">
            <h3 style={{ fontSize: 22, color: 'var(--forest)', marginBottom: 12, display: 'flex', alignItems: 'center', gap: 8 }}>
              <Bell size={18} /> Recent Notifications
            </h3>
            {notifications.length === 0 ? <p style={{ fontSize: 13, color: 'var(--ink-muted)' }}>No notifications yet.</p> : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                {notifications.slice(0, 5).map((n) => (
                  <div key={n.id} style={{ borderBottom: '1px solid var(--border)', paddingBottom: 8, fontSize: 13 }}>
                    <strong>{n.subject}</strong> <span style={{ color: 'var(--ink-subtle)', fontSize: 11 }}>· {formatDate(n.createdAt)}</span>
                    <div style={{ color: 'var(--ink-muted)' }}>{n.message}</div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
