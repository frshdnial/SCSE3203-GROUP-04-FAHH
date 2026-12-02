(function () {
    var toast = document.getElementById('toast'), timer;
    function showToast(html) {
        if (!toast) return;
        toast.innerHTML = html;
        toast.classList.add('show');
        clearTimeout(timer);
        timer = setTimeout(function () { toast.classList.remove('show'); }, 2300);
    }

    document.addEventListener('click', function (e) {
        var el = e.target.closest('[data-go]');
        if (!el) return;
        e.preventDefault();
        showToast('Next page: <b>' + el.getAttribute('data-go') + '</b> (coming soon)');
    });

    /* ---------- Synced eWallet balance visibility ---------- */
    var eyeBtn = document.getElementById('walletEyeBtn');
    var balEl = document.getElementById('walletBalanceText');
    function applyBalanceMask(hidden) {
        if (!balEl) return;
        var raw = balEl.getAttribute('data-raw') || balEl.textContent;
        balEl.textContent = hidden ? 'RM \u2022\u2022\u2022\u2022\u2022' : raw;
        if (eyeBtn) {
            var use = eyeBtn.querySelector('use');
            if (use) use.setAttribute('href', hidden ? '#eye-off' : '#eye');
            eyeBtn.setAttribute('aria-pressed', hidden ? 'true' : 'false');
        }
    }
    var hideBal = localStorage.getItem('etiqa_hide_bal') === '1';
    applyBalanceMask(hideBal);
    if (eyeBtn) {
        eyeBtn.addEventListener('click', function () {
            hideBal = !hideBal;
            localStorage.setItem('etiqa_hide_bal', hideBal ? '1' : '0');
            applyBalanceMask(hideBal);
        });
    }

    /* ---------- Promotional highlights carousel ---------- */
    var carousel = document.querySelector('[data-carousel]');
    if (carousel) {
        var track = document.getElementById('promoTrack');
        var slides = track ? track.querySelectorAll('.promo-slide') : [];
        var dots = carousel.querySelectorAll('[data-carousel-dot]');
        var idx = 0, autoTimer = null, startX = 0;

        function goSlide(n) {
            if (!slides.length) return;
            idx = (n + slides.length) % slides.length;
            track.style.transform = 'translateX(-' + (idx * 100) + '%)';
            dots.forEach(function (d, i) { d.classList.toggle('is-active', i === idx); });
        }

        function startAuto() {
            if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;
            clearInterval(autoTimer);
            autoTimer = setInterval(function () { goSlide(idx + 1); }, 5500);
        }

        var prevBtn = carousel.querySelector('[data-carousel-prev]');
        var nextBtn = carousel.querySelector('[data-carousel-next]');
        if (prevBtn) prevBtn.addEventListener('click', function () { goSlide(idx - 1); startAuto(); });
        if (nextBtn) nextBtn.addEventListener('click', function () { goSlide(idx + 1); startAuto(); });
        dots.forEach(function (dot) {
            dot.addEventListener('click', function () {
                goSlide(parseInt(dot.getAttribute('data-carousel-dot'), 10));
                startAuto();
            });
        });

        carousel.addEventListener('touchstart', function (e) { startX = e.touches[0].clientX; }, { passive: true });
        carousel.addEventListener('touchend', function (e) {
            var diff = e.changedTouches[0].clientX - startX;
            if (Math.abs(diff) > 40) { goSlide(diff < 0 ? idx + 1 : idx - 1); startAuto(); }
        }, { passive: true });

        startAuto();
    }

    /* ---------- Unified responsive sheets (Service, Notifications, Settings, Chat) ---------- */
    var backdrop = document.getElementById('sheetBackdrop');
    var appSheet = document.getElementById('appSheet');
    var notifDrawer = document.getElementById('notifDrawer');
    var chatDrawer = document.getElementById('chatDrawer');
    var allSheets = [appSheet, notifDrawer, chatDrawer].filter(Boolean);

    function closeAllSheets() {
        allSheets.forEach(function (s) { s.hidden = true; s.classList.remove('is-open'); });
        if (backdrop) { backdrop.hidden = true; backdrop.classList.remove('is-open'); }
        document.body.classList.remove('sheet-lock');
    }

    function openSheet(sheet) {
        if (!sheet) return;
        closeAllSheets();
        if (backdrop) { backdrop.hidden = false; backdrop.classList.add('is-open'); }
        sheet.hidden = false;
        requestAnimationFrame(function () { sheet.classList.add('is-open'); });
        document.body.classList.add('sheet-lock');
    }

    if (backdrop) backdrop.addEventListener('click', closeAllSheets);
    document.addEventListener('click', function (e) {
        if (e.target.closest('[data-close-sheets]')) { closeAllSheets(); return; }

        var svc = e.target.closest('[data-service]');
        if (svc && appSheet) {
            document.getElementById('sheetTitle').textContent = svc.getAttribute('data-service');
            document.getElementById('sheetDesc').textContent = svc.getAttribute('data-desc') || '';
            document.getElementById('sheetExtra').innerHTML = '';
            var cta = document.getElementById('sheetCta');
            cta.textContent = svc.getAttribute('data-cta') || 'Continue';
            if (svc.getAttribute('data-chat') === 'true') {
                cta.href = '#';
                cta.onclick = function (ev) { ev.preventDefault(); openSheet(chatDrawer); };
            } else {
                cta.href = svc.getAttribute('data-href') || '/customer/dashboard';
                cta.onclick = null;
            }
            openSheet(appSheet);
            return;
        }

        if (e.target.closest('[data-open-notif]') && notifDrawer) {
            openSheet(notifDrawer);
            return;
        }

        if (e.target.closest('[data-open-chat]') && chatDrawer) {
            openSheet(chatDrawer);
            return;
        }

        if (e.target.closest('[data-open-settings]') && appSheet) {
            document.getElementById('sheetTitle').textContent = 'Display & Sync Preferences';
            document.getElementById('sheetDesc').textContent = 'Your preferences sync across desktop and mobile views in this browser.';
            document.getElementById('sheetExtra').innerHTML =
                '<label class="sheet-toggle">' +
                '<span>Hide eWallet balance by default</span>' +
                '<input type="checkbox" id="prefHideBal" ' + (hideBal ? 'checked' : '') + '>' +
                '</label>';
            var cta = document.getElementById('sheetCta');
            cta.textContent = 'Open Full Profile';
            cta.href = '/customer/profile';
            cta.onclick = null;
            openSheet(appSheet);
            var chk = document.getElementById('prefHideBal');
            if (chk) {
                chk.addEventListener('change', function () {
                    hideBal = chk.checked;
                    localStorage.setItem('etiqa_hide_bal', hideBal ? '1' : '0');
                    applyBalanceMask(hideBal);
                });
            }
        }
    });

    document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape') closeAllSheets();
    });

    var markReadBtn = document.getElementById('markReadBtn');
    if (markReadBtn) {
        markReadBtn.addEventListener('click', function () {
            document.querySelectorAll('.notif-dot').forEach(function (d) { d.style.display = 'none'; });
            closeAllSheets();
            showToast('All notifications marked as read');
        });
    }

    /* ---------- Etiqa+ Care Chat Assistant ---------- */
    var chatLog = document.getElementById('chatLog');
    var chatForm = document.getElementById('chatForm');
    var chatInput = document.getElementById('chatInput');
    function replyFor(q) {
        var low = q.toLowerCase();
        if (low.indexOf('withdraw') !== -1 || low.indexOf('payout') !== -1) {
            return 'Tap the gold Withdraw button in the menu to select an approved claim, enter your bank account, and submit for instant officer review.';
        }
        if (low.indexOf('medical') !== -1 || low.indexOf('clinic') !== -1) {
            return 'Your Medical Card Plus covers up to RM 500,000 annually with cashless admission at 200+ Etiqa panel hospitals.';
        }
        if (low.indexOf('road') !== -1 || low.indexOf('tow') !== -1) {
            return '24/7 Etiqa Auto Assist is active for your Motor policy. Call 1-800-88-6491 or request towing from Explore Our Services.';
        }
        return 'Got it! You can manage your policies, check Etiqa eWallet cashback, or request a claim payout directly from your dashboard.';
    }
    function appendChat(text) {
        if (!chatLog || !text.trim()) return;
        var u = document.createElement('div');
        u.className = 'chat-msg user';
        u.textContent = text.trim();
        chatLog.appendChild(u);
        var b = document.createElement('div');
        b.className = 'chat-msg bot';
        b.textContent = replyFor(text);
        chatLog.appendChild(b);
        chatLog.scrollTop = chatLog.scrollHeight;
    }
    document.querySelectorAll('[data-chat-q]').forEach(function (btn) {
        btn.addEventListener('click', function () { appendChat(btn.getAttribute('data-chat-q')); });
    });
    if (chatForm && chatInput) {
        chatForm.addEventListener('submit', function (e) {
            e.preventDefault();
            appendChat(chatInput.value);
            chatInput.value = '';
        });
    }
})();
