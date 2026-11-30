const { execSync } = require('child_process');
const xml = execSync('adb -s K9AIKN05E9109SA shell cat /sdcard/acc.xml', { encoding: 'utf8' });
const regex = /text="([^"]+)"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"/g;
let match;
while ((match = regex.exec(xml)) !== null) {
    console.log(`${match[1]} -> [${match[2]},${match[3]}][${match[4]},${match[5]}]`);
}

