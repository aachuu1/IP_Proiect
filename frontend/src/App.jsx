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
import AttendanceConfirm from './pages/organizer/AttendanceConfirm.jsx';
import AdminRequests from './pages/admin/AdminRequests.jsx';

// lasa pagina sa se deschida doar pentru rolul potrivit, altfel trimite la pagina principala
function OnlyFor({ role, children }) {
  const { user } = useAuth();
  if (user.role !== role) {
    return <Navigate to={homeFor(user)} replace />;
  }
  return children;
}

export default function App() {
  const { user, loading } = useAuth();

  if (loading) {
    return <Spinner />;
  }

  if (!user) {
    return (
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/inregistrare" element={<Register />} />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    );
  }

  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<OnlyFor role="VOLUNTAR"><Dashboard /></OnlyFor>} />
        <Route path="activitati" element={<OnlyFor role="VOLUNTAR"><Activities /></OnlyFor>} />
        <Route path="activitati/:id" element={<ActivityDetails />} />
        <Route path="scaneaza" element={<OnlyFor role="VOLUNTAR"><Scan /></OnlyFor>} />
        <Route path="profil" element={<OnlyFor role="VOLUNTAR"><Profile /></OnlyFor>} />
        <Route path="notificari" element={<Notifications />} />

        <Route path="org" element={<OnlyFor role="ORGANIZATOR"><OrgDashboard /></OnlyFor>} />
        <Route path="org/activitati/noua" element={<OnlyFor role="ORGANIZATOR"><ActivityForm /></OnlyFor>} />
        <Route path="org/activitati/:id/editare" element={<OnlyFor role="ORGANIZATOR"><ActivityForm /></OnlyFor>} />
        <Route path="org/activitati/:id/live" element={<OnlyFor role="ORGANIZATOR"><LiveActivity /></OnlyFor>} />
        <Route path="org/activitati/:id/prezente" element={<OnlyFor role="ORGANIZATOR"><AttendanceConfirm /></OnlyFor>} />

        <Route path="admin" element={<OnlyFor role="ADMIN"><AdminRequests /></OnlyFor>} />
      </Route>
      <Route path="*" element={<Navigate to={homeFor(user)} replace />} />
    </Routes>
  );
}
