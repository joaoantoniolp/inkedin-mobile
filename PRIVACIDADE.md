# Política de privacidade e termos de uso do InkedIn

Última atualização: dezembro de 2026.

O InkedIn é um projeto acadêmico do curso de Análise e Desenvolvimento de Sistemas (FATESG). Esta política explica, de acordo com a Lei Geral de Proteção de Dados (LGPD, Lei 13.709/2018), quais dados o app coleta, para que eles servem e como você pode controlá-los. O mesmo texto, resumido, aparece no app (tela de cadastro e aba Conta).

## Quais dados coletamos

- **Cliente:** nome, e-mail e senha.
- **Tatuador:** nome, e-mail, senha e os dados do perfil profissional que ele mesmo preenche: bio, estúdio, cidade, estado, faixa de preço, Instagram, WhatsApp, estilos, foto de perfil e fotos do portfólio.
- **Uso do app:** favoritos e avaliações (nota e comentário) que o cliente registra.

Não coletamos localização, contatos, documentos nem dados de pagamento.

## Para que usamos

- Fazer o login e manter a sessão aberta no aparelho.
- Mostrar os tatuadores na busca e permitir o contato pelo Instagram e WhatsApp.
- Exibir avaliações e calcular a média de cada tatuador.

A base legal é a execução do serviço pedido pelo próprio usuário (art. 7º, V, da LGPD).

## O que fica público

- **Tatuador:** nome, perfil profissional, fotos, Instagram e WhatsApp, porque o objetivo do perfil é ser encontrado por clientes.
- **Cliente:** apenas o nome, junto das avaliações que publicar.
- O **e-mail** de ninguém aparece no perfil público.

## Como protegemos

- A senha é guardada só como hash bcrypt, nunca em texto puro, e nunca é devolvida pela API.
- As áreas privadas exigem login com token JWT, e cada pessoa só consegue alterar os próprios dados.
- No aparelho, o token fica no armazenamento interno do app e não entra no backup automático do Android.
- Em produção, a comunicação com a API será feita só por HTTPS.

## Seus direitos

- **Acesso e correção:** você vê e edita os seus dados pelo app (aba Conta e painel do tatuador).
- **Exclusão:** na aba Conta, "Excluir minha conta" apaga de vez a conta, o perfil, as fotos, os favoritos e as avaliações.
- Não vendemos nem compartilhamos dados com terceiros.

## Termos de uso

- Use dados verdadeiros no cadastro.
- Tatuadores devem publicar só fotos de trabalhos próprios.
- Avaliações devem ser honestas e respeitosas, sem ofensas ou dados pessoais de terceiros.
- Contas que violarem estes termos podem ser removidas.

## Contato

Dúvidas sobre privacidade: abra uma issue no repositório [joaoantoniolp/inkedin-mobile](https://github.com/joaoantoniolp/inkedin-mobile).
