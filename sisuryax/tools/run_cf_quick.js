const { Client } = require('ssh2');

const conn = new Client();
conn.on('ready', () => {
    conn.exec('pm2 start "cloudflared tunnel --url http://127.0.0.1:3000" --name cf-tunnel && sleep 5 && pm2 logs cf-tunnel --lines 30 --nostream', (err, stream) => {
        stream.on('close', () => conn.end())
              .on('data', d => process.stdout.write(d))
              .stderr.on('data', d => process.stderr.write(d));
    });
}).connect({
    host: '208.76.40.194',
    port: 14158,
    username: 'root',
    password: '113322'
});

