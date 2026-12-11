export const SITE_URL = 'https://preco2027.com.br';

export interface SeoFaq {
  pergunta: string;
  resposta: string;
}

export interface SeoSecao {
  titulo: string;
  paragrafos: string[];
}

export interface SeoPage {
  slug: string;
  titulo: string;
  descricao: string;
  kicker: string;
  h1: string;
  intro: string;
  secoes: SeoSecao[];
  faq: SeoFaq[];
}

export const SEO_PAGES: SeoPage[] = [
  {
    slug: 'calculadora-preco-2027',
    titulo: 'Calculadora de preço 2027: quanto reajustar com CBS e IBS',
    descricao:
      'Simule produto por produto quanto o preço de tabela precisa subir para manter a margem com CBS e IBS em 2027. Grátis para calcular.',
    kicker: 'Calculadora',
    h1: 'Calculadora de preço para 2027: quanto seu produto precisa subir',
    intro:
      'A partir de 2027 a CBS passa a ser cobrada cheia e o PIS/COFINS deixam de existir. Como o tributo passa a ser calculado por fora do preço, manter a mesma margem exige reajustar a tabela. Simule abaixo, produto por produto.',
    secoes: [
      {
        titulo: 'Por que o preço de tabela muda em 2027',
        paragrafos: [
          'No modelo antigo, ICMS, ISS, PIS e COFINS eram calculados por dentro: o valor de venda já continha o tributo. Com a CBS e o IBS, o tributo é destacado por fora, sobre o preço. Para manter o mesmo valor líquido, o preço bruto precisa subir na proporção da alíquota.',
          'A conta é simples: preço = líquido desejado × (1 + alíquota). O líquido desejado, por sua vez, é o custo dividido por (1 − margem). É exatamente isso que a calculadora faz, inclusive mostrando o crédito que o comprador PJ passa a ter.',
        ],
      },
      {
        titulo: 'O que a calculadora entrega',
        paragrafos: [
          'Para cada produto você informa custo e preço atual. A ferramenta devolve o preço sugerido para manter a margem desejada, a variação percentual e o crédito que o cliente pessoa jurídica pode apropriar.',
          'Você pode usar a alíquota de referência (estimativa) ou digitar a alíquota que o seu contador passou. A alíquota manual sempre tem prioridade sobre a tabela.',
        ],
      },
      {
        titulo: 'Como usar o resultado na prática',
        paragrafos: [
          'Comece pelos produtos de maior faturamento: são eles que definem o impacto no caixa. Depois compare o preço sugerido com o preço praticado pelo concorrente — um reajuste pode ser absorvido pelo crédito do cliente, dependendo do regime dele.',
          'O diagnóstico não substitui a apuração contábil. Ele serve para você conversar com o seu contador com números na mão, e não com estimativas vagas.',
        ],
      },
    ],
    faq: [
      {
        pergunta: 'A calculadora é gratuita?',
        resposta:
          'Sim. O cálculo do preço sugerido e da variação é gratuito. O crédito por cliente PJ e a margem atual são liberados com nome, e-mail e CNPJ, e o PDF do diagnóstico é gerado na hora.',
      },
      {
        pergunta: 'Qual alíquota devo usar?',
        resposta:
          'Para 2027, a referência fixada pelo Senado foi de 10,5% (CBS de 10,4% mais IBS de teste de 0,1%). Ainda assim, use a alíquota que o seu contador informar: ela muda por regime, reduções setoriais e destino da operação.',
      },
      {
        pergunta: 'O cálculo vale para o Simples Nacional?',
        resposta:
          'Vale, especialmente para o Simples Híbrido, em que a empresa continua no Simples mas apura IBS e CBS pelo regime regular. Selecione o regime no formulário para registrar o cenário.',
      },
    ],
  },
  {
    slug: 'simples-hibrido-preco',
    titulo: 'Simples Híbrido: como precificar em 2027',
    descricao:
      'Entenda o Simples Híbrido e simule o impacto no preço de venda e no crédito do cliente PJ com CBS e IBS.',
    kicker: 'Simples Híbrido',
    h1: 'Simples Híbrido: como precificar em 2027',
    intro:
      'No Simples Híbrido a empresa continua no Simples Nacional, mas apura IBS e CBS pelo regime regular. Isso muda a formação de preço e o crédito que o cliente recebe. Veja como simular.',
    secoes: [
      {
        titulo: 'O que muda no Simples Híbrido',
        paragrafos: [
          'A empresa permanece no Simples para os demais tributos, mas passa a destacar IBS e CBS como no regime regular. Na prática, o preço de venda ganha um componente de tributo por fora, e o comprador PJ passa a ter crédito destacado.',
          'Isso pode ser vantajoso para quem vende para outras empresas: o crédito melhora a competitividade. Para quem vende ao consumidor final, o efeito é de aumento de preço se a margem for mantida.',
        ],
      },
      {
        titulo: 'Precificar sem perder margem',
        paragrafos: [
          'O cálculo é o mesmo do regime regular: preço = líquido desejado × (1 + alíquota). O que muda é a alíquota efetiva aplicável ao seu caso e a forma de apuração.',
          'Use a calculadora com o regime "Simples Híbrido" e, se tiver, informe a alíquota do seu contador. Compare o preço sugerido com o preço atual antes de decidir o reajuste.',
        ],
      },
    ],
    faq: [
      {
        pergunta: 'O Simples Híbrido é obrigatório?',
        resposta:
          'Não. É uma opção. A decisão depende do perfil de clientes, do crédito que você consegue gerar e da sua cadeia de custos. O simulador ajuda a comparar cenários de preço, mas a escolha do regime é do contador.',
      },
      {
        pergunta: 'Quem vende para consumidor final deve usar?',
        resposta:
          'O ganho de crédito é mais relevante quando o comprador é pessoa jurídica. Para consumidor final, avalie com cuidado: o destaque do tributo pode exigir reajuste de preço.',
      },
    ],
  },
  {
    slug: 'cbs-2027-preco',
    titulo: 'CBS em 2027: o que muda no seu preço de venda',
    descricao:
      'A CBS entra cheia em 2027 e substitui PIS/COFINS. Veja o impacto no preço de venda e simule produto por produto.',
    kicker: 'CBS 2027',
    h1: 'CBS em 2027: o que muda no preço de venda',
    intro:
      'Em 2027 a CBS passa a ser cobrada integralmente e o PIS/COFINS são extintos. O tributo deixa de ser embutido e passa a ser destacado por fora, o que obriga a revisar a tabela de preços.',
    secoes: [
      {
        titulo: 'O que acontece em 2027',
        paragrafos: [
          'A CBS substitui PIS e COFINS. Em 2026 houve apenas um ano de teste, com alíquotas reduzidas e compensação. A partir de 2027 a cobrança é cheia, e o IPI é zerado para a maioria dos produtos, exceto os da Zona Franca de Manaus.',
          'O IBS ainda fica em alíquota de teste em 2027 e 2028, e a substituição de ICMS e ISS acontece de forma gradual entre 2029 e 2032, até a extinção em 2033.',
        ],
      },
      {
        titulo: 'O efeito no preço',
        paragrafos: [
          'Como o tributo é por fora, o preço de tabela precisa subir para manter o líquido. O reajuste percentual tende a se aproximar da alíquota efetiva, mas o número exato depende do seu custo e da margem desejada.',
          'Para o cliente PJ, parte desse aumento volta como crédito. É por isso que comparar apenas o preço bruto pode levar a uma decisão errada.',
        ],
      },
    ],
    faq: [
      {
        pergunta: 'A CBS é a mesma coisa que PIS/COFINS?',
        resposta:
          'A CBS substitui os dois tributos, mas com lógica de valor agregado e não cumulatividade ampla. A alíquota e a base de cálculo mudam, então o impacto no preço não é uma simples troca de percentual.',
      },
      {
        pergunta: 'O IBS já é cobrado em 2027?',
        resposta:
          'Sim, mas em alíquota de teste reduzida. A cobrança cheia e a substituição de ICMS/ISS ocorrem de forma gradual até 2033.',
      },
    ],
  },
  {
    slug: 'credito-ibs-cliente-pj',
    titulo: 'Crédito de IBS/CBS para cliente PJ: como calcular',
    descricao:
      'Entenda como o crédito de IBS e CBS funciona para o comprador pessoa jurídica e por que o reajuste pode não encarecer a compra.',
    kicker: 'Crédito PJ',
    h1: 'Crédito de IBS/CBS para cliente PJ: como calcular',
    intro:
      'Com o tributo destacado na nota, o comprador pessoa jurídica pode apropriar crédito. Isso muda a negociação de preço: um reajuste bruto pode custar menos do que parece para o cliente.',
    secoes: [
      {
        titulo: 'Como o crédito é formado',
        paragrafos: [
          'O valor do tributo destacado na operação é o crédito do comprador. Se o preço é 110,50 com alíquota de 10,5%, o crédito é 10,50 — desde que o comprador esteja no regime que permite apropriação.',
          'Na calculadora, o crédito aparece na coluna "Crédito p/ cliente PJ". Ele é calculado sobre o líquido desejado, não sobre o preço bruto.',
        ],
      },
      {
        titulo: 'Por que isso importa na negociação',
        paragrafos: [
          'Se você vende para outra empresa, o preço relevante para ela é o preço líquido de crédito. Um reajuste de 10,5% pode não representar aumento de custo para o cliente, dependendo do regime tributário dele.',
          'Mostrar esse número no orçamento reduz a objeção de preço e diferencia quem entende a reforma de quem só repassou o percentual.',
        ],
      },
    ],
    faq: [
      {
        pergunta: 'Todo cliente PJ gera crédito?',
        resposta:
          'Não. Depende do regime e da atividade do comprador. Empresas no Simples, por exemplo, podem não aproveitar o crédito da mesma forma que empresas no regime regular.',
      },
      {
        pergunta: 'O crédito é o valor cheio do tributo?',
        resposta:
          'O crédito corresponde ao tributo destacado na operação, observadas as regras de apropriação aplicáveis ao comprador. A calculadora mostra o valor destacado como referência.',
      },
    ],
  },
  {
    slug: 'pis-cofins-extintos-preco',
    titulo: 'PIS/COFINS extintos em 2027: efeito no preço de venda',
    descricao:
      'PIS e COFINS deixam de existir em 2027. Veja o que muda no preço, na margem e no crédito com a entrada da CBS.',
    kicker: 'PIS/COFINS',
    h1: 'PIS/COFINS extintos em 2027: o efeito no preço de venda',
    intro:
      'A extinção de PIS e COFINS não é uma redução de carga: é uma troca de modelo. A CBS entra com lógica de valor agregado e o preço precisa ser recalculado.',
    secoes: [
      {
        titulo: 'Troca de tributo, não de carga',
        paragrafos: [
          'PIS e COFINS saem; a CBS entra. A alíquota de referência muda e a não cumulatividade é ampla, o que altera o custo efetivo dependendo da sua cadeia de compras e vendas.',
          'Por isso, copiar a alíquota antiga para a nova tabela é o erro mais comum. O cálculo precisa considerar o crédito e o regime do cliente.',
        ],
      },
      {
        titulo: 'O que fazer agora',
        paragrafos: [
          'Levante os produtos de maior volume, simule o preço com a alíquota da CBS e compare com o preço atual. Depois valide a alíquota efetiva com o contador antes de publicar a nova tabela.',
          'A calculadora faz a conta por produto e gera um PDF para levar à conversa com o contador.',
        ],
      },
    ],
    faq: [
      {
        pergunta: 'Meu preço vai cair com a extinção do PIS/COFINS?',
        resposta:
          'Não necessariamente. A CBS substitui os tributos com outra base e outra alíquota. O efeito no preço depende do seu custo, da cadeia de crédito e do regime.',
      },
      {
        pergunta: 'E o ICMS e o ISS?',
        resposta:
          'Continuam existindo durante a transição: o IBS os substitui gradualmente entre 2029 e 2032, com extinção em 2033.',
      },
    ],
  },
];
