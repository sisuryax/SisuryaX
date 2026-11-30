const { Client } = require('ssh2');

function runSSH(cmd) {
    return new Promise((resolve, reject) => {
        const conn = new Client();
        conn.on('ready', () => {
            console.log(`\n=== Running: ${cmd} ===`);
            conn.exec(cmd, (err, stream) => {
                if (err) return reject(err);
                let stdout = '', stderr = '';
                stream.on('close', (code) => {
                    conn.end();
                    resolve({ code, stdout, stderr });
                }).on('data', (data) => {
                    process.stdout.write(data);
                    stdout += data;
                }).stderr.on('data', (data) => {
                    process.stderr.write(data);
                    stderr += data;
                });
            });
        }).on('error', reject).connect({
            host: '208.76.40.194',
            port: 14158,
            username: 'root',
            password: '113322',
            readyTimeout: 20000
        });
    });
}

async function main() {
    try {
        console.log('1. Updating packages...');
        await runSSH('DEBIAN_FRONTEND=noninteractive apt-get update -y');
        
        console.log('2. Installing Node.js & dependencies...');
        await runSSH('curl -fsSL https://deb.nodesource.com/setup_20.x | bash -');
        await runSSH('DEBIAN_FRONTEND=noninteractive apt-get install -y nodejs nginx certbot python3-certbot-nginx git build-essential ufw');
        
        console.log('3. Installing PM2 globally...');
        await runSSH('npm install -g pm2');
        
        console.log('4. Verifying versions...');
        await runSSH('node -v && npm -v && pm2 -v && nginx -v');
        
        console.log('Done installing prerequisites!');
    } catch (e) {
        console.error('Error during setup:', e);
    }
}

main();

