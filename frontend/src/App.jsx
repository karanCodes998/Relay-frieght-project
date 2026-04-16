import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { Login, Register } from './pages/Auth';
import { ShipperDashboard, ShipmentDetail } from './pages/Shipper';
import { DriverPortal } from './pages/Driver';
import { ContractView } from './pages/ContractView';
import { LiveTracker } from './pages/LiveTracker';
import { Notifications, AccountSettings, DashboardBuilder, AdminPanel } from './pages/Other';
import './index.css';

function Guard({ children, roles }) {
  const { isAuthenticated, user } = useAuth();
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  if (roles && !roles.includes(user?.role)) return <Navigate to="/dashboard" replace />;
  return children;
}

function HomeRedirect() {
  const { isAuthenticated, user } = useAuth();
  if (!isAuthenticated) return <Navigate to="/login" />;
  return <Navigate to={user.role === 'DRIVER' ? '/driver' : user.role === 'ADMIN' ? '/admin' : '/dashboard'} />;
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/dashboard" element={<Guard roles={['SHIPPER','ADMIN']}><ShipperDashboard /></Guard>} />
          <Route path="/shipments" element={<Guard roles={['SHIPPER','ADMIN']}><ShipperDashboard /></Guard>} />
          <Route path="/shipments/:id" element={<Guard><ShipmentDetail /></Guard>} />
          <Route path="/shipments/:shipmentId/track" element={<Guard><LiveTracker /></Guard>} />
          <Route path="/driver" element={<Guard roles={['DRIVER']}><DriverPortal /></Guard>} />
          <Route path="/contract/:bidId" element={<Guard><ContractView /></Guard>} />
          <Route path="/notifications" element={<Guard><Notifications /></Guard>} />
          <Route path="/settings" element={<Guard><AccountSettings /></Guard>} />
          <Route path="/dashboards" element={<Guard><DashboardBuilder /></Guard>} />
          <Route path="/admin" element={<Guard roles={['ADMIN']}><AdminPanel /></Guard>} />
          <Route path="/" element={<HomeRedirect />} />
          <Route path="*" element={<Navigate to="/" />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
