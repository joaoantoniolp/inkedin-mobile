# InkedIn Backend

API do InkedIn em **Node.js + Express + SQLite**. É a mesma API usada pela versão web, trazida para cá para o projeto ser entregue completo num único repositório.

## Rodar numa máquina nova

Pré-requisito: **Node.js 20 ou superior** ([nodejs.org](https://nodejs.org), versão LTS).

```bash
cd backend
npm install     # só na primeira vez
npm start
```

Deve aparecer:

```
🌱 Banco criado a partir de seed/database.db.
🚀 Servidor rodando na porta 3000
✅ Banco conectado com sucesso.
```

Teste abrindo `http://localhost:3000` no navegador: a resposta é `{"mensagem":"API InkedIn funcionando ✅"}`.

O servidor escuta em `0.0.0.0`, então aceita conexões do emulador (`10.0.2.2:3000`) e de um celular na mesma rede Wi-Fi (`IP-do-computador:3000`). Se o Windows perguntar sobre o Firewall na primeira vez, clique em **Permitir**.

Para usar outra porta: `PORT=4000 npm start` (no PowerShell: `$env:PORT=4000; npm start`).

## Banco de dados e dados de demonstração

- `seed/database.db` traz os dados de demonstração (tatuadores, clientes, avaliações, portfólio). Fica versionado no Git.
- `database.db` é o banco de trabalho. Ele é criado automaticamente a partir do seed no primeiro `npm start` e **não** vai para o Git.
- As imagens ficam em `uploads/`.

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
├── server.js          # Express, /login, /cadastro e montagem das rotas
├── db.js              # conexão SQLite e criação das tabelas
├── reset-db.js        # restaura o banco a partir do seed
├── routes/
│   ├── tatuadores.js  # busca com filtros, perfil, painel do tatuador
│   ├── portfolio.js   # upload/exclusão de fotos e foto de perfil
│   ├── favoritos.js
│   └── avaliacoes.js
├── seed/database.db   # dados de demonstração
└── uploads/           # imagens enviadas
```

## Problemas comuns

- **`npm install` falha no `sqlite3`:** confira se o Node é versão 20 ou superior (`node -v`). O `sqlite3` baixa um binário pronto; se a rede da faculdade bloquear o download, tente pelo celular roteando internet.
- **Porta 3000 em uso:** feche outro servidor aberto ou use `PORT=4000` (e ajuste a URL do app).
