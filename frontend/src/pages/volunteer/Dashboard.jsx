import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../../api.js';
import { useAuth } from '../../auth.jsx';
import ActivityCard from '../../components/ActivityCard.jsx';
import { ErrorBox, Spinner } from '../../components/ui.jsx';

const DAYS = ['Duminica', 'Luni', 'Marti', 'Miercuri', 'Joi', 'Vineri', 'Sambata'];
const MONTHS = ['ianuarie', 'februarie', 'martie', 'aprilie', 'mai', 'iunie', 'iulie', 'august', 'septembrie', 'octombrie', 'noiembrie', 'decembrie'];

export default function Dashboard() {
  const { user } = useAuth();
  const [enrollments, setEnrollments] = useState(null);
  const [error, setError] = useState(null);
  const today = new Date();

  useEffect(() => {
    api.get('/me/enrollments').then(setEnrollments).catch(setError);
  }, []);

  // doar activitatile care nu s-au terminat inca
  const upcoming = (enrollments || []).filter((e) => new Date(e.activity.endAt) >= today);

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
        <Link to="/activitati" className="see-more">Descopera activitati</Link>
      </div>
      <ErrorBox error={error} />
      {!enrollments && !error && <Spinner />}
      {enrollments && (
        <div className="grid grid-2 mt">
          {upcoming.length === 0 && (
            <div className="card empty" style={{ gridColumn: '1 / -1' }}>Nu esti inscris la nicio activitate viitoare.</div>
          )}
          {upcoming.map((e) => <ActivityCard key={e.enrollmentId} activity={e.activity} />)}
        </div>
      )}
    </>
  );
}
