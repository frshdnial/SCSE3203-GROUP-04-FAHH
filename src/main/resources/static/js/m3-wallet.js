/* Frontend-only Module 3 request demo. No API or database calls are made. */
(() => {
    const page = document.querySelector('.m3-page');
    const form = document.querySelector('#m3-request-form');
    if (!page || !form) return;

    const kind = page.dataset.kind;
    const balance = Number(page.dataset.balance || 0);
    const minimum = Number(page.dataset.minimum || 1);
    const storageKey = `etiqa-m3-${kind}-requests`;
    const rows = document.querySelector('#m3-request-rows');
    const empty = document.querySelector('#m3-empty');
    const tableWrap = document.querySelector('#m3-table-wrap');
    const count = document.querySelector('#m3-count');
    const submit = document.querySelector('#m3-submit');
    let editingId = null;

    const escapeHtml = value => String(value ?? '').replace(/[&<>"']/g, char => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[char]));
    const load = () => {
        try { const value = JSON.parse(localStorage.getItem(storageKey) || '[]'); return Array.isArray(value) ? value : []; }
        catch { return []; }
    };
    const save = items => localStorage.setItem(storageKey, JSON.stringify(items));
    const money = value => Number(value).toLocaleString('en-MY', {minimumFractionDigits:2, maximumFractionDigits:2});
    const detailFor = item => {
        if (kind === 'withdraw') return `${item.bank} · Account ending ${escapeHtml(item.accountLast4)}`;
        if (kind === 'reinvest') return `${item.plan} · ${item.term}`;
        return `${item.charity}${item.anonymous ? ' · Anonymous' : ''}`;
    };
    const resetForm = () => {
        form.reset(); editingId = null; submit.textContent = 'Create request';
        form.querySelector('#m3-form-heading')?.scrollIntoView({behavior:'smooth',block:'nearest'});
    };
    const render = () => {
        const items = load();
        rows.innerHTML = items.map(item => `
            <tr>
                <td>${escapeHtml(item.id)}</td>
                <td><div class="m3-detail"><strong>${escapeHtml(detailFor(item))}</strong><small>${escapeHtml(item.note || 'No additional note')}</small></div></td>
                <td>RM ${money(item.amount)}</td>
                <td>${escapeHtml(item.date)}</td>
                <td><span class="m3-status ${item.status === 'Submitted' ? 'submitted' : ''}">${escapeHtml(item.status)}</span></td>
                <td><div class="m3-row-actions">${item.status === 'Pending' ? `<button class="m3-action" type="button" data-action="edit" data-id="${escapeHtml(item.id)}">Edit</button><button class="m3-action danger" type="button" data-action="cancel" data-id="${escapeHtml(item.id)}">Cancel</button><button class="m3-action" type="button" data-action="submit" data-id="${escapeHtml(item.id)}">Confirm</button>` : '<span>—</span>'}</div></td>
            </tr>`).join('');
        empty.hidden = items.length > 0; tableWrap.hidden = items.length === 0;
        count.textContent = `${items.length} ${items.length === 1 ? 'request' : 'requests'}`;
    };

    form.addEventListener('submit', event => {
        event.preventDefault();
        if (!form.reportValidity()) return;
        const data = Object.fromEntries(new FormData(form).entries());
        const amount = Number(data.amount);
        if (!Number.isFinite(amount) || amount < minimum) return alert(`The minimum amount is RM ${money(minimum)}.`);
        if (amount > balance) return alert('The amount cannot be more than your available eWallet balance.');
        const items = load();
        const existing = editingId ? items.find(item => item.id === editingId) : null;
        if (editingId && (!existing || existing.status !== 'Pending')) return alert('Only pending requests can be edited.');
        const { account, ...safeData } = data;
        const item = {
            ...(existing || {}), ...safeData, amount,
            ...(kind === 'withdraw' ? {accountLast4: String(account || '').slice(-4)} : {}),
            anonymous: form.elements.anonymous ? form.elements.anonymous.checked : false,
            id: existing?.id || `M3-${kind.toUpperCase()}-${Date.now().toString().slice(-7)}`,
            date: existing?.date || new Date().toLocaleDateString('en-MY'),
            status: 'Pending'
        };
        if (existing) items[items.findIndex(entry => entry.id === editingId)] = item;
        else items.unshift(item);
        save(items); resetForm(); render();
        alert(existing ? 'Your pending request has been updated.' : 'Your request has been created.');
    });

    document.querySelector('#m3-reset').addEventListener('click', resetForm);
    rows.addEventListener('click', event => {
        const button = event.target.closest('button[data-action]');
        if (!button) return;
        const {action, id} = button.dataset;
        const items = load();
        const item = items.find(entry => entry.id === id);
        if (!item) return;
        if (action === 'edit') {
            if (item.status !== 'Pending') return alert('Only pending requests can be edited.');
            Object.entries(item).forEach(([key, value]) => {
                const field = form.elements.namedItem(key);
                if (!field) return;
                if (field.type === 'checkbox') field.checked = Boolean(item.anonymous);
                else field.value = value;
            });
            editingId = id; submit.textContent = 'Save changes';
            form.scrollIntoView({behavior:'smooth',block:'start'});
        } else if (action === 'cancel') {
            if (item.status !== 'Pending') return alert('Only pending requests can be cancelled.');
            if (!confirm('Cancel this pending request?')) return;
            save(items.filter(entry => entry.id !== id));
            if (editingId === id) resetForm();
            render();
        } else if (action === 'submit') {
            if (item.status !== 'Pending') return;
            if (!confirm('Confirm this request? It will be marked as submitted in this demo.')) return;
            item.status = 'Submitted'; save(items); render();
        }
    });

    render();
})();
