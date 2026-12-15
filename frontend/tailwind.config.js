/** Tailwind compilé en local (plus de CDN). Thème = identité "atelier" d'ExpressLog.
 *  Les templates historiques utilisent les noms indigo/slate/amber/etc. : on les REMAPPE vers la palette
 *  du projet pour que toute classe existante (ou ajoutée plus tard) reste dans l'identité. */
const neutral = { 50:'#F4F6F1',100:'#ECEFE7',200:'#DDE2D5',300:'#BFC7B7',400:'#7D887A',500:'#5B6759',600:'#465145',700:'#343D33',800:'#232B24',900:'#151D18',950:'#0C120F' };
// Vert de tapis de coupe : couleur primaire (actions, grands aplats)
const mat = { 50:'#E8F1EC',100:'#D0E3DA',200:'#A6C9B8',300:'#78AB93',400:'#4B8B70',500:'#2C6F55',600:'#1F5944',700:'#174535',800:'#11352A',900:'#0C271E',950:'#071812' };
// Jaune de mètre-ruban : seul accent vif
const tape = { 50:'#FFF8DC',100:'#FDEEAE',200:'#F9E07C',300:'#F4D04F',400:'#EFC22E',500:'#E2AE14',600:'#9A6F08',700:'#7C5A09',800:'#594108',900:'#3A2A06' };
// Vert feuille : succès uniquement (volontairement distinct du vert de tapis)
const leaf = { 50:'#EDF6E3',100:'#D6EBC0',200:'#B3D98A',300:'#8DC25A',400:'#6BAA35',500:'#55952A',600:'#3F7D1E',700:'#2F6217',800:'#234B12',900:'#18340C' };
// Rouge d'épingle : erreurs, retards, incidents
const pin = { 50:'#FCEBE6',100:'#F8D2C8',200:'#F1A998',300:'#E8806A',400:'#DD5F46',500:'#CF4A31',600:'#B53A24',700:'#8F2D1C',800:'#6B2216',900:'#4A170F' };
// Bleu denim : information
const denim = { 50:'#E8EFF6',100:'#D0DFEC',200:'#A5C0DA',300:'#7AA1C8',400:'#5483B3',500:'#3B6A9B',600:'#2E5882',700:'#254669',800:'#1B344E',900:'#122436' };

module.exports = {
  content: [
    '../src/main/resources/templates/**/*.html',
    '../src/main/resources/static/assets/js/**/*.js',
  ],
  safelist: ['in', 'rv-scroll', 'is-open', 'is-active', 'is-busy', 'hidden'],
  theme: {
    fontFamily: {
      sans: ['"Archivo Variable"', 'Archivo', 'system-ui', '-apple-system', 'Segoe UI', 'sans-serif'],
    },
    fontSize: {
      xs: ['0.8125rem', '1.15rem'], sm: ['0.9rem', '1.4rem'], base: ['1rem', '1.55rem'], lg: ['1.125rem', '1.6rem'],
      xl: ['1.3rem', '1.7rem'], '2xl': ['1.65rem', '1.9rem'], '3xl': ['2.1rem', '2.25rem'], '4xl': ['2.7rem', '2.75rem'],
      '5xl': ['3.4rem', '3.3rem'], '6xl': ['4.2rem', '4rem'],
    },
    borderRadius: { none:'0', sm:'3px', DEFAULT:'4px', md:'4px', lg:'4px', xl:'4px', '2xl':'6px', '3xl':'8px', full:'9999px' },
    // Rien ne flotte au repos : seules les couches réellement superposées (menus, dialogues) ont une ombre.
    boxShadow: { none:'none', sm:'none', DEFAULT:'none', md:'none', lg:'none', xl:'none', '2xl':'0 24px 48px -24px rgba(12,18,15,.45)', inner:'none' },
    colors: {
      transparent: 'transparent', current: 'currentColor',
      white: '#FCFDFA', black: '#0C120F',
      slate: neutral, gray: neutral, zinc: neutral, neutral, stone: neutral,
      indigo: mat, violet: mat, purple: mat, fuchsia: mat, teal: mat, mat,
      amber: tape, yellow: tape, orange: tape, tape,
      emerald: leaf, green: leaf, lime: leaf, leaf,
      rose: pin, red: pin, pink: pin, pin,
      blue: denim, sky: denim, cyan: denim, denim,
      ink: '#15201B', paper: '#E9ECE4', sheet: '#F6F7F2', chalk: '#DDE2D5',
    },
    extend: {
      transitionDuration: { DEFAULT: '180ms' },
      transitionTimingFunction: {
        DEFAULT: 'cubic-bezier(0.23, 1, 0.32, 1)',
        out: 'cubic-bezier(0.23, 1, 0.32, 1)',
        'in-out-strong': 'cubic-bezier(0.77, 0, 0.175, 1)',
        drawer: 'cubic-bezier(0.32, 0.72, 0, 1)',
      },
    },
  },
  plugins: [],
};
