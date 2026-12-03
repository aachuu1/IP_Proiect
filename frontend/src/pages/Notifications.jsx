import { useEffect } from 'react';
import { api } from '../api.js';
import { ErrorBox, Spinner, useLoad } from '../components/ui.jsx';
import { fmtDateTime } from '../format.js';

const ICONS = { XP: 'XP', NIVEL: 'N', INSIGNA: 'I', CERTIFICAT: 'C', CONT_ORGANIZATOR: 'O' };

export default function Notifications() {
  const { data, error, loading } = useLoad(() => api.get('/notifications'));

  useEffect(() => {
    if (data?.unread > 0) api.post('/notifications/read-all').catch(() => {});
  }, [data]);

  return (
    <>
      <div className="page-head">
        <div>
          <div className="eyebrow">Ramai la curent</div>
          <h1>Notificari</h1>
        </div>
      </div>
      <ErrorBox error={error} />
      {loading && !data ? <Spinner /> : (
        <div className="stack" style={{ maxWidth: 720 }}>
          {data?.items.length === 0 && <div className="card empty">Nu ai notificari inca.</div>}
          {data?.items.map((n) => (
            <div key={n.id} className={`notif ${n.read ? '' : 'unread'}`}>
              <div className="avatar" style={{ background: '#fff', border: '1px solid var(--line)' }}>{ICONS[n.type] || 'i'}</div>
              <div>
                <strong>{n.title}</strong>
                <p className="small">{n.message}</p>
                <p className="tiny muted mt-s">{fmtDateTime(n.createdAt)}</p>
              </div>
            </div>
          ))}
        </div>
      )}
    </>
  );
}
