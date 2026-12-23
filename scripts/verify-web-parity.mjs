#!/usr/bin/env node
// Keep Android's list of the website's pages the same as the website's menu.
// The website owns the menu (web/lib/site-menu.ts); this reads it directly, so a
// page that is added or removed there cannot silently be missing here. A missing
// or extra page fails the check. A page that only has another name or place on
// the website is listed, and does not fail it.

import { existsSync, readFileSync } from 'node:fs';

const menuPath = process.argv[2] ?? 'web-source/web/lib/site-menu.ts';
const androidPath = 'app/src/main/java/com/riverheadny/budget/ui/screens/more/WebParityScreen.kt';

function unique(values) {
  return [...new Set(values)];
}

/** Each page in order, as { title, path, place }, from a pattern that finds a topic, a section or a page. */
function pages(source, pattern) {
  let topic = '';
  let section = '';
  const found = [];
  for (const { groups } of source.matchAll(pattern)) {
    if (groups.topic) { topic = groups.topic; section = ''; }
    else if (groups.section) section = groups.section;
    else found.push({ title: groups.title, path: groups.path, place: [topic, section].filter(Boolean).join(' > ') });
  }
  return found;
}

if (!existsSync(menuPath)) {
  console.error(`${menuPath} is not on the website's main branch yet. This pull request waits for the website's: merge that one first, then re-run this check. Nothing here needs fixing.`);
  process.exit(1);
}
const menu = readFileSync(menuPath, 'utf8');
const start = menu.indexOf('export const PRIMARY');
const end = menu.indexOf('export const QUICK');
if (start < 0 || end <= start) {
  throw new Error(`Could not find PRIMARY and GROUPS in ${menuPath}`);
}
const web = pages(
  menu.slice(start, end),
  /\{ label: '(?<topic>[^']+)', key:|\{ title: '(?<section>[^']+)', links:|\['(?<title>[^']+)', `\$\{base\}(?<path>\/[^`]+)`\]/g,
);
const android = pages(
  readFileSync(androidPath, 'utf8'),
  /WebParityTopic\(\s*"(?<topic>[^"]+)"|WebParitySection\(\s*"(?<section>[^"]+)"|WebParityRoute\(\s*"(?<title>[^"]+)"\s*,\s*"(?<path>[^"]+)"/g,
);
// Counted a second way, so a page written in some other form is noticed rather than skipped.
const links = (menu.slice(start, end).match(/\$\{base\}\//g) ?? []).length;
if (web.length !== links) {
  throw new Error(`Read ${web.length} pages from ${menuPath}, which links to ${links}`);
}

const webRoutes = web.map((page) => page.path);
const androidRoutes = android.map((page) => page.path);
const repeated = (routes) => unique(routes.filter((route, index) => routes.indexOf(route) !== index));
const problems = [
  ['Twice in the website menu', repeated(webRoutes)],
  ['Twice on Android', repeated(androidRoutes)],
  ['Missing on Android', webRoutes.filter((route) => !androidRoutes.includes(route))],
  ['No longer in the website menu', androidRoutes.filter((route) => !webRoutes.includes(route))],
].filter(([, routes]) => routes.length);

console.log(`Website menu: ${web.length} pages`);
console.log(`Android: ${android.length} pages`);

for (const page of android) {
  const same = web.find((other) => other.path === page.path);
  if (!same) continue;
  if (same.title !== page.title) console.log(`Named differently: ${page.path} is “${same.title}” on the website, “${page.title}” here`);
  if (same.place !== page.place) console.log(`Placed differently: ${page.path} is under ${same.place} on the website, ${page.place} here`);
}

if (problems.length) {
  for (const [what, routes] of problems) console.error(`${what}: ${routes.join(', ')}`);
  process.exit(1);
}
console.log('Android lists every page in the website menu.');
