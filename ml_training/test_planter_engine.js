const fs = require('fs');
const path = require('path');
const vm = require('vm');

const sandbox = { window: {} };
sandbox.window = sandbox;
vm.runInNewContext(fs.readFileSync(path.join(__dirname, '..', 'web_app', 'planter_ml_engine.js'), 'utf8'), sandbox);
vm.runInNewContext(fs.readFileSync(path.join(__dirname, '..', 'web_app', 'climate_data.js'), 'utf8') + '\nthis.climateData = climateData;', sandbox);

const cd = sandbox.climateData;
const cases = [
    ['Grand Naine (G9)', 'Maharashtra', 'Jalgaon', '6'],
    ['Matti', 'Maharashtra', 'Pune', '4'],
    ['Karpooravalli', 'Andhra Pradesh', 'Anantapur', '9'],
    ['Nendran', 'Kerala', 'Thrissur', '8']
];

cases.forEach(([v, s, d, m]) => {
    const res = cd.getSuitability(v, s, d, m);
    console.log(`${v.padEnd(18)} | ${s.padEnd(15)} | ${d.padEnd(10)} | score=${res.score}% | ${res.decision}`);
    if (!res.verdict.includes('[ML:')) {
        throw new Error('Expected ML tag in verdict!');
    }
});
console.log('WEB_PLANTER_ML_PASS=4/4');
