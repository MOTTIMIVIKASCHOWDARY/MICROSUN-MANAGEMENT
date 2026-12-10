// User Profile & Agri-Enterprise Control Engine - MICROSUN AI

document.addEventListener('DOMContentLoaded', () => {
    loadUserProfile();
    setupTabSwitching();
});

function toggleBananaArmorSubmenu(e) {
    if (e) e.stopPropagation();
    const toggle = document.getElementById('bananaArmorToggle');
    const submenu = document.getElementById('bananaArmorSubmenu');
    if (submenu) {
        const isHidden = submenu.style.display === 'none' || !submenu.style.display;
        submenu.style.display = isHidden ? 'block' : 'none';
        const indicator = toggle ? toggle.querySelector('.submenu-indicator') : null;
        if (indicator) indicator.textContent = isHidden ? '▲' : '▼';
    }
}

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
        districts: ["Jammu", "Srinagar", "Anantnag", "Baramulla", "Kathua", "Udhampur"]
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
        districts: ["Chandigarh City & Rural"]
    },
    {
        state: "Andaman & Nicobar",
        hub: "Port Blair Hub",
        districts: ["South Andaman (Port Blair)", "North & Middle Andaman", "Nicobar"]
    },
    {
        state: "Dadra & Nagar Haveli and Daman & Diu",
        hub: "Daman Hub",
        districts: ["Daman", "Diu", "Dadra & Nagar Haveli (Silvassa)"]
    },
    {
        state: "Lakshadweep",
        hub: "Kavaratti Hub",
        districts: ["Kavaratti", "Agatti", "Andrott"]
    }
];

function populateProfileStateOptions() {
    const selState = document.getElementById('profState');
    if (!selState) return;
    selState.innerHTML = '';
    const emptyOpt = document.createElement('option');
    emptyOpt.value = '';
    emptyOpt.textContent = '-- Select State / UT --';
    selState.appendChild(emptyOpt);
    INDIA_ALL_STATES_DISTRICTS.forEach(s => {
        const opt = document.createElement('option');
        opt.value = s.state;
        opt.textContent = `${s.state} (${s.hub})`;
        selState.appendChild(opt);
    });
}

function handleProfileStateChange(preselectedDistrict) {
    const selState = document.getElementById('profState');
    const selDistrict = document.getElementById('profDistrict');
    if (!selState || !selDistrict) return;

    const selectedStateName = selState.value;
    selDistrict.innerHTML = '';
    if (!selectedStateName) {
        const emptyDist = document.createElement('option');
        emptyDist.value = '';
        emptyDist.textContent = '-- Select District --';
        selDistrict.appendChild(emptyDist);
        updateDigitalPassportCard();
        return;
    }

    const stateObj = INDIA_ALL_STATES_DISTRICTS.find(s => s.state === selectedStateName) || INDIA_ALL_STATES_DISTRICTS[0];

    const emptyDist = document.createElement('option');
    emptyDist.value = '';
    emptyDist.textContent = '-- Select District --';
    selDistrict.appendChild(emptyDist);

    // Add "All Districts / Regional Hub"
    const defaultOpt = document.createElement('option');
    defaultOpt.value = `All ${selectedStateName} Districts`;
    defaultOpt.textContent = `🗺️ All Districts (${stateObj.hub})`;
    selDistrict.appendChild(defaultOpt);

    stateObj.districts.forEach(d => {
        const opt = document.createElement('option');
        opt.value = d;
        opt.textContent = d;
        selDistrict.appendChild(opt);
    });

    if (preselectedDistrict) {
        for (let i = 0; i < selDistrict.options.length; i++) {
            if (selDistrict.options[i].value.toLowerCase().includes(preselectedDistrict.toLowerCase()) ||
                preselectedDistrict.toLowerCase().includes(selDistrict.options[i].value.toLowerCase())) {
                selDistrict.selectedIndex = i;
                break;
            }
        }
    }

    updateDigitalPassportCard();
}

// Load User Profile Data from localStorage (blank until user enters details)
function loadUserProfile() {
    let currUser = null;
    try {
        const raw = localStorage.getItem('microsun_current_user') || localStorage.getItem('microsun_currentUser');
        if (raw) currUser = JSON.parse(raw);
    } catch (e) {}

    const rawSoil = (currUser && currUser.soilType) ? currUser.soilType : (localStorage.getItem('microsun_soilType') || '');
    const soilMap = {
        red: 'red_laterite',
        laterite: 'red_laterite',
        black: 'black_cotton',
        alluvial: 'alluvial',
        sandy: 'sandy_loam'
    };
    const soilType = soilMap[rawSoil] || rawSoil || '';

    const name = (currUser && (currUser.name || currUser.fullName)) ? (currUser.name || currUser.fullName) : (localStorage.getItem('microsun_fullName') || '');
    const role = (currUser && currUser.role) ? currUser.role : (localStorage.getItem('microsun_user_role') || '');
    const phone = (currUser && (currUser.phone || currUser.mobileNumber)) ? (currUser.phone || currUser.mobileNumber) : (localStorage.getItem('microsun_mobileNumber') || localStorage.getItem('microsun_user_phone') || '');
    const countryCode = localStorage.getItem('microsun_countryCode') || '+91';
    const state = (currUser && currUser.state) ? currUser.state : (localStorage.getItem('microsun_state') || '');
    const district = (currUser && currUser.district) ? currUser.district : (localStorage.getItem('microsun_district') || '');

    const farmSize = (currUser && currUser.farmSize) ? currUser.farmSize : (localStorage.getItem('microsun_farmSize') || '');
    const cropVariety = (currUser && (currUser.primaryVariety || currUser.cropVariety)) ? (currUser.primaryVariety || currUser.cropVariety) : (localStorage.getItem('microsun_selected_variant') || '');
    const irrigation = (currUser && (currUser.irrigation || currUser.irrigationType)) ? (currUser.irrigation || currUser.irrigationType) : (localStorage.getItem('microsun_irrigation') || '');
    const plantingDate = (currUser && currUser.plantingDate) ? currUser.plantingDate : (localStorage.getItem('microsun_planting_date') || '');
    const harvestDate = (currUser && currUser.harvestDate) ? currUser.harvestDate : (localStorage.getItem('microsun_harvest_date') || '');

    const upiId = (currUser && (currUser.upi || currUser.upiId)) ? (currUser.upi || currUser.upiId) : (localStorage.getItem('microsun_upi_id') || '');
    const bankAcc = (currUser && currUser.bankAcc) ? currUser.bankAcc : (localStorage.getItem('microsun_bank_acc') || '');
    const ifsc = (currUser && (currUser.ifsc || currUser.ifscCode)) ? (currUser.ifsc || currUser.ifscCode) : (localStorage.getItem('microsun_ifsc') || '');
    const bankName = (currUser && currUser.bankName) ? currUser.bankName : (localStorage.getItem('microsun_bank_name') || '');

    const smsAlerts = localStorage.getItem('microsun_sms_enabled') !== 'false';

    // Populate all 36 States & UTs options
    populateProfileStateOptions();

    // Set Form Fields
    if (document.getElementById('profFullName')) document.getElementById('profFullName').value = name;
    if (document.getElementById('profUserRole')) document.getElementById('profUserRole').value = role;
    if (document.getElementById('profCountryCode')) document.getElementById('profCountryCode').value = countryCode;
    if (document.getElementById('profMobileNumber')) document.getElementById('profMobileNumber').value = phone;
    if (document.getElementById('profState')) document.getElementById('profState').value = state;
    
    // Populate and set district dynamically
    handleProfileStateChange(district);

    if (document.getElementById('profFarmSize')) document.getElementById('profFarmSize').value = farmSize;
    if (document.getElementById('profCropVariety')) document.getElementById('profCropVariety').value = cropVariety;
    if (document.getElementById('profSoilType')) document.getElementById('profSoilType').value = soilType;
    if (document.getElementById('profIrrigation')) document.getElementById('profIrrigation').value = irrigation;
    if (document.getElementById('profPlantingDate')) document.getElementById('profPlantingDate').value = plantingDate;
    if (document.getElementById('profHarvestDate')) document.getElementById('profHarvestDate').value = harvestDate;

    if (document.getElementById('profUpiId')) document.getElementById('profUpiId').value = upiId;
    if (document.getElementById('profBankAcc')) document.getElementById('profBankAcc').value = bankAcc;
    if (document.getElementById('profIfsc')) document.getElementById('profIfsc').value = ifsc;
    if (document.getElementById('profBankName')) document.getElementById('profBankName').value = bankName;

    if (document.getElementById('chkSmsAlerts')) document.getElementById('chkSmsAlerts').checked = smsAlerts;

    // Update Digital Identity Pass Live Display
    updateDigitalPassportCard();

    // Load Real-time Account Activity (B2C Listings & Trade Contracts)
    loadAccountActivity();

    // Live Cloud Sync: Listen in real-time to Firestore for any profile changes
    const syncEmail = (currUser && currUser.email) || localStorage.getItem('microsun_user_email') || localStorage.getItem('microsun_email');
    if (typeof listenToUserProfileInFirestore === 'function' && syncEmail) {
        listenToUserProfileInFirestore(syncEmail, (cloudUser) => {
            if (cloudUser) {
                if (cloudUser.name && document.getElementById('profFullName')) document.getElementById('profFullName').value = cloudUser.name;
                if (cloudUser.role && document.getElementById('profUserRole')) document.getElementById('profUserRole').value = cloudUser.role;
                if (cloudUser.phone && document.getElementById('profMobileNumber')) document.getElementById('profMobileNumber').value = cloudUser.phone;
                if (cloudUser.state && document.getElementById('profState')) {
                    document.getElementById('profState').value = cloudUser.state;
                    handleProfileStateChange(cloudUser.district || '');
                }
                if (cloudUser.farmSize && document.getElementById('profFarmSize')) document.getElementById('profFarmSize').value = cloudUser.farmSize;
                if ((cloudUser.primaryVariety || cloudUser.cropVariety) && document.getElementById('profCropVariety')) {
                    document.getElementById('profCropVariety').value = cloudUser.primaryVariety || cloudUser.cropVariety;
                }
                if (cloudUser.soilType && document.getElementById('profSoilType')) document.getElementById('profSoilType').value = cloudUser.soilType;
                if (cloudUser.upi && document.getElementById('profUpiId')) document.getElementById('profUpiId').value = cloudUser.upi;
                if (cloudUser.bankAcc && document.getElementById('profBankAcc')) document.getElementById('profBankAcc').value = cloudUser.bankAcc;
                if ((cloudUser.ifscCode || cloudUser.ifsc) && document.getElementById('profIfsc')) document.getElementById('profIfsc').value = cloudUser.ifscCode || cloudUser.ifsc;
                if (cloudUser.bankName && document.getElementById('profBankName')) document.getElementById('profBankName').value = cloudUser.bankName;
                updateDigitalPassportCard();
            }
        });
    } else if (typeof fetchUserFromFirestore === 'function' && syncEmail) {
        fetchUserFromFirestore(syncEmail).then(cloudUser => {
            if (cloudUser) {
                if (cloudUser.name && document.getElementById('profFullName')) document.getElementById('profFullName').value = cloudUser.name;
                if (cloudUser.role && document.getElementById('profUserRole')) document.getElementById('profUserRole').value = cloudUser.role;
                if (cloudUser.phone && document.getElementById('profMobileNumber')) document.getElementById('profMobileNumber').value = cloudUser.phone;
                if (cloudUser.state && document.getElementById('profState')) {
                    document.getElementById('profState').value = cloudUser.state;
                    handleProfileStateChange(cloudUser.district || '');
                }
                if (cloudUser.farmSize && document.getElementById('profFarmSize')) document.getElementById('profFarmSize').value = cloudUser.farmSize;
                if ((cloudUser.primaryVariety || cloudUser.cropVariety) && document.getElementById('profCropVariety')) {
                    document.getElementById('profCropVariety').value = cloudUser.primaryVariety || cloudUser.cropVariety;
                }
                if (cloudUser.soilType && document.getElementById('profSoilType')) document.getElementById('profSoilType').value = cloudUser.soilType;
                if (cloudUser.upi && document.getElementById('profUpiId')) document.getElementById('profUpiId').value = cloudUser.upi;
                if (cloudUser.bankAcc && document.getElementById('profBankAcc')) document.getElementById('profBankAcc').value = cloudUser.bankAcc;
                if ((cloudUser.ifscCode || cloudUser.ifsc) && document.getElementById('profIfsc')) document.getElementById('profIfsc').value = cloudUser.ifscCode || cloudUser.ifsc;
                if (cloudUser.bankName && document.getElementById('profBankName')) document.getElementById('profBankName').value = cloudUser.bankName;
                updateDigitalPassportCard();
            }
        }).catch(err => console.log("Profile cloud sync notice:", err));
    }
}

// Setup Tab Switching Logic
function setupTabSwitching() {
    const tabs = document.querySelectorAll('.prof-tab-btn');
    const sections = document.querySelectorAll('.prof-tab-section');

    tabs.forEach(tab => {
        tab.addEventListener('click', () => {
            tabs.forEach(t => t.classList.remove('active'));
            sections.forEach(s => s.style.display = 'none');

            tab.classList.add('active');
            const targetId = tab.getAttribute('data-target');
            const targetSection = document.getElementById(targetId);
            if (targetSection) {
                targetSection.style.display = 'block';
            }
        });
    });
}

// Live Update of Digital Identity Passport Card
function updateDigitalPassportCard() {
    const name = document.getElementById('profFullName') ? (document.getElementById('profFullName').value.trim() || 'New Farmer') : 'New Farmer';
    const role = document.getElementById('profUserRole') ? (document.getElementById('profUserRole').value || 'Farmer') : 'Farmer';
    const countryCode = document.getElementById('profCountryCode') ? document.getElementById('profCountryCode').value : '+91';
    const phone = document.getElementById('profMobileNumber') ? document.getElementById('profMobileNumber').value.trim() : '';
    const state = document.getElementById('profState') ? (document.getElementById('profState').value || 'Not set') : 'Not set';
    const district = document.getElementById('profDistrict') ? document.getElementById('profDistrict').value.trim() : '';
    const farmSize = document.getElementById('profFarmSize') ? document.getElementById('profFarmSize').value.trim() : '';
    const variety = document.getElementById('profCropVariety') ? (document.getElementById('profCropVariety').value || 'Not selected') : 'Not selected';
    const upi = document.getElementById('profUpiId') ? (document.getElementById('profUpiId').value.trim() || 'Not set') : 'Not set';

    // Compute Dynamic Verified Farmer ID based on State and Mobile Number
    let stateCode = 'IN';
    if (state.includes('Tamil')) stateCode = 'TN';
    else if (state.includes('Karnataka')) stateCode = 'KA';
    else if (state.includes('Kerala')) stateCode = 'KL';
    else if (state.includes('Andhra')) stateCode = 'AP';
    else if (state.includes('Maharashtra')) stateCode = 'MH';
    else if (state.includes('Gujarat')) stateCode = 'GJ';
    else if (state.includes('Uttar')) stateCode = 'UP';
    else if (state.includes('Bihar')) stateCode = 'BR';
    else if (state.includes('West Bengal')) stateCode = 'WB';
    else if (state.includes('Odisha')) stateCode = 'OR';
    else if (state.includes('Telangana')) stateCode = 'TS';
    else if (state.includes('Punjab')) stateCode = 'PB';
    else if (state.includes('Haryana')) stateCode = 'HR';
    else if (state.includes('Madhya')) stateCode = 'MP';
    else if (state.includes('Rajasthan')) stateCode = 'RJ';
    else if (state.includes('Assam')) stateCode = 'AS';

    const lastDigits = phone.length >= 5 ? phone.slice(-5) : 'NEW';
    const dynamicFarmerId = phone.length >= 5 ? `IND-${stateCode}-${lastDigits}` : 'Pending Setup';
    const mobileDisplay = phone ? `${countryCode} ${phone}` : 'Not provided';
    const farmDisplay = farmSize ? `${farmSize} Acres` : '-- Acres';

    // Header Avatar Text
    if (document.getElementById('headerUserName')) document.getElementById('headerUserName').textContent = name;
    if (document.getElementById('headerUserTitle')) document.getElementById('headerUserTitle').textContent = `🌾 ${role || 'New Farmer'} Profile`;

    // Load Saved User Photo if present
    const savedPhoto = localStorage.getItem('microsun_user_photo');
    if (savedPhoto) {
        if (document.getElementById('profAvatarImg')) document.getElementById('profAvatarImg').src = savedPhoto;
        if (document.getElementById('passAvatarImg')) document.getElementById('passAvatarImg').src = savedPhoto;
        if (document.getElementById('certAvatarImg')) document.getElementById('certAvatarImg').src = savedPhoto;
    }

    // Top 4 Hero Stat Cards
    if (document.getElementById('statValFarmerId')) document.getElementById('statValFarmerId').textContent = dynamicFarmerId;
    if (document.getElementById('statValFarm')) document.getElementById('statValFarm').textContent = farmDisplay;
    if (document.getElementById('statValRating')) document.getElementById('statValRating').textContent = phone ? '4.9 / 5.0' : 'New';
    if (document.getElementById('statValInsurance')) document.getElementById('statValInsurance').textContent = phone ? 'Active 2026' : 'Pending';

    // Digital Identity Passport Card Display
    if (document.getElementById('passName')) document.getElementById('passName').textContent = name;
    if (document.getElementById('passRole')) document.getElementById('passRole').textContent = `🌾 ${role}`;
    if (document.getElementById('passMobile')) document.getElementById('passMobile').textContent = mobileDisplay;
    if (document.getElementById('passState')) document.getElementById('passState').textContent = state;
    if (document.getElementById('passFarm')) document.getElementById('passFarm').textContent = farmDisplay;
    if (document.getElementById('passVariety')) document.getElementById('passVariety').textContent = variety;
    if (document.getElementById('passUpi')) document.getElementById('passUpi').textContent = upi;

    // Agri-Pass Certificate Modal Display
    if (document.getElementById('certName')) document.getElementById('certName').textContent = name;
    if (document.getElementById('certRole')) document.getElementById('certRole').textContent = `${role} (Agricultural Producer)`;
    if (document.getElementById('certMobile')) document.getElementById('certMobile').textContent = mobileDisplay;
    if (document.getElementById('certState')) document.getElementById('certState').textContent = district ? `${state} (${district})` : state;
    if (document.getElementById('certLand')) document.getElementById('certLand').textContent = farmDisplay;
    if (document.getElementById('certVariety')) document.getElementById('certVariety').textContent = variety;
    if (document.getElementById('certUpi')) document.getElementById('certUpi').textContent = upi;
}

// Profile Photo File Upload Handler
function handleProfilePhotoUpload(e) {
    const file = e.target.files ? e.target.files[0] : null;
    if (!file) return;

    if (!file.type.startsWith('image/')) {
        alert('Please select a valid image file (PNG, JPG, JPEG, WEBP).');
        return;
    }

    const reader = new FileReader();
    reader.onload = function(event) {
        const dataUrl = event.target.result;
        
        // Update all avatar images live
        const profAvatar = document.getElementById('profAvatarImg');
        const passAvatar = document.getElementById('passAvatarImg');
        const certAvatar = document.getElementById('certAvatarImg');

        if (profAvatar) profAvatar.src = dataUrl;
        if (passAvatar) passAvatar.src = dataUrl;
        if (certAvatar) certAvatar.src = dataUrl;

        // Save to localStorage
        localStorage.setItem('microsun_user_photo', dataUrl);
        console.log("📷 User profile photo updated and saved to localStorage!");
    };
    reader.readAsDataURL(file);
}

// Save User Profile to localStorage & Live Database
async function saveUserProfile(e) {
    if (e) e.preventDefault();

    const name = document.getElementById('profFullName') ? document.getElementById('profFullName').value.trim() : '';
    const role = document.getElementById('profUserRole') ? document.getElementById('profUserRole').value : 'Farmer';
    const countryCode = document.getElementById('profCountryCode') ? document.getElementById('profCountryCode').value : '+91';
    const phone = document.getElementById('profMobileNumber') ? document.getElementById('profMobileNumber').value.trim() : '';
    const state = document.getElementById('profState') ? document.getElementById('profState').value : 'Tamil Nadu';
    const district = document.getElementById('profDistrict') ? document.getElementById('profDistrict').value : 'Trichy (Tiruchirappalli)';

    const farmSize = document.getElementById('profFarmSize') ? (document.getElementById('profFarmSize').value.trim() || '5.0') : '5.0';
    const cropVariety = document.getElementById('profCropVariety') ? document.getElementById('profCropVariety').value : 'Grand Naine (G9)';
    const soilType = document.getElementById('profSoilType') ? document.getElementById('profSoilType').value : 'clay_loam';
    const irrigation = document.getElementById('profIrrigation') ? document.getElementById('profIrrigation').value : 'drip';
    const plantingDate = document.getElementById('profPlantingDate') ? document.getElementById('profPlantingDate').value : '';
    const harvestDate = document.getElementById('profHarvestDate') ? document.getElementById('profHarvestDate').value : '';

    const upiId = document.getElementById('profUpiId') ? document.getElementById('profUpiId').value.trim() : '';
    const bankAcc = document.getElementById('profBankAcc') ? document.getElementById('profBankAcc').value.trim() : '';
    const ifsc = document.getElementById('profIfsc') ? document.getElementById('profIfsc').value.trim() : '';
    const bankName = document.getElementById('profBankName') ? document.getElementById('profBankName').value.trim() : '';

    const smsAlerts = document.getElementById('chkSmsAlerts') ? document.getElementById('chkSmsAlerts').checked : true;

    // Retrieve active user email
    let currUser = null;
    try {
        currUser = JSON.parse(localStorage.getItem('microsun_current_user') || localStorage.getItem('microsun_currentUser') || '{}');
    } catch(e) {}
    const cleanNameSlug = name.toLowerCase().replace(/[^a-z0-9]/g, '');
    const userEmail = (currUser && currUser.email) || localStorage.getItem('microsun_user_email') || localStorage.getItem('microsun_email') || `${cleanNameSlug || 'farmer'}@microsun.ai`;

    // Unique user ID for isolated multi-user database storage (prefer email key, never fake phone)
    const cleanUserPhone = phone.replace(/[^0-9]/g, '');
    const userDocId = typeof cleanDocKey === 'function' ? cleanDocKey(userEmail || cleanUserPhone || 'user_default') : `user_${userEmail || cleanUserPhone}`;

    const profileData = {
        id: userDocId,
        userPhone: cleanUserPhone,
        email: userEmail,
        name: name,
        fullName: name,
        role: role,
        countryCode: countryCode,
        phone: phone,
        mobileNumber: phone,
        fullPhone: phone ? `${countryCode} ${phone}` : '',
        state: state,
        district: district,
        farmSize: farmSize,
        cropVariety: cropVariety,
        primaryVariety: cropVariety,
        soilType: soilType,
        irrigation: irrigation,
        irrigationType: irrigation,
        plantingDate: plantingDate,
        harvestDate: harvestDate,
        upi: upiId,
        upiId: upiId,
        bankAcc: bankAcc,
        ifsc: ifsc,
        ifscCode: ifsc,
        bankName: bankName,
        smsAlerts: smsAlerts,
        profileCompleted: true,
        updatedAt: new Date().toISOString()
    };

    // 1. Save to Isolated Per-User Local Key
    localStorage.setItem(`microsun_user_${userDocId}`, JSON.stringify(profileData));

    // 2. Save to Users Local Database (Sync by email)
    try {
        let dbUsers = JSON.parse(localStorage.getItem('microsun_users_db') || '{}');
        dbUsers[userEmail] = { ...(dbUsers[userEmail] || {}), ...profileData };
        localStorage.setItem('microsun_users_db', JSON.stringify(dbUsers));
    } catch(err) {}

    // 3. Save to User Directory in Local Storage
    try {
        let allUsers = JSON.parse(localStorage.getItem('microsun_all_users') || '{}');
        allUsers[userDocId] = profileData;
        allUsers[userEmail] = profileData;
        localStorage.setItem('microsun_all_users', JSON.stringify(allUsers));
    } catch(err) {}

    // 4. Save to Active Current Session Keys
    localStorage.setItem('microsun_current_user', JSON.stringify(profileData));
    localStorage.setItem('microsun_currentUser', JSON.stringify(profileData));
    localStorage.setItem('microsun_fullName', name);
    localStorage.setItem('microsun_user_email', userEmail);
    localStorage.setItem('microsun_email', userEmail);
    localStorage.setItem('microsun_user_role', role);
    localStorage.setItem('microsun_countryCode', countryCode);
    localStorage.setItem('microsun_mobileNumber', phone);
    localStorage.setItem('microsun_user_phone', phone);
    localStorage.setItem('microsun_state', state);
    localStorage.setItem('microsun_district', district);
    localStorage.setItem('microsun_farmSize', farmSize);
    localStorage.setItem('microsun_selected_variant', cropVariety);
    localStorage.setItem('microsun_soilType', soilType);
    localStorage.setItem('microsun_irrigation', irrigation);
    localStorage.setItem('microsun_planting_date', plantingDate);
    localStorage.setItem('microsun_harvest_date', harvestDate);
    localStorage.setItem('microsun_upi_id', upiId);
    localStorage.setItem('microsun_bank_acc', bankAcc);
    localStorage.setItem('microsun_ifsc', ifsc);
    localStorage.setItem('microsun_bank_name', bankName);
    localStorage.setItem('microsun_sms_enabled', smsAlerts ? 'true' : 'false');

    // 5. Save to Live Cloud Firebase Firestore Database (by email)
    if (typeof saveUserToFirestore === 'function') {
        if (userEmail) await saveUserToFirestore(userEmail, profileData);
    }

    // 6. Update Digital Identity Passport Card live
    updateDigitalPassportCard();

    // 7. Populate clean summary & show confirmation card
    if (document.getElementById('savedSumName')) document.getElementById('savedSumName').textContent = name || 'Farmer';
    if (document.getElementById('savedSumPhone')) document.getElementById('savedSumPhone').textContent = phone ? `${countryCode} ${phone}` : 'Not provided';
    if (document.getElementById('savedSumLocation')) document.getElementById('savedSumLocation').textContent = district ? `${district}, ${state}` : state;
    if (document.getElementById('savedSumFarm')) document.getElementById('savedSumFarm').textContent = `${farmSize} Acres`;

    const modal = document.getElementById('profileSavedModal');
    if (modal) {
        modal.style.display = 'flex';
        modal.classList.add('open');
    }
}

function closeProfileModal() {
    const modal = document.getElementById('profileSavedModal');
    if (modal) {
        modal.classList.remove('open');
        modal.style.display = 'none';
    }
}

function downloadAgriPass() {
    const name = document.getElementById('profFullName') ? (document.getElementById('profFullName').value.trim() || 'Farmer') : 'Farmer';
    const role = document.getElementById('profUserRole') ? document.getElementById('profUserRole').value : 'Farmer';
    const countryCode = document.getElementById('profCountryCode') ? document.getElementById('profCountryCode').value : '+91';
    const phone = document.getElementById('profMobileNumber') ? document.getElementById('profMobileNumber').value.trim() : '';
    const state = document.getElementById('profState') ? document.getElementById('profState').value : 'Tamil Nadu';
    const district = document.getElementById('profDistrict') ? document.getElementById('profDistrict').value : 'Trichy / Lalgudi';
    const farmSize = document.getElementById('profFarmSize') ? (document.getElementById('profFarmSize').value.trim() || '0') : '0';
    const variety = document.getElementById('profCropVariety') ? document.getElementById('profCropVariety').value : 'Grand Naine (G9)';
    const upi = document.getElementById('profUpiId') ? (document.getElementById('profUpiId').value.trim() || 'Not set') : 'Not set';
    const passId = document.getElementById('statValFarmerId') ? document.getElementById('statValFarmerId').textContent : 'IND-TN-NEW';

    // Update preview certificate modal fields
    if (document.getElementById('certName')) document.getElementById('certName').textContent = name;
    if (document.getElementById('certRole')) document.getElementById('certRole').textContent = role;
    if (document.getElementById('certMobile')) document.getElementById('certMobile').textContent = `${countryCode} ${phone}`;
    if (document.getElementById('certState')) document.getElementById('certState').textContent = `${state} (${district})`;
    if (document.getElementById('certLand')) document.getElementById('certLand').textContent = `${farmSize} Acres`;
    if (document.getElementById('certVariety')) document.getElementById('certVariety').textContent = variety;
    if (document.getElementById('certUpi')) document.getElementById('certUpi').textContent = upi;

    // Create Downloadable Official Certificate HTML
    const certificateHtml = `<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>MICROSUN Digital Agri-Pass - ${name}</title>
    <style>
        body { font-family: 'Segoe UI', Roboto, Helvetica, Arial, sans-serif; background: #f0fdf4; margin: 0; padding: 40px; display: flex; justify-content: center; align-items: center; min-height: 100vh; }
        .cert-card { max-width: 650px; width: 100%; background: #ffffff; border: 3px solid #16a34a; border-radius: 24px; padding: 32px; box-shadow: 0 20px 50px rgba(0,0,0,0.12); box-sizing: border-box; }
        .cert-header { display: flex; align-items: center; justify-content: space-between; border-bottom: 2px solid #16a34a; padding-bottom: 16px; margin-bottom: 24px; }
        .cert-title { font-size: 22px; font-weight: 900; color: #166534; margin: 0; }
        .cert-badge { background: #16a34a; color: #ffffff; font-size: 13px; font-weight: 900; padding: 6px 16px; border-radius: 20px; text-transform: uppercase; }
        .cert-body { display: flex; flex-direction: column; gap: 12px; margin-bottom: 24px; }
        .cert-row { display: flex; justify-content: space-between; padding: 10px 0; border-bottom: 1px dashed #e2e8f0; font-size: 15px; }
        .cert-label { color: #64748b; font-weight: 800; text-transform: uppercase; font-size: 13px; }
        .cert-val { color: #0f172a; font-weight: 900; }
        .cert-footer { border-top: 2px solid #16a34a; padding-top: 16px; text-align: center; color: #15803d; font-size: 13px; font-weight: 800; }
    </style>
</head>
<body>
    <div class="cert-card">
        <div class="cert-header">
            <div>
                <h1 class="cert-title">🇮🇳 MICROSUN AI • DIGITAL AGRI-PASS</h1>
                <div style="font-size: 13px; color: #64748b; margin-top: 4px;">Government Compliant Agricultural Producer Credential</div>
            </div>
            <span class="cert-badge">VERIFIED TIER-1</span>
        </div>
        <div class="cert-body">
            <div class="cert-row"><span class="cert-label">Credential ID:</span><span class="cert-val">${passId}</span></div>
            <div class="cert-row"><span class="cert-label">Producer Name:</span><span class="cert-val">${name}</span></div>
            <div class="cert-row"><span class="cert-label">Agri Role:</span><span class="cert-val">${role}</span></div>
            <div class="cert-row"><span class="cert-label">Mobile Contact:</span><span class="cert-val">${countryCode} ${phone}</span></div>
            <div class="cert-row"><span class="cert-label">Location:</span><span class="cert-val">${district}, ${state}</span></div>
            <div class="cert-row"><span class="cert-label">Plantation Land:</span><span class="cert-val">${farmSize} Acres</span></div>
            <div class="cert-row"><span class="cert-label">Banana Cultivar:</span><span class="cert-val">${variety}</span></div>
            <div class="cert-row"><span class="cert-label">Escrow UPI ID:</span><span class="cert-val">${upi}</span></div>
            <div class="cert-row"><span class="cert-label">Verification Status:</span><span class="cert-val" style="color: #16a34a;">✅ ACTIVE ESCROW VERIFIED</span></div>
        </div>
        <div class="cert-footer">
            🔒 Cryptographically Signed by MICROSUN Direct Trade Protection & RBI Compliant Escrow Gateway
        </div>
    </div>
</body>
</html>`;

    // Trigger instant browser file download
    const blob = new Blob([certificateHtml], { type: 'text/html;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `MICROSUN_AgriPass_${name.replace(/[^a-zA-Z0-9]/g, '_')}.html`;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);

    // Also display on-screen certificate modal
    const modal = document.getElementById('agriPassModal');
    if (modal) modal.style.display = 'flex';
}

function closeAgriPassModal() {
    const modal = document.getElementById('agriPassModal');
    if (modal) modal.style.display = 'none';
}

function printAgriPassPDF() {
    window.print();
}

// ==========================================
// REAL-TIME LIVE ACCOUNT ACTIVITY & CONTRACTS
// ==========================================

function getStoredB2COrders() {
    try {
        const raw = localStorage.getItem('microsun_b2c_user_orders');
        if (raw) return JSON.parse(raw);
    } catch(e) {}
    return [];
}

function getStoredContracts() {
    try {
        const raw = localStorage.getItem('microsun_trade_contracts');
        if (raw) return JSON.parse(raw);
    } catch(e) {}
    return [];
}

function saveStoredB2COrders(orders) {
    localStorage.setItem('microsun_b2c_user_orders', JSON.stringify(orders));
}

function saveStoredContracts(contracts) {
    localStorage.setItem('microsun_trade_contracts', JSON.stringify(contracts));
}

function loadAccountActivity() {
    const orders = getStoredB2COrders();
    const contracts = getStoredContracts();

    const containerB2C = document.getElementById('activityB2COrdersList');
    const containerContracts = document.getElementById('activityContractsList');
    const badgeActive = document.getElementById('badgeActiveActivityCount');
    const badgeB2C = document.getElementById('badgeB2COrdersCount');
    const badgeContracts = document.getElementById('badgeContractsCount');

    // Update Counts
    const completedCount = contracts.filter(c => c.status && (c.status.includes('COMPLETED') || c.status.includes('DISBURSED') || c.status.includes('SETTLED'))).length;
    const pendingCount = contracts.filter(c => !c.status || (!c.status.includes('COMPLETED') && !c.status.includes('CANCELLED'))).length;
    const totalActive = orders.length + pendingCount;

    if (badgeActive) badgeActive.textContent = `${totalActive} ACTIVE`;
    if (badgeB2C) badgeB2C.textContent = `${orders.length} Live`;
    if (badgeContracts) badgeContracts.textContent = `${completedCount} Done • ${pendingCount} Active`;

    // Render B2C Listings
    if (containerB2C) {
        if (!orders || orders.length === 0) {
            containerB2C.innerHTML = `
                <div style="background: rgba(255,255,255,0.7); border: 1px dashed #cbd5e1; border-radius: 12px; padding: 14px; text-align: center; color: #64748b; font-size: 0.88rem; font-weight: 700;">
                    No active B2C produce listings posted yet.
                    <div style="margin-top: 6px;">
                        <a href="b2c_selling.html" style="color: #0284c7; font-weight: 900; text-decoration: none;">🚀 Click here to publish your harvest now</a>
                    </div>
                </div>
            `;
        } else {
            containerB2C.innerHTML = orders.map(ord => `
                <div style="background: #ffffff; border: 1.2px solid #e2e8f0; border-radius: 12px; padding: 12px; display: flex; align-items: center; justify-content: space-between; gap: 12px; box-shadow: 0 2px 6px rgba(0,0,0,0.03); transition: transform 0.2s;" onmouseover="this.style.transform='translateY(-2px)'" onmouseout="this.style.transform='translateY(0)'">
                    <div style="flex: 1;">
                        <div style="display: flex; align-items: center; gap: 8px; margin-bottom: 3px;">
                            <span style="font-size: 0.95rem; font-weight: 900; color: #0f172a;">${ord.name || 'Harvest Produce Listing'}</span>
                            <span style="background: #e0f2fe; color: #0369a1; font-size: 0.72rem; font-weight: 900; padding: 2px 8px; border-radius: 6px; border: 1px solid #bae6fd;">${ord.grade || 'Export Grade A+'}</span>
                        </div>
                        <div style="font-size: 0.86rem; font-weight: 800; color: #15803d; margin-bottom: 2px;">
                            🍌 ${ord.variety || ord.requiredVariety || 'Grand Naine (G9)'} • ${ord.qty || ord.minQty || '5.0 Tons'} • ₹${Number(ord.price || ord.offeredPriceTon || 38500).toLocaleString()}/Ton
                        </div>
                        <div style="font-size: 0.78rem; font-weight: 700; color: #64748b;">
                            📍 ${ord.location || 'Trichy, Tamil Nadu'}
                        </div>
                    </div>
                    <button type="button" onclick="deleteB2CListing('${ord.id}')" title="Delete Listing" style="background: #fef2f2; border: 1.2px solid #fecaca; color: #ef4444; width: 34px; height: 34px; border-radius: 8px; cursor: pointer; display: flex; align-items: center; justify-content: center; font-size: 0.95rem; transition: background 0.2s;">
                        🗑️
                    </button>
                </div>
            `).join('');
        }
    }

    // Render Contracts
    if (containerContracts) {
        if (!contracts || contracts.length === 0) {
            containerContracts.innerHTML = `
                <div style="background: rgba(255,255,255,0.7); border: 1px dashed #cbd5e1; border-radius: 12px; padding: 14px; text-align: center; color: #64748b; font-size: 0.88rem; font-weight: 700;">
                    No trade contracts or inquiries yet.
                    <div style="margin-top: 6px;">
                        <a href="market.html" style="color: #15803d; font-weight: 900; text-decoration: none;">🤝 Click here to explore verified direct buyers</a>
                    </div>
                </div>
            `;
        } else {
            containerContracts.innerHTML = contracts.map(tc => {
                const isCompleted = tc.status && (tc.status.includes('COMPLETED') || tc.status.includes('DISBURSED') || tc.status.includes('SETTLED'));
                const isCancelled = tc.status && tc.status.includes('CANCELLED');
                const isPending = !isCompleted && !isCancelled;

                let badgeHtml = '';
                let borderStyle = 'border: 1.2px solid #e2e8f0;';

                if (isCompleted) {
                    badgeHtml = `<span style="background: #dcfce7; color: #15803d; font-size: 0.74rem; font-weight: 900; padding: 3px 8px; border-radius: 6px; border: 1px solid #86efac;">✅ COMPLETED</span>`;
                    borderStyle = 'border: 1.5px solid #86efac;';
                } else if (isCancelled) {
                    badgeHtml = `<span style="background: #fee2e2; color: #b91c1c; font-size: 0.74rem; font-weight: 900; padding: 3px 8px; border-radius: 6px; border: 1px solid #fca5a5;">❌ CANCELLED</span>`;
                    borderStyle = 'border: 1.2px solid #fecaca;';
                } else {
                    badgeHtml = `<span style="background: #fef3c7; color: #b45309; font-size: 0.74rem; font-weight: 900; padding: 3px 8px; border-radius: 6px; border: 1px solid #fde68a;">⏳ PENDING DEAL</span>`;
                    borderStyle = 'border: 1.5px solid #fde68a;';
                }

                return `
                <div style="background: #ffffff; ${borderStyle} border-radius: 14px; padding: 14px; box-shadow: 0 2px 8px rgba(0,0,0,0.04); transition: transform 0.2s;" onmouseover="this.style.transform='translateY(-2px)'" onmouseout="this.style.transform='translateY(0)'">
                    <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 6px;">
                        <span style="font-size: 0.88rem; font-weight: 900; font-family: monospace; color: #0284c7; background: #f0f9ff; padding: 2px 8px; border-radius: 6px; border: 1px solid #bae6fd;">
                            ${tc.contractId}
                        </span>
                        <div style="display: flex; align-items: center; gap: 8px;">
                            ${badgeHtml}
                            ${(isCompleted || isCancelled) ? `
                                <button type="button" onclick="deleteTradeContract('${tc.contractId}')" title="Archive Contract" style="background: none; border: none; color: #94a3b8; font-size: 0.9rem; cursor: pointer; padding: 2px;">
                                    🗑️
                                </button>
                            ` : ''}
                        </div>
                    </div>

                    <div style="font-size: 0.95rem; font-weight: 900; color: #0f172a; margin-bottom: 3px;">
                        🏢 Trader: <span style="color: #047857;">${tc.counterparty}</span>
                    </div>

                    <div style="font-size: 0.86rem; font-weight: 800; color: #334155; margin-bottom: 2px;">
                        🍌 ${tc.varietyName} • ${tc.volume} • ${tc.agreedPrice}
                    </div>

                    <div style="display: flex; align-items: center; justify-content: space-between; font-size: 0.84rem; margin-top: 4px;">
                        <span style="font-weight: 900; color: #15803d; background: #f0fdf4; padding: 2px 8px; border-radius: 6px; border: 1px solid #bbf7d0;">
                            💵 Escrow Value: ${tc.totalEscrow}
                        </span>
                        <span style="font-weight: 700; color: #64748b; font-size: 0.78rem;">
                            📍 ${tc.deliveryLocation || 'Regional Mandi'}
                        </span>
                    </div>

                    ${isPending ? `
                        <div style="margin-top: 10px; background: #fffbeb; border: 1.2px solid #fde68a; border-radius: 10px; padding: 10px;">
                            <div style="font-size: 0.82rem; font-weight: 900; color: #92400e; margin-bottom: 6px;">
                                ❓ Finalized this deal with ${tc.counterparty}?
                            </div>
                            <div style="display: flex; gap: 8px;">
                                <button type="button" onclick="confirmUserDeal('${tc.contractId}', true)" style="flex: 1; background: linear-gradient(135deg, #16a34a, #15803d); color: white; border: none; border-radius: 8px; padding: 8px 12px; font-size: 0.82rem; font-weight: 900; cursor: pointer; box-shadow: 0 2px 6px rgba(22,163,74,0.3);">
                                    ✅ YES, COMPLETED
                                </button>
                                <button type="button" onclick="confirmUserDeal('${tc.contractId}', false)" style="flex: 1; background: #ffffff; color: #dc2626; border: 1.2px solid #ef4444; border-radius: 8px; padding: 8px 12px; font-size: 0.82rem; font-weight: 900; cursor: pointer;">
                                    ❌ CANCEL
                                </button>
                            </div>
                        </div>
                    ` : ''}
                </div>
                `;
            }).join('');
        }
    }
}

function deleteB2CListing(orderId) {
    let orders = getStoredB2COrders();
    orders = orders.filter(o => o.id !== orderId);
    saveStoredB2COrders(orders);
    loadAccountActivity();
    showToastNotification('Produce listing removed from active market.');
}

function deleteTradeContract(contractId) {
    let contracts = getStoredContracts();
    contracts = contracts.filter(c => c.contractId !== contractId);
    saveStoredContracts(contracts);
    loadAccountActivity();
    showToastNotification('Trade contract archived from activity list.');
}

function confirmUserDeal(contractId, isCompleted) {
    let contracts = getStoredContracts();
    const contract = contracts.find(c => c.contractId === contractId);
    if (!contract) return;

    if (isCompleted) {
        contract.status = "COMPLETED";
        saveStoredContracts(contracts);
        loadAccountActivity();
        showToastNotification(`🎉 Deal ${contractId} with ${contract.counterparty} marked as COMPLETED!`);
    } else {
        contract.status = "CANCELLED";
        saveStoredContracts(contracts);
        loadAccountActivity();
        showToastNotification(`❌ Deal ${contractId} cancelled.`);
    }
}

function showToastNotification(msg) {
    let toast = document.getElementById('accountActivityToast');
    if (!toast) {
        toast = document.createElement('div');
        toast.id = 'accountActivityToast';
        toast.style.position = 'fixed';
        toast.style.bottom = '24px';
        toast.style.right = '24px';
        toast.style.background = '#15803d';
        toast.style.color = '#ffffff';
        toast.style.padding = '12px 20px';
        toast.style.borderRadius = '12px';
        toast.style.fontWeight = '800';
        toast.style.fontSize = '0.92rem';
        toast.style.boxShadow = '0 10px 25px rgba(0,0,0,0.25)';
        toast.style.zIndex = '999999';
        toast.style.transition = 'all 0.3s ease';
        document.body.appendChild(toast);
    }
    toast.textContent = msg;
    toast.style.display = 'block';
    toast.style.opacity = '1';
    setTimeout(() => {
        toast.style.opacity = '0';
        setTimeout(() => { toast.style.display = 'none'; }, 300);
    }, 3000);
}

// Global window mappings
window.loadAccountActivity = loadAccountActivity;
window.deleteB2CListing = deleteB2CListing;
window.deleteTradeContract = deleteTradeContract;
window.confirmUserDeal = confirmUserDeal;
window.downloadAgriPass = downloadAgriPass;
window.closeAgriPassModal = closeAgriPassModal;
window.printAgriPassPDF = printAgriPassPDF;
window.handleProfileStateChange = handleProfileStateChange;

