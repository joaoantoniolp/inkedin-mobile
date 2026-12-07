// Remoção de fotos da pasta uploads/.
// As fotos usadas pelos dados de demonstração (seed/database.db) ficam versionadas no Git
// e nunca são apagadas: assim o "npm run reset-db" sempre volta com todas as imagens.
import fs      from 'fs';
import path    from 'path';
import sqlite3 from 'sqlite3';
import { fileURLToPath } from 'url';

const __dirname  = path.dirname(fileURLToPath(import.meta.url));
export const uploadsDir = path.join(__dirname, '..', 'uploads');
const seedPath   = path.join(__dirname, '..', 'seed', 'database.db');

// Lê uma vez, ao subir, os nomes das fotos referenciadas pelo seed
const fotosDoSeed = new Promise((resolve) => {
  if (!fs.existsSync(seedPath)) return resolve(new Set());
  const seed = new sqlite3.Database(seedPath, sqlite3.OPEN_READONLY, (err) => {
    if (err) return resolve(new Set());
    seed.all(
      `SELECT imagem_url AS nome FROM portfolio
       UNION SELECT foto_perfil FROM perfis_tatuadores WHERE foto_perfil IS NOT NULL`,
      (e, linhas) => {
        seed.close();
        resolve(new Set(e ? [] : linhas.map(l => l.nome)));
      },
    );
  });
});

// Apaga um arquivo de uploads/ sem derrubar a requisição se ele não existir
export const apagarArquivo = async (nome) => {
  if (!nome) return;
  const arquivo = path.basename(nome);
  if ((await fotosDoSeed).has(arquivo)) return;
  fs.rm(path.join(uploadsDir, arquivo), { force: true }, () => {});
};
