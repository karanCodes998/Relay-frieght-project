import React, { useState, useEffect, useRef } from 'react';
import { useParams } from 'react-router-dom';
import { Layout, Badge } from '../components/Shared';
import api from '../context/AuthContext';

const ROUTE = [
  [28.6139,77.2090],[27.8974,76.6036],[27.3316,76.6174],[26.4499,75.2237],
  [25.7863,74.6413],[25.1147,73.9125],[24.5854,73.7125],[23.8409,72.7311],
  [23.2220,72.6401],[23.0225,72.5714],[22.3072,73.1812],[21.8267,73.4897],
  [21.1702,72.8311],[20.9042,72.8591],[20.3893,72.9106],[20.0070,73.7710],
  [19.9975,73.7898],[19.5649,73.4027],[19.2183,73.0965],[19.0760,72.8777],
];

export function LiveTracker() {
  const { shipmentId } = useParams();
  const [data, setData] = useState(null);
  const [speed, setSpeed] = useState(1);
  const [progress, setProgress] = useState(0);
  const mapRef = useRef(null);
  const leafletMap = useRef(null);
  const truckMarker = useRef(null);
  const coveredPoly = useRef(null);
  const animRef = useRef(null);
  const startTime = useRef(Date.now());
  const speedRef = useRef(1);

  useEffect(() => {
    api.get('/tracking/' + shipmentId).then(r => setData(r.data)).catch(() => {});
  }, [shipmentId]);

  useEffect(() => { speedRef.current = speed; }, [speed]);

  useEffect(() => {
    if (!mapRef.current || leafletMap.current) return;
    const L = window.L;
    if (!L) { console.warn('Leaflet not loaded'); return; }
    const map = L.map(mapRef.current).setView([23.5, 78.5], 5);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', { attribution: 'OpenStreetMap' }).addTo(map);
    leafletMap.current = map;
    L.polyline(ROUTE, { color: '#ccc', weight: 3, dashArray: '8 4' }).addTo(map);
    [[0,'#34a853','Delhi'],[7,'#1a73e8','Ahmedabad'],[12,'#1a73e8','Surat'],[16,'#1a73e8','Nashik'],[19,'#ea4335','Mumbai']].forEach(([i, c, n]) => {
      L.circleMarker(ROUTE[i], { radius: 8, fillColor: c, color: '#fff', weight: 2, fillOpacity: 0.9 }).addTo(map).bindPopup(n);
    });
    const icon = L.divIcon({ html: '<div style="font-size:22px">🚚</div>', className: '', iconSize: [28,28], iconAnchor: [14,14] });
    truckMarker.current = L.marker(ROUTE[0], { icon }).addTo(map);
    coveredPoly.current = L.polyline([], { color: '#34a853', weight: 4 }).addTo(map);
    return () => { if (leafletMap.current) { map.remove(); leafletMap.current = null; } };
  }, []);

  useEffect(() => {
    const total = ROUTE.length - 1;
    const totalDuration = 3600000;
    const animate = () => {
      const elapsed = (Date.now() - startTime.current) * speedRef.current;
      const p = Math.min(elapsed / totalDuration, 1);
      setProgress(p);
      const fi = p * total;
      const idx = Math.min(Math.floor(fi), total);
      const frac = fi - idx;
      if (truckMarker.current) {
        let pos = ROUTE[idx];
        if (idx < total) {
          const a = ROUTE[idx], b = ROUTE[idx+1];
          pos = [a[0] + (b[0]-a[0])*frac, a[1] + (b[1]-a[1])*frac];
        }
        truckMarker.current.setLatLng(pos);
        coveredPoly.current?.setLatLngs([...ROUTE.slice(0, idx+1), pos]);
      }
      if (p < 1) animRef.current = requestAnimationFrame(animate);
    };
    startTime.current = Date.now();
    cancelAnimationFrame(animRef.current);
    animRef.current = requestAnimationFrame(animate);
    return () => cancelAnimationFrame(animRef.current);
  }, [speed]);

  const totalDist = 1407;
  const covDist = Math.round(progress * totalDist);
  const pct = Math.round(progress * 100);

  return (
    <Layout title="Live Tracker">
      <div className="section-header">
        <h2 className="section-title">Live Shipment Tracker</h2>
        <div style={{ display: 'flex', gap: '8px' }}>
          {[1,10,50].map(s => (
            <button key={s} className={'btn btn-sm ' + (speed===s ? 'btn-primary' : 'btn-outline')} onClick={() => setSpeed(s)}>{s}x</button>
          ))}
        </div>
      </div>
      <div style={{ background: '#e0e0e0', borderRadius: '4px', height: '8px', marginBottom: '16px' }}>
        <div style={{ background: '#34a853', height: '100%', borderRadius: '4px', width: pct+'%', transition: 'width 0.3s' }} />
      </div>
      <div ref={mapRef} className="map-container" style={{ marginBottom: '16px' }} />
      {data?.legs && (
        <div className="card mb-4">
          <div style={{ display: 'flex', gap: '4px', flexWrap: 'wrap' }}>
            {data.legs.map(({ leg }) => (
              <div key={leg.id} style={{ flex: 1, minWidth: '80px', padding: '8px', borderRadius: '6px', textAlign: 'center', background: leg.status==='COMPLETED' ? '#e8f5e9' : '#f5f5f5', border: '1px solid #e0e0e0' }}>
                <div style={{ fontSize: '0.75rem', fontWeight: 600 }}>{leg.fromCity}</div>
                <div style={{ fontSize: '0.65rem', color: '#888' }}>to {leg.toCity}</div>
                <Badge status={leg.status} />
              </div>
            ))}
          </div>
        </div>
      )}
      <div className="tracker-stats">
        <div className="tracker-stat"><div className="tracker-stat-val">{covDist} km</div><div className="tracker-stat-label">Covered</div></div>
        <div className="tracker-stat"><div className="tracker-stat-val">{totalDist} km</div><div className="tracker-stat-label">Total Distance</div></div>
        <div className="tracker-stat"><div className="tracker-stat-val">{pct}%</div><div className="tracker-stat-label">Progress</div></div>
        <div className="tracker-stat"><div className="tracker-stat-val">{speed}x</div><div className="tracker-stat-label">Speed</div></div>
      </div>
    </Layout>
  );
}
