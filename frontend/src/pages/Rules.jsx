import { Link } from 'react-router-dom';
import { useSettings } from '../context/useSettings.js';
import Footer from '../components/Footer.jsx';

export default function Rules() {
  const { settings } = useSettings();
  const rules = settings.rules.split('\n').map((r) => r.trim()).filter(Boolean);
  return (
    <>
      <main className="ms-page">
        <div className="container" style={{ maxWidth: 820 }}>
          <div className="ms-panel">
            <h1 className="page-title">Tournament Rules</h1>
            <p className="ms-muted">
              {settings.tournamentDate} &middot; {settings.tournamentLocation} &middot; Registration fee ₹{settings.registrationFee} per player
            </p>
            <ol className="rules-list">
              {rules.map((r, i) => <li key={i}>{r}</li>)}
            </ol>
            <Link to="/register" className="btn-ms-gold d-inline-block mt-2">REGISTER NOW</Link>
          </div>
        </div>
      </main>
      <Footer />
    </>
  );
}
