import { useCallback, useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api } from '../api'
import { useAuth } from '../AuthContext'

export default function ItemDetail() {
  const { id } = useParams()
  const { user } = useAuth()
  const navigate = useNavigate()
  const [item, setItem] = useState(null)
  const [claims, setClaims] = useState([])
  const [message, setMessage] = useState('')
  const [info, setInfo] = useState('')
  const [error, setError] = useState('')

  const isOwner = user && item && item.reporterId === user.id
  const canManage = isOwner || user?.role === 'ADMIN'

  const load = useCallback(async () => {
    try {
      const it = await api.item(id)
      setItem(it)
      if (user && (it.reporterId === user.id || user.role === 'ADMIN')) setClaims(await api.itemClaims(id))
    } catch (e) {
      setError(e.message)
    }
  }, [id, user])

  useEffect(() => { load() }, [load])

  const sendClaim = async (e) => {
    e.preventDefault()
    setError(''); setInfo('')
    try {
      await api.claim(id, message)
      setMessage('')
      setInfo('Claim sent. The poster will review it and contact you if approved.')
    } catch (err) {
      setError(err.message)
    }
  }

  const decide = async (claimId, approve) => {
    setError('')
    try {
      await api.decide(claimId, approve)
      load()
    } catch (err) {
      setError(err.message)
    }
  }

  const remove = async () => {
    if (!window.confirm('Delete this post?')) return
    try {
      await api.deleteItem(id)
      navigate('/')
    } catch (err) {
      setError(err.message)
    }
  }

  if (error && !item) return <p className="error">{error}</p>
  if (!item) return <p className="muted">Loading…</p>

  return (
    <div className="detail">
      <Link to="/" className="muted">← Back</Link>
      <div className="card">
        {item.imageUrl && <img className="hero-img" src={item.imageUrl} alt={item.title} />}
        <div className="pad">
          <div className="row">
            <span className={`badge ${item.type.toLowerCase()}`}>{item.type}</span>
            {item.status === 'RETURNED' && <span className="badge returned">Returned</span>}
          </div>
          <h2>{item.title}</h2>
          <p className="muted">
            {[item.category, item.location, item.eventDate].filter(Boolean).join(' · ')} — posted by {item.reporterName}
          </p>
          {item.description && <p>{item.description}</p>}
          {canManage && <button className="btn danger" onClick={remove}>Delete post</button>}
        </div>
      </div>

      {error && <p className="error">{error}</p>}
      {info && <p className="success">{info}</p>}

      {item.status === 'OPEN' && !isOwner && (
        user ? (
          <form className="card form" onSubmit={sendClaim}>
            <h3>{item.type === 'FOUND' ? 'Is this yours?' : 'Did you find it?'}</h3>
            <label>
              {item.type === 'FOUND' ? 'Describe something only the owner would know' : 'Tell the owner where and when you found it'}
              <textarea required rows={3} maxLength={1000} value={message} onChange={(e) => setMessage(e.target.value)} />
            </label>
            <button className="btn">Send claim</button>
          </form>
        ) : (
          <p className="card pad">Please <Link to="/login">login</Link> to claim this item.</p>
        )
      )}

      {canManage && (
        <div className="card pad">
          <h3>Claims ({claims.length})</h3>
          {claims.length === 0 && <p className="muted">No claims yet.</p>}
          {claims.map((c) => (
            <div key={c.id} className="claim">
              <div>
                <b>{c.claimantName}</b> <span className={`badge ${c.status.toLowerCase()}`}>{c.status}</span>
                <p>{c.message}</p>
                {c.claimantEmail && <p className="success">Contact: {c.claimantEmail}</p>}
              </div>
              {c.status === 'PENDING' && (
                <div className="actions">
                  <button className="btn" onClick={() => decide(c.id, true)}>Approve</button>
                  <button className="btn ghost" onClick={() => decide(c.id, false)}>Reject</button>
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
