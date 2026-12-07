const { contextBridge, ipcRenderer } = require('electron');
contextBridge.exposeInMainWorld('smartouchDesktop', {
  version: '1.0.0',
  printHtml: (html, opts) => ipcRenderer.invoke('st:print', String(html), opts || {}),
  printers: () => ipcRenderer.invoke('st:printers'),
  setAutoStart: on => ipcRenderer.invoke('st:autostart', !!on)
});
