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

const conn = new Client();
conn.on('ready', async () => {
    try {
        await runSSH(conn, 'which cloudflared || (curl -fsSL https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-amd64 -o /usr/local/bin/cloudflared && chmod +x /usr/local/bin/cloudflared)');
        await runSSH(conn, 'cloudflared --version');
        conn.end();
    } catch (e) {
        console.error(e);
        conn.end();
    }
}).connect({
    host: '208.76.40.194',
    port: 14158,
    username: 'root',
    password: '113322'
});

