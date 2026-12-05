/**
 * Ashok IT Counsellors Portal - shared frontend helpers.
 * - CSRF: reads the XSRF-TOKEN cookie and echoes it in X-XSRF-TOKEN for unsafe requests.
 * - API calls use credentials:'include' so the HttpOnly auth cookie is sent.
 * - Toast notifications, confirm dialogs, navbar profile bootstrap.
 */
(function () {
    'use strict';

    /* ---------------- CSRF / fetch ---------------- */

    function getCookie(name) {
        const value = `; ${document.cookie}`;
        const parts = value.split(`; ${name}=`);
        if (parts.length === 2) {
            return parts.pop().split(';').shift();
        }
        return null;
    }

    function getCsrfToken() {
        return getCookie('XSRF-TOKEN');
    }

    async function apiFetch(url, options) {
        options = options || {};
        options.credentials = 'include';
        options.headers = options.headers || {};
        const isJson = !(options.body instanceof FormData);
        if (isJson && options.body && options.headers['Content-Type'] === undefined) {
            options.headers['Content-Type'] = 'application/json';
        }
        const method = (options.method || 'GET').toUpperCase();
        if (method !== 'GET' && method !== 'HEAD') {
            const csrf = getCsrfToken();
            if (csrf) {
                options.headers['X-XSRF-TOKEN'] = csrf;
            }
        }
        return fetch(url, options);
    }

    /* ---------------- Password visibility ---------------- */

    var EYE_SVG = '<svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>';
    var EYE_OFF_SVG = '<svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"/><line x1="1" y1="1" x2="23" y2="23"/></svg>';

    function initPasswordToggles() {
        document.querySelectorAll('.toggle-password').forEach(function (btn) {
            if (btn.dataset.bound === '1') return;
            btn.dataset.bound = '1';
            btn.setAttribute('aria-pressed', 'false');
            btn.innerHTML = EYE_SVG;
            btn.addEventListener('click', function () {
                const targetId = btn.getAttribute('data-target');
                const input = document.getElementById(targetId);
                if (!input) return;
                const show = input.type === 'password';
                input.type = show ? 'text' : 'password';
                btn.setAttribute('aria-label', show ? 'Hide password' : 'Show password');
                btn.setAttribute('aria-pressed', String(show));
                btn.innerHTML = show ? EYE_OFF_SVG : EYE_SVG;
            });
        });
    }

    /* ---------------- Toasts ---------------- */

    const TOAST_ICONS = {
        success: '&#10003;',
        error: '&#10007;',
        warning: '!',
        info: 'i'
    };

    function toast(message, type, title) {
        type = type || 'info';
        title = title || (type === 'success' ? 'Success' : type === 'error' ? 'Error' : type === 'warning' ? 'Warning' : 'Info');

        const container = document.getElementById('toastContainer');
        if (!container) return;

        const el = document.createElement('div');
        el.className = 'portal-toast toast-' + type;
        el.setAttribute('role', 'alert');
        el.innerHTML =
            '<span class="toast-icon">' + (TOAST_ICONS[type] || TOAST_ICONS.info) + '</span>' +
            '<div class="toast-body"><span class="toast-title"></span><span class="toast-message"></span></div>' +
            '<button class="toast-close" type="button" aria-label="Close">&times;</button>';
        el.querySelector('.toast-title').textContent = title;
        el.querySelector('.toast-message').textContent = message;

        const close = function () {
            el.style.opacity = '0';
            el.style.transform = 'translateY(8px)';
            el.style.transition = 'opacity .2s ease, transform .2s ease';
            setTimeout(function () { el.remove(); }, 220);
        };
        el.querySelector('.toast-close').addEventListener('click', close);

        container.appendChild(el);
        setTimeout(close, 4500);
    }

    /* ---------------- Confirm dialog ---------------- */

    function confirmDialog(message, options) {
        options = options || {};
        const title = options.title || 'Please confirm';
        const confirmText = options.confirmText || 'Confirm';
        const cancelText = options.cancelText || 'Cancel';
        const danger = !!options.danger;

        return new Promise(function (resolve) {
            const modalEl = document.createElement('div');
            modalEl.className = 'modal fade';
            modalEl.tabIndex = -1;
            modalEl.innerHTML =
                '<div class="modal-dialog modal-dialog-centered">' +
                '  <div class="modal-content">' +
                '    <div class="modal-header">' +
                '      <h5 class="modal-title"></h5>' +
                '      <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>' +
                '    </div>' +
                '    <div class="modal-body"><p class="mb-0"></p></div>' +
                '    <div class="modal-footer">' +
                '      <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal"></button>' +
                '      <button type="button" class="btn ' + (danger ? 'btn-danger' : 'btn-portal') + '" id="confirmOk"></button>' +
                '    </div>' +
                '  </div>' +
                '</div>';
            modalEl.querySelector('.modal-title').textContent = title;
            modalEl.querySelector('.modal-body p').textContent = message;
            modalEl.querySelector('[data-bs-dismiss="modal"]').nextElementSibling.textContent = cancelText;
            modalEl.querySelector('#confirmOk').textContent = confirmText;

            document.body.appendChild(modalEl);
            const modal = new bootstrap.Modal(modalEl);

            modalEl.querySelector('#confirmOk').addEventListener('click', function () {
                modal.hide();
                resolve(true);
            });
            modalEl.addEventListener('hidden.bs.modal', function () {
                modalEl.remove();
                resolve(false);
            });
            modal.show();
        });
    }

    /* ---------------- API error rendering ---------------- */

    function renderApiError(alertEl, errorBody, fallbackMessage) {
        if (!alertEl) return;
        let message = fallbackMessage || 'Something went wrong. Please try again.';
        if (errorBody) {
            if (errorBody.fieldErrors && Object.keys(errorBody.fieldErrors).length > 0) {
                message = Object.values(errorBody.fieldErrors).join(' ');
            } else if (errorBody.message) {
                message = errorBody.message;
            }
        }
        alertEl.textContent = message;
        alertEl.classList.remove('d-none');
    }

    /* ---------------- Helpers ---------------- */

    function escapeHtml(str) {
        return String(str == null ? '' : str)
            .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
    }

    function formatDate(value) {
        if (!value) return '-';
        const d = new Date(value);
        return isNaN(d) ? '-' : d.toLocaleDateString(undefined, { year: 'numeric', month: 'short', day: 'numeric' });
    }

    function formatDateTime(value) {
        if (!value) return '-';
        const d = new Date(value);
        return isNaN(d) ? '-' : d.toLocaleString(undefined, { year: 'numeric', month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' });
    }

    function initials(name) {
        return (name || '?').split(' ').filter(Boolean).map(function (w) { return w.charAt(0); })
            .slice(0, 2).join('').toUpperCase() || '?';
    }

    /* ---------------- Navbar bootstrap ---------------- */

    async function initNavbar() {
        const nameEl = document.getElementById('navUserName');
        const avatarEl = document.getElementById('navAvatar');
        const logoutBtn = document.getElementById('navLogout');
        if (!nameEl && !logoutBtn) return;

        if (logoutBtn) {
            logoutBtn.addEventListener('click', async function () {
                try { await apiFetch('/api/v1/auth/logout', { method: 'POST' }); } finally {
                    window.location.href = '/login';
                }
            });
        }

        try {
            const res = await apiFetch('/api/v1/users/me');
            if (!res.ok) return;
            const body = await res.json();
            const profile = body && body.data;
            if (!profile) return;

            if (nameEl) nameEl.textContent = profile.name || profile.email || 'Account';
            if (avatarEl) {
                if (profile.profileImageUrl) {
                    avatarEl.innerHTML = '<img src="' + profile.profileImageUrl + '" alt="">';
                } else {
                    avatarEl.textContent = initials(profile.name);
                }
            }
        } catch (e) { /* navbar stays generic */ }
    }

    /* ---------------- Sidebar ---------------- */

    function initSidebar() {
        const toggle = document.getElementById('sidebarToggle');
        const backdrop = document.getElementById('sidebarBackdrop');
        const sidebarLogout = document.getElementById('sidebarLogout');
        const isMobile = function () { return window.matchMedia('(max-width: 991.98px)').matches; };

        if (toggle) {
            toggle.addEventListener('click', function () {
                if (isMobile()) {
                    document.body.classList.toggle('sidebar-open');
                } else {
                    document.body.classList.toggle('sidebar-collapsed');
                }
            });
        }
        if (backdrop) {
            backdrop.addEventListener('click', function () {
                document.body.classList.remove('sidebar-open');
            });
        }
        // Close drawer after navigating on mobile
        document.querySelectorAll('.sidebar-link[href]').forEach(function (link) {
            link.addEventListener('click', function () {
                if (isMobile()) document.body.classList.remove('sidebar-open');
            });
        });

        // Highlight active nav item
        const path = window.location.pathname;
        document.querySelectorAll('.sidebar-link[data-nav]').forEach(function (link) {
            const nav = link.getAttribute('data-nav');
            if (path === nav || (nav !== '/dashboard' && path.startsWith(nav))) {
                link.classList.add('active');
            }
        });

        if (sidebarLogout) {
            sidebarLogout.addEventListener('click', async function () {
                try { await apiFetch('/api/v1/auth/logout', { method: 'POST' }); } finally {
                    window.location.href = '/login';
                }
            });
        }
    }

    /* ---------------- Global init ---------------- */

    document.addEventListener('DOMContentLoaded', function () {
        initPasswordToggles();
        initNavbar();
        initSidebar();
        const yearEl = document.getElementById('year');
        if (yearEl) yearEl.textContent = new Date().getFullYear();
    });

    window.Portal = {
        apiFetch: apiFetch,
        getCsrfToken: getCsrfToken,
        initPasswordToggles: initPasswordToggles,
        renderApiError: renderApiError,
        toast: toast,
        confirm: confirmDialog,
        escapeHtml: escapeHtml,
        formatDate: formatDate,
        formatDateTime: formatDateTime,
        initials: initials
    };
})();
