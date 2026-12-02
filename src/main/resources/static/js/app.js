(function () {
    var toast = document.getElementById('toast'), timer;
    if (!toast) return;
    document.addEventListener('click', function (e) {
        var el = e.target.closest('[data-go]');
        if (!el) return;
        e.preventDefault();
        toast.innerHTML = 'Next page: <b>' + el.getAttribute('data-go') + '</b> (coming soon)';
        toast.classList.add('show');
        clearTimeout(timer);
        timer = setTimeout(function () { toast.classList.remove('show'); }, 2200);
    });
})();
