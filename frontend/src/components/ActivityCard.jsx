import { Link } from 'react-router-dom';
import { fmtDateTime } from '../format.js';
import Icon from './Icon.jsx';
import { CauseTag } from './ui.jsx';

export default function ActivityCard({ activity }) {
  const full = activity.seatsLeft === 0;

  return (
    <div className="activity-card">
      <div className="row between">
        <CauseTag cause={activity.cause} />
        <span className={full ? 'seats none' : 'seats'}>
          {full ? 'Complet' : activity.seatsLeft + ' locuri libere'}
        </span>
      </div>
      <h3>{activity.title}</h3>
      <div className="meta">
        <span><Icon name="calendar" size={15} /> {fmtDateTime(activity.startAt)}</span>
        <span><Icon name="pin" size={15} /> {activity.location}</span>
      </div>
      <div className="row between small">
        <span className="muted">{activity.organizationName}</span>
        <Link to={'/activitati/' + activity.id} className="see-more">
          Vezi detalii <Icon name="chevron" size={14} />
        </Link>
      </div>
    </div>
  );
}
