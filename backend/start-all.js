'use strict';
// Levanta los 3 microservicios (cada uno en su puerto y con su base de datos).
require('./auth-service/index');
require('./catalogo-service/index');
require('./pedidos-service/index');
