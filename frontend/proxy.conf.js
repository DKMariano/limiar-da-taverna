/**
 * Encaminha para o Spring Boot (porta 8080) tudo o que o front chamar em /api.
 * Para o navegador, front e API ficam no mesmo endereço (localhost:4200),
 * por isso não há erro de CORS (RNF16) e o back não precisa liberar origens.
 */
const PROXY_CONFIG = [
  {
    context: ['/api'],
    target: 'http://localhost:8080/',
    secure: false,
    logLevel: 'debug',
  },
];

module.exports = PROXY_CONFIG;
