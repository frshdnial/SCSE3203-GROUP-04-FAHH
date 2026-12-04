(() => {
    const page = document.querySelector('.m3-page');
    const form = document.querySelector('#m3-request-form');
    if (!page || !form) return;

    const kind = page.dataset.kind;
    const balance = Number(page.dataset.balance || 0);
    const minimum = Number(page.dataset.minimum || 0.01);
    const storageKey = `etiqa-m3-${kind}-requests`;
    const PREVIEW_COUNT = 5;

    const copy = {
        withdraw: {noun: 'withdrawal', review: 'Review your withdrawal', confirm: 'Confirm withdrawal', done: 'Withdrawal submitted', doneText: 'Your request is now listed in your recent activity below.'},
        reinvest: {noun: 'reinvestment', review: 'Review your reinvestment', confirm: 'Confirm reinvestment', done: 'Reinvestment submitted', doneText: 'Your request is now listed in your recent activity below.'},
        donate: {noun: 'donation', review: 'Review your donation', confirm: 'Confirm donation', done: 'Thank you for giving', doneText: 'Your donation is now listed in your recent activity below.'}
    }[kind];

    const icons = {
        withdraw: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M7 17 17 7M8 7h9v9"/></svg>',
        reinvest: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M20 12a8 8 0 0 1-14 5.3M4 12a8 8 0 0 1 14-5.3"/><path d="M18 3v4h-4M6 21v-4h4"/></svg>',
        donate: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 20s-7-4.4-7-10a4 4 0 0 1 7-2.6A4 4 0 0 1 19 10c0 5.6-7 10-7 10Z"/></svg>'
    };
    const tick = '<svg viewBox="0 0 24 24" fill="none" stroke="#26231C" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="m5 12.5 4.5 4.5L19 7.5"/></svg>';

    const amountInput = form.querySelector('#m3-amount');
    const amountBox = form.querySelector('.m3-amount-box');
    const afterEl = document.querySelector('#m3-after');
    const submitBtn = document.querySelector('#m3-submit');
    const list = document.querySelector('#m3-activity-list');
    const empty = document.querySelector('#m3-empty');
    const count = document.querySelector('#m3-count');
    const moreBtn = document.querySelector('#m3-more');
    const chipButtons = [...form.querySelectorAll('.m3-chip-btn')];
    let showAll = false;

    /* ---------- helpers ---------- */
    const escapeHtml = value => String(value ?? '').replace(/[&<>"']/g, char => ({'&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'}[char]));
    const money = value => Number(value).toLocaleString('en-MY', {minimumFractionDigits: 2, maximumFractionDigits: 2});
    const load = () => {
        try { const value = JSON.parse(localStorage.getItem(storageKey) || '[]'); return Array.isArray(value) ? value : []; }
        catch { return []; }
    };
    const save = items => { try { localStorage.setItem(storageKey, JSON.stringify(items)); } catch { /* storage unavailable: demo still works for this page view */ } };
    let memoryItems = null;
    const getItems = () => memoryItems ?? load();

    /* ---------- toast ---------- */
    const toast = document.createElement('div');
    toast.className = 'm3-toast'; toast.setAttribute('role', 'status');
    document.body.appendChild(toast);
    let toastTimer;
    const showToast = message => {
        toast.textContent = message; toast.classList.add('is-visible');
        clearTimeout(toastTimer); toastTimer = setTimeout(() => toast.classList.remove('is-visible'), 3200);
    };

    /* ---------- live amount feedback ---------- */
    const currentAmount = () => {
        const value = parseFloat(amountInput.value);
        return Number.isFinite(value) ? Math.round(value * 100) / 100 : NaN;
    };
    const updateAmountUi = () => {
        const amount = currentAmount();
        afterEl.classList.remove('is-over');
        if (!Number.isFinite(amount) || amount <= 0) {
            afterEl.textContent = `Balance after this ${copy.noun}: RM ${money(balance)}`;
        } else if (amount > balance) {
            afterEl.textContent = `That is more than your available balance of RM ${money(balance)}.`;
            afterEl.classList.add('is-over');
        } else {
            afterEl.textContent = `Balance after this ${copy.noun}: RM ${money(balance - amount)}`;
        }
        chipButtons.forEach(button => {
            const target = button.dataset.amount === 'max' ? balance : Number(button.dataset.amount);
            button.disabled = target > balance || target < minimum;
            button.classList.toggle('is-active', Number.isFinite(amount) && Math.abs(amount - target) < 0.005 && !button.disabled);
        });
    };

    /* ---------- validation ---------- */
    const readForm = () => {
        const data = Object.fromEntries(new FormData(form).entries());
        return {
            amount: currentAmount(),
            bank: data.bank || '', account: String(data.account || '').trim(),
            plan: data.plan || '', term: data.term || '', charity: data.charity || '',
            anonymous: Boolean(form.elements.namedItem('anonymous')?.checked),
            note: String(data.note || '').trim()
        };
    };
    const validate = d => {
        const errors = {};
        if (!Number.isFinite(d.amount)) errors.amount = 'Enter an amount.';
        else if (d.amount < minimum) errors.amount = `The minimum is RM ${money(minimum)}.`;
        else if (d.amount > balance) errors.amount = `That is more than your available balance of RM ${money(balance)}.`;
        if (kind === 'withdraw') {
            if (!d.bank) errors.bank = 'Choose a bank.';
            if (!/^[0-9]{8,20}$/.test(d.account)) errors.account = 'Enter 8 to 20 digits, numbers only.';
        }
        if (kind === 'reinvest') {
            if (!d.plan) errors.plan = 'Choose a plan.';
            if (!d.term) errors.term = 'Choose how long.';
        }
        if (kind === 'donate' && !d.charity) errors.charity = 'Choose a charity fund.';
        return errors;
    };
    const setError = (name, message) => {
        const holder = form.querySelector(`[data-error-for="${name}"]`);
        if (holder) holder.textContent = message || '';
        if (name === 'amount') amountBox.classList.toggle('is-invalid', Boolean(message));
        const field = form.querySelector(`input[name="${name}"]`);
        if (field && field.type !== 'radio') field.setAttribute('aria-invalid', message ? 'true' : 'false');
    };
    const clearErrors = () => form.querySelectorAll('[data-error-for]').forEach(el => setError(el.dataset.errorFor, ''));

    /* ---------- recent activity ---------- */
    const titleFor = item => {
        if (kind === 'withdraw') return `${item.bank} · Account ending ${item.accountLast4}`;
        if (kind === 'reinvest') return `${item.plan} · ${item.term}`;
        return `${item.charity}${item.anonymous ? ' · Anonymous' : ''}`;
    };
    const render = highlightId => {
        const items = getItems();
        const visible = showAll ? items : items.slice(0, PREVIEW_COUNT);
        list.innerHTML = visible.map(item => `
            <li class="m3-activity-item${item.id === highlightId ? ' is-new' : ''}" data-id="${escapeHtml(item.id)}">
                <span class="m3-activity-icon" aria-hidden="true">${icons[kind]}</span>
                <div class="m3-activity-main"><strong>${escapeHtml(titleFor(item))}</strong><small>${escapeHtml(item.id)} · ${escapeHtml(item.date)}${item.note ? ' · ' + escapeHtml(item.note) : ''}</small></div>
                <div class="m3-activity-side"><strong>− RM ${money(item.amount)}</strong><span class="m3-status ${item.status === 'Submitted' ? '' : 'pending'}">${escapeHtml(item.status)}</span></div>
            </li>`).join('');
        empty.hidden = items.length > 0; list.hidden = items.length === 0;
        count.textContent = `${items.length} ${items.length === 1 ? 'request' : 'requests'}`;
        moreBtn.hidden = items.length <= PREVIEW_COUNT;
        moreBtn.textContent = showAll ? 'Show fewer' : `Show all ${items.length}`;
    };
    moreBtn.addEventListener('click', () => { showAll = !showAll; render(); });

    /* ---------- review pop-up ---------- */
    const modal = document.createElement('div');
    modal.className = 'm3-modal'; modal.hidden = true;
    modal.innerHTML = '<div class="m3-modal-backdrop" data-act="edit"></div><div class="m3-modal-card" role="dialog" aria-modal="true" aria-labelledby="m3-modal-title" tabindex="-1"></div>';
    document.body.appendChild(modal);
    const card = modal.querySelector('.m3-modal-card');
    let stage = null, draft = null, lastFocus = null;

    const summaryRows = d => {
        const rows = [];
        if (kind === 'withdraw') rows.push(['Bank', d.bank], ['Account', `•••• ${d.account.slice(-4)}`]);
        if (kind === 'reinvest') rows.push(['Plan', d.plan], ['Period', d.term]);
        if (kind === 'donate') rows.push(['Charity fund', d.charity], ['Shown as', d.anonymous ? 'Anonymous' : 'Your name']);
        rows.push(['Note', d.note || 'None']);
        return rows.map(([label, value]) => `<div><dt>${escapeHtml(label)}</dt><dd>${escapeHtml(value)}</dd></div>`).join('');
    };
    const renderReview = () => {
        card.innerHTML = `
            <div class="m3-modal-head"><span class="m3-modal-icon" aria-hidden="true">${icons[kind]}</span><div><h2 id="m3-modal-title">${copy.review}</h2><p>Check the details, then confirm.</p></div></div>
            <div class="m3-modal-amount"><small>Amount</small><strong>RM ${money(draft.amount)}</strong></div>
            <dl class="m3-summary">${summaryRows(draft)}</dl>
            <p class="m3-modal-after">Balance after this ${copy.noun}: <strong>RM ${money(balance - draft.amount)}</strong></p>
            <div class="m3-modal-actions">
                <button class="m3-primary" type="button" data-act="confirm">${copy.confirm}</button>
                <div class="m3-modal-actions-row"><button class="m3-secondary" type="button" data-act="edit">Edit details</button><button class="m3-ghost-danger" type="button" data-act="cancel">Cancel request</button></div>
            </div>`;
    };
    const receiptRows = item => {
        const type = {withdraw: 'Withdrawal to bank', reinvest: 'Reinvestment', donate: 'Donation'}[kind];
        const to = kind === 'withdraw' ? `${item.bank} •••• ${item.accountLast4}` : kind === 'reinvest' ? `${item.plan} (${item.term})` : item.charity;
        return [['Payment type', type], ['To', to], ['Amount', `RM ${money(item.amount)}`], ['Transaction ID', item.id]]
            .map(([label, value]) => `<div><dt>${escapeHtml(label)}</dt><dd>${escapeHtml(value)}</dd></div>`).join('');
    };
    const renderDone = item => {
        card.innerHTML = `
            <div class="m3-done">
                <span class="m3-done-check" aria-hidden="true">${tick}</span>
                <h2 id="m3-modal-title">${copy.done}</h2>
                <dl class="m3-summary m3-receipt">${receiptRows(item)}</dl>
                <p>${copy.doneText}</p>
                <button class="m3-primary" type="button" data-act="done">View recent activity</button>
            </div>`;
    };
    const focusables = () => [...card.querySelectorAll('button:not([disabled])')];
    const openModal = () => {
        lastFocus = document.activeElement;
        modal.hidden = false; document.body.classList.add('m3-modal-open');
        (focusables()[0] || card).focus();
    };
    const closeModal = () => {
        modal.hidden = true; document.body.classList.remove('m3-modal-open'); stage = null;
        if (lastFocus && document.contains(lastFocus)) lastFocus.focus();
    };
    const resetForm = () => { form.reset(); clearErrors(); updateAmountUi(); };

    const confirmRequest = () => {
        const item = {
            id: `M3-${kind.toUpperCase()}-${Date.now().toString().slice(-7)}`,
            amount: draft.amount, note: draft.note,
            date: new Date().toLocaleDateString('en-MY'), status: 'Submitted',
            ...(kind === 'withdraw' ? {bank: draft.bank, accountLast4: draft.account.slice(-4)} : {}),
            ...(kind === 'reinvest' ? {plan: draft.plan, term: draft.term} : {}),
            ...(kind === 'donate' ? {charity: draft.charity, anonymous: draft.anonymous} : {})
        };
        memoryItems = [item, ...getItems()]; save(memoryItems);
        stage = 'done'; renderDone(item); (focusables()[0] || card).focus();
        draft = null; lastDone = item.id;
    };
    let lastDone = null;

    modal.addEventListener('click', event => {
        const act = event.target.closest('[data-act]')?.dataset.act;
        if (!act) return;
        if (act === 'edit') {
            if (stage === 'done') return;
            closeModal(); (form.querySelector('[aria-invalid="true"]') || amountInput).focus({preventScroll: false});
        } else if (act === 'cancel') {
            closeModal(); resetForm(); showToast(`${copy.noun[0].toUpperCase() + copy.noun.slice(1)} cancelled. Nothing was submitted.`);
        } else if (act === 'confirm') {
            confirmRequest();
        } else if (act === 'done') {
            closeModal(); resetForm(); showAll = false; render(lastDone);
            document.querySelector('.m3-activity').scrollIntoView({behavior: window.matchMedia('(prefers-reduced-motion: reduce)').matches ? 'auto' : 'smooth', block: 'start'});
        }
    });
    document.addEventListener('keydown', event => {
        if (modal.hidden) return;
        if (event.key === 'Escape') { event.preventDefault(); (stage === 'done' ? modal.querySelector('[data-act="done"]') : modal.querySelector('.m3-secondary'))?.click(); }
        if (event.key === 'Tab') {
            const items = focusables(); if (!items.length) return;
            const first = items[0], last = items[items.length - 1];
            if (event.shiftKey && document.activeElement === first) { event.preventDefault(); last.focus(); }
            else if (!event.shiftKey && document.activeElement === last) { event.preventDefault(); first.focus(); }
        }
    });

    /* ---------- form events ---------- */
    chipButtons.forEach(button => button.addEventListener('click', () => {
        const value = button.dataset.amount === 'max' ? balance : Number(button.dataset.amount);
        amountInput.value = (Math.floor(value * 100) / 100).toFixed(2);
        setError('amount', ''); updateAmountUi(); amountInput.focus();
    }));
    form.addEventListener('input', event => { if (event.target.name) setError(event.target.name, ''); if (event.target === amountInput) updateAmountUi(); });
    form.addEventListener('change', event => { if (event.target.name) setError(event.target.name, ''); });
    form.addEventListener('submit', event => {
        event.preventDefault();
        const data = readForm(), errors = validate(data);
        clearErrors();
        const names = Object.keys(errors);
        if (names.length) {
            names.forEach(name => setError(name, errors[name]));
            (form.querySelector(`input[name="${names[0]}"]`) || amountInput).focus();
            return;
        }
        draft = data; stage = 'review'; renderReview(); openModal();
    });
    document.querySelector('#m3-reset').addEventListener('click', () => { resetForm(); amountInput.focus(); });

    updateAmountUi();
    render();
})();
