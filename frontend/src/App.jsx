import { Link, NavLink, Navigate, Route, Routes, useNavigate } from 'react-router-dom'
import { useAuth } from './AuthContext'
import Home from './pages/Home'
import Login from './pages/Login'
import Register from './pages/Register'
import PostItem from './pages/PostItem'
import ItemDetail from './pages/ItemDetail'
import MyActivity from './pages/MyActivity'

function RequireAuth({ children }) {
  const { user } = useAuth()
  return user ? children : <Navigate to="/login" replace />
}

export default function App() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  return (
    <>
      <header className="nav">
        <Link to="/" className="brand"><span className="brand-mark">🎒</span>Campus Lost &amp; Found</Link>
        <nav>
          <NavLink to="/" end>Browse</NavLink>
          {user ? (
            <>
              <NavLink to="/post">Post item</NavLink>
              <NavLink to="/me">My activity</NavLink>
              <span className="who">👤 
                {user.name}
                {user.role === 'ADMIN' && <span className="badge admin">admin</span>}
              </span>
              <button className="btn ghost" onClick={() => { logout(); navigate('/') }}>Logout</button>
            </>
          ) : (
            <>
              <NavLink to="/login">Login</NavLink>
              <Link to="/register" className="btn">Sign up</Link>
            </>
          )}
        </nav>
      </header>
      <main className="container">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/items/:id" element={<ItemDetail />} />
          <Route path="/post" element={<RequireAuth><PostItem /></RequireAuth>} />
          <Route path="/me" element={<RequireAuth><MyActivity /></RequireAuth>} />
          <Route path="*" element={<p>Page not found.</p>} />
        </Routes>
      </main>
    </>
  )
}
