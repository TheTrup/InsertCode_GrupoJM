'use strict';
// Token firmado (HMAC-SHA256) que emite auth-service y validan los otros servicios.
const crypto = require('node:crypto');

const SECRETO = process.env.INSERTCODE_SECRET || 'insertcode-secreto-academico-dsy1105';
const DURACION_MS = 1000 * 60 * 60 * 8; // 8 horas
const b64 = (obj) => Buffer.from(JSON.stringify(obj)).toString('base64url');
const firmar = (datos) => crypto.createHmac('sha256', SECRETO).update(datos).digest('base64url');

function crearToken(usuario) {
  const datos = b64({ sub: usuario.id, correo: usuario.correo, rol: usuario.rol, exp: Date.now() + DURACION_MS });
  return `${datos}.${firmar(datos)}`;
}

// Devuelve el contenido del token o null si es inválido o expiró.
function verificarToken(token) {
  if (typeof token !== 'string' || !token.includes('.')) return null;
  const [datos, firma] = token.split('.');
  const a = Buffer.from(firma || '');
  const b = Buffer.from(firmar(datos));
  if (a.length !== b.length || !crypto.timingSafeEqual(a, b)) return null;
  try {
    const contenido = JSON.parse(Buffer.from(datos, 'base64url').toString('utf8'));
    return contenido.exp > Date.now() ? contenido : null;
  } catch { return null; }
}
module.exports = { crearToken, verificarToken };
