// Autenticação com JWT
import jwt    from 'jsonwebtoken';
import config from '../config.js';

export const gerarToken = (usuario) =>
  jwt.sign(
    { tipo: usuario.tipo },
    config.jwtSecret,
    { subject: String(usuario.id), expiresIn: config.jwtExpiraEm },
  );

// Exige o cabeçalho "Authorization: Bearer <token>" e coloca o usuário em req.usuario
export const autenticar = (req, res, next) => {
  const [esquema, token] = (req.headers.authorization || '').split(' ');
  if (esquema !== 'Bearer' || !token) {
    return res.status(401).json({ success: false, message: 'Faça login para continuar.' });
  }
  try {
    const payload = jwt.verify(token, config.jwtSecret);
    req.usuario = { id: Number(payload.sub), tipo: payload.tipo };
    next();
  } catch {
    return res.status(401).json({ success: false, message: 'Sessão expirada. Faça login novamente.' });
  }
};

// Libera a rota só para um tipo de conta ('cliente' ou 'tatuador')
export const apenas = (tipo) => (req, res, next) => {
  if (req.usuario?.tipo !== tipo) {
    return res.status(403).json({ success: false, message: 'Acesso não permitido para este tipo de conta.' });
  }
  next();
};

// Confere se o id enviado pelo app (na URL ou no corpo) é o do próprio usuário logado
export const ehDono = (req, id) => Number(id) === req.usuario.id;

export const negarAcesso = (res) =>
  res.status(403).json({ success: false, message: 'Você só pode alterar os seus próprios dados.' });
