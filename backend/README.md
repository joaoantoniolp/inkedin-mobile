# InkedIn Backend

API do InkedIn em **Node.js + Express + SQLite**. É a mesma API usada pela versão web, trazida para cá para o projeto ser entregue completo num único repositório.

## Rodar numa máquina nova

Pré-requisito: **Node.js 20.12 ou superior** ([nodejs.org](https://nodejs.org), versão LTS).

```bash
cd backend
npm install                 # só na primeira vez
cp .env.example .env        # só na primeira vez (no Windows: copy .env.example .env)
npm start
```

Depois de copiar, abra o `.env` e troque o `JWT_SECRET` por um valor aleatório. Para gerar um:

```bash
node -e "console.log(require('crypto').randomBytes(32).toString('hex'))"
```

Deve aparecer:

```
🌱 Banco criado a partir de seed/database.db.
✅ Banco conectado com sucesso.
🚀 Servidor rodando na porta 3000 (desenvolvimento)
```

Sem `.env` o servidor ainda sobe em desenvolvimento, mas avisa e usa um segredo temporário: toda vez que ele reinicia, quem estava logado no app precisa entrar de novo. Com `NODE_ENV=production` ele se recusa a subir sem `JWT_SECRET`.

Teste abrindo `http://localhost:3000` no navegador: a resposta é `{"mensagem":"API InkedIn funcionando ✅"}`.

O servidor escuta em `0.0.0.0`, então aceita conexões do emulador (`10.0.2.2:3000`) e de um celular na mesma rede Wi-Fi (`IP-do-computador:3000`). Se o Windows perguntar sobre o Firewall na primeira vez, clique em **Permitir**.

## Variáveis de ambiente (`.env`)

| Variável | Para que serve | Padrão |
|----------|----------------|--------|
| `PORT` | Porta da API | `3000` |
| `NODE_ENV` | `development` ou `production` | `development` |
| `JWT_SECRET` | Segredo que assina os tokens | obrigatório em produção |
| `JWT_EXPIRES_IN` | Validade do token | `7d` |
| `BCRYPT_ROUNDS` | Custo do hash de senha | `10` |
| `CORS_ORIGIN` | Origens da versão web, separadas por vírgula | todas |
| `DB_PATH` | Caminho do banco SQLite | `database.db` |

O `.env` não vai para o Git. O modelo versionado é o `.env.example`.

## Segurança

- **Senhas com hash bcrypt.** O cadastro salva só o hash. Ao subir, o servidor converte para hash qualquer senha antiga que ainda esteja em texto puro.
- **JWT.** O `/login` devolve `token`; o app envia `Authorization: Bearer <token>` nas rotas protegidas. Sem token válido a resposta é `401`.
- **Dono dos dados.** Rotas de perfil, portfólio, favoritos e avaliações conferem se o id enviado é o do usuário do token. Se não for, a resposta é `403`.
- **Tipo de conta.** Favoritos e avaliações são só de clientes; painel e portfólio, só de tatuadores.
- **Login sem senha na resposta** e perfil público sem e-mail.
- **Validação de entradas** (e-mail, tamanho de senha, UF, preços, telefone, Instagram, estilos, formato e tamanho das imagens). O nome dos arquivos enviados é gerado pelo servidor.
- **Exclusão de conta (LGPD):** `DELETE /api/conta` apaga o usuário, o perfil, o portfólio, favoritos, avaliações e as fotos enviadas.

| Rota | Acesso |
|------|--------|
| `POST /login`, `POST /cadastro` | Público |
| `GET /api/tatuadores`, `GET /api/tatuadores/:id` | Público |
| `GET` e `PUT /api/tatuadores/usuario/:usuario_id` | Tatuador dono |
| `/api/portfolio` (todas) | Tatuador dono |
| `/api/favoritos` (todas) | Cliente dono |
| `/api/avaliacoes` (todas) | Cliente dono |
| `GET` e `DELETE /api/conta` | Usuário logado |

## Testes

```bash
npm test
```

Os testes rodam numa cópia temporária do banco de demonstração e cobrem hash de senha, login, cadastro, token obrigatório, dono dos dados e exclusão de conta.

## Banco de dados e dados de demonstração

- `seed/database.db` traz os dados de demonstração (tatuadores, clientes, avaliações, portfólio). Fica versionado no Git, já com as senhas em hash.
- `database.db` é o banco de trabalho. Ele é criado automaticamente a partir do seed no primeiro `npm start` e **não** vai para o Git.
- As imagens ficam em `uploads/`. As do seed ficam versionadas para a demonstração funcionar numa máquina nova.

Para voltar o banco aos dados de demonstração (com o servidor parado):

```bash
npm run reset-db
```

### Contas de teste

Todas com senha `123456`:

| Tipo | E-mail |
|------|--------|
| Cliente | `cliente@test.com` |
| Tatuador | `joao@ink.com` |
| Tatuador | `andressa@ink.com` |

## Estrutura

```
backend/
├── server.js          # sobe o servidor depois que o banco está pronto
├── app.js             # Express: middlewares, rotas e tratamento de erros
├── config.js          # lê o .env
├── db.js              # conexão SQLite, criação das tabelas e migração das senhas
├── reset-db.js        # restaura o banco a partir do seed
├── middleware/
│   └── auth.js        # gera e valida o JWT, tipo de conta e dono dos dados
├── utils/
│   ├── senha.js       # hash bcrypt
│   ├── validacao.js   # validação de entradas
│   └── db-helpers.js  # query/queryOne/run com Promise
├── routes/
│   ├── auth.js        # /login e /cadastro
│   ├── conta.js       # dados e exclusão da própria conta
│   ├── tatuadores.js  # busca com filtros, perfil, painel do tatuador
│   ├── portfolio.js   # upload/exclusão de fotos e foto de perfil
│   ├── favoritos.js
│   └── avaliacoes.js
├── test/api.test.js   # testes da API (npm test)
├── seed/database.db   # dados de demonstração
└── uploads/           # imagens enviadas
```

## Problemas comuns

- **`npm install` falha no `sqlite3`:** confira se o Node é versão 20.12 ou superior (`node -v`). O `sqlite3` baixa um binário pronto; se a rede da faculdade bloquear o download, tente pelo celular roteando internet.
- **Porta 3000 em uso:** feche outro servidor aberto ou troque `PORT` no `.env` (e ajuste a URL do app).
- **App voltou para a tela de login sozinho:** o token expirou ou o servidor reiniciou sem `.env`. Basta entrar de novo.
