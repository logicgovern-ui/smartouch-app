// Smartouch desktop app: opens the Smartouch site and prints receipts without the print dialog.
const { app, BrowserWindow, ipcMain, shell, Menu } = require('electron');
const path = require('path');
const HOME = 'https://governlogic.com/smartouch/';
let win = null;
if (!app.requestSingleInstanceLock()) app.quit();
app.on('second-instance', () => { if (win) { if (win.isMinimized()) win.restore(); win.focus(); } });
const ours = u => typeof u === 'string' && u.startsWith(HOME);
function create() {
  win = new BrowserWindow({ width: 1300, height: 840, title: 'Smartouch', icon: path.join(__dirname, 'icon.png'), backgroundColor: '#f9f9f9', webPreferences: { preload: path.join(__dirname, 'preload.js'), contextIsolation: true, sandbox: true } });
  win.loadURL(HOME).catch(() => {});
  win.webContents.on('did-fail-load', (e, code, desc, url, isMain) => { if (isMain && code !== -3) win.loadFile(path.join(__dirname, 'offline.html')); });
  win.webContents.setWindowOpenHandler(({ url }) => { if (ours(url)) return { action: 'allow' }; shell.openExternal(url); return { action: 'deny' }; });
  win.webContents.on('will-navigate', (e, url) => { if (!ours(url) && !url.startsWith('file:')) { e.preventDefault(); shell.openExternal(url); } });
}
const menu = [
  ...(process.platform === 'darwin' ? [{ role: 'appMenu' }] : []),
  { label: 'File', submenu: [{ label: 'Home', accelerator: 'CmdOrCtrl+H', click: () => win && win.loadURL(HOME) }, { role: 'reload' }, { type: 'separator' }, { role: 'quit' }] },
  { role: 'editMenu' },
  { label: 'View', submenu: [{ role: 'togglefullscreen' }, { role: 'zoomIn' }, { role: 'zoomOut' }, { role: 'resetZoom' }] }
];
app.whenReady().then(() => { Menu.setApplicationMenu(Menu.buildFromTemplate(menu)); create(); });
app.on('window-all-closed', () => { if (process.platform !== 'darwin') app.quit(); });
app.on('activate', () => { if (BrowserWindow.getAllWindows().length === 0) create(); });
const fromUs = e => ours(e.senderFrame && e.senderFrame.url);
ipcMain.handle('st:printers', async e => { if (!fromUs(e)) return []; return (await win.webContents.getPrintersAsync()).map(p => p.name); });
ipcMain.handle('st:print', async (e, html, opts) => {
  if (!fromUs(e)) return { ok: false, error: 'not allowed' };
  return new Promise(res => {
    const w = new BrowserWindow({ show: false, webPreferences: { javascript: false, sandbox: true } });
    w.loadURL('data:text/html;charset=utf-8,' + encodeURIComponent(String(html))).then(() => {
      w.webContents.print({ silent: true, printBackground: true, deviceName: (opts && opts.printer) || undefined, margins: { marginType: 'none' } }, (ok, err) => { res({ ok, error: err || '' }); setTimeout(() => w.destroy(), 800); });
    }).catch(err => { res({ ok: false, error: String(err) }); w.destroy(); });
  });
});
ipcMain.handle('st:autostart', (e, on) => { if (!fromUs(e)) return false; app.setLoginItemSettings({ openAtLogin: !!on }); return true; });
