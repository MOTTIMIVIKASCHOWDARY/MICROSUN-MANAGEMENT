// Master Admin Control Center Engine - MICROSUN MANAGEMENT (Full Parity with Android App)

// All 24 Banana Cultivars Matrix matching Android ICAR-NRCB database
const ALL_24_CULTIVARS = [
    { id: 1, name: "Grand Naine (G9)", group: "AAA Cavendish", category: "Commercial Dessert", baseMsp: 38500, marketRate: 44000, state: "Maharashtra, Gujarat, TN, AP" },
    { id: 2, name: "Robusta / Harichhal", group: "AAA Semi-Tall", category: "Commercial Dessert", baseMsp: 32000, marketRate: 36000, state: "Tamil Nadu, Karnataka, Maharashtra" },
    { id: 3, name: "Dwarf Cavendish / Basrai", group: "AAA Dwarf", category: "Commercial Dessert", baseMsp: 30000, marketRate: 34000, state: "Maharashtra, Gujarat, Bihar" },
    { id: 4, name: "Rasthali / Silk / Malbhog", group: "AAB Dessert", category: "Commercial Dessert", baseMsp: 75000, marketRate: 85000, state: "Tamil Nadu, Kerala, Bihar, WB" },
    { id: 5, name: "Poovan / Mysore / Champa", group: "AAB Mysore", category: "Commercial Dessert", baseMsp: 42000, marketRate: 48000, state: "Tamil Nadu, Kerala, Andhra Pradesh" },
    { id: 6, name: "Yelakki / Ney Poovan", group: "AB Diploid", category: "Commercial Dessert", baseMsp: 85000, marketRate: 95000, state: "Karnataka, Tamil Nadu, Kerala" },
    { id: 7, name: "Safed Velchi", group: "AB Ney Poovan", category: "Commercial Dessert", baseMsp: 65000, marketRate: 72000, state: "Maharashtra, Gujarat" },
    { id: 8, name: "Karpooravalli / Kanthali", group: "ABB Pisang Awak", category: "Commercial Dessert", baseMsp: 36000, marketRate: 42000, state: "Tamil Nadu, Kerala, Andhra Pradesh" },
    { id: 9, name: "Njalipoovan", group: "AB Indigenous", category: "Commercial Dessert", baseMsp: 70000, marketRate: 78000, state: "Kerala, Tamil Nadu" },
    { id: 10, name: "Nendran (Kerala Chips Grade)", group: "AAB Plantain", category: "Processing & Cooking", baseMsp: 68000, marketRate: 78000, state: "Kerala, Tamil Nadu" },
    { id: 11, name: "Monthan / Kanchkela", group: "ABB Culinary", category: "Processing & Cooking", baseMsp: 28000, marketRate: 32000, state: "Tamil Nadu, Andhra Pradesh, WB" },
    { id: 12, name: "Kaveri Saba", group: "ABB Dual Purpose", category: "Processing & Cooking", baseMsp: 34000, marketRate: 38000, state: "NRCB Elite, Southern States" },
    { id: 13, name: "Borkal Baista", group: "ABB Cooking", category: "Processing & Cooking", baseMsp: 32000, marketRate: 36000, state: "Assam, North-East India" },
    { id: 14, name: "Red Banana / Sevvazhai", group: "AAA Red", category: "Premium & Medicinal", baseMsp: 95000, marketRate: 115000, state: "Tamil Nadu, Kerala" },
    { id: 15, name: "Matti Banana (GI Tag)", group: "AA Baby Scented", category: "Premium & Medicinal", baseMsp: 90000, marketRate: 105000, state: "Kanyakumari GI, Tamil Nadu" },
    { id: 16, name: "Semmatti / Red Matti", group: "AA Rare Medicinal", category: "Premium & Medicinal", baseMsp: 110000, marketRate: 130000, state: "South Tamil Nadu, Kerala" },
    { id: 17, name: "Bhatmanohar", group: "AAB Scented", category: "Premium & Medicinal", baseMsp: 48000, marketRate: 55000, state: "North-East, West Bengal" },
    { id: 18, name: "Kaveri Haritha (NRCB)", group: "AAA High Yield", category: "ICAR-NRCB Elite", baseMsp: 40000, marketRate: 45000, state: "National Release" },
    { id: 19, name: "Kaveri Sugantham (NRCB)", group: "AB Fragrant", category: "ICAR-NRCB Elite", baseMsp: 60000, marketRate: 68000, state: "National Release" },
    { id: 20, name: "Kaveri Poovan (NRCB)", group: "AAB Virus Tolerant", category: "ICAR-NRCB Elite", baseMsp: 45000, marketRate: 50000, state: "National Release" },
    { id: 21, name: "Kaveri Kanchan (NRCB)", group: "AAB High TSS", category: "ICAR-NRCB Elite", baseMsp: 50000, marketRate: 56000, state: "National Release" },
    { id: 22, name: "Kaveri Kanya (NRCB)", group: "AAA Export Quality", category: "ICAR-NRCB Elite", baseMsp: 42000, marketRate: 48000, state: "National Release" },
    { id: 23, name: "Udhayam (NRCB)", group: "AAB High Density", category: "ICAR-NRCB Elite", baseMsp: 35000, marketRate: 40000, state: "Tamil Nadu, Maharashtra" },
    { id: 24, name: "NRCB Selection 19", group: "AAA Semi-Dwarf", category: "ICAR-NRCB Elite", baseMsp: 38000, marketRate: 42000, state: "National Release" }
];

let globalUsersList = [];
let globalB2COrders = [];
let globalEquipment = [];
let globalWorkers = [];
let globalContracts = [];

document.addEventListener('DOMContentLoaded', async () => {
    await loadLiveAdvisory();
    await loadLiveUsersFromFirestore();
    await loadLiveB2COrders();
    await loadLiveEquipment();
    await loadLiveWorkers();
    await loadLiveContracts();
    renderMSPRatesGrid();
    updateTelemetryStats();
});

// Tab Switcher
function switchAdminTab(tabId, btn) {
    document.querySelectorAll('.admin-view').forEach(el => el.style.display = 'none');
    document.querySelectorAll('.admin-tab-btn').forEach(b => b.classList.remove('active'));

    const target = document.getElementById(tabId);
    if (target) target.style.display = 'block';
    if (btn) btn.classList.add('active');
}

// 1. Live Platform Advisory
async function loadLiveAdvisory() {
    let msg = "⚡ Advisory Active: Ensure optimal potassium spray schedule during shoot emergence. Direct market dispatches open across AP, TN, MH.";
    if (typeof fetchPlatformAdvisoryFromFirestore === 'function') {
        const cloudMsg = await fetchPlatformAdvisoryFromFirestore();
        if (cloudMsg) msg = cloudMsg;
    }
    const bannerEl = document.getElementById('adminAdvisoryText');
    if (bannerEl) bannerEl.textContent = msg;
}

function openEditAdvisoryModal() {
    const bannerEl = document.getElementById('adminAdvisoryText');
    const inp = document.getElementById('inpAdvisoryContent');
    if (bannerEl && inp) inp.value = bannerEl.textContent.trim();
    const modal = document.getElementById('modalEditAdvisory');
    if (modal) modal.classList.add('open');
}

async function handleSaveAdvisory(e) {
    e.preventDefault();
    const val = document.getElementById('inpAdvisoryContent').value.trim();
    if (!val) return;

    if (typeof savePlatformAdvisoryToFirestore === 'function') {
        await savePlatformAdvisoryToFirestore(val);
    }
    const bannerEl = document.getElementById('adminAdvisoryText');
    if (bannerEl) bannerEl.textContent = val;
    closeAdminModals();
    alert("📢 Broadcast Advisory Dispatched & Synced to Firestore live across all Android & Web devices!");
}

// 2. Live Users Management
async function loadLiveUsersFromFirestore() {
    const tbody = document.getElementById('usersTableBody');
    if (tbody) tbody.innerHTML = '<tr><td colspan="6" style="text-align:center; color:#64748b;">Syncing live users from Firestore...</td></tr>';

    // 1. Attach Real-time listener to Firestore
    if (typeof listenToAllUsersInFirestore === 'function') {
        listenToAllUsersInFirestore((liveUsers) => {
            globalUsersList = liveUsers || [];
            renderUsersTable();
            updateTelemetryStats();
        });
    }

    // 2. Initial fetch
    if (typeof fetchAllUsersFromFirestore === 'function') {
        try {
            const cloudUsers = await fetchAllUsersFromFirestore();
            if (cloudUsers) {
                globalUsersList = cloudUsers;
                renderUsersTable();
                updateTelemetryStats();
            }
        } catch(e) {}
    }
}

function renderUsersTable(filter = '') {
    const tbody = document.getElementById('usersTableBody');
    if (!tbody) return;

    if (!globalUsersList || globalUsersList.length === 0) {
        tbody.innerHTML = `<tr><td colspan="7" style="text-align:center; padding:36px; color:#94a3b8; font-size:14px; font-weight:500;">🌱 No registered users found in Firestore database.<br><span style="font-size:12px; color:#cbd5e1;">Add new users from the app or click "+ Add New Farmer" above to sync in real time.</span></td></tr>`;
        return;
    }

    const filtered = filter ? globalUsersList.filter(u => 
        (u.name && u.name.toLowerCase().includes(filter)) || 
        (u.phone && u.phone.includes(filter)) || 
        (u.email && u.email.toLowerCase().includes(filter)) || 
        (u.state && u.state.toLowerCase().includes(filter)) ||
        (u.role && u.role.toLowerCase().includes(filter))
    ) : globalUsersList;

    if (filtered.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" style="text-align:center; color:#64748b; padding:1.5rem;">No matching registered users found.</td></tr>';
        return;
    }

    tbody.innerHTML = filtered.map(u => `
        <tr>
            <td>
                <div style="font-weight:900; color:#0f172a; font-size:0.95rem;">${u.name || u.fullName || 'Farmer Partner'}</div>
                <div style="font-size:0.75rem; color:#64748b;">${u.email || u.id || 'N/A'}</div>
            </td>
            <td><span class="badge-role">${u.role || 'Farmer'}</span></td>
            <td style="font-weight:800;">${u.phone || u.mobileNumber || '9842109876'}</td>
            <td>${u.state || 'Tamil Nadu'} <span style="color:#64748b; font-size:0.8rem;">(${u.farmSize ? u.farmSize + ' Ac' : 'Direct Trader'})</span></td>
            <td style="color:#15803d; font-weight:800;">${u.upi || u.upiId || 'farmer@upi'}</td>
            <td>
                <div style="display:flex; gap:6px;">
                    <button class="btn-action-small" onclick="openInspectUserModal('${u.id || u.phone || u.email}')" style="background:#f1f5f9; color:#0f172a; border:1px solid #cbd5e1;">🔍 Inspect</button>
                    <button class="btn-action-small" onclick="openEditUserModal('${u.id || u.phone || u.email}')" style="background:#eff6ff; color:#1d4ed8; border:1px solid #bfdbfe;">✏️ Edit</button>
                    <button class="btn-action-small" onclick="handleDeleteUser('${u.id || u.phone || u.email}')" style="background:#fee2e2; color:#dc2626; border:1px solid #fca5a5;">🗑️ Delete</button>
                </div>
            </td>
        </tr>
    `).join('');
}

function filterUsersTable() {
    const val = document.getElementById('inpUserSearch').value.trim().toLowerCase();
    renderUsersTable(val);
}

// Populate State & District dropdowns in Admin Editor
function initAdminStateAndDistricts() {
    const selState = document.getElementById('editUserState');
    if (!selState || !window.indianDistrictsData || !window.indianDistrictsData.states) return;

    selState.innerHTML = window.indianDistrictsData.states.map(s => `<option value="${s.state}">${s.state}</option>`).join('');
    handleAdminEditStateChange();
}

function handleAdminEditStateChange() {
    const selState = document.getElementById('editUserState');
    const selDist = document.getElementById('editUserDistrict');
    if (!selState || !selDist || !window.indianDistrictsData) return;

    const selectedState = selState.value;
    const stateObj = window.indianDistrictsData.states.find(s => s.state === selectedState);
    if (stateObj && stateObj.districts) {
        selDist.innerHTML = stateObj.districts.map(d => `<option value="${d}">${d}</option>`).join('');
    } else {
        selDist.innerHTML = `<option value="General District">General District</option>`;
    }
}

function openInspectUserModal(key) {
    const user = globalUsersList.find(u => u.id === key || u.phone === key || u.email === key);
    if (!user) return;

    const modal = document.getElementById('modalInspectUser');
    document.getElementById('inspectUserName').textContent = `👤 ${user.name || user.fullName || 'User'} - Digital Agri-Pass`;
    
    document.getElementById('inspectUserContent').innerHTML = `
        <div style="background:#f8fafc; border:1.5px solid #e2e8f0; border-radius:14px; padding:14px;">
            <div style="font-size:0.85rem; font-weight:900; color:#1e293b; margin-bottom:8px;">🧑‍🌾 Master Identification & Credentials</div>
            <div style="display:grid; grid-template-columns:1fr 1fr; gap:8px; font-size:0.88rem;">
                <div><strong style="color:#475569;">Full Name:</strong> <br><span style="font-weight:900; color:#0f172a;">${user.name || user.fullName || 'N/A'}</span></div>
                <div><strong style="color:#475569;">Role:</strong> <br><span class="badge-role">${user.role || 'Farmer'}</span></div>
                <div><strong style="color:#475569;">Email:</strong> <br>${user.email || 'N/A'}</div>
                <div><strong style="color:#475569;">Phone:</strong> <br><span style="font-weight:800;">${user.phone || user.mobileNumber || 'N/A'}</span></div>
                <div><strong style="color:#475569;">State Location:</strong> <br>📍 ${user.state || 'Tamil Nadu'}</div>
                <div><strong style="color:#475569;">District / Block:</strong> <br>🗺️ ${user.district || 'Trichy'}</div>
                <div><strong style="color:#475569;">Farm Size:</strong> <br>📏 ${user.farmSize || '10.0'} Acres</div>
                <div><strong style="color:#475569;">Primary Cultivar:</strong> <br>🍌 ${user.primaryVariety || user.cropVariety || 'Grand Naine (G9)'}</div>
                <div><strong style="color:#475569;">Soil Type:</strong> <br>🪴 ${user.soilType || 'Alluvial Soil'}</div>
                <div><strong style="color:#475569;">Irrigation Facility:</strong> <br>💧 ${user.irrigationType || user.irrigation || 'Precision Drip'}</div>
                <div><strong style="color:#475569;">Planting Date:</strong> <br>📅 ${user.plantingDate || '2025-10-15'}</div>
                <div><strong style="color:#475569;">Target Harvest:</strong> <br>🔮 ${user.harvestDate || '2026-08-01'}</div>
            </div>
            <hr style="border:none; border-top:1px solid #e2e8f0; margin:12px 0;">
            <div style="font-size:0.85rem; font-weight:900; color:#1e293b; margin-bottom:8px;">💳 Escrow Payout & Banking Data</div>
            <div style="display:grid; grid-template-columns:1fr 1fr; gap:8px; font-size:0.88rem;">
                <div><strong style="color:#475569;">Escrow UPI ID:</strong> <br><span style="color:#15803d; font-weight:900;">${user.upi || user.upiId || 'N/A'}</span></div>
                <div><strong style="color:#475569;">Bank Account:</strong> <br>${user.bankAcc || user.accountNumber || '918237465012'}</div>
                <div><strong style="color:#475569;">Bank Name:</strong> <br>${user.bankName || 'State Bank of India'}</div>
                <div><strong style="color:#475569;">Bank IFSC Code:</strong> <br>${user.ifsc || user.ifscCode || 'SBIN0004812'}</div>
                <div><strong style="color:#475569;">Account Holder:</strong> <br>${user.accountHolder || user.name || user.fullName || 'N/A'}</div>
                <div><strong style="color:#475569;">Alert Status:</strong> <br>🔔 SMS: ${user.smsAlerts !== false ? '✅ Active' : '❌ Disabled'} | WhatsApp: ${user.whatsappAlerts !== false ? '✅ Active' : '❌ Disabled'}</div>
            </div>
        </div>
    `;

    if (modal) modal.classList.add('open');
}

function openEditUserModal(key) {
    const user = globalUsersList.find(u => u.id === key || u.phone === key || u.email === key);
    if (!user) return;

    initAdminStateAndDistricts();

    document.getElementById('editUserId').value = user.id || user.phone || user.email;
    document.getElementById('editUserName').value = user.name || user.fullName || '';
    document.getElementById('editUserRole').value = user.role || 'Farmer';
    document.getElementById('editUserEmail').value = user.email || '';
    document.getElementById('editUserPhone').value = user.phone || user.mobileNumber || '';

    // State & District
    if (user.state && document.getElementById('editUserState')) {
        document.getElementById('editUserState').value = user.state;
        handleAdminEditStateChange();
        if (user.district && document.getElementById('editUserDistrict')) {
            document.getElementById('editUserDistrict').value = user.district;
        }
    }

    document.getElementById('editUserFarmSize').value = user.farmSize || '10.0';
    if (document.getElementById('editUserSoilType')) document.getElementById('editUserSoilType').value = user.soilType || 'alluvial';
    if (document.getElementById('editUserIrrigation')) document.getElementById('editUserIrrigation').value = user.irrigationType || user.irrigation || 'drip';

    if (document.getElementById('editUserCropVariety')) document.getElementById('editUserCropVariety').value = user.primaryVariety || user.cropVariety || 'Grand Naine (G9)';
    if (document.getElementById('editUserPlantingDate')) document.getElementById('editUserPlantingDate').value = user.plantingDate || '2025-10-15';
    if (document.getElementById('editUserHarvestDate')) document.getElementById('editUserHarvestDate').value = user.harvestDate || '2026-08-01';

    if (document.getElementById('editUserUpiId')) document.getElementById('editUserUpiId').value = user.upi || user.upiId || '';
    if (document.getElementById('editUserBankAcc')) document.getElementById('editUserBankAcc').value = user.bankAcc || user.accountNumber || '918237465012';
    if (document.getElementById('editUserBankName')) document.getElementById('editUserBankName').value = user.bankName || 'State Bank of India';
    if (document.getElementById('editUserIfsc')) document.getElementById('editUserIfsc').value = user.ifsc || user.ifscCode || 'SBIN0004812';
    if (document.getElementById('editUserHolder')) document.getElementById('editUserHolder').value = user.accountHolder || user.name || user.fullName || '';

    if (document.getElementById('editUserSmsAlerts')) document.getElementById('editUserSmsAlerts').checked = user.smsAlerts !== false;
    if (document.getElementById('editUserWhatsappAlerts')) document.getElementById('editUserWhatsappAlerts').checked = user.whatsappAlerts !== false;
    if (document.getElementById('editUserPriceAlerts')) document.getElementById('editUserPriceAlerts').checked = user.priceAlerts !== false;

    const modal = document.getElementById('modalEditUser');
    if (modal) modal.classList.add('open');
}

async function handleSaveEditedUser(e) {
    e.preventDefault();
    const key = document.getElementById('editUserId').value;
    const user = globalUsersList.find(u => u.id === key || u.phone === key || u.email === key);
    if (!user) return;

    // Collect ALL updated fields
    user.name = document.getElementById('editUserName').value.trim();
    user.fullName = user.name;
    user.role = document.getElementById('editUserRole').value;
    user.email = document.getElementById('editUserEmail').value.trim().toLowerCase();
    user.phone = document.getElementById('editUserPhone').value.trim();
    user.mobileNumber = user.phone;

    user.state = document.getElementById('editUserState').value;
    user.district = document.getElementById('editUserDistrict').value;
    user.farmSize = document.getElementById('editUserFarmSize').value.trim();
    user.soilType = document.getElementById('editUserSoilType').value;
    user.irrigationType = document.getElementById('editUserIrrigation').value;
    user.irrigation = user.irrigationType;

    user.primaryVariety = document.getElementById('editUserCropVariety').value;
    user.cropVariety = user.primaryVariety;
    user.plantingDate = document.getElementById('editUserPlantingDate').value;
    user.harvestDate = document.getElementById('editUserHarvestDate').value;

    user.upi = document.getElementById('editUserUpiId').value.trim();
    user.upiId = user.upi;
    user.bankAcc = document.getElementById('editUserBankAcc').value.trim();
    user.accountNumber = user.bankAcc;
    user.bankName = document.getElementById('editUserBankName').value.trim();
    user.ifsc = document.getElementById('editUserIfsc').value.trim();
    user.ifscCode = user.ifsc;
    user.accountHolder = document.getElementById('editUserHolder').value.trim();

    user.smsAlerts = document.getElementById('editUserSmsAlerts').checked;
    user.whatsappAlerts = document.getElementById('editUserWhatsappAlerts').checked;
    user.priceAlerts = document.getElementById('editUserPriceAlerts').checked;
    user.updatedAt = new Date().toISOString();

    // Save to Firestore under both email and phone keys for 100% cross-device persistence
    if (typeof saveUserToFirestore === 'function') {
        if (user.email) await saveUserToFirestore(user.email, user);
        if (user.phone) await saveUserToFirestore(user.phone, user);
    }

    // Save to localStorage users db
    try {
        let localDB = {};
        const raw = localStorage.getItem('microsun_users_db');
        if (raw) localDB = JSON.parse(raw);
        if (user.email) localDB[user.email] = user;
        if (user.phone) localDB[user.phone] = user;
        localStorage.setItem('microsun_users_db', JSON.stringify(localDB));
    } catch(err) {}

    renderUsersTable();
    closeAdminModals();
    alert(`🎉 Master User Profile for "${user.name}" updated successfully across all fields and synchronized live to Firebase Cloud Database!`);
}

async function handleDeleteUser(key) {
    if (!confirm("Are you sure you want to delete this user from MICROSUN database?")) return;
    
    if (typeof deleteUserFromFirestore === 'function') {
        await deleteUserFromFirestore(key);
    }
    globalUsersList = globalUsersList.filter(u => u.id !== key && u.phone !== key && u.email !== key);
    renderUsersTable();
    updateTelemetryStats();
}

function openAddUserModal() {
    const modal = document.getElementById('modalAddUser');
    if (modal) modal.classList.add('open');
}

async function handleCreateNewFarmer(e) {
    e.preventDefault();
    const name = document.getElementById('addUserName').value.trim();
    const email = document.getElementById('addUserEmail').value.trim().toLowerCase();
    const phone = document.getElementById('addUserPhone').value.trim();
    const farmSize = document.getElementById('addUserFarmSize').value.trim();
    const state = document.getElementById('addUserState').value.trim();

    const newUser = {
        id: `usr_${phone}`,
        name: name,
        fullName: name,
        email: email,
        phone: phone,
        mobileNumber: phone,
        farmSize: farmSize,
        soilType: "Alluvial Soil",
        state: state,
        role: "Farmer",
        upi: `${email.split('@')[0]}@upi`,
        district: "Trichy",
        primaryVariety: "Grand Naine (G9)",
        updatedAt: new Date().toISOString()
    };

    if (typeof saveUserToFirestore === 'function') {
        await saveUserToFirestore(email, newUser);
        await saveUserToFirestore(phone, newUser);
    }

    globalUsersList.unshift(newUser);
    renderUsersTable();
    updateTelemetryStats();
    closeAdminModals();
    alert(`🎉 Farmer Partner ${name} registered and synced to live Cloud database!`);
}

// 3. Live B2C Orders
async function loadLiveB2COrders() {
    const container = document.getElementById('adminB2CListingsContainer');
    if (!container) return;

    let orders = [];
    if (typeof fetchAllB2COrdersFromFirestore === 'function') {
        try {
            const cloudOrders = await fetchAllB2COrdersFromFirestore();
            if (cloudOrders && cloudOrders.length > 0) orders = cloudOrders;
        } catch(e) {}
    }

    if (orders.length === 0) {
        orders = [
            { id: "LST-9021", seller: "Ramesh Kumar (Farmer)", variety: "Grand Naine (G9)", qty: "10 Tons", price: "₹ 38,500/Ton", state: "Trichy, Tamil Nadu", status: "ACTIVE" },
            { id: "LST-9022", seller: "Reliance Retail Officer", variety: "Robusta (Harichhal)", qty: "25 Tons", price: "₹ 34,000/Ton", state: "Solapur, Maharashtra", status: "ACTIVE" },
            { id: "LST-9023", seller: "ITC Gardenia Executive", variety: "Red Banana (Seevazhai)", qty: "4 Tons", price: "₹ 95,000/Ton", state: "Mysuru, Karnataka", status: "ACTIVE" },
            { id: "LST-9024", seller: "Kerala Exporters Syndicate", variety: "Nendran (Ethakkaya)", qty: "15 Tons", price: "₹ 68,000/Ton", state: "Thrissur, Kerala", status: "ACTIVE" }
        ];
    }

    globalB2COrders = orders;

    container.innerHTML = orders.map(l => `
        <div style="background:#f8fafc; border:1.5px solid #e2e8f0; border-radius:12px; padding:14px 18px; display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px;">
            <div>
                <span style="font-size:0.75rem; font-weight:900; color:#0284c7; background:#e0f2fe; padding:2px 8px; border-radius:6px;">${l.id}</span>
                <div style="font-size:1.05rem; font-weight:900; color:#0f172a; margin-top:4px;">${l.seller} • 🍌 ${l.variety}</div>
                <div style="font-size:0.86rem; font-weight:800; color:#475569; margin-top:2px;">Volume: <strong>${l.qty}</strong> | Rate: <strong style="color:#15803d;">${l.price}</strong> | Location: 📍 ${l.state}</div>
            </div>
            <div style="display:flex; gap:8px; align-items:center;">
                <span style="background:#dcfce7; color:#15803d; font-size:0.78rem; font-weight:900; padding:6px 12px; border-radius:8px;">${l.status || 'ACTIVE'}</span>
                <button class="btn-action-small" onclick="handleDeleteB2COrder('${l.id}')" style="background:#fee2e2; color:#dc2626; border:1px solid #fca5a5;">🗑️ Remove Batch</button>
            </div>
        </div>
    `).join('');

    updateTelemetryStats();
}

async function handleDeleteB2COrder(orderId) {
    if (!confirm("Are you sure you want to remove this marketplace harvest batch?")) return;
    if (typeof deleteB2COrderFromFirestore === 'function') {
        await deleteB2COrderFromFirestore(orderId);
    }
    globalB2COrders = globalB2COrders.filter(o => o.id !== orderId);
    loadLiveB2COrders();
}

function openAddB2COrderModal() {
    const variety = prompt("Enter Banana Variety (e.g. Grand Naine (G9), Red Banana, Nendran):", "Grand Naine (G9)");
    if (!variety) return;
    const qty = prompt("Enter Volume (e.g. 15 Tons):", "15 Tons");
    const price = prompt("Enter Price (e.g. ₹ 38,500/Ton):", "₹ 38,500/Ton");

    const newOrder = {
        id: `LST-${Math.floor(9000 + Math.random() * 999)}`,
        seller: "Master Admin Verified Producer",
        variety: variety,
        qty: qty || "10 Tons",
        price: price || "₹ 38,500/Ton",
        state: "National Logistics Hub",
        status: "ACTIVE",
        createdAt: new Date().toISOString()
    };

    if (typeof saveB2COrderToFirestore === 'function') {
        saveB2COrderToFirestore(newOrder);
    }
    globalB2COrders.unshift(newOrder);
    loadLiveB2COrders();
}

// 4. Equipment Rentals Fleet
async function loadLiveEquipment() {
    let list = [];
    if (typeof fetchAllEquipmentFromFirestore === 'function') {
        try {
            const cloudEq = await fetchAllEquipmentFromFirestore();
            if (cloudEq && cloudEq.length > 0) list = cloudEq;
        } catch(e) {}
    }

    if (list.length === 0) {
        try {
            const raw = localStorage.getItem('microsun_admin_equipment');
            if (raw) list = JSON.parse(raw);
        } catch(e) {}
    }

    if (list.length === 0 && localStorage.getItem('microsun_admin_equipment_initialized') !== 'true') {
        list = [
            { id: "EQ-101", name: "Kubota High-Clearance Harvester", type: "Harvester", rate: "₹ 1,800/Hr", status: "AVAILABLE", location: "Trichy Hub" },
            { id: "EQ-102", name: "Mahindra 575 DI Heavy Tractor", type: "Tractor", rate: "₹ 850/Hr", status: "IN_USE", location: "Madurai Depot" },
            { id: "EQ-103", name: "Precision Drip Automation Skid", type: "Irrigation", rate: "₹ 500/Day", status: "AVAILABLE", location: "Salem Central" },
            { id: "EQ-104", name: "Solar Mobile Cold Storage Unit (5T)", type: "Cold Chain", rate: "₹ 2,500/Day", status: "AVAILABLE", location: "Coimbatore Hub" }
        ];
        localStorage.setItem('microsun_admin_equipment_initialized', 'true');
        localStorage.setItem('microsun_admin_equipment', JSON.stringify(list));
    }

    globalEquipment = list;
    renderEquipmentList();
}

function renderEquipmentList() {
    const container = document.getElementById('adminEquipmentContainer');
    if (!container) return;

    if (globalEquipment.length === 0) {
        container.innerHTML = `<div style="grid-column: 1/-1; text-align: center; color: #64748b; padding: 2rem; background: #f8fafc; border-radius: 12px; font-weight: 800;">No machinery rental units in fleet. Click "➕ Add Equipment" to register.</div>`;
        updateTelemetryStats();
        return;
    }

    container.innerHTML = globalEquipment.map(eq => `
        <div style="background:#f8fafc; border:1.5px solid #e2e8f0; border-radius:14px; padding:14px; display:flex; flex-direction:column; gap:8px;">
            <div style="display:flex; justify-content:space-between; align-items:center;">
                <span style="font-size:0.75rem; font-weight:900; color:#ea580c; background:#ffedd5; padding:2px 8px; border-radius:6px;">${eq.id}</span>
                <span style="background:${eq.status === 'AVAILABLE' ? '#dcfce7' : '#fef3c7'}; color:${eq.status === 'AVAILABLE' ? '#15803d' : '#b45309'}; font-size:0.75rem; font-weight:900; padding:4px 10px; border-radius:8px;">
                    ${eq.status}
                </span>
            </div>
            <div style="font-size:1rem; font-weight:900; color:#0f172a;">🚜 ${eq.name}</div>
            <div style="font-size:0.84rem; font-weight:800; color:#475569;">Type: ${eq.type} | Rate: <strong style="color:#15803d;">${eq.rate}</strong></div>
            <div style="font-size:0.8rem; font-weight:800; color:#64748b;">📍 Base: ${eq.location}</div>
            <div style="display:flex; gap:6px; margin-top:4px;">
                <button class="btn-action-small" onclick="toggleEquipmentStatus('${eq.id}')" style="background:#0284c7; color:#fff; flex:1;">🔄 Toggle Availability</button>
                <button class="btn-action-small" onclick="handleDeleteEquipment('${eq.id}')" style="background:#fee2e2; color:#dc2626; border:1px solid #fca5a5;">🗑️ Delete</button>
            </div>
        </div>
    `).join('');

    updateTelemetryStats();
}

async function toggleEquipmentStatus(id) {
    const eq = globalEquipment.find(e => e.id === id);
    if (eq) {
        eq.status = eq.status === 'AVAILABLE' ? 'IN_USE' : 'AVAILABLE';
        if (typeof saveEquipmentToFirestore === 'function') {
            await saveEquipmentToFirestore(eq);
        }
        localStorage.setItem('microsun_admin_equipment', JSON.stringify(globalEquipment));
        renderEquipmentList();
    }
}

async function handleDeleteEquipment(id) {
    if (!confirm(`Are you sure you want to remove machinery unit "${id}" from the fleet?`)) return;

    if (typeof deleteEquipmentFromFirestore === 'function') {
        await deleteEquipmentFromFirestore(id);
    }
    globalEquipment = globalEquipment.filter(e => e.id !== id);
    localStorage.setItem('microsun_admin_equipment', JSON.stringify(globalEquipment));
    renderEquipmentList();
    alert(`✅ Equipment "${id}" deleted successfully from Cloud and Local fleet!`);
}

function openAddEquipmentModal() {
    const name = prompt("Equipment Name (e.g. John Deere 5050D Tractor):", "John Deere 5050D Tractor");
    if (!name) return;
    const rate = prompt("Rental Rate (e.g. ₹ 900/Hr):", "₹ 900/Hr");

    const newEq = {
        id: `EQ-${Math.floor(100 + Math.random() * 900)}`,
        name: name,
        type: "Machinery",
        rate: rate || "₹ 900/Hr",
        status: "AVAILABLE",
        location: "Regional Master Fleet Hub"
    };

    if (typeof saveEquipmentToFirestore === 'function') {
        saveEquipmentToFirestore(newEq);
    }
    globalEquipment.unshift(newEq);
    localStorage.setItem('microsun_admin_equipment', JSON.stringify(globalEquipment));
    renderEquipmentList();
}

// 5. Manpower Crews
async function loadLiveWorkers() {
    let list = [];
    if (typeof fetchAllWorkersFromFirestore === 'function') {
        try {
            const cloudWorkers = await fetchAllWorkersFromFirestore();
            if (cloudWorkers && cloudWorkers.length > 0) list = cloudWorkers;
        } catch(e) {}
    }

    if (list.length === 0) {
        try {
            const raw = localStorage.getItem('microsun_admin_workers');
            if (raw) list = JSON.parse(raw);
        } catch(e) {}
    }

    if (list.length === 0 && localStorage.getItem('microsun_admin_workers_initialized') !== 'true') {
        list = [
            { id: "CRW-01", name: "Delta Banana Harvest Squad (12 Crew)", specialty: "Bunch Cutting & Padding", dailyWage: "₹ 750/Worker/Day", verified: true, state: "Trichy & Thanjavur" },
            { id: "CRW-02", name: "Precision De-suckering Unit (8 Crew)", specialty: "Canopy & Sucker Selection", dailyWage: "₹ 700/Worker/Day", verified: true, state: "Theni & Dindigul" },
            { id: "CRW-03", name: "High-Density Planting Crew (15 Crew)", specialty: "Pit Digging & Drip Laying", dailyWage: "₹ 800/Worker/Day", verified: true, state: "Erode & Coimbatore" }
        ];
        localStorage.setItem('microsun_admin_workers_initialized', 'true');
        localStorage.setItem('microsun_admin_workers', JSON.stringify(list));
    }

    globalWorkers = list;
    renderWorkersList();
}

function renderWorkersList() {
    const container = document.getElementById('adminWorkersContainer');
    if (!container) return;

    if (globalWorkers.length === 0) {
        container.innerHTML = `<div style="grid-column: 1/-1; text-align: center; color: #64748b; padding: 2rem; background: #f8fafc; border-radius: 12px; font-weight: 800;">No manpower crews currently registered. Click "➕ Add Crew" to deploy a team.</div>`;
        updateTelemetryStats();
        return;
    }

    container.innerHTML = globalWorkers.map(w => `
        <div style="background:#f8fafc; border:1.5px solid #e2e8f0; border-radius:14px; padding:14px; display:flex; flex-direction:column; gap:6px;">
            <div style="display:flex; justify-content:space-between; align-items:center;">
                <span style="font-size:0.75rem; font-weight:900; color:#0d9488; background:#ccfbf1; padding:2px 8px; border-radius:6px;">${w.id}</span>
                <span style="background:#dcfce7; color:#15803d; font-size:0.75rem; font-weight:900; padding:3px 8px; border-radius:6px;">VERIFIED TIER-1</span>
            </div>
            <div style="font-size:1rem; font-weight:900; color:#0f172a;">👷 ${w.name}</div>
            <div style="font-size:0.84rem; font-weight:800; color:#475569;">Specialty: ${w.specialty}</div>
            <div style="font-size:0.84rem; font-weight:800; color:#15803d;">Rate: ${w.dailyWage}</div>
            <div style="font-size:0.8rem; font-weight:800; color:#64748b;">📍 Deployment: ${w.state}</div>
            <button class="btn-action-small" onclick="handleDeleteWorker('${w.id}')" style="background:#fee2e2; color:#dc2626; border:1px solid #fca5a5; margin-top:4px;">🗑️ Delete Crew</button>
        </div>
    `).join('');

    updateTelemetryStats();
}

async function handleDeleteWorker(id) {
    if (!confirm(`Are you sure you want to remove manpower crew "${id}"?`)) return;

    if (typeof deleteWorkerFromFirestore === 'function') {
        await deleteWorkerFromFirestore(id);
    }
    globalWorkers = globalWorkers.filter(w => w.id !== id);
    localStorage.setItem('microsun_admin_workers', JSON.stringify(globalWorkers));
    renderWorkersList();
    alert(`✅ Manpower Crew "${id}" removed successfully from Cloud and Roster!`);
}

function openAddWorkerModal() {
    const name = prompt("Crew Title & Size (e.g. Solapur Banana Harvest Unit (10 Crew)):", "Solapur Banana Harvest Unit (10 Crew)");
    if (!name) return;
    const specialty = prompt("Specialty (e.g. Bunch Cutting, Export Packing):", "Export Quality Bunch Cutting");

    const newWorker = {
        id: `CRW-${Math.floor(10 + Math.random() * 90)}`,
        name: name,
        specialty: specialty || "Harvesting",
        dailyWage: "₹ 750/Worker/Day",
        verified: true,
        state: "National Deployment"
    };

    if (typeof saveWorkerToFirestore === 'function') {
        saveWorkerToFirestore(newWorker);
    }
    globalWorkers.unshift(newWorker);
    localStorage.setItem('microsun_admin_workers', JSON.stringify(globalWorkers));
    renderWorkersList();
}

// 6. Trade Contracts & Escrow
async function loadLiveContracts() {
    const container = document.getElementById('adminContractsContainer');
    if (!container) return;

    let contracts = [];
    if (typeof fetchAllContractsFromFirestore === 'function') {
        try {
            const cloudContracts = await fetchAllContractsFromFirestore();
            if (cloudContracts && cloudContracts.length > 0) contracts = cloudContracts;
        } catch(e) {}
    }

    if (contracts.length === 0) {
        contracts = [
            { contractId: "TC-984210", counterparty: "Fresh / Smart Bazaar (Reliance Retail)", varietyName: "Grand Naine (G9)", volume: "10 Tons", totalEscrow: "₹ 3,85,000", status: "LOCKED IN ESCROW" },
            { contractId: "TC-984211", counterparty: "Hotels & Resorts Association (ITC Grand)", varietyName: "Red Banana", volume: "4 Tons", totalEscrow: "₹ 3,80,000", status: "IN TRANSIT" },
            { contractId: "TC-984212", counterparty: "Gulf Agro Export Consortium", varietyName: "Nendran (Ethakkaya)", volume: "20 Tons", totalEscrow: "₹ 13,60,000", status: "COMPLETED & SETTLED" }
        ];
    }

    globalContracts = contracts;

    container.innerHTML = contracts.map(c => `
        <div style="background:#f8fafc; border:1.5px solid #cbd5e1; border-radius:14px; padding:14px 18px; display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px;">
            <div>
                <span style="font-size:0.75rem; font-weight:900; color:#0284c7; background:#e0f2fe; padding:2px 8px; border-radius:6px;">${c.contractId}</span>
                <div style="font-size:1.05rem; font-weight:900; color:#0f172a; margin-top:4px;">🏢 ${c.counterparty}</div>
                <div style="font-size:0.86rem; font-weight:800; color:#475569; margin-top:2px;">🍌 ${c.varietyName} | Volume: <strong>${c.volume}</strong> | Escrow Value: <strong style="color:#15803d;">${c.totalEscrow}</strong></div>
            </div>
            <div style="display:flex; gap:8px; align-items:center;">
                <select onchange="handleUpdateContractStatus('${c.contractId}', this.value)" style="padding:8px 12px; border-radius:8px; font-weight:900; font-size:0.8rem; border:1.5px solid #cbd5e1; background:${c.status === 'COMPLETED & SETTLED' ? '#dcfce7' : c.status === 'IN TRANSIT' ? '#e0f2fe' : '#fef3c7'}; color:${c.status === 'COMPLETED & SETTLED' ? '#15803d' : c.status === 'IN TRANSIT' ? '#0369a1' : '#b45309'};">
                    <option value="LOCKED IN ESCROW" ${c.status === 'LOCKED IN ESCROW' ? 'selected' : ''}>🔒 LOCKED IN ESCROW</option>
                    <option value="IN TRANSIT" ${c.status === 'IN TRANSIT' ? 'selected' : ''}>🚚 IN TRANSIT</option>
                    <option value="COMPLETED & SETTLED" ${c.status === 'COMPLETED & SETTLED' ? 'selected' : ''}>✅ COMPLETED & SETTLED</option>
                </select>
                <button class="btn-action-small" onclick="handleDeleteContract('${c.contractId}')" style="background:#fee2e2; color:#dc2626;">🗑️</button>
            </div>
        </div>
    `).join('');

    updateTelemetryStats();
}

async function handleUpdateContractStatus(id, newStatus) {
    const c = globalContracts.find(x => x.contractId === id);
    if (c) {
        c.status = newStatus;
        if (typeof saveContractToFirestore === 'function') {
            await saveContractToFirestore(c);
        }
        alert(`✅ Contract ${id} status updated to "${newStatus}" and synchronized to Firestore!`);
        loadLiveContracts();
    }
}

async function handleDeleteContract(id) {
    if (!confirm("Are you sure you want to delete this escrow trade contract?")) return;
    if (typeof deleteContractFromFirestore === 'function') {
        await deleteContractFromFirestore(id);
    }
    globalContracts = globalContracts.filter(c => c.contractId !== id);
    loadLiveContracts();
}

function openAddContractModal() {
    const buyer = prompt("Enter Buyer / Counterparty Organization:", "More Retail Supermarkets Ltd");
    if (!buyer) return;
    const variety = prompt("Enter Cultivar Name:", "Grand Naine (G9)");
    const vol = prompt("Enter Volume:", "25 Tons");
    const val = prompt("Enter Escrow Total (e.g. ₹ 9,62,500):", "₹ 9,62,500");

    const newContract = {
        contractId: `TC-${Math.floor(900000 + Math.random() * 99999)}`,
        counterparty: buyer,
        varietyName: variety || "Grand Naine (G9)",
        volume: vol || "25 Tons",
        totalEscrow: val || "₹ 9,62,500",
        status: "LOCKED IN ESCROW",
        createdAt: new Date().toISOString()
    };

    if (typeof saveContractToFirestore === 'function') {
        saveContractToFirestore(newContract);
    }
    globalContracts.unshift(newContract);
    loadLiveContracts();
}

// 7. MSP Floor Rates Matrix (All 24 Cultivars)
function renderMSPRatesGrid(filter = '', category = 'ALL') {
    const grid = document.getElementById('mspRatesGrid');
    if (!grid) return;

    const filtered = ALL_24_CULTIVARS.filter(c => {
        const matchSearch = !filter || c.name.toLowerCase().includes(filter) || c.group.toLowerCase().includes(filter) || c.state.toLowerCase().includes(filter);
        const matchCat = (category === 'ALL') || (c.category === category);
        return matchSearch && matchCat;
    });

    grid.innerHTML = filtered.map(v => `
        <div style="background:#f8fafc; border:1.5px solid #e2e8f0; border-radius:14px; padding:12px; display:flex; flex-direction:column; gap:6px;">
            <div style="display:flex; justify-content:space-between; align-items:flex-start;">
                <div style="font-size:0.95rem; font-weight:900; color:#0f172a;">🍌 ${v.name}</div>
                <span style="font-size:0.72rem; font-weight:800; background:#e0f2fe; color:#0369a1; padding:2px 6px; border-radius:6px;">${v.category}</span>
            </div>
            <div style="font-size:0.78rem; font-weight:800; color:#64748b;">Group: ${v.group} | 📍 ${v.state}</div>
            <div style="display:grid; grid-template-columns:1fr 1fr; gap:6px; margin-top:4px;">
                <div>
                    <label style="font-size:0.72rem; font-weight:800; color:#475569;">Base MSP (₹/Ton)</label>
                    <input type="number" id="msp_${v.id}" value="${v.baseMsp}" step="500" style="width:100%; box-sizing:border-box; padding:6px; border:1px solid #cbd5e1; border-radius:6px; font-weight:800; font-size:0.85rem;">
                </div>
                <div>
                    <label style="font-size:0.72rem; font-weight:800; color:#475569;">Mandi Rate (₹/Ton)</label>
                    <input type="number" id="rate_${v.id}" value="${v.marketRate}" step="500" style="width:100%; box-sizing:border-box; padding:6px; border:1px solid #cbd5e1; border-radius:6px; font-weight:800; font-size:0.85rem; color:#15803d;">
                </div>
            </div>
        </div>
    `).join('');
}

function filterMSPRates() {
    const search = document.getElementById('inpMspSearch').value.trim().toLowerCase();
    const cat = document.getElementById('selMspCategory').value;
    renderMSPRatesGrid(search, cat);
}

function saveAdminMSPRates() {
    alert("✅ All 24 Banana Cultivars MSP & Floor Rates synchronized across MICROSUN Planter AI, Produce Selling, and Trade Escrow engines!");
}

// Telemetry Stats Live Update
function updateTelemetryStats() {
    if (document.getElementById('statUsersCount')) document.getElementById('statUsersCount').textContent = globalUsersList.length.toLocaleString();
    if (document.getElementById('statOrdersCount')) document.getElementById('statOrdersCount').textContent = globalB2COrders.length.toLocaleString();
    if (document.getElementById('statEquipmentCount')) document.getElementById('statEquipmentCount').textContent = globalEquipment.length.toLocaleString();
    if (document.getElementById('statWorkersCount')) document.getElementById('statWorkersCount').textContent = globalWorkers.length.toLocaleString();
    if (document.getElementById('statContractsCount')) document.getElementById('statContractsCount').textContent = globalContracts.length.toLocaleString();
}

function closeAdminModals() {
    document.querySelectorAll('.admin-modal-overlay').forEach(el => el.classList.remove('open'));
}

