'use strict';
const path = require('node:path');
const { abrirBase } = require('../shared/db');
const { crearApp } = require('./app');
const PUERTO = Number(process.env.PEDIDOS_PORT || 8083);
const db = abrirBase(path.join(__dirname, '..', 'data', 'pedidos.db'));
crearApp(db).listen(PUERTO, '0.0.0.0', () => console.log(`[pedidos-service] escuchando en el puerto ${PUERTO}`));
