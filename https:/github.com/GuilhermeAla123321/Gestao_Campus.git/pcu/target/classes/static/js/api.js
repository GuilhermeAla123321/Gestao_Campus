/**
 * api.js — utilitários para chamadas fetch() à REST API PCU
 */

const API = {
    base: '/api',

    async _req(method, path, body) {
        const opts = {
            method,
            headers: { 'Content-Type': 'application/json' },
            credentials: 'same-origin'
        };
        if (body !== undefined) opts.body = JSON.stringify(body);
        const res = await fetch(this.base + path, opts);
        const data = res.headers.get('Content-Type')?.includes('json') ? await res.json() : {};
        if (!res.ok) throw { status: res.status, ...data };
        return data;
    },

    get:    (path)        => API._req('GET',    path),
    post:   (path, body)  => API._req('POST',   path, body),
    put:    (path, body)  => API._req('PUT',    path, body),
    delete: (path)        => API._req('DELETE', path),

    // Auth
    login:  (email, password) => API.post('/auth/login',  { email, password }),
    logout: ()                => API.post('/auth/logout', {}),
    me:     ()                => API.get('/auth/me'),

    // Espaços
    espacos:        (tipo) => tipo ? API.get(`/espacos?tipo=${tipo}`) : API.get('/espacos'),
    criarEspaco:    (d)    => API.post('/espacos', d),
    estadoEspaco:   (id, estado) => API.put(`/espacos/${id}/estado`, { estado }),

    // Reservas
    reservas:       ()     => API.get('/reservas'),
    criarReserva:   (d)    => API.post('/reservas', d),
    cancelarReserva:(id)   => API.delete(`/reservas/${id}`),

    // Veículos
    veiculos:       ()     => API.get('/veiculos'),
    estadoVeiculo:  (id, estado) => API.put(`/veiculos/${id}/estado`, { estado }),

    // Sensores (admin)
    sensores:       (tipo) => tipo ? API.get(`/sensores?tipo=${tipo}`) : API.get('/sensores'),
    criarSensor:    (d)    => API.post('/sensores', d),
    removerSensor:  (id)   => API.delete(`/sensores/${id}`),

    // Utilizadores (admin)
    utilizadores:   ()     => API.get('/utilizadores'),
    criarUtilizador:(d)    => API.post('/utilizadores', d),
    estadoUtilizador:(id, estado) => API.put(`/utilizadores/${id}/estado`, { estado }),

    // Dashboard (admin)
    dashboardStats: ()     => API.get('/dashboard/stats'),
    parques:        ()     => API.get('/dashboard/parques'),
};
