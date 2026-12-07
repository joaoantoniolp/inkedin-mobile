// backend/routes/tatuadores.js
import express from "express";
import { query, queryOne, run } from "../utils/db-helpers.js";
import { UFS, idValido, textoOpcional, numeroOpcional } from "../utils/validacao.js";
import { autenticar, apenas, ehDono, negarAcesso } from "../middleware/auth.js";

const router = express.Router();

// ─── GET /api/tatuadores ──────────────────────────────────────────────────────
router.get("/", async (req, res) => {
  const { nome, estilo, cidade, estado, preco_max, avaliacao_min } = req.query;

  let sql = `
    SELECT
      pt.id,
      u.nome,
      pt.bio,
      pt.estudio,
      pt.cidade,
      pt.estado,
      pt.valor_minimo,
      pt.valor_maximo,
      pt.avaliacao_media,
      pt.instagram,
      pt.foto_perfil,
      GROUP_CONCAT(e.nome, ', ') AS estilos
    FROM perfis_tatuadores pt
    INNER JOIN usuarios u          ON u.id  = pt.usuario_id
    LEFT  JOIN tatuador_estilos te ON te.tatuador_id = pt.id
    LEFT  JOIN estilos e           ON e.id  = te.estilo_id
    WHERE 1=1
  `;

  const params = [];

  if (nome)          { sql += ` AND u.nome LIKE ?`;                  params.push(`%${nome}%`); }
  if (cidade)        { sql += ` AND LOWER(pt.cidade) LIKE LOWER(?)`; params.push(`%${cidade}%`); }
  if (estado)        { sql += ` AND LOWER(pt.estado) = LOWER(?)`;    params.push(estado); }
  if (preco_max)     { sql += ` AND pt.valor_minimo <= ?`;            params.push(Number(preco_max)); }
  if (avaliacao_min) { sql += ` AND pt.avaliacao_media >= ?`;         params.push(Number(avaliacao_min)); }

  sql += ` GROUP BY pt.id`;
  if (estilo) { sql += ` HAVING estilos LIKE ?`; params.push(`%${estilo}%`); }
  sql += ` ORDER BY pt.avaliacao_media DESC`;

  try {
    const tatuadores = await query(sql, params);
    const resultado  = tatuadores.map(t => ({
      ...t,
      estilos: t.estilos ? t.estilos.split(", ") : [],
    }));
    res.json({ success: true, data: resultado });
  } catch (err) {
    console.error("Erro na busca:", err);
    res.status(500).json({ success: false, message: "Erro ao buscar tatuadores." });
  }
});

// ─── GET /api/tatuadores/usuario/:usuario_id ──────────────────────────────────
// DEVE vir ANTES de /:id para não ser capturada como id genérico
// Só o próprio tatuador logado acessa o seu painel
router.get("/usuario/:usuario_id", autenticar, apenas("tatuador"), async (req, res) => {
  if (!ehDono(req, req.params.usuario_id)) return negarAcesso(res);
  const usuario_id = req.usuario.id;

  try {
    const tatuador = await queryOne(`
      SELECT pt.id, u.id AS usuario_id, u.nome, u.email, u.telefone,
             pt.bio, pt.estudio, pt.cidade, pt.estado,
             pt.valor_minimo, pt.valor_maximo, pt.avaliacao_media,
             pt.instagram, pt.foto_perfil,
             GROUP_CONCAT(e.nome, ', ') AS estilos
      FROM perfis_tatuadores pt
      INNER JOIN usuarios u          ON u.id  = pt.usuario_id
      LEFT  JOIN tatuador_estilos te ON te.tatuador_id = pt.id
      LEFT  JOIN estilos e           ON e.id  = te.estilo_id
      WHERE pt.usuario_id = ?
      GROUP BY pt.id
    `, [usuario_id]);

    if (!tatuador) {
      return res.json({ success: true, data: null });
    }

    const portfolio = await query(`
      SELECT p.id, p.titulo, p.descricao, p.imagem_url, p.criado_em, e.nome AS estilo
      FROM portfolio p
      LEFT JOIN estilos e ON e.id = p.estilo_id
      WHERE p.tatuador_id = ?
      ORDER BY p.criado_em DESC
    `, [tatuador.id]);

    res.json({
      success: true,
      data: {
        ...tatuador,
        estilos: tatuador.estilos ? tatuador.estilos.split(', ') : [],
        portfolio,
      },
    });
  } catch (err) {
    console.error('Erro ao buscar perfil do dashboard:', err);
    res.status(500).json({ success: false, message: 'Erro interno.' });
  }
});

// ─── PUT /api/tatuadores/usuario/:usuario_id ──────────────────────────────────
router.put("/usuario/:usuario_id", autenticar, apenas("tatuador"), async (req, res) => {
  if (!ehDono(req, req.params.usuario_id)) return negarAcesso(res);
  const usuario_id = req.usuario.id;

  // Validação das entradas
  const corpo        = req.body ?? {};
  const bio          = textoOpcional(corpo.bio, 500);
  const estudio      = textoOpcional(corpo.estudio, 100);
  const cidade       = textoOpcional(corpo.cidade, 100);
  const estadoTexto  = textoOpcional(corpo.estado, 2);
  const estado       = estadoTexto ? estadoTexto.toUpperCase() : null;
  const instagram    = textoOpcional(corpo.instagram, 60)?.replace(/^@/, "") ?? null;
  const valor_minimo = numeroOpcional(corpo.valor_minimo);
  const valor_maximo = numeroOpcional(corpo.valor_maximo);
  const estilos      = corpo.estilos;
  const telefone     = corpo.telefone === undefined
    ? undefined
    : (String(corpo.telefone ?? "").replace(/\D/g, "") || null);

  const erro =
    estado && !UFS.includes(estado)                     ? "Estado inválido. Use a sigla, ex.: GO." :
    Number.isNaN(valor_minimo) || Number.isNaN(valor_maximo) ? "Os preços devem ser números positivos." :
    valor_maximo > 0 && valor_minimo > valor_maximo     ? "O preço mínimo não pode ser maior que o máximo." :
    estilos !== undefined && (!Array.isArray(estilos) || estilos.length > 20 || estilos.some(e => typeof e !== "string"))
                                                        ? "Lista de estilos inválida." :
    telefone && (telefone.length < 10 || telefone.length > 13) ? "Telefone inválido. Use DDD + número." :
    instagram && !/^[A-Za-z0-9._]{1,30}$/.test(instagram)    ? "Usuário do Instagram inválido." :
    null;
  if (erro) return res.status(400).json({ success: false, message: erro });

  try {
    const existente = await queryOne(
      'SELECT id FROM perfis_tatuadores WHERE usuario_id = ?', [usuario_id]
    );

    let tatuadorId;

    if (existente) {
      await run(`
        UPDATE perfis_tatuadores
        SET bio=?, estudio=?, cidade=?, estado=?, valor_minimo=?, valor_maximo=?, instagram=?
        WHERE usuario_id=?
      `, [bio, estudio, cidade, estado, valor_minimo, valor_maximo, instagram, usuario_id]);
      tatuadorId = existente.id;
    } else {
      const result = await run(`
        INSERT INTO perfis_tatuadores (usuario_id, bio, estudio, cidade, estado, valor_minimo, valor_maximo, instagram)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
      `, [usuario_id, bio, estudio, cidade, estado, valor_minimo, valor_maximo, instagram]);
      tatuadorId = result.lastID;
    }

    // Só mexe no telefone se ele veio na requisição (o painel do site não envia)
    if (telefone !== undefined) {
      await run('UPDATE usuarios SET telefone = ? WHERE id = ?', [telefone, usuario_id]);
    }

    await run('DELETE FROM tatuador_estilos WHERE tatuador_id = ?', [tatuadorId]);

    if (estilos && estilos.length > 0) {
      for (const nomeEstilo of estilos) {
        const estiloRow = await queryOne('SELECT id FROM estilos WHERE nome = ?', [nomeEstilo]);
        if (estiloRow) {
          await run(
            'INSERT OR IGNORE INTO tatuador_estilos (tatuador_id, estilo_id) VALUES (?, ?)',
            [tatuadorId, estiloRow.id]
          );
        }
      }
    }

    res.json({ success: true });
  } catch (err) {
    console.error('Erro ao salvar perfil:', err);
    res.status(500).json({ success: false, message: 'Erro ao salvar perfil.' });
  }
});

// ─── GET /api/tatuadores/:id ──────────────────────────────────────────────────
// DEVE vir POR ÚLTIMO pois captura qualquer string como :id
router.get("/:id", async (req, res) => {
  const id = idValido(req.params.id);
  if (!id) return res.status(404).json({ success: false, message: "Tatuador não encontrado." });

  try {
    // O e-mail não é exposto no perfil público (LGPD: só o necessário para contato)
    const tatuador = await queryOne(`
      SELECT pt.id, u.nome, u.telefone, pt.bio, pt.estudio, pt.cidade, pt.estado,
             pt.valor_minimo, pt.valor_maximo, pt.avaliacao_media, pt.instagram,
             pt.foto_perfil, GROUP_CONCAT(e.nome, ', ') AS estilos
      FROM perfis_tatuadores pt
      INNER JOIN usuarios u          ON u.id  = pt.usuario_id
      LEFT  JOIN tatuador_estilos te ON te.tatuador_id = pt.id
      LEFT  JOIN estilos e           ON e.id  = te.estilo_id
      WHERE pt.id = ?
      GROUP BY pt.id
    `, [id]);

    if (!tatuador) {
      return res.status(404).json({ success: false, message: "Tatuador não encontrado." });
    }

    const portfolio = await query(`
      SELECT p.id, p.titulo, p.descricao, p.imagem_url, p.criado_em, e.nome AS estilo
      FROM portfolio p
      LEFT JOIN estilos e ON e.id = p.estilo_id
      WHERE p.tatuador_id = ?
      ORDER BY p.criado_em DESC
    `, [id]);

    const avaliacoes = await query(`
      SELECT a.nota, a.comentario, a.criado_em, u.nome AS cliente_nome
      FROM avaliacoes a
      INNER JOIN usuarios u ON u.id = a.cliente_id
      WHERE a.tatuador_id = ?
      ORDER BY a.criado_em DESC
      LIMIT 10
    `, [id]);

    res.json({
      success: true,
      data: {
        ...tatuador,
        estilos: tatuador.estilos ? tatuador.estilos.split(", ") : [],
        portfolio,
        avaliacoes,
      },
    });
  } catch (err) {
    console.error("Erro ao buscar perfil:", err);
    res.status(500).json({ success: false, message: "Erro interno." });
  }
});

export default router;