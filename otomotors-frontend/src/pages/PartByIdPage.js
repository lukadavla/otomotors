import { useCallback, useState } from 'react';
import { fetchPartById } from '../api';
import { PartDetail } from '../PartDetail';

export default function PartByIdPage() {
  const [idInput, setIdInput] = useState('');
  const [byIdState, setByIdState] = useState({
    loading: false,
    error: null,
    data: null,
    finished: false,
  });

  const loadById = useCallback(
    (e) => {
      e.preventDefault();
      const id = idInput.trim();
      if (!id) return;
      setByIdState({ loading: true, error: null, data: null, finished: false });
      fetchPartById(id)
        .then((data) => setByIdState({ loading: false, error: null, data, finished: true }))
        .catch((err) =>
          setByIdState({ loading: false, error: err.message, data: null, finished: true }),
        );
    },
    [idInput],
  );

  return (
    <>
      <header className="hero hero--compact">
        <p className="hero__eyebrow">Lookup</p>
        <h1 className="hero__title">Part by ID</h1>
        <p className="hero__lede">GET /api/parts/&#123;id&#125; returns a single CarPart.</p>
      </header>

      <section className="panel panel--wide" aria-labelledby="id-heading">
        <div className="panel__head">
          <h2 id="id-heading">Load record</h2>
          <p className="panel__hint">Enter a numeric ID from the catalog or search results.</p>
        </div>
        <form className="inline-form inline-form--grow" onSubmit={loadById}>
          <label className="sr-only" htmlFor="part-id">
            Part ID
          </label>
          <input
            id="part-id"
            className="input input--lg"
            inputMode="numeric"
            placeholder="Numeric ID"
            value={idInput}
            onChange={(e) => setIdInput(e.target.value)}
          />
          <button type="submit" className="btn btn--primary" disabled={byIdState.loading}>
            {byIdState.loading ? 'Loading…' : 'Load'}
          </button>
        </form>
        {byIdState.error && <p className="msg msg--err">{byIdState.error}</p>}
        {byIdState.finished && byIdState.data === null && !byIdState.error && (
          <p className="msg">No part with that ID.</p>
        )}
        {byIdState.data && <PartDetail data={byIdState.data} />}
      </section>
    </>
  );
}
