
import { useCallback, useEffect, useState } from 'react';
import { Download, Search, X } from 'lucide-react';
import { AdminApi, parseError } from '../api/client.js';
import { clearSettingsCache } from '../context/useSettings.js';
import { Alert, Badge, Empty, Spinner } from '../components/ui.jsx';
import { Pager } from './Players.jsx';
import {
  ELIGIBILITIES, PAYMENT_STATUSES, PLAYING_ROLES, REG_STATUSES, TSHIRT_SIZES, label,
} from '../utils/constants.js';
import Footer from '../components/Footer.jsx';

const PAGE_SIZE = 15;

export default function Admin() {
  const [stats, setStats] = useState(null);
  const [statsError, setStatsError] = useState('');
  const [filters, setFilters] = useState({ search: '', role: '', tshirtSize: '', status: '' });
  const [debouncedSearch, setDebouncedSearch] = useState('');
  const [page, setPage] = useState(0);
  const [list, setList] = useState(null);
  const [listError, setListError] = useState('');
  const [loading, setLoading] = useState(true);
  const [selected, setSelected] = useState(null);
  const [exporting, setExporting] = useState(false);

  const loadStats = useCallback(() => {
    AdminApi.dashboard()
      .then((s) => {
        setStats(s);
        setStatsError('');
      })
      .catch((e) => setStatsError(parseError(e).message));
  }, []);

  useEffect(loadStats, [loadStats]);

  useEffect(() => {
    const t = setTimeout(() => {
      setDebouncedSearch(filters.search.trim());
      setPage(0);
    }, 400);

    return () => clearTimeout(t);
  }, [filters.search]);

  const query = {
    search: debouncedSearch || undefined,
    role: filters.role || undefined,
    tshirtSize: filters.tshirtSize || undefined,
    status: filters.status || undefined,
  };

  const queryKey = JSON.stringify(query);

  const loadList = useCallback(() => {
    setLoading(true);

    AdminApi.players({ ...JSON.parse(queryKey), page, size: PAGE_SIZE })
      .then((d) => {
        setList(d);
        setListError('');
      })
      .catch((e) => setListError(parseError(e).message))
      .finally(() => setLoading(false));
  }, [queryKey, page]);

  useEffect(loadList, [loadList]);

  const setFilter = (k) => (e) => {
    setFilters((f) => ({ ...f, [k]: e.target.value }));

    if (k !== 'search') {
      setPage(0);
    }
  };

  const onUpdated = (updated) => {
    setSelected(updated);

    setList((l) => l && {
      ...l,
      content: l.content.map((r) =>
        r.registrationId === updated.registrationId ? updated : r
      ),
    });

    loadStats();
  };

  const exportExcel = async () => {
    setExporting(true);

    try {
      const blob = await AdminApi.exportExcel(query);
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');

      a.href = url;
      a.download = 'mali-samaj-players-2027.xlsx';

      document.body.appendChild(a);
      a.click();
      a.remove();

      URL.revokeObjectURL(url);
    } catch (e) {
      setListError(parseError(e).message);
    } finally {
      setExporting(false);
    }
  };

  return (
    <>
      <main className="ms-page">
        <div className="container">
          <h1 className="page-title">Admin Dashboard</h1>

          <Alert type="error">{statsError}</Alert>

          {!stats && !statsError && <Spinner />}

          {stats && (
            <>
              <div className="row g-3">
                <Stat title="Total registered" value={stats.totalPlayers} />
                <Stat title="Pending registrations" value={stats.pendingRegistrations} />
                <Stat title="Approved registrations" value={stats.approvedRegistrations} />
                <Stat title="Payments verified" value={stats.paidPlayers} />
              </div>

              <div className="row g-3 mt-1">
                <div className="col-lg-6">
                  <div className="ms-panel h-100">
                    <h2 className="panel-title">T-shirt size distribution</h2>
                    <Distribution data={stats.tshirtDistribution} />
                  </div>
                </div>

                <div className="col-lg-6">
                  <SettingsPanel onSaved={loadStats} />
                </div>
              </div>
            </>
          )}

          <div className="ms-panel mt-3">
            <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
              <h2 className="panel-title m-0">Players</h2>

              <button
                type="button"
                className="btn-ms-gold"
                onClick={exportExcel}
                disabled={exporting}
              >
                <Download size={14} />
                {exporting ? 'Exporting...' : 'Export to Excel'}
              </button>
            </div>

            <div className="filters">
              <div className="search-box">
                <Search size={16} />

                <input
                  value={filters.search}
                  onChange={setFilter('search')}
                  placeholder="Search by name or mobile number"
                  aria-label="Search"
                />
              </div>

              <select
                className="ms-input dark"
                value={filters.role}
                onChange={setFilter('role')}
                aria-label="Filter by role"
              >
                <option value="">All roles</option>
                {PLAYING_ROLES.map((r) => (
                  <option key={r.value} value={r.value}>{r.label}</option>
                ))}
              </select>

              <select
                className="ms-input dark"
                value={filters.tshirtSize}
                onChange={setFilter('tshirtSize')}
                aria-label="Filter by T-shirt size"
              >
                <option value="">All sizes</option>
                {TSHIRT_SIZES.map((s) => (
                  <option key={s.value} value={s.value}>{s.label}</option>
                ))}
              </select>

              <select
                className="ms-input dark"
                value={filters.status}
                onChange={setFilter('status')}
                aria-label="Filter by status"
              >
                <option value="">All statuses</option>
                {REG_STATUSES.map((s) => (
                  <option key={s} value={s}>{label(s)}</option>
                ))}
              </select>
            </div>

            <Alert type="error">{listError}</Alert>

            {loading && !list && <Spinner />}

            {list && list.content.length === 0 && (
              <Empty title="No players match" />
            )}

            {list && list.content.length > 0 && (
              <div
                className="table-responsive"
                style={{ opacity: loading ? 0.6 : 1 }}
              >
                <table className="ms-table">
                  <thead>
                    <tr>
                      <th></th>
                      <th>Reg. ID</th>
                      <th>Name</th>
                      <th>Mobile</th>
                      <th>Role</th>
                      <th>Size</th>
                      <th>Registration</th>
                      <th>Payment</th>
                      <th>Eligibility</th>
                      <th></th>
                    </tr>
                  </thead>

                  <tbody>
                    {list.content.map((r) => (
                      <tr key={r.registrationId}>
                        <td>
                          <img
                            className="thumb"
                            src={r.photoUrl}
                            alt=""
                            loading="lazy"
                          />
                        </td>

                        <td>{r.registrationNumber}</td>
                        <td>{r.fullName}</td>
                        <td>{r.mobile}</td>
                        <td>{label(r.playingRole)}</td>
                        <td>{r.tshirtSize}</td>
                        <td><Badge value={r.registrationStatus} /></td>
                        <td><Badge value={r.paymentStatus} /></td>
                        <td><Badge value={r.auctionEligibility} /></td>

                        <td>
                          <button
                            type="button"
                            className="btn-ms-outline sm"
                            onClick={() => setSelected(r)}
                          >
                            Manage
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}

            {list && (
              <Pager
                page={list.page}
                totalPages={list.totalPages}
                total={list.totalElements}
                onChange={setPage}
              />
            )}
          </div>
        </div>
      </main>

      {selected && (
        <PlayerDialog
          player={selected}
          onClose={() => setSelected(null)}
          onUpdated={onUpdated}
        />
      )}

      <Footer />
    </>
  );
}

function Stat({ title, value }) {
  return (
    <div className="col-6 col-lg-3">
      <div className="ms-panel stat-box">
        <small>{title}</small>
        <strong>{value}</strong>
      </div>
    </div>
  );
}

function Distribution({ data }) {
  const entries = Object.entries(data || {});
  const max = Math.max(1, ...entries.map(([, n]) => n));

  return (
    <div className="dist">
      {entries.map(([size, n]) => (
        <div className="dist-row" key={size}>
          <span>{size}</span>
          <div className="dist-bar">
            <i style={{ width: `${(n / max) * 100}%` }} />
          </div>
          <strong>{n}</strong>
        </div>
      ))}
    </div>
  );
}

function SettingsPanel({ onSaved }) {
  const [s, setS] = useState(null);
  const [error, setError] = useState('');
  const [ok, setOk] = useState('');
  const [busy, setBusy] = useState(false);
  const [qrBusy, setQrBusy] = useState(false);

  useEffect(() => {
    AdminApi.settings()
      .then(setS)
      .catch((e) => setError(parseError(e).message));
  }, []);

  if (!s) {
    return (
      <div className="ms-panel h-100">
        {error ? <Alert type="error">{error}</Alert> : <Spinner />}
      </div>
    );
  }

  const uploadQr = async (e) => {
    const file = e.target.files?.[0];

    if (!file) return;

    setError('');
    setOk('');
    setQrBusy(true);

    try {
      const result = await AdminApi.uploadPaymentQr(file);

      setS((current) => ({
        ...current,
        qrImageUrl: result.url,
      }));

      setOk('QR image uploaded. Click Save settings to save it.');
    } catch (err) {
      setError(parseError(err).message);
    } finally {
      setQrBusy(false);
      e.target.value = '';
    }
  };

  const save = async (e) => {
    e.preventDefault();

    setError('');
    setOk('');
    setBusy(true);

    try {
      const saved = await AdminApi.saveSettings({
        tournamentDate: s.tournamentDate,
        tournamentLocation: s.tournamentLocation,
        registrationOpen: s.registrationOpen,
        rules: s.rules,
        upiId: s.upiId || '',
        receiverName: s.receiverName || '',
        qrImageUrl: s.qrImageUrl || '',
      });

      setS(saved);
      clearSettingsCache();
      setOk('Settings saved successfully.');
      onSaved?.();
    } catch (err) {
      const { message, fieldErrors } = parseError(err);
      setError(Object.values(fieldErrors)[0] || message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <form className="ms-panel h-100" onSubmit={save}>
      <h2 className="panel-title">Tournament settings</h2>

      <Alert type="error">{error}</Alert>
      <Alert type="success">{ok}</Alert>

      <label className="dark-label">Tournament date</label>
      <input
        className="ms-input dark mb-2"
        value={s.tournamentDate || ''}
        onChange={(e) =>
          setS({ ...s, tournamentDate: e.target.value })
        }
        maxLength={100}
      />

      <label className="dark-label">Location</label>
      <input
        className="ms-input dark mb-2"
        value={s.tournamentLocation || ''}
        onChange={(e) =>
          setS({ ...s, tournamentLocation: e.target.value })
        }
        maxLength={150}
      />

      <label className="dark-label">Rules (one per line)</label>
      <textarea
        className="ms-input dark mb-2"
        rows={4}
        value={s.rules || ''}
        onChange={(e) =>
          setS({ ...s, rules: e.target.value })
        }
        maxLength={5000}
      />

      <hr />

      <h3 className="panel-title">Tournament payment details</h3>

      <label className="dark-label">UPI ID</label>
      <input
        className="ms-input dark mb-2"
        placeholder="example@upi"
        value={s.upiId || ''}
        onChange={(e) =>
          setS({ ...s, upiId: e.target.value })
        }
        maxLength={100}
      />

      <label className="dark-label">Receiver name</label>
      <input
        className="ms-input dark mb-2"
        placeholder="Name of the person receiving payment"
        value={s.receiverName || ''}
        onChange={(e) =>
          setS({ ...s, receiverName: e.target.value })
        }
        maxLength={150}
      />

      <label className="dark-label">UPI QR code</label>
      <input
        type="file"
        className="ms-input dark mb-2"
        accept="image/*"
        onChange={uploadQr}
        disabled={qrBusy}
      />

      {qrBusy && (
        <p className="ms-muted small">Uploading QR image...</p>
      )}

      {s.qrImageUrl && (
        <div className="mb-3">
          <p className="dark-label">Current QR preview</p>

          <img
            src={s.qrImageUrl}
            alt="Tournament payment QR code"
            style={{
              width: '180px',
              maxWidth: '100%',
              background: '#fff',
              padding: '8px',
              borderRadius: '8px',
            }}
          />
        </div>
      )}

      <hr />

      <div className="form-check form-switch my-2">
        <input
          className="form-check-input"
          type="checkbox"
          role="switch"
          id="regOpen"
          checked={s.registrationOpen}
          onChange={(e) =>
            setS({ ...s, registrationOpen: e.target.checked })
          }
        />

        <label className="form-check-label" htmlFor="regOpen">
          Player registration is{' '}
          <strong>{s.registrationOpen ? 'OPEN' : 'CLOSED'}</strong>
        </label>
      </div>

      <button
        type="submit"
        className="btn-ms-gold"
        disabled={busy || qrBusy}
      >
        {busy ? 'Saving...' : 'Save settings'}
      </button>
    </form>
  );
}

function PlayerDialog({ player: p, onClose, onUpdated }) {
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [reason, setReason] = useState('');
  const [payStatus, setPayStatus] = useState(p.paymentStatus);

  useEffect(() => {
    const onKey = (e) => e.key === 'Escape' && onClose();

    window.addEventListener('keydown', onKey);

    return () => window.removeEventListener('keydown', onKey);
  }, [onClose]);

  useEffect(() => {
    setPayStatus(p.paymentStatus);
  }, [p.paymentStatus]);

  const run = async (fn) => {
    setError('');
    setBusy(true);

    try {
      onUpdated(await fn());
    } catch (e) {
      const { message, fieldErrors } = parseError(e);
      setError(Object.values(fieldErrors)[0] || message);
    } finally {
      setBusy(false);
    }
  };

  const canBeEligible =
    p.registrationStatus === 'APPROVED' && p.paymentStatus === 'PAID';

  const details = [
    ['Registration ID', p.registrationNumber],
    ['Mobile', p.mobile],
    ['Date of birth', p.dateOfBirth],
    ['Email', p.email || '-'],
    ['City', p.city],
    ['Address', p.address],
    ['Playing role', label(p.playingRole)],
    ['Batting', label(p.battingStyle)],
    ['Bowling', label(p.bowlingStyle)],
    ['T-shirt size', p.tshirtSize],
    ['Fee', `₹${p.paymentAmount}`],
  ];

  return (
    <div
      className="dialog-backdrop"
      onMouseDown={(e) =>
        e.target === e.currentTarget && onClose()
      }
    >
      <div
        className="dialog"
        role="dialog"
        aria-modal="true"
        aria-label={`Manage ${p.fullName}`}
      >
        <button
          type="button"
          className="dialog-close"
          onClick={onClose}
          aria-label="Close"
        >
          <X size={20} />
        </button>

        <div className="dialog-head">
          <img
            src={p.photoUrl}
            alt={`Photograph of ${p.fullName}`}
          />

          <div>
            <h2>{p.fullName}</h2>

            <div className="d-flex flex-wrap gap-2 mt-1">
              <Badge value={p.registrationStatus} />
              <Badge value={p.paymentStatus} />
              <Badge value={p.auctionEligibility} />
            </div>
          </div>
        </div>

        <Alert type="error">{error}</Alert>

        <dl className="detail-list">
          {details.map(([k, v]) => (
            <div key={k}>
              <dt>{k}</dt>
              <dd>{v}</dd>
            </div>
          ))}
        </dl>

        {p.rejectionReason && (
          <p className="ms-muted">
            Rejection reason: {p.rejectionReason}
          </p>
        )}

        {/* PAYMENT RECEIPT SCREENSHOT */}
        <h3 className="dialog-sub">Payment receipt screenshot</h3>

        {p.paymentProofUrl ? (
          <div className="mb-3">
            <p className="ms-muted small">
              Receipt uploaded by {p.fullName}. Verify the payment in your UPI or bank account before approving.
            </p>

            <a
              href={p.paymentProofUrl}
              target="_blank"
              rel="noopener noreferrer"
              aria-label="Open full payment receipt"
            >
              <img
                src={p.paymentProofUrl}
                alt={`Payment receipt uploaded by ${p.fullName}`}
                style={{
                  display: 'block',
                  width: '100%',
                  maxWidth: '520px',
                  maxHeight: '420px',
                  objectFit: 'contain',
                  objectPosition: 'left center',
                  borderRadius: '10px',
                  border: '1px solid #555',
                  padding: '6px',
                  background: '#fff',
                  cursor: 'zoom-in',
                }}
              />
            </a>

            <a
              href={p.paymentProofUrl}
              target="_blank"
              rel="noopener noreferrer"
              className="small d-inline-block mt-2"
            >
              Open full receipt in new tab
            </a>
          </div>
        ) : (
          <p className="text-warning small mb-3">
            No payment receipt has been uploaded for this player.
          </p>
        )}

        <h3 className="dialog-sub">Registration decision</h3>

        <div className="d-flex flex-wrap gap-2 align-items-center">
          <button
            type="button"
            className="btn-ms-gold"
            disabled={busy || p.registrationStatus === 'APPROVED'}
            onClick={() =>
              run(() => AdminApi.approve(p.registrationId))
            }
          >
            Approve
          </button>

          <input
            className="ms-input dark flex-grow-1"
            style={{ minWidth: 160, width: 'auto' }}
            placeholder="Reason (optional)"
            value={reason}
            maxLength={300}
            onChange={(e) => setReason(e.target.value)}
          />

          <button
            type="button"
            className="btn-ms-danger"
            disabled={busy || p.registrationStatus === 'REJECTED'}
            onClick={() =>
              run(() => AdminApi.reject(p.registrationId, reason))
            }
          >
            Reject
          </button>
        </div>

        <h3 className="dialog-sub">Payment verification</h3>

        <p className="ms-muted small mb-2">
          Check the actual payment in the receiving UPI or bank account
          before marking it as Paid. A payment screenshot alone does
          not confirm that the money has been received.
        </p>

        <div className="d-flex flex-wrap gap-2">
          <select
            className="ms-input dark"
            style={{ width: 'auto' }}
            value={payStatus}
            onChange={(e) => setPayStatus(e.target.value)}
            aria-label="Payment status"
          >
            {PAYMENT_STATUSES.map((s) => (
              <option key={s} value={s}>
                {label(s)}
              </option>
            ))}
          </select>

          <button
            type="button"
            className="btn-ms-gold"
            disabled={busy || payStatus === p.paymentStatus}
            onClick={() =>
              run(() => AdminApi.payment(p.paymentId, payStatus, ''))
            }
          >
            Update payment
          </button>
        </div>

        <h3 className="dialog-sub">Auction eligibility</h3>

        {!canBeEligible && (
          <p className="ms-muted small mb-2">
            Can be set to Eligible only after the registration is
            Approved and the payment is Paid.
          </p>
        )}

        <div className="d-flex flex-wrap gap-2">
          {ELIGIBILITIES.map((el) => (
            <button
              key={el}
              type="button"
              className={
                p.auctionEligibility === el
                  ? 'btn-ms-gold'
                  : 'btn-ms-outline'
              }
              disabled={
                busy ||
                p.auctionEligibility === el ||
                (el === 'ELIGIBLE' && !canBeEligible)
              }
              onClick={() =>
                run(() => AdminApi.eligibility(p.registrationId, el))
              }
            >
              {label(el)}
            </button>
          ))}
        </div>
      </div>
    </div>
  );
}
