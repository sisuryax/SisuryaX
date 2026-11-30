const { execSync } = require('child_process');
const config = JSON.stringify({
    config: {
        ingress: [
            {
                hostname: "fuckk.my.id",
                service: "http://127.0.0.1:3000"
            },
            {
                service: "http_status:404"
            }
        ]
    }
});
console.log('Updating tunnel configuration...');
const res = execSync(`cf tunnels config update 937488d0-bb98-4b4d-9a8b-8990c14310f1 --body "${config.replace(/"/g, '\\"')}"`, { encoding: 'utf8' });
console.log(res);
