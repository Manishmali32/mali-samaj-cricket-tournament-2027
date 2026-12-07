import { useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { PlayerApi, parseError } from '../api/client.js';
import { Alert, Badge, Spinner } from '../components/ui.jsx';
import { label } from '../utils/constants.js';
import Footer from '../components/Footer.jsx';

export default function Dashboard() {
  const { state } = useLocation();
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    PlayerApi.myRegistration().then(setData).catch((e) => setError(parseError(e).message));
  }, []);

  const p = data?.player;
  const rows = p && [
    ['Registration ID', data.registrationNumber],
    ['Mobile Number', p.mobile],
    ['Date of Birth', p.dateOfBirth],
    ['Email', p.email || '-'],
    ['City', p.city],
    ['Address', p.address],
    ['Playing Role', label(p.playingRole)],
    ['Batting Style', label(p.battingStyle)],
    ['Bowling Style', label(p.bowlingStyle)],
    ['T-Shirt Size', p.tshirtSize],
  ];

  return (
    <>
      <main className="ms-page">
        <div className="container" style={{ maxWidth: 960 }}>
          {state?.justRegistered && (
            <Alert type="success">
              Registration submitted successfully! Your payment and approval are now pending. Please keep your registration ID safe.
            </Alert>
          )}
          <Alert type="error">{error}</Alert>
          {!data && !error && <Spinner label="Loading your registration..." />}

          {data && (
            <>
              <div className="ms-panel profile-head">
                <img className="profile-photo" src={p.photoUrl} alt={`Photograph of ${p.fullName}`} />
                <div>
                  <h1 className="profile-name">{p.fullName}</h1>
                  <div className="profile-id">Registration ID: <strong>{data.registrationNumber}</strong></div>
                  <div className="d-flex flex-wrap gap-2 mt-2">
                    <span>Registration: <Badge value={data.status} /></span>
                  </div>
                </div>
              </div>

              {data.status === 'REJECTED' && (
                <Alert type="error">
                  Your registration was rejected{data.rejectionReason ? `: ${data.rejectionReason}` : '.'} Please contact the organizers.
                </Alert>
              )}

              <div className="row g-3 my-1">
                <div className="col-md-4">
                  <div className="ms-panel stat-box"><small>Registration Fee</small><strong>₹{data.payment.amount}</strong></div>
                </div>
                <div className="col-md-4">
                  <div className="ms-panel stat-box"><small>Payment Status</small><Badge value={data.payment.status} /></div>
                </div>
                <div className="col-md-4">
                  <div className="ms-panel stat-box"><small>Auction Eligibility</small><Badge value={data.auctionEligibility} /></div>
                </div>
              </div>
              {data.payment.status !== 'PAID' && (
                <p className="ms-muted">
                  Payment is verified manually by the organizers. Your status will change to Paid once they confirm it.
                  Auction eligibility needs both an approved registration and a verified payment.
                </p>
              )}

              <div className="ms-panel">
                <h2 className="panel-title">Registration details</h2>
                <dl className="detail-list">
                  {rows.map(([k, val]) => (
                    <div key={k}><dt>{k}</dt><dd>{val}</dd></div>
                  ))}
                </dl>
                <p className="ms-muted mb-0">
                  Registration details cannot be edited here. To correct a mistake, please contact the organizers.
                </p>
              </div>

              <div className="text-center mt-3"><Link to="/players" className="ms-link">View registered players</Link></div>
            </>
          )}
        </div>
      </main>
      <Footer />
    </>
  );
}
