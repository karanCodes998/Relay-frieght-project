import React, { useState, useEffect, useCallback } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Layout, LegStrip, Countdown, ScorePanel, Badge, Spinner, EmptyState } from '../components/Shared';
import api from '../context/AuthContext';
import { useWebSocket } from '../hooks/useWebSocket';

// ── Post Shipment Modal ───────────────────────────────────────────────────────
function PostShipmentModal({ onClose, onCreated }) {
  const [cities, setCities] = useState([]);
  const [form, setForm] = useState({ origin: 'Delhi', destination: 'Mumbai', cargoType: 'General Goods', weight: '', departureTime: '' });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    api.get('/cities').then(r => setCities(r.data)).catch(() => {});
  }, []);

  const submit = async (e) => {
    e.preventDefault();
    setError(''); setLoading(true);
    try {
      const res = await api.post('/shipments', form);
      onCreated(res.data);
      onClose();
    } catch (err) {
      setError(err.response?.data?.error || 'Failed to post shipment');
    } finally { setLoading(false); }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" onClick={e => e.stopPropagation()}>
        <div className="modal-header">
          <span className="modal-title">📦 Post New Shipment</span>
          <button className="modal-close" onClick={onClose}>×</button>
        </div>
        <form onSubmit={submit}>
          <div className="modal-body">
            {error && <div className="alert alert-error">{error}</div>}
            <div className="form-row">
              <div className="form-group">
                <label className="form-label">Origin City</label>
                <select className="form-control" value={form.origin} onChange={e => setForm({ ...form, origin: e.target.value })} required>
                  {cities.map(c => <option key={c}>{c}</option>)}
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Destination City</label>
                <select className="form-control" value={form.destination} onChange={e => setForm({ ...form, destination: e.target.value })} required>
                  {cities.map(c => <option key={c}>{c}</option>)}
                </select>
              </div>
            </div>
            <div className="form-row">
              <div className="form-group">
                <label className="form-label">Cargo Type</label>
                <select className="form-control" value={form.cargoType} onChange={e => setForm({ ...form, cargoType: e.target.value })}>
                  {['General Goods','Electronics','Perishables','Chemicals','Machinery','Textiles','Automobiles','Construction Materials'].map(t => <option key={t}>{t}</option>)}
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Weight (kg)</label>
                <input className="form-control" type="number" value={form.weight} onChange={e => setForm({ ...form, weight: e.target.value })} required placeholder="e.g. 5000" min="1" />
              </div>
            </div>
            <div className="form-group">
              <label className="form-label">Departure Date & Time</label>
              <input className="form-control" type="datetime-local" value={form.departureTime} onChange={e => setForm({ ...form, departureTime: e.target.value })} required />
            </div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn btn-outline" onClick={onClose}>Cancel</button>
            <button type="submit" className="btn btn-primary" disabled={loading}>{loading ? 'Posting...' : '🚀 Post Shipment'}</button>
          </div>
        </form>
      </div>
    </div>
  );
}

// ── Shipper Dashboard ─────────────────────────────────────────────────────────
export function ShipperDashboard() {
  const [showModal, setShowModal] = useState(false);
  const [shipments, setShipments] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = useCallback(() => {
    api.get('/shipments').then(r => { setShipments(r.data); setLoading(false); }).catch(() => setLoading(false));
  }, []);

  useEffect(() => { load(); }, [load]);

  const stats = {
    total: shipments.length,
    active: shipments.filter(s => s.shipment?.status === 'ACTIVE').length,
    inTransit: shipments.filter(s => s.shipment?.status === 'IN_TRANSIT').length,
    completed: shipments.filter(s => s.shipment?.status === 'COMPLETED').length,
  };

  return (
    <Layout title="Dashboard">
      {showModal && <PostShipmentModal onClose={() => setShowModal(false)} onCreated={load} />}
      <div className="section-header">
        <h2 className="section-title">My Shipments</h2>
        <button className="btn btn-primary" onClick={() => setShowModal(true)}>+ Post Shipment</button>
      </div>
      <div className="stats-grid">
        <div className="stat-card"><div className="stat-value">{stats.total}</div><div className="stat-label">Total Shipments</div></div>
        <div className="stat-card"><div className="stat-value">{stats.active}</div><div className="stat-label">Active</div></div>
        <div className="stat-card"><div className="stat-value">{stats.inTransit}</div><div className="stat-label">In Transit</div></div>
        <div className="stat-card"><div className="stat-value">{stats.completed}</div><div className="stat-label">Completed</div></div>
      </div>
      {loading ? <Spinner /> : shipments.length === 0 ? (
        <div className="card">
          <EmptyState icon="📦" message="No shipments yet. Post your first shipment to get started!" />
          <div className="text-center mt-3">
            <button className="btn btn-primary" onClick={() => setShowModal(true)}>Post Shipment</button>
          </div>
        </div>
      ) : (
        <div className="card">
          <div className="table-wrap">
            <table>
              <thead><tr>
                <th>ID</th><th>Route</th><th>Cargo</th><th>Weight</th><th>Status</th><th>Legs</th><th>Posted</th><th>Actions</th>
              </tr></thead>
              <tbody>
                {shipments.map(({ shipment, legs }) => (
                  <tr key={shipment.id}>
                    <td>#{shipment.id}</td>
                    <td><strong>{shipment.origin}</strong> → <strong>{shipment.destination}</strong></td>
                    <td>{shipment.cargoType}</td>
                    <td>{shipment.weight?.toLocaleString()} kg</td>
                    <td><Badge status={shipment.status} /></td>
                    <td>{legs?.length || 0} legs</td>
                    <td>{new Date(shipment.postedAt).toLocaleDateString()}</td>
                    <td>
                      <Link to={`/shipments/${shipment.id}`} className="btn btn-outline btn-sm">View</Link>
                      {' '}
                      <Link to={`/shipments/${shipment.id}/track`} className="btn btn-sm" style={{ background: '#e8f0fe', color: '#1a73e8' }}>📍 Track</Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </Layout>
  );
}

// ── Bid Inbox ─────────────────────────────────────────────────────────────────
function BidInbox({ leg, onBidAccepted }) {
  const [bids, setBids] = useState([]);
  const [score, setScore] = useState(null);
  const [loading, setLoading] = useState(false);
  const { subscribe } = useWebSocket();

  useEffect(() => {
    api.get(`/bids?legId=${leg.id}`).then(r => setBids(r.data)).catch(() => {});
    api.get(`/bids/score/${leg.id}`).then(r => setScore(r.data)).catch(() => {});
    subscribe(`/topic/legs/${leg.id}/bids`, data => setBids(data));
    subscribe(`/topic/legs/${leg.id}/score`, data => setScore(data));
  }, [leg.id]);

  const accept = async (bidId) => {
    setLoading(true);
    try {
      await api.put(`/bids/${bidId}/accept`);
      onBidAccepted();
    } catch (err) { alert(err.response?.data?.error || 'Failed'); }
    finally { setLoading(false); }
  };

  return (
    <div>
      <div className="flex-between mb-3">
        <strong>Bids for {leg.fromCity} → {leg.toCity}</strong>
        {leg.status === 'OPEN' && <Countdown endTime={leg.bidWindowEnd} />}
      </div>
      {bids.length === 0 ? (
        <div className="text-muted text-center" style={{ padding: '16px' }}>No bids yet</div>
      ) : (
        <div className="table-wrap">
          <table>
            <thead><tr><th>Driver ID</th><th>Amount</th><th>Note</th><th>Time</th><th>Status</th><th></th></tr></thead>
            <tbody>
              {bids.map(bid => (
                <tr key={bid.id}>
                  <td>Driver #{bid.driverId}</td>
                  <td><strong>₹{bid.amount?.toLocaleString()}</strong></td>
                  <td>{bid.note || '-'}</td>
                  <td>{new Date(bid.createdAt).toLocaleTimeString()}</td>
                  <td><Badge status={bid.status} /></td>
                  <td>
                    {leg.status === 'OPEN' && bid.status === 'PENDING' && (
                      <button className="btn btn-success btn-sm" onClick={() => accept(bid.id)} disabled={loading}>
                        ✓ Accept
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <ScorePanel score={score} />
    </div>
  );
}

// ── Shipment Detail ───────────────────────────────────────────────────────────
export function ShipmentDetail() {
  const id = window.location.pathname.split('/')[2];
  const [data, setData] = useState(null);
  const navigate = useNavigate();

  const load = useCallback(() => {
    api.get(`/shipments/${id}`).then(r => setData(r.data)).catch(() => {});
  }, [id]);

  useEffect(() => { load(); }, [load]);

  const cancel = async () => {
    if (!window.confirm('Cancel this shipment?')) return;
    try { await api.put(`/shipments/${id}/cancel`); load(); }
    catch (err) { alert(err.response?.data?.error || 'Failed'); }
  };

  if (!data) return <Layout title="Shipment Detail"><Spinner /></Layout>;
  const { shipment, legs } = data;

  return (
    <Layout title={`Shipment #${shipment.id}`}>
      <div className="section-header">
        <div>
          <h2 className="section-title">{shipment.origin} → {shipment.destination}</h2>
          <div className="text-muted">{shipment.cargoType} · {shipment.weight?.toLocaleString()} kg · <Badge status={shipment.status} /></div>
        </div>
        <div className="flex gap-2">
          <Link to={`/shipments/${id}/track`} className="btn btn-outline">📍 Live Tracker</Link>
          {shipment.status === 'ACTIVE' && <button className="btn btn-danger btn-sm" onClick={cancel}>Cancel</button>}
        </div>
      </div>
      <LegStrip legs={legs} />
      {legs?.map(leg => (
        <div key={leg.id} className="card mb-4">
          <div className="card-header">
            <div>
              <strong>Leg {leg.sequenceOrder}:</strong> {leg.fromCity} → {leg.toCity}
              &nbsp;<Badge status={leg.status} />
            </div>
            <div className="text-muted" style={{ fontSize: '0.82rem' }}>
              {leg.distanceKm?.toFixed(0)} km · ~{leg.estimatedHours?.toFixed(1)} hrs
            </div>
          </div>
          <BidInbox leg={leg} onBidAccepted={load} />
        </div>
      ))}
    </Layout>
  );
}
