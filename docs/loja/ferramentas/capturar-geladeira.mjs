// Fotografa a geladeira 3D da página inicial (FridgeHero) em alta resolução.
//   node capturar-geladeira.mjs [url] [largura] [altura] [quadros]
import { spawn } from 'node:child_process';
import { mkdtempSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const AQUI = dirname(fileURLToPath(import.meta.url));
const [url = 'https://pixelstop.com.br/', largura = '900', altura = '1500', quadros = '8'] = process.argv.slice(2);
const L = Number(largura), A = Number(altura), PORTA = 9347;
const espera = (ms) => new Promise((r) => setTimeout(r, ms));

const chrome = spawn('google-chrome', [
    '--headless=new', '--no-first-run', `--user-data-dir=${mkdtempSync(join(tmpdir(), 'capa-chrome-'))}`,
    '--enable-unsafe-swiftshader', '--use-angle=swiftshader', '--hide-scrollbars',
    `--remote-debugging-port=${PORTA}`, `--window-size=${L},${A}`, 'about:blank',
], { stdio: 'ignore' });

try {
    let alvo;
    for (let i = 0; i < 40 && !alvo; i++) {
        await espera(500);
        try {
            alvo = (await (await fetch(`http://127.0.0.1:${PORTA}/json`)).json()).find((t) => t.type === 'page');
        } catch {}
    }
    const ws = new WebSocket(alvo.webSocketDebuggerUrl);
    await new Promise((r) => (ws.onopen = r));
    let id = 0;
    const pendentes = new Map();
    ws.onmessage = (e) => {
        const m = JSON.parse(e.data);
        if (m.id && pendentes.has(m.id)) { pendentes.get(m.id)(m.result ?? m); pendentes.delete(m.id); }
    };
    const cdp = (method, params = {}) => new Promise((r) => { pendentes.set(++id, r); ws.send(JSON.stringify({ id, method, params })); });
    const js = async (expression) => (await cdp('Runtime.evaluate', { expression, awaitPromise: true, returnByValue: true })).result?.value;

    await cdp('Emulation.setDeviceMetricsOverride', { width: L, height: A, deviceScaleFactor: 2, mobile: false });
    await cdp('Emulation.setEmulatedMedia', { features: [{ name: 'prefers-color-scheme', value: 'dark' }] });
    // Afasta a câmera: o enquadramento do site corta o módulo do topo. A cena não
    // expõe a câmera, então a conta da distância (a única tangente de 16° fora
    // da matriz de projeção) sai menor e a câmera fica mais longe.
    await cdp('Page.enable');
    await cdp('Page.addScriptToEvaluateOnNewDocument', { source: `(() => {
        const tan = Math.tan, meio = 16 * Math.PI / 180;
        Math.tan = (x) => Math.abs(x - meio) < 1e-9 && !new Error().stack.includes('updateProjectionMatrix') ? tan(x) * ${Number(process.env.ZOOM || 0.8)} : tan(x);
    })()` });
    await cdp('Page.navigate', { url });
    for (let i = 0; i < 60; i++) {
        await espera(1000);
        if (await js(`!!document.querySelector('.site-dark.overflow-hidden canvas')`)) break;
    }
    await espera(3000);
    console.log(await js(`(() => { try {
        const telas = [...document.querySelectorAll('canvas')];
        const tela = document.querySelector('.site-dark.overflow-hidden canvas');
        const caixa = tela.closest('.site-dark.overflow-hidden');
        document.body.appendChild(caixa);
        for (const irmao of document.body.children) if (irmao !== caixa) irmao.style.display = 'none';
        caixa.style.cssText = 'position:fixed;left:0;top:0;width:${L}px;height:${A}px;z-index:99999;border:0;margin:0';
        for (const el of caixa.querySelectorAll('*')) if (el !== tela && !el.contains(tela)) el.style.display = 'none';
        return 'telas ' + telas.length + ' caixa ' + caixa.className;
    } catch (e) { return 'ERRO ' + e.message; } })()`));
    await espera(4000);
    await espera(Number(process.env.ESPERA || 1200));
    for (let i = 0; i < Number(quadros); i++) {
        const { data } = await cdp('Page.captureScreenshot', { format: 'png' });
        writeFileSync(join(AQUI, 'geladeira', `quadro-${String(i).padStart(2, '0')}.png`), Buffer.from(data, 'base64'));
        console.log('quadro', i);
        await espera(1500);
    }
    ws.close();
} finally {
    chrome.kill();
}
