import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../api'

const CATEGORIES = ['ID / Cards', 'Electronics', 'Books & Notes', 'Bags', 'Keys', 'Clothing', 'Bottles & Lunch', 'Other']

export default function PostItem() {
  const navigate = useNavigate()
  const [f, setF] = useState({ type: 'LOST', title: '', description: '', category: 'Other', location: '', eventDate: '' })
  const [file, setFile] = useState(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    setBusy(true)
    setError('')
    try {
      let imageUrl = null
      if (file) imageUrl = (await api.upload(file)).url
      const item = await api.createItem({ ...f, eventDate: f.eventDate || null, imageUrl })
      navigate(`/items/${item.id}`)
    } catch (err) {
      setError(err.message)
      setBusy(false)
    }
  }

  return (
    <form className="card form" onSubmit={submit}>
      <h2>Post an item</h2>
      {error && <p className="error">{error}</p>}
      <div className="seg">
        {['LOST', 'FOUND'].map((t) => (
          <button type="button" key={t} className={f.type === t ? 'on' : ''} onClick={() => setF({ ...f, type: t })}>
            I {t === 'LOST' ? 'lost' : 'found'} something
          </button>
        ))}
      </div>
      <label>Title<input required maxLength={120} placeholder="e.g. Black wallet with college ID" value={f.title} onChange={set('title')} /></label>
      <label>Description<textarea rows={4} maxLength={2000} placeholder="Colour, brand, marks… (don't give away a detail only the owner would know)" value={f.description} onChange={set('description')} /></label>
      <div className="two">
        <label>Category
          <select value={f.category} onChange={set('category')}>{CATEGORIES.map((c) => <option key={c}>{c}</option>)}</select>
        </label>
        <label>Date<input type="date" value={f.eventDate} max={new Date().toISOString().slice(0, 10)} onChange={set('eventDate')} /></label>
      </div>
      <label>Where?<input placeholder="e.g. Library, 2nd floor" value={f.location} onChange={set('location')} /></label>
      <label>Photo (optional, max 5MB)<input type="file" accept="image/png,image/jpeg,image/webp,image/gif" onChange={(e) => setFile(e.target.files[0] || null)} /></label>
      <button className="btn" disabled={busy}>{busy ? 'Posting…' : 'Post'}</button>
    </form>
  )
}
