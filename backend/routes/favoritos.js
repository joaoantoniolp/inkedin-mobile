// Favoritos do cliente. Todas as rotas exigem login de cliente, e cada cliente só mexe nos próprios.
import express from 'express';
import { query, queryOne, run } from '../utils/db-helpers.js';
import { idValido } from '../utils/validacao.js';
import { autenticar, apenas, ehDono, negarAcesso } from '../middleware/auth.js';

const router = express.Router();

router.use(autenticar, apenas('cliente'));

// Verifica se um tatuador já está nos favoritos
// (declarada antes de /:cliente_id para não ser capturada por ela)
router.get('/check/:cliente_id/:tatuador_id', async (req, res) => {
  const { cliente_id, tatuador_id } = req.params;
  if (!ehDono(req, cliente_id)) return negarAcesso(res);

  try {
    const fav = await queryOne(
      'SELECT id FROM favoritos WHERE cliente_id = ? AND tatuador_id = ?',
      [req.usuario.id, idValido(tatuador_id)],
    );
    res.json({ success: true, favoritado: !!fav });
  } catch (err) {
    res.status(500).json({ success: false, message: 'Erro ao verificar favorito.' });
  }
});

// Lista todos os tatuadores favoritados por um cliente
router.get('/:cliente_id', async (req, res) => {
  if (!ehDono(req, req.params.cliente_id)) return negarAcesso(res);

  try {
    const favoritos = await query(`
      SELECT
        pt.id,
        u.nome,
        pt.bio,
        pt.cidade,
        pt.estado,
        pt.valor_minimo,
        pt.valor_maximo,
        pt.avaliacao_media,
        pt.foto_perfil,
        GROUP_CONCAT(e.nome, ', ') AS estilos
      FROM favoritos f
      INNER JOIN perfis_tatuadores pt ON pt.id = f.tatuador_id
      INNER JOIN usuarios u           ON u.id  = pt.usuario_id
      LEFT  JOIN tatuador_estilos te  ON te.tatuador_id = pt.id
      LEFT  JOIN estilos e            ON e.id  = te.estilo_id
      WHERE f.cliente_id = ?
      GROUP BY pt.id
      ORDER BY f.criado_em DESC
    `, [req.usuario.id]);

    const resultado = favoritos.map(t => ({
      ...t,
      estilos: t.estilos ? t.estilos.split(', ') : [],
    }));

    res.json({ success: true, data: resultado });
  } catch (err) {
    console.error('Erro ao buscar favoritos:', err);
    res.status(500).json({ success: false, message: 'Erro ao buscar favoritos.' });
  }
});

// Lê e valida o corpo { cliente_id, tatuador_id } de POST e DELETE
const lerCorpo = (req, res) => {
  const tatuadorId = idValido(req.body?.tatuador_id);
  if (!idValido(req.body?.cliente_id) || !tatuadorId) {
    res.status(400).json({ success: false, message: 'Dados incompletos.' });
    return null;
  }
  if (!ehDono(req, req.body.cliente_id)) {
    negarAcesso(res);
    return null;
  }
  return tatuadorId;
};

// Adiciona um tatuador aos favoritos
router.post('/', async (req, res) => {
  const tatuadorId = lerCorpo(req, res);
  if (!tatuadorId) return;

  try {
    const tatuador = await queryOne('SELECT id FROM perfis_tatuadores WHERE id = ?', [tatuadorId]);
    if (!tatuador) return res.status(404).json({ success: false, message: 'Tatuador não encontrado.' });

    await run(
      'INSERT OR IGNORE INTO favoritos (cliente_id, tatuador_id) VALUES (?, ?)',
      [req.usuario.id, tatuadorId],
    );
    res.json({ success: true });
  } catch (err) {
    console.error('Erro ao favoritar:', err);
    res.status(500).json({ success: false, message: 'Erro ao favoritar.' });
  }
});

// Remove um tatuador dos favoritos
router.delete('/', async (req, res) => {
  const tatuadorId = lerCorpo(req, res);
  if (!tatuadorId) return;

  try {
    await run(
      'DELETE FROM favoritos WHERE cliente_id = ? AND tatuador_id = ?',
      [req.usuario.id, tatuadorId],
    );
    res.json({ success: true });
  } catch (err) {
    console.error('Erro ao desfavoritar:', err);
    res.status(500).json({ success: false, message: 'Erro ao desfavoritar.' });
  }
});

export default router;
