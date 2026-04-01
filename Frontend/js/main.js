/* ============================================
   DANPSS - Main JavaScript
   Handles: Navbar, Animations, Validation, Tabs
   ============================================ */

// ─── NAVBAR ─────────────────────────────────
const hamburger = document.querySelector('.hamburger');
const navbarNav = document.querySelector('.navbar-nav');

if (hamburger && navbarNav) {
  hamburger.addEventListener('click', () => {
    navbarNav.classList.toggle('open');
    hamburger.classList.toggle('active');
  });
}

// Sticky navbar shadow on scroll
window.addEventListener('scroll', () => {
  const navbar = document.querySelector('.navbar');
  if (navbar) {
    if (window.scrollY > 20) {
      navbar.style.background = 'rgba(10, 22, 40, 0.98)';
    } else {
      navbar.style.background = 'rgba(10, 22, 40, 0.92)';
    }
  }
});

// ─── SIDEBAR TOGGLE (mobile) ────────────────
const sidebarToggle = document.getElementById('sidebarToggle');
const sidebar = document.querySelector('.sidebar');

if (sidebarToggle && sidebar) {
  sidebarToggle.addEventListener('click', () => {
    sidebar.classList.toggle('open');
  });
}

// ─── ACTIVE NAV LINK ────────────────────────
function setActiveNavLink() {
  const currentPage = window.location.pathname.split('/').pop();
  document.querySelectorAll('.nav-link, .sidebar-link').forEach(link => {
    const href = link.getAttribute('href');
    if (href && href === currentPage) {
      link.classList.add('active');
    }
  });
}
setActiveNavLink();

// ─── TABS ────────────────────────────────────
function initTabs() {
  document.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      const tabGroup = btn.closest('.tabs');
      const target = btn.dataset.tab;
      const container = btn.closest('[data-tabs]') || document.querySelector(`[data-tab-content="${target}"]`)?.closest('.card-body, .dashboard-main') || document;
      
      // Deactivate all buttons in this tab group
      tabGroup.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
      btn.classList.add('active');

      // Hide all tab content in current scope
      const allContents = document.querySelectorAll('.tab-content');
      allContents.forEach(c => {
        if (c.id && tabGroup.querySelector(`[data-tab="${c.id}"]`)) {
          c.classList.remove('active');
        }
      });

      // Show target tab content
      const targetEl = document.getElementById(target);
      if (targetEl) targetEl.classList.add('active');
    });
  });
}
initTabs();

// ─── FORM VALIDATION ────────────────────────
function validateEmail(email) {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
}

function validatePhone(phone) {
  return /^[\+]?[\d\s\-]{10,15}$/.test(phone.trim());
}

function validateRequired(val) {
  return val.trim().length > 0;
}

function showFieldError(field, msg) {
  field.classList.add('error');
  const errEl = field.parentNode.querySelector('.form-error');
  if (errEl) { errEl.textContent = msg; errEl.classList.add('show'); }
}

function clearFieldError(field) {
  field.classList.remove('error');
  const errEl = field.parentNode.querySelector('.form-error');
  if (errEl) errEl.classList.remove('show');
}

function validateForm(formEl) {
  let valid = true;
  // Clear all errors first
  formEl.querySelectorAll('.form-control').forEach(f => clearFieldError(f));

  // Required fields
  formEl.querySelectorAll('[required]').forEach(field => {
    if (!validateRequired(field.value)) {
      showFieldError(field, 'This field is required');
      valid = false;
    }
  });

  // Email fields
  formEl.querySelectorAll('input[type="email"]').forEach(field => {
    if (field.value && !validateEmail(field.value)) {
      showFieldError(field, 'Please enter a valid email address');
      valid = false;
    }
  });

  // Phone fields
  formEl.querySelectorAll('input[type="tel"]').forEach(field => {
    if (field.value && !validatePhone(field.value)) {
      showFieldError(field, 'Please enter a valid phone number (10-15 digits)');
      valid = false;
    }
  });

  return valid;
}

// Live validation on blur
document.querySelectorAll('.form-control').forEach(field => {
  field.addEventListener('blur', () => {
    if (field.hasAttribute('required') && !validateRequired(field.value)) {
      showFieldError(field, 'This field is required');
    } else if (field.type === 'email' && field.value && !validateEmail(field.value)) {
      showFieldError(field, 'Please enter a valid email address');
    } else if (field.type === 'tel' && field.value && !validatePhone(field.value)) {
      showFieldError(field, 'Please enter a valid phone number');
    } else {
      clearFieldError(field);
    }
  });
  field.addEventListener('input', () => clearFieldError(field));
});

// Form submit handler
document.querySelectorAll('.validated-form').forEach(form => {
  form.addEventListener('submit', (e) => {
    e.preventDefault();
    const alertContainer = form.querySelector('.form-alert') || form.previousElementSibling;

    if (validateForm(form)) {
      showAlert('success', 'Success!', 'Your information has been submitted successfully.', alertContainer);
      // Simulated AJAX: in real system, replace with fetch() call
      // form.reset();
    } else {
      showAlert('danger', 'Validation Error', 'Please fix the highlighted fields and try again.', alertContainer);
    }
  });
});

// ─── ALERT MESSAGES ─────────────────────────
function showAlert(type, title, message, container) {
  if (!container) return;
  const icons = { success: 'fa-check-circle', danger: 'fa-exclamation-circle', warning: 'fa-exclamation-triangle', info: 'fa-info-circle' };
  const html = `
    <div class="alert alert-${type}" style="animation:slideDown .3s ease">
      <i class="fas ${icons[type]} alert-icon"></i>
      <div>
        <div class="alert-title">${title}</div>
        <div>${message}</div>
      </div>
      <button onclick="this.closest('.alert').remove()" style="margin-left:auto;background:none;border:none;cursor:pointer;color:inherit;font-size:1rem;padding:0 0.25rem;"><i class="fas fa-times"></i></button>
    </div>
  `;
  container.insertAdjacentHTML('beforebegin', html);
  // Auto-remove after 5 seconds
  setTimeout(() => {
    const alert = container.previousElementSibling;
    if (alert && alert.classList.contains('alert')) alert.remove();
  }, 5000);
}

// ─── COUNTER ANIMATION ───────────────────────
function animateCounters() {
  document.querySelectorAll('[data-count]').forEach(el => {
    const target = parseInt(el.dataset.count);
    const duration = 2000;
    const step = target / (duration / 16);
    let current = 0;
    const timer = setInterval(() => {
      current += step;
      if (current >= target) { current = target; clearInterval(timer); }
      el.textContent = Math.floor(current).toLocaleString();
    }, 16);
  });
}

// ─── INTERSECTION OBSERVER ──────────────────
const observer = new IntersectionObserver((entries) => {
  entries.forEach(entry => {
    if (entry.isIntersecting) {
      entry.target.classList.add('in-view');
      if (entry.target.hasAttribute('data-count')) {
        animateCounters();
      }
    }
  });
}, { threshold: 0.1 });

document.querySelectorAll('.problem-card, .feature-card, .stakeholder-card, .step-card, .stat-card, [data-count]').forEach(el => {
  el.style.opacity = '0';
  el.style.transform = 'translateY(20px)';
  el.style.transition = 'opacity 0.5s ease, transform 0.5s ease';
  observer.observe(el);
});

// Apply in-view style
document.head.insertAdjacentHTML('beforeend', `
  <style>
    .in-view { opacity: 1 !important; transform: translateY(0) !important; }
  </style>
`);

// ─── CHARTS (Chart.js) ──────────────────────
function initCharts() {
  // Placement Trend Chart
  const placementCtx = document.getElementById('placementTrendChart');
  if (placementCtx) {
    new Chart(placementCtx, {
      type: 'line',
      data: {
        labels: ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'],
        datasets: [{
          label: 'Students Placed',
          data: [12, 19, 24, 35, 42, 55, 61, 70, 64, 80, 92, 105],
          borderColor: '#F5A623',
          backgroundColor: 'rgba(245,166,35,0.08)',
          borderWidth: 2.5,
          tension: 0.45,
          fill: true,
          pointBackgroundColor: '#F5A623',
          pointRadius: 4,
          pointHoverRadius: 6,
        }, {
          label: 'Applications',
          data: [45, 62, 80, 110, 130, 160, 175, 190, 180, 210, 240, 280],
          borderColor: '#00D4FF',
          backgroundColor: 'rgba(0,212,255,0.05)',
          borderWidth: 2,
          tension: 0.45,
          fill: true,
          pointBackgroundColor: '#00D4FF',
          pointRadius: 4,
          pointHoverRadius: 6,
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { labels: { color: '#8899AA', font: { size: 12 } } },
          tooltip: {
            backgroundColor: 'rgba(17,34,64,0.95)',
            borderColor: 'rgba(255,255,255,0.1)',
            borderWidth: 1,
            titleColor: '#FFFFFF',
            bodyColor: '#C8D8E8',
            padding: 12,
          }
        },
        scales: {
          x: { grid: { color: 'rgba(255,255,255,0.04)' }, ticks: { color: '#8899AA' } },
          y: { grid: { color: 'rgba(255,255,255,0.04)' }, ticks: { color: '#8899AA' } }
        }
      }
    });
  }

  // Industry Distribution Doughnut
  const industryCtx = document.getElementById('industryChart');
  if (industryCtx) {
    new Chart(industryCtx, {
      type: 'doughnut',
      data: {
        labels: ['IT/Software', 'Finance', 'Consulting', 'E-Commerce', 'Manufacturing', 'Healthcare'],
        datasets: [{
          data: [38, 22, 15, 12, 8, 5],
          backgroundColor: ['#F5A623', '#00D4FF', '#00C896', '#7B68EE', '#FF7B54', '#FF4D6D'],
          borderColor: '#0A1628',
          borderWidth: 3,
          hoverOffset: 8,
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        cutout: '70%',
        plugins: {
          legend: { position: 'right', labels: { color: '#8899AA', font: { size: 11 }, boxWidth: 14, padding: 16 } },
          tooltip: {
            backgroundColor: 'rgba(17,34,64,0.95)',
            borderColor: 'rgba(255,255,255,0.1)',
            borderWidth: 1,
            titleColor: '#FFFFFF',
            bodyColor: '#C8D8E8',
            padding: 12,
          }
        }
      }
    });
  }

  // Monthly Applications Bar Chart
  const appCtx = document.getElementById('applicationsChart');
  if (appCtx) {
    new Chart(appCtx, {
      type: 'bar',
      data: {
        labels: ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun'],
        datasets: [{
          label: 'Job Applications',
          data: [65, 82, 94, 110, 128, 145],
          backgroundColor: 'rgba(245,166,35,0.7)',
          borderRadius: 8,
          borderSkipped: false,
        }, {
          label: 'Internship Applications',
          data: [40, 55, 68, 75, 90, 102],
          backgroundColor: 'rgba(0,212,255,0.4)',
          borderRadius: 8,
          borderSkipped: false,
        }]
      },
      options: {
        responsive: true, maintainAspectRatio: false,
        plugins: {
          legend: { labels: { color: '#8899AA', font: { size: 12 } } },
          tooltip: { backgroundColor: 'rgba(17,34,64,0.95)', borderColor: 'rgba(255,255,255,0.1)', borderWidth: 1, titleColor: '#FFF', bodyColor: '#C8D8E8', padding: 12 }
        },
        scales: {
          x: { grid: { display: false }, ticks: { color: '#8899AA' } },
          y: { grid: { color: 'rgba(255,255,255,0.04)' }, ticks: { color: '#8899AA' } }
        }
      }
    });
  }

  // Package Range Bar Chart
  const packageCtx = document.getElementById('packageChart');
  if (packageCtx) {
    new Chart(packageCtx, {
      type: 'bar',
      data: {
        labels: ['3-5 LPA', '5-8 LPA', '8-12 LPA', '12-18 LPA', '18-25 LPA', '25+ LPA'],
        datasets: [{
          label: 'Students',
          data: [18, 45, 72, 48, 24, 12],
          backgroundColor: [
            'rgba(245,166,35,0.5)', 'rgba(245,166,35,0.6)', 'rgba(245,166,35,0.75)',
            'rgba(245,166,35,0.85)', 'rgba(245,166,35,0.95)', '#F5A623'
          ],
          borderRadius: 6,
          borderSkipped: false,
        }]
      },
      options: {
        responsive: true, maintainAspectRatio: false,
        indexAxis: 'y',
        plugins: {
          legend: { display: false },
          tooltip: { backgroundColor: 'rgba(17,34,64,0.95)', borderColor: 'rgba(255,255,255,0.1)', borderWidth: 1, titleColor: '#FFF', bodyColor: '#C8D8E8', padding: 12 }
        },
        scales: {
          x: { grid: { color: 'rgba(255,255,255,0.04)' }, ticks: { color: '#8899AA' } },
          y: { grid: { display: false }, ticks: { color: '#C8D8E8' } }
        }
      }
    });
  }
}

// Initialize charts when DOM is ready
document.addEventListener('DOMContentLoaded', () => {
  if (typeof Chart !== 'undefined') initCharts();
});

// ─── PROGRESS BARS ANIMATION ────────────────
function animateProgressBars() {
  document.querySelectorAll('.progress-fill[data-width]').forEach(bar => {
    bar.style.width = '0%';
    setTimeout(() => { bar.style.width = bar.dataset.width; }, 300);
  });
}

const progressObserver = new IntersectionObserver((entries) => {
  entries.forEach(entry => {
    if (entry.isIntersecting) animateProgressBars();
  });
}, { threshold: 0.3 });

document.querySelectorAll('.progress-track').forEach(el => progressObserver.observe(el));

// ─── DROPDOWN MENU ───────────────────────────
document.querySelectorAll('.dropdown-toggle').forEach(toggle => {
  toggle.addEventListener('click', (e) => {
    e.stopPropagation();
    const menu = toggle.nextElementSibling;
    document.querySelectorAll('.dropdown-menu.open').forEach(m => {
      if (m !== menu) m.classList.remove('open');
    });
    menu?.classList.toggle('open');
  });
});

document.addEventListener('click', () => {
  document.querySelectorAll('.dropdown-menu.open').forEach(m => m.classList.remove('open'));
});

// ─── MODAL ───────────────────────────────────
function openModal(id) {
  const modal = document.getElementById(id);
  if (modal) {
    modal.style.display = 'flex';
    document.body.style.overflow = 'hidden';
    setTimeout(() => modal.classList.add('open'), 10);
  }
}

function closeModal(id) {
  const modal = document.getElementById(id);
  if (modal) {
    modal.classList.remove('open');
    setTimeout(() => { modal.style.display = 'none'; document.body.style.overflow = ''; }, 300);
  }
}

document.querySelectorAll('[data-modal]').forEach(btn => {
  btn.addEventListener('click', () => openModal(btn.dataset.modal));
});

document.querySelectorAll('.modal-overlay').forEach(overlay => {
  overlay.addEventListener('click', (e) => {
    if (e.target === overlay) closeModal(overlay.id);
  });
});

// ─── NOTIFICATIONS BELL ─────────────────────
const notifBell = document.getElementById('notifBell');
const notifPanel = document.getElementById('notifPanel');

if (notifBell && notifPanel) {
  notifBell.addEventListener('click', (e) => {
    e.stopPropagation();
    notifPanel.classList.toggle('open');
  });
  document.addEventListener('click', (e) => {
    if (!notifPanel.contains(e.target)) notifPanel.classList.remove('open');
  });
}

// ─── FILE UPLOAD PREVIEW ─────────────────────
document.querySelectorAll('.file-upload-area').forEach(area => {
  const input = area.querySelector('input[type="file"]');
  if (!input) return;

  area.addEventListener('click', () => input.click());
  area.addEventListener('dragover', (e) => {
    e.preventDefault(); area.style.borderColor = 'var(--gold)';
  });
  area.addEventListener('dragleave', () => area.style.borderColor = '');
  area.addEventListener('drop', (e) => {
    e.preventDefault(); area.style.borderColor = '';
    if (e.dataTransfer.files.length) {
      input.files = e.dataTransfer.files;
      updateFileLabel(area, e.dataTransfer.files[0].name);
    }
  });
  input.addEventListener('change', () => {
    if (input.files.length) updateFileLabel(area, input.files[0].name);
  });

  function updateFileLabel(area, name) {
    const text = area.querySelector('.file-upload-text');
    if (text) text.textContent = `✓ ${name}`;
  }
});

// ─── SEARCH FILTER (Table) ───────────────────
const tableSearch = document.getElementById('tableSearch');
if (tableSearch) {
  tableSearch.addEventListener('input', () => {
    const q = tableSearch.value.toLowerCase();
    document.querySelectorAll('.searchable-table tbody tr').forEach(row => {
      row.style.display = row.textContent.toLowerCase().includes(q) ? '' : 'none';
    });
  });
}

// ─── SMOOTH SCROLL ───────────────────────────
document.querySelectorAll('a[href^="#"]').forEach(a => {
  a.addEventListener('click', (e) => {
    const target = document.querySelector(a.getAttribute('href'));
    if (target) {
      e.preventDefault();
      target.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
  });
});

// ─── TOOLTIP INIT ────────────────────────────
document.querySelectorAll('[data-tooltip]').forEach(el => {
  el.style.position = 'relative';
  el.addEventListener('mouseenter', () => {
    const tip = document.createElement('div');
    tip.className = 'tooltip';
    tip.textContent = el.dataset.tooltip;
    tip.style.cssText = `
      position:absolute;bottom:calc(100% + 8px);left:50%;transform:translateX(-50%);
      background:#112240;border:1px solid rgba(255,255,255,0.1);
      color:#fff;font-size:0.75rem;padding:0.4rem 0.75rem;border-radius:6px;
      white-space:nowrap;z-index:9999;pointer-events:none;
    `;
    el.appendChild(tip);
  });
  el.addEventListener('mouseleave', () => {
    el.querySelector('.tooltip')?.remove();
  });
});

console.log('✅ DANPSS Frontend Initialized');
