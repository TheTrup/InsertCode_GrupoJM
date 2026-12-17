'use strict';
// Microservicio 1: autenticación, perfil y usuarios (puerto 8081). Base de datos propia: auth.db
const crypto = require('node:crypto');
const express = require('express');
const { crearToken } = require('../shared/token');
const { ErrorHttp, autenticar, exigirRol, asincrono, manejarErrores, noEncontrado } = require('../shared/http');

const ROLES = ['ADMIN', 'SUPERVISOR', 'VENDEDOR', 'REPARTIDOR'];
const EMAIL = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;

function hashClave(clave, sal = crypto.randomBytes(16).toString('hex')) {
  return `${sal}:${crypto.scryptSync(clave, sal, 32).toString('hex')}`;
}
function claveCoincide(clave, almacenada) {
  const [sal, hash] = almacenada.split(':');
  const calc = crypto.scryptSync(clave, sal, 32).toString('hex');
  return crypto.timingSafeEqual(Buffer.from(hash), Buffer.from(calc));
}

function crearTablas(db) {
  db.exec(`CREATE TABLE IF NOT EXISTS usuarios (
    id INTEGER PRIMARY KEY AUTOINCREMENT, correo TEXT NOT NULL UNIQUE, clave TEXT NOT NULL,
    nombre TEXT NOT NULL DEFAULT '', telefono TEXT NOT NULL DEFAULT '', rol TEXT NOT NULL DEFAULT 'VENDEDOR',
    proveedor TEXT NOT NULL DEFAULT 'local', codigo_recuperacion TEXT, codigo_expira INTEGER)`);
  if (db.prepare('SELECT COUNT(*) AS n FROM usuarios').get().n === 0) {
    const ins = db.prepare('INSERT INTO usuarios (correo, clave, nombre, rol) VALUES (?, ?, ?, ?)');
    [['admin@insertcode.cl', 'Administrador InsertCode', 'ADMIN'],
     ['supervisor@insertcode.cl', 'Supervisor Comercial', 'SUPERVISOR'],
     ['vendedor@insertcode.cl', 'Vendedor Terreno', 'VENDEDOR'],
     ['repartidor@insertcode.cl', 'Repartidor Terreno', 'REPARTIDOR']]
      .forEach(([c, n, r]) => ins.run(c, hashClave('123456'), n, r));
  }
}

const publico = (u) => ({ id: u.id, correo: u.correo, nombre: u.nombre, telefono: u.telefono, rol: u.rol, proveedor: u.proveedor });
const validarClave = (c) => { if (typeof c !== 'string' || c.length < 6) throw new ErrorHttp(400, 'La contraseña debe tener al menos 6 caracteres'); };

function crearApp(db) {
  crearTablas(db);
  const app = express();
  app.use(express.json());
  app.get('/health', (_req, res) => res.json({ servicio: 'auth-service', estado: 'ok' }));

  // Registro: solo correo y contraseña escrita dos veces. Rol inicial: VENDEDOR.
  app.post('/auth/registro', asincrono((req, res) => {
    const { correo, clave, confirmarClave } = req.body || {};
    if (!EMAIL.test(correo || '')) throw new ErrorHttp(400, 'Correo no válido');
    validarClave(clave);
    if (clave !== confirmarClave) throw new ErrorHttp(400, 'Las contraseñas no coinciden');
    const normal = correo.trim().toLowerCase();
    if (db.prepare('SELECT id FROM usuarios WHERE correo = ?').get(normal)) throw new ErrorHttp(409, 'Ese correo ya está registrado');
    const r = db.prepare('INSERT INTO usuarios (correo, clave) VALUES (?, ?)').run(normal, hashClave(clave));
    const u = db.prepare('SELECT * FROM usuarios WHERE id = ?').get(r.lastInsertRowid);
    res.status(201).json({ token: crearToken(u), usuario: publico(u) });
  }));

  app.post('/auth/login', asincrono((req, res) => {
    const { correo, clave } = req.body || {};
    const u = db.prepare('SELECT * FROM usuarios WHERE correo = ?').get((correo || '').trim().toLowerCase());
    if (!u || u.proveedor !== 'local' || !claveCoincide(clave || '', u.clave)) throw new ErrorHttp(401, 'Correo o contraseña incorrectos');
    res.json({ token: crearToken(u), usuario: publico(u) });
  }));

  // Acceso con Google: crea la cuenta (VENDEDOR) la primera vez. No permite tomar cuentas locales.
  app.post('/auth/google', asincrono((req, res) => {
    const { correo, nombre } = req.body || {};
    if (!EMAIL.test(correo || '')) throw new ErrorHttp(400, 'Correo no válido');
    const normal = correo.trim().toLowerCase();
    let u = db.prepare('SELECT * FROM usuarios WHERE correo = ?').get(normal);
    if (u && u.proveedor !== 'google') throw new ErrorHttp(409, 'Ese correo pertenece a una cuenta con contraseña');
    if (!u) {
      const r = db.prepare("INSERT INTO usuarios (correo, clave, nombre, proveedor) VALUES (?, ?, ?, 'google')")
        .run(normal, hashClave(crypto.randomBytes(12).toString('hex')), (nombre || '').trim());
      u = db.prepare('SELECT * FROM usuarios WHERE id = ?').get(r.lastInsertRowid);
    }
    res.json({ token: crearToken(u), usuario: publico(u) });
  }));

  // Recuperación: código de 6 dígitos válido 10 min (en un sistema real se enviaría por correo).
  app.post('/auth/recuperar', asincrono((req, res) => {
    const correo = ((req.body || {}).correo || '').trim().toLowerCase();
    if (!EMAIL.test(correo)) throw new ErrorHttp(400, 'Correo no válido');
    const u = db.prepare("SELECT * FROM usuarios WHERE correo = ? AND proveedor = 'local'").get(correo);
    if (!u) throw new ErrorHttp(404, 'No existe una cuenta con ese correo');
    const codigo = String(crypto.randomInt(100000, 1000000));
    db.prepare('UPDATE usuarios SET codigo_recuperacion = ?, codigo_expira = ? WHERE id = ?').run(codigo, Date.now() + 600000, u.id);
    res.json({ mensaje: 'Código generado (válido por 10 minutos)', codigo });
  }));

  app.post('/auth/restablecer', asincrono((req, res) => {
    const { correo, codigo, nuevaClave, confirmarClave } = req.body || {};
    validarClave(nuevaClave);
    if (nuevaClave !== confirmarClave) throw new ErrorHttp(400, 'Las contraseñas no coinciden');
    const u = db.prepare('SELECT * FROM usuarios WHERE correo = ?').get((correo || '').trim().toLowerCase());
    if (!u || !u.codigo_recuperacion || u.codigo_recuperacion !== String(codigo) || u.codigo_expira < Date.now()) throw new ErrorHttp(400, 'Código inválido o vencido');
    db.prepare('UPDATE usuarios SET clave = ?, codigo_recuperacion = NULL, codigo_expira = NULL WHERE id = ?').run(hashClave(nuevaClave), u.id);
    res.json({ mensaje: 'Contraseña actualizada' });
  }));

  // Perfil propio
  app.get('/perfil', autenticar, asincrono((req, res) => {
    const u = db.prepare('SELECT * FROM usuarios WHERE id = ?').get(req.usuario.sub);
    if (!u) throw new ErrorHttp(404, 'Usuario no existe');
    res.json(publico(u));
  }));
  app.put('/perfil', autenticar, asincrono((req, res) => {
    const { nombre, telefono } = req.body || {};
    if (typeof nombre !== 'string' || nombre.trim().length < 2) throw new ErrorHttp(400, 'El nombre debe tener al menos 2 caracteres');
    if (telefono && !/^[+0-9 ]{8,15}$/.test(telefono)) throw new ErrorHttp(400, 'Teléfono no válido');
    db.prepare('UPDATE usuarios SET nombre = ?, telefono = ? WHERE id = ?').run(nombre.trim(), (telefono || '').trim(), req.usuario.sub);
    res.json(publico(db.prepare('SELECT * FROM usuarios WHERE id = ?').get(req.usuario.sub)));
  }));

  // Administración de usuarios (solo ADMIN)
  app.get('/usuarios', autenticar, exigirRol('ADMIN'), asincrono((_req, res) =>
    res.json(db.prepare('SELECT * FROM usuarios ORDER BY id').all().map(publico))));
  app.put('/usuarios/:id/rol', autenticar, exigirRol('ADMIN'), asincrono((req, res) => {
    const { rol } = req.body || {};
    if (!ROLES.includes(rol)) throw new ErrorHttp(400, 'Rol no válido');
    const id = Number(req.params.id);
    if (id === req.usuario.sub) throw new ErrorHttp(400, 'No puedes cambiar tu propio rol');
    if (db.prepare('UPDATE usuarios SET rol = ? WHERE id = ?').run(rol, id).changes === 0) throw new ErrorHttp(404, 'Usuario no existe');
    res.json(publico(db.prepare('SELECT * FROM usuarios WHERE id = ?').get(id)));
  }));
  app.delete('/usuarios/:id', autenticar, exigirRol('ADMIN'), asincrono((req, res) => {
    const id = Number(req.params.id);
    if (id === req.usuario.sub) throw new ErrorHttp(400, 'No puedes eliminar tu propia cuenta');
    if (db.prepare('DELETE FROM usuarios WHERE id = ?').run(id).changes === 0) throw new ErrorHttp(404, 'Usuario no existe');
    res.status(204).end();
  }));

  app.use(noEncontrado);
  app.use(manejarErrores);
  return app;
}
module.exports = { crearApp, ROLES };
