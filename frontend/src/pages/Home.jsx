import { useEffect, useState } from 'react'
import { api } from '../api'
import ItemCard from '../components/ItemCard'

export default function Home() {
  const [stats, setStats] = useState(null)
  const [items, setItems] = useState([])
  const [q, setQ] = useState('')
  const [type, setType] = useState('')
  const [status, setStatus] = useState('OPEN')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    api.stats().then(setStats).catch(() => {})
  }, [])

  // debounce the search box so we don't hit the API on every keystroke
  useEffect(() => {
    const t = setTimeout(() => {
      setLoading(true)
      api.items({ q, type, status })
        .then((d) => { setItems(d); setError('') })
        .catch((e) => setError(e.message))
        .finally(() => setLoading(false))
    }, 250)
    return () => clearTimeout(t)
  }, [q, type, status])

  return (
    <>
      <section className="hero">
        <span className="eyebrow">🔎 Campus community board</span>
        <h1>Lost it? Found it? <span className="highlight">Let's match.</span></h1>
        <p className="lead">Post it, search it, and get it back to its owner safely.</p>
        {stats && (
          <div className="stats">
            <div className="tile pink"><b>{stats.lost}</b><span>lost</span></div>
            <div className="tile mint"><b>{stats.found}</b><span>found</span></div>
            <div className="tile yellow"><b>{stats.returned}</b><span>returned</span></div>
          </div>
        )}
      </section>

      <div className="filters">
        <input placeholder="Search title, description or place…" value={q} onChange={(e) => setQ(e.target.value)} />
        <select value={type} onChange={(e) => setType(e.target.value)}>
          <option value="">Lost &amp; Found</option>
          <option value="LOST">Lost</option>
          <option value="FOUND">Found</option>
        </select>
        <select value={status} onChange={(e) => setStatus(e.target.value)}>
          <option value="OPEN">Still open</option>
          <option value="RETURNED">Returned</option>
          <option value="">All</option>
        </select>
      </div>

      {error && <p className="error">{error}</p>}
      {loading ? <p className="muted">Loading…</p> : items.length === 0 ? (
        <p className="muted">No items match your search.</p>
      ) : (
        <div className="grid">{items.map((i) => <ItemCard key={i.id} item={i} />)}</div>
      )}
    </>
  )
}
