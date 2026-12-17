'use strict';
// Apertura de la base SQLite de cada microservicio (módulo nativo node:sqlite, sin dependencias).
const { DatabaseSync } = require('node:sqlite');
const fs = require('node:fs');
const path = require('node:path');

function abrirBase(archivo) {
  if (archivo !== ':memory:') fs.mkdirSync(path.dirname(archivo), { recursive: true });
  const db = new DatabaseSync(archivo);
  db.exec('PRAGMA journal_mode = WAL;');
  return db;
}
module.exports = { abrirBase };
