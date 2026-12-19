import { Link } from 'react-router-dom'

export default function ItemCard({ item }) {
  return (
    <Link to={`/items/${item.id}`} className="card item">
      {item.imageUrl ? (
        <img src={item.imageUrl} alt={item.title} loading="lazy" />
      ) : (
        <div className="noimg">{item.type === 'LOST' ? '🔍' : '📦'}</div>
      )}
      <div className="body">
        <div className="row">
          <span className={`badge ${item.type.toLowerCase()}`}>{item.type}</span>
          {item.status === 'RETURNED' && <span className="badge returned">Returned</span>}
        </div>
        <h3>{item.title}</h3>
        <p className="muted">
          {item.location || 'Location not given'}
          {item.eventDate ? ` · ${item.eventDate}` : ''}
        </p>
      </div>
    </Link>
  )
}
