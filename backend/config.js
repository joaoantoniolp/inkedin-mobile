// Configuração lida das variáveis de ambiente (arquivo .env, que não vai para o Git).
// Veja .env.example para a lista completa.
import fs   from 'fs';
import path from 'path';
import crypto from 'crypto';
import { fileURLToPath } from 'url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));

// Node 20.12+ lê o .env sozinho, sem precisar do pacote dotenv
const envPath = path.join(__dirname, '.env');
if (fs.existsSync(envPath)) process.loadEnvFile(envPath);

const producao = process.env.NODE_ENV === 'production';

let jwtSecret = process.env.JWT_SECRET;
if (!jwtSecret) {
  if (producao) {
    console.error('❌ JWT_SECRET não definido. Configure o .env antes de subir em produção.');
    process.exit(1);
  }
  // Em desenvolvimento gera um segredo temporário: os tokens deixam de valer ao reiniciar
  jwtSecret = crypto.randomBytes(32).toString('hex');
  console.warn('⚠️  JWT_SECRET não definido no .env. Usando um segredo temporário (só para desenvolvimento).');
}

export default {
  producao,
  port:         Number(process.env.PORT) || 3000,
  jwtSecret,
  jwtExpiraEm:  process.env.JWT_EXPIRES_IN || '7d',
  bcryptRounds: Number(process.env.BCRYPT_ROUNDS) || 10,
  // Lista separada por vírgula. Vazio = libera qualquer origem (apps mobile não usam CORS)
  corsOrigins:  (process.env.CORS_ORIGIN || '').split(',').map(s => s.trim()).filter(Boolean),
  dbPath:       process.env.DB_PATH || path.join(__dirname, 'database.db'),
};
