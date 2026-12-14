import { useEffect, useState } from 'react';
import { api } from '../api.js';
import Icon from '../components/Icon.jsx';
import { ErrorBox, Spinner } from '../components/ui.jsx';
import { fmtDateTime } from '../format.js';

export default function Notifications() {
  const [data, setData] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    api.get('/notifications')
      .then((res) => {
        setData(res);
        // dupa ce le-a vazut le marcam ca citite
        if (res.unread > 0) {
          api.post('/notifications/read-all');
        }
      })
      .catch(setError);
  }, []);

  return (
    <>
      <div className="page-head">
        <div>
          <div className="eyebrow">Ramai la curent</div>
          <h1>Notificari</h1>
          {data && <p className="sub">{data.unread} necitite</p>}
        </div>
      </div>
      <ErrorBox error={error} />
      {!data && !error && <Spinner />}
      {data && (
        <div className="stack" style={{ maxWidth: 720 }}>
          {data.items.length === 0 && <div className="card empty">Nu ai notificari inca.</div>}
          {data.items.map((n) => (
            <div key={n.id} className={n.read ? 'notif' : 'notif unread'}>
              <div className="icon-square"><Icon name="bell" size={16} /></div>
              <div>
                <strong>{n.title}</strong>
                <p className="small">{n.message}</p>
                <p className="tiny muted mt-s">{fmtDateTime(n.createdAt)}</p>
              </div>
              {!n.read && <span className="dot" />}
            </div>
          ))}
        </div>
      )}
    </>
  );
}
