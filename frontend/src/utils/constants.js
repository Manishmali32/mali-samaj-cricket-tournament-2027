// value = what the backend expects, label = what the player sees.
export const TSHIRT_SIZES = ['S', 'M', 'L', 'XL', 'XXL', 'XXXL'].map((s) => ({ value: s, label: s }));

export const PLAYING_ROLES = [
  { value: 'BATSMAN', label: 'Batsman' },
  { value: 'BOWLER', label: 'Bowler' },
  { value: 'ALL_ROUNDER', label: 'All-rounder' },
  { value: 'WICKETKEEPER', label: 'Wicketkeeper' },
];

export const BATTING_STYLES = [
  { value: 'RIGHT_HANDED', label: 'Right Handed' },
  { value: 'LEFT_HANDED', label: 'Left Handed' },
];

export const BOWLING_STYLES = [
  { value: 'RIGHT_ARM_FAST', label: 'Right Arm Fast' },
  { value: 'RIGHT_ARM_MEDIUM', label: 'Right Arm Medium' },
  { value: 'RIGHT_ARM_SPIN', label: 'Right Arm Spin' },
  { value: 'LEFT_ARM_FAST', label: 'Left Arm Fast' },
  { value: 'LEFT_ARM_MEDIUM', label: 'Left Arm Medium' },
  { value: 'LEFT_ARM_SPIN', label: 'Left Arm Spin' },
  { value: 'NONE', label: 'None' },
];

export const REG_STATUSES = ['PENDING', 'APPROVED', 'REJECTED'];
export const PAYMENT_STATUSES = ['PENDING', 'PAID', 'FAILED'];
export const ELIGIBILITIES = ['PENDING', 'ELIGIBLE', 'NOT_ELIGIBLE'];

const ALL = [...PLAYING_ROLES, ...BATTING_STYLES, ...BOWLING_STYLES];

/** BOWLING value -> nice text. Falls back to a prettified version of the raw value. */
export function label(value) {
  if (!value) return '-';
  const hit = ALL.find((o) => o.value === value);
  if (hit) return hit.label;
  return value.charAt(0) + value.slice(1).toLowerCase().replace(/_/g, ' ');
}

export const MAX_PHOTO_BYTES = 2 * 1024 * 1024;
