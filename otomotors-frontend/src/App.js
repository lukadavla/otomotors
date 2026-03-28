import { NavLink, Outlet, Route, Routes } from 'react-router-dom';
import './App.css';
import HomePage from './pages/HomePage';
import PartByIdPage from './pages/PartByIdPage';

function Layout() {
  return (
    <div className="app-root">
      <header className="site-header">
        <div className="site-header__inner">
          <NavLink to="/" end className="site-header__brand">
            Otomotors
          </NavLink>
          <nav className="site-nav" aria-label="Main">
            <NavLink to="/" end className={({ isActive }) => 'site-nav__link' + (isActive ? ' is-active' : '')}>
              Catalog
            </NavLink>
            <NavLink
              to="/lookup"
              className={({ isActive }) => 'site-nav__link' + (isActive ? ' is-active' : '')}
            >
              By ID
            </NavLink>
          </nav>
        </div>
      </header>

      <main className="shell">
        <Outlet />
      </main>

      <footer className="foot shell">
        <span>Otomotors · Spring API</span>
      </footer>
    </div>
  );
}

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route path="/" element={<HomePage />} />
        <Route path="/lookup" element={<PartByIdPage />} />
      </Route>
    </Routes>
  );
}
