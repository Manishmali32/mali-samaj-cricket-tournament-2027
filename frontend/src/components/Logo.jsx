/** Crisp SVG version of the tournament crest (shield with cricket ball and bats). */
export default function Logo({ className = '' }) {
  return (
    <svg className={className} viewBox="0 0 76 80" role="img" aria-label="Mali Samaj Cricket Tournament 2027">
      <defs>
        <linearGradient id="lg-gold" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0" stopColor="#ffd75a" />
          <stop offset="1" stopColor="#d9930b" />
        </linearGradient>
        <radialGradient id="lg-ball" cx="35%" cy="30%" r="75%">
          <stop offset="0" stopColor="#ef5a3f" />
          <stop offset="1" stopColor="#a3200f" />
        </radialGradient>
      </defs>
      {/* crossed bats */}
      <line x1="19" y1="4" x2="33" y2="21" stroke="#e0b46a" strokeWidth="3.4" strokeLinecap="round" />
      <line x1="27" y1="3" x2="37" y2="21" stroke="#c99a52" strokeWidth="3" strokeLinecap="round" />
      {/* ball */}
      <circle cx="44" cy="12" r="8.2" fill="url(#lg-ball)" />
      <path d="M38.5 7.5c3.2 2.2 3.4 7.4.4 10.2M49.5 6.3c-2.6 2.6-2.5 7.8.6 10.4" fill="none" stroke="#f6d9c8" strokeWidth=".8" strokeDasharray="1.2 1.2" />
      {/* shield */}
      <path d="M38 19 70 27v22c0 14-14.5 24.5-32 30C20.500 73.500 6 63 6 49V27z" fill="#06182c" stroke="url(#lg-gold)" strokeWidth="2.6" strokeLinejoin="round" />
      <path d="M38 23.500 65.500 30v19c0 11.500-12.500 20.500-27.500 25.500C23 69.500 10.500 60.500 10.500 49V30z" fill="none" stroke="#d9a21b" strokeOpacity=".45" strokeWidth=".8" />
      <text x="38" y="41" textAnchor="middle" fontFamily="'Barlow Condensed', sans-serif" fontWeight="800" fontSize="15" fill="#ffffff" textLength="48" lengthAdjust="spacingAndGlyphs">MALI SAMAJ</text>
      <text x="38" y="50" textAnchor="middle" fontFamily="'Barlow Condensed', sans-serif" fontWeight="700" fontSize="7" fill="#f3d37a" textLength="46" lengthAdjust="spacingAndGlyphs">CRICKET TOURNAMENT</text>
      <text x="38" y="60.500" textAnchor="middle" fontFamily="'Barlow Condensed', sans-serif" fontWeight="800" fontSize="9" fill="#ffffff">2027</text>
      <circle cx="38" cy="67" r="2.700" fill="url(#lg-gold)" />
    </svg>
  );
}
