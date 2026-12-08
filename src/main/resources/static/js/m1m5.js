/*
 * M1/M5 page behaviour. Everything uses event delegation, so it works for any page that includes it.
 *
 * Toast:    M1M5.toast('Saved')  - also shows the server's ${toast} text on page load.
 * Coming:   <button data-go="Statements">  shows "Statements is coming soon".
 * Dialogs:  <button data-open="freezeDlg">  opens <dialog id="freezeDlg">;  <button data-close> closes it.
 * Forms:    fields inside <form data-check novalidate> can use
 *             data-required          must not be empty
 *             data-pattern="^\d{12}$" must match this regular expression
 *             data-match="pin"        must equal the field with id="pin"
 *             data-max="2008-11-30"   for dates: must be on or before this day (data-min: on or after)
 *             data-invalid="..."      message shown when a check fails
 *           The error appears in <small class="err" id="FIELDID-err"> (created if missing).
 */
(function () {
    'use strict';

    var toastEl = document.getElementById('toast');
    var toastTimer;

    function toast(message) {
        if (!toastEl || !message) return;
        toastEl.textContent = message;
        toastEl.classList.add('show');
        clearTimeout(toastTimer);
        toastTimer = setTimeout(function () { toastEl.classList.remove('show'); }, 3200);
    }

    if (toastEl && toastEl.textContent.trim()) toast(toastEl.textContent.trim());

    /* ---------- form checks ---------- */

    function errorFor(field) {
        var id = (field.id || field.name) + '-err';
        var err = document.getElementById(id);
        if (!err) {
            err = document.createElement('small');
            err.className = 'err';
            err.id = id;
            var wrap = field.closest('.f') || field.parentNode;
            wrap.appendChild(err);
        }
        return err;
    }

    function checkField(field) {
        var value = field.type === 'checkbox' ? (field.checked ? 'on' : '') : field.value.trim();
        var ok = true;
        if (field.hasAttribute('data-required') && !value) ok = false;
        if (ok && value && field.dataset.pattern && !new RegExp(field.dataset.pattern).test(value)) ok = false;
        if (ok && value && field.dataset.max && value > field.dataset.max) ok = false;
        if (ok && value && field.dataset.min && value < field.dataset.min) ok = false;
        if (ok && field.dataset.match) {
            var other = field.form.elements.namedItem(field.dataset.match);
            if (other && other.value !== field.value) ok = false;
        }
        var err = errorFor(field);
        err.textContent = ok ? '' : (field.dataset.invalid || 'Please check this field.');
        field.setAttribute('aria-invalid', ok ? 'false' : 'true');
        field.setAttribute('aria-describedby', err.id);
        var wrap = field.closest('.f');
        if (wrap) wrap.classList.toggle('bad', !ok);
        return ok;
    }

    var CHECKED = '[data-required],[data-pattern],[data-match],[data-max],[data-min]';

    document.addEventListener('submit', function (e) {
        var form = e.target;
        if (!form.hasAttribute('data-check')) return;
        var fields = form.querySelectorAll(CHECKED);
        var firstBad = null;
        fields.forEach(function (f) { if (!checkField(f) && !firstBad) firstBad = f; });
        form.classList.add('checked');
        if (firstBad) {
            e.preventDefault();
            firstBad.focus();
            toast('Please fix the highlighted fields.');
            return;
        }
        if (form.hasAttribute('data-status-form')) {
            e.preventDefault();
            applyStatus(form);
        }
    });

    /* after the first submit, re-check fields as the user fixes them */
    ['input', 'change'].forEach(function (type) {
        document.addEventListener(type, function (e) {
            var field = e.target;
            var form = field.form;
            if (!form || !form.classList.contains('checked') || !field.matches(CHECKED)) return;
            checkField(field);
            /* a field that must equal this one (Confirm PIN) needs checking again too */
            if (field.id) form.querySelectorAll('[data-match="' + field.id + '"]').forEach(checkField);
        });
    });

    /* ---------- admin freeze / reactivate (demo only, nothing is saved) ----------
     * <button data-status-toggle data-action="freeze|reactivate" data-wallet="W013" data-name="...">
     * opens <dialog id="statusDlg"> (fragments/ui :: statusDialog). On confirm, every element marked
     * data-chip-for / data-status-text-for / data-dormant-for / data-history-for that wallet is updated.
     */
    var statusDlg = document.getElementById('statusDlg');
    var statusOpener = null;

    var STATUS = {
        freeze: { chip: 'chip st-frozen', label: 'Frozen', next: 'reactivate', button: 'Reactivate',
            removeTone: 'danger', addTone: 'okay', title: 'Wallet frozen', tone: 't-bad' },
        reactivate: { chip: 'chip st-active', label: 'Active', next: 'freeze', button: 'Freeze',
            removeTone: 'okay', addTone: 'danger', title: 'Wallet reactivated', tone: 't-ok' }
    };

    function openStatusDialog(btn) {
        var action = btn.dataset.action;
        statusOpener = btn;
        statusDlg.dataset.action = action;
        statusDlg.dataset.wallet = btn.dataset.wallet;
        statusDlg.querySelectorAll('[data-when]').forEach(function (el) { el.hidden = el.dataset.when !== action; });
        statusDlg.querySelectorAll('[data-fill="wallet"]').forEach(function (el) { el.textContent = btn.dataset.wallet; });
        statusDlg.querySelectorAll('[data-fill="name"]').forEach(function (el) { el.textContent = btn.dataset.name; });
        var form = statusDlg.querySelector('form');
        form.reset();
        form.classList.remove('checked');
        form.querySelectorAll('.err').forEach(function (el) { el.textContent = ''; });
        form.querySelectorAll('.f.bad').forEach(function (el) { el.classList.remove('bad'); });
        statusDlg.showModal();
        var reason = form.querySelector('textarea');
        if (reason) reason.focus();
    }

    function applyStatus(form) {
        var s = STATUS[statusDlg.dataset.action];
        var id = statusDlg.dataset.wallet;
        if (!s || !id) return;
        var sel = function (attr) { return document.querySelectorAll('[' + attr + '="' + id + '"]'); };

        sel('data-chip-for').forEach(function (el) { el.className = s.chip; el.textContent = s.label; });
        sel('data-status-text-for').forEach(function (el) { el.textContent = s.label; });
        sel('data-dormant-for').forEach(function (el) { el.hidden = true; });
        document.querySelectorAll('[data-status-toggle][data-wallet="' + id + '"]').forEach(function (b) {
            b.dataset.action = s.next;
            b.textContent = s.button;
            b.classList.remove(s.removeTone);
            b.classList.add(s.addTone);
        });
        sel('data-history-for').forEach(function (list) {
            var li = document.createElement('li');
            li.className = s.tone;
            var b = document.createElement('b');
            b.textContent = s.title;
            var meta = document.createElement('small');
            meta.textContent = statusDlg.dataset.date + ' - ' + statusDlg.dataset.by + ' (demo, not saved)';
            var p = document.createElement('p');
            p.textContent = form.querySelector('textarea').value.trim();
            li.append(b, meta, p);
            list.prepend(li);
        });

        statusDlg.close();
        if (statusOpener) statusOpener.focus();
        toast('Demo only: the change is not saved');
    }

    /* ---------- clicks: dialogs and "coming soon" ---------- */

    document.addEventListener('click', function (e) {
        /* <button type="button" data-fill-demo> copies each field's data-demo value into it */
        var demo = e.target.closest('[data-fill-demo]');
        if (demo && demo.form) {
            demo.form.querySelectorAll('[data-demo]').forEach(function (field) {
                if (field.type === 'checkbox') field.checked = true;
                else field.value = field.dataset.demo;
                field.dispatchEvent(new Event('input', { bubbles: true }));
            });
            return;
        }

        var toggle = e.target.closest('[data-status-toggle]');
        if (toggle && statusDlg) {
            e.preventDefault();
            openStatusDialog(toggle);
            return;
        }

        var opener = e.target.closest('[data-open]');
        if (opener) {
            var dlg = document.getElementById(opener.dataset.open);
            if (dlg && typeof dlg.showModal === 'function') {
                e.preventDefault();
                dlg.showModal();
                var first = dlg.querySelector('input, select, textarea, button:not([data-close])');
                if (first) first.focus();
            }
            return;
        }

        var closer = e.target.closest('[data-close]');
        if (closer) {
            var parent = closer.closest('dialog');
            if (parent) { e.preventDefault(); parent.close(); }
            return;
        }

        /* click on the dark backdrop closes the dialog */
        if (e.target.tagName === 'DIALOG' && e.target.open) {
            var r = e.target.getBoundingClientRect();
            var inside = e.clientX >= r.left && e.clientX <= r.right && e.clientY >= r.top && e.clientY <= r.bottom;
            if (!inside) e.target.close();
            return;
        }

        var go = e.target.closest('[data-go]');
        if (go) {
            e.preventDefault();
            toast(go.dataset.go + ' is coming soon in this prototype.');
        }
    });

    window.M1M5 = { toast: toast };
})();
