import React, { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { Layout, Spinner } from '../components/Shared';
import api from '../context/AuthContext';

export function ContractView() {
  const { bidId } = useParams();
  const [contract, setContract] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api.get(`/contracts/${bidId}`).then(r => setContract(r.data))
      .catch(() => setError('Contract not found or not yet generated.'));
  }, [bidId]);

  if (!contract && !error) return <Layout title="Contract"><Spinner /></Layout>;
  if (error) return <Layout title="Contract"><div className="alert alert-error">{error}</div></Layout>;

  let clauses = [];
  try { clauses = JSON.parse(contract.clauses || '[]'); } catch (e) {}

  return (
    <Layout title="Contract of Carriage">
      <div className="no-print" style={{ marginBottom: '16px', display: 'flex', gap: '10px' }}>
        <button className="btn btn-primary" onClick={() => window.print()}>Print Contract</button>
        <button className="btn btn-outline" onClick={() => window.history.back()}>Back</button>
      </div>
      <div className="contract-page">
        <div className="contract-header">
          <div style={{ fontSize: '1.3rem', fontWeight: 800, color: '#1a73e8' }}>RELAY FREIGHT</div>
          <h1 style={{ fontSize: '1.2rem', fontWeight: 700, marginTop: '8px' }}>CONTRACT OF CARRIAGE</h1>
          <div className="contract-number">Contract No: {contract.contractNumber}</div>
          <div className="contract-number">Date: {new Date(contract.generatedAt).toLocaleDateString('en-IN', { day: 'numeric', month: 'long', year: 'numeric' })}</div>
        </div>
        <div className="contract-section">
          <h3>Section 1 - Parties</h3>
          <div className="contract-grid">
            <div>
              <div style={{ fontWeight: 600, marginBottom: '8px', color: '#5f6368', fontSize: '0.82rem', textTransform: 'uppercase' }}>Shipper</div>
              <div className="contract-field"><label>Name</label><p>{contract.shipperName || '-'}</p></div>
              <div className="contract-field"><label>Phone</label><p>{contract.shipperPhone || '-'}</p></div>
            </div>
            <div>
              <div style={{ fontWeight: 600, marginBottom: '8px', color: '#5f6368', fontSize: '0.82rem', textTransform: 'uppercase' }}>Driver / Carrier</div>
              <div className="contract-field"><label>Name</label><p>{contract.driverName || '-'}</p></div>
              <div className="contract-field"><label>Phone</label><p>{contract.driverPhone || '-'}</p></div>
              <div className="contract-field"><label>Truck No.</label><p>{contract.truckNumber || '-'}</p></div>
              <div className="contract-field"><label>Rating</label><p>{contract.driverRating?.toFixed(1)} / 5.0</p></div>
            </div>
          </div>
        </div>
        <div className="contract-section">
          <h3>Section 2 - Shipment Details</h3>
          <div className="contract-grid">
            <div className="contract-field"><label>Origin</label><p>{contract.fromCity} ({contract.fromLat?.toFixed(4)}, {contract.fromLng?.toFixed(4)})</p></div>
            <div className="contract-field"><label>Destination</label><p>{contract.toCity} ({contract.toLat?.toFixed(4)}, {contract.toLng?.toFixed(4)})</p></div>
            <div className="contract-field"><label>Distance</label><p>{contract.distanceKm?.toFixed(1)} km</p></div>
            <div className="contract-field"><label>Est. Transit</label><p>~{contract.estimatedHours?.toFixed(1)} hours</p></div>
            <div className="contract-field"><label>Cargo Type</label><p>{contract.cargoType}</p></div>
            <div className="contract-field"><label>Weight</label><p>{contract.weight?.toLocaleString()} kg</p></div>
            <div className="contract-field"><label>Departure</label><p>{contract.departureTime ? new Date(contract.departureTime).toLocaleString('en-IN') : '-'}</p></div>
          </div>
        </div>
        <div className="contract-section">
          <h3>Section 3 - Financial Terms</h3>
          <div className="contract-grid">
            <div className="contract-field"><label>Agreed Freight Amount</label><p style={{ fontSize: '1.3rem', fontWeight: 800, color: '#1a73e8' }}>Rs.{contract.freightAmount?.toLocaleString('en-IN')}</p></div>
            <div className="contract-field"><label>Payment Terms</label><p>Within 24 hours of GPS confirmed delivery</p></div>
          </div>
        </div>
        <div className="contract-section">
          <h3>Section 4 - Standard Clauses</h3>
          {clauses.map(c => (
            <div key={c.no} className="clause">
              <span className="clause-no">{c.no}.</span>
              <strong>{c.title}:</strong> <span style={{ fontSize: '0.88rem' }}>{c.text}</span>
            </div>
          ))}
        </div>
        <div className="contract-section">
          <h3>Section 5 - Signatures</h3>
          <div className="sig-grid">
            <div><div style={{ height: '60px' }} /><div className="sig-line">Shipper: {contract.shipperName}</div><div style={{ fontSize: '0.82rem', color: '#888', marginTop: '4px' }}>Date: _______________</div></div>
            <div><div style={{ height: '60px' }} /><div className="sig-line">Driver: {contract.driverName}</div><div style={{ fontSize: '0.82rem', color: '#888', marginTop: '4px' }}>Date: _______________</div></div>
          </div>
        </div>
        <div className="contract-footer">This contract is governed by Indian Law and the Motor Vehicles Act, 1988.</div>
      </div>
    </Layout>
  );
}
