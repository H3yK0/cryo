# Cryo — PRD (Documento de Requisitos do Produto)

> **Este documento manda.** Tudo o que o Cryo faz, como ele se parece e como ele é feito e mantido está aqui, com um código
> para cada item. Código, telas, textos e testes seguem o PRD; se algo no app não está aqui, ou está diferente daqui, um dos
> dois está errado e precisa ser corrigido **antes** de publicar (veja [PRC-01](#11-processo-de-criação-e-manutenção)).
>
> Público: este arquivo vai para o GitHub. Nunca escrever aqui senhas, chaves ou dados pessoais.

## 0. Controle do documento

| Item | Valor |
|---|---|
| Produto | Cryo · "Seu dinheiro, claro como gelo." |
| Dono do produto | Hanry Franco (aprova tudo o que vai para o público) |
| Versão do PRD | **3.57** (07/12/2026) |
| Próxima versão do app | **2.0** (em desenvolvimento desde 04/12/2026, seção 11.1f): primeiro as correções (LA1 da 2.0, feita: as Contas fixas que travavam ao abrir, issue #15, e o sino do Início, que ia ao cofre do Android durante o desenho), depois a calculadora no campo de valor (LA2, feita), as contas a receber ("Me devem", LA3, feita), a **LA11 da 1.9** (mais categorias e ícones e um emoji como ícone, RF-AJU-15 e 16; LA4, feita) e o "Aprender o Cryo" animado (lista fechada e DLA das novidades aprovada pelo Hanry em 04/12/2026, seção 11.1f; na ordem calculadora → ícones → "Me devem" → Aprender: a calculadora, os ícones e o "Me devem" já estão feitos). Antes do Aprender, as correções das auditorias dos backups 4 e 6 (ERR-090 a ERR-096, feitas em 04/12/2026; ERR-097 a ERR-100, feitas em 05/12/2026, com o commit local em `versao-2.0` e sem push); no meio dele, as da auditoria do backup 7 (ERR-102 a ERR-105, feitas em 05/12/2026, com o livro de receitas, seção 11.8a); a prévia do Aprender (RF-GUI-14) foi aprovada pelo Hanry em 05/12/2026, e o código do Aprender começou no mesmo dia (LA5, RF-GUI-09..13: a TELA-DEMO com o tocador, o cartão da dica com três botões e as 3 lições novas). A UPIE e o seletor vão para a **2.1**; o Cryo para iPhone e o XPENC ficam em stand-by. A **1.9** (`versionCode` 14, lista em 11.1e) foi publicada no GitHub em 04/12/2026, sem a LA11 |
| Versão publicada do app | **1.9** no GitHub ("lança a 1.9" do Hanry em 04/12/2026: push de `versao-1.9` e `main`; a Release `v1.9`, com `Cryo-1.9.apk`, foi criada por ele) · F-Droid: a 1.7 pelo merge request !58818; a 1.8 e a 1.9 pelo robô, pelas etiquetas `v1.8` e `v1.9` |
| Documentos anexos | [`docs/VISUAL.md`](VISUAL.md) (detalhe visual), [`docs/IMPORTACAO.md`](IMPORTACAO.md) (detalhe da importação), [`CLAUDE.md`](../CLAUDE.md) (como trabalhar no código), [`CHANGELOG.md`](../CHANGELOG.md) (em inglês; em português: [`docs/CHANGELOG.pt-BR.md`](CHANGELOG.pt-BR.md)) |

**Hierarquia**: PRD → anexos → código. Os anexos detalham o que o PRD define; se algum anexo disser outra coisa, vale o PRD e o
anexo é corrigido no mesmo commit.

### 0.1 Como ler os códigos

| Prefixo | O que é | Exemplo |
|---|---|---|
| `PRI-` | Princípio do produto | PRI-01 Privacidade em primeiro lugar |
| `PER-` / `JOR-` | Persona / jornada | JOR-02 Registrar um gasto em 5 segundos |
| `TELA-` | Tela do app (com a rota) | TELA-INICIO |
| `RF-<MÓDULO>-nn` | Requisito funcional | RF-IMP-07 |
| `RNF-<ÁREA>-nn` | Requisito não funcional | RNF-PRIV-01 |
| `DAD-` | Regra de dados | DAD-01 Dinheiro em centavos |
| `DS-` | Design system (cor, letra, forma, componente, padrão) | DS-COMP-14 Seção plana |
| `TXT-` / `ACS-` | Regra de texto / de acessibilidade | TXT-03 Erro = o que houve + o que fazer |
| `PRC-` | Processo de criação e manutenção | PRC-04 Definição de pronto |

**Status** de cada requisito: ✅ feito (com a versão em que entrou) · 🟡 em andamento (na versão indicada) ·
🔵 proposto (aguarda aprovação do Hanry) · ⛔ fora do escopo (decidido que não entra).

### 0.2 Histórico do documento

| Versão | Data | Mudança |
|---|---|---|
| 1.0 | 19/10/2026 | Regras espalhadas em CLAUDE.md, VISUAL.md e IMPORTACAO.md (base desta versão). |
| 2.0 | 04/11/2026 | PRD único com catálogo e códigos; processo de criação e manutenção; conformidade automática; design system 2.0 (visual de banco, cores do Cryo); licença AGPL. |
| 2.1 | 04/11/2026 | Aprovados: piloto do Início, direção 2.0 em todas as telas, 4 abas, restaurar backup na apresentação. Novos: 10 línguas (RF-LNG) e moeda do app (RF-MOE), frases nas 10 línguas, importação de outros países; tudo na 1.4. |
| 2.2 | 04/11/2026 | 1.4 pronta para o teste do Hanry: requisitos da 1.4 marcados como feitos; componentes DS-COMP-18..20; conformidade das 10 línguas, de texto no código e da loja (PRC-09). |
| 2.5 | 07/11/2026 | Pedidos do Hanry para a 1.5: ícone novo (G4: o C quadrado dourado, com volume, sem a estrela) escolhido com base em pesquisa de psicologia da atenção (DS-ICO-02..05); **profundidade** em todo o app, "com peso de app de iPhone" (DS-PROF, seção 9.9); DS-DIR-01 revisto (seções em cartões). |
| 2.4 | 06/11/2026 | 1.3 e 1.4 publicadas no GitHub. Página inicial do repositório em inglês (pedido do Hanry): `CHANGELOG.md` em inglês (português em `docs/CHANGELOG.pt-BR.md`) e mensagens de commit em inglês (RF-LNG-09, PRC-02). |
| 3.71 | 10/12/2026 | **2.0 salva no GitHub.** O ok do Hanry (10/12/2026): "Certo, faz o commit e o push para o GitHub dessa versão da 2.0. Após isso, já começa a trabalhar na versão 2.1". O trabalho desde o `b7cae29` (a LA5b com as 11 demonstrações, as correções ERR-108 a ERR-111, ERR-115, ERR-116 e ERR-118 a ERR-121 e o fechamento do histórico 3.70; igual ao backup 25) foi para o commit `74477a9` no branch `versao-2.0`, e o push levou o `versao-2.0` ao GitHub com os commits locais de antes. Sem merge no `main`, sem etiqueta e sem Release: ele não pediu o lançamento, e os três achados da Maçã no `b7cae29` (ERR-112 a 114) continuam bloqueando o merge e a publicação (seção 11.1f). Os requisitos da 2.0 só mudam de situação na publicação (PRC-01, passo 10). Em seguida, a 2.1 (a UPIE e o Motor de Seleção), pelo PRC-11. |
| 3.70 | 09/12/2026 | **2.0: pronta para o teste do Hanry** (o fechamento, LA5c). `versionCode` 15 e `versionName` 2.0; as notas da versão em `CHANGELOG.md` (inglês) e `docs/CHANGELOG.pt-BR.md` e o `changelogs/15.txt` nas 14 línguas da loja (até 500 caracteres); os READMEs nas 14 línguas com a calculadora no campo de valor, "Me devem", o "Aprender o Cryo" animado (11 lições) e os ícones (os 84, o emoji e as 15 sugeridas), com os nomes de verdade das telas em cada língua; `docs/VISUAL.md` com o "Aprender o Cryo" animado (seção 6.2c), a dica com os três botões e as imagens da 2.0 em `docs/visual/`; as imagens da loja feitas de novo nas 14 línguas (as de antes eram da 1.7). Suíte inteira: 1.583 testes e nenhuma falha (32 só rodam sob pedido). APK de depuração `Cryo-2.0-debug.apk` (o ID `.debug`, instala ao lado do oficial; SHA-256 `f1f5bbb071e286bbcd08b7d401739fc4474ae980517a3f5662f8c1370da32667`, 33,1 MB), compilado num clone limpo do `75d3713` com o backup 25 por cima (o mesmo conteúdo da pasta de trabalho). As permissões são as da 1.9 (nenhuma de internet), as bibliotecas nativas estão alinhadas a 16 KB e a assinatura de teste é a mesma do APK de teste da 1.9 (instala por cima dele). O APK de lançamento, compilado sem assinatura no mesmo clone, tem 10,6 MB (o da 1.9: 9,9 MB), longe do teto de 50 MB (decisão do Hanry de 07/12/2026). Os requisitos da 2.0 continuam 🟡 até a publicação (PRC-01, passo 10). A publicação espera os três achados da Maçã no `b7cae29` (ERR-112 a 114, nível 4 no Bugômetro) e as decisões do Hanry (o candidato a ERR-117, a conta fixa num cartão arquivado e os valores nas mensagens rápidas); as linhas do ERR-115 a 121 entram no `docs/ERROS.md` depois das do ERR-112 a 114. |
| 3.69 | 09/12/2026 | **Decisão do Hanry: a 2.0 sai com as 11 demonstrações prontas** (RF-GUI-09..13). Nas palavras dele: "Lançar com as 11" e "Decisão: as 10 demonstrações de metas em diante vão para a 2.2. A 2.1 continua só UPIE e Motor de Seleção. Pare a demonstração das metas e vá para o fechamento da 2.0 com as 11." Ficam na 2.0 as demonstrações da frase, da voz, de editar, da calculadora, das categorias, do cartão, das contas fixas, dos orçamentos, do painel do mês, de simular compras e de "Me devem"; as outras 10 (metas, dívidas, investimentos, previsão, saúde, o que se repete, backup, bloqueio, importar extrato e modo compras) vão para a **2.2**. A lição sem demonstração continua como na 1.9: na lista, abre a tela dela com o destaque; no cartão da dica, "Agora não" e "Ir para" (RF-GUI-11). A demonstração das metas estava pronta quando a decisão chegou (os quadros conferidos e 91 testes passando). Ela **saiu do código da 2.0** e foi guardada para a 2.2, com o roteiro (`DemosGoals.kt`), a cena do calendário, os 6 textos nas 14 línguas e os 4 testes, num patch e nos arquivos inteiros (backup 24, `_sessao/metas-2.2/`, fora do repositório). **Ficam na 2.0**: (1) as duas correções achadas nela (ERR-120 e ERR-121, 3.67 e 3.68); (2) as peças sem estado das telas das metas (`GoalTile`, `GoalsTotalCard`, `NewGoalButton`, `GoalSheetContent` e `GoalEditorFields`, em `PlanScreens.kt`), que deixam as telas iguais e são a base da demonstração da 2.2; (3) a conferência da ordem do tempo, que vale para as 11: em toda demonstração, os pontos da câmera e do dedo vêm na ordem do tempo (`LessonDemoTest.cadaPecaDoRoteiroEstaNaCena`). Ela foi achada ao encurtar a das metas: um ponto mais cedo que o anterior fazia o tocador pular um pedaço do caminho, e o dedo sumia de repente. Começa o fechamento da 2.0 (LA5c). Os três achados da Maçã no `b7cae29` (ERR-112 a 114, níveis provisórios 4 / 4 / 4 no Bugômetro, que bloqueiam o merge e a publicação) continuam esperando a confirmação dela e o ok do Hanry. |
| 3.68 | 09/12/2026 | **Um defeito achado durante a LA5b, ao conferir a demonstração das metas sem dados** ("Correção de bugs, erros e vulnerabilidades tem prioridade máxima"). **ERR-121** (RF-MET-03, RF-MOT-16, RF-PRV-10): o valor por mês de uma meta com prazo saía de contas diferentes, com dois sintomas. (1) Na mesma folha, "Guarde R$ 300,00 por mês para chegar lá em maio de 2027 (7 meses)" (os meses até o prazo contando este, como o fim do mês e o ritmo dos depósitos, RF-MOT-10) e, quando a sobra não cobria a meta, logo embaixo "Faltariam R$ 350,00 por mês para chegar no prazo" (a previsão das metas, RF-MOT-16, contava os meses sem este); o topo de Planejar › Metas também ("As metas pedem R$ 350,00 por mês"), desde a 1.6. (2) Depois de guardar a parte do mês, a folha, o topo e a sugestão do "Guardar" passavam a dizer R$ 257,15 (o que faltava agora, de novo em 7 meses, como se faltasse guardar outra vez neste mês) e voltavam a R$ 300,00 no dia 1º: quem seguisse os R$ 257,15 não chegava lá no prazo; desde a 1.0. Agora é uma conta só, no `Ledger`: os meses até o prazo (`goalMonthsLeft`: contando este; com o prazo neste mês ou já passado, 1) e o plano do mês (`goalPlan`: o que faltava no começo do mês ÷ esses meses, o mesmo o mês inteiro), que é o valor por mês da folha, do topo, da sugestão do "Guardar" (`goalMonthlyNeeded`), do fim do mês (que tira dele o que já foi guardado no mês) e dos meses que vêm (RF-SIM-02). O que faltaria por mês é a parte do valor por mês que a sobra não cobre (sem sobra nenhuma, o valor inteiro, o mesmo da linha de cima). Guardas `GoalForecastTest.aMesmaContaDaFolhaDaMeta` (o exemplo do erro; o prazo neste mês, no último dia dele, no começo do mês que vem, no fim do mês do prazo, depois de um ano e já passado, com e sem algo guardado; a sobra que cobre parte; a soma do topo), que falha no código anterior (R$ 350,00 no lugar de R$ 300,00), e `oValorPorMesNaoMudaDepoisDeGuardarAParteDoMes` (antes e depois de guardar, no último dia do mês, no dia 1º, a previsão e o fim do mês), que falha no código anterior (R$ 257,15). O `GoalForecastTest.sobraQueCabe` passou a esperar R$ 857,15 por mês (R$ 6.000,00 em 7 meses) no lugar de R$ 1.000,00 (em 6), porque a regra mudou; ele não é teste-guarda. A linha do `docs/ERROS.md` entra depois das de ERR-112 a ERR-120. A REC-07 ganhou o passo. |
| 3.67 | 09/12/2026 | **Um defeito achado durante a LA5b, ao conferir a demonstração das metas** ("Correção de bugs, erros e vulnerabilidades tem prioridade máxima"). **ERR-120** (RF-LAN-06, ACS-06): o calendário do app (o `DatePickerDialogField`: "Outra data" no lançamento, o prazo da meta, o vencimento da dívida, a data de "Me devem") mostra no alto a data escolhida, e o título do Material a escreve numa linha só e corta o que não cabe, sem reticências: em português, com qualquer dia de dois algarismos, "30 de set. de 2027" saía "30 de set. de" (o ano sumia), desde a 1.0. Nas outras 13 línguas a data é mais curta e cabe. Agora o miolo do calendário é uma peça só, o `CryoDatePicker` (em `ui/components/Inputs.kt`), usada pela janela de verdade e pela demonstração das metas: o `DatePicker` do Material com o título dele, só com a letra do tamanho em que a data inteira cabe (medida com o `TextMeasurer`, de 1 em 1 sp, nunca maior que a do Material, no mínimo 12 sp); o texto, a cor, as margens e o que o leitor de tela diz continuam os do Material. Guarda `DatePickerHeadlineTest` (as 14 línguas e a fonte no dobro, com 30 de setembro de 2027; imagens 203, 203b e 203c), que falha no código anterior em português e com a fonte no dobro ("a linha não leva a data inteira": 14 dos 18 caracteres). A linha do `docs/ERROS.md` entra depois das de ERR-112 a ERR-119. A REC-04 ganhou o passo. |
| 3.66 | 08/12/2026 | **LA5b: a demonstração "Remanejar no painel do mês"** (a lição do painel do mês; RF-GUI-09..13; 11 das 21 prontas). Em Planejar › Orçamentos, "Ver painel do mês"; o painel de verdade, com todas as categorias com orçamento e, em vermelho, a que passou do limite; "Remanejar" abre a folha de verdade já escolhida (para onde, a que passou; de onde, a de mais folga; quanto, o que passou, arredondado para cima), com as mesmas regras da folha, que saíram da tela para `domain/BudgetMove.kt` (`BudgetMove.to`, `from`, `need` e `amount`; teste `BudgetMoveTest`); "Passar R$ X" fecha a folha, a mensagem com o "Desfazer" aparece e as duas linhas mostram "Neste mês: −R$ X" e "+R$ X"; no fim, o contorno em "Mudanças deste mês", com a seta de desfazer. O que ela passa fica só na memória (os dois ajustes do mês, como o repositório grava, com ids negativos), e o painel de verdade virou peças que a cena usa (`MonthPanel`, `MonthTotalCard`, `MonthRow`, `MonthMoveButton`, `MoveSheetContent`). Os dados de exemplo, também só na memória: sem dois orçamentos por categoria, os de exemplo (`LessonDemoData.Need.BUDGETS`: nas categorias de gasto do dia a dia de mais gasto no mês, senão nas de sempre que a pessoa não tem; o limite é o que já saiu mais 60%, no mínimo 300 na escala da moeda); sem nenhum que passou do limite, um gasto de exemplo, hoje, no que mais apertou (`Need.OVER`: a maior fração do limite já gasta, as do dia a dia antes das de valor certo), que passa um valor quebrado (`LessonDemoData.overBy`: R$ 74,90 num limite de R$ 800; nunca um múltiplo de 10 unidades da moeda, e sem os centavos onde a escala dos exemplos não os usa), para o "Remanejar" arredondado para cima deixar a categoria dentro do limite, sem a barra vermelha (com um valor redondo ela pararia em 100%, ainda vermelha); sem folga para cobrir o que passou, mais um orçamento de exemplo, com folga. Conferida quadro a quadro em português, em árabe, com os valores escondidos, sem dados e nos dias 1, 3 e no último do mês (imagens 185a a 185e). Testes `LessonDemoTest.painelDoMes`, `painelDoMesNoPrimeiroDia`, `painelDoMesNoUltimoDia` e `painelDoMesSemDadosUsaOsDeExemplo`, e `LessonDemoDataTest.painelDoMesComOsOrcamentosDaPessoa`, `painelDoMesCompletaOsOrcamentos` e `painelDoMesEmTodaMoeda` (o iene, o won e os pesos); quatro testes de `LessonDemoDataTest` que percorrem todas as lições (nenhum deles é guarda) passaram a contar com a lição nova, que também põe orçamentos e categorias de exemplo pela regra dela. Achado no caminho: o ERR-119 (3.65). Observação para o Hanry: o "Remanejar" de verdade arredonda o valor para 10 unidades da moeda em todas (R$ 10, ¥10, ₩10). |
| 3.65 | 08/12/2026 | **Um defeito achado durante a LA5b, ao preparar a demonstração do painel do mês** ("Correção de bugs, erros e vulnerabilidades tem prioridade máxima"). **ERR-119** (RF-ORC-06, RF-INI-04, ACS-04): com "Esconder valores", o painel do mês (Planejar › Orçamentos › "Ver painel do mês") escondia o limite e o gasto de cada categoria, mas mostrava o que mudou só neste mês: a linha "Neste mês: +R$ 50,00" da categoria remanejada e a lista "Mudanças deste mês" ("R$ 50,00 de Mercado para Alimentação", "Lazer: +R$ 30,00 só neste mês"). As folhas também: "Remanejar só neste mês" mostrava o que sobra em cada categoria nos chips ("Mercado · R$ 312,00 livres") e o valor no botão ("Passar R$ 50,00"), e a folha da categoria mostrava "Limite de todo mês: R$ 800,00". Escapou da varredura do ERR-110 porque ela abre o painel sem nenhum remanejamento e não abre as folhas. Agora tudo passa pelo `money()` da tela (os pontinhos com "Esconder valores"); o campo de digitar o valor continua com o valor, de propósito, como em todo o app. A folha "Remanejar" virou as regras puras das escolhas que vêm marcadas (`moveTo`, `moveFrom` e `moveAmount`) e um conteúdo sem estado (`MoveSheetContent`), que a demonstração do painel usa. A mensagem depois de remanejar ("R$ 50,00 passaram de Mercado para Alimentação neste mês") continua com o valor, à espera da decisão do Hanry sobre as mensagens rápidas e os campos de valor. Guarda `Screens17Test.painelDoMesComOsValoresEscondidos` (o painel com um remanejamento e um ajuste, a folha "Remanejar" e a folha da categoria, nenhum valor no texto nem no leitor de tela), que falha no código anterior com 5 valores à mostra. A linha do `docs/ERROS.md` entra depois das de ERR-112 a ERR-118. A REC-04 ganhou o passo. |
| 3.64 | 08/12/2026 | **LA5b: a demonstração "Um limite por categoria"** (os orçamentos; RF-GUI-09..13; 10 das 21 prontas). Em Planejar › Orçamentos, a lista desce até "Novo orçamento"; a folha de verdade abre, o dedo escreve o limite por mês e escolhe a categoria na grade (a folha rola só o que falta para ela aparecer inteira); "Salvar orçamento" fecha a folha, o "Orçamento salvo" aparece e a lista para com o bloco novo no meio; de perto, a barra do bloco enche aos poucos, um salto por gasto do mês na categoria, e o bloco mostra quanto resta; no fim, o contorno fica nas linhas de como a categoria deve fechar o mês. A regra do roteiro é pura (`budgetsPlan`): entre as categorias de gasto ainda sem orçamento e com gasto no mês, a de gasto do dia a dia (nunca a de uma conta fixa, a das dívidas ou "Outros", que têm o valor certo), com mais gastos no mês (até quatro, para a barra encher aos poucos); o limite é o que o Cryo sugeriria (RF-ORC-03) quando o gasto fica entre 15% e 75% dele (a barra enche sem chegar ao tom de atenção), senão o gasto vezes 1,6, arredondado para cima. Sem nenhuma categoria de gasto livre (todas já com orçamento), uma das de sempre que a pessoa não tem, só na memória (`LessonDemoData.Need.FREE_CATEGORY`). Sem nenhum gasto no mês nas categorias de gasto livres (quem acabou de instalar, o primeiro dia do mês), quatro gastos de exemplo do dia a dia, do dia 1 até hoje, na primeira delas que não é de valor certo, na conta da demonstração e na escala da moeda, também só na memória (`Need.SPENDING`): a barra sempre tem o que encher (antes, ela ficava vazia e o bloco dizia "Fecha o mês perto de R$ 0,00"); o gasto da pessoa no mês numa categoria livre, de qualquer tipo, sempre vale mais que os de exemplo. A regra de valor certo e de gasto do dia a dia é uma só, a dos dados da lição (`LessonDemoData.fixed`, `everyday`), usada pelo roteiro. De perto, o resto da tela esmaece enquanto a câmera chega: só o bloco novo fica, e nenhuma peça da largura da tela sai cortada na borda da vista (sem dados, o "Novo orçamento" aparecia como "+ Novo"). No último dia do mês, a tela não mostra mais como a categoria fecha (RF-PRV-06), e a legenda do passo 5 fala do resto do mês. Conferida quadro a quadro em português, em árabe, com os valores escondidos (o limite digitado também fica escondido: ele vem dos dados da pessoa), na tela da 1.9 (sem as categorias sugeridas), sem dados (nos dias 1, 3 e 20 e no último do mês), no dia 3, no dia 20 e no último do mês (imagens 184a a 184e). Testes `LessonDemoTest.orcamentos`, `orcamentosNoUltimoDiaDoMes`, `orcamentosSemCategoriaLivreUsaUmaDasDeSempre` e `orcamentosSemDadosUsaOsDeExemplo`, e `LessonDemoDataTest.semCategoriaLivreOsOrcamentosGanhamUmaDasDeSempre` e `semGastoNoMesOsOrcamentosGanhamGastosDeExemplo`; o `LessonDemoTest` nunca usa o último dia do mês como o dia dos testes (nele a legenda do passo 5 muda; o caso tem o teste dele). Achado no caminho: o ERR-118 (3.63). A REC-11 ganhou os passos do bloco em meia tela de perto (com o resto da tela esmaecendo), da parte de uma peça como ponto de rolagem, da escolha que mostra a lição sem desvio e dos dados de exemplo no lugar de um estado vazio. |
| 3.63 | 08/12/2026 | **Um defeito achado durante a LA5b, ao conferir a demonstração dos orçamentos** ("Correção de bugs, erros e vulnerabilidades tem prioridade máxima"). **ERR-118** (RF-ORC-11, RF-PRV-08): no bloco de cada orçamento, a linha de baixo parava em duas linhas (o padrão do `CryoTile`); com o bloco em meia tela, "Fecha o mês perto de R$ X" já ocupava as duas, e "Chance de passar: Y%" nunca aparecia (o valor saía com reticências, "R$ 612,39…"), justo quando era a chance que deixava o bloco no tom de atenção. Existia desde os blocos da 1.6. Em japonês, chinês e coreano a frase cabe numa linha, e ali a chance aparecia. Agora o `CryoTile` tem `subtitleMaxLines` (duas, para a frase de resumo dos outros blocos), e o bloco do orçamento pede todas: ele cresce e a fileira acompanha (`TileRow`). Guarda `BudgetTileTest` (as 14 línguas, com e sem os valores escondidos, ao lado de outro bloco; imagens 119b e 119c), que falha no código anterior em 11 das 14. A linha do `docs/ERROS.md` entra depois das de ERR-112 a ERR-117, como as do ERR-115 e do ERR-116 (o 117 é o candidato que o Hanry decide; se ele não virar erro, este passa a ser o 117). A REC-04 ganhou o passo. |
| 3.62 | 08/12/2026 | **LA5b: a demonstração "Contas fixas com lembrete"** (RF-GUI-09..13; 9 das 21 prontas). Em Planejar › Contas fixas, "Conta a pagar" abre o cadastro de verdade; o dedo toca um modelo que a pessoa ainda não tem (o nome e o dia vêm prontos: com os dados de exemplo, a assinatura, porque ela já tem o streaming) e, quando o dia do modelo já passou, sobe o dia até hoje no "+" (a conta nova nunca nasce vencida); escreve o valor (o do modelo na moeda da pessoa, um pouco acima quando coincidiria com um lançamento que ela já tem: aí o Cryo perguntaria se aquele é o pagamento, e a demonstração mostra o caminho simples); o cadastro desce até o lembrete, que já vem ligado (um dia antes), e o "Salvar"; a conta nova aparece de perto na lista do mês, com o dia em que vence; o "Paguei" abre a folha de verdade (o valor e a conta que paga, nunca uma arquivada) e o "Confirmar" a deixa paga; os três blocos do alto já contam com ela, e o pagamento aparece no Extrato. A regra do roteiro é pura (`billsPlan`) e é ela que os testes conferem: o modelo, os toques no "+", o valor, o lembrete e o pagamento ligado à conta fixa. O caso com mais toques (o último dia do mês, com a água e a assinatura já cadastradas: o plano de saúde, do dia 5) fica dentro do tempo, com os toques no "+" em até 1 s e cada peça na cena; sem conta nenhuma, a conta dos exemplos paga. Conferida quadro a quadro em português, em árabe (de novo depois do ERR-115), com os valores escondidos, sem dados e nos dias 20, 27 e no último do mês (imagens 183a a 183f). Testes `LessonDemoTest.contasFixas`, `contasFixasDepoisDoDiaDoModelo` e `contasFixasSemDadosUsaOsDeExemplo`. Achados no caminho: o ERR-115 e o ERR-116 (3.61). A REC-11 ganhou os passos do que a demonstração escreve, da mensagem do pé da tela, da legenda longa, do roteiro que depende do dia e do caminho sem perguntas. |
| 3.61 | 08/12/2026 | **Dois defeitos achados durante a LA5b, ao conferir a demonstração das contas fixas** ("Correção de bugs, erros e vulnerabilidades tem prioridade máxima"). **ERR-115** (RF-LNG-11, RF-MOE): em árabe, o valor em dinheiro quebrava a linha e o ponto do fim do símbolo ("ر.س.") caía sozinho na linha de baixo; numa caixa de uma linha só, o valor saía cortado ("…4,267.44 ر.س"). A causa: o Android mede a "palavra" que junta o número, o espaço que não quebra e as letras árabes como mais larga do que a medida que dá a largura do texto; a linha passa da caixa e o Android parte a palavra no último lugar que acha. A correção fica num lugar só, no `Money` (`domain/Format.kt`, `bidiSafe`): o espaço que não quebra (ou o estreito) colado em letras da direita para a esquerda ganha, do lado das letras, a marca invisível de direção (RLM, U+200F); as duas medidas passam a bater e o desenho não muda. Todas as telas, os avisos, o widget e os gráficos herdam; o hebraico e as outras línguas ficam exatamente como eram. Guardas `I18nTest.moedasArabesComAMarcaDeDirecao` e `ScreensVisualTest.valorEmArabeNumaLinhaSo` (os valores das três moedas árabes em 7 estilos, desenhados pelo leitor de texto de verdade: uma linha só, sem reticências). **ERR-116** (RF-FIX-13, ACS-04): os três blocos do alto de Contas fixas ("A pagar", "Pagas", "Total do mês") cortavam um total grande com reticências (em árabe, qualquer total), e com "Esconder valores" o leitor de tela lia os pontinhos. Agora o valor encolhe até caber, como todo valor do app (`MoneyText`), e escondido diz "Valor escondido". Guardas `ScreensVisualTest.blocosDasContasFixasNuncaCortamOValor`, `blocosDasContasFixasNuncaCortamOValorEmArabe` (imagens 121b e 121c) e `blocosDasContasFixasComOsValoresEscondidos`. As linhas dos dois no `docs/ERROS.md` entram logo depois das três da auditoria da Maçã (ERR-112 a ERR-114, que esperam o ok do Hanry), porque a biblioteca não tem buracos na numeração. A REC-04 e a REC-05 ganharam os passos. Na mesma varredura, um terceiro achado ficou para o Hanry decidir (**candidato a ERR-117**): com "Esconder valores", cerca de 30 frases em ~20 telas ("Sobram R$ •••• até o fim do mês", "Saldo: R$ ••••") chegam ao leitor de tela com os pontinhos, sem "Valor escondido". |
| 3.60 | 08/12/2026 | **LA5b: as 8 demonstrações prontas revistas pelos passos novos da REC-11** (o dedo e o contorno). Em "Anote escrevendo uma frase", "Use a calculadora", "Categorias do seu jeito", "Cartão", "Simule uma compra antes" e "Me devem", o dedo não chega mais de baixo por cima de outro botão (o campo de frase, o "Valor total" com a calculadora no canto, os chips das contas, o "Parcelas −", o "Cancelar" da folha, o "Anotar quem me deve" embaixo do "Recebi", o "Desfazer" do aviso em cima da aba): chega pelo lado do toque, pousa no lugar quando a peça tem vizinhas de todos os lados (os atalhos do Início, os chips, o teclado) e, depois do toque, levanta ali mesmo, com um deslize pequeno que nunca vai na direção de um botão de baixo. O arrasto da folha começa num texto (o nome do mês) e o dedo levanta no fim dele, sem deslizar por cima das categorias. O anel do toque fica na peça tocada e sai com ela: o kit não o desenha quando a peça sai da cena ou quando uma camada por cima a cobre (`DemoLayer`, `demoCover`). Conferido quadro a quadro em português e em árabe (os lados espelham sozinhos, inclusive o deslocamento `dx`). A REC-11 ganhou os passos do levantar, do pousar, do arrasto, do anel e das camadas. |
| 3.59 | 07/12/2026 | **LA5b: a demonstração "Cartão: a fatura e o pagamento"** (RF-GUI-09..13; 8 das 21 prontas). Do Início, "Saldo em contas" abre a Carteira; o cartão da pessoa abre na fatura que pede atenção, com a compra parcelada marcada; as setas do mês levam à fatura seguinte, com a parcela seguinte, e de volta; "Pagar fatura" abre a folha de verdade (o que falta, a conta que paga e "Confirmar pagamento"); a fatura mostra o pagamento e o limite usado diminui; de volta à Carteira, o saldo da conta que pagou já está descontado (imagens 182a a 182f). Sem um cartão com uma compra parcelada, os de exemplo, só na memória. Ao preparar a demonstração saíram o ERR-109 (3.57) e o ERR-111 (3.58). A REC-11 ganhou três passos: o dedo nunca passa por cima de outro botão (chega pelo lado e levanta no lugar do toque), o contorno do destaque abraça o que aparece (`groupedRow(margin)`: a margem por fora da marca) e a cena segue a arrumação da pessoa (o patrimônio escondido não aparece). As demonstrações já prontas são revistas pelos passos novos. |
| 3.58 | 07/12/2026 | **Conta arquivada nunca paga nada** (RF-CON-06, ERR-111, achado durante a LA5b, ao preparar a demonstração do cartão). Quem troca de banco arquiva a conta antiga, que ainda era a que pagava o cartão, a da conta fixa ou a principal; o Cryo continuava a escolhê-la sozinho. Nas folhas de pagar ("Pagar fatura", "Paguei", "Pagar parcela", "Recebi", aportar, guardar), ela vinha escolhida sem aparecer entre as escolhas, e o pagamento saía dela; o "Paguei" das Previstas, o "Já paguei" e o "Registrar salário" do aviso e a fatura dita por frase também a usavam; os cadastros a regravavam sem a pessoa ver. Como a conta arquivada fica fora do saldo, o saldo à vista não mudava e o patrimônio subia o valor pago. Agora a conta arquivada não paga nem recebe mais nada: no lugar, a principal à vista (`Ledger.activeAccount` e `Ledger.payingAccount`), e a projeção conta o que era dela. A receita REC-02 ganhou o passo. Fica para o Hanry decidir: a conta fixa lançada num **cartão** arquivado continua indo para ele no "Paguei" sem folha (a folha mostra o nome do cartão). |
| 3.57 | 07/12/2026 | **Esconder valores** (RF-INI-04, ACS-04), dois defeitos achados durante a LA5b. **ERR-109**: na tela do cartão, a linha da fatura paga em parte ("Pago: R$ X · falta R$ Y") mostrava os valores com "Esconder valores" ligado; achado ao preparar a demonstração do cartão. **ERR-110**: numa varredura das ~60 telas com "Esconder valores" (um teste temporário, apagado), Análises mostrava o que entrou e saiu no mês escolhido das barras dos 6 meses, e o leitor de tela lia os valores das barras e de cada dia do calendário de calor; o funil lia os pontinhos em vez de "Valor escondido". Agora toda descrição diz "Valor escondido" (ACS-04). Só os campos de digitar valor mostram o valor, de propósito. A receita REC-04 ganhou a conferência com "Esconder valores" ligado. |
| 3.56 | 07/12/2026 | **LA5b em andamento** (o "Aprender o Cryo" animado, RF-GUI-09..13): depois das correções da reauditoria do backup 10, a LA5 voltou de onde parou, com as demonstrações "Fale em vez de digitar", "Corrija ou apague um lançamento" e "Categorias do seu jeito" (para quem vem da 1.9, sem as categorias sugeridas, esta ganha o passo de "Categorias sugeridas"; quem já tem as 40 vê 4 passos); 7 das 21 prontas. **ERR-108**: em "Anote escrevendo uma frase" e "Simule uma compra antes", o dedo terminava apontando para o botão de uma folha que já tinha fechado e sumia parado; agora toda peça que um roteiro cita é conferida na cena no instante em que é citada (`LessonDemoTest.cadaPecaDoRoteiroEstaNaCena`). Receita nova no livro de receitas: **REC-11**, as demonstrações (11.8a). |
| 3.55 | 07/12/2026 | **A revisão de todos os pontos de gravação do backup pela regra única da área** (REC-03; pedido do Hanry, pela coordenadora), no mesmo branch de correções, um commit por erro. **ERR-106**: guardando várias cópias na pasta, a arrumação apagava as cópias antigas pelo nome, sem ler o conteúdo (RF-BKP-08 e RF-BKP-12: agora só sai a cópia cujo conteúdo inteiro, lido na hora, ainda é exatamente o que este celular gravou; as gravadas antes da 2.0, sem essa prova, ficam na pasta). **ERR-107**: o backup salvo à mão e a planilha diziam que salvaram sem ler o arquivo de volta (RF-BKP-01 e RF-BKP-03: agora todo arquivo que a pessoa salva passa pela gravação conferida, e o arquivo pela metade sai). E o **seguimento do ERR-103** (o critério da reauditoria: "não confundir envelope estruturalmente legível com cópia autenticada"): o aviso do backup trancado com outra senha e os comentários do código tratavam o envelope bem formado como um backup inteiro; agora os dois avisos, nas 14 línguas, dizem que sem a senha não dá para conferir se ele está inteiro, e o arquivo só é substituído pela escolha da pessoa (RF-BKP-12, RF-SEG-04). Suíte inteira: 1.501 testes, nenhuma falha (32 só rodam sob pedido). |
| 3.54 | 06/12/2026 | **As correções da reauditoria do backup 10 da 2.0** (o Goiaba; pedido do Hanry, pela coordenadora: "Correção de bugs, erros e vulnerabilidades tem prioridade máxima"), num branch só de correções (`correcoes-2.0`, saído do commit local da auditoria do backup 7), um commit por erro, com o ID na mensagem; a LA5 ficou pausada (o backup 12 guarda o que estava pela metade). **ERR-104** continuava aberto em três furos, todos no RF-BKP-12 (reescrito): a leitura que não terminava (um arquivo maior que o limite, uma falha) contava como "pode gravar"; a data de dentro do arquivo servia de prova de que ele era deste celular (outro conteúdo com a mesma data passava, e a do lado podia ser apagada); e a devolução da cópia para a nuvem gravava por cima de conteúdo diferente ou desconhecido entre olhar e gravar. Agora a prova é sempre o conteúdo inteiro (os bytes ou o SHA-256 do arquivo todo), a leitura que não termina não grava e diz o motivo, o arquivo é lido de novo logo antes da gravação, e a cópia nunca volta sozinha para a nuvem: o destino pausa até a pessoa decidir em "Conferir e decidir" (a decisão vale só para o que ela viu), e "Fazer backup agora" não passa por cima da pausa. **Regra única da área** no livro de receitas (REC-03): nunca gravar por cima sem prova de que pode. |
| 3.53 | 05/12/2026 | **As correções da auditoria do backup 7 da 2.0 e o livro de receitas** (a Maçã; pedido do Hanry, 05/12/2026: pausar a LA5 e corrigir primeiro, "Corrige primeiro"), cada uma com a linha no `docs/ERROS.md` e o teste-guarda que falha no código anterior (conferido pondo de volta, de mentira, o comportamento antigo). **ERR-102** (alta): o "Descartar" da cópia guardada neste celular apaga só a cópia exata que a pessoa viu e espera a vez do backup (RF-BKP-12). **ERR-103** (média): o backup trancado e cortado no meio, ou de outra senha, não esconde mais o backup inteiro que ficou ao lado (RF-BKP-12, RF-SEG-04). **ERR-104** (média): devolver a cópia para a nuvem nunca grava por cima de um backup inteiro de outro celular; vira um conflito que a pessoa decide (RF-BKP-12). **ERR-105** (achado ao escrever as mensagens): os caminhos de menu nos textos usam, em cada língua, os nomes de verdade das telas (japonês, chinês e hindi apontavam para menus com outro nome); regra nova no `PrdConformanceTest` (11.9). **Livro de receitas (PRC-13, seção 11.8a)**, pedido do Hanry: os erros resolvidos viram o passo a passo de cada tipo de trabalho, para as próximas versões não repetirem os erros na produção; a definição de pronto (11.4) passa a conferir a receita. 4 textos novos nas 14 línguas. Suíte inteira: 1.485 testes, nenhuma falha (32 só rodam sob pedido). |
| 3.52 | 05/12/2026 | **LA5 da 2.0 em andamento: o "Aprender o Cryo" animado** (RF-GUI-09..13 detalhados a partir da prévia aprovada). Tela nova **TELA-DEMO** (`learn/demo/{lesson}`, `ui/learn/LessonDemoScreen.kt`) com o tocador (DS-COMP-32): a cena feita com as peças de verdade das telas, o dedo, o zoom, a legenda, a barrinha dos passos e os controles; no fim, "Ver de novo" e "Ir para". O cartão da dica ganha três botões ("Agora não", "Ir para" e "Me mostra como") e a lista de "Aprender o Cryo" abre a demonstração (RF-GUI-11). As 3 lições novas com as regras delas (a calculadora, Simular compras e "Me devem") e 3 contadores novos (RF-GUI-01 e 12; o anel conta de 21). RF-GUI-10 detalhado: com "Esconder valores", os valores da pessoa ficam escondidos e o exemplo que a demonstração digita aparece, como no app quando a pessoa digita; os dados de exemplo que completam a demonstração ficam só na memória. RF-GUI-13 detalhado: os passos parados também com o leitor de tela; o texto da cena até 100%, a legenda e os controles com a fonte do celular. **ERR-101**: as lições das dívidas e dos investimentos ganhavam os pontos da aba Início (RF-GUI-04), mas desde a 1.9 moram em Planejar. |
| 3.51 | 05/12/2026 | **As correções da auditoria do backup 6 da 2.0** (o Goiaba e a Maçã; pedido do Hanry, 05/12/2026: "Inclua e faça as correções antes de comitar. Correção de bugs, erros e vulnerabilidades tem prioridade máxima"), cada uma com a linha no `docs/ERROS.md` e o teste-guarda que falha no código anterior. **ERR-097** (alta): o backup único ainda podia ficar sem cópia inteira (RF-BKP-12 revisto): na nuvem, a cópia anterior agora fica guardada neste celular (`BackupRecovery`, em `noBackupFilesDir/backup-recovery/`) antes de o arquivo ser tocado, e Ajustes › Backup automático a oferece enquanto existir (imagem 175); na pasta, o arquivo danificado com o backup inteiro ao lado oferece o do lado (176), nada é arrumado antes de o arquivo novo ser lido de volta e só sai do lado o que é deste celular. **ERR-098** (média): em "Me devem", os juros do que volta a mais são uma conta, nunca um número guardado à parte (RF-DIV-12 revisto: a mesma conta pela folha "Recebi" e pelo formulário, na ordem em que aconteceu; editar, apagar e desfazer acertam sozinhos); o ajuste ("Atualizar saldo") guarda a hora em que foi feito (DAD-18: `debt_adjustments.createdAt`, no banco 7 e no backup 3, ainda não publicados). **ERR-099** (média): em "Me devem" vale o centavo exato (RF-DIV-10 revisto; "Eu devo" continua com a folga de R$ 0,50). **ERR-100** (baixa): "Virar conta fixa" mostra, antes do "Salvar", quanto a conta fixa soma e a diferença para o preço (RF-SIM-03 revisto). 18 textos novos nas 14 línguas (12 do backup e 6 da conta fixa). Suíte inteira: 1.452 testes, nenhuma falha (32 só rodam sob pedido). Na mesma mensagem, a **prévia da LA5** (RF-GUI-14: as duas demonstrações) foi aprovada pelo Hanry ("1: certo, aprovados"); logo depois, ele respondeu às duas dúvidas da resposta 14 (RF-GUI-10: os dados reais também pela lista; RF-GUI-11: "Ir para" também no fim da demonstração). |
| 3.50 | 04/12/2026 | **As correções da auditoria do backup 4 da 2.0** (o Goiaba; pedido do Hanry: "todas as coisas que o Goiaba colocou para corrigir, você vai colocar para corrigir agora"), antes da LA5, cada uma com a linha no `docs/ERROS.md` e o teste-guarda que falha no código anterior. **ERR-090**: o backup único nunca fica sem uma cópia inteira (RF-BKP-12; na pasta, o novo vai ao lado primeiro e é conferido antes de substituir o de sempre; na nuvem, a cópia anterior volta se a gravação falhar). **ERR-091**: "É este", "Não é" e "Juntar" das contas fixas conferem de novo, na hora de gravar, que nada mudou depois que a lista apareceu (RF-CFX-05). **ERR-092**: só a linha marcada reserva o outro lado da transferência entre as contas da pessoa (RF-IMP-27). **ERR-093**: a importação grava os lançamentos e o acerto do saldo numa transação só, e o desfazer também; o que vem depois de gravar nunca faz a tela dizer que não importou (RF-IMP-14 e 24). **ERR-094**: o campo do emoji só aceita um emoji de verdade (RF-AJU-16). E as duas pendências da auditoria da 1.9: **ERR-095**, a conta fixa que vem de Simular compras fica com a parcela de sempre (RF-SIM-03), e **ERR-096**, mudar só a arrumação das telas faz o backup automático gravar (RF-BKP-09, RF-ORG-04). Dois textos novos nas 14 línguas (`cfx_changed`, "Isso mudou depois que a lista apareceu", e `icon_emoji_not`, "Isso não é um emoji"). O guarda do ERR-042 passou a entregar o lançamento inteiro ao "Juntar" (a assinatura nova), com as mesmas conferências e mais uma; `PurchaseSimTest.aContaFixaQueACompraVira` passou a esperar a parcela de sempre (não é teste-guarda). Banco e backup sem mudança. Suíte inteira: 1.424 testes, nenhuma falha (32 só rodam sob pedido). |
| 3.49 | 04/12/2026 | **LA3 da 2.0 feita: "Me devem"** (RF-DIV-10..14, DAD-18). Planejar › Dívidas ganha no alto "Eu devo \| Me devem" (`DebtsPart`); em "Me devem", o total "A receber", cada pessoa num bloco (quanto falta receber, o combinado e como está: atrasado no tom de atenção, perto do dia combinado no tom de informação, em dia) com o "Recebi", e os "Recebidos e arquivados" (`ui/screens/ReceivableScreens.kt`). O cadastro pergunta quem é, quanto te deve hoje, se o dinheiro saiu agora de uma conta ("Emprestei agora": o Cryo lança a saída, um "Emprestei") ou se é de antes (nenhuma conta muda), o combinado (quando puder, uma data ou parcelas, divididas sozinhas: 1.000 em 10x = 100 cada), o lembrete de cobrar e a conta em que o dinheiro costuma voltar. Na tela de cada um: "Recebi" (o que volta a mais vira "Juros combinados"), "Emprestei mais" e "Atualizar saldo" (o zero perdoa o resto), cada um com o desfazer, a linha "Emprestado ao todo" (o que estava no cadastro mais o que saiu depois) e o histórico. No Patrimônio da Carteira, a linha "A receber" abre "Me devem". No formulário, uma saída da conta vira "Emprestei" e uma entrada, "Recebi de volta" (e voltam a ser despesa e receita). Rotas `plan?tab={tab}&side={side}` e `debt/edit/{id}?side={side}` (`side=1` abre "Me devem" e o cadastro de quem me deve). Banco versão 7 (migração 6→7 automática, com todas as dívidas que já existem em "Eu devo") e backup versão 3. 109 textos novos nas 14 línguas. Testes novos: `ReceivablesTest`, `ReceivablesDataTest` e `ReceivablesFlowTest` (imagens 170 a 174); o `MigrationTest` ganhou a migração 6→7 e o `CrashSmokeTest` abre as telas de "Me devem" nas seis situações. Suíte inteira: 1.414 testes, nenhuma falha (32 só rodam sob pedido); dois testes do backup automático, que trocavam a versão 2 escrita no arquivo por uma mais nova, passaram a usar `Backup.VERSION` (não são testes-guarda). |
| 3.48 | 04/12/2026 | **Opção A da LA4, aprovada pelo Hanry: no empate, a categoria sugerida ganha** (RF-AJU-15). Quem já usa e põe uma sugerida pelo + tem a mesma palavra-chave também numa categoria de hoje (o "uber" no Transporte, a "cerveja" no Lazer). Agora, no empate, a frase, a voz e a importação escolhem a sugerida, reconhecida pelo ícone (`CategorySuggestions.winsTie`, usada pelo `PhraseParser` e pelo `CategoryGuesser`). As categorias da pessoa não mudam, e o que ela já lançou continua vindo antes das palavras-chave. Teste novo: `CategoryIconsTest`.`aSugeridaGanhaOEmpate`. |
| 3.47 | 04/12/2026 | **LA4 da 2.0 feita: mais ícones, um emoji como ícone e as 15 categorias sugeridas** (RF-AJU-15 e 16, DS-COMP-30 e 31, DAD-19). A folha "Escolher o ícone" com os 84 ícones em 10 grupos e, no alto, "Usar um emoji" no filtro B; as "Categorias sugeridas" em Ajustes › Categorias, com o + e o desfazer, cada uma logo depois da categoria de sempre que ela acompanha; quem instala agora começa com as 40 categorias. Testes novos: `EmojiIconTest`, `CategoryIconsTest` e `CategoryPickerFlowTest` (imagens 166 a 169). Como as palavras-chave mais específicas passaram para as sugeridas (RF-AJU-15), oito conferências dos testes de frase, voz e importação (`PhraseParserTest`, `SpokenTest`, `StatementImportTest`) passaram a esperar a categoria nova de quem instala agora: o Uber em "App de transporte e táxi", a farmácia em "Farmácia", a gasolina em "Combustível" e a padaria em "Café e lanches". O `MigrationTest` da 1.0 passou a montar as 24 categorias que a 1.0 tinha de verdade, no lugar que elas tinham (antes usava as de quem instala hoje, que agora são 40); todas as conferências dele continuam. Nenhum desses é teste-guarda do `docs/ERROS.md`. Nada muda no banco nem no backup. Suíte inteira: 1.392 testes e nenhuma falha (32 só rodam sob pedido). |
| 3.46 | 04/12/2026 | **LA4 da 2.0 em andamento: mais ícones, um emoji como ícone e as 15 categorias sugeridas** (RF-AJU-15 e 16 detalhados a partir das prévias aprovadas). Os 37 ícones de hoje e 47 novos (os 46 da prévia 1 e o do Cashback da prévia 3, a troca de moedas) em 10 grupos, numa folha nova, "Escolher o ícone" (DS-COMP-31), que abre pelo "Trocar o ícone" do cadastro da categoria; no alto dela, "Usar um emoji": o emoji do teclado desenhado no filtro B, na cor da categoria e do tamanho dos ícones (DS-COMP-30), em todo lugar onde aparece o ícone da categoria, guardado no próprio ícone (DAD-19, sem mudar o banco). Em Ajustes › Categorias, "Categorias sugeridas" embaixo de cada aba, com o + e o desfazer; a sugerida entra logo depois da categoria de sempre que ela acompanha. Quem instala agora já começa com as 15, e as palavras-chave mais específicas passam para elas (nenhuma fica repetida no mesmo tipo, nas 14 línguas); o orçamento pela renda põe os ícones novos de necessidade nas necessidades. |
| 3.45 | 04/12/2026 | **LA2 da 2.0 feita: a calculadora no campo de valor** (RF-CAL-01..04, seção 6.24). Todo campo de dinheiro do Cryo é o `AmountField`, e ele ganha no canto o botão da calculadora; a folha tem o teclado do próprio Cryo (os números, a vírgula ou o ponto da língua, + − × ÷, %, apagar e limpar), a conta digitada em cima e o resultado ao vivo embaixo, e "Usar R$ X" põe o valor no campo. A conta é uma regra pura (`domain/Calculator.kt`): números exatos, × e ÷ antes de + e −, a porcentagem como no celular, o arredondamento no centavo (na unidade no iene e no won) e o porquê quando o resultado não serve (negativo, zero, divisão por zero, acima do limite do campo). Componente novo DS-COMP-29 (`CalculatorSheet`). 19 textos novos nas 14 línguas. Testes `CalculatorTest` e `CalculatorFlowTest` (imagens 162 a 165: a folha, o porquê, a fonte em 200% e o árabe). Nada muda no banco nem no backup. |
| 3.44 | 04/12/2026 | **DLA das novidades da 2.0 aprovada pelo Hanry** (as 15 respostas, pela outra sessão do Claude; seção 11.1f). Requisitos novos: **RF-CAL-01..04** (a calculadora no campo de valor, seção 6.24), **RF-DIV-10..14** e **DAD-18** ("Me devem", dentro de Planejar › Dívidas: emprestar não é gasto e receber de volta não é renda, com uma linha própria no fim do mês e "A receber" no Patrimônio; banco versão 7 e backup versão 3), **RF-AJU-15 e 16** revistos (as três prévias de 03/12/2026 aprovadas: os 46 ícones novos em 10 grupos, o filtro B, com os detalhes, e só as 15 categorias sugeridas) e **RF-GUI-09..14** (o "Aprender o Cryo" como um mini-filme: as 18 lições e 3 novas, com a prévia de duas antes do código; na dica do dia, "Me mostra como", com os dados da pessoa, e "Ir para"). Para depois (seção 12): corrigir um número no meio do valor, valendo para todos os campos de valor, e anotar "Me devem" por frase e por voz. Ordem: LA2 → LA4 → LA3 → LA5. |
| 3.43 | 04/12/2026 | **DLA das novidades da 2.0 (LA2 a LA5), para o Hanry aprovar** (seção 11.1f; nenhum código antes do ok, PRC-11). LA2: a calculadora no campo de valor, numa folha com o teclado de calculadora do próprio Cryo. LA3: as contas a receber, com o nome "Me devem", dentro de Planejar › Dívidas ("Eu devo \| Me devem"); emprestar não é gasto e receber de volta não é renda; banco versão 7 e backup versão 3. LA4: a LA11 da 1.9, com as prévias de 03/12/2026 para ele confirmar. LA5: o "Aprender o Cryo" como um mini-filme feito com as telas do próprio Cryo, com passo a passo, zoom e legenda (as palavras dele: "quase que um vídeo explicando como usar aquela funcionalidade do Cryo"). As perguntas estão no fim de cada item. |
| 3.42 | 04/12/2026 | **O sino do Início também sai da linha principal, e a lista da 2.0 fecha.** Respostas do Hanry (04/12/2026, pela outra sessão do Claude): "1 - sim, entra, se é necessário então entra" (o mesmo remédio no sino do Início, a parte (c) da DLA da LA1) e "2 - sim, fechada. Dou o OK" (a lista da 2.0). **ERR-089** (o Início ia ao cofre do Android durante o desenho para saber se cada aviso já tinha sido visto: 5 idas a cada abertura com os dados de exemplo), guarda `BellFreezeTest`. A **RNF-EST-03** passa a cobrir o sino e a central, e a volta a uma tela com os mesmos dados mostra o resultado na hora (nada aparece um instante depois). Suíte inteira: 1.349 testes e nenhuma falha (32 só rodam sob pedido). A DLA das novidades (LA2 a LA5) vem a seguir. |
| 3.41 | 04/12/2026 | **A 2.0 começa pelas correções** (pedido do Hanry, 04/12/2026: "comece a 2.0 pelas correções"; seção 11.1f). **LA1 da 2.0**: Planejar › Contas fixas travava antes de aparecer (issue #15, item 8). A causa foi medida (as sugestões das contas fixas iam ao cofre do Android, um HMAC no Keystore, uma vez por lançamento dos últimos ~4 meses, durante o desenho da tela: 74 idas com os dados de exemplo) e a DLA aprovada pelo Hanry ("certo"; "só isso. Aprovado."): **RNF-EST-03** nova (nada de cofre na linha principal enquanto uma tela se desenha), **ERR-088**, guarda `BillsFreezeTest`. **Escopo da 2.0 aprovado** pelo Hanry: a correção, a calculadora no campo de valor, as contas a receber, a LA11 da 1.9 e o "Aprender o Cryo" animado; a UPIE e o seletor vão para a 2.1; o Cryo para iPhone e o XPENC ficam em stand-by; o resto do roteiro antigo da 2.0 vira "ideias para depois" (seção 12). O issue #10 (o teclado) e o #12 (as notas) já tinham saído na 1.9: o Hanry fecha os dois no GitHub. |
| 3.40 | 04/12/2026 | **1.9 publicada no GitHub, sem a LA11.** O Hanry testou o APK ("o app tá simplesmente perfeito"), deu o "pode comitar" e depois o "lança a 1.9": commit em `versao-1.9` e push de `versao-1.9` e `main`; a Release `v1.9`, com `Cryo-1.9.apk` (compilado num clone limpo do commit da versão; compilado de novo em outra pasta, sem a chave e com a assinatura copiada, sai idêntico byte a byte), é do Hanry. A **LA11 passou para a 2.0** (decisão dele, 04/12/2026): RF-AJU-15 e RF-AJU-16 marcados 🔵 2.0; a 2.0 no roteiro (seção 12) ganha a LA11. A próxima versão é a 2.0, com as LAs ainda por fechar (PRC-11). |
| 3.39 | 04/12/2026 | **1.9: pronta para o teste do Hanry, menos a LA11.** `versionCode` 14 e `versionName` 1.9; as notas da versão em `CHANGELOG.md` (inglês) e `docs/CHANGELOG.pt-BR.md` e o `changelogs/14.txt` nas 14 línguas da loja (até 500 caracteres); os READMEs nas 14 línguas com a transferência entre as contas da pessoa e o Simular compras; CLAUDE.md e `docs/VISUAL.md` com a 1.9. Na revisão da LA10, **ERR-087**: na folha da compra, a forma de pagar voltava para a de antes ao girar o celular (agora guardada como os outros campos; o guarda `SimulateFlowTest.girarOCelularGuardaComoPagar` falha no código anterior). Suíte inteira: 1.332 testes e nenhuma falha (32 só rodam sob pedido); depois, o guarda novo e as classes da área de novo, sem falha. A chave de assinatura não está neste contêiner: o APK de teste é o de depuração (`Cryo-1.9-debug.apk`, o ID `.debug`, instala ao lado do oficial). Falta a **LA11** (as prévias esperam o ok do Hanry) e, depois dela, uma linha a mais nas notas e as imagens da loja e do guia visual. |
| 3.38 | 04/12/2026 | **1.9: LA10 feita** (RF-SIM-01 a RF-SIM-04, TELA-SIMULAR). "Simular compras" (`ui/screens/SimulateScreen.kt`, rota `simulate`): a pessoa anota uma ou várias compras (no cartão ou na conta, à vista ou parceladas, num mês de hoje até 23 meses à frente) e vê na hora, numa frase, se cabem no fim do mês ("Cabe: no fim de novembro sobram…" / "Não cabe: …faltam…; em 2 parcelas no cartão, cabe"), com o porquê aberto em "Como cheguei nesse número" (o fim de cada mês sem e com as compras, os orçamentos, as faturas e quanto o parcelado custa a mais). Nada é guardado: as compras viram movimentações de mentira numa cópia dos dados (`domain/PurchaseSim.kt`), e o fim do mês ganhou a conta de um mês que ainda não começou, só com o que é certo (`MonthEnds.at`; o `MonthEnds.of` do Início continua igual). "Lançar" e "Virar conta fixa" abrem o formulário já preenchido (os endereços de TELA-LANCAR e TELA-FIXA-EDITAR ganharam `preset`), sem salvar nada antes do "Salvar". O atalho "Simular" fica logo depois de "Lançar" no Início e o bloco-botão "Simular uma compra" em Planejar › Orçamentos. O seletor de mês ganhou a seta de voltar desligável (`MonthSelector(prevEnabled)`): a simulação não volta para antes do mês de hoje. 55 textos novos nas 14 línguas (54 e um plural); o banco continua na versão 6. Imagens 159 a 161 (`SimulateFlowTest`); regra pura em `PurchaseSimTest`; `CrashSmokeTest` com a tela vazia, com compras e os dois formulários preenchidos. |
| 3.37 | 03/12/2026 | **1.9: LA16 feita** (RF-PLA-01 e RF-PLA-02). Planejar passa a ter cinco partes numa fileira de caixinhas quadradas de cantos redondos, com o ícone e o nome (Orçamentos · Contas fixas · Metas · Investimentos · Dívidas: `PlanParts` em `ui/screens/PlanScreens.kt`, `InvestmentsPart` em `ui/screens/WalletScreens.kt`, `DebtsPart` em `ui/screens/DebtScreens.kt`); as cinco cabem lado a lado num celular comum (em pt-BR a partir de ~376 dp) e, numa tela estreita ou com a fonte grande, a fileira rola com a escolhida sempre inteira à vista. A Carteira fica com o Patrimônio, as Contas e os Cartões; no Patrimônio, Investimentos, Metas e caixinhas e Dívidas levam à parte certa de Planejar, e o Voltar traz de volta à Carteira (RF-GES-04). A rota própria das dívidas (`debts`) saiu: o bloco e o atalho do Início, o aviso de dívida, as lições do guia e o fluxo de Análises abrem `plan?tab=4` (e os investimentos, `plan?tab=3`). Três textos do formulário de lançamento passam a apontar para Planejar (duas chaves mudaram de nome) e há um texto novo (o Investimentos vazio), nas 14 línguas. Imagens 155 a 158 (`PlanPartsTest`); a 85 passa a mostrar a parte Investimentos. O `AppFlowTest` agora responde a pergunta do lembrete da primeira abertura antes de usar o Início, como uma pessoa (desde a LA7 a folha tem o "Salvar", e o teste achava dois). |
| 3.36 | 03/12/2026 | **1.9: LA8 feita** (RF-ALC-05; issue #11). Ajustes › Aparência ganha "Botão do meio da barra": **Voz** (o padrão, como sempre: tocar fala, segurar escreve) ou **Escrever (+)** (um "+" no lugar do microfone: tocar abre o campo de escrever, segurar fala). Uma frase embaixo explica os dois gestos da escolha feita; o leitor de tela fala o nome do toque e o do toque longo; a lição do guia sobre a voz passa a falar do segurar quando o botão é o "+". 6 textos novos nas 14 línguas; o ajuste fica no DataStore (`bar_button`), fora do backup, como o tema; o banco continua na versão 6. |
| 3.35 | 03/12/2026 | **1.9: LA9 feita** (RF-LAN-11, RF-EXT-13; issue #12). O lançamento rápido (a folha de conferir) ganha "Adicionar nota", que abre o campo com o cursor nele; o campo passa a se chamar "Nota (opcional)" (antes "Observação") e, quando o rascunho já tem nota, aparece aberto. Na linha do Extrato (e nas outras listas de lançamentos), o lançamento com nota mostra as duas coisas: o iconezinho de nota e o começo dela numa linha só. A nota inteira continua na tela do lançamento, na busca do Extrato e no backup. 3 textos novos nas 14 línguas; o banco continua na versão 6. |
| 3.34 | 03/12/2026 | **1.9: LA15 feita** (RF-IMP-27). Na conferência do extrato de uma conta, a linha que parece ir para (ou vir de) outra conta da pessoa ganha a pergunta "Isso foi para a sua conta X?" na própria linha; com "Sim", entra como transferência (fora dos gastos e da renda) e, se o outro lado já estava no Cryo como entrada ou saída comum, ele vira a transferência, sem criar outro lançamento (o desfazer o devolve). A resposta vale para o próximo extrato, e o "Não" também. Sinais: o documento e a descrição que a pessoa confirmou (só HMAC), o nome do Perfil e o nome da outra conta. No extrato da outra conta, a mesma transferência aparece como "Já está no Cryo". 20 textos novos nas 14 línguas; o banco continua na versão 6. |
| 3.33 | 03/12/2026 | **1.9: LA7 e LA12 feitas** (RF-AVI-12). A folha do horário do lembrete do dia tem o relógio já aberto (a hora e o minuto livres); as sugestões só mexem no relógio e nada é salvo antes do "Salvar", na primeira abertura e em Ajustes › Avisos e sons (ERR-085). O relógio segue o jeito de ler as horas da língua: o coreano e o árabe abriam o de 24 horas (ERR-086). Saíram os textos "Lembrar às %1$s" e "Outro horário" das 14 línguas. |
| 3.32 | 03/12/2026 | **1.9: LA14, LA6, LA3, LA5 e LA4 feitas** (RF-CON-10, RF-IMP-25, RF-IMP-26 e RF-DEV-06). A carteira de dinheiro nunca fica negativa, com a marca do que faltou no extrato dela e o "Ajuste do saldo" ao corrigir (`domain/CashWallet.kt`, ERR-081). O arquivo sem movimentações recebe a mensagem de exportar de novo, em todos os formatos, e nunca abre "Escolher colunas" (ERR-082); "Escolher colunas" mostra o Identificador, com "Nenhuma" (ERR-083); o relatório da leitura que não deu certo leva o começo do arquivo, anonimizado na versão anônima (ERR-084). A LA4 (PDF e OFX não lidos) fica coberta pelas duas últimas, já que os arquivos não serão mandados de novo. O banco continua na versão 6. |
| 3.31 | 03/12/2026 | **1.9: LA13, LA1 e LA2 feitas** (RNF-EST-02, RF-LNG-12 e RNF-ACS-02). O teclado não cobre mais nenhum campo: toda lista com campo de texto reserva o espaço dele (`ui/components/Keyboard.kt`, ERR-080, `KeyboardTest`). Uma fonte só para cada arquivo de ajustes fora do banco (`data/PrefsWatch.kt`): toda gravação avisa as telas abertas (o horário do lembrete, a voz, o orçamento pela renda e as sugestões das contas fixas, a central de avisos, o guia, o modo desenvolvedor). O motor confere a língua e a moeda; trocar a língua pela folha, pelo celular ou pela página do Android 13+ muda tudo na hora, inclusive os canais de aviso, o widget e a notificação do modo compras. Achados na revisão e corrigidos: "Esconder valores" não escondia os valores das frases do motor na central e no destaque do Início; o primeiro som não tocava; o aviso de permissão das notificações não sumia ao voltar dos Ajustes do Android. ERR-073 a ERR-079, com os testes-guarda `ChangeNowTest` e `LocaleFollowTest`. |
| 3.30 | 03/12/2026 | **DLA da 1.9 aprovada** pelo Hanry ("certo, aprovado"), com as respostas dele (seção 11.1e): as mudanças que não aparecem na hora são vistas principalmente nos Ajustes (RNF-EST-02); a carteira de dinheiro segue "entrou, soma; saiu, tira" e nunca fica negativa (RF-CON-10); a importação pode usar o número de documento da pessoa, guardado só como HMAC (RF-IMP-27); a nota aparece na linha do Extrato com o ícone e o começo (RF-EXT-13); Planejar ganha cinco partes em caixinhas squircle (RF-PLA, seção 6.23); a simulação de compras é na hora, com destaque nos atalhos do Início, e manda para o lançamento ou para as contas fixas (RF-SIM); a LA4 segue sem os arquivos (RF-IMP-25, RF-DEV-06). Requisitos novos: RF-LAN-11, RF-EXT-13, RF-CON-10, RF-IMP-25 a 27, RF-DEV-06, RF-LNG-12, RF-AVI-12, RF-ALC-05, RF-AJU-15 e 16, RF-PLA-01 e 02, RF-SIM-01 a 04, RNF-EST-02 e RNF-ACS-02. O documento da UPIE fica em `docs/UPIE.md`, transcrito do PDF (pedido do Hanry; o PDF não entra no git, ERR-010). O banco continua na versão 6. |
| 3.29 | 03/12/2026 | **Lista da 1.9 fechada** pelo Hanry ("finaliza as da 1.9") e **DLA proposta** pelo Claude (seção 11.1e), com as causas achadas no código: o motor guarda os textos na língua e na moeda de antes (LA13 e LA1), o Início não reserva o espaço do teclado (LA2), a carteira de dinheiro é tratada como conta de banco (LA14), o relatório é montado sem o arquivo quando a leitura falha (LA5) e o horário sugerido salva sozinho (LA7). As três marcadas "1.9 ou 2.0" ficam na 1.9. A **UPIE** (documento do Hanry, "LA — UPIE") vai para a **2.0**, junto com o iPhone na AltStore PAL e o XPENC; a LA15 é o primeiro tijolo dela. Esperando o Hanry aprovar a DLA (PRC-11). |
| 3.28 | 03/12/2026 | **Mais quatro itens na lista da 1.9** (seção 11.1e): as mudanças que não aparecem na hora (LA13, defeito; para o Hanry, o mais grave: "HORRÍVEL"), a carteira de dinheiro em espécie que fica negativa (LA14, defeito), a importação que reconhece a transferência para outra conta da mesma pessoa (LA15) e os Investimentos e as Dívidas levados da Carteira para Planejar (LA16). Os números são só nomes: a ordem de fazer segue a gravidade. Esperando o Hanry fechar a lista e liberar a DLA (PRC-11). |
| 3.27 | 03/12/2026 | **Lista da 1.9 ampliada** (seção 11.1e). O CSV do Nubank que o Hanry mandou só tinha o nome das colunas, nenhuma movimentação: é por isso que ele ficava preso em "Escolher colunas" (LA6, defeito novo); o Identificador já era reconhecido, só não aparece na tela (LA3). Entram o horário do lembrete que "vai direto" (LA7), as issues #11 e #12 (LA8 e LA9), o planejamento de compras esporádicas (LA10), mais categorias e ícones com o emoji padronizado (LA11) e o horário livre do lembrete (LA12); os repetidos foram juntados (o teclado é a LA2, o "+" é a LA8). Para a **2.0**: o Cryo para iPhone, publicado na AltStore PAL. Esperando o Hanry fechar a lista e liberar a DLA (PRC-11). |
| 3.26 | 03/12/2026 | **Lista da 1.9 anotada** (seção 11.1e): quatro defeitos achados no teste da 1.8 (o idioma que não trocava na 1.7, o teclado por cima do "Anotar por frase" no fim do Início, que é a issue #10, o Identificador que falta em "Escolher colunas" e PDF e OFX não lidos), mais o relatório anônimo que sai vazio quando a leitura falha (LA5). Nenhum outro defeito ficou para trás (conversas desde 20/11, as LAs do PRD e as issues). Por isso a **1.9 vira uma versão normal** (decisão do Hanry, 03/12/2026): primeiro os defeitos, depois as novidades. Esperando o Hanry fechar a lista e liberar a DLA (PRC-11). |
| 3.25 | 03/12/2026 | **1.8 publicada** ("publique esta versão" do Hanry): push de `versao-1.8` e `main`; a Release `v1.8` é dele. **Roteiro novo** (decisão do Hanry): a **1.9 só corrige defeitos** (os que ele está achando no teste, muitos vindos de antes); tudo o que estava previsto para a 1.9 passa para a **2.0**. |
| 3.24 | 02/12/2026 | **1.8 pronta para o teste do Hanry**: as LAs 1, 2 e 4 a 12 feitas (RF-GES-04, RF-MOT-18, RF-CON-09, RF-AJU-14, RF-ANA-11, RF-GUI-08, RF-BLQ-09, RF-TEM-01..05, RF-ICO-01..04, RF-WID-08/09, RF-FES-01..07, DS-ICO-06, TELA-TEMA, TELA-FESTAS) e conferidas pelos testes citados em cada linha; 59 textos novos nas 14 línguas; nenhuma permissão nem biblioteca nova. |
| 3.23 | 24/11/2026 | **DLA da 1.8 aprovada pelo Hanry** (seção 11.1d): RF-GES-04 (o Voltar com memória, ERR-071), RF-MOT-18 (o gráfico do ano travado, ERR-072), RF-CON-09, RF-AJU-14, RF-ANA-11 (Pizza), RF-GUI-08, RF-BLQ-09, RF-WID-08/09 e a seção nova 6.22 (cor do tema RF-TEM, ícones RF-ICO e datas festivas RF-FES, TELA-TEMA, TELA-FESTAS, DS-ICO-06). Processo novo: **AD, Alteração Direta** (PRC-12). A LA3 (XPENC) vai para a 1.9. No F-Droid, a 1.6 não saiu reproduzível (o `classes.dex` diferente) e o mantenedor a tirou do merge request; a 1.7 passou. |
| 3.22 | 23/11/2026 | **1.7 pronta para o teste do Hanry**: os 11 lotes aprovados feitos (a LA5 ficou para a 1.8, seção 11.1c); o widget conferido para o F-Droid com os verificadores do próprio F-Droid, sem nenhum problema e com as mesmas permissões da 1.6 (**RF-WID-07**); os critérios do widget apontam para `WidgetTest` e `WidgetFlowTest`; o teste de fumaça (RNF-EST-01) passou a abrir também as telas novas (Ajustes com o bloqueio, telas com blocos escondidos, a folha de organizar, a tela de editar o widget); 47 textos novos nas 14 línguas. |
| 3.21 | 23/11/2026 | **DLA da 1.7 aprovada pelo Hanry** (lista fechada com 12 lotes, seção 11.1c): o bloqueio por tempo (**RF-BLQ-02** revisto, **RF-BLQ-08**) e o **modo privacidade** (**RF-BLQ-07**, issues #6 e #7); o funil de verdade, saltado e clicável (**RF-ANA-09** revisto); arrastar entre as abas (**RF-GES-01..03**); organizar os blocos em todas as telas (**RF-ORG-01..05**); o widget (**RF-WID-01..07**, com a biblioteca Glance, PRC-07). A LA5 (importar do xpenc, issue #5) vai para a 1.8. |
| 3.20 | 22/11/2026 | **Falha crítica de processo** (apontada pelo Hanry): o Claude recebeu os lotes da 1.7, fez a DLA sozinho e desenvolveu tudo sem o ok, e o Hanry ainda tinha informações novas para a 1.7. O PRC-11 ganha as **duas portas** com o ok explícito dele (LA → DLA e DLA → desenvolvimento); a DLA da seção 11.1c fica **não aprovada** e o código da 1.7, parado e sem commit, até a DLA ser refeita com os itens novos. |
| 3.19 | 22/11/2026 | **Lotes da 1.7** (pedido do Hanry, 22/11/2026: "melhorias pequenas e resolução de bugs como travamentos"; LA1 a LA6 da 1.7 e a DLA na seção 11.1c): caça a travamentos com um teste que abre todas as telas em situações difíceis (**RNF-EST-01**) e os defeitos achados (ERR-067 em diante); a saúde financeira sempre no topo de Análises (**RF-ANA-08**); o fluxo do dinheiro numa caixa só, com as vistas Barras e Funil à escolha e o funil redesenhado (**RF-ANA-09**, RF-ANA-03); tocar numa parte do fluxo abre as movimentações dela (**RF-ANA-10**, com o Extrato aberto num mês e numa categoria, **RF-EXT-12**); o calendário de calor nas cores da temperatura (**RF-ANA-02**, **DS-COR-06**). A proposta antiga da 1.7 passou para a 1.8. |
| 3.18 | 21/11/2026 | **1.6 lançada** ("pode publicar" do Hanry, depois do teste no celular): os requisitos marcados ✅ 1.6 passam a ✅ 1.6. A próxima é a **1.6.1**, com as pequenas melhorias do teste (a combinar). |
| 3.17 | 21/11/2026 | **Reforma visual da 1.6** (pedido do Hanry, 21/11/2026; lotes **LA9 a LA13**, DLA na seção 11.1b): central de avisos com o sino e um destaque só no momento certo (**RF-INI-19/20**); Início em blocos (**RF-INI-21**); tons pastel por prioridade (**DS-TOM**), blocos quase quadrados (**DS-BLOCO**), resumo com setinha (**DS-EXP**) e os princípios de psicologia da atenção que guiam tudo (**DS-PSI**); o **fim do mês real**, renda × despesas, sem cenários (**RF-PRV-10** reescrito, ERR-056 e ERR-064 com a lei nova; **RF-PRV-11** só no ano); Análises reorganizada (**RF-ANA-07**: saem as percepções, a previsão de metas e "O que se repete"; o fluxo em blocos; os 6 meses mais em cima); orçamento **Geral** e orçamentos em blocos (**RF-ORC-10/11**, DAD-17); contas fixas e metas mais limpas (**RF-FIX-13**, **RF-MET-07**); Ajustes por tipo e a voz numa segunda tela (**RF-AJU-13**, **RF-VOZ-16**). Telas novas: TELA-CENTRAL e TELA-VOZ. |
| 3.16 | 21/11/2026 | **Auditoria independente da 1.6** (relatório do GPT-6 conferido pelo Claude no código e com testes; correções aprovadas pelo Hanry em 21/11/2026): um lançamento agendado não apaga mais a recorrência inteira da projeção (RF-MOT-02, ERR-060); pagamento de dívida agendado só cobre parcela dentro do período e a de vencimento mais perto (RF-MOT-04, ERR-061); a importação não toma a mesma fatura sozinha por repetida e pareia pela fatura e pela data mais perto, nunca pela ordem do arquivo (RF-IMP-11, ERR-062); backup aberto com a palavra "cipher" nos dados abre sem senha (RF-SEG-03, ERR-063); o fim do mês sem o motor não conta o orçamento em dobro (RF-PRV-10, ERR-064); nenhuma chamada chega ao Whisper depois de fechar (RF-VOZ-09, ERR-065); o modelo de voz é conferido pelo SHA-256 no primeiro uso de cada abertura, cópia interrompida não deixa arquivo e modelo bom que não abre não é apagado (RF-VOZ-15, ERR-066). Conferidos e sem defeito: a criptografia do backup (RF-SEG-03), a compilação reproduzível (o APK sai idêntico compilado em outra pasta), o alinhamento de 16 KB das bibliotecas e a escolha do processador para o Whisper. Nenhum formato mudou (banco, backup, receita do F-Droid). |
| 3.15 | 20/11/2026 | **Reconstrução da 1.6.** O contêiner da sessão foi apagado entre 19 e 20/11/2026 com a 1.6 ainda sem commit (pela regra de só fazer push com a aprovação do Hanry). A 1.6 foi refeita a partir do **APK 1.6 que o Hanry testou** (os textos das 14 línguas saíram idênticos dele; a lógica, decodificada do código compilado) e do **registro da sessão** (os requisitos dos lotes LA1–LA8, palavra por palavra). Nenhum requisito mudou. Nos testes das línguas novas: as palavras-chave em russo e ucraniano são radicais, como no app ("зарплат"), e o registro por frase continua sem ler o milhar separado por espaço ("25 000"), como na 1.6. |
| 3.14 | 19/11/2026 | **Lotes LA1–LA8 aprovados na DLA** (Hanry, 19/11/2026), todos na **1.6**: saúde financeira no Início (**RF-INI-18**, LA1-1); extrato da conta por dia com o saldo depois de cada lançamento (**RF-CON-08**, LA2); a conta de cada lançamento à vista e o filtro por conta no Extrato (**RF-EXT-08/09**, LA3); a fatura da tela na compra nova e o último dia escolhido (**RF-CAR-12**, **RF-LAN-10**, LA4); agendados com cara própria, contas previstas no Extrato e pular um mês (**RF-EXT-10/11**, **RF-FIX-12**, DAD-16, banco versão 6, LA5); a lista de idiomas que tremia (**ERR-059**, DS-PAD-03, LA6); o orçamento com as contas fixas (**RF-ORC-09**, LA7); o orçamento na previsão do fim do mês (**RF-PRV-11**), a previsão de metas (**RF-MOT-16**) e "Como vou fechar o ano?" (**RF-MOT-17**) no lugar de "Próximos meses" (LA8). A chave "nunca mexer no saldo" na conta fixa não será feita (RF-FIX-12). |
| 3.13 | 18/11/2026 | **Lotes de alterações** (pedido do Hanry): os pedidos chegam em listas, os **LA** ("LA1 - 1.6"), anotados e numerados sem desenvolver; antes do código, cada lote passa pela **DLA** (Discussão da Lista de Alterações), em que cada item é analisado e perguntado; os lotes andam por **criticidade** (defeitos, depois ideias novas, depois ajustes pequenos). Fluxo: LA → DLA → desenvolvimento (PRC-11, seção 11.1a). |
| 3.12 | 18/11/2026 | **1.6** (pedidos do Hanry de 17/11/2026 e o que o F-Droid exige): o **modelo de voz sai do APK** (RF-VOZ-15, ERR-057: o F-Droid compila do código-fonte e recusa os 57 MB de pesos prontos; agora a pessoa baixa pelo navegador um dos seis modelos oficiais e o Cryo confere o tamanho e o SHA-256; o APK cai de ~65 MB para ~9 MB) · o **fim do mês que fecha** (RF-PRV-10, ERR-056: o número de cima é a soma das linhas, em Análises e no Início, com "Só o certo" e "Contar entradas avulsas") · **orçamento pela renda** (RF-ORC-07, RF-ORC-08) · **russo, ucraniano, árabe e hebraico** (RF-LNG-11, ERR-058), da direita para a esquerda no árabe e no hebraico, com rublo, grívnia, shekel, rial saudita, dirham e libra egípcia (RF-MOE-07). Tela nova TELA-ORC-RENDA. A 1.5 foi publicada no GitHub em 16/11/2026. |
| 3.11 | 17/11/2026 | Pedidos do Hanry antes de publicar: **RF-FIX-11** (conta fixa paga por fora, sem mexer no saldo) e **RF-EXT-07** (busca do Extrato com período e por valor). Ficaram para a próxima sessão, com a especificação no roteiro: orçamento a partir da renda e quatro línguas novas (russo, ucraniano, árabe e hebraico, com a escrita da direita para a esquerda). |
| 3.10 | 16/11/2026 | Revisão antes de publicar e novo teste do Hanry: **ERR-052** (marca forte do banco vence a seção no PDF), **ERR-053** (estorno sem a categoria do outro tipo) e **RF-IMP-24 / ERR-054**: o saldo do Cryo ficava diferente do banco pelo que já estava na conta antes do extrato; agora o leitor lê o saldo inicial e o final do PDF (nos três formatos em que o celular entrega o cabeçalho, **ERR-055**) e deduz o do OFX, a importação acerta sozinha o saldo inicial da conta — também ao reabrir um extrato já importado — e a tela mostra as etapas, com desfazer. |
| 3.9 | 14/11/2026 | Teste do Hanry na 1.5: **três defeitos no leitor de PDF** achados com um extrato de verdade (ERR-049 CNPJ colado no valor, ERR-050 cabeçalho de página virando data, ERR-051 traço do texto invertendo o sinal) — com os três corrigidos, o extrato dele fecha no centavo com o banco; **apagar uma importação inteira** (RF-IMP-23, TELA-IMPORTACOES); **estornar uma movimentação** (RF-LAN-09); **ERR-048**, a tela de avisos que só mudava depois de sair e voltar. |
| 3.8 | 13/11/2026 | Mais pedidos do issue #3 (fredericofqd), todos aprovados pelo Hanry para a 1.5: **escolher qualquer fatura do cartão** (RF-CAR-10 ampliado: "flexibilidade é lei, respeitando a lógica"), **a previsão diz em uma frase se a conta fica negativa e qual o menor saldo** (RF-MOT-04), **apoiar o Cryo** (RF-AJU-12) e a barra de desfazer que cobria o botão "Lançar" (ERR-046; na mesma auditoria, ERR-047: botão flutuante sem nome para o leitor de tela). Contas fixas mais completas (RF-FIX-06..10): ritmo (até anual), parcelas com juros, prazo e modelos por língua; **banco de dados versão 5** (DAD-15). |
| 3.7 | 12/11/2026 | **Numeração (decisão do Hanry)**: a próxima versão pública é a **1.5** e junta tudo o que foi construído depois da 1.4. As versões de trabalho 1.5, 1.6, 1.7, 1.8 e 1.9 nunca foram publicadas e viram **etapas da 1.5**; este documento passa a dizer 1.5 em todos os requisitos (só este histórico guarda os nomes antigos). `versionCode` 10. |
| 3.6 | 12/11/2026 | **1.9 construída**: contas fixas que se acertam com o extrato (RF-CFX), perfil (RF-PRF), guia "Aprender o Cryo" (RF-GUI) e sons mais abafados (RF-SOM-01 revisto) marcados como feitos, com o que mudou em relação à proposta. **Pedido de quem usa (issue #3 do GitHub, 12/11/2026)**: estorno no cartão lançado à mão e total da fatura que não batia; causa achada no código (ERR-043 e ERR-044) e requisitos novos RF-CAR-10 (escolher a fatura) e RF-CAR-11 (ajustar o total). Auditoria: ERR-040 a ERR-045 na biblioteca de erros. |
| 3.5 | 10/11/2026 | Retorno do Hanry no teste da 1.8: **o bloqueio não pedia a digital** ao fechar e abrir o app em menos de 1 minuto (RF-BLQ-02 revisto, ERR-039) e ligar a chave não confirmava nada (RF-BLQ-01 revisto); corrigido na própria 1.8. Decisões dele para a 1.9: foto no perfil (RF-PRF-01), pagamento na conta em que aconteceu e pergunta ao criar a conta fixa depois (RF-CFX-08), guia no padrão. |
| 3.4 | 10/11/2026 | Pedido do Hanry: **proposta da 1.9** (seção 6.19d): contas fixas que se acertam com o extrato importado (RF-CFX, com a causa dos "valores estranhos" conferida no código), perfil com a bolinha que abre os ajustes (RF-PRF) e guia local por regras (RF-GUI). |
| 3.3 | 10/11/2026 | **1.8 pronta**: a previsão nas telas (RF-PRV-08) e o aviso de ritmo com a previsão por categoria (RF-PRV-06); o conjunto passa a encolher o erro de cada modelo, não o peso (ERR-037, achado no caso do mercado do começo do mês); mundo `MONTHLY_SHOP` no laboratório; ERR-038. Versão 1.8 (versionCode 9). |
| 3.2 | 10/11/2026 | Pedido do Hanry: auditoria do código inteiro e **previsor novo, do zero** (RF-PRV, seção 6.12b), para a **1.8**. Auditoria feita e corrigida (RF-AUD); previsor do mês pronto e ligado ao motor, medido contra o da 1.5. Categorias e investimentos calculados (RF-PRV-06, 07); **falta só RF-PRV-08** (telas e textos). **Biblioteca de erros** `docs/ERROS.md` criada como lei (PRC-08), conferida por `KnownIssuesTest`. |
| 3.1 | 09/11/2026 | **1.7 construída**: requisitos marcados como feitos; avisos só em dois horários (RF-AVI-04, sem "horário silencioso" separado); telas TELA-ORCAMENTO-MES e TELA-AVISOS; voz mais rápida medida com o modelo de verdade (RF-VOZ-13: a janela curta erra valores e ficou de fora; atenção rápida como teste no modo desenvolvedor); fonte em 200% conferida (RF-ALC-04). |
| 3.0 | 09/11/2026 | **1.7 aprovada pelo Hanry**: barra com o botão de voz, tom "amigo", sons, **banco de dados mais flexível** (versão 4: remanejar o orçamento só no mês, dias sem gastos, ilustração das metas) com um **painel geral dos gastos**, sem mascote, lembrete do dia ligado **perguntando antes o horário**. Pedido novo: **nada de emoji de teclado**; ilustrações próprias no estilo do Cryo (RF-ILU). Estudo das notificações animadas e "ao vivo" do Android e da One UI (RF-AVI-09/10). |
| 2.9 | 09/11/2026 | Retorno do Hanry sobre a 1.6 ("gostei pra caramba", "lentinho, coisa de 5 segundos") e **proposta da 1.7** (seção 6.19c): avisos inteligentes no estilo Duolingo (RF-AVI), sons próprios (RF-SOM), momentos animados (RF-MOM), alertas de orçamento ao salvar e pelo ritmo (RF-ORC-04/05), botão de voz ao alcance do polegar como na One UI (RF-ALC) e voz mais rápida (RF-VOZ-13). |
| 2.8 | 09/11/2026 | 1.6 aprovada pelo Hanry ("aprovado; vamos testar em português primeiro"; permissão para compilar o Whisper) e feita: RF-VOZ-01..12 (Whisper no APK, microfone ao vivo com o eco, frases faladas em português, vários lançamentos, correções, escolha do ouvido em Ajustes). Permissão `RECORD_AUDIO` (RNF-PRIV-01). Análise de "um Cryo por língua" (seção 6.2a). |
| 2.7 | 09/11/2026 | Proposta da 1.6: voz no aparelho com Whisper e animação de eco (RF-VOZ, seção 6.2a), com as respostas do Hanry (Galaxy A55, aceita IA local se nada sair do celular). 1.5 guardada para lançar por volta de 07/12/2026. |
| 2.6 | 07/11/2026 | Pedido do Hanry depois de testar a 1.5: **motor financeiro** robusto e todo no aparelho (RF-MOT-01..15, seção 6.12a), com **500 testes de garantia**, e **proteção dos dados** com hash e criptografia (RF-SEG, seção 6.15a); Rust e criptografia do banco avaliados e deixados para depois. Aprovado e unido ao visual: tudo na **1.5**. |
| 2.3 | 06/11/2026 | Pedidos do Hanry depois de testar a 1.4: passeio animado "Como usar o Cryo" (RF-TOUR), movimento em todo o app (DS-MOV, ACS-08), página do GitHub nas 10 línguas com inglês como principal (RF-LNG-09, RF-LNG-10). Tudo na 1.4. |

> **Numeração da 1.5 (12/11/2026).** Depois da 1.4 (publicada), o trabalho foi feito em cinco etapas que tiveram nomes de versão
> mas **nunca foram publicadas**. Elas saem juntas como a **versão 1.5** (`versionCode` 10, para instalar por cima dos APKs de
> teste que já existiam). Onde o histórico acima, comentários do código, nomes de testes (`Screens17Test`, `Audit18Test`...) ou
> branches antigos disserem 1.6, 1.7, 1.8 ou 1.9, leia: **etapa 2** (voz no aparelho), **etapa 3** (avisos, sons, momentos),
> **etapa 4** (auditoria e previsor) e **etapa 5** (contas fixas, perfil, guia, cartão) da 1.5; a **etapa 1** foi o ícone, a
> profundidade, o motor financeiro e a proteção dos dados. A próxima versão depois desta será a 1.6 de verdade.

---

## 1. Visão

**Problema.** Organizar o dinheiro costuma exigir planilha, cadastro em app de banco ou entregar os dados para uma empresa.
Quem só quer saber "quanto posso gastar até o fim do mês" desiste no meio.

**Proposta.** Um app de finanças pessoais que:
- registra um gasto em segundos, por frase ou voz ("almoço 32,50 no débito");
- responde as perguntas do dia a dia na primeira tela: quanto tenho, quanto devo no cartão, como está o mês;
- funciona **sem internet**, sem cadastro, sem anúncios, com os dados só no celular;
- é **software livre** (AGPL v3 ou posterior) e publicado no F-Droid com compilação reproduzível.

**Objetivos da 1.4** (veja a [seção 12](#12-roadmap)): aparência organizada de app de banco (referência: Nubank), mantendo as
cores do Cryo; app mais fácil e intuitivo (4 abas, atalhos); **10 línguas e a moeda de cada país**; licença AGPL; este PRD como
regra para tudo.

## 2. Princípios (PRI)

Toda decisão é conferida contra estes princípios, nesta ordem de prioridade.

| ID | Princípio | Na prática |
|---|---|---|
| PRI-01 | **Privacidade em primeiro lugar** | Sem permissão de internet, sem analytics, sem cadastro. Nada sai do celular sem a pessoa escolher o arquivo. |
| PRI-02 | **Nunca perder dados** | Migração testada a cada mudança no banco; backups antigos sempre abrem; nada apaga sem confirmação e, quando dá, desfazer. |
| PRI-03 | **Simples de usar** | A ação mais comum leva um toque; termos do dia a dia; uma ação principal por tela. |
| PRI-04 | **O número em primeiro lugar** | O valor que importa é o maior elemento da tela. |
| PRI-05 | **Explicar em vez de esconder** | Todo aviso diz o que aconteceu e o que fazer. |
| PRI-06 | **Calmo e organizado** | Visual limpo, cor com propósito, nada piscando; seções em vez de blocos empilhados (DS 2.0). |
| PRI-07 | **Para todo mundo** | Acessível (leitor de tela, fonte grande, contraste), Android 8 em diante. |
| PRI-09 | **Flexível, sem perder a lógica** (decisão do Hanry, 13/11/2026) | O Cryo sugere, a pessoa decide: toda regra automática (a fatura pela data, o ritmo da conta fixa, a categoria sugerida) tem um jeito de a pessoa mudar o resultado, à vista e sem gambiarra. A sugestão continua certa e explicada; a escolha dela manda. Nenhuma "flexibilidade" pode quebrar uma conta: o que ela escolhe é guardado e respeitado nos cálculos. | Toda tela com uma regra automática oferece a escolha (RF-CAR-10, RF-FIX-06, RF-CFX-02). |
| PRI-08 | **Livre e verificável** | Código aberto (AGPL), compilação reproduzível, F-Droid. |

## 3. Pessoas e jornadas

### 3.1 Personas (PER)

| ID | Quem | Precisa de |
|---|---|---|
| PER-01 | **Hanry**, o criador: usa todo dia, conta corrente + cartão, quer ver o mês e importar o extrato do banco. | Rapidez, previsão do mês, importação confiável. |
| PER-02 | **Quem quer sair do vermelho**: tem dívidas, cartão no limite. | Ver quanto deve, parcelas, quando fica livre, quanto pode gastar por dia. |
| PER-03 | **Quem preza privacidade**: chegou pelo F-Droid. | Nada de internet, código aberto, backup no próprio controle. |
| PER-04 | **Quem tem pouca familiaridade com tecnologia**: usa o celular para WhatsApp e banco. | Textos simples, botões grandes, poucos passos, voz. |
| PER-05 | **Quem não fala português**: chegou pelo F-Droid em outro país (EUA, Espanha, Coreia, Itália, Alemanha, Índia, China, Japão, França...). | O app na sua língua, com a sua moeda e o jeito de escrever datas e valores do seu país; registrar por frase na sua língua. |

### 3.2 Jornadas principais (JOR)

| ID | Jornada | Passos ideais | Requisitos |
|---|---|---|---|
| JOR-01 | Primeiro uso | Abrir → boas-vindas (nome, conta principal, cartão opcional) → Início pronto. Máximo 4 telas. | RF-BOA-01..05 |
| JOR-02 | Registrar um gasto em 5 segundos | Início → falar/escrever "almoço 25 no débito" → conferir → Salvar. | RF-REG-01..08 |
| JOR-03 | Saber como está o mês | Abrir o app: o Início mostra entrou, saiu e quanto sobra no fim do mês. | RF-INI-05, RF-ANA-01 |
| JOR-04 | Pagar a fatura do cartão | Início › Cartão › Pagar fatura (ou atalho) → valor sugerido → Salvar. | RF-CAR-06 |
| JOR-05 | Importar o extrato do banco | Atalho Importar → escolher arquivo → conferir → Importar. | RF-IMP-01..20 |
| JOR-06 | Trocar de celular | Backup automático na nuvem → celular novo → Ajustes › Backup automático → escolher a mesma nuvem → o Cryo mostra o backup encontrado → Restaurar. | RF-BKP-05..10, RF-BOA-06 |
| JOR-07 | Sair do vermelho | Dívidas → ver quanto falta e a próxima parcela → registrar pagamento. | RF-DIV-01..08 |

## 4. Escopo

**Dentro**: finanças pessoais de uma pessoa, numa moeda (a do seu país, RF-MOE), em 10 línguas (RF-LNG), num celular Android.

**Fora (⛔, decidido)**:

| ID | Fora do escopo | Por quê |
|---|---|---|
| ESC-01 | Internet, sincronização própria, conta online | PRI-01. A nuvem só entra pelo seletor de arquivos do Android (o app da nuvem envia). |
| ESC-02 | Open Finance / conexão com bancos | Exige internet e instituição autorizada; decidido importar arquivos (CLAUDE.md, seção 13). Se um dia voltar, será outro app, nunca o principal. |
| ESC-03 | Anúncios, analytics, crash reporting online | PRI-01. |
| ESC-04 | Várias moedas ao mesmo tempo (conversão entre moedas) | Decidido (04/11/2026): **uma moeda para o app todo** (RF-MOE-01). Sem internet não há cotação; compras internacionais entram pelo valor na moeda da fatura. |
| ESC-05 | Uso por empresa / várias pessoas | Escopo pessoal. |

## 5. Arquitetura de informação

### 5.1 Navegação

- **Abas** (barra inferior, **4** a partir da 1.4, RF-INI-14): Início · Extrato · Planejar · Análises. Ajustes pela engrenagem
  do Início. Até a 1.3 eram 5 (com Carteira).
- **Início é o painel** (DS 2.0, 1.4): responde "quanto tenho, quanto devo, como está o mês" e leva a tudo pelos atalhos e pelas
  seções com ›. As seções de contas, cartões, investimentos e dívidas ficam no Início; a Carteira completa (TELA-CARTEIRA:
  patrimônio detalhado, todas as contas, cartões e arquivados) abre pelo patrimônio e pelas seções de contas e cartões.
  Desde a 1.9 (RF-PLA-01), os investimentos e as dívidas ficam em Planejar, e as seções deles no Início levam para lá.
- Telas internas abrem por cima, com seta de voltar.
- **Arrastar para os lados** (1.7, RF-GES): nas abas, arrastar o dedo para o lado passa para a aba vizinha (em Planejar,
  primeiro pelas partes Orçamentos › Contas fixas › Metas e, desde a 1.9, › Investimentos › Dívidas).

### 5.2 Catálogo de telas (TELA)

Toda rota de `ui/Nav.kt` (`Routes`) está aqui. Tela nova = linha nova nesta tabela no mesmo commit (conferido por
`PrdConformanceTest`).

| ID | Tela | Rota | Arquivo |
|---|---|---|---|
| TELA-INICIO | Início (painel) | `home` | `ui/screens/HomeScreen.kt` |
| TELA-EXTRATO | Extrato (movimentações por mês, busca, calendário) | `txs?category={category}&month={month}&out={out}` | `ui/screens/TransactionsScreen.kt` |
| TELA-PLANEJAR | Planejar (as partes Orçamentos, Contas fixas, Metas e, desde a 1.9, Investimentos e Dívidas: RF-PLA-01; desde a 2.0, `side=1` abre a parte Dívidas já em "Me devem", RF-DIV-10) | `plan?tab={tab}&side={side}` | `ui/screens/PlanScreens.kt` |
| TELA-SIMULAR | Simular compras (RF-SIM, 1.9): ver na hora se uma ou várias compras cabem no fim do mês, sem guardar nada | `simulate` | `ui/screens/SimulateScreen.kt` |
| TELA-CARTEIRA | Carteira (patrimônio, contas e cartões; até a 1.8 também dívidas e investimentos, que foram para Planejar na 1.9, RF-PLA-02); aba até a 1.3, tela interna na 1.4 | `wallet` | `ui/screens/WalletScreens.kt` |
| TELA-ANALISES | Análises (desde 21/11/2026, RF-ANA-07: o fim do mês real, os 6 meses, como vou fechar o ano, saúde financeira, fluxo em blocos, categorias, calendário de calor) | `insights` | `ui/screens/InsightsScreen.kt` |
| TELA-CENTRAL | Central de avisos: o que precisa de atenção, os próximos dias e o que o Cryo percebeu (RF-INI-19), aberta pelo sino do Início | `inbox` | `ui/screens/InboxScreen.kt` |
| TELA-LANCAR | Novo lançamento (desde a 1.9, também já preenchido por uma compra simulada: RF-SIM-03) | `tx/new?type={type}&account={account}&card={card}&invoice={invoice}&preset={preset}` | `ui/tx/TxEditorScreen.kt`, `ui/tx/TxForm.kt` |
| TELA-LANC-EDITAR | Editar lançamento | `tx/edit/{id}` | `ui/tx/TxEditorScreen.kt` |
| TELA-CONTA | Conta: o saldo e o extrato da conta, por dia, com o saldo depois de cada lançamento (RF-CON-08) | `account/{id}` | `ui/screens/WalletScreens.kt` |
| TELA-CONTA-EDITAR | Nova/editar conta | `account/edit/{id}` | `ui/screens/WalletScreens.kt` |
| TELA-CARTAO | Cartão e faturas | `card/{id}` | `ui/screens/WalletScreens.kt` |
| TELA-CARTAO-EDITAR | Novo/editar cartão (de dentro de uma conta, já com ela para pagar: RF-CON-09) | `card/edit/{id}?account={account}` | `ui/screens/WalletScreens.kt` |
| TELA-INVEST | Investimento (valor, rendimento, histórico) | `investment/{id}` | `ui/screens/WalletScreens.kt` |
| TELA-INVEST-EDITAR | Novo/editar investimento | `investment/edit/{id}` | `ui/screens/WalletScreens.kt` |
| TELA-ARQUIVADOS | Contas, cartões e investimentos arquivados | `wallet/archive` | `ui/screens/WalletScreens.kt` |
| TELA-META-EDITAR | Nova/editar meta | `goal/edit/{id}` | `ui/screens/PlanScreens.kt` |
| TELA-METAS-ARQUIVO | Metas arquivadas | `goals/archive` | `ui/screens/PlanScreens.kt` |
| TELA-FIXA-EDITAR | Nova/editar conta fixa (a pagar ou a receber; desde a 1.9, também já preenchida por uma compra simulada: RF-SIM-03) | `bill/edit/{id}?kind={kind}&preset={preset}` | `ui/screens/PlanScreens.kt` |
| TELA-DIVIDAS | Dívidas (desde a 1.9, a parte Dívidas de Planejar, RF-PLA-01; até a 1.8, uma tela própria, `debts`; desde a 2.0, com "Eu devo \| Me devem" no alto, RF-DIV-10) | `plan?tab=4` ("Me devem": `plan?tab=4&side=1`) | `ui/screens/DebtScreens.kt`, `ui/screens/ReceivableScreens.kt` |
| TELA-DIVIDA | Detalhe da dívida (desde a 2.0, também a tela de quem me deve, RF-DIV-12) | `debt/{id}` | `ui/screens/DebtScreens.kt`, `ui/screens/ReceivableScreens.kt` |
| TELA-DIVIDA-EDITAR | Nova/editar dívida (desde a 2.0, também anotar e editar quem me deve, RF-DIV-11: `side=1` no cadastro novo; a edição segue o lado da própria dívida) | `debt/edit/{id}?side={side}` | `ui/screens/DebtScreens.kt`, `ui/screens/ReceivableScreens.kt` |
| TELA-AJUSTES | Ajustes | `settings` | `ui/screens/SettingsScreens.kt` |
| TELA-BACKUP | Backup automático | `settings/backup` | `ui/screens/BackupScreens.kt` |
| TELA-IMPORTAR | Importar extrato (passo a passo) | `import?account={account}&card={card}` | `ui/screens/ImportScreen.kt`, `ui/screens/ImportModel.kt` |
| TELA-RELATORIO | Relatório da leitura (modo desenvolvedor) | `import/report` | `ui/screens/DevScreens.kt` |
| TELA-DEV | Modo desenvolvedor | `settings/dev` | `ui/screens/DevScreens.kt` |
| TELA-CATEGORIAS | Categorias | `categories` | `ui/screens/SettingsScreens.kt` |
| TELA-CATEGORIA-EDITAR | Nova/editar categoria | `category/edit/{id}?kind={kind}` | `ui/screens/SettingsScreens.kt` |
| TELA-TOUR | Como usar o Cryo (passeio animado, aberto pelos Ajustes) | `tour` | `ui/screens/Tour.kt` |
| TELA-SAUDE | Saúde financeira: a nota de 0 a 100 e as 6 partes (RF-MOT-06) | `insights/health` | `ui/screens/EngineScreens.kt` |
| TELA-RECORRENCIAS | O que se repete: recorrências descobertas pelo motor (RF-MOT-02) | `insights/recurring` | `ui/screens/EngineScreens.kt` |
| TELA-PLANO-DIVIDAS | Plano para quitar as dívidas (RF-MOT-08) | `debts/plan` | `ui/screens/EngineScreens.kt` |
| TELA-ORCAMENTO-MES | Painel geral dos gastos do mês: categorias com o limite deste mês, sem orçamento, remanejar e desfazer (RF-ORC-06) | `plan/budgets/month` | `ui/screens/BudgetMonthScreen.kt` |
| TELA-ORC-RENDA | Orçamento pela renda: a renda, como dividir, os limites sugeridos e para onde vai o guardar (RF-ORC-07/08) | `plan/budgets/income` | `ui/screens/BudgetIncomeScreen.kt` |
| TELA-VOZ | Ajustes › Voz: o ouvido (Whisper ou o reconhecedor do celular) e o modelo de voz (RF-VOZ-16) | `settings/voice` | `ui/screens/VoiceModelUi.kt` |
| TELA-AVISOS | Ajustes › Avisos e sons: tom, lembrete do dia, tipos com "Ver exemplo", sons (RF-AVI-08) | `settings/alerts` | `ui/screens/AlertScreens.kt` |
| TELA-PERFIL | Painel do perfil: a bolinha (letra, desenho, emoji ou foto), atalhos e a situação do backup, do bloqueio e dos avisos; abre pela bolinha do Início (RF-PRF-01..04) | `profile` | `ui/screens/ProfileScreens.kt` |
| TELA-APRENDER | "Aprender o Cryo": quanto a pessoa já conhece, as lições em seis degraus (tocar abre a demonstração da lição, RF-GUI-11) e a chave "Dicas do Cryo"; abre pelo perfil e por Ajustes › Sobre (RF-GUI-06) | `learn` | `ui/screens/LearnScreen.kt` |
| TELA-DEMO | A demonstração de uma lição (RF-GUI-09, 2.0): o mini-filme com a cena, o dedo, o zoom, a legenda e os controles; abre pela lista de "Aprender o Cryo" e pelo "Me mostra como" da dica do dia (RF-GUI-11) | `learn/demo/{lesson}` | `ui/learn/LessonDemoScreen.kt` |
| TELA-IMPORTACOES | As importações já feitas, com o que cada uma trouxe e o botão de apagar a importação inteira; abre pela tela de importar (RF-IMP-23) | `imports` | `ui/screens/ImportsScreen.kt` |
| TELA-BOAS-VINDAS | Apresentação inicial (sem rota: antes do app); inclui o passeio (RF-TOUR-02) | — | `ui/screens/Onboarding.kt`, `ui/screens/Tour.kt` |
| TELA-BLOQUEIO | Cryo bloqueado (sem rota: no lugar do app) | — | `ui/screens/Onboarding.kt` (`LockScreen`) |
| TELA-TEMA | Ajustes › Aparência › Cor do tema: as 10 cores prontas, as do papel de parede, a cor livre e o ícone (RF-TEM-01, RF-ICO-02) | `settings/theme` | `ui/screens/ThemeScreens.kt` |
| TELA-FESTAS | Ajustes › Aparência › Datas festivas: as festas, as chaves e "Ver como fica" (RF-FES-05) | `settings/festive` | `ui/screens/FestiveScreens.kt` |
| TELA-WIDGET | O widget na tela inicial do celular e a tela de configurar o widget (sem rota: fora do app, RF-WID) | — | `ui/widget/CryoWidget.kt`, `ui/widget/WidgetConfigActivity.kt` |

Folhas e diálogos que fazem parte de uma tela (registro rápido, pagar dívida, conferir linha da importação) seguem o padrão
DS-PAD-03 e são citados no requisito da tela.

---

## 6. Requisitos funcionais (RF)

Formato: **ID · requisito · critério de aceite · status**. Os testes citados ficam em `app/src/test/java/io/github/h3yk0/cryo/`.

### 6.1 Início — RF-INI (TELA-INICIO)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-INI-01 | Saudação com o nome | "Olá, Nome" ou "Olá!" sem nome; data por extenso. | ✅ 1.0 |
| RF-INI-02 | Saldo em contas em destaque | Soma das contas marcadas "somar no saldo total"; maior número da tela (PRI-04). | ✅ 1.0 |
| RF-INI-03 | Patrimônio | Contas + investimentos + caixinhas − cartões − dívidas, com a explicação da conta. | ✅ 1.1 |
| RF-INI-04 | Esconder valores | O olho troca todos os valores do app por `R$ ••••` e é lembrado. | ✅ 1.0 |
| RF-INI-05 | Resumo do mês | Entrou, saiu, fim do mês previsto e quanto dá para gastar por dia (frase pronta). Desde 21/11/2026, o fim do mês real (RF-PRV-10), num cartão largo na cor do resultado (RF-INI-21). | ✅ 1.0 · ✅ 1.6 |
| RF-INI-06 | Avisos | Contas fixas vencidas/vencendo, parcelas de dívida, faturas fechadas (≤ 5 dias) ou vencidas, orçamentos ≥ 80 %. Cada aviso leva à tela certa. Desde 21/11/2026 ficam na central de avisos (RF-INI-19); no Início, só o destaque (RF-INI-20). | ✅ 1.1 · ✅ 1.6 |
| RF-INI-07 | Registro rápido no Início | Campo em pílula com microfone (RF-REG). | ✅ 1.0 |
| RF-INI-08 | Cartões | Por cartão: fatura em foco (status e valor) e limite disponível; toque abre o cartão. | ✅ 1.0 |
| RF-INI-09 | Dívidas, orçamentos, metas | Resumos que só aparecem quando existem; "›" leva à tela completa. | ✅ 1.1 |
| RF-INI-10 | Últimas movimentações | Até 6, sem as futuras; estado vazio ensina o registro rápido. | ✅ 1.0 |
| RF-INI-11 | **Cabeçalho na cor do Cryo** | Faixa no topo com saudação, olho, engrenagem e o saldo (DS-COMP-16). Segue o Material You. | ✅ 1.4 |
| RF-INI-12 | **Atalhos** | Fila de atalhos redondos logo abaixo do cabeçalho: Lançar, Importar, Transferir, Pagar fatura (se houver cartão), Contas fixas, Metas, Dívidas. Cada um abre a tela certa em 1 toque (DS-COMP-15). | ✅ 1.4 |
| RF-INI-13 | **Seções planas** | O resto do Início em seções separadas por linhas finas, cada uma com título e "›" (DS-COMP-14): Este mês, Cartão de crédito, Contas, Dívidas, Orçamentos, Metas e caixinhas, Últimas movimentações. Sem cartões empilhados. Desde 21/11/2026 as seções viram blocos (RF-INI-21). | ✅ 1.4 |
| RF-INI-14 | Carteira dentro do Início (4 abas) | Barra com Início, Extrato, Planejar e Análises; no Início, seções Contas, Cartão, Investimentos e Dívidas; patrimônio e seções levam à Carteira completa (5.1). | ✅ 1.4 |
| RF-INI-17 | Investimentos no Início | Seção com o total investido hoje e quanto rendeu; › abre a Carteira completa (desde a 1.9, Planejar › Investimentos, RF-PLA-01). Só aparece quando há investimento. | ✅ 1.4 |
| RF-INI-15 | Avisos discretos | Avisos como cartões com ícone colorido (DS-COMP-17), não como faixas laranja/vermelhas cheias. Desde 21/11/2026, na cor pastel da prioridade (DS-TOM) e na central (RF-INI-19). | ✅ 1.4 · ✅ 1.6 |
| RF-INI-16 | Sem botão flutuante no Início | "Lançar" passa a ser o 1º atalho (o botão flutuante cobria conteúdo). | ✅ 1.4 |
| RF-INI-18 | **Saúde financeira no cabeçalho** (pedido do Hanry, LA1-1) | Ao lado do saldo, no espaço vazio do cabeçalho, um anel pequeno com a nota da saúde financeira (0 a 100, RF-MOT-06) na cor da faixa e a palavra da faixa embaixo ("Em construção", "Bem"...). Tocar abre a Saúde financeira (TELA-SAUDE). Só aparece quando a nota existe (com pouco histórico o motor diz "Ainda conhecendo você" e o anel não aparece). Não é dinheiro: continua à vista com "esconder valores". No árabe e no hebraico fica do outro lado (espelho). | Imagem do Início com o anel (`Screens16Test`). | ✅ 1.6 |

| RF-INI-19 | **Central de avisos** (pedido do Hanry, LA9-1) | No cabeçalho, ao lado do olho, um **sino** com o número dos avisos importantes ainda não vistos (atenção e alerta); só percepção nova acende um ponto, sem número. Tocar abre a central (TELA-CENTRAL), em grupos na cor da prioridade (DS-TOM): **Precisa de atenção** (contas fixas, faturas e parcelas vencidas; orçamento estourado; o fim do mês negativo pelo que já é certo, RF-PRV-10), **Nos próximos dias** (contas e parcelas que vencem em até 3 dias, fatura fechada que vence em até 5 dias, orçamento a partir de 80%) e **O Cryo percebeu** (as percepções do motor, RF-MOT-11, e o que saiu do padrão, RF-MOT-05; "O que se repete" abre a tela das recorrências). Cada aviso leva à tela certa. A central não diz a mesma coisa duas vezes: a percepção que repete um aviso (conta vencida, orçamento estourado, parcela atrasada) fica de fora, e "O que se repete" tem uma porta só. Abrir a central marca o que está nela como visto; só um código HMAC da chave do aviso fica guardado (RF-SEG-02), um por conjunto de dados (o modo de teste tem o seu). | Teste das regras (`InboxTest`: grupos, ordem, contagem, visto) e imagem da central (`ScreensVisualTest`). | ✅ 1.6 |
| RF-INI-20 | **O momento oportuno** (pedido do Hanry, LA9-2) | As percepções e os avisos saem do meio do Início e de Análises. No Início aparece **no máximo um destaque**: o aviso mais importante ainda não visto (atenção ou alerta), num cartão na cor da prioridade, com toque que leva à tela certa e "×" que o dá por visto. Sem nada novo e importante, nada aparece: o sino guarda o resto. O fim do mês negativo não vira destaque (o cartão do mês, logo abaixo, já mostra o número na cor do resultado). Depois do × (ou do toque no destaque), nenhum outro destaque aparece nesta visita ao Início: o próximo, se houver, só na próxima vez que o app abrir (DS-PSI-06). | `InboxTest` (só o mais importante, nunca o já visto). | ✅ 1.6 |
| RF-INI-21 | **Início em blocos** (pedido do Hanry, LA10) | Abaixo do resumo do mês (largo, na cor do resultado), as seções viram **blocos** (DS-BLOCO) em duas colunas: cada cartão de crédito (a fatura em foco e o limite), Contas, Dívidas, Investimentos, Orçamentos (o Geral, RF-ORC-10) e Metas. Cada bloco tem o ícone, o número principal e uma linha curta; tocar abre a tela completa. As últimas movimentações continuam em lista, até 4. | Imagem do Início (`ScreensTest`, `ScreensVisualTest`). | ✅ 1.6 |

Testes: `ScreensTest` (imagens 01–04), `AppFlowTest`, `DevModeFlowTest`, `InboxTest`, `ScreensVisualTest`.

### 6.2 Registro rápido por frase ou voz — RF-REG

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-REG-01 | Entender valor | "32,50", "32.50", "R$ 32", "1.200", "1200 reais". | ✅ 1.0 |
| RF-REG-02 | Entender categoria | Pelas palavras-chave de cada categoria e pelo que a pessoa já lançou. | ✅ 1.0 |
| RF-REG-03 | Entender conta ou cartão | "no débito", "no crédito", "no cartão", nome da conta ou do cartão; senão a conta principal. | ✅ 1.0 |
| RF-REG-04 | Entender data | "hoje", "ontem", "anteontem", "amanhã", "dia 5", "05/10", "5 de outubro", "segunda" ("segunda passada"). | ✅ 1.0 |
| RF-REG-05 | Entender parcelas | "em 10x" no cartão: uma movimentação por parcela, cada uma na fatura certa (DAD-05). | ✅ 1.0 |
| RF-REG-06 | Entender entradas, transferências e metas | "recebi 3000 de salário" vira receita; "transferi 200 para a poupança" vira transferência; o nome de uma meta guarda nela. | ✅ 1.0 |
| RF-REG-07 | Conferir antes de salvar | Folha com o que foi entendido; dá para corrigir; nada salva sozinho. | ✅ 1.0 |
| RF-REG-08 | Voz | Reconhecimento de fala do próprio celular (`RecognizerIntent`), na língua do app; sem ele, digitar sempre funciona. A partir da 1.5, a voz é ouvida dentro do Cryo (RF-VOZ); a tela do sistema fica como último recurso. | ✅ 1.0 · no aparelho 1.5 |
| RF-REG-09 | **Frases nas 10 línguas** | Valor, data relativa (ontem, dia 5, segunda...), parcelas ("10x", "in 10 installments", "10回払い"...), conta ou cartão, entrada, transferência e categoria pelas palavras-chave da língua do app. Em japonês, mandarim e coreano (sem espaços entre palavras) e em hindi, regras próprias de leitura. | ✅ 1.4 |

Código: `domain/PhraseParser.kt` (regras), `domain/PhraseLang.kt` (palavras de cada língua), `ui/tx/QuickEntry.kt`. Testes: `PhraseParserTest`, `PhraseLanguagesTest`.

### 6.2a Voz no aparelho — RF-VOZ (1.5)

Pedido do Hanry (07 e 09/11/2026): melhorar o registro por voz com uma IA local; "se o Whisper não levar nenhum dado para fora,
eu aceito ter uma IA local dentro do app"; "uma animação daora enquanto a pessoa fala, como um eco, e o sistema pega exatamente
o que ela está dizendo". Celular dele: Samsung Galaxy A55, com serviços do Google.

**Por que mudar.** Hoje (RF-REG-08) o Cryo chama o reconhecedor do celular sem pedir que ele trabalhe só no aparelho: em muitos
celulares **o áudio vai para os servidores de quem fez o reconhecedor**, e em celulares sem Google o microfone não funciona. E o
entendimento de frases erra o jeito falado. Teste de 09/11/2026 com a regra atual: "uber 18 e 90" vira R$ 90,00; "trinta e dois e
cinquenta" e "cento e vinte reais" ficam sem valor; "com o roxinho" não acha o Cartão Roxo; "almoço 30 e uber 15" vira um
lançamento só.

**Duas partes**: o **ouvido** (voz → texto) ganha IA local (Whisper); o **cérebro** (texto → lançamento) continua com regras
exatas e testáveis, sem modelo de linguagem: modelos de conversa locais pesam de 300 MB a 1 GB, demoram em celular simples,
podem inventar números (inaceitável com dinheiro) e não explicam o que decidiram (PRI-05).

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-VOZ-01 | **Reconhecimento de fala no aparelho** com o Whisper (whisper.cpp v1.9.5 e o modelo "base" multilíngue q5_1, licença MIT, 57 MB dentro do APK: o app continua sem internet). Só em ARM de 64 bits com fp16 e dotprod (conferido nas informações do processador antes de carregar a biblioteca); nos outros, uma biblioteca vazia deixa o APK instalar. Plano B: o reconhecedor do celular **só no aparelho** (Android 12+); sem ele, a tela de voz do sistema, como na 1.5 (com "preferir offline"). | `WhisperHostTest` (a ponte e o modelo de verdade no computador); o app segue sem INTERNET (`PrdConformanceTest`). | ✅ 1.5 |
| RF-VOZ-02 | **Microfone**: permissão `RECORD_AUDIO` pedida só no primeiro toque no microfone, com a explicação ("o áudio fica só no celular; o Cryo nem tem internet"). O áudio fica só na memória e é apagado ao terminar: nunca vira arquivo. | `VoiceFlowTest` (tela de explicação), `VoiceListenerTest` (microfone sempre solto); RNF-PRIV-01 atualizado. | ✅ 1.5 |
| RF-VOZ-03 | **Ao vivo**: as palavras aparecem enquanto a pessoa fala (o áudio acumulado é relido a cada ~0,7 s); termina sozinho depois de ~1,2 s de silêncio; "Pronto" e "Cancelar" a qualquer momento. | `VoiceListenerTest` (início, fim, releituras, "Pronto", cancelar). **Medido pelo Hanry no A55 (09/11/2026): ~5 s** até a transcrição pronta; aprovado assim; a voz mais rápida veio na etapa seguinte (RF-VOZ-13). | 🟡 1.5 |
| RF-VOZ-04 | **Vocabulário da pessoa**: o Whisper recebe como dica os nomes das contas, cartões, categorias e metas, e as palavras de dinheiro da língua: acerta "Roxo", "Nubank", "Pet Shop". | `VoicePrompt`; `WhisperHostTest` (com a dica, "32,50" sai com algarismos). | ✅ 1.5 |
| RF-VOZ-05 | **Entender o jeito falado** nas 10 línguas: números por extenso ("trinta e dois e cinquenta", "cento e vinte", "três mil"), "18 e 90" = 18,90, "conto/pila", pontuação e "R$" do Whisper, apelidos e diminutivos ("roxinho" → Cartão Roxo). | `SpokenTest` com as frases do teste de 09/11. **Português primeiro** (pedido do Hanry); nas outras línguas o Whisper já escreve algarismos e fica a limpeza e a divisão. | ✅ 1.5 (pt) |
| RF-VOZ-06 | **Vários lançamentos numa frase**: "almoço 30 e uber 15" vira dois lançamentos para conferir. A data, o cartão ou a conta e o verbo ditos uma vez valem para todos ("mercado 120 e farmácia 30 no cartão"). | `SpokenTest`, `VoiceFlowTest`. | ✅ 1.5 |
| RF-VOZ-07 | **Correção falada**: "32, não, 35" fica 35, e a descrição sem o "não"; "no débito, não, na carteira" fica na carteira. | `SpokenTest`. | ✅ 1.5 |
| RF-VOZ-08 | **Animação de eco** (protótipo de 09/11/2026 para aprovação): o microfone "respira" com o volume da voz; cada sílaba solta um anel de eco que se abre e some; cada palavra reconhecida entra subindo com um brilho que se apaga; o que o Cryo entende (valor, categoria, conta ou cartão, data, parcelas) vira um cartãozinho que salta com mola; no fim, ✓ "Entendi" e o botão "Salvar". Anéis só enquanto há voz (nada infinito, DS-MOV-10); com "Remover animações", tudo aparece direto. | Imagens 58–62 (`VoiceFlowTest`); "Remover animações" pelo `animationsOn()` (ACS-08): sem anéis, palavras e cartõezinhos já no lugar. | ✅ 1.5 |
| RF-VOZ-09 | **Leve**: o modelo só é carregado ao abrir o microfone e é solto ao fechar; em celular lento, menos atualizações ao vivo (fica o resultado final). Fechar pede para a conta em andamento parar, espera ela terminar e solta o modelo uma vez só; depois de fechar, nenhuma chamada chega ao modelo, nem a transcrição, nem o "não houve fala"; "Cancelar" continua parando a conta em andamento (ERR-065). | `VoiceListenerTest` e `WhisperHostTest` (fechar solta tudo, fechar duas vezes é seguro, fechar no meio de uma conta), `WhisperEngineGuardTest` (fechar e cancelar de outras linhas de execução). | ✅ 1.5 |
| RF-VOZ-10 | **Compilação reproduzível com código nativo**: NDK fixo (r27c), sem caminhos da máquina dentro do binário, o mesmo APK compilado em duas pastas diferentes. A receita do F-Droid ganha a linha do NDK (o lançamento da 1.5 precisa de merge request no fdroiddata). | Duas compilações limpas, em pastas diferentes, com o mesmo SHA-256; `PrdConformanceTest` confere as opções do CMake. | ✅ 1.5 |
| RF-VOZ-11 | **Escolha do ouvido** em Ajustes › Registro rápido › Reconhecimento de voz: "Whisper, dentro do Cryo" (padrão) ou "Reconhecedor do celular". Preferência do aparelho, fora do backup. Em celular que não roda o Whisper, a opção explica e fica no do celular. | Revisão. | ✅ 1.5 |
| RF-VOZ-13 | **Voz mais rápida** (pedido do Hanry depois do primeiro teste da voz: ~5 s no A55). Feito: o modo desenvolvedor mostra o tempo do fim da fala até o texto e tem a chave experimental **"Atenção rápida no Whisper"** (no computador, ~20% mais rápido com o mesmo texto; desligada até ser conferida no A55). O som de "pode falar" (RF-SOM) toca com o microfone já aberto: os 0,3 s em que ele toca **não vão para o Whisper** (a primeira versão de teste da 1.5 mandava "bipe + fala"). O fim da fala foi testado em 1,0 s e **voltou a 1,2 s** (o valor aprovado no primeiro teste), depois que o Hanry achou a captação pior no teste seguinte. **Medido e descartado**: o resultado final com a janela do tamanho da fala seria ~4 vezes mais rápido, mas ouviu "32,40" onde foi dito "32,50" (com qualquer folga até 10 s); o final continua com a janela inteira. Carregar o modelo antes do toque também ficou de fora (RF-VOZ-09). | `VoiceListenerTest` (o bipe não chega ao Whisper); `WhisperHostTest` (a janela inteira acerta "32,50" com e sem a atenção rápida; a janela curta erra). | 🟡 1.5 |
| RF-VOZ-14 | **Ouvido melhor: estudo de outras IAs locais** (pedido do Hanry, 09/11/2026: "o Whisper não está captando bem"). Bancada no computador com o mesmo uso do app: 60 gravações reais de brasileiros (FLEURS pt-BR) e 90 frases do Cryo em 3 vozes sintéticas, limpas e com ruído (10 dB), passando o texto pelo `Spoken` do app. Erro de palavras na fala real: Whisper base (o atual) 14,2%, Whisper small 6,8%, **Parakeet TDT 0.6B v3** (NVIDIA, CC-BY-4.0, 25 línguas europeias com português) **5,0%**, Vosk small 23,3%. Valor certo nas frases com ruído: Whisper base 33/90, small 53/90, **Parakeet 62/90**, Vosk 49/90. Tempo por frase no computador: Whisper base ~1,8 s, small ~5,5 s, **Parakeet ~0,4 s**, Vosk ~1,3 s. O modelo só de português da NVIDIA (FastConformer, 130 MB) ficou de fora pela licença (CC BY-NC, não comercial: o F-Droid não aceita). **Em aberto, para a decisão do Hanry**: o tamanho (Parakeet int8 ~670 MB; versões compactadas de 213–241 MB pelo parakeet.cpp, a conferir), o caminho no Android (parakeet.cpp, sobre o mesmo ggml do whisper.cpp, ou sherpa-onnx com onnxruntime, que o F-Droid teria de compilar), a conferência com gravações do próprio Hanry e no A55. | Relatório da bancada (09/11/2026); gravações do Hanry; medição no A55. | 🔵 proposta |
| RF-VOZ-12 | **Ruído e frases inventadas**: o Whisper só é chamado depois de ~160 ms de voz; áudio sem energia não chega a ele; "legendas de vídeo" que ele inventa no silêncio ("Legendas pela comunidade Amara.org", "Obrigado por assistir") e repetições ("meu e o meu e o meu") são descartadas; se nada sobra, "Não ouvi nada" e "Falar de novo". | `SpokenTest`, `VoiceListenerTest`, `WhisperHostTest`. | ✅ 1.5 |
| RF-VOZ-15 | **O modelo de voz fora do APK** (1.6; ERR-057) | O F-Droid compila o Cryo do código-fonte e recusa arquivos binários prontos; o modelo do Whisper são 57 MB de pesos. Desde a 1.6 ele **não vem mais no app** (APK de ~65 MB para ~9 MB): na primeira vez que a pessoa toca no microfone, a folha **"Baixe a voz do Cryo uma vez"** explica e oferece **Baixar o modelo** (abre o navegador no arquivo recomendado, na Release `voice-model-1` do GitHub do Cryo; "Baixar da origem oficial" abre o Hugging Face), **Já baixei: escolher o arquivo** (seletor do Android) e **Agora não: usar o reconhecedor do celular**. O Cryo só aceita um dos **seis modelos oficiais** do whisper.cpp (Tiny, Base e Small, de 5 e de 8 bits; o **Base de 5 bits** é o recomendado, o mesmo arquivo da 1.5), conferindo o **tamanho e o SHA-256** enquanto copia para a área privada (`noBackupFilesDir/whisper/`, fora do backup); qualquer outro arquivo é recusado com a mensagem certa (não é modelo, incompleto, falta espaço com quanto liberar, não deu para ler). Um modelo por vez: o de antes só sai depois que o novo foi conferido. Antes de usar, o arquivo é conferido de novo: no primeiro uso de cada abertura do app, pelo **SHA-256 inteiro** (uma vez por abertura, enquanto o microfone liga); nos outros usos, pelo tamanho e pela data. Se mudou, sai e a pessoa é avisada. Se o Whisper não abre um arquivo que bate com o SHA-256 (falta de memória, por exemplo), o modelo fica e a voz usa o reconhecedor do celular desta vez. Uma cópia interrompida (o Android fechou o app no meio) não deixa arquivo para trás (ERR-066). Sem modelo, a voz usa o reconhecedor do celular (RF-VOZ-09). Ajustes › Voz (RF-VOZ-16) › **Modelo de voz**: o instalado e o tamanho, escolher outro, remover (libera o espaço) e a lista dos aceitos, com a licença MIT. O app continua **sem internet** (RNF-PRIV-01): quem baixa é o navegador. Detalhes em `docs/VOZ-MODELOS.md`. | `WhisperModelStoreTest` (só entra o arquivo certo; falta de espaço; incompleto; troca de modelo; arquivo que mudou depois, inclusive com o mesmo tamanho e a mesma data; cópia interrompida; modelo bom que não abre continua), `SourceTreeTest` (nenhum binário no repositório), `WhisperHostTest` (a ponte abre o modelo como arquivo; arquivo cortado ou que não é modelo não abre). | ✅ 1.6 |

**Um Cryo por língua? (análise pedida pelo Hanry, 09/11/2026.)** Não ajuda no peso: o modelo "base" multilíngue tem o
mesmo tamanho para qualquer língua; o "base" só de inglês tem o mesmo tamanho; não existe modelo oficial menor só de
português. Dez apps dividiriam quem usa, os backups e as atualizações (10 receitas no F-Droid, 10 páginas, 10 APKs para
conferir). O que de fato reduz o peso, se um dia precisar: o modelo "tiny" (31 MB, erra mais em português), um "pacote de
voz" opcional instalado à parte, ou APKs por processador (economiza só ~1–2 MB). Decisão: **um app só**.

Custos aceitos pelo Hanry: APK de ~5 MB para ~65 MB (o modelo; desde a 1.6 o modelo é baixado à parte e o APK tem ~9 MB, RF-VOZ-15); a permissão de microfone. Código previsto: whisper.cpp (cópia do
código-fonte, MIT) compilado pelo NDK, uma ponte JNI, a tela de "ouvindo" e as regras novas de frases faladas. O protótipo aprovado virou a tela de verdade
(`ui/tx/VoiceSheet.kt`); as imagens saem do `VoiceFlowTest`.
| RF-VOZ-16 | **A voz numa segunda tela** (pedido do Hanry, LA13-2) | Em Ajustes, a voz é uma linha só, com o ouvido em uso e o modelo ("Whisper · Base (5 bits)", "Reconhecedor do celular", "Este celular não roda o Whisper"); tocar abre **Ajustes › Voz** (TELA-VOZ) com a escolha do ouvido e a seção do modelo de voz (RF-VOZ-15). | Imagem e fluxo (`ScreensVisualTest`). | ✅ 1.6 |

### 6.3 Lançamento completo — RF-LAN (TELA-LANCAR, TELA-LANC-EDITAR)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-LAN-01 | Tipos | Despesa, receita, transferência, pagamento de fatura, aplicar/resgatar investimento, guardar/retirar de meta, dinheiro emprestado (DAD-04). | ✅ 1.0–1.1 |
| RF-LAN-02 | Valor estilo caixa eletrônico | Só números, centavos se ajustam (DS-COMP-10). | ✅ 1.0 |
| RF-LAN-03 | Categoria em grade | Grade de 4 colunas com ícone (DS-COMP-11). | ✅ 1.0 |
| RF-LAN-04 | Conta ou cartão | Chips; no cartão, a fatura é sugerida pela data (DAD-05) e pode ser escolhida (RF-CAR-10). A receita também pode entrar num cartão: é o estorno (RF-CAR-07). | ✅ 1.0 · revisto 1.5 |
| RF-LAN-05 | Parcelado | Número de parcelas; apagar pergunta "só esta" ou o grupo todo. | ✅ 1.0 |
| RF-LAN-06 | Data | Hoje, Ontem, Outra data. | ✅ 1.0 |
| RF-LAN-07 | Apagar com desfazer | Snackbar "Desfazer". | ✅ 1.0 |
| RF-LAN-08 | Ligação com dívida | Pagamento de parcela de dívida, dinheiro emprestado que entrou. | ✅ 1.1 |
| RF-LAN-09 | **Estornar** (pedido do Hanry, 14/11/2026) | Na tela de um gasto ou de uma receita, o botão "Estornar" cria o lançamento contrário com um toque (mesmo valor, mesma conta ou cartão, data de hoje, "Estorno · <descrição>", sem categoria: a do original é do outro tipo, ERR-053) e deixa o original no histórico; no cartão, o estorno entra na fatura de hoje (RF-CAR-07/10). Com desfazer. | Teste: estornar um gasto no cartão gera um crédito na fatura certa e o saldo volta ao lugar (`CardFixTest`). | ✅ 1.5 |
| RF-LAN-10 | **O último dia escolhido** (pedido de quem usa, LA4-2) | Em "Data", além de Hoje, Ontem e Outra data, um botão com o **último dia usado num lançamento** (quando não é hoje nem ontem), para lançar um extrato antigo em sequência. **Fica guardado** para a próxima vez. Quando o lançamento sai da tela de uma conta (Despesa, Receita, Transferir), ele **já vem marcado** com esse dia; pelo resto do app começa em hoje. | Teste: salvar guarda o dia; o lançamento novo pela conta começa nele (`EntryDefaultsTest`). | ✅ 1.6 |
| RF-LAN-11 | **A nota também no lançamento rápido** (issue #12, LA9 da 1.9) | O campo **"Nota (opcional)"** (antes "Observação") aparece também no lançamento rápido, atrás de "Adicionar nota"; a nota inteira aparece na tela do lançamento e continua entrando na busca do Extrato e no backup. Como: `NoteField` em `ui/tx/TxForm.kt`: no lançamento completo, sempre à vista; na folha (`compact`), o botão "Adicionar nota" abre o campo com o cursor nele, e o campo já vem aberto quando o rascunho tem nota. O campo cresce com o texto (a nota inteira na tela do lançamento); a nota é salva sem os espaços das pontas. As dívidas continuam com o "Observação" delas. Critério: `NotesTest` (imagem 151). | ✅ 1.9 |

### 6.4 Extrato — RF-EXT (TELA-EXTRATO)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-EXT-01 | Movimentações do mês | Agrupadas por dia, com cabeçalho "Segunda-feira, 5 de outubro". | ✅ 1.0 |
| RF-EXT-02 | Trocar de mês | Seletor de mês. | ✅ 1.0 |
| RF-EXT-03 | Buscar | Busca em todos os meses. | ✅ 1.0 |
| RF-EXT-04 | Filtrar por categoria | Vindo de Análises ou do orçamento. | ✅ 1.0 |
| RF-EXT-05 | Calendário de gastos | Atalho para o calendário de calor. | ✅ 1.0 |
| RF-EXT-06 | Lançar | Botão "Lançar". | ✅ 1.0 |
| RF-EXT-07 | **Buscar com período e por valor** (pedido do Hanry, 17/11/2026) | Com a busca aberta, a pessoa escolhe onde procurar — **Tudo**, **Mês** ou **Ano** (as setas andam de mês em mês ou de ano em ano) — e a busca entende **valor** além de nome, observação e categoria ("32" acha 32,00 e 32,50, não 132,00; "1.200" e "32,5" também valem). O topo mostra quantos lançamentos foram achados e quanto entrou e saiu neles. Sem digitar nada, a lista mostra o período inteiro (com os filtros de tipo). Regra pura em `TxSearch` (`TxSearchTest`). | ✅ 1.5 |
| RF-EXT-08 | **A conta de cada lançamento à vista** (pedido de quem usa, LA3-2) | O Extrato junta todas as contas e cartões; cada linha mostra **de onde é** o lançamento: uma bolinha na cor da conta ou do cartão antes do nome dela, em destaque ("Assinatura RealGO · ● Bank of America"). Transferência mostra as duas contas. | Imagem do Extrato com contas diferentes (`Screens16Test`). | ✅ 1.6 |
| RF-EXT-09 | **Filtrar por conta** (pedido de quem usa, LA3-1) | O botão "Todas as contas", ao lado dos filtros, abre a lista das contas e cartões; escolhida uma, o Extrato mostra só os lançamentos dela (inclusive as transferências que entram ou saem dela) e o resumo do topo passa a ser o dela. | Teste do filtro (`StatementTest`). | ✅ 1.6 |
| RF-EXT-10 | **Agendado com cara de agendado** (pedido de quem usa, LA5-1) | Lançamento com data futura aparece com **fundo de outro tom** e um **reloginho** junto do valor (além da palavra "agendado"): não se confunde com o que já aconteceu. Vale no Extrato, no extrato da conta e nas listas do Início. | Imagem (`Screens16Test`). | ✅ 1.6 |
| RF-EXT-11 | **Contas previstas no Extrato** (pedido de quem usa, LA5-2) | Ao lado de Tudo, Saídas, Entradas e Outros, o filtro **"Previstas"** mostra as contas fixas do mês escolhido ainda não pagas (ou recebidas), com o dia e o valor previstos, e o total delas. Cada uma tem três ações: **Já paguei** (o caminho de sempre, que liga ao lançamento que já existe, RF-CFX), **Ajustar** (pagar com outro valor, outra conta ou outro dia: abre o lançamento já preenchido) e **Pular este mês** (RF-FIX-12). São as mesmas que entram no fim do mês previsto (RF-PRV-10). | Teste: pular tira a conta da lista, da previsão e dos avisos; desfazer devolve (`BillSkipTest`). Imagem (`Screens16Test`). | ✅ 1.6 |
| RF-EXT-12 | **Abrir o Extrato num mês e numa categoria** (1.7, para o RF-ANA-10) | Outra tela pode abrir o Extrato já no mês e na categoria que importam, ou só nas saídas (rota `txs?category={category}&month={month}&out={out}`, mês como AAAAMM; 0 = o mês de hoje; `out=true` = o filtro "Saídas"). A pessoa continua podendo trocar o mês e tirar os filtros. | `InsightsFlowTest`. | 🟡 1.7 |
| RF-EXT-13 | **A nota na linha do Extrato** (issue #12, LA9 da 1.9) | O lançamento com nota mostra **as duas coisas** (pedido do Hanry): um iconezinho de nota e o começo dela embaixo da descrição. Como: `TxRow` (`ui/components/Common.kt`), em todas as listas de lançamentos: o ícone `NoteIcon` (com o nome "Nota" para o leitor de tela) e `noteStart` (as linhas e os espaços seguidos viram um espaço só, cortado com "…" no fim da linha). Critério: `NotesTest` (imagem 152; a busca pela nota continua achando o lançamento). | ✅ 1.9 |

### 6.5 Contas e transferências — RF-CON (TELA-CARTEIRA, TELA-CONTA, TELA-CONTA-EDITAR, TELA-ARQUIVADOS)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-CON-01 | Tipos de conta | Corrente, poupança, dinheiro, benefício (VR/VA), outra. | ✅ 1.0 |
| RF-CON-02 | Saldo inicial e atual | Saldo = inicial + movimentações; pode ser negativo (avisa), menos a carteira de dinheiro (RF-CON-10). | ✅ 1.0 |
| RF-CON-03 | Somar no saldo total | Interruptor por conta. | ✅ 1.0 |
| RF-CON-04 | Conta principal | Usada quando a frase não diz a conta. | ✅ 1.0 |
| RF-CON-05 | Transferir | Entre contas, sem contar como gasto nem receita. | ✅ 1.0 |
| RF-CON-06 | Arquivar e restaurar | Conta arquivada some das listas e das escolhas, mas o histórico fica. **Ela não paga nem recebe mais nada** (ERR-111): a conta que o Cryo escolhe sozinho (a que paga o cartão, a da conta fixa, a da dívida, a principal) só vale se está à vista; senão, a principal, e o que vem escolhido numa folha ou num cadastro é sempre uma das escolhas à vista. A projeção conta o que era da conta arquivada como sem conta ligada. | ✅ 1.1 |
| RF-CON-07 | Importar desta conta | Botão ↥ na tela da conta abre a importação já com ela (RF-IMP). | ✅ 1.3 |
| RF-CON-08 | **Extrato da conta** (pedido de quem usa, LA2-1..3) | A tela da conta vira o extrato **daquela conta**: os lançamentos do mês (com o seletor de mês), **agrupados por dia**, e em cada lançamento o **saldo da conta depois dele**; o cabeçalho do dia mostra o **saldo no fim do dia**. A conta é a do banco: saldo inicial da conta + os lançamentos dela em ordem (do mais antigo ao mais novo; no mesmo dia, na ordem em que foram lançados); os agendados mostram o saldo previsto. Filtros (Tudo, Saídas, Entradas, Outros) e busca, como no Extrato. | Teste: depois do último lançamento de hoje, o saldo é o saldo atual da conta; transferências e pagamentos de fatura contam do lado certo (`AccountStatementTest`). Imagem (`Screens16Test`). | ✅ 1.6 |
| RF-CON-09 | **Adicionar cartão de crédito dentro da conta** (pedido do Hanry, LA4 da 1.8) | Na tela da conta, um bloco "Cartões desta conta" com os cartões pagos por ela e o botão **"Adicionar cartão de crédito"**, que abre o cartão novo já com essa conta como a de pagamento (a pessoa pode trocar). Antes, cartão novo só pela Carteira. Critério: `AccountCardTest`. | 🟡 1.8 |
| RF-CON-10 | **A carteira de dinheiro nunca fica negativa** (pedido do Hanry, LA14 da 1.9) | Na conta do tipo **Dinheiro** (o que a pessoa guarda fisicamente e controla no Cryo), o saldo segue "entrou, soma; saiu, tira" e **nunca fica abaixo de zero**: um gasto maior que o dinheiro anotado zera a carteira, e o que passou conta como dinheiro que não estava no Cryo (o gasto continua contando inteiro no mês). A conta é feita na ordem do tempo: 0 → gasto de 50 → 0; saque de 100 → 100; gasto de 30 → 70. Entrou 50 e saiu 50: o saldo mostra zero, e o extrato da carteira mostra que a última movimentação foi o gasto. No mesmo dia, as entradas vêm antes das saídas (o Cryo não guarda a hora: na dúvida, o dinheiro que entrou no dia já estava lá). O Patrimônio, a previsão e o extrato da conta (RF-CON-08) seguem a mesma regra; o extrato mostra todas as movimentações, e o lançamento que zerou ganha uma marca discreta ("faltaram R$ 50 anotados"). Na carteira, o saldo não tem a escolha de negativo. **Corrigir o saldo** (Editar conta) continua acertando o saldo inicial quando os lançamentos anotados permitem; quando não permitem (a carteira ficou vazia e depois entrou mais do que o saldo novo), o Cryo anota hoje uma saída "Ajuste do saldo" com a diferença (o dinheiro que saiu sem ser anotado) e avisa na tela antes de salvar: como o "Ajustar total" do cartão (RF-CAR-11), é um lançamento à vista, que a pessoa pode apagar. Contas de banco continuam podendo ficar negativas (RF-CON-02). Critério: `CashWalletTest` (ERR-081). | ✅ 1.9 |

### 6.6 Cartões e faturas — RF-CAR (TELA-CARTAO, TELA-CARTAO-EDITAR)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-CAR-01 | Cadastro | Nome, limite, dia de fechamento, dia de vencimento, cor, conta usada para pagar. | ✅ 1.0 |
| RF-CAR-02 | Fatura certa | Compra no dia do fechamento ou depois vai para a fatura seguinte (DAD-05). | ✅ 1.0 |
| RF-CAR-03 | Status da fatura | Aberta, fechada, paga, vencida, sem gastos. | ✅ 1.0 |
| RF-CAR-04 | Limite disponível | Limite − o que está em aberto. | ✅ 1.0 |
| RF-CAR-05 | Compras da fatura | Lista por fatura, trocar de fatura. | ✅ 1.0 |
| RF-CAR-06 | Pagar fatura | Pagamento da conta para o cartão (`CARD_PAYMENT`) com o valor da fatura sugerido. | ✅ 1.0 |
| RF-CAR-07 | Estorno | Receita no cartão diminui a fatura. **Dá para lançar à mão** (botão "Estorno" na tela do cartão, ou "Receita" escolhendo o cartão em "Recebido em") e **editar um estorno o mantém no cartão e na fatura dele** (ERR-043: até a 1.4 o formulário exigia uma conta, e o estorno importado saía do cartão ao ser editado). | ✅ 1.0 · corrigido 1.5 |
| RF-CAR-08 | Arquivar | Igual a contas. | ✅ 1.1 |
| RF-CAR-09 | Importar fatura | Botão ↥ na tela do cartão (RF-IMP). | ✅ 1.3 |
| RF-CAR-10 | **Escolher a fatura** (pedido de quem usa, issue #3) | O banco fecha a fatura em dias que variam; o Cryo sugere pela data e a pessoa pode mudar. No lançamento do cartão (compra ou estorno), "Fatura em que entra" mostra a sugerida e as vizinhas, e **"Outra…" abre a lista de todas as faturas do cartão** (de um ano atrás até três meses à frente, com o total de cada uma e as já pagas), para quem está pondo o histórico antigo no app; na compra parcelada, as parcelas seguem da escolhida em diante. No pagamento de fatura, "Fatura que este pagamento quita". **Editar não muda a fatura sozinho** (ERR-044): o lançamento fica na fatura em que está (a do arquivo importado, por exemplo) e só volta a seguir a data quando a pessoa muda a data ou o cartão. | Editar o nome de uma compra importada mantém a fatura; mudar a data a recalcula; a escolha vale para compra, parcelas, estorno e pagamento. | ✅ 1.5 |
| RF-CAR-11 | **Ajustar o total da fatura** (pedido de quem usa, issue #3) | Na tela do cartão, "Ajustar total": a pessoa digita o total que o banco mostra e o Cryo lança **a diferença** como um "Ajuste da fatura" nessa fatura (compra se faltava, crédito se sobrava), com desfazer. O ajuste é um lançamento como os outros, à vista e apagável: nada é escondido nem reescrito, e nenhuma conta é tocada. | Ajustar para mais e para menos chega ao total digitado; total igual não cria nada; apagar o ajuste desfaz. | ✅ 1.5 |
| RF-CAR-12 | **A compra nova vai para a fatura que está na tela** (pedido de quem usa, LA4-1) | Na tela do cartão, "Nova compra" e "Estorno" abrem o lançamento já com a **fatura que a pessoa está vendo** em "Fatura em que entra" (RF-CAR-10); mudar a data volta a seguir a data, como sempre. | Teste: vendo a fatura de dezembro, a compra nova entra em dezembro (`EntryDefaultsTest`). | ✅ 1.6 |

Testes: `LedgerTest`, `CardFixTest`, `Screens19Test`.

### 6.7 Dívidas — RF-DIV (TELA-DIVIDAS, TELA-DIVIDA, TELA-DIVIDA-EDITAR)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-DIV-01 | Tipos | Empréstimo, financiamento, cartão/cheque especial, acordo, pessoa, outra. | ✅ 1.1 |
| RF-DIV-02 | Com ou sem parcelas | Parcelas por mês com valor; ou prazo para quitar. | ✅ 1.1 |
| RF-DIV-03 | Quanto falta | Falta pagar, já pagou %, livre em mês/ano. | ✅ 1.1 |
| RF-DIV-04 | Próxima parcela e atrasos | Estado: atrasada, vence logo, em dia, paga no mês. | ✅ 1.1 |
| RF-DIV-05 | Pagar | Folha de pagamento; diferença do valor da parcela vira juros/multa ou adiantamento. | ✅ 1.1 |
| RF-DIV-06 | Ajustes | "Peguei mais", "Atualizar saldo"; desfazer ajuste. | ✅ 1.1 |
| RF-DIV-07 | Renda comprometida | Quanto da renda vai para parcelas. | ✅ 1.1 |
| RF-DIV-08 | Quitadas | Arquivo de dívidas quitadas; restaurar. | ✅ 1.1 |
| RF-DIV-09 | Dinheiro emprestado | Entrada `DEBT_IN` não conta como receita (DAD-04). | ✅ 1.1 |
| RF-DIV-10 | **Me devem** (pedido de quem usa no issue #3, 13/11/2026; LA3 da 2.0) | Planejar › Dívidas ganha, no alto, **"Eu devo \| Me devem"** (as cinco partes continuam cinco, RF-PLA-01). Em "Me devem", cada pessoa ou empresa é um bloco com quanto falta receber, o combinado e como está (atrasado, vence logo, em dia). No Patrimônio, a linha **"A receber"** soma o que falta receber. Quando chega a zero, vai para **"Recebidos"**, o arquivo, como as dívidas quitadas (RF-DIV-08). Aqui vale o **centavo exato** (auditoria do backup 6, ERR-099): enquanto falta qualquer centavo (R$ 0,49), a pessoa continua em aberto, no total, no patrimônio e com o "Recebi"; os centavos só somem quando voltam ou quando a pessoa os perdoa ("Atualizar saldo"). "Eu devo" continua com a folga de R$ 0,50 (a parcela do banco nem sempre fecha no centavo). | Imagens de "Me devem" e do Patrimônio com "A receber". `ReceivablesFlowTest`: o "Eu devo \| Me devem" e "Me devem" vazio, que convida a anotar; a lista com o total, os blocos e os "Recebidos" (imagem 170); a linha "A receber" do patrimônio, que abre "Me devem", e o Voltar (174). `ReceivablesTest.meDevemValeOCentavoExato`, `ReceivablesDataTest.osCentavosContinuamEmAberto` e `ReceivablesFlowTest.osCentavosContinuamComORecebi` (ERR-099). | ✅ 2.0 |
| RF-DIV-11 | **Cadastrar quem me deve** | Quem é; quanto te deve hoje; se o dinheiro saiu agora de uma conta (**"Emprestei agora, da conta X"**: o Cryo lança a saída) ou se é um empréstimo de antes (só o saldo, sem mexer em conta nenhuma); o combinado (parcelas com valor e dia, uma data para pagar ou sem prazo); e o lembrete de cobrar. | Cadastrar com a saída lança a saída na conta; sem ela, nenhuma conta muda. `ReceivablesFlowTest`: emprestando agora, o "Emprestei" na conta escolhida, o patrimônio igual e nada nos gastos do mês (imagem 171); de antes, em parcelas divididas sozinhas (1.000 em 10x = 100), nenhuma conta muda e o patrimônio sobe. | ✅ 2.0 |
| RF-DIV-12 | **Na tela de cada um** | **"Recebi"** (tudo ou só uma parte, entrando numa conta), **"Emprestei mais"** (saindo de uma conta) e **"Atualizar saldo"** (os juros combinados somam; o que a pessoa perdoou tira), com desfazer em cada um (como RF-DIV-05 e 06). O formulário do lançamento também transforma uma saída que já existe (um Pix que veio do extrato) em "Emprestei" e uma entrada em "Recebi de volta", ligada a quem deve. **Os juros são uma conta** (auditoria do backup 6, ERR-098), nunca um número guardado à parte: o Cryo refaz a linha do tempo de cada pessoa (os "Emprestei", os "Recebi de volta" e os ajustes), na ordem em que aconteceram (a data; no mesmo dia, a ordem em que foram anotados; no mesmo extrato, primeiro o que aumenta o saldo). O que falta nunca fica abaixo de zero: o que passa do que faltava naquele momento são os juros daquele recebimento (devia R$ 100, voltaram R$ 120: R$ 20 de juros; emprestar mais R$ 50 deixa R$ 50 a receber); o que volta quando nada era devido espera o empréstimo seguinte (o crédito do extrato com data de antes do "Emprestei") e o que sobrar no fim daquele dia são juros; perdoar nunca vira juros, e os juros nunca pagam parcela. A folha "Recebi" e o formulário dão a mesma conta e a mesma mensagem; editar, apagar, desfazer e desfazer a importação acertam sozinhos; o crédito do extrato que vira "Recebi de volta" é o mesmo lançamento (nada duplicado). | Receber uma parte baixa o que falta; chegar a zero arquiva; desfazer volta tudo. `ReceivablesFlowTest`: "Recebi" com uma parte e o desfazer; o que volta a mais vira "Juros combinados" e a pessoa vai para os "Recebidos"; "Emprestei mais" e "Atualizar saldo" para zero, sem mexer em conta (imagem 172); a saída que vira "Emprestei" no formulário (173). Os juros pelos dois caminhos, no mesmo dia, no crédito do extrato, ao editar, apagar e desfazer: os guardas do ERR-098 (`ReceivablesTest`, `ReceivablesDataTest`, `ReceivablesFlowTest`). | ✅ 2.0 |
| RF-DIV-13 | **Como o dinheiro conta** (resposta do Hanry: "exatamente") | Emprestar **não é gasto** e receber de volta **não é renda**: o dinheiro continua sendo da pessoa, só está com outra, como numa caixinha. O saldo da conta muda (saiu quando emprestou, entrou quando recebeu); os orçamentos não contam nada disso; no fim do mês (RF-PRV-10) entra uma **linha própria**, como a das metas e dos investimentos: o que emprestou no mês menos o que voltou (emprestou R$ 500 em dezembro: dezembro fecha R$ 500 mais baixo; recebeu em janeiro: janeiro fecha R$ 500 mais alto). No fluxo do dinheiro (Análises), "Emprestado" é um destino e "Recebido de volta" é uma origem. | Testes da regra: o fim do mês, os orçamentos, o patrimônio e o fluxo com um empréstimo e a volta dele (`ReceivablesTest`, JVM puro; nada é estimado: a volta só conta quando acontece ou quando a pessoa a agenda). | ✅ 2.0 |
| RF-DIV-14 | **Avisos** | No dia combinado, a central mostra "Hoje é o dia combinado com <nome>" (RF-INI-19). Com o lembrete ligado, vem também o aviso da manhã, que na tela de bloqueio não mostra nome nem valor (RF-SEG). | O aviso no dia certo; nada de nome nem valor na tela de bloqueio. `ReceivablesTest` (a central) e `ReceivablesDataTest` (o aviso da manhã, com a versão da tela de bloqueio sem o nome e sem o valor). | ✅ 2.0 |

Código: `domain/Debts.kt` (a mesma conta nos dois lados: `DebtMath.payType` e `moreType`), `ui/screens/DebtScreens.kt` e, desde a 2.0, `ui/screens/ReceivableScreens.kt` ("Me devem"). Testes: `DebtsTest`, `DebtFlowTest`, `ReceivablesTest`, `ReceivablesDataTest`, `ReceivablesFlowTest`.

### 6.8 Contas fixas e lembretes — RF-FIX (TELA-PLANEJAR aba 2, TELA-FIXA-EDITAR)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-FIX-01 | A pagar e a receber | Aluguel, internet, salário; valor aproximado e dia. | ✅ 1.0 |
| RF-FIX-02 | Estado no mês | Paga, vencida, vence logo, a vencer. | ✅ 1.0 |
| RF-FIX-03 | "Paguei" | Marca como paga lançando a movimentação. | ✅ 1.0 |
| RF-FIX-04 | Lembrete | Notificação diária ~9h para o que vence (RF-NOT-01). | ✅ 1.0 |
| RF-FIX-05 | Entra na previsão | Contas fixas não pagas entram no fim do mês previsto. | ✅ 1.0 |
| RF-FIX-06 | **Nem toda conta é mensal** (pedido de quem usa, issue #3) | O ritmo da conta fixa é escolhido: todo mês, a cada 2, 3 ou 6 meses, ou **uma vez por ano** (IPVA, licenciamento, seguro, assinatura anual). Quando não é mensal, a pessoa também escolhe o **primeiro vencimento** (o IPVA é em janeiro, não "daqui a um mês"). Ela só aparece, só cobra na previsão e só lembra nos meses do ciclo (`BillCycle.partOf`). | Uma conta anual de janeiro aparece em janeiro e some de fevereiro a dezembro; a bimestral, de dois em dois meses. | ✅ 1.5 |
| RF-FIX-07 | **Pago em parcelas, com ou sem juros** | Cada ciclo pode ser pago em até 12 parcelas mensais seguidas (IPVA em 3x): o valor informado é **o de cada parcela** e a lista mostra "Parcela 2 de 3". Informando o **preço à vista**, o app diz quanto o parcelamento custa a mais ("Parcelando, você paga R$ 60,00 a mais") ou que não tem juros. Nada é estimado: é a conta que a pessoa informou. | Anual em 3 parcelas cobra em três meses seguidos e descansa nove; os juros aparecem no editor. | ✅ 1.5 |
| RF-FIX-08 | **Por quanto tempo** | "Até quando": sem prazo (como sempre) ou um último mês — o curso de um ano, o seguro que não vai ser renovado. Depois desse mês ela não aparece nem entra na previsão, e o histórico continua lá. | Conta com prazo até junho não aparece em julho. | ✅ 1.5 |
| RF-FIX-09 | **Modelos para começar** | Ao criar uma conta a pagar, uma fileira de modelos da **língua de quem usa** preenche nome, ritmo e dia: aluguel, luz, água, internet, celular, assinatura, plano de saúde, seguro do carro (anual) e os impostos de cada país (Brasil: IPVA e IPTU; inglês: *Vehicle registration* e *Property tax*; japonês: 自動車税 e 固定資産税, e assim por diante). O valor e a categoria continuam com a pessoa. | Os dez modelos existem nas 10 línguas; o imposto anual cai no próximo janeiro. | ✅ 1.5 |
| RF-FIX-10 | **Já paguei esta** | Ao criar a conta fixa, o Cryo procura nos lançamentos que já existem os que casam com ela e pergunta (RF-CFX-08), **olhando um ciclo inteiro para trás**: para a anual, os 12 meses anteriores. E no próprio editor, quando o primeiro vencimento já passou, uma chave **"Já paguei o de janeiro"** fecha aquele vencimento na hora: o Cryo liga ao pagamento que já existe e **só lança um novo se não houver nenhum** (`FinanceRepository.markBillPaidLinking`, o mesmo caminho do botão da tela e do botão do aviso, ERR-045). Assim o IPVA pago em janeiro não volta como "atrasado" quando a conta é criada em novembro. | Conta anual criada depois: o pagamento de janeiro é encontrado e ligado, sem lançamento novo; sem pagamento nenhum, nasce um. | ✅ 1.5 |
| RF-FIX-11 | **Paga por fora** (pedido do Hanry, 17/11/2026) | Ao marcar a conta fixa como paga (ou recebida), a chave "Não mexer no saldo de nenhuma conta" serve para o que foi pago em dinheiro que o Cryo não acompanha: a conta fixa fica paga e o lançamento nasce **sem conta e sem cartão** — conta no resumo do mês e na categoria, mas o saldo de conta nenhuma muda. Vale por pagamento, em qualquer conta fixa. Ao criar a conta fixa, continua a escolha entre só criar e já marcar como paga (RF-FIX-10). | Teste: `BillCycleTest.pagaPorForaNaoMexeEmSaldoNenhum` e a folha em `Screens19Test.pagarContaFixaPorFora`. | ✅ 1.5 |
| RF-FIX-12 | **Pular um mês** (pedido de quem usa, LA5-2) | Uma conta fixa pode ser **pulada** num mês (a academia que não cobra nas férias, o aluguel acertado de outro jeito): o mês fica marcado como pulado (DAD-16), sem lançamento nenhum, e sai da lista do mês, dos avisos, das previstas, do fim do mês previsto e da projeção do ano. Pelo Extrato (Previstas) ou pela própria conta fixa (Planejar › Contas fixas), com desfazer; "Puladas neste mês" mostra as puladas, com "Voltar a contar". A chave "nunca mexer no saldo" na própria conta fixa **não será feita** (decisão do Hanry, 19/11/2026): o que está previsto só vira lançamento quando a pessoa paga, e na hora do pagamento já existe a escolha de não mexer no saldo (RF-FIX-11). | Teste: o mês pulado some de `billStatuses`, da previsão e dos avisos; o mês seguinte volta normal; o backup leva os pulos (`BillSkipTest`). | ✅ 1.6 |
| RF-FIX-13 | **Contas fixas mais limpas** (pedido do Hanry, LA12) | No topo, três blocos: A pagar, Pagas e o total do mês. As que faltam vêm primeiro; as pagas ficam num grupo fechado com setinha (abre com um toque); "Puladas neste mês" também. "O que se repete" (RF-MOT-02) abre por um botão resumido no fim da aba. | Imagem (`ScreensVisualTest`); fluxos das contas fixas. | ✅ 1.6 |

### 6.9 Orçamentos — RF-ORC (TELA-PLANEJAR aba 1)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-ORC-01 | Limite por categoria por mês | Total planejado, restante e quanto por dia. | ✅ 1.0 |
| RF-ORC-02 | Barra de uso | Cor normal, âmbar a partir de 80 %, vermelho a partir de 100 % (DS-COMP-08). | ✅ 1.0 |
| RF-ORC-03 | Sugestões | Pela média de gastos de cada categoria. | ✅ 1.0 |
| RF-ORC-04 | **Alerta ao salvar** (1.5, RF-MOM-02): ao salvar um gasto que leva a categoria a 80% ou além do limite, o momento animado no lugar da mensagem de rodapé, com a **sugestão de onde cobrir** (uma categoria com folga neste mês: "Lazer ainda tem R$ 150 livres"). **Remanejar só neste mês** (decisão do Hanry: banco versão 4, DAD-12): passar um valor de uma categoria para outra, ou mudar o limite de uma categoria só neste mês, sem mexer no limite dos outros meses; desfazer pelo painel (RF-ORC-06). | Teste do alerta em 80%, 100% e sem orçamento. | ✅ 1.5 |
| RF-ORC-06 | **Painel geral dos gastos do mês** (decisão do Hanry): todas as categorias com orçamento, numa tela só, com o limite do mês (já com os remanejamentos), o gasto, o que sobra e a barra; tocar numa categoria mostra os remanejamentos do mês. É por ele que se escolhe de onde tirar ao remanejar (RF-ORC-04). Abre de Planejar › Orçamentos e do alerta ao salvar. | Imagem 71 (e 81 com a fonte em 200%); `BudgetMonthTest` (limite efetivo). | ✅ 1.5 |
| RF-ORC-05 | **Aviso pelo ritmo**: quando o motor (RF-MOT ritmo) prevê que a categoria passa do limite antes do fim do mês, um aviso por mês por categoria, com o dia previsto. | Teste. | ✅ 1.5 |
| RF-ORC-07 | **Orçamento pela renda** (pedido do Hanry, 17/11/2026) | Em Planejar › Orçamentos, o cartão **"Planejar pela renda"** abre a tela **Orçamento pela renda** (TELA-ORC-RENDA). A pessoa informa a **renda fixa** por mês (o Cryo já sugere o que achou: as contas fixas de entrada e o que se repete, como o salário, RF-MOT-02) e, se quiser, a **renda variável**: a chave "Contar a renda variável" vem com o aviso de que ela muda de um mês para o outro, mostra de quanto a quanto ela foi nos últimos meses (com a média) e sugere contar o **mês mais fraco**. Com a base, sugere **como dividir** pela regra **50/30/20** (essencial, estilo de vida, guardar e investir), ajustável de 5 em 5%. Cada categoria entra no essencial ou no estilo de vida pelo tipo (mercado, transporte, moradia, contas da casa, saúde, escola, filhos, pets e dívidas são essenciais) e a pessoa pode trocar. Os **limites sugeridos** partem do que ela costuma gastar em cada categoria (a mediana dos últimos meses); quando a parte não comporta, todos encolhem juntos, na mesma proporção. A tela mostra quanto ela costuma gastar em cada parte e avisa quando as contas fixas sozinhas já passam do essencial. **Nada muda** até "Usar estes limites" (PRI-09); cada limite pode ser trocado; "Usar o que o Cryo achou" e "Voltar para 50/30/20" desfazem as escolhas, que ficam guardadas no aparelho. | `IncomePlanTest` (renda achada, divisão, limites que encolhem juntos, escolhas guardadas, aplicar os limites). | ✅ 1.6 |
| RF-ORC-08 | **Para onde vai o guardar** (pedido do Hanry, 17/11/2026) | A parte de guardar se divide por **tipo** de investimento, **nunca produto nem banco**: **reserva de emergência** (6 meses do essencial, numa aplicação de baixo risco que se resgata no mesmo dia; mostra quanto já tem nas aplicações desse tipo e em quantos meses completa), **objetivos com prazo** (de 1 a 5 anos: renda fixa com vencimento perto da data) e **longo prazo** (mais de 5 anos: pode incluir renda variável, como fundos de índice e ações, que sobem e descem). Com a reserva completa, o guardar vai para os objetivos e o longo prazo. O texto avisa que são tipos, não indicações (PRI-05). | `IncomePlanTest` (reserva, reserva completa, divisão do guardar). | ✅ 1.6 |
| RF-ORC-09 | **O orçamento conta com as contas fixas** (pedido do Hanry, LA7-1) | O Cryo compara, em cada categoria, as contas fixas a pagar com o limite do orçamento e **avisa a pessoa** quando elas não cabem: ao salvar uma conta fixa e no topo de Planejar › Orçamentos ("Suas contas fixas de Moradia somam R$ 1.200 e o orçamento é R$ 1.000. Ajustar para R$ 1.200?"). Sem orçamento na categoria, sugere **criar um** com o valor das contas fixas. A conta que não é mensal (anual, semestral...) entra **só nos meses em que vence**, como um ajuste do limite só daquele mês (DAD-12). Nada muda sem a pessoa confirmar (PRI-09): "Agora não" esconde a sugestão até as contas fixas da categoria mudarem; na mesma folha ela pode **trocar a categoria da conta fixa** ou **criar uma categoria nova**. O orçamento pela renda (RF-ORC-07) nunca sugere um limite menor que as contas fixas mensais da categoria. | Teste: conta fixa maior que o limite gera a sugestão; aceitar sobe o limite; a anual vira ajuste só no mês dela; sem orçamento, sugere criar; o orçamento pela renda respeita as contas fixas (`BudgetBillsTest`). Imagem (`Screens16Test`). | ✅ 1.6 |
| RF-ORC-10 | **Orçamento Geral** (pedido do Hanry, LA12-1) | O quanto se pode gastar da renda no mês, no topo de Planejar › Orçamentos, num bloco largo na cor do estado (DS-TOM: bom; atenção a partir de 80%; alerta ao passar): o limite, quanto já saiu (todas as saídas do mês: contas fixas, dívidas, parcelas e despesas variáveis, inclusive no cartão; transferências, pagamento de fatura, investimentos e metas não contam), quanto resta e quanto dá por dia. A pessoa define o valor e pode tirar; o Cryo sugere a renda fixa do mês menos o que vai para as metas no mês (RF-PRV-10), e a pessoa muda (PRI-09). Os orçamentos das categorias seguem o Geral: o bloco mostra quanto do Geral já está dividido entre as categorias e avisa quando elas somam mais que ele. No Início, o bloco Orçamentos mostra o Geral. Vai no backup (DAD-17). | Teste (`GeneralBudgetTest`: o gasto que conta, a sugestão, o dividido, o backup) e imagem (`ScreensVisualTest`). | ✅ 1.6 |
| RF-ORC-11 | **Orçamentos em blocos** (pedido do Hanry, LA12-2) | Cada categoria num bloco (DS-BLOCO) em duas colunas: o ícone, o quanto usou (barra na cor do estado), quanto resta e, enquanto o mês não acabou, como deve fechar e a chance de passar (RF-PRV-06), sempre inteiros, sem limite de linhas (ERR-118); tocar abre a folha do orçamento. "Planejar pela renda" (RF-ORC-07) vira um botão-bloco resumido; o painel do mês (RF-ORC-06) também. As sugestões das contas fixas (RF-ORC-09) ficam juntas num cartão só ("N sugestões das contas fixas", com setinha) em vez de um cartão por categoria; as sugestões pela média (RF-ORC-03) também. | Imagem (`ScreensVisualTest`); os fluxos de orçamento continuam passando. `BudgetTileTest`: como fecha o mês e a chance de passar inteiros, ao lado de outro bloco, nas 14 línguas (imagens 119b e 119c). | ✅ 1.6 |

### 6.10 Metas e caixinhas — RF-MET (TELA-PLANEJAR aba 3, TELA-META-EDITAR, TELA-METAS-ARQUIVO)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-MET-01 | Meta com valor e prazo | Emoji, cor, valor alvo, prazo opcional, valor inicial opcional. | ✅ 1.0 |
| RF-MET-02 | Guardar e retirar | Movimentações `GOAL_IN`/`GOAL_OUT` saindo/entrando numa conta. | ✅ 1.0 |
| RF-MET-03 | Valor mensal sugerido | Quanto guardar por mês para chegar no prazo: o que faltava no começo do mês ÷ os meses até o prazo, contando este (com o prazo neste mês ou já passado, 1). É o mesmo o mês inteiro (guardar a parte do mês não o muda) e em toda tela: a folha da meta, o topo de Metas, a sugestão do "Guardar", o fim do mês (RF-PRV-10) e a previsão (RF-MOT-16) (ERR-121). | ✅ 1.0 · a conta única na 2.0 (ERR-121, `GoalForecastTest`) |
| RF-MET-04 | Arquivo | Concluídas e arquivadas vão para o arquivo; restaurar. | ✅ 1.1 |
| RF-MET-07 | **Metas em blocos** (pedido do Hanry, LA12) | O total guardado no topo e cada meta num bloco (DS-BLOCO) em duas colunas: a ilustração, o nome, o progresso (anel), o guardado do total e a frase curta da previsão (RF-MOT-16); tocar abre a folha da meta com Guardar, Retirar, Editar e Arquivar. | Imagem (`ScreensVisualTest`); fluxos das metas. | ✅ 1.6 |

### 6.11 Investimentos — RF-INV (TELA-INVEST, TELA-INVEST-EDITAR)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-INV-01 | Tipos | Poupança, renda fixa, Tesouro, ações, FIIs, fundos, cripto, previdência, outro. | ✅ 1.0 |
| RF-INV-02 | Aportar e resgatar | `INVEST_IN`/`INVEST_OUT` saindo/entrando numa conta. | ✅ 1.0 |
| RF-INV-03 | Atualizar valor | Registro do valor atual; rendimento = atual − aportado. | ✅ 1.0 |
| RF-INV-04 | Histórico e arquivo | Atualizações com remover; arquivar investimento. | ✅ 1.1 |

### 6.12 Análises — RF-ANA (TELA-ANALISES)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-ANA-01 | Previsão do fim do mês | Desde 21/11/2026, o fim do mês real (RF-PRV-10): renda × despesas, sem cenários; "Como cheguei nesse número" fechado com setinha. | ✅ 1.0 · ✅ 1.6 |
| RF-ANA-02 | Calendário de calor | Um quadrado por dia. Desde a 1.7 (LA6 da 1.7), na **cor da temperatura** do gasto (DS-COR-06): dia sem gasto no tom do cartão; pouco gasto nos **azuis** (azul-claro até a metade da mediana dos dias com gasto do mês, azul até a mediana); depois **amarelo** (até 1,5× a mediana), **laranja** (até 2,5×) e **vermelho** (acima). O número do dia fica legível em todas as cores, no claro e no escuro; a legenda mostra as seis cores de "Menos" a "Mais"; as iniciais dos dias da semana vêm da língua do app (ERR-067). Critério: `HeatLevelsTest` (os seis níveis e os limites), imagens no claro, no escuro e em árabe (`InsightsFlowTest`). | ✅ 1.0 · 🟡 1.7 |
| RF-ANA-03 | Fluxo do dinheiro | De onde veio e para onde foi. Desde 21/11/2026, em blocos (Entrou, Saiu e Sobrou; "De onde veio" e "Para onde foi" com barras, RF-ANA-07); desde a 1.7, tudo numa caixa só e com duas vistas à escolha, **Barras** e **Funil** (RF-ANA-09), e cada parte leva às movimentações dela (RF-ANA-10). | ✅ 1.0 · ✅ 1.6 · 🟡 1.7 |
| RF-ANA-04 | Gastos por categoria | Rosca com legenda; toque abre o extrato filtrado. | ✅ 1.0 |
| RF-ANA-05 | Últimos 6 meses | Barras de entradas e saídas. Desde 21/11/2026, logo abaixo do fim do mês, para comparar de relance (RF-ANA-07). | ✅ 1.0 · ✅ 1.6 |
| RF-ANA-06 | "O Cryo percebeu" | Observações automáticas sobre o mês. Desde 21/11/2026, na central de avisos (RF-INI-19), não mais em Análises. | ✅ 1.0 · ✅ 1.6 |

| RF-ANA-07 | **Análises resumida, em blocos** (pedido do Hanry, LA11) | Ordem: o mês (seletor); **Previsão do fim do mês** (RF-PRV-10: o número na cor do resultado, Renda × Despesas em duas barras e as linhas fechadas com setinha); **Últimos 6 meses**; **Como vou fechar o ano?** (RF-MOT-17, sem mudança na conta; a explicação fechada com setinha); a saúde financeira (um bloco); **Fluxo do dinheiro** em blocos (RF-ANA-03); gastos por categoria (as 4 maiores, "Ver todas" com setinha); o calendário de calor. Saem de Análises: as percepções e o que saiu do padrão (central, RF-INI-19), a previsão de metas (fica em Planejar › Metas, RF-MOT-16) e "O que se repete" (a tela continua, aberta pela central e por Planejar › Contas fixas). | Imagem de Análises (`ScreensTest`, `ScreensVisualTest`); `MonthEndTest`. | ✅ 1.6 |
| RF-ANA-08 | **A saúde financeira sempre no topo** (pedido do Hanry, LA4 da 1.7: "está perdendo destaque") | O bloco da saúde financeira (RF-MOT-08) é o **primeiro** de Análises, acima do seletor do mês, em qualquer mês escolhido (a nota é de agora, não do mês); enquanto o motor calcula, o lugar fica reservado (a tela não pula). Critério: imagem de Análises (`InsightsFlowTest`), a saúde antes do seletor e num mês passado. | 🟡 1.7 |
| RF-ANA-09 | **O fluxo do dinheiro numa caixa só, com duas vistas** (pedido do Hanry, LA4 e LA11 da 1.7) | Uma caixa com o título "Fluxo do dinheiro" e, dentro dela, tudo o que é do fluxo: o seletor **Barras \| Funil**, os três números (Entrou, Saiu, Sobrou) em caixinhas de dentro e o gráfico escolhido (região comum, DS-PSI-04). **Barras**: "De onde veio" e "Para onde foi", cada parte com o nome, o valor, a porcentagem e a barra. **Funil** (revisto em 23/11/2026, na DLA: "mais com cara de funil mesmo, só que saltado e clicável"): o dinheiro **entra em cima e escorre**: a faixa de cima é tudo o que entrou (cada entrada é um pedaço dela), e embaixo vem uma faixa para cada saída, da maior para a menor, cada uma mais estreita que a anterior pelo tanto que aquela saída levou, até "Sobrou" no fundo (o funil não fecha num ponto: guarda uma boca mínima). As faixas têm **volume** (degradê de cima para baixo, a beirada de baixo mais escura e uma sombra suave, como os cartões, DS-PROF), com um respiro entre elas; o nome, o valor e a porcentagem ficam ao lado de cada faixa; **cada faixa e o nome dela são clicáveis** (RF-ANA-10) e afundam um pouco ao toque; as faixas aparecem uma a uma (DS-MOV, paradas com "Remover animações"); espelhado em árabe e hebraico; com "Esconder valores", nenhum valor no desenho nem para o leitor de tela (ERR-068). A escolha fica guardada (`AppSettings.flowView`, PRI-09); a primeira vista é Barras. Critério: imagens das duas vistas no claro, no escuro e em árabe (`InsightsFlowTest`); a escolha guardada; o toque numa faixa. | 🟡 1.7 · revisto 🟡 1.8 (RF-ANA-11: três vistas) |
| RF-ANA-10 | **Tocar no fluxo abre as movimentações** (pedido do Hanry, LA2 da 1.7) | Nas duas vistas, tocar numa parte leva às movimentações dela no mês escolhido: uma categoria (de entrada ou de saída) abre o Extrato nesse mês, filtrado por ela (RF-EXT-12); "Investimentos" abre Planejar › Investimentos (até a 1.8, a Carteira); "Metas" abre Planejar › Metas; "Dinheiro emprestado" abre Planejar › Dívidas (RF-PLA-01); "Outras categorias" abre o Extrato do mês só nas saídas (o filtro "Saídas"). "Sobrou" e "Do saldo que você já tinha" não são movimentações e não levam a lugar nenhum. No funil, o toque vale para a parte e para o nome dela. Critério: `InsightsFlowTest` (tocar numa categoria, nas barras e no funil, abre o Extrato filtrado, no mês certo; "Outras categorias" abre as saídas do mês). | 🟡 1.7 · revisto 🟡 1.8 (RF-GES-04: o Voltar volta para Análises) |
| RF-ANA-11 | **Três vistas no fluxo: Barras \| Funil \| Pizza** (pedido do Hanry, LA6 da 1.8: "vamos renomear Categorias para Pizza") | O seletor do fluxo ganha a vista **Pizza**: a rosca dos gastos do mês por categoria, com a legenda (nome, valor e porcentagem); tocar numa fatia ou numa linha abre o Extrato do mês filtrado pela categoria (RF-ANA-10). O bloco solto "Gastos por categoria" sai de Análises (e da folha de organizar); uma arrumação guardada que ainda o cite continua abrindo. Com "Esconder valores", nenhum valor aparece nem é lido (ERR-068). Critério: `InsightsFlowTest`. | 🟡 1.8 |

Código: `domain/Analytics.kt`, `ui/components/Charts.kt`.

### 6.12a Motor financeiro — RF-MOT (TELA-ANALISES, TELA-DIVIDAS, TELA-INVEST, TELA-PLANEJAR)

Pedido do Hanry (07/11/2026): "um algoritmo pesado para a parte financeira, para o cálculo e as análises, tudo dentro do
próprio aplicativo; algo robusto". **Aprovado em 07/11/2026** e unido ao visual da 1.5: sai tudo numa versão só, a **1.5**
(a 1.5 ainda não tinha sido publicada).

**Princípios do motor**
- **Tudo no aparelho**, só Kotlin, sem biblioteca nova e sem internet (RNF-PRIV-01, PRC-07). Sem mudança no banco de dados.
- **Robusto de verdade**: estatística que não se deixa enganar por um gasto fora da curva (mediana em vez de média, cortes nos
  extremos, mais peso no que é recente), simulação de milhares de cenários para dar uma **faixa** e não um número mágico, e
  métodos numéricos com plano B (nunca "dá erro" nem número absurdo).
- **Comprovado**: cada parte é testada com históricos inventados de pessoas diferentes (estável, irregular, recém-chegada,
  endividada) e a previsão é **testada contra o passado** (backtest): ela precisa errar menos que a da 1.5.
- **Explicável**: cada número tem "Como cheguei nesse número" em linguagem simples (de onde veio, de quanto tempo, quanta
  certeza). Nada de caixa-preta e nada de "inteligência artificial" que não se explica (PRI-05).
- **Previsível**: os sorteios da simulação usam uma semente tirada dos próprios dados: os mesmos dados dão sempre o mesmo resultado.
- **Dinheiro em centavos** (`Long`) na entrada e na saída; números com vírgula só dentro das contas, arredondados no fim.
- **Honesto quando sabe pouco**: com menos de 60 dias de dados, mostra "Ainda conhecendo você" em vez de inventar.

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-MOT-01 | **Núcleo de estatística robusta**: mediana, quantis, desvio robusto (MAD), corte de extremos (winsorização), média com peso pelo tempo (meia-vida de 90 dias), tendência resistente a extremos (Theil–Sen), sorteio com semente (SplitMix64). | Testes com valores conhecidos; um gasto 100× maior não muda a mediana; mesma semente, mesmo sorteio. | ✅ 1.5 |
| RF-MOT-02 | **Recorrências**: descobre sozinho o que se repete (salário, aluguel, assinaturas, academia): descrição normalizada (sem números, datas, acentos e "parcela 3/10"), valor parecido, intervalo regular (semanal, quinzenal, mensal, anual), pelo menos 3 vezes (anual: 2). Mostra a próxima data e o valor esperado, "valor varia" (conta de luz), **ficou mais cara**, **atrasou** (salário que não veio) e **parou**. Sugere virar conta fixa; "Não é recorrente" esconde. Um lançamento **agendado** com a mesma descrição substitui só a ocorrência mais perto dele (até meio período), nunca a recorrência inteira: o salário de dezembro agendado não apaga os outros meses da projeção (ERR-060). | Histórico inventado com salário, Netflix, academia, luz e 300 compras soltas: acha todas as recorrentes e **nenhuma** compra solta; aumento de preço e atraso apontados no dia certo; um agendado tira só a ocorrência que ele substitui (`RecurrenceScheduledTest`). | ✅ 1.5 · agendado corrigido na 1.6 |
| RF-MOT-03 | **Previsão do mês 2.0** (evolui RF-ANA-01): ritmo do dia a dia aprendido em até 12 meses (dia da semana, começo e fim do mês, peso maior no recente), misturado com o mês atual conforme a confiança; recorrências esperadas e ainda não lançadas entram (sem contar duas vezes as contas fixas); **2.000 cenários** simulados dão a **faixa de 80%** ("entre R$ X e R$ Y") e a **chance de fechar no vermelho**. | Backtest em 24 meses inventados de 4 perfis, nos dias 5, 10, 15, 20 e 25: erro médio menor que o da 1.5; a faixa de 80% contém o valor real em 70%–90% dos casos. | ✅ 1.5 (no app, a conta passou a ser a de RF-PRV-04; esta fica como régua dos testes) |
| RF-MOT-04 | **Próximos meses** (3, 6 e 12), com a resposta em uma frase logo abaixo do gráfico (pedido de quem usa, issue #3): **a conta fica negativa? a partir de quando?** e **qual o menor saldo previsto, e em que dia** — em verde quando não fica negativa, em vermelho quando fica, com a dica de se programar. Saldo das contas dia a dia com salários e recorrências, contas fixas, faturas (no vencimento, na conta que paga), parcelas futuras, dívidas e o gasto do dia a dia com faixa. Um pagamento de dívida **já agendado** só conta se cair dentro do período, e cobre primeiro a parcela de vencimento mais perto dele (o que sobra vai para as seguintes e, depois da última, para as anteriores): um pagamento de março nunca esconde a parcela de dezembro, e nada conta duas vezes nem some (ERR-061). Mostra o **dia mais apertado**, o saldo no fim de cada mês e a chance de ficar negativo. | Dados inventados: faturas e parcelas no dia certo; dia mais apertado igual ao calculado à mão; sem dados futuros, a linha segue o ritmo com a faixa abrindo; pagamentos de dívida agendados no dia, antes, depois, parciais, adiantados, fora do período e de uma vez (`DebtProjectionTest`). | ✅ 1.5 · na 1.6 o cartão deu lugar a RF-MOT-16 e RF-MOT-17 (a frase da conta negativa foi junto) |
| RF-MOT-05 | **Fora do padrão**: gasto muito acima do normal da categoria (desvio robusto > 3,5 e mais que o dobro do comum, com pelo menos 8 gastos na categoria), **cobrança repetida** (mesma descrição e valor em até 2 dias, sem ser parcela), assinatura que subiu e categoria do mês que, até o mesmo dia, já passou de todos os meses anteriores e está pelo menos 60% acima do normal (com 6 meses para comparar). Os gastos são comparados na escala dos logaritmos (gastos têm "cauda longa"). | Dados inventados: aponta a compra fora da curva e a cobrança em dobro; **zero alarmes** num histórico normal de 12 meses. | ✅ 1.5 |
| RF-MOT-06 | **Saúde financeira**: nota de 0 a 100 com 6 partes, cada uma explicada e com uma sugestão do que fazer: **sobra do mês** (25 pontos: 0% → 0, 20% ou mais → 25), **reserva de emergência** (25: meses de gastos essenciais cobertos por contas, caixinhas e investimentos resgatáveis; 0 → 0, 6 meses → 25), **compromissos** (20: parcelas e dívidas ÷ renda; até 10% → 20, 50% ou mais → 0), **cartão** (10: uso do limite; até 30% → 10, 90% → 0), **em dia** (10: contas e dívidas sem atraso nos últimos 3 meses) e **estabilidade** (10: quanto os gastos variam de um mês para o outro). Faixas com palavras gentis: Atenção · Em construção · Bem · Ótima. | Contas da nota conferidas com perfis inventados (cada parte separada); com menos de 60 dias ou sem renda: "Ainda conhecendo você". Texto diz que não é conselho financeiro. | ✅ 1.5 |
| RF-MOT-07 | **Ritmo das categorias e orçamento inteligente**: aprende como cada categoria costuma andar no mês (mercado no começo, lazer no fim de semana) e avisa "no ritmo atual, Alimentação passa do limite por volta do dia 24"; sugere limites pelo histórico (60º percentil de 6 meses, com a tendência), arredondados. | Dados inventados: aviso no dia certo; sem alarme falso no começo do mês para categorias que gastam tudo no dia 1–5. | ✅ 1.5 |
| RF-MOT-08 | **Dívidas: juros e plano para quitar**: descobre os **juros embutidos** de cada dívida parcelada (a taxa que faz as parcelas restantes valerem o saldo: método de Newton com bissecção de reserva), ao mês e ao ano; compara **avalanche** (maior juro primeiro) e **bola de neve** (menor saldo primeiro) com um valor extra por mês: quando fica livre e quanto economiza; "antecipar parcelas" mostra o desconto justo. | Casos conhecidos (Tabela Price) com taxa exata até 0,01%; dívida sem juros dá 0%; simulação mês a mês confere com a conta fechada. | ✅ 1.5 |
| RF-MOT-09 | **Investimentos: rendimento real**: rentabilidade ao ano considerando cada aporte e resgate na sua data (TIR/XIRR, Newton com bissecção), no total da carteira e em cada investimento; comparação opcional com a inflação que a pessoa informar (sem internet não há índice). | Casos conhecidos (aporte único, aportes mensais, resgate no meio) com erro < 0,01%; menos de 30 dias de histórico: não mostra taxa ao ano. | ✅ 1.5 |
| RF-MOT-10 | **Metas: quando chega lá**: ritmo de depósitos (mediana dos últimos 6 meses), data provável, chance de bater o prazo (simulação) e quanto por mês precisaria, com rendimento opcional. | Casos conhecidos; meta sem depósitos: explica em vez de prever. | ✅ 1.5 · na 1.6 o "quando chega lá" vem de RF-MOT-16 |
| RF-MOT-11 | **"O Cryo percebeu" 2.0** (evolui RF-ANA-06): cada percepção ganha uma nota de importância (quanto dinheiro envolve × certeza × novidade); mostra as 3 a 5 mais importantes, sem repetir a mesma ideia. Desde 21/11/2026 as percepções ficam na central de avisos (RF-INI-19). | Dados inventados: a ordem segue a nota; nenhuma frase repetida. | ✅ 1.5 |
| RF-MOT-12 | **Categoria aprendida**: aprende com as próprias movimentações da pessoa qual categoria cada descrição costuma ter (classificador bayesiano simples, com peso no recente e no que ela corrigiu); ajuda o registro por frase e a importação quando as palavras-chave não bastam. Só sugere com certeza de pelo menos 60%. | Dados inventados: acerta 85% ou mais em movimentações separadas para teste; nunca troca uma categoria escolhida pela pessoa. | ✅ 1.5 |
| RF-MOT-13 | **Rápido e sem travar**: tudo calculado fora da linha principal, com cache pela versão dos dados; 5 anos de dados (~10 mil movimentações) em menos de 300 ms num celular médio; a tela mostra o resultado anterior enquanto recalcula. | Teste de desempenho com 10 mil movimentações (limite folgado na JVM); nenhuma conta do motor na composição das telas. | ✅ 1.5 |
| RF-MOT-15 | **500 testes de garantia** (tabela abaixo): estabilidade, escalabilidade, desempenho, economia de recursos e segurança, 100 casos cada. | Os 500 passam em `./gradlew testDebugUnitTest`. | ✅ 1.5 |
| RF-MOT-16 | **Previsão de metas** (pedido do Hanry, LA8-2; no lugar de "Próximos meses") (desde 21/11/2026, só em Planejar › Metas: o cartão saiu de Análises, LA11) | Um cartão em Análises responde: **no ritmo de agora, as metas cabem?** A conta usa a projeção do saldo (RF-MOT-17, que já tem a renda, as contas fixas, os orçamentos planejados, as faturas, as parcelas, as dívidas e o gasto do dia a dia) para saber **quanto deve sobrar** até o prazo de cada meta, e reparte essa sobra entre as metas, primeiro as de prazo mais perto. No topo: quanto as metas pedem por mês e quanto deve sobrar por mês. Para cada meta: "no prazo" (e quando chega lá), "no ritmo, chega em <mês>, N meses depois do prazo" ou "no ritmo de agora, não sobra para ela", e quanto por mês faltaria. Meta sem prazo: quando chega lá com o que sobra depois das que têm prazo. Planejar › Metas mostra a mesma resposta em cada meta (no lugar do ritmo dos depósitos, RF-MOT-10). | Teste (`GoalForecastTest`): sobra que cabe, sobra que não cabe, prioridade pelo prazo, meta sem prazo, sobra negativa. Imagem (`Screens16Test`). | ✅ 1.6 |
| RF-MOT-17 | **"Como vou fechar o ano?"** (pedido do Hanry, LA8-3) | Um cartão em Análises com o saldo das contas previsto até **31 de dezembro** (e a escolha do **ano que vem**, para quem está perto do fim do ano), com a faixa de 80%: as contas que não são mensais (IPVA, IPTU, seguro), as faturas, as parcelas, as dívidas, os orçamentos planejados (RF-PRV-11) e o ritmo. O gráfico abre com o período inteiro e, **na primeira vista**, dá um **zoom** até os **sinais vermelhos pulsando** que marcam o que pede atenção: o dia em que a conta pode ficar negativa, o dia mais apertado e cada conta grande que não é mensal. Depois da animação a pessoa **arrasta e aproxima** com os dedos, livre; "Ver o período todo" volta ao começo. Embaixo, a frase do issue #3 (RF-MOT-04): fica negativa? a partir de quando? qual o menor saldo e em que dia; e a lista dos sinais, com data e valor (o gráfico tem descrição para o leitor de tela). Com "Remover animações", o gráfico aparece direto, sem zoom e sem pulsar; o pulsar tem fim (DS-MOV-10). | Teste: a janela do zoom contém os sinais; arrastar e aproximar mudam a janela dentro do período (`YearOutlookTest`); imagem (`Screens16Test`). | ✅ 1.6 |
| RF-MOT-18 | **O gráfico do ano começa travado** (pedido do Hanry, LA2 da 1.8, ERR-072: "para evitar travar quando passar o dedo em cima") | O gráfico de "Como vou fechar o ano?" só se mexe depois de destravado: passar o dedo por cima rola a tela normalmente. Um botão com um **dedinho que se mexe** ("Mexer no gráfico") destrava: aí arrastar e pinçar movem o gráfico como antes (RF-MOT-17); "Pronto" trava de novo. Sair da tela também trava. O dedinho se mexe algumas vezes quando o gráfico aparece e para (nada infinito, DS-MOV-10). Critério: `YearChartLockTest`. | 🟡 1.8 |
| RF-MOT-14 | **Onde aparece**: Análises ganha, no topo, **Saúde financeira** e **Próximos meses**, e as seções **Recorrências** e **Fora do padrão**; a previsão do mês mostra a faixa; Dívidas ganha **Plano para quitar**; Investimento mostra o **rendimento ao ano**; Metas mostra **quando chega lá**; o Início mostra a faixa da previsão e o aviso mais importante. Telas novas: TELA-SAUDE, TELA-RECORRENCIAS e TELA-PLANO-DIVIDAS (os próximos meses ficam num cartão de Análises, com 3, 6 ou 12 meses). Planejar usa os limites sugeridos e o ritmo de cada categoria; a importação e o registro por frase usam a categoria aprendida quando nada mais acha a categoria. | Imagens das telas nos dois temas (DS-PAD-07); textos nas 10 línguas (RF-LNG). | ✅ 1.5 |

Ordem de construção: **(1)** núcleo, recorrências, previsão 2.0 e próximos meses (RF-MOT-01..04, 13); **(2)** fora do padrão,
saúde financeira, ritmo das categorias e percepções 2.0 (RF-MOT-05..07, 11); **(3)** dívidas, investimentos, metas e categoria
aprendida (RF-MOT-08..10, 12). As telas (RF-MOT-14) usam o visual da 1.5 (DS-PROF).
Código: `domain/engine/Engine.kt` (motor, cache e percepções), `domain/engine/Stats.kt`, `domain/engine/Recurrences.kt`,
`domain/engine/Outlook.kt`, `domain/engine/Projection.kt`, `domain/engine/Signals.kt`, `domain/engine/Health.kt`,
`domain/engine/Wealth.kt`, `domain/engine/CategoryModel.kt`; telas em `ui/screens/EngineScreens.kt`.
Testes: `EngineTest` (um ou mais por requisito, com o teste contra o passado), `EngineStabilityTest`, `EngineScalabilityTest`,
`EnginePerformanceTest`, `EngineResourcesTest`, `EngineSecurityTest` (os 500 de garantia), com os históricos inventados de `EngineFixtures`.

**Resultado do teste contra o passado** (450 casos, 3 perfis × 3 sementes × 10 meses × 5 dias): erro médio 38% menor que a
previsão da 1.4 (perfil estável −21%, renda irregular −42%, endividado −26%); a faixa de 80% conteve o valor real em 78% dos casos.
Desempenho medido na JVM: 50 mil movimentações em ~85 ms; ~9 mil em 56–90 ms; ~4 MB de memória por cálculo.

**Os 500 testes de garantia (RF-MOT-15)** rodam depois que o motor fica pronto: 5 blocos de 100 casos, cada bloco com um tipo
de teste, cada caso com dados diferentes (semente própria, perfil e tamanho):

| Bloco | Casos | O que cada caso confere |
|---|---|---|
| **Estabilidade** | 1–100 | Dados estranhos ou extremos (vazio, uma movimentação só, valores enormes, datas em ano bissexto, saldo negativo, sem renda, textos em outras escritas): o motor nunca quebra, nunca dá "NaN" nem infinito, as faixas ficam em ordem (mínimo ≤ provável ≤ máximo), notas entre 0 e 100, chances entre 0% e 100%, e o mesmo dado dá sempre o mesmo resultado. |
| **Escalabilidade** | 101–200 | De 100 a 50 mil movimentações, de 1 a 40 contas, de 1 a 10 anos: o tempo cresce no máximo na proporção dos dados (sem explodir), e os resultados continuam válidos. |
| **Desempenho** | 201–300 | Perfis realistas (até 5 anos, ~10 mil movimentações): o motor inteiro dentro do limite de tempo (RF-MOT-13), cada parte dentro do seu limite, e o recálculo com os mesmos dados vem do cache. |
| **Economia de recursos** | 301–400 | Memória usada por cálculo dentro do limite, nada fica preso na memória depois de muitos cálculos seguidos (sem vazamento), número de cenários fixo, nenhuma thread nova, cache que não cresce sem parar. |
| **Segurança** | 401–500 | Textos maliciosos (enormes, com caracteres de controle, de inversão de escrita, "%s", padrões que travam expressões regulares) terminam rápido e sem erro; o que o motor guarda é hash (HMAC-SHA256) e não contém nenhuma descrição, valor ou nome; backup com senha não deixa nada legível, recusa senha errada e arquivo adulterado; nada do motor fala com rede. |


### 6.12b Previsor — RF-PRV (1.5)

Pedido do Hanry (10/11/2026): "um algoritmo de previsão tão robusto e eficiente que se compara a IA, mas algoritmo puro".
O previsor é **puro Kotlin, sem biblioteca, sem rede e sem rede neural** (PRI-05: cada número se explica). A ideia central
é a que vence as competições de previsão com séries curtas: **vários métodos simples, combinados pelo desempenho de cada um
no passado da própria pessoa**, e uma faixa que é **conferida** contra esse passado antes de ser mostrada.

| Código | Requisito | Aceite | Situação |
|---|---|---|---|
| RF-PRV-01 | **Séries diárias** (`Series.kt`): cada fluxo (gasto do dia a dia, entradas avulsas, uma categoria) vira um valor por dia (até 3 anos). Quem prevê vê só o passado (`View`), **sem os extremos** (teto no percentil 97,5 dos dias vistos até ali). | Um modelo nunca lê um dia depois do dia da pergunta. | ✅ 1.5 |
| RF-PRV-02 | **Modelos** (`Models.kt`), todos respondendo "quanto soma nos próximos h dias?": perfil da semana com peso no recente; média de 3 e de 6 meses; o mesmo trecho do mês nos meses passados (puro e ajustado ao nível de agora); Holt amortecido e Theta sobre as semanas. Quem não tem o que dizer fica calado. | Cada modelo tem o seu erro medido no laboratório. | ✅ 1.5 |
| RF-PRV-03 | **Conjunto** (`Ensemble.kt`): para cada previsão, o Cryo refaz a pergunta em até 20 dias do passado (o mesmo dia do mês nos últimos 12 meses e algumas semanas atrás) e pesa cada modelo pelo erro (1/erro⁴); com pouco passado, o **erro** de cada modelo encolhe para o erro médio de todos (não o peso para "todos iguais": isso dava uma fatia fixa a quem errava feio, ERR-037). Os erros "de fora" (pesos refeitos sem aquele dia) dão o espalhamento. **Época do ano** (`Season.kt`): só multiplica a previsão quando os mesmos dias se destacaram **nos dois anos anteriores**, para o mesmo lado. | O conjunto erra menos que o melhor modelo sozinho na média dos mundos. | ✅ 1.5 |
| RF-PRV-04 | **Previsão do mês** (`Forecaster.month`, no lugar de RF-MOT-03): o que é certo (já aconteceu, agendados, contas fixas, parcelas, recorrências) entra como na 1.5; o incerto (gasto do dia a dia e entradas avulsas) vem do conjunto; 2.000 cenários dão a faixa. Mesmos dados, mesmo resultado. | `ForecastTest`: erra menos que `Outlook.month` (o primeiro motor). | ✅ 1.5 |
| RF-PRV-05 | **Conferência no passado** (calibração conforme): o Cryo refaz a previsão no mesmo dia de até 12 meses anteriores e alarga ou estreita a faixa até ela conter 80% do que aconteceu; corrige o centro só quando o erro para um lado é maior que o acaso. Guarda `Calibration(meses, acertos, erro típico, viés)` para a tela dizer "nos seus últimos N meses, a faixa acertou X". | A faixa de 80% contém o real em 68%–93% dos casos de `ForecastTest`. | ✅ 1.5 |
| RF-PRV-06 | **Categorias** (`CategoryForecast.kt`): como cada categoria fecha o mês = o que já saiu + o que tem dia certo (lançado, conta fixa, o que se repete) + o gasto do dia a dia previsto pelo conjunto; com limite, a **chance de passar**. Sai em `EngineReport.categories`; o aviso de ritmo (`Pacing.alerts`, RF-MOT-07) usa esse número, com a conta da 1.5 (`Pacing.projected`) só de reserva. | `ForecastTest`: erra menos que `Pacing.projected` e o mercado gasto todo no começo do mês não vira alarme. Laboratório (7.198 casos, 9 mundos): erro 109,77 contra 122,05 (−10%), melhor em 8 de 9 (perde no de compra semanal); no mundo `MONTHLY_SHOP`, 75,68 contra 84,66 (−11%). A faixa conteve o real em 75% (57% no de compras raras: estreita demais ali). | ✅ 1.5 |
| RF-PRV-07 | **Investimentos** (`InvestForecast.kt`): rentabilidade **do investimento** (Dietz modificado entre um rendimento lançado e o seguinte: não se deixa levar por quando a pessoa aportou), sobe e desce ao ano, maior queda, parte dos períodos no negativo, aporte típico, e projeção de 1, 3 e 5 anos em 1.000 cenários (sorteio dos rendimentos passados + a incerteza da média), com faixa de 80% e chance de chegar a um valor (`chanceOf`). Menos de 6 períodos: mostra o retrato, não projeta. A semente vem dos investimentos da conta: com um investimento só, a carteira e ele dão o mesmo número (ERR-038). | `ForecastTest`: renda fixa de 1% ao mês dá 1%, sem queda, e o valor futuro bate com a fórmula; aporte grande não muda a taxa. Texto sem promessa de ganho. | ✅ 1.5 |
| RF-PRV-08 | **A previsão se explica** nas telas. Análises (`InsightsScreen.kt`): "Conferida no seu passado: acertou em N de M meses (erro típico de X)", o que mais pesou na conta (`MonthOutlook.models`, nomes simples, só acima de 15%) e a época do ano (`MonthOutlook.season`, só com ±5%); desde 21/11/2026 o fim do mês da tela é o real (RF-PRV-10, sem cenários), e essas três linhas saíram da tela (o previsor continua nas categorias e no ano). Planejar › Orçamentos (`PlanScreens.kt`): "Deve fechar o mês perto de X · Y% de chance de passar do limite" (desde 21/11/2026, no bloco de cada categoria: "Fecha o mês perto de X" e "Chance de passar: Y%", RF-ORC-11). Investimento (`WalletScreens.kt`): cartão "Se continuar como foi" ("o investimento em si rendeu X ao mês", para não confundir com o rendimento real da TIR logo acima; faixas de 1, 3 e 5 anos; chance de ter mais do que colocou; "não é promessa"); Carteira: onde a carteira pode estar em 5 anos. Textos nas 10 línguas. | Imagens 82–85 em `Screens18Test` (a 82 mostra, desde 21/11/2026, o fim do mês real aberto em "Como cheguei nesse número"). | ✅ 1.5 · ✅ 1.6 |
| RF-PRV-09 | **Laboratório** (`ForecastLabTest`, só com `-PforecastLab=true`) e **teste permanente** (`ForecastTest`): 9 "mundos" inventados e difíceis (`ForecastWorld`: estável, pós-pagamento, tendência, mudança de vida, sazonal, compra semanal, gastos raros, renda irregular, quem cortou gastos). | O previsor só substitui o primeiro motor onde ganha. | ✅ 1.5 |
| RF-PRV-10 | **O fim do mês real** (pedido do Hanry, 21/11/2026, LA11-1; antes, de 17/11/2026: "o fim do mês que fecha", ERR-056) | O número é **renda − despesas do mês**, só com o que já aconteceu e o que é fixo, **sem estimativa nenhuma** ("Com o dia a dia" e "Só o certo" viraram uma coisa só). **Renda** = o que já entrou no mês + a renda fixa que ainda vem: contas fixas de entrada em aberto, entradas agendadas e o que entra todo mês e ainda não veio (o salário que o Cryo reconhece pelo histórico, RF-MOT-02, no valor de sempre). **Despesas** = **contas fixas** (pagas e a pagar) + **metas e investimentos** (o guardado e aplicado no mês, menos o resgatado, e o que ainda falta guardar neste mês para as metas com prazo) + **dívidas e parcelas** (pagas e a pagar, inclusive as parcelas de compras no cartão) + **despesas variáveis** (o que já saiu e não é fixo, inclusive no cartão) + **saídas agendadas**. Conforme as despesas entram, o número cai; nada de gasto do dia a dia previsto, entradas avulsas previstas, acerto do passado, faixa ou orçamento planejado. O número é sempre a soma das linhas de "Como cheguei nesse número" (fechada com setinha, DS-EXP) e é o mesmo no Início, onde a frase diz quanto sobra e quanto dá por dia até o fim do mês (a sobra ÷ os dias que faltam, contando hoje). | `MonthEndTest` (a soma das linhas; renda fixa que ainda vem; cada tipo de despesa; nada estimado; metas com prazo; a frase por dia), `ForecastTest`, `EngineTest`. | ✅ 1.6 |
| RF-PRV-11 | **O orçamento entra no fim do mês** (desde 21/11/2026 só na projeção do ano, RF-MOT-17: o fim do mês real, RF-PRV-10, não conta planejado) (pedido do Hanry, LA8-1: "com tantas contas, obrigações e planejamentos, como vou fechar o mês?") | O fim do mês previsto passa a contar também **o que a pessoa planejou nos orçamentos e o ritmo ainda não mostra**. Para cada categoria com orçamento, o Cryo compara como ela deve fechar no ritmo (RF-PRV-06) com o **planejado** e fica com o maior: planejado = o limite × **o quanto a pessoa costuma usar dele** (a mediana dos últimos 6 meses completos, de 0% a 100%; com menos de 2 meses com gasto na categoria, o limite inteiro) **+ o ajuste feito só neste mês, inteiro** (DAD-12). A diferença entra numa linha nova de "Como cheguei nesse número", **"Planejado nos orçamentos"**, que soma com as outras (a conta continua fechando, RF-PRV-10). Orçamento estourado não muda nada (o ritmo já passou). Em "Só o que é certo" a linha não entra (é estimativa). Os meses seguintes (RF-MOT-16, RF-MOT-17) seguem a mesma regra: orçamento sem histórico conta inteiro; os outros, só o que passar do que a pessoa costuma gastar na categoria. | Teste (`MonthEndTest`): orçamento novo conta inteiro; quem costuma usar metade do orçamento não vira alarme; estourado não muda; a soma das linhas fecha. O laboratório (`ForecastLabTest`) não muda: os mundos não têm orçamento. | ✅ 1.6 |

**Resultado do laboratório** (900 casos: 9 mundos × 2 sementes × 10 meses × dias 5, 10, 15, 20 e 25; erro médio do resultado
do mês, na moeda; "cob." = em quantos casos a faixa de 80% conteve o real):

```
mundo       casos |  1º motor:  erro cob. largura | previsor:     erro cob. largura
STEADY        100 |    375.37  68.0   872.29 |    337.85  75.0  1021.17
PAYDAY        100 |    509.65  48.0  1068.52 |    353.74  74.0  1044.40
TREND         100 |    349.55  89.0  1277.84 |    306.67  88.0  1324.59
SHIFT         100 |    433.94  70.0  1133.58 |    398.65  79.0  1246.96
SEASONAL      100 |    418.57  72.0  1124.35 |    461.39  77.0  1407.52
WEEKLY        100 |    336.18  48.0   675.64 |    230.49  70.0   763.17
LUMPY         100 |   1448.94  70.0  3691.90 |   1378.86  84.0  5479.42
FREELANCER    100 |   2064.65  73.0  6514.44 |   2044.68  83.0  8102.10
SAVER         100 |    359.75  74.0  1030.99 |    348.98  90.0  1408.99
TODOS         900 |    699.62  68.0  1932.17 |    651.26  80.0  2422.03
```

**Mundo 10, `MONTHLY_SHOP`** (a compra do mês no mercado logo depois do pagamento; criado depois do ERR-037, porque os 9 mundos
sorteavam o dia de cada compra e não tinham categoria com dia certo): previsão do mês com erro 274,43 contra 638,87 da 1.5 (−57%),
faixa de 80% com 84% de acerto (1.5: 59%).

**Testado e descartado** (para ninguém repetir): somar a mediana dos erros passados ao centro (piorou em todos os mundos: era
ruído); modelos "nervosos" (média de 4 semanas, o mês esticado pela curva dos meses passados, o nível do mês misturado ao
histórico, que é o jeito da 1.5); o "pulso do mês" (aprender se um mês que começa caro continua caro: piorou em todos os
mundos); época do ano com um ano só de confirmação (alarmes falsos custavam mais do que ela rendia); nas categorias, comparar só com
o mesmo dia dos meses passados (menos dias para medir: piorou o caso do mercado).
**Limite conhecido**: num mês fora do padrão que nunca se repetiu (o primeiro dezembro caro), o motor da 1.5 reage mais
depressa; o novo ganha nos outros meses e no conjunto. Os mundos são inventados: a medida de verdade virá do uso.
Código: `domain/predict/` (`Series.kt`, `Models.kt`, `Season.kt`, `Ensemble.kt`, `Forecaster.kt`, `CategoryForecast.kt`, `InvestForecast.kt`). O motor da 1.5
(`Outlook.month`) continua no código como régua dos testes.

### 6.12c Auditoria da 1.5 — RF-AUD

| Código | Requisito | Situação |
|---|---|---|
| RF-AUD-01 | Backup com senha **nunca** sai aberto: se o cofre não responde, o backup falha e avisa (antes gravava sem proteção). | ✅ 1.5 |
| RF-AUD-02 | Backup lido com limite (64 MB) e conferido campo a campo (valores, datas, dias, contadores); arquivo estragado é recusado com mensagem clara, fora da linha principal. | ✅ 1.5 |
| RF-AUD-03 | Planilha (CSV) não executa fórmulas vindas de descrições (`=`, `+`, `-`, `@` ganham `'`). | ✅ 1.5 |
| RF-AUD-04 | Bloqueio: erro do sensor só libera em aparelho **sem** trava de tela; no Android 8–12 a tela fica protegida (`FLAG_SECURE`) com o bloqueio ligado. | ✅ 1.5 |
| RF-AUD-05 | Dinheiro: valores gigantes não "dão a volta" (`Money.centsOrNull`, teto de 13 algarismos) em frases, importação e JSON; parcelas nunca dividem por zero. | ✅ 1.5 |
| RF-AUD-06 | Banco: "Já paguei" duas vezes grava um pagamento só (transação); apagar categoria leva os remanejamentos. | ✅ 1.5 |
| RF-AUD-07 | Avisos: cada aviso abre a sua tela (`PendingIntent` com ação própria); figurinhas por tabela fixa. | ✅ 1.5 |

Testes: `Audit18Test`, `Audit18DataTest`. **Situação: todos os achados da auditoria estão corrigidos e com teste** (suíte inteira
passando); cada um está na biblioteca de erros (`docs/ERROS.md`, ERR-003..006, 011, 015..019) com a lei e a guarda.

### 6.13 Importação de extratos — RF-IMP (TELA-IMPORTAR, TELA-RELATORIO)

Detalhe completo em [`docs/IMPORTACAO.md`](IMPORTACAO.md).

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-IMP-01 | OFX (SGML e XML) | Identificador do banco (FITID) reconhece o que já veio; linhas de saldo e valor zero ficam de fora. | ✅ 1.3 |
| RF-IMP-02 | CSV | Separador, codificação e colunas descobertos sozinhos; cabeçalho depois do nome do banco; coluna C/D; entradas e saídas separadas. | ✅ 1.3 |
| RF-IMP-03 | Planilha XLSX e ".xls" HTML | Datas e números da planilha. ".xls" binário antigo explica como converter. | ✅ 1.3 |
| RF-IMP-04 | PDF | Pelo texto; sinais pelas marcas das movimentações (não de saldos e totais) ou pelas palavras; senha pedida e não guardada; aparelho sem leitor explica. | ✅ 1.3 |
| RF-IMP-05 | Escolher colunas | Quando não tem certeza, pergunta, com prévia. | ✅ 1.3 |
| RF-IMP-06 | Coluna de parcela | "Parcela 2/3" entra na descrição. | ✅ 1.3 |
| RF-IMP-07 | Valor em reais | Ignora valor em dólar, cotação, nome e final do cartão. | ✅ 1.3 |
| RF-IMP-08 | Datas sem ano | Ano da data completa mais recente do arquivo (DAD-08). | ✅ 1.3 |
| RF-IMP-09 | Conferência | Categoria sugerida; editar descrição/categoria; marcar/desmarcar; totais. | ✅ 1.3 |
| RF-IMP-10 | Já importada | Mesma chave (DAD-09) na mesma conta/cartão; no cartão, só na mesma fatura. Desmarcada. | ✅ 1.3 |
| RF-IMP-11 | Parece repetida | Mesmo valor, até 3 dias, lançada à mão ou vinda de outro extrato/formato; no cartão, também a **parcela** do Cryo na mesma fatura (o banco repete a data da compra em cada parcela). A mesma fatura sozinha não basta: duas compras de R$ 80 em dias diferentes são duas compras. Cada linha fica com uma parecida só, e cada lançamento do Cryo com uma linha só: primeiro a da mesma fatura, depois a de data mais perto, nunca a ordem do arquivo (ERR-062). Desmarcada. | ✅ 1.3 · regra afinada na 1.6 |
| RF-IMP-12 | Pagamento de fatura | Na conta: vira pagamento do cartão escolhido. No cartão: crédito "Pagamento recebido" pede a conta. Marcado sem o outro lado: aviso. | ✅ 1.3 |
| RF-IMP-13 | Fatura do cartão | Fatura sugerida (a da compra mais recente) ou pela data de cada compra; sinais virados sozinhos com aviso. | ✅ 1.3 |
| RF-IMP-14 | Desfazer | Desfaz a importação inteira, com o acerto do saldo que veio com ela (RF-IMP-24), numa transação só: sai tudo ou nada (2.0, auditoria do backup 4, ERR-093; `ImportFlowTest.importacaoEDesfazerGravamTudoOuNada`). | ✅ 1.3 (numa transação só: 2.0) |
| RF-IMP-15 | Saldo do extrato | Compara o saldo do arquivo com o do Cryo e explica a diferença. | ✅ 1.3 |
| RF-IMP-16 | Exemplos só no modo de teste | Reconhecidos por descrição **e** valor; recusados com os dados de verdade. | ✅ 1.3 |
| RF-IMP-17 | Limites | Arquivo de até 20 MB; planilha com proteção contra arquivo compactado gigante. | ✅ 1.3 |
| RF-IMP-18 | Relatório anônimo | Letras viram x, números viram 9, formato preservado; nome do arquivo e colunas também. | ✅ 1.3 |
| RF-IMP-19 | Tudo no celular | Nada sai do aparelho (PRI-01). | ✅ 1.3 |
| RF-IMP-20 | Bancos do Hanry | Formatos dos bancos que o Hanry usa testados com relatório anônimo. | 🔵 1.4 |
| RF-IMP-21 | **Extratos de outros países** | Nomes de coluna nas 10 línguas (Date/Amount, Fecha/Importe, Datum/Betrag, 日付/金額...); ordem da data (dia/mês, mês/dia como nos EUA, ano/mês/dia) descoberta pelo arquivo e, se não der, pelo país; símbolo da moeda do app e de outras; valores sem centavos (iene, won). | ✅ 1.4 |
| RF-IMP-23 | **Apagar uma importação inteira** (pedido do Hanry, 14/11/2026) | As movimentações de uma importação nascem com o mesmo destino e a mesma hora (`ImportBatches`, regra pura). A tela "Importações feitas" (TELA-IMPORTACOES, pela tela de importar) lista cada uma com o destino, quantos lançamentos trouxe, o período e o efeito no saldo, e apaga a importação inteira de uma vez, com confirmação e desfazer. Apagar tira só o que veio do arquivo: o que foi lançado à mão fica. | Teste: duas importações no mesmo destino viram dois grupos; apagar uma não mexe na outra nem no que foi lançado à mão; desfazer devolve tudo com os mesmos ids. | ✅ 1.5 |
| RF-IMP-24 | **Saldo igual ao do banco, sozinho** (pedido do Hanry, 15 e 16/11/2026) | O extrato só traz o que se mexeu no período; o que já estava na conta antes é o **saldo inicial** dela. O leitor de PDF lê o saldo do começo e o do fim do extrato ("Saldo inicial", "Saldo anterior", "Saldo final do período" e os nomes das outras línguas) e o rendimento somado por fora, nos três formatos em que o cabeçalho chega (rótulo e valor na mesma linha; um embaixo do outro; todos os rótulos e depois todos os valores — ERR-055). O leitor de OFX deduz o saldo do começo (saldo do dia menos tudo o que o arquivo lista) quando o dia do saldo está dentro do período listado. **Automático**: quando o arquivo diz quanto havia antes da primeira movimentação, a importação acerta o saldo inicial da conta para o Cryo partir do mesmo ponto que o banco (`BalanceCheck.autoShift`, regra pura: saldo do banco na véspera menos o do Cryo na véspera; não depende das linhas escolhidas) — sem criar lançamento, para o acerto não virar receita nem gasto. A tela final mostra as **etapas** como o banco (saldo antes, entradas, saídas, saldo no fim) ao lado do saldo do Cryo **no mesmo dia**, diz quanto foi acertado e deixa **desfazer o acerto** (PRI-09); desfazer a importação leva o acerto junto. O mesmo acerto acontece ao **reabrir** um extrato que já está inteiro no Cryo (toda linha "já importada" nesta conta): nada entra de novo, só o saldo de partida. Sobrou diferença (linha desmarcada; OFX com saldo de um dia depois do período)? O botão "Acertar o saldo" resolve com um toque, na tela final e na conferência. Se o que foi lido não fecha com os saldos do próprio extrato (`Statement.readGap`), o aviso é outro: conferir antes de acertar. Arquivo sem saldo (CSV, planilha): atalho para informar o saldo de agora na conta. **Tudo de uma vez** (2.0, auditoria do backup 4, ERR-093): o acerto é calculado antes de gravar, com os dados de antes, e entra na mesma transação dos lançamentos (`FinanceRepository.importTxs` com `shiftAccount` e `shift`); se algo falha no meio, nada fica e a tela diz isso. O que vem depois de gravar (aprender as respostas, no cofre do Android) nunca faz a tela dizer que não importou. | Teste: importar um PDF com "Saldo inicial" numa conta com outro saldo deixa o Cryo igual ao banco sem tocar em nada (`ImportFlowTest.pdfComSaldoInicialAcertaOSaldoSozinho`); reabrir em `ImportFlowTest.reabrirExtratoJaImportadoAcertaOSaldo`; a regra em `StatementImportTest.saldoDoBancoContraOCryoNoMesmoDia`; os formatos em `StatementImportTest.pdfComRotuloEValorEmLinhasSeparadas` e `StatementImportTest.ofxDeduzOSaldoDeAntesQuandoOSaldoEDoPeriodo`; tudo ou nada em `ImportFlowTest.importacaoEDesfazerGravamTudoOuNada` e `OwnTransferFlowTest.falhaAoAprenderNaoEscondeAImportacao`. | ✅ 1.5 (tudo de uma vez: 2.0) |
| RF-IMP-25 | **Arquivo sem movimentações** (LA6 e LA4 da 1.9) | Um extrato (CSV, planilha, OFX ou PDF) que só tem o cabeçalho, ou nenhum lançamento no período, recebe uma mensagem clara: o arquivo não tem movimentações (só o nome das colunas) e é preciso exportar de novo um período que tenha. Ele nunca abre "Escolher colunas" por isso, e "Escolher colunas" aberto à mão diz o mesmo. O arquivo de verdade nunca entra no repositório (ERR-010): o teste usa um inventado no mesmo formato. Como: sem o cabeçalho achado, contam só as linhas com duas colunas ou mais (o nome do banco e o período, de uma coluna só, podem ter datas); só saldos e valores zero também são "sem movimentações"; no PDF, só quando o saldo do começo é igual ao do fim (sem os dois saldos, ou com saldos diferentes, pode ser um PDF que o Cryo não leu direito: fica a mensagem de sempre). Critério: `StatementImportTest` e `ImportFlowTest.arquivoSemMovimentacoesExplicaOQueFazer` (ERR-082). | ✅ 1.9 |
| RF-IMP-26 | **O Identificador em "Escolher colunas"** (LA3 da 1.9) | A tela mostra a linha "Identificador (opcional)", com a coluna que o Cryo achou já escolhida e a opção "Nenhuma"; no "Começo do arquivo", a coluna ganha o rótulo, como Data, Descrição e Valor. A coluna escolhida vai para a importação (o identificador entra na chave de importação, `docs/IMPORTACAO.md`). Critério: `ImportFlowTest.identificadorAchadoVemEscolhidoEDaParaTirar` e `ImportFlowTest.identificadorEscolhidoPelaPessoaVaiParaAImportacao` (ERR-083). | ✅ 1.9 |
| RF-IMP-27 | **Transferência para outra conta da pessoa** (pedido do Hanry, LA15 da 1.9; o primeiro tijolo da UPIE, 2.0) | Na conferência, a linha que parece ir para (ou vir de) outra conta da pessoa ganha a pergunta **"Isso foi para a sua conta X?" [Sim, é minha] [Não]**. Sinais: o nome de uma conta ou banco que ela tem no Cryo na descrição, o nome do Perfil, um número de documento que ela já confirmou como seu (aprovado pelo Hanry: "o número de documento que estiver correlacionado ao usuário, quando isso constar nas movimentações") e a descrição que ela já confirmou. O documento e a descrição ficam só como HMAC (RF-SEG-02): o número nunca é guardado. Com "Sim", entra como **transferência** (RF-CON-05: sai de uma conta e entra na outra, sem contar como gasto nem como renda), nunca como receita (o mesmo dinheiro contaria duas vezes). Dá para marcar à mão qualquer linha como "transferência para outra conta minha", escolhendo a conta. Ao importar depois o extrato da outra conta, a mesma transferência (mesmo valor, data próxima) vem desmarcada como "já está no Cryo". Como: `importer/OwnTransfer.kt` (`OwnTransfers.mark`, regra pura), só no extrato de uma conta e só nas linhas comuns (sem repetida, sem pagamento de fatura, sem conta fixa certa). A descrição já confirmada entra sozinha (dá para mudar na folha da linha); o resto pergunta com um sinal forte (o documento confirmado; o nome do Perfil pelo primeiro e pelo último nome) ou com o nome de outra conta junto do primeiro nome do Perfil (com o Perfil sem nome, junto de uma palavra de transferência: Pix, TED, transferência, Überweisung, 振込...). O nome ou o documento em mais de 40% das linhas é o titular do extrato e não conta; o nome de conta vago ("Conta corrente"), a carteira de dinheiro e a conta arquivada também não. "Sim" sem conta no texto abre a folha da linha para escolher; o porquê aparece na folha (PRI-05). `ImportPlanner.toTx` faz a transferência (sai daqui para a outra conta, ou vem dela para cá; sem categoria). O outro lado que já estava no Cryo (entrada ou saída comum, mesmo valor, até 3 dias, a data mais perto: ERR-062) vira a transferência (`OwnTransfers.pairOthers` e `convert`, `FinanceRepository.importTxs(txs, changed)`), e o desfazer o devolve como era (`undoImport(ids, restore)`). No `EngineStore`, só HMAC: a descrição do banco (`ownAlias`/`learnOwn`, também o "Não") e os documentos dela, o CPF inteiro ou com parte escondida e o CNPJ (`isMyDocument`/`learnDocuments`). **Só a linha que vai entrar reserva o outro lado** (2.0, auditoria do backup 4, ERR-092): uma linha desmarcada nunca fica com o lançamento que já estava no Cryo; ele vai para a linha marcada de data mais perto, e a escolha se refaz a cada marcar e desmarcar (antes, a desmarcada o segurava e a marcada entrava como transferência nova: o dinheiro chegava duas vezes à outra conta). Critério: `OwnTransferTest` e `OwnTransferFlowTest` (imagens 149 e 150). | ✅ 1.9 (só a linha marcada reserva o outro lado: 2.0) |

Testes: `StatementImportTest`, `ImportFlowTest`, `ImportCountriesTest`.

### 6.14 Backup — RF-BKP (TELA-AJUSTES "Seus dados", TELA-BACKUP)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-BKP-01 | Salvar uma cópia | Arquivo `.json` com tudo, onde a pessoa escolher (DAD-10). Só diz "Backup salvo" depois de ler o arquivo de volta, inteiro e igual (2.0, ERR-107, `SafFiles.writeConfirmed`); senão, "Não foi possível salvar o arquivo", e o arquivo pela metade (vazio, ou só o começo do que foi gravado) sai. | ✅ 1.0 |
| RF-BKP-02 | Restaurar | Mostra o que tem no arquivo e pede confirmação; backups de todas as versões abrem. | ✅ 1.0 |
| RF-BKP-03 | Exportar para planilha | CSV com `;`. Como o backup à mão, só diz "Planilha exportada" depois de ler o arquivo de volta, inteiro e igual (2.0, ERR-107). | ✅ 1.0 |
| RF-BKP-04 | Apagar tudo | Confirmação "Apagar tudo?". | ✅ 1.0 |
| RF-BKP-05 | Backup automático em pasta | Substituir sempre ou guardar 5/10/30/todas as cópias. | ✅ 1.2 |
| RF-BKP-06 | Backup automático na nuvem | Um arquivo escolhido pelo seletor do Android (o app da nuvem envia). | ✅ 1.2 |
| RF-BKP-07 | Frequência | Diária, semanal ou mensal; "Fazer backup agora". | ✅ 1.2 |
| RF-BKP-08 | Não sobrescrever o que não é dele | Só substitui/apaga arquivos que este celular gravou; outro backup no lugar: mostra os dois e pergunta (e restaura dali). "Gravou" se prova pelo conteúdo, nunca pelo nome nem pela data (2.0, ERR-104 e ERR-106): guardando várias cópias, cada cópia antiga só sai se o conteúdo inteiro, lido na hora, ainda for exatamente o que este celular gravou (a impressão digital guardada quando ela foi gravada); as cópias gravadas antes da 2.0 não têm essa prova e ficam na pasta (a pessoa apaga à mão, se quiser). | ✅ 1.2 |
| RF-BKP-09 | Proteções | Pausa e avisa se outro aparelho mexeu no arquivo ou se muitas movimentações sumiram; não grava cópia igual. "Igual" é o que vai aberto no arquivo, sem a hora: os dados **e a arrumação das telas** (2.0, auditoria do backup 4, ERR-096, `BackupPolicy.backupHash`): mudar só a arrumação também faz gravar na próxima vez (`AutoBackupTest.mudarSoAArrumacaoTambemGrava`). | ✅ 1.2 (com a arrumação: 2.0) |
| RF-BKP-10 | Notificação de problema | Avisa quando um destino passa a falhar (sem repetir). | ✅ 1.2 |
| RF-BKP-11 | Modo de teste separado | Cópia do modo de teste leva `testMode` e não restaura por cima dos dados de verdade; o backup automático não roda no modo de teste. | ✅ 1.3 |
| RF-BKP-12 | Nunca sem uma cópia inteira, nunca por cima sem prova (auditorias dos backups 4, 6, 7 e 10 da 2.0, ERR-090, ERR-097, ERR-102, ERR-103, ERR-104 e ERR-106) | Nenhuma gravação que cai no meio (um erro, o app fechado, a gravação pela metade sem erro) deixa o lugar sem uma cópia inteira que dá para recuperar, e **nada é gravado por cima sem prova de que pode** (ERR-104, reauditoria do backup 10). A prova é sempre o conteúdo inteiro do arquivo, lido agora (os bytes iguais ou o SHA-256 do arquivo todo, `BackupPolicy.proofOf`): ele está vazio; é exatamente o que a pessoa viu ao conferir o lugar e decidir usá-lo; é exatamente um arquivo que este celular gravou ali (o último conferido ou uma tentativa que chegou ao fim); é o começo da gravação deste celular que parou no meio (a tentativa fica guardada neste celular, junto da cópia); ou é o mesmo conteúdo que ficou provado logo antes da última tentativa. Quem atualiza da 1.9 continua sem pergunta: o arquivo que a 1.9 gravou é reconhecido pela impressão digital inteira dos dados, sem a data. A data de dentro do arquivo nunca prova nada (serve só para ordenar): um arquivo diferente, mesmo com a mesma data, é um conflito. Leitura que não termina (a nuvem sem conexão, uma falha, um arquivo maior que um backup pode ser) nunca vale como "pode gravar": nada é gravado e a pessoa vê o motivo. Logo antes de gravar, o arquivo é lido de novo e precisa continuar igual ao que foi provado; se mudou, nada é gravado. Mesmo assim, o seletor de arquivos do Android não tem gravação condicional: entre essa última leitura e a gravação sobra uma janela de instantes, que o Cryo encurta e cobre com a cópia guardada, mas que nenhum texto descreve como proteção absoluta. **Na pasta** ("substituir sempre o mesmo arquivo"), o novo é gravado primeiro ao lado (`cryo-backup-<data>-new.json`) e lido de volta; só então o `cryo-backup.json` é substituído (e lido de volta), e o de ao lado sai. Nada é arrumado (as cópias antigas, as do lado) antes de o arquivo novo ser lido de volta inteiro, e do lado só sai o que tem prova, pelo conteúdo, de ser deste celular (vazio, um arquivo que ele gravou, o começo da tentativa dele), nunca o que outro celular deixou; as cópias antigas, do mesmo jeito, só saem com o conteúdo inteiro ainda igual ao que este celular gravou (ERR-106). Se a substituição cair no meio, o novo fica inteiro ao lado e o próximo backup arruma a pasta; se o `cryo-backup.json` estiver vazio ou danificado com um backup inteiro ao lado, Ajustes › Backup automático oferece restaurar o do lado, com a pessoa decidindo (imagem 176). Um backup trancado que não abre com a chave deste celular só é "de outra senha" com o envelope bem formado e outro sal ou outras voltas; cortado ou mexido, ele é danificado, e o do lado é oferecido do mesmo jeito; de outra senha, o do lado também é oferecido, com o aviso da senha e o botão "Substituir" (ERR-103). Bem formado não é conferido: sem a chave, ninguém conferiu o conteúdo (o GCM), então nenhum texto nem decisão dá o arquivo de outra senha como inteiro; o aviso diz que, sem a senha, não dá para conferir se ele está inteiro, e ele só é substituído pela escolha da pessoa, ligada ao conteúdo que ela viu (o seguimento do ERR-103, na reauditoria do backup 10). **Na nuvem** (o Cryo só tem acesso ao arquivo escolhido), antes de tocar no arquivo, os bytes dele (trancados, se o backup é trancado: nada é aberto) vão para uma cópia neste celular (`noBackupFilesDir/backup-recovery/`, fora do backup do Android, `BackupRecovery`), gravada por inteiro e conferida; sem conseguir ler ou guardar, nada é mudado. A cópia só sai quando o backup novo é lido de volta inteiro (uma gravação inteira já conferida é sucesso, nunca motivo para desfazê-la) ou quando a nuvem ainda tem exatamente os bytes dela; enquanto existe, sobrevive a reabrir o app e Ajustes › Backup automático a mostra ("Cópia guardada neste celular", mesmo sem a nuvem), para salvar em outro lugar (lida de volta antes de dizer que salvou), restaurar ou descartar (imagem 175). A cópia **nunca volta sozinha para a nuvem**: se a gravação falha, o Cryo não grava mais nada naquele arquivo (nem a cópia, nem o backup novo), a cópia fica no celular e o destino pausa até a pessoa decidir. "Conferir e decidir" (no cartão do destino) mostra o que está lá agora e só segue com a decisão dela, que vale só para o conteúdo que ela viu; "Fazer backup agora" não passa por cima da pausa nem de um conflito. A pausa só termina sozinha quando o arquivo volta a ter exatamente a cópia ou exatamente o backup que este celular terminou de gravar. "Descartar" espera a vez do backup e só apaga a cópia exata que a pessoa viu: se um backup a usou ou guardou outra no lugar enquanto a confirmação estava aberta, nada é apagado e a tela explica (ERR-102). Critério: `AutoBackupTest` e `BackupFlowTest` (os guardas do ERR-090, do ERR-097, do ERR-102, do ERR-103, do ERR-104 e do ERR-106). | ✅ 2.0 |

Testes: `AutoBackupTest`, `BackupFlowTest`, `RepositoryTest`.

### 6.15 Bloqueio e privacidade — RF-BLQ (TELA-BLOQUEIO)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-BLQ-01 | Bloquear com digital, rosto ou senha do celular | Ligável em Ajustes; exige trava no aparelho. **Ligar passa pelo desbloqueio uma vez** (a mesma pergunta de quando o app abre): a chave só liga se ele for aceito (1.5, ERR-039). | ✅ 1.0 · revisto 1.5 |
| RF-BLQ-02 | Quando bloqueia | **Toda vez que o app abre do zero** (tela criada sem estado salvo: inclusive quando a pessoa tira o app dos Recentes e abre de novo com o processo ainda vivo; 1.5, ERR-039) e quando o Android fechou o app e restaura a tela. Depois de sair do app, **a pessoa escolhe** (1.7, LA2, issue #6, ERR-070) em Ajustes › Privacidade e segurança › "Bloquear de novo": **Na hora** (toda saída do app pede o desbloqueio na volta, inclusive apagar a tela), **Depois de 1 minuto** (o padrão, como até a 1.6), **Depois de 5 minutos** ou **Depois de 15 minutos**. Girar a tela e as recriações do próprio app (modo de teste, língua) não pedem de novo; voltar de uma tela que o próprio Cryo abriu segue o RF-BLQ-08. | ✅ 1.3 · revisto 1.5 · 🟡 1.7 |
| RF-BLQ-03 | Nada do app à vista | Bloqueado, o app sai da tela (nem diálogos, menus ou folhas; nem Voltar ou teclado chegam a ele). | ✅ 1.3 |
| RF-BLQ-04 | Volta para onde estava | O estado é guardado e volta ao desbloquear. | ✅ 1.3 |
| RF-BLQ-05 | Recentes | Com o bloqueio ligado, a miniatura não guarda a tela (Android 13+). No Android 8 a 12 isso só existe protegendo a janela inteira, então ali, com o bloqueio ligado, prints e gravações já saem pretos sempre (o modo privacidade aparece ligado e travado, com a explicação). | ✅ 1.3 · 🟡 1.7 |
| RF-BLQ-06 | Não prender a pessoa fora | Sem trava no aparelho ou sem biometria, libera. | ✅ 1.0 |
| RF-BLQ-07 | **Modo privacidade** (1.7, LA2 e LA6, issues #6 e #7) | Com o bloqueio ligado, uma chave logo abaixo dele: "Modo privacidade — impedir prints e gravação de tela". Ligada, o Cryo protege a janela (`FLAG_SECURE`): prints, gravações e o compartilhamento de tela saem **pretos**, como nos apps de banco, e a miniatura em Recentes também. Começa **desligada** (o Hanry usa prints para a loja e para as issues). Desligar o bloqueio desliga a proteção (a chave some). Critério: `LockFlowTest` (a janela protegida com a chave, sem ela e sem o bloqueio). | 🟡 1.7 · revisto 🟡 1.8 (RF-BLQ-09) |
| RF-BLQ-08 | **Voltar do que o próprio Cryo abriu** (1.7) | Escolher um arquivo (importar, restaurar, backup), compartilhar, abrir o navegador (o modelo de voz, apoiar), a foto do perfil e a confirmação do próprio sistema não contam como sair do app por até **5 minutos**: sem isso, "Na hora" bloquearia no meio da importação e o arquivo escolhido se perderia. Depois de 5 minutos fora, vale a regra do RF-BLQ-02. Critério: `LockRulesTest`, `LockFlowTest`. | 🟡 1.7 |
| RF-BLQ-09 | **Modo privacidade sem depender do bloqueio** (pedido do Hanry, LA8 da 1.8) | A chave "Modo privacidade" fica sempre à vista em Privacidade e segurança, com ou sem o bloqueio: ligada, prints, gravações e o compartilhamento da tela saem pretos (`FLAG_SECURE`). No Android 12 ou anterior, com o bloqueio ligado, ela continua ligada e travada (RF-BLQ-05). Desligar o bloqueio não desliga o modo privacidade. Critério: `LockRulesTest`, `LockFlowTest`. | 🟡 1.8 |

Testes: `DevModeFlowTest` (bloqueio).

### 6.15a Proteção dos dados — RF-SEG (hash + criptografia)

Pedido do Hanry (07/11/2026): "segurança de dados (o que está sendo armazenado)... não quero nenhum dado sensível sendo
vazado". Decidido: **hash + criptografia**, só com o que o próprio Android já traz (sem biblioteca nova).

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-SEG-01 | **Cofre do aparelho**: as chaves do Cryo ficam no cofre do Android (Android Keystore), que não deixa a chave sair do aparelho (nem para o próprio app). Se o cofre falhar (aparelho com defeito), as funções que dependem dele avisam e não guardam nada sem proteção. | Revisão; teste com cofre falso. | ✅ 1.5 |
| RF-SEG-02 | **Motor sem rastro**: os resultados do motor ficam só na memória; o pouco que ele guarda (recorrências que a pessoa escondeu) vira **HMAC-SHA256** com a chave do cofre: um código que não revela a descrição e não dá para desfazer. | Bloco de segurança dos 500 testes: o que fica guardado não contém descrição, valor nem nome. | ✅ 1.5 |
| RF-SEG-03 | **Backup com senha** (opcional, em Backup automático e em "Salvar uma cópia agora"): **AES-256-GCM** com chave tirada da senha por **PBKDF2-HMAC-SHA256** (310 mil voltas, sal aleatório); só o começo do arquivo fica legível (app, versão, data), o resto é ilegível; arquivo adulterado é recusado. O Cryo reconhece o arquivo com senha pela chave `cipher` do envelope, nunca por uma palavra solta no começo do arquivo (uma conta chamada "cipher" não faz um backup aberto pedir senha, ERR-063). A senha nunca é guardada: para o backup automático, guarda-se a chave já derivada, trancada pelo cofre (RF-SEG-01). Sem a senha não há como abrir: o app avisa antes de ligar. | Testes: ida e volta, senha errada, arquivo adulterado, nada legível no arquivo, backups antigos (sem senha) continuam abrindo; backup aberto com a palavra "cipher" nos dados abre sem senha (`BackupEnvelopeTest`). | ✅ 1.5 |
| RF-SEG-04 | **Restaurar com senha**: Ajustes e apresentação (RF-BOA-06) pedem a senha quando o arquivo é protegido (neste aparelho, abre sozinho com a chave guardada); senha errada explica e deixa tentar de novo. No "backup encontrado" do backup automático, um arquivo de outra senha é explicado ("restaure por Ajustes") em vez de oferecido; se um backup inteiro ficou ao lado dele, esse é oferecido junto com o aviso (2.0, ERR-103). Um arquivo trancado cortado no meio ou mexido é "danificado", nunca "de outra senha" (`BackupCrypto.openWithKey`). E o de outra senha nunca é dado como inteiro: sem a chave, o conteúdo não foi conferido, e o aviso diz isso (2.0, o seguimento do ERR-103). | `EngineSecurityTest`, `AutoBackupTest`, `BackupFlowTest`, revisão. | ✅ 1.5 |
| RF-SEG-05 | **Tela de bloqueio do celular**: lembretes aparecem só como "Você tem uma conta para pagar" quando o celular está bloqueado (sem nome nem valor); o texto completo só com o celular desbloqueado. | Teste da notificação (versão pública sem dados). | ✅ 1.5 |
| RF-SEG-06 | **Área de transferência**: o relatório completo copiado no modo desenvolvedor é marcado como sensível (Android 13+ não mostra a prévia); o anônimo não tem dados. | Revisão. | ✅ 1.5 |
| RF-SEG-07 | **Nada em logs**: o app não escreve dados no registro do sistema (sem `Log`, `println` nem `printStackTrace`). | `PrdConformanceTest`. | ✅ 1.5 |
Código: `data/Vault.kt` (cofre), `data/BackupCrypto.kt` (backup com senha e `BackupProtection`), `data/EngineStore.kt`
(o que o motor guarda), `ui/screens/SecurityUi.kt`. Testes: `EngineSecurityTest`, `PrdConformanceTest`.

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-SEG-08 | **Banco de dados**: fica na área privada do app, protegida pela criptografia do próprio Android e fora do backup do Android (RNF-PRIV-03). Criptografia extra do banco inteiro (SQLCipher) avaliada e **deixada de fora** por enquanto: biblioteca nativa de vários MB que o F-Droid não compila do código-fonte, o que quebraria a compilação reproduzível (RNF-REP-01). | Decisão registrada (CLAUDE.md, seção 13). | ⛔ |
| RF-SEG-09 | **Rust**: avaliado a pedido do Hanry (07/11/2026). Não entra agora: o Kotlin já protege a memória, Rust não impede vazamento de dados, e código nativo aumentaria o APK (uma cópia por tipo de processador) e complicaria a compilação reproduzível. Faz sentido **no futuro**, se o Cryo ganhar versões para outros sistemas (computador, iPhone): o motor em Rust seria um só para todos. | Decisão registrada (CLAUDE.md, seção 13). | ⛔ |

### 6.16 Ajustes e categorias — RF-AJU (TELA-AJUSTES, TELA-CATEGORIAS, TELA-CATEGORIA-EDITAR)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-AJU-01 | Perfil | Nome (como quer ser chamado). | ✅ 1.0 |
| RF-AJU-02 | Aparência | Tema claro/escuro/do sistema; cores do papel de parede (Material You). | ✅ 1.0 |
| RF-AJU-03 | Privacidade | Bloqueio, esconder valores. | ✅ 1.0 |
| RF-AJU-04 | Lembretes | Ligar/desligar avisos de contas. | ✅ 1.0 |
| RF-AJU-05 | Registro rápido | Conta principal. | ✅ 1.0 |
| RF-AJU-06 | Categorias | Despesas e receitas: nome, ícone, cor, palavras-chave do registro rápido; arquivar. | ✅ 1.0 |
| RF-AJU-07 | Sobre | Versão, código-fonte, licença AGPL v3 ou posterior, aviso de garantia. | ✅ 1.0 · licença ✅ 1.4 |
| RF-AJU-08 | Modo desenvolvedor | 7 toques na versão (RF-DEV). | ✅ 1.3 |
| RF-AJU-09 | Idioma | Ajustes › Idioma: "Do celular" (padrão) ou uma das 10 línguas; muda na hora (RF-LNG-02). | ✅ 1.4 |
| RF-AJU-10 | Moeda | Ajustes › Moeda: lista de moedas; a do país do celular vem marcada (RF-MOE-02). | ✅ 1.4 |
| RF-AJU-12 | **Apoiar o Cryo** | Ajustes › Sobre › "Apoiar o Cryo" abre o Buy Me a Coffee no navegador (o app continua **sem permissão de internet**: quem abre a página é o navegador). Nada é cobrado, nada é pedido dentro do app e não há lembrete: a linha fica quieta no fim dos Ajustes. Também no fim dos READMEs (10 línguas) e no campo `Donate:` da receita do F-Droid. | Tocar abre o navegador; o APK continua sem `INTERNET`. | ✅ 1.5 · revisto 🟡 1.8 (RF-AJU-14) |
| RF-AJU-11 | Como usar o Cryo | Ajustes › Sobre › "Como usar o Cryo" abre o passeio animado (RF-TOUR-03). | ✅ 1.4 · revisto 🟡 1.8 (RF-GUI-08) |
| RF-AJU-13 | **Ajustes por tipo** (pedido do Hanry, LA13-1) | Um grupo por tipo, cada um num cartão com título, cada linha com ícone, título e uma frase curta: Perfil; Aparência; Idioma e moeda; Segurança e privacidade (bloqueio, esconder valores, proteger backups com senha); Avisos e sons; Lançamentos (conta principal numa folha, categorias); Voz (uma linha, RF-VOZ-16); Seus dados (backup automático, importar, salvar, restaurar, planilha; a explicação fechada com setinha); Apagar todos os dados (sozinho, em vermelho); Sobre. | Imagem (`ScreensTest`); os fluxos que passam pelos Ajustes continuam. | ✅ 1.6 |
| RF-AJU-14 | **Apoiar o Cryo, com duas opções** (pedido do Hanry, LA5 da 1.8) | Ajustes › Sobre › "Apoiar o Cryo" abre uma folha com **GitHub Sponsors** e **Buy Me a Coffee**; cada uma abre a página no navegador (o app continua sem permissão de internet, RNF-PRIV-01). Critério: `Settings18Test`. | 🟡 1.8 |
| RF-AJU-15 | **Mais ícones e categorias sugeridas** (pedido do Hanry, LA11 da 1.9; passou para a 2.0 em 04/12/2026; as prévias de 03/12/2026 aprovadas: "As três prévias aprovadas, pode usar") | **47 ícones novos** da mesma família dos de hoje (já no app: nenhuma biblioteca nova): os 46 da prévia 1 e o do Cashback da prévia 3 (a troca de moedas). Com os 37 de hoje, ficam em **10 grupos** na folha **"Escolher o ícone"** (DS-COMP-31), na ordem da prévia 1, cada grupo começando pelos ícones de hoje: **Casa** (prédio, móveis, limpeza, gás, TV), **Comida e bebida** (lanche, pizza, delivery, padaria, bar, sorvete e doces), **Transporte** (táxi e app, estacionamento, pedágio, moto, bicicleta, trem e metrô, oficina), **Saúde e cuidados** (farmácia, remédios, terapia, cabelo, bem-estar), **Família e bichos** (filhos, brinquedos, pais e avós), **Lazer** (música, streaming, esportes, praia e férias, hospedagem, shows e teatro, festas, apostas), **Compras** (roupas, eletrônicos, joias, entregas), **Trabalho e estudo** (livros, idiomas), **Dinheiro** (banco e impostos, seguros, tarifas e juros, cartão, igreja, cashback e câmbio) e **Outros** (coração). A folha abre pelo **"Trocar o ícone"** do cadastro da categoria (TELA-CATEGORIA-EDITAR), que mostra o ícone escolhido na cor dela; tocar num ícone escolhe e fecha a folha, e nada é guardado antes do "Salvar" do cadastro. **"Categorias sugeridas"** em Ajustes › Categorias, embaixo da lista de cada aba, **só as 15 da prévia 3** ("sem tirar nem pôr"): de gasto, Farmácia, Café e lanches, Delivery, Bares e baladas, Academia e esportes, Roupas e calçados, Filhos, Combustível, Estacionamento e pedágio, App de transporte e táxi, Seguros, Celular e internet; de entrada, Aluguel recebido, Cashback, Bônus e 13º salário. Cada uma com o ícone, o nome e o **+**: um toque põe a categoria (o nome, o ícone, a cor e as palavras-chave na língua do app), com "Desfazer". Ela entra **logo depois da categoria de sempre que ela acompanha**, achada pelo ícone (Café e lanches, Delivery e Bares e baladas depois da Alimentação; Combustível, App de transporte e táxi e Estacionamento e pedágio depois do Transporte; Celular e internet depois das Contas da casa; Farmácia e Academia e esportes depois da Saúde; Roupas e calçados depois das Compras; Filhos depois dos Pets; Seguros depois dos Impostos e taxas; Bônus e 13º salário depois do Salário; Cashback e Aluguel recebido depois dos Rendimentos); sem ela, logo antes de "Outros"; sem as duas, no fim. **A sugerida que a pessoa já tem não aparece**: uma categoria do mesmo tipo, mesmo arquivada, com o mesmo nome (sem acento nem maiúsculas) ou com o mesmo ícone; quando não sobra nenhuma, a seção some. Para quem já usa, **nada entra sozinho e nada muda nas categorias de hoje** (são dados da pessoa). **No empate, ganha a sugerida** (opção A, aprovada pelo Hanry em 04/12/2026): quando uma frase, uma fala ou uma linha de extrato acha a mesma palavra-chave numa categoria de hoje e numa sugerida que a pessoa pôs pelo + (o "uber" no Transporte e em "App de transporte e táxi"; a "cerveja" no Lazer e em "Bares e baladas"), fica a sugerida, reconhecida pelo ícone; as palavras-chave das categorias de hoje continuam onde estão, e entre duas categorias que não são sugeridas vale a ordem da lista, como antes. O que a pessoa já fez vem antes das palavras-chave: se ela já lançou "Uber" no Transporte, o Cryo segue o último lançamento dela até ela corrigir uma vez (o Cryo aprende, RF-MOT-12). **Quem instala agora** (e "Apagar todos os dados") já começa com as 15, cada uma ao lado da que ela acompanha, e as palavras-chave mais específicas **passam** da categoria de sempre para a nova (farmácia sai da Saúde, uber do Transporte, internet das Contas da casa, cashback dos Rendimentos...): nenhuma palavra das 15 fica em outra categoria do mesmo tipo, nas 14 línguas, e o almoço do passeio continua na Alimentação (RF-TOUR-04). O orçamento pela renda (RF-ORC-07) põe nas necessidades, pelo ícone, também os novos que são de necessidade (prédio, gás, limpeza, táxi e app, estacionamento, pedágio, moto, bicicleta, trem e metrô, oficina, farmácia, remédios, terapia, filhos, pais e avós, livros, idiomas, banco e impostos, seguros, tarifas e juros, cartão). | `CategoryIconsTest`: cada ícone uma vez e num grupo só, com o nome nas 14 línguas; as 15 sugeridas com o nome e as palavras-chave nas 14 línguas, nenhuma palavra delas em outra categoria do mesmo tipo; a ordem de quem instala; onde a sugerida entra; a que a pessoa já tem não aparece; os ícones novos de necessidade no orçamento pela renda. `CategoryPickerFlowTest`: a folha, com nada guardado antes do "Salvar" do cadastro (imagem 166); as sugeridas com o + e o desfazer, no lugar certo, nas duas abas (167); quem instala agora não vê a seção; dois toques seguidos no + põem a categoria uma vez só. `CategoryIconsTest`.`aSugeridaGanhaOEmpate`: o empate na frase e na importação, nos dois lugares da lista, com a palavra que veio de outra categoria que não a que ela acompanha; o aprendido continua vindo antes; sem a sugerida, nada muda. | ✅ 2.0 |
| RF-AJU-16 | **Um emoji como ícone** (pedido do Hanry, LA11 da 1.9; passou para a 2.0 em 04/12/2026; o filtro escolhido: "Filtro B, com detalhes") | **"Usar um emoji"**, no alto da folha dos ícones: um toque abre o campo ("Um emoji do seu teclado"); o Cryo fica com **o último emoji digitado** (um só) e mostra a **prévia** na cor da categoria; **"Usar este emoji"** escolhe. O desenho é o emoji do próprio celular (a fonte de emoji do Android) **no filtro B** (prévia 2): as partes escuras ficam com a cor inteira e as claras mais transparentes (transparência = 1 − 0,62 × a claridade), recortado rente e pintado na cor do ícone, **do tamanho e do peso dos outros ícones** (DS-COMP-30), em todo lugar onde aparece o ícone da categoria (o Extrato, o lançamento, os orçamentos, as análises, a voz, a importação). Fica guardado no próprio ícone da categoria ("emoji:" e o emoji, DAD-19), **sem mudar o banco nem o backup**; as versões antigas mostram o ícone padrão (os três pontinhos) e abrem o backup normalmente. Um emoji que o celular não sabe desenhar fica com o ícone padrão. **Só emoji de verdade** (2.0, auditoria do backup 4, ERR-094): um pictograma do Unicode (com o seletor e o tom de pele), uma bandeira, uma bandeira com etiquetas, uma tecla ou vários deles ligados pelo juntador (`EmojiIcon.isSingleEmoji`, com a tabela dos pictogramas do Unicode, que já guarda o espaço dos emojis futuros); letra, número, ponto ou ideograma não vira ícone, o campo diz "Isso não é um emoji" e o botão fica apagado. | `EmojiIconTest`: guardar e ler, só emoji de verdade (`EmojiIconTest.soAceitaEmoji`), a tabela igual à do Java, o último emoji digitado, o filtro B. `CategoryPickerFlowTest`: a folha com o emoji e a prévia (imagem 168), a folha que já começa com o emoji da categoria, o Extrato com o emoji ao lado dos ícones do Cryo (169), o backup que leva o emoji. | ✅ 2.0 |

### 6.17 Primeiro uso — RF-BOA (TELA-BOAS-VINDAS)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-BOA-01 | Boas-vindas | O que o Cryo faz e que os dados ficam no celular. Na 1.4, a primeira tela mostra a marca (com uma animação curta), o slogan, a língua e a moeda; o que o Cryo faz fica no passeio (RF-TOUR). | ✅ 1.0 · ✅ 1.4 |
| RF-BOA-02 | Nome | Opcional. | ✅ 1.0 |
| RF-BOA-03 | Conta principal | Nome e saldo de hoje (pode ser negativo). | ✅ 1.0 |
| RF-BOA-04 | Dinheiro vivo e cartão | Opcionais. | ✅ 1.0 |
| RF-BOA-05 | Notificações | Pedir permissão (Android 13+). | ✅ 1.0 |
| RF-BOA-06 | Restaurar no primeiro uso | Na primeira tela da apresentação, "Já uso o Cryo: restaurar um backup" abre o arquivo, mostra o que tem nele e restaura, pulando o resto da apresentação. | ✅ 1.4 |
| RF-BOA-07 | Língua e moeda no primeiro uso | A apresentação mostra a língua e a moeda escolhidas pelo celular e deixa trocar ali mesmo (RF-LNG-02, RF-MOE-02). | ✅ 1.4 |
| RF-BOA-08 | Ordem da apresentação | Boas-vindas (nome, língua, moeda, restaurar) › passeio (RF-TOUR-02) › conta principal › cartão › tudo pronto. A barra de progresso no topo anda com suavidade (DS-MOV-09). | ✅ 1.4 |

### 6.17a Como usar o Cryo — RF-TOUR (TELA-TOUR, TELA-BOAS-VINDAS)

Pedido do Hanry (05/11/2026): uma explicação animada de como usar o app, para quem nunca ouviu falar do Cryo.

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-TOUR-01 | **Passeio animado** | 5 páginas, uma ideia por página, cada uma com título, texto curto e uma animação que mostra a função funcionando: (1) registrar por frase (a frase é digitada e vira um lançamento); (2) previsão do mês (a linha se desenha até o fim do mês); (3) cartões e parcelas (uma compra em 10x se espalha pelas faturas); (4) contas fixas, orçamentos e metas (o lembrete toca, a barra e a meta enchem); (5) privacidade (sem internet, só no celular, bloqueio). | ✅ 1.4 |
| RF-TOUR-02 | No primeiro uso | Depois das boas-vindas (já na língua e na moeda escolhidas) e antes do cadastro da conta. "Pular" vai direto ao cadastro. Quem restaura um backup não passa pelo passeio. | ✅ 1.4 |
| RF-TOUR-03 | De novo quando quiser | Ajustes › Sobre › "Como usar o Cryo" abre o passeio (TELA-TOUR); na última página, "Entendi" volta aos Ajustes. | ✅ 1.4 · revisto 🟡 1.8 (RF-GUI-08) |
| RF-TOUR-04 | Na língua e na moeda da pessoa | Frases, nomes e valores na língua e na moeda do app, em valores típicos de cada moeda (um almoço: R$ 32,50 · $12.50 · 12,50 € · ¥1,200 · ₩12,000 · ₹250). As frases de exemplo são entendidas pelo registro rápido daquela língua (conferido em teste). | ✅ 1.4 |
| RF-TOUR-05 | Navegar | Deslizar para os lados ou tocar em "Próximo"; pontos mostram a página (o leitor de tela lê "Página 2 de 5"); o Voltar do celular volta uma página (na primeira, volta às boas-vindas ou aos Ajustes). | ✅ 1.4 |
| RF-TOUR-06 | Animação que termina | Cada animação dura até cerca de 3 s, começa quando a página aparece, recomeça ao voltar a ela e para no quadro final: nada fica rodando sem parar. Com "Remover animações" do Android, aparece direto o quadro final (ACS-08). A ilustração é decorativa para o leitor de tela: o título e o texto dizem tudo. | ✅ 1.4 |


### 6.18 Modo desenvolvedor e modo de teste — RF-DEV (TELA-DEV, TELA-RELATORIO)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-DEV-01 | Ligar | 7 toques na versão; contagem regressiva a partir do 3º. | ✅ 1.3 |
| RF-DEV-02 | Modo de teste | Banco `cryo-teste.db` e ajustes separados, com 4 meses de exemplo; faixa "Modo de teste" em todas as telas. | ✅ 1.3 |
| RF-DEV-03 | Dados de verdade intocados | Lembretes e backup sempre nos dados de verdade; aviso de conta/dívida sai do modo de teste. | ✅ 1.3 |
| RF-DEV-04 | Arquivos de exemplo | Todos os formatos; salvar numa pasta; abrir direto na importação. | ✅ 1.3 |
| RF-DEV-05 | Relatório da leitura | Completo e anônimo; copiar e compartilhar o completo pedem confirmação. | ✅ 1.3 |
| RF-DEV-06 | **Relatório completo mesmo quando a leitura falha** (LA5 da 1.9) | Quando a leitura falha ou pede as colunas, o relatório leva o começo do arquivo já anonimizado (o formato, a codificação, quantas linhas, os nomes das colunas e a forma de cada linha, com os números e as letras trocados, como quando a leitura dá certo); o botão do relatório também aparece em "Escolher colunas" e na mensagem de erro (com o modo desenvolvedor ligado). Como: `StatementReader.preview` monta o `FilePreview` (as primeiras 60 linhas, cada uma com até 200 caracteres; no PDF, o texto das páginas; no OFX, uma etiqueta por linha; na planilha, as células separadas por " \| "), só com o modo desenvolvedor e fora da linha principal; o relatório anônimo passa tudo pela mesma troca de letras e números, mantendo os nomes comuns de colunas, os meses e as etiquetas do OFX (nunca um mês que também é nome de gente). Critério: `StatementImportTest.relatorioLevaOComecoDoArquivo` e `ImportFlowTest.relatorioDaLeituraQueNaoDeuCertoLevaOComecoDoArquivo` (ERR-084). | ✅ 1.9 |

### 6.19a Línguas — RF-LNG

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-LNG-01 | **10 línguas** | Português do Brasil (base), inglês, espanhol, coreano, italiano, alemão, hindi, mandarim (chinês simplificado), japonês e francês. | ✅ 1.4 |
| RF-LNG-02 | Qual língua | Segue a língua do celular; se ela não for uma das 10, inglês. Ajustes › Idioma troca na hora, sem fechar o app. No Android 13+, também pela tela de idioma do app do sistema. | ✅ 1.4 |
| RF-LNG-03 | Nenhum texto no código | Todo texto que aparece na tela, em notificações e em mensagens está em `res/values*/strings.xml` (base em `values/`, pt-BR). | ✅ 1.4 |
| RF-LNG-04 | Tradução completa | Toda chave existe nas 10 línguas, com os mesmos marcadores (`%1$s`...) e plurais pelas regras de cada língua. | ✅ 1.4 |
| RF-LNG-05 | Datas do país | Nomes de dias e meses e a ordem da data no jeito da língua e do país (5 de outubro · October 5 · 10月5日...). | ✅ 1.4 |
| RF-LNG-06 | Categorias na língua de quem instala | As categorias padrão (nomes e palavras-chave do registro rápido) são criadas na língua do app na primeira vez; as de quem já usa não mudam. | ✅ 1.4 |
| RF-LNG-07 | Loja nas 10 línguas | Título, descrições e novidades do F-Droid (`fastlane/metadata/android/<língua>/`). | ✅ 1.4 |
| RF-LNG-08 | Revisão por quem fala | Cada tradução revista por alguém que fala a língua (comunidade, por issue). | 🔵 contínuo |
| RF-LNG-09 | **Página do GitHub nas 10 línguas** | `README.md` em **inglês** (a página principal do repositório), com uma linha de línguas no topo levando às outras 9: `docs/readme/README.<língua>.md` (pt-BR, es, fr, de, it, ja, ko, zh-CN, hi). Todas com as mesmas seções e as imagens das telas na própria língua (RF-LNG-10). Os documentos de trabalho (PRD, CLAUDE.md, VISUAL.md, IMPORTACAO.md) continuam em português, e o README avisa isso. As notas de cada Release no GitHub saem em inglês e em português (PRC-05). Pedido do Hanry (05/11/2026). **Tudo o que aparece na página inicial é em inglês** (06/11/2026): `CHANGELOG.md` em inglês, com a cópia em português em `docs/CHANGELOG.pt-BR.md` (as duas com a seção da versão, conferido), e as mensagens de commit (PRC-02). | ✅ 1.4 |
| RF-LNG-10 | Imagens das telas em cada língua | `fastlane/metadata/android/<língua>/images/phoneScreenshots/` nas 10 línguas, com o visual da versão, geradas por `StoreAssetsTest` (`-PstoreAssets=true`) com os dados de exemplo na língua e na moeda de cada país. Servem à loja (F-Droid) e ao README da língua. | ✅ 1.4 |
| RF-LNG-11 | **Russo, ucraniano, árabe e hebraico** (pedido do Hanry, 17/11/2026) | 14 línguas. Todos os textos (`values-ru`, `values-uk`, `values-ar`, `values-iw`: o Android chama o hebraico de "iw" nas pastas, e o Cryo entende "iw" e "he" como a mesma língua), com os plurais de cada uma (russo e ucraniano: one/few/many/other; árabe: zero/one/two/few/many/other; hebraico: one/two/other). **Árabe e hebraico da direita para a esquerda**: telas espelhadas, os deslizes das telas ao contrário (DS-MOV), os desenhos próprios conferidos. **Árabe com os algarismos 0–9** (os dos extratos e do teclado), também dentro dos textos (ERR-058). Registro por frase nas 4 (RF-REG-09: os casos do russo e do ucraniano pelas palavras-chave em radical, o artigo e as preposições grudados no começo da palavra no árabe e no hebraico, as vogais escritas ignoradas), números e moedas falados, colunas e meses dos extratos, arquivos em windows-1251, KOI8-R/U, windows-1256 e windows-1255 e as marcas invisíveis de direção em volta dos valores (RF-IMP-21). Moedas novas (RF-MOE-07). Loja, READMEs e imagens das telas nas 14 línguas (RF-LNG-07, 09, 10). | `PhraseLanguagesTest`, `I18nTest`, `ImportCountriesTest`, `TourTest` (as frases do passeio), `LanguageScreensTest`, `PrdConformanceTest` (as 14 completas, com os mesmos marcadores). | ✅ 1.6 |
| RF-LNG-12 | **A língua e a moeda trocam tudo na hora** (LA1 da 1.9) | Depois de trocar a língua ou a moeda, nenhum texto fica na língua ou na moeda de antes: as telas, os avisos, o widget e os textos que o motor calcula (as percepções e a central de avisos), que antes ficavam na língua e na moeda de antes até mudar um dado (o motor guardava o último resultado sem conferir a língua e a moeda, ERR-074). Vale pelas três portas: a folha de Ajustes › Idioma; a língua do celular mudando com o Cryo aberto, para quem segue o celular (as regras mudam antes de a tela ser refeita, nada sai misturado); e, no Android 13 ou mais novo, a página de idioma do Android (Apps › Cryo › Idioma): vale a última escolha da pessoa, no Cryo ou no Android, e "Padrão do sistema" volta a seguir o celular; na primeira abertura depois da atualização nada muda sozinho (ERR-075). Os nomes dos canais de aviso nos Ajustes do Android, o widget e a notificação do modo compras acompanham na hora (ERR-076). Critério: `LocaleFollowTest` (as 14 línguas pela folha de verdade, no app de verdade, com o widget mandado refazer a cada troca e desenhado na língua nova; com o bloqueio "Na hora", que não pede o desbloqueio na troca; no modo de teste; o celular; a página do Android) e `ChangeNowTest`. | ✅ 1.9 |

### 6.19b Moeda — RF-MOE

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-MOE-01 | **Uma moeda para o app todo** | Todos os valores na moeda escolhida (decisão em ESC-04). | ✅ 1.4 |
| RF-MOE-02 | Qual moeda | Padrão: a do país do celular (en-US → dólar, en-GB → libra, es-MX → peso mexicano, es-ES → euro, ko → won, hi → rúpia, zh → yuan, ja → iene...); se o país não tiver uma moeda da lista, a do país principal da língua. Ajustes › Moeda troca. | ✅ 1.4 |
| RF-MOE-03 | Trocar não converte | Trocar a moeda muda só o símbolo e o formato: os números continuam os mesmos (sem internet não há cotação). Um aviso explica isso antes de trocar. | ✅ 1.4 |
| RF-MOE-04 | Formato do país | Símbolo, posição do símbolo, separadores e casas decimais pela língua e pela moeda (R$ 1.234,56 · $1,234.56 · 1.234,56 € · ¥1,235 · ₩1,235 · ₹1,234.56). Iene, won e outras sem centavos aparecem sem casas. | ✅ 1.4 |
| RF-MOE-05 | Digitar valor | O campo estilo caixa eletrônico respeita as casas da moeda (no iene, cada dígito é 1 iene). | ✅ 1.4 |
| RF-MOE-06 | Valores resumidos | Nos gráficos, no jeito de cada língua: R$ 1,2 mil · $1.2K · 1,2 Tsd. € · ¥1.2万 · ₹1.2 लाख. | ✅ 1.4 |
| RF-MOE-07 | Lista de moedas | Real, dólar americano, euro, libra, dólar canadense, dólar australiano, peso mexicano, peso argentino, peso chileno, peso colombiano, sol peruano, peso uruguaio, franco suíço, won, rúpia indiana, yuan, iene, novo dólar taiwanês, dólar de Hong Kong, dólar de Singapura; desde a 1.6 (RF-LNG-11), rublo, grívnia, shekel, rial saudita, dirham dos Emirados e libra egípcia. | ✅ 1.4 · ✅ 1.6 |

### 6.19 Notificações — RF-NOT

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-NOT-01 | Contas e parcelas | Diário ~9h; toque abre a tela certa nos dados de verdade. | ✅ 1.0 |
| RF-NOT-02 | Problema no backup | RF-BKP-10. | ✅ 1.2 |
| RF-NOT-03 | Pouca informação | A notificação mostra só o nome e o valor da conta ou parcela, nunca saldos; agendar lembretes nunca impede o app de abrir. | ✅ 1.0 |
| RF-NOT-04 | Notificações especiais e sons | Detalhado na seção 6.19c (RF-AVI, RF-SOM, RF-MOM, RF-ILU). | ✅ 1.5 |

### 6.19c Avisos, sons, momentos e alcance — 1.5

Pedido do Hanry (09/11/2026): "sons, notificações, alertas de passando do limite (orçamento), notificações push animadas do tipo
Duolingo onde a cada situação ele manda um alerta diferente"; e "usar uma técnica adotada pela One UI, colocar o botão de voz em
baixo, alcançável pelos dedos... deixar tudo mais acessível e cômodo". Protótipos para aprovação em `Proposal17Test` (imagens
63–68, quadros com `-PtourGif=true`) e o kit de sons para ouvir.

**Decisões do Hanry (09/11/2026):** barra com o botão de voz aprovada; tom **Amigo**; sons aprovados; "remodele o banco de
dados para ter dinamismo" e pode haver um **painel geral de gastos** (RF-ORC-04/06); **sem mascote**; lembrete do dia **ligado,
mas o app pergunta antes o horário** (RF-AVI-11); **nenhum emoji de teclado** no app: imagens próprias, bonitas e no estilo do
Cryo (RF-ILU); estudar a fundo as notificações animadas e "ao vivo" e aplicar o que der (RF-AVI-09/10).

**O que o Duolingo faz bem, e como fica no Cryo:** (1) cada situação tem um aviso diferente e com personalidade, nunca o mesmo
texto; (2) o aviso chega na hora certa (perto do que importa, não ao acaso); (3) dá para resolver na própria notificação; (4)
sequências e conquistas viram comemoração. **O que o Cryo não copia:** culpa e insistência. Dinheiro já é assunto sensível: o
tom é de amigo que ajuda, nunca de cobrança, e o app avisa pouco (regras anti-chatice abaixo). **"Push" sem internet:** o Cryo
não tem servidor; todo aviso é montado e agendado no próprio celular (WorkManager), com os dados que só existem ali.

**Avisos inteligentes — RF-AVI**

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-AVI-01 | **Um aviso para cada situação**, todos calculados no aparelho: orçamento em 80% e passou do limite (RF-ORC-04/05); **ritmo** ("no ritmo atual, Transporte passa do limite por volta do dia 24"); **fatura fecha amanhã** ("compras a partir de amanhã só vencem no mês seguinte: bom dia para a compra grande"); conta vence e venceu (RF-NOT-01, com texto novo); **dia de salário** (recorrência do motor: "hoje costuma cair o salário; já entrou?"); **salário atrasado**; **assinatura mais cara** e **cobrança repetida** (RF-MOT); **gasto fora do padrão**; **saldo vai ficar negativo** (projeção do motor); **meta quase lá** e concluída; **última parcela** de uma compra; **resumo da semana** (domingo à noite) e **fechamento do mês** (dia 1); **nota de saúde** que subiu; **lembrete do dia** se nada foi anotado (com "dia sem gastos"). | Um teste por situação (quando dispara e quando não). | ✅ 1.5 |
| RF-AVI-02 | **Vários textos por situação** (3 no tom Amigo, em cada língua), sorteados sem repetir o último; **tom** em Ajustes: **Amigo** (padrão, escolha do Hanry: "Ainda é dia 18. Segurando o delivery até sexta, você fecha o mês no azul") ou Discreto ("Alimentação: 80% do limite"). Sem emoji (RF-ILU): a imagem do aviso é uma ilustração própria. Nunca culpa, nunca ironia com dinheiro. | Textos nas 10 línguas; `PrdConformanceTest` (chaves, marcadores, nenhum emoji). | ✅ 1.5 |
| RF-AVI-03 | **Resolver na notificação**: "Já paguei" (marca a conta como paga), "Lembrar amanhã", "Dia sem gastos ✓", "Registrar salário" (com o valor de sempre) e "Anotar" (abre a voz). Ações que mudam dados pedem desbloqueio quando o bloqueio está ligado. | `AlertActionsTest` (Já paguei uma vez só, Dia sem gastos, Registrar salário, dispensar; "Já paguei" pede o desbloqueio e "Lembrar amanhã" não). | ✅ 1.5 |
| RF-AVI-04 | **Regras anti-chatice**: no máximo **1 aviso comum por dia** (contas e dívidas não contam), escolhido pela importância (RF-MOT-11); os avisos só chegam em **dois horários**: de manhã (~9h: contas e o aviso comum do dia) e no horário do lembrete do dia (o lembrete ou o resumo de domingo); por isso não há "horário silencioso" separado (decisão da construção: dois horários fixos já deixam a madrugada livre); o mesmo tipo no máximo 1 vez por semana (orçamento: 1 vez por faixa por mês); tipo dispensado 3 vezes seguidas passa a esperar o dobro; nos primeiros dias de uso (sem movimentações de 7 dias atrás), só as contas. | `AlertPlannerTest` (regras com dados inventados e um relógio fixo). | ✅ 1.5 |
| RF-AVI-05 | **Privacidade**: na tela de bloqueio só "Cryo · 3 avisos novos / Desbloqueie para ver", sem nome nem valor (RF-SEG-05); nada sai do celular; nada novo guardado além de quando cada tipo foi mostrado e dos dias sem gastos confirmados (estes entram no backup). | `AlertActionsTest` (a versão da tela de bloqueio não tem nome nem valor). | ✅ 1.5 |
| RF-AVI-06 | **Canais do Android**: Contas e dívidas, Orçamento, Dia a dia, Conquistas, Resumos, Lembrete do dia e Compras ao vivo, cada um com o seu som (RF-SOM) e importância; a pessoa pode mudar cada canal nos ajustes do próprio Android. O canal antigo de lembretes (1.0) é trocado pelos novos. | Revisão. | ✅ 1.5 |
| RF-AVI-07 | **Gráfico no aviso**: o resumo da semana traz o gráfico desenhado no aparelho com os dados da pessoa (barras dos 7 dias e a linha do normal), como imagem grande (estilo "BigPicture"). Fica parado: o Android não anima esse estilo (RF-AVI-09). O fechamento do mês vem com a figurinha animada (calendário com estrela), como os outros avisos. | `AlertPlannerTest` (os 7 dias do resumo de domingo). | ✅ 1.5 |
| RF-AVI-09 | **Aviso animado** (estudo de 09/11/2026 no código do Android): o SystemUI só dá "play" sozinho em imagem animada dentro de uma notificação **no estilo de conversa** (`MessagingStyle`, como uma mensagem com foto), quando a cortina está aberta ou o aviso aparece por cima da tela, e para quando fecha (não gasta bateria); na imagem grande (`BigPictureStyle`) ele carrega a animação mas não dá "play". Por isso os avisos com momento (meta, sequência, limite, fatura, salário, fechamento do mês...) vêm como **uma mensagem do Cryo com uma figurinha animada** (WebP animado da ilustração da situação, RF-ILU), servida ao sistema por um `FileProvider` do próprio app (o Android dá a permissão de leitura sozinho). Android 8–11 e celulares que não animarem mostram a figurinha parada, já bonita no primeiro quadro. Não usamos `RemoteViews` com `ViewFlipper` (o Google desaconselha e cada fabricante desenha diferente). | `AlertActionsTest` (a notificação usa `MessagingStyle` com a imagem `image/webp` e o endereço do `FileProvider`). Falta a conferência no A55 (o que a Samsung faz com a animação). | 🟡 1.5 |
| RF-AVI-10 | **Ao vivo: modo compras** (Live Update do Android 16 e "Now Bar" da One UI 8): o Google só deixa "ao vivo" o que a pessoa começou, que está acontecendo agora e tem fim (navegação, corrida, entrega); avisos, lembretes e propaganda **não podem**. O uso que cabe no Cryo: **"Vou às compras: até R$ 300"**. Enquanto a sessão dura, uma notificação fixa mostra a barra do que já foi gasto (verde até 80%, âmbar, vermelho; marcas em 80% e 100%), o carrinho andando na barra, e o quanto falta no chip da barra de status e na Now Bar; botões "Anotar" (abre a voz) e "Encerrar". Termina ao tocar em "Encerrar", à meia-noite ou depois de 6 h. No Android 16+: `ProgressStyle` com pedido de promoção (`setRequestPromotedOngoing`, permissão `POST_PROMOTED_NOTIFICATIONS`, que não pede nada à pessoa); antes disso: notificação fixa com barra de progresso. | `MomentsTest` (soma só o que veio depois, termina à meia-noite ou em 6 h); imagens 78 e 79. Falta a conferência no A55 (Now Bar da One UI 8). | 🟡 1.5 |
| RF-AVI-11 | **Lembrete do dia**: ligado, mas o Cryo **pergunta antes** o horário ("Quando eu te lembro de anotar?": 12h, 18h, 20h30, 22h ou outro), uma vez, depois da apresentação ou na primeira abertura depois de atualizar; dá para mudar ou desligar em Ajustes › Avisos. Só avisa se nada foi anotado no dia, com "Dia sem gastos" e "Anotar". | `AlertPlannerTest` (o lembrete só sem nada anotado; com a sequência; desligar; o horário novo é guardado); imagem 73. | ✅ 1.5 |
| RF-AVI-12 | **A folha do horário do lembrete** (LA7 e LA12 da 1.9) | Uma folha só: **o relógio já aberto** (hora e minuto livres), as sugestões (12h, 18h, 20h30 e 22h) **só mexem no relógio**, e nada é salvo antes do **"Salvar"**; "Não lembrar" continua embaixo. Vale na primeira abertura e em Ajustes › Avisos e sons. Antes, tocar numa sugestão já salvava e fechava a folha ("vai direto"). O relógio segue o jeito de ler as horas da língua (de 0 a 23 ou com o "da manhã/da tarde", como o resto do app). Como: `ReminderTimeSheet` (`ui/screens/AlertScreens.kt`) com o `TimePicker` do Material dentro da folha, rolável em telas baixas; as sugestões mudam a hora e o minuto do relógio; "Salvar" e "Não quero lembrete" chamam o `onChoose` (a primeira abertura só marca a pergunta como respondida nesses dois); `uses24Hour` lê o modelo do horário da língua (a marca de manhã e tarde), não as letras A e P do texto (ERR-086). Critério: `ReminderSheetTest` (ERR-085 e ERR-086). | ✅ 1.9 |
| RF-AVI-08 | **Ajustes › Avisos e sons** (TELA-AVISOS): o tom (Amigo ou Discreto), o horário do lembrete do dia (ou desligado), cada tipo de aviso com liga/desliga e **"Ver exemplo"** (mostra a notificação de verdade, com dados de mentira, na hora), os sons e a nota dos dois horários (RF-AVI-04). Contas e dívidas continuam no mesmo interruptor da 1.0. | Imagem; teste dos exemplos (um por tipo, nada guardado como mostrado). | ✅ 1.5 |

**Sons — RF-SOM**

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-SOM-01 | **Kit de sons próprio**, timbre de "cristal de gelo" (a marca): salvar (um "tim"), entrou dinheiro (duas notas subindo), atenção 80% (duas notas descendo), limite estourado (gelo trincando + nota grave), conquista (arpejo de cristal), sequência (três notas rápidas), notificação (sininho), voz começou/terminou (bip que sobe/desce). Todos **sintetizados do zero** por um script no repositório (nada gravado nem copiado; mesma licença do app); ~80 KB no total. **Revisto antes de sair** (pedido do Hanry, 11/11/2026: "menos cintilante, mais cômodo e discreto, como uma fechadura abafada, sem perder o cristalino"): a base de cada som passou a ser um toque grave e abafado (um corpo que cai de tom e um estalo curto e escuro) e o cristal ficou só como um fio por cima, uma oitava abaixo, sem os modos agudos do vidro. Medido pelo próprio script (`--medir`): o centro do som caiu para cerca da metade e quase nada da energia fica acima de 2 kHz (a faixa que soava estridente). | O script gera os arquivos e a comparação; demonstração enviada ao Hanry. | ✅ 1.5 |
| RF-SOM-02 | **Respeita o celular**: no silencioso ou no vibrar, sem som; volume baixo (a vibração do DS-PROF-07 continua); **Ajustes › Sons do Cryo** liga/desliga; nada toca em repetição; o som nunca é a única informação (texto e vibração junto, ACS). Sem permissão nova. | `AlertActionsTest` (no silencioso e no vibrar nada toca; com o ajuste desligado nada toca). | ✅ 1.5 |

**Momentos animados no app — RF-MOM** (os "popups" do pedido: dentro do app, onde a animação é livre)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-MOM-01 | **Meta concluída**: tela cheia; o anel completa e fica dourado, o ícone da meta salta, cristais de gelo explodem e caem; som "conquista" e vibração; "Ver minhas metas". | Imagem 75; `MomentsTest` (a meta completa ao guardar, e não ao editar). | ✅ 1.5 |
| RF-MOM-02 | **Orçamento ao salvar** (RF-ORC-04): em 80%, um cartão âmbar embaixo com a barra enchendo; ao passar do limite, a barra passa da marca dos 100%, fica vermelha e o cartão treme; som "limite"; sugestão de onde cobrir. | Imagem 74; `MomentsTest` (80%, estourado com a sugestão de onde cobrir, limite remanejado). | ✅ 1.5 |
| RF-MOM-03 | **Sequência de dias anotando** (marcos de 3, 7, 14, 30, 60 e 100 dias): "7 dias seguidos", com a chama de cristal (RF-ILU-02); um **dia sem gastos** confirmado também conta. Perder a sequência não gera bronca: "Recomeçar é parte". | `MomentsTest` (marcos, dia sem gastos conta, o segundo lançamento do dia não repete); imagem 76. | ✅ 1.5 |
| RF-MOM-04 | **Fechamento do mês** (ao abrir o app do dia 1 ao dia 3, uma vez por mês, só com os dados de verdade): "Outubro fechou no azul" com o que sobrou e a ilustração do calendário com estrela; se fechou no vermelho, tom calmo e a ilustração da linha abaixo do zero. **Dívida quitada** e **última parcela** ficam para depois (por enquanto, a mensagem de sempre e o aviso da última parcela). | Imagem 77. | ✅ 1.5 |
| RF-MOM-05 | **Regras**: um momento por vez (o que chega enquanto outro está na tela é ignorado); só depois de salvar ou na abertura do app, nunca no meio da voz, de um formulário ou da importação; tudo finito (≤ 2,6 s, DS-MOV-10); com "Remover animações", aparece direto no quadro final; fecha com um toque ou com o Voltar; o leitor de tela lê o texto. | `MomentsTest` (um por vez); `Screens17Test` (o Voltar fecha). | ✅ 1.5 |

**Orçamento** (complementa a seção 6.9): RF-ORC-04 e RF-ORC-05.

**Ilustrações próprias — RF-ILU** (pedido do Hanry: "nada de usar emojis de teclado, crie do zero as imagens")

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-ILU-01 | **Nenhum emoji de teclado** no app: nem nos textos (`strings.xml` das 10 línguas), nem no código, nem nas notificações. Onde antes havia emoji (metas, "Meta alcançada! 🎉", "Dívida quitada 🎉"), entra uma ilustração própria ou só o texto. | `PrdConformanceTest` falha se achar emoji. | ✅ 1.5 |
| RF-ILU-02 | **Conjunto de ilustrações do Cryo**, desenhadas em código (Compose, sem arquivo de imagem): azulejo com o degradê azul do ícone, fio de luz em cima, sombra suave, desenho em branco e azul-gelo com toque dourado (DS-ICO). **Situações**: orçamento (medidor), limite estourado (gelo trincado), fatura (cartão com calendário), conta (recibo com sino), salário (moedas entrando), dia sem gastos (carteira fechada), sequência (chama de cristal), resumo da semana (barras), fechamento do mês (calendário com estrela), assinatura mais cara (etiqueta com seta), cobrança repetida (dois recibos), fora do padrão (lupa no pico), saldo negativo (linha abaixo do zero), última parcela (blocos com o último marcado), saúde financeira (anel com seta), meta quase lá (alvo), dívida quitada (cadeado aberto), comemoração (estouro de cristais), compras (carrinho). | Imagem com todas, em claro e escuro. | ✅ 1.5 |
| RF-ILU-03 | **Ilustrações das metas** no lugar dos emojis: alvo, casa, avião, carro, formatura, aliança, escudo (reserva), celular, notebook, videogame, praia, bebê, pet, violão, moto, cofre, presente, igreja, academia, livros. As metas que já existem ganham a ilustração do emoji que tinham (DAD-14). | Teste da migração (emoji → ilustração). | ✅ 1.5 |
| RF-ILU-04 | **Figurinhas animadas**: cada ilustração de situação tem um movimento curto que se repete (a chama tremula, as moedas caem, o medidor balança, os cristais brilham), exportado como WebP animado para as notificações (RF-AVI-09). O primeiro quadro já é a ilustração completa. Geradas a partir do mesmo código por um teste (`-Pstickers=true` e `tools/stickers/make_stickers.sh`) e guardadas no app (~25 KB cada). | Os arquivos existem e batem com o código; imagem dos quadros. | ✅ 1.5 |

**Alcance com uma mão — RF-ALC** (o princípio da One UI: em cima é para olhar, embaixo é para tocar)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-ALC-01 | **Botão de voz no centro da barra de baixo**, em todas as abas: 68 dp, com volume (DS-PROF-05), acima da linha da barra; tocar = falar (abre a tela de eco); **segurar = escrever** (abre a frase com o teclado). As abas ficam 2 de cada lado. | Imagem 79; `Screens17Test` (segurar abre o campo de escrever; o leitor de tela lê "Registrar falando"). | ✅ 1.5 |
| RF-ALC-02 | O microfone sai do campo de frase do Início (fica só para escrever, que é o caso de quem prefere digitar); o atalho "Lançar" continua. | Revisão. | ✅ 1.5 |
| RF-ALC-03 | **Ação principal sempre embaixo**: salvar, confirmar e escolher ficam na faixa de baixo ou em folhas que sobem de baixo (DS-PAD-02), nunca só no topo; o que fica no topo é para ler. Revisão de todas as telas atrás de botão importante na zona difícil. | Revisão (09/11/2026): no topo das telas só ficam ações secundárias ou de cuidado (Editar, Apagar, Importar, Buscar, Mais opções na conferência da importação); salvar, confirmar, remanejar e escolher ficam embaixo (barra de baixo ou folha). As telas novas da 1.5 seguem a regra. | ✅ 1.5 |
| RF-ALC-04 | **Acessível e cômodo**: alvos de toque ≥ 48 dp (o de voz, 68 dp); com a fonte do sistema em 200% nada importante some (os rótulos curtos das abas e dos atalhos crescem até 1,3x, como na One UI, para não quebrar no meio da palavra; todo o resto cresce sem limite); descrições para o leitor de tela em tudo o que é novo. | Imagens 80 e 81 (fonte em 200%); `PrdConformanceTest`. | ✅ 1.5 |
| RF-ALC-05 | **Botão do meio: Voz ou Escrever** (issue #11, LA8 da 1.9) | Ajustes › Aparência › "Botão do meio da barra": **Voz** (como sempre: tocar fala, segurar escreve) ou **Escrever** (um "+" no lugar do microfone: tocar escreve, segurar fala). O padrão continua Voz. Como: `AppSettings.barButton` (`BAR_VOICE` ou `BAR_WRITE`, chave `bar_button` do DataStore, fora do backup como o tema); `VoiceTabBar(writes = ...)` em `ui/Nav.kt` troca o ícone e os dois gestos (o nome do botão é o do toque; o do toque longo, o outro gesto); em Ajustes, um `Segmented` com a frase dos dois gestos embaixo; `Lesson.textRes(writes)` dá à lição da voz o texto do segurar. Critério: `BarButtonTest` (imagens 153 e 154). | ✅ 1.9 |

### 6.19d A 1.5 (construída em 12/11/2026) — contas fixas que se acertam com o extrato, perfil e guia

Pedido do Hanry (10/11/2026), em três pontos: (1) "quando importo o extrato, alguns valores ficam estranhos: o Cryo distingue
a Netflix do extrato da Netflix que já é conta fixa?"; (2) "a bolinha do perfil abre os ajustes, mais bonita, com um emoji
escolhido por mim (como a Google Play)"; (3) "o app é cru: e se a pessoa não souber usar? uma assistente local, por algoritmo,
que ensina aos poucos". Tudo continua no aparelho e sem permissão nova. (O banco foi para a versão 5 na reforma das contas fixas, RF-FIX-06..10, que veio depois.)

**O que o código faz hoje (conferido em 10/11/2026), a causa dos "valores estranhos":**

- A conferência da importação (`importer/ImportPlan.kt`, função `plan`) só marca uma linha como repetida quando já existe uma
  movimentação com o **mesmo valor, na mesma conta ou cartão, a até 3 dias** (ou na mesma fatura). **Nada na importação conhece
  contas fixas** (`importer/` e `ui/screens/ImportModel.kt` não citam `bills`).
- "Paga" para o Cryo = existir uma movimentação com `billId` e `billYm` (`data/Repository.kt`, `markBillPaid`; `domain/Ledger.kt`,
  `billStatuses`). A linha importada entra **sem** esse vínculo.
- Por isso, com a conta fixa "Netflix 59,99" e a linha "NETFLIX.COM 59,99" importada: (a) a conta fixa continua **pendente ou
  atrasada** e o lembrete toca; (b) a previsão do mês **conta duas vezes** (o gasto importado e a conta "a pagar":
  `domain/Analytics.kt`, `pendingBillsExpense`); (c) se a pessoa tocar "Já paguei" depois, nasce uma **segunda** movimentação e o
  saldo fica errado. Se ela marcou "Já paguei" **antes** de importar, a linha só é reconhecida se cair na mesma conta/cartão e a
  até 3 dias; conta fixa cadastrada na conta e cobrada no cartão passa em dobro.

**A. Contas fixas e extrato — RF-CFX** (prioridade 1: conserta número errado)

| Código | Requisito | Aceite | Situação |
|---|---|---|---|
| RF-CFX-01 | **Casador** (regra pura, `BillMatcher`, em `domain/BillMatch.kt`: a previsão e os avisos também usam): para cada linha do extrato e cada conta fixa ativa **sem pagamento** no mês (a linha entre 15 dias antes e 25 depois do vencimento, mesmo tipo: saída ou entrada), dá uma nota com três sinais: **nome** (as palavras do nome da conta fixa, normalizadas como em `domain/engine/TxKey.kt`, estão na descrição: "netflix" em "NETFLIX.COM"; ou um apelido aprendido, RF-CFX-04), **valor** (igual até 1% = forte; até 30% de diferença = "a conta varia", como luz e água) e **data** (perto do vencimento). Resultado: CERTA (nome + valor igual; ou apelido aprendido + valor até 30%), PROVÁVEL (nome com valor diferente; ou valor igual e data a até 5 dias, sem nome) ou nada. Cada conta-mês casa com uma linha só (a de maior nota) e cada linha com uma conta só. Parcelas e pagamentos de fatura nunca casam. | Testes do casador: Netflix; luz que varia; duas contas de mesmo valor (o nome decide); aluguel pago 2 dias depois; salário como conta fixa de entrada; parcela "3/10" não casa. | ✅ 1.5 |
| RF-CFX-02 | **Na conferência** (TELA-IMPORTAR): a linha casada mostra "Conta fixa: Netflix (nov)". CERTA já vem marcada como pagamento; PROVÁVEL vem desmarcada, com "Pode ser: Netflix". Tocar na linha abre o editor com a caixa "É o pagamento desta conta fixa". No topo: "3 linhas parecem pagamentos das suas contas fixas". (Trocar por **outra** conta fixa ficou para depois: faz-se em Planejar › Contas fixas.) Ao importar, a movimentação nasce **com** `billId` e `billYm` (nenhuma movimentação a mais) e, sem categoria na linha, herda a da conta fixa. O valor que vale é o do extrato, e **o pagamento fica na conta ou no cartão em que aconteceu** (a do extrato), não na conta padrão da conta fixa (decisão do Hanry, 10/11/2026: "cada Já paguei vale para a sua conta"). | `BillFlowTest`: importar a Netflix deixa a conta fixa paga, uma movimentação só; `BillMatchTest`: a previsão conta uma vez. | ✅ 1.5 |
| RF-CFX-03 | **Já marcada como paga**: se a conta-mês já tem pagamento feito à mão e uma linha casa com ele (valor até 1%, até 7 dias, **em qualquer conta ou cartão**), a linha vem desmarcada, como "parece repetida", com "Você já marcou como paga". Para ficar com a do extrato, a pessoa marca a linha e depois toca "Juntar" em Contas fixas (RF-CFX-05: fica a do extrato, sai a feita à mão). Fecha a brecha de conta fixa na conta e cobrança no cartão. | Teste: paga à mão na conta, extrato do cartão: não entra em dobro. | ✅ 1.5 |
| RF-CFX-04 | **Aprende os apelidos**: quando a pessoa confirma "esta linha é a conta fixa X", o Cryo guarda só o **HMAC** da descrição normalizada (RF-SEG-02, em `data/EngineStore.kt`, como as recorrências escondidas) apontando para a conta fixa. Na próxima vez, casa sozinho mesmo com nome diferente ("DEB AUT CIA ENERG" = "Luz"). "Não é" também é lembrado, no próprio lançamento (`billYm = 0`, DAD-05), para o Cryo não reconhecer sozinho depois. | Teste: confirmar uma vez, importar o mês seguinte: CERTA. Nada legível guardado. | ✅ 1.5 |
| RF-CFX-05 | **Arrumar o que já está no app** ("Organizar contas fixas", regra pura nova `BillReconciler`, olhando o mês atual e os 3 anteriores), no jeito de sugestões de um app de fotos: **Pagamentos encontrados** (conta-mês sem pagamento + movimentação sem vínculo que casa: "É este" ou "Não é", um por um) e **Pagas em dobro** (pagamento feito à mão + outra movimentação igual a até 7 dias: "Juntar", fica a do extrato). Sempre com desfazer; nada muda sem um toque. Entrada: o cartão "Conferir" em Planejar › Contas fixas quando há sugestões (a regra pura mora com o casador, em `domain/BillMatch.kt`). Recorrência sem conta fixa continua em "O que se repete" (RF-MOT-02). **Conferido na hora de gravar** (2.0, auditoria do backup 4, ERR-091): a folha pode mostrar a procura anterior enquanto a nova roda (ela vai ao cofre, fora da linha principal, RNF-EST-03); por isso "É este", "Não é" e "Juntar" conferem de novo, na mesma transação da gravação, que as movimentações continuam exatamente como apareceram, que a conta fixa é a mesma e que o mês continua em aberto (no "Juntar", ainda pago pela marcada à mão). Se algo mudou, nada é gravado e o Cryo diz "Isso mudou depois que a lista apareceu. Confira de novo."; enquanto a procura nova não chega, a lista antiga só mostra o que continua igual (`BillReconciler.stillOpen`). | Teste com dados já "sujos" (importados antes da 1.5): as sugestões aparecem, ligar e desfazer voltam ao estado exato. O valor ou a data que mudam enquanto a lista recalcula: nada é ligado, marcado nem apagado (`BillFlowTest`). | ✅ 1.5 (conferência na hora de gravar: 2.0) |
| RF-CFX-06 | **"Já paguei" olha antes de gravar**: ao tocar "Já paguei" (no app), se existe movimentação sem vínculo que casa como CERTA ou PROVÁVEL, o Cryo **liga** em vez de criar ("Achei o pagamento de 05/11 no extrato e liguei a ele", com desfazer). Na notificação (sem tela), liga sozinho só se for CERTA (ERR-045). Desfazer um pagamento que veio do extrato só desliga a conta fixa; apagar o lançamento só é oferecido para o que foi feito à mão (ERR-042). Continua valendo ERR-018 (uma gravação só, em transação). | `BillFlowTest` e `AlertActionsTest`: importar sem ligar, tocar "Já paguei" (na tela ou no aviso): continua uma movimentação. | ✅ 1.5 |
| RF-CFX-07 | **A previsão não conta em dobro nem antes de a pessoa confirmar**: uma conta-mês com casamento CERTO ainda não ligado é tratada como paga nas previsões (mês, categorias, próximos meses) e nos avisos de vencimento. | Teste: Netflix importada sem ligar + conta fixa pendente = a previsão conta 59,99 uma vez; nenhum aviso de "vence amanhã". | ✅ 1.5 |
| RF-CFX-08 | **Criar a conta fixa depois** (decisão do Hanry, 10/11/2026): ao criar ou editar uma conta fixa, o Cryo procura nos lançamentos que **já existem** (mês atual e 3 anteriores, em qualquer conta ou cartão) os que casam e pergunta, um por mês: "Netflix 79,99 em 05/11, na conta Nubank (débito): é esta conta fixa?". Dizer que sim liga o lançamento como o pagamento daquele mês (nada é criado nem movido de conta); dizer que não é lembrado (RF-CFX-04). | Teste: lançamento importado em outubro e novembro, conta fixa criada depois: as duas perguntas aparecem, os dois meses ficam pagos, o saldo não muda. | ✅ 1.5 |

**B. Perfil — RF-PRF**

| Código | Requisito | Aceite | Situação |
|---|---|---|---|
| RF-PRF-01 | **A bolinha é sua**: letra do nome (como hoje), um **desenho do Cryo** (os das metas, `GoalArt`), **um emoji do teclado escolhido pela pessoa** ou **uma foto dela** (decisão do Hanry, 10/11/2026), sobre uma cor da paleta. A foto vem do seletor de fotos do Android (**sem permissão nova**: o seletor entrega só a foto escolhida), é cortada em círculo, guardada pequena (256 px) na área privada do app, fica **só neste aparelho** (fora do backup) e pode ser removida. O emoji aqui é **dado da pessoa** (como o nome de uma categoria): o app continua sem emoji nas suas próprias telas e textos (RF-ILU; `PrdConformanceTest` olha o código e os textos, não os dados). Vale um caractere só (um "grafema"). Guardado nos ajustes (`avatar`: vazio, desenho, emoji ou foto; `avatarColor`). | Imagem do Início com cada um dos quatro; sem a foto (aparelho novo, backup restaurado) volta à letra; emoji de pele e bandeira (vários códigos) aparece inteiro. | ✅ 1.5 |
| RF-PRF-02 | **A bolinha abre o perfil**: no cabeçalho do Início (`ui/components/Sections.kt`, `HomeHeader`) a engrenagem sai e a bolinha vira botão (área de toque de 48 dp, descrição "Perfil e ajustes"). O olho de esconder valores continua. | Teste: tocar a bolinha abre o perfil; leitor de tela lê a descrição. | ✅ 1.5 |
| RF-PRF-03 | **Painel do perfil** (tela nova, rota `profile`, TELA-PERFIL), no jeito do menu de conta de uma loja de apps: no alto, a bolinha grande, "Olá, nome" e "Editar perfil"; uma linha de atalhos (esconder valores, tema claro/escuro/do sistema); logo abaixo, **Todos os ajustes** (a tela de sempre, `ui/screens/SettingsScreens.kt`, inteira: nada some; fica à vista sem rolar, porque antes os Ajustes estavam a um toque do Início); depois cartões agrupados (DS-PROF) com ícone, título e **a situação em uma linha**: Backup automático (o resumo dele, ou "desligado"; em âmbar se há problema), Bloqueio, Avisos e sons, Importar extrato; e por fim **Aprender o Cryo ("7 de 18")** e Como usar o Cryo. Idioma e moeda e Sobre continuam em Todos os ajustes. | Imagens claro e escuro (86 a 88); a bolinha do Início abre o painel; cada linha abre a tela certa. | ✅ 1.5 |
| RF-PRF-04 | **Editar perfil** (folha de baixo): nome e a bolinha (Letra · Desenhos · Emoji · Foto) com as cores. | Teste: trocar e ver no Início na hora; nome vazio volta à pessoa anônima. | ✅ 1.5 |

**C. Guia — RF-GUI ("Aprender o Cryo": dicas no ritmo de quem usa, por regras, sem IA)**

| Código | Requisito | Aceite | Situação |
|---|---|---|---|
| RF-GUI-01 | **O que o guia sabe**: quase tudo sai dos próprios dados e ajustes, sem vigiar nada (tem orçamento? conta fixa? meta? já importou? backup ligado? bloqueio?). Só o que não dá para deduzir é contado, e só o que alguma lição precisa: **14 contadores** (`GuideCount`: usou a frase, usou a voz, abriu a edição, as categorias, o painel do mês, as dívidas, Análises, a saúde financeira, o que se repete, a importação, o modo compras e, desde a 2.0 (RF-GUI-12), abriu a calculadora, Simular compras e "Me devem") e, por lição, quantas vezes apareceu, em que dia e se foi vista. Fica num arquivo só do aparelho (`GuideStore`, em `data/GuideStore.kt`, no molde de `notify/AlertState.kt`): nunca valores, nomes ou descrições; fora do backup e da troca de celular; nada em logs. Os fatos (`GuideFacts`) são só quantidades e sim/não. O modo de teste não conta nem recebe dicas. | Teste: o arquivo só tem chaves de lição/tela, números e datas. | ✅ 1.5 · revisto 🟡 2.0 |
| RF-GUI-02 | **Lições** (regra pura `GuidePlanner`, em `domain/Guide.kt`, no molde de `notify/AlertPlanner.kt`): **18**, em 6 degraus (21 desde a 2.0, RF-GUI-12): **Começar** (frase; voz: tocar fala, segurar escreve; editar e apagar no Extrato), **Organizar** (categorias; cartão: a fatura e o pagamento; contas fixas com lembrete), **Planejar** (orçamentos; painel do mês e remanejar; metas; dívidas e plano), **Entender** (previsão com faixa; saúde financeira; o que se repete), **Proteger** (backup automático; bloqueio), **Ir além** (importar extrato; modo compras; investimentos e "Atualizar valor"). Esconder valores, transferir, calendário e backup com senha ficaram de fora desta primeira lista (cabem depois, uma linha cada). Cada lição tem: como saber que a pessoa **já sabe** (aí é dada como feita, sem aparecer), quando ela é **útil agora**, a tela e o ponto que ela mostra, e o texto (título e uma ou duas frases). | Um teste por lição: aparece na hora certa e some quando a pessoa já faz sozinha. | ✅ 1.5 · revisto 🟡 2.0 |
| RF-GUI-03 | **Nunca chato** (o espírito de RF-AVI-02): no máximo **1 dica por dia e 3 por semana**; nada antes do primeiro lançamento nem nos 2 primeiros minutos (o dia zero é do passeio, RF-TOUR); nunca por cima de uma folha, de um momento (RF-MOM), do bloqueio, da apresentação ou no mesmo dia de um momento; a lição que apareceu e não foi vista ("Agora não", Voltar ou o app fechado) volta 7 dias depois, uma vez; na segunda, só fica na lista; três "Agora não" seguidos pausam o guia 14 dias ("Me mostra" zera a conta); a dica conta para o dia **na hora em que aparece**; chave **Dicas do Cryo** na tela Aprender o Cryo (ligada no começo). As dicas só aparecem nas quatro abas. | Testes de cada limite, com datas inventadas. | ✅ 1.5 |
| RF-GUI-04 | **Qual lição vem agora**: a de menor degrau ainda não feita, com pontos a mais para o que os dados pedem (mais de 30 lançamentos e backup desligado: **Proteger passa na frente**; 10 lançamentos sem categoria; cartão cadastrado sem fatura paga pelo app; 3 meses de histórico: previsão; recorrências sem conta fixa; investimento sem atualização há 60 dias) e para a lição cujo ponto está **na tela em que a pessoa está**. Mesmo estado, mesma lição (sem sorteio). | Teste: `next(fatos, estado, hoje, tela)` é pura e determinística. | ✅ 1.5 |
| RF-GUI-05 | **Como aparece**: um cartão que sobe acima da barra de abas (não é diálogo, não trava a tela), com o ícone do assunto, título, texto curto e os botões **Me mostra** e **Agora não** (desde a 2.0, três: **Agora não**, **Ir para** e **Me mostra como**, RF-GUI-11); Voltar fecha. "Me mostra" (desde a 2.0, "Ir para") abre a tela certa e, quando o ponto é uma peça fixa da tela (o campo de frase, o botão de voz: `Modifier.guideTarget`), destaca-o: o resto escurece e um anel o contorna; um toque ou Voltar fecha. Se o ponto não está à vista, o destaque desiste em 1,5 s (nunca aparece depois, do nada). Movimento finito (DS-MOV-10) e respeitando "Remover animações"; o leitor de tela lê o cartão sem roubar o foco. O anfitrião segue o molde do `MomentHost` (`ui/components/Moments.kt`). | Imagens 89 (cartão) e 90 (destaque); `GuideFlowTest`: Voltar fecha; bloqueado, o app nem é composto (ERR-002). | ✅ 1.5 · revisto 🟡 2.0 |
| RF-GUI-06 | **Aprender o Cryo** (tela nova, rota `learn`, TELA-APRENDER), pelo perfil e por Ajustes › Sobre: um anel "Você já conhece 7 de 18" (de 21 desde a 2.0), os 6 degraus com o que já foi feito, e tocar numa lição a mostra de novo (desde a 2.0, abre a demonstração dela, RF-GUI-11). | Imagem 91; tocar numa lição a mostra de novo e a dá como vista; a aba Início não reabre a lista depois. | ✅ 1.5 · revisto 🟡 2.0 |
| RF-GUI-07 | **Nos testes o guia nasce desligado** (como a pergunta do lembrete: o `TestApp` desliga, e os fluxos com o app de verdade, `AppFlowTest` e `DevModeFlowTest`, também), para as outras ~900 provas não ganharem um cartão por cima. Textos nas 10 línguas; nunca se apresenta como "IA". | A suíte inteira continua passando sem mudar os testes antigos. | ✅ 1.5 |
| RF-GUI-08 | **"Aprender o Cryo" e "Como usar o Cryo" viram um só** (pedido do Hanry, LA7 da 1.8) | Ajustes › Sobre tem só **"Aprender o Cryo"**; lá dentro, no topo, "Ver o passeio" abre o passeio animado (TELA-TOUR); as lições e a chave das dicas continuam iguais. Critério: `Settings18Test`, `TourTest`. | 🟡 1.8 |
| RF-GUI-09 | **A demonstração de cada lição** (pedido do Hanry, LA5 da 2.0: "quase que um vídeo explicando como usar aquela funcionalidade do Cryo") | Um **mini-filme** montado com as peças das próprias telas do Cryo (os mesmos cartões, botões e listas), como o passeio (RF-TOUR): não é um arquivo de vídeo, então segue o tema, a cor, a língua e a moeda de quem usa e não pesa no APK. Um **dedo de mentira** toca, segura e arrasta; a "câmera" dá **zoom na parte que importa**; cada passo tem a **legenda** embaixo ("1. Toque no campo de frase"); há os controles de um vídeo: pausar, voltar um passo, ver de novo e a barrinha dos passos. A demonstração só mostra: nunca grava nada. Uma peça só toca os passos (a cena, o dedo, o zoom e a legenda, numa linha do tempo que termina) e cada lição tem um roteiro curto; nenhuma biblioteca nova. **A tela** (TELA-DEMO; o tocador é o DS-COMP-32, como na prévia aprovada): no alto, o X (volta para onde a pessoa estava), o nome da lição e "2 de 6"; no meio, o **palco**, um cartão com a tela do Cryo em miniatura (a cena tem o tamanho de uma tela de celular e cabe inteira no palco quando a câmera se afasta); embaixo, a **barrinha dos passos** (tocar num passo vai para ele), a **legenda** ("2. Escreva o que gastou, do jeito que você falaria") e os controles: **voltar um passo** (para o começo do passo; logo no começo, para o anterior), **pausar e continuar** e **ver de novo**. No fim, a cena para no último quadro e aparecem **"Ver de novo"** e **"Ir para"** (RF-GUI-11). **O dedo**: uma mão com o contorno claro e a sombra, que encolhe ao tocar e solta um anel na cor do tema no ponto do toque. A câmera e o dedo seguem as peças de verdade da cena pelo nome, nunca por coordenadas fixas: funcionam em qualquer língua, moeda e tamanho de texto. **Cada roteiro**: 4 a 6 passos, até cerca de 20 s; o passo 1 começa onde a pessoa começaria (o Início, uma aba ou Ajustes) e o último mostra o resultado; os nomes dos botões na legenda são os mesmos da tela. **Nada é gravado e nada é tocado de verdade**: a cena não recebe toques nem foco, e as peças dela não mexem no destaque do guia nem nos contadores (RF-GUI-01). | `LessonDemoTest`: os quadros de cada passo (imagens a partir da 177); o fim com "Ver de novo" e "Ir para"; pausar, voltar um passo e tocar na barrinha; depois de passar por todas as demonstrações, o banco e os ajustes continuam iguais. | 🟡 2.0 |
| RF-GUI-10 | **Com os dados da pessoa** (resposta 14 do Hanry, 04/12/2026) | A demonstração usa os **dados reais** de quem usa (as contas, as categorias, os cartões e os valores dela); quando falta o que a lição precisa (ainda não há cartão, por exemplo), ela completa com os de exemplo, na moeda e na escala da pessoa (os mesmos dos dados de exemplo), **só na memória**: nada vai para o banco (`domain/LessonDemoData.kt`). Vale em todo lugar: pelo cartão da dica e também pela lista do "Aprender o Cryo" (resposta do Hanry, 05/12/2026: "isso, exatamente"). **Com "Esconder valores"**, os valores da pessoa ficam escondidos, como no resto do app; o que a demonstração **digita como exemplo** (a frase "almoço 32,50 no débito", o preço da compra simulada, a conta da calculadora) é a explicação e aparece, como aparece no app quando a pessoa digita. | `LessonDemoTest`: com dados, a demonstração mostra os da pessoa; sem, os de exemplo, sem gravar nada; com os valores escondidos, nenhum valor da pessoa aparece. | 🟡 2.0 |
| RF-GUI-11 | **Onde abre** (resposta 14) | Tocar numa lição em "Aprender o Cryo" a dá como vista e abre a demonstração ("Ver o passeio" continua no topo, RF-GUI-08). No cartão da dica do dia (RF-GUI-05), **"Me mostra" passa a se chamar "Me mostra como"** e abre a demonstração; um botão novo, **"Ir para"**, vai direto à funcionalidade, sem demonstração (a tela certa com o destaque, o que o "Me mostra" fazia); "Agora não" continua. Os três ficam na ordem **"Agora não"** (só texto), **"Ir para"** (com contorno) e **"Me mostra como"** (o principal, com o ▶); com a fonte grande, descem para a linha de baixo sem cortar. "Ir para" e "Me mostra como" dão a lição como vista e zeram a conta dos "Agora não" (como o "Me mostra" fazia, RF-GUI-03); "Agora não" e o Voltar, não. No fim da demonstração, o botão **"Ir para"** (o mesmo nome do cartão; resposta do Hanry, 05/12/2026: "também") fecha a demonstração e abre a tela de verdade com o destaque; o X e o Voltar só fecham. | `GuideFlowTest`: os três botões do cartão, cada um no lugar certo; a conta dos "Agora não" continua; a lista abre a demonstração; o "Ir para" do fim abre a tela com o destaque. | 🟡 2.0 |
| RF-GUI-12 | **21 lições** (respostas 12 e 13) | As 18 de hoje (RF-GUI-02) e **3 novas**, cada uma no degrau que combina com ela, com as regras de sempre (RF-GUI-02 e 04). **A calculadora** (RF-CAL; em Começar, depois de "editar e apagar"): já sabe quem abriu a calculadora uma vez; útil a partir de 3 lançamentos; "Ir para" abre o Novo lançamento com o destaque no botão da calculadora. **Simular compras** (RF-SIM; em Planejar, depois das metas): já sabe quem abriu Simular compras uma vez; útil a partir de 20 lançamentos (como o modo compras); "Ir para" abre Simular compras. **"Me devem"** (RF-DIV-10; em Planejar, depois das dívidas): já sabe quem tem alguém em "Me devem" ou abriu "Me devem" uma vez; útil a partir de 20 lançamentos (como as dívidas); "Ir para" abre Planejar › Dívidas já em "Me devem". Os três contadores novos estão no RF-GUI-01. O anel de "Aprender o Cryo" passa a contar de 21. As lições das dívidas e dos investimentos ganham os pontos da tela em que a pessoa está (RF-GUI-04) em Planejar, onde moram desde a 1.9 (RF-PLA-01; antes, no Início: ERR-101). **Quais têm a demonstração** (decisão do Hanry, 09/12/2026: "Lançar com as 11"; antes, resposta 12: "Todas as 18 lições já na 2.0"): na 2.0, as **11** que já estavam prontas (a frase, a voz, editar, a calculadora, as categorias, o cartão, as contas fixas, os orçamentos, o painel do mês, simular compras e "Me devem"); as outras **10** (as metas, as dívidas, os investimentos, a previsão, a saúde, o que se repete, o backup, o bloqueio, importar extrato e o modo compras) ficam para a **2.2**. A lição sem demonstração continua como na 1.9: na lista, abre a tela dela com o destaque (sem o ▶); no cartão da dica, só "Agora não" e "Ir para" (RF-GUI-11). | `GuidePlannerTest`: cada lição nova aparece na hora certa e some quando a pessoa já sabe; o anel com 21; as dívidas e os investimentos em Planejar. | 🟡 2.0 |
| RF-GUI-13 | **Para todo mundo** | Com "Animações do app" desligada (RF-TEM-05), "Remover animações" ligado no Android **ou o leitor de tela ligado**, os passos ficam **parados**, com "Anterior" e "Próximo" (no último, "Ir para"): cada um no seu tempo. O leitor de tela lê cada passo ("Passo 2 de 6: ..."); a cena é lida como uma imagem e os controles têm nome. Nada fica animando sem fim: a demonstração termina e espera (DS-MOV-10). A cena é uma tela de celular em miniatura: o texto dela não passa de 100% (senão a miniatura não caberia), enquanto a legenda e os controles crescem com a fonte do celular. Árabe e hebraico espelhados (a cena, o dedo e a câmera também). Textos nas 14 línguas. | `LessonDemoTest`: parado, em árabe e com a fonte em 200% (imagens). | 🟡 2.0 |
| RF-GUI-14 | **A prévia antes do código** (PRC-11) | Antes das 21, a prévia de **duas** demonstrações (os quadros e uma animação curta) para o Hanry aprovar o jeito, como foi com os ícones (RF-AJU-15). Junto vão as duas dúvidas da resposta 14 (RF-GUI-10 e 11). | O ok do Hanry na prévia: dado em 05/12/2026 ("1: certo, aprovados"), para "Anotar por frase" e "Simular compras". | ✅ 2.0 |

**Ordem de construção**: (1) RF-CFX-01, 07 e 02 (o número certo primeiro), depois 03, 06, 08, 05 e 04; (2) RF-PRF; (3) RF-GUI
(por último, porque ensina também as telas novas). Versão 1.5, `versionCode` 10. Cada defeito fechado no caminho entra em
`docs/ERROS.md` com a sua guarda (previsão em dobro; "Já paguei" depois de importar; conta na conta e cobrança no cartão).
**Decisões do Hanry (10/11/2026)**: a bolinha pode ser letra, desenho, emoji **ou foto própria**; o pagamento vale para a conta em que
aconteceu, e criar a conta fixa depois pergunta se os lançamentos já existentes são ela (RF-CFX-08); o guia segue o padrão
(no máximo 1 dica por dia).

### 6.20 Widgets — RF-WID

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-WID-01 | **Widget do Cryo** (1.7, LA9) | Um widget na tela inicial do celular que a pessoa **aumenta e diminui** (de 2×1 a 4×4 ou mais). Ele se arruma sozinho pelo tamanho: **pequeno** (o número principal e o nome dele), **médio** (o número e até duas linhas), **grande** (o número, as linhas escolhidas e o botão "Lançar"). | `WidgetTest.osTamanhos` (imagens 135–137b), `WidgetTest.androidAntigo` | 🟡 1.7 |
| RF-WID-02 | **O conteúdo é da pessoa** | Ao colocar o widget (e depois, em "Editar o widget": segurar o widget › editar, no Android 12+; nos mais antigos, ao colocar), ela escolhe o **número principal** (Saldo em contas, Fim do mês, Quanto resta do orçamento Geral ou Patrimônio) e **o que aparece embaixo** (Próximas contas, Orçamentos, Metas, o botão "Lançar"). Cada widget tem a sua escolha; sem escolha, Fim do mês + Próximas contas + "Lançar". | `WidgetTest.escolhaGuardada`, `WidgetTest.soOQueFoiEscolhido`, `WidgetTest.telaDeEditar` (imagem 138) | 🟡 1.7 |
| RF-WID-03 | **Os números de verdade** | Sempre os dados de verdade (nunca o modo de teste) e os mesmos números do app (o fim do mês é o `MonthEnds.of`, RF-PRV-10). Atualiza quando algo muda no app e pelo menos a cada hora (a virada do dia). | `WidgetTest.mesmosNumerosDoApp`, `WidgetFlowTest.comOModoDeTesteAbreOsDadosDeVerdade` | 🟡 1.7 |
| RF-WID-04 | **Privacidade** (decisão do Hanry, 23/11/2026) | O widget mostra os valores **mesmo com o bloqueio e com "Esconder valores"**: pôr um widget na tela é escolher a conveniência. O app continua bloqueado como sempre. | — | 🟡 1.7 |
| RF-WID-05 | **Tocar** | Tocar no widget abre o Cryo (passa pelo bloqueio, como sempre); "Lançar" abre o registro por frase. | `WidgetFlowTest` | 🟡 1.7 |
| RF-WID-06 | **Bonito** ("garanta que ficará bonitinho") | Com a cara do Cryo: cantos arredondados, o número grande, a marca pequena, as cores do tema (RF-WID-09), na língua e na moeda do app; nada cortado em nenhum tamanho. Desde a 1.8 (RF-WID-08), o mesmo degradê no claro e no escuro, como o widget do clima. | `WidgetTest` (imagens 135–137d) | 🟡 1.7 |
| RF-WID-07 | **A biblioteca** (PRC-07) | Jetpack Glance (`androidx.glance:glance-appwidget` e `glance-material3` 1.2.0, Apache-2.0, do próprio Android, sem rede): decisão no CLAUDE.md (seção 13). **Conferido em 23/11/2026** com o fdroidserver 2.4.5: o verificador do código (`scan_source`, o mesmo que o servidor do F-Droid roda antes de compilar) e o do APK (`fdroid scanner`, as assinaturas de bibliotecas não livres) sem nenhum problema; as **mesmas permissões** e as mesmas bibliotecas nativas da 1.6; só 6 módulos novos, todos `androidx` (Glance e `core-remoteviews`), nenhuma versão antiga mudou. | — | 🟡 1.7 |
| RF-WID-08 | **No estilo dos widgets da Samsung** (pedido do Hanry, LA11 da 1.8: o widget de Clima e relógio como modelo) | Fundo em **degradê na cor do tema** (RF-TEM-04, do canto de cima à esquerda, mais fundo, ao de baixo à direita, com um brilho no alto; as claridades 26 e 46 deixam o texto branco com contraste de 4,5:1 ou mais nos dois cantos), cantos bem arredondados, texto branco. **2×1**: o nome e o número. **2×2**: o número principal grande no alto à esquerda, o nome dele numa linha pequena embaixo, o C dourado do Cryo no alto à direita e um segundo número grande embaixo à direita (`WidgetSecond`: quanto dá por dia até o fim do mês, a mesma conta do Início; no Geral, quanto do que resta dele dá por dia; sem sobra, a próxima conta a pagar). **4×1**: uma faixa com o C, o número e o nome à esquerda e o segundo número à direita. **4×2**: como o 2×2, com duas linhas de detalhe embaixo à esquerda (as próximas contas, senão os orçamentos e as metas). **4×4**: o mesmo topo, as linhas escolhidas (contas, orçamentos, metas, com barras brancas) e o "Lançar" (um botão branco com o texto na cor). Critério: `WidgetTest` (imagens 135–137d). | 🟡 1.8 |
| RF-WID-09 | **Na cor do tema** (LA10 da 1.8) | O degradê do widget é a cor do tema escolhida nos dados de verdade (RF-TEM-01): uma das 10 prontas, a cor livre ou, no Android 12+, a cor principal do papel de parede; muda assim que a pessoa troca a cor (`WidgetLook`). A tela de editar o widget também fica na cor do tema. Critério: `WidgetTest.naCorDoTema` (imagem 137d, no Rosa). | 🟡 1.8 |

### 6.21 Gestos e organização — RF-GES, RF-ORG (1.7)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-GES-01 | **Arrastar entre as abas** (LA7) | Nas 4 abas, arrastar o dedo para a esquerda leva à aba seguinte e para a direita à anterior (ao contrário em árabe e hebraico), com a tela deslizando para o lado do gesto. Pede um movimento claro para o lado (mais para o lado que para cima ou para baixo, e uma distância mínima ou um gesto rápido). | `TabSwipeTest` | 🟡 1.7 |
| RF-GES-02 | **Planejar por partes** | Em Planejar, o arrasto passa primeiro pelas partes (Orçamentos › Contas fixas › Metas); da primeira ou da última, vai para a aba vizinha. | `TabSwipeTest` | 🟡 1.7 |
| RF-GES-03 | **Sem brigar com outros gestos** (DLA: "uma borda de uso maior") | O arrasto não começa nos **48 dp** de cada lado da tela (a borda fica livre para o "voltar" do Android, que usa uns 24 dp), nem em algo que já se arrasta para o lado (o gráfico do ano, listas que rolam para o lado), nem no meio de uma rolagem para cima ou para baixo. Com "Remover animações", a aba troca sem deslizar. | `TabSwipeTest` | 🟡 1.7 |
| RF-GES-04 | **O Voltar tem memória** (pedido do Hanry, LA1 da 1.8, ERR-071) | Uma tela aberta de dentro de outra volta para ela no Voltar: tocar numa parte do fluxo abre o Extrato **por cima** de Análises, e o Voltar volta para Análises (antes ia direto ao Início). Vale para tudo o que abre uma tela de dentro de outra (o fluxo, a central de avisos, o guia); a troca de aba pela barra continua como antes. Critério: `InsightsFlowTest`. | `InsightsFlowTest` | 🟡 1.8 |
| RF-ORG-01 | **Organizar em todas as telas de blocos** (LA8: "em tudo") | Início, Análises, Planejar (Orçamentos, Contas fixas e Metas) e Carteira têm, no fim, o botão "Organizar esta tela". Ele abre uma folha com os blocos da tela na ordem em que estão. | `ArrangeTest` | 🟡 1.7 |
| RF-ORG-02 | **Arrastar, esconder, voltar ao padrão** | Na folha, segurar um bloco e arrastar muda o lugar dele; o olho esconde ou mostra; "Voltar ao padrão" desfaz tudo. A tela muda na hora, por trás da folha. Para o leitor de tela, cada bloco tem as ações "Subir" e "Descer" (ACS). O que não é bloco (o cabeçalho, o seletor do mês, as partes de Planejar) fica no lugar. | `ArrangeTest` | 🟡 1.7 |
| RF-ORG-03 | **Os blocos do Início também** | Os blocos da grade do Início (cartões, contas, orçamentos, dívidas, investimentos, metas) mudam de lugar e somem um a um, além das seções. | `ArrangeTest` | 🟡 1.7 |
| RF-ORG-04 | **Fica guardado** | A arrumação de cada tela fica guardada e vai junto no backup (campo `layout`, que as versões antigas ignoram; no backup automático, mudar só a arrumação também faz gravar, RF-BKP-09, ERR-096); um bloco novo de uma versão futura entra no lugar padrão dele; "Apagar todos os dados" volta ao padrão. A ordem padrão é a de sempre (a saúde no topo de Análises, RF-ANA-08). | `ArrangeTest`, `BackupFlowTest`, `AutoBackupTest.mudarSoAArrumacaoTambemGrava` | 🟡 1.7 |
| RF-ORG-05 | **Nunca some tudo** | Pelo menos um bloco fica à vista em cada tela; a folha não deixa esconder o último. | `ArrangeTest` | 🟡 1.7 |

### 6.22 Cor do tema, ícones e datas festivas — RF-TEM, RF-ICO, RF-FES (1.8, TELA-TEMA, TELA-FESTAS)

| ID | Requisito | Como funciona | Critério de aceite | Status |
|---|---|---|---|---|
| RF-TEM-01 | **Cor do tema** (pedido do Hanry, LA9 da 1.8) | Ajustes › Aparência › "Cor do tema" (TELA-TEMA): **10 cores prontas** (Gelo, o azul de sempre e o padrão; Oceano, Menta, Floresta, Lavanda, Ameixa, Rosa, Coral, Âmbar e Grafite), **"Cores do papel de parede"** (Android 12+) e **uma cor sua**, escolhida num seletor de tom e intensidade, com a prévia na hora (um pedacinho do Início no claro e no escuro). O app monta o claro e o escuro a partir da cor escolhida (`ui/theme/Seed.kt`: o tom e a intensidade no OKLCH, a claridade de cada peça na L* da CIE, como o Material 3). Quem nunca escolheu fica com o que já tinha: as cores do papel de parede quando a chave antiga estava ligada (o padrão no Android 12+), senão o Gelo; nada muda sozinho na atualização. A escolha fica nos ajustes (`theme_color`, `theme_custom`), fora do backup, como o tema claro ou escuro. | `ThemeScreensTest`, `ThemeSeedTest` | 🟡 1.8 |
| RF-TEM-02 | **O significado não muda** | O verde e o vermelho do dinheiro, os tons de prioridade (DS-TOM-01), as cores do calendário de calor (DS-COR-06) e o dourado da marca (DS-ICO-05) ficam iguais em qualquer cor. | `ThemeSeedTest` | 🟡 1.8 |
| RF-TEM-03 | **Contraste garantido** | Com qualquer cor (as prontas e mil cores livres sorteadas), o texto sobre o fundo e sobre a cor principal tem contraste de 4,5:1 ou mais, no claro e no escuro. | `ThemeSeedTest` | 🟡 1.8 |
| RF-TEM-04 | **Tudo na cor do tema** (LA10 da 1.8) | O app inteiro (inclusive a apresentação, o bloqueio e a tela de editar o widget), os widgets (RF-WID-09) e, com a chave ligada, o ícone (RF-ICO-02) seguem a cor escolhida. | `ThemeScreensTest`, `WidgetTest` | 🟡 1.8 |
| RF-TEM-05 | **Animações do app separadas das festas** (LA12 da 1.8) | Ajustes › Aparência › "Animações do app" (ligada) liga e desliga o movimento do Cryo (DS-MOV: as telas que deslizam, os números que contam, as barras e os anéis que crescem, os blocos que abrem, os itens do Extrato); o que é do próprio Android (o toque, as folhas, as chaves) segue o "Remover animações" do sistema. As animações das datas festivas têm chave própria (RF-FES-05). O "Remover animações" do Android desliga as duas. | `ThemeScreensTest`, `FestiveFlowTest` | 🟡 1.8 |
| RF-ICO-01 | **Um ícone para cada cor** (LA10 da 1.8) | 12 ícones adaptativos (as 10 cores prontas, o de **Natal** e o de **Réveillon**), cada um com a camada monocromática do ícone temático do Android 13+ (DS-ICO-06). | `AppIconsTest` | 🟡 1.8 |
| RF-ICO-02 | **O ícone acompanha a cor** | Com a chave "O ícone acompanha a cor do tema" (ligada), escolher uma cor pronta troca o ícone pelo daquela cor; com a cor livre, o da cor pronta mais parecida; com as cores do papel de parede, o ícone fica como está. | `AppIconsTest` | 🟡 1.8 |
| RF-ICO-03 | **Avisar antes de trocar** | Trocar o ícone pode tirar o atalho da tela inicial por um instante (é o Android que decide): a chave já explica isso, o Cryo avisa na hora em que a cor é escolhida ("O ícone muda para Rosa quando você sair do app...") e o ícone nunca troca sem uma escolha da pessoa (a cor, a chave do ícone de época). A troca acontece quando a pessoa sai do app (no meio do uso, alguns celulares fecham a tela de um atalho desligado) e no aviso da manhã; nunca na ida ao que o próprio Cryo abriu (escolher um arquivo). O selo de dentro do app (apresentação, bloqueio, Sobre) e o dos avisos seguem o mesmo ícone. Só os dados de verdade mudam o ícone (o modo de teste não). | `AppIconsTest`, `ThemeScreensTest` | 🟡 1.8 |
| RF-ICO-04 | **Ícone de época** | Com a chave "Ícone de época" (desligada no começo), durante o Natal e o Réveillon o ícone vira o da festa e volta ao da cor do tema quando ela acaba. | `AppIconsTest` | 🟡 1.8 |
| RF-FES-01 | **Datas festivas** (pedido do Hanry, LA12 da 1.8) | Uma seção de datas festivas (`domain/Festivities.kt`, TELA-FESTAS em Ajustes › Aparência), programada para receber outras datas por língua e região. As primeiras, para todas as línguas e regiões: **Natal**, de 1 a 26 de dezembro, e **Réveillon**, de 27 de dezembro a 6 de janeiro. | `FestivitiesTest` | 🟡 1.8 |
| RF-FES-02 | **Natal** | Enfeites leves no cabeçalho do Início (pinheiros, doces, um bastão de doce e presentes na margem de baixo, e uns flocos de neve pelo fundo) e o **Papai Noel com o trenó** e duas renas (a da frente com o nariz vermelho) atravessando o topo do Início, entre o "Olá" e o saldo, em uns 4 segundos, sem atrapalhar o toque. As horas são sorteadas (`FestivePlanner.santaSlots`: duas por dia, entre 9h e 21h30, diferentes a cada dia e de pessoa para pessoa); ele passa na primeira vez que o Início aparece depois de uma delas, no máximo **2 vezes por dia** (quem só abre de noite vê uma vez). | `FestivitiesTest`, `FestiveFlowTest` (imagens 145 e 147) | 🟡 1.8 |
| RF-FES-03 | **Réveillon** | **Fogos de artifício** (quatro estouros em uns 3 segundos) na primeira abertura de cada dia e, nos enfeites, corações, um abraço (duas pessoinhas), presentes e estrelinhas. | `FestivitiesTest`, `FestiveFlowTest` (imagens 146 e 148) | 🟡 1.8 |
| RF-FES-04 | **Sons leves e baixinhos** | Sininhos quando o Papai Noel passa e estalinhos nos fogos (`som_fes_sinos`, `som_fes_fogos`, sintetizados por `tools/sons/make_sounds.py ... --so fes_sinos,fes_fogos`, sem regravar os outros sons), bem mais baixos que os outros sons do app, só com o celular no modo normal (RF-SOM-02), uma vez por animação, nunca em repetição. Seguem a chave "Sons das datas festivas", não a dos sons do Cryo. | `FestiveFlowTest` | 🟡 1.8 |
| RF-FES-05 | **Cada coisa com a sua chave** | Em Datas festivas: "Enfeites", "Animações das datas festivas", "Sons das datas festivas" e "Ícone de época", cada uma independente, e "Ver como fica" para ver o Natal e o Réveillon fora das datas. | `FestiveFlowTest` | 🟡 1.8 |
| RF-FES-06 | **Leve e sem biblioteca nova** | Tudo desenhado pelo próprio app (como o passeio), sem internet nem arquivo de animação; cada animação tem fim (DS-MOV-10); com as animações desligadas, só os enfeites parados. | `FestiveFlowTest` | 🟡 1.8 |
| RF-FES-07 | **Nada atrapalha o uso** | Os enfeites e o Papai Noel ficam por cima, mas não pegam o toque (os desenhos não têm ação nenhuma) nem cobrem o saldo (a faixa dos enfeites fica na margem de baixo do cabeçalho); nada aparece nas imagens da loja nem nos testes (`Festive.enabled`, desligado pelo `TestApp`). O que fica guardado (`FestiveStore`, fora do backup) é só o sorteio da pessoa, quantas horas sorteadas de hoje já foram usadas e o dia dos últimos fogos. | `FestiveFlowTest` | 🟡 1.8 |

Código: `ui/theme/Seed.kt` (o esquema a partir de uma cor), `ui/screens/ThemeScreens.kt`, `data/AppIcons.kt`,
`domain/Festivities.kt`, `data/FestiveStore.kt`, `ui/components/Festive.kt`, `ui/screens/FestiveScreens.kt`.

### 6.23 Planejar em cinco partes e simular compras — RF-PLA, RF-SIM (1.9, TELA-PLANEJAR, TELA-SIMULAR)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-PLA-01 | **Planejar em cinco partes** (pedido do Hanry, LA16 da 1.9) | Orçamentos · Contas fixas · Metas · Investimentos · Dívidas, numa fileira de **caixinhas quadradas de cantos redondos** (squircle, como os blocos, DS-BLOCO), com o ícone e o nome; a escolhida fica destacada na cor do Cryo e é uma aba para o leitor de tela. O nome fica inteiro numa linha e as caixinhas dividem a largura (as de nome comprido um pouco mais largas): as cinco cabem lado a lado num celular comum (em pt-BR a partir de ~376 dp). Com a tela estreita ou a fonte grande, a fileira rola para o lado, sempre com a escolhida inteira à vista (ao abrir e ao trocar); o arrastar entre as partes continua (RF-GES-02) e, quando a fileira rola, o arrasto que começa nela é dela (RF-GES-03). Investimentos: o total investido hoje, o rendimento, a carteira ao ano (RF-MOT-09) e onde ela pode estar (RF-PRV-07), a lista e "Novo investimento" (os arquivados continuam na Carteira). Dívidas: o que havia na tela das dívidas, com "Nova dívida" no fim da lista. Critério: `PlanPartsTest` (imagens 155 a 157), `TabSwipeTest`, `CrashSmokeTest`, `Screens18Test` (imagem 85). | ✅ 1.9 |
| RF-PLA-02 | **A Carteira mais enxuta** (LA16 da 1.9) | A Carteira fica com o Patrimônio (que continua somando investimentos e dívidas), as Contas e os Cartões; tocar em Investimentos, em Metas e caixinhas ou em Dívidas no Patrimônio abre a parte certa de Planejar, e o Voltar traz de volta à Carteira (RF-GES-04). Os outros caminhos também levam às partes: os blocos de Investimentos e Dívidas e o atalho das Dívidas no Início, o aviso de dívida, as lições do guia e o fluxo de Análises (RF-ANA-10). A arrumação de cada tela ("Organizar esta tela", RF-ORG) é preservada no que ficou (os blocos que saíram são ignorados). Critério: `PlanPartsTest` (imagem 158). | ✅ 1.9 |
| RF-SIM-01 | **Simular compras** (pedido do Hanry, LA10 da 1.9) | A pessoa anota uma ou várias compras que pensa fazer (o que é, o valor total, como pagar: no cartão, à vista ou em até 24 parcelas, ou na conta, à vista ou em parcelas de carnê ou boleto; o mês, do de hoje até 23 meses à frente; a categoria; com parcelas, o preço à vista, se souber) e liga ou desliga cada uma. A simulação é **na hora**: nada fica guardado (decisão do Hanry, 03/12/2026), o banco não muda (continua na versão 6) e a lista só vive enquanto a tela está aberta (sobrevive a girar o celular). Por dentro, cada compra vira movimentações de mentira montadas como o Cryo gravaria (a mesma divisão das parcelas e a mesma fatura pela data), numa cópia dos dados que nunca chega ao banco (`domain/PurchaseSim.kt`; a marca de "não é conta fixa" impede o casador de tomá-las por uma conta fixa). Critério: `PurchaseSimTest`, `SimulateFlowTest` (nada é gravado), `CrashSmokeTest`. | ✅ 1.9 |
| RF-SIM-02 | **A resposta em uma frase, com o porquê** | No alto, uma frase: "Cabe: no fim de novembro sobram R$ 312,40" (com quanto dá por dia quando o mês é o de hoje), "Cabe, no limite: novembro fecha no zero" ou "Não cabe: no fim de novembro faltam R$ 147,70", com "Em 2 parcelas no cartão, cabe" quando há saída (o menor número de parcelas, até 12, no cartão da compra ou no primeiro cartão) e "Mesmo sem estas compras, já faltariam…" quando o mês já fecharia negativo. **Cabe** = todo mês que as compras tocam fecha em zero ou mais com elas; a frase fala do mês mais apertado. O número é o mesmo fim do mês do Início (RF-PRV-10: renda − despesas, nada estimado); num mês que ainda não começou, só o que é certo (renda fixa, contas fixas, parcelas e agendados: `MonthEnds.at`), e a tela avisa. Em "Como cheguei nesse número": o fim de cada mês sem e com as compras (o mais apertado marcado), o orçamento da categoria e o Geral no mês da compra, as faturas que recebem parcela (sem e com) e, com o preço à vista, quanto o parcelado custa a mais. Nada estimado escondido (PRI-05). Critério: `PurchaseSimTest`, `SimulateFlowTest` (imagens 159 e 160). | ✅ 1.9 |
| RF-SIM-03 | **Mandar para o lançamento ou para as contas fixas** | Na folha da compra, "Decidiu comprar?": **Lançar** abre o formulário do lançamento já preenchido (o nome, o valor, as parcelas, o cartão ou a conta, a data e a categoria) e **Virar conta fixa** abre o da conta fixa (uma cobrança por mês, do valor da parcela, do mês da compra até a última, no dia da compra; com centavos que não dividem, a parcela de sempre, nunca a primeira, que leva o centavo a mais: o total da conta fixa nunca passa do preço, 2.0, auditoria do backup 4, ERR-095, `PurchaseSimTest.contaFixaNaoRepeteOsCentavosDaPrimeiraParcela`; e nada some calado: antes do "Salvar", o formulário mostra quanto a conta fixa soma, em que meses e a diferença para o preço, "Esta conta fixa soma R$ 1.200,00 (6 × R$ 200,00, de janeiro a junho): R$ 0,01 a menos que a compra de R$ 1.200,01, porque o preço não se divide em 6 partes iguais. Se quiser, ajuste o valor.", com o mesmo total que o Cryo prevê e acompanhando o que a pessoa muda, 2.0, auditoria do backup 6, ERR-100, `PurchaseSimTest.contaFixaMostraOTotalEADiferencaAntesDeSalvar` e `SimulateFlowTest.carneComCentavosMostraADiferencaAntesDeSalvar`); o parcelado na conta (carnê ou boleto) só vira conta fixa. Nada é salvo sem a pessoa confirmar no formulário; ao mandar, a compra fica desligada na simulação (para não contar duas vezes), com a marca "Mandada para o lançamento" ou "Mandada para as contas fixas". Os endereços de TELA-LANCAR e TELA-FIXA-EDITAR ganharam `preset` (a compra em texto). Critério: `SimulateFlowTest` (imagem 161), `PurchaseSimTest`, `CrashSmokeTest`. | ✅ 1.9 (a parcela de sempre na conta fixa: 2.0) |
| RF-SIM-04 | **Onde fica** | Em Planejar (um bloco-botão "Simular uma compra" em Orçamentos, logo depois dos botões da renda e do painel, no bloco que "Organizar esta tela" move) e **em destaque na fileira de atalhos do Início** ("Simular", com o ícone da calculadora, logo depois de "Lançar"). Critério: `SimulateFlowTest`. | ✅ 1.9 |

### 6.24 Calculadora no campo de valor — RF-CAL (2.0)

| ID | Requisito | Critério de aceite | Status |
|---|---|---|---|
| RF-CAL-01 | **O botão da calculadora** (LA2 da 2.0, do roteiro do Tally) | Todo campo de valor do Cryo (o `AmountField`: o lançamento, as contas fixas, os orçamentos, as metas, as dívidas, os investimentos, simular compras e os outros) ganha, no canto, um botão pequeno com o desenho de uma calculadora; tocar abre a folha da calculadora (`CryoSheet`). O campo continua no estilo caixa eletrônico de sempre (RF-LAN-02, DS-COMP-10): a calculadora é só um caminho a mais. | O botão em todos os campos de valor (todo campo de dinheiro do Cryo é o `AmountField`); tocar abre a folha, também de dentro de outra folha. `CalculatorFlowTest`. | ✅ 2.0 |
| RF-CAL-02 | **A folha** | Um teclado de calculadora do próprio Cryo (o do celular não tem os sinais de conta): os números, a vírgula (o ponto nas línguas que usam o ponto), + − × ÷, %, apagar e limpar. Em cima, a conta digitada ("32,50 + 18,90"); embaixo, o resultado ao vivo ("R$ 51,40"). **"Usar R$ 51,40"** põe o valor no campo e fecha a folha; Voltar fecha sem mudar nada. A conta começa com o valor que já estava no campo (vazia quando ele é zero). | Imagem da folha; "Usar" põe o resultado no campo; Voltar não muda o campo; a conta começa com o valor do campo e sobrevive a girar o celular. `CalculatorFlowTest` (imagem 162). | ✅ 2.0 |
| RF-CAL-03 | **As regras da conta** (uma regra pura, sem Android, num arquivo novo em `domain/`) | × e ÷ antes de + e −, como na calculadora do celular. A porcentagem também como no celular: 100 + 10% = 110; 100 − 10% = 90; 50 × 10% = 5; 50 ÷ 10% = 500. A conta usa os números exatos (sem os erros de arredondamento do computador) e o resultado é arredondado no centavo (no iene e no won, na unidade, DAD-01). Resultado negativo ou zero, divisão por zero ou um valor acima do limite do campo (12 algarismos): o "Usar" fica apagado, com o porquê numa linha. | Testes da regra: a ordem das contas, cada porcentagem, o arredondamento, o limite, a divisão por zero e cada língua (`CalculatorTest`, com teclas sorteadas que nunca quebram a conta); o porquê na folha: `CalculatorFlowTest` (imagem 163). | ✅ 2.0 |
| RF-CAL-04 | **Para todo mundo** | Para o leitor de tela, cada tecla tem nome ("mais", "menos", "vezes", "dividido por", "por cento", "apagar", "limpar") e o resultado é lido quando muda. Teclas grandes (no mínimo 48 dp), e a fonte grande cabe. A vírgula e os números seguem a língua do app (RF-LNG; no árabe, os algarismos 0–9 do app). A conta corre sempre da esquerda para a direita, também em árabe e hebraico, como nas calculadoras desses países. Textos nas 14 línguas. | Imagens com a fonte grande e em árabe; os nomes das teclas. `CalculatorFlowTest` (imagens 164 e 165). | ✅ 2.0 |

Código: `domain/Calculator.kt` (a regra da conta), `ui/components/CalculatorSheet.kt` (a folha e o teclado) e o botão no
`AmountField` (`ui/components/Inputs.kt`). Testes: `CalculatorTest`, `CalculatorFlowTest`.

Nada muda no banco nem no backup. Fica para depois (resposta do Hanry, 04/12/2026): corrigir um número no meio do valor
sem apagar tudo, valendo para **todos** os campos de valor (seção 12).

---

## 7. Requisitos não funcionais (RNF)

| ID | Requisito | Como se confere | Status |
|---|---|---|---|
| RNF-PRIV-01 | **Sem permissão de INTERNET.** Permissões declaradas: só `POST_NOTIFICATIONS`, `USE_BIOMETRIC`, a partir da 1.5 `RECORD_AUDIO` (registro por voz no aparelho, RF-VOZ-02; pedida só no primeiro toque no microfone, com explicação) e, a partir da 1.5, `POST_PROMOTED_NOTIFICATIONS` (o modo compras "ao vivo", RF-AVI-10; permissão comum, que não pergunta nada e não tem relação com rede). As demais vêm das bibliotecas de biometria e de agendamento. | `PrdConformanceTest` | ✅ |
| RNF-PRIV-02 | Sem bibliotecas de analytics, anúncios ou crash reporting. | Revisão de dependências (PRC-07) | ✅ |
| RNF-PRIV-03 | `android:allowBackup="false"`; transferência entre aparelhos sem permissões do backup e sem o modo de teste. | `PrdConformanceTest` + revisão | ✅ |
| RNF-PRIV-04 | Nunca colocar extratos reais no repositório (nem em testes). | `PrdConformanceTest` (sem `.ofx/.csv/.xlsx/.pdf` versionados) | ✅ |
| RNF-SEG-01 | Chave de assinatura nunca no git (`keystore/` no `.gitignore`). | `PrdConformanceTest` | ✅ |
| RNF-SEG-02 | Bloqueio conforme RF-BLQ. | `DevModeFlowTest` | ✅ |
| RNF-REP-01 | **Compilação reproduzível**: duas compilações do mesmo commit dão o mesmo APK; JDK 21; sem `vcsInfo`, `dependenciesInfo` e ART profile. | Compilar duas vezes de clones limpos (PRC-06) | ✅ |
| RNF-LIC-01 | **Licença AGPL-3.0-or-later**: `LICENSE` com o texto oficial; cabeçalho SPDX em todo `.kt`. | `PrdConformanceTest` | ✅ 1.4 |
| RNF-COMP-01 | Android 8 (API 26) em diante; alvo API 36. | `app/build.gradle.kts` | ✅ |
| RNF-COMP-02 | Funciona sem serviços do Google. | Revisão de dependências | ✅ |
| RNF-DES-01 | O app abre mesmo se lembretes ou backup falharem (`runCatching`). | Revisão | ✅ |
| RNF-EST-01 | **Nenhuma tela fecha nem trava** (1.7, LA1 da 1.7): todas as telas abrem e respondem sem dado nenhum, com os dados de exemplo, com os valores escondidos, no tema escuro, em árabe (da direita para a esquerda) e com a fonte em 200%. Todo travamento achado vira uma linha do `docs/ERROS.md` com o seu teste-guarda. | `CrashSmokeTest` | 🟡 1.7 |
| RNF-EST-02 | **Toda mudança aparece na hora** (LA13 da 1.9; para o Hanry, o defeito mais grave, visto principalmente nos Ajustes): uma mudança confirmada aparece na hora em todas as telas que dependem dela, sem sair e voltar, limpar o cache ou forçar a parada, e continua certa depois de reabrir o app. Uma fonte única para cada tipo de dado: o banco (o `Snapshot`) para os dados, os ajustes num fluxo que avisa as telas, e as "lembranças" do app (como a do motor) conferem tudo de que dependem. Cada caso achado vira uma linha do `docs/ERROS.md`. Feito na 1.9: cada arquivo de ajustes fora do banco tem uma fonte só (`data/PrefsWatch.kt`), que avisa todas as telas abertas de qualquer gravação, de qualquer cópia (ERR-073), e as telas leem o valor de novo a cada aviso; o motor confere a língua e a moeda (ERR-074); "Esconder valores" vale também para as frases do motor (ERR-077); os sons carregam ao abrir o app e ao ligar a chave (ERR-078); o aviso de permissão é conferido a cada volta da tela (ERR-079). | O teste da mudança na hora (`ChangeNowTest`): muda cada coisa pelo caminho de verdade e confere a tela aberta, sem navegar. `PrdConformanceTest` barra um arquivo de ajustes novo sem a fonte única (as exceções ficam escritas e explicadas no teste). | ✅ 1.9 |
| RNF-EST-03 | **Nada de cofre enquanto a tela se desenha** (LA1 da 2.0, issue #15, item 8: Planejar › Contas fixas travava antes de aparecer) | O cofre do Android (o HMAC e a criptografia do `Vault`, no Keystore) nunca é chamado na linha principal enquanto uma tela se desenha: cada ida ao cofre é uma conversa com a parte protegida do aparelho, e centenas delas travavam a tela. O que precisa do cofre para mostrar uma tela roda fora da linha principal: a tela abre na hora e o resultado aparece quando fica pronto. Nas Contas fixas: o cartão "O Cryo achou..." das sugestões (RF-CFX-05) aparece quando a procura termina; a pergunta depois de criar uma conta fixa (RF-CFX-08) espera o resultado; o que a pessoa resolve na folha sai na hora; "Paguei" faz a procura antes de decidir, se ela ainda não chegou. Cada descrição vai ao cofre uma vez só enquanto o app está aberto: a lembrança fica só na memória, com limite, e guarda só descrições, que já estão no banco (nada novo é gravado, a RF-SEG-02 continua igual; os documentos da RF-IMP-27 nunca entram nela). O Mac é preparado uma vez só e dá o mesmo código de antes. Voltar a Contas fixas com os mesmos dados mostra o cartão na hora (a última procura fica na memória e só vale para o mesmo snapshot). No Início (ERR-089), o número do sino, a bolinha das percepções e o destaque (RF-INI-19/20) respondem só com a lembrança dos códigos dos avisos enquanto a tela se desenha; o que falta vai ao cofre por trás, um aviso ainda sem resposta conta como visto (nunca pisca um destaque já visto) e a volta ao Início vem inteira no primeiro quadro. A central dá tudo por visto por trás. Cada aviso vai ao cofre uma vez só enquanto o app está aberto, e o código guardado é o de sempre (os vistos antigos continuam valendo). Nos testes de imagem (o modo "na hora" do motor), essas contas rodam na hora, para as imagens saírem completas. | `BillsFreezeTest`, `BellFreezeTest` | ✅ 2.0 |
| RNF-DES-02 | Listas longas sem travar (LazyColumn); importação de milhares de linhas fora da linha principal. | Testes de importação | ✅ |
| RNF-ACS-01 | Acessibilidade conforme ACS-01..07. | Revisão + testes de tela | ✅ |
| RNF-ACS-02 | **Nenhum campo fica atrás do teclado** (issue #10, LA2 da 1.9): o Cryo desenha a tela inteira, de borda a borda, e nesse modo o Android não encolhe a tela quando o teclado abre; cada tela com campo de texto reserva o espaço do teclado, e o campo tocado sobe para cima dele (o "Anotar por frase" no fim do Início era o caso achado). Feito na 1.9 (ERR-080): toda lista com campo de texto usa `Modifier.keyboardSpace()` (`ui/components/Keyboard.kt`), que reserva só a parte do teclado que cobre a lista, descontando a barra de abas e a do Android: o Início, o Extrato, o extrato da conta e o plano para quitar; as folhas e as telas de cadastro já sobem com o teclado. | `KeyboardTest`: num celular pequeno, toca no campo e abre um teclado simulado; o campo fica acima dele. | ✅ 1.9 |
| RNF-IDI-01 | Interface nas 10 línguas e na moeda escolhida (RF-LNG, RF-MOE); até a 1.3, só português e reais. | `PrdConformanceTest` (traduções completas, sem texto no código) | ✅ 1.4 |
| RNF-TAM-01 | APK pequeno: sem bibliotecas pesadas (PDF pelo leitor do Android). | Tamanho do APK no PRC-06 (~3 MB na 1.3) | ✅ |

## 8. Regras de dados (DAD)

| ID | Regra |
|---|---|
| DAD-01 | Dinheiro sempre em **centésimos da unidade da moeda (`Long`)**, em qualquer moeda; nunca `Double` para guardar valor. Em moedas sem centavos (iene, won), os valores são múltiplos de 100 e aparecem sem casas. Trocar a moeda não muda os números guardados (RF-MOE-03). |
| DAD-02 | Datas em `LocalDate`; mês de fatura como `Int` `AAAAMM` (`YearMonth.key()`). |
| DAD-03 | Mudança no banco = nova versão do Room, migração e teste em `MigrationTest`; schema exportado em `app/schemas/` (conferido por `PrdConformanceTest`). Banco atual: versão 6 (1.6). |
| DAD-04 | Tipos de movimentação: `EXPENSE`, `INCOME` (no cartão = estorno), `TRANSFER`, `CARD_PAYMENT` (com `invoiceYm`), `INVEST_IN`/`INVEST_OUT`, `GOAL_IN`/`GOAL_OUT`, `DEBT_IN` (não é receita). |
| DAD-15 | Conta fixa: `every` (de quantos em quantos meses vence), `installments` (parcelas mensais de cada ciclo, com `amount` sendo o valor de **cada** uma), `cashAmount` (o preço à vista, para mostrar os juros) e `endYm` (último mês, 0 = sem prazo). Quem vem da 1.4 fica com 1, 1, 0 e 0: a conta mensal de sempre. As regras ficam em `BillCycle` (`domain/Ledger.kt`). |
| DAD-05 | Cartão: cada compra guarda `invoiceYm`; compra no dia do fechamento ou depois vai para a fatura seguinte (`CardMath.invoiceFor`); parcelado = uma movimentação por parcela, ligadas por `installmentGroup`. O `invoiceYm` guardado **manda**: a regra da data só vale para lançamento novo ou quando a data ou o cartão mudam (RF-CAR-10); estorno é `INCOME` com `cardId` e `invoiceYm`, sem conta. Conta fixa: "paga" = movimentação com `billId` e `billYm`; `billYm = 0` sem `billId` quer dizer "a pessoa disse que não é conta fixa" (RF-CFX-04; sem migração, vai no backup). |
| DAD-06 | Todas as contas (saldo, fatura, previsão, dívidas) saem do `Ledger`, nunca de consultas soltas. |
| DAD-07 | Dados de verdade (`CryoApp.real`) e de teste nunca se misturam (RF-DEV-03, RF-BKP-11). |
| DAD-08 | Datas sem ano: ano da data completa mais recente do arquivo, voltando um ano se cairiam mais de 31 dias depois. |
| DAD-09 | Chave de importação: `a<conta>|<formato>.id:<FITID>` ou `c<cartão>|<formato>.h:<hash>`, `#n` para linhas repetidas. |
| DAD-10 | Backup JSON `{"app":"Cryo","version":2,...}`; backups de todas as versões abrem (`Backup.import`); campo novo só aparece quando usado. |
| DAD-12 | **Remanejamento do orçamento só no mês** (1.5): tabela `budget_adjustments` (`id`, `ym` AAAAMM, `categoryId`, `amount` em centavos, positivo ou negativo, `moveGroup` ligando a saída e a entrada de um remanejamento). Limite do mês = limite da categoria + soma dos ajustes do mês (nunca menos que zero). Entra no backup como `budgetAdjustments`. |
| DAD-13 | **Dias sem gastos** (1.5): tabela `no_spend_days` (`date` como chave). Contam na sequência (RF-MOM-03); um gasto anotado depois naquele dia vale mais que a marca. Entra no backup como `noSpendDays`. |
| DAD-14 | **Ilustração da meta** (1.5): coluna `goals.art` (chave da ilustração, ex.: `beach`); a migração 3→4 preenche pelo emoji antigo, que continua guardado só para backups lidos por versões antigas. |
| DAD-16 | **Mês pulado da conta fixa** (1.6, RF-FIX-12): tabela `bill_skips` (`billId` + `ym` AAAAMM como chave, `createdAt`). Banco versão 6, migração 5→6 automática (só cria a tabela: quem já usa não perde nada). Apagar a conta fixa apaga os pulos dela. Entra no backup como `billSkips`. |
| DAD-17 | **Orçamento Geral** (1.6, RF-ORC-10): um orçamento especial na tabela `budgets`, com o código de categoria **0** (`GeneralBudget.ID`; nenhuma categoria tem esse número, os códigos começam em 1). Sem migração: vai no backup junto com os outros orçamentos, volta na restauração, fica separado no modo de teste e sai com "Apagar todos os dados". Toda conta por categoria já ignora orçamento sem categoria, inclusive nas versões antigas (que ao restaurar simplesmente não o mostram). |
| DAD-18 | **"Me devem"** (2.0, RF-DIV-10..14): a tabela `debts` ganha a coluna do lado (eu devo ou me devem; quem vem da 1.9 fica com "eu devo") e o lançamento ganha dois tipos novos, "Emprestei" e "Recebi de volta", que não são gasto nem renda (como `DEBT_IN`, DAD-04). Banco **versão 7**, com migração 6→7 automática e teste em `MigrationTest`; backup **versão 3**: as versões antigas recusam o backup novo com a mensagem de sempre ("feito por uma versão mais nova"), em vez de ler um "me deve" como dívida. O backup protegido continua reconhecido pela chave `"cipher":` do envelope (ERR-063), nunca pelo número da versão. No código: a coluna `side` (`DebtSide`: `I_OWE` e `OWED_TO_ME`, com "I_OWE" como valor padrão, que a migração automática põe em todas as dívidas que já existem; `MigrationTest`.`atualizaDa6Para7ComAsDividasEmEuDevo`) e os tipos `TxType.LEND_OUT` ("Emprestei") e `TxType.LEND_IN` ("Recebi de volta"), sempre ligados a quem deve e a uma conta; o backup leva `"side"` em cada dívida, e um da 1.9 (versão 2, sem ele) abre com tudo em "Eu devo" (`ReceivablesDataTest`). Desde a auditoria do backup 6 (ERR-098, ainda antes de publicar o banco 7 e o backup 3), o ajuste da dívida guarda a hora em que foi feito (`debt_adjustments.createdAt`, com o padrão 0, que a migração 6→7 põe nos ajustes de antes: eles só existiam em "Eu devo", onde a ordem não muda nada), para a linha do tempo de quem me deve seguir a ordem em que a pessoa anotou; o backup leva `"createdAt"` em cada ajuste, e um sem ele abre com 0 (`MigrationTest`.`atualizaDa6Para7ComAsDividasEmEuDevo`). |
| DAD-19 | **Ícone da categoria** (2.0, RF-AJU-15 e 16): `categories.icon` guarda a chave de um ícone do Cryo (`restaurant`, `pharmacy`...) ou **"emoji:" e um emoji** (no máximo 24 caracteres). Sem migração: o backup leva o texto como sempre, e as versões antigas, que não conhecem a chave, mostram o ícone padrão. A categoria das dívidas continua achada pelo ícone `debt` e a de "Outros" pelo `more`. |
| DAD-11 | Backup protegido (RF-SEG-03): envelope `{"app":"Cryo","version":3,"exportedAt":…,"cipher":"AES-256-GCM","kdf":"PBKDF2-HMAC-SHA256","iterations":…,"salt":…,"iv":…,"data":…}`; `data` = JSON do backup compactado (gzip) e trancado; o começo legível entra no GCM como dado associado (mexer nele também é recusado). A versão 3 faz a 1.4 dizer "backup de uma versão mais nova". |

---

## 9. Design system (DS)

O detalhe visual (paletas completas, imagens das telas) fica em [`docs/VISUAL.md`](VISUAL.md). Aqui ficam as regras que todo
código segue.

### 9.1 Direção visual 2.0 (1.4): organizado como app de banco, com as cores do Cryo

Referência: a organização do Nubank (cabeçalho colorido, atalhos redondos, seções planas separadas por linhas finas, muito
espaço em branco, números grandes). **As cores são as do Cryo** (azul-gelo `#00677F`, gradiente da marca, Material You), nunca
roxo.

| ID | Regra | Status |
|---|---|---|
| DS-DIR-01 | **Seções, não blocos**: conteúdo em seções planas separadas por uma linha fina; cartões (fundo próprio) só para o que é destaque ou aviso. **Na 1.5**: as seções viram cartões com profundidade sobre um fundo agrupado (DS-PROF-02). | ✅ 1.4 · revisto 1.5 |
| DS-DIR-02 | **Cor com propósito**: a cor do Cryo no cabeçalho do Início, nos atalhos e nos destaques; verde e vermelho só para entrada, saída e alerta. | ✅ 1.4 |
| DS-DIR-03 | **Atalhos à mão**: as ações mais usadas em círculos no topo do Início. | ✅ 1.4 |
| DS-DIR-04 | **Uma pergunta por seção**: cada seção responde uma pergunta ("Como está o mês?") e o "›" leva ao detalhe. | ✅ 1.4 |
| DS-DIR-05 | Todas as telas na direção 2.0 (piloto do Início aprovado em 04/11/2026). | ✅ 1.4 |

### 9.2 Cores (DS-COR)

| ID | Regra |
|---|---|
| DS-COR-01 | Três fontes de cor: papel de parede (Material You, padrão no Android 12+), paleta "gelo" (`ui/theme/Theme.kt`) e cores de significado (`CryoTheme.colors`). Tabelas em VISUAL.md §2. |
| DS-COR-02 | **Nunca cor fixa (`Color(0xFF…)`) numa tela**: sempre `MaterialTheme.colorScheme.*` ou `CryoTheme.colors.*`. Exceção: cores que a pessoa escolhe (paleta de 20 em `DefaultData.Palette`). Conferido por `PrdConformanceTest`. |
| DS-COR-03 | Entrada verde com `+`; saída em listas na cor do texto com `−`, vermelha só nos resumos e quando estoura; nunca só a cor (sempre sinal, ícone ou texto). |
| DS-COR-04 | Cabeçalho do Início: claro → `primary`/`onPrimary`; escuro → `primaryContainer`/`onPrimaryContainer`. |
| DS-COR-05 | Modo de teste: `tertiaryContainer` + ícone de frasco, em qualquer lugar onde apareça. |
| DS-COR-06 | **Paleta de temperatura** (1.7, RF-ANA-02): seis cores para o calendário de calor, do frio ao quente: sem gasto (o tom do cartão), azul-claro, azul, amarelo, laranja e vermelho, cada uma com a cor do número do dia (contraste de 4,5:1 ou mais), no claro e no escuro. Ficam em `CryoTheme.heat` (`ui/theme/Theme.kt`) e não mudam com o papel de parede (são significado, como os tons por prioridade, DS-TOM-01). |
| DS-TOM-01 | **Tons por prioridade** (pedido do Hanry, LA10-1): quatro fundos pastel, brandos, para blocos e cartões inteiros: **alerta** (rosa claro), **atenção** (pêssego claro), **bom** (menta claro) e **informação** (azul-gelo claro); no escuro, os mesmos tons profundos e apagados. Cada tom tem a cor do texto e a do destaque com contraste de 4,5:1 ou mais. Ficam em `CryoTheme.tones` (`ui/theme/Theme.kt`) e não mudam com o papel de parede (são significado, como o verde e o vermelho). |
| DS-TOM-02 | **Só onde há prioridade**: no máximo um ou dois blocos com tom por tela; o resto fica no cartão neutro (efeito de isolamento, DS-PSI). Tom nunca é o único sinal: sempre há ícone ou texto (ACS). A profundidade continua (sombra e fio de luz, DS-PROF). |

### 9.3 Letras (DS-TIPO)

| ID | Regra |
|---|---|
| DS-TIPO-01 | Fonte do sistema (Roboto); SemiBold em títulos; números tabulares (`tnum`). |
| DS-TIPO-02 | Saldo do Início e valor sendo digitado: `displaySmall`. Título de seção: `titleMedium`. Linha de lista: `bodyLarge` + subtítulo `bodySmall` em `onSurfaceVariant`. Tabela completa em VISUAL.md §3. |
| DS-TIPO-03 | Valores sempre com `MoneyText` (uma linha, auto-ajuste, "esconder valores"). |

### 9.4 Formas e espaços (DS-FORMA, DS-ESP)

| ID | Regra |
|---|---|
| DS-FORMA-01 | Cantos: 8 · 12 · **16** (avisos, campos) · **24** (cartões) · 32. Círculos nos atalhos e ícones. |
| DS-ESP-01 | Espaços múltiplos de 4. Margem lateral 16 dp em listas, **20 dp** em seções, formulários e telas de passo. |
| DS-ESP-02 | Botão principal 56 dp, largura total; secundário 52 dp; tudo clicável com pelo menos 48 dp. |

### 9.5 Componentes (DS-COMP)

Estão em `ui/components/`. **Antes de criar um componente, procure aqui**; componente novo = linha nova nesta tabela.

| ID | Componente | Para quê | Status |
|---|---|---|---|
| DS-COMP-01 | `CryoCard` | Destaque com fundo próprio (cantos 24). Na 2.0, só para destaques e avisos. | ✅ |
| DS-COMP-02 | `IconBadge` | Ícone de categoria/conta/cartão em círculo 40 dp com a cor da paleta. | ✅ |
| DS-COMP-03 | `MoneyText` | Qualquer valor na moeda do app. Com `animate = true`, conta até o novo valor quando ele muda (DS-MOV-05). | ✅ · conta ✅ 1.4 |
| DS-COMP-04 | `TxRow` | Linha de movimentação. | ✅ |
| DS-COMP-05 | `SectionTitle` | Título de seção com ação. | ✅ |
| DS-COMP-06 | `Banner` | Aviso, erro ou dica dentro de telas de passo. | ✅ |
| DS-COMP-07 | `Pill` | Status curto ("Paga", "Atrasada"). | ✅ |
| DS-COMP-08 | `UsageBar` | Uso de orçamento/limite/progresso. | ✅ |
| DS-COMP-09 | `EmptyState` | Lista vazia com ação. | ✅ |
| DS-COMP-10 | `AmountField` | Digitar valor (estilo caixa eletrônico). Desde a 2.0, o botão da calculadora no canto (RF-CAL-01, DS-COMP-29). | ✅ |
| DS-COMP-11 | `CategoryGrid` | Escolher categoria. | ✅ |
| DS-COMP-12 | `CryoTopBar`, `ConfirmDialog`, `SwitchRow`, `ChoiceRow`, `DateChooser`, `Segmented`, `Stepper`, `SourceChips`, `FieldLabel`, choosers de cor/ícone/emoji | Peças de formulário e navegação. | ✅ |
| DS-COMP-13 | Gráficos (`Charts.kt`) | Previsão, calendário, fluxo, rosca, barras; desenhados à mão, sem biblioteca. | ✅ |
| DS-COMP-14 | **`CryoSection`** | Seção plana: título `titleMedium` + "›" (a seção inteira é tocável quando leva a outra tela), conteúdo, linha fina embaixo. Margem 20 dp. | ✅ 1.4 |
| DS-COMP-15 | **`Shortcuts` / `Shortcut`** | Atalho redondo: círculo 64 dp `surfaceContainerHigh` com ícone 24 dp e rótulo `labelMedium` embaixo (até 2 linhas); fila com rolagem lateral. | ✅ 1.4 |
| DS-COMP-16 | **`HomeHeader`** | Cabeçalho colorido do Início (DS-COR-04): saudação, olho, engrenagem, saldo em `displaySmall` e patrimônio. | ✅ 1.4 |
| DS-COMP-17 | **`InfoCard`** | Aviso discreto: fundo `surfaceContainerLow`, cantos 16, ícone colorido pelo tipo (vermelho atrasado, âmbar vencendo), texto e "›". | ✅ 1.4 |
| DS-COMP-18 | **`CryoListRow`** | Linha de lista plana: ícone à esquerda, título e subtítulo, valor ou ação à direita, toque opcional; conteúdo extra embaixo (barra de uso). Margem 20 dp. | ✅ 1.4 |
| DS-COMP-19 | **`HeroBlock`** | Destaque plano no topo das telas de detalhe (conta, cartão, dívida, investimento): valor principal em `displaySmall` e informações abaixo, sem cartão em volta. | ✅ 1.4 |
| DS-COMP-20 | **`FlatItem`** | Item plano tocável das listas de Planejar, Dívidas e Análises, com opção de aparecer apagado (pago, arquivado). | ✅ 1.4 |
| DS-COMP-21 | **`PageDots`** | Pontos de página (passeio): o da página atual vira uma pílula na cor do Cryo, com a largura animada; lido como "Página 2 de 5". | ✅ 1.4 |
| DS-COMP-23 | **`Depth`** (`ui/components/Depth.kt`) | Peças da profundidade (DS-PROF): `Modifier.depthCard()` (cartão com sombra suave e fio de luz), `Modifier.groupedRow()` (linha de lista agrupada: só a primeira e a última com cantos), `Modifier.raised()` (volume de círculos e botões), `CryoBadge` (o ícone dentro do app), `BottomBarSurface` (barra de ação fixa elevada), `rememberHaptics()` (vibrações com nome: confirmar, recusar, ligar/desligar, tique, toque). As cores do fundo agrupado, dos cartões, das sombras e do cabeçalho ficam em `CryoTheme.depth` (`ui/theme/Theme.kt`). | ✅ 1.5 |
| DS-COMP-24 | **`CryoButton`** | Botão principal com volume (DS-PROF-05); mesmos parâmetros do `Button`. | ✅ 1.5 |
| DS-COMP-25 | **Gráficos do motor** (`ui/components/Charts.kt`) | `ForecastChart` com a faixa (P10–P90) e a linha do mais provável; `ProjectionChart` (saldo dos próximos meses, faixa, dia mais apertado marcado); `ScoreRing` (anel da nota de 0 a 100, cor pela faixa). Todos aparecem com o movimento DS-MOV e têm descrição para leitor de tela. | ✅ 1.5 |
| DS-COMP-26 | **Tela de eco** (`ui/tx/VoiceSheet.kt`) | Folha de voz (RF-VOZ-08): estado e nome do ouvido no topo; palavras que entram subindo com brilho; microfone com volume que cresce com a voz e solta um anel por sílaba (finito); cartõezinhos do que foi entendido, com mola; com vários lançamentos, um cartão por lançamento. O eco encolhe depois de "Entendi". | ✅ 1.5 |
| DS-COMP-27 | **`CryoTile`** (`ui/components/Tiles.kt`, DS-BLOCO) | O bloco: um retângulo quase quadrado (um pouco mais alto que largo), cantos de 24 dp, em grade de duas colunas com 12 dp entre eles (`TileGrid`); ícone, título curto, um número e uma linha; tom opcional (DS-TOM); tocar abre a tela completa ou a folha. Também como botão-bloco (`TileButton`): ícone, título e uma linha, para ações secundárias. |
| DS-COMP-28 | **`Expandable`** (`ui/components/Tiles.kt`, DS-EXP) | Resumo de uma linha com a setinha; tocar abre o conteúdo ali mesmo (e a setinha gira); com "Remover animações", abre sem movimento. |
| DS-COMP-22 | **`Motion`** (`ui/components/Motion.kt`) | Tempos, curvas e transições do DS-MOV num lugar só: transições de tela e de aba, `animateMoney`, `rememberAppear` (0 → 1 uma vez, ao aparecer), `pressScale`. Animação nova usa estas peças. | ✅ 1.4 |
| DS-COMP-29 | **`CalculatorSheet`** (`ui/components/CalculatorSheet.kt`, 2.0) | A calculadora do campo de valor (RF-CAL) numa `CryoSheet`: o rótulo do campo; a caixa da conta (`surfaceContainerHigh`, cantos `shapes.large`) com a conta digitada em `headlineSmall` e o resultado em `headlineLarge`, que encolhem para caber numa linha (a conta longa perde o começo, nunca o fim); a linha do porquê na cor de erro; o teclado em 4 colunas, com 8 dp entre as teclas (cantos de 18 dp; os números em `surfaceContainerHighest`, os sinais em `secondaryContainer`, o limpar em `tertiaryContainer`; o + com duas alturas e o 0 com duas larguras; no mínimo 56 dp de altura, crescendo com a fonte), sempre da esquerda para a direita; embaixo, o `CryoButton` "Usar R$ X". | ✅ 2.0 |
| DS-COMP-30 | **`CategoryBadge`** (`ui/components/CategoryIcons.kt`, 2.0) | O ícone da categoria em todo o app: a chave de um ícone do Cryo vira o `IconBadge` de sempre; um emoji ("emoji:…", RF-AJU-16) vira um molde no filtro B (`EmojiIcon.toneAlpha`), recortado rente e desenhado em 46% do círculo (o espaço que os ícones do Material ocupam de verdade), na cor do ícone (`forBadge`), no mesmo círculo. Os moldes ficam só na memória (os 48 últimos), nunca em arquivo. Sem desenho possível, o ícone padrão. | ✅ 2.0 |
| DS-COMP-31 | **`IconPickerSheet`** (`ui/components/CategoryIcons.kt`, 2.0) | A folha "Escolher o ícone" (RF-AJU-15 e 16) numa `CryoSheet`: o título; o cartão "Usar um emoji" (com volume, cantos de 16 dp), que abre o campo, a prévia de 56 dp e o `CryoButton` "Usar este emoji"; os 10 grupos, cada um com o título (lido como título pelo leitor de tela) e os ícones em círculos de 42 dp, o escolhido com o anel de 2 dp na cor do Cryo. | ✅ 2.0 |
| DS-COMP-32 | **Tocador de demonstração** (`ui/learn/DemoPlayer.kt`, 2.0) | O mini-filme das lições (RF-GUI-09): o palco (cantos de 28 dp, `surfaceContainerHigh` com o fio `outlineVariant`) com a cena em miniatura; a câmera, que aproxima e desliza suave sem mostrar o que fica fora da cena; o dedo (uma mão de 50 dp com o contorno claro e a sombra, que encolhe ao tocar e solta um anel na cor do tema); a barrinha dos passos (segmentos de 4 dp, o atual enchendo); a legenda em `titleMedium`, de 2 a 3 linhas; os controles (voltar um passo, pausar e continuar num botão de 56 dp, ver de novo); no fim, "Ver de novo" e o `CryoButton` "Ir para"; parados, "Anterior" e "Próximo". Uma linha do tempo só, que termina (DS-MOV-10). | 🟡 2.0 |

### 9.6 Padrões de tela (DS-PAD)

| ID | Padrão |
|---|---|
| DS-PAD-01 | **Tela de aba**: título grande ou cabeçalho; conteúdo rolando; barra de abas. Início: DS-COMP-16 + DS-COMP-15 + seções DS-COMP-14. |
| DS-PAD-02 | **Tela interna**: `CryoTopBar` com voltar; ação principal fixa embaixo (`Surface` com `tonalElevation = 3.dp` + botão 56 dp, `navigationBarsPadding()` e `imePadding()`). |
| DS-PAD-03 | **Edição rápida**: folha que sobe de baixo, sempre a `CryoSheet` (`ui/components/Sheet.kt`, sobre o `ModalBottomSheet`), aberta por inteiro, título `titleLarge`, botão principal e "Cancelar" contornado. A folha nunca entra embaixo da barra de status: quando o conteúdo quase enchia a tela, a folha e a margem da barra de status se reajustavam uma por causa da outra sem parar (ERR-059). |
| DS-PAD-04 | **Passo a passo**: círculo 64 dp com ícone, título `headlineSmall`, texto, cartões, botão fixo. |
| DS-PAD-05 | **Confirmação**: título em pergunta, consequência, botão com o verbo. |
| DS-PAD-06 | **De ponta a ponta**: barras do sistema transparentes; `Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0))`. |
| DS-PAD-07 | **Toda tela nova tem imagem** em teste (`ScreensTest` ou o teste do fluxo), em claro, escuro e Material You quando for tela de aba. |

### 9.7 Ícones e marca (DS-ICO)

| ID | Regra |
|---|---|
| DS-ICO-01 | Material Icons estilo **Rounded** (`Icons.Rounded.*`; setas `Icons.AutoMirrored.Rounded.*`). |
| DS-ICO-02 | **Ícone do app (G4, 1.5)**: o mesmo fundo em degradê `#0A4F66 → #29B6D6`; o **C quadrado** (hexágono aberto) agora **dourado** (`#FFD866 → #F0A81E`), com **espessura** (a parte de baixo em `#B9780A`) e um **fio de luz** nas arestas de cima; **sem a estrela** (ela lembra o símbolo de "recurso de IA"). Escolhido em 07/11/2026 depois de comparar 11 desenhos com a pesquisa de psicologia da atenção (cor quente no azul = ponto que puxa o olho; continuidade com o C que as pessoas já conhecem). Até a 1.4: C branco com estrela. |
| DS-ICO-03 | **Versões do ícone**: ícone adaptativo (`ic_launcher_background` + `ic_launcher_foreground`); **monocromático** só com o C (ícones temáticos do Android 13+); **notificação** só com o C, branco; **`ic_cryo_badge`**: o ícone completo (fundo + C dourado), usado dentro do app onde a marca aparece (apresentação, bloqueio, Sobre); **`ic_cryo_mark`**: só o C dourado com volume (banner da loja). |
| DS-ICO-04 | **Loja**: `icon.png` 512 × 512 e `featureGraphic.png` (en-US e pt-BR) gerados por `StoreAssetsTest` a partir dos mesmos desenhos. |
| DS-ICO-05 | O dourado do ícone é a cor da **marca** (`CryoTheme.colors.gold`): aparece no símbolo e em celebrações (meta concluída), **nunca** como cor de entrada ou saída de dinheiro (DS-COR-03). |
| DS-ICO-06 | **Ícones por cor (1.8, RF-ICO-01)**: o mesmo C quadrado dourado sobre um fundo em degradê na cor de cada tema pronto, com as claridades do degradê do Gelo (31 → 68, a mesma conta de cor do app); nas cores quentes, perto do dourado (Âmbar e Coral), o degradê fica mais fundo para o C continuar à vista. O de **Natal** em verde-pinheiro com um gorro vermelho no C e flocos de neve; o de **Réveillon** em azul-noite com o C dourado e fogos nos cantos. Todos gerados por `tools/icones/make_icons.py` a partir do mesmo desenho (o fundo, o ícone adaptativo e o selo de dentro do app, `ic_cryo_badge_<cor>`), com a camada monocromática de sempre. Cada um é um `activity-alias` no manifesto; só um fica ligado. O Gelo continua sendo o ícone de sempre (`ic_launcher`). |

### 9.8 Movimento (DS-MOV)

Pedido do Hanry (05/11/2026): animações suaves ao navegar e usar o Cryo. **Direção**: o movimento é suave e tem propósito:
mostra de onde a tela veio, para onde foi e o que mudou; nunca enfeita, nunca faz a pessoa esperar.

| ID | Regra | Status |
|---|---|---|
| DS-MOV-01 | **Tempos e curvas**: curta 150 ms (toque, algo pequeno que aparece ou some), média 300 ms (trocar de tela, abrir uma parte), longa 600 ms (números e gráficos). Curvas "emphasized" do Material 3. Tudo vem de `Motion` (DS-COMP-22). | ✅ 1.4 |
| DS-MOV-02 | **Abrir e voltar telas**: a tela interna entra deslizando um pouco da direita com fade; ao voltar, sai para a direita e a anterior volta da esquerda (eixo X do Material). | ✅ 1.4 |
| DS-MOV-03 | **Trocar de aba**: "fade through": a aba atual some rápido e a nova aparece com fade, crescendo de leve (94% → 100%). | ✅ 1.4 |
| DS-MOV-04 | **Barra de abas**: some e volta deslizando, junto com a troca de tela, quando se entra e sai de uma tela interna. | ✅ 1.4 |
| DS-MOV-05 | **Números que mudam**: o saldo e o patrimônio do Início contam até o novo valor quando ele muda (depois de um lançamento, por exemplo). Na primeira vez aparecem prontos. O número que fica é sempre o exato. | ✅ 1.4 |
| DS-MOV-06 | **Barras e gráficos**: ao aparecer, as barras de uso crescem até o valor, a linha da previsão se desenha da esquerda para a direita, a rosca gira até as fatias e as barras dos meses sobem. Quando o valor muda, vão até o novo valor. | ✅ 1.4 |
| DS-MOV-07 | **Listas**: itens que entram, saem ou mudam de lugar no Extrato deslizam e aparecem com fade. | ✅ 1.4 |
| DS-MOV-08 | **Toque**: os atalhos do Início encolhem de leve (92%) ao toque e voltam. | ✅ 1.4 |
| DS-MOV-09 | **Passos e partes**: a apresentação desliza para a frente ao avançar e para trás ao voltar; a barra de progresso anda suave; partes de um formulário que aparecem (ex.: dados do cartão na apresentação) se abrem com a altura animada. Da apresentação para o app, fade. | ✅ 1.4 |
| DS-MOV-10 | **Limites**: nenhuma animação infinita (só o indicador de "carregando", que já é do sistema); animação só com as APIs de animação do Compose, que seguem "Remover animações" (nunca `delay()` para animar); o **bloqueio aparece e some sem animação** (o app bloqueado não pode ficar à vista nem por um instante, RF-BLQ). | ✅ 1.4 |

### 9.9 Profundidade (DS-PROF)

Pedido do Hanry (07/11/2026): o mesmo "volume" do ícone dentro do app, para a pessoa sentir que usa um app **bem construído,
com peso de app de iPhone**. **Direção**: profundidade discreta e consistente, com a mesma luz do ícone (vinda de cima): o que é
importante parece um objeto que se pode tocar; nada de brilho exagerado, reflexo, textura ou imitação de material.

| ID | Regra | Status |
|---|---|---|
| DS-PROF-01 | **Luz de cima**: superfícies de destaque têm degradê sutil (mais claro em cima), um **fio de luz** de 1 dp no topo e **sombra suave** embaixo (larga e clara, nunca uma borda escura). Tudo pelas peças de `Depth` (DS-COMP-23). | ✅ 1.5 |
| DS-PROF-02 | **Fundo agrupado e cartões**: a tela tem um fundo "agrupado" (cinza-gelo no claro, quase preto no escuro) e o conteúdo fica em **cartões** (branco no claro, cinza-grafite no escuro), cantos 24, margem 16 dp, sombra suave, como as listas agrupadas do iPhone. Seções (`CryoSection`), itens (`FlatItem`), destaques (`HeroBlock`), avisos (`InfoCard`) e listas de movimentações viram cartões. Funciona também com as cores do papel de parede (Material You). | ✅ 1.5 |
| DS-PROF-03 | **Cabeçalho do Início** com o degradê do ícone (`#0A4F66 → #168FAD`, no escuro mais fundo), um brilho suave atrás do saldo e cantos de baixo arredondados (28 dp) com sombra: o cabeçalho "pousa" sobre a tela. Com Material You, o degradê vem das cores do papel de parede. | ✅ 1.5 |
| DS-PROF-04 | **Atalhos com volume**: círculo com degradê, fio de luz e sombra suave; encolhem ao toque com **mola** e vibração leve. | ✅ 1.5 |
| DS-PROF-05 | **Botão principal** (`CryoButton`): degradê da cor principal (mais claro em cima), fio de luz, sombra colorida suave, encolhe ao toque com mola e vibra ao confirmar. Botões de apagar e secundários continuam sem volume (o volume chama para a ação principal). | ✅ 1.5 |
| DS-PROF-06 | **Barra de abas** elevada: cor dos cartões, fio de luz no topo e sombra para cima; troca de aba com vibração de "tique". | ✅ 1.5 |
| DS-PROF-07 | **Vibração ao toque** (como no iPhone): confirmar (salvar, importar), ligar/desligar (interruptores), tique (abas, segmentos, passos do passeio), toque nos atalhos. Pelo `HapticFeedback` do sistema, que segue o ajuste "vibração ao toque" do celular; **sem permissão nova** (RNF-PRIV-03). | ✅ 1.5 |
| DS-PROF-08 | **Molas**: toques e pequenas mudanças (encolher, crescer) usam mola, não tempo fixo; com "Remover animações", nada se move (ACS-08). | ✅ 1.5 |
| DS-PROF-09 | **Números com peso**: saldos e totais em `SemiBold` com algarismos de largura igual (`tnum`) e espaçamento levemente fechado nos números grandes. | ✅ 1.5 |

### 9.10 Blocos, resumo e psicologia da atenção (DS-BLOCO, DS-EXP, DS-PSI) — 21/11/2026

Pedido do Hanry (LA10): englobar tudo o que o app ganhou sem peso visual e cognitivo, com base no que se sabe sobre como a
mente lê uma tela.

| ID | Regra |
|---|---|
| DS-BLOCO-01 | **Blocos em vez de listas longas**: o que é resumo vira bloco (DS-COMP-27) em grade de duas colunas; uma pergunta por bloco, um número por bloco. |
| DS-BLOCO-02 | **Botões-bloco**: ações secundárias (planejar pela renda, painel do mês, o que se repete) viram botões-bloco largos com ícone, título e uma linha, nunca um cartão de texto. |
| DS-EXP-01 | **Resumo primeiro**: texto que explica (como o Cryo calculou, o que fica fora, o porquê) começa fechado, numa linha com setinha (DS-COMP-28), ou num toque que abre a tela completa. Nada de parágrafo aberto por padrão. |
| DS-PSI-01 | **Carga cognitiva**: cada tela tem poucos blocos visíveis de uma vez e cada bloco responde uma pergunta. Detalhe só quando pedido (**revelação progressiva**). |
| DS-PSI-02 | **Posição serial e hierarquia**: o mais importante primeiro (o saldo, o fim do mês, o que pede atenção); comparações rápidas (6 meses) perto do topo. |
| DS-PSI-03 | **Isolamento (efeito Von Restorff)**: a cor de prioridade só no que pede atenção (DS-TOM-02); se tudo é colorido, nada chama o olho. |
| DS-PSI-04 | **Agrupamento (Gestalt: proximidade, região comum, semelhança)**: coisas do mesmo tipo juntas, num mesmo cartão ou grade, com a mesma forma; tipos diferentes em grupos separados por espaço e título. |
| DS-PSI-05 | **Lei de Hick**: menos escolhas à vista de uma vez; o resto atrás de um toque. **Lei de Jakob**: o que todo mundo já conhece (o sino = avisos, a setinha = abrir). **Lei de Fitts**: blocos e botões grandes, toque de 48 dp ou mais. **Reconhecer em vez de lembrar**: ícone e palavra juntos. |
| DS-PSI-06 | **Calma**: avisos não disputam o Início (RF-INI-20); o que é novo e importante aparece uma vez, no momento certo, e depois fica na central. |

## 10. Conteúdo e acessibilidade

### 10.1 Textos (TXT)

| ID | Regra |
|---|---|
| TXT-01 | Português do Brasil, "você", frases curtas, palavras do dia a dia ("conta fixa", não "recorrência"). Sem termos técnicos fora do modo desenvolvedor. |
| TXT-02 | Botão = verbo ("Importar 11 movimentações", "Salvar"). |
| TXT-03 | Erro = o que aconteceu + o que fazer. |
| TXT-04 | Aviso explica a consequência. |
| TXT-05 | Confirmação: título pergunta, texto diz o que acontece, botão repete o verbo. |
| TXT-06 | Plural certo ("1 movimentação" / "2 movimentações"). |
| TXT-07 | Dinheiro no formato da língua e da moeda (RF-MOE-04); com sinal, `+` e `−` (menos de verdade) antes do valor, com espaço que não quebra; resumido (RF-MOE-06); escondido com o símbolo da moeda e `••••`. Tudo em `domain/Format.kt`. Exemplo em pt-BR: `R$ 1.234,56`, `− R$ 10,00`, `R$ 1,2 mil`, `R$ ••••`. |
| TXT-08 | Datas no jeito da língua (RF-LNG-05). Em pt-BR: "Segunda-feira, 5 de outubro", "05/10", "05/10/2025", "vence em 5 dias", "hoje", "amanhã". |
| TXT-09 | Tradução: a base é `values/strings.xml` (pt-BR). Mesmo tom em todas as línguas (próximo, simples, sem jargão; tratamento informal onde é o costume: "tú", "du", "tu"; formal-cortês no japonês, coreano e hindi). Nome "Cryo" e slogan traduzidos pelo sentido. |

### 10.2 Acessibilidade (ACS)

| ID | Regra |
|---|---|
| ACS-01 | Todo botão só com ícone tem `contentDescription`. |
| ACS-02 | Títulos de seção marcados como cabeçalho (`semantics { heading() }`). |
| ACS-03 | Interruptores e caixas: linha inteira tocável e estado descrito; caixa separada da linha tem descrição própria. |
| ACS-04 | Valor escondido é lido como "Valor escondido". |
| ACS-05 | Contraste das cores de significado no claro e no escuro; nunca só a cor. |
| ACS-06 | Textos crescem com a fonte do sistema; valores com auto-ajuste. |
| ACS-07 | Alvo de toque mínimo 48 dp. |
| ACS-08 | **Remover animações**: com a opção do Android ligada (Acessibilidade › Remover animações, ou escala de animação 0), tudo aparece direto no estado final, inclusive o passeio (DS-MOV-10, RF-TOUR-06). |

---

## 11. Processo de criação e manutenção

### 11.1 Ciclo de vida de uma mudança (PRC-01)

Toda mudança, de um texto a uma tela nova, passa por estes passos, nesta ordem:

```
1 Pedido ──▶ 2 PRD ──▶ 3 Aprovação ──▶ 4 Código ──▶ 5 Testes ──▶ 6 Revisão ──▶ 7 APK ──▶ 8 Teste do Hanry ──▶ 9 Publicação ──▶ 10 Fechamento
```

| Passo | O que acontece | Quem | Pronto quando |
|---|---|---|---|
| 1. Pedido | Ideia, problema ou relato (Hanry ou issue no GitHub). | Hanry / qualquer pessoa | Descrito em uma frase. |
| 2. PRD | Requisito novo (ID novo) ou alterado, com critério de aceite e status 🔵. Mudança visual: regra DS. | Claude | PRD atualizado no mesmo branch. |
| 3. Aprovação | O Hanry aprova o requisito (e, se visual, a imagem). | Hanry | Status passa a 🟡 com a versão. |
| 4. Código | Implementação seguindo o PRD; comentários em português explicando o porquê; cita o ID quando a regra não é óbvia. | Claude | Compila. |
| 5. Testes | Teste para cada critério de aceite que dá para testar; tela nova com imagem (DS-PAD-07); correção de defeito com teste que falha no código anterior. | Claude | `./gradlew testDebugUnitTest` passa, incluindo `PrdConformanceTest`. |
| 6. Revisão | Releitura do diff contra o PRD e a checklist PRC-04; para versões, revisão independente. | Claude | Nenhum achado aberto. |
| 7. APK | De clone limpo, assinado, conferido (PRC-06). | Claude | SHA-256 do certificado confere. |
| 8. Teste do Hanry | Instala por cima (com backup antes) e testa. | Hanry | "Pode publicar". |
| 9. Publicação | PRC-05. | Claude, com o "pode" do Hanry | Release no GitHub; F-Droid pega sozinho. |
| 10. Fechamento | Status ✅ com a versão; CHANGELOG; histórico do PRD; CLAUDE.md "Onde estamos". | Claude | Tudo atualizado. |

### 11.1a Lotes de alterações (PRC-11)

Pedido do Hanry (18/11/2026): as ideias de mudança chegam primeiro em **listas**, para serem organizadas antes de qualquer
desenvolvimento.

- **Nome**: `LA<n> - <versão>` (Lote de Alterações no App, número n desta versão). Ex.: "LA1 - 1.6".
- **Numeração automática**: a menos que o Hanry diga o número, o Claude separa cada tipo de pedido num lote próprio e numera
  sozinho ("alteração num botão" = LA3 - 7.7; "adicionar o chinês tradicional" = LA4 - 7.7).
- **Pouco esforço para anotar**: anotar um lote é simples e rápido (o modelo de base, ou no máximo o seguinte); o esforço
  grande fica para a DLA e o desenvolvimento.
- **Origem**: cada item guarda de onde veio (o Hanry, um issue do GitHub, quem usa).
- **Anotar, não fazer**: o lote é anotado e fica esperando; nada é desenvolvido até a DLA.
- **Duas portas, cada uma com o ok explícito do Hanry** (reforçado em 22/11/2026, depois de uma falha crítica): (1) **LA →
  DLA** só quando o Hanry disser que a lista está fechada e pode ir para a DLA (ele pode ainda ter itens para acrescentar);
  (2) **DLA → desenvolvimento** só quando ele aprovar a DLA. Uma lista de LAs, sozinha, **nunca** autoriza a DLA nem o
  código. Na dúvida, perguntar e esperar: isso evita gastar esforço (e tokens) sem necessidade.
- **Ordem por criticidade**: primeiro os **defeitos**, depois as **ideias novas**, por último os **ajustes pequenos** (os
  necessários, mas não tão importantes). Isso economiza esforço.
- **Fluxo**: **LA → DLA → desenvolvimento** (o ciclo normal do PRC-01, a partir do passo 2).
- **DLA** (Discussão da Lista de Alterações): com os lotes na mão, cada item passa por uma sabatina — o que exatamente é
  pedido, o que o código já faz, alternativas, riscos — e as dúvidas vão para o Hanry antes de seguir. Só o que sai aprovado
  da DLA vira requisito no PRD.
- **Liberar**: o Hanry diz quais lotes seguem e em que versão ("faça tudo na 1.6").
- **Fechar**: cada item vira um requisito com ID (origem LA<n>-<item>) e segue o PRC-01 até a publicação.

**Alteração Direta — AD (PRC-12)** (pedido do Hanry, 24/11/2026: "como um decreto"):

- **O que é**: uma mudança que o Hanry manda fazer **direto**, sem passar por LA nem por DLA. Não há discussão do modelo: o
  Claude segue só com o contexto que está escrito na AD.
- **Formato**: lista, como as LAs: `AD<n> - <versão>: <o que mudar>` (número n desta versão, contado pelo Claude se o Hanry não
  disser). Exemplo do formato dado pelo Hanry: "AD1: Mudar a linguagem do aplicativo para Flutter" — é só um exemplo de como
  escrever, não um pedido.
- **O que continua valendo**: cada AD vira um requisito com ID (origem AD<n>), com testes, `docs/ERROS.md` quando corrige um
  defeito, os textos nas 14 línguas e o APK de teste antes de qualquer push. As regras de ouro também (sem internet, o cuidado
  com os dados de quem já usa, a chave de assinatura, commit só com o "pode salvar"): se uma AD esbarrar numa delas, o Claude
  avisa antes de fazer, numa frase só.

### 11.1b Lotes LA9 a LA13 (21/11/2026) e a DLA

Origem: o Hanry, na conversa de 21/11/2026 ("visualmente o app está bagunçado"), liberando tudo na **1.6** e pedindo o APK no
fim. Os pedidos, separados por tipo (PRC-11):

- **LA9 - 1.6** (ideia nova): "O Cryo percebeu" lotando o app; aparecer só em momentos oportunos; uma central de notificações
  importantes com um sino clicável no Início. → RF-INI-19, RF-INI-20, TELA-CENTRAL.
- **LA10 - 1.6** (ideia nova): cores um pouco diferentes para dar visibilidade por prioridade (brandas, pastel, sem perder a
  profundidade); botões e quadrados quase retangulares na vertical, com cantos arredondados; textos longos resumidos com uma
  setinha para expandir, ou um toque que leva à tela completa; tudo baseado em psicologia da mente humana, para o app ficar
  mais "palatável". → DS-TOM, DS-BLOCO, DS-EXP, DS-PSI, RF-INI-21.
- **LA11 - 1.6** (defeito de produto + ajustes): Análises bagunçada. Previsão do fim do mês sem cenários hipotéticos, com
  precisão e realidade ("Com o dia a dia" e "Só o certo" viram uma coisa só: renda contra despesas, com contas fixas, metas,
  dívidas e despesas variáveis, prevendo conforme as despesas entram); "Como vou fechar o ano?" fica como está; tirar
  "Previsão de metas" e "O que se repete"; Fluxo do dinheiro em blocos separados; "Últimos 6 meses" mais em cima.
  → RF-PRV-10, RF-PRV-11, RF-ANA-07.
- **LA12 - 1.6** (ideia nova + ajustes): Planejar bagunçado. Orçamentos em caixas, não em lista; um orçamento **Geral**
  (quanto se pode gastar da renda; os outros seguem o Geral); "Planejar pela renda" como botão resumido.
  → RF-ORC-10, RF-ORC-11, RF-FIX-13, RF-MET-07, DAD-17.
- **LA13 - 1.6** (ajuste): Ajustes separados por tipo; a voz resumida, abrindo só quando tocada (ou numa segunda tela).
  → RF-AJU-13, RF-VOZ-16, TELA-VOZ.

**DLA (sabatina dos itens)** — o que o código fazia, a alternativa escolhida e o porquê:

1. *Percepções e avisos.* Antes: até 2 percepções e todos os avisos no meio do Início, e 5 percepções em Análises. Escolha:
   tudo na central (sino com o número do que é importante e ainda não foi visto); no Início, **um destaque só**, o mais
   importante e novo (efeito de isolamento: o que é único chama o olho; muitos avisos viram ruído e ninguém lê nenhum).
   "Visto" é guardado como código HMAC da chave do aviso (RF-SEG-02), nunca o texto.
2. *Cores.* Antes: só verde, vermelho e âmbar nos números. Escolha: quatro tons pastel de fundo (alerta, atenção, bom,
   informação) só nos blocos que pedem prioridade, no máximo um ou dois por tela; o resto continua no cartão neutro. Os tons
   são de significado (como o verde e o vermelho), por isso não mudam com o papel de parede.
3. *Fim do mês.* Antes: 2.000 cenários com faixa de 80%, avulsas ligadas pelo histórico, acerto do passado e o planejado
   nos orçamentos. Escolha (o pedido, palavra por palavra): **renda − despesas**, só o real e o fixo. "Renda fixa que
   ainda vem" = contas fixas de entrada em aberto, entradas agendadas e o que entra todo mês e ainda não veio (o salário que
   o Cryo reconhece pelo histórico; sem ele, a pessoa cadastra a conta fixa de entrada). "Metas" = o que já foi guardado no
   mês + o que falta guardar neste mês para as metas com prazo (é um compromisso da pessoa, não um palpite). O previsor
   (RF-PRV) continua por dentro, no ritmo das categorias, nos avisos de ritmo e no ano.
4. *Geral.* Um orçamento especial de código 0 na mesma tabela dos orçamentos (DAD-17): sem migração, vai e volta no
   backup com os outros, e as contas por categoria (e as versões antigas) já ignoram orçamento sem categoria. A
   sugestão sai da renda fixa menos as metas do mês; a pessoa sempre escolhe (PRI-09).
5. *Blocos.* Grade de duas colunas no Início, nos orçamentos e nas metas; cada bloco responde uma pergunta e abre a tela
   completa. Ações de cada meta (Guardar, Retirar) passam para a folha da meta, aberta pelo bloco.
6. *Ajustes.* As seções já existiam; o que misturava era "Registro rápido" (conta principal, categorias e voz juntos) e a
   explicação longa dos dados. Escolha: um grupo por tipo, cada linha com uma frase; a conta principal numa folha; a voz
   numa linha que abre Ajustes › Voz.

### 11.1c Lotes LA1 a LA12 da 1.7 (22 e 23/11/2026) e a DLA

> **Falha de processo (22/11/2026):** estes lotes foram anotados, a DLA abaixo foi escrita pelo Claude sozinho e tudo foi
> desenvolvido **sem o ok do Hanry** para a DLA (ele ainda tinha informações novas para a 1.7). A DLA abaixo **não está
> aprovada**: será refeita com os itens novos, e o código já feito fica parado, sem commit, até lá (PRC-11, as duas portas).
> **Resolvido em 23/11/2026:** o Hanry fechou a lista (12 lotes), liberou a DLA e aprovou as respostas abaixo.

Origem: o Hanry, na conversa de 22/11/2026, depois de publicar a 1.6 ("essas são as LAs para a versão 1.7, serão de
melhorias pequenas e resolução de bugs como travamentos, se encontrar"). Os pedidos, separados por tipo e na ordem de
criticidade (PRC-11: primeiro os defeitos, depois as ideias novas, por último os ajustes):

Lista reorganizada em 23/11/2026 (pedido do Hanry), por criticidade: defeitos, ideias novas, ajustes. "Feito" = já está no
código antes da DLA (falha de processo acima); a DLA de 23/11/2026, logo abaixo, decidiu o que fica.

*Defeitos*
- **LA1 - 1.7** (Hanry): resolver travamentos, se aparecerem. → RNF-EST-01, ERR-067 a ERR-069. *Feito.*
- **LA2 - 1.7** (issue #6, serrq): "app lock doesn't run at all" — o bloqueio não funciona na 1.6 (Motorola G86, Android 16).
  → RF-BLQ-02, RF-BLQ-08, ERR-070. *Feito depois da DLA (23/11/2026).*

*Ideias novas*
- **LA3 - 1.7** (Hanry): tocar numa parte do fluxo do dinheiro leva às movimentações daquela categoria. → RF-ANA-10,
  RF-EXT-12. *Feito.*
- **LA4 - 1.7** (Hanry; revisto em 23/11/2026): o funil como uma das vistas do fluxo (Barras ou Funil, à escolha). O funil
  redesenhado ficou feio: **voltar ao desenho anterior** e só deixá-lo mais bonito (talvez saltado ou em 3D, talvez com o
  fundo clicável). → RF-ANA-09. *Feito depois da DLA (23/11/2026): a escolha Barras | Funil ficou, e o funil foi refeito com
  cara de funil, saltado e clicável.*
- **LA5 - 1.7** (issue #5, serrq): importar o banco de dados do xpenc, mesmo criptografado. *Vai para a 1.8 (DLA).*
- **LA6 - 1.7** (issue #7, serrq): proteção contra print (captura de tela), com uma chave para ligar e desligar. → RF-BLQ-07.
  *Feito depois da DLA (23/11/2026).*
- **LA7 - 1.7** (Hanry): passar de uma aba para outra arrastando para os lados, como os gestos do iOS e do Android.
  → RF-GES-01..03. *Feito depois da DLA (23/11/2026).*
- **LA8 - 1.7** (Hanry): a pessoa edita a disposição dos blocos livremente (decide o que fica e onde). → RF-ORG-01..05.
  *Feito depois da DLA (23/11/2026).*
- **LA9 - 1.7** (Hanry): widget na tela inicial do celular, com o conteúdo à escolha da pessoa e redimensionável.
  → RF-WID-01..07. *Feito depois da DLA (23/11/2026).*

*Ajustes*
- **LA10 - 1.7** (Hanry): a saúde financeira sempre no topo de Análises. → RF-ANA-08. *Feito.*
- **LA11 - 1.7** (Hanry): o fluxo do dinheiro numa caixa só, para se ver que tudo pertence a ele. → RF-ANA-09. *Feito.*
- **LA12 - 1.7** (Hanry): o calendário de calor nas cores da temperatura (azuis no pouco gasto; depois amarelo, laranja e
  vermelho). → RF-ANA-02, DS-COR-06. *Feito.*

**DLA aprovada pelo Hanry em 23/11/2026** ("tudo na 1.7", menos a LA5):

- **LA1** (travamentos): mantém. → RNF-EST-01, ERR-067 a ERR-069.
- **LA2** (o bloqueio, issue #6): o Hanry explicou o defeito: (1) o app bloqueia só uma vez e fica aberto depois de
  desbloqueado (só voltava a pedir depois de 1 minuto fora); (2) não impede a captura de tela quando bloqueado (tela
  preta, como na Netflix ou nos apps de banco). Solução: opções de **bloquear de novo** na hora ou depois de um tempo
  (RF-BLQ-02, RF-BLQ-08) e uma **chave de modo privacidade** com o bloqueio ligado (RF-BLQ-07). → ERR-070.
- **LA3** (toque no fluxo): mantém. → RF-ANA-10, RF-EXT-12.
- **LA4** (o funil): ficam as duas vistas, Barras e Funil, mas o funil da 1.7 ficou feio: ele deve ter **cara de funil
  mesmo**, saltado e clicável. → RF-ANA-09 revisto.
- **LA5** (xpenc, issue #5): o Hanry vai conversar com quem pediu; fica para a **1.8**.
- **LA6** (proteção contra print, issue #7): aprovada, junto com a LA2 (a chave do modo privacidade, que começa desligada).
- **LA7** (arrastar entre abas): como proposto, também nas partes de Planejar, com **uma borda de uso maior** para não
  brigar com o voltar do sistema. → RF-GES-01..03.
- **LA8** (organizar os blocos): como proposto, **em todas as telas** de blocos. → RF-ORG-01..05.
- **LA9** (widget): a biblioteca nova (Glance) está aceita, desde que o F-Droid aceite também. O widget mostra os valores
  **mesmo com o bloqueio** ("é sinal claro de que a pessoa abre mão da privacidade pela conveniência"), e precisa ficar
  bonito. → RF-WID-01..07.
- **LA10, LA11 e LA12**: mantêm. → RF-ANA-08, RF-ANA-09, RF-ANA-02, DS-COR-06.

Escolhas do Claude dentro do que foi aprovado (para o Hanry conferir no teste): o padrão de "Bloquear de novo" continua
**1 minuto** (quem já usa não leva susto) e o retorno do que o próprio Cryo abriu tem 5 minutos de folga (RF-BLQ-08); a borda
livre do arrasto é de 48 dp de cada lado; o funil "escorre" do que entrou até o que sobrou; o widget ignora também
"Esconder valores" (RF-WID-04).

### 11.1d Lotes LA1 a LA12 da 1.8 (23 e 24/11/2026) e a DLA

> **DLA aprovada pelo Hanry em 24/11/2026** ("parta para o fechamento da DLA e prossiga para o desenvolvimento"), com as
> respostas abaixo. A LA3 (XPENC) vai para a **1.9**.

Origem: o Hanry, na conversa de 23/11/2026, enquanto termina a publicação da 1.7. Na ordem de criticidade (PRC-11):

*Defeitos*
- **LA1 - 1.8** (Hanry): o Voltar não tem "memória". Depois de tocar numa parte do funil (que abre o Extrato filtrado),
  o Voltar leva direto ao Início em vez de voltar para Análises, a tela de antes. O Voltar tem de seguir o caminho da pessoa.
- **LA2 - 1.8** (Hanry): "Como vou fechar o ano?" prende o dedo. Ao passar o dedo por cima para rolar a tela, o gráfico
  se mexe (arrastar e pinçar) e a rolagem trava. Criar uma trava: o gráfico só se mexe depois de um toque que o libera.

*Ideias novas*
- **LA3 - 1.8 → 1.9** (issue #5, serrq; esclarecido pelo Hanry): importar o arquivo de exportação do app **XPENC**
  (https://github.com/PATILYASHH/XPENC, outro app de finanças pessoais de código aberto). Era a LA5 da 1.7.
- **LA4 - 1.8** (Hanry): em Contas (Carteira) falta a opção de **adicionar cartão de crédito**.
- **LA5 - 1.8** (Hanry): **GitHub Sponsors no app**, em Ajustes › Sobre, ao lado do Buy Me a Coffee (RF-AJU-12). A página
  do repositório já tem o botão desde 23/11/2026 (`.github/FUNDING.yml` e os READMEs).

- **LA9 - 1.8** (Hanry, 24/11/2026): **temas por cor**, com liberdade de personalização: a pessoa escolhe a cor (ou as
  cores) do app inteiro, além de claro, escuro e as cores do papel de parede.
- **LA10 - 1.8** (Hanry, 24/11/2026): o **ícone do app, os widgets e o app inteiro seguem a paleta do tema escolhido**.
- **LA12 - 1.8** (Hanry, 24/11/2026): **temas especiais de Natal e Réveillon**. No Natal, um Papai Noel com o trenó que
  passa de vez em quando, poucas vezes e em hora aleatória, e pinheiros, doces e presentes. No Réveillon, fogos de
  artifício, corações, abraços e presentes.

*Ajustes*
- **LA6 - 1.8** (Hanry): "Gastos por categoria" vira mais uma **vista do fluxo do dinheiro** (ao lado de Barras e Funil).
- **LA7 - 1.8** (Hanry): em Ajustes, "Aprender o Cryo" e "Como usar o Cryo" viram **um item só**: o passeio do app fica
  lá dentro, e as funções do guia continuam as mesmas.
- **LA8 - 1.8** (Hanry): em Privacidade e segurança, o **modo privacidade separado do bloqueio** (poder ligá-lo sem o
  bloqueio do app). Hoje ele só aparece com o bloqueio ligado (RF-BLQ-07).
- **LA11 - 1.8** (Hanry, 24/11/2026): o **widget mais bonito** ("ficou feinho por enquanto"): tomar como referência os
  widgets nativos da Samsung, principalmente os de 2×2.

**DLA proposta pelo Claude em 24/11/2026** (as perguntas estão no fim de cada item; as respostas do Hanry vêm logo depois):

- **LA1** (Voltar sem memória): a causa está achada. O toque no funil abre o Extrato com `Navigator.open`, que fecha tudo até o
  Início; o certo é empilhar o Extrato por cima de Análises (`go`), e o Voltar volta para Análises. Conferir todos os outros
  `open` feitos de dentro de uma tela (central de avisos, guia, avisos) com a mesma regra. Vira ERR-071, com teste.
- **LA2** (o ano prende o dedo): o gráfico começa **travado**; passar o dedo por cima rola a tela normalmente. Um toque no
  gráfico destrava (aparece "Arraste ou pince para explorar · Pronto"); travado de novo ao tocar em "Pronto" ou ao rolar a
  tela. *Pergunta: destravar com um toque no gráfico, ou com um botão próprio (cadeado)?*
- **LA3** (XPENC, issue #5): o XPENC é um app Flutter, offline, que exporta um **backup JSON** e um **CSV** (contas, categorias e
  movimentações: tipo entrada/saída/transferência, valor, conta, categoria, data, nota). Não achamos exportação com senha.
  Proposta: ler o JSON (e o CSV) pela conferência que já existe na importação (nada entra sem a pessoa conferir), criando as
  contas e categorias que faltarem. *Pergunta: dá para conseguir com quem pediu um arquivo de exemplo, com dados inventados?
  Sem um arquivo de verdade do formato, o leitor fica no escuro.*
- **LA4** (cartão em Contas): a Carteira já tem "Cartões de crédito › Novo". *Pergunta: em qual tela você sentiu falta (o
  bloco "Contas" do Início, a tela de uma conta, a apresentação)?* Proposta: onde houver "Nova conta", um "Novo cartão" ao lado.
- **LA5** (GitHub Sponsors no app): em Ajustes › Sobre, "Apoiar o Cryo" abre uma folha com as duas opções (GitHub Sponsors e
  Buy Me a Coffee); quem abre a página é o navegador, sem permissão nova.
- **LA6** (categorias no fluxo): o seletor do fluxo vira **Barras | Funil | Categorias** (a rosca e a lista de hoje, tocáveis
  como o resto do fluxo), e o bloco solto "Gastos por categoria" sai de Análises.
- **LA7** (um item só): Ajustes › **Aprender o Cryo**, com "Ver o passeio" no topo e as lições embaixo; "Como usar o Cryo" sai.
- **LA8** (modo privacidade sozinho): a chave fica sempre à vista, ligada ou não ao bloqueio. No Android 12 ou anterior, com o
  bloqueio ligado, continua travada ligada (lá não há outro jeito de esconder a miniatura de Recentes).
- **LA9** (temas por cor): Ajustes › Aparência › **Cor do tema**: cerca de 10 cores prontas (o azul-gelo de hoje é o padrão),
  "Cores do papel de parede" (Android 12+) e uma **cor sua**, escolhida num seletor; o app monta claro e escuro a partir dela. O
  verde e o vermelho do dinheiro e os tons de prioridade não mudam (são significado). *Pergunta: só as cores prontas, ou
  também a cor livre?*
- **LA10** (tudo no tema): os widgets seguem a cor do tema na hora. O **ícone** tem limite do Android: o app não pode pintar o
  próprio ícone. Dá para (a) ter um ícone pronto para cada cor pronta, trocado pelo Cryo (ao trocar, o celular pode tirar o
  atalho da tela inicial por um instante e pedir para pôr de novo) e (b) o ícone temático do Android 13+, que segue o papel de
  parede (já existe). *Pergunta: quer os ícones por cor, sabendo desse efeito?*
- **LA11** (widget Samsung): refazer o desenho no estilo dos widgets nativos da Samsung: blocos bem arredondados, um número
  grande, pouco texto, fundo na cor do tema; um desenho próprio para 2×2 (o número e uma linha ou um anel), 4×2 e 4×4. Antes do
  código, mostro as imagens para você aprovar. *Pergunta: qual widget da Samsung você tem como modelo (Clima, Bateria,
  Calendário, Lembretes)? Um print ajuda muito.*
- **LA12** (Natal e Réveillon): **Natal** de 1 a 26 de dezembro e **Réveillon** de 27 de dezembro a 6 de janeiro. Enfeites leves
  no Início (pinheiros, doces e presentes no cabeçalho); o **Papai Noel** atravessa o topo do Início com o trenó em hora
  sorteada, no máximo 2 vezes por dia, em ~4 s, sem atrapalhar o toque. No Réveillon, fogos na primeira abertura do dia e
  corações, abraços e presentes nos enfeites. Tudo desenhado pelo app (sem biblioteca nova, sem internet), sem som, uma chave
  "Temas de época" em Aparência, e com "Remover animações" só os enfeites parados. *Perguntas: as datas estão boas? Começa
  ligado? Só no Início ou em outras telas também?*

**Respostas e decisões do Hanry (24/11/2026)**:

- **LA1**: aprovada. → RF-GES-04, ERR-071.
- **LA2**: destravar por um botão "com um ícone de dedinho mexendo". → RF-MOT-18, ERR-072.
- **LA3**: vai para a **1.9** (o Hanry confere com quem pediu um arquivo de exemplo).
- **LA4**: hoje só dá para criar um cartão pela Carteira; ele quer **"Adicionar cartão de crédito" dentro da conta**, mais
  cômodo. → RF-CON-09.
- **LA5**: aprovada. → RF-AJU-12 revisto.
- **LA6**: aprovada, e a vista se chama **"Pizza"** (não "Categorias"). → RF-ANA-09 revisto, RF-ANA-11.
- **LA7** e **LA8**: aprovadas. → RF-GUI-06, RF-AJU-11 e RF-TOUR-03 revistos; RF-BLQ-07 revisto.
- **LA9**: a **cor livre** também, mantendo a disposição proposta (as cores prontas e as do papel de parede). → RF-TEM-01..05.
- **LA10**: ícones para as **10 cores prontas e para o Natal e o Réveillon**. → RF-ICO-01..04, DS-ICO-06.
- **LA11**: o modelo é o widget de **Clima e relógio** da Samsung (2×2, 4×1 e 4×2, no print do Hanry): degradê na cor, um
  número grande no alto à esquerda com uma linha pequena embaixo, um desenho no alto à direita e um segundo número grande
  embaixo à direita. → RF-WID-08.
- **LA12**: datas boas. O app ganha uma **seção de datas festivas**, programada para receber outras, com o Natal e o Réveillon
  como as primeiras, para todas as línguas e regiões. **Sons leves e baixinhos**, que se desligam à parte, junto com as
  animações das festas; as **animações gerais do app ficam separadas** das das festas. → RF-FES-01..07, RF-TEM-05.

**Escolhas do Claude dentro do que foi aprovado** (para o Hanry conferir no teste): a chave "O ícone acompanha a cor do tema"
começa ligada; o ícone de época começa **desligado** (trocar o ícone pode tirar o atalho da tela inicial, então ele só troca
sozinho se a pessoa ligar); com a cor livre, o ícone é o da cor pronta mais parecida; com as cores do papel de parede, o
ícone fica como está (no Android 13+ há o ícone temático do próprio sistema); os enfeites, as animações e os sons das festas
começam ligados; o Papai Noel passa no máximo 2 vezes por dia; o Réveillon solta os fogos na primeira abertura do dia.

Do roteiro (seção 12), para a 1.9: o XPENC (LA3), contas a receber, corrigir o saldo de uma conta, escolher vários
lançamentos e a calculadora no campo de valor.

### 11.1e Lotes da 1.9 (03/12/2026)

> **Lista fechada pelo Hanry em 03/12/2026** ("finaliza as da 1.9 e deixa essa grande atualização para a 2.0"). A **DLA
> proposta pelo Claude** (no fim desta seção) foi **aprovada pelo Hanry no mesmo dia** ("certo, aprovado"), com as respostas
> dele logo depois dela (PRC-11).
> Cada defeito vira uma linha no `docs/ERROS.md` com o teste-guarda que falha no código anterior (PRC-08).
>
> **A 1.9 virou uma versão normal** (decisão do Hanry, 03/12/2026). Ela ia ser só de correções, mas a busca por defeitos
> esquecidos não achou nenhum: nas conversas desde 20/11, nas LAs do PRD e nas issues do GitHub, tudo foi feito ou está no
> roteiro. Então ela leva primeiro os **defeitos** (LA1 a LA7, LA13 e LA14), depois as **novidades** (LA8 a LA11 e LA15) e
> os **ajustes** (LA12 e LA16). Os números são só nomes: a ordem de fazer segue a gravidade, e a **LA13** (as mudanças que
> não aparecem na hora) é a mais grave. O que o Hanry marcou como "1.9 ou 2.0" (LA8, LA11 e LA12) tem a versão decidida na
> DLA; os defeitos ficam na 1.9.
>
> **Repetidos, juntados** (lista do Hanry de 03/12/2026): o teclado por cima do "Anotar por frase" é a LA2 (issue #10); o
> botão "+" no lugar do microfone é a LA8 (issue #11).

**Defeitos.** Origem: o teste da 1.8 do Hanry (03/12/2026), salvo onde diz outra coisa.

- **LA1 - 1.9** (Hanry): na **1.7**, trocar o idioma não mudava nada: em qualquer língua escolhida, o app continuava em
  português. Na 1.8 parece resolvido, sem que se saiba por quê. Achar a causa e pôr um teste-guarda para não voltar ("fique
  de olho para isto não ocorrer novamente").
- **LA2 - 1.9** (issue #10, serrq, pelo Hanry; Motorola G86, Android 16, Cryo 1.7; o Hanry pediu de novo em 03/12/2026): no Início, com "Organizar esta tela", pôr o "Anotar por frase" no fim. Ao tocar no
  campo, o teclado fica por cima e a pessoa não vê o que digita: a tela não sobe para mostrar o campo.
- **LA3 - 1.9** (Hanry): Importar extrato › CSV. Quando o Cryo não acha as colunas sozinho, abre "Escolher colunas", para a
  pessoa dizer qual coluna do arquivo (pelo nome dela no começo do arquivo) é cada campo. Aparecem Data, Descrição e Valor,
  mas **não o Identificador** (a coluna que tem esse nome no começo do arquivo: o código que o banco dá a cada lançamento).
  *O que o código mostra* (com o CSV do Nubank que o Hanry mandou, 03/12/2026): o Cryo reconhece a coluna "Identificador"
  pelo nome e a usa, mas a tela não a mostra: no "Começo do arquivo" só Data, Descrição e Valor ganham o rótulo, e não há
  como escolher outra coluna para ele nem tirá-lo. Por isso parece que o Cryo não o achou. Não é ele que impede de seguir
  (é a LA6).
- **LA4 - 1.9** (Hanry): Importar extrato › **PDF e OFX**: os arquivos não são reconhecidos, ou o Cryo não entende que há
  valores neles. Analisar pelo relatório anônimo do modo desenvolvedor ou pelo arquivo do Hanry lido fora do projeto, que
  nunca entra no repositório (ERR-010). Primeiro, conferir se os arquivos têm movimentações: o CSV da LA6 não tinha
  nenhuma, e hoje um PDF ou OFX sem movimentações recebe só "Não encontrei movimentações nesse arquivo."
- **LA5 - 1.9** (o Claude, ao pedir o relatório, 03/12/2026; o Hanry confirma): o relatório anônimo sai **vazio** quando a
  leitura falha ou para em "Escolher colunas". Só aparecem o nome do arquivo e o resultado, sem as linhas do arquivo, justo
  quando ele é mais necessário. Em "Escolher colunas" também não há o botão do relatório.
- **LA6 - 1.9** (o Hanry, com o CSV do Nubank, 03/12/2026; a causa achada pelo Claude no arquivo): o arquivo só tinha a
  linha com o nome das colunas ("Data, Valor, Identificador, Descrição"), **nenhuma movimentação** (o período exportado
  era um dia só, sem movimentações). O Cryo acertou as colunas, mas, como nada virou movimentação, abriu "Escolher colunas";
  ali, "Continuar" responde "Com essas colunas, nenhuma linha virou movimentação" com qualquer escolha, e a pessoa fica
  presa, sem saber que o arquivo está vazio. O certo é dizer que o arquivo não tem movimentações (só o nome das colunas) e
  sugerir exportar um período que tenha. O arquivo do Hanry não entra no repositório (ERR-010): o teste-guarda usa um
  inventado no mesmo formato.
- **LA7 - 1.9** (Hanry, 03/12/2026): o horário do **lembrete do dia** (quando o Cryo lembra de fazer as anotações): um
  defeito impede de usar o botão de salvar o horário ("vai direto"). *O que o código mostra* (a DLA confirma com o Hanry):
  na folha do horário (a da primeira abertura e a de Ajustes › Avisos e sons), tocar num dos horários sugeridos já salva e
  fecha a folha, sem passar pelo botão; o botão grande "Lembrar às …" só confirma o horário que já estava.
- **LA13 - 1.9** (Hanry, 03/12/2026: "um bug persistente que eu estou observando a cada nova versão"; para ele,
  "HORRÍVEL"): quando a pessoa muda alguma coisa no app, a mudança não aparece na hora. Ou não muda, ou só muda ao sair e
  voltar para a aba, ou, no pior caso, só depois de limpar o cache do app ou forçar a parada. O Hanry **não quer** um botão
  "limpar o cache do Cryo" nem um "atualizar" em cada tela: quer a causa resolvida. O esperado (do texto que ele trouxe):
  toda alteração confirmada aparece na hora em todas as telas que dependem dela, sem precisar navegar, limpar o cache ou
  forçar a parada, e continua certa depois de reabrir o app; uma fonte única para os dados, com a mudança chegando sozinha a
  todas as telas. Já aconteceu uma vez e foi corrigido só naquele lugar (ERR-048: Ajustes › Avisos só mudava depois de sair
  e voltar). Falta o Hanry dizer os exemplos de que se lembrar (o que mudou, em que tela e o que precisou fazer para aparecer).
- **LA14 - 1.9** (Hanry, 03/12/2026): a conta de **dinheiro em espécie** (a "Carteira", do tipo Dinheiro) fica com saldo
  negativo, e o negativo continua contando como parte da conta. Isso está errado: dinheiro em espécie negativo ou é dívida ou
  já saiu (não está mais na mão). O valor lançado deve de fato sair, e o negativo não deve aparecer mais; se aparecer, só no
  histórico da carteira (o extrato das movimentações da conta), separado do saldo.

**Novidades.** Origem: o Hanry (03/12/2026) e as issues do GitHub.

- **LA8 - 1.9** (issue #11, serrq, 24/11/2026; o Hanry pediu o mesmo em 03/12/2026, "1.9 ou 2.0"): uma escolha em Ajustes
  para trocar o botão de voz do meio da barra de baixo por um **botão de lançar do mesmo formato, com um "+"** no lugar do
  microfone: tocar abre o campo de escrever, em vez da voz (para quem não usa a voz).
- **LA9 - 1.9** (issue #12, serrq, 26/11/2026): um campo de **notas** no lançamento, além da categoria e da descrição (o
  exemplo da issue: categoria Comida, descrição "Mercado", nas notas o nome do shopping). Ele já existe como "Observação
  (opcional)" no fim do lançamento completo, entra na busca do Extrato e vai no backup; não está no lançamento rápido (a
  folha) nem aparece na linha do Extrato. A DLA vê onde a pessoa não o achou.
- **LA10 - 1.9** (Hanry, 03/12/2026): **planejar compras esporádicas** (um simulador de compras). A pessoa anota uma ou
  várias compras que pensa fazer, do jeito que anota uma conta fixa, e o Cryo diz quanto ela vai pagar no fim do mês e
  quanto isso muda o orçamento dela, levando em conta as contas e os compromissos que ela já tem. Uma calculadora interna
  para saber se vale a pena comprar ou não: controle e previsibilidade.
- **LA11 - 1.9** (Hanry, 03/12/2026, "1.9 ou 2.0"): **mais categorias e mais ícones** que as representem (hoje: 25
  categorias padrão, 18 de gasto e 7 de entrada, e 37 ícones para escolher); e escolher um **emoji do teclado** como ícone,
  que o Cryo passa por um filtro para ficar no mesmo estilo dos ícones dele. **Passou para a 2.0** (decisão do Hanry,
  04/12/2026: "A LA11 vai ter que ficar pra 2.0"; a 1.9 saiu sem ela).
- **LA15 - 1.9** (Hanry, 03/12/2026): ao importar um extrato, reconhecer quando um valor foi **para outra conta da mesma
  pessoa** (pelos dados que batem: o banco, o nome e o documento do titular) e perguntar se ela quer lançar isso como
  entrada na outra conta que ela tem no Cryo. Exemplo do Hanry (com os nomes trocados): no extrato de uma conta
  aparecem "Pagamento conta de água - R$ 50,00 - (a empresa de água)", "Transferência Pix - R$ 10,00 - (uma loja)" e
  "Transferência Pix - R$ 75,00 - Mercado Livre, (nome do titular), (CPF do titular)", esta última para uma conta da mesma
  pessoa. O Cryo reconhece a terceira e pergunta: "Você deseja incluir como receita na conta Mercado Livre?". *Para a DLA*:
  o Cryo já tem a transferência entre contas (sai de uma, entra na outra, sem contar como gasto nem como renda), e ela é o
  caminho natural; e o extrato da outra conta, importado depois, não pode trazer a mesma entrada de novo.

**Ajustes.** Origem: o Hanry (03/12/2026).

- **LA12 - 1.9** (Hanry, 03/12/2026, "1.9 ou 2.0"): o horário do lembrete do dia **livre**, a hora e o minuto que a pessoa
  quiser. Hoje a folha tem quatro sugestões (12h, 18h, 20h30 e 22h) e "Outro horário", que abre o relógio com "Salvar"; a
  DLA vê com o Hanry se isso não aparece ou o que falta. Anda junto com a LA7 (a mesma folha).
- **LA16 - 1.9** (Hanry, 03/12/2026): levar os **Investimentos** e as **Dívidas** da Carteira (a tela das contas, aberta
  pelo saldo do Início; hoje com Patrimônio, Contas, Cartões de crédito, Dívidas e Investimentos) para a aba **Planejar**
  (hoje com Orçamentos, Contas fixas e Metas).

**DLA proposta pelo Claude em 03/12/2026 e aprovada pelo Hanry no mesmo dia** (a causa de cada defeito foi procurada no
código antes; as perguntas estão no fim de cada item, e as respostas do Hanry vêm depois da DLA). As três marcadas "1.9 ou 2.0" (LA8, LA11 e LA12) **ficam na 1.9**: são pequenas ou médias, e a 2.0 já é
grande.

*Defeitos, na ordem de fazer*

- **LA13** (as mudanças que não aparecem na hora). Os dados do banco já chegam sozinhos a todas as telas: o Cryo junta
  todas as tabelas num fluxo só (o `Snapshot`), e cada tela refaz as contas quando ele muda. O que falha está fora desse
  caminho, em dois tipos de lugar:
  1. **"Lembranças" do app inteiro que não sabem que algo mudou.** Achado no código: o motor guarda o último resultado e o
     devolve enquanto os dados, o dia e as escolhas forem os mesmos (`domain/engine/Engine.kt`), mas o resultado traz
     textos já prontos, na língua e na moeda daquela hora. Trocar a língua ou a moeda não muda os dados, então as
     percepções e os avisos do motor continuam na língua e na moeda de antes **até mudar um dado ou forçar a parada**.
  2. **Ajustes guardados fora do banco** (em arquivos de preferências) não avisam as telas quando mudam: cada tela precisa
     de um jeito próprio (um contador) para se refazer, e onde ele falta a mudança só aparece ao sair e voltar. Foi o
     ERR-048 (Ajustes › Avisos), corrigido na época só naquela tela.

  Proposta: (a) uma **fonte única** para cada tipo de dado: o banco para os dados, os ajustes num fluxo que avisa as
  telas, e as "lembranças" (como a do motor) conferindo tudo de que dependem, inclusive a língua e a moeda; (b) um **teste
  novo, o da mudança na hora**, no estilo do `CrashSmokeTest`: para cada tipo de mudança (lançamento, conta, cartão,
  categoria, orçamento, conta fixa, meta, dívida, investimento e cada ajuste: esconder valores, cor, língua, moeda,
  lembrete, voz, privacidade, organizar a tela), faz a mudança pelo app e confere, **sem navegar**, que a tela aberta e as
  telas de trás já mostram o valor novo; (c) uma regra no `PrdConformanceTest` contra ler um ajuste guardado direto na
  tela, sem o fluxo; (d) cada caso achado vira uma linha do `docs/ERROS.md`. *Pergunta: os exemplos de que você se lembra
  (o que mudou, em que tela e o que precisou fazer para aparecer)? Cada um vira um teste antes do conserto.*
- **LA2** (o teclado por cima do "Anotar por frase", issue #10). Causa achada: o Cryo desenha a tela inteira, de borda a
  borda (como o Android 15 em diante exige), e nesse modo o Android **não encolhe a tela** quando o teclado abre: cada tela
  precisa reservar o espaço do teclado. O Início não reserva (`ui/screens/HomeScreen.kt`): o campo pede para ficar à
  vista, mas a lista continua indo até o fim da tela, por baixo do teclado, e para ela o campo já está à vista. Proposta: o
  Início reserva o espaço do teclado (descontando a barra de baixo) e o campo sobe para cima dele; conferir todas as telas
  com campo de texto dentro de uma lista. Vira ERR, com um teste que simula o teclado aberto.
- **LA14** (a carteira de dinheiro negativa). Causa: o Cryo trata a conta de dinheiro como uma conta de banco, que pode
  ficar negativa (cheque especial); e a carteira criada na apresentação começa com zero, então o primeiro gasto em
  dinheiro já a deixa negativa. Proposta: na conta do tipo **Dinheiro**, o saldo **nunca fica abaixo de zero**: um gasto
  maior que o dinheiro anotado zera a carteira, e o que passou conta como dinheiro que não estava no Cryo. O gasto continua
  contando inteiro no mês (foi um gasto de verdade). Na ordem do tempo: carteira com 0, gasto de 50 → 0; saque de 100 →
  100; gasto de 30 → 70 (hoje daria 20). O Patrimônio, a previsão e o extrato da conta seguem a mesma regra; no extrato da
  carteira, o lançamento que zerou ganha uma marca discreta ("faltaram R$ 50 anotados"). Contas de banco continuam podendo
  ficar negativas. *Perguntas: só no tipo Dinheiro? A regra pela ordem do tempo está boa? Quem já tem a carteira negativa
  passa a ver zero na hora (é só conta, nada é apagado): pode ser?*
- **LA1** (o idioma na 1.7). Os arquivos da troca de língua **não mudaram** entre a 1.7 e a 1.8, então a causa não está numa
  mudança entre as duas: é uma situação que acontece às vezes. O caso do motor (LA13, item 1) explica uma parte: os textos
  dele ficavam na língua de antes. Proposta: consertar o motor e pôr o teste-guarda que troca a língua pela folha de
  verdade, nas 14 línguas, inclusive com o bloqueio "Na hora" e no modo de teste, e confere a tela, os avisos, o widget e
  as percepções. *Pergunta: você trocou em Ajustes › Idioma e moeda ou pelo Android (Configurações › Apps › Cryo ›
  Idioma)? Para qual língua? O app inteiro ficou em português, ou só partes (percepções, avisos, widget)?*
- **LA6** (o CSV só com o nome das colunas). Proposta: quando o arquivo só tem a linha dos nomes (nenhuma movimentação), o
  Cryo diz isso ("Esse arquivo só tem o nome das colunas, nenhuma movimentação: exporte de novo um período que tenha
  movimentações") em vez de abrir "Escolher colunas"; o mesmo vale para a planilha e para "Escolher colunas" aberto à mão.
  Vira ERR, com um arquivo inventado no mesmo formato (o do Hanry nunca entra no repositório, ERR-010).
- **LA3** (o Identificador em "Escolher colunas"). Proposta: a linha "Identificador (opcional)" na tela, com a coluna que o
  Cryo achou já escolhida e a opção "Nenhuma"; no "Começo do arquivo", a coluna ganha o rótulo, como Data, Descrição e
  Valor.
- **LA5** (o relatório vazio quando a leitura falha). Causa achada: quando a leitura falha ou pede as colunas, o relatório é
  montado sem o arquivo lido, e só ficam o nome e o resultado (`ui/screens/ImportModel.kt`). Proposta: o relatório leva
  sempre o começo do arquivo já anonimizado (os nomes das colunas, o formato, a codificação, quantas linhas e a forma de
  cada linha, com os números e as letras trocados, como já faz quando a leitura dá certo), e o botão do relatório aparece
  também em "Escolher colunas" e na mensagem de erro (só com o modo desenvolvedor ligado, como hoje).
- **LA4** (PDF e OFX não lidos). Depende dos arquivos: o CSV da LA6 não tinha movimentações, e o PDF e o OFX podem ser do
  mesmo período vazio. *Pergunta: exportar de novo os três de um período com movimentações e mandar o relatório anônimo
  (depois da LA5 ele vem completo) ou os arquivos, que eu leio fora do projeto?*
- **LA7 e LA12** (o horário do lembrete, a mesma folha). Causa da LA7 achada (`ui/screens/AlertScreens.kt`): tocar num
  horário sugerido já salva e fecha a folha, e o botão grande só confirma o horário que já estava; o horário livre existe
  ("Outro horário", que abre um relógio por cima). Proposta: uma folha só, com **o relógio já aberto** (hora e minuto
  livres), as sugestões que **só mexem no relógio** e um botão **"Salvar"**; "Não lembrar" continua embaixo. Vira ERR (o
  toque que salvava sozinho), com teste.

*Novidades e ajustes, na ordem de fazer*

- **LA15** (a transferência para outra conta da pessoa, na importação). É o primeiro tijolo da UPIE (a 2.0, §8 do
  documento): feita do jeito que a UPIE pede, nada se perde depois. Proposta: (a) na conferência, a linha que parece ir para
  outra conta da pessoa (o nome de uma conta ou banco que ela tem no Cryo na descrição, como "Mercado Livre", junto do nome
  dela, se estiver no Perfil) ganha a pergunta **"Isso foi para a sua conta Mercado Livre?" [Sim, é minha] [Não]**; (b) com
  "Sim", entra como **transferência** (sai desta conta e entra na outra, sem contar como gasto nem como renda), e não como
  receita: como receita, o mesmo dinheiro contaria duas vezes, como gasto numa conta e como renda na outra; (c) dá para
  marcar à mão qualquer linha como "transferência para outra conta minha", escolhendo a conta; (d) o Cryo lembra a escolha
  para a próxima importação (só o HMAC da descrição, como os apelidos das contas fixas, RF-SEG-02); (e) ao importar depois o
  extrato da outra conta, a entrada do mesmo valor, em data próxima, vem desmarcada como "já está no Cryo (transferência
  de …)". O CPF nunca é guardado nem usado. *Perguntas: transferência (e não receita) está bom? Pode usar o nome do Perfil
  para reconhecer que a conta é da mesma pessoa?*
- **LA9** (notas no lançamento, issue #12). O campo existe ("Observação (opcional)"), mas só no lançamento completo.
  Proposta: (a) no lançamento rápido, um "Adicionar nota" que abre o campo; (b) o nome vira **"Nota (opcional)"**; (c) na
  linha do Extrato, um iconezinho de nota e o começo dela embaixo da descrição; (d) a nota inteira na tela do lançamento.
  *Pergunta: na linha do Extrato, o começo da nota ou só o ícone?*
- **LA8** (o "+" no lugar do microfone, issue #11). Proposta: em Ajustes › Aparência, "Botão do meio da barra": **Voz** (como
  hoje: tocar fala, segurar escreve) ou **Escrever (+)** (tocar escreve, segurar fala). O padrão continua Voz.
- **LA16** (Investimentos e Dívidas em Planejar). Proposta: Planejar passa a ter cinco partes, **Orçamentos · Contas fixas ·
  Metas · Investimentos · Dívidas**, num seletor que rola para o lado (com cinco nomes, em 14 línguas, o seletor de hoje não
  cabe), e o arrastar entre as partes continua. A Carteira fica com o Patrimônio (que continua somando investimentos e
  dívidas), as Contas e os Cartões; tocar nos investimentos ou nas dívidas do Patrimônio leva a Planejar. A arrumação que
  a pessoa fez na Carteira ("Organizar esta tela") é preservada no que ficou. *Pergunta: essa ordem das partes?*
- **LA11** (mais categorias e ícones, e o emoji). Proposta: (a) uns **40 ícones novos** da mesma família dos de hoje (ela já
  está no app: nenhuma biblioteca nova), para o que falta (bichos, filhos, academia, beleza, presentes, viagem, café, bar,
  farmácia, impostos, seguro, estudo, streaming, jogos, roupas, doações, estacionamento, pedágio...), com a escolha do
  ícone em grupos; (b) **mais categorias padrão** para quem instala agora, em cada língua; para quem já usa, uma lista de
  "Categorias sugeridas" em Ajustes › Categorias, para pôr com um toque (nada entra sozinho: as categorias são dados da
  pessoa); (c) **"Usar um emoji"**: a pessoa escolhe um emoji no teclado e o Cryo o desenha como silhueta de uma cor só,
  na cor da categoria, do tamanho e do peso dos outros ícones (o "filtro"), com a prévia antes de salvar. O emoji fica
  guardado no próprio ícone da categoria, sem mudar o banco; versões antigas mostram o ícone padrão. Antes do código,
  mostro as imagens para você aprovar.
- **LA10** (planejar compras esporádicas). Proposta: **"Planejar uma compra"**: a pessoa anota uma ou várias compras que
  pensa fazer (nome, valor, à vista ou parcelado no cartão, em que mês, categoria) e liga ou desliga cada uma. Para o
  conjunto, o Cryo responde em uma frase ("Cabe: no fim de dezembro sobram R$ 200" ou "Não cabe: dezembro fecha em
  −R$ 300; em 3x no cartão cabe") e mostra o porquê: o fim do mês com e sem as compras, o orçamento da categoria e o Geral,
  as faturas dos próximos meses com as parcelas e o mês mais apertado. Se a pessoa informar também o preço à vista, mostra
  quanto o parcelado custa a mais (como na conta fixa). "Comprei" vira um lançamento de verdade (o formulário já
  preenchido). *Perguntas: guardar a lista (uma lista de desejos que fica salva; pede o banco versão 7, com migração e
  teste) ou só simular na hora? Onde ela mora: um botão-bloco em Planejar › Orçamentos e um atalho no Início, ou uma parte
  própria em Planejar?*

**Ordem de fazer proposta**: LA13 → LA2 → LA14 → LA1 → LA6 → LA3 → LA5 → LA7 e LA12 → LA4 (quando os arquivos chegarem) →
LA15 → LA9 → LA8 → LA16 → LA11 → LA10.

**O que muda por dentro**: nenhuma permissão nova, nenhuma biblioteca nova. O banco **continua na versão 6**: a simulação da
LA10 é feita na hora, sem guardar (resposta do Hanry), e o emoji da LA11 fica no próprio ícone da categoria. Textos novos
nas 14 línguas.

**Respostas e decisões do Hanry (03/12/2026)**:

- **LA13**: aparece principalmente nos **Ajustes**, quando é preciso mudar algo no app: às vezes a tela muda e a mudança não
  vale, às vezes nem a tela muda; ele precisou sair da tela e entrar de novo, limpar o cache ou forçar a parada. → RNF-EST-02:
  a caça começa pelas telas de Ajustes e por cada ajuste lido sem fluxo.
- **LA1**: testou com todas as línguas e não trocava; na 1.8 "simplesmente resolveu". → RF-LNG-12: o conserto do motor (a
  causa que explica o "às vezes") e o teste-guarda nas 14 línguas.
- **LA14**: só a carteira de dinheiro (se a pessoa usar): é onde ela conta o que guarda fisicamente, controlado também no
  Cryo, com a lógica "acrescentou, soma; retirou, tira". Um valor que entrou e saiu igual nunca continua aparecendo:
  depositou 50 e tirou 50, o saldo mostra zero, e o extrato da carteira pode mostrar que a última movimentação foi uma
  retirada ou um gasto em dinheiro. → RF-CON-10 (RF-CON-02 revisto).
- **LA4**: ele não vai exportar os arquivos de novo ("vamos prosseguir assim"). → Sem os arquivos, a 1.9 cobre a LA4 com a
  mensagem do arquivo sem movimentações em todos os formatos (RF-IMP-25) e o relatório completo (RF-DEV-06): um PDF ou OFX
  que falhe de verdade chega pelo relatório anônimo.
- **LA15**: aprovada, e o Cryo **pode usar o número de documento ligado à pessoa** quando ele aparece nas movimentações (muda a
  DLA, que dizia que o CPF nunca seria usado). → RF-IMP-27: o número só é usado na leitura e, depois que a pessoa confirma
  que a conta é dela, fica guardado só como HMAC (RF-SEG-02), nunca o número.
- **LA9**: na linha do Extrato, **as duas coisas** (o ícone e o começo da nota). → RF-LAN-11, RF-EXT-13.
- **LA16**: a ordem está boa, e as partes viram **caixinhas quadradas de cantos redondos** (squircle, o estilo dos blocos). →
  RF-PLA-01, RF-PLA-02.
- **LA10**: **simulação na hora** (nada fica guardado), com a compra podendo ir para o **lançamento** ou para as **contas
  fixas**; fica em Planejar e ganha **destaque na fileira de atalhos do Início** (o print dele). → RF-SIM-01..04.
- **DLA**: aprovada; os outros itens (LA2, LA3, LA5, LA6, LA7, LA8, LA11 e LA12) como propostos. → RNF-ACS-02, RF-IMP-26,
  RF-DEV-06, RF-IMP-25, RF-AVI-12, RF-ALC-05, RF-AJU-15 e RF-AJU-16. O documento da UPIE foi mandado de novo e fica guardado
  em `docs/UPIE.md`, transcrito em texto ("pode guardar ele, será necessário"; a regra ERR-010 não deixa nenhum PDF no git).

**Escolhas do Claude dentro do que foi aprovado** (para o Hanry conferir no teste): o atalho do Início se chama **"Simular"**,
com o ícone da calculadora, logo depois de "Lançar", e a tela se chama "Simular compras"; o atalho "Compras" continua (é o
modo compras ao vivo, durante a compra; a simulação vem antes dela); no botão do meio, as escolhas se chamam "Voz" e
"Escrever"; a carteira de quem já está com o saldo negativo passa a mostrar zero na hora (é só conta: nada é apagado).

**A LA11 passou para a 2.0** (decisão do Hanry, 04/12/2026: "A LA11 vai ter que ficar pra 2.0. Primeiro lança a 1.9"). A
1.9 foi publicada sem ela, no mesmo dia. A prévia de 03/12/2026 (os 37 ícones de hoje e 46 novos em 10 grupos; o filtro do
emoji em duas versões, A = silhueta pura e B = com detalhes, a recomendada; 15 categorias sugeridas) continua sendo o ponto
de partida e ainda espera o ok dele; RF-AJU-15 e RF-AJU-16 ficam marcados para a 2.0 (🔵).

**Para a 2.0** (decisão do Hanry, 03/12/2026): a **UPIE (Unified Personal Intelligence Engine)**, documento do Hanry ("LA —
UPIE", 31 páginas, entregue na conversa de 03/12/2026 e transcrito em `docs/UPIE.md`), vai para a 2.0, junto com o Cryo para iPhone na AltStore PAL, o
XPENC e as ideias do Tally (seção 12). Em resumo: o Cryo passa a **entender o que aconteceu com o dinheiro**, e não só a
decorar como a movimentação foi escrita. Cada linha do extrato responde separado à operação, à natureza, de onde e para
onde, se o outro lado é da pessoa, quem é (a entidade: "SUPBOCAQ" é o "Supermercado Boca Quente") e à categoria, cada
resposta com a sua certeza. O motor de hoje continua mandando nos números; um motor novo, de aprendizado pessoal, só traz
evidências; um coordenador junta os dois e pergunta à pessoa. Tudo no aparelho, sem internet, sem IA na nuvem nem modelo de
linguagem, explicável e com o mesmo resultado para os mesmos dados; aprende só com o que a pessoa confirmou ou corrigiu; uma
sugestão nunca é uma autorização. O que a DLA da 2.0 vai decidir (o §25 do documento): o escopo, quanto ele faz sozinho, o
que conta como "conta minha", o Pix para outra pessoa como despesa, a **revisão da RF-SEG-02** (o HMAC só reconhece o texto
exatamente igual, e achar o parecido pede guardar mais), o vocabulário de cada país, com o que ele aprende e o XPENC com os
tipos explícitos. O documento foi escrito sobre o PRD 3.23 (por isso põe o XPENC na 1.9) e começa por uma auditoria (a fase
1 de 8). A LA15 da 1.9 é o primeiro tijolo dele.

### 11.1f Lotes da 2.0 (04/12/2026)

Pedido do Hanry, 04/12/2026, logo depois de publicar a 1.9: "comece a 2.0 pelas correções". A conversa foi pela outra
sessão do Claude, com as frases dele copiadas. As LAs e o que ficou decidido:

- **LA1 - 2.0** (Hanry, a partir do issue #15, item 8, de quem usa): Planejar › Contas fixas "always freezes for a while
  before showing". → RNF-EST-03, ERR-088 e, no sino do Início, ERR-089. *Correção; DLA aprovada; feita.*
- **LA2 - 2.0**: a calculadora no campo de valor (do roteiro do Tally, seção 12). *Lista fechada; DLA aprovada (abaixo, com as
  respostas); feita em 04/12/2026 (RF-CAL-01..04).*
- **LA3 - 2.0**: as contas a receber (o espelho das dívidas; issue #3, seção 12). *Lista fechada; DLA aprovada; a próxima
  a fazer, antes da LA5.*
- **LA4 - 2.0**: a LA11 da 1.9, mais categorias e ícones e um emoji do teclado como ícone (RF-AJU-15 e 16; as prévias de
  03/12/2026 aprovadas com a DLA). *Lista fechada; DLA aprovada; feita em 04/12/2026 (RF-AJU-15 e 16, DS-COMP-30 e 31,
  DAD-19).*
- **LA5 - 2.0**: o "Aprender o Cryo" animado (RF-GUI). Nas palavras do Hanry (04/12/2026): "quero o Aprender com o Cryo
  seja mais animado e detalhado (tipo para cada instrução tenha passo a passo detalhado, zoom-in e partes específicas,
  quase que um vídeo explicando como usar aquela funcionalidade do Cryo), atualmente é tudo muito estático"; e depois:
  "quase que como um vídeo... não necessariamente sendo um vídeo". *Idem.*

Ficam fora da 2.0 (decisão do Hanry, 04/12/2026: "UPIE e seletor vão pra 2.1, versão pra iPhone e importação de arquivos
XPENC ficam em stand-by"): a **UPIE** e o **seletor** vão para a 2.1; o **Cryo para iPhone** e o **XPENC** ficam em
stand-by (o XPENC espera o arquivo de teste: "ainda não tenho o arquivo de teste"). O issue #10 (o teclado por cima do campo
da frase) e o #12 (as notas no lançamento) já tinham saído na 1.9 (ERR-080; RF-LAN-11 e RF-EXT-13): nada a fazer na 2.0, e o
Hanry fecha os dois no GitHub. Ele perguntou se dava para juntar a 2.0 e a 2.1. A recomendação do Claude foi separar: a
UPIE é grande, começa por uma auditoria e pede a revisão da RF-SEG-02, e a 2.0 sai antes, com o conserto. Elas seguem
separadas: a outra sessão registrou que foi essa a decisão do Hanry. **A lista da 2.0 foi fechada pelo Hanry em
04/12/2026** ("2 - sim, fechada. Dou o OK."): a DLA das novidades (LA2 a LA5) está logo depois da DLA da LA1, com as prévias dos
ícones de 03/12/2026 (LA4) para ele confirmar. **A DLA das novidades foi aprovada no mesmo dia** (as 15 respostas
estão logo depois dela).

**DLA da LA1 - 2.0** (aprovada pelo Hanry em 04/12/2026: "1 - certo"; "2 - só isso. Aprovado."):

- **A causa, medida.** Toda vez que Contas fixas abre, a tela procurava as sugestões "isso parece a conta fixa X"
  (RF-CFX-05, desde a 1.5) durante o desenho, na linha principal. Para cada lançamento dos últimos ~4 meses, o Cryo
  pergunta ao cofre do Android se aquela descrição tem um apelido aprendido (`EngineStore.billAlias` → `Vault.hmac`: um
  HMAC no Keystore, com um Mac novo a cada vez). Com os dados de exemplo (7 contas fixas, 131 lançamentos): **74 idas ao
  cofre a cada abertura**, só 12 descrições diferentes; a procura em si leva 0,9 ms. Quem importa extrato tem muito mais
  lançamentos (com 150 por mês, umas 700 idas), e cada ida custa alguns milissegundos no celular. Esse tempo é uma
  estimativa: o Robolectric não tem o cofre.
- **A correção.**
  - (a) A procura sai da linha principal: a tela abre na hora e o cartão das sugestões aparece quando a conta termina. A
    pergunta depois de criar uma conta fixa (RF-CFX-08) espera o resultado, o que a pessoa resolve na folha sai na hora, e
    "Paguei" faz a procura antes de decidir, se ela ainda não chegou.
  - (b) Cada descrição vai ao cofre uma vez só enquanto o app está aberto. A lembrança fica só na memória, com limite, e
    guarda só descrições, que já estão no banco; os documentos da RF-IMP-27 nunca entram nela. O Mac é preparado uma vez
    só e dá o mesmo código de antes.
  - (c) O mesmo no sino do Início (aprovado pelo Hanry em 04/12/2026: "1 - sim, entra, se é necessário então entra").
    O Início perguntava ao cofre, durante o desenho, se cada aviso já tinha sido visto, em até três passadas (o número do
    sino, a bolinha das percepções e o destaque): 5 idas a cada abertura com os dados de exemplo, mais com mais avisos; e a
    central dava tudo por visto na linha principal. Agora, durante o desenho, só a lembrança dos códigos responde; o que
    falta vai ao cofre por trás, e um aviso ainda sem resposta conta como visto (nunca pisca um destaque que a pessoa já
    viu). A central dá por visto por trás. O código guardado é o de sempre (os vistos da 1.9 continuam valendo). ERR-089,
    guarda `BellFreezeTest` (com o código antigo, 5 idas na linha principal ao abrir o Início).
  - (d) O teste-guarda que falha no código anterior (`BillsFreezeTest`: com a tela antiga, 12 idas na linha principal com
    a lembrança nova, 74 sem ela), a linha ERR-088 e a RNF-EST-03.
  - (e) Achado ao fazer a (c): com a conta por trás, o cartão das Contas fixas e o destaque do Início apareceriam um
    instante depois a cada visita, empurrando a tela. Por isso a volta a uma tela com os mesmos dados mostra o resultado
    na hora: as Contas fixas guardam a última procura (só na memória, e só para o mesmo snapshot: os dados de verdade e os
    do modo de teste nunca se misturam) e o sino tem os códigos na lembrança. Nos testes de imagem (o modo "na hora" do
    motor, `EngineRunner.inline`), essas contas rodam na hora, para as imagens saírem completas.

**DLA das novidades da 2.0, LA2 a LA5** (proposta de 04/12/2026; **aprovada pelo Hanry no mesmo dia**: as respostas estão
logo depois dela).
O que muda para quem usa, como funciona por dentro (curto) e as perguntas, no fim de cada item.

- **LA2, a calculadora no campo de valor.**
  - **O que você vê.** O campo de valor é o mesmo em todas as telas (lançamento, contas fixas, orçamentos, metas, dívidas,
    simular compras...). Ele ganha um botão pequeno com o desenho de uma calculadora, no canto. Tocar abre uma folha com um
    teclado de calculadora do próprio Cryo, porque o teclado numérico do celular não tem os sinais de conta. As teclas: os
    números, a vírgula, + − × ÷, %, apagar e limpar. Em cima fica a conta que você digitou ("32,50 + 18,90") e, embaixo
    dela, o resultado ao vivo ("R$ 51,40"). "Usar R$ 51,40" põe o valor no campo e fecha a folha. A conta começa com o valor
    que já estava no campo. O campo continua no estilo caixa eletrônico de sempre: a calculadora é só um caminho a mais.
  - **As regras da conta.** × e ÷ antes de + e −, como na calculadora do celular. A porcentagem também como no celular:
    100 + 10% = 110; 100 − 10% = 90; 50 × 10% = 5 (bom para a gorjeta e o desconto). O resultado é arredondado no centavo
    (no iene e no won, na unidade). Resultado negativo ou zero, ou divisão por zero: o "Usar" fica apagado, com o porquê. A
    vírgula e os números seguem a língua do app (em inglês, o ponto).
  - **Por dentro.** Uma regra pura, sem Android (um arquivo novo em `domain/`, com testes: a ordem das contas, a
    porcentagem, o arredondamento, o limite de 12 algarismos do campo, cada língua), a folha (`CryoSheet`) e o botão no
    `AmountField`. Nada muda no banco. Para o leitor de tela, cada tecla tem nome ("vezes", "dividido por") e o resultado
    é lido quando muda.
  - **Perguntas.** (1) O botão no canto do campo e a folha com o teclado de calculadora: pode ser assim? (2) Quem usa pediu no
    issue #3 (18/11/2026) para corrigir um número no meio do valor sem apagar tudo. Não está na lista da 2.0, e o campo de
    sempre não deixa. Recomendo anotar como ideia para depois, para não mexer no campo que todo mundo já usa. Concorda?
- **LA3, as contas a receber.**
  - **O pedido.** De quem usa, no issue #3 (13/11/2026): "O app permite cadastrarmos dívidas, mas não nos deixa cadastrar
    créditos. [...] toda a estrutura seria semelhante à dos débitos, somente mudando o valor para positivo." No Tally são
    os empréstimos por pessoa, com vários saques e pagamentos aos poucos.
  - **O nome.** "Contas a receber" se confunde com as contas fixas a receber (o salário, RF-FIX-01). Proposta: **"Me
    devem"**, o outro lado de "Eu devo". No Patrimônio, a linha se chama "A receber".
  - **Onde fica.** Planejar › Dívidas ganha, no alto, **"Eu devo | Me devem"**, e as cinco caixinhas continuam cinco. Em "Me
    devem", cada pessoa ou empresa é um bloco com quanto falta receber, o combinado e como está (atrasado, vence logo, em
    dia).
  - **Cadastrar.** Quem é; quanto te deve hoje; se o dinheiro saiu agora de uma conta ("Emprestei agora, da conta X": o
    Cryo lança a saída) ou se é um empréstimo de antes (só o saldo, sem mexer em conta nenhuma); o combinado (parcelas com
    valor e dia, uma data para pagar ou sem prazo); e o lembrete de cobrar.
  - **Na tela de cada um.** **"Recebi"** (tudo ou só uma parte, entrando numa conta); **"Emprestei mais"** (saindo de uma
    conta); **"Atualizar saldo"** (os juros combinados somam; o que você perdoou tira), com desfazer em cada ajuste. Quando
    chega a zero, vai para **"Recebidos"**, o arquivo, como as dívidas quitadas. O formulário do lançamento também deixa
    transformar uma saída que já existe (um Pix que veio do extrato) em "Emprestei", e uma entrada em "Recebi de volta".
  - **Como o dinheiro conta** (a decisão mais importante). Emprestar **não é gasto** e receber de volta **não é renda**: o
    dinheiro continua sendo seu, só está com outra pessoa, como numa caixinha. Então: o saldo da conta muda (saiu quando
    você emprestou, entrou quando recebeu); o Patrimônio ganha a linha "A receber"; os orçamentos não contam nada disso; no
    fim do mês (RF-PRV-10) entra uma linha própria, como a das metas e dos investimentos, com o que você emprestou no mês
    menos o que voltou. Exemplo: emprestou R$ 500 em dezembro, e dezembro fecha R$ 500 mais baixo (o dinheiro saiu do seu
    bolso); recebeu os R$ 500 em janeiro, e janeiro fecha R$ 500 mais alto. No fluxo do dinheiro (Análises), "Emprestado" é
    um destino e "Recebido de volta" é uma origem, como "Dinheiro emprestado" nas dívidas.
  - **Avisos.** No dia combinado, a central mostra "Hoje é o dia combinado com o João". Com o lembrete ligado, vem também o
    aviso da manhã, que na tela de bloqueio não mostra nome nem valor (RF-SEG).
  - **Por dentro.** Reaproveita tudo o que as dívidas já fazem: parcelas, prazo, ajustes, lembrete e arquivo. A tabela das
    dívidas ganha uma coluna que diz o lado, e o lançamento ganha dois tipos novos ("Emprestei" e "Recebi de volta"). Isso
    pede o **banco na versão 7**, com migração automática e teste: quem vem da 1.9 continua com as dívidas como estão. O
    **backup passa para a versão 3**: as versões antigas recusam o backup novo com a mensagem de sempre, em vez de ler um
    "me deve" como se fosse dívida.
  - **Perguntas.** (1) O nome "Me devem"? (2) Dentro de Dívidas, com "Eu devo | Me devem"? (3) Emprestar não é gasto e
    receber de volta não é renda, com a linha própria no fim do mês: pode ser? (4) Contar o que te devem no Patrimônio?
    Recomendo sim, com a linha "A receber" à vista. (5) Anotar por frase e por voz ("emprestei 50 pro João") fica para
    depois? Recomendo depois: nas 14 línguas, "emprestei" e "peguei emprestado" se confundem com facilidade, e um erro
    inverte o lado da conta.
- **LA4, mais categorias e ícones, e um emoji como ícone** (a LA11 da 1.9, RF-AJU-15 e 16). A DLA dela já foi aprovada
  "como proposta" em 03/12/2026 (seção 11.1e). Falta o ok nas prévias de 03/12/2026, que vão de novo junto com esta DLA:
  - **Prévia 1, "Escolher o ícone".** Os 37 ícones de hoje e 46 novos, em 10 grupos (Casa, Comida e bebida, Transporte,
    Saúde e cuidados, Família e bichos, Lazer, Compras, Trabalho e estudo, Dinheiro, Outros). O pontinho dourado nos novos é
    só da prévia.
  - **Prévia 2, "Usar um emoji".** O mesmo emoji do teclado em duas versões do filtro, sempre na cor da categoria: **A**, a
    silhueta pura; **B**, com os detalhes (a recomendada). Embaixo, como fica no Extrato, ao lado dos ícones do Cryo.
  - **Prévia 3, "Categorias sugeridas".** 12 de gasto e 3 de entrada, em Ajustes › Categorias, para quem já usa: nada entra
    sozinho, um toque no + põe a categoria. Quem instala agora já começa com elas.
  - **Por dentro.** Os ícones são da mesma família que o app já usa (nenhuma biblioteca nova). O emoji fica guardado no
    próprio ícone da categoria, sem mudar o banco; as versões antigas mostram o ícone padrão. As categorias novas têm o nome
    e as palavras-chave de cada uma das 14 línguas.
  - **Perguntas.** (1) O seu "Dou o OK" de 04/12 vale também para as três prévias? (2) Filtro A ou B? (3) As 15 categorias
    sugeridas: alguma a mais ou a menos?
- **LA5, o "Aprender o Cryo" animado.**
  - **O que você vê.** Cada uma das 18 lições ganha uma **demonstração animada**: um mini-filme montado com as peças das
    próprias telas do Cryo (os mesmos cartões, botões e listas), como no passeio. Não é um arquivo de vídeo: por isso segue
    o tema, a cor, a língua e a moeda de quem usa, e não pesa no APK. Um dedo de mentira toca, segura e arrasta; a "câmera" dá **zoom na parte que importa**; cada passo tem
    a legenda embaixo ("1. Toque no campo de frase", "2. Escreva 'almoço 32,50 no débito'", "3. Pronto: o lançamento
    entrou"). Há os controles de um vídeo: pausar, voltar um passo, ver de novo e a barrinha dos passos. No fim, **"Fazer
    agora"** abre a tela de verdade, com o destaque de hoje (o anel em volta do ponto, RF-GUI-05).
  - **Onde abre.** Tocar numa lição em "Aprender o Cryo" abre a demonstração (hoje abre direto a tela). "Ver o passeio"
    continua no topo.
  - **As 18 lições.** Começar (anotar por frase; a voz: tocar fala, segurar escreve; editar e apagar no Extrato);
    Organizar (categorias; o cartão: a fatura e o pagamento; contas fixas com lembrete); Planejar (orçamentos; o painel
    do mês e remanejar; metas; dívidas e o plano para quitar); Entender (a previsão; a saúde financeira; o que se
    repete); Proteger (backup automático; bloqueio); Ir além (importar extrato; modo compras; investimentos e "Atualizar
    valor").
  - **Cuidados.** Com "Animações do app" desligada, ou com "Remover animações" ligado no Android, os passos ficam parados,
    com "Próximo" e "Anterior". O leitor de tela lê cada passo. Nada fica animando sem fim: a demonstração termina e espera
    (DS-MOV-10). Árabe e hebraico espelhados, e a fonte grande cabe.
  - **Por dentro.** Uma peça só que toca os passos (a cena, o dedo, o zoom e a legenda de cada passo, numa linha do tempo
    que termina) e um roteiro curto por lição. Nada no banco; nenhuma biblioteca nova.
  - **Antes do código das 18**, mando a prévia de duas demonstrações (os quadros e uma animação curta) para você aprovar o
    jeito, como foi com os ícones.
  - **Perguntas.** (1) Assim: um mini-filme com as telas do Cryo, o dedo, o zoom e as legendas? (2) As 18 lições na 2.0? É
    a maior parte da versão. (3) Lições novas para o que veio depois do guia (simular compras, a calculadora, "Me devem")?
    (4) A dica do dia ("Me mostra") também abre a demonstração, ou continua indo direto para a tela?

**Ordem de fazer proposta**: LA2 (a menor) → LA4 (as prévias já existem) → LA3 (o banco na versão 7) → LA5 (a maior, com
a prévia antes).

**O que muda por dentro**: nenhuma permissão nova, nenhuma biblioteca nova. O banco passa para a versão 7 (LA3) e o backup
para a versão 3. Textos novos nas 14 línguas. Os requisitos (os IDs) entram no PRD depois do ok, com as respostas.

**Respostas do Hanry** (04/12/2026, pela outra sessão do Claude, que copiou as frases dele): **a DLA das novidades está
aprovada.**

- **LA2**: (1) "Pode ser" (o botão no canto do campo, a folha com o teclado, "Usar R$ X"). (2) "Fica pra depois, mas
  quando vier, a correção de número no meio do valor deve valer pra todos os campos de valor do Cryo." → RF-CAL-01..04; a
  correção no meio do valor vai para as ideias para depois (seção 12).
- **LA3**: (3) o nome "Me devem": sim. (4) Planejar › Dívidas com "Eu devo | Me devem": sim. (5) emprestar não é gasto e
  receber de volta não é renda, com a linha própria no fim do mês: "exatamente". (6) no Patrimônio como "A receber": sim.
  (7) anotar por frase e por voz fica para depois: "ok". → RF-DIV-10..14, DAD-18.
- **LA4**: (8) "As três prévias aprovadas, pode usar." (9) "Filtro B, com detalhes." (10) "Só as 15 categorias, sem
  tirar nem pôr." → RF-AJU-15 e 16 revistos.
- **LA5**: (11) o mini-filme com o dedo, o zoom e as legendas: "exatamente". (12) "Todas as 18 lições já na 2.0." (13) as
  lições novas de simular compras, da calculadora e do "Me devem": "todas entram". (14) "Muda: o botão passa a se chamar
  'Me mostra como' e abre a demonstração usando os dados reais do usuário. Além dele, um botão 'Ir para' que vai direto à
  funcionalidade, sem demonstração." → RF-GUI-09..14. Duas dúvidas da resposta 14 foram mandadas a ele (04/12/2026) e
  se resolvem na prévia da LA5 (RF-GUI-14): se os dados reais valem também pela lista do "Aprender o Cryo" (a
  recomendação: sim, em todo lugar, com os de exemplo quando falta o que a lição precisa) e se o botão do fim da
  demonstração também se chama "Ir para" (a recomendação: sim, um nome só).
- **Ordem** (15): "Calculadora, ícones, 'Me devem', e o Aprender por último com prévia antes: sim."
- Commit e push: ele não respondeu nesta mensagem; seguem esperando o ok explícito dele.

**Correções da auditoria do backup 4** (pedido do Hanry, 04/12/2026: "todas as coisas que o Goiaba colocou para corrigir, você vai colocar para corrigir agora"): antes da LA5, as duas da 2.0 (o backup único que apagava a cópia antiga antes de gravar a nova; "É este" e "Juntar" das contas fixas conferindo de novo na hora de gravar), a transferência que entrava duas vezes na importação e a importação gravando em dois passos, o campo do emoji que aceitava letra ou ponto, e as duas pendências da auditoria da 1.9 (a conta fixa da simulação com os centavos da primeira parcela; a arrumação das telas fora da impressão digital do backup automático). Feitas em 04/12/2026: ERR-090 a ERR-096 em `docs/ERROS.md`, cada uma com o teste-guarda que falha no código anterior, e os requisitos atualizados (RF-BKP-09 e 12, RF-CFX-05, RF-IMP-14, 24 e 27, RF-AJU-16, RF-SIM-03, RF-ORG-04). A rolagem da calculadora com o teclado aberto o Hanry confere no celular.

**Prévia da LA5** (RF-GUI-14): as duas demonstrações ("Anotar por frase" e "Simular compras", em GIF, vídeo e folhas) foram **aprovadas pelo Hanry em 05/12/2026** ("1: certo, aprovados"). As duas dúvidas da resposta 14 foram respondidas por ele no mesmo dia: (1) "isso, exatamente" (os dados reais também pela lista do "Aprender o Cryo", com os de exemplo quando falta o que a lição precisa: RF-GUI-10) e (2) "também 👍" (o botão do fim da demonstração também se chama "Ir para": RF-GUI-11). Recado dele para a LA5: "não economizar tokens, quero algo bem trabalhado"; e, "se for necessário e eficiente", coordenar o trabalho com mais agentes. O código da LA5 vem depois do commit das correções: o commit local foi feito em 05/12/2026 (`0006fce`) e o código começou no mesmo dia (versão 3.52 deste PRD).

**Correções da auditoria do backup 6** (o Goiaba e a Maçã; pedido do Hanry, 05/12/2026: "1: certo, aprovados. 2: Inclua e faça as correções antes de comitar. Correção de bugs, erros e vulnerabilidades tem prioridade máxima"), na ordem da gravidade: o backup único que ainda podia ficar sem cópia inteira (alta: ERR-097, RF-BKP-12), o que volta a mais em "Me devem" pelos dois caminhos (média: ERR-098, RF-DIV-12 e DAD-18), a quitação de "Me devem" só no centavo exato (média: ERR-099, RF-DIV-10) e o centavo de "Virar conta fixa", que agora aparece no formulário antes do "Salvar" (baixa: ERR-100, RF-SIM-03). Cada uma com o teste-guarda que falha no código anterior (conferido pondo de volta, de mentira, o comportamento antigo). Depois delas, o commit local; o push continua esperando o ok dele.

**Correções da auditoria do backup 7** (a Maçã; pedido do Hanry, 05/12/2026, com a LA5 no meio da cena de "Me devem": "Corrige primeiro"; correção de bugs tem prioridade máxima), na ordem da gravidade: o "Descartar" da cópia guardada neste celular, que podia apagar a cópia em uso ou uma mais nova (alta: ERR-102), o backup trancado e cortado que escondia o backup inteiro ao lado (média: ERR-103) e a cópia devolvida à nuvem por cima do backup de outro celular (média: ERR-104), todos no RF-BKP-12; e, achado ao escrever as mensagens, os nomes de menu errados em três línguas (ERR-105, regra nova no `PrdConformanceTest`). Cada uma com o teste-guarda que falha no código anterior. Junto, o **livro de receitas** (PRC-13, seção 11.8a), pedido permanente do Hanry: "registrar todo erro resolvido e manter um livro de receitas para as próximas versões não repetirem os erros na produção" ("O intuito é mitigar retrabalho"). Depois, o commit local; o push continua esperando o ok dele, e a LA5 volta de onde parou.

**Correções da reauditoria do backup 10** (o Goiaba, 06/12/2026; pedido do Hanry, pela coordenadora: "Correção de bugs, erros e vulnerabilidades tem prioridade máxima"), com a LA5 pausada no meio da demonstração das categorias (o backup 12 guarda o que estava pela metade). Num branch só de correções (`correcoes-2.0`), um commit por erro, com o ID na mensagem: o ERR-104, que continuava aberto em três furos (a leitura que não termina contava como "pode gravar", a data servia de prova e a cópia voltava por cima entre olhar e gravar), e a revisão de todos os pontos que gravam no backup pela regra única da área (REC-03: nunca gravar por cima sem prova de que pode). Feito em 07/12/2026, um commit por erro: o ERR-104 (`4523564`), o ERR-106 (`b35a8c2`), o ERR-107 (`671a143`) e o seguimento do ERR-103 (`9980bd7`), cada um com os testes-guarda que falham no código anterior (conferido pondo de volta o comportamento antigo); a suíte inteira com 1.501 testes, nenhuma falha (32 só rodam sob pedido); o backup 13 (o 12 já guardava a LA5 pausada) e a lista completa dos erros (ERR-001 a ERR-107). O push continua esperando o ok dele, e a LA5 volta de onde parou.

**A 2.0 sai com as 11 demonstrações prontas** (decisão do Hanry, 09/12/2026, quando 11 das 21 estavam prontas e a das metas, a 12ª, estava terminando: "Lançar com as 11"; e, na sessão do Cryo, "Decisão: as 10 demonstrações de metas em diante vão para a 2.2. A 2.1 continua só UPIE e Motor de Seleção. Pare a demonstração das metas e vá para o fechamento da 2.0 com as 11."). Ficam na 2.0 a frase, a voz, editar, a calculadora, as categorias, o cartão, as contas fixas, os orçamentos, o painel do mês, simular compras e "Me devem". As outras 10 vão para a 2.2 (RF-GUI-12, roteiro na seção 12). A das metas ficou pronta antes da decisão e está guardada fora do código (histórico 3.69).

**O fechamento da 2.0** (LA5c, desde 09/12/2026) depende de três coisas:

- **Os três achados da Maçã no `b7cae29`** (a auditoria do backup 13):
  - o principal ilegível que esconde a lateral boa;
  - a cópia nova e inteira apagada por um erro ao fechar;
  - o histórico do destino errado ao trocar de destino durante a gravação.

  Eles viram o ERR-112, o 113 e o 114. No Bugômetro do quadro, os níveis provisórios são 4 / 4 / 4, e com um item de
  nível 4 aberto o merge e a publicação ficam proibidos. As correções esperam a confirmação dos níveis pela Maçã e o
  ok do Hanry (pedido dele de 07/12/2026: primeiro as demonstrações, depois as correções).
- **As decisões que esperam o Hanry**:
  - o candidato a ERR-117: as frases com "R$ ••••" que o leitor de tela lê sem "Valor escondido";
  - a conta fixa lançada num cartão arquivado, que continua indo para ele no "Paguei" sem folha;
  - os valores à mostra com "Esconder valores" nos campos de digitar e nas mensagens rápidas.
- **A biblioteca de erros sem buracos** (`KnownIssuesTest`). As linhas do ERR-115, 116 e 118 a 121, já corrigidos e com
  os testes-guarda, entram no `docs/ERROS.md` depois das linhas do ERR-112 a 114. Se o candidato não virar o ERR-117,
  os seguintes descem um número.

O resto do fechamento não espera por elas: a versão 15, as notas da versão, os READMEs, a suíte inteira e o APK de
teste para o Hanry (feitos em 09/12/2026, com o guia visual e as imagens da loja; histórico 3.70). O commit e o push do `versao-2.0` vieram com o ok dele em 10/12/2026 (histórico 3.71); o merge e o
lançamento continuam só com o ok dele.

### 11.2 Rastreabilidade (PRC-02)

- **Commit**: primeira linha `<versão>: <resumo>`; no corpo, `PRD: RF-IMP-07, DS-COMP-14` com os IDs tocados. A partir de 06/11/2026, **em inglês** (a mensagem do último commit aparece na página inicial do repositório, RF-LNG-09).
- **Código**: comentário cita o ID quando a regra vem do PRD e não é óbvia (ex.: `// RF-BLQ-03: bloqueado, o app sai da tela`).
- **Teste**: KDoc ou comentário cita o ID que o teste garante.
- **PRD → código**: cada módulo lista arquivos e testes; caminhos citados existem (conferido por `PrdConformanceTest`).

### 11.3 Versões e branches (PRC-03)

| Item | Regra |
|---|---|
| Número | `X.Y` (`versionName`); `versionCode` +1 a cada versão publicada. Correção urgente de versão publicada: `X.Y.Z` com `versionCode` novo. |
| Branches | `main` = última publicada. Trabalho em `versao-X.Y`. Correção na versão anterior ainda não publicada: corrige no branch dela e leva para o da seguinte. |
| Tags | Só pela Release do GitHub, `vX.Y`, depois do "pode publicar". |
| Push | **Só com aprovação explícita do Hanry** (inclusive de branch). |
| Identidade | `Hanry Franco <102742894+H3yK0@users.noreply.github.com>`. |

### 11.4 Definição de pronto (PRC-04)

Uma mudança só está pronta quando **tudo** abaixo é verdade:

- [ ] Requisito no PRD com ID, critério de aceite e status certo.
- [ ] Código segue o PRD e as regras DS, TXT e ACS.
- [ ] Testes para os critérios de aceite; imagem de tela nova; teste que falha no código anterior quando é correção.
- [ ] `./gradlew testDebugUnitTest` passando (com `PrdConformanceTest`).
- [ ] Sem permissão nova, sem biblioteca nova sem decisão registrada (PRC-07).
- [ ] Banco mudou? Migração + `MigrationTest` + schema exportado + backup antigo abrindo.
- [ ] Textos revistos (plural, verbo no botão, sem jargão).
- [ ] `CHANGELOG.md` (inglês) e `docs/CHANGELOG.pt-BR.md` e, em versão nova, `fastlane/.../changelogs/<versionCode>.txt` nas 10 línguas (≤ 500 caracteres).
- [ ] VISUAL.md / IMPORTACAO.md / CLAUDE.md atualizados quando o assunto é deles.
- [ ] As receitas da área (11.8a) seguidas; um erro corrigido entra no `docs/ERROS.md` e, se ensinou um jeito novo de trabalhar, vira um passo da receita no mesmo commit.

### 11.5 Publicar uma versão (PRC-05)

1. Subir `versionCode`/`versionName`; `CHANGELOG.md` (inglês) e `docs/CHANGELOG.pt-BR.md`; changelogs do fastlane nas 10 línguas.
2. Testes passando; commit com a identidade pública.
3. APK de clone limpo (PRC-06) e entregar ao Hanry.
4. Com o "pode publicar": merge em `main`, push, Release `vX.Y` com o arquivo **exatamente** `Cryo-X.Y.apk`. As notas da
   Release saem em inglês primeiro e depois em português (RF-LNG-09). **Primeiro o push, depois a Release**: a etiqueta
   `vX.Y` precisa apontar para o commit do APK (no site, "Target" = o branch da versão). Uma Release criada antes do push
   prende a etiqueta no código antigo, e o F-Droid compilaria a versão errada (aconteceu com a 1.3 e a 1.4, corrigido em 06/11/2026).
5. F-Droid: a receita (`docs/fdroid/io.github.h3yk0.cryo.yml`) acha a tag sozinha. **Mudou a receita** (ex.: licença na 1.4)?
   Abrir merge request no fdroiddata com a mudança.
6. Imagens da loja (`fastlane/`) geradas de novo quando o visual muda (`StoreScreenshotsTest` e `StoreAssetsTest` com `-PstoreAssets=true`).
7. Fechamento (PRC-01, passo 10).

### 11.6 APK de teste e verificação (PRC-06)

1. Clone limpo do commit exato; copiar a pasta `keystore/` (fora do git); `./gradlew assembleRelease --no-daemon`.
2. `apksigner verify --print-certs`: SHA-256 `6e13e284c2f00b72473589391776ed2f28dbad5506f515de3fac99a364a3a2e7`.
3. `aapt2 dump badging`: versão certa, **sem `android.permission.INTERNET`**.
4. Reprodutibilidade: segunda compilação de outro clone limpo, **sem cache** (`--no-build-cache --rerun-tasks`), com o mesmo
   SHA-256 de arquivo.
5. Apagar as cópias da chave usadas na compilação.

### 11.7 Dependências e segurança (PRC-07)

- Biblioteca nova só com decisão registrada no CLAUDE.md (seção 13): por quê, tamanho, licença compatível com AGPL, sem rede.
- Atualizar dependências uma vez por versão, com todos os testes e a reprodutibilidade conferidos.
- Achado de segurança (bloqueio, privacidade, dados): severidade S1 (veja 11.8), corrige antes de qualquer outra coisa.

### 11.8 Defeitos (PRC-08)

| Severidade | Exemplo | Prazo |
|---|---|---|
| S1 | Perde dados, valor errado no saldo, dado à vista com o app bloqueado, permissão indevida | Antes de qualquer publicação; correção urgente `X.Y.Z` se já publicado. |
| S2 | Função principal não funciona (importar, lançar, backup) | Na próxima versão. |
| S3 | Texto errado, visual fora do DS, acessibilidade | Na próxima versão, se der. |
| S4 | Melhoria pequena | Entra no roadmap. |

Todo defeito corrigido ganha um teste que falha no código anterior e, se for regra nova, um ID no PRD.

**Biblioteca de erros (lei).** Todo defeito corrigido entra também em **[docs/ERROS.md](ERROS.md)**, com um ID `ERR-`, a lei em
uma frase ("o que nunca mais pode acontecer") e o teste que guarda essa lei. Quem mexe numa área lê antes as linhas dela;
nenhum teste-guarda pode ser apagado, desligado ou afrouxado sem mudar primeiro o PRD e a tabela. `KnownIssuesTest` confere
sozinho (IDs em ordem, toda linha com lei e guarda, toda guarda existindo e ligada). Pedido do Hanry (10/11/2026): "qualquer
nova requisição deve passar por essas correções já feitas e seguir essa matriz". O passo a passo que evita esses erros,
por tipo de trabalho, fica no **livro de receitas** (11.8a, PRC-13).

### 11.8a Livro de receitas (PRC-13)

Pedido do Hanry (05/12/2026), regra permanente: registrar todo erro resolvido e manter um livro de receitas "para as próximas
versões não errarem mais na hora da produção do Cryo ... O intuito é mitigar retrabalho". A biblioteca de erros
([docs/ERROS.md](ERROS.md)) diz **o que deu errado e o que nunca mais pode acontecer**, com o teste que guarda; este livro diz
**como fazer certo da primeira vez**: o passo a passo de cada tipo de trabalho, tirado dos erros que já aconteceram. Cada passo
leva o erro de onde veio, para quem quiser ver o caso.

**Como usar**

1. Antes de começar, ache a receita do trabalho (abaixo) e leia junto as linhas do `docs/ERROS.md` que ela cita.
2. Siga os passos; um passo que não serve para o caso é anotado no relatório da entrega, com o porquê.
3. Corrigiu um erro? A linha no `docs/ERROS.md` (a lei e a guarda) e, se o erro ensinou um jeito novo de trabalhar, um passo
   novo na receita da área, no mesmo commit. Um erro que se repete numa área com receita quer dizer que a receita estava
   incompleta: complete-a.
4. A regra que dá para conferir sozinha também vira teste (11.9); a receita fica com o porquê.

#### REC-01 Antes de qualquer mudança

- O PRD primeiro (PRC-01): o requisito com ID e critério; depois o código, os testes e a revisão.
- Uma lista de pedidos (LA) é para anotar, nunca para desenvolver: perguntar se a lista está fechada, apresentar a DLA e só
  escrever código com o ok explícito do Hanry (PRC-11; falha crítica de 22/11/2026). Só a AD (PRC-12) vai direto.
- Ler as linhas do `docs/ERROS.md` da área e a receita dela aqui.
- Enquanto não há commit autorizado, um backup zip a cada etapa, entregue ao Hanry: o contêiner da nuvem é apagado quando a
  sessão para (a 1.6 se perdeu duas vezes, em 19 e 20/11/2026).
- Nada de push, etiqueta ou Release sem o ok do Hanry; commits com a identidade pública dele.

#### REC-02 Gravar no banco e mexer com dinheiro

- Dinheiro sempre em centavos (`Long`); todo número que vem de fora passa por `Money.centsOrNull` (ERR-015).
- "Olhar e depois gravar" dentro de `db.withTransaction` (ERR-018); gravações que andam juntas ficam numa transação só, e o
  desfazer também (ERR-093).
- Botão que age sobre o que estava na tela confere de novo, na mesma transação, que nada mudou; se mudou, não grava e explica
  (ERR-091).
- Apagar leva junto, na mesma transação, o que aponta para o que foi apagado (ERR-019).
- Valor que sai de uma conta (juros, saldos, totais) é calculado de novo a cada vez, nunca guardado à parte (ERR-098).
- Conta que o Cryo escolhe sozinho (a do cartão, da conta fixa, da dívida, a principal, a de um aviso) passa por
  `Ledger.activeAccount`, ou por `Ledger.payingAccount` quando não há folha: conta arquivada nunca vem escolhida nem paga
  nada, e o que vem marcado numa folha ou num cadastro é sempre uma das escolhas à vista. A projeção segue a mesma regra
  (ERR-111). Para testar: arquive a conta ligada e confira a folha, o caminho sem folha e o cadastro.
- Mudou o banco: versão nova do Room, migração, `MigrationTest` e os backups antigos abrindo (ERR-020).
- Toda divisão confere o divisor; parcelas pelo `CardMath.split`, e o centavo que não divide aparece para a pessoa (ERR-017,
  ERR-095, ERR-100).

#### REC-03 Arquivos e backups: gravar, substituir, apagar, devolver

- **Regra única da área: nunca gravar por cima sem prova de que pode** (ERR-104, reauditoria do backup 10). Prova é o
  conteúdo inteiro, lido agora: os bytes iguais ou o SHA-256 do arquivo todo (vazio; exatamente o que a pessoa viu e decidiu
  substituir; exatamente um arquivo que este celular gravou; o começo da gravação dele que parou no meio). A data de dentro
  do arquivo só ordena, nunca autoriza: arquivo diferente com a mesma data é conflito. Leitura que não termina (falha, sem
  conexão, limite de tamanho, formato desconhecido) é conflito, nunca "pode": não grava, guarda o que tiver e diz o motivo.
  Vale para todo ponto que grava, substitui, apaga ou devolve: o arquivo único, o do lado, as cópias, a cópia guardada no
  celular e o "salvar em outro lugar".
- Logo antes de gravar, ler de novo e conferir que continua igual ao que foi provado. O seletor de arquivos do Android não
  tem gravação condicional: essa conferência encurta a janela, não a fecha, e nenhum texto a descreve como proteção absoluta
  (ERR-104).
- Depois de uma falha, nada volta sozinho por cima do arquivo compartilhado: a cópia fica no celular, o destino pausa até a
  pessoa decidir pelo que viu, e "Fazer backup agora" não passa por cima da pausa (ERR-104). Uma gravação inteira já
  conferida é sucesso, nunca motivo para desfazê-la.
- Substituir nunca começa apagando: na pasta, o novo vai primeiro ao lado e é lido de volta; na nuvem, a cópia do que está lá
  fica antes no celular (`BackupRecovery`), conferida (ERR-090, ERR-097).
- Todo arquivo gravado é lido de volta inteiro antes de qualquer arrumação, e só se mexe no que tem prova, pelo conteúdo, de
  ser deste celular (ERR-021, ERR-097, ERR-104). A impressão digital de cada arquivo fica guardada quando ele é gravado e lido
  de volta; sem ela (um arquivo de uma versão antiga), o arquivo nunca é apagado, só deixa de ser contado (ERR-106).
- Todo arquivo que a pessoa salva (o backup à mão, a planilha, a cópia guardada salva em outro lugar) passa pela mesma
  gravação conferida (`SafFiles.writeConfirmed`): só é dado por salvo depois de lido de volta, inteiro e igual, e o que ficou
  pela metade sai (ERR-107). Nunca um "salvo" só porque a gravação não deu erro.
- Apagar é sempre apagar uma coisa **exata** (a mesma descrição e a mesma geração), na vez do cadeado do backup; nunca "a deste
  lugar" (ERR-102).
- Arquivo trancado que não abre: separar "de outra senha" (o envelope bem formado, outro sal) de "danificado" (cortado, ou
  mexido com a chave deste celular); nos dois casos, procurar o backup inteiro ao lado antes de responder (ERR-103). Bem
  formado não é conferido: sem a chave, nenhum texto nem decisão trata o arquivo como inteiro, e "inteiro" é só o que foi
  aberto e lido (o seguimento do ERR-103).
- Proteção ligada falha fechada: sem a chave, nada é gravado aberto (ERR-004). Arquivo de fora tem limite de tamanho, é lido
  fora da linha principal e conferido campo a campo (ERR-005).
- A impressão digital do backup é a de tudo o que vai no arquivo (ERR-096).
- O teste da falha imita o pior caso de verdade: o "wt" que esvazia antes de falhar (`TestDocsProvider.truncateFails`), a
  gravação pela metade sem erro, o app fechado no meio, outro aparelho gravando no meio (também entre a conferência e a
  gravação), a leitura que não termina, o arquivo grande demais, a mesma data com outro conteúdo e a confirmação aberta
  quando o backup começa (ERR-090, ERR-097, ERR-102, ERR-104).

#### REC-04 Telas que abrem na hora e mudam na hora

- Nada de cofre do Android (o HMAC, a criptografia) na linha principal durante o desenho: a conta roda por trás e o resultado
  aparece quando fica pronto, sem piscar (ERR-088, ERR-089).
- Ajustes fora do banco pelo `PrefsWatch`: a tela lê `version` e o valor em `remember(v)`; nunca uma cópia guardada na
  abertura (ERR-048, ERR-073).
- Resultado guardado (o do motor) só vale com os mesmos dados, o mesmo dia e a mesma língua e moeda (ERR-074).
- Tudo o que a pessoa escolhe numa folha ou num formulário fica em `rememberSaveable`, para girar o celular e para o Android
  fechar o app (ERR-087).
- Lista com campo de texto: `Modifier.keyboardSpace()`; folhas sempre pela `CryoSheet` (ERR-080, ERR-059).
- Chaves de `LazyColumn` com prefixo por tipo; animação sempre finita e pelas APIs do Compose (ERR-029, ERR-033).
- Permissão conferida de novo toda vez que a tela volta (ERR-079); tela aberta de dentro de outra é empilhada com `nav.go`
  (ERR-071); gráfico que arrasta começa travado ou fica fora do arrastar entre as abas (ERR-072).
- "Esconder valores" esconde em tudo: no desenho, nas frases do motor e no leitor de tela (ERR-068, ERR-077), que diz
  "Valor escondido" (ACS-04), nunca os pontinhos. Tela nova ou mudada: abrir com "Esconder valores" ligado e conferir que
  nenhum texto nem descrição tem "R$" seguido de número; só os campos de digitar valor mostram o valor, de propósito
  (ERR-109, ERR-110). Botão flutuante tem nome e nunca fica coberto pela barra de mensagem (ERR-046, ERR-047).
- Valor em dinheiro numa caixa estreita (os blocos, os chips, as colunas) é sempre `MoneyText`: encolhe até caber e,
  escondido, diz "Valor escondido"; nunca um `Text` com reticências, que corta o valor (ERR-116). Para conferir: um
  valor de 12 algarismos, a tela em árabe e "Esconder valores" ligado.
- Bloco com mais de uma informação na linha de baixo (o do orçamento: como fecha o mês e a chance de passar) não tem
  limite de linhas: a frase de resumo de um bloco pode parar em duas com reticências, mas nunca a que traz um valor ou um
  segundo dado, que sumiria (ERR-118). Para conferir: o bloco ao lado de outro (meia tela, 393 dp), nas 14 línguas, linha
  a linha (nenhuma com reticências e a última terminando no fim do texto; o `hasVisualOverflow` da medida da semântica diz
  que passa sempre que o texto é mais estreito que a caixa).
- Texto de uma linha só que corta sem reticências (o título do calendário do Material, e todo `maxLines = 1` sem
  `TextOverflow.Ellipsis`) some calado: a data ou o valor que não cabe perde o fim (ERR-120). Peça do Material que mostra
  um dado assim passa por uma peça do Cryo que encolhe a letra até caber (o `CryoDatePicker`). Para conferir: a linha leva
  o texto inteiro (`getLineEnd(0)` igual ao tamanho do texto), nas 14 línguas e com a fonte no dobro; a largura da linha
  cortada cabe na caixa, e a conferência só pela largura passa com o defeito.
- "Esconder valores" vale também no que só aparece depois de uma ação: as folhas que a tela abre, a lista do que mudou e
  as linhas que só existem com um dado a mais (um remanejamento, um ajuste, um pagamento em parte). Para conferir: montar
  os dados que fazem tudo aparecer, abrir cada folha da tela e procurar "R$" seguido de número no texto e no leitor de
  tela (ERR-119). Uma varredura que só abre a tela com os dados de exemplo não vê o que eles não têm.

#### REC-05 Textos e línguas

- Todo texto no `strings.xml`, nas 14 línguas, no mesmo commit, com os mesmos marcadores (ERR-031).
- Número e data pela língua do Cryo (`Res.s`, `Res.p`, `AppLocale.locale`), nunca pelo celular nem por uma lista escrita no
  código (ERR-058, ERR-067); o relógio de 12 ou 24 horas pelo modelo da língua (ERR-086).
- Caminho de menu num texto ("Ajustes › Backup automático"): o nome de cada menu é copiado do próprio strings.xml de cada
  língua, nunca traduzido de novo; o `PrdConformanceTest` confere (ERR-105).
- Texto que vem de fora (voz, extrato, frase): todo espaço e toda quebra de linha viram um espaço comum antes de ler; nada de
  `!!` no resultado de uma expressão regular (ERR-069).
- Trocar a língua ou a moeda refaz o que tem texto fora das telas (os canais de aviso, o widget, a notificação do modo
  compras) e segue a última escolha da pessoa (ERR-075, ERR-076).
- Valor em dinheiro sempre pelo `Money` (nunca um `NumberFormat` direto na tela): em árabe, o espaço que não quebra
  colado nas letras precisa da marca de direção (RLM), que o `Money` já põe; sem ela, o Android quebra a linha ou corta o
  valor (ERR-115). Conferir a tela em árabe pela imagem e, no teste, pela linha desenhada de verdade (`onTextLayout`:
  uma linha só, sem reticências), nunca pela medida da semântica (`GetTextLayoutResult`), que refaz o texto noutra largura.

#### REC-06 Importação de extratos

- Nunca um extrato de verdade no repositório: diagnosticar fora do projeto, com `pdftotext -raw` e um teste temporário que é
  apagado; o guarda usa um extrato inventado no mesmo formato (ERR-010, ERR-055).
- Conferir três coisas: as entradas, as saídas **e o saldo de partida** (ERR-054).
- No PDF: os documentos mascarados antes de procurar o valor (ERR-049); período não é dia (ERR-050); a marca forte do banco
  vence a seção (ERR-051, ERR-052); os saldos nos três formatos de cabeçalho (ERR-055).
- A chave da importação leva a conta ou o cartão e o formato (ERR-023); só a linha marcada reserva o outro lado de uma
  transferência (ERR-092).
- O arquivo sem movimentações explica o que fazer (ERR-082); o relatório anônimo não leva nada da pessoa (ERR-007).

#### REC-07 Previsão e números do motor

- Mudança no previsor só entra medida no laboratório (`ForecastLabTest`), errando menos que a régua, inclusive no mercado do
  começo do mês e no mundo `MONTHLY_SHOP` (ERR-035, ERR-037).
- Faixa prometida é faixa conferida no passado (ERR-034); os mesmos dados dão o mesmo número em todas as telas (ERR-038,
  ERR-056).
- O fim do mês só com o real e o fixo, sem orçamento planejado (ERR-056, ERR-064); um agendado substitui só a ocorrência que
  ele cobre (ERR-060, ERR-061).
- O `Ledger` é refeito muitas vezes: nada nele pode ordenar ou copiar todas as movimentações (a armadilha do
  `EngineResourcesTest`, no CLAUDE.md).
- Um número que aparece em mais de um lugar (o valor por mês de uma meta, os meses até o prazo) sai de uma função só, e os
  outros lugares a chamam. Ao achar duas contas do mesmo número, juntar numa, e o teste compara os lugares, também no caso
  de borda (o prazo neste mês, já passado, sem sobra nenhuma): a folha da meta e a previsão contavam os meses de jeitos
  diferentes e davam dois valores por mês na mesma folha (ERR-121).
- Um valor "por mês" é conferido também depois de a pessoa fazer o que ele pede e na virada do mês: seguir a sugestão não
  pode mudá-la, nem levar a pessoa a ficar devendo (o valor por mês da meta caía depois de guardar a parte do mês e voltava
  no dia 1º; ERR-121).

#### REC-08 Privacidade, segurança e bloqueio

- Sem `INTERNET` e só as permissões do PRD; biblioteca nova só com a decisão registrada (ERR-008, PRC-07).
- Nada em `Log`, `println` ou `printStackTrace` (ERR-009); o motor e o "visto" da central guardam só HMAC; a senha dos
  backups nunca é guardada (RF-SEG-02).
- Bloqueado, o conteúdo não é composto; toda abertura do zero pede o desbloqueio; erro do sensor só libera aparelho sem trava
  (ERR-001 a ERR-003, ERR-039, ERR-070).
- Dados de teste nunca chegam aos de verdade: avisos e backup usam sempre `CryoApp.real` (ERR-012, ERR-014).

#### REC-09 Corrigir um erro

- Primeiro o teste que mostra o erro (falha no código de agora); depois o conserto na causa, não um disfarce (o Hanry não quer
  botão de "atualizar" nem de "limpar cache": LA13 da 1.9).
- Provar o guarda pondo de volta, de mentira, o comportamento antigo: guardar os originais numa pasta fora do projeto, ver o
  guarda falhar, devolver os originais e conferir com `cmp`.
- Procurar o mesmo defeito nos vizinhos antes de entregar: o ERR-089 tinha a causa do ERR-088; o ERR-105 apareceu ao escrever
  as mensagens do ERR-103 e do ERR-104.
- Uma falha que vai e vem não é instabilidade: achar a causa (o byte trocado pelo mesmo valor no `EngineSecurityTest`; os
  testes que dependiam do dia do mês, hoje com `midMonthDay()`).
- Nenhum guarda é apagado, desligado ou afrouxado; se o requisito mudou de verdade, o PRD muda primeiro e a linha do
  `docs/ERROS.md` registra a troca (o precedente do ERR-070, na LA8 da 1.8).
- A linha no `docs/ERROS.md` e, se o erro ensinou um jeito novo de trabalhar, o passo aqui, no mesmo commit.

#### REC-10 Fechar uma entrega

- A suíte inteira passando (em lotes, nunca duas rodadas do Gradle ao mesmo tempo), com o `PrdConformanceTest` e o
  `KnownIssuesTest`.
- PRD, `docs/ERROS.md`, CLAUDE.md e os anexos atualizados no mesmo commit.
- O backup zip da etapa; o commit com a identidade pública e a mensagem em inglês; o push só com o ok do Hanry.
- Para publicar (11.5): o APK de um clone limpo, conferido com `apksigner`; a Release só depois do push; a receita do F-Droid
  conferida com `check-jsonschema` e `fdroid rewritemeta` (as regras sem guarda automática do `docs/ERROS.md`).

#### REC-11 Demonstrações do "Aprender o Cryo"

- A cena usa as peças de verdade das telas (a mesma função da tela, com as peças marcadas por `demoMark`), nunca uma cópia
  desenhada à parte: quando a tela muda, a demonstração muda junto.
- A cena só depende do instante: não recebe toques, nunca navega e nunca grava (`Navigator.None`); os dados são os da pessoa,
  com os de exemplo só quando falta o que a lição precisa, só na memória e com ids negativos (RF-GUI-10). O teste passa por
  todas as demonstrações e confere que o banco e os ajustes continuam iguais.
- A câmera, o dedo e os destaques seguem as peças pelo nome, nunca por coordenadas (a cena muda com a língua, a fonte e os
  dados). A câmera com `fit` nunca corta a peça nos lados; para mostrar duas peças juntas (a linha nova e a barra do
  "Desfazer"), `keep`.
- Toda peça que o roteiro cita está na cena no instante em que é citada: o dedo sai junto com a folha, antes de ela acabar
  de descer, e nunca aponta para o que já fechou ou ainda não abriu; o `LessonDemoTest.cadaPecaDoRoteiroEstaNaCena` confere
  todas (ERR-108).
- Os quadros conferidos um a um numa folha de contato do passo inteiro (não só os das imagens do teste): em português, em
  árabe (espelhado), com a fonte em 200%, com os valores escondidos e com os dados que mudam o roteiro (sem o que a lição
  precisa; quem vem de uma versão anterior).
- Nada de pulo na cena: a lista rola devagar o bastante para o olho acompanhar, e cada passo termina parado o tempo de ler a
  legenda. Na legenda, o nome do botão é o da tela, e o caminho de menu segue a REC-05 (ERR-105).
- O dedo nunca passa por cima de outro botão, nem ao chegar nem ao sair: quando vir de baixo cruzaria outra peça (os
  atalhos do Início, a seta do mês, o "Cancelar" da folha), ele chega pelo lado do toque e, depois do toque, levanta ali
  mesmo. Um quadro parado nunca pode parecer um toque em outra peça (a demonstração do cartão).
- Depois do toque, o dedo levanta ali mesmo: some com um deslize pequeno (uns 5% para o lado e 15 a 20% para baixo, ainda
  dentro da peça), nunca na direção de um botão de baixo. Numa peça com vizinhas de todos os lados (os atalhos do Início,
  os chips, o teclado da calculadora, a grade de cores e de ícones) ele também pousa no lugar: aparece em cima da peça,
  sem viagem; no teclado, vai de tecla em tecla, como quem digita. O botão no pé da tela (o "Salvar" do cadastro, a aba,
  o "Adicionar uma compra") ele toca vindo de baixo, de fora da tela, e o campo com a calculadora no canto, pelo lado
  oposto ao dela.
- O arrasto é outro gesto: começa num texto, nunca num botão (o nome do mês, não as setas), e o dedo levanta no fim do
  arrasto, sem deslizar por cima do que a lista trouxe; o toque seguinte é um gesto novo, que chega pelo lado.
- O anel do toque fica na peça tocada e sai com ela: o kit não o desenha quando a peça sai da cena ou quando uma camada
  por cima a cobre (a folha, o diálogo e o aviso entram com `DemoLayer` e marcam o corpo com `demoCover`).
- O dedo some antes de uma folha cobrir o lugar dele (no botão que abre a folha, ele levanta logo depois do toque, antes
  de ela subir por cima). Quando o toque fecha uma folha, um diálogo ou o aviso, ela começa a sair uns 200 a 250 ms
  depois do toque (o anel aparece antes), e o dedo levanta enquanto ela sai.
- O contorno do destaque abraça o que aparece: a marca (`anchor`) fica na peça que se vê. Na linha agrupada, a margem dos
  lados vai por fora da marca (o `padding` antes do `anchor`, e `groupedRow(margin = 0.dp)` na linha); na linha que vai
  de ponta a ponta (as da Carteira), o contorno fica por fora, com folga positiva, sem cortar o texto.
- A cena segue a arrumação da pessoa (RF-ORG): o bloco que ela escondeu em "Organizar esta tela" não aparece, e o roteiro
  só cita, e a câmera só mostra, o que está à vista (o patrimônio na Carteira, `walletShowsWorth`).
- O que a demonstração escreve (os algarismos de um valor) só começa depois que o dedo levanta do campo: ele nunca cobre
  o que está sendo escrito. Muitos algarismos (o won, o peso colombiano) andam mais depressa, para o valor ficar pronto
  antes de o passo terminar.
- A mensagem do pé da tela (o "Salvo", o "paga") some antes de a câmera chegar perto de outra peça: a vista de perto
  nunca corta a mensagem pela metade. A legenda mais longa do roteiro ganha mais tempo parada no passo dela.
- Quando o roteiro depende do dia (o dia do modelo que já passou e sobe até hoje no "+"), os toques repetidos andam mais
  depressa quando são muitos e nunca passam de 1 s; o teste confere o caso com mais toques (o último dia do mês) dentro
  do tempo e com cada peça na cena.
- O roteiro segue o caminho simples, sem perguntas no meio: a regra pura dele (`cardPlan`, `billsPlan`) evita o que
  abriria uma pergunta do app (o valor da conta nova igual ao de um lançamento que já existe), e os testes conferem a
  regra, não só as imagens.
- A escolha do roteiro mostra a lição sem desvio: nos orçamentos, uma categoria de gasto do dia a dia (nunca a de uma
  conta fixa, a das dívidas ou "Outros", que têm o valor certo e trariam outra sugestão para o caminho), com vários gastos
  no mês (a barra enche aos poucos, não num salto só) e um limite que deixa a barra longe do tom de atenção (`budgetsPlan`).
- Um bloco em meia tela (dois blocos lado a lado), de perto: a câmera com o dobro do tamanho e encostada na borda da cena
  do lado dele (`ax` 0 no primeiro, 1 no segundo; em árabe e hebraico, espelha sozinho), para a borda da vista cair no vão
  entre os dois: ele aparece inteiro e o vizinho nunca sai cortado no meio. Antes, a lista para com a fileira dele no
  meio (`ListFocusColumn(centerTo = true)`): de perto, a vista não pega a barra de baixo. A folga do contorno é medida na
  tela, não na cena: de perto, ela não dobra. Enquanto a câmera chega, o resto da tela esmaece até sumir (os outros
  blocos, os cartões e os botões da largura da tela, a fileira das partes): de perto, a vista tem meia tela de largura, e
  uma peça da largura da tela sairia cortada na borda dela ("+ Novo" no lugar de "Novo orçamento"). Conferir sempre o
  caso com poucas peças (sem dados), em que a lista não rola e as peças da largura da tela ficam perto do bloco.
- Quando falta o que a lição mostra, o que falta entra pelos dados de exemplo, só na memória (RF-GUI-10), e nunca um
  estado vazio na tela: nos orçamentos, sem gasto no mês nas categorias sem orçamento, os gastos de exemplo
  (`LessonDemoData.Need.SPENDING`) fazem a barra encher; sem eles, a barra ficava vazia e o bloco dizia "Fecha o mês
  perto de R$ 0,00". A regra que escolhe onde eles entram é a mesma do roteiro (`LessonDemoData.fixed`, `everyday`): a
  categoria deles é a que o roteiro escolhe.
- Para rolar até uma parte de uma peça de verdade (uma categoria da grade, que é uma peça só), a parte marcada sobe pelas
  peças como linhas de alinhamento (`FocusPart`, `demoFocusPart`): elas passam até pelo `BoxWithConstraints` da grade, em
  qualquer língua e tamanho de letra, e a folha rola só o que falta para a parte aparecer inteira.
- O roteiro inteiro cabe em uns 20 a 25 s (RF-GUI-09; o teste aceita até 26 s), como o do painel do mês. Para encurtar,
  corte primeiro as legendas longas e as esperas, nunca o tempo de ler. A legenda do último passo continua na tela do
  fim, ao lado de "Ver de novo" e "Ir para", então o último passo não precisa segurar a leitura inteira (achado ao
  encurtar a demonstração das metas, que tinha 32 s).
- Os pontos da câmera e do dedo ficam na ordem do tempo. O tocador acha o trecho de cada instante pelo último ponto que
  já passou, e um ponto mais cedo que o anterior faz ele pular um pedaço do caminho: o dedo some de repente no meio do
  levantar. Ao mudar os tempos, o levantar de um toque termina antes de o dedo chegar ao toque seguinte. O
  `LessonDemoTest.cadaPecaDoRoteiroEstaNaCena` confere a ordem em todas as demonstrações (`outOfOrder`).

### 11.9 Conformidade automática (PRC-09)

`app/src/test/java/io/github/h3yk0/cryo/PrdConformanceTest.kt` confere, a cada `testDebugUnitTest`, as regras que dá para
conferir sozinho:

| Confere | Regra |
|---|---|
| Todo `.kt` começa com `// SPDX-License-Identifier: AGPL-3.0-or-later`; `LICENSE` é a AGPL v3 | RNF-LIC-01 |
| Manifesto sem `INTERNET`; só `POST_NOTIFICATIONS`, `USE_BIOMETRIC`, `RECORD_AUDIO` e `POST_PROMOTED_NOTIFICATIONS` declaradas; `allowBackup="false"` | RNF-PRIV-01, RNF-PRIV-03 |
| Nenhum emoji nos textos nem no código | RF-ILU-01 |
| Voz: nada de rede no código de voz nem na ponte nativa; CMake com `GGML_NATIVE` e KleidiAI desligados, caminhos da máquina trocados (`-ffile-prefix-map`), sem informação de depuração | RF-VOZ-10, RNF-PRIV-01 |
| Nenhum extrato (`.ofx`, `.csv`, `.xlsx`, `.xls`, `.pdf`) nem chave (`.jks`, `.keystore`) versionado; `keystore/` no `.gitignore` | RNF-PRIV-04, RNF-SEG-01 |
| Nenhuma cor fixa (`Color(0x…)`) em telas e componentes | DS-COR-02 |
| Toda rota de `Routes` está no catálogo de telas (5.2) | PRC-02 |
| Toda chave de texto existe nas 10 línguas, com os mesmos marcadores; nenhum `Text("...")` com texto escrito no código nas telas | RF-LNG-03, RF-LNG-04 |
| Todo caminho de menu nos textos ("Ajustes › Backup automático") é feito de nomes das telas e usa, em cada língua, a tradução desses mesmos nomes | RF-LNG-03, ERR-105 |
| As línguas dos `values-*` são as 10 do RF-LNG-01, iguais às da loja (fastlane) | RF-LNG-01, RF-LNG-07 |
| Todo caminho de arquivo citado no PRD existe; IDs do PRD não se repetem | PRC-02 |
| Existe o schema do Room da versão atual do banco | DAD-03 |
| `CHANGELOG.md` e `docs/CHANGELOG.pt-BR.md` têm a seção da versão atual; changelogs do fastlane com no máximo 500 caracteres | PRC-04, RF-LNG-09 |
| Nenhuma animação infinita (`rememberInfiniteTransition`, `infiniteRepeatable`) nas telas e componentes | DS-MOV-10 |
| Botão principal sempre com volume: nenhum `Button(` direto nas telas, só `CryoButton` | DS-PROF-05 |
| Toda folha que sobe de baixo é a `CryoSheet`: nenhum `ModalBottomSheet(` fora de `ui/components/Sheet.kt` | DS-PAD-03, ERR-059 |
| Nada em logs: nenhum `Log`, `println` ou `printStackTrace` no app | RF-SEG-07 |
| Motor sem Android e sem rede: `domain/engine` não importa `android.*` nem `java.net` | RF-MOT, RF-SEG-02 |
| O ícone e o selo não têm mais a estrela (G4) | DS-ICO-02 |
| Todas as rotas usam as transições do `Motion` (nenhum `NavHost` sem elas) | DS-MOV-02, DS-MOV-03 |
| `README.md` em inglês e os 9 `docs/readme/README.<língua>.md` existem, cada um com a linha das 10 línguas, e toda imagem ou arquivo que citam existe | RF-LNG-09 |
| As 10 pastas da loja têm as imagens das telas (`phoneScreenshots/`) | RF-LNG-10 |

Regra nova que dá para conferir sozinha **entra nesse teste**.

### 11.10 Papéis (PRC-10)

| Papel | Quem | Faz |
|---|---|---|
| Dono do produto | Hanry | Decide o que entra, aprova requisitos, imagens, APK e publicação. |
| Desenvolvimento e revisão | Claude Code | Mantém o PRD, implementa, testa, revisa, gera o APK, publica com aprovação. |
| Comunidade | Quem usa | Issues e relatórios anônimos de importação. |

---

## 12. Roadmap

| Versão | Situação | Conteúdo |
|---|---|---|
| 1.0 | ✅ 01/10/2026 | Registro por frase e voz, visão geral, previsão, calendário, fluxo, cartões e parcelas, contas fixas, orçamentos, metas, investimentos, bloqueio, backup em arquivo. |
| 1.1 | ✅ 02/10/2026 | Dívidas, arquivo, compilação reproduzível. |
| 1.2 | ✅ 03/10/2026 | Backup automático (pasta e nuvem). |
| 1.3 | ✅ 06/11/2026 (GitHub) | Importar extrato, modo desenvolvedor, correções de bloqueio. |
| **1.4** | ✅ 06/11/2026 (GitHub; F-Droid pela etiqueta) | **AGPL** (RNF-LIC-01) · **PRD e conformidade** (PRC-01..10) · **Direção visual 2.0** em todas as telas (DS-DIR-01..05, RF-INI-11..17) · **Mais fácil**: 4 abas (RF-INI-14), atalhos, restaurar na apresentação (RF-BOA-06) · **10 línguas** (RF-LNG) e **moeda do país** (RF-MOE), frases nas 10 línguas (RF-REG-09), extratos de outros países (RF-IMP-21) · Bancos do Hanry (RF-IMP-20) · **Passeio animado** "Como usar o Cryo" (RF-TOUR) · **Movimento** em todo o app (DS-MOV) · **GitHub nas 10 línguas**, inglês como principal (RF-LNG-09, RF-LNG-10). |
| **1.5** | ✅ 16/11/2026 (só no GitHub). Junta as cinco etapas feitas depois da 1.4 | **Etapa 1**: **Ícone novo G4** (DS-ICO-02..05) · **Profundidade** em todo o app, com peso de app de iPhone (DS-PROF-01..09) · vibração ao toque · **Motor financeiro** robusto, todo no aparelho (RF-MOT-01..15): recorrências, previsão com faixa, próximos meses, fora do padrão, saúde financeira, ritmo das categorias, juros e plano das dívidas, rendimento real, metas, categoria aprendida, 500 testes de garantia · **Proteção dos dados** com hash e criptografia (RF-SEG). <br>**Etapa 2**: **Voz no aparelho** (RF-VOZ-01..12): Whisper local, microfone ao vivo com animação de eco, vocabulário da pessoa, números por extenso, vários lançamentos numa frase, correções faladas. <br>**Etapa 3**: **Avisos inteligentes** no estilo Duolingo, todos no aparelho (RF-AVI-01..11, com figurinha animada e modo compras ao vivo) · **sons próprios** de cristal (RF-SOM) · **momentos animados** (RF-MOM: meta, orçamento, sequência, fechamento do mês) · **ilustrações próprias** no lugar dos emojis (RF-ILU) · **banco versão 4** e **painel geral dos gastos**, remanejar só no mês (RF-ORC-04/06, DAD-12..14) · **alertas de orçamento** ao salvar e pelo ritmo (RF-ORC-04/05) · **botão de voz ao alcance do polegar** (RF-ALC, One UI) · **voz mais rápida** (RF-VOZ-13). Widgets (RF-WID-01): depois. <br>**Etapa 4**: **Auditoria do código inteiro** com as correções (RF-AUD-01..07) e a **biblioteca de erros como lei** (`docs/ERROS.md`, PRC-08) · **Previsor novo, feito do zero** (RF-PRV-01..09): conjunto de modelos clássicos pesados pelo passado da própria pessoa, faixa conferida no passado (calibração conforme), época do ano, previsão por categoria com a chance de passar do limite, investimentos "se continuar como foi" (rentabilidade no tempo, sobe e desce, maior queda, 1/3/5 anos), e as telas que explicam a conta. <br>**Etapa 5**: **Contas fixas e extrato** (RF-CFX-01..08: o Cryo reconhece o pagamento da conta fixa na linha importada, arruma o que já entrou em dobro e não conta duas vezes na previsão) · **Perfil** (RF-PRF-01..04: a bolinha com desenho, emoji ou foto abre um painel bonito no lugar da engrenagem) · **Guia "Aprender o Cryo"** (RF-GUI-01..07: dicas por regras, no ritmo de quem usa, no máximo uma por dia). · **Cartão** (RF-CAR-07 corrigido, RF-CAR-10 e 11, do issue #3: estorno à mão, escolher a fatura, ajustar o total) · **Sons mais abafados** (RF-SOM-01 revisto). |
| **1.6** | ✅ 21/11/2026 (GitHub; F-Droid depois do merge request da receita) | **Modelo de voz fora do APK**, com seis modelos para escolher (RF-VOZ-15) · **fim do mês que fecha** (RF-PRV-10) e **com os orçamentos** (RF-PRV-11) · **orçamento pela renda** (RF-ORC-07/08) e **com as contas fixas** (RF-ORC-09) · **russo, ucraniano, árabe e hebraico** (RF-LNG-11) · **lotes LA1–LA8**: saúde no Início (RF-INI-18), extrato da conta com o saldo a cada lançamento (RF-CON-08), a conta de cada lançamento à vista e o filtro por conta (RF-EXT-08/09), agendados com cara própria (RF-EXT-10), contas previstas e pular um mês (RF-EXT-11, RF-FIX-12, banco versão 6), a fatura da tela e o último dia no lançamento (RF-CAR-12, RF-LAN-10), previsão de metas (RF-MOT-16) e "Como vou fechar o ano?" (RF-MOT-17), a lista de idiomas que tremia (ERR-059). |
| **1.7** | ✅ 23/11/2026 (GitHub; F-Droid pelo !58818) | Melhorias pequenas e caça a travamentos (LA1–LA6 da 1.7, seção 11.1c): **nenhuma tela trava** (RNF-EST-01) · **saúde financeira sempre no topo** de Análises (RF-ANA-08) · **fluxo do dinheiro numa caixa só**, com as vistas **Barras e Funil** (RF-ANA-09) e o **toque que abre as movimentações** (RF-ANA-10, RF-EXT-12) · **calendário de calor nas cores da temperatura** (RF-ANA-02, DS-COR-06). |
| **1.8** | ✅ 03/12/2026 (GitHub; F-Droid pelo robô, com a etiqueta `v1.8`) | As LAs da 1.8 (seção 11.1d): **cor do tema** (10 prontas, as do papel de parede e uma cor livre; RF-TEM-01..05) com o **ícone** (RF-ICO-01..04) e o **widget** (RF-WID-09) acompanhando · **datas festivas**: Natal e Réveillon, com enfeites, o Papai Noel com o trenó, fogos e sons baixinhos (RF-FES-01..07) · **widget no estilo do Clima da Samsung** (RF-WID-08) · **Pizza** no fluxo (RF-ANA-11) · **cartão de crédito dentro da conta** (RF-CON-09) · **o gráfico do ano travado** (RF-MOT-18) · **o Voltar com memória** (RF-GES-04) · **GitHub Sponsors** no app (RF-AJU-14) · o passeio em "Aprender o Cryo" (RF-GUI-08) · o **modo privacidade sem o bloqueio** (RF-BLQ-09). |
| **1.9** | ✅ 04/12/2026 (GitHub; F-Droid pelo robô, com a etiqueta `v1.9`) | Versão normal (decisão do Hanry, 03/12/2026): primeiro os **defeitos** que ele achou no teste da 1.8, cada um com a sua linha no `docs/ERROS.md` e o teste-guarda que falha no código anterior (ERR-073 a ERR-087, PRC-08), depois as novidades (seção 11.1e): **as mudanças na hora**, com uma fonte única para cada arquivo de ajustes (RNF-EST-02) · **a língua e a moeda que trocam tudo na hora**, inclusive pela língua do celular e pela página de idioma do Android 13+ (RF-LNG-12) · **nenhum campo atrás do teclado** (RNF-ACS-02, issue #10) · **a carteira de dinheiro que nunca fica negativa** (RF-CON-10) · **a importação** que explica o arquivo sem movimentações, mostra o Identificador em "Escolher colunas" e leva o começo do arquivo no relatório (RF-IMP-25, RF-IMP-26, RF-DEV-06) · **o horário livre do lembrete** (RF-AVI-12) · **a transferência para outra conta da pessoa** (RF-IMP-27) · **notas no lançamento** (RF-LAN-11, RF-EXT-13, issue #12) · **o botão do meio: Voz ou Escrever** (RF-ALC-05, issue #11) · **Planejar em cinco partes**, com Investimentos e Dívidas (RF-PLA-01, 02) · **Simular compras** (RF-SIM-01..04). A LA11 (mais categorias e ícones, RF-AJU-15 e 16) passou para a 2.0 (decisão do Hanry, 04/12/2026). |
| 2.0 | 🟡 Salva no GitHub em 10/12/2026, no branch `versao-2.0` (sem merge no `main` e sem Release); pronta para o teste do Hanry desde 09/12/2026; em desenvolvimento desde 04/12/2026; escopo e DLA aprovados pelo Hanry, seção 11.1f | **Contas fixas e o sino sem travar** (LA1, issue #15: RNF-EST-03, ERR-088 e ERR-089; feita) · **Calculadora no campo de valor** (LA2, RF-CAL-01..04; feita) · **Contas a receber** (LA3, "Me devem": RF-DIV-10..14 e DAD-18; o espelho das dívidas, pedido de quem usa no issue #3; no Tally é "loans and lendings", por pessoa, com vários saques e pagamentos parciais; feita) · **Mais categorias e ícones, e um emoji como ícone** (LA4 = LA11 da 1.9, RF-AJU-15 e 16; as prévias de 03/12/2026 aprovadas; feita) · **O "Aprender o Cryo" animado** (LA5, RF-GUI-09..14; a prévia aprovada em 05/12/2026; **11 das 21 lições** com a demonstração, decisão do Hanry de 09/12/2026, e as outras 10 na 2.2). Pronta para o teste do Hanry em 09/12/2026 (histórico 3.70); a publicação espera o ERR-112 a 114. |
| 2.1 | 🔵 Proposta (decisão do Hanry, 04/12/2026; confirmada em 09/12/2026: "A 2.1 continua só UPIE e Motor de Seleção") | **UPIE**, o motor que entende o que aconteceu com o dinheiro (documento do Hanry, "LA — UPIE", 03/12/2026, em `docs/UPIE.md`; resumo no fim da seção 11.1e; começa por uma auditoria) · **o Motor de Seleção** (o seletor). |
| 2.2 | 🔵 Proposta (decisão do Hanry, 09/12/2026) | **As outras 10 demonstrações do "Aprender o Cryo"** (RF-GUI-09..13, a partir das metas: as metas, as dívidas, os investimentos, a previsão, a saúde, o que se repete, o backup, o bloqueio, importar extrato e o modo compras). A das metas ficou pronta antes da decisão e está guardada fora do código (o patch e os arquivos no backup 24, `_sessao/metas-2.2/`): na 2.2, ela volta e é conferida de novo. |
| Em stand-by | ⏸ (decisão do Hanry, 04/12/2026) | **Importar do XPENC** (LA3 da 1.8, issue #5: espera o arquivo de teste) · **Cryo para iPhone (iOS), publicado na AltStore PAL** (pedido do Hanry, 03/12/2026; pede um estudo próprio antes da LA: como aproveitar o código do Android, as exigências da Apple e o custo). |
| Ideias para depois | — (estavam no roteiro proposto da 2.0 e ficaram de fora do escopo aprovado) | **Corrigir o saldo de uma conta** (digitar quanto a conta tem de verdade e o Cryo lança a diferença, como o "Ajustar total" da fatura, RF-CAR-11) · **Escolher vários lançamentos no Extrato** (segurar para marcar, apagar em lote) · dívida quitada e última parcela como momentos (RF-MOM-04) · as lições que ficaram fora do guia · **corrigir um número no meio do valor** sem apagar tudo, valendo para todos os campos de valor (pedido de quem usa no issue #3; resposta do Hanry, 04/12/2026) · **anotar "Me devem" por frase e por voz** ("emprestei 50 pro João"; RF-DIV-10). |

> **Olhada no Tally** (14/11/2026, sugestão de quem usa; https://github.com/IamAndelib/Tally-android). O que ele tem e o
> Cryo não: correção de saldo ("digite quanto a conta tem de verdade"), seleção de vários lançamentos de uma vez,
> calculadora no campo de valor, empréstimos por pessoa com vários saques, widget, layout de duas colunas em tablet e
> vibração com intensidade. O que o Cryo tem e ele não: orçamentos, previsão, contas fixas, importação de extratos, voz
> e o guia. As cinco primeiras ideias entraram no roteiro da 1.8 (eram da 1.6 e depois da 1.7, que virou a versão das melhorias pequenas); o resto fica anotado aqui para não se perder.

## 13. Glossário

| Termo | Significado |
|---|---|
| Fatura em foco | A fatura que importa agora: a fechada ainda não paga ou, se não houver, a aberta. |
| Patrimônio | Contas + investimentos + caixinhas − cartões − dívidas. |
| Caixinha / meta | Dinheiro separado para um objetivo, que sai de uma conta. |
| Modo de teste | Banco de dados separado com dados de exemplo, para testar sem mexer nos dados de verdade. |
| Compilação reproduzível | Qualquer pessoa compila o mesmo código e chega ao mesmo APK, byte a byte. |
| AGPL | GNU Affero General Public License: licença livre; quem distribuir versões modificadas precisa liberar o código. |
| Moeda do app | A única moeda em que o Cryo mostra todos os valores (RF-MOE-01). |
