/*  ExpressLog : motion & interactions
 *  - Aucune dépendance. Tout est amélioration progressive : sans ce script, la page reste complète et lisible.
 *  - Ne touche jamais aux formulaires, noms de champs, liens ni aux données rendues par Thymeleaf
 *    (seuls l'apparence des états et le texte des énumérations [data-enum] sont retouchés).
 *  - Mouvement : transform/opacity uniquement, courbes fortes (ease-out), < 300 ms pour l'interface,
 *    plus long seulement pour les moments de mise en scène. prefers-reduced-motion respecté.
 */
(() => {
  'use strict';
  const d = document;
  const root = d.documentElement;
  const reduce = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  root.classList.add('js');

  /* ---------- 0. chemin de base (si l'appli est servie sous un context-path) ---------- */
  let base = '/';
  const cssLink = d.querySelector('link[href*="assets/css/app.css"]');
  if (cssLink) {
    base = new URL(cssLink.href, location.href).pathname.replace(/assets\/css\/app\.css.*$/, '');
    if (base !== '/') {
      d.querySelectorAll('use[href^="/assets/"]').forEach((u) => u.setAttribute('href', base + u.getAttribute('href').slice(1)));
    }
  }
  /** Fabrique une icône du sprite (pour les pages qui créent du DOM dynamiquement). */
  const icon = (name, extra = '') =>
    `<svg class="ic ic-${name} ${extra}" aria-hidden="true"><use href="${base}assets/icons.svg#${name}"/></svg>`;
  window.ExpressLog = { icon };

  /* ---------- 1. ruban : lien actif, curseur de couture, menu mobile ---------- */
  const tape = d.querySelector('.tape');
  if (tape) {
    const nav = tape.querySelector('.tape-nav');
    const cursor = tape.querySelector('.tape-cursor');
    const burger = tape.querySelector('.burger');
    const links = [...nav.querySelectorAll('a:not(.tape-out)')];
    const active = nav.querySelector('a.is-active');
    if (active) active.setAttribute('aria-current', 'page');

    const place = (a, instant = false) => {
      if (!cursor || !a || getComputedStyle(cursor).display === 'none') return;
      if (instant) cursor.style.transition = 'none';
      cursor.style.width = `${a.offsetWidth - 24}px`;
      cursor.style.transform = `translateX(${a.offsetLeft + 12}px)`;
      cursor.classList.add('on');
      if (instant) { void cursor.offsetWidth; cursor.style.transition = ''; }
    };
    const rest = () => (active ? place(active) : cursor && cursor.classList.remove('on'));

    if (cursor && active) {
      // à l'arrivée, le fil se coud sous la page courante
      const intro = () => {
        if (getComputedStyle(cursor).display === 'none') return;
        cursor.style.transition = 'none';
        cursor.style.width = '0px';
        cursor.style.transform = `translateX(${active.offsetLeft + 12}px)`;
        void cursor.offsetWidth;
        cursor.style.transition = '';
        cursor.classList.add('on');
        requestAnimationFrame(() => place(active));
      };
      (d.fonts && d.fonts.ready ? d.fonts.ready : Promise.resolve()).then(() => (reduce ? place(active, true) : intro()));
    }
    links.forEach((a) => {
      a.addEventListener('pointerenter', (e) => { if (e.pointerType === 'mouse') place(a); });
      a.addEventListener('focus', () => place(a));
    });
    nav.addEventListener('pointerleave', rest);
    nav.addEventListener('focusout', (e) => { if (!nav.contains(e.relatedTarget)) rest(); });
    window.addEventListener('resize', () => place(active || null, true));

    if (burger) {
      const setOpen = (open) => {
        tape.classList.toggle('is-open', open);
        burger.setAttribute('aria-expanded', String(open));
        burger.setAttribute('aria-label', open ? 'Fermer le menu' : 'Ouvrir le menu');
      };
      burger.addEventListener('click', () => setOpen(!tape.classList.contains('is-open')));
      d.addEventListener('keydown', (e) => { if (e.key === 'Escape') setOpen(false); });
      d.addEventListener('click', (e) => { if (!tape.contains(e.target)) setOpen(false); });
    }
  }

  /* ---------- 2. énumérations backend : texte lisible + ton de l'étiquette ---------- */
  const LABELS = {
    CREEE: 'Créée', ASSIGNEE: 'Assignée', PRISE_EN_CHARGE: 'Prise en charge', EN_TRANSIT: 'En transit', LIVREE: 'Livrée',
    ANNULEE: 'Annulée', ECHEC_LIVRAISON: 'Échec de livraison', RETOURNEE: 'Retournée', EN_PRODUCTION: 'En production',
    EN_CONTROLE_QUALITE: 'En contrôle qualité', PRETE_LIVRAISON: 'Prête à livrer', PROPOSEE: 'Proposée', CONFIRMEE: 'Confirmée',
    REFUSEE: 'Refusée', DISPONIBLE: 'Disponible', EN_LIVRAISON: 'En livraison', INDISPONIBLE: 'Indisponible', PAUSE: 'En pause',
    OUVERT: 'Ouvert', EN_COURS: 'En cours', RESOLU: 'Résolu', FERME: 'Fermé', NON_DEMARREE: 'Non démarrée', TERMINEE: 'Terminée',
    BLOQUEE: 'Bloquée', CLIENT_ABSENT: 'Client absent', ADRESSE_INCORRECTE: 'Adresse incorrecte', COLIS_ENDOMMAGE: 'Colis endommagé',
    VEHICULE_EN_PANNE: 'Véhicule en panne', REFUS_CLIENT: 'Refus du client', BASSE: 'Basse', NORMALE: 'Normale', HAUTE: 'Haute',
    URGENTE: 'Urgente', TRES_URGENTE: 'Très urgente', CONFORME: 'Conforme', NON_CONFORME: 'Non conforme', VELO: 'Vélo', MOTO: 'Moto',
    VOITURE: 'Voiture', CAMIONNETTE: 'Camionnette', CAMION: 'Camion', COUPE: 'Coupe', COUTURE: 'Couture', FINITION: 'Finition',
    ADMIN: 'Administrateur', RESPONSABLE_PRODUCTION: 'Resp. production', OPERATEUR: 'Opérateur', CONTROLEUR_QUALITE: 'Contrôleur qualité',
    RESPONSABLE_LIVRAISON: 'Resp. livraison', COMMERCIAL: 'Commercial', CLIENT: 'Client', LIVREUR: 'Livreur',
  };
  const TONES = {
    ok: ['LIVREE', 'TERMINEE', 'RESOLU', 'FERME', 'CONFIRMEE', 'CONFORME', 'DISPONIBLE', 'PRETE_LIVRAISON'],
    bad: ['ANNULEE', 'ECHEC_LIVRAISON', 'RETOURNEE', 'REFUSEE', 'NON_CONFORME', 'BLOQUEE', 'INDISPONIBLE', 'OUVERT', 'URGENTE', 'TRES_URGENTE'],
    info: ['EN_COURS', 'EN_TRANSIT', 'EN_PRODUCTION', 'EN_CONTROLE_QUALITE', 'EN_LIVRAISON', 'PRISE_EN_CHARGE', 'ASSIGNEE'],
    warn: ['PROPOSEE', 'PAUSE', 'HAUTE', 'CLIENT_ABSENT', 'ADRESSE_INCORRECTE', 'COLIS_ENDOMMAGE', 'VEHICULE_EN_PANNE', 'REFUS_CLIENT'],
  };
  d.querySelectorAll('[data-enum]').forEach((el) => {
    if (el.childElementCount) return;
    const raw = el.textContent.trim();
    if (!/^[A-Z][A-Z0-9_]*$/.test(raw)) return;
    el.dataset.raw = raw;
    el.textContent = LABELS[raw] || (raw.charAt(0) + raw.slice(1).toLowerCase().replace(/_/g, ' '));
    if (el.classList.contains('tag')) {
      const tone = Object.keys(TONES).find((t) => TONES[t].includes(raw));
      if (tone) el.dataset.tone = tone;
      else if (LABELS[raw]) delete el.dataset.tone; // valeur connue sans gravité : neutre
      if (raw === 'EN_COURS' || raw === 'EN_TRANSIT' || raw === 'EN_LIVRAISON' || raw === 'EN_PRODUCTION') el.classList.add('live');
    }
  });

  /* ---------- 3. chiffres clés : comptage à l'entrée ---------- */
  const parseNum = (txt) => {
    const m = txt.trim().match(/^([^\d-]*?)(-?\d{1,3}(?:[\u202f\u00a0 ]\d{3})*(?:[.,]\d+)?|-?\d+(?:[.,]\d+)?)(\D*)$/);
    if (!m) return null;
    const grouped = /[\u202f\u00a0 ]/.test(m[2]);
    const sep = (m[2].match(/[.,](\d+)$/) || [])[0];
    const dec = sep ? sep.length - 1 : 0;
    const decChar = sep ? sep[0] : '.';
    const val = parseFloat(m[2].replace(/[\u202f\u00a0 ]/g, '').replace(',', '.'));
    if (!isFinite(val)) return null;
    return { pre: m[1], suf: m[3], val, dec, decChar, grouped };
  };
  const fmt = (p, v) => {
    let s = v.toFixed(p.dec).replace('.', p.decChar);
    if (p.grouped) s = s.replace(/\B(?=(\d{3})+(?!\d)(?:[.,]|$))/g, '\u202f');
    return p.pre + s + p.suf;
  };
  const countUp = (el) => {
    if (reduce || el.dataset.counted) return;
    const original = el.textContent;
    const p = parseNum(original);
    if (!p || p.val === 0 || Math.abs(p.val) > 1e9) return;
    el.dataset.counted = '1';
    const t0 = performance.now();
    const dur = 900;
    const step = (t) => {
      const k = Math.min(1, (t - t0) / dur);
      const e = 1 - Math.pow(1 - k, 4);
      el.textContent = k < 1 ? fmt(p, p.val * e) : original;
      if (k < 1) requestAnimationFrame(step);
    };
    requestAnimationFrame(step);
  };

  /* ---------- 4. entrée des blocs : tableaux, chiffres, route ---------- */
  const enter = (scope) => {
    scope.querySelectorAll('table').forEach((t) => {
      if (t.dataset.rows) return;
      t.dataset.rows = '1';
      [...t.querySelectorAll('tbody tr')].slice(0, 14).forEach((tr, i) => tr.style.setProperty('--r', i));
      t.parentElement && t.parentElement.classList.add('rows-in');
    });
    scope.querySelectorAll('.num').forEach(countUp);
    if (scope.classList && scope.classList.contains('num')) countUp(scope);
  };

  const main = d.querySelector('main');
  if (main) {
    const vh = window.innerHeight;
    const later = [];
    [...main.children].forEach((el) => {
      if (el.getBoundingClientRect().top > vh * 0.9) later.push(el); else enter(el);
    });
    if (later.length && 'IntersectionObserver' in window && !reduce) {
      const io = new IntersectionObserver((entries) => {
        entries.forEach((en) => {
          if (!en.isIntersecting) return;
          en.target.classList.add('in');
          enter(en.target);
          io.unobserve(en.target);
        });
      }, { rootMargin: '0px 0px -8% 0px', threshold: 0.05 });
      later.forEach((el) => { el.classList.add('rv-scroll'); io.observe(el); });
    } else {
      later.forEach(enter);
    }
  }

  /* ---------- 5. suivi de livraison : la route cousue ---------- */
  const STAGE = { CREEE: 0, ASSIGNEE: 0.5, PRISE_EN_CHARGE: 1, EN_TRANSIT: 2, LIVREE: 3 };
  d.querySelectorAll('.route').forEach((r) => {
    const status = (r.dataset.status || '').trim();
    const stage = status in STAGE ? STAGE[status] : 0;
    const track = r.querySelector('.route__track');
    const stops = [...r.querySelectorAll('.stop')];
    stops.forEach((s, i) => {
      s.classList.toggle('is-done', i < Math.floor(stage) || (stage === 3 && i === 3));
      s.classList.toggle('is-now', i === Math.floor(stage) && stage !== 3);
    });
    if (!(status in STAGE)) {
      r.classList.add('is-stopped');
      const note = r.querySelector('.route__stopped');
      if (note) { note.hidden = false; const b = note.querySelector('b'); if (b) b.textContent = LABELS[status] || status; }
    }
    const set = () => {
      r.style.setProperty('--p', `${(stage / 3) * 100}%`);
      r.style.setProperty('--px', `${(stage / 3) * track.offsetWidth}px`);
    };
    set();
    window.addEventListener('resize', set);
    if (stage === 3) { const u = r.querySelector('.route__truck use'); if (u) u.setAttribute('href', `${base}assets/icons.svg#house-line`); }
    setTimeout(() => r.classList.add('is-in'), reduce ? 0 : 350);
  });

  /* ---------- 7. champ mot de passe : afficher / masquer ---------- */
  d.querySelectorAll('[data-toggle-pw]').forEach((b) => {
    b.addEventListener('click', () => {
      const input = d.getElementById(b.dataset.togglePw);
      if (!input) return;
      const show = input.type === 'password';
      input.type = show ? 'text' : 'password';
      b.setAttribute('aria-pressed', String(show));
      b.setAttribute('aria-label', show ? 'Masquer le mot de passe' : 'Afficher le mot de passe');
      const use = b.querySelector('use');
      if (use) use.setAttribute('href', `${base}assets/icons.svg#${show ? 'eye-slash' : 'eye'}`);
    });
  });

  /* ---------- 6. envoi de formulaire : état « en couture » (visuel uniquement) ---------- */
  d.addEventListener('submit', (e) => {
    if (e.defaultPrevented) return;
    const form = e.target;
    const btn = e.submitter || form.querySelector('[type="submit"]');
    if (!btn || !btn.classList) return;
    btn.classList.add('is-busy');
    btn.setAttribute('aria-busy', 'true');
  });
  window.addEventListener('pageshow', (e) => {
    if (e.persisted) d.querySelectorAll('.is-busy').forEach((b) => { b.classList.remove('is-busy'); b.removeAttribute('aria-busy'); });
  });
})();
