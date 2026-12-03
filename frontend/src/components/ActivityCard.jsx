import { Link } from 'react-router-dom';
import { fmtDateTime } from '../format.js';
import { CauseTag } from './ui.jsx';

export default function ActivityCard({ activity, to }) {
  return (
    <div className="card activity-card">
      <div className="row between">
        <CauseTag cause={activity.cause} />
        <span className={`seats ${activity.seatsLeft === 0 ? 'none' : ''}`}>
          {activity.seatsLeft === 0 ? 'Complet' : `${activity.seatsLeft} locuri libere`}
        </span>
      </div>
      <h3>{activity.title}</h3>
      <div className="meta">
        <span>{fmtDateTime(activity.startAt)}</span>
        <span>{activity.location}</span>
      </div>
      <div className="row between small">
        <strong>{activity.organizationName}</strong>
        <Link to={to || `/activitati/${activity.id}`} className="btn link small">Vezi detalii</Link>
      </div>
    </div>
  );
}
