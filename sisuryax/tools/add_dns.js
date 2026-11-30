const { execSync } = require('child_process');
const payload = JSON.stringify({
    name: 'fuckk.my.id',
    type: 'CNAME',
    content: '937488d0-bb98-4b4d-9a8b-8990c14310f1.cfargotunnel.com',
    proxied: true
});
console.log('Creating DNS record...');
const res = execSync(`cf dns records create --zone fuckk.my.id --body "${payload.replace(/"/g, '\\"')}"`, { encoding: 'utf8' });
console.log(res);

