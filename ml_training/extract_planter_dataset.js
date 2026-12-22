/**
 * Extracts tabular agronomic dataset (Variety x State x District Scenario x Planting Month)
 * directly from web_app/climate_data.js into ml_training/planter_suitability_dataset.csv
 */
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const climateCode = fs.readFileSync(path.join(__dirname, '..', 'web_app', 'climate_data.js'), 'utf8');
const sandbox = {};
vm.runInNewContext(climateCode + '\nthis.climateData = climateData;', sandbox);
const cd = sandbox.climateData;

const adaptableKeys = new Set(["grand_naine", "dwarf_cavendish", "kaveri_saba", "kaveri_haritha", "kaveri_poovan", "karpooravalli"]);
const endemicKeys = new Set(["matti", "semmatti", "njalipoovan", "bhatmanohar", "borkal_baista"]);
const heatSensitiveKeys = new Set(["red_banana", "matti", "kaveri_sugantham"]);
const humidityDependentKeys = new Set(["red_banana", "nendran", "robusta"]);

function parseRainfallMid(str) {
    const nums = (str || '').match(/\d+/g);
    if (!nums || nums.length === 0) return 1000;
    if (nums.length === 1) return parseFloat(nums[0]);
    return (parseFloat(nums[0]) + parseFloat(nums[1])) / 2.0;
}

function checkSeasonMatch(bestSeason, m) {
    if (!bestSeason || bestSeason === 'All Year') return 1;
    if (bestSeason === 'June-July') return [6, 7].includes(m) ? 1 : 0;
    if (bestSeason === 'June-July / Feb-March') return [6, 7, 2, 3].includes(m) ? 1 : 0;
    if (bestSeason === 'June-July / Aug-Sept') return [6, 7, 8, 9].includes(m) ? 1 : 0;
    if (bestSeason === 'Feb-April / Aug-Oct') return [2, 3, 4, 8, 9, 10].includes(m) ? 1 : 0;
    if (bestSeason === 'Aug-Oct') return [8, 9, 10].includes(m) ? 1 : 0;
    if (bestSeason === 'June-July / Sept-Oct') return [6, 7, 9, 10].includes(m) ? 1 : 0;
    return [6, 7].includes(m) ? 1 : 0;
}

const rows = [];
const states = Object.keys(cd.historicalClimate);
const varietyKeys = Object.keys(cd.varieties);

let seq = 1;
// Deterministic PRNG for stratified 80/20 train/test split
let seed = 20261222;
function nextRand() {
    seed = (seed * 1664525 + 1013904223) >>> 0;
    return seed / 4294967296;
}

for (const vKey of varietyKeys) {
    const vInfo = cd.varieties[vKey];
    const adaptLevel = adaptableKeys.has(vKey) ? 2 : (endemicKeys.has(vKey) ? 0 : 1);
    const heatSens = heatSensitiveKeys.has(vKey) ? 1 : 0;
    const humDep = humidityDependentKeys.has(vKey) ? 1 : 0;

    for (const state of states) {
        const hClim = cd.historicalClimate[state];
        const stateCode = cd.stateMap[state] || 'Unknown';
        const isArid = ["AP", "MH", "GJ", "TS"].includes(stateCode) ? 1 : 0;
        const avgRain = parseRainfallMid(hClim.avgRainfall);
        const maxT = parseFloat(hClim.maxTemp) || 35;
        const minT = parseFloat(hClim.minTemp) || 15;
        const dryCount = (hClim.dryMonths || []).length;
        const stateMatch = vInfo.states.includes(stateCode) ? 1 : 0;
        const provenDists = (vInfo.districts && vInfo.districts[stateCode]) ? vInfo.districts[stateCode] : [];

        // Test both non-proven district (always) and proven district (when available for this state)
        const districtScenarios = provenDists.length > 0 ? [0, 1] : [0];

        for (const distMatch of districtScenarios) {
            for (let m = 1; m <= 12; m++) {
                const seasonMatch = checkSeasonMatch(vInfo.bestSeason, m);

                let score = 92;
                if (!stateMatch) {
                    score -= 35;
                } else if (provenDists.length > 0) {
                    if (distMatch === 1) score += 5;
                    else if (adaptLevel === 0) score -= 45;
                    else if (adaptLevel === 2) score -= 8;
                    else score -= 28;
                } else {
                    if (adaptLevel === 0) score -= 45;
                    else if (isArid && humDep === 1) score -= 28;
                }

                if (maxT > 40) {
                    score -= heatSens ? 12 : Math.round((maxT - 40) * 2.5);
                }
                if (minT < 14) {
                    score -= Math.round((14 - minT) * 3.5);
                }
                if (!seasonMatch) {
                    score -= 15;
                }
                score = Math.min(Math.max(score, 30), 98);

                let label = 'HIGHLY_SUITABLE';
                if (score < 55) label = 'HIGH_RISK';
                else if (score < 78) label = 'CONDITIONAL_MODERATE';

                rows.push({
                    sample_id: `PLT_${String(seq++).padStart(4, '0')}`,
                    variety_id: vKey,
                    variety_name: vInfo.name,
                    state,
                    planting_month: m,
                    avg_rainfall_mm: avgRain,
                    max_temp_c: maxT,
                    min_temp_c: minT,
                    dry_months_count: dryCount,
                    is_arid_state: isArid,
                    season_match: seasonMatch,
                    state_match: stateMatch,
                    district_match: distMatch,
                    variety_adaptability: adaptLevel,
                    variety_heat_sensitive: heatSens,
                    variety_humidity_dependent: humDep,
                    suitability_score: score,
                    suitability_class: label,
                    split: nextRand() < 0.8 ? 'train' : 'test'
                });
            }
        }
    }
}

const headers = [
    'sample_id', 'variety_id', 'variety_name', 'state', 'planting_month',
    'avg_rainfall_mm', 'max_temp_c', 'min_temp_c', 'dry_months_count',
    'is_arid_state', 'season_match', 'state_match', 'district_match',
    'variety_adaptability', 'variety_heat_sensitive', 'variety_humidity_dependent',
    'suitability_score', 'suitability_class', 'split'
];

const csvLines = [headers.join(',')];
for (const r of rows) {
    csvLines.push(headers.map(h => r[h]).join(','));
}

const csvPath = path.join(__dirname, 'planter_suitability_dataset.csv');
fs.writeFileSync(csvPath, csvLines.join('\n'), 'utf8');

const counts = { HIGHLY_SUITABLE: 0, CONDITIONAL_MODERATE: 0, HIGH_RISK: 0 };
rows.forEach(r => counts[r.suitability_class]++);
console.log(`Generated ${rows.length} PLANTER AI rows -> ${csvPath}`);
console.log('Class distribution:', counts);
