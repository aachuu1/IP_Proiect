import { Navigate, Route, Routes } from 'react-router-dom';
import { homeFor, useAuth } from './auth.jsx';
import Layout from './components/Layout.jsx';
import { Spinner } from './components/ui.jsx';
import Login from './pages/Login.jsx';
import Register from './pages/Register.jsx';
import Notifications from './pages/Notifications.jsx';
import Dashboard from './pages/volunteer/Dashboard.jsx';
import Activities from './pages/volunteer/Activities.jsx';
import ActivityDetails from './pages/volunteer/ActivityDetails.jsx';
import Profile from './pages/volunteer/Profile.jsx';
import Scan from './pages/volunteer/Scan.jsx';
import OrgDashboard from './pages/organizer/OrgDashboard.jsx';
import ActivityForm from './pages/organizer/ActivityForm.jsx';
import LiveActivity from './pages/organizer/LiveActivity.jsx';
import AdminRequests from './pages/admin/AdminRequests.jsx';

function RequireRole({ roles, children }) {
  const { user } = useAuth();
  if (!roles.includes(user.role)) return <Navigate to={homeFor(user)} replace />;
  return children;
}

export default function App() {
  const { user, loading } = useAuth();
  if (loading) return <Spinner />;

  if (!user) {
    return (
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/inregistrare" element={<Register />} />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    );
  }

  const vol = (el) => <RequireRole roles={['VOLUNTAR']}>{el}</RequireRole>;
  const org = (el) => <RequireRole roles={['ORGANIZATOR']}>{el}</RequireRole>;
  const adm = (el) => <RequireRole roles={['ADMIN']}>{el}</RequireRole>;

  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={vol(<Dashboard />)} />
        <Route path="activitati" element={vol(<Activities />)} />
        <Route path="activitati/:id" element={<ActivityDetails />} />
        <Route path="scaneaza" element={vol(<Scan />)} />
        <Route path="profil" element={vol(<Profile />)} />
        <Route path="notificari" element={<Notifications />} />

        <Route path="org" element={org(<OrgDashboard />)} />
        <Route path="org/activitati/noua" element={org(<ActivityForm />)} />
        <Route path="org/activitati/:id/editare" element={org(<ActivityForm />)} />
        <Route path="org/activitati/:id/live" element={org(<LiveActivity />)} />

        <Route path="admin" element={adm(<AdminRequests />)} />
      </Route>
      <Route path="*" element={<Navigate to={homeFor(user)} replace />} />
    </Routes>
  );
}
