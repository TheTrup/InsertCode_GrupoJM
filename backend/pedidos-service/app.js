'use strict';
// Microservicio 3: pedidos, entregas e indicadores (puerto 8083). Base de datos propia: pedidos.db
const express = require('express');
const { ErrorHttp, autenticar, exigirRol, asincrono, manejarErrores, noEncontrado } = require('../shared/http');

const ESTADOS = ['PENDIENTE', 'EN_PROCESO', 'DESPACHADO', 'ENTREGADO', 'CANCELADO'];
const SIGUIENTE = { PENDIENTE: 'EN_PROCESO', EN_PROCESO: 'DESPACHADO', DESPACHADO: 'ENTREGADO' };
// Estados a los que puede mover cada rol (polimorfismo equivalente en la app: PerfilRol.siguienteEstado)
const ESTADOS_POR_ROL = {
  ADMIN: ESTADOS,
  SUPERVISOR: ['EN_PROCESO', 'DESPACHADO', 'CANCELADO'],
  VENDEDOR: ['CANCELADO'],
  REPARTIDOR: ['ENTREGADO']
};
const ESTADOS_ENTREGA = ['PENDIENTE', 'EN_RUTA', 'ENTREGADA'];

function crearTablas(db) {
  db.exec(`CREATE TABLE IF NOT EXISTS pedidos (
    id TEXT PRIMARY KEY, cliente TEXT NOT NULL, producto TEXT NOT NULL, cantidad INTEGER NOT NULL,
    total REAL NOT NULL, estado TEXT NOT NULL DEFAULT 'PENDIENTE', prioridad TEXT NOT NULL DEFAULT 'NORMAL',
    creado_por TEXT NOT NULL DEFAULT '', creado_en INTEGER NOT NULL);
  CREATE TABLE IF NOT EXISTS entregas (
    id INTEGER PRIMARY KEY AUTOINCREMENT, pedido_id TEXT NOT NULL, cliente TEXT NOT NULL, direccion TEXT NOT NULL,
    latitud REAL NOT NULL, longitud REAL NOT NULL, estado TEXT NOT NULL DEFAULT 'PENDIENTE');`);
  if (db.prepare('SELECT COUNT(*) AS n FROM pedidos').get().n === 0) {
    const p = db.prepare('INSERT INTO pedidos (id, cliente, producto, cantidad, total, estado, prioridad, creado_por, creado_en) VALUES (?,?,?,?,?,?,?,?,?)');
    const ahora = Date.now();
    p.run('PED-101', 'Minimarket Los Aromos', 'Caja de bebidas 1.5L', 10, 125000, 'PENDIENTE', 'ALTA', 'vendedor@insertcode.cl', ahora);
    p.run('PED-102', 'Botillería El Sol', 'Pack de snacks', 5, 44500, 'EN_PROCESO', 'NORMAL', 'vendedor@insertcode.cl', ahora);
    p.run('PED-103', 'Supermercado Central', 'Detergente industrial 5L', 8, 127200, 'DESPACHADO', 'NORMAL', 'vendedor@insertcode.cl', ahora);
    const e = db.prepare('INSERT INTO entregas (pedido_id, cliente, direccion, latitud, longitud, estado) VALUES (?,?,?,?,?,?)');
    e.run('PED-103', 'Supermercado Central', 'Av. Vicuña Mackenna 3000, Ñuñoa', -33.4691, -70.6042, 'EN_RUTA');
    e.run('PED-102', 'Botillería El Sol', 'Av. Matta 560, Santiago', -33.4569, -70.6483, 'PENDIENTE');
  }
}

function crearApp(db) {
  crearTablas(db);
  const app = express();
  app.use(express.json());
  app.get('/health', (_req, res) => res.json({ servicio: 'pedidos-service', estado: 'ok' }));
  app.use(autenticar);

  const buscar = (id) => db.prepare('SELECT * FROM pedidos WHERE id = ?').get(id);
  const siguienteId = () => {
    const filas = db.prepare('SELECT id FROM pedidos').all().map((f) => Number(String(f.id).replace('PED-', '')) || 0);
    return `PED-${Math.max(100, ...filas) + 1}`;
  };

  app.get('/pedidos', asincrono((_req, res) => res.json(db.prepare('SELECT * FROM pedidos ORDER BY creado_en DESC, id DESC').all())));
  app.get('/pedidos/:id', asincrono((req, res) => {
    const p = buscar(req.params.id);
    if (!p) throw new ErrorHttp(404, 'Pedido no existe');
    res.json(p);
  }));
  app.post('/pedidos', exigirRol('ADMIN', 'SUPERVISOR', 'VENDEDOR'), asincrono((req, res) => {
    const { cliente, producto, cantidad, precioUnitario, prioridad } = req.body || {};
    if (typeof cliente !== 'string' || cliente.trim().length < 2) throw new ErrorHttp(400, 'Cliente no válido');
    if (typeof producto !== 'string' || producto.trim().length < 2) throw new ErrorHttp(400, 'Producto no válido');
    if (!Number.isInteger(cantidad) || cantidad <= 0) throw new ErrorHttp(400, 'La cantidad debe ser un entero mayor que 0');
    if (typeof precioUnitario !== 'number' || !(precioUnitario > 0)) throw new ErrorHttp(400, 'Precio unitario no válido');
    const prio = ['BAJA', 'NORMAL', 'ALTA'].includes(prioridad) ? prioridad : 'NORMAL';
    const id = siguienteId();
    db.prepare('INSERT INTO pedidos (id, cliente, producto, cantidad, total, prioridad, creado_por, creado_en) VALUES (?,?,?,?,?,?,?,?)')
      .run(id, cliente.trim(), producto.trim(), cantidad, cantidad * precioUnitario, prio, req.usuario.correo, Date.now());
    res.status(201).json(buscar(id));
  }));
  app.put('/pedidos/:id', exigirRol('ADMIN', 'SUPERVISOR', 'VENDEDOR'), asincrono((req, res) => {
    const p = buscar(req.params.id);
    if (!p) throw new ErrorHttp(404, 'Pedido no existe');
    if (p.estado !== 'PENDIENTE') throw new ErrorHttp(409, 'Solo se pueden editar pedidos pendientes');
    const { cantidad, precioUnitario, prioridad } = req.body || {};
    if (!Number.isInteger(cantidad) || cantidad <= 0) throw new ErrorHttp(400, 'La cantidad debe ser un entero mayor que 0');
    if (typeof precioUnitario !== 'number' || !(precioUnitario > 0)) throw new ErrorHttp(400, 'Precio unitario no válido');
    const prio = ['BAJA', 'NORMAL', 'ALTA'].includes(prioridad) ? prioridad : p.prioridad;
    db.prepare('UPDATE pedidos SET cantidad=?, total=?, prioridad=? WHERE id=?').run(cantidad, cantidad * precioUnitario, prio, p.id);
    res.json(buscar(p.id));
  }));
  app.put('/pedidos/:id/estado', asincrono((req, res) => {
    const p = buscar(req.params.id);
    if (!p) throw new ErrorHttp(404, 'Pedido no existe');
    const { estado } = req.body || {};
    if (!ESTADOS.includes(estado)) throw new ErrorHttp(400, 'Estado no válido');
    if (!ESTADOS_POR_ROL[req.usuario.rol].includes(estado)) throw new ErrorHttp(403, `Tu rol (${req.usuario.rol}) no puede cambiar a ${estado}`);
    if (['ENTREGADO', 'CANCELADO'].includes(p.estado)) throw new ErrorHttp(409, 'El pedido ya está cerrado');
    if (estado !== 'CANCELADO' && SIGUIENTE[p.estado] !== estado && req.usuario.rol !== 'ADMIN') throw new ErrorHttp(409, 'Transición de estado no permitida');
    db.prepare('UPDATE pedidos SET estado = ? WHERE id = ?').run(estado, p.id);
    if (estado === 'ENTREGADO') db.prepare("UPDATE entregas SET estado='ENTREGADA' WHERE pedido_id = ?").run(p.id);
    if (estado === 'DESPACHADO' && !db.prepare('SELECT id FROM entregas WHERE pedido_id = ?').get(p.id))
      db.prepare("INSERT INTO entregas (pedido_id, cliente, direccion, latitud, longitud, estado) VALUES (?,?,?,?,?,'EN_RUTA')")
        .run(p.id, p.cliente, 'Dirección por confirmar', -33.45, -70.66);
    res.json(buscar(p.id));
  }));
  app.delete('/pedidos/:id', exigirRol('ADMIN', 'SUPERVISOR'), asincrono((req, res) => {
    db.prepare('DELETE FROM entregas WHERE pedido_id = ?').run(req.params.id);
    if (db.prepare('DELETE FROM pedidos WHERE id = ?').run(req.params.id).changes === 0) throw new ErrorHttp(404, 'Pedido no existe');
    res.status(204).end();
  }));

  app.get('/entregas', asincrono((_req, res) => res.json(db.prepare('SELECT * FROM entregas ORDER BY id').all())));
  app.put('/entregas/:id/estado', exigirRol('ADMIN', 'REPARTIDOR'), asincrono((req, res) => {
    const { estado } = req.body || {};
    if (!ESTADOS_ENTREGA.includes(estado)) throw new ErrorHttp(400, 'Estado de entrega no válido');
    const id = Number(req.params.id);
    const e = db.prepare('SELECT * FROM entregas WHERE id = ?').get(id);
    if (!e) throw new ErrorHttp(404, 'Entrega no existe');
    db.prepare('UPDATE entregas SET estado = ? WHERE id = ?').run(estado, id);
    if (estado === 'ENTREGADA') db.prepare("UPDATE pedidos SET estado='ENTREGADO' WHERE id = ?").run(e.pedido_id);
    res.json(db.prepare('SELECT * FROM entregas WHERE id = ?').get(id));
  }));

  app.get('/indicadores', asincrono((_req, res) => {
    const filas = db.prepare('SELECT estado, COUNT(*) AS n, COALESCE(SUM(total),0) AS suma FROM pedidos GROUP BY estado').all();
    const porEstado = Object.fromEntries(ESTADOS.map((e) => [e, 0]));
    let ventas = 0;
    filas.forEach((f) => { porEstado[f.estado] = f.n; if (f.estado !== 'CANCELADO') ventas += f.suma; });
    res.json({ totalPedidos: filas.reduce((a, f) => a + f.n, 0), ventasTotales: ventas, porEstado,
      entregasPendientes: db.prepare("SELECT COUNT(*) AS n FROM entregas WHERE estado != 'ENTREGADA'").get().n });
  }));

  app.use(noEncontrado);
  app.use(manejarErrores);
  return app;
}
module.exports = { crearApp, ESTADOS_POR_ROL };
