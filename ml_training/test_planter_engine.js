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

console.log('--- 1. Hybrid Consensus Test (ML + Rule Engine) ---');
cases.forEach(([v, s, d, m]) => {
    const res = cd.getSuitability(v, s, d, m);
    console.log(`${v.padEnd(18)} | ${s.padEnd(15)} | score=${res.score}% | ${res.verdict}`);
    if (!res.verdict.includes('[Hybrid')) throw new Error('Expected Hybrid tag');
});

console.log('\n--- 2. Fault-Tolerance Test: Corrupted/Wrong ML Guess -> Rule-Guard Override ---');
const realPredict = sandbox.window.PlanterMLEngine.predict;
sandbox.window.PlanterMLEngine.predict = () => ({
    predictedClass: 'HIGHLY_SUITABLE',
    classConfidencePct: 62.0,
    score: 96,
    inferenceTimeMs: 0.1
});
const guarded = cd.getSuitability('Matti', 'Maharashtra', 'Pune', '4');
console.log(`Faulty ML predicted 96% HIGHLY_SUITABLE for Matti in Pune -> Final verified result: score=${guarded.score}% | ${guarded.decision} | ${guarded.verdict}`);
if (guarded.decision !== 'NOT RECOMMENDED / HIGH RISK' || !guarded.verdict.includes('Rule-Guard Verified')) {
    throw new Error('Rule-Guard failed to catch wrong ML guess!');
}
sandbox.window.PlanterMLEngine.predict = realPredict;

console.log('\nHYBRID_PLANTER_PASS=ALL');
