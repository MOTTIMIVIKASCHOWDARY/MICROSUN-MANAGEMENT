const fs = require('fs');
const path = require('path');

const recs = JSON.parse(
    fs.readFileSync(path.join(__dirname, 'extracted_leaf_features.json'), 'utf8').replace(/^\uFEFF/, '')
);
require(path.join(__dirname, '..', 'web_app', 'banana_ml_engine.js'));

const ml = globalThis.BananaMLEngine;
let ok = 0, tot = 0;
recs.forEach((r, i) => {
    if (i % 5 === 0) {
        tot++;
        const p = ml.predictFromFeatureVector(r.features);
        if (p.diseaseId === r.label) ok++;
        console.log(
            r.source.padEnd(26),
            'true=' + r.label.padEnd(18),
            'pred=' + p.diseaseId.padEnd(18),
            p.confidencePct + '%',
            'z=' + p.oodRmsZ + (p.isOutOfDistribution ? ' [OOD]' : ''),
            'features(chl=' + p.features.chlorosisPct + '%, grn=' + p.features.healthyGreenPct + '%, nec=' + p.features.darkNecrosisPct + '%)'
        );
    }
});
console.log('FULL_IMAGE_PASS=' + ok + '/' + tot);
