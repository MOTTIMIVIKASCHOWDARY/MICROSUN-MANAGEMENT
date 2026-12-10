// Universal Global Sidebar & Navigation Controller - MICROSUN MANAGEMENT
(function () {
    function initSidebarController() {
        const rawToggle = document.getElementById('menuToggle') || document.querySelector('.hamburger-btn');
        const mainSidebar = document.getElementById('mainSidebar') || document.querySelector('.sidebar');
        let rawOverlay = document.getElementById('sidebarOverlay') || document.querySelector('.sidebar-overlay');

        if (!rawToggle || !mainSidebar) return;

        // Ensure sidebar overlay exists in DOM
        if (!rawOverlay) {
            rawOverlay = document.createElement('div');
            rawOverlay.id = 'sidebarOverlay';
            rawOverlay.className = 'sidebar-overlay';
            document.body.appendChild(rawOverlay);
        }

        // Clone button and overlay to wipe any conflicting/duplicate listeners
        const menuToggle = rawToggle.cloneNode(true);
        rawToggle.parentNode.replaceChild(menuToggle, rawToggle);

        const overlay = rawOverlay.cloneNode(true);
        rawOverlay.parentNode.replaceChild(overlay, rawOverlay);

        function openSidebar() {
            menuToggle.classList.add('open');
            mainSidebar.classList.add('open');
            overlay.classList.add('open');
            document.body.classList.add('sidebar-opened');
        }

        function closeSidebar() {
            menuToggle.classList.remove('open');
            mainSidebar.classList.remove('open');
            overlay.classList.remove('open');
            document.body.classList.remove('sidebar-opened');
        }

        function toggleSidebar(e) {
            if (e) {
                e.preventDefault();
                e.stopPropagation();
            }
            if (mainSidebar.classList.contains('open')) {
                closeSidebar();
            } else {
                openSidebar();
            }
        }

        // Attach single, robust click listeners
        menuToggle.addEventListener('click', toggleSidebar);
        overlay.addEventListener('click', closeSidebar);

        // Close on ESC key
        document.addEventListener('keydown', (e) => {
            if (e.key === 'Escape' && mainSidebar.classList.contains('open')) {
                closeSidebar();
            }
        });

        // Banana Armor Submenu Toggle inside sidebar
        const armorToggle = document.getElementById('bananaArmorToggle') || document.querySelector('.menu-item.has-submenu');
        const armorSubmenu = document.getElementById('bananaArmorSubmenu') || document.querySelector('.submenu-list');
        if (armorToggle && armorSubmenu) {
            armorToggle.removeAttribute('onclick');
            armorToggle.style.cursor = 'pointer';

            armorToggle.onclick = function(e) {
                window.toggleBananaArmorMenu(e);
            };

            const indicator = armorToggle.querySelector('.submenu-indicator');
            if (indicator) {
                indicator.style.cursor = 'pointer';
                indicator.onclick = function(e) {
                    window.toggleBananaArmorMenu(e);
                };
            }
        }
    }

    // Global toggle helper accessible from any onclick attribute
    window.toggleBananaArmorMenu = function(e) {
        if (e) {
            if (typeof e.preventDefault === 'function') e.preventDefault();
            if (typeof e.stopPropagation === 'function') e.stopPropagation();
        }
        const toggle = document.getElementById('bananaArmorToggle') || document.querySelector('.menu-item.has-submenu');
        const submenu = document.getElementById('bananaArmorSubmenu') || document.querySelector('.submenu-list');
        if (!submenu) return;

        const isOpen = submenu.classList.contains('open') && submenu.style.display !== 'none';
        if (isOpen) {
            submenu.style.setProperty('display', 'none', 'important');
            submenu.classList.remove('open');
            if (toggle) toggle.classList.remove('active');
            const ind = toggle ? toggle.querySelector('.submenu-indicator') : null;
            if (ind) ind.textContent = '▼';
        } else {
            submenu.style.setProperty('display', 'flex', 'important');
            submenu.classList.add('open');
            if (toggle) toggle.classList.add('active');
            const ind = toggle ? toggle.querySelector('.submenu-indicator') : null;
            if (ind) ind.textContent = '▲';
        }
    };

    function initBackToHubButton() {
        const pageName = (window.location.pathname.split('/').pop() || '').toLowerCase();
        const excludedPages = ['', 'index.html', 'main_hub.html', 'welcome.html', 'admin.html', 'preview.html', 'load_test.html'];
        if (excludedPages.includes(pageName) || document.getElementById('hubBackBtn')) {
            return;
        }

        if (!document.getElementById('hubBackBtnStyle')) {
            const style = document.createElement('style');
            style.id = 'hubBackBtnStyle';
            style.textContent = `
                .hub-back-btn {
                    position: fixed;
                    top: 20px;
                    left: 78px;
                    z-index: 950;
                    width: 46px;
                    height: 46px;
                    border-radius: 14px;
                    display: inline-flex;
                    align-items: center;
                    justify-content: center;
                    text-decoration: none;
                    cursor: pointer;
                    background: linear-gradient(145deg, rgba(255, 255, 255, 0.38), rgba(255, 255, 255, 0.16));
                    backdrop-filter: blur(22px) saturate(160%);
                    -webkit-backdrop-filter: blur(22px) saturate(160%);
                    border: 1.5px solid rgba(255, 255, 255, 0.62);
                    box-shadow:
                        0 8px 24px rgba(0, 0, 0, 0.18),
                        inset 1.5px 1.5px 1px rgba(255, 255, 255, 0.68),
                        inset -1px -1px 2px rgba(255, 255, 255, 0.22);
                    transition: transform 0.25s cubic-bezier(0.22, 1, 0.36, 1), background 0.25s ease, box-shadow 0.25s ease, opacity 0.25s ease;
                }
                .hub-back-btn svg {
                    width: 22px;
                    height: 22px;
                    stroke: #ffffff;
                    stroke-width: 2.6;
                    stroke-linecap: round;
                    stroke-linejoin: round;
                    fill: none;
                    filter: drop-shadow(0 1px 3px rgba(0, 0, 0, 0.45));
                    transition: transform 0.25s ease;
                }
                .hub-back-btn:hover {
                    background: linear-gradient(145deg, rgba(255, 255, 255, 0.52), rgba(255, 255, 255, 0.26));
                    transform: translateX(-2px) scale(1.05);
                    box-shadow:
                        0 10px 28px rgba(0, 0, 0, 0.24),
                        inset 1.5px 1.5px 1.5px rgba(255, 255, 255, 0.8);
                }
                .hub-back-btn:hover svg {
                    transform: translateX(-2px);
                }
                .hub-back-btn:active {
                    transform: scale(0.95);
                }
                body.sidebar-opened .hub-back-btn {
                    opacity: 0;
                    pointer-events: none;
                    transform: scale(0.9);
                }
                @media (max-width: 720px) {
                    .hub-back-btn.hub-back-mobile-below {
                        top: 76px;
                        left: 20px;
                    }
                }
            `;
            document.head.appendChild(style);
        }

        const backBtn = document.createElement('a');
        backBtn.id = 'hubBackBtn';
        backBtn.href = 'main_hub.html';
        backBtn.className = pageName === 'pest_watch_guidance.html'
            ? 'hub-back-btn hub-back-mobile-below'
            : 'hub-back-btn';
        backBtn.title = 'Back to Farmer Central Hub';
        backBtn.setAttribute('aria-label', 'Back to Farmer Central Hub');
        backBtn.innerHTML = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M19 12H5"></path><path d="M12 19l-7-7 7-7"></path></svg>';
        backBtn.addEventListener('click', function (e) {
            e.preventDefault();
            window.location.href = 'main_hub.html';
        });

        document.body.appendChild(backBtn);
    }

    function initAll() {
        initSidebarController();
        initBackToHubButton();
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initAll);
    } else {
        initAll();
    }
})();
