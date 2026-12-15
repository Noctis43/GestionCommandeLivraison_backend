// Génère static/assets/icons.svg (sprite Phosphor "duotone") à partir de icon-map.json
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const here = path.dirname(fileURLToPath(import.meta.url));
const map = JSON.parse(fs.readFileSync(path.join(here, 'icon-map.json'), 'utf8'));
const dir = path.join(here, '..', 'node_modules', '@phosphor-icons', 'core', 'assets', 'duotone');
const names = [...new Set([...Object.values(map.fa), ...map.extra])].sort();

const missing = [];
const symbols = [];
for (const n of names) {
  const file = path.join(dir, `${n}-duotone.svg`);
  if (!fs.existsSync(file)) { missing.push(n); continue; }
  const svg = fs.readFileSync(file, 'utf8');
  const inner = svg.replace(/^[\s\S]*?<svg[^>]*>/, '').replace(/<\/svg>\s*$/, '')
    .replace(/<rect[^>]*fill="none"[^>]*\/?>(<\/rect>)?/g, '').trim();
  symbols.push(`<symbol id="${n}" viewBox="0 0 256 256">${inner}</symbol>`);
}
if (missing.length) { console.error('Icônes Phosphor introuvables :', missing.join(', ')); process.exit(1); }

const out = path.join(here, '..', '..', 'src', 'main', 'resources', 'static', 'assets', 'icons.svg');
fs.mkdirSync(path.dirname(out), { recursive: true });
fs.writeFileSync(out, `<svg xmlns="http://www.w3.org/2000/svg" fill="currentColor" style="display:none">\n${symbols.join('\n')}\n</svg>\n`);
console.log(`icons.svg : ${symbols.length} icônes, ${(fs.statSync(out).size / 1024).toFixed(1)} Ko`);
