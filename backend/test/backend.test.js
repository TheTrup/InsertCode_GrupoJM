'use strict';
const test = require('node:test');
const assert = require('node:assert/strict');
const { abrirBase } = require('../shared/db');
const auth = require('../auth-service/app');
const catalogo = require('../catalogo-service/app');
const pedidos = require('../pedidos-service/app');

async function levantar(modulo) {
  const app = modulo.crearApp(abrirBase(':memory:'));
  const srv = await new Promise((r) => { const s = app.listen(0, '127.0.0.1', () => r(s)); });
  return { srv, url: `http://127.0.0.1:${srv.address().port}` };
}
const llamar = async (url, metodo, ruta, cuerpo, token) => {
  const r = await fetch(url + ruta, { method: metodo, headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: `Bearer ${token}` } : {}) }, body: cuerpo ? JSON.stringify(cuerpo) : undefined });
  return { estado: r.status, datos: r.status === 204 ? null : await r.json() };
};

test('microservicios', async (t) => {
  const A = await levantar(auth), C = await levantar(catalogo), P = await levantar(pedidos);
  t.after(() => [A, C, P].forEach((x) => x.srv.close()));
  const login = async (correo) => (await llamar(A.url, 'POST', '/auth/login', { correo, clave: '123456' })).datos.token;
  const admin = await login('admin@insertcode.cl');
  const vendedor = await login('vendedor@insertcode.cl');
  const repartidor = await login('repartidor@insertcode.cl');

  await t.test('registro pide solo correo y dos contraseñas', async () => {
    const mal = await llamar(A.url, 'POST', '/auth/registro', { correo: 'x@y.cl', clave: '123456', confirmarClave: '999999' });
    assert.equal(mal.estado, 400);
    const ok = await llamar(A.url, 'POST', '/auth/registro', { correo: 'nueva@mail.cl', clave: '123456', confirmarClave: '123456' });
    assert.equal(ok.estado, 201);
    assert.equal(ok.datos.usuario.rol, 'VENDEDOR');
    assert.equal((await llamar(A.url, 'POST', '/auth/registro', { correo: 'nueva@mail.cl', clave: '123456', confirmarClave: '123456' })).estado, 409);
  });
  await t.test('login correcto e incorrecto', async () => {
    assert.equal((await llamar(A.url, 'POST', '/auth/login', { correo: 'admin@insertcode.cl', clave: 'mala' })).estado, 401);
    assert.equal((await llamar(A.url, 'POST', '/auth/login', { correo: 'admin@insertcode.cl', clave: '123456' })).datos.usuario.rol, 'ADMIN');
  });
  await t.test('acceso con Google crea cuenta VENDEDOR', async () => {
    const r = await llamar(A.url, 'POST', '/auth/google', { correo: 'g@gmail.com', nombre: 'Gaby' });
    assert.equal(r.estado, 200);
    assert.equal(r.datos.usuario.proveedor, 'google');
  });
  await t.test('recuperar y restablecer contraseña', async () => {
    const r = await llamar(A.url, 'POST', '/auth/recuperar', { correo: 'vendedor@insertcode.cl' });
    assert.match(r.datos.codigo, /^\d{6}$/);
    const mal = await llamar(A.url, 'POST', '/auth/restablecer', { correo: 'vendedor@insertcode.cl', codigo: '000000', nuevaClave: 'nueva123', confirmarClave: 'nueva123' });
    assert.equal(mal.estado, 400);
    const ok = await llamar(A.url, 'POST', '/auth/restablecer', { correo: 'vendedor@insertcode.cl', codigo: r.datos.codigo, nuevaClave: 'nueva123', confirmarClave: 'nueva123' });
    assert.equal(ok.estado, 200);
    assert.equal((await llamar(A.url, 'POST', '/auth/login', { correo: 'vendedor@insertcode.cl', clave: 'nueva123' })).estado, 200);
  });
  await t.test('perfil se modifica y solo ADMIN gestiona usuarios', async () => {
    const put = await llamar(A.url, 'PUT', '/perfil', { nombre: 'Mely Test', telefono: '+56911112222' }, vendedor);
    assert.equal(put.datos.nombre, 'Mely Test');
    assert.equal((await llamar(A.url, 'GET', '/usuarios', null, vendedor)).estado, 403);
    const lista = await llamar(A.url, 'GET', '/usuarios', null, admin);
    const v = lista.datos.find((u) => u.correo === 'supervisor@insertcode.cl');
    assert.equal((await llamar(A.url, 'PUT', `/usuarios/${v.id}/rol`, { rol: 'REPARTIDOR' }, admin)).datos.rol, 'REPARTIDOR');
  });
  await t.test('catálogo CRUD con permisos', async () => {
    assert.equal((await llamar(C.url, 'GET', '/productos')).estado, 401);
    assert.equal((await llamar(C.url, 'POST', '/productos', { nombre: 'X', sku: 'ABC-1', precio: 10, stock: 1 }, vendedor)).estado, 403);
    const nuevo = await llamar(C.url, 'POST', '/productos', { nombre: 'Café 1kg', sku: 'caf-9', precio: 9990, stock: 20 }, admin);
    assert.equal(nuevo.estado, 201);
    assert.equal(nuevo.datos.sku, 'CAF-9');
    assert.equal((await llamar(C.url, 'POST', '/productos', { nombre: 'Café', sku: 'CAF-9', precio: 1, stock: 1 }, admin)).estado, 409);
    assert.equal((await llamar(C.url, 'PUT', `/productos/${nuevo.datos.id}`, { nombre: 'Café 2kg', sku: 'CAF-9', precio: 15000, stock: 5 }, admin)).datos.nombre, 'Café 2kg');
    assert.equal((await llamar(C.url, 'DELETE', `/productos/${nuevo.datos.id}`, null, admin)).estado, 204);
    assert.equal((await llamar(C.url, 'GET', `/productos/${nuevo.datos.id}`, null, admin)).estado, 404);
  });
  await t.test('pedidos CRUD y estados por rol', async () => {
    const nuevo = await llamar(P.url, 'POST', '/pedidos', { cliente: 'Cliente Z', producto: 'Café', cantidad: 3, precioUnitario: 1000 }, vendedor);
    assert.equal(nuevo.estado, 201);
    assert.equal(nuevo.datos.total, 3000);
    const id = nuevo.datos.id;
    assert.equal((await llamar(P.url, 'POST', '/pedidos', { cliente: 'Z', producto: 'Café', cantidad: 0, precioUnitario: 1 }, vendedor)).estado, 400);
    assert.equal((await llamar(P.url, 'PUT', `/pedidos/${id}`, { cantidad: 4, precioUnitario: 1000 }, vendedor)).datos.total, 4000);
    assert.equal((await llamar(P.url, 'PUT', `/pedidos/${id}/estado`, { estado: 'ENTREGADO' }, vendedor)).estado, 403);
    assert.equal((await llamar(P.url, 'PUT', `/pedidos/${id}/estado`, { estado: 'EN_PROCESO' }, admin)).datos.estado, 'EN_PROCESO');
    assert.equal((await llamar(P.url, 'PUT', `/pedidos/${id}/estado`, { estado: 'DESPACHADO' }, admin)).datos.estado, 'DESPACHADO');
    assert.equal((await llamar(P.url, 'PUT', `/pedidos/${id}/estado`, { estado: 'ENTREGADO' }, repartidor)).datos.estado, 'ENTREGADO');
    assert.equal((await llamar(P.url, 'DELETE', `/pedidos/${id}`, null, vendedor)).estado, 403);
    assert.equal((await llamar(P.url, 'DELETE', `/pedidos/${id}`, null, admin)).estado, 204);
  });
  await t.test('entregas e indicadores', async () => {
    const ent = await llamar(P.url, 'GET', '/entregas', null, repartidor);
    assert.ok(ent.datos.length >= 1);
    assert.equal((await llamar(P.url, 'PUT', `/entregas/${ent.datos[0].id}/estado`, { estado: 'ENTREGADA' }, repartidor)).datos.estado, 'ENTREGADA');
    const ind = await llamar(P.url, 'GET', '/indicadores', null, admin);
    assert.ok(ind.datos.totalPedidos >= 3);
    assert.equal(typeof ind.datos.porEstado.PENDIENTE, 'number');
  });
});
