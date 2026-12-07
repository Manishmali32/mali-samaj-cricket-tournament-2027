import { useEffect, useState } from 'react';
import { Link, NavLink, useLocation, useNavigate } from 'react-router-dom';
import { Menu, User, X } from 'lucide-react';
import Logo from './Logo.jsx';
import { useAuth } from '../context/AuthContext.jsx';

export default function Navbar() {
  const [open, setOpen] = useState(false);
  const { isLoggedIn, isAdmin, user, logout } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();

  // close the mobile menu whenever the page changes
  useEffect(() => setOpen(false), [location.pathname, location.hash]);

  const link = ({ isActive }) => (isActive ? 'nav-link-ms active' : 'nav-link-ms');

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <header className="ms-nav">
      <div className="ms-nav-inner">
        <Link to="/" className="ms-logo" aria-label="Mali Samaj Cricket Tournament 2027 - home">
          <Logo />
        </Link>

        <button
          type="button"
          className="ms-nav-toggle"
          aria-label={open ? 'Close menu' : 'Open menu'}
          aria-expanded={open}
          onClick={() => setOpen((o) => !o)}
        >
          {open ? <X size={24} /> : <Menu size={24} />}
        </button>

        <nav className={`ms-nav-menu ${open ? 'open' : ''}`} aria-label="Main">
          <div className="ms-nav-links">
            <NavLink to="/" end className={link}>HOME</NavLink>
            <Link to="/#about" className="nav-link-ms">ABOUT TOURNAMENT</Link>
            <NavLink to="/rules" className={link}>RULES</NavLink>
            <NavLink to="/register" className={link}>REGISTRATION</NavLink>
            <NavLink to="/players" className={link}>PLAYERS</NavLink>
            <Link to="/#contact" className="nav-link-ms">CONTACT US</Link>
          </div>

          <div className="ms-nav-actions">
            {!isLoggedIn && (
              <>
                <Link to="/login" className="btn-ms-outline"><User className="ms-ic" /> LOGIN</Link>
                <Link to="/register" className="btn-ms-gold">REGISTER NOW</Link>
              </>
            )}
            {isLoggedIn && (
              <>
                <Link to={isAdmin ? '/admin' : '/dashboard'} className="btn-ms-outline" title={user?.name}>
                  <User className="ms-ic" /> {isAdmin ? 'ADMIN' : 'DASHBOARD'}
                </Link>
                <button type="button" className="btn-ms-gold" onClick={handleLogout}>LOGOUT</button>
              </>
            )}
          </div>
        </nav>
      </div>
    </header>
  );
}
