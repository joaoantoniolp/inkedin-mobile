// Dados da própria conta (LGPD: o usuário pode ver e excluir os seus dados)
import express from 'express';
import fs      from 'fs';
import path    from 'path';
import { fileURLToPath } from 'url';
import { query, queryOne, run } from '../utils/db-helpers.js';
import { autenticar } from '../middleware/auth.js';

const router     = express.Router();
const uploadsDir = path.join(path.dirname(fileURLToPath(import.meta.url)), '..', 'uploads');

router.use(autenticar);

// GET /api/conta: dados do usuário logado (sem a senha)
router.get('/', async (req, res) => {
  try {
    const usuario = await queryOne(
      'SELECT id, nome, email, tipo, telefone, criado_em FROM usuarios WHERE id = ?', [req.usuario.id],
    );
    if (!usuario) return res.status(404).json({ success: false, message: 'Conta não encontrada.' });
    res.json({ success: true, data: usuario });
  } catch (err) {
    console.error('Erro ao buscar conta:', err);
    res.status(500).json({ success: false, message: 'Erro interno.' });
  }
});

// DELETE /api/conta: apaga a conta e tudo ligado a ela (perfil, portfólio, favoritos,
// avaliações, mensagens e as fotos enviadas)
router.delete('/', async (req, res) => {
  const id = req.usuario.id;
  try {
    const perfil = await queryOne('SELECT id, foto_perfil FROM perfis_tatuadores WHERE usuario_id = ?', [id]);
    const arquivos = [];
    if (perfil) {
      if (perfil.foto_perfil) arquivos.push(perfil.foto_perfil);
      const fotos = await query('SELECT imagem_url FROM portfolio WHERE tatuador_id = ?', [perfil.id]);
      arquivos.push(...fotos.map(f => f.imagem_url));
    }

    // mensagens não tem ON DELETE CASCADE, então sai antes
    await run('DELETE FROM mensagens WHERE remetente_id = ? OR destinatario_id = ?', [id, id]);
    const result = await run('DELETE FROM usuarios WHERE id = ?', [id]);
    if (result.changes === 0) return res.status(404).json({ success: false, message: 'Conta não encontrada.' });

    // Recalcula a média dos tatuadores que este cliente tinha avaliado
    await run(`
      UPDATE perfis_tatuadores
      SET avaliacao_media = COALESCE(
        (SELECT ROUND(AVG(nota), 1) FROM avaliacoes a WHERE a.tatuador_id = perfis_tatuadores.id), 0)
    `);

    for (const arquivo of arquivos) {
      fs.rm(path.join(uploadsDir, path.basename(arquivo)), { force: true }, () => {});
    }

    res.json({ success: true });
  } catch (err) {
    console.error('Erro ao excluir conta:', err);
    res.status(500).json({ success: false, message: 'Erro ao excluir a conta.' });
  }
});

export default router;
