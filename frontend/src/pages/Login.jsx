import { useState } from 'react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { parseError } from '../api/client.js';
import { Alert, Field } from '../components/ui.jsx';
import Footer from '../components/Footer.jsx';

/** Used for both the player login and the admin login (admin = true). */
export function LoginForm({ admin }) {
  const { user, login, adminLogin } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  if (user) return <Navigate to={user.role === 'ADMIN' ? '/admin' : '/dashboard'} replace />;

  const submit = async (e) => {
    e.preventDefault();
    setError('');
    if (!username.trim() || !password) {
      setError(admin ? 'Enter your admin username and password.' : 'Enter your mobile number and password.');
      return;
    }
    setBusy(true);
    try {
      const result = admin ? await adminLogin(username.trim(), password) : await login(username.trim(), password);
      const from = location.state?.from;
      navigate(result.role === 'ADMIN' ? '/admin' : from && from.startsWith('/dashboard') ? from : '/dashboard', { replace: true });
    } catch (err) {
      setError(parseError(err).message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <>
      <main className="ms-page">
        <div className="container" style={{ maxWidth: 440 }}>
          <div className="light-card">
            <div className="light-head">
              <strong>{admin ? 'ADMIN LOGIN' : 'PLAYER LOGIN'}</strong>
              <small>{admin ? 'Authorized organizers only' : 'Log in with your registered mobile number'}</small>
            </div>
            <form className="light-body" onSubmit={submit} noValidate>
              <Alert type="error">{error}</Alert>
              <Field label={admin ? 'Username' : 'Mobile Number'} required>
                <input className="ms-input" value={username} onChange={(e) => setUsername(e.target.value)}
                  inputMode={admin ? 'text' : 'numeric'} autoComplete="username" autoFocus
                  placeholder={admin ? 'Admin username' : '10-digit mobile number'} />
              </Field>
              <Field label="Password" required>
                <input className="ms-input" type="password" value={password} onChange={(e) => setPassword(e.target.value)} autoComplete="current-password" />
              </Field>
              <button type="submit" className="reg-submit wide" disabled={busy}>{busy ? 'LOGGING IN...' : 'LOGIN'}</button>
              {!admin && (
                <p className="ms-hint mt-3 mb-0">
                  New player? <Link to="/register">Register here</Link>.
                </p>
              )}
            </form>
          </div>
        </div>
      </main>
      <Footer />
    </>
  );
}

export default function Login() {
  return <LoginForm admin={false} />;
}
