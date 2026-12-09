
import { useEffect, useMemo, useState } from 'react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import { Upload, ImagePlus, X } from 'lucide-react';
import { useAuth } from '../context/AuthContext.jsx';
import { useSettings } from '../context/useSettings.js';
import { parseError } from '../api/client.js';
import { Alert, Field, Select } from '../components/ui.jsx';
import {
  BATTING_STYLES,
  BOWLING_STYLES,
  PLAYING_ROLES,
  TSHIRT_SIZES
} from '../utils/constants.js';
import { validateFull, validatePhoto } from '../utils/validation.js';
import Footer from '../components/Footer.jsx';

const EMPTY = {
  fullName: '',
  mobile: '',
  dateOfBirth: '',
  email: '',
  address: '',
  city: '',
  tshirtSize: '',
  playingRole: '',
  battingStyle: '',
  bowlingStyle: '',
  password: '',
  confirmPassword: '',
  agreedToRules: false,
};

const validateReceipt = (file) => {
  if (!file) return 'Payment receipt screenshot is required';

  const validType = ['image/jpeg', 'image/png'].includes(file.type);
  const validName = /\.(jpe?g|png)$/i.test(file.name);

  if (!validType || !validName) {
    return 'Receipt must be a JPG, JPEG or PNG image';
  }

  if (file.size > 2 * 1024 * 1024) {
    return 'Receipt image must be 2 MB or smaller';
  }

  return null;
};

export default function Register() {
  const { state } = useLocation();
  const navigate = useNavigate();

  const { isLoggedIn, registerPlayer } = useAuth();
  const { settings } = useSettings();

  const [v, setV] = useState({ ...EMPTY, ...(state?.prefill || {}) });
  const [photo, setPhoto] = useState(null);
  const [paymentReceipt, setPaymentReceipt] = useState(null);

  const [errors, setErrors] = useState({});
  const [formError, setFormError] = useState('');
  const [busy, setBusy] = useState(false);

  const preview = useMemo(
    () => photo ? URL.createObjectURL(photo) : null,
    [photo]
  );

  const receiptPreview = useMemo(
    () => paymentReceipt ? URL.createObjectURL(paymentReceipt) : null,
    [paymentReceipt]
  );

  useEffect(() => {
    return () => {
      if (preview) URL.revokeObjectURL(preview);
      if (receiptPreview) URL.revokeObjectURL(receiptPreview);
    };
  }, [preview, receiptPreview]);

  if (isLoggedIn) {
    return <Navigate to="/dashboard" replace />;
  }

  const set = (k) => (e) => {
    const value =
      e.target.type === 'checkbox'
        ? e.target.checked
        : e.target.value;

    setV((p) => ({ ...p, [k]: value }));
    setErrors((p) => ({ ...p, [k]: undefined }));
  };

  const setSelect = (k) => (value) => {
    setV((p) => ({ ...p, [k]: value }));
    setErrors((p) => ({ ...p, [k]: undefined }));
  };

  const onPhoto = (e) => {
    const file = e.target.files?.[0] || null;

    setPhoto(file);

    setErrors((p) => ({
      ...p,
      photo: file ? validatePhoto(file) || undefined : undefined
    }));
  };

  const onReceipt = (e) => {
    const file = e.target.files?.[0] || null;

    setPaymentReceipt(file);

    setErrors((p) => ({
      ...p,
      paymentReceipt: file
        ? validateReceipt(file) || undefined
        : undefined
    }));
  };

  const removeReceipt = () => {
    setPaymentReceipt(null);
    setErrors((p) => ({
      ...p,
      paymentReceipt: undefined
    }));
  };

  const submit = async (e) => {
    e.preventDefault();
    setFormError('');

    const errs = validateFull(v, photo);

    const receiptError = validateReceipt(paymentReceipt);

    if (receiptError) {
      errs.paymentReceipt = receiptError;
    }

    setErrors(errs);

    if (Object.keys(errs).length) {
      setFormError('Please correct the highlighted fields.');
      window.scrollTo({ top: 0, behavior: 'smooth' });
      return;
    }

    setBusy(true);

    try {
      const data = {
        fullName: v.fullName.trim(),
        mobile: v.mobile.trim(),
        dateOfBirth: v.dateOfBirth,
        email: v.email.trim() || null,
        address: v.address.trim(),
        city: v.city.trim(),
        tshirtSize: v.tshirtSize,
        playingRole: v.playingRole,
        battingStyle: v.battingStyle,
        bowlingStyle: v.bowlingStyle,
        password: v.password,
        confirmPassword: v.confirmPassword,
        agreedToRules: v.agreedToRules,
      };

      await registerPlayer(data, photo, paymentReceipt);

      navigate('/dashboard', {
        replace: true,
        state: { justRegistered: true }
      });

    } catch (err) {
      const { message, fieldErrors } = parseError(err);

      setFormError(message);

      setErrors((p) => ({
        ...p,
        ...fieldErrors
      }));

      window.scrollTo({ top: 0, behavior: 'smooth' });

    } finally {
      setBusy(false);
    }
  };

  const inv = (k) => errors[k] ? 'invalid' : '';

  return (
    <>
      <main className="ms-page">
        <div className="container" style={{ maxWidth: 860 }}>
          <div className="light-card">

            <div className="light-head">
              <strong>PLAYER REGISTRATION</strong>
              <small>
                Registration fee: ₹{settings.registrationFee} per player.
                Fill all details carefully.
              </small>
            </div>

            <form
              className="light-body"
              onSubmit={submit}
              noValidate
            >

              {!settings.registrationOpen && (
                <Alert type="error">
                  Player registration is currently closed.
                </Alert>
              )}

              <Alert type="error">{formError}</Alert>

              <h3 className="form-section">Personal details</h3>

              <div className="row g-3">

                <div className="col-md-6">
                  <Field label="Full Name" required error={errors.fullName}>
                    <input
                      className={`ms-input ${inv('fullName')}`}
                      value={v.fullName}
                      onChange={set('fullName')}
                      placeholder="Enter your full name"
                      autoComplete="name"
                    />
                  </Field>
                </div>

                <div className="col-md-6">
                  <Field
                    label="Mobile Number"
                    required
                    error={errors.mobile}
                    hint="You will log in with this number."
                  >
                    <input
                      className={`ms-input ${inv('mobile')}`}
                      value={v.mobile}
                      onChange={set('mobile')}
                      placeholder="10-digit mobile number"
                      inputMode="numeric"
                      maxLength={10}
                      autoComplete="tel"
                    />
                  </Field>
                </div>

                <div className="col-md-6">
                  <Field label="Date of Birth" required error={errors.dateOfBirth}>
                    <input
                      className={`ms-input ${inv('dateOfBirth')}`}
                      type="date"
                      value={v.dateOfBirth}
                      onChange={set('dateOfBirth')}
                      max={new Date().toISOString().slice(0, 10)}
                    />
                  </Field>
                </div>

                <div className="col-md-6">
                  <Field label="Email Address (optional)" error={errors.email}>
                    <input
                      className={`ms-input ${inv('email')}`}
                      type="email"
                      value={v.email}
                      onChange={set('email')}
                      placeholder="Enter email id"
                      autoComplete="email"
                    />
                  </Field>
                </div>

                <div className="col-12">
                  <Field label="Complete Address" required error={errors.address}>
                    <textarea
                      className={`ms-input ${inv('address')}`}
                      rows={2}
                      maxLength={300}
                      value={v.address}
                      onChange={set('address')}
                      placeholder="Enter your full address"
                    />
                  </Field>
                </div>

                <div className="col-md-6">
                  <Field label="City" required error={errors.city}>
                    <input
                      className={`ms-input ${inv('city')}`}
                      value={v.city}
                      onChange={set('city')}
                      placeholder="Enter your city"
                    />
                  </Field>
                </div>

                <div className="col-md-6">
                  <Field label="T-Shirt Size" required error={errors.tshirtSize}>
                    <Select
                      value={v.tshirtSize}
                      onChange={setSelect('tshirtSize')}
                      options={TSHIRT_SIZES}
                      placeholder="Select T-Shirt Size"
                      invalid={!!errors.tshirtSize}
                    />
                  </Field>
                </div>

              </div>

              <h3 className="form-section">Cricket details</h3>

              <div className="row g-3">

                <div className="col-md-4">
                  <Field label="Playing Role" required error={errors.playingRole}>
                    <Select
                      value={v.playingRole}
                      onChange={setSelect('playingRole')}
                      options={PLAYING_ROLES}
                      placeholder="Select Playing Role"
                      invalid={!!errors.playingRole}
                    />
                  </Field>
                </div>

                <div className="col-md-4">
                  <Field label="Batting Style" required error={errors.battingStyle}>
                    <Select
                      value={v.battingStyle}
                      onChange={setSelect('battingStyle')}
                      options={BATTING_STYLES}
                      placeholder="Select Batting Style"
                      invalid={!!errors.battingStyle}
                    />
                  </Field>
                </div>

                <div className="col-md-4">
                  <Field label="Bowling Style" required error={errors.bowlingStyle}>
                    <Select
                      value={v.bowlingStyle}
                      onChange={setSelect('bowlingStyle')}
                      options={BOWLING_STYLES}
                      placeholder="Select Bowling Style"
                      invalid={!!errors.bowlingStyle}
                    />
                  </Field>
                </div>

              </div>

              <h3 className="form-section">Profile photograph</h3>

              <Field
                label="Profile Photograph"
                required
                error={errors.photo}
                hint="JPG, JPEG or PNG. Maximum 2 MB."
              >
                <div className="photo-row">
                  <div className="photo-preview">
                    {preview
                      ? <img src={preview} alt="Profile preview" />
                      : <Upload size={22} />
                    }
                  </div>

                  <input
                    type="file"
                    className={`ms-input ${inv('photo')}`}
                    accept=".jpg,.jpeg,.png,image/jpeg,image/png"
                    onChange={onPhoto}
                  />
                </div>
              </Field>

              <h3 className="form-section">Tournament Payment Details</h3>

              <div
                className="p-3 mt-3"
                style={{
                  border: '1px solid #dce3eb',
                  borderRadius: '12px',
                  background: '#f8fafc',
                  color: '#172033'
                }}
              >

                <h2 className="mb-3" style={{ color: '#d99b00' }}>
                  ₹{settings.registrationFee}
                </h2>

                {settings.receiverName && (
                  <p>
                    <strong>Receiver Name:</strong> {settings.receiverName}
                  </p>
                )}

                {settings.upiId && (
                  <div className="mb-3">
                    <strong>UPI ID:</strong> {settings.upiId}

                    <button
                      type="button"
                      className="btn btn-sm btn-outline-primary ms-2"
                      onClick={() => navigator.clipboard.writeText(settings.upiId)}
                    >
                      Copy UPI ID
                    </button>
                  </div>
                )}

                {settings.qrImageUrl && (
                  <div className="text-center mt-3">
                    <p><strong>Scan this QR code to pay</strong></p>

                    <img
                      src={settings.qrImageUrl}
                      alt="Tournament UPI Payment QR Code"
                      style={{
                        width: '220px',
                        maxWidth: '100%',
                        height: 'auto',
                        border: '1px solid #ddd',
                        borderRadius: '8px',
                        padding: '8px',
                        background: '#fff'
                      }}
                    />
                  </div>
                )}

                {!settings.upiId && !settings.receiverName && !settings.qrImageUrl && (
                  <p>
                    Payment details have not been added yet.
                    Please contact the organizers.
                  </p>
                )}

                <small className="d-block mt-3">
                  Pay the registration fee using the UPI ID or QR code.
                  Upload your payment screenshot below.
                  The organizers will verify your payment.
                </small>

              </div>

              <h3 className="form-section">Upload payment receipt</h3>

              <Field
                label="Payment Screenshot"
                required
                error={errors.paymentReceipt}
                hint="Upload your successful payment screenshot. JPG, JPEG or PNG. Maximum 2 MB."
              >

                <div
                  className="p-3 mt-2"
                  style={{
                    border: '1px dashed #9ca3af',
                    borderRadius: '12px',
                    background: '#f8fafc'
                  }}
                >

                  {receiptPreview ? (
                    <div className="text-center">

                      <img
                        src={receiptPreview}
                        alt="Payment receipt preview"
                        style={{
                          maxWidth: '100%',
                          maxHeight: '260px',
                          borderRadius: '8px',
                          objectFit: 'contain'
                        }}
                      />

                      <p className="mt-2 mb-2">
                        <strong>{paymentReceipt.name}</strong>
                      </p>

                      <button
                        type="button"
                        className="btn btn-sm btn-outline-danger"
                        onClick={removeReceipt}
                      >
                        <X size={15} /> Remove receipt
                      </button>

                    </div>
                  ) : (
                    <label
                      className="d-flex flex-column align-items-center text-center p-3"
                      style={{ cursor: 'pointer' }}
                    >
                      <ImagePlus size={36} />

                      <strong className="mt-2">
                        Choose Payment Screenshot
                      </strong>

                      <small className="text-muted mt-1">
                        Click to select your payment receipt
                      </small>

                      <input
                        type="file"
                        hidden
                        accept=".jpg,.jpeg,.png,image/jpeg,image/png"
                        onChange={onReceipt}
                      />
                    </label>
                  )}

                </div>

              </Field>

              <h3 className="form-section">Create your login</h3>

              <div className="row g-3">

                <div className="col-md-6">
                  <Field
                    label="Password"
                    required
                    error={errors.password}
                    hint="At least 8 characters."
                  >
                    <input
                      className={`ms-input ${inv('password')}`}
                      type="password"
                      value={v.password}
                      onChange={set('password')}
                      autoComplete="new-password"
                    />
                  </Field>
                </div>

                <div className="col-md-6">
                  <Field
                    label="Confirm Password"
                    required
                    error={errors.confirmPassword}
                  >
                    <input
                      className={`ms-input ${inv('confirmPassword')}`}
                      type="password"
                      value={v.confirmPassword}
                      onChange={set('confirmPassword')}
                      autoComplete="new-password"
                    />
                  </Field>
                </div>

              </div>

              <div className="ms-check">
                <input
                  id="agree"
                  type="checkbox"
                  checked={v.agreedToRules}
                  onChange={set('agreedToRules')}
                />

                <label htmlFor="agree">
                  I have read and agree to the{' '}
                  <Link to="/rules" target="_blank" rel="noreferrer">
                    Tournament Rules
                  </Link>.
                </label>
              </div>

              {errors.agreedToRules && (
                <div className="ms-error">{errors.agreedToRules}</div>
              )}

              <button
                type="submit"
                className="reg-submit wide"
                disabled={busy || !settings.registrationOpen}
              >
                {busy ? 'SUBMITTING...' : 'SUBMIT REGISTRATION'}
              </button>

              <p className="ms-hint mt-3 mb-0">
                Already registered? <Link to="/login">Log in</Link>.
                Payment status stays Pending until the organizers verify your payment.
              </p>

            </form>
          </div>
        </div>
      </main>

      <Footer />
    </>
  );
}
