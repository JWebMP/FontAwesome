import test from 'node:test';
import assert from 'node:assert/strict';

const { openFixture, assertCleanLoad, closeBrowser } = await import(process.env.JWEBMP_BROWSER_HARNESS);
const dir = process.env.PLUGIN_DIR;

test.after(closeBrowser);

/**
 * Runs in the page and does what Angular does with what the plugin rendered, with the real npm packages: for every
 * <fa-icon> it resolves the component's import ("faUtensils as fasfaUtensils" from the package) to an exported icon
 * definition, registers it in the library (FaIconLibrary.addIcons), looks [icon]="[prefix, name]" up (what fa-icon does on
 * render) and draws it with fontawesome-svg-core. Returns one record per element; nothing is asserted here.
 */
const RESOLVE_ALL = () => {
  const core = window['fontawesome-svg-core'];
  const packages = {};
  for (const [k, v] of Object.entries({
    '@fortawesome/free-solid-svg-icons': window['free-solid-svg-icons'],
    '@fortawesome/free-regular-svg-icons': window['free-regular-svg-icons'],
    '@fortawesome/free-brands-svg-icons': window['free-brands-svg-icons'],
  })) packages[k] = v;
  const manifest = JSON.parse(document.getElementById('fa-imports').textContent);
  const byId = new Map();
  for (const m of manifest) { if (!byId.has(m.id)) byId.set(m.id, []); byId.get(m.id).push(m); }
  const library = core.library;
  const stage = document.createElement('div'); stage.id = 'stage'; stage.style.cssText = 'position:absolute;left:0;top:0';
  document.body.appendChild(stage);
  const out = [];
  // 1. every import of every icon is registered, like the generated constructor's library.addIcons
  const defs = new Map();
  for (const [id, imports] of byId) {
    for (const m of imports) {
      const [exportName, , alias] = m.value.split(' ');
      const pkg = packages[m.package];
      const def = pkg ? pkg[exportName] : undefined;
      defs.set(id + '|' + m.value, { def, exportName, alias, pkg: m.package, hasPackage: !!pkg });
      if (def) library.add(def);
    }
  }
  // 2. what fa-icon does on render
  for (const el of document.querySelectorAll('fa-icon, i[data-id]')) {
    const id = el.getAttribute('data-id');
    const attr = el.getAttribute('[icon]');
    const rec = { id, tag: el.tagName.toLowerCase(), attr, problems: [] };
    const m = attr && attr.match(/^\['([a-z]+)','([^']+)'\]$/);
    if (!m) { rec.problems.push(attr === null ? 'no [icon] binding' : 'unparseable [icon] ' + attr); out.push(rec); continue; }
    const [, prefix, iconName] = m;
    rec.prefix = prefix; rec.iconName = iconName;
    const imports = byId.get(id) ?? [];
    if (!imports.length) rec.problems.push('the component imports no icon definition');
    for (const imp of imports) {
      const d = defs.get(id + '|' + imp.value);
      if (!d.hasPackage) rec.problems.push(`package ${imp.package} is not loaded`);
      else if (!d.def) rec.problems.push(`${imp.package} does not export ${d.exportName}`);
      else if (d.def.prefix !== prefix) rec.problems.push(`registered under prefix ${d.def.prefix}, [icon] asks for ${prefix}`);
    }
    const found = core.findIconDefinition({ prefix, iconName });
    if (!found) rec.problems.push(`library has no ${prefix}/${iconName}`);
    else {
      const abstract = core.icon(found);
      if (!abstract) rec.problems.push('icon() returned nothing');
      else {
        const wrap = document.createElement('span'); wrap.innerHTML = abstract.html.join(''); stage.appendChild(wrap);
        rec.wrap = wrap;
      }
    }
    out.push(rec);
  }
  // measure once everything is in the document (one layout instead of one per icon)
  for (const rec of out) {
    if (!rec.wrap) continue;
    const svg = rec.wrap.querySelector('svg'), path = rec.wrap.querySelector('path');
    const box = svg.getBoundingClientRect();
    rec.width = box.width; rec.height = box.height; rec.pathLength = path ? (path.getAttribute('d') || '').length : 0;
    if (!(box.width > 0 && box.height > 0)) rec.problems.push('svg has no size');
    if (!rec.pathLength) rec.problems.push('svg has no path data');
    delete rec.wrap;
  }
  return out;
};

test('every icon constant imports a real definition, registers it and resolves [icon] to a drawable SVG', async () => {
  const f = await openFixture(dir, 'font-awesome-all', { jwScript: false });
  try {
    assertCleanLoad(f);
    const recs = await f.page.evaluate(`(${RESOLVE_ALL.toString()})()`);
    assert.ok(recs.length >= 4700, 'expected every constant on the page, got ' + recs.length);
    // constants that the plugin keeps for source compatibility but that Font Awesome Free 7.3.1 does not contain (all @Deprecated)
    const NOT_IN_FREE = ['legacy:arrow_turn_right', 'legacy:vector_square', 'legacy-brand:PRO'];
    const gone = recs.filter((r) => NOT_IN_FREE.includes(r.id));
    assert.deepEqual(gone.map((r) => r.id).sort(), [...NOT_IN_FREE].sort());
    for (const r of gone) assert.ok(r.problems.length, r.id + ' is now resolvable: remove it from the known gaps and from @Deprecated');
    const bad = recs.filter((r) => r.problems.length && !NOT_IN_FREE.includes(r.id)).map((r) => `${r.id} ${r.attr}: ${r.problems.join('; ')}`);
    assert.deepEqual(bad.slice(0, 50), [], `${bad.length} of ${recs.length} icons do not resolve: ` + bad.slice(0, 50).join(' | '));
    // the three free styles resolved under their own prefixes
    const prefixes = new Set(recs.map((r) => r.prefix));
    assert.deepEqual([...prefixes].sort(), ['fab', 'far', 'fas']);
    // distinct glyph geometry: not one fallback shape everywhere
    const stage = await f.page.evaluate(() => new Set([...document.querySelectorAll('#stage path')].map((p) => p.getAttribute('d'))).size);
    assert.ok(stage >= 2000, 'suspiciously few distinct icon shapes: ' + stage);
  } finally { await f.close(); }
});

test('prefix and package follow the style of the constant', async () => {
  const f = await openFixture(dir, 'font-awesome-variants', { jwScript: false });
  try {
    assertCleanLoad(f);
    const recs = await f.page.evaluate(`(${RESOLVE_ALL.toString()})()`);
    const by = Object.fromEntries(recs.map((r) => [r.id, r]));
    for (const r of recs.filter((x) => x.id !== 'none')) assert.deepEqual(r.problems, [], r.id + ': ' + r.problems.join('; '));
    assert.equal(by.plain.prefix, 'fas');
    assert.equal(by.sized.prefix, 'fas');
    // a legacy constant with the regular style resolves from the regular package, under the regular prefix
    assert.equal(by.regular.prefix, 'far');
    assert.equal(by['regular-catalog'].prefix, 'far');
    assert.equal(by.brand.prefix, 'fab');
    // regular and solid hearts are different drawings
    const shapes = await f.page.evaluate(() => {
      const core = window['fontawesome-svg-core'];
      return [window['free-solid-svg-icons'].faHeart.icon[4], window['free-regular-svg-icons'].faHeart.icon[4]];
    });
    assert.notEqual(shapes[0], shapes[1]);
  } finally { await f.close(); }
});

test('an icon-less component renders an empty italic that takes no space and breaks nothing', async () => {
  const f = await openFixture(dir, 'font-awesome-variants', { jwScript: false });
  try {
    assertCleanLoad(f);
    const none = await f.page.locator('[data-id="none"]').evaluate((e) => ({ tag: e.tagName.toLowerCase(), html: e.outerHTML, attrs: [...e.attributes].map((a) => a.name), w: e.getBoundingClientRect().width, children: e.childElementCount, text: e.textContent }));
    assert.equal(none.tag, 'i', 'an unknown fa-icon without [icon] would throw in Angular; the plugin must render a plain i: ' + none.html);
    assert.ok(!none.attrs.includes('[icon]'));
    assert.equal(none.w, 0);
    assert.equal(none.children + none.text.length, 0);
  } finally { await f.close(); }
});

test('accessibility: the library draws decorative svgs, a labelled host is a named image, aria-hidden hides it', async () => {
  const f = await openFixture(dir, 'font-awesome-variants', { jwScript: false });
  try {
    assertCleanLoad(f);
    // the attributes the plugin rendered on the component host
    const labelled = f.page.locator('[data-id="labelled"]');
    assert.equal(await labelled.getAttribute('title'), 'Cutlery');
    assert.equal(await labelled.getAttribute('role'), 'img');
    assert.equal(await labelled.getAttribute('aria-label'), 'Cutlery');
    assert.equal(await f.page.locator('[data-id="decorative"]').getAttribute('aria-hidden'), 'true');
    // fa-icon puts the drawn svg into its host element (innerHTML) and forwards title as a host attribute only
    await f.page.evaluate(() => {
      const core = window['fontawesome-svg-core'];
      const def = window['free-solid-svg-icons'].faUtensils;
      for (const id of ['plain', 'labelled', 'decorative']) document.querySelector(`[data-id="${id}"]`).innerHTML = core.icon(def, {}).html.join('');
    });
    const svg = await f.page.locator('[data-id="plain"] svg').evaluate((e) => ({ hidden: e.getAttribute('aria-hidden'), role: e.getAttribute('role'), titles: e.querySelectorAll('title').length }));
    assert.deepEqual(svg, { hidden: 'true', role: 'img', titles: 0 }, 'fontawesome-svg-core 7 draws an unlabelled icon as a decorative image');
    // the labelled host is exposed as one named image; the decorative and the unlabelled hosts are not exposed at all
    assert.equal(await f.page.getByRole('img', { name: 'Cutlery' }).count(), 1);
    const tree = await f.page.locator('#variants').ariaSnapshot();
    assert.equal((tree.match(/img/g) ?? []).length, 1, 'only the labelled icon may be exposed: ' + tree);
    // svg-core only drops its own aria-hidden when the caller labels the svg itself
    const labelledSvg = await f.page.evaluate(() => {
      const core = window['fontawesome-svg-core'];
      const html = core.icon(window['free-solid-svg-icons'].faUtensils, { attributes: { 'aria-label': 'Cutlery' } }).html.join('');
      const span = document.createElement('span'); span.innerHTML = html; return span.querySelector('svg').getAttribute('aria-hidden');
    });
    assert.equal(labelledSvg, null);
  } finally { await f.close(); }
});

test('withholding an icon package makes every icon of that style fail loudly (regression guard)', async () => {
  const f = await openFixture(dir, 'font-awesome-all', {
    jwScript: false,
    extraRoutes: { '/node_modules/@fortawesome/free-solid-svg-icons/index.js': (req, res) => { res.writeHead(404); res.end('gone'); return true; } },
  });
  try {
    assert.ok(f.failedRequests.some((x) => x.includes('free-solid-svg-icons')), 'the missing package must be reported: ' + JSON.stringify(f.failedRequests));
    const recs = await f.page.evaluate(`(${RESOLVE_ALL.toString()})()`);
    const failing = recs.filter((r) => r.problems.length);
    assert.ok(failing.length > 3000, 'only ' + failing.length + ' icons noticed the missing solid package');
    assert.ok(recs.filter((r) => r.prefix === 'far' && !r.problems.length).length > 100, 'regular icons must be unaffected');
  } finally { await f.close(); }
});
