'use strict';
const { verificarToken } = require('./token');

class ErrorHttp extends Error {
  constructor(estado, mensaje) { super(mensaje); this.estado = estado; }
}

// Exige un token válido y deja el usuario en req.usuario.
function autenticar(req, _res, next) {
  const cab = req.headers.authorization || '';
  const usuario = verificarToken(cab.startsWith('Bearer ') ? cab.slice(7) : '');
  if (!usuario) return next(new ErrorHttp(401, 'Sesión no válida o expirada'));
  req.usuario = usuario;
  next();
}

// Control de acceso por roles.
const exigirRol = (...roles) => (req, _res, next) =>
  roles.includes(req.usuario.rol) ? next() : next(new ErrorHttp(403, 'Tu rol no tiene permiso para esta acción'));

const asincrono = (fn) => (req, res, next) => Promise.resolve(fn(req, res, next)).catch(next);

function manejarErrores(err, _req, res, _next) {
  if (err instanceof ErrorHttp) return res.status(err.estado).json({ error: err.message });
  if (err instanceof SyntaxError) return res.status(400).json({ error: 'JSON inválido' });
  console.error(err);
  res.status(500).json({ error: 'Error interno del servidor' });
}
const noEncontrado = (_req, res) => res.status(404).json({ error: 'Ruta no encontrada' });

module.exports = { ErrorHttp, autenticar, exigirRol, asincrono, manejarErrores, noEncontrado };
