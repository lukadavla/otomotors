import { CAR_PART_FIELDS } from './partFields';

function formatValue(value) {
  if (value === null || value === undefined || value === '') return '—';
  if (typeof value === 'number' && Number.isFinite(value)) {
    return String(value);
  }
  return String(value);
}

export function PartDetail({ data, score }) {
  if (!data) return null;
  return (
    <article className="part-card">
      <div className="part-card__meta">
        <h3 className="part-card__title">
          {data.titleKa || data.sku || (data.id != null ? `Part #${data.id}` : 'Part')}
        </h3>
        {score != null && (
          <span className="part-card__score" title="Semantic similarity score">
            {Number(score).toFixed(4)}
          </span>
        )}
      </div>
      <dl className="part-grid">
        {CAR_PART_FIELDS.map(([key, label]) => (
          <div key={key} className="part-grid__row">
            <dt>{label}</dt>
            <dd>
              {key === 'imageUrl' && data.imageUrl ? (
                <a href={data.imageUrl} target="_blank" rel="noreferrer" className="link-quiet">
                  {data.imageUrl}
                </a>
              ) : (
                formatValue(data[key])
              )}
            </dd>
          </div>
        ))}
      </dl>
    </article>
  );
}
