import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';

const root = new URL('../', import.meta.url);
const read = (name) => readFileSync(new URL(name, root), 'utf8');
const site = 'https://nextask-frontend-kappa.vercel.app/';
const token = 'f0gH3EdxER4HdYvo-iZnZ-ftDA34wgXZ9e3e6dsen4g';

const html = read('dist/index.html');
const head = html.match(/<head>[\s\S]*?<\/head>/i)?.[0] ?? '';
const verificationTags = head.match(/<meta\b[^>]*\bname=["']google-site-verification["'][^>]*>/gi) ?? [];
assert.equal(verificationTags.length, 1, 'exactly one site verification meta in built HTML head');
assert.ok(verificationTags[0].includes('content="' + token + '"'), 'exact Search Console token');
assert.ok(head.includes('rel="canonical" href="' + site + '"'), 'canonical homepage');
assert.ok(read('dist/robots.txt').includes('Sitemap: ' + site + 'sitemap.xml'), 'crawlable sitemap');
assert.match(head, /<title>NexTASK \| Task Management Project by Surya Sujit<\/title>/);
assert.match(head, /name="author" content="Sanapala Surya Sujit"/);
assert.ok(read('src/pages/Landing.jsx').includes('href="https://surya-sujit-portfolio.vercel.app/"'), 'visible portfolio link');
const sitemap = read('dist/sitemap.xml');
assert.deepEqual([...sitemap.matchAll(/<loc>([^<]+)<\/loc>/g)].map((match) => match[1]), [site], 'only public homepage indexed');

const { headers } = JSON.parse(read('vercel.json'));
const noindex = headers.find((rule) => rule.headers.some(
  ({ key, value }) => key.toLowerCase() === 'x-robots-tag' && value === 'noindex'
));
assert.ok(noindex, 'non-homepage noindex rule retained');
const pattern = new RegExp('^' + noindex.source + '$');
for (const path of ['/dashboard', '/login', '/settings']) assert.ok(pattern.test(path), 'noindex ' + path);
for (const path of ['/', '/robots.txt', '/sitemap.xml']) assert.ok(!pattern.test(path), 'crawlable ' + path);
console.log('SEO smoke check passed: public verification tag, canonical, crawler assets and noindex rules.');
