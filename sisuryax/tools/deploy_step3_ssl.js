const { Client } = require('ssh2');

function runSSH(conn, cmd) {
    return new Promise((resolve, reject) => {
        console.log(`\n=== Running: ${cmd} ===`);
        conn.exec(cmd, (err, stream) => {
            if (err) return reject(err);
            let stdout = '', stderr = '';
            stream.on('close', (code) => {
                resolve({ code, stdout, stderr });
            }).on('data', (data) => {
                process.stdout.write(data);
                stdout += data;
            }).stderr.on('data', (data) => {
                process.stderr.write(data);
                stderr += data;
            });
        });
    });
}

const nginxConfig = `
server {
    listen 80;
    listen [::]:80;
    server_name fuckk.my.id;

    client_max_body_size 100M;

    location / {
        proxy_pass http://127.0.0.1:3000;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header Host $host;
        proxy_cache_bypass $http_upgrade;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
`;

const conn = new Client();
conn.on('ready', async () => {
    console.log('Connected to VPS!');
    try {
        // 1. Write nginx configuration
        await runSSH(conn, `cat << 'EOF' > /etc/nginx/sites-available/fuckk.my.id\n${nginxConfig}\nEOF`);
        await runSSH(conn, 'ln -sf /etc/nginx/sites-available/fuckk.my.id /etc/nginx/sites-enabled/');
        await runSSH(conn, 'rm -f /etc/nginx/sites-enabled/default');
        await runSSH(conn, 'nginx -t');
        await runSSH(conn, 'systemctl reload nginx');

        // 2. Request SSL Certificate with Certbot
        console.log("Requesting Lets Encrypt SSL certificate...");
        await runSSH(conn, 'certbot --nginx -d fuckk.my.id --non-interactive --agree-tos -m sisuryax@gmail.com --redirect');

        // 3. Test HTTPS locally and externally
        await runSSH(conn, 'curl -k -I https://fuckk.my.id/api/test || true');
        await runSSH(conn, 'systemctl status nginx --no-pager');

        console.log('Nginx and SSL successfully configured!');
        conn.end();
    } catch (e) {
        console.error('Setup error:', e);
        conn.end();
    }
}).connect({
    host: '208.76.40.194',
    port: 14158,
    username: 'root',
    password: '113322',
    readyTimeout: 20000
});
