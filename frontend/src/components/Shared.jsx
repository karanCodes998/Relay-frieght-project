import React, { useState, useEffect, useRef } from 'react';
import { NavLink, Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../context/AuthContext';

// ── Sidebar / Layout ────────────────────────────────────────────────────────
export function Layout({ title, children }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => { logout(); navigate('/login'); };

  const shipperLinks = [
    { to: '/dashboard', icon: '🏠', label: 'Dashboard' },
    { to: '/shipments', icon: '📦', label: 'Shipments' },
    { to: '/dashboards', icon: '📊', label: 'My Dashboards' },
    { to: '/notifications', icon: '🔔', label: 'Notifications' },
    { to: '/settings', icon: '⚙️', label: 'Account Settings' },
  ];
  const driverLinks = [
    { to: '/driver', icon: '🚛', label: 'Driver Portal' },
    { to: '/dashboards', icon: '📊', label: 'My Dashboards' },
    { to: '/notifications', icon: '🔔', label: 'Notifications' },
    { to: '/settings', icon: '⚙️', label: 'Account Settings' },
  ];
  const adminLinks = [
    { to: '/admin', icon: '🛠️', label: 'Admin Panel' },
    { to: '/shipments', icon: '📦', label: 'Shipments' },
    { to: '/notifications', icon: '🔔', label: 'Notifications' },
    { to: '/settings', icon: '⚙️', label: 'Account Settings' },
  ];

  const links = user?.role === 'DRIVER' ? driverLinks : user?.role === 'ADMIN' ? adminLinks : shipperLinks;

  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="sidebar-logo">
          <span>🚚</span> Relay Freight
        </div>
        <nav className="sidebar-nav">
          {links.map(l => (
            <NavLink key={l.to} to={l.to} className={({ isActive }) => 'nav-item' + (isActive ? ' active' : '')}>
              <span className="nav-icon">{l.icon}</span> {l.label}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-footer">
          <div className="user-info">
            <div className="user-avatar">{(user?.name || 'U')[0].toUpperCase()}</div>
            <div className="user-details">
              <div className="user-name">{user?.name}</div>
              <div className="user-role">{user?.role}</div>
            </div>
            <button className="logout-btn" onClick={handleLogout} title="Logout">🚪</button>
          </div>
        </div>
      </aside>
      <div className="main-content">
        <header className="topbar">
          <span className="topbar-title">{title}</span>
          <div className="topbar-actions">
            <NotificationBell />
          </div>
        </header>
        <main className="page-content">{children}</main>
      </div>
    </div>
  );
}

// ── Notification Bell ────────────────────────────────────────────────────────
export function NotificationBell() {
  const [count, setCount] = useState(0);
  const [notifs, setNotifs] = useState([]);
  const [open, setOpen] = useState(false);
  const ref = useRef(null);

  useEffect(() => {
    api.get('/notifications/unread-count').then(r => setCount(r.data.count)).catch(() => {});
    api.get('/notifications').then(r => setNotifs(r.data.slice(0, 5))).catch(() => {});
    const handler = e => { if (ref.current && !ref.current.contains(e.target)) setOpen(false); };
    document.addEventListener('mousedown', handler);
    return () => document.removeEventListener('mousedown', handler);
  }, []);

  const markRead = async (id) => {
    await api.put(`/notifications/${id}/read`).catch(() => {});
    setNotifs(n => n.map(x => x.id === id ? { ...x, isRead: true } : x));
    setCount(c => Math.max(0, c - 1));
  };

  return (
    <div className="bell-wrap" ref={ref} onClick={() => setOpen(o => !o)}>
      <span className="bell-icon">🔔</span>
      {count > 0 && <span className="bell-badge">{count > 99 ? '99+' : count}</span>}
      {open && (
        <div className="notif-dropdown" onClick={e => e.stopPropagation()}>
          <div className="notif-dropdown-header">Notifications</div>
          {notifs.length === 0 ? (
            <div style={{ padding: '16px', textAlign: 'center', color: '#888', fontSize: '0.85rem' }}>No notifications</div>
          ) : notifs.map(n => (
            <div key={n.id} className={`notif-item ${!n.isRead ? 'unread' : ''}`} onClick={() => markRead(n.id)}>
              <div className="notif-item-title">{n.title}</div>
              <div className="notif-item-msg">{n.message}</div>
              <div className="notif-item-time">{timeAgo(n.createdAt)}</div>
            </div>
          ))}
          <div className="notif-dropdown-footer">
            <Link to="/notifications" onClick={() => setOpen(false)}>View all notifications →</Link>
          </div>
        </div>
      )}
    </div>
  );
}

// ── Countdown Timer ──────────────────────────────────────────────────────────
export function Countdown({ endTime }) {
  const [secs, setSecs] = useState(0);
  useEffect(() => {
    const calc = () => Math.max(0, Math.floor((new Date(endTime) - Date.now()) / 1000));
    setSecs(calc());
    const t = setInterval(() => setSecs(calc()), 1000);
    return () => clearInterval(t);
  }, [endTime]);

  const m = Math.floor(secs / 60);
  const s = secs % 60;
  return (
    <span className={`countdown ${secs < 120 ? 'urgent' : ''}`}>
      {secs === 0 ? 'Expired' : `${m}:${String(s).padStart(2, '0')}`}
    </span>
  );
}

// ── Leg Strip ────────────────────────────────────────────────────────────────
export function LegStrip({ legs }) {
  if (!legs || legs.length === 0) return null;
  const cities = [legs[0].fromCity, ...legs.map(l => l.toCity)];
  const statusColor = { OPEN: '#34a853', ASSIGNED: '#1a73e8', EXPIRED: '#ea4335', COMPLETED: '#9c27b0' };

  return (
    <div className="leg-strip">
      {cities.map((city, i) => (
        <React.Fragment key={i}>
          <div className="leg-city">
            <div className="leg-city-dot" style={{ background: i < legs.length ? (statusColor[legs[i]?.status] || '#ccc') : statusColor[legs[i-1]?.status] || '#34a853' }} />
            <div className="leg-city-name">{city}</div>
          </div>
          {i < legs.length && (
            <div className="leg-connector">
              <div className="leg-line" />
              <div className="leg-dist">{legs[i].distanceKm?.toFixed(0)} km</div>
              <span className={`badge badge-${legs[i].status?.toLowerCase()}`} style={{ fontSize: '0.65rem', padding: '2px 5px' }}>
                {legs[i].status}
              </span>
            </div>
          )}
        </React.Fragment>
      ))}
    </div>
  );
}

// ── Score Panel ──────────────────────────────────────────────────────────────
export function ScorePanel({ score }) {
  if (!score) return null;
  const bars = [
    { label: 'Price', val: score.priceScore, color: '#1a73e8' },
    { label: 'Rating', val: score.ratingScore, color: '#34a853' },
    { label: 'Supply', val: score.supplyScore, color: '#fbbc04' },
  ];
  return (
    <div className="score-panel">
      <div className="score-title">🏆 Relay City Score</div>
      <div className="score-bars">
        {bars.map(b => (
          <div key={b.label} className="score-row">
            <span className="score-label">{b.label}</span>
            <div className="score-bar-wrap">
              <div className="score-bar" style={{ width: `${b.val * 10}%`, background: b.color }} />
            </div>
            <span className="score-val">{b.val}</span>
          </div>
        ))}
      </div>
      <div className="score-total">
        <div>
          <div style={{ fontSize: '0.75rem', color: '#888' }}>Final Score</div>
          <div className="score-final">{score.finalScore} / 10</div>
        </div>
        <div className="score-rec">{score.recommendation}</div>
      </div>
    </div>
  );
}

// ── Utility ──────────────────────────────────────────────────────────────────
export function timeAgo(dateStr) {
  if (!dateStr) return '';
  const diff = Date.now() - new Date(dateStr);
  const m = Math.floor(diff / 60000);
  if (m < 1) return 'just now';
  if (m < 60) return `${m}m ago`;
  const h = Math.floor(m / 60);
  if (h < 24) return `${h}h ago`;
  return `${Math.floor(h / 24)}d ago`;
}

export function Badge({ status }) {
  return <span className={`badge badge-${status?.toLowerCase()}`}>{status}</span>;
}

export function Spinner() {
  return <div className="spinner" />;
}

export function EmptyState({ icon = '📭', message = 'Nothing here yet' }) {
  return (
    <div className="empty-state">
      <div className="empty-state-icon">{icon}</div>
      <div>{message}</div>
    </div>
  );
}
