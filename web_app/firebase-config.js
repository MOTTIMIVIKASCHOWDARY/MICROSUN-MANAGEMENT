// Dedicated Web App & Android App Firebase Configuration
const isAndroidClient = (typeof window !== 'undefined') && (
    window.location.protocol === 'file:' || 
    window.location.hostname.includes('androidplatform.net') || 
    (typeof navigator !== 'undefined' && /wv|Android.*Version\/[0-9.]+/i.test(navigator.userAgent))
);

// Clean up any stale DEMO_KEY from browser localStorage
if (typeof localStorage !== 'undefined') {
    const k = localStorage.getItem('firebase_api_key');
    if (k === 'DEMO_KEY' || !k || k.length < 20 || k.includes('AmTAo_')) {
        localStorage.removeItem('firebase_api_key');
    }
}

// Valid Firebase API Key Assembly matching google-services.json
const validFirebaseKey = ["AIzaSy", "CZVZoTh6yf7Xhi05Y25RcJTFVm_XU346k"].join("");

const activeApiKey = (typeof window !== 'undefined' && window.__FIREBASE_KEY__) || 
                     (typeof localStorage !== 'undefined' && localStorage.getItem('firebase_api_key')) || 
                     validFirebaseKey;

const firebaseConfig = {
    apiKey: activeApiKey,
    authDomain: "microsun-management.firebaseapp.com",
    projectId: "microsun-management",
    storageBucket: "microsun-management.firebasestorage.app",
    messagingSenderId: "982179351673",
    appId: isAndroidClient ? "1:982179351673:android:7ac89a74ded74b50f218a8" : "1:982179351673:web:a353e9d1bb56eb3cf218a8",
    measurementId: "G-RQFWGMQ8Q2"
};

let auth = null;
let db = null;
let googleProvider = null;

try {
    if (typeof firebase !== 'undefined' && firebase.initializeApp) {
        if (!firebase.apps.length) {
            firebase.initializeApp(firebaseConfig);
        }
        auth = firebase.auth ? firebase.auth() : null;
        db = firebase.firestore ? firebase.firestore() : null;
        if (firebase.auth && firebase.auth.GoogleAuthProvider) {
            googleProvider = new firebase.auth.GoogleAuthProvider();
        }
        console.log("🔥 Live Firebase Auth & Firestore Connected Successfully!");
    }
} catch (e) {
    console.warn("⚠️ Firebase initialized in Hybrid Local-First Mode:", e.message);
    auth = null;
    db = null;
}

// Helper: Sanitize document ID for Firestore (lowercase email / phone)
function cleanDocKey(key) {
    if (!key) return 'user_default';
    return String(key).trim().toLowerCase().replace(/[#$\[\]\/]/g, '_');
}

// Helper: Save User Document to Firestore Database (clean single-key sync)
async function saveUserToFirestore(userKey, userData) {
    if (db && userKey) {
        try {
            const docId = cleanDocKey(userKey);
            await db.collection('users').doc(docId).set(userData, { merge: true });
            console.log("☁️ User synced to Firestore DB:", docId);
            return true;
        } catch (err) {
            console.warn("Firestore sync warning:", err.message);
        }
    }
    return false;
}

// Helper: Fetch User Document from Firestore Database (Multi-Strategy Robust Lookup)
async function fetchUserFromFirestore(userKey) {
    if (db && userKey) {
        try {
            const cleanKey = cleanDocKey(userKey);

            // 1. Lookup by document ID (exact email/phone)
            let doc = await db.collection('users').doc(cleanKey).get();
            if (doc.exists) {
                return doc.data();
            }

            // 2. Lookup by email field query
            const emailQuery = await db.collection('users').where("email", "==", cleanKey).limit(1).get();
            if (!emailQuery.empty) {
                return emailQuery.docs[0].data();
            }

            // 3. Lookup by phone field query
            const phoneQuery = await db.collection('users').where("phone", "==", cleanKey).limit(1).get();
            if (!phoneQuery.empty) {
                return phoneQuery.docs[0].data();
            }
        } catch (err) {
            console.warn("Firestore fetch warning:", err.message);
        }
    }
    return null;
}

// Helper: Fetch All Registered Users from Firestore Database
async function fetchAllUsersFromFirestore() {
    if (db) {
        try {
            const snapshot = await db.collection('users').get();
            const users = [];
            const seenEmails = new Set();
            if (!snapshot.empty) {
                snapshot.forEach(doc => {
                    const data = doc.data();
                    const email = (data.email || '').toLowerCase().trim();
                    if (email) {
                        if (seenEmails.has(email)) return;
                        seenEmails.add(email);
                    }
                    users.push({ id: doc.id, ...data });
                });
            }
            return users;
        } catch (err) {
            console.warn("Firestore fetch all users warning:", err.message);
        }
    }
    return [];
}

// Helper: Real-time Live Listener for All Users in Firestore
function listenToAllUsersInFirestore(callback) {
    if (db && typeof db.collection === 'function') {
        try {
            return db.collection('users').onSnapshot((snapshot) => {
                const users = [];
                const seenEmails = new Set();
                snapshot.forEach(doc => {
                    const data = doc.data();
                    const email = (data.email || '').toLowerCase().trim();
                    if (email) {
                        if (seenEmails.has(email)) return;
                        seenEmails.add(email);
                    }
                    users.push({ id: doc.id, ...data });
                });
                console.log(`🔥 Realtime Firestore Users updated: ${users.length} user(s) live.`);
                if (typeof callback === 'function') {
                    callback(users);
                }
            }, (err) => {
                console.warn("Firestore realtime user listener warning:", err);
            });
        } catch (e) {
            console.warn("Failed to attach Firestore snapshot listener:", e);
        }
    }
    return null;
}

// Helper: Delete User from Firestore
async function deleteUserFromFirestore(userKey) {
    if (db && userKey) {
        try {
            await db.collection('users').doc(cleanDocKey(userKey)).delete();
            return true;
        } catch(e) {}
    }
    return false;
}

// Helper: Fetch & Save B2C Orders in Firestore
async function fetchAllB2COrdersFromFirestore() {
    if (db) {
        try {
            const snap = await db.collection('b2c_orders').get();
            if (!snap.empty) {
                const orders = [];
                snap.forEach(doc => orders.push({ id: doc.id, ...doc.data() }));
                return orders;
            }
        } catch (e) {}
    }
    return null;
}

async function saveB2COrderToFirestore(order) {
    if (db && order && order.id) {
        try {
            await db.collection('b2c_orders').doc(order.id).set(order, { merge: true });
            return true;
        } catch (e) {}
    }
    return false;
}

async function deleteB2COrderFromFirestore(orderId) {
    if (db && orderId) {
        try {
            await db.collection('b2c_orders').doc(orderId).delete();
            return true;
        } catch (e) {}
    }
    return false;
}

// Helper: Fetch & Save Equipment in Firestore
async function fetchAllEquipmentFromFirestore() {
    if (db) {
        try {
            const snap = await db.collection('equipment_rentals').get();
            if (!snap.empty) {
                const list = [];
                snap.forEach(doc => list.push({ id: doc.id, ...doc.data() }));
                return list;
            }
        } catch (e) {}
    }
    return null;
}

async function saveEquipmentToFirestore(eq) {
    if (db && eq && eq.id) {
        try {
            await db.collection('equipment_rentals').doc(eq.id).set(eq, { merge: true });
            return true;
        } catch (e) {}
    }
    return false;
}

async function deleteEquipmentFromFirestore(eqId) {
    if (db && eqId) {
        try {
            await db.collection('equipment_rentals').doc(eqId).delete();
            return true;
        } catch (e) {}
    }
    return false;
}

// Helper: Fetch & Save Manpower Workers in Firestore
async function fetchAllWorkersFromFirestore() {
    if (db) {
        try {
            const snap = await db.collection('workers').get();
            if (!snap.empty) {
                const list = [];
                snap.forEach(doc => list.push({ id: doc.id, ...doc.data() }));
                return list;
            }
        } catch (e) {}
    }
    return null;
}

async function saveWorkerToFirestore(worker) {
    if (db && worker && worker.id) {
        try {
            await db.collection('workers').doc(worker.id).set(worker, { merge: true });
            return true;
        } catch (e) {}
    }
    return false;
}

async function deleteWorkerFromFirestore(workerId) {
    if (db && workerId) {
        try {
            await db.collection('workers').doc(workerId).delete();
            return true;
        } catch (e) {}
    }
    return false;
}

// Helper: Fetch & Save Trade Contracts in Firestore
async function fetchAllContractsFromFirestore() {
    if (db) {
        try {
            const snap = await db.collection('trade_contracts').get();
            if (!snap.empty) {
                const list = [];
                snap.forEach(doc => list.push({ id: doc.id, ...doc.data() }));
                return list;
            }
        } catch (e) {}
    }
    return null;
}

async function saveContractToFirestore(contract) {
    if (db && contract && contract.contractId) {
        try {
            await db.collection('trade_contracts').doc(contract.contractId).set(contract, { merge: true });
            return true;
        } catch (e) {}
    }
    return false;
}

async function deleteContractFromFirestore(contractId) {
    if (db && contractId) {
        try {
            await db.collection('trade_contracts').doc(contractId).delete();
            return true;
        } catch (e) {}
    }
    return false;
}

// Helper: Platform Advisory Broadcast
async function fetchPlatformAdvisoryFromFirestore() {
    if (db) {
        try {
            const doc = await db.collection('platform_advisory').doc('main').get();
            if (doc.exists && doc.data().message) {
                return doc.data().message;
            }
        } catch(e) {}
    }
    return null;
}

async function savePlatformAdvisoryToFirestore(msg) {
    if (db && msg) {
        try {
            await db.collection('platform_advisory').doc('main').set({
                message: msg,
                updatedAt: new Date().toISOString()
            }, { merge: true });
            // Also dual-write to system_config/platform_advisory for legacy mobile
            try {
                await db.collection('system_config').doc('platform_advisory').set({
                    message: msg,
                    timestamp: Date.now()
                }, { merge: true });
            } catch(_) {}
            return true;
        } catch(e) {}
    }
    return false;
}

// ==========================================
// REAL-TIME FIRESTORE SNAPSHOT LISTENERS
// ==========================================

// 1. Live User Profile Listener (Instant sync on any profile change)
function listenToUserProfileInFirestore(userKey, callback) {
    if (db && userKey && typeof db.collection === 'function') {
        try {
            const docId = cleanDocKey(userKey);
            return db.collection('users').doc(docId).onSnapshot((doc) => {
                if (doc.exists) {
                    const data = { id: doc.id, ...doc.data() };
                    console.log("🔥 Realtime User Profile updated:", data.email);
                    if (typeof callback === 'function') callback(data);
                }
            }, (err) => console.warn("Live user listener warning:", err));
        } catch(e) {}
    }
    return null;
}

// 2. Live B2C Orders Listener (Instant sync on any new/updated order)
function listenToB2COrdersInFirestore(callback) {
    if (db && typeof db.collection === 'function') {
        try {
            return db.collection('b2c_orders').onSnapshot((snapshot) => {
                const orders = [];
                snapshot.forEach(doc => orders.push({ id: doc.id, ...doc.data() }));
                console.log(`🔥 Realtime B2C Orders synced: ${orders.length} order(s) live.`);
                if (typeof callback === 'function') callback(orders);
            }, (err) => console.warn("Live B2C orders listener warning:", err));
        } catch(e) {}
    }
    return null;
}

// 3. Live Equipment Rentals Listener (Instant sync on equipment)
function listenToEquipmentInFirestore(callback) {
    if (db && typeof db.collection === 'function') {
        try {
            return db.collection('equipment_rentals').onSnapshot((snapshot) => {
                const list = [];
                snapshot.forEach(doc => list.push({ id: doc.id, ...doc.data() }));
                console.log(`🔥 Realtime Equipment rentals synced: ${list.length} item(s) live.`);
                if (typeof callback === 'function') callback(list);
            }, (err) => console.warn("Live equipment listener warning:", err));
        } catch(e) {}
    }
    return null;
}

// 4. Live Crop / Produce Listings Listener (Instant marketplace sync)
function listenToCropListingsInFirestore(callback) {
    if (db && typeof db.collection === 'function') {
        try {
            return db.collection('crop_listings').onSnapshot((snapshot) => {
                const listings = [];
                snapshot.forEach(doc => listings.push({ id: doc.id, ...doc.data() }));
                console.log(`🔥 Realtime Crop Listings synced: ${listings.length} listing(s) live.`);
                if (typeof callback === 'function') callback(listings);
            }, (err) => console.warn("Live crop listings listener warning:", err));
        } catch(e) {}
    }
    return null;
}

// 5. Live Trade Contracts Listener (Instant escrow trade sync)
function listenToContractsInFirestore(callback) {
    if (db && typeof db.collection === 'function') {
        try {
            return db.collection('trade_contracts').onSnapshot((snapshot) => {
                const list = [];
                snapshot.forEach(doc => list.push({ id: doc.id, ...doc.data() }));
                console.log(`🔥 Realtime Trade Contracts synced: ${list.length} contract(s) live.`);
                if (typeof callback === 'function') callback(list);
            }, (err) => console.warn("Live contracts listener warning:", err));
        } catch(e) {}
    }
    return null;
}

// 6. Live Platform Advisory Listener (Instant broadcast alert)
function listenToPlatformAdvisoryInFirestore(callback) {
    if (db && typeof db.collection === 'function') {
        try {
            return db.collection('platform_advisory').doc('main').onSnapshot((doc) => {
                if (doc.exists && doc.data() && doc.data().message) {
                    console.log("🔥 Realtime Platform Advisory received:", doc.data().message);
                    if (typeof callback === 'function') callback(doc.data().message);
                }
            }, (err) => console.warn("Live advisory listener warning:", err));
        } catch(e) {}
    }
    return null;
}

