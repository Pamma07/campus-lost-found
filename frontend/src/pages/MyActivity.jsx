import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'
import ItemCard from '../components/ItemCard'

export default function MyActivity() {
  const [items, setItems] = useState([])
  const [claims, setClaims] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([api.myItems(), api.myClaims()])
      .then(([i, c]) => { setItems(i); setClaims(c) })
      .catch((e) => setError(e.message))
  }, [])

  return (
    <>
      {error && <p className="error">{error}</p>}
      <h2>My posts</h2>
      {items.length === 0 ? <p className="muted">You haven't posted anything yet. <Link to="/post">Post an item</Link></p> : (
        <div className="grid">{items.map((i) => <ItemCard key={i.id} item={i} />)}</div>
      )}

      <h2>My claims</h2>
      {claims.length === 0 ? <p className="muted">You haven't claimed anything.</p> : (
        <div className="card pad">
          {claims.map((c) => (
            <div key={c.id} className="claim">
              <div>
                <Link to={`/items/${c.itemId}`}><b>{c.itemTitle}</b></Link>{' '}
                <span className={`badge ${c.status.toLowerCase()}`}>{c.status}</span>
                <p className="muted">{c.message}</p>
              </div>
            </div>
          ))}
        </div>
      )}
    </>
  )
}
