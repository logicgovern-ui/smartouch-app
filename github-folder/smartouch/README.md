# Smartouch app files

The Smartouch server (Cloudflare Worker) reads `index.html` and `catalog.js` from this folder
and refreshes them every few minutes. Replace a file here and the live app updates by itself.

Keep this repository public: the server reads it without a password. These are the same files
every visitor's browser already downloads, so nothing secret is in them.
