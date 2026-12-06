// Volta o banco para os dados de demonstração (seed/database.db).
// Uso: npm run reset-db  (com o servidor parado)
import fs   from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
fs.copyFileSync(path.join(__dirname, 'seed', 'database.db'), path.join(__dirname, 'database.db'));
console.log('🔄 Banco restaurado com os dados de demonstração.');
