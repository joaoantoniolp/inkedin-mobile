# InkedIn Mobile

Aplicativo Android nativo do **InkedIn**, uma plataforma que conecta pessoas que querem fazer uma tatuagem a tatuadores profissionais. O cliente busca por estilo, cidade, faixa de preço e avaliação; o tatuador mostra seu portfólio e recebe contatos.

> **Status:** versão acadêmica concluída. O app tem login e cadastro, busca com filtros, perfil do tatuador, favoritos, avaliações, painel do tatuador (perfil, foto e portfólio) e a etapa de segurança (senhas com bcrypt, JWT, validação e exclusão de conta). O que falta é a ida para produção (nuvem com HTTPS, assinatura, chat e Google Play). O backend (Node.js + Express) fica na pasta `backend/` deste repositório.

---

## Sumário

1. [Sobre o projeto](#sobre-o-projeto)
2. [Funcionalidades](#funcionalidades)
3. [Requisitos](#requisitos)
4. [Tecnologias](#tecnologias)
5. [Arquitetura](#arquitetura)
6. [Estrutura de pastas](#estrutura-de-pastas)
7. [Telas](#telas)
8. [Integração com a API](#integração-com-a-api)
9. [Como rodar](#como-rodar)
10. [Fluxo de trabalho com Git](#fluxo-de-trabalho-com-git)
11. [Segurança](#segurança)
12. [Roadmap](#roadmap)
13. [Autor](#autor)

---

## Sobre o projeto

O InkedIn nasceu como Projeto Integrador do curso de Análise e Desenvolvimento de Sistemas (FATESG) e está sendo evoluído para um produto real.

**O problema:** hoje, achar um tatuador compatível com o estilo desejado depende de rolar o Instagram sem filtros. Não dá para comparar preço, localização ou avaliações de forma organizada, e o tatuador não tem um lugar centralizado para expor o trabalho.

**A solução:** um app onde o cliente filtra e compara profissionais, e o tatuador mantém um perfil profissional com portfólio, estilos e faixa de preço.

**Modelo de negócio:** assinatura mensal paga pelos tatuadores para manter o perfil ativo. O uso pelo cliente é gratuito.

---

## Funcionalidades

**Cliente**
- Cadastro e login, com sessão salva (o app abre direto na tela certa)
- Busca de tatuadores com filtros combinados (estilo, cidade, estado, preço máximo, avaliação mínima)
- Visualização de perfil com portfólio e avaliações
- Favoritar e desfavoritar tatuadores, com lista na aba Favoritos
- Contato via Instagram e WhatsApp
- Avaliar tatuadores (nota de 1 a 5 e comentário), com possibilidade de editar a própria avaliação
- Ler a política de privacidade e excluir a própria conta

**Tatuador**
- Cadastro como tatuador
- Edição do perfil profissional (bio, estúdio, cidade, estado, preços, Instagram e WhatsApp)
- Escolha dos estilos que trabalha
- Upload de foto de perfil
- Publicação e exclusão de fotos no portfólio
- Link para ver o próprio perfil público
- Ler a política de privacidade e excluir a própria conta

---

## Requisitos

### Funcionais

| ID | Requisito |
|----|-----------|
| RF01 | Cadastro de usuário (cliente ou tatuador) |
| RF02 | Login com redirecionamento conforme o tipo de conta |
| RF03 | Busca de tatuadores com filtros simultâneos |
| RF04 | Visualização do perfil completo do tatuador |
| RF05 | Upload de fotos no portfólio |
| RF06 | Favoritar e desfavoritar tatuadores |
| RF07 | Avaliação de tatuadores (nota e comentário) |
| RF08 | Edição do perfil profissional |
| RF09 | Upload de foto de perfil |
| RF10 | Proteção de telas por tipo de usuário |
| RF11 | Contato via Instagram e WhatsApp |
| RF12 | Galeria do portfólio com visualização em tela cheia |

### Não funcionais

| ID | Requisito |
|----|-----------|
| RNF01 | Listagem carregando em até 2 s em 4G, com indicador de carregamento |
| RNF02 | Senhas com hash (bcrypt) e rotas protegidas por token JWT |
| RNF03 | Projetado para Android (base 360x800 px), alvos de toque de 48 dp, bottom navigation |
| RNF04 | Banco PostgreSQL e imagens em serviço de nuvem em produção |
| RNF05 | Conformidade com a LGPD: coletar só o necessário e permitir exclusão da conta |

---

## Tecnologias

| Camada | Tecnologia | Para que serve |
|--------|-----------|----------------|
| Linguagem | Kotlin | Linguagem oficial do Android |
| Interface | Jetpack Compose + Material 3 | UI declarativa, com tema escuro próprio |
| Navegação | Navigation Compose | Rotas entre telas e barra inferior |
| Rede | Retrofit + OkHttp + Gson | Chamadas HTTP, envio de imagens e conversão de JSON |
| Imagens | Coil | Carregamento de fotos de perfil e portfólio |
| Estado | ViewModel + Compose State | Estado de cada tela sobrevivendo a rotações |
| Sessão | DataStore Preferences | Guarda o usuário logado e o token JWT (equivale ao localStorage da versão web) |

**Backend (pasta `backend/`):** Node.js + Express, banco SQLite em desenvolvimento, com migração planejada para PostgreSQL. Senhas com hash bcrypt, autenticação com JWT e configuração por `.env`. Detalhes em [`backend/README.md`](backend/README.md).

---

## Arquitetura

O app segue o padrão **MVVM** em camadas. Cada camada só conhece a de baixo, o que facilita testar e trocar partes sem quebrar o resto.

```
UI (Compose Screens)  ->  ViewModel  ->  Repository  ->  Retrofit (API)
```

- **UI:** desenha a tela e reage ao estado. Não faz chamadas de rede.
- **ViewModel:** guarda o estado da tela (carregando, erro, dados) e decide o que fazer a cada ação do usuário.
- **Repository:** único ponto que conhece a API. Devolve dados prontos para o ViewModel.
- **Network:** interface Retrofit com os endpoints. O `AuthInterceptor` coloca o token JWT em todas as chamadas e, se a API responder `401`, encerra a sessão e o app volta para o login.

Esse fluxo espelha o que já existe na versão web (página -> `fetch` -> rota Express), só que com responsabilidades separadas em arquivos diferentes.

---

## Estrutura de pastas

```
inkedin-mobile/
├── app/                      # aplicativo Android (Kotlin)
│   └── src/main/java/com/inkedin/app/
│       ├── model/            # data classes que representam o JSON da API
│       ├── network/          # ApiService, RetrofitClient e AuthInterceptor (token JWT)
│       ├── repository/       # acesso à API por domínio e sessão do usuário
│       ├── viewmodel/        # estado e lógica de cada tela
│       ├── navigation/       # rotas e NavGraph
│       └── ui/
│           ├── screens/      # uma tela Compose por arquivo
│           ├── components/   # componentes reutilizáveis (cards, chips, estrelas, barra inferior)
│           └── theme/        # cores, tipografia e tema
└── backend/                  # API Node.js + Express
    ├── server.js             # sobe o servidor
    ├── app.js                # Express: middlewares, rotas e tratamento de erros
    ├── config.js             # lê as variáveis do .env (modelo em .env.example)
    ├── db.js                 # conexão e criação das tabelas (SQLite)
    ├── middleware/           # autenticação JWT e checagem de dono
    ├── routes/               # login/cadastro, conta, tatuadores, portfólio, favoritos e avaliações
    ├── utils/                # hash de senha, validação de entradas e helpers do banco
    ├── test/                 # testes da API (npm test)
    ├── seed/database.db      # dados de demonstração (copiados para database.db no 1º start)
    └── uploads/              # fotos enviadas
```

---

## Telas

| Tela | Acesso |
|------|--------|
| Login | Público |
| Cadastro | Público |
| Busca de tatuadores | Cliente e tatuador |
| Perfil do tatuador | Cliente e tatuador |
| Favoritos | Cliente |
| Painel do tatuador (perfil e portfólio) | Tatuador |
| Conta (dados, sair, privacidade e excluir conta) | Cliente e tatuador |

A barra de navegação inferior mostra **Buscar, Favoritos e Conta** para clientes e **Painel, Buscar e Conta** para tatuadores.

**Identidade visual:** tema escuro com destaque dourado.

| Uso | Cor |
|-----|-----|
| Fundo | `#0D0D0D` |
| Cards | `#161616` |
| Bordas | `#2A2A2A` |
| Destaque | `#C9A84C` |
| Texto principal | `#FFFFFF` |
| Texto secundário | `#888888` |

---

## Integração com a API

O app consome a API da pasta `backend/` deste repositório. As rotas marcadas com 🔒 exigem o cabeçalho `Authorization: Bearer <token>` (o token vem do `/login`) e só aceitam os dados do próprio usuário.

| Método | Endpoint | Tela |
|--------|----------|------|
| POST | `/login` | Login (devolve `usuario` sem a senha e `token`) |
| POST | `/cadastro` | Cadastro |
| GET | `/api/tatuadores` | Busca (aceita `estilo`, `cidade`, `estado`, `preco_max`, `avaliacao_min`, `nome`) |
| GET | `/api/tatuadores/:id` | Perfil do tatuador |
| GET | `/api/tatuadores/usuario/:usuario_id` 🔒 | Painel do tatuador |
| PUT | `/api/tatuadores/usuario/:usuario_id` 🔒 | Edição de perfil |
| GET | `/api/favoritos/:cliente_id` 🔒 | Favoritos |
| GET | `/api/favoritos/check/:cliente_id/:tatuador_id` 🔒 | Perfil (estado do coração) |
| POST / DELETE | `/api/favoritos` 🔒 | Favoritar / desfavoritar |
| POST | `/api/portfolio` 🔒 | Upload de foto do portfólio |
| POST | `/api/portfolio/foto-perfil` 🔒 | Upload de foto de perfil |
| DELETE | `/api/portfolio/:id` 🔒 | Excluir foto do portfólio |
| POST | `/api/avaliacoes` 🔒 | Avaliar tatuador |
| GET | `/api/avaliacoes/minha/:cliente_id/:tatuador_id` 🔒 | Avaliação já feita pelo cliente |
| DELETE | `/api/conta` 🔒 | Conta (excluir a própria conta) |

Todas as respostas seguem o formato `{ "success": true, "data": ... }`, exceto `/login` e `/cadastro`, que usam `sucesso`. Sem token válido a resposta é `401`; com token de outro usuário, `403`.

---

## Como rodar

### Pré-requisitos

- Android Studio atualizado
- JDK 17 (já incluído no Android Studio)
- Emulador Android (API 26 ou superior) ou um celular com depuração USB
- Node.js 20.12 ou superior (para o backend)

### Passo a passo

1. Clone o repositório e abra a pasta no Android Studio:
   ```bash
   git clone https://github.com/joaoantoniolp/inkedin-mobile.git
   ```
2. Aguarde o **Gradle Sync** terminar.
3. Suba o backend (na pasta `backend/` deste repositório):
   ```bash
   cd backend
   npm install                 # só na primeira vez
   copy .env.example .env      # só na primeira vez (Linux/macOS: cp); depois troque o JWT_SECRET
   npm start
   ```
   Ele deve responder em `http://localhost:3000`. No primeiro start o banco é criado com dados de demonstração (login de teste: `cliente@test.com` / `123456`). Mais detalhes em [`backend/README.md`](backend/README.md).
4. Rode o app no emulador pelo botão **Run** do Android Studio. Não precisa configurar nada: o build debug já aponta para o seu computador.

### Endereço da API

No emulador, `localhost` aponta para o próprio emulador, e não para o seu computador. Por isso a URL base padrão do build **debug** é:

```
http://10.0.2.2:3000/
```

`10.0.2.2` é o endereço que todo emulador Android usa para chegar ao computador onde ele roda, então funciona em qualquer máquina sem configuração extra. O valor fica em `BuildConfig.BASE_URL`, definido em `app/build.gradle.kts`.

Para usar outro endereço, adicione a chave ao seu `local.properties` (que não vai para o Git) e faça um **Gradle Sync**:

```properties
# Celular físico na mesma rede Wi-Fi: use o IP do seu computador
inkedin.apiUrl.debug=http://192.168.0.10:3000/
```

Também dá para passar na linha de comando: `./gradlew assembleDebug -Pinkedin.apiUrl.debug=http://192.168.0.10:3000/`. O build **release** usa a chave `inkedin.apiUrl.release` da mesma forma.

**Se o app der timeout ou erro de conexão no emulador:**

- Confira se o backend está de pé abrindo `http://localhost:3000` no navegador do computador.
- O Firewall do Windows pode bloquear o Node na primeira execução. Permita o acesso quando ele perguntar.
- O backend já escuta em `0.0.0.0`, então aceita conexões por IPv4 vindas do `10.0.2.2`.
- Se o app voltar sozinho para o login com "Sua sessão expirou", o token venceu ou o backend reiniciou sem `.env` (segredo temporário). Basta entrar de novo.
- Plano B, o túnel do `adb`: rode `adb reverse tcp:3000 tcp:3000` (repita sempre que o emulador reiniciar) e coloque `inkedin.apiUrl.debug=http://localhost:3000/` no `local.properties`.

> O tráfego HTTP em texto puro é liberado **só no build debug** (`app/src/debug/res/xml/network_security_config.xml`). O build release usa `app/src/main/res/xml/network_security_config.xml`, que bloqueia `http://` e exige HTTPS.

---

## Fluxo de trabalho com Git

O projeto usa duas branches principais:

| Branch | Função |
|--------|--------|
| `main` | Versão estável. Só recebe código vindo da `develop`. |
| `develop` | Integração. Todo desenvolvimento sobe primeiro aqui. |

**Regra:** nada vai direto para a `main`. O caminho é sempre `develop` -> Pull Request -> `main`.

Padrão de mensagens de commit:

```
feat: adiciona tela de login
fix: corrige filtro de estilo na busca
docs: atualiza README
refactor: separa repository de favoritos
chore: atualiza dependências
```

---

## Segurança

Itens de segurança da versão acadêmica, todos concluídos:

- [x] Senhas armazenadas com hash bcrypt (as antigas, em texto puro, são convertidas sozinhas ao subir o backend)
- [x] Autenticação com JWT em todas as rotas protegidas (o app guarda o token na sessão e envia em cada chamada)
- [x] Variáveis de ambiente (`.env`) em vez de valores fixos no código (modelo em `backend/.env.example`)
- [x] HTTPS obrigatório no build release; `http://` liberado só no build debug (`network_security_config`)
- [x] Validação de entradas no servidor (e-mail, senha, UF, preços, telefone, Instagram, estilos e imagens)
- [x] Rotas de perfil, portfólio, favoritos e avaliações validando o dono pelo token, e não pelo id enviado pelo app
- [x] `/login` sem devolver a senha na resposta, e perfil público sem o e-mail do tatuador
- [x] Log de requisições (`HttpLoggingInterceptor`) só no build debug, com o token ocultado
- [x] Token fora do backup automático do Android
- [x] Política de privacidade e termos de uso (LGPD), no app e em [`PRIVACIDADE.md`](PRIVACIDADE.md), com exclusão da própria conta

Os testes da API (`cd backend && npm test`) cobrem hash de senha, login, cadastro, token obrigatório, dono dos dados e exclusão de conta. O CI do GitHub Actions (`.github/workflows/android-ci.yml`) compila o app e roda os testes unitários a cada push na `main` e na `develop`.

**Antes de um lançamento real** ainda falta: hospedar a API com HTTPS de verdade (hoje não há servidor de produção), trocar o SQLite por PostgreSQL e as imagens locais por um serviço de nuvem, e limitar tentativas de login.

Nenhuma credencial ou chave deve ser commitada neste repositório.

---

## Roadmap

**Fase 1: base do app**
- [x] Projeto Android criado
- [x] Dependências configuradas
- [x] Tema escuro (cores e tipografia)
- [x] Navegação entre telas

**Fase 2: telas principais**
- [x] Login e cadastro
- [x] Busca com filtros
- [x] Perfil do tatuador
- [x] Favoritos
- [x] Login automático ao abrir o app
- [x] Avaliar tatuadores (nota e comentário)

**Fase 3: área do tatuador**
- [x] Edição de perfil (bio, estúdio, localização, preços, Instagram e WhatsApp)
- [x] Upload de foto de perfil e portfólio

**Fase 4: produto real**
- [x] Segurança (hash de senha, JWT, validação e LGPD)
- [ ] Migração do backend para a nuvem com HTTPS
- [ ] Assinatura mensal para tatuadores
- [ ] Chat entre cliente e tatuador
- [ ] Publicação na Google Play

---

## Autor

**João Antônio**
Estudante de Análise e Desenvolvimento de Sistemas, FATESG

GitHub: [@joaoantoniolp](https://github.com/joaoantoniolp)