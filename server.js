const http = require('http');
const fs = require('fs');
const path = require('path');

const PORT = 3000;

const MIME_TYPES = {
  '.html': 'text/html',
  '.css': 'text/css',
  '.js': 'text/javascript',
  '.json': 'application/json',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.gif': 'image/gif',
  '.svg': 'image/svg+xml',
  '.ico': 'image/x-icon',
  '.apk': 'application/vnd.android.package-archive'
};

const server = http.createServer((req, res) => {
  // Security log request (standard log stdout)
  console.log(`[Atelier Server] ${req.method} ${req.url}`);

  // Prevent directory traversal attacks
  let safeUrl = req.url.split('?')[0]; // strip query parameters
  let filePath = safeUrl === '/' ? '/index.html' : safeUrl;
  filePath = path.join(__dirname, 'dist', filePath);

  const distPath = path.resolve(__dirname, 'dist');
  const resolvedPath = path.resolve(filePath);

  if (!resolvedPath.startsWith(distPath)) {
    res.statusCode = 403;
    res.setHeader('Content-Type', 'text/plain');
    res.end('Forbidden');
    return;
  }

  fs.stat(filePath, (err, stats) => {
    if (err || !stats.isFile()) {
      res.statusCode = 404;
      res.setHeader('Content-Type', 'text/plain');
      res.end('Not Found');
      return;
    }

    const ext = path.extname(filePath).toLowerCase();
    const contentType = MIME_TYPES[ext] || 'application/octet-stream';

    res.statusCode = 200;
    res.setHeader('Content-Type', contentType);
    res.setHeader('Content-Length', stats.size);
    // Custom header for APK delivery/download
    if (ext === '.apk') {
      res.setHeader('Content-Disposition', 'attachment; filename="app-debug.apk"');
    }

    const stream = fs.createReadStream(filePath);
    stream.on('error', (streamErr) => {
      console.error('[Atelier Server] Stream Error:', streamErr);
      if (!res.headersSent) {
        res.statusCode = 500;
        res.setHeader('Content-Type', 'text/plain');
        res.end('Internal Server Error');
      }
    });

    stream.pipe(res);
  });
});

server.listen(PORT, '0.0.0.0', () => {
  console.log(`[Atelier Server] Operational and listening at http://0.0.0.0:${PORT}`);
});
