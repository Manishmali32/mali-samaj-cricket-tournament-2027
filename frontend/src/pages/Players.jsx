import { useEffect, useState } from 'react';
import { Search, UserRound } from 'lucide-react';
import { PlayerApi, parseError } from '../api/client.js';
import { Alert, Empty, Spinner } from '../components/ui.jsx';
import { PLAYING_ROLES, label } from '../utils/constants.js';
import Footer from '../components/Footer.jsx';

const PAGE_SIZE = 12;

/** Public page. The server only returns safe fields (no mobile, address, email or payment info). */
export default function Players() {
  const [search, setSearch] = useState('');
  const [debounced, setDebounced] = useState('');
  const [role, setRole] = useState('');
  const [page, setPage] = useState(0);
  const [data, setData] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const t = setTimeout(() => { setDebounced(search.trim()); setPage(0); }, 350);
    return () => clearTimeout(t);
  }, [search]);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    PlayerApi.publicList({ search: debounced || undefined, role: role || undefined, page, size: PAGE_SIZE })
      .then((d) => { if (!cancelled) { setData(d); setError(''); } })
      .catch((e) => !cancelled && setError(parseError(e).message))
      .finally(() => !cancelled && setLoading(false));
    return () => { cancelled = true; };
  }, [debounced, role, page]);

  return (
    <>
      <main className="ms-page">
        <div className="container">
          <h1 className="page-title">Registered Players</h1>
          <p className="ms-muted">Players whose registration has been approved by the organizers.</p>

          <div className="ms-panel filters">
            <div className="search-box">
              <Search size={16} />
              <input value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Search by player name" aria-label="Search players by name" />
            </div>
            <select className="ms-input dark" value={role} onChange={(e) => { setRole(e.target.value); setPage(0); }} aria-label="Filter by playing role">
              <option value="">All playing roles</option>
              {PLAYING_ROLES.map((r) => <option key={r.value} value={r.value}>{r.label}</option>)}
            </select>
          </div>

          <Alert type="error">{error}</Alert>
          {loading && !data && <Spinner label="Loading players..." />}

          {data && data.content.length === 0 && !error && (
            <Empty title="No players found">
              {debounced || role ? 'Try a different search or filter.' : 'Approved players will appear here.'}
            </Empty>
          )}

          {data && data.content.length > 0 && (
            <>
              <div className="player-grid" style={{ opacity: loading ? 0.6 : 1 }}>
                {data.content.map((p) => (
                  <article className="player-card" key={p.id}>
                    {p.photoUrl ? <img src={p.photoUrl} alt={p.fullName} loading="lazy" /> : <div className="pc-noimg"><UserRound size={40} /></div>}
                    <div className="pc-body">
                      <h3>{p.fullName}</h3>
                      <div className="pc-city">{p.city}</div>
                      <div className="pc-tags">
                        <span>{label(p.playingRole)}</span>
                        <span>{label(p.battingStyle)}</span>
                        {p.bowlingStyle !== 'NONE' && <span>{label(p.bowlingStyle)}</span>}
                      </div>
                    </div>
                  </article>
                ))}
              </div>
              <Pager page={data.page} totalPages={data.totalPages} onChange={setPage} total={data.totalElements} />
            </>
          )}
        </div>
      </main>
      <Footer />
    </>
  );
}

export function Pager({ page, totalPages, onChange, total }) {
  if (totalPages <= 1) return <div className="ms-muted text-center mt-3">{total} player{total === 1 ? '' : 's'}</div>;
  return (
    <div className="pager">
      <button type="button" className="btn-ms-outline" disabled={page <= 0} onClick={() => onChange(page - 1)}>Previous</button>
      <span>Page {page + 1} of {totalPages} &middot; {total} total</span>
      <button type="button" className="btn-ms-outline" disabled={page + 1 >= totalPages} onClick={() => onChange(page + 1)}>Next</button>
    </div>
  );
}
