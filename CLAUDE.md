# Cryo — guia geral do projeto

Este arquivo reúne tudo o que é preciso para continuar o Cryo. O Claude Code lê este arquivo sozinho ao abrir a pasta.

> **Regra principal: o PRD manda.** Tudo o que o app faz e como ele é feito e mantido está em **[docs/PRD.md](docs/PRD.md)**,
> com um código para cada item (RF-, RNF-, DS-, TXT-, PRC-...). Toda mudança segue o ciclo do PRD (PRC-01) e a definição de
> pronto (PRC-04): primeiro o PRD, depois o código, os testes e a revisão. `PrdConformanceTest` confere sozinho as regras que
> dá para conferir (licença, permissões, cores fixas, catálogo de telas, schema do banco, changelogs). Este CLAUDE.md é o guia
> de trabalho no código; se ele disser outra coisa que o PRD, vale o PRD.
Para mexer em telas, leia também **[docs/VISUAL.md](docs/VISUAL.md)**. Para a importação de extratos, **[docs/IMPORTACAO.md](docs/IMPORTACAO.md)**.

Este arquivo é **público** (vai para o GitHub junto com o código): nunca escrever aqui senhas, chaves ou dados pessoais.

Situação descrita aqui: **10/12/2026**.

---

## 1. O que é o Cryo

App Android de finanças pessoais: simples de usar, completo, **offline** e de código aberto. Nasceu de uma necessidade real do
Hanry, com a intenção de ajudar outras pessoas a organizar o dinheiro. Tem gente usando de verdade: cuidado redobrado com os dados
de quem já usa (migrações do banco, backups antigos).

O que ele faz: registro de gastos por frase ou voz ("almoço 32,50 no débito", "tv 1200 em 10x no cartão"), previsão do fim do
mês, calendário de calor dos gastos, fluxo do dinheiro, cartões de crédito com faturas e parcelas, dívidas, contas fixas com
lembrete, orçamentos por categoria, metas e caixinhas, investimentos, backup automático (pasta ou nuvem) e, a partir da 1.3,
importação de extratos do banco (OFX, CSV, XLSX, PDF) com conferência antes de entrar.

## 2. Identidade

| Item | Valor |
|---|---|
| Nome | Cryo · slogan "Seu dinheiro, claro como gelo." |
| ID do app | `io.github.h3yk0.cryo` (debug: `io.github.h3yk0.cryo.debug`) |
| Autor público | Hanry Franco |
| Licença | AGPL-3.0-or-later a partir da 1.4 (até a 1.3: GPL-3.0-or-later). Cabeçalho SPDX em todo arquivo `.kt` |
| Código | https://github.com/H3yK0/cryo (branch `main`, tags `vX.Y`) |
| F-Droid | https://f-droid.org/packages/io.github.h3yk0.cryo/ (publicado; receita em `docs/fdroid/`) |
| Releases | https://github.com/H3yK0/cryo/releases (APK `Cryo-X.Y.apk` em cada uma) |
| Idioma | 14 línguas a partir da 1.6 (base pt-BR; en, es, fr, de, it, ja, ko, zh-CN, hi e, desde a 1.6, ru, uk, ar e he — pasta `values-iw`), na moeda escolhida. 10 línguas na 1.4 e na 1.5; até a 1.3: só português e reais |
| Assinatura | Chave própria do Hanry. SHA-256 do certificado: `6e13e284c2f00b72473589391776ed2f28dbad5506f515de3fac99a364a3a2e7` |

## 3. Onde estamos

| Versão | versionCode | Situação |
|---|---|---|
| 1.0 | 1 | Publicada (GitHub, tag `v1.0`) |
| 1.1 | 2 | Publicada (GitHub) |
| 1.2 | 3 | Publicada no GitHub e no F-Droid (commit `a9b3d209bc51ee7531afda8174192a94f1e36f81`). |
| 1.3 | 4 | **Publicada no GitHub em 06/11/2026** (Release `v1.3` com `Cryo-1.3.apk`; etiqueta no commit `5377d7a`, branch `versao-1.3`). |
| 1.4 | 5 | **Publicada no GitHub em 06/11/2026** (Release `v1.4` com `Cryo-1.4.apk`, SHA-256 `4208d49e…82b5`; etiqueta no commit `f8a402b`, branches `main` e `versao-1.4`). F-Droid: merge request **!56186** (licença AGPL + build da 1.4) **aceito em 07/11/2026** (por @linsui); a 1.4 entra na loja quando o servidor do F-Droid compilar e conferir com o APK da Release (alguns dias). |
| 1.5 | 10 | **Publicada no GitHub em 16/11/2026** (Release `v1.5`, etiqueta no commit `18444d8`, branches `main` e `versao-1.5`). **Não vai para o F-Droid** (decisão do Hanry, 16/11/2026): o modelo de voz ia dentro do APK (ERR-057). Junta as cinco etapas feitas depois da 1.4 (descritas abaixo). |
| 1.6 | 11 | **Publicada no GitHub em 22/11/2026** (o Hanry testou o APK e deu o "pode publicar" em 21/11; push de `main` e `versao-1.6` no commit `ddeb228`). As **Releases** foram criadas pelo Hanry na página do GitHub em 22/11/2026 (conferidas com `get_release_by_tag`): `v1.6` (etiqueta em `ddeb228`, `Cryo-1.6.apk` com SHA-256 `daebb287…3e86ee`, o mesmo testado) e `voice-model-1` (etiqueta no commit da 1.4, `f8a402b`; `ggml-base-q5_1.bin` com SHA-256 `422f1ae4…8898` e a licença MIT). Daqui não dá para criar etiqueta nem Release (o push de etiqueta é recusado pela rede, HTTP 403): elas nascem com a Release. Falta o **merge request do F-Droid**, que é do Hanry (`docs/fdroid/1.6-receita.md`). Modelo de voz fora do APK, o fim do mês real, orçamento pela renda e o Geral, 4 línguas novas, os lotes LA1–LA8 e o visual em blocos com a central de avisos (descrição abaixo). **Reconstruída em 20/11/2026**: o contêiner foi apagado com a 1.6 sem commit (veja "Salvar o trabalho" na seção 4). |
| 1.7 | 12 | **Publicada no GitHub em 23/11/2026** (o Hanry deu o "pode salvar e publicar": commit `e654824`, push de `versao-1.7` e `main`; a Release `v1.7` com `Cryo-1.7.apk`, SHA-256 `7b8fe0de…157af0`, foi criada por ele). Depois, o GitHub Sponsors (`.github/FUNDING.yml` e o botão nos 14 READMEs, commit `6705f7b`, em `main` e `versao-1.7`). F-Droid: o merge request **!58818** ("Update Cryo to 1.7") reprovou primeiro no build da **1.6, que não saiu reproduzível** (o `classes.dex` diferente); o mantenedor tirou o bloco da 1.6 e o **build da 1.7 passou** (a 1.7 é reproduzível). Falta o aceite. |
| 1.8 | 13 | **Publicada no GitHub em 03/12/2026** ("publique esta versão": push de `versao-1.8` e `main`; a Release `v1.8`, com `Cryo-1.8.apk`, é do Hanry). Salva em 02/12/2026: o Hanry deu o "pode salvar e commitar" ("a 1.8 é muito grande, vamos lançar ela logo"; as próximas alterações vão para a 1.9). Commit no branch `versao-1.8`, saído do `6705f7b`; push no "publique esta versão" de 03/12/2026. A DLA foi aprovada por ele em 24/11/2026 (PRD 11.1d: as LAs 1, 2 e 4 a 12; a LA3, importar do XPENC, foi para a 1.9). APK de teste `Cryo-1.8.apk` (SHA-256 `5bedaf906c4f3ff7cb2224a931a51b24331ec6ba5984e61bdb373abd107302ac`, 9,7 MB), compilado num clone limpo do commit `90152e3` e entregue em 02/12/2026; compilado de novo em outra pasta, sem a chave e com a assinatura copiada (`apksigcopier`), sai idêntico byte a byte; permissões iguais às da 1.7 (nenhuma de internet). Não precisa de merge request no F-Droid (os mesmos passos de compilação). |
| 1.9 | 14 | **Publicada no GitHub em 04/12/2026** ("lança a 1.9": push de `versao-1.9` e `main`; a Release `v1.9`, com `Cryo-1.9.apk`, é do Hanry). Testada por ele no mesmo dia (o APK de depuração: "o app tá simplesmente perfeito") e salva com o "pode comitar": commit `720db7f` no branch `versao-1.9`, saído do `4726f85` (os commits seguintes só mexem nos documentos). **Sem a LA11, que passou para a 2.0** (decisão do Hanry, 04/12/2026; as prévias dos ícones e do filtro do emoji esperam o ok dele). Os defeitos que ele achou no teste da 1.8 primeiro (ERR-073 a ERR-086), depois as novidades (PRD 11.1e; na revisão da LA10, o ERR-087). O APK do teste foi o de depuração (`Cryo-1.9-debug.apk`, ID `.debug`, SHA-256 `6a8eff9ea67d2c58d663e6bd31b9d7f7274f03ed29a2623f04f7369a89b33e18`, 31,8 MB por não ser encolhido, assinado com a chave de depuração do contêiner), compilado num clone limpo do `4726f85` com o backup 16 por cima; as permissões e as bibliotecas são as da 1.8 (o manifesto e as dependências não mudaram). A chave voltou ao contêiner no mesmo dia (`keystore/`, fora do git). APK assinado `Cryo-1.9.apk` (SHA-256 `b1d01875d9137da1e3c307777fada020d4895c5be9d412e683126567f87548c7`, 9,9 MB), compilado num clone limpo do commit `720db7f` e entregue em 04/12/2026; compilado de novo em outra pasta, sem a chave e com a assinatura copiada (`apksigcopier`), sai idêntico byte a byte; o certificado é o da seção 2, as permissões são as da 1.8 (nenhuma de internet) e as bibliotecas nativas estão alinhadas a 16 KB. Não precisa de merge request no F-Droid (os mesmos passos de compilação). |
| 2.0 | 15 | **Salva no GitHub em 10/12/2026** (o ok do Hanry: "faz o commit e o push para o GitHub dessa versão da 2.0"; commit `74477a9` no branch `versao-2.0` e push, PRD 3.71; sem merge no `main`, sem etiqueta e sem Release). Em desenvolvimento desde 04/12/2026 (PRD 11.1f). Começa pelas correções ("comece a 2.0 pelas correções"): a **LA1**, Contas fixas que travavam ao abrir (issue #15, item 8) e o sino do Início (o mesmo remédio), com a DLA aprovada pelo Hanry e **feita em 04/12/2026, sem commit** (o trabalho está nos backups zip entregues a ele; commit-base `75d3713`). A **LA2**, a calculadora no campo de valor, a **LA4**, mais ícones, o emoji como ícone e as 15 categorias sugeridas, e a **LA3**, "Me devem" (banco 7, backup 3), **feitas em 04/12/2026, sem commit**. Em seguida, as correções da auditoria do Goiaba sobre o backup 4 (pedido do Hanry, 04/12/2026: as quatro da 2.0 e as duas pendências da auditoria da 1.9, ERR-090 a ERR-096), **feitas em 04/12/2026, sem commit**, antes da LA5. A **prévia da LA5** (duas demonstrações) foi **aprovada pelo Hanry em 05/12/2026** ("1: certo, aprovados"), com as duas dúvidas da resposta 14 respondidas no mesmo dia (sim nas duas), e as correções da auditoria do backup 6 (o Goiaba e a Maçã, ERR-097 a ERR-100; "Inclua e faça as correções antes de comitar") foram **feitas em 05/12/2026**, com o **commit local** no branch `versao-2.0` (saído do `75d3713`), **sem push**. **Lista fechada** pelo Hanry em 04/12/2026 (a DLA das novidades, no PRD 11.1f, foi **aprovada por ele no mesmo dia**, com 15 respostas; na ordem calculadora → ícones → "Me devem" → Aprender): a correção, a calculadora no campo de valor, as contas a receber, a LA11 da 1.9 e o "Aprender o Cryo" animado; a UPIE e o seletor vão para a 2.1; o iPhone e o XPENC ficam em stand-by. A **LA5** (o "Aprender o Cryo" animado, RF-GUI-09..13) está **em andamento desde 05/12/2026**: a base (o tocador, a tela TELA-DEMO, o cartão da dica com três botões e a lista) e as 4 primeiras demonstrações (frase, calculadora, simular compras e "Me devem") ficaram prontas e conferidas quadro a quadro em 05/12/2026 (backup 8). No meio dela, as **correções da auditoria do backup 7** (a Maçã, ERR-102 a ERR-105; "Corrige primeiro") e o **livro de receitas** (PRD 11.8a, PRC-13), **feitos em 05/12/2026**, com o segundo **commit local** no `versao-2.0` (que leva também a base da LA5), **sem push**. Em 06 e 07/12/2026, as **correções da reauditoria do backup 10** (o Goiaba, ERR-104 reaberto, ERR-106, ERR-107 e o seguimento do ERR-103; "prioridade máxima"), com a LA5 pausada: um commit por erro no branch `correcoes-2.0` (saído do segundo commit local), depois levado ao `versao-2.0`, **sem push**; suíte inteira com 1.501 testes, nenhuma falha; backup 13. Em 07/12/2026 a **LA5b** voltou: **8 das 21** demonstrações prontas (frase, voz, editar, calculadora, categorias, cartão, simular compras e "Me devem"), com os defeitos achados no caminho (ERR-108 a ERR-111), **sem commit** (backups 14 a 16); em 08/12/2026, as 8 revistas pelos passos novos da REC-11 (o dedo e o contorno; backup 17) e a das contas fixas (**9 das 21**), com dois defeitos achados nela (ERR-115 e ERR-116; backup 18); no mesmo dia, a dos orçamentos (**10 das 21**), com o ERR-118 achado nela e os gastos de exemplo quando a pessoa ainda não gastou no mês (backup 19), e a do painel do mês (**11 das 21**), com o ERR-119 achado nela (backups 20 e 21). Em 09/12/2026, a das metas ficou pronta, com o ERR-120 e o ERR-121 achados nela, e o Hanry decidiu: **a 2.0 sai com as 11** ("Lançar com as 11"). As outras 10 vão para a **2.2**, inclusive a das metas, que está guardada fora do código no backup 24. A 2.1 continua só com a UPIE e o Motor de Seleção. **Pronta para o teste do Hanry em 09/12/2026** (o fechamento, LA5c, PRD 3.70: versão 15, as notas da versão, os READMEs, o guia visual e as imagens da loja; suíte inteira com 1.583 testes, nenhuma falha; APK de depuração `Cryo-2.0-debug.apk`, SHA-256 `f1f5bbb071e286bbcd08b7d401739fc4474ae980517a3f5662f8c1370da32667`, compilado num clone limpo do `75d3713` com o backup 25 por cima). Os três achados da Maçã no `b7cae29` (ERR-112 a 114, níveis 4 / 4 / 4 no Bugômetro, que bloqueiam o merge e a publicação) esperam a confirmação dela e o ok do Hanry. |

> **Numeração (decisão do Hanry, 12/11/2026).** A próxima versão pública é a **1.5** e ela junta tudo o que veio depois da 1.4.
> O trabalho foi feito em cinco etapas, que na época tinham nome de versão mas nunca saíram: **etapa 1** (ícone, profundidade,
> motor financeiro, proteção dos dados), **etapa 2** (voz no aparelho), **etapa 3** (avisos, sons, momentos), **etapa 4**
> (auditoria, biblioteca de erros, previsor novo) e **etapa 5** (contas fixas × extrato, perfil, guia, cartão). Onde o histórico
> do PRD, os comentários do código, os nomes de testes (`Screens17Test`, `Audit18Test`, `Screens18Test`, `Screens19Test`) ou os
> branches antigos (`versao-1.6` a `versao-1.9`, marcos de trabalho que não serão publicados) disserem 1.6, 1.7, 1.8 ou 1.9,
> leia etapas 2 a 5 da 1.5. A versão seguinte a esta será a 1.6 de verdade.

A inclusão no F-Droid foi aceita (merge request !50813 no fdroiddata, "New app: Cryo", aceito em 06/10/2026). A receita usa
compilação reproduzível com a chave do Hanry e atualização automática por tag (veja a seção 11).

### O que a 1.3 traz (branch `versao-1.3`)

- **Importar extrato do banco**: OFX, CSV, planilha XLSX (e o ".xls" que na verdade é HTML), PDF. Conferência antes de importar,
  categorias sugeridas, repetidas desmarcadas, fatura de cartão (escolha da fatura, sinais invertidos sozinhos), pagamento de
  fatura reconhecido e convertido em pagamento do cartão, desfazer. Detalhes em `docs/IMPORTACAO.md`.
- **Modo desenvolvedor** (7 toques na versão em Ajustes › Sobre): modo de teste com banco separado (`cryo-teste.db`) e dados de
  exemplo, extratos de exemplo de todos os formatos, JSON de teste, relatório da leitura (com versão anônima).
- **Correção de segurança**: o bloqueio agora aparece também quando o Android mata o app em segundo plano e restaura a tela
  (antes passava direto). Bloqueado, o app sai da tela com o estado guardado: ao desbloquear, a pessoa volta para onde estava.
  Com o bloqueio ligado, a miniatura em Recentes não mostra os dados (Android 13+).
- Lembretes e backup automático sempre usam os dados de verdade (mesmo com as telas no modo de teste).
- Banco de dados versão 3 (coluna `importKey` em `transactions`).

Uma revisão independente encontrou 15 problemas na 1.3, todos corrigidos. A **revisão final** (20/10 a 01/11/2026) confirmou as 15
correções no código e achou outros 17 problemas (lista na seção 13), **todos corrigidos**; os de dinheiro, dados e bloqueio têm testes que falham no
código anterior. Todos os testes passam.

### O que a 1.4 traz (branch `versao-1.4`)

- **10 línguas** (RF-LNG): todo texto em `res/values*/strings.xml` (base `values/` = pt-BR; `values-en`, `-es`, `-fr`, `-de`, `-it`,
  `-ja`, `-ko`, `-zh-rCN`, `-hi`). Segue a língua do celular (inglês se não for uma das 10); Ajustes › Idioma e moeda troca na hora.
- **Moeda do app** (RF-MOE): 20 moedas, padrão pelo país do celular; trocar não converte (só muda o símbolo e o formato).
- **Registro por frase nas 10 línguas** (`domain/PhraseLang.kt`), inclusive japonês e chinês (sem espaços), coreano (partículas) e hindi.
- **Importação de outros países**: colunas nas 10 línguas, datas mês/dia descobertas pelo arquivo, valores e moedas de cada país,
  Shift_JIS/CP949/GB18030, PDF em outros formatos, pagamento de fatura e categorias em outras línguas.
- **Visual 2.0** em todas as telas, **4 abas** (Carteira dentro do Início), **restaurar backup na apresentação**, licença **AGPL**,
  **PRD** (`docs/PRD.md`) com conformidade automática (`PrdConformanceTest`).
- **Passeio animado "Como usar o Cryo"** (RF-TOUR, `ui/screens/Tour.kt`): 5 páginas depois das boas-vindas e em Ajustes › Sobre,
  com ilustrações animadas feitas com os próprios componentes, na língua e na moeda de quem usa.
- **Movimento** (DS-MOV, `ui/components/Motion.kt`): telas deslizam (eixo X), abas com fade-through, barra de abas animada, saldo
  que conta, barras e gráficos que crescem, itens do Extrato animados, atalhos que encolhem ao toque. Respeita "Remover animações".
- **GitHub nas 10 línguas** (RF-LNG-09): `README.md` em inglês (principal) e `docs/readme/README.<língua>.md`; imagens das telas em
  cada língua no fastlane (RF-LNG-10, `StoreScreenshotsTest`), usadas pela loja e pelos READMEs.
- Dados de exemplo na escala de cada moeda (`SampleData.m()`): salário de R$ 4.200 vira ¥210.000, ₩2.520.000.
- Loja (fastlane) nas 10 línguas. Banco de dados continua na versão 3 (sem migração nova).

### O que a 1.5 traz — etapa 1: ícone, profundidade, motor financeiro e proteção dos dados

- **Ícone novo G4** (DS-ICO-02..05): o C quadrado agora **dourado, com espessura e fio de luz**, sem a estrela. Escolhido depois
  de uma pesquisa de psicologia da atenção (cor quente sobre o azul puxa o olho; continuidade com o C conhecido) e da comparação
  de 11 desenhos. Versões: adaptativo, monocromático, notificação, `ic_cryo_badge` (dentro do app) e `ic_cryo_mark` (banner).
- **Profundidade** em todo o app, "com peso de app de iPhone" (DS-PROF, `ui/components/Depth.kt`): fundo agrupado com
  cartões de sombra suave, listas agrupadas, cabeçalho do Início em degradê que pousa sobre a tela, atalhos e botão principal
  (`CryoButton`) com volume, barras elevadas, molas e **vibração ao toque** (sem permissão nova).
- Ajustes no estilo do iPhone (grupos em cartões, ícone em Sobre); ícone do app na apresentação e no bloqueio.
- **Motor financeiro** (RF-MOT, `domain/engine/`, puro Kotlin, tudo no aparelho): estatística robusta (mediana, desvio robusto,
  pesos pelo tempo, Theil–Sen), **recorrências** descobertas sozinhas (salário, aluguel, assinaturas, preço novo, atraso),
  **previsão do mês com faixa** (2.000 cenários; erra 38% menos que a da 1.4 no teste contra o passado), **próximos 3/6/12 meses**
  (400 cenários, faturas, parcelas, contas, dívidas, dia mais apertado), **fora do padrão** e cobranças repetidas, **saúde
  financeira** (0–100 em 6 partes), **ritmo das categorias** e limites sugeridos, **juros embutidos e plano para quitar**,
  **rendimento real** (TIR com datas) com inflação opcional, **metas** (quando chega lá), **categoria aprendida** (naive Bayes) na
  importação e no registro por frase, **percepções** com nota de importância. Telas: Saúde financeira, O que se repete, Plano
  para quitar, cartões novos em Análises, faixa no Início.
- **Proteção dos dados** (RF-SEG): cofre do Android (Keystore) com HMAC-SHA256 (o motor só guarda hashes) e AES-256-GCM;
  **backup com senha** opcional (PBKDF2 310 mil voltas, envelope DAD-11), restauração pedindo a senha, lembretes sem nome nem
  valor na tela de bloqueio, nada em logs. Rust e criptografia do banco inteiro avaliados e deixados para depois (seção 13).
- **500 testes de garantia** (RF-MOT-15): estabilidade, escalabilidade, desempenho, economia de recursos e segurança, 100 cada.
- Imagens da loja e do guia visual refeitas. Banco de dados continua na versão 3 (sem migração nova).

### O que a 1.5 traz — etapa 2: voz no aparelho

- **Voz no aparelho** (RF-VOZ, PRD 6.2a): o Whisper (whisper.cpp v1.9.5, MIT, cópia em `app/src/main/cpp/whisper/`) compilado
  pelo NDK numa biblioteca só (`libcryo_whisper.so`, 1,6 MB, só arm64 com fp16+dotprod; nos outros, uma biblioteca vazia) e o
  modelo "base" q5_1 (57 MB) em `assets/whisper/`, lido direto do APK. O áudio só passa pela memória.
- **Tela de eco** (`ui/tx/VoiceSheet.kt`): o protótipo aprovado virou a tela de verdade (palavras ao vivo, anéis por sílaba,
  cartõezinhos com mola). Microfone pedido com explicação (`MicPermissionSheet`).
- **Português falado** (`domain/Spoken.kt`): números por extenso, "18 e 90" = 18,90, correções ("32, não, 35"), apelidos
  ("roxinho"), vários lançamentos numa fala, frases que o Whisper inventa no silêncio descartadas.
- Escolha do ouvido em Ajustes (Whisper ou o reconhecedor do celular só no aparelho); sem nenhum dos dois, a tela de voz do sistema.
- Permissão nova `RECORD_AUDIO`. APK de ~6 MB para ~65 MB. Banco de dados continua na versão 3.

### O que a 1.5 traz — etapa 3: avisos, sons e momentos

- **Botão de voz no meio da barra de baixo** (RF-ALC, `ui/Nav.kt` `VoiceTabBar` + `ui/tx/VoiceLauncher.kt`): tocar = falar, segurar = escrever. O campo de frase do Início ficou só para escrever.
- **Avisos inteligentes** (RF-AVI, `notify/AlertPlanner.kt` = regras puras; `Alerts.kt` = canais e notificação; `AlertWork.kt` = os dois horários e
  os botões; `AlertState.kt` = só *quando* cada aviso saiu e as escolhas): no máximo 1 aviso comum por dia, só de manhã (~9h, worker
  `BillReminderWorker`, nome da 1.0) e no horário do lembrete do dia (`EveningAlertWorker`). Tom Amigo (3 textos) ou Discreto.
  Botões na notificação: Já paguei, Lembrar amanhã, Dia sem gastos, Registrar salário, Anotar (os que mudam dados pedem desbloqueio).
- **Notificação animada** (RF-AVI-09): o Android só anima imagem dentro do `MessagingStyle`; cada aviso é uma mensagem do Cryo com
  uma figurinha WebP animada (`res/raw/sticker_*.webp`, servida pelo `FileProvider` `${applicationId}.stickers`). O resumo da
  semana é um gráfico parado (`BigPictureStyle`).
- **Modo compras ao vivo** (RF-AVI-10, `notify/Shopping.kt`): `ProgressStyle` + `setRequestPromotedOngoing` no Android 16 (Now Bar
  da One UI 8); permissão nova `POST_PROMOTED_NOTIFICATIONS` (não pergunta nada).
- **Momentos** (RF-MOM, `ui/components/Moments.kt`, `MomentBus` no `AppContainer`): meta completa, orçamento em 80%/estourado com
  a sugestão de onde cobrir, sequência de dias, fechamento do mês. Calculados em `momentAfterSave` (`ui/tx/TxForm.kt`).
- **Ilustrações próprias** no lugar de emoji (RF-ILU, `ui/components/Art.kt`, cores em `ui/theme/ArtColors.kt`); metas com `GoalArt`.
- **Painel do mês** (`plan/budgets/month`, `ui/screens/BudgetMonthScreen.kt`) e **remanejar só no mês** (`budget_adjustments`).
- **Ajustes › Avisos e sons** (`settings/alerts`, `ui/screens/AlertScreens.kt`, com "Ver exemplo" = `AlertExamples`).
- **Sons** (RF-SOM, `notify/Sounds.kt`, `res/raw/som_*.ogg`, gerados por `tools/sons/make_sounds.py`): só com o celular no modo normal.
- **Voz**: o som de "pode falar" não entra na gravação; fim da fala em 1,2 s (como na 1.5); tempo na tela de voz e chave
  experimental "Atenção rápida no Whisper" no modo desenvolvedor. Estudo de outras IAs de fala no PRD (RF-VOZ-14).
- **Banco de dados versão 4** (`budget_adjustments`, `no_spend_days`, `goals.art`; migração 3→4 automática com `Migration3To4`).

### O que a 1.5 traz — etapa 4: auditoria, biblioteca de erros e previsor novo

- **Auditoria do código inteiro** (RF-AUD, PRD 6.12c): backup com senha nunca sai aberto (falha fechada), backup lido com limite e
  conferido campo a campo, planilha sem fórmulas, erro do sensor só libera aparelho sem trava, `FLAG_SECURE` no Android 8–12 com o
  bloqueio ligado, valores enormes por `Money.centsOrNull`, "Já paguei" em transação, apagar categoria leva os remanejamentos,
  cada aviso com o seu `PendingIntent`. Testes `Audit18Test`, `Audit18DataTest`.
- **Bloqueio** (achado pelo Hanry no teste, ERR-039): abrir do zero sempre pede o desbloqueio (`savedInstanceState == null` em
  `MainActivity.onCreate`), mesmo com o processo vivo; ligar a chave passa pelo desbloqueio uma vez (`confirmDeviceLock`).
- **Biblioteca de erros = lei** (`docs/ERROS.md`, PRC-08): cada erro já corrigido, a regra e o teste que guarda; `KnownIssuesTest`.
- **Previsor novo, do zero** (RF-PRV, PRD 6.12b, `domain/predict/`): série diária sem os extremos (`Series.kt`), 7 modelos clássicos
  (`Models.kt`: perfil da semana, médias de 3 e 6 meses, o mesmo trecho do mês puro e no nível de agora, Holt amortecido, Theta),
  conjunto pesado pelo erro de cada modelo no passado da própria pessoa, com o **erro encolhido para a média** quando há pouco
  passado (`Ensemble.kt`), época do ano só confirmada em dois anos (`Season.kt`), previsão do mês com a faixa **conferida no
  passado** (calibração conforme, `Forecaster.kt`), **categorias** com a chance de passar do limite (`CategoryForecast.kt`, também
  usada no aviso de ritmo) e **investimentos** "se continuar como foi" (`InvestForecast.kt`: Dietz modificado, sobe e desce, maior
  queda, 1/3/5 anos). O primeiro motor, o da etapa 1 (`Outlook.month`, `Pacing.projected`), fica como régua dos testes.
- **Telas** (RF-PRV-08): Análises (conferida no passado, o que mais pesou, época do ano), Planejar › Orçamentos (como cada categoria
  fecha o mês e a chance de passar), investimento e Carteira ("se continuar como foi"). 23 textos novos nas 10 línguas.
- **Laboratório** (`ForecastLabTest`, só com `-PforecastLab=true`; mundos inventados em `ForecastWorld`, 10 com `MONTHLY_SHOP`).
  Medir qualquer mudança no previsor antes de aceitar (várias ideias "óbvias" pioraram; lista no PRD 6.12b):
  ```bash
  ./gradlew testDebugUnitTest --tests '*ForecastLabTest' -PforecastLab=true     # tudo (~5 min); tabelas em app/build/forecast-*.txt
  ./gradlew testDebugUnitTest --tests '*ForecastLabTest.tabela' -PforecastLab=SEASONAL,STEADY:6   # só alguns mundos, 6 sementes
  ```
- Nenhuma permissão nova; banco de dados continua na versão 4.
- **Avisar o Hanry**: no Android 8–12, com o bloqueio ligado, não dá para tirar print do app (`FLAG_SECURE`); backup estragado agora é
  recusado com mensagem; num mês fora do padrão que nunca se repetiu, o primeiro motor reagia mais depressa (o novo ganha no conjunto).

### O que a 1.5 traz — etapa 5: contas fixas × extrato, perfil, guia e cartão

- **Contas fixas × extrato** (RF-CFX, PRD 6.19d): `domain/BillMatch.kt` = `BillMatcher` (regra pura: CERTA = nome + valor igual, ou
  apelido aprendido; PROVÁVEL = nome com outro valor, ou valor igual perto do vencimento) e `BillReconciler` (sugestões do mês e dos
  3 anteriores). A importação liga a linha à conta fixa (`ImportRow.bill`/`payBill`, `ImportPlanner.withBills`); o `Ledger` trata o
  casamento CERTO ainda não ligado como pago (`inferredBillPayments`, `BillStatus.inferred`), para a previsão e os avisos não
  contarem em dobro; "Já paguei" (tela e notificação) liga ao que já existe antes de gravar; desfazer só apaga o que foi feito à
  mão. `billYm = 0` sem `billId` = "a pessoa disse que não é conta fixa" (`BillMatcher.NOT_A_BILL`). Apelidos por HMAC no
  `EngineStore` (`billAlias`, `learnBill`). Criar a conta fixa depois pergunta pelos lançamentos que já existem (`c.billReview`).
- **Perfil** (RF-PRF): `ui/components/Avatar.kt` (letra, desenho, emoji ou foto; `Avatars.savePhoto` guarda 256 px em
  `filesDir/avatar.jpg`, fora do backup), `ui/screens/ProfileScreens.kt` (rota `profile`); a bolinha do `HomeHeader` abre o painel
  no lugar da engrenagem. Ajustes novos `avatar` e `avatarColor`.
- **Guia "Aprender o Cryo"** (RF-GUI): `domain/Guide.kt` (18 lições em 6 degraus, `GuideFacts` só com quantidades, `GuidePlanner`
  puro: no máximo 1 dica por dia e 3 por semana, a lição volta em 7 dias uma vez, 3 "Agora não" pausam 14 dias),
  `data/GuideStore.kt` (SharedPreferences `cryo_guide`: só contagens e dias), `ui/components/Guide.kt` (`GuideHost` = o cartão acima
  da barra, `GuideSpotlight` = o destaque, `Modifier.guideTarget`, `showLesson`), `ui/screens/LearnScreen.kt` (rota `learn`).
  Contadores pelo `AppContainer.guideCount` (o modo de teste não conta nem recebe dicas).
- **Cartão, a partir do issue #3** (RF-CAR-07 corrigido, RF-CAR-10, RF-CAR-11): a receita pode entrar num cartão (estorno, botão na
  tela do cartão); `TxDraft.invoiceYm` guarda a fatura do lançamento: ao editar ela **fica onde está** e só volta a seguir a data
  quando a data, o cartão ou o tipo mudam (os setters do rascunho zeram a escolha); "Fatura em que entra" e "Fatura que este
  pagamento quita" no formulário; `FinanceRepository.adjustInvoice` lança a diferença para o total do banco como um ajuste à vista.
- **Sons** (RF-SOM-01 revisto): kit refeito, abafado e grave (`tools/sons/make_sounds.py`, com `--medir` e `--ogg`).
- **Auditoria**: ERR-040 a ERR-045 em `docs/ERROS.md` (previsão em dobro, conta paga à mão × extrato do cartão, desfazer que apagava
  o importado, estorno que saía do cartão, compra que mudava de fatura ao editar, "Já paguei" da notificação sem olhar o extrato).
- **Pedidos de quem usa** (issue #3 do GitHub, 12 e 13/11/2026, aprovados pelo Hanry):
  - **Escolher qualquer fatura** do cartão (RF-CAR-10): os chips mostram as vizinhas e "Outra…" abre a lista inteira
    (`InvoicePickerSheet` em `ui/tx/TxForm.kt`), com o total de cada fatura, para pôr compras antigas no mês certo.
  - **A previsão responde em uma frase** se a conta fica negativa, a partir de quando, e qual o menor saldo
    (`Projection.firstNegativeWithin`, cartão em `ui/screens/EngineScreens.kt`).
  - **Contas fixas que não são mensais** (RF-FIX-06..10): ritmo (todo mês, 2, 3, 6 meses ou anual), primeiro vencimento,
    parcelas de cada ciclo com o preço à vista para mostrar os juros, prazo ("até quando") e **modelos por língua**
    (`data/BillTemplates.kt`: aluguel, luz, água, internet, celular, assinatura, plano de saúde, seguro do carro, e os
    impostos de cada país — IPVA/IPTU no Brasil, *Vehicle registration* em inglês, 自動車税 em japonês). As regras ficam em
    `BillCycle` (`domain/Ledger.kt`); o `Ledger`, a previsão, os avisos e o casador já seguem o ciclo. Ao criar, a chave
    "Já paguei o de ..." fecha o vencimento que já passou por `FinanceRepository.markBillPaidLinking` (liga ao pagamento
    que existe; só lança um novo se não houver) — o mesmo caminho do botão da tela e do botão do aviso.
  - **Apoiar o Cryo** (RF-AJU-12): Ajustes › Sobre, READMEs e o campo `Donate:` da receita do F-Droid apontam para o Buy
    Me a Coffee. O app continua sem permissão de internet: quem abre a página é o navegador.
  - **ERR-046** (a barra de desfazer cobria o botão "+") e **ERR-047** (botão flutuante sem nome para o leitor de tela).
- **Teste do Hanry (14/11/2026)**, tudo corrigido na mesma 1.5:
  - **Leitor de PDF, três defeitos achados com um extrato de verdade** (ERR-049/050/051, `importer/PdfStatement.kt`): o fim
    de um CNPJ colava no valor ("…/0001-49 512,30" virava R$ 49.512,30); o cabeçalho repetido de cada página
    ("01 de novembro de 2026 a 13 de novembro de 2026") virava a data de tudo o que vinha depois; e um traço do próprio
    texto ("LTDA - 87,50") invertia o sinal. Com os três consertos, o extrato do Hanry fecha **no centavo** com o banco.
    O extrato de verdade **não entra no repositório** (PRC-06): o teste-guarda usa um inventado no mesmo formato.
  - **Apagar uma importação inteira** (RF-IMP-23): `domain/ImportBatches.kt` agrupa por destino + hora da importação;
    tela `imports` (`ui/screens/ImportsScreen.kt`), com confirmação e desfazer.
  - **Estornar uma movimentação** (RF-LAN-09): botão na tela do lançamento, cria o contrário com desfazer.
  - **ERR-048**: Ajustes › Avisos só mudava depois de sair e voltar (a tela lia o contador de mudanças sem usar o valor).
  - **Revisão antes de publicar (15/11/2026)**: **ERR-052** (o conserto do ERR-051 deixava a seção mandar sempre: o
    resumo do topo, "Débitos 250,00", virava seção do arquivo inteiro e um salário marcado com "C" virava saída; agora a
    marca forte do banco vence e só o traço solto segue a seção) e **ERR-053** (o estorno levava a categoria de gasto
    para a receita; a regra virou a função pura `refundOf`, em `ui/tx/TxForm.kt`, com teste).
- **Saldo igual ao do banco, sozinho** (RF-IMP-24, ERR-054, teste do Hanry de 15 e 16/11/2026): o Cryo mostrava menos
  que o banco — era o que **já estava na conta antes do extrato** (o saldo inicial), não outro jeito de fazer a
  conta (só há soma e subtração: a ordem não muda o resultado). `importer/PdfStatement.kt` lê "Saldo inicial" e "Saldo
  final do período" (`Statement.opening`, `balance`, `extra`, `readGap`); `importer/BalanceCheck.kt` é a regra pura
  (`autoShift` = saldo do banco na véspera menos o do Cryo na véspera; `gap` = banco × Cryo no último dia do extrato);
  `ImportModel.import()` aplica o acerto no **saldo inicial da conta** (`FinanceRepository.shiftBalance`, nunca um
  lançamento) e guarda em `Step.Done.shift`; a tela final (`BalanceCard` em `ImportScreen.kt`) mostra as etapas e o
  "Desfazer o acerto". **ERR-055**: no celular o cabeçalho do PDF chega com rótulo e valor em linhas separadas, ou
  todos os rótulos e depois os valores (`readBalances` lê os três formatos com uma fila de rótulos). O OFX deduz o saldo
  de antes quando o `DTASOF` está dentro do período (`Statement.balanceDate`). Reabrir um extrato que já está inteiro no
  Cryo (toda linha `IMPORTED_BEFORE`) acerta o saldo na conferência (`ImportModel.syncBalance`, `reviewShift`).
- **Pedidos de 17/11/2026 feitos**: **RF-FIX-11**, conta fixa paga por fora (`MoneyActionSheet` ganhou `offLabel`/`onConfirmOff`;
  o pagamento nasce sem conta e sem cartão: conta no mês, não mexe em saldo) e **RF-EXT-07**, busca do Extrato com período
  (Tudo, Mês, Ano) e por valor (`domain/TxSearch.kt`, regra pura; `MonthSelector` aceita os rótulos das setas).
- 178 textos novos nas 10 línguas. Nenhuma permissão nova; **banco de dados versão 5** (migração 4→5 automática: a conta
  fixa de quem já usa continua mensal, sem parcelas e sem prazo).
- **Avisar o Hanry**: quem já usa pode ter compras importadas que mudaram de fatura ao serem editadas antes da 1.5: agora dá para
  devolvê-las pela "Fatura em que entra" ou acertar o mês com "Ajustar total". O issue #3 ainda está sem resposta no GitHub (há um
  rascunho de resposta na entrega da 1.5; só o Hanry posta).

### O que a 1.6 traz (versionCode 11; lançada em 21/11/2026, branch `versao-1.6`, etiqueta `v1.6`)

- **Modelo de voz fora do APK** (RF-VOZ-15, ERR-057, `docs/VOZ-MODELOS.md`): `voice/WhisperModels.kt` (os 6 modelos oficiais, com
  tamanho e SHA-256), `voice/WhisperModelStore.kt` (copia para `noBackupFilesDir/whisper/` conferindo no caminho; confere de
  novo antes de usar), `ui/screens/VoiceModelUi.kt` (a folha "Baixe a voz do Cryo uma vez" e Ajustes › Modelo de voz). A ponte
  nativa abre arquivo (`nativeOpenFile`); `assets/whisper/` e os shims de teste saíram; `SourceTreeTest` barra binários. APK de
  ~65 MB para ~9 MB. O teste no computador (`build-host.sh`) baixa o modelo (ou `CRYO_WHISPER_MODEL=/caminho`).
- **O fim do mês real** (RF-PRV-10 reescrito em 21/11/2026, ERR-056 e ERR-064 com a lei nova): `domain/predict/MonthEnd.kt`
  (`MonthEnds.of(l)`, sem o motor) é a conta única do Início, de Análises e da central: **renda − despesas**, só o que já
  aconteceu e o que é fixo, nada estimado. Linhas (`EndLine`): renda fixa (contas fixas de entrada, agendados e o que entra
  todo mês há 3 meses, `MonthEnds.monthlyIncome`), outras entradas, contas fixas, metas e investimentos (com o que falta
  guardar no mês para as metas com prazo, `goalLeftThisMonth`), dívidas e parcelas, despesas variáveis e saídas agendadas.
  "Com o dia a dia / Só o certo" e "Contar entradas avulsas" saíram da tela (a escolha das avulsas ficou só para o motor).
- **Orçamento pela renda** (RF-ORC-07/08): `domain/IncomePlan.kt`, `data/IncomePlanStore.kt`, `ui/screens/BudgetIncomeScreen.kt`
  (rota `plan/budgets/income`). O plano nunca sugere limite menor que as contas fixas mensais (RF-ORC-09).
- **Russo, ucraniano, árabe e hebraico** (RF-LNG-11, ERR-058): textos tirados exatos do APK que o Hanry testou; `PhraseLang`
  ganhou `prefix` (artigo e preposições grudados no árabe e no hebraico); palavras-chave em radical no russo e no ucraniano
  ("зарплат"); `LocaleSettings.latinDigits` (árabe com 0–9) e `Res.s/Res.p` formatando com `AppLocale.locale`; RTL nos
  deslizes (`Motion.kt`); colunas, meses e codificações dos extratos (windows-1251, KOI8, windows-1256, windows-1255).
- **Lotes LA1–LA8** (aprovados na DLA de 19/11/2026, PRD 3.14, PRC-11):
  - LA1 `ui/components/HealthRing.kt`: a nota da saúde ao lado do saldo (RF-INI-18).
  - LA2 e LA3 `domain/AccountStatement.kt`: extrato da conta por dia com o saldo depois de cada lançamento (RF-CON-08) e o
    filtro "Todas as contas" do Extrato (RF-EXT-09); a linha do lançamento com a bolinha da conta (RF-EXT-08, `TxRow`).
  - LA4 `EntryDefaults` (`ui/tx/TxEditorScreen.kt`): o último dia usado (`AppSettings.lastTxDate`, chip "Último:") e a fatura
    da tela do cartão (`Routes.txNew(..., invoice)`) (RF-LAN-10, RF-CAR-12).
  - LA5 agendados com fundo e reloginho (RF-EXT-10); "Previstas" no Extrato e **pular o mês** (RF-EXT-11, RF-FIX-12):
    tabela `bill_skips` (banco versão 6), `Ledger.billStatuses` tira o mês pulado de tudo; "Puladas neste mês".
  - LA6 `ui/components/Sheet.kt` (`CryoSheet`): a lista de idiomas tremia (ERR-059); toda folha passa por ela.
  - LA7 `domain/BudgetBills.kt` + `data/BudgetBillStore.kt`: o orçamento conta com as contas fixas (RF-ORC-09).
  - LA8 `domain/predict/BudgetPlan.kt` (o orçamento no fim do mês, RF-PRV-11), `domain/engine/YearOutlook.kt` ("Como vou fechar
    o ano?", RF-MOT-17: projeção até 31/12, sinais, zoom, arrastar e pinçar; `YearChart` em `Charts.kt`) e
    `domain/engine/GoalForecast.kt` (previsão de metas, RF-MOT-16), no lugar de "Próximos meses".
  - A chave "nunca mexer no saldo" na conta fixa **não será feita** (decisão do Hanry, 19/11/2026).
- Banco de dados **versão 6** (migração 5→6 automática, só cria `bill_skips`). 53 textos novos dos lotes nas 13 línguas.
- **Reforma visual** (pedido do Hanry de 21/11/2026, lotes LA9 a LA13, DLA no PRD 11.1b, PRD 3.17):
  - LA9 **central de avisos** (RF-INI-19/20): `domain/Inbox.kt` (regras puras: grupos, ordem, o número do sino, o destaque;
    a percepção que repete um aviso fica de fora pelo `topic` "alert:…" de `Insight`), `data/InboxStore.kt` (o "visto" é só o
    HMAC da chave, SharedPreferences `cryo_inbox`/`cryo_inbox_teste`, esquece depois de 90 dias), `ui/screens/InboxScreen.kt`
    (rota `inbox`); o sino entra no `HomeHeader(bell = …)`. No Início, no máximo um destaque (`ToneNotice`), nunca o fim do mês.
  - LA10 **tons e blocos**: `CryoTheme.tones` (`ui/theme/Theme.kt`: alerta rosa, atenção pêssego, bom menta, informação
    azul-gelo, com o par escuro) e `ui/components/Tiles.kt` (`CryoTile` com `leading`/`trailing`, `TileRow`, `TileButton`
    com `stacked`, `Expandable`, `ToneNotice`, `GroupTitle`, `ProgressRing`). Início em blocos (`homeTiles` em `HomeScreen.kt`).
  - LA11 **Análises** (RF-ANA-07): o fim do mês real com Renda × Despesas e as linhas fechadas; os 6 meses logo abaixo; o
    ano (a explicação fechada); a saúde; o fluxo em blocos (`FlowBlocks`, o desenho do Sankey num `Expandable`); as 4 maiores
    categorias. Saíram as percepções, a previsão de metas (foi para Planejar › Metas) e "O que se repete" (central e Contas fixas).
  - LA12 **Planejar**: o orçamento **Geral** (RF-ORC-10, `domain/GeneralBudget.kt`; DAD-17: é o `Budget` de código de
    categoria 0, `GeneralBudget.ID`, sem migração), orçamentos em blocos (`BudgetTile`), botões-bloco para a renda e o painel,
    as sugestões das contas fixas num cartão só; contas fixas com três blocos (`BillStat`), as pagas e as puladas fechadas e
    "O que se repete" no fim (RF-FIX-13); metas em blocos com a folha das quatro ações (`GoalTile`, `GoalSheet`, RF-MET-07).
  - LA13 **Ajustes por tipo** (RF-AJU-13; a conta principal numa folha, a senha dos backups em Segurança) e **Ajustes › Voz**
    (RF-VOZ-16, `VoiceSettingsScreen` em `ui/screens/VoiceModelUi.kt`, rota `settings/voice`).
  - 73 textos novos nas 14 línguas (`tr_visual.py` no rascunho da sessão); 48 textos que ficaram sem uso saíram das 14 línguas.
- **Diferenças conhecidas da 1.6 original** (a reconstrução refez a lógica a partir do APK): a tela do orçamento pela renda da
  1.6 original tinha uma folha a mais (26 `CryoSheet` contra 25 agora); o registro por frase não lê milhar com espaço
  ("25 000"), como na 1.6 — anotado como ideia.
- **Auditoria independente** (21/11/2026: relatório do GPT-6 conferido no código, com testes; correções aprovadas pelo Hanry;
  PRD 3.16, ERR-060 a ERR-066):
  - `Outlook.expectedItems`: um agendado tira só a ocorrência que ele cobre (até um período dela), nunca a recorrência
    inteira (ERR-060: um salário agendado apagava os outros 11 meses da projeção). `RecurrenceScheduledTest`.
  - `Projection` (passo 4): pagamento de dívida agendado só conta dentro do período e cobre a parcela de vencimento mais
    perto; o que sobra vai para as seguintes e depois para as anteriores (ERR-061). `DebtProjectionTest`.
  - `ImportPlanner.plan`: a mesma fatura só casa a **parcela** do Cryo; o pareamento é global, pela mesma fatura e pela data
    mais perto, nunca pela ordem do arquivo (ERR-062). Testes novos em `StatementImportTest`.
  - `BackupCrypto.isEncrypted` olha a chave `"cipher":` do envelope (ERR-063). `BackupEnvelopeTest`.
  - `MonthEnds.of` sem o motor fica sem a linha dos orçamentos (ERR-064). `MonthEndTest`.
  - `WhisperEngine` conta as chamadas em andamento: fechar pede para parar, espera e solta uma vez só; a ponte é trocável nos
    testes (`WhisperBridge`, ERR-065). `WhisperEngineGuardTest`, `WhisperHostTest.fecharNoMeioDeUmaContaEhSeguro`.
  - `WhisperModelStore`: SHA-256 no primeiro uso de cada abertura (`usableFile`), temporário largado apagado, `openWith` não
    apaga um modelo bom que não abriu (ERR-066). Testes novos em `WhisperModelStoreTest`.
  - Conferidos sem defeito: a criptografia do backup, a compilação reproduzível (o APK sai idêntico compilado em outra
    pasta), o alinhamento de 16 KB e a escolha do processador.

### O que a 1.7 traz (versionCode 12; pronta para o teste do Hanry, branch `versao-1.7`)

Pedido do Hanry (22/11/2026): "melhorias pequenas e resolução de bugs como travamentos"; em 23/11/2026, as issues #5, #6 e #7
e quatro ideias novas. Lotes LA1–LA12 e a DLA aprovada no PRD 11.1c (a LA5, importar o banco do xpenc, ficou para a 1.8).

- **Caça a travamentos** (LA1, RNF-EST-01): `CrashSmokeTest` abre ~60 telas (inclusive as de detalhe com um id que não existe
  e as da 1.7: Ajustes com o bloqueio, telas com blocos escondidos, a folha de organizar e a tela de editar o widget) em seis
  situações: sem dado nenhum, com os dados de exemplo, com os valores escondidos, no escuro, em árabe (RTL) e com a fonte em
  200%, rolando cada uma; falha em qualquer exceção. Nenhuma tela quebrou. Na leitura do código saíram três defeitos:
  **ERR-067** (as iniciais da semana do calendário fixas em português; agora `weekInitials(AppLocale.locale)` em `Charts.kt`),
  **ERR-068** (com "Esconder valores", o desenho do fluxo mostrava o total e o leitor de tela lia os valores) e **ERR-069**
  (a voz fechava o app com U+2028, U+2029 ou U+0085 no texto ouvido: `Spoken.BLANKS` e `TRAILING_PUNCT` com `DOT_MATCHES_ALL`,
  sem `!!`).
- **Bloqueio por tempo e modo privacidade** (LA2 e LA6, issues #6 e #7, RF-BLQ-02, 05, 07 e 08, **ERR-070**):
  `domain/LockRules.kt` é a regra pura (`relock`, `stopByOwnLaunch`, `secure`; `CHOICES` = 0, 60, 300 e 900 s, padrão 60).
  `AppSettings.lockAfter` e `privacyMode` (`setLockAfter`, `setPrivacyMode`). Em `MainActivity`, o `onStop` guarda a hora da
  saída (menos ao girar a tela e durante a pergunta da digital) e o `onStart` pergunta ao `LockRules.relock`; `startActivity`,
  `startActivityForResult` e `startIntentSenderForResult` marcam `CryoApp.ownLaunchAt` (5 minutos de folga para voltar do que o
  próprio Cryo abriu); `applyPrivacy` põe o `FLAG_SECURE` (no Android 12 ou anterior, sempre que o bloqueio está ligado).
  Ajustes › Privacidade e segurança: "Bloquear de novo" (folha com as quatro escolhas, `lockAfterLabel`) e a chave do modo
  privacidade (ligada e travada no Android ≤ 12). `unlock()` encerra a pergunta da digital em andamento (`authenticating`).
- **Toque no fluxo** (LA3, RF-ANA-10, RF-EXT-12): `FlowNode.categoryId`; `openFlowNode` leva a categoria ao Extrato filtrado no
  mês (`Routes.txs(id, ym.key())`), Investimentos à Carteira, Metas a Planejar › Metas, Dinheiro emprestado a Dívidas e
  "Outras categorias" às saídas do mês (`Routes.txs(0, ym, out = true)`). A rota do Extrato agora é
  `txs?category={category}&month={month}&out={out}` (`TransactionsScreen(categoryFilter, initialMonth, onlyOut)`).
- **O funil de verdade** (LA4, RF-ANA-09 revisto: "cara de funil mesmo, saltado e clicável"): `FlowFunnel` em `Charts.kt`
  refeito. `funnelBands` monta as faixas: a boca é o dinheiro do mês (`insights_funnel_top`) e cada destino estreita a faixa
  pelo que saiu, até "Sobrou" (boca mínima de 24% da largura). Faixas de 46 dp com sombra (`CryoTheme.depth.shadow`), o lado
  mais escuro, degradê e um fio de luz (o "saltado"); cada uma afunda um pouco ao toque. De onde o dinheiro veio fica em
  pílulas (`FlowRow`) acima; o nome e o valor de cada faixa ao lado. `canOpen` (= `flowTarget`) diz o que é tocável.
- **Arrastar entre as abas** (LA7, RF-GES-01..03): `ui/components/TabSwipe.kt`. `Modifier.tabSwipe` fica no `Box` do `NavHost`
  (`Nav.kt`): um detector no passe `Initial` que só toma o gesto claramente de lado (|dx| > 1,5 × |dy|) e larga no vertical;
  troca com 80 dp ou 900 dp/s. Bordas de 48 dp livres (`TAB_SWIPE_EDGE`, o voltar do Android); `Modifier.noTabSwipe()` marca o
  que arrasta de lado (o gráfico do ano, as fileiras de atalhos e de filtros); `TabSwipeInner` deixa Planejar passar pelas três
  partes antes de trocar de aba; em RTL o lado espelha. A tela nova entra pelo lado do dedo (`Motion.swipeEnter`/`swipeExit`).
- **Organizar os blocos** (LA8, RF-ORG-01..05): `domain/Layouts.kt` (`ScreenLayout`: a ordem e os escondidos, em texto
  "a,-b,c"; `arrange`, `visible` nunca vazio, `moved`, `toggled`; as telas em `Layouts`: `HOME`, `HOME_TILES`, `INSIGHTS`,
  `BUDGETS`, `BILLS`, `GOALS`, `WALLET`) e `ui/components/Arrange.kt` (`Block`, `LazyListScope.arranged`, `OrganizeButton`,
  `ArrangeSheet`: segurar e arrastar, a alça, o olho e as ações "Subir"/"Descer" do leitor de tela). Guardado em
  `AppSettings.layouts` (chaves `layout_<tela>` do DataStore; `setLayout`, `setLayouts`) e no backup (`"layout"`). Início (as
  partes e os blocos da grade), Análises, Planejar (as três partes) e Carteira.
- **Widget** (LA9, RF-WID-01..07): `domain/WidgetContent.kt` (`WidgetMain`, `WidgetLine`, `WidgetConfig` em texto "MAIN|A,B",
  `WidgetContents.of(ledger, config)`: os números do `MonthEnds.of` e do `Ledger`, as próximas contas, orçamentos e metas),
  `data/WidgetPrefs.kt` (SharedPreferences `cryo_widgets`, uma escolha por widget), `ui/widget/CryoWidget.kt` (o
  `GlanceAppWidget` com `SizeMode.Responsive` em 5 tamanhos; `widgetFit` é a conta de espaço que decide o que cabe;
  `WidgetTheme` com as cores do papel de parede no Android 12+ e `CryoPalette` antes; no Android 8–11 os cantos vêm da forma
  pronta `widget_bg`; "Lançar" abre a `MainActivity` com `EXTRA_OPEN = "entry"`, que abre o campo de escrever),
  `ui/widget/WidgetConfigActivity.kt` (a tela de editar, sem dados) e `res/xml/cryo_widget_info.xml`. `CryoApp` atualiza os
  widgets 2 s depois de cada mudança nos dados de verdade (`WidgetUpdates.refresh`); o Android também chama de hora em hora.
- **Saúde no topo** (LA10, RF-ANA-08): o primeiro item de Análises (`item(key = "saude")`), acima do seletor do mês, em
  qualquer mês; `HealthPlaceholder` guarda o lugar enquanto o motor calcula.
- **Fluxo numa caixa só, Barras | Funil** (LA11, RF-ANA-09): `FlowBox` em `InsightsScreen.kt` (o `Segmented`, as três
  caixinhas `FlowStat` no tom `CryoTheme.depth.grouped`, a dica do toque e a vista escolhida). Barras = `FlowBars`; Funil =
  `FlowFunnel`. A escolha fica em `AppSettings.flowView` (0 = Barras, 1 = Funil; `setFlowView`).
- **Calendário de temperatura** (LA12, RF-ANA-02, DS-COR-06): `CryoTheme.heat` (`CryoHeat` em `Theme.kt`: 5 cores + a cor do
  número, no claro e no escuro, sem seguir o papel de parede) e `heatLevels` (6 níveis pela mediana dos dias com gasto do mês:
  ≤ ½ azul-claro, ≤ 1× azul, ≤ 1,5× amarelo, ≤ 2,5× laranja, acima vermelho).
- 50 textos novos nas 14 línguas (`tr_17.py` e `tr_17b.py` no rascunho da sessão); 3 saíram (`insights_flow_drawing`,
  `insights_onde_dinheiro_veio_cima` e `widget_label`: o widget usa o `app_name`). Nenhuma permissão nova (conferido com o
  `aapt2`); banco de dados continua na versão 6; uma biblioteca nova, o Jetpack Glance 1.2.0 (seção 13).

### O que a 1.8 traz (versionCode 13; salva em `versao-1.8` em 02/12/2026, sem push)

Pedidos do Hanry de 23 e 24/11/2026 (LA1 a LA12), DLA aprovada em 24/11/2026 (PRD 11.1d). Processo novo: **AD, Alteração
Direta** (PRC-12): uma ordem do Hanry em forma de lista ("AD1: ..."), que vai direto para o código, sem LA nem DLA.

- **O Voltar com memória** (LA1, RF-GES-04, **ERR-071**): de dentro de uma tela (o fluxo de Análises, a central de avisos)
  as telas abrem com `nav.go` (empilham), nunca com `nav.open` (que fecha tudo até o Início). `InsightsFlowTest.voltarDoExtratoVoltaParaAnalises`.
- **O gráfico do ano travado** (LA2, RF-MOT-18, **ERR-072**): `YearChart(locked = ...)`; travado, ele não tem `pointerInput`
  e a tela rola por cima. "Mexer no gráfico" (o ícone do dedo que se mexe, `WigglingFinger` em `EngineScreens.kt`) destrava e
  "Pronto" trava de novo. `YearChartLockTest`.
- **Cartão de crédito dentro da conta** (LA4, RF-CON-09): na tela da conta, "Cartões desta conta" e "Adicionar cartão de
  crédito", que abre `Routes.cardEdit(account = id)` (a rota ganhou `?account=`) com a conta já escolhida. `AccountCardTest`.
- **Apoiar o Cryo** (LA5, RF-AJU-14): uma folha com o GitHub Sponsors (`SPONSORS_URL`) e o Buy Me a Coffee. `Settings18Test`.
- **Pizza** (LA6, RF-ANA-11): a terceira vista do fluxo (`FlowBox`: Barras | Funil | Pizza; `flowView` 0..2), com os gastos
  por categoria (`PieView`, o título "Gastos por categoria" explica por que o total é menor que o "Saiu"); o bloco solto
  saiu de Análises (`INSIGHTS_BLOCKS`). Imagem 139.
- **Aprender o Cryo** (LA7, RF-GUI-08): "Ver o passeio" é o primeiro item de `LearnScreen`; "Como usar o Cryo" saiu de
  Ajustes e do perfil. `TourTest.passeioPelosAjustes`.
- **Modo privacidade sem o bloqueio** (LA8, RF-BLQ-09): `LockRules.secure = privacy || (lockOn && sdk < 33)`; a chave fica
  sempre à vista (`privacyLocked` só a trava ligada no Android ≤ 12 com o bloqueio). O teste-guarda do ERR-070
  (`LockFlowTest.modoPrivacidadeProtegeAJanela`) teve uma afirmação trocada **porque o requisito mudou** (o modo
  privacidade agora protege sem o bloqueio); as outras conferências continuam, e o guarda novo é
  `LockFlowTest.modoPrivacidadeSemBloqueio` (registrado no `docs/ERROS.md`).
- **Cor do tema** (LA9, RF-TEM-01 a 05, TELA-TEMA `settings/theme`, `ui/screens/ThemeScreens.kt`): as 10 cores prontas
  (`ThemeColor`), as cores do papel de parede e uma cor livre (tom e intensidade, guardada num número só:
  `ThemeChoice.packCustom`). `ui/theme/Seed.kt` gera o esquema inteiro de uma cor (OKLCH para o tom, L* da CIE para a
  claridade: o contraste fica garantido; `ThemeSeedTest` confere mil cores). `CryoTheme(choice = ...)` /
  `CryoThemeFor(choice, dark)`; o Gelo é a paleta feita à mão de sempre. Ajustes `theme_color` (vazio = nunca escolheu: vale
  a chave antiga `dynamic`) e `theme_custom`; `AppSettings.themeChoice()`. Acompanham a cor: a profundidade
  (`depthSeed`), as ilustrações (`ArtColors` com `LocalArtPalette` e `ArtColors.with`; nos avisos, `ArtColors.app`, que o
  `CryoApp` troca), o selo (`CryoBadge`), o bloqueio, a apresentação e a tela de editar o widget. "Animações do app"
  (`app_animations`, `Motion.enabled` + `LocalAppearAnimations`; as peças passam por `motion()`, `motionEnter()` e
  `motionExit()` em `Motion.kt`). Imagens 140–142.
- **Ícones** (LA10, RF-ICO-01 a 04, DS-ICO-06): 12 ícones (`tools/icones/make_icons.py` gera os fundos, os adaptativos e os
  selos `ic_cryo_badge_<cor>`), um `activity-alias` por ícone no manifesto (a `MainActivity` não tem mais o filtro
  LAUNCHER) e `data/AppIcons.kt` (`forTheme`, `wanted`, `apply`, `sync`; `cryo_icons` guarda o último ícone comum). A troca
  acontece quando a pessoa sai do app (`MainActivity.onStop` → `CryoApp.syncIcon`, menos na ida ao que o Cryo abriu) e no
  aviso da manhã; a tela da cor avisa na hora. `AppIconsTest`, `ThemeScreensTest`. Imagem 143.
- **Widget no estilo Samsung** (LA11, RF-WID-08 e 09): `WidgetLook` (o degradê da cor do tema, claridades 26 → 46, como
  imagem), `widgetShape` (2×1, 2×2, 4×1, 4×2, 4×4), o C dourado (`ic_cryo_mark`) e o segundo número (`WidgetSecond`: quanto dá
  por dia, ou a próxima conta). `widget_bg` e as cores `cryo_widget_*` saíram; o "Lançar" é branco. Imagens 135–137d.
- **Datas festivas** (LA12, RF-FES-01 a 07, TELA-FESTAS `settings/festive`): `domain/Festivities.kt` (`Festivity`: Natal de
  1 a 26/12, Réveillon de 27/12 a 6/1; `FestivePlanner`: duas horas sorteadas por dia para o Papai Noel e os fogos na
  primeira abertura do dia), `data/FestiveStore.kt` (`cryo_festive`), `ui/components/Festive.kt` (os enfeites, `SantaSleigh`,
  `Fireworks`; `Festive.enabled` e `Festive.clock` para os testes) e `ui/screens/FestiveScreens.kt`. Sons `som_fes_sinos` e
  `som_fes_fogos` (`Sounds.playFestive`, só a chave das festas e o modo normal). Ajustes `festive_decor`,
  `festive_animations`, `festive_sounds` e `festive_icon` (este começa desligado). Imagens 144–148.
- 59 textos novos nas 14 línguas (`tr_18a.py`, `tr_18b.py` e `tr_18.py` no rascunho da sessão); 4 saíram
  (`settings_support_sub`, `prf_tour_hint`, `settings_cores_papel_parede_material` e `settings_cores_papel_parede_precisam`).
  Nenhuma permissão nova, nenhuma biblioteca nova; banco de dados continua na versão 6.

### O que a 1.9 traz (versionCode 14; publicada no GitHub em 04/12/2026, branch `versao-1.9`; sem a LA11, que foi para a 2.0)

Pedidos do Hanry de 03/12/2026 (PRD 11.1e, LA1 a LA16; lista fechada e DLA aprovada no mesmo dia). Versão normal: primeiro os
defeitos que ele achou no teste da 1.8 (ERR-073 a ERR-086, cada um com o teste-guarda que falha no código anterior), depois
as novidades.

- **As mudanças na hora** (LA13 e LA1; RNF-EST-02, RF-LNG-12; ERR-073 a ERR-079): `data/PrefsWatch.kt` é a fonte única de
  cada arquivo de ajustes fora do banco (a tela lê `version` e o valor em `remember(v)`, seção 7); o motor só reaproveita o
  resultado com a mesma `AppLocale.signature` (`EngineRunner.cached`) e cada frase com valor traz a versão escondida
  (`RankedInsight.hidden`); a língua segue a folha, o celular e a página de idioma do Android 13+, com os canais de aviso, o
  widget e a notificação do modo compras refeitos; o primeiro som toca; o aviso de permissão some ao voltar dos Ajustes do
  Android. Guardas `ChangeNowTest` e `LocaleFollowTest`.
- **O teclado** (LA2, RNF-ACS-02, ERR-080, issue #10): `Modifier.keyboardSpace()` (`ui/components/Keyboard.kt`) em toda lista
  com campo de texto (o app é de borda a borda e o Android não encolhe a tela). `KeyboardTest`.
- **A carteira de dinheiro nunca fica negativa** (LA14, RF-CON-10, ERR-081): `domain/CashWallet.kt`, na ordem do tempo, com o
  corte no zero, usada pelo `Ledger.balances` e pelo extrato da conta, com a marca "Faltaram R$ X anotados"; Editar conta
  corrige pelo saldo inicial ou pela saída "Ajuste do saldo" de hoje. `CashWalletTest`, `CashWalletFlowTest`.
- **Importação** (LA6, LA3, LA5 e LA4; RF-IMP-25, RF-IMP-26, RF-DEV-06; ERR-082 a ERR-084): o arquivo sem movimentações
  (`StatementReader.Result.Empty`, `StatementReader.emptyTable`, `Columns.noMovementRows`/`onlyHeader`) explica o que fazer
  e nunca abre "Escolher colunas"; "Identificador (opcional)" em "Escolher colunas" (`ColumnChips(none = ...)`); o relatório
  da leitura que falhou leva o começo do arquivo (`FilePreview`, `StatementReader.preview`), anonimizado na versão anônima.
  A LA4 (PDF e OFX não lidos) fica coberta por essas, já que o Hanry não vai mandar os arquivos.
- **O horário do lembrete** (LA7 e LA12, RF-AVI-12, ERR-085 e ERR-086): a folha com o relógio já aberto, as sugestões que só
  mexem nele, o "Salvar", qualquer hora e minuto e o relógio de 12 ou 24 horas pela língua (`uses24Hour`).
  `ReminderSheetTest`.
- **Transferência entre as contas da pessoa** (LA15, RF-IMP-27): `importer/OwnTransfer.kt`; a pergunta "Isso foi para a sua
  conta X?" na linha da conferência, pelo documento e pela descrição já confirmados (só HMAC no `EngineStore`), pelo nome do
  Perfil e pelo nome da outra conta; com "Sim", a linha entra como transferência e o outro lado que já estava no Cryo vira
  ela. `OwnTransferTest`, `OwnTransferFlowTest` (imagens 149–150).
- **Notas no lançamento** (LA9, RF-LAN-11 e RF-EXT-13, issue #12): `NoteField` em `ui/tx/TxForm.kt` ("Adicionar nota" na
  folha do lançamento rápido) e a nota na linha do Extrato (`NoteIcon` e `noteStart` no `TxRow`). `NotesTest` (151–152).
- **Botão do meio da barra** (LA8, RF-ALC-05, issue #11): Ajustes › Aparência, Voz ou Escrever (+) (`AppSettings.barButton`,
  chave `bar_button`; `VoiceTabBar(writes)` em `ui/Nav.kt`; a lição da voz acompanha). `BarButtonTest` (153–154).
- **Planejar em cinco partes** (LA16, RF-PLA-01 e 02): `PlanParts` em `PlanScreens.kt` (caixinhas squircle), `InvestmentsPart`
  em `WalletScreens.kt` e `DebtsPart` em `DebtScreens.kt`; a rota `debts` saiu (tudo abre `plan?tab=3` ou `plan?tab=4`); a
  Carteira fica com Patrimônio, Contas e Cartões, e as linhas do Patrimônio levam às partes. `PlanPartsTest` (155–158).
- **Simular compras** (LA10, RF-SIM-01 a 04, TELA-SIMULAR, rota `simulate`): `domain/PurchaseSim.kt` (as compras viram
  movimentações de mentira numa cópia dos dados; nada é guardado), `MonthEnds.at` em `domain/predict/MonthEnd.kt` (o fim de um
  mês que ainda não começou, só com o que é certo; o `MonthEnds.of` do Início continua igual) e `ui/screens/SimulateScreen.kt`;
  "Lançar" e "Virar conta fixa" abrem o formulário já preenchido pelo `preset` das rotas `tx/new` e `bill/edit`; o atalho
  "Simular" logo depois de "Lançar" no Início e o bloco-botão em Planejar › Orçamentos; `MonthSelector(prevEnabled)`.
  `PurchaseSimTest`, `SimulateFlowTest` (159–161). Na revisão antes da entrega, **ERR-087**: a forma de pagar da folha da
  compra sobrevive a girar o celular, como os outros campos (`SimulateFlowTest.girarOCelularGuardaComoPagar`).
- **LA11** (mais categorias e ícones, com o emoji do teclado padronizado) **passou para a 2.0** (decisão do Hanry,
  04/12/2026). A prévia (os 37 ícones de hoje e 46 novos em 10 grupos; o filtro do emoji A ou B; 15 categorias sugeridas)
  foi mandada a ele em 03/12/2026; o código só depois do ok dele.
- 99 textos novos nas 14 línguas e 4 que saíram (dois só mudaram de nome). Nenhuma permissão nova, nenhuma biblioteca nova;
  banco de dados continua na versão 6 e o backup na versão 2.

### O que a 2.0 traz (versionCode 15; salva no GitHub em 10/12/2026, branch `versao-2.0`, sem merge no `main` nem Release)

Pedido do Hanry de 04/12/2026, logo depois de publicar a 1.9: "comece a 2.0 pelas correções" (PRD 11.1f).

- **Contas fixas sem travar** (LA1, RNF-EST-03, **ERR-088**, issue #15, item 8). A causa: o `BillsTab` (`PlanScreens.kt`)
  fazia as sugestões (`BillReconciler.suggestions`, RF-CFX-05) durante o desenho, e cada lançamento dos últimos ~4 meses
  ia ao cofre (`EngineStore.billAlias` → `Vault.hmac`, um HMAC no Keystore): 74 idas por abertura com os dados de exemplo.
  Agora a conta roda por trás (`rememberSuggestions`, um `produceState` com `Dispatchers.Default`); `BillSearch` guarda a
  procura com o snapshot e o dia, `fresh` é a destes dados e `stillOpen` tira o que a pessoa já resolveu enquanto a nova
  não chega. A última procura fica em `lastFound` (só na memória e só para o mesmo snapshot: os dados de verdade e os do
  modo de teste nunca se misturam), e a volta à aba mostra o cartão no primeiro quadro. Com `EngineRunner.inline` (os
  testes de imagem), a procura roda na hora. A pergunta depois de criar uma conta fixa
  (RF-CFX-08) espera o `fresh`; "Paguei" faz a conta antes de decidir, se ela ainda não chegou. `EngineStore.billCode`
  lembra o código de cada descrição (só na memória, até 2.048, nunca os documentos), e o `Vault` reaproveita um Mac (com
  trava, e um Mac novo se falhar). `Vault.onHmac` conta as idas ao cofre nos testes. Guarda `BillsFreezeTest`.
- **O sino do Início sem cofre no desenho** (LA1 (c), aprovado pelo Hanry: "sim, entra"; RNF-EST-03, **ERR-089**). O
  Início perguntava ao cofre se cada aviso já tinha sido visto (`InboxStore.seen`, em três passadas: 5 idas por abertura
  com os dados de exemplo), e a central dava por visto na linha principal. Agora o `InboxStore` lembra o código de cada
  chave (só na memória, até 512): `seenKnown` responde só com a lembrança (pode ser chamado no desenho), `prepare` pede o
  que falta ao cofre (por trás, num `LaunchedEffect` com `Dispatchers.Default`) e avisa por `known`; o aviso sem resposta
  conta como visto (nunca pisca um destaque já visto). A central chama o `markSeen` com `Dispatchers.Default`. Com
  `EngineRunner.inline`, o `prepare` roda na hora. Guarda `BellFreezeTest`.
- **Lista da 2.0 fechada** pelo Hanry em 04/12/2026 ("sim, fechada. Dou o OK") e a **DLA das novidades aprovada** no
  mesmo dia (as 15 respostas dele estão no PRD 11.1f, logo depois da DLA). Os requisitos: **LA2** a calculadora no campo de
  valor (RF-CAL-01..04, PRD 6.24: o botão no `AmountField`, a folha com o teclado de calculadora do Cryo e o "Usar R$ X",
  uma regra pura nova em `domain/`; nada muda no banco); **LA4** = a LA11 da 1.9 (RF-AJU-15 e 16: os 46 ícones novos em 10
  grupos, o emoji com o filtro B, com os detalhes, e só as 15 categorias sugeridas, como nas prévias de 03/12/2026); **LA3**
  "Me devem" (RF-DIV-10..14 e DAD-18: "Eu devo | Me devem" em Planejar › Dívidas, "A receber" no Patrimônio; emprestar não é
  gasto e receber de volta não é renda, com uma linha própria no fim do mês; banco versão 7 e backup versão 3); **LA5** o
  "Aprender o Cryo" como um mini-filme feito com as peças das telas (RF-GUI-09..14: o dedo, o zoom e a legenda; as 18 lições
  e 3 novas; na dica do dia, "Me mostra como", com os dados da pessoa, e "Ir para"; a prévia de duas demonstrações antes do
  código). Para depois: corrigir um número no meio do valor (em todos os campos de valor) e anotar "Me devem" por frase e
  por voz. A 2.0 e a 2.1 seguem separadas.
- **A calculadora no campo de valor** (LA2, RF-CAL-01..04, PRD 6.24, DS-COMP-29). Todo campo de dinheiro do app é o
  `AmountField` (`ui/components/Inputs.kt`), e ele ganhou no canto o botão da calculadora ("Abrir a calculadora"). A
  folha é a `CalculatorSheet` (`ui/components/CalculatorSheet.kt`, numa `CryoSheet`): a conta digitada e o resultado ao
  vivo, o teclado do próprio Cryo (4 colunas, sempre da esquerda para a direita, também em árabe e hebraico) e o "Usar
  R$ X", que só acende quando o resultado serve (senão, o porquê numa linha). A conta é a regra pura
  `domain/Calculator.kt`: guardada num texto curto, igual em toda língua ("32.50+18.90", o que a folha guarda ao girar
  o celular), em `BigDecimal` (números exatos), × e ÷ antes de + e −, a porcentagem como no celular (100 + 10% = 110;
  50 × 10% = 5), o arredondamento no centavo (na unidade no iene e no won) e o limite de 12 algarismos do campo. 19
  textos novos nas 14 línguas. Guardas `CalculatorTest` e `CalculatorFlowTest` (imagens 162 a 165). Nada muda no
  banco nem no backup.
- **Mais ícones, um emoji como ícone e as 15 categorias sugeridas** (LA4 = a LA11 da 1.9, RF-AJU-15 e 16, DS-COMP-30
  e 31, DAD-19; as prévias de 03/12/2026 aprovadas). `ui/components/CategoryIcons.kt`: o catálogo (`CategoryIcons`, 84
  ícones em 10 grupos, os 37 de antes primeiro em cada grupo; todos do Material, sem biblioteca nova),
  `categoryIcon`/`categoryIconLabel`, o `CategoryBadge` (o ícone da categoria em todo o app) e a folha
  `IconPickerSheet` ("Escolher o ícone", aberta pelo "Trocar o ícone" do cadastro; nada é guardado antes do "Salvar").
  No alto da folha, "Usar um emoji": `domain/EmojiIcon.kt` guarda o emoji no próprio ícone ("emoji:🍕", no máximo 24
  caracteres; o campo fica com o último emoji digitado, `lastGrapheme`) e dá o filtro B (`toneAlpha`: as partes claras
  mais transparentes); `EmojiMasks` desenha o emoji com a fonte do celular, recorta rente e guarda o molde só na
  memória (os 48 últimos), pintado na cor da categoria; sem desenho possível, os três pontinhos. As versões antigas
  mostram o ícone padrão: nada muda no banco nem no backup. As 15 sugeridas ficam em `DefaultData.suggestions`
  (`SuggestedCategory`, na ordem da prévia, com a categoria de sempre que cada uma acompanha, o `anchor`);
  `domain/CategorySuggestions.kt` diz quais faltam (`missing`: some a que tem o mesmo nome, sem acento, ou o mesmo
  ícone, mesmo arquivada) e onde entram (`orderFor`: o lugar da que ela acompanha, senão logo antes de "Outros", senão
  no fim); `FinanceRepository.addSuggestedCategory` põe numa transação (dois toques não duplicam) e Ajustes ›
  Categorias mostra "Categorias sugeridas" com o + e o "Desfazer". Quem instala agora começa com as 40
  (`DefaultData.categories()`: as 25 de sempre, com os mesmos números, e depois as 15), e as palavras-chave mais
  específicas passaram para as novas (uber, farmácia, gasolina, padaria...; nenhuma repetida no mesmo tipo, nas 14
  línguas). O orçamento pela renda conhece os ícones novos de necessidade (`IncomePlanner.NEEDS_ICONS`). 96 textos
  novos nas 14 línguas (66 da tela e 30 das categorias). Testes `EmojiIconTest`, `CategoryIconsTest` e
  `CategoryPickerFlowTest` (imagens 166 a 169); oito conferências de `PhraseParserTest`, `SpokenTest` e
  `StatementImportTest` passaram a esperar a categoria nova, e o `MigrationTest` da 1.0 monta as 24 categorias que a
  1.0 tinha de verdade (nenhum deles é teste-guarda).
- **"Me devem"** (LA3, RF-DIV-10..14, DAD-18). A dívida ganhou um lado (`Debt.side`: `DebtSide.I_OWE`, tudo o que
  existia, ou `OWED_TO_ME`) e dois tipos de movimentação, ligados pelo `debtId`: `TxType.LEND_OUT` ("Emprestei", o
  dinheiro que saiu de uma conta para alguém) e `LEND_IN` ("Recebi de volta"). Emprestar não é gasto e receber de volta
  não é renda: os dois ficam fora do "Saiu", do "Entrou" e dos orçamentos, com a linha própria `EndLine.LENT` no fim do
  mês ("Emprestei e recebi de volta"), os destinos `FlowKind.LENT` e `RETURNED` no fluxo e "A receber" no patrimônio
  (`Ledger.activeReceivables`, `receivableOverview`, `totalReceivables`; o `activeDebts` continua só com o "Eu devo").
  `DebtMath.payType(side)` e `moreType(side)` dão o tipo de cada ação. As telas ficam em `ui/screens/ReceivableScreens.kt`:
  - "Eu devo | Me devem" no alto de Planejar › Dívidas (`DebtsPart`) e a lista com o total e o "Recebi" em cada pessoa
    (`ReceivablesList`).
  - A tela de cada um (`ReceivableDetailScreen`): "Recebi" (o que volta a mais vira "Juros combinados"), "Emprestei mais",
    "Atualizar saldo" (o zero perdoa o resto) e a linha "Emprestado ao todo".
  - O cadastro (`ReceivableEditorScreen`): "Emprestei agora" (a saída é lançada) ou "É de antes" (nenhuma conta muda); o
    combinado é "Quando puder", uma data ou parcelas divididas sozinhas.
  A gravação é `FinanceRepository.createReceivable`, `receiveBack` e `lendMore`, cada uma numa transação e com o desfazer.
  No formulário, a saída de uma conta vira "Emprestei" e a entrada, "Recebi de volta" (`LendSection` e `lendBack` em
  `ui/tx/TxForm.kt`). No Patrimônio, a linha "A receber" abre `plan?tab=4&side=1`. O lembrete de cobrar
  (`AlertKind.RECEIVABLE_DUE`, `receivableReminders`) e a central também conhecem quem te deve.
  **Banco versão 7** (migração 6→7 automática: `debts.side` com o padrão "I_OWE", então todas as dívidas de antes ficam
  em "Eu devo") e **backup versão 3** (`"side"` em cada dívida; os backups antigos abrem como "Eu devo"). 109 textos
  novos nas 14 línguas. Testes `ReceivablesTest` (JVM puro), `ReceivablesDataTest` e `ReceivablesFlowTest` (imagens 170
  a 174), mais o `MigrationTest.atualizaDa6Para7ComAsDividasEmEuDevo`; o `CrashSmokeTest` abre as telas de "Me devem".
- **As correções da auditoria do backup 4** (o Goiaba; pedido do Hanry de 04/12/2026, antes da LA5: "todas as coisas que o
  Goiaba colocou para corrigir"). ERR-090 a ERR-096, cada uma com a linha no `docs/ERROS.md` e o teste-guarda que falha no
  código anterior:
  - **ERR-090** (RF-BKP-12): no "substituir sempre o mesmo arquivo", o novo vai primeiro ao lado
    (`BackupPolicy.sideName`), é conferido, e só então o de sempre é substituído e conferido; um arquivo do lado que sobrou
    é arrumado na vez seguinte (`cleanSides`). Na nuvem, a cópia anterior ficava na memória e voltava se a gravação
    falhasse (desde o ERR-097 ela fica no celular, e desde a reauditoria do backup 10 nunca volta sozinha: ERR-104).
    O `TestDocsProvider` ganhou `truncateFails` (a falha que esvazia o arquivo antes de falhar, como o "wt" do celular).
    Guardas `AutoBackupTest.substituirNuncaDeixaAPastaSemCopia` e `AutoBackupTest.nuvemGuardaACopiaAnteriorSeAGravacaoFalha`
    (o antigo `nuvemDevolveACopiaAnteriorSeAGravacaoFalha`, renomeado quando o requisito mudou, com o porquê no `docs/ERROS.md`).
  - **ERR-091** (RF-CFX-05): "É este", "Não é" e "Juntar" conferem de novo, na transação da gravação, que os lançamentos e
    a conta fixa continuam como apareceram (`BillMatcher.sameAsShown`; `linkBillPayment(..., shown)`,
    `rejectBillSuggestion`, `mergeBillPayment(keep, manual)`); se algo mudou, nada é gravado e o texto `cfx_changed` pede
    para conferir de novo. A lista antiga só mostra o que continua igual (`BillReconciler.stillOpen`). Guarda
    `BillFlowTest.sugestaoQueMudouNaoLigaNemJunta`.
  - **ERR-092** (RF-IMP-27): só a linha marcada reserva o outro lado da transferência (`OwnTransfers.pairOthers`). Guarda
    `OwnTransferTest.linhaDesmarcadaNaoFicaComOOutroLado`.
  - **ERR-093** (RF-IMP-14 e 24): `importTxs` e `undoImport` levam o acerto do saldo (`shiftAccount`, `shift`) na mesma
    transação; o aprendizado das respostas vem depois e não derruba a importação (`ImportModel.learnFrom`). Guardas
    `ImportFlowTest.importacaoEDesfazerGravamTudoOuNada` e `OwnTransferFlowTest.falhaAoAprenderNaoEscondeAImportacao`.
  - **ERR-094** (RF-AJU-16): só um emoji de verdade (`EmojiIcon.isSingleEmoji`, as regras do Unicode TR51, com a tabela
    dos pictogramas no próprio Cryo, `isPictographic`, igual à do Java 21); o campo diz "Isso não é um emoji"
    (`icon_emoji_not`). Guardas `EmojiIconTest.soAceitaEmoji` e `CategoryPickerFlowTest.oEmojiComoIcone`.
  - **ERR-095** (RF-SIM-03, da auditoria da 1.9): a conta fixa que vem de Simular compras fica com a parcela de sempre
    (`PurchaseSim.billOf`). Guarda `PurchaseSimTest.contaFixaNaoRepeteOsCentavosDaPrimeiraParcela`.
  - **ERR-096** (RF-BKP-09, da auditoria da 1.9): a impressão digital do backup automático leva a arrumação das telas
    (`BackupPolicy.backupHash`; a conferência de um lugar novo continua com o `dataHash`). Guarda
    `AutoBackupTest.mudarSoAArrumacaoTambemGrava`.
  Dois textos novos nas 14 línguas. Banco e backup sem mudança.
- **As correções da auditoria do backup 6** (o Goiaba e a Maçã; pedido do Hanry de 05/12/2026: "Inclua e faça as
  correções antes de comitar. Correção de bugs, erros e vulnerabilidades tem prioridade máxima"). ERR-097 a ERR-100,
  cada uma com a linha no `docs/ERROS.md` e os testes-guarda que falham no código anterior (conferido pondo de volta, de
  mentira, o comportamento antigo):
  - **ERR-097** (RF-BKP-12, alta): o backup único nunca fica sem uma cópia inteira que dá para recuperar, nem com o app
    fechado no meio nem com a gravação pela metade sem erro. Na nuvem, os bytes do arquivo (trancados, se o backup é
    trancado: nada é aberto) vão antes para `noBackupFilesDir/backup-recovery/` (`data/BackupRecovery.kt`: gravados num
    nome provisório, conferidos pelo SHA-256 e só então descritos no `.meta`); sem conseguir ler ou guardar, nada muda.
    A cópia só sai quando o backup novo é lido de volta inteiro (ou quando ela volta inteira para a nuvem); enquanto
    existe, é ela que vale, sobrevive a reabrir o app e Ajustes › Backup automático a oferece (salvar em outro lugar,
    restaurar, descartar), mesmo sem a nuvem. Na pasta, o `cryo-backup.json` danificado com o backup inteiro ao lado
    oferece o do lado para restaurar; todo arquivo novo é lido de volta antes de qualquer arrumação; e só sai do lado o
    que é deste celular. Guardas: 11 em `AutoBackupTest` (os `nuvem*` e os `pasta*`) e 3 em `BackupFlowTest` (imagens
    175 e 176).
  - **ERR-098** (RF-DIV-12, DAD-18): os juros de "Me devem" são uma conta, nunca um número guardado à parte.
    `DebtMath.receivableTimeline` refaz a linha do tempo de cada pessoa (a data; no mesmo dia, a ordem em que foi
    anotado, `createdAt` e depois o id), com o saldo nunca abaixo de zero: o que passa do que faltava são os juros
    daquele recebimento, e o que volta sem nada devido espera o empréstimo seguinte. A folha "Recebi" e o formulário
    ("Recebi de volta", inclusive o crédito do extrato) fazem a mesma conta e dão a mesma mensagem (`DebtMath.receiptOf`
    e `receiptMessage`, em `ReceivableScreens.kt`); editar, apagar e desfazer acertam sozinhos. O ajuste ("Atualizar
    saldo") guarda a hora em que foi feito (`DebtAdjustment.createdAt`, na mesma migração 6→7 e no backup 3).
  - **ERR-099** (RF-DIV-10): em "Me devem" vale o centavo exato (`DebtMath.toleranceOf`: zero no lado `OWED_TO_ME`);
    "Eu devo" continua com a folga de R$ 0,50.
  - **ERR-100** (RF-SIM-03): "Virar conta fixa" mostra no formulário, antes do "Salvar", quanto a conta fixa soma, em
    que meses e a diferença para o preço (`PurchaseSim.billCheck` e `billCheckText`, que acompanham o que a pessoa
    muda); o que ela escolhe é o que fica gravado.
  18 textos novos nas 14 línguas (12 do backup e 6 da conta fixa). O banco continua na versão 7 e o backup na 3 (a
  coluna `debt_adjustments.createdAt` entrou na migração 6→7, que ainda não foi publicada).
- **As correções da auditoria do backup 7** (a Maçã; pedido do Hanry de 05/12/2026, no meio da LA5: "Corrige primeiro";
  correção de bugs tem prioridade máxima). ERR-102 a ERR-105, cada uma com a linha no `docs/ERROS.md` e os
  testes-guarda que falham no código anterior (conferido pondo de volta, de mentira, o comportamento antigo):
  - **ERR-102** (RF-BKP-12, alta): o "Descartar" da cópia guardada neste celular apaga só a cópia **exata** que a pessoa
    viu (a mesma descrição e a mesma geração, `BackupRecovery.Copy.epoch`, que muda a cada backup que a usa e fica só
    na memória) e espera a vez do backup (`AutoBackupRunner.discard`, o mesmo cadeado da substituição);
    `BackupRecovery.discard` devolve `DONE`, `GONE`, `CHANGED` ou `IN_USE`, e a tela explica (`backup_recovery_gone`,
    `backup_recovery_changed`). O backup também só apaga a cópia que ele usou (`remove(copy)`). Guardas
    `AutoBackupTest.descartarEsperaOBackupQueUsaACopia`, `descartarSoApagaACopiaQueAPessoaViu` e
    `BackupFlowTest.descartarUmaCopiaQueMudouNaoApagaADeAgora`.
  - **ERR-103** (RF-BKP-12, RF-SEG-04): um backup trancado cortado no meio ou mexido é "danificado", nunca "de outra
    senha" (`BackupCrypto.openWithKey`: `Ok`, `OtherKey` só com o envelope bem formado e outro sal ou outras voltas,
    `Damaged`; `BackupCrypto.wellFormed`). Bem formado não é conferido: o de outra senha nunca é dado como inteiro, e
    o aviso diz que sem a senha não dá para conferir (o seguimento, na reauditoria do backup 10). Danificado, vazio ou de outra senha, a conferência da pasta olha o backup
    inteiro ao lado antes de responder; de outra senha, o do lado vem com o aviso da senha e o botão "Substituir"
    (`PlaceCheck.HasBackup.sideLocked`, `backup_side_found_locked`). Guardas `AutoBackupTest.pastaTrancadaECortadaOfereceOBackupAoLado`,
    `pastaComOutraSenhaTambemOlhaOBackupAoLado`, `BackupFlowTest.pastaComOutraSenhaOfereceOBackupAoLadoComOAviso` e
    `arquivoDeOutraSenhaSoESubstituidoPelaEscolhaDaPessoa`.
  - **ERR-104** (RF-BKP-12): devolver a cópia para a nuvem nunca grava por cima de um backup inteiro de outro celular;
    isso é um conflito (`AutoBackupRunner.CloudConflict`, `backup_err_cloud_conflict`): a nuvem fica como está, a cópia
    continua guardada neste celular e os próximos backups esperam a pessoa decidir. Guardas
    `AutoBackupTest.nuvemDevolverACopiaNaoApagaOBackupDeOutroCelular` e
    `nuvemConflitoDepoisDeDecidirSubstituirOQueEstivesseLa`. Essa primeira correção (`BackupPolicy.othersBackup`, pela
    data) não fechou o erro: a reauditoria do backup 10 o reabriu (o item seguinte).
  - **ERR-105** (achado ao escrever as mensagens): os caminhos de menu nos textos usam, em cada língua, os nomes de
    verdade das telas (japonês, chinês e hindi apontavam para menus com outro nome). Regra nova:
    `PrdConformanceTest.caminhosDeMenuComOsNomesDeVerdade` (cada pedaço do caminho em português é um rótulo do
    strings.xml, e a tradução traz a tradução desse rótulo; as exceções ficam em `MENU_PATH_OUTSIDE`, com o porquê).
  O **livro de receitas** (PRD 11.8a, PRC-13; pedido permanente do Hanry): os erros resolvidos viram o passo a passo de
  cada tipo de trabalho (REC-01 a REC-10), e a definição de pronto (PRD 11.4) confere a receita. 4 textos novos nas 14
  línguas. Banco e backup sem mudança.
- **As correções da reauditoria do backup 10** (o Goiaba, 06/12/2026; pedido do Hanry, pela coordenadora: "Correção de
  bugs, erros e vulnerabilidades tem prioridade máxima"; PRD 3.54), num branch só de correções (`correcoes-2.0`, saído
  do segundo commit local), um commit por erro, com o ID na mensagem. A LA5 ficou pausada no meio da demonstração das
  categorias (o backup 12 e o `stash` do `versao-2.0` guardam o que estava pela metade).
  - **ERR-104 reaberto** (RF-BKP-12 reescrito, alta). Três furos: (1) a leitura que não terminava (uma falha, um
    arquivo maior que o limite de um backup) contava como "pode gravar"; (2) a data de dentro do arquivo servia de prova
    de que ele era deste celular (`stillOurs`, `othersBackup`, `ownSide`: outro conteúdo com a mesma data passava, e um
    arquivo de outro celular ao lado podia ser apagado); (3) a cópia voltava sozinha para a nuvem, por cima do que
    tivesse chegado entre olhar e gravar. Agora:
    - A prova é sempre o conteúdo inteiro, lido agora: os bytes iguais ou o SHA-256 do arquivo todo
      (`BackupPolicy.proofOf`, que devolve `ADOPTED`, `SAME_AS_COPY`, `MINE`, `PROVEN`, `EMPTY`, `OUR_PARTIAL`, `LEGACY`
      ou nada). A data só ordena (`BackupRecovery.stale`). `LEGACY` é para quem vem da 1.9 (o `dataHash` sem a data).
    - A leitura que não termina não grava e diz o motivo (`backup_err_too_big`, `backup_err_cant_check`); a conferência
      do lugar responde `PlaceCheck.Unreachable` e não oferece substituir.
    - Logo antes de gravar, o arquivo é lido de novo e tem de continuar igual (senão `CHANGED_CLOUD`/`CHANGED_FOLDER`,
      e na pasta o arquivo do lado sai).
    - Nada volta sozinho para a nuvem. A cópia fica no celular e o destino pausa (`backup_err_kept_on_phone`, ou o
      conflito `backup_err_cloud_conflict`); "Fazer backup agora" não passa por cima. Só retomam: "Conferir e decidir"
      (`AutoBackupRunner.look` devolve o `PlaceLook` com a impressão digital do que a pessoa viu, e `adopt(seen)` faz a
      decisão valer só para esse conteúdo), ou o arquivo voltando a ser exatamente a cópia ou o backup que este celular
      terminou de gravar.
    - A cópia guardada pode ser salva em outro lugar ("Salvar uma cópia", lida de volta antes do "Cópia salva.").
    - Uma gravação inteira já conferida é sucesso, mesmo se a nuvem der erro depois.
    - Do lado da pasta só sai o que tem prova pelo conteúdo (`ownSides`).
    Saíram `readStart` e `overwriteBytes` do `BackupStorage`. Limite conhecido, dito sem prometer mais: o seletor do
    Android não tem gravação condicional (a leitura logo antes encurta a janela, e a cópia no celular a cobre). Os
    guardas do ERR-021 e do ERR-097 que decidiam pelo lugar passaram a decidir pelo que a pessoa viu, sem afrouxar
    nenhuma conferência; um guarda e dois testes de apoio trocaram de nome com o requisito (o porquê está no `docs/ERROS.md`).
    14 guardas: 12 em `AutoBackupTest` e 2 em `BackupFlowTest` (`conflitoNaNuvemSalvaACopiaEmOutroLugar`, imagem 202,
    e `conferirEDecidirRetomaOBackup`).
  - **Regra única da área** no livro de receitas (REC-03): nunca gravar por cima sem prova de que pode.
  - **ERR-106** (RF-BKP-08 e RF-BKP-12, PRD 3.55; achado na revisão de todos os pontos de gravação pela regra única):
    guardando várias cópias na pasta, a arrumação apagava as antigas pelo nome (`owned`), sem ler o conteúdo. Agora a
    impressão digital de cada cópia fica guardada quando ela é gravada (`BackupTargetState.copies`, chave
    `<destino>_copies`, "sha:nome") e a arrumação só apaga a que ainda tem exatamente esse conteúdo (`pruneCopy`);
    a de outro conteúdo nunca sai e deixa de ser contada, e a que não deu para apagar fica para a vez seguinte. As
    cópias gravadas antes da 2.0 não têm a impressão digital e ficam na pasta (**avisar o Hanry**: quem guarda várias
    cópias vai ver as de antes da 2.0 continuarem lá; dá para apagar à mão). Guardas
    `AutoBackupTest.copiaAntigaSoSaiComProvaPeloConteudo` e `copiasDeAntesSemProvaNuncaSaem`.
  - **ERR-107** (RF-BKP-01 e RF-BKP-03, PRD 3.55): o backup salvo à mão em Ajustes e a planilha diziam que salvaram
    sem ler o arquivo de volta. Agora todo arquivo que a pessoa salva (eles e a cópia guardada salva em outro lugar)
    passa por `SafFiles.writeConfirmed`: lido de volta, inteiro e igual, antes do "Backup salvo"; o que ficou pela
    metade (vazio ou só o começo do que foi gravado) sai. O `TestDocsProvider.halfWrites` imita o app da nuvem que
    aceita tudo e guarda só a metade, sem erro (a metade chega ao arquivo na abertura seguinte ou com `settleAll`).
    Guarda `BackupFlowTest.backupSalvoAMaoSoDizSalvoDepoisDeLerDeVolta`.
  - **ERR-103, o seguimento** (RF-BKP-12 e RF-SEG-04, PRD 3.55; o critério da reauditoria: "não confundir envelope
    estruturalmente legível com cópia autenticada"): o envelope bem formado de outra senha era tratado como um backup
    inteiro nos comentários, e o aviso não dizia que, sem a senha, ninguém conferiu o conteúdo. Agora os dois avisos
    (`sec_backup_locked_found`, `backup_side_found_locked`) dizem que sem a senha não dá para conferir se ele está
    inteiro, "inteiro" é só o backup do lado (aberto e lido), e o arquivo só é substituído pela escolha da pessoa.
    Dois guardas apertados (`AutoBackupTest.pastaComOutraSenhaTambemOlhaOBackupAoLado`,
    `BackupFlowTest.pastaComOutraSenhaOfereceOBackupAoLadoComOAviso`) e um novo
    (`BackupFlowTest.arquivoDeOutraSenhaSoESubstituidoPelaEscolhaDaPessoa`).
  - 2 textos novos nas 14 línguas (`backup_err_too_big`, `backup_check_decide`) e 9 reescritos. Banco e backup sem mudança.
- **"Esconder valores" sem furos** (ERR-109 e ERR-110, PRD 3.57; achados durante a LA5b, 07/12/2026). Na tela do
  cartão, a linha da fatura paga em parte ("Pago: R$ X · falta R$ Y") mostrava os valores; em Análises, as barras dos 6
  meses mostravam o mês escolhido e o leitor de tela lia os valores das barras e de cada dia do calendário de calor. Agora
  tudo mostra `R$ ••••` e o leitor de tela diz "Valor escondido" (ACS-04; o funil também, que lia os pontinhos).
  `MonthBarsChart` e `HeatmapCalendar` ganharam o `hide` (padrão: o ajuste). O `CrashSmokeTest.comOsValoresEscondidos`
  virou guarda: falha em qualquer valor de qualquer tela, fora dos campos de digitar valor e da lista `valuesShown`.
  Guardas `Screens19Test.faturaPagaEmParteComOsValoresEscondidos` e `InsightsFlowTest.analisesSemValoresQuandoEscondidos`.
- **Conta arquivada nunca paga nada** (ERR-111, RF-CON-06, PRD 3.58; achado durante a LA5b, 07/12/2026, ao preparar a
  demonstração do cartão). Quem troca de banco arquiva a conta antiga, que ainda pagava o cartão, a conta fixa ou era a
  principal; as folhas de pagar ("Pagar fatura", "Paguei", "Pagar parcela", "Recebi", aportar, guardar) vinham com ela
  escolhida sem aparecer entre as escolhas, e o pagamento saía dela (o saldo à vista não mudava; o patrimônio subia o
  valor pago). O mesmo no "Paguei" das Previstas, no "Já paguei" e no "Registrar salário" do aviso e na fatura dita por
  frase; os cadastros regravavam a conta arquivada. Agora `Ledger.activeAccount` (a conta só vale à vista) e
  `Ledger.payingAccount` (sem folha: a preferida à vista, a principal, a primeira corrente, a primeira à vista); a
  `MoneyActionSheet` confere a conta que recebe; a projeção conta o que era da conta arquivada (`payer` em
  `Projection.kt`). Guardas em `ArchivedAccountTest` (5), `AlertActionsTest`, `PhraseParserTest` e `DebtProjectionTest`.
  **Para o Hanry decidir**: a conta fixa lançada num cartão arquivado continua indo para ele no "Paguei" sem folha.
- **O valor em árabe numa linha só e os blocos das contas fixas inteiros** (ERR-115 e ERR-116, PRD 3.61; achados
  durante a LA5b, 08/12/2026, ao conferir a demonstração das contas fixas). Em árabe, o valor em dinheiro quebrava a
  linha e o ponto do fim de "ر.س." caía sozinho embaixo (numa linha só, o valor saía cortado): o Android mede a
  "palavra" com o número, o espaço que não quebra e as letras árabes mais larga do que a medida que dá a largura do
  texto. A correção é central, no `Money` (`domain/Format.kt`, `bidiSafe`): o espaço que não quebra colado em letras
  da direita para a esquerda ganha a marca invisível de direção (RLM, U+200F) do lado delas; o hebraico e as outras
  línguas ficam iguais. Os três blocos do alto de Contas fixas (`BillStat`) cortavam o total grande com reticências e
  liam os pontinhos com "Esconder valores": agora são `MoneyText` (encolhe até caber) e dizem "Valor escondido".
  Guardas `I18nTest.moedasArabesComAMarcaDeDirecao`, `ScreensVisualTest.valorEmArabeNumaLinhaSo`,
  `blocosDasContasFixasNuncaCortamOValor`, `blocosDasContasFixasNuncaCortamOValorEmArabe` (imagens 121b e 121c) e
  `blocosDasContasFixasComOsValoresEscondidos`. As linhas do `docs/ERROS.md` entram logo depois das três da auditoria
  da Maçã (ERR-112 a ERR-114, que esperam o ok do Hanry): a biblioteca não tem buracos. **Para o Hanry decidir**
  (candidato a ERR-117): com "Esconder valores", cerca de 30 frases em ~20 telas chegam ao leitor de tela com os
  pontinhos ("Sobram R$ •••• até o fim do mês"), sem "Valor escondido". **Avisar o Hanry**: as imagens da loja em
  árabe e todo valor em árabe passam a sair inteiros.
- **O bloco do orçamento com a chance de passar inteira** (ERR-118, RF-ORC-11, PRD 3.63; achado durante a LA5b,
  08/12/2026, ao conferir a demonstração dos orçamentos). A linha de baixo do `CryoTile` para em duas linhas; no bloco
  do orçamento (meia tela), "Fecha o mês perto de R$ X" já ocupava as duas e "Chance de passar: Y%" nunca aparecia (o
  valor saía com reticências), desde os blocos da 1.6 (em japonês, chinês e coreano a frase cabe numa linha). O
  `CryoTile` ganhou `subtitleMaxLines` (duas, o padrão) e o `BudgetTile` pede todas. Guarda `BudgetTileTest` (as 14
  línguas, com e sem os valores escondidos; imagens 119b e 119c), que falha no código anterior em 11 das 14. A linha do
  `docs/ERROS.md` entra depois das de ERR-112 a ERR-117 (o 117 é o candidato que o Hanry decide: se ele não virar erro,
  este passa a ser o 117).
- **O painel do mês com os valores escondidos** (ERR-119, RF-ORC-06, PRD 3.65; achado durante a LA5b, 08/12/2026, ao
  preparar a demonstração do painel do mês). Com "Esconder valores", o painel escondia o limite e o gasto, mas mostrava o
  que mudou só neste mês ("Neste mês: +R$ 50,00" e a lista "Mudanças deste mês"), e as folhas mostravam o que sobra em
  cada categoria ("Mercado · R$ 312,00 livres"), o valor no botão ("Passar R$ 50,00") e "Limite de todo mês: R$ X".
  Agora tudo passa pelo `money()` da tela (`signed(v, money)`, `adjustmentRows(..., money)`); o campo de digitar continua
  com o valor, de propósito. A folha "Remanejar" virou as regras puras das escolhas marcadas (`BudgetMove.to`, `from`,
  `need` e `amount`, em `domain/BudgetMove.kt`, com o teste `BudgetMoveTest`) e um conteúdo sem estado (`MoveSheetContent`, com as marcas da demonstração).
  A mensagem depois de remanejar continua com o valor (espera a decisão do Hanry sobre as mensagens rápidas e os campos
  de valor). Guarda `Screens17Test.painelDoMesComOsValoresEscondidos` (5 valores à mostra no código anterior). A linha
  do `docs/ERROS.md` entra depois das de ERR-112 a ERR-118.
- **O calendário com a data inteira** (ERR-120, RF-LAN-06, ACS-06, PRD 3.67; achado durante a LA5b, 09/12/2026, ao
  conferir a demonstração das metas). O título do calendário do Material (a data escolhida, no alto de toda janela do
  `DatePickerDialogField`) escreve a data numa linha só e corta o que não cabe, sem reticências: em português, com
  qualquer dia de dois algarismos, "30 de set. de 2027" saía "30 de set. de" (sem o ano), desde a 1.0. Agora o miolo
  do calendário é o `CryoDatePicker` (`ui/components/Inputs.kt`), usado pela janela e pela demonstração das metas: o
  título do Material com a letra do tamanho em que a data inteira cabe (o `TextMeasurer`, de 1 em 1 sp, nunca maior
  que a do Material). Guarda `DatePickerHeadlineTest` (as 14 línguas e a fonte no dobro; imagens 203, 203b e 203c),
  que falha no código anterior em português e com a fonte no dobro. A linha do `docs/ERROS.md` entra depois das de
  ERR-112 a ERR-119.
- **A meta com um valor por mês só** (ERR-121, RF-MET-03, RF-MOT-16, RF-PRV-10, PRD 3.68; achado durante a LA5b,
  09/12/2026, ao conferir a demonstração das metas sem dados). Dois sintomas: a folha da meta dizia "Guarde R$ 300,00 por
  mês para chegar lá em maio de 2027 (7 meses)" e, quando a sobra não cobria a meta, logo embaixo "Faltariam R$ 350,00 por
  mês" (a previsão contava os meses sem este; o topo de Metas também, desde a 1.6); e, depois de guardar a parte do mês, a
  folha, o topo e a sugestão do "Guardar" caíam para R$ 257,15 e voltavam a R$ 300,00 no dia 1º (desde a 1.0). Agora é uma
  conta só no `Ledger`: `goalMonthsLeft` (os meses até o prazo, contando este; neste mês ou já passado, 1) e `goalPlan` (o
  que faltava no começo do mês ÷ esses meses, o mesmo o mês inteiro), que é o `goalMonthlyNeeded` da folha, do topo e do
  "Guardar", do fim do mês (`MonthEnds`, que tira dele o que já foi guardado no mês) e dos meses que vêm; a previsão
  (`GoalForecasts`) usa o mesmo valor, e o "Faltariam" é a parte dele que a sobra não cobre; o ritmo (`GoalPlanner`) conta
  os mesmos meses. Guardas `GoalForecastTest.aMesmaContaDaFolhaDaMeta` e `oValorPorMesNaoMudaDepoisDeGuardarAParteDoMes`;
  o `sobraQueCabe` passou a esperar R$ 857,15 por mês (a regra mudou; ele não é guarda). A linha do `docs/ERROS.md` entra
  depois das de ERR-112 a ERR-120.
- **O "Aprender o Cryo" animado** (LA5, RF-GUI-09..13, TELA-DEMO `learn/demo/{lesson}`, DS-COMP-32; **11 das 21 lições na 2.0**;
  a prévia de duas demonstrações foi aprovada pelo Hanry em 05/12/2026). Cada lição vira um mini-filme
  feito com as peças de verdade das telas (como o passeio: nada de vídeo nem de biblioteca), com os dados da pessoa e,
  quando falta o que a lição precisa, os de exemplo, só na memória e com ids negativos (`domain/LessonDemoData.kt`; a
  escala de cada moeda saiu do `SampleData` para `domain/SampleScale.kt`).
  - O tocador (`ui/learn/DemoPlayer.kt`): o palco, a barrinha dos passos, a legenda e os controles (voltar um passo,
    pausar, ver de novo); no fim, "Ver de novo" e "Ir para" (a tela da lição com o destaque). Parado (RF-GUI-13:
    "Animações do app" desligada, "Remover animações" ou o leitor de tela), "Anterior" e "Próximo". A linha do tempo
    anda pelo relógio dos quadros (`withFrameMillis`) e para no fim; o estado (`DemoState`) sobrevive a girar o celular
    e pausa quando a pessoa sai do app.
  - As peças (`ui/learn/DemoKit.kt`): `Demo` (os passos com as legendas, a câmera, o dedo, os toques e os destaques),
    `DemoCam` (a câmera segue a peça pelo nome, nunca por coordenadas; com `fit`, o padrão, ela nunca corta a peça nos
    lados; `fit = false` só para um close de propósito), `DemoPt` (o dedo), `DemoSpot` (o contorno de uma peça) e a
    medida da cena em cada instante antes de tocar (os controles só acendem depois dela). A cena só depende do instante,
    não recebe toques e nunca navega nem grava (`Navigator.None`, `LocalDemoMarks`, `Modifier.demoMark`).
  - As cenas (`Scenes.kt`) e os roteiros (`DemosStart.kt`: frase, voz, editar e calculadora; `DemosOrganize.kt`:
    categorias, cartão e contas fixas; `DemosBudgets.kt`: orçamentos e o painel do mês; `DemosPlan.kt`: simular compras e "Me devem").
    Cada roteiro tem a regra pura dele (`cardPlan`, `billsPlan`, `budgetsPlan`...), que os testes conferem. Um bloco
    em meia tela, de perto: `DemoCam(z = 2f, ax = 0 ou 1)` (espelha sozinho em árabe e hebraico) e a lista que para
    com ele no meio (`ListFocusColumn(centerTo = true)`); o resto da tela esmaece enquanto a câmera chega (o `focus`
    do `BudgetsLook`). Uma parte de uma peça vira ponto de rolagem por `FocusPart`/`demoFocusPart`. Nos orçamentos, a
    barra do bloco novo enche em saltos (`BudgetTile(fill)`, `UsageBar(fill)`), e a folha esconde o limite digitado
    com os valores escondidos (`BudgetSheetContent(hideAmount)`). O contorno do destaque abraça o que aparece
    (na linha agrupada, a margem fica por fora da marca: `groupedRow(margin = 0.dp)`), e o dedo nunca passa por cima de
    outro botão (REC-11): chega pelo lado do toque, pousa no lugar quando a peça tem vizinhas de todos os lados e
    levanta ali mesmo. O anel do toque fica na peça e sai com ela: a folha, o diálogo e o aviso entram com `DemoLayer`
    e marcam o corpo com `demoCover`, e o anel não aparece numa peça coberta ou fora da cena. `LessonDemos` (em
    `LessonDemoScreen.kt`) diz quais lições têm demonstração.
  - O cartão da dica (`GuideTipCard`, RF-GUI-11): "Agora não", "Ir para" (o antigo "Me mostra") e, quando a lição tem
    demonstração, "Me mostra como", o principal, com o ▶; os três numa linha em 393 dp (imagem 89), descendo para a
    linha de baixo quando não cabem (`TipButtons`). Na lista do "Aprender o Cryo", a lição com demonstração tem o ▶ e a
    abre ("ver a demonstração" para o leitor de tela).
  - As 3 lições novas (RF-GUI-12: a calculadora, simular compras e "Me devem"; 21 ao todo) e 14 contadores no guia. As
    lições das dívidas e dos investimentos moram em Planejar desde a 1.9 (**ERR-101**, guarda
    `GuidePlannerTest.dividasEInvestimentosMoramEmPlanejar`).
  Testes `LessonDemoTest` (as imagens 177 a 201), `LessonDemoDataTest`, `GuidePlannerTest`, `GuideFlowTest` (os três
  botões, "Me mostra como" e a lista que abre a demonstração) e o `CrashSmokeTest` (as demonstrações nas seis
  situações). **Na 2.0: 11 das 21** (decisão do Hanry, 09/12/2026: "Lançar com as 11"; frase, voz, editar, calculadora, categorias, cartão, contas fixas, orçamentos, o painel do mês,
  simular compras e "Me devem"; o cartão nas imagens 182a a 182f, as contas fixas nas 183a a 183f os orçamentos nas
  184a a 184e e o painel do mês nas 185a a 185e; as 8 primeiras revistas em 08/12/2026 pelos passos novos da REC-11). Quando falta o que a lição
  mostra, os dados de exemplo entram só na memória (`LessonDemoData.Need`: `ACCOUNT`, `CARD`, `CATEGORY`,
  `INSTALLMENT`, `FREE_CATEGORY` e `SPENDING`, os quatro gastos de exemplo do mês dos orçamentos, ids -200 a -203; no painel do
  mês, `BUDGETS`, os orçamentos de exemplo, e `OVER`, o gasto que faz um passar do limite num valor quebrado, `overBy`,
  id -300; a
  regra de valor certo e de gasto do dia a dia é uma só, `LessonDemoData.fixed` e `everyday`, usada também pelo
  roteiro). **As outras 10 vão para a 2.2**: metas, dívidas, investimentos, previsão, saúde, o que se repete, backup,
  bloqueio, importar extrato e modo compras. Os roteiros em rascunho estão no backup 8 (`_sessao/roteiros-la5.md`), e a
  das metas, pronta (`DemosGoals.kt`, a cena do calendário, 6 textos e 4 testes), está no backup 24
  (`_sessao/metas-2.2/`, com o patch); os dois ficam fora do repositório. A lição sem demonstração continua como na
  1.9: na lista, abre a tela com o destaque; no cartão da dica, só "Agora não" e "Ir para". Da demonstração das metas
  ficaram na 2.0 as duas correções (ERR-120 e ERR-121), as peças sem estado das telas das metas (`GoalTile`,
  `GoalSheetContent`, `GoalEditorFields`... em `PlanScreens.kt`; as telas iguais) e a conferência da ordem do tempo da
  câmera e do dedo em todas as demonstrações (`outOfOrder` no `LessonDemoTest`).

### Para a próxima sessão

1. **2.0 salva no GitHub em 10/12/2026** (o ok do Hanry: "Certo, faz o commit e o push para o GitHub dessa versão da
   2.0"; PRD 3.71): o trabalho desde o `b7cae29`, igual ao backup 25, no commit `74477a9` do branch `versao-2.0`, e o
   push do `versao-2.0` com os commits locais de antes. **Sem merge no `main`, sem etiqueta e sem Release** (ele não
   pediu o lançamento). Para a 2.0 sair, esperam o Hanry:
   - o teste do APK de depuração (`Cryo-2.0-debug.apk`; o que conferir está no relatório de 09/12/2026);
   - os três achados da Maçã no `b7cae29` (ERR-112 a 114, 4 / 4 / 4 no Bugômetro, que bloqueiam o merge e a publicação;
     esperam a confirmação dela e o ok dele);
   - o candidato a ERR-117, a conta fixa num cartão arquivado e os valores nos campos de digitar e nas mensagens rápidas.

   As linhas do ERR-115 a 121 no `docs/ERROS.md` entram depois das do ERR-112 a 114 (o `KnownIssuesTest` não deixa
   buracos). Na publicação, os requisitos da 2.0 mudam de situação (PRC-01, passo 10).
2. **2.1, o foco agora** ("O foco agora é a 2.1", 10/12/2026): a UPIE (`docs/UPIE.md`) e o Motor de Seleção, só os dois,
   com a Maçã reportando os erros no caminho. Pelo PRC-11: anotar as LAs, perguntar se a lista está fechada, a DLA e
   só então o código. Sem commit até o ok do Hanry: um backup zip a cada etapa, por cima do commit da 2.0.
3. **2.2**: as outras 10 demonstrações do "Aprender o Cryo" (a das metas pronta no backup 24, `_sessao/metas-2.2/`).
4. **F-Droid**: acompanhar o !58818 (a 1.7); a 1.8 e a 1.9 entram pelo robô.

### Para a próxima sessão (anterior, 09/12/2026)

1. **2.0 em desenvolvimento** (PRD 11.1f), com **dois commits locais** em `versao-2.0` (05/12/2026, saídos do
   `75d3713`: o `0006fce`, com as LAs 1 a 4 e as auditorias dos backups 4 e 6, e o seguinte, com a auditoria do backup 7,
   o livro de receitas e a base da LA5) e **sem push**: o push (e para qual branch) só com o ok do Hanry. Feitas: a
   **LA1** (Contas fixas e o sino sem travar), a **LA2** (a calculadora no campo de valor), a **LA4** (mais ícones, o
   emoji como ícone e as 15 categorias sugeridas, com a opção A: no empate de palavra-chave, a sugerida ganha,
   `CategorySuggestions.winsTie`), a **LA3** ("Me devem", banco 7 e backup 3) e as correções das auditorias dos backups
   4, 6 e 7 (ERR-090 a ERR-105, cada uma com o teste-guarda; o livro de receitas, PRD 11.8a, PRC-13; backup 9; suíte
   inteira: 1.485 testes, nenhuma falha, 32 só rodam sob pedido). Depois, as **correções da reauditoria do backup 10**
   (06 e 07/12/2026, PRD 3.54 e 3.55; "prioridade máxima"), um commit por erro no branch `correcoes-2.0` (saído do
   `0a16b9e`): `4523564` ERR-104 reaberto, `b35a8c2` ERR-106, `671a143` ERR-107 e `9980bd7` o seguimento do ERR-103, mais
   o commit dos documentos; levadas ao `versao-2.0` (avanço direto) e **sem push**. Suíte inteira: 1.501 testes, nenhuma
   falha (32 só rodam sob pedido). Backup 13 (o 12 guardava a LA5 pausada) e o pacote do git com os commits.
   A rolagem da calculadora com o teclado aberto o Hanry confere no celular.
   **Agora**: a **LA5** (RF-GUI-09..13: o "Aprender o Cryo" como um mini-filme, as 21 lições). **Feito** (backup 8,
   05/12/2026, e no segundo commit local): a base (o tocador, a tela, o cartão da dica com três botões, a lista) e 4
   demonstrações (frase, calculadora, simular compras e "Me devem"), cada quadro conferido nas imagens 177 a 201.
   Em 07/12/2026, sem commit (backups 14 a 16): mais 4, a voz, editar, categorias e o cartão (**8 das 21**), e os
   defeitos achados no caminho (ERR-108 a ERR-111). Em 08/12/2026, a das contas fixas (**9 das 21**, imagens 183a a 183f) e dois defeitos achados nela, corrigidos com os
   guardas (ERR-115, o valor em árabe numa linha só, e ERR-116, os blocos das contas fixas; PRD 3.61; backup 18).
   No mesmo dia, a dos orçamentos (**10 das 21**, imagens 184a a 184e; PRD 3.64), com o ERR-118 achado nela (o bloco
   do orçamento cortava a chance de passar; PRD 3.63) e os gastos de exemplo quando a pessoa ainda não gastou no mês
   (`Need.SPENDING`; backup 19). Ao preparar a do painel do mês, o ERR-119 (o painel e a folha "Remanejar" mostravam
   valores com "Esconder valores"; PRD 3.65). Em seguida, a do painel do mês (**11 das 21**, imagens 185a a 185e; PRD
   3.66), com as regras do "Remanejar" em `domain/BudgetMove.kt` e os orçamentos e o gasto de exemplo (`Need.BUDGETS`
   e `OVER`; backups 20 e 21).
   Em 09/12/2026, a das metas ficou pronta (com o ERR-120 e o ERR-121; PRD 3.67 e 3.68), e o Hanry decidiu: **a 2.0
   sai com as 11** (PRD 3.69). As outras 10 vão para a **2.2**, a das metas inclusive; ela está guardada no backup 24, em
   `_sessao/metas-2.2/`, com o patch. **Fechamento da 2.0 feito em 09/12/2026** (LA5c, PRD 3.70; backup 25): a versão 15, as notas da versão, os READMEs, o
   guia visual, as imagens da loja, a suíte inteira e o APK de depuração. Esperam o Hanry:
   - o teste do APK (o que conferir está no relatório de 09/12/2026) e o ok para o commit (o trabalho desde o `b7cae29`
     está só nos backups);
   - os três achados da Maçã no `b7cae29`, que viram o ERR-112 a 114. No Bugômetro estão em 4 / 4 / 4 (provisórios) e
     bloqueiam o merge e a publicação. Eles esperam a confirmação da Maçã no quadro e o ok dele;
   - o candidato a ERR-117;
   - a conta fixa num cartão arquivado;
   - os valores nos campos de digitar e nas mensagens rápidas.

   As linhas do ERR-115 a 121 no `docs/ERROS.md` entram depois das do ERR-112 a 114. O `KnownIssuesTest` não deixa
   buracos na numeração. Em 08/12/2026 as 8 prontas foram
   revistas pelos passos novos da REC-11 (o dedo e o contorno, PRD 3.60; backup 17). O backup 9 vale a partir do `75d3713` (o último commit no GitHub): os commits locais não saíram do contêiner.
   A prévia de duas demonstrações ("Anotar por frase" e "Simular compras") foi **aprovada pelo Hanry em 05/12/2026**
   ("1: certo, aprovados"), e as duas dúvidas da resposta 14 foram respondidas por ele no mesmo dia: sim nas duas (os dados reais
   também pela lista do "Aprender o Cryo", com os de exemplo quando falta o que a lição precisa; o botão do fim da
   demonstração também se chama "Ir para"). Recado dele: "não economizar tokens, quero algo bem trabalhado" e, "se for
   necessário e eficiente", coordenar o trabalho com mais agentes. A prévia que ele aprovou foi feita por um teste
   temporário (apagado), com o tocador, a câmera, o dedo e as duas cenas: ponto de partida para o código. Um backup zip
   a cada etapa.
   As auditorias seguem pelo mural privado (`H3yK0/cryo-notas-ia`: um branch `auditoria/cryo-2.0-backup-<n>` e o recado
   "Pronto para auditoria: cryo-auditoria-20-backup<n>"), só a pedido do Hanry.
2. Os issues #10 e #12 já saíram na 1.9: o Hanry fecha os dois. O #15 tem outros pedidos de quem usa, fora da 2.0.
3. **F-Droid**: acompanhar o !58818 (a 1.7); a 1.8 e a 1.9 entram pelo robô.

### Para a próxima sessão (anterior, 04/12/2026)

1. **1.9 publicada** (04/12/2026, "lança a 1.9"): push de `versao-1.9` e `main`. A Release `v1.9` é do Hanry: "Target" =
   `versao-1.9` (ou `main`, com o mesmo commit), o arquivo exatamente `Cryo-1.9.apk` (SHA-256 `b1d01875…48c7`, do commit
   `720db7f`; os commits depois dele só mexem nos documentos, então o APK compilado da etiqueta sai o mesmo) e as notas em
   inglês e em português. Não precisa de merge request no F-Droid: o robô acha a etiqueta. A chave está em `keystore/`
   (fora do git).
2. **2.0**: estudar as LAs com o Hanry, na ordem do PRC-11 (anotar, perguntar se a lista está fechada, a DLA, e só então o
   código): o XPENC, o roteiro do Tally, o Cryo para iPhone na AltStore PAL, a UPIE e a **LA11** da 1.9 (as prévias de
   03/12/2026 esperam o ok dele; com ela, as imagens da loja e do guia visual e uma linha nas notas da versão).
3. **F-Droid**: acompanhar o !58818 (a 1.7); a 1.8 e a 1.9 entram pelo robô.

### Para a próxima sessão (anterior, 03/12/2026)

1. **1.9 = versão normal** (decisão do Hanry, 03/12/2026: ia ser só de correções, mas nenhum defeito tinha ficado para trás).
   Primeiro os defeitos, cada um com uma linha no `docs/ERROS.md` e o teste-guarda que falha no código anterior (PRC-08);
   depois as novidades. A lista (PRD 11.1e) está anotada no branch local `versao-1.9` (saído do `4726f85`, sem commit).
   Defeitos: LA1 o idioma da 1.7, LA2 o teclado por cima do "Anotar por frase" (issue #10), LA3 o Identificador que não
   aparece em "Escolher colunas", LA4 PDF e OFX não lidos, LA5 o relatório anônimo vazio quando a leitura falha, LA6 o CSV
   sem movimentações que prende a pessoa em "Escolher colunas" (o do Nubank que o Hanry mandou só tinha o nome das colunas;
   o arquivo fica fora do projeto), LA7 o horário do lembrete que "vai direto", **LA13 as mudanças que não aparecem na
   hora** (só ao sair e voltar da aba, ou depois de limpar o cache ou forçar a parada; para o Hanry, o mais grave:
   "HORRÍVEL"; ele não quer botão de "limpar cache" nem de "atualizar": quer a causa resolvida, com uma fonte única dos dados
   e a mudança chegando sozinha a todas as telas; precedente: ERR-048) e LA14 a carteira de dinheiro em espécie que fica
   negativa. Novidades: LA8 o "+" no lugar do microfone (issue #11), LA9 as notas no lançamento (issue #12), LA10 o
   planejamento de compras esporádicas, LA11 mais categorias e ícones, com o emoji do teclado padronizado, e LA15 a
   importação que reconhece a transferência para outra conta da mesma pessoa. Ajustes: LA12 o horário livre do lembrete e
   LA16 os Investimentos e as Dívidas levados da Carteira para Planejar. **Lista fechada pelo Hanry em 03/12/2026**
   ("finaliza as da 1.9"); a **DLA** (fim do PRD 11.1e) foi **aprovada por ele no mesmo dia** ("certo, aprovado"), com as
   respostas logo depois dela; **em desenvolvimento**, na ordem LA13 → LA2 → LA14 → LA1 → LA6 → LA3 → LA5 → LA7 e LA12 →
   LA4 → LA15 → LA9 → LA8 → LA16 → LA11 → LA10. LA8, LA11 e LA12 ficam na 1.9. **Feitas: LA13 e LA1** (03/12/2026, ERR-073 a
   ERR-079: `data/PrefsWatch.kt`, o motor com a língua e a moeda, a língua pelo celular e pela página do Android 13+, os
   valores escondidos nas frases do motor, os sons, o aviso de permissão; guardas `ChangeNowTest` e `LocaleFollowTest`;
   backup 7), **LA2** (ERR-080: `Modifier.keyboardSpace()` em toda lista com campo de texto; guarda `KeyboardTest`) e
   **LA14** (ERR-081: `domain/CashWallet.kt`, a carteira de dinheiro na ordem do tempo com o corte no zero, usada pelo
   `Ledger.balances` e pelo extrato da conta, com a marca "Faltaram R$ X anotados"; Editar conta corrige pelo saldo
   inicial ou pela saída "Ajuste do saldo" de hoje; guardas `CashWalletTest` e `CashWalletFlowTest`; backup 8) e **LA6**
   (ERR-082: `StatementReader.Result.Empty`, `StatementReader.emptyTable` e `Columns.noMovementRows`/`onlyHeader`, a mesma
   regra na leitura e em "Escolher colunas"; `SkippedLine.notMovement` marca saldos, totais e valores zero; guardas em
   `StatementImportTest` e `ImportFlowTest.arquivoSemMovimentacoesExplicaOQueFazer`) e **LA3** (ERR-083: a linha
   "Identificador (opcional)" em "Escolher colunas", com "Nenhuma" no `ColumnChips(none = ...)` e o rótulo na prévia;
   guardas `ImportFlowTest.identificador*`) e **LA5** (ERR-084: `FilePreview` e `StatementReader.preview`, o começo do
   arquivo no relatório da leitura que não deu certo, anonimizado na versão anônima; guardas
   `StatementImportTest.relatorioLevaOComecoDoArquivo` e `ImportFlowTest.relatorioDaLeituraQueNaoDeuCertoLevaOComecoDoArquivo`;
   com a LA6, cobre a **LA4**, já que o Hanry não vai mandar os arquivos) e **LA7 e LA12** (ERR-085 e ERR-086: a folha
   do horário do lembrete com o relógio já aberto, as sugestões que só mexem nele, o "Salvar" e o relógio de 12 ou 24
   horas pela língua, `uses24Hour`; guarda `ReminderSheetTest`) e **LA15** (RF-IMP-27, novidade: `importer/OwnTransfer.kt`,
   a pergunta "Isso foi para a sua conta X?" na linha da conferência, pelo documento e pela descrição já confirmados (só
   HMAC no `EngineStore`), pelo nome do Perfil e pelo nome da outra conta; com "Sim", a linha entra como transferência e o
   outro lado que já estava no Cryo vira ela; guardas `OwnTransferTest` e `OwnTransferFlowTest`) e **LA9** (RF-LAN-11 e
   RF-EXT-13, novidade: `NoteField` em `ui/tx/TxForm.kt`, o "Adicionar nota" na folha do lançamento rápido, e a nota na
   linha do Extrato com o ícone e o começo, `NoteIcon` e `noteStart` no `TxRow`; guarda `NotesTest`) e **LA8** (RF-ALC-05,
   novidade: Ajustes › Aparência › "Botão do meio da barra", Voz ou Escrever (+); `AppSettings.barButton`, chave
   `bar_button`, e `VoiceTabBar(writes)` em `ui/Nav.kt`, que troca o ícone e os dois gestos; a lição da voz acompanha,
   `Lesson.textRes(writes)`; guarda `BarButtonTest`) e **LA16** (RF-PLA-01 e RF-PLA-02, novidade: Planejar em cinco
   partes numa fileira de caixinhas squircle, `PlanParts` em `PlanScreens.kt`, com `InvestmentsPart` em `WalletScreens.kt`
   e `DebtsPart` em `DebtScreens.kt`; a rota `debts` saiu e tudo abre `plan?tab=3` ou `plan?tab=4`; a Carteira fica com
   Patrimônio, Contas e Cartões, e as linhas do Patrimônio levam às partes; guarda `PlanPartsTest`) e **LA10** (RF-SIM-01
   a 04, novidade: "Simular compras", rota `simulate`, `ui/screens/SimulateScreen.kt`; as compras viram movimentações de
   mentira numa cópia dos dados, `domain/PurchaseSim.kt`, e nada é guardado; a frase "Cabe"/"Não cabe" é o mesmo fim do
   mês do Início, e num mês que ainda não começou só o que é certo, `MonthEnds.at`; "Lançar" e "Virar conta fixa" abrem o
   formulário já preenchido pelo `preset` das rotas `tx/new` e `bill/edit`; o atalho "Simular" logo depois de "Lançar"
   no Início e o bloco-botão em Planejar › Orçamentos; guardas `PurchaseSimTest` e `SimulateFlowTest`). Causas já achadas no código: o motor guarda o último resultado com os
   textos na língua e na moeda daquela hora e não confere se elas mudaram (`EngineRunner.cached` em
   `domain/engine/Engine.kt`: LA13 e parte da LA1); o Início não reserva o espaço do teclado (`HomeScreen.kt`, LA2); a
   carteira de dinheiro é tratada como conta de banco e começa com zero na apresentação (LA14); o relatório é montado sem
   o arquivo quando a leitura falha ou pede as colunas (`ImportModel.report`, LA5); tocar num horário sugerido salva e
   fecha a folha (`ReminderTimeSheet`, LA7). Respostas dele: a LA13 aparece principalmente nos Ajustes (RNF-EST-02); a
   carteira de dinheiro segue "entrou, soma; saiu, tira" e nunca fica negativa (RF-CON-10); a LA4 segue sem os arquivos
   (RF-IMP-25, RF-DEV-06); a LA15 pode usar o número de documento da pessoa, guardado só como HMAC (RF-IMP-27); a nota na
   linha do Extrato com o ícone e o começo (RF-EXT-13); Planejar em cinco partes, em caixinhas squircle (RF-PLA); a
   simulação de compras na hora, sem guardar (o banco continua na versão 6), com o atalho "Simular" no Início e o envio
   para o lançamento ou para as contas fixas (RF-SIM).
2. **2.0**: tudo o que estava previsto para a 1.9 (o XPENC, LA3 da 1.8, issue #5, e o roteiro do Tally: contas a receber,
   corrigir o saldo de uma conta, escolher vários lançamentos, calculadora no campo de valor), o **Cryo para iPhone,
   publicado na AltStore PAL** (pedido do Hanry, 03/12/2026; precisa de um estudo próprio antes) e a **UPIE** (Unified
   Personal Intelligence Engine: o documento "LA — UPIE" do Hanry, 31 páginas, de 03/12/2026; resumo no fim do PRD 11.1e).
   A UPIE faz o Cryo entender o que aconteceu com o dinheiro (operação, natureza, origem e destino, se a outra conta é da
   pessoa, a entidade e a categoria, cada uma com a sua certeza), aprendendo só com o que a pessoa confirmou; pede a
   revisão da RF-SEG-02 e começa por uma auditoria. A LA15 da 1.9 é o primeiro tijolo dela. O documento fica em
   `docs/UPIE.md`, transcrito do PDF, que não entra no git (ERR-010; pedido do Hanry: "pode guardar ele, será
   necessário").
3. **Release `v1.8`** (do Hanry): "Target" = `versao-1.8` (ou `main`, que tem o mesmo commit), o arquivo exatamente
   `Cryo-1.8.apk` e as notas em inglês e em português. No F-Droid: se o !58818 (a 1.7) ainda estiver aberto quando a etiqueta
   `v1.8` aparecer, o robô ou o `checkupdates` do merge request pedem a 1.8 junto (o bloco da 1.7 copiado, com `1.8`, `13` e o
   commit da etiqueta; `CurrentVersion` 1.8/13).

### Para a próxima sessão (anterior, 02/12/2026)

1. **1.8**: o Hanry testa o APK (o que conferir está no relatório de 02/12/2026: a cor do tema e o ícone, as datas festivas
   (em dezembro o Natal já aparece), o widget novo, a Pizza, o cartão dentro da conta, o gráfico do ano, o Voltar); o commit
   já foi feito ("pode salvar e commitar"); push de `versao-1.8` e `main` no "pode publicar"; as Releases são dele. Não precisa
   de merge request no F-Droid.
2. **F-Droid**: acompanhar o !58818 (a 1.7) ser aceito.
3. **1.9**: o XPENC (LA3 da 1.8, issue #5: o Hanry confere com quem pediu um arquivo de exemplo) e o roteiro (contas a
   receber, corrigir o saldo de uma conta, escolher vários lançamentos, calculadora no campo de valor).

### Para a próxima sessão (anterior, 23/11/2026)

1. **1.7**: o Hanry testa o APK (o que conferir está no relatório de 23/11/2026: o bloqueio "Na hora", o modo privacidade, o
   widget nos três tamanhos e o "Editar o widget", arrastar entre as abas, "Organizar esta tela", o funil novo); commit no
   "pode salvar", push no "pode publicar"; as Releases são dele. A 1.7 não precisa de merge request no F-Droid.
2. **1.8** (PRD, roteiro): a LA5 (importar o banco do xpenc, issue #5: o Hanry vai conversar com quem pediu) e a proposta
   antiga (contas a receber, corrigir o saldo de uma conta, escolher vários lançamentos, calculadora no campo de valor).
3. Registro por frase: aceitar milhar separado por espaço ("25 000", comum em russo, ucraniano e francês) — ideia, não pedida.
4. Revisão das traduções por quem fala cada língua (RF-LNG-08), principalmente as 4 novas.

### Os pedidos de 17/11/2026 (feitos na 1.6)

1. **Orçamento a partir da renda** (requisito novo em RF-ORC, PRD primeiro): perguntar a renda fixa e a média das variáveis
   (o motor já acha o salário em `Recurrences` e tem a mediana das entradas avulsas), uma chave "contar a renda variável"
   com o aviso de que ela oscila, e sugerir limites por categoria (já existe "limites sugeridos" no ritmo das categorias)
   e a separação da renda (necessidades, desejos, guardar e investir). Sugestão de investimento só por **tipo** (reserva
   com liquidez diária, renda fixa, renda variável), nunca produto. Tudo editável (PRI-09) e explicável (PRI-05).
2. **Quatro línguas novas: russo, ucraniano, árabe e hebraico**, com as moedas (RUB, UAH, ILS e as árabes mais usadas:
   SAR, AED, EGP). É grande: ~1.920 textos por língua; plurais próprios (ru/uk: one/few/many/other; ar: as seis formas;
   he: one/two/many/other — o `addstrings.py` do rascunho só conhece one/other); `PhraseLang` e as colunas da importação;
   loja (fastlane), READMEs, `PrdConformanceTest` e `StoreScreenshotsTest` (a lista de línguas passa de 10 para 14).
   Árabe e hebraico são **da direita para a esquerda**: conferir os desenhos próprios (`Charts.kt`, `Art.kt`, `Depth.kt`,
   `Tour.kt`), os ícones que precisam espelhar e os valores em dinheiro dentro de frases.
3. **Conta fixa**: uma chave na própria conta fixa para "nunca mexer no saldo" — **não será feita** (Hanry, 19/11/2026: o
   previsto só vira lançamento quando é pago, e na hora já existe a escolha de não mexer no saldo, RF-FIX-11).

### Próximos passos imediatos

000. **1.9** (`versionCode` 14): **versão normal** (decisão de 03/12/2026): primeiro os defeitos que o Hanry achou no teste da 1.8,
    depois as novidades (PRD 11.1e, LA1 a LA16; a LA13, as mudanças que não aparecem na hora, é a mais grave). O que era da
    1.9 foi para a 2.0, com a UPIE. Lista fechada e DLA aprovada em 03/12/2026. **Pronta para o teste do Hanry em 04/12/2026, menos a LA11; testada por ele no mesmo dia ("o app tá simplesmente perfeito"), salva em `versao-1.9` ("pode comitar") e publicada no GitHub no mesmo dia ("lança a 1.9": push de `versao-1.9` e `main`; a Release `v1.9` é dele)** (LA13, LA1, LA2, LA14, LA6, LA3, LA5, LA4, LA7, LA12, LA15, LA9, LA8, LA16 e LA10 feitas; versão 14, as notas da versão e os READMEs nas 14 línguas; suíte inteira com 1.332 testes, nenhuma falha, e depois o guarda do ERR-087; o APK de teste é o de depuração, `Cryo-1.9-debug.apk`, porque a chave não está neste contêiner). **LA11**: passou para a 2.0 (decisão do Hanry, 04/12/2026); a prévia prometida na DLA (os 37 ícones de hoje e 46 novos em 10 grupos; o filtro do emoji em duas versões, A = silhueta pura e B = com detalhes, a recomendada; 15 categorias sugeridas) foi mandada ao Hanry em 03/12/2026: o código da LA11 só depois do ok dele.
00. **1.8** (`versionCode` 13): as LAs 1, 2 e 4 a 12 (DLA de 24/11/2026). Commit em `versao-1.8` em 02/12/2026 ("pode salvar
    e commitar"); push de `versao-1.8` e `main` em 03/12/2026 ("publique esta versão"); a Release `v1.8` é dele.
    Suíte inteira: 1.227 testes; as 12 falhas da primeira rodada eram dos testes que dependiam do dia (corrigidos, seção 10)
    e de um teste da tela de Ajustes que esperava ver a privacidade sem rolar.
    Depois da 1.8, as alterações novas que ele tem vão para a **1.9** (LA → DLA → código, ou AD).
0. **1.7** (`versionCode` 12, branch `versao-1.7`): os lotes LA1–LA12 da 1.7, menos a LA5 (DLA aprovada em 23/11/2026). APK
   `Cryo-1.7.apk` (SHA-256 `7b8fe0de4d0bd956ad47b29f8e638c3f226f2dcd352a7f649b251d374d157af0`) entregue para ele testar em 23/11/2026; nada de commit nem push antes do
   "pode salvar"/"pode publicar". Suíte inteira: 1.177 testes, nenhuma falha (32 só rodam sob pedido).
1. **1.6** (`versionCode` 11): pronta em 20/11/2026, com as correções da auditoria e a reforma visual em 21/11/2026;
   `Cryo-1.6.apk` (SHA-256 `daebb287…3e86ee`) **testado pelo Hanry e aprovado como lançável** em 21/11/2026. O que foi
   conferido no teste: o Início em blocos, o
   sino e a central de avisos (o destaque some no ×; abrir a central zera o número); o fim do mês real (Início e Análises, com
   "Como cheguei nesse número"); o Geral em Planejar › Orçamentos (a sugestão e o dividido); contas fixas e metas em blocos;
   Ajustes por tipo e Ajustes › Voz; a folha "Baixe a voz do Cryo uma vez" (o modelo que ele já baixou serve); árabe e hebraico
   (tela espelhada, algarismos 0–9 no árabe); o extrato da conta; "Todas as contas" e as "Previstas" com "Pular este mês";
   "Como vou fechar o ano?" (zoom na primeira vista, arrastar e pinçar).
2. **1.6 publicada**: push de `versao-1.6` e de `main` (`ddeb228`, 21/11/2026); o APK compilado de um clone limpo desse commit
   é idêntico ao que o Hanry testou (`daebb287…3e86ee`). As Releases `v1.6` e `voice-model-1` (que criam as etiquetas) foram
   feitas pelo Hanry em 22/11/2026, com os arquivos certos; a `voice-model-1` aponta para o commit da 1.4 (`f8a402b`), para o
   robô do F-Droid não tomá-la por versão.
3. **F-Droid**: o Hanry abriu o merge request **!58632** (a 1.6, com o NDK) e os 9 jobs do CI passaram em 23/11/2026, com a
   receita de `docs/fdroid/io.github.h3yk0.cryo.yml`; falta os mantenedores aceitarem. Acompanhar a 1.6 entrar na loja. Para as
   próximas versões, o passo a passo dele: `docs/fdroid/COMO-ATUALIZAR.md`.
4. As versões seguem com nome só de números (`v1.7`, `v1.8`): a receita do F-Droid só olha etiquetas `v` + números.
5. **Issue #3** do GitHub: responder agora que a 1.6 saiu (só o Hanry posta).
6. As traduções foram feitas pelo Claude: pedir revisão de quem fala cada língua (RF-LNG-08, por issue).
7. Voz: medir no A55 o tempo com e sem a chave "Atenção rápida no Whisper" (modo desenvolvedor › Voz; RF-VOZ-13).

---

## 4. Regras de ouro (não negociáveis)

**Privacidade**
- O app **não tem permissão de INTERNET** e não pode ganhar. Nada de bibliotecas de analytics, anúncios, crash reporting
  online ou qualquer coisa que fale com servidores. Permissões atuais: `POST_NOTIFICATIONS`, `USE_BIOMETRIC`, (1.5)
  `RECORD_AUDIO` e (1.5) `POST_PROMOTED_NOTIFICATIONS` (notificação ao vivo do modo compras), só. O áudio da voz nunca vira arquivo e é apagado da memória ao terminar (RF-VOZ-02).
- Dados ficam só no aparelho. Nuvem só pelo seletor de arquivos do Android (o app da nuvem é quem envia).
- `android:allowBackup="false"`; `data_extraction_rules.xml` só permite transferência direta entre aparelhos e exclui as
  permissões do backup automático e tudo do modo de teste.
- **Nunca** colocar extratos reais de banco no repositório (nem em testes). Testes usam arquivos inventados.
- O motor financeiro **não grava resultados**; o pouco que guarda é **HMAC** (RF-SEG-02). A senha dos backups **nunca** é
  guardada (só a chave derivada, trancada pelo cofre do Android). Nada de `Log`, `println` ou `printStackTrace` (RF-SEG-07).

**Processo**
- **AD (Alteração Direta, PRC-12)**: uma ordem do Hanry em lista ("AD1: ..."), que vai direto para o código, sem LA nem DLA.
  O exemplo do PRD ("mudar o app para Flutter") é só um modelo do formato, não um pedido.
- **LA → DLA → código: cada passo só com o ok explícito do Hanry** (PRC-11; **falha crítica de 22/11/2026**). Uma lista de
  LAs serve para **anotar**, nunca para desenvolver: anotar no PRD, perguntar se a lista está fechada e se pode ir para a
  DLA (ele pode ter mais itens), apresentar a DLA com as dúvidas e só escrever código depois que ele aprovar. Em 22/11/2026
  o Claude pulou as duas portas na 1.7 (fez a DLA sozinho e desenvolveu tudo), e o Hanry ainda tinha informações novas:
  esforço e tokens gastos sem necessidade. Na dúvida, perguntar e esperar.
- **Salvar o trabalho sem commit** (lição de 19–20/11/2026: o contêiner da nuvem é apagado quando a sessão fica parada, e a 1.6
  inteira se perdeu duas vezes): enquanto o Hanry não autoriza commit, a cada etapa concluída o Claude gera um backup zip (os
  arquivos mudados e novos por cima do commit-base, mais `APAGADOS.txt` e um LEIA-ME) e entrega ao Hanry pelo envio de arquivos.
  Se a sessão cair, um backup restaura tudo num clone limpo. O registro da sessão anterior também serve (`list_events`).
- **Biblioteca de erros = lei** (pedido do Hanry, 10/11/2026): **[docs/ERROS.md](docs/ERROS.md)** lista cada erro já corrigido, a
  lei ("o que nunca mais pode acontecer") e o teste que guarda. Antes de mexer numa área, ler as linhas dela. Nenhum
  teste-guarda pode ser apagado, desligado ou afrouxado. Todo defeito novo corrigido entra lá no mesmo commit, com teste que
  falha no código anterior. `KnownIssuesTest` confere; a suíte inteira passa antes de qualquer entrega.
- **Livro de receitas** (pedido do Hanry, 05/12/2026: "O intuito é mitigar retrabalho"; PRD 11.8a, PRC-13): antes de
  começar um trabalho, ler a receita dele (REC-01 a REC-10: o passo a passo tirado dos erros que já aconteceram). Um erro
  corrigido que ensinou um jeito novo de trabalhar vira também um passo da receita, no mesmo commit.
- **O Hanry quer baixar e testar o APK antes de qualquer push** (GitHub, GitLab, F-Droid). Nunca dar push, criar tag ou release
  sem a aprovação explícita dele.
- Commits com a identidade pública: `Hanry Franco <102742894+H3yK0@users.noreply.github.com>` (nunca o e-mail pessoal).
- A **chave de assinatura nunca vai para o git**. Ela fica em `keystore/` (no `.gitignore`): `keystore/cryo-release.jks` +
  `keystore/keystore.properties` (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`). Se a chave se perder, não dá mais
  para atualizar o app (nem no F-Droid, nem por cima da instalação das pessoas).
- Compilação reproduzível: o APK do GitHub precisa ser idêntico ao que o F-Droid compila. Não mexer em `vcsInfo`,
  `dependenciesInfo` nem reativar as tarefas de ArtProfile em `app/build.gradle.kts` sem entender o efeito (seção 11).
- Toda versão nova: subir `versionCode` e `versionName`, escrever `CHANGELOG.md` (em inglês) e `docs/CHANGELOG.pt-BR.md`, e
  `fastlane/metadata/android/<língua>/changelogs/<versionCode>.txt` nas 14 línguas (máximo 500 caracteres cada).
- **O que aparece na página inicial do GitHub é em inglês** (pedido do Hanry, 06/11/2026): README, CHANGELOG, notas das Releases
  (inglês primeiro, depois português) e **mensagens de commit**. Comentários do código e documentos de trabalho continuam em português.
- Mudança no banco de dados = nova versão do Room com migração e teste em `MigrationTest` (os schemas ficam em `app/schemas/`).
  Backups antigos precisam continuar abrindo (`Backup.import` lê todas as versões).

**Produto**
- **Flexibilidade é lei** (pedido do Hanry, 13/11/2026, PRI-09): toda regra automática do app (a fatura pela data, o ritmo
  da conta fixa, a categoria sugerida) precisa ter um jeito à vista de a pessoa mudar o resultado — respeitando a lógica:
  a escolha dela é guardada e os cálculos a seguem.

**Código**
- Nada de cofre do Android durante o desenho (RNF-EST-03, ERR-088 e ERR-089): `Vault.hmac` e o que passa por ele
  (`EngineStore.billAlias`, `hash`, `ownAlias`; `InboxStore.seen`, `markSeen`, `prepare`) rodam por trás; no desenho, só o
  que vem da memória (`InboxStore.seenKnown`). Nos testes de imagem, `EngineRunner.inline` faz essas contas rodarem na hora.
- Gravações que andam juntas ficam numa transação só (`db.withTransaction` no repositório): a importação com o acerto do
  saldo e o desfazer dela (ERR-093). Um botão que age sobre o que estava na tela confere de novo, na mesma transação,
  que nada mudou (ERR-091). Substituir um arquivo de backup nunca o abre com "wt" sem uma cópia inteira ao lado (ERR-090)
  e, na nuvem, sem a cópia guardada antes no celular (`BackupRecovery`, ERR-097). Apagar uma cópia guardada é sempre a
  cópia exata e na vez do backup (`AutoBackupRunner.discard`, ERR-102); um arquivo trancado que não abre só é "de outra
  senha" com o envelope bem formado e outro sal, e nem assim é dado como inteiro: sem a senha, ninguém conferiu o
  conteúdo (`BackupCrypto.openWithKey`, ERR-103).
- **Backup: nunca gravar por cima sem prova de que pode** (ERR-104, REC-03). A prova é o conteúdo inteiro, lido agora
  (`BackupPolicy.proofOf`: os bytes ou o SHA-256 do arquivo todo), nunca a data de dentro dele (a data só ordena).
  Leitura que não termina não é prova: não grava e diz o motivo. Logo antes de gravar, ler de novo e conferir que
  continua igual. Depois de uma falha, nada volta sozinho para a nuvem: a cópia fica no celular, o destino pausa, e só
  "Conferir e decidir" (`look` e `adopt(seen)`, a decisão vale só para o conteúdo que a pessoa viu) retoma; "Fazer backup
  agora" não passa por cima. Nenhum texto promete proteção absoluta (o seletor do Android não tem gravação condicional).
- Os juros de "Me devem" são uma conta, nunca um número guardado à parte (ERR-098): tudo sai de
  `DebtMath.receivableTimeline`, refeita a cada vez a partir dos lançamentos e dos ajustes.
- Um número que aparece em mais de um lugar sai de uma função só (ERR-121, REC-07): os meses até o prazo de uma meta e o
  valor por mês são `Ledger.goalMonthsLeft` e `goalPlan` (pelo `goalMonthlyNeeded`), na folha, no "Guardar", no fim do
  mês, na previsão e no ritmo; o valor por mês não muda depois de a pessoa guardar a parte do mês.
- Conta que o Cryo escolhe sozinho passa por `Ledger.activeAccount` (ou `Ledger.payingAccount`, sem folha): conta
  arquivada nunca vem escolhida nem paga nada, e o que vem marcado numa folha ou num cadastro é sempre uma das escolhas
  à vista (ERR-111, REC-02).
- Lista com campo de texto: `Modifier.keyboardSpace()` (RNF-ACS-02, ERR-080; o app é de borda a borda e o Android não
  encolhe a tela com o teclado). Folhas (`CryoSheet`) e cadastros (`EditorScaffold`) já sobem com o teclado.
- Botão principal é sempre `CryoButton` (nunca `Button(` direto nas telas: `PrdConformanceTest` confere). Cartões e listas usam
  as peças de `ui/components/Depth.kt` (`depthCard`, `groupedRow`) e as cores de `CryoTheme.depth`, nunca cores soltas.
- Kotlin + Jetpack Compose + Material 3. Texto da interface simples, no "você" (guia em `docs/VISUAL.md`), **sempre** em
  `res/values/strings.xml` (base pt-BR) e traduzido nas outras 9 línguas no mesmo commit: `PrdConformanceTest` falha se faltar
  chave, se os marcadores (`%1$s`) não baterem ou se houver texto escrito direto nas telas e notificações. Regras sem Android
  usam `Res.s(R.string.x)` / `Res.p(R.plurals.x, n)` (`domain/I18n.kt`).
- Comentários do código em português, explicando o porquê.
- Dinheiro sempre em **centavos (`Long`)**; datas em `LocalDate`; mês de fatura como `Int` `AAAAMM` (`YearMonth.key()`).
- Nada pode impedir o app de abrir (lembretes e backup ficam em `runCatching`).

## 5. Como trabalhar com o Hanry

- Responder em português do Brasil.
- Explicar de forma **visual, clara e progressiva**, com exemplos, comparações e analogias: sem jargão, passo a passo, sem
  deixar espaço para dúvida.
- Antes de começar algo grande, buscar o máximo de contexto (este arquivo, o código, os testes) para não dar instruções incompletas.
- Ele aprova o que vai para o público. Mostrar o resultado (APK, imagens das telas) antes de publicar.
- Ficar no assunto do pedido.

---

## 6. Comandos

Requisitos: **JDK 21** (o mesmo do F-Droid) e Android SDK com a plataforma 36. Gradle 8.14.3 vem pelo wrapper.

```bash
./gradlew assembleDebug                 # APK de teste (ID .debug, instala ao lado do oficial)
./gradlew assembleRelease               # APK de lançamento (assinado se existir keystore/keystore.properties)
./gradlew testDebugUnitTest             # todos os testes (regras, banco, backup, importação, telas)
./gradlew testDebugUnitTest --tests '*StatementImportTest'     # um conjunto só
./gradlew testDebugUnitTest --tests '*StoreScreenshotsTest' --tests '*StoreAssetsTest' -PstoreAssets=true   # imagens da loja e dos READMEs, nas 10 línguas
./gradlew testDebugUnitTest --tests '*TourTest' -PtourGif=true   # quadros das animações do passeio (app/screenshots/passeio_gif/), para montar GIFs
app/src/test/cpp/build-host.sh && ./gradlew testDebugUnitTest --tests '*WhisperHostTest' -PwhisperHost=true   # a ponte do Whisper com o modelo de verdade, no computador
```

- Os testes de tela salvam imagens em `app/screenshots/` (fora do git). É assim que se confere o visual sem celular.
- Saída do APK: `app/build/outputs/apk/release/app-release.apk` → renomear para `Cryo-<versão>.apk`.

## 7. Arquitetura

Um único módulo (`:app`), uma única Activity, tudo em Compose.

```
app/src/main/java/io/github/h3yk0/cryo/
├── CryoApp.kt          Application: guarda o AppContainer de verdade e o de teste; troca entre eles (modo de teste)
├── MainActivity.kt     Tema, bloqueio (camada por cima do app), apresentação inicial ou CryoRoot
├── data/               Room (db/), Repository.kt (FinanceRepository + SettingsRepository), Backup.kt (JSON e CSV),
│                       AutoBackup.kt (backup automático), DefaultData.kt (categorias, as 15 sugeridas, paleta),
│                       SampleData.kt (dados de exemplo), Dev.kt (modo desenvolvedor), LocaleSettings.kt (língua e moeda),
│                       Vault.kt (cofre: Keystore, HMAC, AES), BackupCrypto.kt (backup com senha), EngineStore.kt,
│                       WidgetPrefs.kt (1.7, a escolha de cada widget), AppIcons.kt (1.8, o ícone por cor e de época),
│                       FestiveStore.kt (1.8, o sorteio e o dia das animações das festas),
│                       PrefsWatch.kt (1.9, a fonte única de cada arquivo de ajustes fora do banco),
│                       BackupRecovery.kt (2.0, a cópia do backup da nuvem guardada no celular enquanto ele é substituído)
├── domain/             Regras sem Android: Ledger.kt (saldos, faturas, contas fixas, orçamentos), Analytics.kt (previsão,
│                       calendário, fluxo), Debts.kt (dívidas), PhraseParser.kt + PhraseLang.kt (registro por frase e as
│                       palavras de cada língua), Format.kt (valores e datas), I18n.kt (língua, moeda, Res),
│                       (1.7) LockRules.kt (quando o bloqueio volta), Layouts.kt (a arrumação das telas),
│                       WidgetContent.kt (o que o widget mostra), (1.8) Festivities.kt (as datas festivas e quando
│                       o Papai Noel e os fogos aparecem), (1.9) CashWallet.kt (a carteira de dinheiro, nunca negativa),
│                       PurchaseSim.kt (a simulação de compras, só na memória), (2.0) Calculator.kt (a conta
│                       da calculadora do campo de valor), EmojiIcon.kt (o emoji como ícone da categoria),
│                       CategorySuggestions.kt (as categorias sugeridas: quais faltam e onde entram),
│                       LessonDemoData.kt (os dados das demonstrações do "Aprender o Cryo"), SampleScale.kt
│                       (a escala de cada moeda nos exemplos),
│                       BudgetMove.kt (o "Remanejar" do painel do mês: para onde, de onde e quanto),
│                       Debts.kt também com o "Me devem" (DebtMath.payType/moreType pelo lado da dívida),
│                       engine/ (o motor financeiro: Engine.kt junta tudo; Stats, Recurrences, Outlook, Projection,
│                       Signals, Health, Wealth, CategoryModel, TxKey),
│                       predict/ (1.5, o previsor: Series, Models, Season, Ensemble, Forecaster, CategoryForecast,
│                       InvestForecast)
├── importer/           Leitura de extratos e conferência (veja docs/IMPORTACAO.md)
├── voice/            Voz no aparelho (1.5): WhisperNative (JNI), WhisperEngine, Listener (WhisperListener e o medidor de
│                       volume/sílabas), SystemListener (plano B), AudioInput/MicInput, VoiceSettings e VoicePrompt
├── notify/             Avisos (1.5): AlertPlanner (regras), Alerts (canais e notificação), AlertWork (manhã, noite, botões),
│                       AlertState, Shopping (modo compras ao vivo), Sounds; Reminders (contas e dívidas); backup automático
└── ui/                 Nav.kt (rotas, barra de abas, transições), components/ (peças reutilizáveis; Motion.kt = movimento,
                        Depth.kt = profundidade e vibração; 1.7: TabSwipe.kt = arrastar entre as abas, Arrange.kt =
                        organizar a tela), screens/ (telas; Tour.kt = passeio), tx/ (lançamento),
                        theme/ (Theme.kt: cores, CryoTheme.colors, CryoTheme.depth; 1.8: Seed.kt = o esquema a partir de uma
                        cor, ArtColors.kt = as ilustrações e as cores das festas), widget/ (1.7: o widget, com o Glance);
                        1.8: components/Festive.kt (os enfeites e as animações das festas); 2.0:
                        components/CalculatorSheet.kt (a calculadora do campo de valor) e
                        components/CategoryIcons.kt (os ícones das categorias, a folha "Escolher o ícone" e o emoji)
                        e screens/ReceivableScreens.kt (o "Me devem": a lista, a tela de cada pessoa e o cadastro)
                        e learn/ (o "Aprender o Cryo" animado: DemoKit.kt = as peças, DemoPlayer.kt = o tocador,
                        Scenes.kt = as cenas, DemosStart.kt, DemosOrganize.kt, DemosBudgets.kt e DemosPlan.kt = os roteiros, LessonDemoScreen.kt = a tela)
```

Código nativo (1.5): `app/src/main/cpp/` = `CMakeLists.txt` (opções da compilação reproduzível), `cryo_whisper.cpp` (a ponte
JNI), `cryo_whisper_stub.cpp` (32 bits e x86) e `whisper/` (cópia do whisper.cpp v1.9.5; única mudança: o commit do ggml vem
do Cryo, não do git). O modelo fica em `app/src/main/assets/whisper/ggml-base-q5_1.bin` (SHA-256 `422f1ae4…8898`).

**Como os dados andam**
1. `AppContainer` (em `CryoApp.kt`) cria o banco Room, o `FinanceRepository`, os ajustes (DataStore), o backup e o modo desenvolvedor.
   As telas pegam o container por `LocalContainer.current`.
2. `FinanceRepository.snapshot` é um `StateFlow<Snapshot?>` com **todos** os dados (combina os fluxos do Room).
3. `rememberLedger()` transforma o `Snapshot` num `Ledger` (recalculado quando os dados mudam ou o dia vira). Todas as contas
   (saldo, fatura, previsão, dívidas) saem do `Ledger`, nunca de consultas soltas.
4. Para gravar: métodos do repositório, chamados em `c.launch { }` (escopo do app, sobrevive à troca de tela).
5. Mensagens rápidas: `c.message("texto", "Desfazer") { ... }` mostra a snackbar.
6. **Motor**: `rememberEngine()` devolve o `EngineReport` (calculado fora da linha principal por `c.engine`, um `EngineRunner`
   com cache do último resultado; enquanto calcula, a tela mostra o anterior). O motor usa um `Ledger` próprio (os mapas de
   cache do `Ledger` não são feitos para duas threads). Nas imagens de teste, `EngineRunner.inline = true` faz rodar na hora.
   As frases do motor vêm prontas, na língua e na moeda da hora: o cache só vale com a mesma `AppLocale.signature` (ERR-074),
   e cada frase com valor traz a versão escondida (`RankedInsight.hidden`, para "Esconder valores", ERR-077).
7. **Ajustes fora do banco** (SharedPreferences: avisos, voz, orçamento pela renda, central, guia...): cada arquivo expõe
   `version = PrefsWatch.changes(prefs)`; a tela faz `val v by x.version.collectAsState()` e lê o valor em
   `remember(v) { ... }`. Nunca guardar uma cópia do valor na abertura da tela, nem um contador por cópia do arquivo
   (RNF-EST-02, ERR-073); apagar tudo é `PrefsWatch.clearAll` (o `clear()` só avisa do Android 11 em diante). Um arquivo
   novo sem `PrefsWatch` faz o `PrdConformanceTest` falhar, a menos que entre na lista de exceções explicadas.

**Pontos importantes**
- `CryoApp.real` = dados de verdade (lembretes e backup **sempre** usam este). `CryoApp.container` = o que as telas mostram
  (o de teste quando o modo de teste está ligado). Trocar = `switchData()` + recriar a Activity (`switchTestMode()` em `DevScreens.kt`).
- O bloqueio (`lockSettings`) vem sempre dos ajustes de verdade. `CryoApp.unlocked` vale por processo; volta a bloquear depois
  de 60 s em segundo plano ou quando o Android mata o processo. Bloqueado, o conteúdo **não é composto** (fica num
  `SaveableStateHolder` em `MainActivity`): diálogos, menus e folhas são janelas próprias e ficariam por cima de qualquer camada.
- Um aviso de conta ou dívida (dados de verdade) tocado com o modo de teste ligado sai do modo de teste antes de abrir a tela.
- Navegação: rotas em `ui/Nav.kt` (`Routes`), `LocalNav` com `go()`, `back()`, `tab()`, `open()`.
- Abas (1.4): Início, Extrato, Planejar (Orçamentos / Contas fixas / Metas e, desde a 1.9, Investimentos / Dívidas: `plan?tab=0` a `4`), Análises. A Carteira abre pelo Início; Ajustes pela
  engrenagem do Início.
- Língua e moeda: `LocaleSettings` (SharedPreferences `cryo_locale`) guarda a escolha; `CryoApp`/`MainActivity` embrulham o
  contexto (`wrap`) e `install` define `AppLocale` (locale, moeda) e o `Res` das regras. Valores sempre em centavos, inclusive
  em iene e won (múltiplos de 100). Trocar a língua recria a Activity.

## 8. Banco de dados e formatos

**Room** (`cryo.db`, versão 7; teste: `cryo-teste.db`). O orçamento **Geral** (1.6, RF-ORC-10, DAD-17) é a linha de `budgets`
com `categoryId = 0` (`GeneralBudget.ID`): nenhuma categoria tem esse número, e toda conta por categoria já o ignora. Tabelas: `accounts`, `cards`, `categories`, `transactions`,
`investments`, `investment_yields`, `goals`, `bills`, `budgets`, `debts`, `debt_adjustments` e (1.5) `budget_adjustments`
(remanejar só no mês; `moveGroup` liga as duas pontas) e `no_spend_days`. O ícone da categoria (`categories.icon`, DAD-19,
2.0) é a chave de um ícone do Cryo ou "emoji:" e um emoji (sem migração); a categoria das dívidas é achada pelo ícone
`debt` e a de "Outros" pelo `more`.
Migrações automáticas: 1→2 (dívidas, com `Migration1To2`), 2→3 (`transactions.importKey` + índice), 3→4 (tabelas novas e
`goals.art`, preenchido a partir do emoji por `Migration3To4`) e 4→5 (`bills.every`, `installments`, `cashAmount`, `endYm`,
todas com valor padrão: quem vem da 1.4 continua com a conta mensal de sempre) e 5→6 (1.6: `bill_skips`, os meses pulados das
contas fixas, chave `billId` + `ym`; vai no backup como `billSkips`) e 6→7 (2.0, DAD-18: `debts.side`, o lado da dívida,
com o padrão "I_OWE": tudo o que existia continua em "Eu devo"; `OWED_TO_ME` é o "Me devem"; e `debt_adjustments.createdAt`,
a hora do ajuste, com 0 nos de antes: no mesmo dia, os juros de "Me devem" seguem a ordem em que as coisas foram anotadas,
ERR-098). Schemas em `app/schemas/`.

**Tipos de movimentação** (`TxType`): `EXPENSE`, `INCOME` (no cartão = estorno), `TRANSFER` (conta → conta),
`CARD_PAYMENT` (conta → cartão, com `invoiceYm`), `INVEST_IN`/`INVEST_OUT`, `GOAL_IN`/`GOAL_OUT` (caixinhas),
`DEBT_IN` (dinheiro emprestado que entrou: não conta como receita) e (2.0, "Me devem") `LEND_OUT` (o que a pessoa emprestou:
saiu da conta, não é gasto) e `LEND_IN` (o que voltou de quem devia: não é renda), os dois com o `debtId` de quem deve.

**Cartão**: cada compra guarda `invoiceYm` (fatura em que cai). Compra no dia do fechamento ou depois vai para a fatura seguinte
(`CardMath.invoiceFor`). Parcelado = uma movimentação por parcela, ligadas por `installmentGroup`.

**Backup** (`data/Backup.kt`): JSON `{"app":"Cryo","version":3,"exportedAt":…, accounts, cards, categories, transactions, investments,
yields, goals, bills, budgets, debts, debtAdjustments}` (e, desde a 1.7, `"layout"`, a arrumação das telas, opcional: os
backups antigos abrem sem ela e as versões antigas a ignoram). Desde a 2.0 (versão 3), cada dívida leva `"side"` (sem
ele, "Eu devo"), cada ajuste de dívida leva `"createdAt"` (sem ele, 0) e as movimentações podem ser
`LEND_OUT`/`LEND_IN`. Backups da 1.0 (versão 1) continuam abrindo. Cópia feita no modo de
teste leva `"testMode": true` e se chama `cryo-teste-backup-<data>.json`: não pode ser restaurada por cima dos dados de verdade.
Exportação para planilha: CSV com `;`.

**Backup automático** (`data/AutoBackup.kt`): pasta do celular (substituir sempre `cryo-backup.json` ou guardar cópias
`cryo-backup-AAAA-MM-DD-HHMMSS.json`, mantendo 5/10/30/todas) e/ou um arquivo na nuvem. Frequência diária, semanal ou mensal.
Proteções: só substitui ou apaga arquivos que este celular gravou, com a prova pelo conteúdo (ERR-104 e ERR-106: as cópias
antigas só saem com a impressão digital de quando foram gravadas); se outro aparelho mexeu no arquivo ou se muitas movimentações
sumirem de repente, pausa e avisa; se nada mudou, não grava cópia igual. Substituir nunca deixa o lugar sem uma cópia
inteira (ERR-090 e ERR-097): na pasta, o novo vai primeiro ao lado e é lido de volta; na nuvem, a cópia do que está lá
fica antes no celular (`BackupRecovery`, em `noBackupFilesDir/backup-recovery/`) até o novo ser lido de volta inteiro.

**Ajustes** (1.8: a cor do tema `theme_color`/`theme_custom`, `app_animations`, `icon_follows_theme` e as quatro chaves
`festive_*`; 1.9: `bar_button`, o botão do meio da barra; SharedPreferences `cryo_icons` e `cryo_festive`): DataStore `settings` (tema, cores do papel de parede, bloqueio, esconder valores, nome, lembretes, conta principal,
apresentação vista; desde a 1.7, a vista do fluxo do dinheiro `flowView`, o tempo do bloqueio `lock_after`, o modo privacidade
`privacy` e a arrumação de cada tela `layout_<tela>`); `settings_test` no modo de teste; `auto_backup`; SharedPreferences
`cryo_dev` (modo desenvolvedor) e (1.7) `cryo_widgets` (a escolha de cada widget, `w<id>`; sai quando o widget é tirado).

**Importação**: cada movimentação importada guarda `importKey` = `a<conta>|<formato>.id:<FITID>` ou `c<cartão>|<formato>.h:<hash>`
(ex.: `a3|ofx.id:123`, `c7|csv.h:9f3a…`; + `#n` para linhas repetidas). Detalhes em `docs/IMPORTACAO.md`.

## 9. Funcionalidades (onde estão)

| Área | Arquivos principais |
|---|---|
| Início (saldo, patrimônio, resumo do mês, alertas, previsão) | `ui/screens/HomeScreen.kt` |
| Registro rápido por frase/voz | `ui/tx/QuickEntry.kt`, `domain/PhraseParser.kt`; voz (1.5): `ui/tx/VoiceSheet.kt`, `voice/`, `domain/Spoken.kt`, `src/main/cpp/` |
| Lançamento completo | `ui/tx/TxEditorScreen.kt`, `ui/tx/TxForm.kt` |
| Extrato (movimentações) | `ui/screens/TransactionsScreen.kt` |
| Planejar: orçamentos, contas fixas, metas e, desde a 1.9, investimentos e dívidas (a fileira das cinco partes, `PlanParts`) | `ui/screens/PlanScreens.kt` (`InvestmentsPart` em `WalletScreens.kt`, `DebtsPart` em `DebtScreens.kt`) |
| Carteira: patrimônio, contas, cartões e arquivados (os investimentos e as dívidas foram para Planejar na 1.9) | `ui/screens/WalletScreens.kt` |
| Simular compras (1.9): se cabe no fim do mês, sem guardar nada; o atalho "Simular" do Início e o bloco de Planejar › Orçamentos | `domain/PurchaseSim.kt`, `MonthEnds.at` em `domain/predict/MonthEnd.kt`, `ui/screens/SimulateScreen.kt` |
| Calculadora no campo de valor (2.0): o botão no canto de todo campo de dinheiro, a folha com a conta e o "Usar R$ X" | `domain/Calculator.kt`, `ui/components/CalculatorSheet.kt`, o botão no `AmountField` (`ui/components/Inputs.kt`) |
| Ícones das categorias (2.0): a folha "Escolher o ícone", o emoji como ícone e as "Categorias sugeridas" de Ajustes › Categorias | `ui/components/CategoryIcons.kt`, `domain/EmojiIcon.kt`, `domain/CategorySuggestions.kt`, `DefaultData.suggestions` (`data/DefaultData.kt`), `CategoriesScreen` e `CategoryEditorScreen` em `SettingsScreens.kt` |
| Análises: previsão, calendário de calor, fluxo | `ui/screens/InsightsScreen.kt`, `ui/components/Charts.kt`, `domain/Analytics.kt` |
| Dívidas (desde a 1.9, a parte Dívidas de Planejar: `DebtsPart`) | `ui/screens/DebtScreens.kt`, `domain/Debts.kt` |
| "Me devem" (2.0): "Eu devo \| Me devem" em Planejar › Dívidas, quem te deve, "Recebi", "A receber" no Patrimônio, "Emprestei" no formulário | `ui/screens/ReceivableScreens.kt`, `DebtsPart` em `DebtScreens.kt`, `Ledger.receivableOverview`, `createReceivable`/`receiveBack`/`lendMore` em `data/Repository.kt`, `LendSection` em `ui/tx/TxForm.kt` |
| "Aprender o Cryo" animado (2.0, LA5): a demonstração de cada lição, o tocador e o cartão da dica com três botões | `ui/learn/` (`DemoPlayer.kt`, `DemoKit.kt`, `Scenes.kt`, `DemosStart.kt`, `DemosOrganize.kt`, `DemosBudgets.kt`, `DemosPlan.kt`, `LessonDemoScreen.kt`), `domain/LessonDemoData.kt`, `GuideTipCard` e `showLesson` em `ui/components/Guide.kt`, `LearnScreen.kt` |
| Ajustes, categorias | `ui/screens/SettingsScreens.kt` |
| Backup automático | `ui/screens/BackupScreens.kt`, `data/AutoBackup.kt`, `data/BackupRecovery.kt` (2.0), `notify/AutoBackupWork.kt` |
| Importar extrato | `ui/screens/ImportScreen.kt`, `ui/screens/ImportModel.kt`, `importer/`; a transferência para outra conta da pessoa (1.9): `importer/OwnTransfer.kt` |
| A nota no lançamento (1.9) | `NoteField` em `ui/tx/TxForm.kt` (o "Adicionar nota" da folha), `NoteIcon` e `noteStart` no `TxRow` (`ui/components/Common.kt`) |
| Botão do meio da barra: Voz ou Escrever (1.9) | `VoiceTabBar(writes)` em `ui/Nav.kt`, `AppSettings.barButton` (`data/Repository.kt`), Aparência em `SettingsScreens.kt` |
| Modo desenvolvedor / modo de teste | `ui/screens/DevScreens.kt`, `data/Dev.kt`, `data/SampleData.kt`, `CryoApp.kt` |
| Apresentação inicial, tela de bloqueio | `ui/screens/Onboarding.kt` |
| Passeio "Como usar o Cryo" | `ui/screens/Tour.kt` (primeiro uso e rota `tour` pelos Ajustes) |
| Movimento (transições, contagem, aparecer) | `ui/components/Motion.kt`, `ui/Nav.kt` |
| Profundidade (cartões, volume, sombras, vibração) | `ui/components/Depth.kt`, `ui/theme/Theme.kt` (`CryoDepth`) |
| Ícone do app e marca | `res/drawable/ic_launcher_*.xml`, `ic_notification.xml`, `ic_cryo_badge.xml`, `ic_cryo_mark.xml` |
| Lembretes e avisos (1.5) | `notify/` (`AlertPlanner.kt`, `Alerts.kt`, `AlertWork.kt`, `Shopping.kt`, `Sounds.kt`), `ui/screens/AlertScreens.kt` |
| Momentos, ilustrações | `ui/components/Moments.kt`, `ui/components/Art.kt` |
| Painel do mês (orçamento) | `ui/screens/BudgetMonthScreen.kt`, `domain/BudgetMove.kt` (o "Remanejar") |
| Motor financeiro (previsão com faixa, recorrências, próximos meses, saúde, dívidas, rendimento) | `domain/engine/`, `ui/screens/EngineScreens.kt`, cartões em `InsightsScreen.kt` |
| Contas fixas: ritmo, parcelas, juros, prazo e modelos (1.5) | `domain/Ledger.kt` (`BillCycle`), `data/BillTemplates.kt`, `ui/screens/PlanScreens.kt` (`BillCycleFields`) |
| Importações feitas, apagar uma inteira (1.5) | `domain/ImportBatches.kt`, `ui/screens/ImportsScreen.kt` |
| Contas fixas × extrato (1.5) | `domain/BillMatch.kt`, `importer/ImportPlan.kt` (`withBills`), `ui/screens/PlanScreens.kt` (`BillSuggestionsSheet`) |
| Perfil (1.5) | `ui/components/Avatar.kt`, `ui/screens/ProfileScreens.kt` |
| Guia "Aprender o Cryo" (1.5) | `domain/Guide.kt`, `data/GuideStore.kt`, `ui/components/Guide.kt`, `ui/screens/LearnScreen.kt` |
| Proteção dos dados (cofre, HMAC, backup com senha) | `data/Vault.kt`, `data/BackupCrypto.kt`, `data/EngineStore.kt`, `ui/screens/SecurityUi.kt` |
| Modelo de voz baixado pela pessoa (1.6) | `voice/WhisperModels.kt`, `voice/WhisperModelStore.kt`, `ui/screens/VoiceModelUi.kt`, `docs/VOZ-MODELOS.md` |
| Fim do mês que fecha, orçamento no fim do mês (1.6) | `domain/predict/MonthEnd.kt`, `domain/predict/BudgetPlan.kt`, `ForecastCard` em `InsightsScreen.kt` |
| Orçamento pela renda e com as contas fixas (1.6) | `domain/IncomePlan.kt`, `domain/BudgetBills.kt`, `data/IncomePlanStore.kt`, `data/BudgetBillStore.kt`, `ui/screens/BudgetIncomeScreen.kt` |
| Extrato da conta, filtro por conta, previstas e pular o mês (1.6) | `domain/AccountStatement.kt`, `AccountDetailScreen` em `WalletScreens.kt`, `TransactionsScreen.kt`, `Ledger.billStatuses` |
| "Como vou fechar o ano?" e previsão de metas (1.6) | `domain/engine/YearOutlook.kt`, `domain/engine/GoalForecast.kt`, `YearChart` em `Charts.kt`, cartões em `EngineScreens.kt` |
| Saúde no Início, folhas (1.6) | `ui/components/HealthRing.kt`, `ui/components/Sheet.kt` (`CryoSheet`) |
| Central de avisos e o sino (1.6, LA9) | `domain/Inbox.kt`, `data/InboxStore.kt`, `ui/screens/InboxScreen.kt`, `HomeHeader(bell)` em `ui/components/Sections.kt` |
| Blocos, resumo com setinha, tons por prioridade (1.6, LA10) | `ui/components/Tiles.kt`, `CryoTheme.tones` em `ui/theme/Theme.kt` |
| Orçamento Geral (1.6, LA12) | `domain/GeneralBudget.kt`, `GeneralBudgetCard`/`GeneralBudgetSheet` em `ui/screens/PlanScreens.kt` |
| Ajustes › Voz (1.6, LA13) | `VoiceSettingsScreen` em `ui/screens/VoiceModelUi.kt`, `voiceSummary` em `SettingsScreens.kt` |
| Fluxo do dinheiro: caixa, Barras e Funil, toque (1.7) | `FlowBox`, `FlowBars`, `openFlowNode` em `InsightsScreen.kt`; `FlowFunnel` em `Charts.kt`; `FlowNode.categoryId` em `domain/Analytics.kt` |
| Calendário de calor na temperatura (1.7) | `heatLevels`, `weekInitials`, `HeatmapCalendar` em `Charts.kt`; `CryoTheme.heat` em `ui/theme/Theme.kt` |
| Bloqueio por tempo e modo privacidade (1.7) | `domain/LockRules.kt`, `MainActivity.kt` (`onStop`/`onStart`, `applyPrivacy`, `markOwnLaunch`), "Bloquear de novo" em `SettingsScreens.kt` |
| Arrastar entre as abas (1.7) | `ui/components/TabSwipe.kt`, `Box` do `NavHost` em `ui/Nav.kt`, `TabSwipeInner` em `PlanScreens.kt` |
| Organizar esta tela (1.7) | `domain/Layouts.kt`, `ui/components/Arrange.kt`, os `Block` de `HomeScreen.kt`, `InsightsScreen.kt`, `PlanScreens.kt` e `WalletScreens.kt` |
| Widget (1.7; estilo Samsung na 1.8) | `domain/WidgetContent.kt`, `data/WidgetPrefs.kt`, `ui/widget/CryoWidget.kt` (`WidgetLook`, `widgetShape`), `ui/widget/WidgetConfigActivity.kt`, `res/xml/cryo_widget_info.xml` |
| Cor do tema e "Animações do app" (1.8) | `ui/theme/Seed.kt`, `ui/theme/Theme.kt` (`CryoThemeFor`, `themeColors`), `ui/screens/ThemeScreens.kt`, `Motion.enabled`/`motion()` em `ui/components/Motion.kt` |
| Ícones por cor e de época (1.8) | `data/AppIcons.kt`, os `activity-alias` no manifesto, `tools/icones/make_icons.py`, `CryoBadge` em `ui/components/Depth.kt` |
| Datas festivas (1.8) | `domain/Festivities.kt`, `data/FestiveStore.kt`, `ui/components/Festive.kt`, `ui/screens/FestiveScreens.kt`, `som_fes_*` em `notify/Sounds.kt` |
| Pizza no fluxo, cartão dentro da conta, gráfico do ano travado (1.8) | `FlowBox`/`PieView` em `InsightsScreen.kt`; `AccountDetailScreen`/`CardEditorScreen(presetAccount)` em `WalletScreens.kt`; `YearChart(locked)` e `WigglingFinger` |

## 10. Testes

Robolectric 4.16.1 (JVM, sem celular) + Roborazzi (imagens das telas). Cerca de 1.600 testes:

| Arquivo | O que cobre |
|---|---|
| `LedgerTest`, `DebtsTest`, `PhraseParserTest` | Regras de dinheiro, faturas, previsão, dívidas, frases (JVM puro, com `JvmStrings`) |
| `PhraseLanguagesTest`, `I18nTest` | Frases nas 9 outras línguas; valores, moedas e datas de cada língua; troca de língua e moeda; nas moedas árabes, a marca de direção junto do espaço que não quebra, e nas outras línguas o valor igual ao do Java (ERR-115) |
| `RepositoryTest`, `MigrationTest` | Banco de dados e migrações (1→3 sem perder nada) |
| `AutoBackupTest`, `BackupFlowTest` | Backup automático (regras e fluxo de tela com um provedor de arquivos falso, `TestDocsProvider`) |
| `StatementImportTest`, `ImportFlowTest` | Leitores de extrato, conferência, importação de ponta a ponta |
| `ImportCountriesTest` | Extratos inventados de outros países (EUA, Reino Unido, Alemanha, França, Japão, Coreia, China, Índia) |
| `PrdConformanceTest` | Regras do PRD conferidas sozinhas (PRC-09): licença, permissões, cores fixas, catálogo de telas, IDs, schema, changelogs, 10 línguas completas, nenhum texto no código, loja nas 10 línguas |
| `DevModeFlowTest`, `AppFlowTest`, `DebtFlowTest` | App de verdade (Activity): modo de teste, bloqueio, primeiro uso |
| `ScreensTest`, `LanguageScreensTest` | Imagens das telas; Início, Análises, apresentação e passeio em cada língua (`app/screenshots/linguas/`) |
| `TourTest`, `TourPhrasesTest` | Passeio: 5 páginas com imagens, Ajustes › Como usar, frases do passeio entendidas nas 10 línguas, quadros para GIF |
| `MotionTest` | Saldo que conta até o valor exato; "Remover animações" mostra o final |
| `StoreScreenshotsTest`, `StoreAssetsTest` | Imagens da loja e dos READMEs nas 10 línguas; ícone e banner (só com `-PstoreAssets=true`) |
| `EngineTest` | Motor: um teste por requisito RF-MOT, inclusive o **teste contra o passado** (backtest) da previsão; dados de `EngineFixtures` (`Personas`) |
| `SpokenTest`, `VoiceListenerTest`, `VoiceFlowTest` | Voz (1.5): português falado; a escuta com microfone e Whisper falsos (início, fim, cancelar, nada ouvido); a tela de eco (imagens 58–62) |
| `WhisperHostTest` | A ponte JNI e o modelo de verdade, compilados para o computador (só com `-PwhisperHost=true`, depois de `app/src/test/cpp/build-host.sh`) |
| `AlertPlannerTest`, `AlertActionsTest` | Avisos (1.5): cada regra com dados inventados (um por dia, dois horários, pessoa nova, tipo desligado, dispensado 3 vezes, ritmo, lembrete e sequência, resumo de domingo), exemplos, botões da notificação, desbloqueio, tela de bloqueio, figurinha no `MessagingStyle`, sons no silencioso |
| `MomentsTest`, `BudgetMonthTest`, `BudgetMoveTest`, `Screens17Test` | Momentos depois de salvar e o modo compras; remanejar só no mês e backup; as escolhas que a folha "Remanejar" traz marcadas (para onde, de onde e quanto; JVM puro); imagens 71–81 (painel, avisos, momentos, compras, botão de voz, fonte em 200%); com os valores escondidos, o painel do mês com um remanejamento e um ajuste, a folha "Remanejar" e a da categoria sem nenhum valor (ERR-119) |
| `ForecastTest`, `ForecastLabTest`, `Audit18Test`, `Audit18DataTest`, `KnownIssuesTest`, `Screens18Test` | Etapa 4: o previsor contra o primeiro motor em mundos inventados (`ForecastWorld`), a faixa de 80%, a época do ano, categorias e investimentos; o laboratório completo (só com `-PforecastLab=true`); as correções da auditoria; a biblioteca de erros (`docs/ERROS.md`) inteira e com as guardas ligadas; imagens 82–85 (previsão conferida, orçamentos, investimento, carteira) |
| `BillCycleTest` | Contas fixas não mensais: ritmo, parcelas, juros, prazo, os modelos de cada língua e o `Ledger` seguindo o ciclo (JVM puro) |
| `BillMatchTest`, `BillFlowTest`, `ProfileTest`, `GuidePlannerTest`, `GuideFlowTest`, `CardFixTest`, `Screens19Test` | Etapa 5: o casador de contas fixas e a previsão sem dobro; importar, ligar, desligar, juntar e criar a conta fixa depois; o perfil (imagens 86–88); as regras do guia com datas inventadas e as telas dele (89–91); estorno, fatura mantida ao editar, escolha da fatura e ajustar total (92–94) |
| `MonthEndTest`, `IncomePlanTest`, `BudgetBillsTest`, `WhisperModelStoreTest`, `SourceTreeTest` | 1.6: o fim do mês (com os orçamentos), o orçamento pela renda e com as contas fixas, o modelo de voz baixado, nenhum binário no repositório |
| `AccountStatementTest`, `StatementTest`, `EntryDefaultsTest`, `BillSkipTest`, `YearOutlookTest`, `GoalForecastTest`, `Screens16Test` | 1.6 (lotes LA): extrato da conta, filtro por conta, último dia e fatura da tela, pular o mês (com o backup), o ano, as metas (com a mesma conta dos meses e o mesmo valor por mês da folha da meta, ERR-121) e as imagens 106–114 |
| `InboxTest`, `GeneralBudgetTest`, `MonthEndTest`, `ScreensVisualTest` | Reforma visual da 1.6 (LA9–LA13): a central (grupos, ordem, o sino, o destaque, nada repetido, o "visto" só em HMAC), o Geral (o gasto que conta, a sugestão, o dividido, nunca vira categoria), o fim do mês real (a soma das linhas, nada estimado) e as imagens 115–125 |
| `DatePickerHeadlineTest` | 2.0 (ERR-120, RF-LAN-06, ACS-06): o calendário do app (o `DatePickerDialogField` de verdade) com a data escolhida inteira no título, numa linha só, nas 14 línguas e com a fonte no dobro, em 30 de setembro de 2027 (a linha leva o texto inteiro e cabe na caixa; imagens 203, 203b em árabe e 203c com a fonte no dobro) |
| `BudgetTileTest` | 2.0 (ERR-118, RF-ORC-11): o bloco do orçamento ao lado de outro (393 dp), nas 14 línguas, com e sem os valores escondidos: como fecha o mês e a chance de passar inteiros, cada linha cabendo, nenhuma com reticências e a chance numa linha própria (imagens 119b e 119c) |
| `ArchivedAccountTest` | 2.0 (ERR-111, RF-CON-06): a conta arquivada nunca é escolhida sozinha: "Pagar fatura" com a conta do cartão arquivada, o "Paguei" das Previstas, "Pagar parcela" com a conta da dívida e a principal arquivadas, os cadastros da conta fixa e do cartão; a regra pura `activeAccount`/`payingAccount` |
| `CrashSmokeTest`, `HeatLevelsTest`, `InsightsFlowTest` | 1.7: todas as telas em seis situações difíceis (RNF-EST-01), e com os valores escondidos nenhum valor fora dos campos de digitar (ERR-110); os seis níveis do calendário e as iniciais da semana (JVM puro); a saúde no topo, Barras e Funil com a escolha guardada, o toque que abre o Extrato (categoria no mês, "Outras categorias" nas saídas), o funil sem valores escondidos e as imagens 126–132 |
| `LockRulesTest`, `LockFlowTest` | 1.7 (ERR-070): o tempo escolhido manda na volta, a folga do que o Cryo abriu, a janela protegida (JVM puro); no app de verdade: "Na hora" a cada volta, 1 minuto, girar a tela, voltar do seletor de arquivos, o modo privacidade, o Android antigo e a imagem 133 |
| `TabSwipeTest`, `ArrangeTest` | 1.7: arrastar troca de aba, a borda livre, rolar não troca, as partes de Planejar, o gráfico do ano, árabe; a arrumação (blocos novos no lugar de sempre, nunca tudo escondido, o texto guardado, a folha, o Início, o backup) e a imagem 134 |
| `ThemeSeedTest`, `ThemeScreensTest` (com `ThemeAppFlowTest`) | 1.8: o contraste em mil cores, o Gelo de sempre, quem nunca escolheu; a tela da cor (140–141), o app inteiro e o bloqueio na cor (142), o ícone ao sair, "Animações do app" |
| `AppIconsTest`, `FestivitiesTest`, `FestiveFlowTest` | 1.8: os 12 atalhos e só um ligado, o ícone que acompanha a cor e o de época, os 12 selos (143); as datas e o sorteio (JVM puro); o Natal e o Réveillon no Início, as chaves, nada pega o toque, a tela das festas (144–148) |
| `YearChartLockTest`, `AccountCardTest`, `Settings18Test` | 1.8: o gráfico do ano travado (ERR-072); o cartão novo já com a conta; o Apoiar o Cryo e o modo privacidade sem bloqueio |
| `WidgetTest`, `WidgetFlowTest` | 1.7: a escolha guardada, os mesmos números do app, só o que foi escolhido, os tamanhos e o Android 11 desenhados de verdade (imagens 135–137c, pelo `GlanceRemoteViews`), a tela de editar (138); "Lançar" abre o campo de escrever, passa pelo bloqueio e sai do modo de teste |
| `CashWalletTest`, `CashWalletFlowTest` | 1.9 (LA14, ERR-081): a carteira de dinheiro nunca negativa (o exemplo do PRD, entrou e saiu o mesmo valor, as entradas do dia antes, a ordem da lista, o acerto antigo no saldo inicial, o agendado), mil carteiras sorteadas e o corrigir que chega ao valor pedido (JVM puro); o extrato com a marca do que faltou e Editar conta (pelo saldo inicial ou com o "Ajuste do saldo" avisado) |
| `ChangeNowTest`, `LocaleFollowTest` | 1.9 (LA13 e LA1, ERR-073 a ERR-079): a mudança na hora sem navegar (o horário do lembrete, a central com os valores escondidos, o motor na língua nova, os sons ao ligar a chave, o aviso de permissão ao voltar); as 14 línguas pela folha no app de verdade (com o widget refeito na língua nova, com o bloqueio "Na hora" e no modo de teste), a língua do celular com o app aberto e a página de idioma do Android 13+ |
| `OwnTransferTest`, `OwnTransferFlowTest` | 1.9 (LA15, RF-IMP-27): os documentos do extrato, cada sinal (o documento e a descrição confirmados, o nome do Perfil pelo primeiro e pelo último nome, o nome da outra conta), o titular em todas as linhas, o "Não" guardado, só nas linhas comuns do extrato de uma conta, a transferência nos dois sentidos, o outro lado que já estava no Cryo pela data mais perto e as outras línguas e escritas (JVM puro); na tela: a pergunta e o "Sim" com a folha (imagens 149 e 150), só HMAC guardado, a resposta que vale no próximo extrato, o "Não", o extrato da outra conta que mostra "Já está no Cryo" e o lançamento que vira a transferência, com o desfazer |
| `NotesTest` | 1.9 (LA9, RF-LAN-11 e RF-EXT-13): na folha do lançamento rápido, só o "Adicionar nota" até a pessoa tocar, o campo com o cursor, a nota salva sem os espaços das pontas e o rascunho com nota já aberto; no Extrato, o ícone só no lançamento com nota e o começo dela numa linha, a busca pela nota; a nota inteira na tela do lançamento; as imagens 151 e 152 |
| `BarButtonTest` | 1.9 (LA8, RF-ALC-05): o padrão continua a voz (tocar ouve); com o "+", tocar abre o campo de escrever sem ouvir e segurar ouve sem abrir o campo; a escolha em Ajustes › Aparência guardada na hora, com a frase dos dois gestos; a lição da voz com o texto do segurar; as imagens 153 e 154 |
| `PlanPartsTest` | 1.9 (LA16, RF-PLA-01 e 02): as cinco partes na ordem, cada uma uma aba para o leitor de tela, cabendo lado a lado em 393 dp, quase quadradas e da mesma altura; tocar troca de parte (Investimentos e Dívidas com o que estava na Carteira; a visita às dívidas conta para o guia); em 360 dp e em 320 dp com a fonte em 130% a fileira rola e a escolhida aparece inteira; a Carteira sem investimentos e dívidas, e as linhas do Patrimônio que levam a Planejar com o Voltar de volta; o Início que abre as partes; a arrumação antiga da Carteira preservada; a conta do tamanho das caixinhas; as imagens 155 a 158 |
| `PurchaseSimTest`, `SimulateFlowTest` | 1.9 (LA10, RF-SIM-01 a 04): a compra em movimentações de mentira como o Cryo gravaria (a fatura pela data, as parcelas, o carnê na conta, a marca de "não é conta fixa"), cabe e não cabe pelo mês mais apertado, o mês que ainda não começou só com o que é certo, a saída em parcelas no cartão, orçamentos, faturas e o custo do parcelado, a compra em texto (JVM puro); no app: o atalho do Início e o bloco de Planejar, a resposta na hora sem gravar nada, desligar uma compra, "Lançar" e "Virar conta fixa" com o formulário preenchido (só o "Salvar" grava), a forma de pagar que sobrevive a girar o celular (ERR-087) e as imagens 159 a 161 |
| `ReminderSheetTest` | 1.9 (LA7 e LA12, ERR-085 e ERR-086): a folha do horário do lembrete com o relógio já aberto; a sugestão só mexe no relógio e nada é salvo antes do "Salvar" (na folha, em Ajustes › Avisos e sons e na primeira abertura); a hora e o minuto livres no mostrador; o relógio de 12 ou 24 horas pela língua, nas 14 |
| `BillsFreezeTest` | 2.0 (LA1, ERR-088, RNF-EST-03): abrir Contas fixas com os dados de exemplo sem ir ao cofre na linha principal; o cartão das sugestões quando a conta termina; a pergunta depois de criar uma conta fixa; o que a pessoa resolve na folha sai na hora; "Paguei" pergunta pelo candidato; cada descrição vai ao cofre uma vez só; o código do cofre continua o mesmo; a volta à aba com o cartão no primeiro quadro; nas imagens (o modo "na hora"), o cartão já no primeiro quadro |
| `BellFreezeTest` | 2.0 (LA1 (c), ERR-089, RNF-EST-03): abrir o Início sem ir ao cofre na linha principal; o número do sino por trás; a volta ao Início com o destaque no primeiro quadro; dispensar o destaque sem cofre; a central dá por visto por trás; cada aviso vai ao cofre uma vez só, com o código de sempre; nas imagens, o destaque já no primeiro quadro |
| `CalculatorTest`, `CalculatorFlowTest` | 2.0 (LA2, RF-CAL-01..04): a conta (a ordem, a porcentagem como no celular, o arredondamento no centavo e na unidade do iene e do won, o limite do campo, a divisão por zero, o negativo e o zero, as teclas, a conta que começa com o valor do campo, cada língua e teclas sorteadas que nunca quebram a conta; JVM puro); na tela: "Usar" põe o valor no campo, Voltar não muda nada, o porquê quando não dá, os nomes das teclas, girar o celular, a fonte em 200%, o árabe da esquerda para a direita e a calculadora de dentro de outra folha (imagens 162 a 165) |
| `EmojiIconTest`, `CategoryIconsTest`, `CategoryPickerFlowTest` | 2.0 (LA4, RF-AJU-15 e 16): o emoji guardado no ícone, o último emoji digitado e o filtro B (JVM puro); os 84 ícones em 10 grupos com o nome nas 14 línguas, as 15 sugeridas com as palavras-chave sem repetir no mesmo tipo, a ordem de quem instala, onde a sugerida entra, a que a pessoa já tem não aparece, os ícones novos de necessidade e, no empate de palavra-chave, a sugerida que ganha (opção A; JVM puro); na tela: a folha e o "Salvar", as sugeridas com o + e o desfazer nas duas abas, quem instala agora sem a seção, dois toques que não duplicam, o emoji, o Extrato com o emoji e o backup (imagens 166 a 169) |
| `ReceivablesTest`, `ReceivablesDataTest`, `ReceivablesFlowTest` | 2.0 (LA3, RF-DIV-10..14, DAD-18): o lado da dívida, quanto falta receber, as parcelas divididas sozinhas, o atraso, emprestar e receber fora do "Saiu", do "Entrou" e dos orçamentos, a linha do fim do mês, o fluxo e o patrimônio (JVM puro); no banco: criar com e sem a saída, receber (com os juros do que volta a mais), emprestar mais, cada um com o desfazer, e o backup com o lado; na tela: "Eu devo \| Me devem", o cadastro "Emprestei agora" e "É de antes", "Recebi" com o desfazer, "Emprestei mais" e o perdão, "A receber" no Patrimônio e a saída que vira "Emprestei" (imagens 170 a 174) |
| `LessonDemoTest`, `LessonDemoDataTest` | 2.0 (LA5, RF-GUI-09..13): cada demonstração quadro a quadro (imagens 177 a 197: 177 + a ordem da lição, a letra é o passo), o fim com "Ver de novo" e "Ir para" (198), parado com "Anterior" e "Próximo" (199), em árabe (200) e com a fonte em 200% (201); pausar, voltar um passo e a barrinha; passar por todas, do primeiro ao último instante, sem gravar nada; os dados da pessoa e os de exemplo só quando faltam (na moeda dela); os valores escondidos; as contas fixas também depois do dia do modelo (até o último dia do mês, com o "+" em até 1 s) e sem dados; os orçamentos também no último dia do mês (sem como fecha o mês, com a legenda do resto do mês), sem categoria livre (uma das de sempre) e sem dados (os gastos de exemplo do mês enchem a barra); o painel do mês com a folha "Remanejar" já escolhida, nos dias 1 e no último e sem dados (os orçamentos de exemplo e o gasto que passa do limite num valor quebrado, em toda moeda); a regra pura dos dados de exemplo (cada `Need`, os gastos de exemplo só sem gasto no mês nas categorias livres, na moeda da pessoa). No `GuideFlowTest`, os três botões da dica (imagem 89), "Me mostra como" e a lista que abrem a demonstração e o "Ir para" do fim |
| `AutoBackupTest`, `BillFlowTest`, `OwnTransferTest`, `ImportFlowTest`, `OwnTransferFlowTest`, `EmojiIconTest`, `CategoryPickerFlowTest`, `PurchaseSimTest` (os guardas da auditoria do backup 4 da 2.0) | ERR-090 a ERR-096: o backup único que nunca fica sem cópia inteira (na pasta e na nuvem, com a falha que esvazia o arquivo); a sugestão de conta fixa que mudou e não liga nem junta; a linha desmarcada que não fica com o outro lado da transferência; a importação e o desfazer que gravam tudo ou nada (com uma falha de verdade do banco) e a falha do cofre depois de gravar; só emoji de verdade no campo (e a tabela dos pictogramas igual à do Java 21); a conta fixa da simulação com a parcela de sempre; mudar só a arrumação, que faz o backup automático gravar |
| `AutoBackupTest`, `BackupFlowTest`, `ReceivablesTest`, `ReceivablesDataTest`, `ReceivablesFlowTest`, `MigrationTest`, `PurchaseSimTest`, `SimulateFlowTest` (os guardas da auditoria do backup 6 da 2.0) | ERR-097 a ERR-100: a cópia do backup da nuvem guardada no celular antes de substituir (sem ler ou sem guardar, nada muda; o app fechado no meio; a gravação pela metade sem erro; outro celular; o backup trancado continua trancado; a cópia velha que não volta no lugar da nova), salvar, restaurar e descartar a cópia em Ajustes (imagem 175), o backup inteiro ao lado do arquivo danificado na pasta (176), a arrumação só depois de ler o arquivo novo e o backup de outro celular que fica; os juros de "Me devem" pela folha e pelo formulário, o crédito do extrato, editar, apagar e desfazer, a ordem do mesmo dia e o ajuste com a hora depois da migração; o centavo exato em "Me devem"; o total e a diferença da conta fixa que vem de uma compra, antes do "Salvar" |
| `AutoBackupTest`, `BackupFlowTest`, `PrdConformanceTest` (os guardas da auditoria do backup 7 da 2.0) | ERR-102 a ERR-105: o "Descartar" que espera o backup que usa a cópia e só apaga a cópia que a pessoa viu (uma mais nova, uma usada de novo, uma em uso, a que já saiu), também pela tela; o backup trancado e cortado (ou mexido) que oferece o backup inteiro ao lado, e o de outra senha que oferece o do lado com o aviso e o "Substituir"; a cópia que não volta por cima do backup de outro celular na nuvem (nem depois de decidir substituir), com os próximos backups esperando, e as regras de "backup de outro celular"; os caminhos de menu com os nomes de verdade nas 14 línguas |
| `AutoBackupTest`, `BackupFlowTest` (os guardas da reauditoria do backup 10 da 2.0) | ERR-104 reaberto: a leitura que não termina (a falha, o arquivo maior que o limite, na nuvem e na pasta) que não grava e diz o motivo; outro conteúdo com a mesma data que nunca é substituído (na nuvem, depois de decidir e na pasta); outro celular gravando entre conferir e gravar (nada por cima, o arquivo do lado sai); depois de uma falha, nada volta sozinho para a nuvem (vazio, pela metade, outro conteúdo, sem dar para ler), nem com "Fazer backup agora"; a nuvem que já tem os bytes da cópia não recebe a cópia de novo; a gravação inteira já conferida é sucesso; a decisão que vale só para o conteúdo visto; o backup da 1.9 (sem a impressão digital nova) que continua sem perguntar; as regras da prova pelo conteúdo; o arquivo do lado que só sai com prova pelo conteúdo; na tela, a cópia salva em outro lugar depois do conflito (imagem 202) e "Conferir e decidir" que retoma o backup; e (ERR-106, a revisão dos pontos de gravação) a cópia antiga da pasta que só sai com a impressão digital de quando foi gravada (outro conteúdo no mesmo nome, mesmo com a mesma data, fica; as de antes da 2.0 ficam; a que não deu para apagar sai na vez seguinte); e (ERR-107) o backup salvo à mão e a planilha que só dizem que salvaram com o arquivo lido de volta, inteiro (a gravação pela metade sem erro, o arquivo pela metade que sai, o de outra pessoa que fica); e (o seguimento do ERR-103) o arquivo trancado com outra senha, que o aviso nunca dá como inteiro (sem a senha, ninguém conferiu), que "Cancelar" deixa como estava e que só é substituído pela escolha da pessoa |
| `RecurrenceScheduledTest`, `DebtProjectionTest`, `BackupEnvelopeTest`, `WhisperEngineGuardTest` | Auditoria da 1.6 (ERR-060 a ERR-066): agendado × recorrência, parcelas de dívida na projeção, backup aberto com "cipher", fechar o Whisper com contas em andamento (mais os testes novos em `StatementImportTest`, `MonthEndTest`, `WhisperModelStoreTest` e `WhisperHostTest`) |
| `EngineStabilityTest`, `EngineScalabilityTest`, `EnginePerformanceTest`, `EngineResourcesTest`, `EngineSecurityTest` | Os **500 testes de garantia** (RF-MOT-15), 100 casos cada; o de segurança roda no Robolectric (`ParameterizedRobolectricTestRunner`) |

**Armadilhas já descobertas (economizam horas):**
- O DataStore é um singleton por processo e o Robolectric **não zera entre testes**: testes que usam a Activity começam com
  `settings.clear()` (veja `DevModeFlowTest.realData()` e `AppFlowTest`).
- `AlertDialog` com campo de texto **trava** o Robolectric ("Compose did not get idle"). Por isso a senha do PDF é uma tela, não um diálogo.
  `ModalBottomSheet` com campo de texto funciona.
- ViewModel com `viewModelScope`: esperar com `rule.waitUntil { ShadowLooper.idleMainLooper(); condição }` (veja `ImportFlowTest.waitFor`).
- Itens de `LazyColumn` fora da tela não existem na árvore: rolar antes (`performScrollToNode`) ou esperar por textos do topo.
- Animações infinitas (spinner) impedem o "idle": não deixar `CircularProgressIndicator` na tela enquanto o teste espera.
- Numeração das imagens: 01–36 telas e fluxos (inclui backup), 37–43 importação, 44–46 modo desenvolvedor, 47–52 passeio, 53–57 motor, 58–62 voz, 63–68 protótipos dos avisos, 69–70 ilustrações, 71–81 avisos, momentos e painel do mês, 82–85 previsor, 86–88 perfil, 89–91 guia, 92–94 cartão, 100 importações feitas, 101–103 saldo depois de importar, 104 conta fixa paga por fora, 105 busca com período, 95–99 (pedidos do issue #3: lista de faturas, desfazer sem cobrir o botão, saldo mínimo, conta fixa anual), 106–114 lotes LA1–LA8, 115–125 reforma visual (`ScreensVisualTest`), 126–132 fluxo e calendário da 1.7 (`InsightsFlowTest`), 133 Ajustes do bloqueio (`LockFlowTest`), 134 organizar Análises
  (`ArrangeTest`), 135–137d o widget no estilo Samsung (2×1, 2×2, 4×1, 4×2, 4×4, patrimônio e metas, Android 11, no Rosa) e 138 editar o
  widget (`WidgetTest`), 139 a Pizza (`InsightsFlowTest`), 140–142 a cor do tema e o bloqueio na cor (`ThemeScreensTest`), 143 os 12 ícones
  (`AppIconsTest`), 144–148 as datas festivas (`FestiveFlowTest`), 149–150 a transferência para outra conta da pessoa
  (`OwnTransferFlowTest`), 151–152 a nota no lançamento rápido e no Extrato (`NotesTest`), 153–154 o botão do meio com o "+" e a
  escolha em Ajustes (`BarButtonTest`), 155–158 Planejar em cinco partes (as caixinhas, a parte Investimentos, a tela
  estreita que rola) e a Carteira enxuta (`PlanPartsTest`), 159–161 simular compras (cabe, não cabe e a folha da compra:
  `SimulateFlowTest`), 162–165 a calculadora (a folha, o porquê, a fonte em 200% e o árabe: `CalculatorFlowTest`),
  166–169 os ícones das categorias (a folha, as sugeridas, o emoji e o Extrato com o emoji: `CategoryPickerFlowTest`),
  170–174 o "Me devem" (a lista, o cadastro, a tela da pessoa, o formulário com "Emprestei" e o "A receber" no
  Patrimônio: `ReceivablesFlowTest`), 175–176 o backup (a cópia da nuvem guardada no celular e o backup inteiro ao lado
  do arquivo danificado: `BackupFlowTest`), 177–201 as demonstrações do "Aprender o Cryo" (177 + a ordem da lição,
  com a letra do passo; 198 o fim, 199 parado, 200 em árabe e 201 com a fonte em 200%: `LessonDemoTest`), 202 o conflito na
  nuvem (o aviso, "Conferir e decidir" e a cópia com "Salvar uma cópia": `BackupFlowTest`), 203 o calendário com a data
  inteira (203b em árabe, 203c com a fonte no dobro: `DatePickerHeadlineTest`).
- **`CryoRoot("insights")` num teste com `createAndroidComposeRule`** dá "You must call setGraph() before calling getGraph()":
  ali o `LaunchedEffect` da abertura roda antes do `NavHost` (que fica dentro do `Scaffold`, num subcompose) pôr o grafo. No
  celular a ordem é outra (o NavHost compõe no mesmo quadro). Nos testes, abra `CryoRoot(null)` e toque na aba (veja
  `InsightsFlowTest.app`).
- **Imagem com um item da `LazyColumn` no alto**: `performScrollToKey("chave")` (põe o item no topo); `performScrollToNode`
  só rola o mínimo e deixa a caixa cortada embaixo.
- **`Navigator.tab(Routes.HOME)` a partir de uma tela empilhada não vai para o Início**: ele guarda as telas fechadas e as reabre
  na hora (é assim que a aba "lembra onde a pessoa estava"). Para ir mesmo ao Início use `Navigator.home()` (veja `showLesson`).
- **Guia nos testes**: o `TestApp` desliga (`GuideStore.enabled = false`) e os fluxos com o `CryoApp` também (`guideOff`). Para
  testar o guia, ligue a chave e ponha a primeira abertura no passado (`GuideFlowTest.guideOn`): nos 2 primeiros minutos ele não fala.
- **`TxDraft`**: mudar `date`, `source` ou `type` zera `invoiceYm` (a fatura volta a seguir a data). Para testar a escolha da
  fatura, escolha-a **depois** de mexer nesses campos.
- **O `Ledger` é refeito para vários meses do passado** (o previsor confere a faixa em ~12 meses): nada do que ele calcula pode
  ordenar ou copiar todas as movimentações. Um `sortedBy { it.amount }` no casador de contas fixas (cada comparação encaixota dois
  `Long`) somou 8 MB e derrubou o `EngineResourcesTest`; a correção foi uma passada só, sem ordenar (`BillMatcher.certain`).
- **Suíte inteira em lotes**: aqui o comando tem limite de 10 minutos; rode por letra inicial da classe
  (`--tests 'io.github.h3yk0.cryo.E*'` etc.). O Gradle apaga os resultados a cada rodada: some os lotes à mão.
- **Extrato de verdade nunca entra no repositório** (PRC-06): para diagnosticar um PDF do Hanry, extraia o texto numa
  pasta fora do projeto, chame `PdfStatement.parse` por um teste temporário e **apague o teste**
  depois; o teste-guarda que fica no repositório usa um extrato inventado no mesmo formato. **Extraia com
  `pdftotext -raw`**, que é o mais parecido com o leitor do Android (`PdfRenderer.textContents`: a ordem em que o texto
  está no arquivo, rótulo e valor em linhas separadas); `-layout` junta tudo na mesma linha e esconde defeitos (ERR-055).
  Em dúvida sobre o que o celular entrega, peça o **relatório anônimo** do modo desenvolvedor.
- **Botão estendido (`ExtendedFloatingActionButton`)**: o Material esconde o texto dele da árvore mesclada; nos testes,
  procure pelo `contentDescription` (ERR-047), não pelo texto.
- **`performScrollToNode` quer exatamente um rolável**: na tela de lançamento há vários; use `performScrollTo()` no
  próprio nó, ou `onAllNodes(hasScrollToNodeAction()).onLast()` quando a lista está numa folha por cima.
- **Teste que adultera dados precisa mudar de verdade**: o `EngineSecurityTest` trocava um byte do backup trancado pelo
  valor de *outro* byte; 1 vez em 256 dava o mesmo valor e o teste falhava sem defeito (o texto cifrado muda a cada
  rodada, então a falha ia e vinha). Adulterar = xor com valor diferente de zero no mesmo byte. Uma falha que some ao
  rodar de novo não é "instabilidade": é para achar a causa.
- **Conferir um extrato é conferir três coisas**: entradas, saídas **e o saldo de partida**. Em 14/11 as movimentações
  do extrato do Hanry fechavam no centavo e o saldo continuava errado: faltava o saldo inicial (ERR-054). E o
  `ImportModel` ignora toques enquanto está ocupado (`busy`): nos testes, espere o `step` mudar antes do próximo passo.
- **Recebedor do manifesto** (`AlertActionReceiver`) não recebe `sendBroadcast` no Robolectric: os testes chamam `handle()` direto.
- `FileProvider` funciona no Robolectric (a figurinha da notificação dá para conferir); `renderArt` precisa de `@GraphicsMode(NATIVE)`.
- **Chaves de `LazyColumn`** com ids de tabelas diferentes colidem (categoria 1 e remanejamento 1): use prefixo (`"b$id"`, `"a$id"`).
- Fonte grande nas imagens: `@Config(fontScale = 2.0f)`. Testes com a Activity de verdade marcam `AlertState.reminderAsked = true`
  (senão a pergunta do horário do lembrete abre por cima); o `TestApp` já faz isso.
- Imagens de tela com `CryoRoot` e um dia fixo: `LocalFixedToday`.
- Animações: o ambiente de teste do Compose **ignora a escala de animação do sistema** (por isso `animationsOn()` lê
  `Settings.Global.ANIMATOR_DURATION_SCALE` sozinho). Com `mainClock.autoAdvance = false`, mudar um estado de fora pede
  `rule.runOnUiThread { ...; Snapshot.sendApplyNotifications() }`. Animações finitas terminam antes das imagens (inclusive no
  `captureRoboImage { }`); infinitas travam o "idle" e são proibidas (DS-MOV-10).
- O `BiometricPrompt` não roda no Robolectric: desbloquear com `MainActivity.unlock()` (`@VisibleForTesting`). Para simular
  mais de 1 minuto em segundo plano: `scenario.moveToState(CREATED)`, `ShadowSystemClock.advanceBy(...)`, `moveToState(RESUMED)`
  (veja `DevModeFlowTest.bloqueioTiraOAppDaTelaEVoltaParaOndeEstava`).
- Os testes rodam em pt-BR (`src/test/resources/robolectric.properties`, `qualifiers=pt-rBR`): todo `@Config(qualifiers)` começa
  com "+" para não perder a língua. Testes JVM puros chamam `JvmStrings.install()` (lê `values/strings.xml`).
- Expressões regulares com grupos de nome (`groups["x"]`) dependem de uma função do Android 13+: use grupos numerados (veja `tpl`
  em `PhraseParser`). E o `\b` do Java e o do Android tratam letras fora do latim de jeitos diferentes: use `PhraseParser.wordRegex`.
- **Vetores com `<clip-path>`**: o leitor de vetores do Compose (`painterResource`) desloca os desenhos que vêm depois de um
  `clip-path` (o C saía dobrado). Desenhe o contorno como um caminho em vez de recortar (veja `ic_cryo_badge.xml`).
- Sombras (`Modifier.dropShadow`) aparecem nas imagens do Robolectric; a vibração (`HapticFeedback`) não faz nada lá, sem erro.
- O Robolectric **não tem o cofre do Android** (AndroidKeyStore): o `Vault` cai na chave da área privada para o HMAC, e o `wrap`
  só funciona nos testes com `Vault.softwareWrapForTests = true`. O caminho do Keystore de verdade só roda no celular.
- `org.json` nos testes JVM puros devolve valores vazios (`unitTests.isReturnDefaultValues`): o que usa JSON (backup, criptografia)
  é testado no Robolectric. `java.lang.management` não está na biblioteca do Android que compila os testes: use reflexão.
- PBKDF2 com 310 mil voltas leva ~0,3 s na JVM e ~1 s no celular: nos testes, passe menos voltas (`iterations = 1_000`).
- Imagens das telas do motor: sem `EngineRunner.inline = true` no `@Before`, a primeira composição sai sem o resultado do motor.
- **Compilação nativa** (1.5): precisa de `ANDROID_HOME` (o Gradle não acha o SDK sem ele aqui), do NDK `27.2.12479018` e do
  CMake `3.22.1` do SDK (`sdkmanager "cmake;3.22.1"`). A primeira compilação do Whisper leva ~3 min.
- **Whisper e silêncio**: com áudio vazio ele inventa frases ("O que é isso", "Legendas pela comunidade Amara.org"). Por isso
  ele só é chamado depois de voz de verdade, áudio sem energia nem chega a ele e `Spoken.clean` descarta essas frases.
- **Janela curta do Whisper** (`audio_ctx`): bem mais rápida, mas às vezes entra em repetição. Só nas palavras ao vivo (com
  limite de 48 pedaços); o resultado final usa a janela inteira.
- **Microfone falso nos testes**: o `FakeMic` despeja o áudio na hora; para testar "Pronto" e "Cancelar" use `paced = true`.
- Claude Code na nuvem: o Maven Central às vezes responde 429 (excesso de pedidos) ou redireciona arquivos grandes para um
  espelho que a rede não libera. Um init script local em `~/.gradle/init.d/` trocando o Maven Central pelo espelho do Google
  (`maven-central.storage-download.googleapis.com`) resolve, inclusive para o Robolectric (`robolectric.dependency.repo.url`);
  ele fica fora do projeto e não muda o APK. O SDK do Android vem de `dl.google.com` (o ambiente "cryo" libera esse endereço).
- **Folhas que sobem de baixo**: sempre `CryoSheet` (ERR-059; `PrdConformanceTest.folhasPelaCryoSheet`).
- **Imagens 106–114** (1.6): `Screens16Test`. Nas imagens da loja, as sugestões de orçamento × contas fixas ficam dispensadas.
- **`Expandable` fechado não está na árvore** (DS-EXP): para achar um texto de dentro, toque antes no título (veja
  `Screens16Test.orcamentoComAsContasFixas`). Em Análises há dois "Como cheguei nesse número" (o do mês e o do ano): use
  `onAllNodesWithText(...)[0]`.
- **O Geral é um orçamento de código 0**: teste que pega "o primeiro orçamento" dos dados de exemplo precisa pular o
  `GeneralBudget.ID` (o Room devolve a tabela pela chave, e o 0 vem primeiro).
- **Whisper de verdade no computador sem internet para o Hugging Face**: o modelo recomendado está no histórico do git (a 1.5
  o levava dentro do APK): `git show 18444d8:app/src/main/assets/whisper/ggml-base-q5_1.bin > /fora/do/projeto/ggml-base-q5_1.bin`
  e `CRYO_WHISPER_MODEL=/fora/do/projeto/ggml-base-q5_1.bin app/src/test/cpp/build-host.sh` (o script confere o SHA-256).
  Nunca devolva o arquivo para dentro do projeto (`SourceTreeTest`).
- **Nada chama a ponte do Whisper por fora do `WhisperEngine`** (ERR-065): é ele que garante que nenhuma chamada chega a um
  modelo já solto. Para testar a ordem das chamadas entre threads, use uma `WhisperBridge` falsa (`WhisperEngineGuardTest`).
- **Bloqueio nos testes** (1.7): a `LockScreen` chama a digital sozinha ao aparecer; desbloquear com `MainActivity.unlock()`
  encerra essa pergunta (sem isso, a segunda volta não bloqueava). Depois de mudar o tempo, espere a tela ler o ajuste
  (`rule.activity.lockAfterNow == segundos`): a leitura é por fluxo, fora da linha principal.
- **Ajustes mudados no meio do teste chegam por fluxo**: nas esperas, chame `ShadowLooper.idleMainLooper()` (como em
  `ArrangeTest`). E uma `LazyColumn` guarda a âncora da rolagem quando a arrumação chega depois da primeira composição: para
  uma imagem estável, comece o teste já com os ajustes lidos (`remember { runBlocking { c.settings.current() } }`).
- **Arrumação parcial não move nada**: `ScreenLayout` só reordena o que está na ordem guardada; o app sempre guarda a ordem
  inteira (`moved`). Teste com a ordem inteira.
- **Testes que usam o dia de hoje** (suíte de 02/12/2026: 11 falhas que aconteciam igual no código da 1.7): nos dias 1 a 3
  do mês, a primeira abertura mostra "como o mês passado fechou" (RF-MOM-04), uma janela por cima de tudo (o teste acha duas
  raízes e os toques não chegam); e no começo do mês os dados do mês são poucos (ainda sem salário, poucas categorias de
  gasto, nenhuma conta vencida). O `TestApp` dá o momento por visto (`markMonthClosedSeen`, também nos fluxos com o
  `CryoApp`), e os testes que dependem dos dados do mês usam `midMonthDay()` (hoje, do dia 15 em diante; antes, o dia 20
  do mês passado). E o último dia do mês também muda telas: nele, os orçamentos não mostram como a categoria fecha
  (RF-PRV-06). O `LessonDemoTest` nunca usa o último dia como o dia dos testes (usa o dia antes), e o caso do último dia
  tem o teste dele (`orcamentosNoUltimoDiaDoMes`). Teste novo que depende do dia: conferir também o dia 1 e o último.
- **Texto em árabe nos testes** (2.0, ERR-115): o Robolectric com `@GraphicsMode(NATIVE)` usa o leitor de texto de
  verdade do Android (é ele que desenha as imagens da loja em árabe), então a imagem mostra a quebra que o celular faria.
  Para conferir num teste, use a linha desenhada de verdade (`Text(onTextLayout = ...)`: `lineCount`,
  `isLineEllipsized(0)`); a ação de semântica `GetTextLayoutResult` refaz o texto na largura máxima e, num `Text`
  comum, diz que passa da caixa sem passar (veja `ScreensVisualTest.valorEmArabeNumaLinhaSo` e `statsWhole`).
- **Várias linhas cortadas num `Text`** (2.0, ERR-118): aí a ação de semântica `GetTextLayoutResult` serve, porque refaz o
  texto com a mesma largura máxima que ele recebeu (as quebras e as reticências são as mesmas); confira linha a linha
  (`isLineEllipsized`, o fim da última linha, a largura de cada uma), nunca pelo `hasVisualOverflow` dela, que diz que
  passa sempre que o texto é mais estreito que a caixa (veja `BudgetTileTest`).
- **O cache do Gradle e as imagens** (`org.gradle.caching=true`): depois de pôr um arquivo de volta como estava (ao
  conferir que o guarda falha no código anterior), a rodada seguinte pode vir pronta do cache, com o resultado certo mas
  sem refazer as imagens. Para refazer as imagens, rode com `--rerun`.
- **Imagem de tela sem `@GraphicsMode(GraphicsMode.Mode.NATIVE)`**: o Roborazzi grava um "dump" (caixas coloridas com
  textos) em vez da tela. Toda classe que tira imagem precisa da anotação.
- **Duas rodadas do Gradle ao mesmo tempo** corrompem o cache incremental do Kotlin ("Storage ... is already registered",
  erros falsos de "Unresolved reference"). Nunca rode duas; se acontecer, a rodada seguinte se recupera sozinha.
- **Datas festivas nos testes**: o `TestApp` desliga (`Festive.enabled = false`); quem testa liga e escolhe a hora
  (`Festive.clock`). Depois de um toque que liga uma animação, chame `rule.waitForIdle()` antes do `waitUntil` (senão o
  `delay` do efeito pode não andar).
- **A cor do tema nos testes**: `CryoTheme(dynamicColor = false)` continua sendo o Gelo; para outra cor, `CryoTheme(choice = ...)`
  ou `CryoThemeFor(choice, dark)`. `Motion.enabled` é global: quem desliga liga de volta no `@After`.
- **Imagens do widget**: `GlanceRemoteViews().compose(ctx, DpSize)` (`@OptIn(androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi::class)`)
  devolve o `RemoteViews` de verdade; `apply` numa `FrameLayout`, medir, desenhar num `Bitmap` (veja `WidgetTest.render`).
  O `cornerRadius` do Glance só funciona no Android 12+: antes, o fundo é a forma pronta (`widget_bg`).
- **Nada de `Button` do Glance**: o `PrdConformanceTest` procura `Button(` nas telas; o "Lançar" do widget é uma `Box` clicável.
- **Abrir a `MainActivity` com um `Intent` próprio** (o "Lançar" do widget, os avisos): `createEmptyComposeRule()` e
  `ActivityScenario.launch<MainActivity>(intent)` (veja `WidgetFlowTest`); o `createAndroidComposeRule` já abre a dele.
- **A língua mudando por fora** (1.9, `LocaleFollowTest`): a língua do celular com o app aberto se simula com
  `app.onConfigurationChanged(config)` (é o que o Android chama); a página de idioma do Android 13+ com
  `getSystemService(LocaleManager::class.java).applicationLocales = LocaleList...` (a forma com o nome do app é escondida do
  SDK; o `ShadowLocaleManager` cobre a pública). Trocar pela folha recria a Activity no Robolectric também, e a tela
  continua nos Ajustes.
- **Teclado nos testes** (1.9, `KeyboardTest`): o Robolectric não abre teclado. Simule mandando as "insets" do teclado
  para a tela: `ViewCompat.dispatchApplyWindowInsets(view, WindowInsetsCompat.Builder().setInsets(Type.ime(), ...)
  .setVisible(Type.ime(), true).build())`, com `view` = o primeiro filho de `android.R.id.content`; toque no campo antes,
  como no celular (o Compose rola até o campo com foco quando a lista encolhe).
- **Permissão que muda fora do app**: `Shadows.shadowOf(app).denyPermissions(...)`/`grantPermissions(...)` entre
  `scenario.moveToState(STARTED)` e `moveToState(RESUMED)` simula ir aos Ajustes do Android e voltar (`ChangeNowTest`).
- **Contar as idas ao cofre** (2.0, `BillsFreezeTest`): `Vault.onHmac` é chamado a cada `hmac`; para saber se foi
  durante o desenho, compare `Looper.myLooper() == Looper.getMainLooper()` (no Robolectric, a linha principal é a do teste).
  Desligue no `@After`. Telas que fazem a conta por trás (`produceState` com `Dispatchers.Default`) pedem
  `rule.waitUntil { ShadowLooper.idleMainLooper(); ... }` antes de procurar o resultado. Para conferir **o primeiro
  quadro** (nada aparece um instante depois), pare o relógio: `rule.mainClock.autoAdvance = false`, mude o estado com
  `rule.runOnUiThread { ...; Snapshot.sendApplyNotifications() }`, `advanceTimeByFrame()` e confira (com o relógio parado,
  a conferência não faz a recomposição pendente). O `EngineRunner.inline` é global e os testes de imagem o ligam sem
  desligar: quem precisa do jeito do celular guarda o valor no `@Before`, põe `false` e devolve no `@After`.
- **Contar os pedidos de refazer o widget** (`WidgetUpdates.requests`): os dados gravados no começo do teste pedem uma
  atualização 2 s depois da última mudança (no `Dispatchers.Default`, em tempo real) e ela pode cair no meio do teste,
  fazendo a conferência passar sem a correção. Espere 3 s sem pedidos antes de contar (`LocaleFollowTest.widgetQuiet`).
- **Falha de verdade do banco no meio de uma gravação** (2.0, ERR-093): um gatilho do SQLite faz a gravação falhar no
  ponto certo sem mudar o código do app: `c.db.openHelper.writableDatabase.execSQL("CREATE TRIGGER falha BEFORE INSERT ON
  accounts BEGIN SELECT RAISE(ABORT, 'falha'); END")` e `DROP TRIGGER falha` para consertar (o `putAccount` é um
  INSERT OR REPLACE; veja `ImportFlowTest.importacaoEDesfazerGravamTudoOuNada`). Para o cofre falhar, `Vault.onHmac`
  que lança (desligue no `finally`). E o `TestDocsProvider.truncateFails` esvazia o arquivo antes de falhar, como o
  "wt" do celular (ERR-090): a falha de mentira antiga não esvaziava e escondia o defeito.
- **Categorias padrão nos testes** (2.0): `DefaultData.categories()` tem 40 (as 25 de sempre, com os ids 1 a 25 quando o
  teste numera pela posição, e as 15 sugeridas, de 26 a 40). Teste que monta os dados de uma versão antiga usa só as que
  ela tinha (`MigrationTest.createVersion1`: as 24 da 1.0, no lugar de então). Na folha dos ícones, o `ColorChooser`
  também é `selectable`: para achar o ícone escolhido, filtre pelos nomes dos ícones (`CategoryPickerFlowTest`). O
  emoji sai colorido nas imagens do Robolectric (com `@GraphicsMode(NATIVE)`).
- **Demonstrações nos testes** (2.0, LA5): com o relógio andando sozinho (`autoAdvance`), qualquer espera do teste
  (`fetchSemanticsNodes`, `waitForIdle`) adianta o relógio até a tela parar, e a demonstração toca até o fim. Para
  conferir um instante, pegue o estado pelo `demoStateForTests` e pause (`playing = false`) ou pule (`jump(t)`), como
  no `GuideFlowTest.openedDemo` e no `CrashSmokeTest`; para os quadros, o relógio parado (`LessonDemoTest.at`). Depois
  de um toque com o relógio parado, `sendApplyNotifications` e dois quadros (`LessonDemoTest.settle`). A cena só
  entra na árvore com `demoSceneSemantics = true`; sem ele, é uma imagem ("A tela do Cryo, em miniatura"), e um
  "Saldo em contas" da cena não confunde as esperas pelo Início de verdade.

## 11. Publicar uma versão

1. Subir `versionCode`/`versionName` em `app/build.gradle.kts`; `CHANGELOG.md` (inglês) e `docs/CHANGELOG.pt-BR.md`; changelogs do
   fastlane nas 10 línguas (≤ 500 caracteres).
2. Testes passando. Commit com a identidade noreply.
3. **APK a partir de um clone limpo** (o F-Droid compila do commit exato; arquivos soltos na pasta mudam o resultado):
   ```bash
   git clone <repo> /tmp/cryo-build && cd /tmp/cryo-build && git checkout <commit>
   cp -r <pasta-com-a-chave>/keystore .
   ./gradlew assembleRelease --no-daemon
   cp app/build/outputs/apk/release/app-release.apk Cryo-<versão>.apk
   ```
   Conferir a assinatura: `apksigner verify --print-certs Cryo-<versão>.apk` (SHA-256 da seção 2).
4. **Entregar o APK ao Hanry e esperar a aprovação.**
5. Push do commit em `main` **antes** de criar a Release. Criar a **Release `v<versão>`** no GitHub (ela cria a tag; "Target" =
   o branch da versão, nunca um `main` ainda sem o código novo) com o arquivo **exatamente** `Cryo-<versão>.apk` e as notas em
   inglês e português. (Em 04/11/2026 as Releases v1.3 e v1.4 foram criadas antes do push e prenderam as etiquetas no código da
   1.2; foram refeitas em 06/11/2026.) O nome importa: o F-Droid baixa
   `https://github.com/H3yK0/cryo/releases/download/v%v/Cryo-%v.apk` para comparar com o que ele compilou.
6. F-Droid: **não precisa abrir merge request** para versões novas. Se a receita mudar (ex.: licença), o merge request precisa
   **incluir também o build da versão nova** quando a etiqueta já existe: o teste `checkupdates` do fdroiddata roda o robô e
   reprova se ele ainda acharia algo para acrescentar (aconteceu no !56186, 07/11/2026). A receita (`docs/fdroid/io.github.h3yk0.cryo.yml`, cópia da
   que está no fdroiddata) tem `UpdateCheckMode: Tags` e `AutoUpdateMode: Version`: o robô do F-Droid acha a tag nova, compila,
   compara com o APK da Release e publica (pode levar alguns dias). Só é preciso MR se a receita mudar (ex.: novo passo de build).

Por que a compilação é reproduzível: `vcsInfo.include = false`, `dependenciesInfo` desligado e as tarefas `*ArtProfile*`
desligadas (o perfil de inicialização saía diferente em cada máquina). JDK 21 nos dois lados.

## 12. Histórico de versões

- **1.0** (01/10/2026): primeira versão pública. Registro por frase e voz, visão geral, previsão do mês, calendário de calor,
  fluxo do dinheiro, cartões e parcelas, contas fixas com lembrete, orçamentos, metas, investimentos, bloqueio, backup em arquivo.
- **1.1** (02/10/2026): área de Dívidas, arquivo de metas e de contas/cartões/investimentos, compilação reproduzível (pedido do revisor do F-Droid).
- **1.2** (03/10/2026): backup automático em pasta e/ou nuvem, com proteções contra sobrescrever o que não é dele.
- **1.3** (06/11/2026): importar extrato, modo desenvolvedor, correção do bloqueio.
- **1.4** (06/11/2026): 10 línguas e moeda do app, frases e extratos de outros países, visual 2.0 com 4 abas, passeio animado,
  animações, restaurar na apresentação, licença AGPL, PRD, GitHub em 10 línguas.
- **1.5** (16/11/2026, só no GitHub; junta as cinco etapas feitas depois da 1.4): ícone novo G4 e
  profundidade; motor financeiro e previsor conferido no passado; backup com senha e proteção dos dados; voz no aparelho com o
  Whisper; avisos inteligentes, sons, momentos e ilustrações próprias; painel do mês; auditoria e biblioteca de erros como lei;
  contas fixas que se acertam com o extrato; perfil; guia "Aprender o Cryo"; no cartão, estorno, escolha da fatura e ajustar total.
- **1.6** (21/11/2026; Release no GitHub em 22/11/2026; no F-Droid depois do merge request da receita): modelo de voz fora do APK (F-Droid), o fim do mês real (renda −
  despesas, nada estimado), orçamento pela renda, com as contas fixas e o Geral, russo, ucraniano, árabe e hebraico, os lotes
  LA1–LA8 (saúde no Início, extrato da conta, filtro por conta, previstas e pular o mês, último dia e fatura da tela, o ano e as
  metas, a lista que tremia) e a reforma visual LA9–LA13 (Início em blocos, central de avisos com o sino, tons pastel por
  prioridade, Análises e Planejar resumidos, Ajustes por tipo e a voz numa tela própria).
- **1.9** (publicada em 04/12/2026): as mudanças que aparecem na hora (uma fonte única para cada arquivo de ajustes fora do
  banco), a língua que segue o celular e a página de idioma do Android 13+, o teclado que não cobre mais o campo, a carteira
  de dinheiro que nunca fica negativa, a importação que explica o arquivo sem movimentações e reconhece a transferência
  para outra conta da pessoa, o horário livre do lembrete, as notas no lançamento, o "+" no lugar do microfone, Planejar
  em cinco partes (com Investimentos e Dívidas) e Simular compras. A LA11 (mais categorias e ícones) passou para a 2.0.
- **1.8** (publicada em 03/12/2026): a cor do tema (10 prontas, as do papel de parede ou uma livre) com o ícone e o
  widget acompanhando, as datas festivas (Natal e Réveillon: enfeites, o Papai Noel com o trenó, fogos e sons baixinhos), o
  widget no estilo do Clima da Samsung, a Pizza no fluxo, o cartão de crédito dentro da conta, o gráfico do ano travado, o
  Voltar com memória, o Apoiar o Cryo com o GitHub Sponsors, o passeio dentro de "Aprender o Cryo" e o modo privacidade sem
  o bloqueio.
- **1.7** (publicada em 23/11/2026): o bloqueio por tempo e o modo privacidade (issues #6 e #7), o widget na tela
  inicial (Jetpack Glance), arrastar entre as abas, organizar os blocos de cada tela, o funil de verdade, a saúde no topo de
  Análises, o fluxo numa caixa só com Barras e Funil e o toque que abre as movimentações, o calendário de calor nas cores da
  temperatura e a caça a travamentos (teste de fumaça em todas as telas; a voz que fechava o app com um separador de linha
  incomum, as iniciais da semana em todas as línguas, o fluxo sem valores quando escondidos).

Detalhes de cada uma em `CHANGELOG.md` (inglês) e `docs/CHANGELOG.pt-BR.md`.

## 13. Decisões e porquês

- **PDF pelo leitor do próprio Android** (`PdfRenderer`, texto no Android 15+ ou 12–14 com extensão S ≥ 13), e não PdfBox:
  sem biblioteca de vários MB e sem BouncyCastle. Em aparelhos antigos, o app explica e sugere OFX/CSV.
- **Open Finance**: só instituições autorizadas pelo Banco Central recebem dados; o caminho pessoal seria o Meu Pluggy com as
  chaves do próprio usuário, o que exige internet. Como o Cryo não tem internet por princípio, **ficou decidido importar arquivos**.
  Se um dia voltar ao assunto, teria que ser algo separado (outro app ou variante), nunca no app principal.
- **JSON de teste só no modo de teste**; extratos de exemplo são reconhecidos (`SampleFiles.isSample`) e recusados com os dados
  de verdade. Nada do modo de teste chega aos dados de verdade.
- **Chave de importação por conta/cartão**: o mesmo identificador de banco em contas diferentes não é "já importado". Importações
  anteriores entram na busca de repetidas quando vieram de outro extrato (ex.: o pagamento da fatura importado pelo cartão
  aparece depois no extrato da conta) ou do mesmo extrato em outro formato (OFX e depois CSV).
- **Datas sem ano** ("05/12") ganham o ano da data completa mais recente do arquivo, voltando um ano se cairiam mais de 31 dias depois.
- **Bloqueio tira o app da tela** (e não uma camada por cima): uma camada deixava diálogos, menus e folhas por cima do bloqueio e o
  Voltar e o teclado chegando ao app escondido. O estado fica guardado (`SaveableStateHolder`), como ao girar a tela.
- **Chave de importação com o formato** e, no cartão, "já importada" só na mesma fatura: o mesmo período em outro formato passa
  pela busca de repetidas, e a parcela seguinte (mesma data, descrição e valor) não é escondida.
- **Exemplos reconhecidos por descrição e valor**: só a descrição pegava faturas de verdade (Uber, Spotify, iFood).
- **Sem perfil de inicialização (ART profile)** no APK: quebra a reprodutibilidade.
- **Uma moeda para o app todo, sem conversão**: sem internet não há cotação; trocar a moeda só muda símbolo e formato (aviso antes).
- **Língua fora das 10 → inglês**; moeda padrão pelo país do celular (en-GB → libra, es-MX → peso), senão a da língua.
- **Categorias padrão na língua de quem instala**, com palavras-chave do país; as de quem já usa não são traduzidas (são dados da pessoa).
- **Extratos de exemplo continuam brasileiros** (servem para testar a importação do Brasil); os rótulos deles são traduzidos.
- **Traduções feitas pelo Claude**, conferidas por `PrdConformanceTest` (chaves e marcadores) e por imagens; revisão humana pendente (RF-LNG-08).
- **Passeio desenhado com os componentes do app** (sem Lottie, vídeo ou arquivos de animação): não pesa no APK, segue tema, língua
  e moeda, e não traz biblioteca nova (PRC-07). Cada página tem uma linha do tempo finita (2,8 s).
- **Movimento sempre pelas APIs do Compose** (nunca `delay()`): elas seguem "Remover animações". O bloqueio nunca anima.
- **README em inglês na raiz** (é o que o GitHub mostra) e as outras 9 línguas em `docs/readme/`; os documentos de trabalho
  (PRD, CLAUDE.md, VISUAL.md, IMPORTACAO.md) continuam em português. As imagens de cada README são as da loja daquela língua.
- **Ícone G4** (07/11/2026): o Hanry achou o ícone antigo com "cara de feito com IA". Pesquisa de psicologia da atenção
  (contraste de cor quente sobre fundo frio, forma simples e reconhecível, continuidade com o que já existe) → 11 desenhos
  comparados → o C quadrado dourado com espessura. A estrela saiu (é o símbolo comum de "recurso de IA").
- **Dourado só na marca**: é a cor do símbolo, nunca de entrada ou saída de dinheiro (verde/vermelho continuam com esse papel).
- **Profundidade por peças centrais** (`Depth.kt` + `CryoTheme.depth`) e não sombra por tela: o mesmo peso em todo o app, nos dois
  temas e com Material You. Sombras largas e claras (nunca bordas escuras), luz vinda de cima, volume só na ação principal.
- **Vibração pelo `HapticFeedback` do Compose**: segue o ajuste do celular e não precisa da permissão `VIBRATE` (RNF-PRIV-03).
- **Motor sem rede neural** (07/11/2026): cada pessoa tem poucos dados (centenas de movimentações), o app não tem internet e
  cada número precisa ser explicável (PRI-05). Por isso: estatística robusta, simulação de cenários com semente tirada dos
  dados (mesmo dado, mesmo resultado), métodos numéricos com plano B (Newton com bissecção) e teste contra o passado.
- **Previsão por cenários e não por média**: a média se deixa levar por uma compra grande e dá um número só. Os cenários sorteiam
  dias parecidos do histórico (mesmo dia da semana, peso maior no recente) e dão a faixa de 80%. Entradas avulsas (freelas)
  também são sorteadas: sem isso, quem tem renda irregular via a faixa errar em 83% dos meses.
- **Juros embutidos pelo contrato**: o `DebtMath` conta as parcelas que faltam como saldo ÷ parcela; o motor usa as parcelas que
  faltam no contrato (total − pagas), que é o que mostra os juros quando a pessoa cadastrou o saldo para quitar do banco.
- **Hash + criptografia, só com o Android** (pedido do Hanry, 07/11/2026): o motor guarda só HMAC-SHA256 (chave no Keystore);
  backup com senha em AES-256-GCM com PBKDF2. Sem biblioteca nova. A senha nunca é guardada: só a chave derivada, trancada pelo
  cofre (para o backup automático funcionar sozinho).
- **Sem SQLCipher** (criptografia do banco inteiro): biblioteca nativa de vários MB que o F-Droid não compila do código-fonte,
  o que quebraria a compilação reproduzível; o banco já fica na área privada, protegido pela criptografia do próprio Android.
- **Sem Rust por enquanto** (o Hanry pediu para avaliar): o Kotlin já protege a memória e o motor é rápido (50 mil movimentações
  em ~85 ms na JVM); Rust não impede vazamento de dados, e código nativo aumentaria o APK (uma cópia por processador) e
  complicaria a compilação reproduzível. Faz sentido se um dia houver Cryo para computador ou iPhone: um motor só para todos.
- **Uma 1.5 só** (decisão do Hanry, 12/11/2026): nada do que veio depois da 1.4 tinha sido publicado, então tudo sai junto como
  1.5, para a numeração pública seguir sem buracos (1.4 → 1.5). O `versionCode` é 10 e não 6: o celular do Hanry já tinha APKs de
  teste com os números 6 a 9, e o Android não instala um número menor por cima. Quem usa só vê "1.5".
- **Voz com o Whisper e regras, sem modelo de linguagem** (1.5): o ouvido (voz → texto) é IA local; o cérebro (texto →
  lançamento) continua com regras exatas e testáveis. Modelos de conversa locais pesam de 300 MB a 1 GB, demoram e podem
  inventar números. Modelo "base" q5_1 (57 MB): o "tiny" erra mais em português e o "small" pesa 190 MB.
- **Um app só, não um Cryo por língua** (análise pedida pelo Hanry, 09/11/2026): o modelo multilíngue tem o mesmo tamanho para
  qualquer língua e não há modelo oficial menor só de português; 10 apps dividiriam pessoas, backups e atualizações.
- **Whisper só em arm64 com fp16+dotprod**: compilar uma versão só deixa a biblioteca com 1,6 MB; celulares sem essas instruções
  (anteriores a ~2018) seriam lentos demais para o Whisper e usam o reconhecedor do celular. A conferência é feita lendo o
  `/proc/cpuinfo` **antes** de carregar a biblioteca (carregar num processador sem elas derrubaria o app).
- **Bibliotecas vazias** para armeabi-v7a, x86 e x86_64: um APK com biblioteca nativa só instala nos processadores que têm
  versão dela.
- **Avisos só em dois horários** (1.5): de manhã e no horário do lembrete do dia, no máximo um aviso comum por dia. Por isso
  não existe "horário silencioso" separado: a madrugada já fica livre e há menos ajuste para a pessoa entender.
- **Notificação animada pelo estilo de conversa** (1.5): estudo do código do SystemUI (AOSP): só o `MessagingStyle` dá "play"
  sozinho numa imagem animada (com a cortina aberta ou o aviso por cima); `BigPictureStyle` carrega mas não anima;
  `RemoteViews` com `ViewFlipper` é desaconselhado e cada fabricante desenha diferente.
- **"Ao vivo" só para o modo compras** (1.5): o Google só deixa promover o que a pessoa começou, está acontecendo e tem fim;
  avisos e lembretes não podem.
- **Voz: o resultado final continua com a janela inteira do Whisper** (1.5): a janela do tamanho da fala era ~4 vezes mais
  rápida, mas no teste com o modelo de verdade ouviu "32,40" no lugar de "32,50", com qualquer folga até 10 s. Valor errado
  não compensa. A "atenção rápida" (flash attention) foi ~20% mais rápida no computador com o mesmo texto, mas estava desligada
  na 1.5 aprovada e não dá para testar no celular daqui: fica como chave do modo desenvolvedor até o Hanry medir no A55.
- **Rótulos curtos com a fonte limitada a 1,3x** (abas e atalhos, `CappedFontScale`): com a fonte em 200% eles quebravam no meio
  da palavra; o resto do app cresce sem limite (RF-ALC-04).
- **Previsor por conjunto de modelos simples, pesados pelo passado da própria pessoa** (1.5): sem rede neural (pouco dado por
  pessoa, sem internet, tudo explicável). O que decide é o laboratório (`ForecastLabTest`): o primeiro motor fica no código como
  régua e o novo só entra onde erra menos. Faixa conferida contra o passado (calibração conforme): prometer 80% e cumprir.
- **Época do ano só com dois anos de confirmação** (1.5): com um ano, os alarmes falsos custavam mais do que ela rendia.
- **Encolher o erro, não o peso** (1.5): com pouco passado, o conjunto antes misturava os pesos com "todos iguais", e cada modelo
  ganhava uma fatia fixa mesmo errando feio (mercado gasto no começo do mês virava alarme, ERR-037). Agora o erro medido de cada
  modelo encolhe para o erro médio, tanto mais quanto menos dias o mediram: a cautela continua, sem dar voz a quem errou.
- **Duas rentabilidades na tela do investimento** (1.5): a TIR ("Rendimento real", o que a pessoa ganhou, conta quando ela aportou)
  e a do investimento em si (Dietz modificado, usada na projeção). Elas podem diferir bastante (aportes grandes em meses ruins);
  por isso o texto da segunda diz "o investimento em si ... (sem contar quando você aportou)".
- **Ritmo da conta fixa por "a cada N meses" + parcelas** (1.5, issue #3): em vez de inventar um calendário completo, a
  conta fixa tem um ciclo (`every`) e um número de parcelas mensais seguidas (`installments`). Isso cobre mensal, bimestral,
  trimestral, semestral, anual e o IPVA em 3x com quatro números simples, sem tabela nova e com uma regra que cabe numa
  linha (`BillCycle.partOf`). O valor guardado é o **de cada parcela** (é o que a pessoa paga e o que aparece no extrato).
- **Juros da conta fixa pelo preço à vista** (1.5): o app não calcula taxa nenhuma; a pessoa informa quanto custaria à
  vista e o Cryo mostra a diferença. É um número que ela conhece e dá para conferir.
- **Modelos de conta fixa por língua** (1.5): a lista é a mesma, o nome vem dos textos. Assim o Brasil vê "IPVA", o Japão
  自動車税 e os Estados Unidos "Vehicle registration" sem código diferente por país.
- **Casamento de conta fixa em dois níveis** (1.5): só o CERTO (nome + valor igual, ou apelido confirmado) age sozinho; o PROVÁVEL
  sempre pergunta. Ligar errado sozinho custaria mais confiança do que perguntar.
- **"Não é conta fixa" guardado no próprio lançamento** (`billYm = 0`): não pede migração do banco, vai junto no backup e some
  quando o lançamento some.
- **Guia por regras, sem IA** (1.5): cada lição tem uma condição que dá para ler e testar; mesmo estado, mesma dica. O guia só
  guarda contagens e dias, num arquivo à parte, e só conta o que nenhuma lição conseguiria deduzir dos dados.
- **A fatura guardada manda** (1.5, issue #3): o banco fecha em dias que variam, então a regra da data é só uma sugestão. Editar não
  recalcula; a pessoa escolhe a fatura quando precisa.
- **"Ajustar total" é um lançamento à vista**, não um número escondido: quem olha a fatura vê o ajuste e pode apagá-lo; os totais
  continuam sendo sempre a soma do que está lançado.
- **O fim do mês real, sem cenários** (21/11/2026, pedido do Hanry): o número do mês passou a ser renda − despesas com só o
  que já aconteceu e o que é fixo. A previsão por cenários continua no motor (categorias, o ano, as metas), mas o número do
  mês não estima nada: é uma conta que a pessoa confere linha por linha e que só cai conforme as despesas entram.
- **O Geral é uma linha de `budgets`** (código de categoria 0) e não uma tabela ou um arquivo à parte: vai e volta no backup,
  fica separado no modo de teste e sai com "Apagar todos os dados" sem migração; as versões antigas simplesmente não o mostram.
- **Central de avisos com um destaque só** (DS-PSI): a lista de avisos e as percepções saíram do meio do Início e de
  Análises; o sino conta o que é importante e novo, e o Início mostra no máximo um destaque. O "visto" é só o HMAC da chave do
  aviso (RF-SEG-02), como no motor.
- **Cor pastel só onde há prioridade** (efeito de isolamento): se tudo é colorido, nada chama o olho; o tom nunca é o único
  sinal (sempre há ícone ou texto), e a profundidade continua.
- **Dados de exemplo escalados por moeda** com fatores inteiros (as contas dos exemplos continuam batendo); real, dólar, euro,
  libra e as outras de valor parecido ficam com os mesmos números.
- **Widget com o Jetpack Glance** (1.7, PRC-07, aprovado pelo Hanry na DLA de 23/11/2026 "só se o F-Droid não impedir"):
  escrever o widget à mão (RemoteViews e um layout XML por tamanho) seria muito mais código para manter, e o Glance é do
  próprio Android (AndroidX, Apache-2.0, sem rede, sem código nativo). Conferido em 23/11/2026 com o fdroidserver 2.4.5: o
  verificador do código (`scanner.scan_source`, o mesmo que o servidor do F-Droid roda antes de compilar; com o Firebase
  posto de propósito numa cópia ele reclama, então a conferência é de verdade) e o do APK (`fdroid scanner`) sem nenhum
  problema; as mesmas permissões e as mesmas bibliotecas nativas da 1.6; 6 módulos novos, todos `androidx`. O APK cresce
  ~0,8 MB (o Glance traz ~960 layouts prontos). A lista de assinaturas mais nova (`-r`, em fdroid.gitlab.io) não abre
  daqui: o verificador usou a que vem com ele. Repetir a conferência ao trocar a versão do Glance (`docs/fdroid/COMO-ATUALIZAR.md`).
- **O widget mostra os valores mesmo com o bloqueio e com "Esconder valores"** (decisão do Hanry, 23/11/2026): pôr um widget
  na tela é escolher a conveniência. Por isso ele nunca abre nada por fora do bloqueio (tocar abre o app, que pede o
  desbloqueio) e a tela de editar só mostra escolhas, nunca dados. Sempre os dados de verdade, como os avisos.
- **Bloqueio por tempo** (1.7, issues #6 e #7): Na hora, 1, 5 ou 15 minutos; o padrão continua 1 minuto (o de sempre). Voltar
  do que o próprio Cryo abriu (escolher um arquivo, o navegador do modelo de voz, compartilhar) tem 5 minutos de folga, senão
  "Na hora" pediria o desbloqueio no meio de uma importação. O **modo privacidade** é o `FLAG_SECURE` (print e gravação
  saem pretos); no Android 12 ou anterior ele vem ligado com o bloqueio, porque ali não existe outro jeito de esconder a
  miniatura de Recentes (`setRecentsScreenshotEnabled` é do Android 13).
- **Arrastar entre as abas** (1.7): só o gesto claramente de lado (1,5 vez mais de lado que para cima) e nunca nos 48 dp de
  cada borda, que são do gesto de voltar do Android; listas e gráficos que arrastam de lado ficam fora (`noTabSwipe`).
- **A arrumação de cada tela é um texto curto** ("a,-b,c": a ordem e os escondidos) numa chave do DataStore por tela e no
  backup (`"layout"`), sem migração do banco. Um bloco novo de uma versão futura entra logo depois do vizinho de sempre, e
  pelo menos um bloco fica à vista.
- **A cor do tema gerada de uma cor só** (1.8, LA9): o tom e a intensidade no OKLCH (no CIELAB um azul claro puxa para o roxo)
  e a claridade na L* da CIE (o contraste depende só dela, então qualquer cor dá texto legível, como no Material 3). O Gelo
  continua a paleta feita à mão; quem nunca escolheu fica com o que tinha (nada muda sozinho na atualização). A cor fica nos
  ajustes, fora do backup, como o claro e o escuro.
- **O ícone pelo `activity-alias`** (1.8, LA10): o Android não deixa um app pintar o próprio ícone. Um atalho por ícone, só um
  ligado; a troca acontece quando a pessoa sai do app (no meio do uso, alguns celulares fecham a tela de um atalho
  desligado), nunca sem uma escolha dela, e o app avisa. Com as cores do papel de parede, o ícone fica como está.
- **O widget com o fundo como imagem** (1.8, LA11): o Glance não tem degradê; uma imagem pequena esticada dá o degradê em
  qualquer Android (no 8 a 11, já com os cantos). O mesmo no claro e no escuro, como o widget do clima.
- **"Animações do app" só no movimento do Cryo** (1.8, RF-TEM-05): as telas, os números, as barras, os anéis e os blocos
  seguem a chave; o que é do próprio Android (o toque, as folhas, as chaves) segue o "Remover animações" do sistema (trocar
  a escala de animação do app inteiro exigiria um "recomposer" próprio, que os testes não controlam).
- **As festas desenhadas pelo app** (1.8, LA12): sem biblioteca nem arquivo de animação (como o passeio); os sons
  sintetizados pelo `make_sounds.py`, só os dois novos (os outros ficam byte a byte); o Papai Noel em horas sorteadas por
  pessoa e por dia (um número guardado no aparelho), no máximo duas vezes; o ícone de época começa desligado.
- **O funil escorre** (1.7, LA4: "mais com cara de funil, saltado e clicável"): a boca é o dinheiro do mês e cada faixa
  estreita pelo que saiu para um destino, até o que sobrou; de onde o dinheiro veio fica em pílulas acima. Faixas com
  sombra, lado mais escuro e brilho (o "saltado"), e cada uma afunda um pouco ao toque.

Correções da primeira revisão da 1.3 (todas feitas e conferidas na revisão final): pagamento de fatura importado duas vezes; chaves
globais escondendo movimentações; ano errado em datas sem ano; vazamentos no relatório anônimo (cabeçalhos, nome do arquivo);
exemplos e backups de teste chegando aos dados de verdade; marcação de linha que sobrevivia à troca de conta; sinais e tipo de
extrato errados em PDF sem sinal; erro ao recriar dados de exemplo duas vezes; categoria de despesa salva em linha de receita;
toques seguidos recalculando a partir de estado velho; desfazer sem tratamento de erro; relatório grande demais para compartilhar;
bloqueio que jogava a pessoa de volta ao Início; falta de aviso de modo de teste fora das abas; textos ("1 toque", "Entrou").

Correções da revisão final (01/11/2026): diálogos e menus abertos por cima do
bloqueio; Voltar e teclado chegando ao app bloqueado; miniatura de Recentes com os dados; "Marcar todas" marcando pagamento de
fatura sem cartão (agora avisa); PDF que marca só as entradas; "-" do saldo negativo colado no valor do PDF; saldo negativo
decidindo os sinais de um PDF sem sinais; mesmo período em outro formato entrando em dobro; parcela seguinte escondida como já
importada; fatura com valor em dólar e nome do titular (C6); OFX com linhas de saldo e valor zero; fatura real tomada por
exemplo; aviso de conta abrindo os dados de teste; troca de dados com a tela fora de vista; cópia do relatório completo sem
confirmação; caixa de marcar da conferência sem descrição para leitores de tela; plural de "arquivos de exemplo salvos".

## 14. Roadmap (prioridades do Hanry)

1. **1.3** e **1.4**: publicadas no GitHub (06/11/2026); receita do F-Droid atualizada (!56186, 07/11/2026): acompanhar a 1.4 na loja.
2. **1.5**: publicada no GitHub (16/11/2026); não vai para o F-Droid. **1.6**: publicada no GitHub (Releases de 22/11/2026); entra no F-Droid quando o merge request da receita for aceito. **1.7**: publicada no GitHub (23/11/2026); no F-Droid pelo !58818 (a 1.6 ficou de fora: não reproduziu). **1.8**: publicada no GitHub (03/12/2026); no F-Droid pelo robô (não precisa de merge request). **1.9**: publicada no GitHub (04/12/2026); no F-Droid pelo robô (não precisa de merge request); a LA11 passou para a 2.0.
3. Revisão das traduções por quem fala cada língua (RF-LNG-08).
4. **2.0** (em desenvolvimento desde 04/12/2026, pronta para o teste do Hanry em 09/12/2026 e salva no GitHub em 10/12/2026, no branch `versao-2.0`, sem merge nem Release; PRD 11.1f, 3.70 e 3.71; lista fechada e DLA aprovada): Contas fixas e o sino sem travar (LA1, feita), a calculadora no campo
   de valor (LA2, feita), as contas a receber ("Me devem", LA3, feita), mais categorias e ícones com o emoji do teclado como ícone (a LA11 da 1.9, RF-AJU-15 e
   16; LA4, feita), as correções das auditorias dos backups 4 e 6 (ERR-090 a ERR-100, feitas) e
   o "Aprender o Cryo" animado (a prévia aprovada em 05/12/2026; 11 das 21 lições, decisão do Hanry de 09/12/2026). **2.1**: a UPIE (o motor que entende o que aconteceu com o dinheiro, documento do
   Hanry de 03/12/2026, `docs/UPIE.md`) e o Motor de Seleção (o seletor), só os dois ("A 2.1 continua só UPIE e Motor de
   Seleção", 09/12/2026). **2.2**: as outras 10 demonstrações do "Aprender o Cryo" (a das metas já pronta, no backup 24). **Em stand-by**: o XPENC (sem o arquivo de teste) e o Cryo para
   iPhone na AltStore PAL. Ideias para depois: corrigir o saldo de uma conta, escolher vários lançamentos, dívida quitada
   como momento, as lições que ficaram fora do guia, corrigir um número no meio do valor (em todos os campos de valor) e
   anotar "Me devem" por frase e por voz.
5. Importação: aprender os formatos dos bancos que o Hanry usa (com relatório anônimo, nunca o arquivo real).

## 15. Arquivos de referência

| Arquivo | Para quê |
|---|---|
| `docs/PRD.md` | **Documento de requisitos: manda em tudo** (catálogo de telas e requisitos, design system, processo) |
| `docs/ERROS.md` | **Biblioteca de erros já corrigidos (lei)**: ler antes de mexer; cada linha tem o teste que guarda. O passo a passo de cada tipo de trabalho, tirado desses erros, é o **livro de receitas** (PRD 11.8a, REC-01 a REC-10) |
| `docs/UPIE.md` | O documento da UPIE (o motor que entende o que aconteceu com o dinheiro, para a 2.0), do Hanry |
| `README.md` | Apresentação pública (GitHub), em inglês; as outras 9 línguas em `docs/readme/` |
| `CHANGELOG.md` | Novidades de cada versão, em inglês (em português: `docs/CHANGELOG.pt-BR.md`) |
| `docs/VISUAL.md` | Guia visual: cores, tipografia, componentes, telas, textos |
| `docs/IMPORTACAO.md` | Importação de extratos e modo desenvolvedor (para usuários e programadores) |
| `docs/visual/` | Imagens atuais das telas (as do guia visual) |
| `docs/fdroid/io.github.h3yk0.cryo.yml` | Cópia da receita publicada no F-Droid |
| `fastlane/metadata/android/` | Textos e imagens da página do F-Droid, nas 10 línguas |
| `app/schemas/` | Schemas do Room (não apagar: as migrações dependem deles) |
