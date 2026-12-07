import express  from 'express';
import multer   from 'multer';
import path     from 'path';
import fs       from 'fs';
import crypto   from 'crypto';
import { fileURLToPath } from 'url';
import { queryOne, run } from '../utils/db-helpers.js';
import { idValido, textoOpcional } from '../utils/validacao.js';
import { autenticar, apenas, ehDono, negarAcesso } from '../middleware/auth.js';

const router    = express.Router();
const __dirname = path.dirname(fileURLToPath(import.meta.url));

const uploadsDir = path.join(__dirname, '..', 'uploads');
const EXTENSOES  = { 'image/jpeg': '.jpg', 'image/png': '.png', 'image/webp': '.webp' };

// Apaga um arquivo de uploads/ sem derrubar a requisição se ele não existir
const apagarArquivo = (nome) => {
  if (nome) fs.rm(path.join(uploadsDir, path.basename(nome)), { force: true }, () => {});
};

// Configuração do Multer (upload de imagens)
const storage = multer.diskStorage({
  destination: (req, file, cb) => {
    cb(null, uploadsDir);
  },
  filename: (req, file, cb) => {
    // Nome gerado pelo servidor (nunca usa o nome enviado pelo app)
    const ext = EXTENSOES[file.mimetype] || '.jpg';
    cb(null, `${Date.now()}-${crypto.randomBytes(6).toString('hex')}${ext}`);
  },
});

const upload = multer({
  storage,
  limits: { fileSize: 5 * 1024 * 1024 }, // 5MB
  fileFilter: (req, file, cb) => {
    if (EXTENSOES[file.mimetype]) {
      cb(null, true);
    } else {
      const erro = new Error('Formato não permitido. Use JPG, PNG ou WEBP.');
      erro.status = 400;
      cb(erro);
    }
  },
});

// Todas as rotas de portfólio são do tatuador logado.
// A autenticação vem ANTES do multer: sem token, o arquivo nem chega a ser salvo.
router.use(autenticar, apenas('tatuador'));

// Faz upload de uma foto para o portfólio do tatuador
router.post('/', upload.single('imagem'), async (req, res) => {
  const { usuario_id, estilo } = req.body ?? {};
  const titulo    = textoOpcional(req.body?.titulo, 100);
  const descricao = textoOpcional(req.body?.descricao, 500);

  if (!req.file) {
    return res.status(400).json({ success: false, message: 'Nenhuma imagem enviada.' });
  }
  if (!ehDono(req, usuario_id)) {
    apagarArquivo(req.file.filename);
    return negarAcesso(res);
  }

  try {
    // Busca o perfil do tatuador pelo usuario_id
    const perfil = await queryOne(
      'SELECT id FROM perfis_tatuadores WHERE usuario_id = ?', [req.usuario.id]
    );

    if (!perfil) {
      apagarArquivo(req.file.filename);
      return res.status(404).json({ success: false, message: 'Perfil de tatuador não encontrado.' });
    }

    // Busca o id do estilo pelo nome
    let estiloId = null;
    if (estilo) {
      const estiloRow = await queryOne('SELECT id FROM estilos WHERE nome = ?', [estilo]);
      estiloId = estiloRow?.id || null;
    }

    // Insere no banco
    const result = await run(
      `INSERT INTO portfolio (tatuador_id, titulo, descricao, imagem_url, estilo_id)
       VALUES (?, ?, ?, ?, ?)`,
      [perfil.id, titulo || null, descricao || null, req.file.filename, estiloId]
    );

    res.json({
      success: true,
      data: {
        id:         result.lastID,
        titulo:     titulo     || '',
        descricao:  descricao  || '',
        imagem_url: req.file.filename,
        estilo:     estilo     || '',
        criado_em:  new Date().toISOString(),
      },
    });
  } catch (err) {
    apagarArquivo(req.file.filename);
    console.error('Erro no upload:', err);
    res.status(500).json({ success: false, message: 'Erro ao salvar no banco.' });
  }
});

// Troca a foto de perfil do tatuador (usada pelo painel do app mobile)
router.post('/foto-perfil', upload.single('imagem'), async (req, res) => {
  if (!req.file) {
    return res.status(400).json({ success: false, message: 'Nenhuma imagem enviada.' });
  }
  if (!ehDono(req, req.body?.usuario_id)) {
    apagarArquivo(req.file.filename);
    return negarAcesso(res);
  }

  try {
    const anterior = await queryOne(
      'SELECT foto_perfil FROM perfis_tatuadores WHERE usuario_id = ?', [req.usuario.id]
    );
    const result = await run(
      'UPDATE perfis_tatuadores SET foto_perfil = ? WHERE usuario_id = ?',
      [req.file.filename, req.usuario.id]
    );

    if (result.changes === 0) {
      apagarArquivo(req.file.filename);
      return res.status(404).json({ success: false, message: 'Perfil de tatuador não encontrado. Salve o perfil antes de enviar a foto.' });
    }

    apagarArquivo(anterior?.foto_perfil); // a foto antiga não fica ocupando espaço
    res.json({ success: true, data: { foto_perfil: req.file.filename } });
  } catch (err) {
    console.error('Erro ao salvar foto de perfil:', err);
    res.status(500).json({ success: false, message: 'Erro ao salvar a foto.' });
  }
});

// Exclui uma foto do portfólio. Só o dono da foto pode excluir.
router.delete('/:id', async (req, res) => {
  const id = idValido(req.params.id);
  if (!id) return res.status(404).json({ success: false, message: 'Foto não encontrada.' });

  try {
    const foto = await queryOne(`
      SELECT p.id, p.imagem_url, pt.usuario_id
      FROM portfolio p
      INNER JOIN perfis_tatuadores pt ON pt.id = p.tatuador_id
      WHERE p.id = ?
    `, [id]);

    if (!foto) return res.status(404).json({ success: false, message: 'Foto não encontrada.' });
    if (!ehDono(req, foto.usuario_id)) return negarAcesso(res);

    await run('DELETE FROM portfolio WHERE id = ?', [id]);
    apagarArquivo(foto.imagem_url);
    res.json({ success: true });
  } catch (err) {
    console.error('Erro ao excluir:', err);
    res.status(500).json({ success: false, message: 'Erro ao excluir.' });
  }
});

export default router;