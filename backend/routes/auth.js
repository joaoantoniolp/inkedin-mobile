// Cadastro e login. Mantém o formato antigo de resposta ({ sucesso, ... }) que o app já usa.
import express from 'express';
import { queryOne, run } from '../utils/db-helpers.js';
import { gerarHash, conferirSenha } from '../utils/senha.js';
import { EMAIL_REGEX } from '../utils/validacao.js';
import { gerarToken } from '../middleware/auth.js';

const router = express.Router();

router.post('/cadastro', async (req, res) => {
  const nome  = typeof req.body?.nome  === 'string' ? req.body.nome.trim()  : '';
  const email = typeof req.body?.email === 'string' ? req.body.email.trim().toLowerCase() : '';
  const senha = typeof req.body?.senha === 'string' ? req.body.senha : '';
  const tipo  = req.body?.tipo;

  if (!nome || !email || !senha || !tipo)
    return res.status(400).json({ erro: 'Todos os campos são obrigatórios.' });
  if (nome.length > 100)
    return res.status(400).json({ erro: 'Nome muito longo (máximo 100 caracteres).' });
  if (!EMAIL_REGEX.test(email) || email.length > 150)
    return res.status(400).json({ erro: 'E-mail inválido.' });
  if (senha.length < 6 || senha.length > 72)
    return res.status(400).json({ erro: 'A senha deve ter entre 6 e 72 caracteres.' });
  if (tipo !== 'cliente' && tipo !== 'tatuador')
    return res.status(400).json({ erro: "Tipo deve ser 'cliente' ou 'tatuador'." });

  try {
    const existente = await queryOne('SELECT id FROM usuarios WHERE LOWER(email) = ?', [email]);
    if (existente) return res.status(409).json({ erro: 'Este e-mail já está cadastrado.' });

    const hash = await gerarHash(senha);
    const result = await run(
      'INSERT INTO usuarios (nome, email, senha, tipo) VALUES (?, ?, ?, ?)',
      [nome, email, hash, tipo],
    );
    res.status(201).json({ sucesso: true, id: result.lastID });
  } catch (err) {
    console.error('Erro ao cadastrar:', err);
    res.status(500).json({ erro: 'Erro ao cadastrar.' });
  }
});

router.post('/login', async (req, res) => {
  const email = typeof req.body?.email === 'string' ? req.body.email.trim().toLowerCase() : '';
  const senha = typeof req.body?.senha === 'string' ? req.body.senha : '';
  const falha = { sucesso: false, mensagem: 'Email ou senha incorretos.' };

  if (!email || !senha) return res.json(falha);

  try {
    const usuario = await queryOne(
      'SELECT id, nome, email, senha, tipo, telefone FROM usuarios WHERE LOWER(email) = ?', [email],
    );
    if (!usuario || !(await conferirSenha(senha, usuario.senha))) return res.json(falha);

    // Nunca devolve a senha (nem o hash) para o app
    const { senha: _omitida, ...publico } = usuario;
    res.json({ sucesso: true, usuario: publico, token: gerarToken(usuario) });
  } catch (err) {
    console.error('Erro no login:', err);
    res.status(500).json({ erro: 'Erro ao fazer login.' });
  }
});

export default router;
