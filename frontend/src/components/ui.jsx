import { AlertCircle, CheckCircle2, Loader2 } from 'lucide-react';

export function Spinner({ label = 'Loading...' }) {
  return (
    <div className="ms-spinner" role="status">
      <Loader2 className="ms-spin" size={28} />
      <span>{label}</span>
    </div>
  );
}

export function Alert({ type = 'error', children }) {
  if (!children) return null;
  const Icon = type === 'success' ? CheckCircle2 : AlertCircle;
  return (
    <div className={`ms-alert ms-alert-${type}`} role={type === 'error' ? 'alert' : 'status'}>
      <Icon size={18} />
      <div>{children}</div>
    </div>
  );
}

export function Empty({ title, children }) {
  return (
    <div className="ms-empty">
      <strong>{title}</strong>
      {children && <p>{children}</p>}
    </div>
  );
}

export function Badge({ value }) {
  const cls = {
    PENDING: 'warn', APPROVED: 'good', PAID: 'good', ELIGIBLE: 'good',
    REJECTED: 'bad', FAILED: 'bad', NOT_ELIGIBLE: 'bad',
  }[value] || 'warn';
  const text = value ? value.charAt(0) + value.slice(1).toLowerCase().replace(/_/g, ' ') : '-';
  return <span className={`ms-badge ms-badge-${cls}`}>{text}</span>;
}

/** Light-theme form field used on the registration pages. */
export function Field({ label, required, error, hint, children }) {
  return (
    <div className="ms-field">
      <label className="ms-label">
        {label} {required && <span className="req">*</span>}
      </label>
      {children}
      {hint && !error && <div className="ms-hint">{hint}</div>}
      {error && <div className="ms-error">{error}</div>}
    </div>
  );
}

export function Select({ value, onChange, options, placeholder, invalid, ...rest }) {
  return (
    <select
      className={`ms-input ms-select ${invalid ? 'invalid' : ''} ${value ? '' : 'placeholder'}`}
      value={value}
      onChange={(e) => onChange(e.target.value)}
      {...rest}
    >
      <option value="">{placeholder}</option>
      {options.map((o) => (
        <option key={o.value} value={o.value}>{o.label}</option>
      ))}
    </select>
  );
}
