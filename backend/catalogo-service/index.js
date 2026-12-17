'use strict';
const path = require('node:path');
const { abrirBase } = require('../shared/db');
const { crearApp } = require('./app');
const PUERTO = Number(process.env.CATALOGO_PORT || 8082);
const db = abrirBase(path.join(__dirname, '..', 'data', 'catalogo.db'));
crearApp(db).listen(PUERTO, '0.0.0.0', () => console.log(`[catalogo-service] escuchando en el puerto ${PUERTO}`));
