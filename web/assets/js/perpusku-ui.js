/* ==========================================================================
   PerpusKu UI
   1. Lenis   : smooth scroll di semua halaman
   2. GSAP    : animasi masuk sederhana (fade + naik), TIDAK dipakai di homepage
                agar animasi buku 3D & parallax bawaan tetap seperti aslinya
   3. Dropdown: tampilan kustom untuk <select class="fable-select">;
                <select> asli tetap ada untuk submit form & validasi
   ========================================================================== */
(function () {
    'use strict';

    var reduceMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    var isHomepage = !!document.querySelector('#libraryCanvas, [data-book-card]');
    var hasGsap = typeof window.gsap !== 'undefined';
    var hasScrollTrigger = hasGsap && typeof window.ScrollTrigger !== 'undefined';

    // ------------------------------------------------------------------ Lenis
    var lenis = null;
    if (!reduceMotion && typeof window.Lenis !== 'undefined') {
        lenis = new window.Lenis({ duration: 1.1, smoothWheel: true, anchors: true });
        if (hasScrollTrigger) {
            window.gsap.registerPlugin(window.ScrollTrigger);
            lenis.on('scroll', window.ScrollTrigger.update);
            window.gsap.ticker.add(function (time) { lenis.raf(time * 1000); });
            window.gsap.ticker.lagSmoothing(0);
        } else {
            var raf = function (time) { lenis.raf(time); requestAnimationFrame(raf); };
            requestAnimationFrame(raf);
        }
        window.perpuskuLenis = lenis;
    }

    // ------------------------------------------------------------------- GSAP
    function entrance() {
        if (!hasGsap || reduceMotion || isHomepage) {
            return;
        }
        var blocks = document.querySelectorAll('section.band > .container > *, main > .container > *');
        var targets = [];
        blocks.forEach(function (el) {
            if (/\bgrid-\d\b/.test(el.className)) {
                Array.prototype.push.apply(targets, el.children);   // kartu dalam grid muncul bergantian
            } else {
                targets.push(el);
            }
        });
        if (!targets.length) {
            return;
        }
        window.gsap.set(targets, { opacity: 0, y: 18 });
        var reveal = function (batch) {
            window.gsap.to(batch, {
                opacity: 1, y: 0, duration: 0.7, ease: 'power3.out', stagger: 0.07, overwrite: true,
                clearProps: 'transform,opacity'
            });
        };
        if (hasScrollTrigger) {
            window.gsap.registerPlugin(window.ScrollTrigger);
            window.ScrollTrigger.batch(targets, { start: 'top 92%', once: true, onEnter: reveal });
        } else {
            reveal(targets);
        }
    }

    // --------------------------------------------------------------- Dropdown
    var ICON_CHEVRON = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="m6 9 6 6 6-6"/></svg>';
    var ICON_CHECK = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12.5 10 17 19 7"/></svg>';
    var openMenu = null;

    function closeOpenMenu(focusButton) {
        if (!openMenu) {
            return;
        }
        var m = openMenu;
        openMenu = null;
        m.wrap.classList.remove('is-open');
        m.btn.setAttribute('aria-expanded', 'false');
        m.menu.classList.remove('is-visible');
        setTimeout(function () { if (m.menu.parentNode) { m.menu.parentNode.removeChild(m.menu); } }, 180);
        if (focusButton) {
            m.btn.focus();
        }
    }

    function enhanceSelect(select) {
        if (select.dataset.enhanced || select.multiple) {
            return;
        }
        select.dataset.enhanced = '1';

        var wrap = document.createElement('div');
        wrap.className = 'pk-select';
        // salin lebar/margin inline milik <select> agar tata letak tidak berubah
        if (select.style.cssText) {
            wrap.style.cssText = select.style.cssText;
            select.style.cssText = '';
        }
        select.parentNode.insertBefore(wrap, select);
        wrap.appendChild(select);
        select.tabIndex = -1;
        select.setAttribute('aria-hidden', 'true');

        var btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'pk-select-btn';
        btn.setAttribute('aria-haspopup', 'listbox');
        btn.setAttribute('aria-expanded', 'false');
        btn.innerHTML = '<span class="pk-select-label"></span><span class="pk-select-chevron">' + ICON_CHEVRON + '</span>';
        wrap.appendChild(btn);

        var labelEl = btn.querySelector('.pk-select-label');
        if (select.id) {
            var lbl = document.querySelector('label[for="' + select.id + '"]');
            if (lbl) { btn.setAttribute('aria-label', lbl.textContent.trim()); }
        }

        function syncLabel() {
            var opt = select.options[select.selectedIndex];
            labelEl.textContent = opt ? opt.textContent : '';
            labelEl.classList.toggle('pk-placeholder', !opt || opt.disabled || opt.value === '');
        }
        syncLabel();
        select.addEventListener('change', syncLabel);
        if (select.form) {
            select.form.addEventListener('reset', function () { setTimeout(syncLabel, 0); });
        }

        var current = null;

        function addOption(menu, option) {
            var li = document.createElement('li');
            li.className = 'pk-option';
            li.setAttribute('role', 'option');
            li.setAttribute('aria-selected', option.selected && !option.disabled ? 'true' : 'false');
            if (option.disabled) {
                li.setAttribute('aria-disabled', 'true');
            }
            li.innerHTML = '<span></span><span class="pk-check">' + ICON_CHECK + '</span>';
            li.firstChild.textContent = option.textContent;
            li._option = option;
            li.addEventListener('mousemove', function () { setActive(li); });
            li.addEventListener('click', function () { choose(li); });
            menu.appendChild(li);
            return option.disabled ? null : li;
        }

        function buildMenu() {
            var menu = document.createElement('ul');
            menu.className = 'pk-menu';
            menu.setAttribute('role', 'listbox');
            menu.setAttribute('data-lenis-prevent', '');
            var items = [];
            Array.prototype.forEach.call(select.children, function (node) {
                if (node.tagName === 'OPTGROUP') {
                    var g = document.createElement('li');
                    g.className = 'pk-menu-group';
                    g.setAttribute('role', 'presentation');
                    g.textContent = node.label;
                    menu.appendChild(g);
                    Array.prototype.forEach.call(node.children, function (o) { items.push(addOption(menu, o)); });
                } else if (node.tagName === 'OPTION') {
                    items.push(addOption(menu, node));
                }
            });
            return { menu: menu, items: items.filter(Boolean) };
        }

        function setActive(li) {
            if (!current) { return; }
            current.items.forEach(function (x) { x.classList.toggle('is-active', x === li); });
            current.active = li;
        }

        function choose(li) {
            var changed = select.value !== li._option.value;
            select.value = li._option.value;
            syncLabel();
            if (changed) {
                select.dispatchEvent(new Event('input', { bubbles: true }));
                select.dispatchEvent(new Event('change', { bubbles: true }));
            }
            closeOpenMenu(true);
        }

        function position(menu) {
            var r = btn.getBoundingClientRect();
            var width = Math.max(r.width, 200);
            var below = window.innerHeight - r.bottom;
            var h = Math.min(menu.scrollHeight, 320);
            menu.style.width = width + 'px';
            menu.style.left = Math.max(8, Math.min(r.left, window.innerWidth - width - 8)) + 'px';
            if (below < h + 12 && r.top > below) {
                menu.style.top = Math.max(8, r.top - h - 6) + 'px';
                menu.style.transformOrigin = 'bottom center';
            } else {
                menu.style.top = (r.bottom + 6) + 'px';
                menu.style.transformOrigin = 'top center';
            }
        }

        function open() {
            closeOpenMenu(false);
            var built = buildMenu();
            current = { wrap: wrap, btn: btn, menu: built.menu, items: built.items, active: null };
            document.body.appendChild(built.menu);
            position(built.menu);
            wrap.classList.add('is-open');
            btn.setAttribute('aria-expanded', 'true');
            requestAnimationFrame(function () { built.menu.classList.add('is-visible'); });
            var sel = built.items.filter(function (x) { return x.getAttribute('aria-selected') === 'true'; })[0] || built.items[0];
            setActive(sel);
            if (sel) { sel.scrollIntoView({ block: 'nearest' }); }
            openMenu = current;
        }

        btn.addEventListener('click', function (e) {
            e.stopPropagation();
            if (openMenu && openMenu.wrap === wrap) { closeOpenMenu(false); } else { open(); }
        });

        btn.addEventListener('keydown', function (e) {
            var isOpen = openMenu && openMenu.wrap === wrap;
            if (!isOpen && (e.key === 'ArrowDown' || e.key === 'ArrowUp' || e.key === 'Enter' || e.key === ' ')) {
                e.preventDefault();
                open();
                return;
            }
            if (!isOpen) { return; }
            var list = current.items;
            var idx = list.indexOf(current.active);
            if (e.key === 'ArrowDown') { e.preventDefault(); setActive(list[Math.min(idx + 1, list.length - 1)]); }
            else if (e.key === 'ArrowUp') { e.preventDefault(); setActive(list[Math.max(idx - 1, 0)]); }
            else if (e.key === 'Home') { e.preventDefault(); setActive(list[0]); }
            else if (e.key === 'End') { e.preventDefault(); setActive(list[list.length - 1]); }
            else if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); if (current.active) { choose(current.active); } }
            else if (e.key === 'Escape' || e.key === 'Tab') { closeOpenMenu(e.key === 'Escape'); return; }
            if (current.active) { current.active.scrollIntoView({ block: 'nearest' }); }
        });

        // bila browser menolak submit karena "required", arahkan fokus ke tombol kustom
        select.addEventListener('invalid', function () { btn.focus(); });
    }

    document.addEventListener('click', function (e) {
        if (openMenu && !openMenu.menu.contains(e.target)) { closeOpenMenu(false); }
    });
    window.addEventListener('resize', function () { closeOpenMenu(false); });
    window.addEventListener('scroll', function () { closeOpenMenu(false); }, { passive: true });

    function initLoginDropdown() {
        var dd = document.querySelector('[data-login-dropdown]');
        if (!dd) { return; }
        var trigger = dd.querySelector('.login-trigger');
        var links = dd.querySelectorAll('.login-menu a');
        var hoverCapable = window.matchMedia('(hover: hover)').matches;
        var closeTimer = null;

        function setOpen(open) {
            dd.classList.toggle('is-open', open);
            trigger.setAttribute('aria-expanded', open ? 'true' : 'false');
        }

        // klik / tap: buka-tutup
        trigger.addEventListener('click', function (e) {
            e.stopPropagation();
            setOpen(!dd.classList.contains('is-open'));
        });

        // desktop: buka saat kursor diarahkan
        if (hoverCapable) {
            dd.addEventListener('mouseenter', function () { clearTimeout(closeTimer); setOpen(true); });
            dd.addEventListener('mouseleave', function () { closeTimer = setTimeout(function () { setOpen(false); }, 160); });
        }

        // keyboard: panah bawah masuk ke menu, Esc menutup
        trigger.addEventListener('keydown', function (e) {
            if (e.key === 'ArrowDown') { e.preventDefault(); setOpen(true); links[0].focus(); }
        });
        dd.addEventListener('keydown', function (e) {
            var i = Array.prototype.indexOf.call(links, document.activeElement);
            if (e.key === 'Escape') { setOpen(false); trigger.focus(); }
            else if (e.key === 'ArrowDown' && i > -1) { e.preventDefault(); links[Math.min(i + 1, links.length - 1)].focus(); }
            else if (e.key === 'ArrowUp' && i > -1) { e.preventDefault(); if (i === 0) { trigger.focus(); } else { links[i - 1].focus(); } }
        });
        dd.addEventListener('focusout', function (e) {
            if (!dd.contains(e.relatedTarget)) { setOpen(false); }
        });

        // klik di luar menu: tutup
        document.addEventListener('click', function (e) {
            if (!dd.contains(e.target)) { setOpen(false); }
        });
    }

    function init() {
        document.querySelectorAll('select.fable-select').forEach(enhanceSelect);
        initLoginDropdown();
        entrance();
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
})();
