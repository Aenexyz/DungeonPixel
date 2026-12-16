// Headless browser smoke test for the web build.
// Loads the game, records console output and page errors, takes screenshots,
// and optionally performs a scripted sequence of clicks/keys given in STEPS (JSON).
// Usage: node smoke.mjs <url> <outdir>
import { chromium } from 'playwright';
import fs from 'fs';

const url = process.argv[2];
const outDir = process.argv[3] || 'shots';
fs.mkdirSync(outDir, { recursive: true });

const steps = JSON.parse(process.env.STEPS || '[]');

const browser = await chromium.launch({
	args: ['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--autoplay-policy=no-user-gesture-required'],
});
const page = await browser.newPage({ viewport: { width: 1280, height: 720 } });

const log = [];
const t0 = Date.now();
const stamp = () => ((Date.now() - t0) / 1000).toFixed(1).padStart(6);
page.on('console', (m) => log.push(`[${stamp()}] console.${m.type()}: ${m.text()}`));
page.on('pageerror', (e) => log.push(`[${stamp()}] PAGEERROR: ${e.message}\n${e.stack || ''}`));
page.on('requestfailed', (r) => log.push(`[${stamp()}] REQFAILED: ${r.url()} ${r.failure()?.errorText}`));

await page.goto(url, { waitUntil: 'load', timeout: 120000 });

let shot = 0;
async function snap(label) {
	const file = `${outDir}/${String(shot++).padStart(2, '0')}-${label}.jpg`;
	await page.screenshot({ path: file, type: 'jpeg', quality: 70 });
	log.push(`[${stamp()}] screenshot ${file}`);
}

for (const s of steps) {
	if (s.wait) await page.waitForTimeout(s.wait * 1000);
	if (s.click) await page.mouse.click(s.click[0], s.click[1]);
	if (s.key) await page.keyboard.press(s.key);
	if (s.snap) await snap(s.snap);
}

await browser.close();
fs.writeFileSync(`${outDir}/console.txt`, log.join('\n'));
console.log(log.join('\n'));
