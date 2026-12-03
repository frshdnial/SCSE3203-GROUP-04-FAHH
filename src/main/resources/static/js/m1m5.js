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
            var other = document.getElementById(field.dataset.match);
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
        }
    });

    /* after the first submit, re-check fields as the user fixes them */
    ['input', 'change'].forEach(function (type) {
        document.addEventListener(type, function (e) {
            var field = e.target;
            var form = field.form;
            if (!form || !form.classList.contains('checked') || !field.matches(CHECKED)) return;
            checkField(field);
        });
    });

    /* ---------- clicks: dialogs and "coming soon" ---------- */

    document.addEventListener('click', function (e) {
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
