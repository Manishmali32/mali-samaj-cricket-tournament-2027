
import { useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { PlayerApi, parseError } from '../api/client.js';
import { Alert, Badge, Spinner } from '../components/ui.jsx';
import {
  label,
  TSHIRT_SIZES,
  PLAYING_ROLES,
  BATTING_STYLES,
  BOWLING_STYLES,
} from '../utils/constants.js';
import Footer from '../components/Footer.jsx';

const emptyForm = {
  fullName: '',
  dateOfBirth: '',
  email: '',
  address: '',
  city: '',
  tshirtSize: '',
  playingRole: '',
  battingStyle: '',
  bowlingStyle: '',
};

export default function Dashboard() {
  const { state } = useLocation();

  const [data, setData] = useState(null);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [editing, setEditing] = useState(false);
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState(emptyForm);
  const [photo, setPhoto] = useState(null);

  useEffect(() => {
    PlayerApi.myRegistration()
      .then(setData)
      .catch((e) => setError(parseError(e).message));
  }, []);

  const p = data?.player;

  const startEditing = () => {
    setForm({
      fullName: p.fullName || '',
      dateOfBirth: p.dateOfBirth || '',
      email: p.email || '',
      address: p.address || '',
      city: p.city || '',
      tshirtSize: p.tshirtSize || '',
      playingRole: p.playingRole || '',
      battingStyle: p.battingStyle || '',
      bowlingStyle: p.bowlingStyle || '',
    });

    setPhoto(null);
    setError('');
    setSuccess('');
    setEditing(true);
  };

  const cancelEditing = () => {
    setEditing(false);
    setPhoto(null);
    setError('');
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((previous) => ({
      ...previous,
      [name]: value,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    setError('');
    setSuccess('');
    setSaving(true);

    try {
      const updatedPlayer = await PlayerApi.updateMyProfile(form, photo);

      setData((previous) => ({
        ...previous,
        player: updatedPlayer,
      }));

      setEditing(false);
      setPhoto(null);
      setSuccess('Your details have been updated successfully.');
    } catch (err) {
      setError(parseError(err).message);
    } finally {
      setSaving(false);
    }
  };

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

  const renderSelect = (name, title, options) => (
    <div className="col-md-6 mb-3">
      <label className="form-label">{title}</label>
      <select
        className="form-select"
        name={name}
        value={form[name]}
        onChange={handleChange}
        required
      >
        <option value="">Select {title}</option>
        {options.map((option) => (
          <option key={option.value} value={option.value}>
            {option.label}
          </option>
        ))}
      </select>
    </div>
  );

  return (
    <>
      <main className="ms-page">
        <div className="container" style={{ maxWidth: 960 }}>
          {state?.justRegistered && (
            <Alert type="success">
              Registration submitted successfully! Your payment and approval
              are now pending. Please keep your registration ID safe.
            </Alert>
          )}

          <Alert type="error">{error}</Alert>
          {success && <Alert type="success">{success}</Alert>}

          {!data && !error && (
            <Spinner label="Loading your registration..." />
          )}

          {data && (
            <>
              <div className="ms-panel profile-head">
                <img
                  className="profile-photo"
                  src={p.photoUrl}
                  alt={`Photograph of ${p.fullName}`}
                />

                <div>
                  <h1 className="profile-name">{p.fullName}</h1>

                  <div className="profile-id">
                    Registration ID:{' '}
                    <strong>{data.registrationNumber}</strong>
                  </div>

                  <div className="d-flex flex-wrap gap-2 mt-2">
                    <span>
                      Registration: <Badge value={data.status} />
                    </span>
                  </div>
                </div>
              </div>

              {data.status === 'REJECTED' && (
                <Alert type="error">
                  Your registration was rejected
                  {data.rejectionReason
                    ? `: ${data.rejectionReason}`
                    : '.'}{' '}
                  Please contact the organizers.
                </Alert>
              )}

              <div className="row g-3 my-1">
                <div className="col-md-4">
                  <div className="ms-panel stat-box">
                    <small>Registration Fee</small>
                    <strong>₹{data.payment.amount}</strong>
                  </div>
                </div>

                <div className="col-md-4">
                  <div className="ms-panel stat-box">
                    <small>Payment Status</small>
                    <Badge value={data.payment.status} />
                  </div>
                </div>

                <div className="col-md-4">
                  <div className="ms-panel stat-box">
                    <small>Auction Eligibility</small>
                    <Badge value={data.auctionEligibility} />
                  </div>
                </div>
              </div>

              {data.payment.status !== 'PAID' && (
                <p className="ms-muted">
                  Payment is verified manually by the organizers. Your status
                  will change to Paid once they confirm it. Auction eligibility
                  needs both an approved registration and a verified payment.
                </p>
              )}

              <div className="ms-panel">
                <div className="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
                  <h2 className="panel-title mb-0">
                    {editing ? 'Edit My Details' : 'Registration details'}
                  </h2>

                  {!editing && (
                    <button
                      type="button"
                      className="btn btn-primary"
                      onClick={startEditing}
                    >
                      Edit My Details
                    </button>
                  )}
                </div>

                {editing ? (
                  <form onSubmit={handleSubmit}>
                    <div className="row">
                      <div className="col-md-6 mb-3">
                        <label className="form-label">Full Name</label>
                        <input
                          className="form-control"
                          name="fullName"
                          value={form.fullName}
                          onChange={handleChange}
                          required
                          minLength={2}
                          maxLength={100}
                        />
                      </div>

                      <div className="col-md-6 mb-3">
                        <label className="form-label">Date of Birth</label>
                        <input
                          type="date"
                          className="form-control"
                          name="dateOfBirth"
                          value={form.dateOfBirth}
                          onChange={handleChange}
                          max={new Date().toISOString().split('T')[0]}
                          required
                        />
                      </div>

                      <div className="col-md-6 mb-3">
                        <label className="form-label">Email</label>
                        <input
                          type="email"
                          className="form-control"
                          name="email"
                          value={form.email}
                          onChange={handleChange}
                          maxLength={150}
                        />
                      </div>

                      <div className="col-md-6 mb-3">
                        <label className="form-label">Mobile Number</label>
                        <input
                          className="form-control"
                          value={p.mobile}
                          disabled
                        />
                        <small className="text-muted">
                          Mobile number cannot be changed.
                        </small>
                      </div>

                      <div className="col-md-6 mb-3">
                        <label className="form-label">City</label>
                        <input
                          className="form-control"
                          name="city"
                          value={form.city}
                          onChange={handleChange}
                          required
                          maxLength={100}
                        />
                      </div>

                      <div className="col-md-6 mb-3">
                        <label className="form-label">Address</label>
                        <input
                          className="form-control"
                          name="address"
                          value={form.address}
                          onChange={handleChange}
                          required
                          maxLength={300}
                        />
                      </div>

                      {renderSelect('tshirtSize', 'T-shirt Size', TSHIRT_SIZES)}
                      {renderSelect('playingRole', 'Playing Role', PLAYING_ROLES)}
                      {renderSelect('battingStyle', 'Batting Style', BATTING_STYLES)}
                      {renderSelect('bowlingStyle', 'Bowling Style', BOWLING_STYLES)}

                      <div className="col-12 mb-3">
                        <label className="form-label">
                          Change Profile Photo (optional)
                        </label>
                        <input
                          type="file"
                          className="form-control"
                          accept="image/*"
                          onChange={(e) =>
                            setPhoto(e.target.files?.[0] || null)
                          }
                        />
                        <small className="text-muted">
                          Leave empty to keep your current photo.
                        </small>
                      </div>
                    </div>

                    <div className="d-flex gap-2 flex-wrap">
                      <button
                        type="submit"
                        className="btn btn-primary"
                        disabled={saving}
                      >
                        {saving ? 'Saving...' : 'Save Changes'}
                      </button>

                      <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={cancelEditing}
                        disabled={saving}
                      >
                        Cancel
                      </button>
                    </div>
                  </form>
                ) : (
                  <>
                    <dl className="detail-list">
                      {rows.map(([key, value]) => (
                        <div key={key}>
                          <dt>{key}</dt>
                          <dd>{value}</dd>
                        </div>
                      ))}
                    </dl>

                    <p className="ms-muted mb-0">
                      You can edit your personal details using the Edit My
                      Details button. Your registration and payment status
                      will not change.
                    </p>
                  </>
                )}
              </div>

              <div className="text-center mt-3">
                <Link to="/players" className="ms-link">
                  View registered players
                </Link>
              </div>
            </>
          )}
        </div>
      </main>

      <Footer />
    </>
  );
}
