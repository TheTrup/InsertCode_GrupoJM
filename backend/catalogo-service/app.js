'use strict';
// Microservicio 2: catálogo de productos y clientes (puerto 8082). Base de datos propia: catalogo.db
const express = require('express');
const { ErrorHttp, autenticar, exigirRol, asincrono, manejarErrores, noEncontrado } = require('../shared/http');

function crearTablas(db) {
  db.exec(`CREATE TABLE IF NOT EXISTS productos (
    id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT NOT NULL, sku TEXT NOT NULL UNIQUE,
    precio REAL NOT NULL, stock INTEGER NOT NULL DEFAULT 0);
  CREATE TABLE IF NOT EXISTS clientes (
    id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT NOT NULL, direccion TEXT NOT NULL,
    latitud REAL NOT NULL, longitud REAL NOT NULL);`);
  if (db.prepare('SELECT COUNT(*) AS n FROM productos').get().n === 0) {
    const p = db.prepare('INSERT INTO productos (nombre, sku, precio, stock) VALUES (?, ?, ?, ?)');
    p.run('Caja de bebidas 1.5L', 'BEB-001', 12500, 120);
    p.run('Pack de snacks', 'SNK-002', 8900, 80);
    p.run('Detergente industrial 5L', 'LIM-003', 15900, 45);
  }
  if (db.prepare('SELECT COUNT(*) AS n FROM clientes').get().n === 0) {
    const c = db.prepare('INSERT INTO clientes (nombre, direccion, latitud, longitud) VALUES (?, ?, ?, ?)');
    c.run('Minimarket Los Aromos', 'Av. Libertador B. O\'Higgins 1234, Santiago', -33.4489, -70.6693);
    c.run('Botillería El Sol', 'Av. Matta 560, Santiago', -33.4569, -70.6483);
    c.run('Supermercado Central', 'Av. Vicuña Mackenna 3000, Ñuñoa', -33.4691, -70.6042);
  }
}

function validarProducto(b) {
  const { nombre, sku, precio, stock } = b || {};
  if (typeof nombre !== 'string' || nombre.trim().length < 2) throw new ErrorHttp(400, 'Nombre del producto no válido');
  if (typeof sku !== 'string' || !/^[A-Za-z0-9-]{3,20}$/.test(sku.trim())) throw new ErrorHttp(400, 'SKU no válido');
  if (typeof precio !== 'number' || !(precio > 0)) throw new ErrorHttp(400, 'El precio debe ser mayor que 0');
  if (!Number.isInteger(stock) || stock < 0) throw new ErrorHttp(400, 'El stock debe ser un entero mayor o igual a 0');
  return { nombre: nombre.trim(), sku: sku.trim().toUpperCase(), precio, stock };
}

function crearApp(db) {
  crearTablas(db);
  const app = express();
  app.use(express.json());
  app.get('/health', (_req, res) => res.json({ servicio: 'catalogo-service', estado: 'ok' }));
  app.use(autenticar);

  app.get('/productos', asincrono((_req, res) => res.json(db.prepare('SELECT * FROM productos ORDER BY id').all())));
  app.get('/productos/:id', asincrono((req, res) => {
    const p = db.prepare('SELECT * FROM productos WHERE id = ?').get(Number(req.params.id));
    if (!p) throw new ErrorHttp(404, 'Producto no existe');
    res.json(p);
  }));
  app.post('/productos', exigirRol('ADMIN'), asincrono((req, res) => {
    const d = validarProducto(req.body);
    try {
      const r = db.prepare('INSERT INTO productos (nombre, sku, precio, stock) VALUES (?, ?, ?, ?)').run(d.nombre, d.sku, d.precio, d.stock);
      res.status(201).json(db.prepare('SELECT * FROM productos WHERE id = ?').get(r.lastInsertRowid));
    } catch (e) { if (/UNIQUE/.test(String(e.message))) throw new ErrorHttp(409, 'Ya existe un producto con ese SKU'); throw e; }
  }));
  app.put('/productos/:id', exigirRol('ADMIN'), asincrono((req, res) => {
    const d = validarProducto(req.body);
    const id = Number(req.params.id);
    try {
      if (db.prepare('UPDATE productos SET nombre=?, sku=?, precio=?, stock=? WHERE id=?').run(d.nombre, d.sku, d.precio, d.stock, id).changes === 0) throw new ErrorHttp(404, 'Producto no existe');
    } catch (e) { if (/UNIQUE/.test(String(e.message))) throw new ErrorHttp(409, 'Ya existe un producto con ese SKU'); throw e; }
    res.json(db.prepare('SELECT * FROM productos WHERE id = ?').get(id));
  }));
  app.delete('/productos/:id', exigirRol('ADMIN'), asincrono((req, res) => {
    if (db.prepare('DELETE FROM productos WHERE id = ?').run(Number(req.params.id)).changes === 0) throw new ErrorHttp(404, 'Producto no existe');
    res.status(204).end();
  }));

  app.get('/clientes', asincrono((_req, res) => res.json(db.prepare('SELECT * FROM clientes ORDER BY id').all())));
  app.post('/clientes', exigirRol('ADMIN', 'SUPERVISOR'), asincrono((req, res) => {
    const { nombre, direccion, latitud, longitud } = req.body || {};
    if (typeof nombre !== 'string' || nombre.trim().length < 2) throw new ErrorHttp(400, 'Nombre del cliente no válido');
    if (typeof direccion !== 'string' || direccion.trim().length < 5) throw new ErrorHttp(400, 'Dirección no válida');
    if (typeof latitud !== 'number' || typeof longitud !== 'number') throw new ErrorHttp(400, 'Coordenadas no válidas');
    const r = db.prepare('INSERT INTO clientes (nombre, direccion, latitud, longitud) VALUES (?, ?, ?, ?)').run(nombre.trim(), direccion.trim(), latitud, longitud);
    res.status(201).json(db.prepare('SELECT * FROM clientes WHERE id = ?').get(r.lastInsertRowid));
  }));

  app.use(noEncontrado);
  app.use(manejarErrores);
  return app;
}
module.exports = { crearApp };
