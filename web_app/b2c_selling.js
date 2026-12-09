// B2C Produce Selling - Direct Farmgate Marketplace Engine

const BANANA_VARIETIES_24 = [
    { name: "Grand Naine (G9) - Export Standard", tag: "Export Standard", icon: "🍌" },
    { name: "Robusta (Harichhal)", tag: "Commercial", icon: "🍌" },
    { name: "Nendran (Ethakkaya)", tag: "Chips Grade", icon: "🍌" },
    { name: "Red Banana (Seevazhai)", tag: "Premium", icon: "🍌" },
    { name: "Poovan (Mysore)", tag: "Table", icon: "🍌" },
    { name: "Rasthali (Silk)", tag: "Aromatic", icon: "🍌" },
    { name: "Yelakki (Cardamom)", tag: "Mini Table", icon: "🍌" },
    { name: "Monthan (Raw Cooking)", tag: "Cooking", icon: "🍌" },
    { name: "Karpuravalli", tag: "High Sugar", icon: "🍌" },
    { name: "Pachanadan", tag: "Drought", icon: "🍌" },
    { name: "Sirumalai Hill (GI)", tag: "GI Certified", icon: "🍌" },
    { name: "Giant Governor", tag: "High Yield", icon: "🍌" },
    { name: "Ney Poovan (Elakki)", tag: "Fragrant", icon: "🍌" },
    { name: "Matti Banana (GI)", tag: "Medicinal", icon: "🍌" },
    { name: "Champa (Desi Banana)", tag: "Desi", icon: "🍌" },
    { name: "Srimanti", tag: "Tissue Culture", icon: "🍌" },
    { name: "Kanthali", tag: "Regional", icon: "🍌" },
    { name: "Dwarf Cavendish", tag: "Benchmark", icon: "🍌" },
    { name: "Malbhog (Bihar Special)", tag: "Bihar GI", icon: "🍌" },
    { name: "Grand Naine Class A+", tag: "Export A+", icon: "🍌" },
    { name: "Virupakshi (Kodaikanal)", tag: "Hill GI", icon: "🍌" },
    { name: "Kamalapur Red (GI)", tag: "Karnataka GI", icon: "🍌" },
    { name: "Nanjanagud Rasabale (GI)", tag: "Heritage GI", icon: "🍌" },
    { name: "Chengalikodan Nendran (GI)", tag: "Thrissur GI", icon: "🍌" }
];

const VERIFIED_BUYERS = [
    {
        id: "b1",
        name: "Reliance Fresh / Smart Bazaar",
        category: "Supermarket",
        avatar: "🏬",
        contactName: "Reliance Procurement Officer",
        phone: "+91 9842001122",
        email: "procurement@reliancefresh.in",
        upi: "reliancefresh@upi",
        requiredVariety: "Grand Naine (G9) - Export Standard",
        minQty: "3.0 Tons",
        offeredPriceTon: 39500,
        offeredPriceKg: 39.5,
        location: "Koyambedu Hub, Chennai / Bengaluru",
        paymentTerm: "⚡ 100% Instant Escrow upon Quality Inspection",
        verifiedTag: "Verified Retail Giant",
        grade: "Grade A+ (Export Premium)"
    },
    {
        id: "b2",
        name: "BigBasket Direct Procure",
        category: "Supermarket",
        avatar: "🛒",
        contactName: "BigBasket Sourcing Lead",
        phone: "+91 9842105544",
        email: "procure@bigbasket.com",
        upi: "bigbasket.procure@upi",
        requiredVariety: "Robusta (Harichhal)",
        minQty: "2.0 Tons",
        offeredPriceTon: 36800,
        offeredPriceKg: 36.8,
        location: "Whitefield, Bengaluru & Hyderabad",
        paymentTerm: "⚡ Same Day Bank Transfer",
        verifiedTag: "Verified E-Grocery",
        grade: "Grade A (Supermarket Ready)"
    },
    {
        id: "b3",
        name: "Hotels & Resorts Association (ITC & Taj)",
        category: "Hotel Chain",
        avatar: "🏨",
        contactName: "ITC / Taj Executive Chef",
        phone: "+91 9842337711",
        email: "procurement@itchotels.com",
        upi: "itc.hospitality@upi",
        requiredVariety: "Red Banana (Seevazhai)",
        minQty: "0.5 Tons",
        offeredPriceTon: 62000,
        offeredPriceKg: 62.0,
        location: "Trichy & Madurai / Chennai",
        paymentTerm: "⚡ Advance 50% + 50% on Loading",
        verifiedTag: "5-Star Hospitality",
        grade: "Grade A+ (Export Premium)"
    },
    {
        id: "b4",
        name: "Kerala Banana Chips & Snack Processors",
        category: "Processing",
        avatar: "🍟",
        contactName: "Kerala Processing Manager",
        phone: "+91 9842884400",
        email: "chips.factory@keralasnacks.com",
        upi: "keralafactory@upi",
        requiredVariety: "Nendran (Ethakkaya)",
        minQty: "5.0 Tons",
        offeredPriceTon: 48500,
        offeredPriceKg: 48.5,
        location: "Thrissur & Palakkad, Kerala",
        paymentTerm: "⚡ Direct UPI Escrow Payout",
        verifiedTag: "Export Snack Factory",
        grade: "Grade B (Food Processing)"
    },
    {
        id: "b5",
        name: "Saravana Bhavan Hotel Supply Network",
        category: "Hotel Chain",
        avatar: "🍲",
        contactName: "Saravana Bhavan Supply Head",
        phone: "+91 9842991133",
        email: "supply@saravanabhavan.com",
        upi: "saravanabhavan@upi",
        requiredVariety: "Poovan (Mysore)",
        minQty: "1.5 Tons",
        offeredPriceTon: 34000,
        offeredPriceKg: 34.0,
        location: "Coimbatore & Trichy",
        paymentTerm: "⚡ Direct Bank Escrow",
        verifiedTag: "Chain Restaurant",
        grade: "Grade A (Supermarket Ready)"
    },
    {
        id: "b6",
        name: "Gulf & Middle East Agro Exporters Ltd",
        category: "Exporter",
        avatar: "🚢",
        contactName: "Gulf Trade Export Director",
        phone: "+91 9842776655",
        email: "export@gulfagrotrade.com",
        upi: "gulfagro@upi",
        requiredVariety: "Grand Naine (G9)",
        minQty: "10.0 Tons",
        offeredPriceTon: 42000,
        offeredPriceKg: 42.0,
        location: "JNPT Mumbai / Tuticorin Port",
        paymentTerm: "⚡ Letter of Credit / Instant Bank Transfer",
        verifiedTag: "Certified Exporter",
        grade: "Grade A+ (Export Premium)"
    }
];

// Complete 36 States & UTs with Comprehensive Districts Data
const INDIA_ALL_STATES_DISTRICTS = [
    {
        state: "Tamil Nadu",
        hub: "Trichy / Koyambedu",
        districts: ["Trichy (Tiruchirappalli)", "Coimbatore", "Madurai", "Salem", "Theni", "Tirunelveli", "Erode", "Dindigul", "Thanjavur", "Kanyakumari", "Vellore", "Chennai (Koyambedu)", "Tuticorin", "Karur", "Namakkal", "Pudukkottai", "Cuddalore", "Villupuram", "Dharmapuri", "Krishnagiri", "Tiruppur"]
    },
    {
        state: "Karnataka",
        hub: "Bengaluru / Mysuru",
        districts: ["Mysuru", "Bengaluru Rural", "Bengaluru Urban", "Mandya", "Shivamogga", "Hassan", "Ballari", "Belagavi", "Davanagere", "Tumakuru", "Kalaburagi", "Chamarajanagar", "Chikkamagaluru", "Udupi", "Dakshina Kannada", "Kolar", "Bagalkote"]
    },
    {
        state: "Andhra Pradesh",
        hub: "Guntur / Vijayawada",
        districts: ["Guntur", "Anantapur", "YSR Kadapa", "Kurnool", "East Godavari", "West Godavari", "Chittoor", "Tirupati", "NTR (Vijayawada)", "Krishna", "Visakhapatnam", "Vizianagaram", "Srikakulam", "Prakasam", "Nellore", "Nandyal"]
    },
    {
        state: "Telangana",
        hub: "Hyderabad Kothapet",
        districts: ["Khammam", "Hyderabad (Kothapet)", "Rangareddy", "Warangal", "Karimnagar", "Nizamabad", "Mahabubnagar", "Nalgonda", "Medak", "Siddipet", "Bhadradri Kothagudem", "Adilabad", "Mancherial", "Jagtial"]
    },
    {
        state: "Maharashtra",
        hub: "Jalgaon / Solapur",
        districts: ["Jalgaon", "Solapur", "Pune", "Nashik", "Kolhapur", "Ahmednagar", "Sangli", "Satara", "Nagpur", "Chhatrapati Sambhaji Nagar", "Nanded", "Amravati", "Dhule", "Nandurbar", "Mumbai (Vashi APMC)"]
    },
    {
        state: "Kerala",
        hub: "Thrissur / Palakkad",
        districts: ["Thrissur", "Palakkad", "Wayanad", "Kozhikode", "Ernakulam (Kochi)", "Thiruvananthapuram", "Kottayam", "Kannur", "Malappuram", "Kollam", "Alappuzha", "Idukki", "Pathanamthitta", "Kasaragod"]
    },
    {
        state: "Gujarat",
        hub: "Surat / Vadodara",
        districts: ["Surat", "Bharuch", "Vadodara", "Anand", "Navsari", "Valsad", "Narmada", "Kheda", "Ahmedabad", "Rajkot", "Bhavnagar", "Junagadh", "Jamnagar", "Mehsana"]
    },
    {
        state: "Uttar Pradesh",
        hub: "Lucknow / Varanasi",
        districts: ["Lucknow", "Varanasi", "Gorakhpur", "Barabanki", "Kaushambi", "Ayodhya", "Prayagraj", "Kanpur", "Agra", "Bareilly", "Meerut", "Aligarh", "Basti", "Ghazipur"]
    },
    {
        state: "Bihar",
        hub: "Hajipur / Patna",
        districts: ["Vaishali (Hajipur)", "Patna", "Samastipur", "Muzaffarpur", "Bhagalpur", "Begusarai", "Nalanda", "Purnia", "Katihar", "Gaya", "Darbhanga", "Madhubani"]
    },
    {
        state: "West Bengal",
        hub: "Kolkata Koley",
        districts: ["Hooghly", "Nadia", "North 24 Parganas", "South 24 Parganas", "Murshidabad", "Burdwan", "Malda", "Jalpaiguri", "Siliguri", "Bankura", "Howrah", "Kolkata"]
    },
    {
        state: "Madhya Pradesh",
        hub: "Burhanpur / Indore",
        districts: ["Burhanpur", "Khandwa", "Khargone", "Barwani", "Dhar", "Indore", "Bhopal", "Ujjain", "Jabalpur", "Gwalior", "Sagar", "Rewa"]
    },
    {
        state: "Odisha",
        hub: "Bhubaneswar / Cuttack",
        districts: ["Cuttack", "Khordha (Bhubaneswar)", "Puri", "Ganjam", "Sambalpur", "Balasore", "Bargarh", "Rayagada", "Koraput", "Jajpur"]
    },
    {
        state: "Assam",
        hub: "Guwahati Agro Hub",
        districts: ["Kamrup (Guwahati)", "Goalpara", "Nagaon", "Sonitpur (Tezpur)", "Silchar", "Dibrugarh", "Barpeta", "Jorhat", "Tinsukia", "Darrang"]
    },
    {
        state: "Punjab",
        hub: "Ludhiana / Jalandhar",
        districts: ["Ludhiana", "Jalandhar", "Amritsar", "Patiala", "Bathinda", "Hoshiarpur", "Firozpur", "Sangrur", "SAS Nagar (Mohali)"]
    },
    {
        state: "Haryana",
        hub: "Karnal / Gurugram",
        districts: ["Karnal", "Kurukshetra", "Ambala", "Sonipat", "Hisar", "Rohtak", "Gurugram", "Faridabad", "Panipat", "Yamunanagar"]
    },
    {
        state: "Rajasthan",
        hub: "Kota / Jaipur",
        districts: ["Kota", "Baran", "Jhalawar", "Bundi", "Jaipur", "Udaipur", "Jodhpur", "Chittorgarh", "Ajmer", "Bhilwara", "Alwar"]
    },
    {
        state: "Delhi NCR",
        hub: "Azadpur APMC",
        districts: ["Azadpur APMC Center", "North Delhi", "South Delhi", "East Delhi", "West Delhi", "New Delhi", "Ghazipur Terminal Mandi", "Okhla Mandi"]
    },
    {
        state: "Chhattisgarh",
        hub: "Raipur Hub",
        districts: ["Raipur", "Durg", "Bilaspur", "Rajnandgaon", "Bastar", "Korba", "Raigarh", "Dhamtari"]
    },
    {
        state: "Jharkhand",
        hub: "Ranchi Hub",
        districts: ["Ranchi", "Jamshedpur", "Dhanbad", "Bokaro", "Hazaribagh", "Deoghar", "Giridih"]
    },
    {
        state: "Uttarakhand",
        hub: "Dehradun Hub",
        districts: ["Dehradun", "Haridwar", "Udham Singh Nagar", "Nainital (Haldwani)", "Almora", "Pauri Garhwal"]
    },
    {
        state: "Himachal Pradesh",
        hub: "Shimla Hub",
        districts: ["Kangra", "Mandi", "Shimla", "Solan", "Sirmaur", "Una", "Kullu"]
    },
    {
        state: "Goa",
        hub: "Panaji / Margao",
        districts: ["North Goa (Panaji)", "South Goa (Margao)"]
    },
    {
        state: "Tripura",
        hub: "Agartala Hub",
        districts: ["West Tripura (Agartala)", "Gomati", "South Tripura", "North Tripura"]
    },
    {
        state: "Meghalaya",
        hub: "Shillong Hub",
        districts: ["East Khasi Hills (Shillong)", "West Garo Hills (Tura)", "Ri-Bhoi"]
    },
    {
        state: "Manipur",
        hub: "Imphal Hub",
        districts: ["Imphal West", "Imphal East", "Bishnupur", "Thoubal", "Churachandpur"]
    },
    {
        state: "Nagaland",
        hub: "Dimapur Hub",
        districts: ["Dimapur", "Kohima", "Mokokchung", "Wokha", "Mon"]
    },
    {
        state: "Mizoram",
        hub: "Aizawl Hub",
        districts: ["Aizawl", "Lunglei", "Champhai", "Kolasib"]
    },
    {
        state: "Arunachal Pradesh",
        hub: "Itanagar Hub",
        districts: ["Papum Pare (Itanagar)", "East Siang (Pasighat)", "West Kameng", "Changlang"]
    },
    {
        state: "Sikkim",
        hub: "Gangtok Hub",
        districts: ["East Sikkim (Gangtok)", "West Sikkim", "South Sikkim", "North Sikkim"]
    },
    {
        state: "Jammu & Kashmir",
        hub: "Srinagar / Jammu",
        districts: ["Jammu", "Srinagar", "Anantnag", "Baramulla", "Pulwama", "Kathua", "Udhampur"]
    },
    {
        state: "Ladakh",
        hub: "Leh Hub",
        districts: ["Leh", "Kargil"]
    },
    {
        state: "Puducherry",
        hub: "Puducherry Hub",
        districts: ["Puducherry", "Karaikal", "Mahe", "Yanam"]
    },
    {
        state: "Chandigarh",
        hub: "Chandigarh APMC",
        districts: ["Chandigarh Sector 26 APMC", "Manimajra Mandi"]
    },
    {
        state: "Andaman and Nicobar Islands",
        hub: "Port Blair Hub",
        districts: ["South Andaman (Port Blair)", "North & Middle Andaman", "Nicobar"]
    },
    {
        state: "Dadra and Nagar Haveli and Daman and Diu",
        hub: "Silvassa / Daman",
        districts: ["Silvassa", "Daman", "Diu"]
    },
    {
        state: "Lakshadweep",
        hub: "Kavaratti Hub",
        districts: ["Kavaratti", "Agatti", "Andrott"]
    }
];

// Distinct Roles for SELL mode vs BUY mode
const ROLES_SELL = [
    { value: "Farmer", label: "🌾 Farmer (Grower / Producer)", defaultName: "Ramu (Farmer)", email: "ramu.farmer@microsun.ai", upi: "9842109876@upi" },
    { value: "Cooperative Society", label: "🌱 Cooperative Society / FPO", defaultName: "Kaveri Delta FPO Chairman", email: "fpo.kaveri@microsun.ai", upi: "fpo.kaveri@upi" },
    { value: "GI Tag Certified Grower", label: "🍌 GI Tag Certified Grower", defaultName: "Sirumalai Heritage Grower", email: "sirumalai.gi@microsun.ai", upi: "sirumalai@upi" },
    { value: "Plantation Estate", label: "🏡 Plantation Estate Owner", defaultName: "Anamalai Estate Manager", email: "anamalai.estate@microsun.ai", upi: "anamalai@upi" }
];

const ROLES_BUY = [
    { value: "Fresh / Smart Bazaar", label: "🏬 Fresh / Smart Bazaar", defaultName: "Reliance Procurement Officer", email: "procurement@reliance.com", upi: "reliance.procure@upi" },
    { value: "Hotels & Resorts Association", label: "🏨 Hotels & Resorts (ITC & Taj)", defaultName: "ITC / Taj Executive Chef", email: "procurement@itchotels.com", upi: "itc.hospitality@upi" },
    { value: "Chips & Snack Processors", label: "🍟 Chips & Snack Processors", defaultName: "Kerala Processing Manager", email: "chips.factory@keralasnacks.com", upi: "keralafactory@upi" },
    { value: "Gulf & Middle East Agro Exporters", label: "🚢 Gulf Agro Exporters", defaultName: "Gulf Trade Export Director", email: "export@gulfagrotrade.com", upi: "gulfagro@upi" },
    { value: "Hotel Supply Network", label: "🍲 Hotel Supply Network", defaultName: "Saravana Bhavan Supply Head", email: "supply@saravanabhavan.com", upi: "saravanabhavan@upi" },
    { value: "Verified Wholesale Trader", label: "🛒 Wholesale APMC Trader", defaultName: "APMC Licensed Trader", email: "trader@apmcmarket.com", upi: "apmc.trader@upi" }
];

// Distinct Logistics for SELL mode vs BUY mode
const LOGISTICS_SELL_MODES = [
    { value: "Farmgate Pickup (Buyer Logistics)", label: "🚜 Farmgate Pickup (Buyer Logistics)" },
    { value: "Self-Transport to Hub (+Bonus)", label: "🚛 Self-Transport to Hub (+Bonus)" },
    { value: "Cold Chain Container", label: "❄️ Cold Chain Container" },
    { value: "Doorstep Warehouse Delivery", label: "📦 Doorstep Warehouse Delivery" }
];

const LOGISTICS_BUY_MODES = [
    { value: "Truck Pickup at Farmgate", label: "🚛 Truck Pickup at Farmgate" },
    { value: "Direct Warehouse Delivery", label: "🏬 Direct Warehouse Delivery" },
    { value: "Cold Storage Container", label: "❄️ Cold Storage Container" },
    { value: "Port / Dock Container Delivery", label: "🚢 Port / Dock Container Delivery" }
];

let activeBuyers = [...VERIFIED_BUYERS];
let currentTradeMode = 'SELL'; // 'SELL' or 'BUY'

document.addEventListener('DOMContentLoaded', () => {
    initFormSelects();
    renderBuyers(activeBuyers);

    // Live Real-Time Firestore Synchronization for Marketplace Orders
    if (typeof listenToB2COrdersInFirestore === 'function') {
        listenToB2COrdersInFirestore((remoteOrders) => {
            if (remoteOrders && remoteOrders.length > 0) {
                remoteOrders.forEach(remOrder => {
                    const idx = VERIFIED_BUYERS.findIndex(b => b.id === remOrder.id);
                    if (idx >= 0) {
                        VERIFIED_BUYERS[idx] = { ...VERIFIED_BUYERS[idx], ...remOrder };
                    } else {
                        VERIFIED_BUYERS.unshift(remOrder);
                    }
                });
                filterBuyers();
            }
        });
    }

    // Set default harvest readiness date (today + 3 days)
    const today = new Date();
    today.setDate(today.getDate() + 3);
    const dateStr = today.toISOString().split('T')[0];
    const inpDate = document.getElementById('inpHarvestDate');
    if (inpDate) inpDate.value = dateStr;
});

/* ==========================================
   INITIALIZE & POPULATE SELECT DROPDOWNS
   ========================================== */
function initFormSelects() {
    // 1. Populate Varieties Select (24 varieties)
    const selVariety = document.getElementById('selCropVariety');
    if (selVariety) {
        selVariety.innerHTML = BANANA_VARIETIES_24.map(v => 
            `<option value="${v.name}">${v.icon} ${v.name} [${v.tag}]</option>`
        ).join('');
    }

    // 2. Populate Roles Select for SELL mode
    populateRolesSelect('SELL');

    // 3. Populate Logistics Select for SELL mode
    populateLogisticsSelect('SELL');

    // 4. Populate States Select (All 36 States & UTs)
    const selState = document.getElementById('selStateLocation');
    if (selState) {
        selState.innerHTML = INDIA_ALL_STATES_DISTRICTS.map(s => 
            `<option value="${s.state}">${s.state}</option>`
        ).join('');
        selState.value = "Tamil Nadu";
    }

    // 5. Populate Districts for Tamil Nadu
    populateDistrictsForState("Tamil Nadu");
}

function populateRolesSelect(mode) {
    const selRole = document.getElementById('selUserRole');
    if (!selRole) return;
    const list = mode === 'SELL' ? ROLES_SELL : ROLES_BUY;
    selRole.innerHTML = list.map(r => `<option value="${r.value}">${r.label}</option>`).join('');
    handleRoleChange();
}

function populateLogisticsSelect(mode) {
    const selLogistics = document.getElementById('selLogisticsMode');
    if (!selLogistics) return;
    const list = mode === 'SELL' ? LOGISTICS_SELL_MODES : LOGISTICS_BUY_MODES;
    selLogistics.innerHTML = list.map(l => `<option value="${l.value}">${l.label}</option>`).join('');
}

function populateDistrictsForState(stateName) {
    const selDist = document.getElementById('selDistrictLocation');
    if (!selDist) return;
    const stateObj = INDIA_ALL_STATES_DISTRICTS.find(s => s.state === stateName) || INDIA_ALL_STATES_DISTRICTS[0];
    selDist.innerHTML = stateObj.districts.map(d => `<option value="${d}">${d}</option>`).join('');
}

function handleStateChange() {
    const selState = document.getElementById('selStateLocation');
    if (selState) {
        populateDistrictsForState(selState.value);
    }
}

function handleRoleChange() {
    const selRole = document.getElementById('selUserRole');
    const inpName = document.getElementById('inpContactName');
    const inpEmail = document.getElementById('inpUserEmail');
    const inpUpi = document.getElementById('inpUpiId');
    if (!selRole) return;

    const list = currentTradeMode === 'SELL' ? ROLES_SELL : ROLES_BUY;
    const roleObj = list.find(r => r.value === selRole.value);
    if (roleObj) {
        if (inpName) inpName.value = roleObj.defaultName;
        if (inpEmail) inpEmail.value = roleObj.email;
        if (inpUpi) inpUpi.value = roleObj.upi;
    }
}

/* ==========================================
   TRADE MODE (SELL / BUY) SWITCHER
   ========================================== */
function switchTradeMode(mode) {
    currentTradeMode = mode;
    const btnSell = document.getElementById('btnModeSell');
    const btnBuy = document.getElementById('btnModeBuy');
    const submitBtn = document.getElementById('btnSubmitForm');
    const studioTitle = document.getElementById('studioCardTitle');
    const lblContactName = document.getElementById('lblContactName');
    const lblQuantity = document.getElementById('lblQuantity');
    const lblDirectPrice = document.getElementById('lblDirectPrice');
    const lblDate = document.getElementById('lblDate');
    const lblState = document.getElementById('lblState');
    const lblRoleHeader = document.getElementById('lblRoleHeader');
    const lblUserEmail = document.getElementById('lblUserEmail');
    const lblUpi = document.getElementById('lblUpiId');
    const photoGrp = document.getElementById('photoUploadGroup');
    const txtAdvLabel = document.getElementById('txtAdvancedBtnLabel');

    if (mode === 'SELL') {
        if (btnSell) {
            btnSell.className = "mode-toggle-btn active";
            btnSell.style.background = "linear-gradient(135deg, #2e7d32, #1b5e20)";
            btnSell.style.color = "#ffffff";
            btnSell.style.boxShadow = "0 4px 15px rgba(46, 125, 50, 0.4)";
        }
        if (btnBuy) {
            btnBuy.className = "mode-toggle-btn";
            btnBuy.style.background = "transparent";
            btnBuy.style.color = "#000000";
            btnBuy.style.boxShadow = "none";
        }
        if (studioTitle) studioTitle.textContent = "🚜 Create Direct B2C Harvest (Farmer / Grower Direct)";
        if (submitBtn) {
            submitBtn.textContent = "🚀 Publish Harvest to Verified Buyers";
            submitBtn.style.background = "linear-gradient(135deg, #2e7d32, #1b5e20)";
        }
        if (lblRoleHeader) lblRoleHeader.textContent = "👤 Who You Are (Producer / Grower Role)";
        if (lblContactName) lblContactName.textContent = "📝 Name of Seller";
        if (lblQuantity) lblQuantity.textContent = "Available Qty (Tons)";
        if (lblDirectPrice) lblDirectPrice.textContent = "Direct Selling Price (₹/Ton)";
        if (lblDate) lblDate.textContent = "Harvest Readiness Date";
        if (lblState) lblState.textContent = "Farm Location State";

        if (photoGrp) photoGrp.style.display = 'block';
        if (txtAdvLabel) txtAdvLabel.textContent = "Click to Access More Options (Email, Direct Escrow UPI, Batch Photos)";
        if (lblUserEmail) lblUserEmail.textContent = "✉️ Direct Contact Email";
        if (lblUpi) lblUpi.textContent = "💳 Direct UPI ID (For Instant Escrow Payout)";

        populateRolesSelect('SELL');
        populateLogisticsSelect('SELL');
    } else {
        // BUY Mode
        if (btnBuy) {
            btnBuy.className = "mode-toggle-btn active";
            btnBuy.style.background = "linear-gradient(135deg, #1565c0, #0d47a1)";
            btnBuy.style.color = "#ffffff";
            btnBuy.style.boxShadow = "0 4px 15px rgba(21, 101, 192, 0.4)";
        }
        if (btnSell) {
            btnSell.className = "mode-toggle-btn";
            btnSell.style.background = "transparent";
            btnSell.style.color = "#000000";
            btnSell.style.boxShadow = "none";
        }
        if (studioTitle) studioTitle.textContent = "🛒 Post Direct Buying Requirement (Bulk Buyers & Exporters)";
        if (submitBtn) {
            submitBtn.textContent = "🛒 Post Direct Procurement Requirement";
            submitBtn.style.background = "linear-gradient(135deg, #1565c0, #0d47a1)";
        }
        if (lblRoleHeader) lblRoleHeader.textContent = "👤 Buyer Entity Category";
        if (lblContactName) lblContactName.textContent = "📝 Name of Buyer / Officer";
        if (lblQuantity) lblQuantity.textContent = "Required Procurement Qty (Tons)";
        if (lblDirectPrice) lblDirectPrice.textContent = "Target Buying Offer Price (₹/Ton)";
        if (lblDate) lblDate.textContent = "Required Procurement Deadline Date";
        if (lblState) lblState.textContent = "Delivery Destination State";

        if (photoGrp) photoGrp.style.display = 'none';
        if (txtAdvLabel) txtAdvLabel.textContent = "Click to Access More Options (Email, Direct Escrow UPI Payment)";
        if (lblUserEmail) lblUserEmail.textContent = "✉️ Direct Procurement Email";
        if (lblUpi) lblUpi.textContent = "💳 Direct Buyer UPI / Escrow Account";

        populateRolesSelect('BUY');
        populateLogisticsSelect('BUY');
    }
}

/* ==========================================
   TOGGLE ADVANCED / MORE OPTIONS ACCORDION
   ========================================== */
function toggleAdvancedOptions() {
    const panel = document.getElementById('advancedOptionsPanel');
    const icon = document.getElementById('txtExpandIcon');
    const btn = document.getElementById('btnToggleAdvanced');
    if (!panel) return;

    if (panel.style.display === 'none' || panel.style.display === '') {
        panel.style.display = 'block';
        if (icon) icon.textContent = '▲';
        if (btn) btn.style.background = '#e8f5e9';
    } else {
        panel.style.display = 'none';
        if (icon) icon.textContent = '▼';
        if (btn) btn.style.background = 'rgba(255, 255, 255, 0.75)';
    }
}

/* ==========================================
   PHOTO UPLOAD & REMOVAL HANDLER
   ========================================== */
function handlePhotoSelected(event) {
    const file = event.target.files[0];
    if (file) {
        const reader = new FileReader();
        reader.onload = function(e) {
            const previewCont = document.getElementById('photoPreviewContainer');
            const previewImg = document.getElementById('imgPreview');
            const txtName = document.getElementById('txtPhotoName');
            if (previewCont && previewImg && txtName) {
                previewImg.src = e.target.result;
                txtName.textContent = file.name;
                previewCont.style.display = 'flex';
            }
        };
        reader.readAsDataURL(file);
    }
}

function removePhoto() {
    const inp = document.getElementById('inpBatchPhoto');
    if (inp) inp.value = '';
    const previewCont = document.getElementById('photoPreviewContainer');
    if (previewCont) previewCont.style.display = 'none';
}

/* ==========================================
   BUYERS MARKETPLACE GRID & ORDER PLACEMENT
   ========================================== */
function renderBuyers(buyersList) {
    const grid = document.getElementById('buyerCardsGrid');
    const countSpan = document.getElementById('buyerCount');
    if (!grid) return;

    if (countSpan) countSpan.textContent = buyersList.length;

    if (buyersList.length === 0) {
        grid.innerHTML = `
            <div style="grid-column: 1/-1; text-align: center; padding: 2rem; background: rgba(255,255,255,0.4); border-radius: 16px; font-weight: 800;">
                No orders found for the selected category filter.
            </div>
        `;
        return;
    }

    grid.innerHTML = buyersList.map(buyer => {
        const isFarmerOffer = (buyer.tradeMode === 'SELL') || 
                              (buyer.category === 'Farmer Live Offer') || 
                              (buyer.verifiedTag && buyer.verifiedTag.includes('FARMER'));

        const isBuyMode = !isFarmerOffer;

        const badgeBg = isBuyMode 
            ? 'linear-gradient(135deg, #1565c0, #0d47a1)'  // BLUE for BUY Mode
            : 'linear-gradient(135deg, #2e7d32, #1b5e20)'; // GREEN for SELL Mode

        const tagBg = isBuyMode ? 'rgba(21, 101, 192, 0.15)' : 'rgba(46, 125, 50, 0.15)';
        const tagColor = isBuyMode ? '#0d47a1' : '#1b5e20';
        const cardBorder = isBuyMode ? 'rgba(21, 101, 192, 0.5)' : 'rgba(46, 125, 50, 0.5)';
        const btnBg = isBuyMode 
            ? 'linear-gradient(135deg, #1565c0, #0d47a1)' 
            : 'linear-gradient(135deg, #2e7d32, #1b5e20)';

        const btnText = isBuyMode 
            ? `⚡ Direct Sell to Buyer (₹ ${buyer.offeredPriceTon.toLocaleString()}/Ton)` 
            : `🛒 Direct Buy Offer (₹ ${buyer.offeredPriceTon.toLocaleString()}/Ton)`;

        let shortGrade = buyer.grade || 'Grade A';
        if (shortGrade.includes('Grade A+')) shortGrade = 'Grade A+';
        else if (shortGrade.includes('Grade A')) shortGrade = 'Grade A';
        else if (shortGrade.includes('Grade B')) shortGrade = 'Grade B';

        let locState = buyer.location || 'Pan India';
        let locPickup = 'Express Pickup';
        if (locState.includes('(')) {
            const parts = locState.split('(');
            locState = parts[0].trim();
            locPickup = parts[1].replace(')', '').trim();
        }

        let cleanContactPerson = buyer.contactName || buyer.name || 'Verified Representative';
        cleanContactPerson = cleanContactPerson.replace(/\s*\(\+?[0-9\s-]+\)/g, '').trim();
        if (cleanContactPerson.startsWith('Harvest Listing:') || cleanContactPerson.startsWith('Buying Requirement:') || cleanContactPerson.startsWith('Buying Order:')) {
            cleanContactPerson = cleanContactPerson.replace(/Harvest Listing:|Buying Requirement:|Buying Order:/g, '').trim();
        }

        let cleanPhone = buyer.phone || buyer.mobileNumber || '+91 9842001122';
        if (!cleanPhone.includes('🇮🇳') && cleanPhone.includes('+91')) {
            cleanPhone = '🇮🇳 ' + cleanPhone;
        }

        const buyerEmail = buyer.email || `${cleanContactPerson.toLowerCase().replace(/[^a-z0-9]/g, '')}@microsun.ai`;
        const buyerUpi = buyer.upi || `${cleanPhone.replace(/[^0-9]/g, '').slice(-10)}@upi`;
        const buyerDistrict = buyer.district || locState;

        return `
            <div class="buyer-card" id="card_${buyer.id}" style="border: 1.8px solid ${cardBorder};">
                <div class="buyer-header">
                    <div class="buyer-avatar" style="background: ${tagBg};">${buyer.avatar}</div>
                    <div style="flex: 1;">
                        <h3 class="buyer-name">${buyer.name}</h3>
                        <span class="buyer-tag" style="background: ${tagBg}; color: ${tagColor}; font-weight: 900;">${buyer.verifiedTag}</span>
                    </div>
                    <div class="price-badge" style="background: ${badgeBg} !important; color: #ffffff !important; font-weight: 900; box-shadow: 0 4px 12px ${isBuyMode ? 'rgba(21,101,192,0.4)' : 'rgba(46,125,50,0.4)'};">
                        ₹ ${(buyer.offeredPriceTon / 1000).toFixed(1)}/Kg
                    </div>
                </div>

                <!-- Spacious 2-Column Grid Details Box -->
                <div class="buyer-details" style="background: rgba(255,255,255,0.75) !important; backdrop-filter: blur(12px); border: 1.5px solid rgba(255,255,255,0.9); border-radius: 16px; padding: 12px 14px; margin-bottom: 14px;">
                    
                    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 10px; border-bottom: 1.5px dashed rgba(0,0,0,0.12); padding-bottom: 10px; margin-bottom: 10px;">
                        <div>
                            <span style="font-size: 0.74rem; font-weight: 900; color: #555555; text-transform: uppercase; display: block; margin-bottom: 2px;">🌾 Variety</span>
                            <span style="font-size: 0.92rem; font-weight: 900; color: ${isBuyMode ? '#0d47a1' : '#1b5e20'};">${buyer.requiredVariety}</span>
                        </div>
                        <div>
                            <span style="font-size: 0.74rem; font-weight: 900; color: #555555; text-transform: uppercase; display: block; margin-bottom: 2px;">📦 Order Volume</span>
                            <span style="font-size: 0.92rem; font-weight: 900; color: #000000;">${buyer.minQty} <span style="font-size: 0.72rem; background: ${tagBg}; color: ${tagColor}; padding: 2px 6px; border-radius: 6px; font-weight: 900; margin-left: 3px;">${shortGrade}</span></span>
                        </div>
                        <div>
                            <span style="font-size: 0.74rem; font-weight: 900; color: #555555; text-transform: uppercase; display: block; margin-bottom: 2px;">📍 State & District</span>
                            <span style="font-size: 0.88rem; font-weight: 900; color: #000000;">${buyerDistrict}</span>
                        </div>
                        <div>
                            <span style="font-size: 0.74rem; font-weight: 900; color: #555555; text-transform: uppercase; display: block; margin-bottom: 2px;">🚚 Logistics</span>
                            <span style="font-size: 0.88rem; font-weight: 900; color: #000000;">${locPickup}</span>
                        </div>
                    </div>

                    <!-- Clean 4-Row Contact & Escrow Details Box -->
                    <div style="background: rgba(255, 255, 255, 0.95); border: 1px solid rgba(0,0,0,0.08); border-radius: 12px; padding: 10px 12px; font-size: 0.84rem; font-weight: 800; color: #222222; display: flex; flex-direction: column; gap: 6px;">
                        <div style="display: flex; align-items: center; justify-content: space-between; gap: 8px;">
                            <span style="color: #555555; font-size: 0.78rem; font-weight: 900; text-transform: uppercase;">👤 Contact Person</span>
                            <span style="color: #000000; font-weight: 900; text-align: right;">${cleanContactPerson}</span>
                        </div>
                        <div style="display: flex; align-items: center; justify-content: space-between; gap: 8px; border-top: 1px dashed rgba(0,0,0,0.08); padding-top: 5px;">
                            <span style="color: #555555; font-size: 0.78rem; font-weight: 900; text-transform: uppercase;">📱 Mobile Number</span>
                            <span style="color: ${tagColor}; font-weight: 900; font-size: 0.9rem; text-align: right; font-family: monospace;">${cleanPhone}</span>
                        </div>
                        <div style="display: flex; align-items: center; justify-content: space-between; gap: 8px; border-top: 1px dashed rgba(0,0,0,0.08); padding-top: 5px;">
                            <span style="color: #555555; font-size: 0.78rem; font-weight: 900; text-transform: uppercase;">✉️ Contact Email</span>
                            <span style="color: #000000; font-weight: 900; font-size: 0.82rem; text-align: right;">${buyerEmail}</span>
                        </div>
                        <div style="display: flex; align-items: center; justify-content: space-between; gap: 8px; border-top: 1px dashed rgba(0,0,0,0.08); padding-top: 5px;">
                            <span style="color: #555555; font-size: 0.78rem; font-weight: 900; text-transform: uppercase;">💳 Verified Escrow UPI</span>
                            <span style="color: #1b5e20; font-weight: 900; font-size: 0.82rem; text-align: right;">⚡ ${buyerUpi}</span>
                        </div>
                    </div>

                </div>

                <button class="btn-sell-direct" onclick="executeOrderFulfillment('${buyer.id}', '${buyer.name.replace(/'/g, "\\'")}', '${buyer.requiredVariety.replace(/'/g, "\\'")}', ${buyer.offeredPriceTon}, '${buyer.minQty}')" style="background: ${btnBg} !important; color: #ffffff !important; box-shadow: 0 4px 15px ${isBuyMode ? 'rgba(21,101,192,0.4)' : 'rgba(46,125,50,0.4)'}; font-weight: 900;">
                    ${btnText}
                </button>
            </div>
        `;
    }).join('');
}

function filterBuyers() {
    const cat = document.getElementById('selFilterCategory').value;
    if (cat === 'ALL') {
        activeBuyers = [...VERIFIED_BUYERS];
    } else {
        activeBuyers = VERIFIED_BUYERS.filter(b => b.category === cat);
    }
    renderBuyers(activeBuyers);
}

function handleCreateListing(e) {
    e.preventDefault();
    
    const selRole = document.getElementById('selUserRole');
    const roleText = selRole.options[selRole.selectedIndex].text.split('(')[0].trim();
    const contactName = document.getElementById('inpContactName').value;
    const countryCode = document.getElementById('selCountryCode').value;
    const mobile = document.getElementById('inpMobileNumber').value;
    const email = document.getElementById('inpUserEmail') ? document.getElementById('inpUserEmail').value : "ramu.farmer@microsun.ai";
    const upi = document.getElementById('inpUpiId') ? document.getElementById('inpUpiId').value : "9842109876@upi";
    const variety = document.getElementById('selCropVariety').value;
    const grade = document.getElementById('selQualityGrade').value;
    const qty = document.getElementById('inpQuantityTons').value;
    const price = document.getElementById('inpDirectPriceTon').value;
    const date = document.getElementById('inpHarvestDate').value;
    const state = document.getElementById('selStateLocation').value;
    const district = document.getElementById('selDistrictLocation').value;
    const logistics = document.getElementById('selLogisticsMode').value;

    const fullPhone = `${countryCode} ${mobile}`;
    const totalOrderVal = (parseFloat(qty) * parseFloat(price)).toLocaleString();
    const orderId = "DEAL-" + Math.floor(100000 + Math.random() * 900000);

    // Create new live order object with tradeMode attached
    const newOrder = {
        id: orderId,
        tradeMode: currentTradeMode,
        name: `${currentTradeMode === 'SELL' ? 'Harvest Listing' : 'Buying Requirement'}: ${roleText}`,
        contactName: contactName,
        phone: fullPhone,
        email: email,
        upi: upi,
        district: `${district}, ${state}`,
        category: currentTradeMode === 'SELL' ? 'Farmer Live Offer' : 'Buyer Requirement',
        avatar: currentTradeMode === 'SELL' ? '🌾' : '🛒',
        requiredVariety: variety,
        minQty: `${qty} Tons`,
        offeredPriceTon: parseFloat(price),
        offeredPriceKg: parseFloat(price) / 1000,
        location: `${district}, ${state} (${logistics})`,
        paymentTerm: `⚡ 100% Escrow | UPI: ${upi} | Date: ${date}`,
        verifiedTag: currentTradeMode === 'SELL' ? 'FARMER LISTED LIVE' : 'BUYER ORDER LIVE',
        grade: grade
    };

    // Add to top of live array
    VERIFIED_BUYERS.unshift(newOrder);
    
    // Save to Firebase Firestore in real-time
    if (typeof saveB2COrderToFirestore === 'function') {
        saveB2COrderToFirestore(newOrder);
    }
    
    // Save to user's B2C orders for live account activity sync
    try {
        let userOrders = JSON.parse(localStorage.getItem('microsun_b2c_user_orders') || '[]');
        userOrders.unshift({
            id: orderId,
            name: newOrder.name,
            variety: variety,
            requiredVariety: variety,
            qty: `${qty} Tons`,
            minQty: `${qty} Tons`,
            price: parseFloat(price),
            offeredPriceTon: parseFloat(price),
            location: newOrder.location,
            grade: grade
        });
        localStorage.setItem('microsun_b2c_user_orders', JSON.stringify(userOrders));
    } catch(e) {}

    filterBuyers();

    // Scroll down smoothly to the marketplace cards grid
    const grid = document.getElementById('buyerCardsGrid');
    if (grid) {
        grid.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }

    // Highlight newly added top card with pulsing green glow
    setTimeout(() => {
        const firstCard = document.querySelector('.buyer-card');
        if (firstCard) {
            firstCard.style.transition = 'all 0.5s ease';
            firstCard.style.border = '3px solid #16a34a';
            firstCard.style.boxShadow = '0 0 35px rgba(22, 163, 74, 0.85)';
            firstCard.scrollIntoView({ behavior: 'smooth', block: 'center' });
            setTimeout(() => {
                firstCard.style.boxShadow = '0 8px 25px rgba(0, 0, 0, 0.12)';
            }, 3000);
        }
    }, 300);

    const successMsg = currentTradeMode === 'SELL'
        ? `🎉 Harvest Batch listed live on marketplace! (Ref: ${orderId})`
        : `🛒 Direct Procurement Requirement posted! (Ref: ${orderId})`;

    showHubToast(successMsg);
}

let currentActiveHubData = null;

function openHubModal(data) {
    currentActiveHubData = data;
    const modal = document.getElementById('directTradeHubModal');
    if (!modal) return;

    const entityTitle = document.getElementById('hubEntityTitle');
    const contactPerson = document.getElementById('hubContactPerson');
    const phoneLink = document.getElementById('hubPhoneLink');
    const emailLink = document.getElementById('hubEmailLink');
    const upiText = document.getElementById('hubUpiText');
    const dealRef = document.getElementById('hubDealRef');
    const variety = document.getElementById('hubVariety');
    const qty = document.getElementById('hubQty');
    const price = document.getElementById('hubPrice');
    const totalVal = document.getElementById('hubTotalVal');

    if (entityTitle) entityTitle.textContent = data.entityTitle;
    if (contactPerson) contactPerson.textContent = `👤 Contact: ${data.contactName}`;
    if (phoneLink) {
        phoneLink.textContent = data.phone;
        phoneLink.href = `tel:${data.phone.replace(/[^0-9+]/g, '')}`;
    }
    if (emailLink) {
        emailLink.textContent = data.email;
        emailLink.href = `mailto:${data.email}?subject=Direct%20Trade%20Offer%20[${data.dealRef}]&body=Hello%20${encodeURIComponent(data.contactName)},%0D%0A%0D%0AI%20am%20interested%20in%20direct%20trade%20fulfillment%20for%20deal%20${data.dealRef}%20(${encodeURIComponent(data.variety)},%20${data.qty}%20at%20${encodeURIComponent(data.price)}).%0D%0APlease%20confirm%20availability.%0D%0A%0D%0AThank%20you.`;
    }
    if (upiText) upiText.textContent = data.upi;
    if (dealRef) dealRef.textContent = data.dealRef;
    if (variety) variety.textContent = data.variety;
    if (qty) qty.textContent = data.qty;
    if (price) price.textContent = data.price;
    if (totalVal) totalVal.textContent = data.totalVal;

    modal.style.display = 'flex';
    modal.classList.add('open');
}

function closeHubModal() {
    const modal = document.getElementById('directTradeHubModal');
    if (modal) {
        modal.classList.remove('open');
        modal.style.display = 'none';
    }
}

function showHubToast(message) {
    let toast = document.getElementById('hubToastBox');
    if (!toast) {
        toast = document.createElement('div');
        toast.id = 'hubToastBox';
        toast.style.cssText = 'position: fixed; bottom: 24px; left: 50%; transform: translateX(-50%); background: #0f172a; color: #ffffff; padding: 12px 24px; border-radius: 30px; font-weight: 900; font-size: 0.92rem; box-shadow: 0 10px 30px rgba(0,0,0,0.5); z-index: 9999999; text-align: center; border: 1.5px solid #16a34a;';
        document.body.appendChild(toast);
    }
    toast.innerHTML = message;
    toast.style.display = 'block';
    toast.style.animation = 'fadeIn 0.3s';
    setTimeout(() => {
        toast.style.display = 'none';
    }, 4500);
}

function handleHubEmailClick(e) {
    if (e) e.preventDefault();
    if (!currentActiveHubData) return;
    const { email, contactName, dealRef, variety, qty, price, totalVal } = currentActiveHubData;
    
    const senderName = document.getElementById('inpContactName') ? document.getElementById('inpContactName').value : "Verified Trader";
    const senderPhone = document.getElementById('inpMobileNumber') ? document.getElementById('inpMobileNumber').value : "+91 9842109876";

    const subject = `Direct Trade Offer: ${variety} (${qty}) [Deal Ref: ${dealRef}]`;
    const body = 
`Hello ${contactName},

I am writing regarding your order on MICROSUN Marketplace for ${variety} (Deal Ref: ${dealRef}).

Offer Summary:
• Variety / Cultivar: ${variety}
• Order Volume: ${qty}
• Quoted Price Rate: ${price}
• Total Deal Value: ${totalVal}

I have ready harvest stock matching your required specifications and can arrange dispatch / farmgate pickup promptly.

Please reply with your preferred delivery schedule and logistics confirmation.

Best regards,
${senderName}
Mobile: ${senderPhone}
MICROSUN Direct Produce Trading Partner`;

    const mailtoUri = `mailto:${encodeURIComponent(email)}?subject=${encodeURIComponent(subject)}&body=${encodeURIComponent(body)}`;
    const gmailUrl = `https://mail.google.com/mail/?view=cm&fs=1&to=${encodeURIComponent(email)}&su=${encodeURIComponent(subject)}&body=${encodeURIComponent(body)}`;

    if (navigator.clipboard) {
        navigator.clipboard.writeText(email).catch(() => {});
    }

    showHubToast(`✉️ Direct Gmail compose opened for <strong>${email}</strong>! Message pre-filled.`);

    // Open web Gmail compose directly in a new tab (clean, instant, no Windows OS mailto popup)
    window.open(gmailUrl, '_blank');
}

function handleHubCallClick(e) {
    if (e) e.preventDefault();
    if (!currentActiveHubData) return;
    const { phone, contactName } = currentActiveHubData;
    const cleanPhoneNum = phone.replace(/[^0-9+]/g, '');

    if (navigator.clipboard) {
        navigator.clipboard.writeText(phone).catch(() => {});
    }

    showHubToast(`📞 Phone <strong>${phone}</strong> copied! Initiating call to ${contactName}...`);
    window.location.href = `tel:${cleanPhoneNum}`;
}

function executeOrderFulfillment(id, name, variety, priceTon, qtyStr) {
    const qtyVal = parseFloat(qtyStr) || 3.0;
    const totalVal = (qtyVal * priceTon).toLocaleString();
    const dealRef = "DEAL-" + Math.floor(100000 + Math.random() * 900000);

    const buyer = VERIFIED_BUYERS.find(b => b.id === id) || {};
    let contactName = buyer.contactName || 'Reliance Procurement Officer';
    let phone = buyer.phone || '+91 9842001122';
    let email = buyer.email || 'procurement@reliancefresh.in';
    let upi = buyer.upi || 'reliancefresh@upi';
    let category = buyer.category || 'Supermarket';

    openHubModal({
        dealRef: dealRef,
        entityTitle: `🏢 ${name} (${category})`,
        contactName: contactName,
        phone: phone,
        email: email,
        upi: upi,
        variety: variety,
        qty: `${qtyVal.toFixed(1)} Tons`,
        price: `₹${priceTon.toLocaleString()} / Ton`,
        totalVal: `₹${totalVal}`
    });
}

// Attach all functions to window
window.switchTradeMode = switchTradeMode;
window.handleStateChange = handleStateChange;
window.handleRoleChange = handleRoleChange;
window.toggleAdvancedOptions = toggleAdvancedOptions;
window.handlePhotoSelected = handlePhotoSelected;
window.removePhoto = removePhoto;
window.handleCreateListing = handleCreateListing;
window.filterBuyers = filterBuyers;
window.executeOrderFulfillment = executeOrderFulfillment;
window.openHubModal = openHubModal;
window.closeHubModal = closeHubModal;
window.handleHubEmailClick = handleHubEmailClick;
window.handleHubCallClick = handleHubCallClick;
window.showHubToast = showHubToast;
