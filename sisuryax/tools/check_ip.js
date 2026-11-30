const { Client } = require('ssh2');

const conn = new Client();
conn.on('ready', () => {
    conn.exec('curl -s https://api.ipify.org && echo "" && cat /etc/netplan/* 2>/dev/null', (err, stream) => {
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

