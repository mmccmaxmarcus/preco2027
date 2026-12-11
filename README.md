# Preço 2027

Calculadora de preço na transição IBS/CBS. Responde, produto por produto, **quanto o preço de
tabela precisa subir** para manter a margem e **quanto de crédito** o comprador PJ passa a ter.

> Ferramenta de simulação. As alíquotas de referência são estimativas e mudam por lei; a
> alíquota informada pelo contador do cliente sempre tem prioridade.

## Stack

- `backend/` — Spring Boot 3.5.16, Java 17, JPA + H2 (arquivo local), Maven.
- `frontend/` — Angular 22 (standalone, zoneless, signals) + prerender estático.
- Pagamento: **Asaas Checkout v3** (Pix e cartão) com webhook `CHECKOUT_PAID`.

## Estrutura

```
backend/src/main/java/br/com/reformapreco/
  engine/   RegraTributaria, TabelaRegras, CalculadoraPreco
  api/      Simulacao, Lead, Pedido, Webhook, AsaasClient, Cnpj
frontend/src/app/
  calculadora/    componente reutilizavel (form + resultado + portao + PDF)
  pages/home/     landing
  pages/seo/      paginas long-tail (content-driven)
  pages/pedido/   status do pagamento (polling)
  core/           models, services, seo-pages (conteudo), pdf
```

## Rodar

```bash
cd backend
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 mvn spring-boot:run

cd frontend
npm start
```

- Web: http://localhost:4200
- API: http://localhost:8080

## Páginas

| Rota | Tipo |
|---|---|
| `/` | landing + calculadora |
| `/calculadora-preco-2027` | SEO |
| `/simples-hibrido-preco` | SEO |
| `/cbs-2027-preco` | SEO |
| `/credito-ibs-cliente-pj` | SEO |
| `/pis-cofins-extintos-preco` | SEO |
| `/pedido/:id` | status do pagamento (client-side) |

Todas as rotas de SEO são **prerenderizadas**: o `dist/` sai com `<title>`, meta description,
`canonical` e JSON-LD (`FAQPage`) já no HTML.

## Asaas

1. Crie uma conta separada em https://sandbox.asaas.com (sandbox é independente da produção).
2. No painel sandbox, gere a chave em **Integrações → Chave de API**.
3. Copie `.env.example` para `.env` na raiz e preencha:

```bash
ASAAS_API_KEY=<chave do sandbox>
ASAAS_BASE_URL=https://api-sandbox.asaas.com/v3
ASAAS_WEBHOOK_TOKEN=<token com 32+ caracteres>
FRONTEND_URL=https://seudominio.com.br
```

O backend lê o `.env` automaticamente (`spring.config.import`), inclusive rodando de dentro de
`backend/`.

4. `FRONTEND_URL` **precisa ser https** — o Asaas exige URLs de callback válidas. Em
   desenvolvimento local, use um túnel (`cloudflared tunnel --url http://localhost:4200`).
   Sem https, o pedido é registrado e cai no fallback manual.

5. Registre o webhook em `https://SEU_DOMINIO/api/webhooks/asaas` (ou via
   `POST /v3/webhooks`) com os eventos `CHECKOUT_CREATED`, `CHECKOUT_PAID`,
   `CHECKOUT_CANCELED` e `CHECKOUT_EXPIRED`, e o mesmo `authToken` do `.env`.
   Para testar local, faça um túnel do backend (`cloudflared tunnel --url http://localhost:8080`).

### Testar o pagamento no sandbox

- Crie um pedido pela tela e abra o link do checkout.
- No sandbox, a conta pode precisar de aprovação: `POST /v3/sandbox/myAccount/approve`.
- Para forçar estados de cobrança: `POST /v3/sandbox/payment/{id}/confirm`,
  `/overdue`, `/chargeback`.

Fluxo: `POST /api/pedidos` cria o pedido, abre um Checkout no Asaas e devolve o `link`. O
pagamento só é confirmado pelo webhook (`asaas-access-token` é validado), nunca pelo
redirecionamento. O frontend acompanha em `/pedido/:id`.

Sem `ASAAS_API_KEY`, a API usa o fallback manual (`CHECKOUT_LINK` / `PIX_CHAVE`) e registra o
pedido para contato.

## E-mail e entrega do relatório

E-mail transacional via **SMTP** (funciona com Brevo, Resend, SES — só muda o `.env`):

```bash
MAIL_HOST=smtp-relay.brevo.com
MAIL_PORT=587
MAIL_USER=<login>
MAIL_PASS=<chave SMTP>
MAIL_FROM=relatorio@preco2027.com.br
APP_URL=https://api.preco2027.com.br
RELATORIO_TOKEN_DIAS=7
```

O domínio precisa estar autenticado no provedor (SPF, DKIM e DMARC). No Brevo:
*Settings → Senders, Domains & Dedicated IPs → Domains*.

Quando o webhook confirma o pagamento, o backend:

1. marca o pedido como `PAGO`;
2. gera um **token de download** (32 bytes, validade `RELATORIO_TOKEN_DIAS`);
3. envia e-mail com os links do PDF e do CSV;
4. devolve `downloadUrl` em `GET /api/pedidos/{id}`.

Rotas de entrega (protegidas pelo token):

- `GET /api/relatorios/{token}` → PDF completo (resumo, plano por produto, cenários, recomendações)
- `GET /api/relatorios/{token}/csv` → planilha para o contador

O relatório é gerado **no backend**, a partir da simulação guardada no pedido — não confia em
valores enviados pelo cliente.

## Testes

```bash
cd backend && JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 mvn test   # 33 testes
cd frontend && npm test
```

## API

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/simulacao` | cálculo por produto |
| GET | `/api/regras` | tabela versionada 2026–2028 |
| POST | `/api/leads` | captura com validação de CNPJ |
| POST | `/api/pedidos` | cria pedido + checkout (guarda a simulação) |
| GET | `/api/pedidos/{id}` | status + `downloadUrl` quando pago |
| POST | `/api/webhooks/asaas` | eventos do Asaas |
| GET | `/api/relatorios/{token}` | PDF do relatório |
| GET | `/api/relatorios/{token}/csv` | planilha do relatório |

### Premissas do cálculo

IBS/CBS são calculados **por fora**:

```
preco = liquido * (1 + aliquota)
credito_comprador = liquido * aliquota
liquido_desejado = custo / (1 - margem)
```

`precoEquivalentePorDentro` mostra o comparativo com a lógica antiga (ICMS/ISS por dentro).

## Fontes e limites do cálculo

**Alíquotas:**

- **2026** — ano de teste: CBS 0,9% + IBS 0,1%, compensáveis com PIS/COFINS (ADCT art. 125; LC 214/2025, arts. 343, 346 e 348).
- **2027** — CBS de **10,4%** (referência de **10,5%** fixada pelo Senado na **Resolução nº 61/2026**, menos 0,1 p.p. do art. 347) + IBS de teste **0,1%** (art. 344). Total: **10,5%**.
- **2028** — **estimativa**: referência de 2027 mantida. O Senado fixa a de 2028 no fim de 2027.

**O que o modelo NÃO considera** (por isso ele é um simulador de direção, não apuração):

- ICMS e ISS, que continuam em vigor até 2032;
- créditos sobre compras e a não cumulatividade da cadeia;
- reduções setoriais (30%, 60%, alíquota zero) e regimes específicos;
- Imposto Seletivo, Zona Franca de Manaus e split payment;
- particularidades do Simples Nacional/DAS.

A alíquota informada manualmente sempre substitui a tabela. Antes de usar comercialmente, valide a
tabela e o modelo com um contador.

## Antes de publicar

- Trocar `https://preco2027.com.br` por seu domínio em `frontend/src/app/core/seo-pages.ts`,
  `public/sitemap.xml` e `public/robots.txt`.
- Migrar H2 para PostgreSQL + Flyway.
- Configurar HTTPS e `FRONTEND_URL` de produção.
