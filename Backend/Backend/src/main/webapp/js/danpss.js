/**
 * danpss.js — shared frontend utilities
 * Loaded on every page via footer.jsp
 */

// ── Auto-dismiss alerts after 5 seconds ────────────────────────────────────
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('.alert-dismissible').forEach(function (alert) {
        setTimeout(function () {
            var bsAlert = bootstrap.Alert.getOrCreateInstance(alert);
            if (bsAlert) bsAlert.close();
        }, 5000);
    });
});

// ── Confirm before dangerous form submissions ───────────────────────────────
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('[data-confirm]').forEach(function (el) {
        el.addEventListener('click', function (e) {
            if (!confirm(el.dataset.confirm)) {
                e.preventDefault();
                return false;
            }
        });
    });
});

// ── Password strength meter (used in registration pages) ───────────────────
function checkPasswordStrength(passwordValue, barId, labelId) {
    var bar   = document.getElementById(barId);
    var label = document.getElementById(labelId);
    if (!bar) return;

    var score = 0;
    if (passwordValue.length >= 8)           score++;
    if (/[A-Z]/.test(passwordValue))         score++;
    if (/[0-9]/.test(passwordValue))         score++;
    if (/[^A-Za-z0-9]/.test(passwordValue)) score++;

    var levels = ['bg-danger', 'bg-warning', 'bg-info', 'bg-success'];
    var labels = ['Weak', 'Fair', 'Good', 'Strong'];

    bar.className  = 'progress-bar ' + (levels[score - 1] || 'bg-danger');
    bar.style.width = (score * 25) + '%';
    if (label) {
        label.textContent = labels[score - 1] || '';
    }
}

// ── Generic table search ────────────────────────────────────────────────────
function searchTable(inputId, tableId) {
    var input = document.getElementById(inputId);
    var filter = input ? input.value.toLowerCase() : '';
    var table  = document.getElementById(tableId);
    if (!table) return;
    table.querySelectorAll('tbody tr').forEach(function (row) {
        row.style.display = row.textContent.toLowerCase().includes(filter) ? '' : 'none';
    });
}

// ── Tooltip initialisation (Bootstrap 5) ───────────────────────────────────
document.addEventListener('DOMContentLoaded', function () {
    var tooltips = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltips.forEach(function (el) {
        new bootstrap.Tooltip(el);
    });
});
