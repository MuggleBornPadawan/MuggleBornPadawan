#!/usr/bin/env bb

(require '[cheshire.core :as json]
         '[clojure.edn :as edn]
         '[clojure.string :as str])

(def edn-path "power100_2026.edn")
(def out-path "index.html")

(def records (edn/read-string (slurp edn-path)))

(def html-template
  "<!DOCTYPE html>
<html lang=\"en\">
<head>
  <meta charset=\"UTF-8\" />
  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\" />
  <title>2026 ArtReview Power 100 — Directory</title>
  <style>
    :root {
      --bg: #faf9f6;
      --surface: #ffffff;
      --text: #18181b;
      --muted: #6b7280;
      --border: #e5e7eb;
      --accent: #111827;
      --tag-bg: #f3f4f6;
    }
    * { box-sizing: border-box; }
    body {
      margin: 0;
      font-family: -apple-system, BlinkMacSystemFont, \"Segoe UI\", Roboto, sans-serif;
      background: var(--bg);
      color: var(--text);
      line-height: 1.5;
    }
    header {
      max-width: 1120px;
      margin: 0 auto;
      padding: 2.5rem 1.25rem 1.25rem;
      border-bottom: 1px solid var(--border);
    }
    h1 {
      font-family: Georgia, \"Times New Roman\", serif;
      font-size: 2rem;
      font-weight: 600;
      margin: 0 0 0.35rem;
      letter-spacing: -0.02em;
    }
    .subtitle {
      color: var(--muted);
      font-size: 0.95rem;
      margin: 0 0 1.25rem;
    }
    .controls {
      display: flex;
      gap: 0.75rem;
      flex-wrap: wrap;
      align-items: center;
    }
    input[type=\"search\"] {
      flex: 1;
      min-width: 240px;
      padding: 0.6rem 0.9rem;
      border: 1px solid var(--border);
      border-radius: 6px;
      font-size: 0.95rem;
      background: var(--surface);
      color: var(--text);
    }
    .count {
      color: var(--muted);
      font-size: 0.875rem;
    }
    main {
      max-width: 1120px;
      margin: 0 auto;
      padding: 1.5rem 1.25rem 3rem;
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
      gap: 1rem;
    }
    .card {
      background: var(--surface);
      border: 1px solid var(--border);
      border-radius: 8px;
      padding: 1.15rem 1.25rem;
      display: flex;
      flex-direction: column;
      gap: 0.65rem;
    }
    .card-top {
      display: flex;
      justify-content: space-between;
      align-items: baseline;
      gap: 0.5rem;
    }
    .rank {
      font-family: Georgia, serif;
      font-size: 1.25rem;
      font-weight: 700;
      color: var(--accent);
    }
    .meta {
      display: flex;
      gap: 0.4rem;
      flex-wrap: wrap;
    }
    .tag {
      background: var(--tag-bg);
      color: var(--muted);
      font-size: 0.75rem;
      padding: 0.15rem 0.5rem;
      border-radius: 999px;
    }
    .name {
      font-size: 1.1rem;
      font-weight: 600;
      margin: 0;
    }
    .name a {
      color: var(--text);
      text-decoration: none;
    }
    .name a:hover { text-decoration: underline; }
    .details {
      font-size: 0.875rem;
      display: flex;
      flex-direction: column;
      gap: 0.35rem;
    }
    .row {
      display: flex;
      gap: 0.4rem;
      flex-wrap: wrap;
      word-break: break-word;
    }
    .label {
      color: var(--muted);
      min-width: 64px;
      font-weight: 500;
    }
    a { color: #2563eb; text-decoration: none; }
    a:hover { text-decoration: underline; }
    .empty { color: var(--muted); }
  </style>
</head>
<body>
  <header>
    <h1>2026 ArtReview Power 100</h1>
    <p class=\"subtitle\">Contact &amp; profile directory generated from <code>power100_2026.edn</code></p>
    <div class=\"controls\">
      <input id=\"search\" type=\"search\" placeholder=\"Filter by name, category, nationality, or domain...\" />
      <span id=\"count\" class=\"count\"></span>
    </div>
  </header>
  <main id=\"grid\"></main>
  <script>
    const DATA = __DATA__;
    const grid = document.getElementById('grid');
    const search = document.getElementById('search');
    const countEl = document.getElementById('count');

    function esc(s) {
      return String(s || '').replace(/[&<>\"']/g, c => ({
        '&':'&amp;','<':'&lt;','>':'&gt;','\"':'&quot;',\"'\":'&#39;'
      }[c]));
    }

    function render(items) {
      countEl.textContent = `${items.length} of ${DATA.length} entries`;
      grid.innerHTML = items.map(r => {
        const web = r.website ? `<a href=\"${esc(r.website)}\" target=\"_blank\" rel=\"noopener\">${esc(r.website.replace(/^https?:\\/\\//, ''))}</a>` : '<span class=\"empty\">—</span>';
        const emails = (r.emails && r.emails.length) ? r.emails.map(e => `<a href=\"mailto:${esc(e)}\">${esc(e)}</a>`).join(', ') : '<span class=\"empty\">—</span>';
        const phones = (r.phones && r.phones.length) ? r.phones.map(p => `<a href=\"tel:${esc(p)}\">${esc(p)}</a>`).join(', ') : '<span class=\"empty\">—</span>';
        const socials = (r.socials && r.socials.length) ? r.socials.map(s => `<a href=\"${esc(s)}\" target=\"_blank\" rel=\"noopener\">${esc(s.replace(/^https?:\\/\\/(www\\.)?/, '').split('/')[0])}</a>`).join(' · ') : '<span class=\"empty\">—</span>';
        return `
          <article class=\"card\">
            <div class=\"card-top\">
              <span class=\"rank\">#${r.rank}</span>
              <div class=\"meta\">
                ${r.category ? `<span class=\"tag\">${esc(r.category)}</span>` : ''}
                ${r.nationality && r.nationality !== '-' ? `<span class=\"tag\">${esc(r.nationality)}</span>` : ''}
              </div>
            </div>
            <h2 class=\"name\"><a href=\"${esc(r['artreview-url'])}\" target=\"_blank\" rel=\"noopener\">${esc(r.name)}</a></h2>
            <div class=\"details\">
              <div class=\"row\"><span class=\"label\">Website</span><span>${web}</span></div>
              <div class=\"row\"><span class=\"label\">Email</span><span>${emails}</span></div>
              <div class=\"row\"><span class=\"label\">Phone</span><span>${phones}</span></div>
              <div class=\"row\"><span class=\"label\">Socials</span><span>${socials}</span></div>
            </div>
          </article>`;
      }).join('');
    }

    search.addEventListener('input', () => {
      const q = search.value.trim().toLowerCase();
      if (!q) return render(DATA);
      render(DATA.filter(r => JSON.stringify(r).toLowerCase().includes(q)));
    });

    render(DATA);
  </script>
</body>
</html>")

(spit out-path (str/replace html-template "__DATA__" (json/generate-string records)))
(println "Generated" out-path "with" (count records) "records.")
