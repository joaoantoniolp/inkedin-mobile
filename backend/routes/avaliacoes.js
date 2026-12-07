// backend/routes/avaliacoes.js
// Avaliações: só clientes logados avaliam, e sempre em nome próprio.
import express from 'express';
import { queryOne, run } from '../utils/db-helpers.js';
import { idValido } from '../utils/validacao.js';
import { autenticar, apenas, ehDono, negarAcesso } from '../middleware/auth.js';

const router = express.Router();

router.use(autenticar, apenas('cliente'));

// ─── POST /api/avaliacoes ─────────────────────────────────────────────────────
// Cria a avaliação de um cliente para um tatuador. Se o cliente já avaliou,
// atualiza a anterior (a tabela tem UNIQUE(cliente_id, tatuador_id)).
router.post('/', async (req, res) => {
  const { cliente_id, tatuador_id, nota, comentario } = req.body ?? {};
  const tatuadorId = idValido(tatuador_id);

  if (!idValido(cliente_id) || !tatuadorId || nota === undefined) {
    return res.status(400).json({ success: false, message: 'Dados incompletos.' });
  }
  if (!ehDono(req, cliente_id)) return negarAcesso(res);

  const notaNum = Number(nota);
  if (!Number.isInteger(notaNum) || notaNum < 1 || notaNum > 5) {
    return res.status(400).json({ success: false, message: 'A nota deve ser de 1 a 5.' });
  }

  try {
    const tatuador = await queryOne('SELECT id FROM perfis_tatuadores WHERE id = ?', [tatuadorId]);
    if (!tatuador) {
      return res.status(404).json({ success: false, message: 'Tatuador não encontrado.' });
    }

    const texto = typeof comentario === 'string' ? comentario.trim().slice(0, 300) : '';

    await run(
      `INSERT INTO avaliacoes (cliente_id, tatuador_id, nota, comentario)
       VALUES (?, ?, ?, ?)
       ON CONFLICT(cliente_id, tatuador_id)
       DO UPDATE SET nota = excluded.nota,
                     comentario = excluded.comentario,
                     criado_em = CURRENT_TIMESTAMP`,
      [req.usuario.id, tatuadorId, notaNum, texto || null],
    );

    // Recalcula a média do tatuador
    const media = await queryOne(
      'SELECT AVG(nota) AS media FROM avaliacoes WHERE tatuador_id = ?',
      [tatuadorId],
    );
    const arredondada = Math.round(media.media * 10) / 10;

    await run(
      'UPDATE perfis_tatuadores SET avaliacao_media = ? WHERE id = ?',
      [arredondada, tatuadorId],
    );

    res.json({ success: true, avaliacao_media: arredondada });
  } catch (err) {
    console.error('Erro ao salvar avaliação:', err);
    res.status(500).json({ success: false, message: 'Erro ao salvar avaliação.' });
  }
});

// ─── GET /api/avaliacoes/minha/:cliente_id/:tatuador_id ──────────────────────
// Devolve a avaliação que o cliente já fez (ou null), para preencher o formulário
router.get('/minha/:cliente_id/:tatuador_id', async (req, res) => {
  const { cliente_id, tatuador_id } = req.params;
  if (!ehDono(req, cliente_id)) return negarAcesso(res);

  try {
    const avaliacao = await queryOne(
      'SELECT nota, comentario FROM avaliacoes WHERE cliente_id = ? AND tatuador_id = ?',
      [req.usuario.id, idValido(tatuador_id)],
    );
    res.json({ success: true, data: avaliacao || null });
  } catch (err) {
    console.error('Erro ao buscar avaliação:', err);
    res.status(500).json({ success: false, message: 'Erro interno.' });
  }
});

export default router;
