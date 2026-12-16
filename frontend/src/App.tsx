import { NavLink, Route, Routes } from 'react-router-dom'
import Home from './pages/Home.tsx'

export default function App() {
  return (
    <div className="app">
      <header className="site-header">
        <NavLink to="/" className="brand">
          TX Care UK
        </NavLink>
        <nav>
          <NavLink to="/">Home</NavLink>
        </nav>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<Home />} />
        </Routes>
      </main>
    </div>
  )
}
