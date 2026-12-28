import { useEffect, useState } from 'react';
import { api } from './api.js';

const NEXT = { PENDING: ['IN_PROGRESS', 'FAILED'], IN_PROGRESS: ['COMPLETED'], COMPLETED: [], FAILED: [] };
const label = (s) => s.charAt(0) + s.slice(1).toLowerCase().replace('_', ' ');

export default function AuditList() {
  const [query, setQuery] = useState({ page: 0, status: '', sort: 'createdAt,desc' });
  const [data, setData] = useState(null);
  const [error, setError] = useState('');
  const [actionError, setActionError] = useState('');
  const [busyId, setBusyId] = useState(null);

  useEffect(() => {
    let stale = false;
    setData(null);
    setError('');
    const params = new URLSearchParams({ page: query.page, size: 10, sort: query.sort });
    if (query.status) params.set('status', query.status);
    api(`?${params}`)
      .then((result) => {
        if (stale) return;
        // The last item on a page can leave the filter; step back a page.
        if (query.page > 0 && query.page >= result.totalPages)
          setQuery((q) => ({ ...q, page: Math.max(0, result.totalPages - 1) }));
        else setData(result);
      })
      .catch((e) => !stale && setError(e.message));
    return () => { stale = true; };
  }, [query]);

  async function change(id, status) {
    setBusyId(id);
    setActionError('');
    try {
      await api(`/${id}/status`, 'PATCH', { status });
    } catch (e) {
      setActionError(e.message);
    }
    setBusyId(null);
    setQuery((q) => ({ ...q })); // reload, so filter and totals stay correct
  }

  const update = (patch) => setQuery((q) => ({ ...q, page: 0, ...patch }));

  return (
    <section aria-label="Audit requests">
      <div className="row">
        <label>Status{' '}
          <select value={query.status} onChange={(e) => update({ status: e.target.value })}>
            <option value="">All</option>
            {Object.keys(NEXT).map((s) => <option key={s} value={s}>{label(s)}</option>)}
          </select>
        </label>
        <label>Sort{' '}
          <select value={query.sort} onChange={(e) => update({ sort: e.target.value })}>
            <option value="createdAt,desc">Newest first</option>
            <option value="createdAt,asc">Oldest first</option>
            <option value="url,asc">URL A to Z</option>
          </select>
        </label>
      </div>
      <p><a href={`/api/audits/export${query.status ? `?status=${query.status}` : ''}`} download>Export CSV</a></p>
      {actionError && <p className="error" role="alert">{actionError}</p>}
      {error ? (
        <p className="error" role="alert">{error} <button onClick={() => update({})}>Retry</button></p>
      ) : !data ? (
        <p role="status">Loading audits…</p>
      ) : data.items.length === 0 ? (
        <p role="status">{query.status ? 'No audits have this status.' : 'No audits yet. Add a URL above to start.'}</p>
      ) : (
        <>
          <ul>
            {data.items.map((a) => (
              <li key={a.id}>
                <strong>{a.url}</strong>
                <span className={`badge ${a.status}`}>{label(a.status)}</span>
                <p>{a.resultSummary}</p>
                <small>Added {new Date(a.createdAt).toLocaleString()}</small>
                <div className="row">
                  {NEXT[a.status].map((s) => (
                    <button key={s} disabled={busyId !== null} onClick={() => change(a.id, s)}
                      aria-label={`Mark ${a.url} as ${label(s)}`}>Mark {label(s).toLowerCase()}</button>
                  ))}
                </div>
              </li>
            ))}
          </ul>
          <nav className="row" aria-label="Pages">
            <button disabled={query.page === 0} onClick={() => update({ page: query.page - 1 })}>Previous</button>
            <span>Page {query.page + 1} of {data.totalPages}</span>
            <button disabled={query.page + 1 >= data.totalPages} onClick={() => update({ page: query.page + 1 })}>Next</button>
          </nav>
        </>
      )}
    </section>
  );
}
