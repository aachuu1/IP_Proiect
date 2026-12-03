import { useEffect, useState } from 'react';
import { api } from '../../api.js';
import ActivityCard from '../../components/ActivityCard.jsx';
import { ErrorBox, Spinner, useLoad } from '../../components/ui.jsx';

/** Lista activitatilor disponibile: cautare dupa titlu/organizator, filtre cauza si locuri libere (Fig. A5). */
export default function Activities() {
  const [q, setQ] = useState('');
  const [debounced, setDebounced] = useState('');
  const [causeId, setCauseId] = useState(null);
  const [onlyAvailable, setOnlyAvailable] = useState(false);
  const causes = useLoad(() => api.get('/causes'));

  useEffect(() => {
    const t = setTimeout(() => setDebounced(q), 250);
    return () => clearTimeout(t);
  }, [q]);

  const { data, error, loading } = useLoad(() => {
    const params = new URLSearchParams();
    if (debounced.trim()) params.set('q', debounced.trim());
    if (causeId) params.set('causeId', causeId);
    if (onlyAvailable) params.set('onlyAvailable', 'true');
    return api.get(`/activities?${params}`);
  }, [debounced, causeId, onlyAvailable]);

  return (
    <>
      <div className="page-head">
        <div>
          <div className="eyebrow">Descopera</div>
          <h1>Activitati cu impact</h1>
        </div>
      </div>
      <input value={q} onChange={(e) => setQ(e.target.value)} placeholder="Cauta dupa titlu sau organizator" />
      <div className="chips mt-s" style={{ marginBottom: 18 }}>
        <button type="button" className={`chip ${!causeId ? 'on' : ''}`} onClick={() => setCauseId(null)}>Toate</button>
        {causes.data?.map((c) => (
          <button key={c.id} type="button" className={`chip ${causeId === c.id ? 'on' : ''}`} onClick={() => setCauseId(c.id)}>
            {c.name}
          </button>
        ))}
        <button type="button" className={`chip ${onlyAvailable ? 'on' : ''}`} onClick={() => setOnlyAvailable(!onlyAvailable)}>
          Locuri libere
        </button>
      </div>
      <ErrorBox error={error} />
      {loading && !data ? <Spinner /> : (
        <div className="grid grid-3">
          {data?.length === 0 && <div className="card empty" style={{ gridColumn: '1 / -1' }}>Nicio activitate nu corespunde filtrelor.</div>}
          {data?.map((a) => <ActivityCard key={a.id} activity={a} />)}
        </div>
      )}
    </>
  );
}
