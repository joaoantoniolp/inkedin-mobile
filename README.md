# InkedIn Mobile

Aplicativo Android nativo do **InkedIn**, uma plataforma que conecta pessoas que querem fazer uma tatuagem a tatuadores profissionais. O cliente busca por estilo, cidade, faixa de preço e avaliação; o tatuador mostra seu portfólio e recebe contatos.

> **Status:** em desenvolvimento. Este repositório contém a versão mobile. A API e a versão web ficam no projeto InkedIn Web (repositório separado).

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
- Cadastro e login
- Busca de tatuadores com filtros combinados (estilo, cidade, estado, preço máximo, avaliação mínima)
- Visualização de perfil com portfólio e avaliações
- Favoritar e desfavoritar tatuadores
- Avaliar tatuadores (nota de 1 a 5 e comentário)
- Contato via Instagram e WhatsApp

**Tatuador**
- Cadastro como tatuador
- Edição do perfil profissional (bio, estúdio, cidade, estado, preços, Instagram)
- Escolha dos estilos que trabalha
- Upload de foto de perfil
- Publicação e exclusão de fotos no portfólio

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
| Navegação | Navigation Compose | Rotas entre telas |
| Rede | Retrofit + OkHttp + Gson | Chamadas HTTP e conversão de JSON |
| Imagens | Coil | Carregamento de fotos de perfil e portfólio |
| Estado | ViewModel + StateFlow | Estado de cada tela sobrevivendo a rotações |
| Sessão | DataStore Preferences | Guarda o usuário logado (equivale ao localStorage da versão web) |

**Backend (projeto separado):** Node.js + Express, banco SQLite em desenvolvimento, com migração planejada para PostgreSQL.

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
app/src/main/java/com/inkedin/app/
├── model/          # data classes que representam o JSON da API
├── network/        # ApiService e RetrofitClient
├── repository/     # acesso à API por domínio
├── viewmodel/      # estado e lógica de cada tela
├── navigation/     # rotas e NavGraph
└── ui/
    ├── screens/    # uma tela Compose por arquivo
    ├── components/ # componentes reutilizáveis (cards, chips, estrelas)
    └── theme/      # cores, tipografia e tema
```

---

## Telas

| Tela | Acesso |
|------|--------|
| Home | Público |
| Login | Público |
| Cadastro | Público |
| Busca de tatuadores | Público |
| Perfil do tatuador | Público |
| Dashboard do cliente (favoritos) | Cliente |
| Dashboard do tatuador (perfil e portfólio) | Tatuador |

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

O app consome a mesma API da versão web.

| Método | Endpoint | Tela |
|--------|----------|------|
| POST | `/login` | Login |
| POST | `/cadastro` | Cadastro |
| GET | `/api/tatuadores` | Busca (aceita `estilo`, `cidade`, `estado`, `preco_max`, `avaliacao_min`, `nome`) |
| GET | `/api/tatuadores/:id` | Perfil do tatuador |
| GET | `/api/tatuadores/usuario/:usuario_id` | Dashboard do tatuador |
| PUT | `/api/tatuadores/usuario/:usuario_id` | Edição de perfil |
| GET | `/api/favoritos/:cliente_id` | Dashboard do cliente |
| POST / DELETE | `/api/favoritos` | Favoritar / desfavoritar |
| POST | `/api/portfolio` | Upload de foto do portfólio |
| POST | `/api/portfolio/foto-perfil` | Upload de foto de perfil |
| DELETE | `/api/portfolio/:id` | Excluir foto do portfólio |
| POST | `/api/avaliacoes` | Avaliar tatuador |

Todas as respostas seguem o formato `{ "success": true, "data": ... }`.

---

## Como rodar

### Pré-requisitos

- Android Studio atualizado
- JDK 17 (já incluído no Android Studio)
- Emulador Android (API 26 ou superior) ou um celular com depuração USB
- Backend do InkedIn rodando na sua máquina

### Passo a passo

1. Clone o repositório e abra a pasta no Android Studio:
   ```bash
   git clone https://github.com/joaoantoniolp/inkedin-mobile.git
   ```
2. Aguarde o **Gradle Sync** terminar.
3. Suba o backend (no projeto web):
   ```bash
   cd backend
   node server.js
   ```
   Ele deve responder em `http://localhost:3000`.
4. Rode o app pelo botão **Run** do Android Studio.

### Endereço da API

No emulador, `localhost` aponta para o próprio emulador, e não para o seu computador. Por isso a URL base em desenvolvimento é:

```
http://10.0.2.2:3000/
```

Em um celular físico, use o IP da sua máquina na rede Wi-Fi (por exemplo `http://192.168.0.10:3000/`) e deixe celular e computador na mesma rede.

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
- [ ] Política de privacidade e termos de uso (LGPD)

Nenhuma credencial ou chave deve ser commitada neste repositório.

---

## Roadmap

**Fase 1: base do app**
- [x] Projeto Android criado
- [ ] Dependências configuradas
- [ ] Tema escuro (cores e tipografia)
- [ ] Navegação entre telas

**Fase 2: telas principais**
- [ ] Login e cadastro
- [ ] Busca com filtros
- [ ] Perfil do tatuador
- [ ] Favoritos

**Fase 3: área do tatuador**
- [ ] Edição de perfil
- [ ] Upload de foto de perfil e portfólio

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