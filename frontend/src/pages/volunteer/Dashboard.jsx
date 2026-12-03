import { Link } from 'react-router-dom';
import { api } from '../../api.js';
import { useAuth } from '../../auth.jsx';
import ActivityCard from '../../components/ActivityCard.jsx';
import { ErrorBox, Spinner, useLoad } from '../../components/ui.jsx';

const DAYS = ['Duminica', 'Luni', 'Marti', 'Miercuri', 'Joi', 'Vineri', 'Sambata'];
const MONTHS = ['ianuarie', 'februarie', 'martie', 'aprilie', 'mai', 'iunie', 'iulie', 'august', 'septembrie', 'octombrie', 'noiembrie', 'decembrie'];

export default function Dashboard() {
  const { user } = useAuth();
  const enrollments = useLoad(() => api.get('/me/enrollments'));
  const today = new Date();
  const upcoming = (enrollments.data || []).filter((e) => new Date(e.activity.endAt) >= today);

  return (
    <>
      <div className="page-head">
        <div>
          <div className="eyebrow">{DAYS[today.getDay()]}, {today.getDate()} {MONTHS[today.getMonth()]}</div>
          <h1>Buna, {user.name.split(' ')[0]}. Unde vrei sa ajuti in continuare?</h1>
        </div>
      </div>

      <div className="row between mt">
        <div>
          <div className="eyebrow">In calendar</div>
          <h2>Urmeaza pentru tine</h2>
        </div>
        <Link to="/activitati" className="btn link small">Descopera activitati</Link>
      </div>
      <ErrorBox error={enrollments.error} />
      {enrollments.loading && !enrollments.data ? <Spinner /> : (
        <div className="grid grid-2 mt-s">
          {upcoming.length === 0 && <div className="card empty" style={{ gridColumn: '1 / -1' }}>Nu esti inscris la nicio activitate viitoare.</div>}
          {upcoming.map((e) => <ActivityCard key={e.enrollmentId} activity={e.activity} />)}
        </div>
      )}
    </>
  );
}
