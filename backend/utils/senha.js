// Hash de senha com bcrypt. A senha em texto puro nunca é salva no banco.
import bcrypt from 'bcryptjs';
import config from '../config.js';

export const gerarHash = (senha) => bcrypt.hash(senha, config.bcryptRounds);

export const conferirSenha = (senha, hash) => bcrypt.compare(senha, hash);

// Hashes do bcrypt começam com $2a$, $2b$ ou $2y$
export const ehHash = (valor) => typeof valor === 'string' && /^\$2[aby]\$\d{2}\$/.test(valor);
