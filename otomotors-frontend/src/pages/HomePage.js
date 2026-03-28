import { useCallback, useEffect, useState } from 'react';
import { fetchPartsPage, semanticSearch } from '../api';
import { PartDetail } from '../PartDetail';

export default function HomePage() {
  const [page, setPage] = useState(0);
  const [size] = useState(12);
  const [listState, setListState] = useState({ loading: true, error: null, data: null });
  const [searchQuery, setSearchQuery] = useState('');
  const [topK, setTopK] = useState(8);
  const [searchState, setSearchState] = useState({ loading: false, error: null, hits: null });

  useEffect(() => {
    let cancelled = false;
    setListState((s) => ({ ...s, loading: true, error: null }));
    fetchPartsPage(page, size)
      .then((data) => {
        if (!cancelled) setListState({ loading: false, error: null, data });
      })
      .catch((e) => {
        if (!cancelled) setListState({ loading: false, error: e.message, data: null });
      });
    return () => {
      cancelled = true;
    };
  }, [page, size]);

  const runSearch = useCallback(
    (e) => {
      e.preventDefault();
      const q = searchQuery.trim();
      if (!q) return;
      setSearchState({ loading: true, error: null, hits: null });
      semanticSearch(q, Math.min(50, Math.max(1, Number(topK) || 10)))
        .then((hits) => setSearchState({ loading: false, error: null, hits: hits || [] }))
        .catch((err) => setSearchState({ loading: false, error: err.message, hits: null }));
    },
    [searchQuery, topK],
  );

  const pageData = listState.data;
  const totalPages = pageData?.totalPages ?? 0;

  return (
    <>
      <header className="hero hero--compact">
        <p className="hero__eyebrow">Otomotors</p>
        <h1 className="hero__title">Parts</h1>
        <p className="hero__lede">
          Search with natural language, then browse the paged catalog—same inventory as the API.
        </p>
      </header>

      <section className="panel panel--wide" aria-labelledby="search-heading">
        <div className="panel__head">
          <h2 id="search-heading">Semantic search</h2>
          <p className="panel__hint">POST /api/search — SearchRequest; hits are CarPart + score</p>
        </div>
        <form className="search-form" onSubmit={runSearch}>
          <label className="sr-only" htmlFor="search-q">
            Query
          </label>
          <textarea
            id="search-q"
            className="textarea textarea--large"
            rows={4}
            placeholder="Describe the part you need…"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
          />
          <div className="search-form__row">
            <label className="field-label" htmlFor="top-k">
              topK
            </label>
            <input
              id="top-k"
              className="input input--narrow"
              type="number"
              min={1}
              max={50}
              value={topK}
              onChange={(e) => setTopK(e.target.value)}
            />
            <button type="submit" className="btn btn--primary" disabled={searchState.loading}>
              {searchState.loading ? 'Searching…' : 'Search'}
            </button>
          </div>
        </form>
        {searchState.error && <p className="msg msg--err">{searchState.error}</p>}
        {searchState.hits && (
          <ul className="stack">
            {searchState.hits.map((hit, i) => (
              <li key={`${hit.id ?? i}-${i}`}>
                <PartDetail data={hit} score={hit.score} />
              </li>
            ))}
          </ul>
        )}
        {searchState.hits && searchState.hits.length === 0 && <p className="msg">No results.</p>}
      </section>

      <section className="panel panel--wide" aria-labelledby="list-heading">
        <div className="panel__head">
          <h2 id="list-heading">Catalog</h2>
          <p className="panel__hint">GET /api/parts — PartsPageResponse</p>
        </div>
        {listState.error && <p className="msg msg--err">{listState.error}</p>}
        {listState.loading && <p className="msg">Loading…</p>}
        {!listState.loading && pageData && (
          <>
            <div className="pager">
              <button type="button" className="btn" disabled={pageData.first} onClick={() => setPage((p) => p - 1)}>
                Previous
              </button>
              <span className="pager__stat">
                Page {pageData.number + 1} / {Math.max(1, totalPages)} · {pageData.totalElements} items
              </span>
              <button type="button" className="btn" disabled={pageData.last} onClick={() => setPage((p) => p + 1)}>
                Next
              </button>
            </div>
            <ul className="stack">
              {(pageData.content || []).map((part) => (
                <li key={part.id}>
                  <PartDetail data={part} />
                </li>
              ))}
            </ul>
            {pageData.empty && <p className="msg">No parts on this page.</p>}
          </>
        )}
      </section>
    </>
  );
}
