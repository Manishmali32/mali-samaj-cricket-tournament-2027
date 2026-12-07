import { MAX_PHOTO_BYTES } from './constants.js';

const MOBILE = /^[6-9]\d{9}$/;
const EMAIL = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;

/** Fields shared by the homepage mini form and the full registration form. */
export function validateBasics(v) {
  const e = {};
  if (!v.fullName?.trim()) e.fullName = 'Full name is required';
  else if (v.fullName.trim().length < 2) e.fullName = 'Full name is too short';
  if (!v.mobile?.trim()) e.mobile = 'Mobile number is required';
  else if (!MOBILE.test(v.mobile.trim())) e.mobile = 'Enter a valid 10-digit mobile number';
  if (!v.dateOfBirth) e.dateOfBirth = 'Date of birth is required';
  else if (new Date(v.dateOfBirth) >= new Date()) e.dateOfBirth = 'Date of birth must be in the past';
  if (v.email?.trim() && !EMAIL.test(v.email.trim())) e.email = 'Enter a valid email address';
  if (!v.address?.trim()) e.address = 'Address is required';
  if (!v.city?.trim()) e.city = 'City is required';
  if (!v.tshirtSize) e.tshirtSize = 'Select a T-shirt size';
  if (!v.playingRole) e.playingRole = 'Select a playing role';
  return e;
}

export function validatePhoto(file) {
  if (!file) return 'Profile photograph is required';
  const okType = ['image/jpeg', 'image/png'].includes(file.type);
  const okName = /\.(jpe?g|png)$/i.test(file.name);
  if (!okType || !okName) return 'Photograph must be a JPG, JPEG or PNG file';
  if (file.size > MAX_PHOTO_BYTES) return 'Photograph must be 2 MB or smaller';
  return null;
}

export function validateFull(v, photo) {
  const e = validateBasics(v);
  if (!v.battingStyle) e.battingStyle = 'Select a batting style';
  if (!v.bowlingStyle) e.bowlingStyle = 'Select a bowling style';
  const photoError = validatePhoto(photo);
  if (photoError) e.photo = photoError;
  if (!v.password) e.password = 'Password is required';
  else if (v.password.length < 8) e.password = 'Password must be at least 8 characters';
  if (!v.confirmPassword) e.confirmPassword = 'Please confirm your password';
  else if (v.password !== v.confirmPassword) e.confirmPassword = 'Passwords do not match';
  if (!v.agreedToRules) e.agreedToRules = 'You must agree to the tournament rules';
  return e;
}
