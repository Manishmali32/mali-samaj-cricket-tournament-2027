import { Link } from 'react-router-dom';
import { SITE } from '../config/site.js';

export default function Footer() {
  const hasContact = SITE.contactPhone || SITE.contactEmail;
  return (
    <footer className="ms-footer" id="contact">
      <div className="ms-footer-inner">
        <div>
          <strong className="ms-footer-title">MALI SAMAJ CRICKET TOURNAMENT 2027</strong>
          <div className="ms-footer-muted">Ek Samaj... Ek Uddeshya... Ek Vijay!</div>
        </div>
        <div className="ms-footer-contact">
          <strong>Contact Us</strong>
          {hasContact ? (
            <>
              {SITE.contactPhone && <div>Phone: <a href={`tel:${SITE.contactPhone}`}>{SITE.contactPhone}</a></div>}
              {SITE.contactEmail && <div>Email: <a href={`mailto:${SITE.contactEmail}`}>{SITE.contactEmail}</a></div>}
            </>
          ) : (
            <div className="ms-footer-muted">{SITE.contactNote}</div>
          )}
        </div>
        <div className="ms-footer-links">
          <Link to="/rules">Tournament Rules</Link>
          <Link to="/players">Registered Players</Link>
          <Link to="/admin/login">Admin</Link>
        </div>
      </div>
      <div className="ms-footer-copy">
        This website is for player registration only. The auction and team selection are held separately on CricketHeroes.
      </div>
    </footer>
  );
}
