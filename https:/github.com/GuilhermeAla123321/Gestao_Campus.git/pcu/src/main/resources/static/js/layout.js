/**
 * layout.js — guard de autenticação e utilitários de layout partilhados
 */

// Verifica autenticação e define utilizador global
let _currentUser = null;

async function initPage(requerAdmin = false) {
    try {
        _currentUser = await API.me();
    } catch {
        window.location.href = '/login.html';
        return null;
    }
    if (requerAdmin && _currentUser.tipo !== 'administrador') {
        window.location.href = '/dashboard.html';
        return null;
    }
    // Preencher nome na navbar
    const el = document.getElementById('navbar-nome');
    if (el) el.textContent = _currentUser.nome + ' ' + _currentUser.apelido;
    return _currentUser;
}

function buildNavbar(isAdmin = false) {
    const u = _currentUser;
    const initials = u
        ? ((u.nome?.[0] ?? '') + (u.apelido?.[0] ?? '')).toUpperCase()
        : 'U';
    const nomeCompleto = u ? u.nome + ' ' + u.apelido : '';
    const path = window.location.pathname;

    const links = isAdmin
        ? [
            { href: '/admin/dashboard.html',    label: '🏠 Dashboard' },
            { href: '/admin/espacos.html',       label: '🚪 Espaços' },
            { href: '/admin/sensores.html',      label: '🌡️ Sensores' },
            { href: '/admin/utilizadores.html',  label: '👥 Utilizadores' },
            { href: '/admin/relatorios.html',    label: '📊 Relatórios' },
          ]
        : [
            { href: '/dashboard.html',   label: '🏠 Dashboard' },
            { href: '/reservas.html',    label: '📅 Reservas' },
            { href: '/mobilidade.html',  label: '🚲 Mobilidade' },
          ];

    return `
    <nav class="navbar">
      <div class="navbar-brand">
        <div class="navbar-logo">PCU</div>
        <div>
          <div class="navbar-title">PCU</div>
          <div class="navbar-sub">Campus Portucalense</div>
        </div>
      </div>
      <div class="navbar-links">
        ${links.map(l => `<a href="${l.href}" class="nav-link${path === l.href ? ' active' : ''}">${l.label}</a>`).join('')}
      </div>
      <div class="navbar-user">
        <div class="avatar" title="Perfil">
          <span id="navbar-initials">${initials}</span>
        </div>
        <span id="navbar-nome" style="font-size:13px;color:rgba(255,255,255,0.85);">${nomeCompleto}</span>
        <button class="btn btn-sm btn-secondary" id="btn-logout" style="margin-left:8px;">Sair</button>
      </div>
    </nav>`;
}

async function logout() {
    await API.logout();
    window.location.href = '/login.html';
}

// Helpers HTML
function badge(text, cls) {
    return `<span class="kpi-badge ${cls}">${text}</span>`;
}

function badgeEspaco(estado) {
    const map = { disponivel: 'badge-green', ocupado: 'badge-orange', manutencao: 'badge-gray' };
    const txt = { disponivel: 'Disponível', ocupado: 'Ocupado', manutencao: 'Manutenção' };
    return badge(txt[estado] || estado, map[estado] || 'badge-gray');
}

function badgeVeiculo(estado) {
    const map = { disponivel: 'badge-green', em_uso: 'badge-orange', manutencao: 'badge-gray' };
    const txt = { disponivel: 'Disponível', em_uso: 'Em uso', manutencao: 'Manutenção' };
    return badge(txt[estado] || estado, map[estado] || 'badge-gray');
}

function badgeSensor(estado) {
    const map = { ativo: 'badge-green', inativo: 'badge-gray', alerta: 'badge-red' };
    return badge(estado.charAt(0).toUpperCase() + estado.slice(1), map[estado] || 'badge-gray');
}

function badgeReserva(estado) {
    const map = { confirmada: 'badge-green', pendente: 'badge-orange', cancelada: 'badge-gray' };
    return badge(estado.charAt(0).toUpperCase() + estado.slice(1), map[estado] || 'badge-gray');
}

function formatDT(iso) {
    if (!iso) return '—';
    const d = new Date(iso);
    return d.toLocaleDateString('pt-PT') + ' ' + d.toLocaleTimeString('pt-PT', { hour: '2-digit', minute: '2-digit' });
}

function mostrarAlerta(msg, tipo = 'success') {
    const c = document.getElementById('alertas');
    if (!c) return;
    c.innerHTML = `<div class="alert alert-${tipo}">${tipo === 'success' ? '✅' : '❌'} ${msg}</div>`;
    setTimeout(() => c.innerHTML = '', 4000);
}
