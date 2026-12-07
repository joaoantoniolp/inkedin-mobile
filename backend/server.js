import config from './config.js';
import { bancoPronto } from './db.js';
import app from './app.js';

// Só aceita requisições depois que o banco está pronto (tabelas e senhas migradas)
await bancoPronto;

// 0.0.0.0 = aceita conexões de qualquer interface (emulador via 10.0.2.2, celular na mesma rede)
app.listen(config.port, '0.0.0.0', () =>
  console.log(`🚀 Servidor rodando na porta ${config.port} (${config.producao ? 'produção' : 'desenvolvimento'})`));
