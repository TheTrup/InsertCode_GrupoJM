'use strict';
const path = require('node:path');
const { abrirBase } = require('../shared/db');
const { crearApp } = require('./app');
const PUERTO = Number(process.env.AUTH_PORT || 8081);
const db = abrirBase(path.join(__dirname, '..', 'data', 'auth.db'));
crearApp(db).listen(PUERTO, '0.0.0.0', () => console.log(`[auth-service] escuchando en el puerto ${PUERTO}`));
