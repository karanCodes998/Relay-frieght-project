import React, { useState, useEffect, useCallback } from 'react';
import { Link } from 'react-router-dom';
import { Layout, Countdown, Badge, Spinner, EmptyState } from '../components/Shared';
import api from '../context/AuthContext';
import { useWebSocket } from '../hooks/useWebSocket';
import { useAuth } from '../context/AuthContext';

export function DriverPortal() {
  const [tab, setTab] = useState('legs');
  const [openLegs, setOpenLegs] = useState([]);
  const [myBids, setMyBids] = useState([]);
  const [loading, setLoading] = useState(true);
  const [expanded, setExpanded] = useState(null);
  const [bidForm, setBidForm] = useState({});
  const [submitting, setSubmitting] = useState(null);
  const { user } = useAuth();
  const { subscribe } = useWebSocket();

  const loadLegs = useCallback(() => {
    api.get('/legs/open').then(r => { setOpenLegs(r.data); setLoading(false); }).catch(() => setLoading(false));
  }, []);

  const loadBids = useCallback(() => {
    api.get('/bids/my').then(r => setMyBids(r.data)).catch(() => {});
  }, []);

  useEffect(() => {
    loadLegs(); loadBids();
    subscribe(`/topic/drivers/${user?.id}/legs`, leg => {
      setOpenLegs(prev => [leg, ...prev.filter(l => l.id !== leg.id)]);
    });
  }, []);

  // Subscribe to timer updates for all open legs
  useEffect(() => {
    openLegs.forEach(leg => {
      subscribe(`/topic/legs/${leg.id}/timer`, data => {
        if (data.status === 'EXPIRED') {
          setOpenLegs(prev => prev.map(l => l.id === leg.id ? { ...l, status: 'EXPIRED' } : l));
        }
      });
    });
  }, [openLegs.length]);

  const placeBid = async (legId) => {
    const amount = bidForm[legId];
    if (!amount) { alert('Enter bid amount'); return; }
    setSubmitting(legId);
    try {
      await api.post('/bids', { legId, amount: parseFloat(amount), note: bidForm[`note_${legId}`] || '' });
      setOpenLegs(prev => prev.map(l => l.id === legId ? { ...l, _bidPlaced: amount } : l));
      setExpanded(null);
      loadBids();
    } catch (err) { alert(err.response?.data?.error || 'Failed to place bid'); }
    finally { setSubmitting(null); }
  };

  return (
    <Layout title="Driver Portal">
      <div className="tabs">
        <button className={`tab-btn ${tab === 'legs' ? 'active' : ''}`} onClick={() => setTab('legs')}>
          🔓 Open Legs {openLegs.filter(l => l.status === 'OPEN').length > 0 && `(${openLegs.filter(l => l.status === 'OPEN').length})`}
        </button>
        <button className={`tab-btn ${tab === 'trips' ? 'active' : ''}`} onClick={() => setTab('trips')}>
          🚚 My Trips {myBids.filter(b => b.status === 'ACCEPTED').length > 0 && `(${myBids.filter(b => b.status === 'ACCEPTED').length})`}
        </button>
        <button className={`tab-btn ${tab === 'bids' ? 'active' : ''}`} onClick={() => setTab('bids')}>
          📋 All My Bids
        </button>
      </div>

      {tab === 'legs' && (
        <>
          <div className="section-header">
            <h3 className="section-title">Open Legs Near You</h3>
            <button className="btn btn-outline btn-sm" onClick={loadLegs}>🔄 Refresh</button>
          </div>
          {loading ? <Spinner /> : openLegs.filter(l => l.status === 'OPEN').length === 0 ? (
            <EmptyState icon="🔍" message="No open legs available right now. Check back soon!" />
          ) : (
            openLegs.filter(l => l.status === 'OPEN').map(leg => (
              <div key={leg.id} className="leg-card">
                <div className="leg-card-header">
                  <div>
                    <div className="leg-route">
                      <span>{leg.fromCity}</span> → <span>{leg.toCity}</span>
                    </div>
                    <div className="leg-meta mt-3">
                      <span>📏 {leg.distanceKm?.toFixed(0)} km</span>
                      <span>⏱ ~{leg.estimatedHours?.toFixed(1)} hrs</span>
                      <span>📦 Leg #{leg.sequenceOrder}</span>
                    </div>
                  </div>
                  <div style={{ textAlign: 'right' }}>
                    <div style={{ fontSize: '0.78rem', color: '#888', marginBottom: '4px' }}>Time remaining</div>
                    <Countdown endTime={leg.bidWindowEnd} />
                  </div>
                </div>
                {leg._bidPlaced ? (
                  <div className="alert alert-success">✅ Bid placed: ₹{leg._bidPlaced}</div>
                ) : expanded === leg.id ? (
                  <div className="leg-bid-form">
                    <div className="form-group" style={{ flex: 1, marginBottom: 0 }}>
                      <label className="form-label">Bid Amount (₹)</label>
                      <input className="form-control" type="number" placeholder="Enter your price"
                        value={bidForm[leg.id] || ''} onChange={e => setBidForm({ ...bidForm, [leg.id]: e.target.value })} />
                    </div>
                    <div className="form-group" style={{ flex: 2, marginBottom: 0 }}>
                      <label className="form-label">Note (optional)</label>
                      <input className="form-control" placeholder="Any message for shipper"
                        value={bidForm[`note_${leg.id}`] || ''} onChange={e => setBidForm({ ...bidForm, [`note_${leg.id}`]: e.target.value })} />
                    </div>
                    <button className="btn btn-primary" onClick={() => placeBid(leg.id)} disabled={submitting === leg.id}>
                      {submitting === leg.id ? 'Submitting...' : '✓ Submit'}
                    </button>
                    <button className="btn btn-outline" onClick={() => setExpanded(null)}>Cancel</button>
                  </div>
                ) : (
                  <button className="btn btn-primary btn-sm" onClick={() => setExpanded(leg.id)}>💰 Place Bid</button>
                )}
              </div>
            ))
          )}
        </>
      )}

      {tab === 'trips' && (
        <>
          <h3 className="section-title mb-4">My Accepted Trips</h3>
          {myBids.filter(b => b.status === 'ACCEPTED').length === 0 ? (
            <EmptyState icon="🚛" message="No accepted trips yet. Start bidding on open legs!" />
          ) : (
            myBids.filter(b => b.status === 'ACCEPTED').map(bid => (
              <TripCard key={bid.id} bid={bid} />
            ))
          )}
        </>
      )}

      {tab === 'bids' && (
        <>
          <h3 className="section-title mb-4">All My Bids</h3>
          {myBids.length === 0 ? (
            <EmptyState icon="📋" message="No bids placed yet." />
          ) : (
            <div className="card">
              <div className="table-wrap">
                <table>
                  <thead><tr><th>Bid ID</th><th>Leg ID</th><th>Amount</th><th>Note</th><th>Status</th><th>Placed</th><th>Contract</th></tr></thead>
                  <tbody>
                    {myBids.map(bid => (
                      <tr key={bid.id}>
                        <td>#{bid.id}</td>
                        <td>Leg #{bid.legId}</td>
                        <td><strong>₹{bid.amount?.toLocaleString()}</strong></td>
                        <td>{bid.note || '-'}</td>
                        <td><Badge status={bid.status} /></td>
                        <td>{new Date(bid.createdAt).toLocaleDateString()}</td>
                        <td>
                          {bid.status === 'ACCEPTED' && (
                            <Link to={`/contract/${bid.id}`} className="btn btn-outline btn-sm">📄 View</Link>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </>
      )}
    </Layout>
  );
}

function TripCard({ bid }) {
  const [leg, setLeg] = useState(null);
  const [starting, setStarting] = useState(false);
  const [completing, setCompleting] = useState(false);

  useEffect(() => {
    api.get(`/legs/${bid.legId}`).then(r => setLeg(r.data)).catch(() => {});
  }, [bid.legId]);

  const startTrip = async () => {
    setStarting(true);
    try { await api.post(`/tracking/${bid.shipmentId}/start`); setLeg(l => ({ ...l, status: 'COMPLETED' })); }
    catch (e) { alert('Failed'); }
    finally { setStarting(false); }
  };

  const completeTrip = async () => {
    setCompleting(true);
    try { await api.post(`/tracking/${bid.shipmentId}/complete`); setLeg(l => ({ ...l, status: 'COMPLETED' })); }
    catch (e) { alert('Failed'); }
    finally { setCompleting(false); }
  };

  if (!leg) return <div className="leg-card"><Spinner /></div>;

  return (
    <div className="leg-card">
      <div className="leg-card-header">
        <div>
          <div className="leg-route"><span>{leg.fromCity}</span> → <span>{leg.toCity}</span></div>
          <div className="leg-meta mt-3">
            <span>💰 ₹{bid.amount?.toLocaleString()}</span>
            <span>📏 {leg.distanceKm?.toFixed(0)} km</span>
            <span>⏱ ~{leg.estimatedHours?.toFixed(1)} hrs</span>
          </div>
        </div>
        <Badge status={leg.status} />
      </div>
      <div className="flex gap-2 mt-3">
        <button className="btn btn-success btn-sm" onClick={startTrip} disabled={starting || leg.status === 'COMPLETED'}>
          {starting ? '...' : '▶ Start Trip'}
        </button>
        <button className="btn btn-warning btn-sm" onClick={completeTrip} disabled={completing || leg.status === 'COMPLETED'}>
          {completing ? '...' : '✓ Complete Leg'}
        </button>
        <Link to={`/contract/${bid.id}`} className="btn btn-outline btn-sm">📄 Contract</Link>
        <Link to={`/shipments/${bid.shipmentId}/track`} className="btn btn-outline btn-sm">📍 Track</Link>
      </div>
    </div>
  );
}
