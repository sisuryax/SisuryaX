const { execSync } = require('child_process');
const xml = execSync('adb -s K9AIKN05E9109SA shell cat /sdcard/qs.xml', { encoding: 'utf8' });
const regex = /(?:text|content-desc)="([^"]*)"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"/g;
let m;
while ((m = regex.exec(xml)) !== null) {
    const text = m[1].toLowerCase();
    if (text.includes('pesawat') || text.includes('airplane') || text.includes('wifi') || text.includes('bluetooth') || text.includes('senter') || text.includes('profil') || text.includes('mode')) {
        console.log(`${m[1]} -> [${m[2]},${m[3]}][${m[4]},${m[5]}]`);
    }
}

