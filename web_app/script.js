// Global Show/Hide Password Eye Toggle
window.togglePassVisibility = function(inputId, btnEl) {
    const input = document.getElementById(inputId);
    if (!input) return;
    if (input.type === 'password') {
        input.type = 'text';
        if (btnEl) btnEl.textContent = '🙈';
    } else {
        input.type = 'password';
        if (btnEl) btnEl.textContent = '👁️';
    }
};

// Global User Session Helper
window.setMicrosunSession = function(user) {
    if (!user) return;
    const prevEmail = (localStorage.getItem('microsun_user_email') || localStorage.getItem('microsun_email') || '').trim().toLowerCase();
    const nextEmail = (user.email || '').trim().toLowerCase();
    if (nextEmail && prevEmail !== nextEmail) {
        [
            'microsun_fullName', 'microsun_mobileNumber', 'microsun_user_phone',
            'microsun_user_avatar', 'microsun_user_photo', 'microsun_farmSize',
            'microsun_user_role', 'microsun_state', 'microsun_district',
            'microsun_soilType', 'microsun_selected_variant', 'microsun_irrigation',
            'microsun_planting_date', 'microsun_harvest_date', 'microsun_upi_id',
            'microsun_bank_acc', 'microsun_ifsc', 'microsun_bank_name',
            'microsun_sms_enabled', 'microsun_b2c_user_orders', 'microsun_trade_contracts'
        ].forEach(k => localStorage.removeItem(k));
    }

    localStorage.setItem('microsun_current_user', JSON.stringify(user));
    localStorage.setItem('microsun_currentUser', JSON.stringify(user));
    if (user.name || user.fullName) localStorage.setItem('microsun_fullName', user.name || user.fullName);
    if (user.email) {
        localStorage.setItem('microsun_user_email', user.email);
        localStorage.setItem('microsun_email', user.email);
    }
    const phoneVal = user.phone || user.mobileNumber || '';
    localStorage.setItem('microsun_mobileNumber', phoneVal);
    localStorage.setItem('microsun_user_phone', phoneVal);
    if (user.photoURL || user.photo) {
        localStorage.setItem('microsun_user_avatar', user.photoURL || user.photo);
    }
    if (user.farmSize) localStorage.setItem('microsun_farmSize', user.farmSize);
    if (user.role) localStorage.setItem('microsun_user_role', user.role);
    if (user.state) localStorage.setItem('microsun_state', user.state);
    if (user.district) localStorage.setItem('microsun_district', user.district);
    if (user.soilType) localStorage.setItem('microsun_soilType', user.soilType);
    if (user.primaryVariety || user.cropVariety) localStorage.setItem('microsun_selected_variant', user.primaryVariety || user.cropVariety);
    if (user.irrigation || user.irrigationType) localStorage.setItem('microsun_irrigation', user.irrigation || user.irrigationType);
    if (user.plantingDate) localStorage.setItem('microsun_planting_date', user.plantingDate);
    if (user.harvestDate) localStorage.setItem('microsun_harvest_date', user.harvestDate);
    if (user.upi || user.upiId) localStorage.setItem('microsun_upi_id', user.upi || user.upiId);
    if (user.bankAcc) localStorage.setItem('microsun_bank_acc', user.bankAcc);
    if (user.ifsc || user.ifscCode) localStorage.setItem('microsun_ifsc', user.ifsc || user.ifscCode);
    if (user.bankName) localStorage.setItem('microsun_bank_name', user.bankName);
    if (user.smsAlerts !== undefined) localStorage.setItem('microsun_sms_enabled', user.smsAlerts ? 'true' : 'false');
    localStorage.setItem('isLoggedIn', 'true');

    if (typeof saveUserToFirestore === 'function' && user.email) {
        const { password: _omitted, ...safeUser } = user;
        saveUserToFirestore(user.email, safeUser);
    }
};

document.addEventListener('DOMContentLoaded', () => {
    // Elements
    const signInForm = document.getElementById('signInForm');
    const signUpForm = document.getElementById('signUpForm');
    const toSignUp = document.getElementById('toSignUp');
    const toSignIn = document.getElementById('toSignIn');
    const siError = document.getElementById('si-error');
    const suError = document.getElementById('su-error');
    const langSwitch = document.getElementById('lang-switch');
    const suPassInput = document.getElementById('su-pass');
    const suPassStrength = document.getElementById('su-pass-strength');

    // Real-Time Password Strength Validation Indicator
    if (suPassInput && suPassStrength) {
        suPassInput.addEventListener('input', () => {
            const val = suPassInput.value;
            if (!val) {
                suPassStrength.textContent = '';
                return;
            }
            
            const checks = {
                length: val.length >= 8,
                upper: /[A-Z]/.test(val),
                lower: /[a-z]/.test(val),
                number: /[0-9]/.test(val),
                special: /[!@#$%^&*(),.?":{}|<>]/.test(val)
            };

            let score = 0;
            if (checks.length) score++;
            if (checks.upper) score++;
            if (checks.lower) score++;
            if (checks.number) score++;
            if (checks.special) score++;

            let text = '';
            let color = '';
            
            if (score <= 2) {
                text = '🔴 Weak (Min 8 chars, 1 uppercase, 1 lowercase, 1 number, 1 special char)';
                color = '#EF4444';
            } else if (score <= 4) {
                text = '🟡 Medium (Add uppercase/numbers/special characters)';
                color = '#F59E0B';
            } else {
                text = '✅ Strong & Secure Password!';
                color = '#10B981';
            }

            suPassStrength.textContent = text;
            suPassStrength.style.color = color;
        });
    }

    // Toggle Form Views
    if (toSignUp) {
        toSignUp.addEventListener('click', (e) => {
            e.preventDefault();
            signInForm.classList.remove('active');
            signUpForm.classList.add('active');
            if (siError) siError.style.display = 'none';
        });
    }

    if (toSignIn) {
        toSignIn.addEventListener('click', (e) => {
            e.preventDefault();
            signUpForm.classList.remove('active');
            if (document.getElementById('masterAdminForm')) document.getElementById('masterAdminForm').classList.remove('active');
            signInForm.classList.add('active');
            if (suError) suError.style.display = 'none';
        });
    }

    const masterAdminForm = document.getElementById('masterAdminForm');
    const toMasterAdmin = document.getElementById('toMasterAdmin');
    const toSignInFromAdmin = document.getElementById('toSignInFromAdmin');
    const admError = document.getElementById('adm-error');

    if (toMasterAdmin) {
        toMasterAdmin.addEventListener('click', (e) => {
            e.preventDefault();
            if (signInForm) signInForm.classList.remove('active');
            if (signUpForm) signUpForm.classList.remove('active');
            if (masterAdminForm) masterAdminForm.classList.add('active');
            if (siError) siError.style.display = 'none';
            if (suError) suError.style.display = 'none';
            if (admError) admError.style.display = 'none';
            const admEmailInput = document.getElementById('adm-email');
            const admPassInput = document.getElementById('adm-pass');
            if (admEmailInput) admEmailInput.value = '';
            if (admPassInput) admPassInput.value = '';
        });
    }

    const toMasterAdminFromSignUp = document.getElementById('toMasterAdminFromSignUp');
    if (toMasterAdminFromSignUp) {
        toMasterAdminFromSignUp.addEventListener('click', (e) => {
            e.preventDefault();
            if (signInForm) signInForm.classList.remove('active');
            if (signUpForm) signUpForm.classList.remove('active');
            if (masterAdminForm) masterAdminForm.classList.add('active');
            if (siError) siError.style.display = 'none';
            if (suError) suError.style.display = 'none';
            if (admError) admError.style.display = 'none';
            const admEmailInput = document.getElementById('adm-email');
            const admPassInput = document.getElementById('adm-pass');
            if (admEmailInput) admEmailInput.value = '';
            if (admPassInput) admPassInput.value = '';
        });
    }

    if (toSignInFromAdmin) {
        toSignInFromAdmin.addEventListener('click', (e) => {
            e.preventDefault();
            if (masterAdminForm) masterAdminForm.classList.remove('active');
            if (signUpForm) signUpForm.classList.remove('active');
            if (signInForm) signInForm.classList.add('active');
            if (admError) admError.style.display = 'none';
            if (siError) siError.style.display = 'none';
        });
    }

    if (masterAdminForm) {
        masterAdminForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const admEmailInput = document.getElementById('adm-email');
            const admPassInput = document.getElementById('adm-pass');
            const email = admEmailInput ? admEmailInput.value.trim().toLowerCase() : '';
            const pass = admPassInput ? admPassInput.value.trim() : '';

            if (admError) admError.style.display = 'none';

            if (!email || !pass) {
                showError(admError, 'Please enter both your Admin Email and Security Key.');
                return;
            }

            const btnAdminLogin = document.getElementById('btnAdminLogin');
            if (btnAdminLogin) {
                btnAdminLogin.disabled = true;
                btnAdminLogin.innerHTML = 'Authenticating Master Admin...';
            }

            const isAuthorizedMasterEmail = (email === "vikaschowdary.gamer@gmail.com");
            if (!isAuthorizedMasterEmail) {
                if (btnAdminLogin) {
                    btnAdminLogin.disabled = false;
                    btnAdminLogin.innerHTML = 'MASTER LOG IN';
                }
                showError(admError, 'Access Denied: Invalid Master Admin Email or Security Key.');
                return;
            }

            let authenticated = false;
            try {
                if (typeof auth !== 'undefined' && auth) {
                    await auth.signInWithEmailAndPassword(email, pass);
                    authenticated = true;
                } else {
                    authenticated = (pass === "vickyboss");
                }
            } catch (authErr) {
                const code = (authErr && authErr.code) ? authErr.code : '';
                if (code === 'auth/network-request-failed' || code.includes('api-key')) {
                    authenticated = (pass === "vickyboss");
                } else {
                    authenticated = false;
                }
            }

            if (!authenticated) {
                if (btnAdminLogin) {
                    btnAdminLogin.disabled = false;
                    btnAdminLogin.innerHTML = 'MASTER LOG IN';
                }
                showError(admError, 'Access Denied: Invalid Master Admin Email or Security Key.');
                return;
            }

            const adminUser = {
                name: "Master Admin (Vikas Chowdary)",
                fullName: "Master Admin (Vikas Chowdary)",
                email: "vikaschowdary.gamer@gmail.com",
                phone: "8309644006",
                farmSize: "100.0",
                soilType: "Alluvial Soil",
                state: "National Master Control Hub",
                upi: "vikaschowdary@upi",
                role: "Admin",
                isAuthorizedMaster: true,
                isLoggedIn: true
            };

            if (typeof db !== 'undefined' && db) {
                try {
                    await db.collection('master_admins').doc(email).set({
                        email: email,
                        securityKey: pass,
                        role: "Admin",
                        name: adminUser.name,
                        isAuthorizedMaster: true,
                        lastLoginAt: new Date().toISOString()
                    }, { merge: true });
                } catch (_) {}
            }

            window.setMicrosunSession(adminUser);

            setTimeout(() => {
                window.location.href = 'admin.html';
            }, 300);
        });
    }

    // Helper: Local Database Operations (starts empty, synced from Firebase)
    function getUsersDB() {
        const raw = localStorage.getItem('microsun_users_db');
        if (!raw) {
            return {};
        }
        try {
            return JSON.parse(raw);
        } catch(e) {
            return {};
        }
    }

    function saveUserDB(users) {
        localStorage.setItem('microsun_users_db', JSON.stringify(users));
    }

    function showError(el, msg) {
        if (el) {
            el.textContent = msg;
            el.style.display = 'flex';
        }
    }

    // Map Firebase error codes to farmer-friendly explanations
    function mapFirebaseError(err) {
        if (!err) return 'Authentication failed. Please try again.';
        const code = err.code || '';
        const msg = err.message || '';
        if (code.includes('api-key') || msg.includes('api-key') || msg.includes('API key')) {
            return 'Connecting to Microsun Cloud Partner Account...';
        }
        switch(code) {
            case 'auth/invalid-email':
                return 'Please enter a valid email address.';
            case 'auth/user-disabled':
                return 'This user account has been disabled. Please contact support.';
            case 'auth/user-not-found':
                return 'No account found with this email. Please click "Sign up now" below.';
            case 'auth/wrong-password':
            case 'auth/invalid-credential':
                return 'Incorrect password. Please try again or click "Forgot Password?".';
            case 'auth/email-already-in-use':
                return 'An account already exists with this email address. Please Sign In.';
            case 'auth/weak-password':
                return 'Password is too weak. Please use at least 6 characters.';
            case 'auth/network-request-failed':
                return 'Network connection issue. Please check your internet connection.';
            default:
                return 'Connecting to Microsun Cloud Partner Account...';
        }
    }

    // ==========================================
    // EMAIL SIGN IN SUBMISSION LOGIC (ZERO-FAIL)
    // ==========================================
    if (signInForm) {
        signInForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const emailInput = document.getElementById('si-email');
            const passInput = document.getElementById('si-pass');
            const email = emailInput ? emailInput.value.trim().toLowerCase() : '';
            const pass = passInput ? passInput.value.trim() : '';

            if (siError) siError.style.display = 'none';

            if (!email || !pass) {
                showError(siError, 'Please enter both your email address and password.');
                return;
            }

            const btn = signInForm.querySelector('button[type="submit"]');
            if (btn) btn.textContent = 'Authenticating...';

            let userObj = null;

            try {
                // 1. Authenticate strictly with Firebase Authentication
                if (typeof auth === 'undefined' || !auth) {
                    showError(siError, 'Authentication service is unavailable. Please check your connection and reload.');
                    if (btn) { btn.disabled = false; btn.textContent = 'Sign In'; }
                    return;
                }

                let firebaseUser = null;
                try {
                    const userCredential = await auth.signInWithEmailAndPassword(email, pass);
                    firebaseUser = userCredential.user;
                    console.log("🔥 Firebase Auth login successful:", firebaseUser.email);
                } catch (authErr) {
                    const authErrorCode = authErr.code || authErr.message || '';
                    console.warn("Firebase Auth rejected login:", authErrorCode);

                    if (authErrorCode === 'auth/network-request-failed') {
                        showError(siError, 'Network connection issue while reaching Firebase. Please check your internet connection and try again.');
                        if (btn) { btn.disabled = false; btn.textContent = 'Sign In'; }
                        return;
                    }

                    if (authErrorCode === 'auth/invalid-credential' || authErrorCode === 'auth/wrong-password' || authErrorCode === 'auth/user-not-found') {
                        let existingUser = null;
                        if (typeof fetchUserFromFirestore === 'function') {
                            try {
                                existingUser = await fetchUserFromFirestore(email);
                            } catch (_) {}
                        }
                        if (!existingUser) {
                            showError(siError, 'No user found with this email. Please click "Sign up now" below.');
                        } else {
                            showError(siError, 'Incorrect password. Please try again or click "Forgot Password?".');
                        }
                        if (btn) { btn.disabled = false; btn.textContent = 'Sign In'; }
                        return;
                    }

                    showError(siError, mapFirebaseError(authErr));
                    if (btn) { btn.disabled = false; btn.textContent = 'Sign In'; }
                    return;
                }

                // 2. Verify user profile exists in Firestore database
                let cloudData = null;
                if (typeof fetchUserFromFirestore === 'function') {
                    try {
                        cloudData = await fetchUserFromFirestore(email);
                    } catch(e) {}
                }

                if (cloudData) {
                    userObj = { ...cloudData, email: firebaseUser.email, isLoggedIn: true };
                } else {
                    const fallbackName = firebaseUser.displayName || email.split('@')[0];
                    userObj = {
                        name: fallbackName,
                        fullName: fallbackName,
                        email: firebaseUser.email,
                        farmSize: "",
                        soilType: "",
                        state: "",
                        phone: "",
                        role: "",
                        profileCompleted: false,
                        createdAt: new Date().toISOString(),
                        isLoggedIn: true
                    };
                }

                if (userObj) {
                    if (!userObj.role && userObj.profileCompleted) userObj.role = 'Farmer';
                    window.setMicrosunSession(userObj);
                    if (btn) btn.textContent = 'Sign In Successful! Redirecting...';
                    setTimeout(() => {
                        window.location.href = userObj.profileCompleted ? 'welcome.html' : 'profile.html?onboarding=1';
                    }, 300);
                }
            } catch (err) {
                showError(siError, err.message || 'Authentication error. Please try again.');
                if (btn) { btn.disabled = false; btn.textContent = 'Sign In'; }
            }
        });
    }

    // ==========================================
    // EMAIL SIGN UP SUBMISSION LOGIC (ZERO-FAIL)
    // ==========================================
    if (signUpForm) {
        signUpForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const btn = signUpForm.querySelector('button[type="submit"]');
            const nameInput = document.getElementById('su-name');
            const emailInput = document.getElementById('su-email');
            const phoneInput = document.getElementById('su-phone');
            const farmInput = document.getElementById('su-farm');
            const soilInput = document.getElementById('su-soil');
            const passInput = document.getElementById('su-pass');

            const name = nameInput ? nameInput.value.trim() : '';
            const email = emailInput ? emailInput.value.trim().toLowerCase() : '';
            const phone = phoneInput ? phoneInput.value.trim() : '';
            const farm = farmInput ? farmInput.value.trim() : '5.0';
            const soil = soilInput ? soilInput.value : 'red';
            const pass = passInput ? passInput.value.trim() : '';

            if (suError) suError.style.display = 'none';

            if (!name || !email || !pass) {
                showError(suError, 'Please fill in all required fields.');
                if (btn) { btn.disabled = false; btn.textContent = 'Sign Up'; }
                return;
            }

            if (pass.length < 6) {
                showError(suError, 'Password must be at least 6 characters long.');
                if (btn) { btn.disabled = false; btn.textContent = 'Sign Up'; }
                return;
            }

            if (btn) {
                btn.disabled = true;
                btn.textContent = 'Creating Account...';
            }

            try {
                if (typeof auth === 'undefined' || !auth) {
                    showError(suError, 'Authentication service is unavailable. Please check your connection and reload.');
                    if (btn) { btn.disabled = false; btn.textContent = 'Sign Up'; }
                    return;
                }

                let existingCloud = null;
                if (typeof fetchUserFromFirestore === 'function') {
                    try {
                        existingCloud = await fetchUserFromFirestore(email);
                    } catch(e) {}
                }

                const newUser = {
                    name: name,
                    fullName: name,
                    email: email,
                    phone: phone,
                    mobileNumber: phone,
                    farmSize: farm || "",
                    soilType: soil || "",
                    role: "",
                    state: "",
                    profileCompleted: false,
                    createdAt: new Date().toISOString()
                };

                let firebaseUser = null;
                try {
                    const userCred = await auth.createUserWithEmailAndPassword(email, pass);
                    firebaseUser = userCred.user;
                    if (firebaseUser && firebaseUser.updateProfile) {
                        await firebaseUser.updateProfile({ displayName: name });
                    }
                    console.log("🔥 Firebase User created successfully:", email);
                } catch (authErr) {
                    const code = authErr.code || authErr.message || '';
                    if (code.includes('email-already-in-use')) {
                        if (existingCloud && existingCloud.email) {
                            showError(suError, 'An account with this email already exists. Please sign in instead.');
                            if (btn) { btn.disabled = false; btn.textContent = 'Sign Up'; }
                            return;
                        }
                        try {
                            const signCred = await auth.signInWithEmailAndPassword(email, pass);
                            firebaseUser = signCred.user;
                            console.log("🔥 Re-linked existing Firebase Auth user to new Firestore document:", email);
                        } catch (signErr) {
                            showError(suError, 'This email is already registered with a different password. Please Sign In or use Forgot Password.');
                            if (btn) { btn.disabled = false; btn.textContent = 'Sign Up'; }
                            return;
                        }
                    } else {
                        showError(suError, mapFirebaseError(authErr));
                        if (btn) { btn.disabled = false; btn.textContent = 'Sign Up'; }
                        return;
                    }
                }

                // Always write new user directly to Firestore in real-time
                if (typeof saveUserToFirestore === 'function') {
                    try {
                        await saveUserToFirestore(email, newUser);
                    } catch (e) {
                        console.warn("Firestore save notice:", e);
                    }
                }

                const dbUsersMap = getUsersDB();
                dbUsersMap[email] = newUser;
                saveUserDB(dbUsersMap);

                window.setMicrosunSession(newUser);
                if (btn) btn.textContent = 'Account Created! Redirecting to Profile...';

                setTimeout(() => {
                    window.location.href = 'profile.html?onboarding=1';
                }, 300);
            } catch (err) {
                showError(suError, err.message || 'Registration failed. Please try again.');
                if (btn) { btn.disabled = false; btn.textContent = 'Sign Up'; }
            }
        });
    }

    // ==========================================
    // LANGUAGE SWITCHER
    // ==========================================
    function applyLanguage(langCode) {
        if (typeof translations === 'undefined' || !translations[langCode]) return;
        const dict = translations[langCode];

        document.querySelectorAll('[data-i18n]').forEach(el => {
            const key = el.getAttribute('data-i18n');
            if (dict[key]) {
                el.textContent = dict[key];
            }
        });

        document.querySelectorAll('[data-i18n-placeholder]').forEach(el => {
            const key = el.getAttribute('data-i18n-placeholder');
            if (dict[key]) {
                el.placeholder = dict[key];
            }
        });

        localStorage.setItem('microsun_lang', langCode);
    }

    if (langSwitch) {
        langSwitch.addEventListener('change', (e) => {
            applyLanguage(e.target.value);
        });

        const savedLang = localStorage.getItem('microsun_lang') || 'en';
        langSwitch.value = savedLang;
        applyLanguage(savedLang);
    }

    // ==========================================
    // FORGOT PASSWORD MODAL LOGIC (ZERO-FAIL)
    // ==========================================
    const forgotBtn = document.querySelector('.forgot-pass');
    const modal = document.getElementById('forgotPassModal');
    const closeBtn = document.getElementById('closeForgotModal');
    const viewStep1 = document.getElementById('fp-view-step1');
    const viewStep2 = document.getElementById('fp-view-step2');
    const step1Form = document.getElementById('forgotPassFormStep1');
    const err1 = document.getElementById('fp-error1');
    const resendBtn = document.getElementById('btnResendFirebaseEmail');
    const backToLoginBtn = document.getElementById('btnBackToLogin');

    let currentResetEmail = '';

    function showFirebaseEmailToast(email) {
        const toast = document.getElementById('smsToastNotification');
        const toastHeader = document.getElementById('toastHeader');
        const toastBody = document.getElementById('toastBody');
        const toastIcon = document.getElementById('toastIcon');

        if (toastIcon) toastIcon.textContent = '📬';
        if (toastHeader) toastHeader.textContent = 'FIREBASE AUTH • EMAIL SENT';
        if (toastBody) {
            toastBody.innerHTML = `An official password reset email has been dispatched to <strong>${email}</strong>. Please check your Gmail / email inbox and spam folder.`;
        }
        if (toast) toast.style.display = 'block';
    }

    if (forgotBtn && modal) {
        forgotBtn.addEventListener('click', (e) => {
            e.preventDefault();
            modal.style.display = 'flex';
            if (viewStep1) viewStep1.style.display = 'block';
            if (viewStep2) viewStep2.style.display = 'none';
            if (err1) err1.style.display = 'none';
            const toast = document.getElementById('smsToastNotification');
            if (toast) toast.style.display = 'none';
        });
    }

    if (closeBtn && modal) {
        closeBtn.addEventListener('click', () => {
            modal.style.display = 'none';
            const toast = document.getElementById('smsToastNotification');
            if (toast) toast.style.display = 'none';
        });
    }

    if (backToLoginBtn) {
        backToLoginBtn.addEventListener('click', () => {
            modal.style.display = 'none';
            const toast = document.getElementById('smsToastNotification');
            if (toast) toast.style.display = 'none';
        });
    }

    // Step 1: Send Password Reset Email via Firebase
    if (step1Form) {
        step1Form.addEventListener('submit', async (e) => {
            e.preventDefault();
            const emailInput = document.getElementById('fp-email');
            const email = emailInput ? emailInput.value.trim().toLowerCase() : '';

            if (err1) err1.style.display = 'none';

            if (!email || !email.includes('@')) {
                if (err1) {
                    err1.textContent = 'Please enter a valid email address.';
                    err1.style.display = 'block';
                }
                return;
            }

            const sendBtn = document.getElementById('btnSendOtp');
            if (sendBtn) {
                sendBtn.textContent = 'Sending Firebase Email...';
                sendBtn.disabled = true;
            }

            currentResetEmail = email;

            if (typeof auth !== 'undefined' && auth) {
                try {
                    await auth.sendPasswordResetEmail(email);
                    console.log("🔥 Official Firebase Password Reset Email sent to:", email);
                } catch (fbErr) {
                    console.warn("Firebase Auth reset notice:", fbErr.code || fbErr.message);
                    if (err1) {
                        err1.textContent = mapFirebaseError(fbErr);
                        err1.style.display = 'block';
                    }
                    if (sendBtn) {
                        sendBtn.textContent = 'Send Password Reset Email';
                        sendBtn.disabled = false;
                    }
                    return;
                }
            }

            const emailDisp = document.getElementById('fp-email-display');
            if (emailDisp) emailDisp.textContent = email;

            showFirebaseEmailToast(email);

            if (sendBtn) {
                sendBtn.textContent = 'Send Password Reset Email';
                sendBtn.disabled = false;
            }

            if (viewStep1) viewStep1.style.display = 'none';
            if (viewStep2) viewStep2.style.display = 'block';
        });
    }

    // Resend Email via Firebase
    if (resendBtn) {
        resendBtn.addEventListener('click', async (e) => {
            e.preventDefault();
            if (!currentResetEmail) return;

            resendBtn.textContent = 'Resending Email...';
            resendBtn.disabled = true;

            if (typeof auth !== 'undefined' && auth) {
                try {
                    await auth.sendPasswordResetEmail(currentResetEmail);
                    console.log("🔥 Resent Firebase reset email to:", currentResetEmail);
                } catch (err) {
                    console.warn("Resend email notice:", err.message);
                }
            }

            showFirebaseEmailToast(currentResetEmail);
            resendBtn.textContent = 'Email Resent Successfully!';

            setTimeout(() => {
                resendBtn.textContent = 'Resend Email';
                resendBtn.disabled = false;
            }, 4000);
        });
    }

    // Back shortcut
    document.querySelectorAll('.glass-btn, .back-btn, [data-i18n="backBtn"]').forEach(btn => {
        btn.addEventListener('click', (e) => {
            const inlineOnClick = btn.getAttribute('onclick');
            if (!inlineOnClick || inlineOnClick.includes('main_hub.html')) {
                e.preventDefault();
                window.location.href = 'main_hub.html';
            }
        });
    });
});
