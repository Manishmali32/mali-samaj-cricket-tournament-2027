// Edit this file to change the contact details shown in the footer.
// Leave a value empty ('') to hide it. Nothing is shown until you fill it in.
export const SITE = {
  contactPhone: '',
  contactEmail: '',
  contactNote: 'Contact details will be announced by the organizers.',
};

// Used only when the backend cannot be reached (so the homepage still renders).
export const DEFAULT_SETTINGS = {
  tournamentDate: '15 - 25 JAN 2027',
  tournamentLocation: 'PUNE, MAHARASHTRA',
  registrationOpen: true,
  registrationFee: 300,
  rules: [
    'Registration is mandatory for every player who wishes to take part.',
    'Each player must provide accurate and truthful information.',
    'The registration fee is ₹300 per player.',
    'Players must follow tournament discipline and respect organizers, umpires and fellow players.',
    'Auction eligibility depends on registration approval and verified payment.',
    'The tournament organizers have the final decision on eligibility.',
  ].join('\n'),
};
