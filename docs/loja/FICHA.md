# Ficha das lojas — Pixelstop 1.0

O texto que vai na App Store e no Google Play, pronto para colar. As imagens
estão em `capturas/` e são refeitas por `ferramentas/molduras.py` a partir de
`capturas/originais/`.

As artes para enviar agora são as 3D, com o celular e o mascote LED:
`capturas/3d-app-store-6.9/` (1290 × 2796, moldura de iPhone, vai no espaço de
6,9" da App Store Connect) e `capturas/3d-google-play/` (1080 × 1920). Saem do
Blender por `renderizar.sh` e `renderizar-ios.sh` em
`~/Documents/pixelstop/play-store/capturas/3d`, no PC do Diego.

## Identidade

| Campo | Valor |
|---|---|
| Nome | Pixelstop |
| Subtítulo (App Store, 30) | Loja da geladeira da empresa |
| Bundle / pacote | `com.pixstop.mobile` |
| Categoria principal | Compras |
| Categoria secundária | Comida e bebida |
| Preço | Grátis, sem compras dentro do app |
| Disponibilidade | Só Brasil |
| Copyright | 2026 IMMO Tecnologia e Soluções Digitais Ltda. |
| URL de suporte | https://pixelstop.com.br/suporte |
| URL de marketing | https://pixelstop.com.br |
| Política de privacidade | https://pixelstop.com.br/privacidade |
| Exclusão de conta (Play) | https://pixelstop.com.br/exclusao-de-conta |

## Texto promocional (App Store, 170)

Paga pelo celular, a porta abre e você retira na hora. Use os pixels que a sua
empresa dá de benefício e suba de nível a cada compra.

## Descrição

O Pixelstop é a loja da geladeira inteligente da sua empresa. Você escolhe pelo
celular, paga e a porta abre para você retirar — sem fila, sem caixa e sem
precisar de dinheiro trocado.

COMPRE PELO CELULAR
• Veja o que tem na geladeira agora, com preço e quantidade
• Busque e filtre por bebidas, lanches e snacks
• Compre um item em dois toques ou monte o carrinho

PAGUE DO SEU JEITO
• Pix ou cartão, com o cartão guardado para a próxima
• Pixels: o benefício que a sua empresa dá vira desconto na compra

A PORTA ABRE PARA VOCÊ
• Pagou, a geladeira libera a porta
• Acompanhe o pedido até a retirada

GANHE XP E SUBA DE NÍVEL
• Missões da semana e XP a cada dia de compra
• Cada nível paga pixels
• Ranking do seu time

VIRE UM PERSONAGEM 8-BIT
• Sua foto vira avatar em pixel art

O Pixelstop funciona nas empresas que têm uma geladeira Pixelstop. Para entrar,
use o código ou o QR Code de convite da sua empresa.

## Palavras-chave (App Store, 100)

geladeira,mercado,autoatendimento,lanche,empresa,benefício,pix,snack,bebida,minimercado

## Google Play

- **Descrição curta (80):** A loja da geladeira da sua empresa: pague pelo celular e retire na hora.
- **Descrição completa:** a mesma da App Store.
- **Gráfico de destaque (1024x500):** `capa/google-play-destaque-1024x500.png`: a geladeira 3D da página inicial do site, com a marca e o celular. Para refazer, `ferramentas/capturar-geladeira.mjs` fotografa a geladeira do site e `ferramentas/capa.py` monta a arte (os caminhos do script apontam para a pasta de trabalho em `~/Documents/pixelstop/play-store/capa`).

## Informações para a revisão (App Store e Play)

**Login:** `revisao@pixelstop.com.br` (gestora) e `revisao.cliente@pixelstop.com.br`
(cliente). A senha é a de `STORE_REVIEW_PASSWORD` no `.env` da produção —
digitada à mão no App Store Connect, nunca neste arquivo.

**Contato:** nome, telefone e e-mail de quem responde à Apple.

**Notas (em inglês, colar como está):**

> Pixelstop is the companion app for smart self-service fridges installed inside
> companies (offices, factories). An employee picks products on the phone, pays,
> and the fridge door unlocks so they can take the items.
>
> HOW TO TEST
> 1. Sign in with the account above. It belongs to "Pixelstop Demonstração", a
>    demo company with a simulated fridge: there is no hardware, so after paying
>    the order is immediately marked as opened and picked up.
> 2. Tap "Loja", add any product to the cart, open the cart and tap
>    "Finalizar compra".
> 3. The payment method is "Só pixels" (pixels only). Tap "Concluir pedido".
>    The order screen shows "Pago · Produto retirado" (paid, picked up).
> No real money is charged in this account.
>
> PAYMENTS (Guideline 3.1.3(e))
> Everything sold in the app is a physical good (drinks and snacks) taken from a
> physical fridge. Real customers pay with Pix or card through Mercado Pago.
>
> PIXELS
> Pixels are an employer-funded benefit, like a meal allowance: the company
> credits them to employees, and they only discount physical products in the
> company's fridge. Pixels cannot be bought in the iOS app and cannot be
> exchanged for money.
>
> SUBSCRIPTION
> Companies contract the fridge service as a B2B agreement on our website. The
> app shows no plan prices and no links to purchase it.
>
> XP AND LEVELS
> XP is earned on fixed, announced rules (one purchase per day, three days a
> week, Friday bonus).
>
> PRIZE WHEEL (optional, off in the demo company)
> A company may run a prize-wheel campaign: employees who buy get free spins,
> and a spin awards pixels. Spins are never sold, nothing is wagered, and the
> app shows the odds of every prize before spinning.
>
> ACCOUNT DELETION
> Profile › "Excluir a conta", or https://pixelstop.com.br/exclusao-de-conta
>
> A short video of the real fridge opening: [link do vídeo]

## Privacidade (rótulos da App Store / Segurança dos dados do Play)

Publicado no App Store Connect em 26/11/2026. Nada é usado para rastrear a pessoa entre apps de outras empresas. Nenhum dado
vai para publicidade. Todos abaixo são **vinculados à identidade** e usados só
para **funcionalidade do app**.

| Tipo da Apple | O que é no Pixelstop |
|---|---|
| Informações de contato › Nome | nome da conta |
| Informações de contato › E-mail | login e avisos |
| Informações financeiras › Informações de pagamento | cartão enviado ao Mercado Pago para gerar o token (o app não guarda o número) |
| Compras › Histórico de compras | pedidos na geladeira |
| Conteúdo do usuário › Fotos ou vídeos | foto do avatar; foto da nota fiscal, para quem abastece |
| Conteúdo do usuário › Outros conteúdos | mensagens e fotos enviadas ao assistente de IA |
| Identificadores › ID do usuário | id da conta no servidor |
| Identificadores › ID do dispositivo | token de push (Firebase) |

Não coletados: localização, contatos, saúde, histórico de navegação, dados de
diagnóstico e de uso para análise.

## Classificação etária

Todas as perguntas de conteúdo: **Nenhum**, com uma exceção: **Competições:
pouco frequente** (ranking do time e medalhas dos desafios). Sem acesso
irrestrito à web, sem conteúdo gerado por usuários entre desconhecidos, sem
apostas, jogos de azar nem caixas de itens (a roleta dá giros grátis e mostra
as chances). Resultado na App Store: **4+** (Brasil: Livre), publicado em
26/11/2026.

Direitos de conteúdo: "não contém conteúdo de terceiros". As fotos que as
empresas cadastram nos produtos podem ser de terceiros; se a Apple questionar,
trocar para "sim, e detenho os direitos" (os termos de uso cobrem o que a
empresa envia).

## Antes de enviar para revisão

- [ ] Deploy do servidor com o `StoreReviewSeeder`, `/suporte` e o dia de sorte na sexta
- [ ] Na produção: `SUPPORT_EMAIL`, `STORE_REVIEW_PASSWORD` e `php artisan db:seed --class=StoreReviewSeeder --force`
- [ ] A caixa `suporte@pixelstop.com.br` existindo e lida
- [ ] Vídeo da geladeira real abrindo (link não listado) nas notas
- [ ] Senha e contato no App Store Connect, à mão
