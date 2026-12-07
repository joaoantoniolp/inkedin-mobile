// Testes da API com o runner nativo do Node (npm test).
// Usam uma cópia temporária do banco de demonstração; o database.db de trabalho não é tocado.
import { test, before, after } from 'node:test';
import assert from 'node:assert/strict';
import fs   from 'fs';
import os   from 'os';
import path from 'path';

const pastaTmp = fs.mkdtempSync(path.join(os.tmpdir(), 'inkedin-'));
process.env.DB_PATH    = path.join(pastaTmp, 'test.db');
process.env.JWT_SECRET = 'segredo-de-teste';
process.env.BCRYPT_ROUNDS = '4';

const { bancoPronto, default: db } = await import('../db.js');
const { default: app } = await import('../app.js');

let servidor, base;

before(async () => {
  await bancoPronto;
  servidor = app.listen(0);
  base = `http://127.0.0.1:${servidor.address().port}`;
});

after(() => {
  servidor.close();
  db.close();
  fs.rmSync(pastaTmp, { recursive: true, force: true });
});

const api = async (metodo, rota, { corpo, token } = {}) => {
  const headers = { 'Content-Type': 'application/json' };
  if (token) headers.Authorization = `Bearer ${token}`;
  const r = await fetch(base + rota, { method: metodo, headers, body: corpo && JSON.stringify(corpo) });
  return { status: r.status, json: await r.json() };
};

const login = async (email, senha = '123456') => (await api('POST', '/login', { corpo: { email, senha } })).json;

test('senhas do banco foram convertidas para hash', async () => {
  const linhas = await new Promise((ok, falha) =>
    db.all('SELECT senha FROM usuarios', (e, r) => (e ? falha(e) : ok(r))));
  assert.ok(linhas.length > 0);
  for (const { senha } of linhas) assert.match(senha, /^\$2[aby]\$/);
});

test('login devolve token e não devolve a senha', async () => {
  const r = await login('cliente@test.com');
  assert.equal(r.sucesso, true);
  assert.ok(r.token);
  assert.equal(r.usuario.senha, undefined);
});

test('login com senha errada falha', async () => {
  const r = await login('cliente@test.com', 'errada');
  assert.equal(r.sucesso, false);
  assert.equal(r.token, undefined);
});

test('cadastro valida e-mail, senha e duplicidade', async () => {
  let r = await api('POST', '/cadastro', { corpo: { nome: 'X', email: 'invalido', senha: '123456', tipo: 'cliente' } });
  assert.equal(r.status, 400);
  r = await api('POST', '/cadastro', { corpo: { nome: 'X', email: 'novo@teste.com', senha: '123', tipo: 'cliente' } });
  assert.equal(r.status, 400);
  r = await api('POST', '/cadastro', { corpo: { nome: 'Novo', email: 'novo@teste.com', senha: '123456', tipo: 'cliente' } });
  assert.equal(r.status, 201);
  r = await api('POST', '/cadastro', { corpo: { nome: 'Novo', email: 'NOVO@teste.com', senha: '123456', tipo: 'cliente' } });
  assert.equal(r.status, 409);
  assert.equal((await login('novo@teste.com')).sucesso, true);
});

test('busca e perfil público funcionam sem login e sem expor e-mail', async () => {
  const busca = await api('GET', '/api/tatuadores');
  assert.equal(busca.status, 200);
  assert.ok(busca.json.data.length > 0);
  const perfil = await api('GET', `/api/tatuadores/${busca.json.data[0].id}`);
  assert.equal(perfil.status, 200);
  assert.equal(perfil.json.data.email, undefined);
});

test('rotas protegidas exigem token', async () => {
  assert.equal((await api('GET', '/api/favoritos/6')).status, 401);
  assert.equal((await api('GET', '/api/favoritos/6', { token: 'token-falso' })).status, 401);
  assert.equal((await api('PUT', '/api/tatuadores/usuario/1', { corpo: {} })).status, 401);
  assert.equal((await api('DELETE', '/api/portfolio/1')).status, 401);
  assert.equal((await api('POST', '/api/avaliacoes', { corpo: {} })).status, 401);
});

test('cliente só acessa os próprios favoritos', async () => {
  const { token, usuario } = await login('cliente@test.com');
  assert.equal((await api('GET', `/api/favoritos/${usuario.id}`, { token })).status, 200);
  assert.equal((await api('GET', `/api/favoritos/${usuario.id + 1}`, { token })).status, 403);
  const r = await api('POST', '/api/favoritos', { token, corpo: { cliente_id: usuario.id, tatuador_id: 1 } });
  assert.equal(r.status, 200);
  const check = await api('GET', `/api/favoritos/check/${usuario.id}/1`, { token });
  assert.equal(check.json.favoritado, true);
});

test('tatuador não edita perfil de outro e valida os campos', async () => {
  const { token, usuario } = await login('joao@ink.com');
  const outro = await api('PUT', `/api/tatuadores/usuario/${usuario.id + 1}`, { token, corpo: {} });
  assert.equal(outro.status, 403);
  const invalido = await api('PUT', `/api/tatuadores/usuario/${usuario.id}`, {
    token, corpo: { estado: 'XX', valor_minimo: 100, valor_maximo: 50 },
  });
  assert.equal(invalido.status, 400);
  const ok = await api('PUT', `/api/tatuadores/usuario/${usuario.id}`, {
    token,
    corpo: { bio: 'Bio', estudio: 'Estúdio', cidade: 'Goiânia', estado: 'go',
             valor_minimo: 100, valor_maximo: 500, instagram: '@joao.ink',
             telefone: '(62) 99999-0000', estilos: ['Realismo'] },
  });
  assert.equal(ok.status, 200);
});

test('tatuador não avalia e cliente avalia em nome próprio', async () => {
  const tatuador = await login('joao@ink.com');
  assert.equal((await api('POST', '/api/avaliacoes', {
    token: tatuador.token, corpo: { cliente_id: tatuador.usuario.id, tatuador_id: 2, nota: 5 },
  })).status, 403);

  const cliente = await login('cliente@test.com');
  assert.equal((await api('POST', '/api/avaliacoes', {
    token: cliente.token, corpo: { cliente_id: cliente.usuario.id + 1, tatuador_id: 2, nota: 5 },
  })).status, 403);
  const ok = await api('POST', '/api/avaliacoes', {
    token: cliente.token, corpo: { cliente_id: cliente.usuario.id, tatuador_id: 2, nota: 4, comentario: 'Ótimo' },
  });
  assert.equal(ok.status, 200);
});

test('tatuador não exclui foto do portfólio de outro', async () => {
  const foto = await new Promise((ok, falha) => db.get(`
    SELECT p.id, pt.usuario_id FROM portfolio p
    INNER JOIN perfis_tatuadores pt ON pt.id = p.tatuador_id LIMIT 1`, (e, r) => (e ? falha(e) : ok(r))));
  if (!foto) return;
  const outro = await new Promise((ok, falha) => db.get(
    "SELECT email FROM usuarios WHERE tipo = 'tatuador' AND id != ? LIMIT 1", [foto.usuario_id],
    (e, r) => (e ? falha(e) : ok(r))));
  const { token } = await login(outro.email);
  assert.equal((await api('DELETE', `/api/portfolio/${foto.id}`, { token })).status, 403);
});

test('usuário exclui a própria conta e não consegue mais entrar', async () => {
  await api('POST', '/cadastro', { corpo: { nome: 'Apagar', email: 'apagar@teste.com', senha: '123456', tipo: 'cliente' } });
  const { token } = await login('apagar@teste.com');
  assert.equal((await api('GET', '/api/conta', { token })).json.data.email, 'apagar@teste.com');
  assert.equal((await api('DELETE', '/api/conta', { token })).status, 200);
  assert.equal((await login('apagar@teste.com')).sucesso, false);
});
