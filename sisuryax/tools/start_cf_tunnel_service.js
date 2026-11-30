const { Client } = require('ssh2');

const token = "eyJhIjoiMjg1NTFmZjE1MTM1MjJjN2ZkYjJjOTE5NTkyOWUwNjciLCJ0IjoiOTM3NDg4ZDAtYmI5OC00YjRkLTlhOGItODk5MGMxNDMxMGYxIiwicyI6InRpaFBBcWtyYWZaTDBGeWJzQmI2ZVVMSmRkREJYbkU1Q3lueDR0eWY2a0dXaUtXaG8xVnErUzR1SkdNam1Wb1U3aXhoRnV3QkVtdTV4ajZZcURsSGV3PT0ifQ==";

const configYml = `
tunnel: 937488d0-bb98-4b4d-9a8b-8990c14310f1
ingress:
  - hostname: fuckk.my.id
    service: http://127.0.0.1:3000
  - service: http_status:404
`;

const conn = new Client();
conn.on('ready', () => {
    console.log('Connecting to VPS to start tunnel with token...');
    const cmd = `
pm2 delete cf-tunnel || true
cloudflared service uninstall || true
cloudflared service install ${token}
systemctl daemon-reload
systemctl restart cloudflared
systemctl enable cloudflared
sleep 3
systemctl status cloudflared --no-pager
`;
    conn.exec(cmd, (err, stream) => {
        if (err) throw err;
        stream.on('close', () => {
            console.log('Stream closed');
            conn.end();
        }).on('data', d => process.stdout.write(d)).stderr.on('data', d => process.stderr.write(d));
    });
}).connect({
    host: '208.76.40.194',
    port: 14158,
    username: 'root',
    password: '113322'
});

