import { useEffect, useState } from 'react';
import { api } from '../../api.js';
import ActivityCard from '../../components/ActivityCard.jsx';
import Icon from '../../components/Icon.jsx';
import { ErrorBox, Spinner } from '../../components/ui.jsx';

export default function Activities() {
  const [activities, setActivities] = useState(null);
  const [causes, setCauses] = useState([]);
  const [search, setSearch] = useState('');
  const [causeId, setCauseId] = useState(null);
  const [onlyAvailable, setOnlyAvailable] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    api.get('/causes').then(setCauses).catch(setError);
  }, []);

  // reincarcam lista de fiecare data cand se schimba un filtru
  useEffect(() => {
    let url = '/activities?onlyAvailable=' + onlyAvailable;
    if (search.trim()) url += '&q=' + encodeURIComponent(search.trim());
    if (causeId) url += '&causeId=' + causeId;
    api.get(url).then(setActivities).catch(setError);
  }, [search, causeId, onlyAvailable]);

  return (
    <>
      <div className="page-head">
        <div>
          <div className="eyebrow">Descopera</div>
          <h1>Activitati cu impact</h1>
        </div>
      </div>
      <div className="search">
        <Icon name="search" />
        <input value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Cauta dupa titlu sau organizator" />
        {search && (
          <button
            type="button"
            className="search-clear"
            onClick={() => setSearch('')}
            aria-label="Sterge cautarea"
            title="Sterge cautarea"
          >
            ×
          </button>
        )}
      </div>
      {activities && (
        <p className="search-count" aria-live="polite">
          {activities.length} {activities.length === 1 ? 'activitate gasita' : 'activitati gasite'}
        </p>
      )}
      <div className="chips mt-s" style={{ marginBottom: 22 }}>
        <button type="button" className={causeId === null ? 'chip on' : 'chip'} onClick={() => setCauseId(null)}>Toate</button>
        {causes.map((c) => (
          <button key={c.id} type="button" className={causeId === c.id ? 'chip on' : 'chip'} onClick={() => setCauseId(c.id)}>
            {c.name}
          </button>
        ))}
        <button type="button" className={onlyAvailable ? 'chip on' : 'chip'} onClick={() => setOnlyAvailable(!onlyAvailable)}>
          Locuri libere
        </button>
      </div>
      <ErrorBox error={error} />
      {!activities && !error && <Spinner />}
      {activities && (
        <div className="grid grid-3">
          {activities.length === 0 && (
            <div className="card empty" style={{ gridColumn: '1 / -1' }}>Nicio activitate nu corespunde filtrelor.</div>
          )}
          {activities.map((a) => <ActivityCard key={a.id} activity={a} />)}
        </div>
      )}
    </>
  );
}
