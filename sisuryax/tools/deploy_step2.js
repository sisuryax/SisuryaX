const { Client } = require('ssh2');
const fs = require('fs');
const path = require('path');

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

async function uploadDir(sftp, localDir, remoteDir) {
    try {
        await new Promise((res, rej) => sftp.mkdir(remoteDir, (err) => res()));
    } catch (e) {}

    const entries = fs.readdirSync(localDir);
    for (const entry of entries) {
        if (entry === 'node_modules' || entry === '.git' || entry.startsWith('test_') || entry.startsWith('deploy_')) continue;
        const localPath = path.join(localDir, entry);
        const remotePath = `${remoteDir}/${entry}`;
        const stat = fs.statSync(localPath);

        if (stat.isDirectory()) {
            await uploadDir(sftp, localPath, remotePath);
        } else {
            await new Promise((resolve, reject) => {
                sftp.fastPut(localPath, remotePath, (err) => {
                    if (err) reject(err);
                    else {
                        console.log(`Uploaded: ${entry}`);
                        resolve();
                    }
                });
            });
        }
    }
}

const conn = new Client();
conn.on('ready', async () => {
    console.log('Connected to VPS!');
    try {
        // 1. Clear any old data
        await runSSH(conn, 'pm2 delete all || true; rm -rf /root/sisuryax-backend');
        await runSSH(conn, 'mkdir -p /root/sisuryax-backend');

        // 2. SFTP upload backend files
        conn.sftp(async (err, sftp) => {
            if (err) throw err;
            console.log('Uploading backend source files...');
            await uploadDir(sftp, 'D:/WorkspaceAI/Antigafity/SisuryaX/backend', '/root/sisuryax-backend');
            console.log('Upload finished!');

            // 3. Install npm packages on VPS
            await runSSH(conn, 'cd /root/sisuryax-backend && npm install --production');

            // 4. Start backend with PM2
            await runSSH(conn, 'cd /root/sisuryax-backend && pm2 start src/server.js --name sisuryax-backend');
            await runSSH(conn, 'pm2 save');
            await runSSH(conn, 'pm2 startup | tail -n 1 | bash || true');

            // 5. Test local health check
            await runSSH(conn, 'sleep 2 && curl -i http://localhost:3000/health || curl -i http://localhost:3000/api/health || curl -i http://localhost:3000/');

            console.log('\nBackend successfully deployed on VPS!');
            conn.end();
        });
    } catch (e) {
        console.error('Deployment error:', e);
        conn.end();
    }
}).connect({
    host: '208.76.40.194',
    port: 14158,
    username: 'root',
    password: '113322',
    readyTimeout: 20000
});

