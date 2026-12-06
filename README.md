# InkedIn Mobile

Aplicativo Android nativo do **InkedIn**, uma plataforma que conecta pessoas que querem fazer uma tatuagem a tatuadores profissionais. O cliente busca por estilo, cidade, faixa de preço e avaliação; o tatuador mostra seu portfólio e recebe contatos.

> **Status:** em desenvolvimento. O app já tem login e cadastro, busca com filtros, perfil do tatuador, favoritos, avaliações e painel do tatuador (perfil, foto e portfólio). Falta a etapa de segurança e a preparação para produção. O backend (Node.js + Express) fica na pasta `backend/` deste repositório.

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

**Tatuador**
- Cadastro como tatuador
- Edição do perfil profissional (bio, estúdio, cidade, estado, preços, Instagram e WhatsApp)
- Escolha dos estilos que trabalha
- Upload de foto de perfil
- Publicação e exclusão de fotos no portfólio
- Link para ver o próprio perfil público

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
| Sessão | DataStore Preferences | Guarda o usuário logado (equivale ao localStorage da versão web) |

**Backend (pasta `backend/`):** Node.js + Express, banco SQLite em desenvolvimento, com migração planejada para PostgreSQL. Senhas protegidas com bcryptjs.

---

## Arquitetura

O app segue o padrão **MVVM** em camadas. Cada camada só conhece a de baixo, o que facilita testar e trocar partes sem quebrar o resto.

```
UI (Compose Screens)  ->  ViewModel  ->  Repository  ->  Retrofit (API)
```

- **UI:** desenha a tela e reage ao estado. Não faz chamadas de rede.
- **ViewModel:** guarda o estado da tela (carregando, erro, dados) e decide o que fazer a cada ação do usuário.
- **Repository:** único ponto que conhece a API. Devolve dados prontos para o ViewModel.
- **Network:** interface Retrofit com os endpoints.

Esse fluxo espelha o que já existe na versão web (página -> `fetch` -> rota Express), só que com responsabilidades separadas em arquivos diferentes.

---

## Estrutura de pastas

```
inkedin-mobile/
├── app/                      # aplicativo Android (Kotlin)
│   └── src/main/java/com/inkedin/app/
│       ├── model/            # data classes que representam o JSON da API
│       ├── network/          # ApiService e RetrofitClient
│       ├── repository/       # acesso à API por domínio e sessão do usuário
│       ├── viewmodel/        # estado e lógica de cada tela
│       ├── navigation/       # rotas e NavGraph
│       └── ui/
│           ├── screens/      # uma tela Compose por arquivo
│           ├── components/   # componentes reutilizáveis (cards, chips, estrelas, barra inferior)
│           └── theme/        # cores, tipografia e tema
└── backend/                  # API Node.js + Express
    ├── server.js             # entrada, login e cadastro
    ├── db.js                 # conexão e criação das tabelas (SQLite)
    ├── routes/               # tatuadores, portfólio, favoritos e avaliações
    ├── utils/                # funções de apoio (hash de senha)
    └── uploads/              # fotos enviadas (não vai para o Git)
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
| Conta (dados e sair) | Cliente e tatuador |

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

O app consome a API da pasta `backend/` deste repositório.

| Método | Endpoint | Tela |
|--------|----------|------|
| POST | `/login` | Login |
| POST | `/cadastro` | Cadastro |
| GET | `/api/tatuadores` | Busca (aceita `estilo`, `cidade`, `estado`, `preco_max`, `avaliacao_min`, `nome`) |
| GET | `/api/tatuadores/:id` | Perfil do tatuador |
| GET | `/api/tatuadores/usuario/:usuario_id` | Painel do tatuador |
| PUT | `/api/tatuadores/usuario/:usuario_id` | Edição de perfil |
| GET | `/api/favoritos/:cliente_id` | Favoritos |
| GET | `/api/favoritos/check/:cliente_id/:tatuador_id` | Perfil (estado do coração) |
| POST / DELETE | `/api/favoritos` | Favoritar / desfavoritar |
| POST | `/api/portfolio` | Upload de foto do portfólio |
| POST | `/api/portfolio/foto-perfil` | Upload de foto de perfil |
| DELETE | `/api/portfolio/:id` | Excluir foto do portfólio |
| POST | `/api/avaliacoes` | Avaliar tatuador |
| GET | `/api/avaliacoes/minha/:cliente_id/:tatuador_id` | Avaliação já feita pelo cliente |

Todas as respostas seguem o formato `{ "success": true, "data": ... }`, exceto `/login` e `/cadastro`, que usam `sucesso`.

---

## Como rodar

### Pré-requisitos

- Android Studio atualizado
- JDK 17 (já incluído no Android Studio)
- Emulador Android (API 26 ou superior) ou um celular com depuração USB
- Node.js 20 ou superior (para o backend)

### Passo a passo

1. Clone o repositório e abra a pasta no Android Studio:
   ```bash
   git clone https://github.com/joaoantoniolp/inkedin-mobile.git
   ```
2. Aguarde o **Gradle Sync** terminar.
3. Suba o backend (na pasta `backend/` deste repositório):
   ```bash
   cd backend
   npm install        # só na primeira vez
   npm start
   ```
   Ele deve responder em `http://localhost:3000`.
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
- Se o backend escuta só em `localhost`, o Node 17+ pode usar apenas IPv6 (`::1`), e o `10.0.2.2` chega por IPv4. Faça o servidor escutar em `0.0.0.0` (por exemplo `app.listen(3000, "0.0.0.0")`).
- Plano B, o túnel do `adb`: rode `adb reverse tcp:3000 tcp:3000` (repita sempre que o emulador reiniciar) e coloque `inkedin.apiUrl.debug=http://localhost:3000/` no `local.properties`.

> O tráfego HTTP em texto puro (`usesCleartextTraffic`) está liberado **apenas para desenvolvimento**. Em produção a API usará HTTPS e essa permissão será removida.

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

Pontos que ainda precisam ser resolvidos **antes de qualquer lançamento real**. O backend atual ainda é a versão acadêmica:

- [ ] Senhas armazenadas com hash (hoje estão em texto puro)
- [ ] Autenticação com JWT em todas as rotas protegidas
- [ ] Variáveis de ambiente (`.env`) em vez de valores fixos no código
- [ ] HTTPS obrigatório e remoção de `usesCleartextTraffic`
- [ ] Validação de entradas no servidor
- [ ] Rotas de perfil e portfólio validando o dono (hoje confiam no `usuario_id` enviado pelo app)
- [ ] `/login` sem devolver a senha na resposta (hoje a API retorna o registro completo do usuário)
- [ ] Remover o log de requisições em builds de produção (`HttpLoggingInterceptor`)
- [ ] Política de privacidade e termos de uso (LGPD)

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
- [ ] Segurança (hash de senha e JWT)
- [ ] Migração do backend para a nuvem com HTTPS
- [ ] Assinatura mensal para tatuadores
- [ ] Chat entre cliente e tatuador
- [ ] Publicação na Google Play

---

## Autor

**João Antônio**
Estudante de Análise e Desenvolvimento de Sistemas, FATESG

GitHub: [@joaoantoniolp](https://github.com/joaoantoniolp)