// Monta a aplicação Express (sem abrir a porta). Separado do server.js para os testes.
import express from 'express';
import cors    from 'cors';
import path    from 'path';
import fs      from 'fs';
import multer  from 'multer';
import { fileURLToPath } from 'url';
import config  from './config.js';

import authRoutes       from './routes/auth.js';
import contaRoutes      from './routes/conta.js';
import tatuadoresRoutes from './routes/tatuadores.js';
import portfolioRoutes  from './routes/portfolio.js';
import favoritosRoutes  from './routes/favoritos.js';
import avaliacoesRoutes from './routes/avaliacoes.js';

const __dirname  = path.dirname(fileURLToPath(import.meta.url));
const uploadsDir = path.join(__dirname, 'uploads');
if (!fs.existsSync(uploadsDir)) { fs.mkdirSync(uploadsDir); console.log('📁 Pasta uploads criada.'); }

const app = express();

app.disable('x-powered-by');
app.use(cors(config.corsOrigins.length ? { origin: config.corsOrigins } : undefined));
app.use(express.json({ limit: '100kb' }));
app.use('/uploads', express.static(uploadsDir));

app.get('/', (req, res) => res.json({ mensagem: 'API InkedIn funcionando ✅' }));

app.use('/',               authRoutes);
app.use('/api/conta',      contaRoutes);
app.use('/api/tatuadores', tatuadoresRoutes);
app.use('/api/portfolio',  portfolioRoutes);
app.use('/api/favoritos',  favoritosRoutes);
app.use('/api/avaliacoes', avaliacoesRoutes);

app.use((req, res) => res.status(404).json({ success: false, message: 'Rota não encontrada.' }));

// Erros que escapam das rotas (JSON malformado, upload grande demais, formato de imagem...)
// eslint-disable-next-line no-unused-vars
app.use((err, req, res, next) => {
  if (err instanceof multer.MulterError) {
    const message = err.code === 'LIMIT_FILE_SIZE' ? 'Imagem muito grande. O máximo é 5 MB.' : 'Upload inválido.';
    return res.status(400).json({ success: false, message });
  }
  if (err.type === 'entity.parse.failed') {
    return res.status(400).json({ success: false, message: 'JSON inválido.' });
  }
  if (err.status === 400) {
    return res.status(400).json({ success: false, message: err.message });
  }
  console.error('Erro não tratado:', err);
  res.status(500).json({ success: false, message: 'Erro interno.' });
});

export default app;
