# Novidades

[English](../CHANGELOG.md) · **Português**

## 2.0 — a calculadora no campo de valor, "Me devem", os seus ícones e o "Aprender o Cryo" animado

**Primeiro as correções**
- **Contas fixas não travam mais** (issue #15): Planejar › Contas fixas e o sino do Início abrem na hora. O Cryo perguntava ao cofre do Android sobre cada lançamento recente enquanto desenhava a tela; agora ele faz isso por trás, uma vez para cada descrição
- **Backup em que dá para confiar.** O arquivo único do backup nunca fica sem uma cópia inteira:
  - na pasta, o arquivo novo é gravado ao lado do antigo e lido de volta antes de substituir;
  - na nuvem, uma cópia do que estava lá fica no celular até o arquivo novo ser lido de volta inteiro.

  Se outra coisa mexeu no arquivo (outro celular, um envio cortado no meio), o Cryo pausa aquele destino e pergunta a você, com "Conferir e decidir", em vez de gravar por cima. Dá também para usar "Salvar uma cópia" do que ele guardou. Um arquivo com senha cortado no meio é "danificado", nunca "de outra senha". O backup e a planilha salvos à mão só dizem "salvo" depois que o Cryo lê o arquivo de volta. As cópias antigas da pasta só são apagadas quando o Cryo prova, pelo conteúdo, que foi ele que as gravou
- **"Esconder valores" esconde mais**: a linha da fatura do cartão paga em parte, as barras dos 6 meses e o calendário de calor em Análises (também para o leitor de tela), o painel do mês com o "Remanejar" e os três blocos do alto de Contas fixas
- **Conta arquivada nunca paga nada**: as folhas de pagar, o "Paguei" das Previstas, os botões do aviso e a fatura dita por frase usam sempre uma conta que você ainda usa
- **Correções menores**:
  - em árabe, o valor fica numa linha só;
  - o bloco do orçamento mostra a chance de passar inteira;
  - o calendário mostra a data inteira (em português, o ano saía cortado);
  - a meta tem um valor por mês só: o mesmo na folha dela, no "Guardar" e na previsão, e ele não muda depois que você guarda a parte do mês;
  - as sugestões das contas fixas ("É este", "Juntar") conferem de novo antes de gravar;
  - importar e desfazer uma importação gravam tudo ou nada;
  - só a linha marcada fica com o outro lado de uma transferência;
  - o campo do emoji só aceita emoji;
  - "Virar conta fixa", em Simular compras, mostra o total e a diferença antes do "Salvar";
  - mudar só a arrumação de uma tela agora faz o backup automático gravar;
  - os caminhos de menu das mensagens usam os nomes de verdade das telas em japonês, chinês e hindi.

**Novidades**
- **Calculadora em todo campo de valor**: o botãozinho no canto abre as teclas de calculadora do próprio Cryo, com a conta que você digitou e o resultado ao vivo ("32,50 + 18,90" dá "R$ 51,40"); "Usar R$ 51,40" põe o valor no campo. Vezes e dividido vêm antes, e a porcentagem funciona como no celular (100 + 10% = 110)
- **"Me devem"** (issue #3): Planejar › Dívidas agora tem "Eu devo | Me devem". Cada pessoa mostra quanto falta receber e o combinado, com "Recebi", "Emprestei mais" e "Atualizar saldo", cada um com o desfazer.
  - Emprestar não é gasto, e receber de volta não é renda: nenhum dos dois conta no que saiu, no que entrou nem nos orçamentos. Eles têm uma linha própria no fim do mês, e "A receber" aparece no seu patrimônio.
  - No formulário do lançamento, o dinheiro que saiu de uma conta pode virar "Emprestei", e o que entrou pode virar "Recebi de volta".
  - Banco de dados na versão 7 e backup na versão 3. Os backups antigos continuam abrindo, e as versões antigas do Cryo recusam o backup novo com a mensagem de sempre.
- **Os seus ícones**: 84 ícones em 10 grupos ("Trocar o ícone" em cada categoria), ou **qualquer emoji do seu teclado**, pintado na cor da categoria. **15 categorias sugeridas** em Ajustes › Categorias, cada uma com o + e o desfazer; quem instala agora já começa com elas
- **"Aprender o Cryo" animado**: 11 lições agora mostram um filminho feito com as telas do próprio Cryo. Um dedo toca, a câmera dá zoom no que importa, e cada passo tem uma legenda.
  - Ele usa os seus dados. Quando falta alguma coisa, os dados de exemplo completam só na memória, e nada é gravado.
  - Dá para pausar, voltar um passo ou "Ver de novo". Na dica do dia, "Me mostra como" toca a demonstração e "Ir para" abre a funcionalidade.
  - Três lições novas: a calculadora, Simular compras e "Me devem".
  - Com as animações desligadas ou o leitor de tela ligado, os passos ficam parados, com "Anterior" e "Próximo".

## 1.9 — as mudanças na hora, simular compras, notas no lançamento e Planejar em cinco partes

**Primeiro as correções** (achadas no teste da 1.8; várias vinham de versões anteriores)
- **As mudanças aparecem na hora.** Um ajuste, a língua, a moeda ou "Esconder valores": o app inteiro acompanha na mesma hora, sem precisar sair da tela, limpar o cache ou forçar a parada do Cryo. Cada ajuste agora tem uma fonte só, e toda tela aberta fica sabendo da mudança
- **A língua acompanha você**, trocada no Cryo, no celular ou na página de idioma dos apps do Android 13+: as frases do Cryo, os canais de aviso, o widget e a notificação do modo compras mudam juntos
- **O teclado não cobre mais o que você escreve** (issue #10): o "Anotar por frase" no fim do Início e toda lista com campo de texto abrem espaço para ele
- **A carteira de dinheiro nunca fica negativa.** Ela funciona como a carteira do bolso: entrou, soma; saiu, tira. Se saiu mais do que foi anotado, ela mostra zero e o extrato dela marca o que faltou anotar; editar a conta corrige pelo saldo inicial ou com um "Ajuste do saldo" de hoje
- **Importação**: um arquivo sem movimentações (só com o nome das colunas) agora explica como exportar de novo, em vez de prender você em "Escolher colunas"; "Escolher colunas" mostra o Identificador (opcional); e o relatório da leitura de um arquivo que não deu para ler leva o começo do arquivo (anonimizado na versão anônima), para que um PDF ou OFX que falhe possa ser consertado
- **O horário do lembrete**: a folha abre com o relógio pronto, as sugestões só mexem no relógio e nada é salvo antes do "Salvar"; qualquer hora e minuto, no relógio de 12 ou de 24 horas, conforme a língua
- "Esconder valores" agora esconde também os valores das frases do Cryo na central de avisos e no destaque do Início; o primeiro som toca; e o aviso da permissão das notificações some assim que você volta dos Ajustes do Android

**Novidades**
- **Simular compras**: anote uma ou várias compras que você pensa fazer (no cartão ou na conta, à vista ou parceladas, neste mês ou até dois anos à frente) e veja na hora se elas cabem no fim do mês: "Cabe: no fim de dezembro sobram R$ 200" ou "Não cabe… Em 3 parcelas no cartão, cabe". "Como cheguei nesse número" mostra cada mês com e sem as compras, os orçamentos, as faturas do cartão e quanto o parcelado custa a mais. Nada é gravado; quando você decidir, "Lançar" ou "Virar conta fixa" abre o formulário já preenchido. É o atalho "Simular" do Início, logo depois de "Lançar", e um botão em Planejar › Orçamentos
- **Notas no lançamento** (issue #12): "Adicionar nota" na folha do lançamento rápido; no Extrato, o lançamento com nota mostra o iconezinho de nota e o começo dela
- **Botão do meio da barra** (issue #11): em Ajustes › Aparência, escolha Voz (como sempre: tocar fala, segurar escreve) ou Escrever (+): tocar escreve, segurar fala
- **Transferência entre as suas contas na importação**: a linha que parece ir para (ou vir de) outra conta sua pergunta "Isso foi para a sua conta X?". Com "Sim", ela entra como transferência, que não conta como gasto nem como renda; se o outro lado já estava no Cryo, ele vira essa transferência, sem um lançamento repetido. A resposta vale para os próximos extratos e fica guardada só como uma impressão digital codificada, nunca como o número do documento
- **Planejar em cinco partes**: Orçamentos · Contas fixas · Metas · Investimentos · Dívidas, numa fileira de caixinhas quadradas de cantos redondos. Investimentos e Dívidas saíram da Carteira, que fica com o Patrimônio, as Contas e os Cartões; as linhas do Patrimônio levam à parte certa, e o Voltar traz de volta

## 1.8 — as suas cores, datas festivas, um widget com cara nova e o Voltar com memória

**As suas cores**
- **Cor do tema**, em Ajustes › Aparência: 10 cores prontas (Gelo, o azul de sempre, e também Oceano, Menta, Floresta, Lavanda, Ameixa, Rosa, Coral, Âmbar e Grafite), as **cores do papel de parede** (Android 12+) ou **uma cor sua**, escolhida pelo tom e pela intensidade, com a prévia no claro e no escuro na hora. O app inteiro acompanha, inclusive o bloqueio, a apresentação e as ilustrações. O texto continua sempre legível, e o verde e o vermelho do dinheiro, os avisos e o calendário de calor não mudam, porque têm significado
- **O ícone acompanha a cor**: cada cor pronta tem o seu ícone do Cryo, trocado quando você sai do app (o Android pode tirar o atalho da tela inicial por um instante; o Cryo avisa). Dá para desligar
- **Animações do app** ganhou chave própria, separada das animações das datas festivas

**Datas festivas** (Natal de 1 a 26 de dezembro e Réveillon de 27 de dezembro a 6 de janeiro, em todas as línguas)
- **Enfeites** leves no alto do Início: pinheiros, doces e presentes no Natal; corações, abraços e presentes no Réveillon
- **O Papai Noel com o trenó** atravessa o alto do Início de vez em quando (no máximo 2 vezes por dia, em hora sorteada) e **fogos** saem na primeira abertura de cada dia do Réveillon, com sininhos e estalinhos bem baixinhos
- Cada parte tem a sua chave em Ajustes › Aparência › Datas festivas, e "Ver como fica" mostra em qualquer dia. O **ícone de época** é opcional (começa desligado)

**Widget com cara nova**
- Inspirado no widget de clima da Samsung: degradê na cor do tema, o número grande no alto, o símbolo do Cryo ao lado e um segundo número embaixo (quanto dá por dia, ou a próxima conta). Desenhos novos para 2×1, 2×2, 4×1, 4×2 e 4×4

**Coisas menores**
- **O fluxo do dinheiro ganhou a terceira vista, Pizza**, com os gastos por categoria (o bloco separado saiu); tocar numa fatia abre as movimentações dela
- **Adicionar cartão de crédito de dentro da conta**: ele já vem com aquela conta para pagar a fatura
- **"Como vou fechar o ano?"** não prende mais o dedo quando você rola a tela: toque em "Mexer no gráfico" (o dedinho que se mexe) para arrastar e pinçar, e em "Pronto" para travar de novo
- **Apoiar o Cryo** agora tem o GitHub Sponsors e o Buy Me a Coffee
- **Aprender o Cryo** e "Como usar o Cryo" viraram um item só: o passeio fica lá dentro
- **O modo privacidade funciona também sem o bloqueio do app**

**Correções**
- O Voltar não tinha memória: depois de tocar numa parte do fluxo do dinheiro (que abre o Extrato), o Voltar ia direto ao Início em vez de voltar para Análises. Agora ele segue o caminho que você fez
- Passar o dedo por cima do gráfico do ano mexia o gráfico e travava a rolagem

## 1.7 — widget na tela inicial, bloqueio do seu jeito, arrastar entre as abas e telas que você organiza

**Bloqueio e privacidade** (pedido de quem usa, issues #6 e #7)
- **Bloquear de novo no tempo que você escolher**, em Ajustes › Privacidade e segurança: Na hora, depois de 1, 5 ou 15 minutos fora do Cryo (1 minuto continua o padrão). "Na hora" pede a cada volta, inclusive depois de apagar a tela. Voltar do que o próprio Cryo abriu (escolher um arquivo para importar ou restaurar, o navegador do modelo de voz, compartilhar) tem 5 minutos de folga, para uma importação não ficar pela metade
- **Modo privacidade**: com o bloqueio ligado, prints, gravações e o compartilhamento da tela do Cryo saem pretos, como nos apps de banco. Começa desligado; no Android 12 ou anterior essa proteção já vem ligada junto com o bloqueio

**Widget na tela inicial**
- **Os seus números do Cryo na tela inicial, do tamanho que você quiser**: pequeno mostra um número, médio acrescenta uma linha, grande mostra tudo o que você escolheu e um botão "Lançar". Ele se arruma sozinho conforme você aumenta ou diminui
- **Você escolhe o que aparece**: o número principal (Fim do mês, Saldo em contas, Quanto resta do orçamento Geral ou Patrimônio) e as linhas de baixo (Próximas contas, Orçamentos, Metas, o botão "Lançar"). Cada widget tem a sua escolha; segure o widget para editar de novo (Android 12+)
- Os mesmos números do app, atualizados assim que algo muda. Tocar abre o Cryo, que continua pedindo o desbloqueio; "Lançar" abre o campo de escrever o lançamento. O widget mostra os valores mesmo com o bloqueio ou o "Esconder valores" ligados: ele fica à vista na tela inicial
- Com a cara do Cryo, cantos arredondados e as cores do tema (as do papel de parede no Android 12+), claro e escuro, na sua língua e na sua moeda

**Andar mais rápido pelo app**
- **Arraste para os lados** para ir à aba vizinha, e entre Orçamentos, Contas fixas e Metas em Planejar. As bordas da tela continuam do gesto de voltar do Android, e as listas e gráficos que andam de lado funcionam como antes
- **Organize cada tela**: no fim do Início, de Análises, de Planejar e da Carteira, "Organizar esta tela" deixa você segurar e arrastar os blocos para a ordem que quiser e esconder os que não usa (pelo menos um fica à vista). No Início, os blocos da grade também. "Voltar ao padrão" desfaz, e a arrumação vai junto nos backups

**Análises** (pedido de quem usa)
- **A saúde financeira sempre no topo**, em qualquer mês escolhido (a nota é de agora, não do mês escolhido)
- **O fluxo do dinheiro numa caixa só**, com Entrou, Saiu e Sobrou e duas vistas à escolha, **Barras** ou **Funil**. O funil agora é um funil de verdade, saltado: começa com o dinheiro do mês e vai estreitando conforme cada parte sai, até o que sobrou, com de onde o dinheiro veio em cima. O Cryo lembra a vista que você escolheu
- **Toque para ver as movimentações**: nas duas vistas, tocar numa parte abre o Extrato filtrado por aquela categoria, naquele mês. Investimentos abre a Carteira, Metas abre Planejar › Metas, Dinheiro emprestado abre Dívidas e "Outras categorias" abre as saídas do mês
- **O calendário de calor nas cores da temperatura**: azuis nos dias de pouco gasto, depois amarelo, laranja e vermelho conforme o gasto cresce, comparando com o seu próprio dia típico daquele mês; as mesmas cores no claro e no escuro, qualquer que seja o papel de parede

**Correções**
- Depois do primeiro desbloqueio o app ficava aberto: sair e voltar logo, ou apagar e acender a tela, nunca pedia de novo (issue #6). Agora ele segue o tempo que você escolheu
- No Android 13 ou mais novo não havia como impedir que prints e gravações mostrassem os seus dados (issue #7): o modo privacidade faz isso
- A voz podia fechar o app quando o texto ouvido trazia uma quebra de linha incomum
- O calendário de calor mostrava as iniciais dos dias da semana em português em todas as línguas
- Com "Esconder valores" ligado, o desenho do fluxo do dinheiro ainda mostrava o total, e o leitor de tela lia todos os valores
- Antes de cada versão, todas as telas agora são abertas sozinhas sem dado nenhum, com os dados de exemplo, com os valores escondidos, no escuro, em árabe e com a letra em 200%: um travamento é pego antes de chegar a você

## 1.6 — visual novo, o fim do mês real, quatro línguas novas e o ano pela frente

**Visual novo, mais calmo e fácil de ler** (pedido de quem usa)
- **Início em blocos**: o mês num cartão largo na cor do resultado, com quanto dá por dia; cartões, contas, orçamentos, dívidas, investimentos e metas em blocos de duas colunas, cada um com um número e uma linha curta; as últimas movimentações embaixo
- **Central de avisos**: um **sino** no Início mostra quantos avisos importantes são novos. Lá dentro, três grupos nas cores pastel da prioridade: Precisa de atenção, Nos próximos dias e O Cryo percebeu. Cada aviso abre a tela certa, e nada é dito duas vezes. O Início mostra **no máximo um destaque**, o mais importante e novo; o × dispensa, e o sino guarda o resto
- **Cores pastel por prioridade**: rosa para alerta, pêssego para atenção, menta para o que está bem e azul-gelo para informação — só onde algo pede você, para chamar o olho, com a mesma profundidade de antes
- **Menos para ler**: as explicações começam fechadas, numa linha com setinha
- **Análises**: o fim do mês primeiro, os últimos 6 meses logo abaixo, "Como vou fechar o ano?", a saúde financeira, o fluxo do dinheiro em blocos (entrou, saiu e sobrou; de onde veio e para onde foi, com barras — o desenho do fluxo fica a um toque) e as 4 maiores categorias
- **Planejar**: o orçamento **Geral**, quanto da renda você pode gastar no mês (o Cryo sugere a renda fixa menos o que vai para as metas, e você muda; ele mostra quanto já está dividido entre as categorias e avisa quando elas somam mais). Orçamentos e metas em blocos; contas fixas com três blocos no topo (a pagar, pagas, total do mês), as pagas fechadas com setinha e "O que se repete" no fim; a previsão de metas agora mora em Planejar › Metas
- **Ajustes por tipo**: perfil, aparência, idioma e moeda, segurança e privacidade (com a senha dos backups), lembretes, lançamentos (conta principal numa folha, categorias), voz (uma linha que abre Ajustes › Voz) e seus dados; "Apagar todos os dados" fica sozinho


**Modelo de voz fora do app** (assim o Cryo pode entrar no F-Droid, e o app caiu de uns 65 MB para uns 9 MB)
- Na primeira vez que você toca no microfone, o Cryo explica e abre o navegador no arquivo do modelo (o mesmo que vinha dentro do Cryo até a 1.5). Depois é só escolher o arquivo baixado: o Cryo copia para a pasta dele e só aceita um dos seis modelos oficiais do Whisper, conferindo o tamanho e o SHA-256. Ajustes › Voz › Modelo de voz mostra o modelo em uso, troca ou remove. O Cryo continua sem permissão de internet: quem baixa é o navegador
- Sem modelo, a voz usa o reconhecedor do próprio celular

**O fim do mês real**
- O número do fim do mês agora é **renda menos despesas**, só com o que já aconteceu e o que é fixo — **nada estimado**. Renda: o que já entrou mais a renda fixa que ainda vem (contas fixas de entrada, entradas agendadas e o salário que o Cryo reconhece pelo histórico, no valor de sempre). Despesas: contas fixas (pagas e a pagar), metas e investimentos (o guardado no mês e o que falta guardar neste mês para as metas com prazo), dívidas e parcelas, despesas variáveis já feitas e saídas agendadas. Conforme as despesas entram, o número cai
- É o mesmo no Início e em Análises e sempre a soma das linhas de "Como cheguei nesse número". Dinheiro que entrou uma vez (uma venda no mês passado) não conta mais como se fosse entrar de novo

**Orçamento pela renda**
- Planejar › Orçamentos › **Planejar pela renda**: a renda fixa (o Cryo sugere o que achou, como o salário) e, se quiser, a variável (contando o mês mais fraco). A divisão 50/30/20 é um ponto de partida ajustável; os limites por categoria partem do que você costuma gastar, encolhem juntos quando não cabem e nunca ficam abaixo das contas fixas. Nada muda até você tocar em "Usar estes limites"
- Para onde vai o guardar, só por **tipo** (nunca produto nem banco): reserva de emergência (6 meses do essencial, com quanto falta), objetivos com prazo, longo prazo
- **Orçamento × contas fixas**: quando as contas fixas de uma categoria não cabem no orçamento, o Cryo sugere ajustar (ao salvar a conta fixa e no topo de Orçamentos). A conta que não é mensal entra só no mês dela, como ajuste daquele mês. "Agora não" esconde até as contas mudarem, e dá para trocar a conta fixa de categoria ou criar uma nova

**O ano pela frente**
- **"Como vou fechar o ano?"**: o saldo até 31 de dezembro (e, a partir de outubro, também o ano que vem), com a faixa de 8 em 10 cenários — contas que não são mensais, faturas, parcelas, dívidas, orçamentos planejados e o ritmo. Na primeira vista o gráfico dá um zoom até os sinais vermelhos que pulsam: o primeiro dia em que a conta pode ficar negativa, o dia mais apertado e cada conta grande que não é mensal. Depois é arrastar e aproximar à vontade; "Ver o período todo" volta. Ocupa o lugar de "Próximos meses"
- **Previsão de metas**, em Planejar › Metas: no ritmo de agora, as metas cabem? A sobra prevista vai primeiro para as metas de prazo mais perto: "no prazo", "chega em março, 2 meses depois do prazo" ou "não sobra para ela", e quanto faltaria por mês

**Extrato e contas fixas** (pedidos de quem usa)
- **Cada lançamento mostra a conta**: uma bolinha na cor da conta ou do cartão e o nome em destaque, num extrato só com todas. **"Todas as contas"** filtra o Extrato por uma conta ou cartão, e o resumo do topo passa a ser o dela
- **Extrato da conta**: a tela da conta virou um extrato por mês, agrupado por dia, com o saldo depois de cada lançamento e no fim do dia, como o do banco — com filtros e busca
- **Agendado com cara de agendado**: fundo de outro tom e um reloginho
- **"Previstas"** no Extrato lista as contas fixas do mês ainda não pagas, com o total e três ações: Já paguei, Ajustar (outro valor, conta ou dia) e **Pular este mês** (a academia que não cobra nas férias). O mês pulado sai da lista, dos avisos e das previsões; "Voltar a contar" desfaz
- **Data "Último: …"**: o último dia usado fica a um toque, e o lançamento aberto pela tela da conta já começa nele — bom para lançar um extrato antigo. A compra nova pela tela do cartão entra na fatura que estava na tela

**Línguas**
- **Russo, ucraniano, árabe e hebraico**, com rublo, grívnia, shekel, rial saudita, dirham e libra egípcia. Árabe e hebraico da direita para a esquerda, e o árabe com os algarismos 0–9 do banco e do teclado. Registro por frase e voz e importação de extratos nas 14 línguas

**Correções**
- A lista de idiomas (Ajustes › Idioma e moeda) não fica mais tremendo; toda folha do app passa por um componente que não fica preso embaixo da barra de status
- Banco de dados versão 6: os meses pulados das contas fixas. Os dados de quem já usa ficam exatamente como estavam
- **De uma auditoria independente do código** (cada correção tem um teste que falha no código antigo):
  - Um salário (ou assinatura) agendado não apaga mais a recorrência inteira da previsão de 12 meses e do ano: ele substitui só a ocorrência que cobre
  - Um pagamento de dívida agendado cobre a parcela de vencimento mais perto dele, e só dentro do período da previsão: um pagamento de março não esconde mais a parcela de dezembro, e nada conta duas vezes
  - Importação de extratos: duas compras de mesmo valor na mesma fatura não viram uma só (só a parcela casa pela fatura), e cada linha fica com o lançamento de data mais perto, não com o primeiro do arquivo
  - Um backup sem senha com a palavra "cipher" nos dados (uma conta com esse nome) abre sem pedir senha
  - Voz: fechar o modelo sempre espera a conta em andamento, e nenhuma chamada chega a um modelo já solto; o modelo baixado é conferido de novo pelo SHA-256 no primeiro uso de cada abertura do app, uma cópia interrompida não deixa arquivo para trás e um modelo bom que não abre (falta de memória) não é mais apagado

## 1.5 — voz no celular, motor financeiro, avisos inteligentes e contas fixas que se acertam com o extrato

Tudo o que foi feito depois da 1.4, numa versão só. Continua tudo rodando no seu celular, sem internet.

**Visual novo**
- **Ícone novo**: o C quadrado, agora dourado, com espessura e um fio de luz
- **Profundidade em todo o app**: cartões suaves sobre um fundo agrupado, listas agrupadas, botão principal com volume e uma vibração leve ao toque
- Ilustrações do próprio Cryo no lugar dos emojis de teclado; fonte grande (200%) conferida nas telas principais

**Anotar mais depressa**
- **Voz entendida no próprio celular** (Whisper, rodando no aparelho; o áudio nunca vira arquivo): uma tela de "eco" mostra as palavras enquanto você fala. Entende números por extenso, correções ("32, não, 35"), os seus apelidos e vários lançamentos numa frase só. Celulares que não conseguem rodá-lo usam o reconhecedor do próprio aparelho, sem internet
- **O botão de voz fica no meio da barra de baixo**, em todas as abas: tocar = falar, **segurar = escrever**

**Entender o seu dinheiro**
- **Motor financeiro**: descobre sozinho o que se repete (salário, aluguel, assinaturas, preço novo, atraso), mostra os próximos 3, 6 e 12 meses, aponta o que está fora do padrão e cobranças repetidas, dá a nota da saúde financeira (0 a 100, em seis partes), os juros embutidos nas dívidas com um plano para quitar, o rendimento real dos investimentos e quando cada meta chega lá
- **Previsão do mês com uma faixa que cumpre o que promete**: vários métodos simples, pesados por quanto cada um teria acertado nos seus próprios meses passados. "Entre X e Y, em 8 de cada 10 cenários" é conferido no seu passado antes de aparecer, e a previsão conta o que mais pesou
- **Orçamentos**: como cada categoria deve fechar o mês e a chance de passar do limite, um painel do mês e **remanejar o limite entre categorias só neste mês**
- **Investimentos, "se continuar como foi"**: onde eles podem estar em 1, 3 e 5 anos com os seus aportes de sempre

**Avisos que ajudam, sem chatice**
- **Avisos inteligentes, um de cada vez**: conta que vence amanhã (com **Já paguei** e **Lembrar amanhã** na própria notificação), orçamento perto do limite, fatura que fecha, dia do salário, resumos da semana e do mês. No máximo um aviso comum por dia, só em dois horários
- **Lembrete do dia** no horário que você escolher, só se nada foi anotado
- **Notificações animadas**, com uma figurinha desenhada para cada situação, e **modo compras ao vivo** (atualizações ao vivo do Android 16 e a Now Bar da One UI 8)
- **Momentos de comemoração**: meta alcançada, orçamento em 80% ou estourado (com a dica de onde cobrir), sequência de dias anotando, como o mês passado fechou
- **Sons do próprio Cryo**, suaves e abafados, com um fio do cristal de gelo por cima. Seguem o modo silencioso do celular e dá para desligar

**Contas fixas, cartões e o extrato do banco**
- **As contas fixas se acertam com o extrato**: ao importar, o Cryo reconhece a linha que paga uma conta fixa ("NETFLIX.COM 59,99" é a sua Netflix), liga a ela em vez de criar um segundo lançamento, e a conta fixa aparece como paga. A previsão não conta mais essa conta duas vezes
- **Arrumar o que já tinha sido importado**: Planejar › Contas fixas mostra as sugestões "pagamentos encontrados" e "pagas em dobro", um toque cada, sempre com desfazer. "Já paguei" procura o pagamento no extrato antes de criar outro, e desfazer nunca apaga um lançamento importado
- **Criar a conta fixa depois**: cadastre a conta fixa e o Cryo pergunta se os lançamentos que você já tem são ela. Ele também aprende o apelido que o banco usa ("DEB AUT CIA ENERG" = Luz), guardando só um código
- **Estorno no cartão de crédito, à mão** (pedido de quem usa): botão **Estorno** na tela do cartão, ou escolha o cartão numa receita. O estorno diminui a fatura, e editar um estorno o mantém no cartão
- **Total da fatura batendo com o banco** (pedido de quem usa): editar uma compra do cartão não a muda mais de fatura. Dá para **escolher a fatura** de uma compra, de um estorno ou de um pagamento, e **Ajustar total** lança a diferença para o que o banco mostra como um ajuste à vista, que dá para apagar

**Do seu jeito**
- **Seu perfil**: a bolinha do Início é um botão que abre o painel do perfil (no lugar da engrenagem). Use a sua inicial, um desenho do Cryo, um emoji ou **uma foto sua** (escolhida pelo seletor de fotos do Android, sem permissão nova; fica só neste celular)
- **"Aprender o Cryo"**: um guia local que percebe o que você ainda não usa e mostra uma dica por vez, no máximo uma por dia e três por semana, com **Me mostra** (abre a tela certa e destaca o ponto) e **Agora não**. Uma lista com as 18 lições mostra o que você já usa. São regras simples rodando no celular, sem IA; o guia só guarda contagens e datas

**Protegido**
- **Backup com senha** (opcional, AES-256): a senha é pedida ao restaurar e nunca fica guardada. Os lembretes não mostram nome nem valor na tela de bloqueio
- **Bloqueio mais firme**: toda abertura do zero pede o desbloqueio, e ligar o bloqueio confirma uma vez. No Android 8 a 12, com o bloqueio ligado, o app não aparece em capturas de tela nem nos apps recentes
- **Correções de uma revisão do código inteiro**: backup protegido nunca é gravado sem proteção, arquivo de backup estragado ou grande demais é recusado com uma mensagem clara, e a planilha exportada não roda fórmulas escritas em descrições
- Todo erro já corrigido agora tem um teste que falha se ele voltar (cerca de 940 testes automáticos)

- **Nem toda conta fixa é mensal** (pedido de quem usa): escolha o ritmo — todo mês, a cada 2, 3 ou 6 meses, ou uma vez por ano (IPVA, seguro, assinatura anual) —, o primeiro vencimento, em quantas parcelas paga cada ciclo, o preço à vista para ver quanto o parcelamento cobra de juros, e até quando a conta vale. Modelos na sua língua preenchem nome, ritmo e dia
- **Escolher qualquer fatura do cartão**: os chips mostram as vizinhas e "Outra…" abre a lista inteira do cartão, com o total de cada uma, para a compra antiga cair no mês em que o banco pôs
- **A previsão responde em uma frase** se a conta fica negativa, a partir de quando, e qual o menor saldo previsto
- **Apoiar o Cryo**: Ajustes › Sobre leva ao Buy Me a Coffee. O app continua sem permissão de internet — quem abre a página é o navegador
- A barra de desfazer não cobre mais o botão "+", e os botões flutuantes passaram a ter nome para o leitor de tela
- Banco de dados versão 5: as contas fixas ganharam ritmo, parcelas, preço à vista e prazo. As que já existem continuam mensais, do mesmo jeito

- **Saldo igual ao do banco, sozinho**: o extrato só traz o que se mexeu no período; o que já estava na conta é o saldo inicial dela. O leitor de PDF passa a ler o saldo do começo e o do fim, a importação acerta o saldo inicial da conta sozinha (sem criar lançamento) e a tela final mostra as etapas como o banco — saldo antes, entradas, saídas, saldo no fim — ao lado do saldo do Cryo no mesmo dia, com desfazer. Vale também para o OFX (o saldo de antes é deduzido do saldo do próprio arquivo), e reabrir um extrato que já está no Cryo acerta o saldo sem importar nada de novo. Se sobrar diferença, um toque em "Acertar o saldo" resolve.
- **Busca com período e por valor**: a busca do Extrato deixa escolher onde procurar — tudo, um mês ou um ano — e entende valor ("32" acha 32,00 e 32,50), além de nome, observação e categoria. Mostra quantos lançamentos achou e quanto entrou e saiu.
- **Conta fixa paga por fora**: ao marcar como paga, dá para escolher "Não mexer no saldo de nenhuma conta", para o que você pagou em dinheiro que o Cryo não acompanha. A conta fica paga e o mês continua contando, mas nenhum saldo muda.
- **Apagar uma importação inteira**: "Importações feitas" lista cada importação com o que ela trouxe e apaga tudo de uma vez, com desfazer. Apagar tira só o que veio daquele arquivo
- **Estornar uma movimentação**: um toque cria o lançamento contrário e o original fica no histórico
- **Leitura de extrato corrigida em três pontos** (achados com um extrato de verdade): o CNPJ ao lado do valor não entra mais no valor, o cabeçalho da página não joga mais o que vem depois para o dia 1, e um traço no meio da descrição não transforma mais uma saída em entrada. Com isso, um extrato de verdade passa a bater com o banco no centavo
- Ajustes › Avisos agora muda na hora, e não só depois de sair da tela

**Bom saber**
- Permissões novas: **microfone** (pedido só no primeiro toque no botão de voz) e **notificações promovidas** (as atualizações ao vivo do Android 16; não pergunta nada). Continua sem permissão de internet
- O app passa de uns 6 MB para uns 65 MB, porque o modelo de fala vai dentro dele
- Banco de dados versão 4 (remanejar orçamento no mês, dias sem gastos, ilustrações das metas); backups antigos continuam abrindo

## 1.4 — 10 línguas, moedas e visual novo

- **10 línguas**: português do Brasil, inglês, espanhol, francês, alemão, italiano, japonês, coreano, chinês (simplificado) e hindi. O Cryo segue a língua do celular (inglês, se ela não for uma das 10) e dá para trocar em Ajustes › Idioma e moeda, na hora
- **Moeda do app**: real, dólar, euro, libra, iene, won, yuan, rupia e outras (20 ao todo), com o jeito de escrever valores de cada país. A padrão vem do país do celular. Trocar a moeda não converte valores: muda só o símbolo (o Cryo não tem internet nem cotação)
- **Registro por frase e voz em todas as línguas**: "lunch 25 on debit", "almuerzo 12,50 con tarjeta de débito", "コーヒー500円", "점심 12000원 카드로", "午饭50元", "चाय 20 रुपये नकद". Entende valores como 1,234.56, 1万5千円 e 3만원, datas no formato de cada país e parcelas ("10 installments", "12回払い", "分12期")
- **Importar extratos de outros países**: colunas com nomes nas 10 línguas, datas com o mês antes do dia (EUA) descobertas pelo próprio arquivo, valores no formato de cada país, arquivos em Shift_JIS, EUC-KR/CP949 e GB18030, PDF em outros formatos e pagamento de fatura reconhecido também em outras línguas
- **Visual novo**, mais organizado, com as cores do Cryo: cabeçalho colorido no Início, seções limpas e atalhos. Agora são 4 abas: Início, Extrato, Planejar e Análises; a Carteira (contas, cartões, investimentos e dívidas) abre pelo Início
- **Restaurar backup na primeira abertura**: quem troca de celular já começa com os seus dados
- **Como usar o Cryo**: um passeio animado de 5 páginas mostra, na primeira abertura, como registrar por frase, a previsão do mês, cartões e parcelas, o planejamento e a privacidade, na língua e na moeda de quem usa. Dá para ver de novo em Ajustes › Sobre
- **Animações suaves**: as telas deslizam ao abrir e voltar, as abas trocam com um fade, o saldo conta até o novo valor, barras e gráficos crescem ao aparecer e o Extrato anima o que entra e sai. Com "Remover animações" ligado no Android, tudo aparece direto
- As categorias padrão são criadas na língua do app, com palavras-chave do país; as de quem já usa não mudam
- A loja (F-Droid) também está nas 10 línguas, com as imagens das telas em cada uma
- **Página do GitHub nas 10 línguas**, com o inglês como principal
- Os dados de exemplo do modo de teste ficam na escala de cada moeda (um salário em ienes ou wons parece de verdade)
- **Licença**: a partir desta versão, o Cryo é distribuído sob a GNU AGPL v3 ou posterior (até a 1.3, GNU GPL v3 ou posterior). Continua software livre, sem anúncios e sem internet

## 1.3 — importar extrato e modo desenvolvedor

- **Importar extrato do banco** (Ajustes › Seus dados, ou o botão ↥ na tela de uma conta ou de um cartão): OFX, CSV, planilha XLSX (e o ".xls" que muitos bancos geram) e PDF, lidos no próprio celular
- Antes de importar, você confere a lista: categoria sugerida em cada linha (pelas palavras-chave e pelo que você já lançou), e dá para mudar a descrição, a categoria ou deixar a linha de fora
- O que já está no Cryo fica desmarcado: movimentações importadas antes e as que parecem com algo que já está lá (mesmo valor, até 3 dias de diferença), inclusive o pagamento da fatura que já entrou pelo extrato do cartão
- Fatura do cartão: escolha em qual fatura as compras entram (ou pela data de cada compra); se o banco exporta as compras como valores positivos, o Cryo vira os sinais sozinho e avisa
- Pagamento de fatura no extrato da conta vira pagamento do cartão (o gasto não conta duas vezes); estornos entram como crédito na fatura
- CSV e planilha: o Cryo acha as colunas sozinho, mesmo com o nome do banco antes da tabela; quando não tem certeza, pergunta. Faturas com a parcela numa coluna própria ou com compras em dólar (como a do C6) também. PDF com senha também funciona (a senha não é guardada)
- Depois de importar: comparação com o saldo informado pelo banco e botão para desfazer tudo
- **Modo desenvolvedor** (7 toques na versão, em Ajustes › Sobre): modo de teste com um banco de dados separado e dados de exemplo, extratos de exemplo em todos os formatos, JSON de teste e relatório da leitura com versão anônima para pedir ajuda sem mostrar os seus dados. Nada do modo de teste chega aos dados de verdade
- Lembretes e backup automático continuam cuidando dos dados de verdade mesmo no modo de teste
- Correção: o bloqueio com digital ou senha agora também aparece quando o Android fecha o app em segundo plano e a tela volta sozinha
- Depois de desbloquear, o app volta exatamente para a tela em que você estava (antes voltava para o Início)
- Com o bloqueio ligado, nada do app aparece por trás da tela de bloqueio (nem uma janela que estava aberta), e a miniatura do Cryo em Recentes não mostra os seus dados (Android 13 ou mais novo)

## 1.2 — backup automático

- **Backup automático** (Ajustes › Backup automático): o Cryo salva seus dados sozinho, todo dia, toda semana ou todo mês
- Numa pasta do celular: substituir sempre o mesmo arquivo ou guardar várias cópias (5, 10, 30 ou todas); só as cópias automáticas mais antigas são apagadas, os outros arquivos da pasta nunca são mexidos
- Na nuvem: um arquivo no Google Drive, OneDrive, Nextcloud ou outra nuvem instalada no celular, atualizado a cada backup. Quem envia o arquivo é o app da nuvem: o Cryo continua sem permissão de internet
- Pasta e nuvem podem ser usadas juntas, e o botão "Fazer backup agora" salva na hora
- Se nada mudou desde o último backup, nenhuma cópia igual é gravada
- Proteções: o backup automático só substitui ou apaga arquivos que este celular gravou; ao escolher um lugar que já tem outro backup, o Cryo mostra os dois e pergunta (e dá para restaurar dali mesmo, útil ao trocar de celular); se outro celular alterar o arquivo, ou se muitas movimentações sumirem de repente, o backup pausa e avisa
- Notificação quando um backup não pode ser salvo
- Em Ajustes, "Fazer backup" agora se chama "Salvar uma cópia agora"

## 1.1 — dívidas e arquivo

- Nova área de **Dívidas**: empréstimos, financiamentos, acordos, cartão/cheque especial e dinheiro devido a pessoas
- Mostra quanto falta, parcelas pagas e atrasadas, quanto da renda vai para parcelas e quando você fica livre das dívidas
- Pagamento de parcela com juros ou multa, adiantamento, quitação com desconto e correção do saldo
- "Peguei emprestado" entra na conta sem contar como receita
- As parcelas aparecem em Planejar › Contas fixas, na previsão do mês, nos alertas do Início e nos lembretes
- O registro por frase entende "paguei a parcela da moto" e "peguei 300 emprestado com o João"
- Patrimônio passa a descontar as dívidas
- Novo arquivo de metas (Planejar › Metas › Metas arquivadas) e de contas, cartões e investimentos (Carteira › Arquivados), com opção de restaurar
- Backups da versão 1.0 continuam funcionando
- Compilação reproduzível: o APK do GitHub e o do F-Droid são idênticos e assinados pela mesma chave

## 1.0 — primeira versão pública

- Registro por frase e por voz ("almoço 32,50 no débito", "tv 1200 em 10x no cartão")
- Visão geral com saldo, patrimônio e resumo do mês
- Previsão do fim do mês e limite de gasto por dia
- Calendário de calor dos gastos e fluxo do dinheiro
- Cartões de crédito com faturas, limite e compras parceladas
- Contas fixas com lembrete de vencimento
- Orçamento por categoria com avisos aos 80% e 100%
- Metas e caixinhas, investimentos e transferências entre contas
- Bloqueio por digital, rosto ou senha; modo para esconder valores
- Backup em arquivo e exportação para planilha (CSV)
- Material You, tema claro e escuro
