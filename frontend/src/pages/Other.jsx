import React, { useState, useEffect } from 'react';
import { Layout, Spinner, EmptyState, timeAgo } from '../components/Shared';
import api from '../context/AuthContext';
import { useAuth } from '../context/AuthContext';

// ── Notifications Page ─────────────────────────────────────────────────────
export function Notifications() {
  const [notifs, setNotifs] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = () => {
    api.get('/notifications').then(r => { setNotifs(r.data); setLoading(false); }).catch(() => setLoading(false));
  };

  useEffect(() => { load(); }, []);

  const markRead = async (id) => {
    await api.put(`/notifications/${id}/read`).catch(() => {});
    setNotifs(n => n.map(x => x.id === id ? { ...x, isRead: true } : x));
  };

  const markAllRead = async () => {
    await api.put('/notifications/read-all').catch(() => {});
    setNotifs(n => n.map(x => ({ ...x, isRead: true })));
  };

  const typeIcon = { NEW_BID: '💰', BID_ACCEPTED: '✅', BID_REJECTED: '❌', NEW_LEG: '🔓', LEG_EXPIRED: '⏰' };

  return (
    <Layout title="Notifications">
      <div className="section-header">
        <h2 className="section-title">Notifications</h2>
        <button className="btn btn-outline btn-sm" onClick={markAllRead}>✓ Mark all read</button>
      </div>
      {loading ? <Spinner /> : notifs.length === 0 ? (
        <EmptyState icon="🔔" message="No notifications yet" />
      ) : (
        <div className="card" style={{ padding: 0 }}>
          {notifs.map(n => (
            <div key={n.id} onClick={() => markRead(n.id)} style={{
              padding: '14px 20px', borderBottom: '1px solid var(--border)', cursor: 'pointer',
              background: n.isRead ? '#fff' : '#f0f7ff',
              borderLeft: n.isRead ? 'none' : '3px solid #1a73e8'
            }}>
              <div style={{ display: 'flex', gap: '12px', alignItems: 'flex-start' }}>
                <span style={{ fontSize: '1.3rem' }}>{typeIcon[n.type] || '📢'}</span>
                <div style={{ flex: 1 }}>
                  <div style={{ fontWeight: n.isRead ? 400 : 600, fontSize: '0.9rem' }}>{n.title}</div>
                  <div style={{ fontSize: '0.82rem', color: '#5f6368', marginTop: '2px' }}>{n.message}</div>
                  <div style={{ fontSize: '0.75rem', color: '#9aa0a6', marginTop: '4px' }}>{timeAgo(n.createdAt)}</div>
                </div>
                {!n.isRead && <span style={{ width: '8px', height: '8px', borderRadius: '50%', background: '#1a73e8', marginTop: '6px', flexShrink: 0 }} />}
              </div>
            </div>
          ))}
        </div>
      )}
    </Layout>
  );
}

// ── Notification Preferences ──────────────────────────────────────────────────
function NotifPrefsPanel() {
  const [prefs, setPrefs] = useState(null);
  const [saved, setSaved] = useState(false);

  useEffect(() => {
    api.get('/notifications/preferences').then(r => setPrefs(r.data[0] || {})).catch(() => setPrefs({}));
  }, []);

  const save = async () => {
    await api.put('/notifications/preferences', prefs).catch(() => {});
    setSaved(true); setTimeout(() => setSaved(false), 2000);
  };

  if (!prefs) return <Spinner />;

  const items = [
    { key: 'newBidViaPush', label: 'New bid received (push)' },
    { key: 'bidAcceptedViaPush', label: 'Bid accepted (push)' },
    { key: 'legExpiredViaPush', label: 'Leg expired (push)' },
    { key: 'newLegViaPush', label: 'New leg available (push)' },
  ];

  return (
    <div>
      {saved && <div className="alert alert-success">Preferences saved!</div>}
      {items.map(({ key, label }) => (
        <div key={key} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '12px 0', borderBottom: '1px solid var(--border)' }}>
          <span style={{ fontSize: '0.9rem' }}>{label}</span>
          <label style={{ cursor: 'pointer', display: 'flex', alignItems: 'center', gap: '8px' }}>
            <input type="checkbox" checked={!!prefs[key]} onChange={e => setPrefs({ ...prefs, [key]: e.target.checked })} />
            <span style={{ fontSize: '0.82rem', color: prefs[key] ? '#34a853' : '#888' }}>{prefs[key] ? 'On' : 'Off'}</span>
          </label>
        </div>
      ))}
      <div style={{ marginTop: '16px' }}>
        <button className="btn btn-primary" onClick={save}>Save Preferences</button>
      </div>
    </div>
  );
}

// ── Account Settings ────────────────────────────────────────────────────────
export function AccountSettings() {
  const { user } = useAuth();
  const [profile, setProfile] = useState({ name: user?.name || '', phone: '', city: '', truckNumber: '', truckType: '' });
  const [password, setPassword] = useState({ currentPassword: '', newPassword: '', confirmPassword: '' });
  const [profMsg, setProfMsg] = useState('');
  const [passMsg, setPassMsg] = useState('');
  const [tab, setTab] = useState('profile');

  useEffect(() => {
    api.get('/auth/me').then(r => {
      const u = r.data.user;
      const d = r.data.driver;
      setProfile({ name: u.name || '', phone: u.phone || '', city: d?.city || '', truckNumber: d?.truckNumber || '', truckType: d?.truckType || '' });
    }).catch(() => {});
  }, []);

  const saveProfile = async () => {
    try { await api.put('/auth/profile', profile); setProfMsg('Profile updated!'); setTimeout(() => setProfMsg(''), 2000); }
    catch (e) { setProfMsg('Error: ' + (e.response?.data?.error || 'Failed')); }
  };

  const savePassword = async () => {
    if (password.newPassword !== password.confirmPassword) { setPassMsg('Passwords do not match'); return; }
    try { await api.put('/auth/password', password); setPassMsg('Password changed!'); setPassword({ currentPassword: '', newPassword: '', confirmPassword: '' }); setTimeout(() => setPassMsg(''), 2000); }
    catch (e) { setPassMsg('Error: ' + (e.response?.data?.error || 'Failed')); }
  };

  return (
    <Layout title="Account Settings">
      <div className="tabs">
        <button className={'tab-btn ' + (tab === 'profile' ? 'active' : '')} onClick={() => setTab('profile')}>👤 Profile</button>
        <button className={'tab-btn ' + (tab === 'password' ? 'active' : '')} onClick={() => setTab('password')}>🔑 Password</button>
        <button className={'tab-btn ' + (tab === 'notifs' ? 'active' : '')} onClick={() => setTab('notifs')}>🔔 Notification Preferences</button>
      </div>
      {tab === 'profile' && (
        <div className="card">
          {profMsg && <div className={'alert ' + (profMsg.startsWith('Error') ? 'alert-error' : 'alert-success')}>{profMsg}</div>}
          <div className="form-row">
            <div className="form-group"><label className="form-label">Full Name</label>
              <input className="form-control" value={profile.name} onChange={e => setProfile({ ...profile, name: e.target.value })} /></div>
            <div className="form-group"><label className="form-label">Phone</label>
              <input className="form-control" value={profile.phone} onChange={e => setProfile({ ...profile, phone: e.target.value })} /></div>
          </div>
          {user?.role === 'DRIVER' && (
            <div className="form-row">
              <div className="form-group"><label className="form-label">Base City</label>
                <input className="form-control" value={profile.city} onChange={e => setProfile({ ...profile, city: e.target.value })} /></div>
              <div className="form-group"><label className="form-label">Truck Number</label>
                <input className="form-control" value={profile.truckNumber} onChange={e => setProfile({ ...profile, truckNumber: e.target.value })} /></div>
              <div className="form-group"><label className="form-label">Truck Type</label>
                <input className="form-control" value={profile.truckType} onChange={e => setProfile({ ...profile, truckType: e.target.value })} /></div>
            </div>
          )}
          <button className="btn btn-primary" onClick={saveProfile}>Save Profile</button>
        </div>
      )}
      {tab === 'password' && (
        <div className="card">
          {passMsg && <div className={'alert ' + (passMsg.startsWith('Error') ? 'alert-error' : 'alert-success')}>{passMsg}</div>}
          <div className="form-group"><label className="form-label">Current Password</label>
            <input className="form-control" type="password" value={password.currentPassword} onChange={e => setPassword({ ...password, currentPassword: e.target.value })} /></div>
          <div className="form-group"><label className="form-label">New Password</label>
            <input className="form-control" type="password" value={password.newPassword} onChange={e => setPassword({ ...password, newPassword: e.target.value })} /></div>
          <div className="form-group"><label className="form-label">Confirm New Password</label>
            <input className="form-control" type="password" value={password.confirmPassword} onChange={e => setPassword({ ...password, confirmPassword: e.target.value })} /></div>
          <button className="btn btn-primary" onClick={savePassword}>Change Password</button>
        </div>
      )}
      {tab === 'notifs' && (
        <div className="card"><h3 style={{ marginBottom: '16px' }}>Notification Preferences</h3><NotifPrefsPanel /></div>
      )}
    </Layout>
  );
}

// ── Dashboard Builder ─────────────────────────────────────────────────────────
export function DashboardBuilder() {
  const { user } = useAuth();
  const [dashboards, setDashboards] = useState([]);
  const [active, setActive] = useState(null);
  const [widgets, setWidgets] = useState([]);
  const [newName, setNewName] = useState('');
  const [showAdd, setShowAdd] = useState(false);
  const [newWidget, setNewWidget] = useState({ widgetType: 'SHIPMENT_COUNT', title: '' });

  const WIDGET_TYPES = ['SHIPMENT_COUNT','BID_COUNT','ACTIVE_LEGS','REVENUE','DRIVER_STATS','MAP_OVERVIEW'];

  const loadDashboards = () => {
    api.get('/dashboards').then(r => {
      setDashboards(r.data);
      if (r.data.length > 0 && !active) setActive(r.data[0].id);
    }).catch(() => {});
  };

  useEffect(() => { loadDashboards(); }, []);

  useEffect(() => {
    if (!active) return;
    api.get(`/dashboards/${active}/widgets`).then(r => setWidgets(r.data)).catch(() => {});
  }, [active]);

  const createDashboard = async () => {
    if (!newName.trim()) return;
    await api.post('/dashboards', { name: newName }).catch(() => {});
    setNewName(''); loadDashboards();
  };

  const deleteDashboard = async (id) => {
    if (!window.confirm('Delete this dashboard?')) return;
    await api.delete(`/dashboards/${id}`).catch(() => {});
    setActive(null); loadDashboards();
  };

  const addWidget = async () => {
    await api.post(`/dashboards/${active}/widgets`, newWidget).catch(() => {});
    setShowAdd(false);
    api.get(`/dashboards/${active}/widgets`).then(r => setWidgets(r.data)).catch(() => {});
  };

  const removeWidget = async (id) => {
    await api.delete(`/widgets/${id}`).catch(() => {});
    setWidgets(w => w.filter(x => x.widget.id !== id));
  };

  const renderWidgetData = (w) => {
    const d = w.data;
    if (!d) return null;
    switch (w.widget.widgetType) {
      case 'DRIVER_STATS': return <div><div className="widget-value">{d.rating?.toFixed(1)}/5</div><div style={{ fontSize: '0.82rem', marginTop: '4px' }}>⭐ Rating · {d.totalTrips} trips</div></div>;
      case 'MAP_OVERVIEW': return <div><div className="widget-value">{d.legs?.length || 0}</div><div className="widget-label">Active legs on map</div></div>;
      case 'REVENUE': return <div><div className="widget-value" style={{ fontSize: '1.5rem' }}>₹{Number(d.value || 0).toLocaleString('en-IN')}</div><div className="widget-label">{d.label}</div></div>;
      default: return <div><div className="widget-value">{d.value ?? '-'}</div><div className="widget-label">{d.label}</div></div>;
    }
  };

  return (
    <Layout title="My Dashboards">
      <div style={{ display: 'flex', gap: '20px', alignItems: 'flex-start' }}>
        <div style={{ width: '220px', flexShrink: 0 }}>
          <div className="card">
            <div className="card-header"><span className="card-title">Dashboards</span></div>
            {dashboards.map(d => (
              <div key={d.id} onClick={() => setActive(d.id)} style={{
                padding: '10px', borderRadius: '6px', cursor: 'pointer', marginBottom: '4px',
                background: active === d.id ? '#e8f0fe' : 'transparent', display: 'flex', justifyContent: 'space-between', alignItems: 'center'
              }}>
                <span style={{ fontWeight: active === d.id ? 600 : 400, color: active === d.id ? '#1a73e8' : '#202124', fontSize: '0.88rem' }}>
                  {d.isDefault ? '⭐ ' : ''}{d.name}
                </span>
                <button onClick={e => { e.stopPropagation(); deleteDashboard(d.id); }} style={{ background: 'none', border: 'none', cursor: 'pointer', color: '#ea4335', fontSize: '0.8rem', padding: '2px 4px' }}>×</button>
              </div>
            ))}
            <div style={{ marginTop: '12px', display: 'flex', gap: '6px' }}>
              <input className="form-control" style={{ fontSize: '0.82rem' }} placeholder="Dashboard name" value={newName} onChange={e => setNewName(e.target.value)} />
              <button className="btn btn-primary btn-sm" onClick={createDashboard}>+</button>
            </div>
          </div>
        </div>
        <div style={{ flex: 1 }}>
          {active ? (
            <>
              <div className="section-header">
                <h3 className="section-title">{dashboards.find(d => d.id === active)?.name}</h3>
                <button className="btn btn-primary btn-sm" onClick={() => setShowAdd(true)}>+ Add Widget</button>
              </div>
              {showAdd && (
                <div className="card mb-4">
                  <div className="form-row">
                    <div className="form-group">
                      <label className="form-label">Widget Type</label>
                      <select className="form-control" value={newWidget.widgetType} onChange={e => setNewWidget({ ...newWidget, widgetType: e.target.value })}>
                        {WIDGET_TYPES.map(t => <option key={t}>{t}</option>)}
                      </select>
                    </div>
                    <div className="form-group">
                      <label className="form-label">Title</label>
                      <input className="form-control" value={newWidget.title} onChange={e => setNewWidget({ ...newWidget, title: e.target.value })} placeholder="Widget title" />
                    </div>
                  </div>
                  <div style={{ display: 'flex', gap: '8px' }}>
                    <button className="btn btn-primary btn-sm" onClick={addWidget}>Add Widget</button>
                    <button className="btn btn-outline btn-sm" onClick={() => setShowAdd(false)}>Cancel</button>
                  </div>
                </div>
              )}
              {widgets.length === 0 ? (
                <EmptyState icon="📊" message="No widgets yet. Add some above!" />
              ) : (
                <div className="widgets-grid">
                  {widgets.map(w => (
                    <div key={w.widget.id} className="widget-card">
                      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                        <div className="widget-type-badge">{w.widget.widgetType}</div>
                        <button className="widget-remove" onClick={() => removeWidget(w.widget.id)}>×</button>
                      </div>
                      <div style={{ fontWeight: 600, fontSize: '0.88rem', marginBottom: '10px' }}>{w.widget.title || w.widget.widgetType}</div>
                      {renderWidgetData(w)}
                    </div>
                  ))}
                </div>
              )}
            </>
          ) : (
            <EmptyState icon="📊" message="Select or create a dashboard to get started" />
          )}
        </div>
      </div>
    </Layout>
  );
}

// ── Admin Panel ───────────────────────────────────────────────────────────────
export function AdminPanel() {
  const [tab, setTab] = useState('stats');
  const [stats, setStats] = useState(null);
  const [branding, setBranding] = useState({ primaryColor: '#1a73e8', secondaryColor: '#fbbc04', companyName: 'Relay Freight', logoUrl: '', faviconUrl: '' });
  const [settings, setSettings] = useState({});
  const [saved, setSaved] = useState('');

  useEffect(() => {
    api.get('/admin/stats').then(r => setStats(r.data)).catch(() => {});
    api.get('/admin/branding').then(r => setBranding(r.data)).catch(() => {});
    api.get('/admin/settings').then(r => {
      const flat = {};
      Object.values(r.data || {}).flat().forEach(s => { flat[s.settingKey] = s.settingValue; });
      setSettings(flat);
    }).catch(() => {});
  }, []);

  const saveBranding = async () => {
    await api.put('/admin/branding', branding).catch(() => {});
    setSaved('branding'); setTimeout(() => setSaved(''), 2000);
  };

  const saveSettings = async () => {
    await api.put('/admin/settings', settings).catch(() => {});
    setSaved('settings'); setTimeout(() => setSaved(''), 2000);
  };

  return (
    <Layout title="Admin Panel">
      <div className="tabs">
        {[['stats','📊 System Stats'],['branding','🎨 Branding'],['settings','⚙️ Settings']].map(([k,l]) => (
          <button key={k} className={'tab-btn ' + (tab===k ? 'active' : '')} onClick={() => setTab(k)}>{l}</button>
        ))}
      </div>
      {tab === 'stats' && (
        <div className="stats-grid">
          {stats ? Object.entries(stats).map(([k, v]) => (
            <div key={k} className="stat-card">
              <div className="stat-value">{v?.toLocaleString()}</div>
              <div className="stat-label">{k.replace(/([A-Z])/g, ' $1').replace(/^./, s => s.toUpperCase())}</div>
            </div>
          )) : <Spinner />}
        </div>
      )}
      {tab === 'branding' && (
        <div className="card">
          {saved === 'branding' && <div className="alert alert-success">Branding saved!</div>}
          <div className="form-row">
            <div className="form-group"><label className="form-label">Company Name</label>
              <input className="form-control" value={branding.companyName} onChange={e => setBranding({ ...branding, companyName: e.target.value })} /></div>
            <div className="form-group"><label className="form-label">Logo URL</label>
              <input className="form-control" value={branding.logoUrl || ''} onChange={e => setBranding({ ...branding, logoUrl: e.target.value })} placeholder="https://..." /></div>
          </div>
          <div className="form-row">
            <div className="form-group"><label className="form-label">Primary Color</label>
              <div style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
                <input type="color" value={branding.primaryColor} onChange={e => setBranding({ ...branding, primaryColor: e.target.value })} style={{ width: '44px', height: '36px', cursor: 'pointer', border: 'none', background: 'none' }} />
                <input className="form-control" value={branding.primaryColor} onChange={e => setBranding({ ...branding, primaryColor: e.target.value })} style={{ flex: 1 }} />
              </div></div>
            <div className="form-group"><label className="form-label">Secondary Color</label>
              <div style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
                <input type="color" value={branding.secondaryColor} onChange={e => setBranding({ ...branding, secondaryColor: e.target.value })} style={{ width: '44px', height: '36px', cursor: 'pointer', border: 'none', background: 'none' }} />
                <input className="form-control" value={branding.secondaryColor} onChange={e => setBranding({ ...branding, secondaryColor: e.target.value })} style={{ flex: 1 }} />
              </div></div>
          </div>
          <div style={{ padding: '16px', background: branding.primaryColor, borderRadius: '8px', color: '#fff', marginBottom: '16px' }}>
            <strong>Preview: {branding.companyName} Navbar</strong>
          </div>
          <button className="btn btn-primary" onClick={saveBranding}>Save Branding</button>
        </div>
      )}
      {tab === 'settings' && (
        <div className="card">
          {saved === 'settings' && <div className="alert alert-success">Settings saved!</div>}
          <h3 style={{ marginBottom: '16px', fontSize: '0.95rem', fontWeight: 600 }}>General Settings</h3>
          {[['bid_window_minutes','Bid Window (minutes)','15'],['max_legs_per_shipment','Max Legs Per Shipment','8'],['min_leg_distance_km','Min Leg Distance (km)','100']].map(([k, l, ph]) => (
            <div key={k} className="form-group">
              <label className="form-label">{l}</label>
              <input className="form-control" value={settings[k] || ''} onChange={e => setSettings({ ...settings, [k]: e.target.value })} placeholder={ph} />
            </div>
          ))}
          <button className="btn btn-primary" onClick={saveSettings}>Save Settings</button>
        </div>
      )}
    </Layout>
  );
}
