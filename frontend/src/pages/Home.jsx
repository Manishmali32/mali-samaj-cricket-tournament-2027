import { useEffect, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import {
  ArrowRight, CalendarDays, Calendar, HandHeart, Megaphone, MapPin, ShieldHalf, Shirt, Star, Trophy, User, Users, Phone,
} from 'lucide-react';
import portrait from '../assets/portrait.jpg';
import heroRight from '../assets/hero-right.jpg';
import { useSettings } from '../context/useSettings.js';
import { BATTING_STYLES, BOWLING_STYLES, PLAYING_ROLES, TSHIRT_SIZES } from '../utils/constants.js';
import { validateBasics } from '../utils/validation.js';
import Footer from '../components/Footer.jsx';

const WHY_JOIN = [
  { icon: Users, fill: true, title: 'SAMAJ EKTA', text: 'Bring our community together through sports.' },
  { icon: Star, fill: true, title: 'TALENT PLATFORM', text: 'Showcase your talent in front of selectors and get recognition.' },
  { icon: ShieldHalf, fill: true, title: 'FAIR PLAY', text: 'Transparent rules, honest competition and equal respect.' },
  { icon: HandHeart, fill: false, title: 'PRIDE & RESPECT', text: 'Play for pride, win respect and make samaj proud.' },
];

export default function Home() {
  const { settings } = useSettings();
  const { hash } = useLocation();

  // "ABOUT TOURNAMENT" / "CONTACT US" links point to #about / #contact
  useEffect(() => {
    if (!hash) return;
    const el = document.getElementById(hash.slice(1));
    if (el) setTimeout(() => el.scrollIntoView({ behavior: 'smooth', block: 'start' }), 50);
  }, [hash]);

  return (
    <>
      <main className="home">
        <section className="hero">
          <img className="hero-right-img" src={heroRight} alt="" aria-hidden="true" />
          <div className="hero-shade" aria-hidden="true" />

          <div className="hero-portrait">
            <img src={portrait} alt="Mahatma Jyotiba Phule" />
            <div className="portrait-caption">
              <span className="pc-script">Mahatma</span>
              <span className="pc-name">JYOTIBA PHULE</span>
              <span className="pc-sub">MAHAN SHIKSHAK | SAMAJ SUDHARAK | VISIONARY</span>
            </div>
          </div>

          <div className="hero-center">
            <div className="tagline">
              <i className="dash" />
              <span lang="mr">“ शिका, संघटित व्हा, संघर्ष करा ”</span>
              <i className="dash" />
            </div>
            <h1 className="hero-title">
              <span className="t-mali">MALI SAMAJ</span>
              <span className="t-cricket">CRICKET TOURNAMENT</span>
              <span className="t-year"><i className="dash" />2027<i className="dash" /></span>
            </h1>
            <div className="motto">
              EK SAMAJ... EK UDDESHYA...{' '}<b>EK VIJAY!</b>
            </div>
          </div>

          <div className="infobar" id="about">
            <div className="ib-item">
              <CalendarDays className="ib-ic" strokeWidth={1.6} />
              <div><small>TOURNAMENT DATES</small><strong>{settings.tournamentDate}</strong></div>
            </div>
            <div className="ib-item">
              <MapPin className="ib-ic" strokeWidth={1.6} />
              <div><small>LOCATION</small><strong>{settings.tournamentLocation}</strong></div>
            </div>
            <div className="ib-item">
              <span className="ib-rupee" aria-hidden="true">₹</span>
              <div><small>REGISTRATION FEE</small><strong>₹{settings.registrationFee} ONLY</strong></div>
            </div>
            <div className="ib-item">
              <Trophy className="ib-ic" strokeWidth={1.6} />
              <div><small>AUCTION BASED</small><strong>FAIR &amp; TRANSPARENT</strong></div>
            </div>
          </div>
        </section>

        <section className="home-cols">
          <div className="col-left">
            <div className="panel why">
              <h2>WHY JOIN MALI SAMAJ TOURNAMENT?</h2>
              <div className="why-grid">
                {WHY_JOIN.map(({ icon: Icon, fill, title, text }) => (
                  <div className="why-tile" key={title}>
                    <Icon className="why-ic" fill={fill ? 'currentColor' : 'none'} strokeWidth={fill ? 1.2 : 2} />
                    <strong>{title}</strong>
                    <p>{text}</p>
                  </div>
                ))}
              </div>
            </div>

            <div className="panel announce">
              <h2><Megaphone className="ann-ic" fill="currentColor" strokeWidth={1.4} /> IMPORTANT ANNOUNCEMENT</h2>
              <p>All players must register before registration closes. Registration fee: ₹{settings.registrationFee} per player.</p>
              <p>After registration and successful payment verification, approved players become eligible for the tournament auction.</p>
            </div>
          </div>

          <div className="col-right">
            <HomeRegisterCard open={settings.registrationOpen} />
          </div>
        </section>
      </main>
      <Footer />
    </>
  );
}

const EMPTY = {
  fullName: '', mobile: '', dateOfBirth: '', email: '', address: '', city: '',
  tshirtSize: '', playingRole: '', battingStyle: '', bowlingStyle: '',
};

/** Compact form from the design. "Proceed" carries the values to the full registration page. */
function HomeRegisterCard({ open }) {
  const [v, setV] = useState(EMPTY);
  const [errors, setErrors] = useState({});
  const navigate = useNavigate();

  const set = (k) => (e) => {
    setV((p) => ({ ...p, [k]: e.target.value }));
    setErrors((p) => ({ ...p, [k]: undefined }));
  };

  const submit = (e) => {
    e.preventDefault();
    const errs = validateBasics(v);
    setErrors(errs);
    if (Object.keys(errs).length === 0) navigate('/register', { state: { prefill: v } });
  };

  const Err = ({ k }) => (errors[k] ? <span className="hf-err">{errors[k]}</span> : null);
  const cls = (k) => (errors[k] ? 'invalid' : '');

  return (
    <form className="reg-card" onSubmit={submit} noValidate>
      <div className="reg-head">
        <User className="reg-head-ic" strokeWidth={1.6} />
        <div>
          <strong>PLAYER REGISTRATION</strong>
          <small>Fill all details carefully</small>
        </div>
      </div>

      <div className="reg-body">
        <label className="hf">
          <span>Full Name <b>*</b></span>
          <input className={cls('fullName')} value={v.fullName} onChange={set('fullName')} placeholder="Enter your full name" autoComplete="name" />
          <Err k="fullName" />
        </label>
        <label className="hf">
          <span>Mobile Number <b>*</b></span>
          <div className="hf-icon">
            <Phone size={10} />
            <input className={cls('mobile')} value={v.mobile} onChange={set('mobile')} placeholder="Enter mobile number" inputMode="numeric" maxLength={10} autoComplete="tel" />
          </div>
          <Err k="mobile" />
        </label>
        <label className="hf">
          <span>Date of Birth <b>*</b></span>
          <div className="hf-icon right">
            <input className={cls('dateOfBirth')} type="date" value={v.dateOfBirth} onChange={set('dateOfBirth')} aria-label="Date of birth" />
            <Calendar size={10} />
          </div>
          <Err k="dateOfBirth" />
        </label>
        <label className="hf">
          <span>Email ID</span>
          <input className={cls('email')} type="email" value={v.email} onChange={set('email')} placeholder="Enter email id" autoComplete="email" />
          <Err k="email" />
        </label>
        <label className="hf">
          <span>Address <b>*</b></span>
          <input className={cls('address')} value={v.address} onChange={set('address')} placeholder="Enter your full address" autoComplete="street-address" />
          <Err k="address" />
        </label>
        <label className="hf">
          <span>City <b>*</b></span>
          <input className={cls('city')} value={v.city} onChange={set('city')} placeholder="Enter your city" autoComplete="address-level2" />
          <Err k="city" />
        </label>
        <label className="hf">
          <span>T-Shirt Size <b>*</b></span>
          <div className="hf-icon">
            <Shirt size={10} />
            <select className={`${cls('tshirtSize')} ${v.tshirtSize ? '' : 'ph'}`} value={v.tshirtSize} onChange={set('tshirtSize')}>
              <option value="">Select T-Shirt Size</option>
              {TSHIRT_SIZES.map((o) => <option key={o.value} value={o.value}>{o.label}</option>)}
            </select>
          </div>
          <Err k="tshirtSize" />
        </label>
        <label className="hf">
          <span>Playing Role <b>*</b></span>
          <select className={`${cls('playingRole')} ${v.playingRole ? '' : 'ph'}`} value={v.playingRole} onChange={set('playingRole')}>
            <option value="">Select Playing Role</option>
            {PLAYING_ROLES.map((o) => <option key={o.value} value={o.value}>{o.label}</option>)}
          </select>
          <Err k="playingRole" />
        </label>
        <label className="hf">
          <span>Batting Style</span>
          <select className={v.battingStyle ? '' : 'ph'} value={v.battingStyle} onChange={set('battingStyle')}>
            <option value="">Select Batting Style</option>
            {BATTING_STYLES.map((o) => <option key={o.value} value={o.value}>{o.label}</option>)}
          </select>
        </label>
        <label className="hf">
          <span>Bowling Style</span>
          <select className={v.bowlingStyle ? '' : 'ph'} value={v.bowlingStyle} onChange={set('bowlingStyle')}>
            <option value="">Select Bowling Style</option>
            {BOWLING_STYLES.map((o) => <option key={o.value} value={o.value}>{o.label}</option>)}
          </select>
        </label>

        <p className="reg-note">
          {open
            ? 'Photograph, password and rules agreement are completed on the next step.'
            : 'Player registration is currently closed.'}
        </p>

        <button type="submit" className="reg-submit" disabled={!open}>
          PROCEED <ArrowRight size={14} />
        </button>
      </div>
    </form>
  );
}
