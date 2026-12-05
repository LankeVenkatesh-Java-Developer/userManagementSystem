/**
 * Theme manager - runs after DOM ready.
 * The no-flash init script lives inline in the layout <head>; this file wires
 * the toggle button and reacts to system theme changes.
 */
(function () {
    'use strict';

    function currentTheme() {
        return document.documentElement.getAttribute('data-theme') || 'light';
    }

    function applyTheme(theme) {
        document.documentElement.setAttribute('data-theme', theme);
        try {
            localStorage.setItem('portal-theme', theme);
        } catch (e) { /* storage unavailable */ }
        document.querySelectorAll('.theme-toggle').forEach(function (btn) {
            btn.setAttribute('aria-pressed', theme === 'dark' ? 'true' : 'false');
            btn.innerHTML = theme === 'dark' ? SUN_ICON : MOON_ICON;
        });
    }

    var MOON_ICON = '<svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>';
    var SUN_ICON = '<svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="5"/><line x1="12" y1="1" x2="12" y2="3"/><line x1="12" y1="21" x2="12" y2="23"/><line x1="4.22" y1="4.22" x2="5.64" y2="5.64"/><line x1="18.36" y1="18.36" x2="19.78" y2="19.78"/><line x1="1" y1="12" x2="3" y2="12"/><line x1="21" y1="12" x2="23" y2="12"/><line x1="4.22" y1="19.78" x2="5.64" y2="18.36"/><line x1="18.36" y1="5.64" x2="19.78" y2="4.22"/></svg>';

    function toggleTheme() {
        applyTheme(currentTheme() === 'dark' ? 'light' : 'dark');
    }

    document.addEventListener('DOMContentLoaded', function () {
        document.querySelectorAll('.theme-toggle').forEach(function (btn) {
            btn.addEventListener('click', toggleTheme);
        });
        applyTheme(currentTheme());

        // Follow OS preference only when the user has not chosen a theme
        try {
            if (!localStorage.getItem('portal-theme')) {
                var mq = window.matchMedia('(prefers-color-scheme: dark)');
                var handler = function (e) {
                    if (!localStorage.getItem('portal-theme')) {
                        applyTheme(e.matches ? 'dark' : 'light');
                    }
                };
                if (mq.addEventListener) mq.addEventListener('change', handler);
            }
        } catch (e) { /* ignore */ }
    });

    window.PortalTheme = { toggle: toggleTheme, current: currentTheme };
})();
