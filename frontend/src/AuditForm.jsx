import { useState } from 'react';
import { api } from './api.js';

export default function AuditForm({ onCreated }) {
  const [url, setUrl] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function submit(event) {
    event.preventDefault();
    if (!/^https?:\/\/[^\s/]+\S*$/i.test(url.trim())) {
      setError('Enter a full http or https URL, such as https://example.com');
      return;
    }
    setBusy(true);
    setError('');
    try {
      await api('', 'POST', { url });
      setUrl('');
      onCreated();
    } catch (e) {
      setError(e.fieldErrors?.url === 'Duplicate URL' ? e.message : e.fieldErrors?.url || e.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <form onSubmit={submit} noValidate>
      <label htmlFor="url">URL to audit</label>
      <div className="row">
        <input id="url" type="url" value={url} onChange={(e) => setUrl(e.target.value)}
          aria-invalid={!!error} aria-describedby="url-error" placeholder="https://example.com" />
        <button disabled={busy}>{busy ? 'Adding…' : 'Add audit'}</button>
      </div>
      <p id="url-error" className="error" role="alert">{error}</p>
    </form>
  );
}
