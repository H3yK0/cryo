# Cryo — guia visual

Como o Cryo é e deve continuar parecendo: cores, letras, formas, componentes, telas e o jeito de escrever.

> Este guia é um anexo do **[PRD](PRD.md)** (seções 9 e 10, códigos DS-, TXT- e ACS-). Ele detalha as regras de lá; em caso de
> conflito, vale o PRD. A direção visual 2.0 (1.4: organização de app de banco, cores do Cryo) está no PRD, seção 9.1; a
> **profundidade** (1.5: cartões sobre fundo agrupado, sombras suaves, volume, vibração) na seção 9.9.
As imagens ficam em [`docs/visual/`](visual/) e são as telas reais do app (geradas pelos testes, com dados de exemplo).

<p>
  <img src="visual/inicio.png" width="24%" alt="Início, tema claro">
  <img src="visual/inicio-escuro.png" width="24%" alt="Início, tema escuro">
  <img src="visual/inicio-material-you.png" width="24%" alt="Início com as cores do papel de parede">
  <img src="visual/importar-conferencia.png" width="24%" alt="Conferência de extrato importado">
</p>

---

## 1. Personalidade

**"Seu dinheiro, claro como gelo."** O visual segue essa ideia:

- **Claro e calmo**: fundo limpo, muito respiro, cantos arredondados, uma cor de destaque. Nada piscando, nada agressivo.
- **Número em primeiro lugar**: o valor que importa é o maior elemento da tela (saldo no Início, valor no lançamento).
- **Uma ação principal por tela**: botão grande e fixo embaixo ("Importar 11 movimentações", "Salvar", "Escolher arquivo").
- **Explica em vez de esconder**: cada aviso diz o que aconteceu e o que fazer, em português simples.
- **Respeita a privacidade**: o olho no Início esconde todos os valores (`R$ ••••`); nada de dados sensíveis em notificações.
- **Material You de verdade**: no Android 12 ou mais novo, as cores acompanham o papel de parede (pode desligar em Ajustes › Aparência).
- **Peso de app bem construído** (1.5): cada coisa tem matéria. Cartões pousam sobre o fundo com sombra suave, o botão principal
  e os atalhos têm volume, a luz vem de cima, os toques respondem com mola e uma vibração leve (seção 4.1).

## 2. Cores

### 2.1 De onde vêm

1. **A cor do tema** (1.8, RF-TEM-01, Ajustes › Aparência › Cor do tema), uma de três:
   - **Cores do papel de parede** (Material You, Android 12+): `dynamicLightColorScheme` / `dynamicDarkColorScheme`. É o que
     fica para quem nunca escolheu nada e tinha a chave antiga ligada (o padrão no Android 12+).
   - **Uma das 10 cores prontas**: Gelo (a paleta feita à mão da seção 2.2, o padrão em Android 8 a 11), Oceano, Menta,
     Floresta, Lavanda, Ameixa, Rosa, Coral, Âmbar e Grafite.
   - **Uma cor livre**, escolhida pelo tom (0–360°) e pela intensidade.
   Fora o Gelo e o papel de parede, o esquema inteiro (claro e escuro) sai de uma cor só (`ui/theme/Seed.kt`): o **tom** e a
   **intensidade** no OKLCH (o tom não puxa para o roxo no claro, como no CIELAB) e a **claridade** de cada peça na L* da CIE,
   como o Material 3: o botão na 40 (claro) ou na 80 (escuro), o texto dele na 100 ou na 20, os fundos na 94–100 ou na 4–22.
   Como o contraste só depende da claridade, qualquer cor dá texto legível (4,5:1 ou mais; `ThemeSeedTest` confere as 10
   prontas e mil cores sorteadas). Os fundos claros da cor ("destaque") ficam com a intensidade contida, para uma cor livre
   bem viva não virar neon. Com a cor do Gelo, a conta refaz a paleta feita à mão quase igual.
2. **Cores de significado** (`CryoColors`, `CryoTones`, `CryoHeat`): entrada, saída, atenção, os tons de prioridade e o
   calendário de calor. **Não mudam** com a cor do tema nem com o papel de parede, para o verde e o vermelho sempre quererem
   dizer a mesma coisa (RF-TEM-02).
3. **O que acompanha a cor do tema** (RF-TEM-04): o cabeçalho do Início e a profundidade (o degradê nas claridades 30 → 55, o
   brilho e a sombra puxando para a cor), as ilustrações (`ArtColors`: o azulejo, o fundo, a tinta e o gelo; o dourado, o
   verde e o vermelho não mudam), o selo do app, o bloqueio, a apresentação, a tela de editar o widget e o widget.

Nunca usar cor fixa (`Color(0xFF…)`) direto numa tela: sempre `MaterialTheme.colorScheme.*` ou `CryoTheme.colors.*`.
A exceção são as cores que a própria pessoa escolhe para categorias, contas e metas (paleta da seção 2.4).

### 2.2 Paleta "gelo"

| Papel | Claro | Escuro |
|---|---|---|
| primary / onPrimary | `#00677F` / `#FFFFFF` | `#5FD4FD` / `#003543` |
| primaryContainer / on | `#B8EAFF` / `#001F28` | `#004D61` / `#B8EAFF` |
| secondary / onSecondary | `#4C626B` / `#FFFFFF` | `#B3CAD4` / `#1E333C` |
| secondaryContainer / on | `#CFE6F1` / `#071E26` | `#354A53` / `#CFE6F1` |
| tertiary / onTertiary | `#5B5B7E` / `#FFFFFF` | `#C3C3EB` / `#2D2D4D` |
| tertiaryContainer / on | `#E1DFFF` / `#181837` | `#434465` / `#E1DFFF` |
| error / onError | `#BA1A1A` / `#FFFFFF` | `#FFB4AB` / `#690005` |
| errorContainer / on | `#FFDAD6` / `#410002` | `#93000A` / `#FFDAD6` |
| background = surface / on | `#F6FAFD` / `#171C1F` | `#0F1417` / `#DFE3E6` |
| surfaceVariant / on | `#DBE4E8` / `#40484C` | `#40484C` / `#BFC8CC` |
| outline / outlineVariant | `#70787D` / `#BFC8CC` | `#8A9296` / `#40484C` |
| surfaceContainerLowest → Highest | `#FFFFFF` `#F0F4F7` `#EAEEF1` `#E4E9EC` `#DFE3E6` | `#0A0F11` `#171C1F` `#1B2023` `#262B2E` `#303538` |

### 2.3 Cores de significado (`CryoTheme.colors`)

| Significado | Claro (cor · container · texto no container) | Escuro |
|---|---|---|
| **Entrada** (`income`) | `#1B6D2F` · `#B6F2BB` · `#002109` | `#8BD893` · `#00531C` · `#B6F2BB` |
| **Saída** (`expense`) | `#B3261E` · `#FFDAD6` · `#410002` | `#FFB4AB` · `#93000A` · `#FFDAD6` |
| **Atenção** (`warning`) | `#8A5100` · `#FFDCBE` · `#2C1600` | `#FFB870` · `#693C00` · `#FFDCBE` |

Como usar:
- **Entrada** sempre verde com `+`. **Saída** em listas fica na cor normal do texto, com `−` (lista toda vermelha cansa e assusta);
  nos resumos ("Saiu R$ 1.502,55") e quando algo estoura (orçamento, fim do mês no vermelho), vermelho.
- **Avisos** (conta vencendo, linha que parece repetida): `warningContainer` + `onWarningContainer`.
- **Erros** (arquivo que não abriu, linhas que vão duplicar): `errorContainer` + `onErrorContainer`.
- **Informação neutra** (sinais invertidos na fatura, versão anônima do relatório): `secondaryContainer`.
- **Modo de teste** (modo desenvolvedor): `tertiaryContainer` + ícone de frasco (`Science`), em qualquer lugar onde apareça.
- Nunca depender só da cor: sempre há sinal (`+`/`−`), ícone ou texto junto.

**Tons por prioridade** (`CryoTheme.tones`, DS-TOM, 1.6): fundos pastel para blocos e cartões inteiros, cada um com a cor do
texto e a do destaque (contraste de 4,5:1 ou mais). Não mudam com o papel de parede: são significado, como o verde e o vermelho.

| Tom | Claro (fundo · texto · destaque) | Escuro |
|---|---|---|
| **Alerta** (`alert`) | `#FBE7E6` · `#561716` · `#BF3A35` | `#3B2324` · `#FFDAD7` · `#FF8C86` |
| **Atenção** (`attention`) | `#FFF0DC` · `#4A2A00` · `#A86200` | `#3A2D1B` · `#FFE1BF` · `#FFB866` |
| **Bom** (`good`) | `#E2F3E5` · `#123B1C` · `#2B7A3B` | `#1D3323` · `#CAEFD1` · `#88D898` |
| **Informação** (`info`) | `#E2F0F7` · `#0D3747` · `#1C7595` | `#1A2F39` · `#CFEAF6` · `#7DCDE9` |

Só onde há prioridade: no máximo um ou dois blocos com tom por tela; o resto fica no cartão neutro (se tudo é colorido, nada
chama o olho). A profundidade continua (sombra e fio de luz).

### 2.4 Paleta para itens (`data/DefaultData.kt` › `Palette`)

20 cores para categorias, contas, cartões, metas e investimentos, todas legíveis no claro e no escuro:

`#E53935` `#D81B60` `#8E24AA` `#5E35B1` `#3949AB` `#1E88E5` `#039BE5` `#00ACC1` `#00897B` `#43A047`
`#7CB342` `#C0CA33` `#FDD835` `#FFB300` `#FB8C00` `#F4511E` `#6D4C41` `#757575` `#546E7A` `#26A69A`

Elas aparecem em **bolinhas com ícone** (`IconBadge`): fundo da cor com 16% de opacidade (28% no escuro) e o ícone na cor um
pouco mais escura (mais clara no escuro).

**Ícone da categoria (2.0).** Sempre pelo `CategoryBadge`: um dos 84 ícones do Cryo (10 grupos na folha "Escolher o
ícone") ou um **emoji do teclado no filtro B**: as partes escuras com a cor inteira e as claras mais transparentes
(transparência = 1 − 0,62 × a claridade), recortado rente e do tamanho e do peso dos outros ícones, na cor da categoria.
Assim um emoji nunca fica colorido no meio dos ícones do app. Sem desenho possível, o ícone padrão (três pontinhos).

### 2.5 Marca

- Gradiente da marca: `#0A4F66` → `#29B6D6` (diagonal). Usado no ícone e na imagem de destaque da loja.
- **Dourado da marca** (1.5, `CryoTheme.colors.gold` / `goldDeep`): `#F0A81E` / `#B9780A` (claro), `#FFC94D` / `#B9780A` (escuro);
  no ícone, degradê `#FFD866 → #F0A81E`. É a cor do símbolo: **nunca** usar para entrada ou saída de dinheiro (verde e vermelho
  continuam sendo só isso).
- Cabeçalho do Início (1.5): degradê `#0A4F66 → #168FAD` (o do ícone), com brilho suave atrás do saldo.
- `brand_dark` `#0B5C73`, `brand_light` `#22A6C9`. Fundo da janela antes do app desenhar: `#F6FAFD` / `#0F1417`.

## 3. Letras

Fonte do sistema (Roboto, padrão do Material 3) com ajustes em `Theme.kt`:

- **SemiBold** em `display*`, `headline*`, `title*` e `labelLarge`.
- **Números tabulares** (`fontFeatureSettings = "tnum"`) em quase todos os estilos: os dígitos têm a mesma largura e os valores
  ficam alinhados em colunas.

| Uso | Estilo |
|---|---|
| Valor sendo digitado (campo de valor) | `displaySmall` |
| Saldo do Início | `displaySmall` (com auto-ajuste para caber) |
| Título de tela de passo ("Traga as movimentações do seu banco") | `headlineSmall` |
| Título de seção ("Últimas movimentações") | `titleMedium` |
| Título de cartão, cabeçalho de grupo | `titleSmall` (cor `primary` nos cabeçalhos de Ajustes) |
| Linha de lista (descrição) | `bodyLarge` |
| Subtítulo de linha (data · categoria) | `bodySmall` em `onSurfaceVariant` |
| Rótulo de campo ("Para onde vão", "Categoria") | `labelLarge` em `onSurfaceVariant` (`FieldLabel`) |
| Etiquetas ("recomendado", status) | `labelSmall`/`labelMedium` |

Valores usam `MoneyText`: uma linha só, diminui sozinho até 10 sp para caber, respeita "esconder valores".

## 4. Formas e espaços

**Cantos** (`CryoShapes`): extraSmall 8 dp · small 12 · **medium 16** (banners, campos, caixas) · **large 24** (cartões) · extraLarge 32.
Listas agrupadas: 20 dp na primeira e na última linha. Cabeçalho do Início: 28 dp embaixo.

**Espaços** (múltiplos de 4): 4 · 8 · 12 · 16 · 20 · 24 · 32.
- Margem lateral: **16 dp** em listas, **20 dp** em formulários, folhas e telas de passo.
- Entre seções: 16–24 dp. Dentro de cartão: 16 dp.
- Botão principal: **56 dp** de altura, largura total. Botão secundário (contorno): 52 dp.
- Bolinha de ícone: 40 dp (44 na grade de categorias, 64 no topo das telas de passo, 72–88 em estados vazios e bloqueio).
- Ícones: 24 dp; 18 dp dentro de chips; 20 dp em banners.
- Toque: tudo que é clicável tem pelo menos 48 dp.

### 4.1 Profundidade (DS-PROF, 1.5)

A ideia: o app parece feito de **matéria leve sob uma luz que vem de cima**, como os apps bem acabados do iPhone. Nada de bordas
escuras nem sombras duras: a profundidade vem de contraste suave entre o fundo e o que está em cima dele.

| Camada | Claro | Escuro |
|---|---|---|
| Fundo da tela ("agrupado", `depth.grouped`) | `surfaceContainer` (cinza-gelo) | `surfaceContainerLowest` (quase preto) |
| Cartão (`depth.card`) | `surfaceContainerLowest` (branco) | `surfaceContainer` (grafite) |
| Sombra (`depth.shadow`) | azul-petróleo 12% (`#1F0A3A4A`) | preto 60% |
| Fio de luz (`depth.highlight`) | — (o branco já basta) | branco 12% na borda de cima |

- **Cartões** (`Modifier.depthCard()`): cantos 24 dp, margem 16 dp, 18 dp por dentro; duas sombras (uma larga e difusa, 18 dp
  de raio e 6 dp para baixo; uma curta de contato, 2 dp). `lifted = false` para itens apagados (metas arquivadas).
- **Listas** (Extrato, histórico de conta, cartão e dívida): uma folha só, com cantos apenas na primeira e na última linha
  (`Modifier.groupedRow(i, total)`), como as listas agrupadas do iPhone.
- **Volume** (`Modifier.raised()`): degradê vertical (mais claro em cima), fio de luz branco e sombra da própria cor. Usado no
  **botão principal** (`CryoButton`, sombra colorida da cor `primary`) e nos **atalhos** do Início. Botões secundários e de apagar
  ficam sem volume: o volume chama para a ação principal.
- **Barras elevadas**: barra de abas e barra de ação fixa (`BottomBarSurface`) na cor dos cartões, com sombra para cima.
- **Molas**: toques encolhem com mola (amortecimento 0,55); com "Remover animações", nada se move.
- **Vibração** (`rememberHaptics()`): `confirm` (salvar, importar: todo `CryoButton`), `toggle` (interruptores), `tick` (abas,
  segmentos, página do passeio), `tap` (atalhos). Usa o `HapticFeedback` do sistema, que segue o ajuste do celular e **não pede
  permissão**.
- **Números**: saldos em `SemiBold`, algarismos de largura igual e `displaySmall` com espaçamento levemente fechado (−0,5 sp).
- Com **Material You**, as mesmas regras valem sobre as cores do papel de parede (o cabeçalho usa um degradê da cor `primary`).

## 5. Como as telas são montadas

- **Barra de abas** (4, desde a 1.4): Início · Extrato · Planejar · Análises. A Carteira abre pelo Início.
  Ícones: `Home`, `ReceiptLong`, `EventNote`, `Insights` (estilo Rounded).
- **Início** (2.0, profundidade na 1.5, blocos na 1.6): cabeçalho em degradê que pousa sobre a tela (`HomeHeader`: a bolinha do
  perfil, saudação, data, o **sino** da central de avisos com o número dos novos, o olho, saldo, patrimônio e o anel da saúde;
  cantos de baixo 28 dp e sombra), atalhos redondos com volume, campo de registro rápido em pílula, **no máximo um destaque** (o
  aviso mais importante e novo, com ×), o mês num cartão largo na cor do resultado e o resto em **blocos de duas colunas**
  (cartões, contas, orçamentos, dívidas, investimentos, metas); as últimas movimentações em lista.
- **Central de avisos** (1.6): três grupos com título (Precisa de atenção, Nos próximos dias, O Cryo percebeu), cada aviso num
  cartão na cor da prioridade, com o ícone num círculo do tom e a setinha para a tela certa.
- **Ajustes** (1.5): grupos em cartões, como os Ajustes do iPhone; em Sobre, o ícone do app (`CryoBadge`) ao lado do nome.
- **Passeio "Como usar o Cryo"** (RF-TOUR): 5 páginas com uma ilustração animada em cima (cartão `surfaceContainerLow`, cantos
  28 dp, montada com os próprios componentes), título `headlineSmall`, texto `bodyLarge` em `onSurfaceVariant`, pontos de página e
  botão de 56 dp embaixo; "Pular" no topo no primeiro uso. Aparece depois das boas-vindas e em Ajustes › Sobre.
- **Telas internas**: `CryoTopBar` com seta de voltar e título; conteúdo rolando; **ação principal fixa embaixo**
  (`BottomBarSurface` + `CryoButton` de 56 dp, com `navigationBarsPadding()` e `imePadding()`).
- **Edição rápida**: `ModalBottomSheet` aberto por inteiro (`skipPartiallyExpanded = true`), título `titleLarge`, campos, botão
  principal e "Cancelar" contornado.
- **Passo a passo** (ex.: importação): bolinha 64 dp com ícone, título `headlineSmall`, texto explicativo, cartões, botão fixo.
- **Confirmação**: `ConfirmDialog`, título em forma de pergunta, texto com a consequência, botão com o verbo.
- **Tela inteira, de ponta a ponta** (edge-to-edge): barras do sistema transparentes; `Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0))`.
- **Modo de teste**: faixa `tertiaryContainer` acima da barra de abas ("Modo de teste: dados de exemplo · Sair") e avisos nas telas de importação.
- **Bloqueio**: tela própria no lugar do app (ícone do Cryo, `CryoBadge`, "Cryo bloqueado", botão "Desbloquear"). Aparece e
  some **sem animação** (DS-MOV-10).

### 5.1 Movimento (DS-MOV)

Suave e com propósito: o movimento mostra de onde a tela veio, para onde foi e o que mudou. Tudo vem de
`ui/components/Motion.kt`.

| O quê | Como | Tempo |
|---|---|---|
| Abrir uma tela interna | Desliza 1/10 da largura da direita, com fade (eixo X) | 300 ms |
| Voltar | A tela sai para a direita; a de baixo volta da esquerda | 300 ms |
| Trocar de aba | "Fade through": some rápido (90 ms) e a nova aparece crescendo de 94% a 100% | 300 ms |
| Barra de abas | Some e volta com a altura animada, junto com a troca de tela | 300 ms |
| Saldo e patrimônio do Início | Contam até o novo valor quando mudam (na primeira vez aparecem prontos) | 600 ms |
| Barras de uso, previsão, rosca, barras dos meses | Crescem / se desenham ao aparecer; vão até o novo valor quando mudam | 600–900 ms |
| Extrato | O que entra, sai ou muda de dia desliza e aparece com fade (`animateItem`) | padrão |
| Atalhos do Início e botão principal | Encolhem (92% e 97%) enquanto o dedo está neles e voltam com mola (1.5) | mola |
| Apresentação | Passos deslizam para a frente ou para trás; barra de progresso anda suave; campos do cartão abrem com a altura animada | 300 ms |
| Passeio | Cada página tem uma linha do tempo de 2,8 s que começa quando a página para na tela e termina no quadro final | 2,8 s |
| Arrastar entre as abas (1.7, RF-GES) | A tela segue um quarto do dedo; ao soltar (80 dp ou um gesto rápido), a vizinha entra pelo lado do dedo, com fade (`Motion.swipeEnter`/`swipeExit`); se não chegar lá, a tela volta ao lugar | 300 ms |
| Organizar a tela (1.7, RF-ORG) | O bloco segurado sobe (sombra de 8 dp, fundo mais claro) e segue o dedo; os outros deslizam para abrir espaço | mola |

Curvas: "emphasized" do Material 3 (`Motion.Emphasized`, `EmphasizedDecelerate` para entrar, `EmphasizedAccelerate` para sair).

Regras: **nada infinito** (conferido por `PrdConformanceTest`); só as APIs de animação do Compose, nunca `delay()` para
animar; com **"Remover animações"** do Android, tudo aparece direto no estado final (`animationsOn()`).

## 6. Componentes

Estão em `ui/components/` (Common.kt, Inputs.kt, Charts.kt, Sections.kt, Motion.kt, Depth.kt). Antes de criar algo novo, procure aqui.

| Componente | Para quê | Detalhes |
|---|---|---|
| `CryoCard` | Agrupar conteúdo | Cartão com profundidade (`depthCard`), cantos 24 dp, 16 dp por dentro; pode ser clicável |
| `CryoButton` | Botão principal (1.5) | Mesmos parâmetros do `Button`; volume, sombra colorida, mola e vibração. **Nenhum `Button(` direto nas telas** (conferido por `PrdConformanceTest`) |
| `CryoBadge` | O ícone do app dentro do app (1.5) | Apresentação, bloqueio, Ajustes › Sobre; com sombra suave |
| `BottomBarSurface` | Barra da ação principal fixa (1.5) | Cor dos cartões, sombra para cima |
| `depthCard` / `groupedRow` / `raised` | Profundidade (1.5) | Seção 4.1 |
| `rememberHaptics` | Vibração ao toque (1.5) | `confirm`, `reject`, `toggle`, `tick`, `tap` |
| `IconBadge` | Ícone de categoria, conta, cartão | Círculo 40 dp, cor da paleta com transparência |
| `MoneyText` | Qualquer valor | Na moeda e no formato do app (R$ 1.234,56 · $1,234.56 · ¥1,235), sinal opcional, auto-ajuste, "esconder valores" |
| `TxRow` | Linha de movimentação | Bolinha + título + "data · categoria · conta" + valor |
| `SectionTitle` | Título de seção com ação ("Ver análises") | `titleMedium` |
| `Banner` | Aviso, erro, dica | Ícone 20 dp + texto, cantos 16 dp, cor pelo tipo (seção 2.3) |
| `Pill` | Status curto ("Paga", "Atrasada") | Cápsula `labelMedium` |
| `EmptyState` | Lista vazia | Círculo 72 dp `secondaryContainer`, título, explicação, ação |
| `UsageBar` | Uso de orçamento, progresso | 10 dp; cor normal, âmbar a partir de 80%, vermelho a partir de 100%; cresce ao aparecer |
| `CryoSection` | Seção (2.0; cartão na 1.5) | Cartão com título `titleMedium` + "›" e conteúdo; margem 16 dp, 18 dp por dentro |
| `CryoListRow` / `FlatItem` / `HeroBlock` | Linhas e destaques | `FlatItem` e `HeroBlock` são cartões (1.5); `CryoListRow` vive dentro de um cartão |
| `Shortcuts` / `Shortcut` | Atalhos do Início | Círculo 64 dp com volume (`raised`), ícone `primary`, rótulo `labelMedium`; encolhe com mola e vibra |
| `HomeHeader` | Cabeçalho do Início | Degradê do ícone (`depth.headerStart → headerEnd`) com brilho atrás do saldo, cantos de baixo 28 dp e sombra; saldo `displaySmall` que conta até o novo valor |
| `InfoCard` | Aviso discreto | Cartão com profundidade, cantos 24, ícone colorido pelo tipo |
| `PageDots` | Pontos de página (passeio) | Pontos de 8 dp; o atual vira pílula de 24 dp na cor `primary`; lido como "Página 2 de 5" |
| `Motion` | Tempos, curvas e transições | Seção 5.1 |
| `ScoreRing` | Nota de 0 a 100 (saúde financeira, 1.5) | Anel que se desenha ao aparecer; número no meio; cor pela faixa da nota |
| `ProjectionChart` | Saldo dos próximos meses (1.5) | Faixa clara (8 em cada 10 cenários), linha do mais provável, ponto no dia mais apertado; o zero só entra na escala quando o saldo chega perto dele |
| `HealthCard`, `ProjectionCard`, `RecurringCard`, `AnomaliesCard` | Cartões do motor em Análises (1.5) | Em `ui/screens/EngineScreens.kt`; cada um com "Como cheguei" em texto pequeno |
| `CryoTopBar` | Barra de título | Voltar + título + ações |
| `ConfirmDialog` | Confirmar algo importante | Pergunta, consequência, verbo |
| `AmountField` | Digitar valor | Estilo caixa eletrônico: só números, centavos se ajustam sozinhos (1 → R$ 0,01); no canto, o botão da calculadora (2.0) |
| `CalculatorSheet` | Fazer uma conta no campo de valor (2.0) | Folha com a conta digitada e o resultado ao vivo; teclado de 4 colunas (os números, a vírgula ou o ponto da língua, + − × ÷, %, apagar, limpar), sempre da esquerda para a direita, também em árabe e hebraico; "Usar R$ X" só acende quando o resultado serve, com o porquê numa linha |
| `CategoryBadge` | Ícone da categoria em todo o app (2.0) | O `IconBadge` de sempre; com um emoji, o molde no filtro B em 46% do círculo, na cor do ícone |
| `IconPickerSheet` | Escolher o ícone da categoria (2.0) | `CryoSheet` com o título; no alto, o cartão "Usar um emoji" (campo, prévia de 56 dp e `CryoButton` "Usar este emoji"); depois os 10 grupos, cada um com o título e os ícones em círculos de 42 dp, o escolhido com o anel de 2 dp |
| `CategoryGrid` | Escolher categoria | Grade de 4 colunas, bolinha 44 dp, anel `primary` na escolhida |
| `SourceChips` / `AccountChips` | Escolher conta ou cartão | `FilterChip` com ✓ na escolhida |
| `DateChooser` | Escolher data | Chips "Hoje", "Ontem", "Outra data" (calendário) |
| `Segmented` | 2–3 opções | `SingleChoiceSegmentedButtonRow` |
| `SwitchRow` | Liga/desliga com explicação | Linha inteira tocável |
| `FieldLabel` | Rótulo de campo | `labelLarge`, 16 dp acima, 8 dp abaixo |
| `ChoiceRow` | Escolha única com explicação | Botão redondo + título + texto |
| `Stepper` | Número com − e + | Parcelas, dia do mês |
| `ColorChooser` / `IconChooser` / `EmojiChooser` | Personalizar itens | Círculos selecionáveis |
| Gráficos (`Charts.kt`) | Ver seção 8 | Desenhados à mão em Canvas, sem biblioteca; `ForecastChart` mostra a faixa do motor (1.5) |

### 6.1 Tela de eco (voz, 1.5)

A folha de voz (`ui/tx/VoiceSheet.kt`, RF-VOZ-08) segue o protótipo aprovado pelo Hanry em 09/11/2026:

- **Topo**: bolinha vermelha + "Ouvindo…" (ou "Preparando…", "Entendendo…", ✓ "Entendi") e, à direita, quem está ouvindo
  ("Whisper · só no celular" ou "Reconhecedor do celular").
- **Palavras**: grandes (headlineSmall, seminegrito); cada palavra nova entra subindo e passa da cor do Cryo para a cor do texto.
  Antes de a pessoa falar, um exemplo em cinza ("Fale como falaria com alguém: …").
- **Eco**: o microfone (círculo com volume, `raised`) cresce até 14% com a voz e tem um brilho em volta; cada sílaba solta um
  anel que se abre e some em 1,1 s (mais grosso e forte quanto mais alta a sílaba). Anéis só enquanto há voz. Tocar no
  microfone = "Pronto". Depois de "Entendi", o eco encolhe e o microfone fica verde com ✓.
- **Cartõezinhos** (`depthCard` em pílula): valor, categoria, cartão ou conta, data e parcelas, cada um saltando com mola.
  Com vários lançamentos, um cartão por lançamento (descrição, valor e o resto em cinza; tocar = ajustar).
- **Botões**: "Pronto" (CryoButton) e "Cancelar" enquanto ouve; depois, "Salvar · R$ 120,00" (ou "Salvar 2 lançamentos ·
  R$ 45,00"), "Ajustar" e "Falar de novo".
- "Remover animações": sem anéis, e palavras e cartõezinhos já no lugar. Imagens 58–62.

### 6.2a Blocos, resumo com setinha e tons (1.6, `ui/components/Tiles.kt`)

- **Bloco** (`CryoTile`, DS-COMP-27): quase quadrado (um pouco mais alto que largo, mínimo 148 dp), cantos de 24 dp, 12 dp
  entre eles, em grade de duas colunas (`TileRow`, a mesma altura nos dois). Em cima o ícone (ou a ilustração da meta) e a
  setinha (ou o anel de progresso); embaixo o título curto, **um número** e uma linha curta; barra de uso opcional. Com tom, o
  fundo fica pastel; sem tom, o cartão neutro. Tocar abre a tela completa ou a folha.
- **Botão-bloco** (`TileButton`): ações secundárias (planejar pela renda, painel do mês, o que se repete, metas arquivadas):
  ícone, título, uma linha e a setinha; deitado numa linha só, ou em pé (`stacked`) quando são dois lado a lado.
- **Resumo com setinha** (`Expandable`, DS-COMP-28): o título (e, se quiser, uma linha de resumo) com a setinha para baixo;
  tocar abre o conteúdo ali mesmo e a setinha gira. Toda explicação começa fechada ("Como cheguei nesse número", "Onde ficam
  seus dados", as contas pagas, as sugestões).
- **Aviso no tom** (`ToneNotice`): o ícone num círculo do destaque, o texto na cor do tom e a setinha (ou o × do destaque).
- **Anel de progresso** (`ProgressRing`): a meta, com a porcentagem no meio; cresce ao aparecer.
- **As partes de Planejar** (1.9, RF-PLA-01, `PlanParts` em `PlanScreens.kt`): uma fileira de caixinhas quadradas de cantos
  de 16 dp (o squircle dos blocos numa caixa pequena), 6 dp entre elas e 16 dp nas pontas: o ícone (24 dp, na cor do Cryo)
  e o nome embaixo, numa linha só (11 sp, sem espaço extra entre as letras; cresce com a fonte do celular até 1,3x). A
  escolhida fica cheia na cor do Cryo, com o ícone e o nome em branco. As cinco dividem a largura (as de nome comprido um
  pouco mais largas, todas da mesma altura); quando não cabem, cada uma fica do tamanho do nome e a fileira rola para o
  lado, sempre com a escolhida inteira à vista. Imagens 155–157 (`PlanPartsTest`).
- **Simular compras** (1.9, RF-SIM, `ui/screens/SimulateScreen.kt`): em cima, a **resposta** num cartão no tom dela (DS-TOM):
  o ícone num círculo (a calculadora no azul-gelo enquanto não há compra ligada, o visto na menta quando cabe, o alerta no
  rosa quando não cabe), a frase em destaque ("Cabe: no fim de novembro sobram R$ 312,40") e, embaixo, as linhas curtas
  (quanto dá por dia, "Em 2 parcelas no cartão, cabe", o aviso do mês que ainda não começou). Depois, "Compras simuladas":
  uma linha por compra num cartão (a bolinha da categoria, o nome, "onde · como · quando", a marca "Mandada para…" na cor do
  Cryo, o valor e a chave de ligar; tocar abre a folha). Por último, "Como cheguei nesse número" fechado (DS-EXP), com as
  tabelinhas "Sem as compras × Com as compras" (o negativo na cor de saída), os orçamentos (o que sobra na cor de entrada, o
  que passa na de saída) e o custo do parcelado (na cor de atenção; "o mesmo que à vista" na de entrada). "Adicionar uma
  compra" (`CryoButton`) fica fixo embaixo. A **folha da compra** (`CryoSheet`): o nome, o valor, "Como pagar" (as fichas
  das contas e dos cartões), as parcelas (− e +; no cartão, a fatura em que entra), o preço à vista, "Quando" (do mês de
  hoje até 23 à frente: a seta de voltar se apaga no mês de hoje) e a categoria; "Pôr na simulação" ou "Pronto" e, com
  valor, "Decidiu comprar?" com "Lançar" e "Virar conta fixa" (botões de contorno). O atalho **"Simular"** (a calculadora)
  fica logo depois de "Lançar" no Início, e o bloco-botão "Simular uma compra" em Planejar › Orçamentos. Imagens 159–161
  (`SimulateFlowTest`).
- **"Me devem"** (2.0, RF-DIV-10..14, `ui/screens/ReceivableScreens.kt`): no alto de Planejar › Dívidas, o `Segmented`
  "Eu devo | Me devem". Em "Me devem", o total **"A receber"** como o "Você deve" (o número grande, sem fundo colorido: o
  assunto é calmo) e, quando algo já voltou, a barra verde com "Já voltou R$ X (N%)". Cada pessoa num bloco (`FlatItem`): o
  ícone do aperto de mão na cor dela, o nome, o combinado numa linha ("Quando puder", "Combinado para 20/12", "R$ 100 por
  mês, no dia 10"), quanto falta receber à direita, a barra na cor dela e, embaixo, a pílula de como está (passou do dia no
  tom de **atenção**, perto do dia combinado no tom de **informação**, a parcela do mês que voltou na cor de entrada, em
  dia no neutro) e o botão "Recebi" (`FilledTonalButton`). Os recebidos e arquivados ficam fechados num "Recebidos e
  arquivados (n)", em linhas apagadas. O cadastro pergunta o dinheiro com o `Segmented` "Emprestei agora | É de antes" e o
  combinado com "Quando puder | Parcelas fixas"; na tela de cada pessoa, "Recebi" é o `CryoButton` e "Emprestei mais" e
  "Atualizar saldo" são botões tonais. No formulário de lançamento, a saída que vira "Emprestei" troca a categoria pelas
  fichas "Para quem" e uma linha de explicação, com o "Voltar a ser despesa" no alto. Imagens 170–174 (`ReceivablesFlowTest`).
- Imagens: 115–125 (`ScreensVisualTest`).

### 6.2b Organizar a tela, Ajustes do bloqueio e o widget (1.7)

- **"Organizar esta tela"** (`OrganizeButton`, um `TileButton` com o ícone de painel): o último item do Início, de Análises, de
  cada parte de Planejar e da Carteira. Abre a **folha de organizar** (`ArrangeSheet`, numa `CryoSheet`): o título, uma linha
  de explicação e uma linha de 56 dp por bloco, com a **alça** à esquerda (arrastar por ela não precisa segurar antes), o nome
  e o **olho** à direita (azul = à vista; riscado e o nome apagado = escondido). Segurar a linha também arrasta. Embaixo,
  "Voltar ao padrão" (texto) e "Pronto" (`CryoButton`). No Início são dois grupos: as partes da tela e os blocos da grade. A
  tela muda na hora, por trás da folha. Para o leitor de tela, cada linha tem "Subir" e "Descer".
- **Ajustes › Privacidade e segurança** com o bloqueio ligado: "Bloquear de novo" (uma linha com o valor escolhido, que abre
  uma folha com as quatro escolhas em botões de rádio e a explicação) e a chave **Modo privacidade** com a linha de baixo
  "Impede prints e gravação de tela…". No Android 12 ou anterior a chave aparece ligada e apagada, com a explicação.
- **Widget** (`ui/widget/CryoWidget.kt`, Glance), desde a 1.8 no estilo do widget de clima da Samsung (RF-WID-08): o fundo
  é um **degradê na cor do tema** (`WidgetLook`: do canto de cima à esquerda, na claridade 26, ao de baixo à direita, na 46,
  com um brilho suave no alto; desenhado como imagem pequena e esticada), o mesmo no claro e no escuro, cantos de 24 dp, e
  todo o texto **branco** (o nome e o segundo nome em branco 82%). Os desenhos, pelo tamanho (`widgetShape`):
  **2×1** o nome e o número; **2×2** o número grande no alto à esquerda (24 sp, resumido quando não cabe: "R$ 4,5 mil"), o
  nome embaixo, o **C dourado** (`ic_cryo_mark`) no alto à direita e o segundo número embaixo à direita (quanto dá por dia
  ou a próxima conta, com o nome pequeno embaixo); **4×1** uma faixa com o C, o número e o nome, e o segundo número à
  direita; **4×2** como o 2×2, com duas linhas curtas embaixo à esquerda; **4×4** o mesmo topo, as linhas escolhidas
  (contas, orçamentos e metas, com barras brancas) e o botão **Lançar** branco com o texto na cor do tema. Uma conta de
  espaço (`widgetFit`) decide quantas linhas cabem no 4×4: nada sai cortado. Imagens 135–137d (`WidgetTest`).
- **Cor do tema** (TELA-TEMA, 1.8): em cima, "Como fica": um pedacinho do Início no claro e no escuro, lado a lado (o
  cabeçalho com o saldo e a ilustração, um cartão com as bolinhas de Entradas e Saídas, o destaque e o botão), na cor
  escolhida ou na que o dedo está arrastando. Depois, as **10 cores prontas** em bolinhas de 44 dp com o degradê de cada uma e
  o nome embaixo (a escolhida com o anel e o visto), as **cores do papel de parede** e **uma cor sua** (botões de rádio); com
  a cor livre, dois controles com a trilha pintada: o **Tom** (o arco-íris) e a **Intensidade** (do cinza à cor viva). A chave
  "O ícone acompanha a cor do tema" e a frase de que as cores de significado não mudam fecham a tela. Imagens 140–141.
- **Datas festivas** (TELA-FESTAS, 1.8): "Ver como fica" com um cabeçalho de mentira (o degradê do tema, os enfeites e, a
  cada toque em "Ver o Natal" ou "Ver o Réveillon", a animação), as datas (com "Agora" na festa do dia) e as quatro chaves.
  Imagem 144.

### 6.2c O "Aprender o Cryo" animado (2.0, `ui/learn/`)

Cada lição com demonstração é um mini-filme feito com as peças de verdade das telas (os mesmos cartões, botões e listas), no
tema, na cor, na língua e na moeda de quem usa. Não é vídeo: nada pesa no APK, e a cena nunca grava nem navega.

- **O tocador** (DS-COMP-32, TELA-DEMO): no alto, o X, o nome da lição e "3 de 6". No meio, o **palco**: um cartão com a
  tela do Cryo em miniatura (a cena tem o tamanho de uma tela de celular e cabe inteira quando a câmera se afasta). Embaixo,
  a **barrinha dos passos** (um traço por passo; o de agora enche com o tempo, e tocar num traço vai para o passo), a
  **legenda** numerada ("3. Toque na setinha. O Cryo entende a frase.") e os controles redondos: voltar um passo, pausar e
  continuar (o do meio, tonal) e ver de novo.
- **O dedo**: a mão com a ponta do dedo. Ele chega pelo lado do toque e nunca passa por cima de outro botão; o toque é um
  anel que se abre na peça tocada e sai com ela (uma folha ou um aviso que cobre a peça cobre o anel também).
- **A câmera** segue a peça pelo nome e aproxima o que importa sem cortar a peça nos lados; o resto da tela esmaece
  enquanto ela chega. Um bloco de meia tela fica de perto (o zoom de 2×, espelhado em árabe e hebraico).
- **O contorno** (`DemoSpot`): o anel na cor principal em volta da peça do passo, rente ao que aparece.
- **No fim**, a cena para no último quadro, com "Ver de novo" (contornado) e "Ir para" (o `CryoButton`, que abre a tela da
  lição com o destaque).
- **Parado** (as "Animações do app" desligadas, "Remover animações" ou o leitor de tela): cada passo é um quadro fixo, com
  "Anterior" e "Próximo" no lugar dos controles.
- Na lista do "Aprender o Cryo", a lição com demonstração tem o ▶ à direita e a abre; no cartão da dica, "Me mostra como"
  (seção 11, o guia).
- Imagens 177–201 (`LessonDemoTest`: 177 + a ordem da lição, a letra é o passo; 198 o fim, 199 parado, 200 em árabe e 201
  com a fonte em 200%) e 89 (`GuideFlowTest`, a dica com os três botões).

### 6.2 Barra com voz, ilustrações e momentos (1.5)

- **Barra de baixo com o botão de voz no centro** (RF-ALC-01): 2 abas de cada lado; o botão tem 68 dp, a cor principal com
  volume (`raised`) e sobe 22 dp acima da linha da barra; o conteúdo continua por baixo dessa parte. Tocar = falar, segurar =
  escrever. Rótulos das abas e dos atalhos crescem até 1,3x com a fonte grande (`CappedFontScale`).
- **Ilustrações próprias** (RF-ILU, `ui/components/Art.kt`): azulejo arredondado com o degradê azul do ícone (`ArtColors`),
  fio de luz em cima, desenho em branco e azul-gelo com toque dourado. Nunca emoji de teclado. Metas usam `GoalImage`.
- **Momentos** (RF-MOM, `ui/components/Moments.kt`): meta completa em tela cheia (fundo azul profundo, anel que fica dourado,
  cristais); orçamento numa folha de baixo (barra que passa da marca, cartão que treme, dica de onde cobrir e o botão de
  remanejar); sequência e fechamento do mês num cartão no meio com a ilustração saltando. Tudo finito e direto no quadro final
  com "Remover animações".
- **Notificações**: cada aviso é uma mensagem do Cryo (o nome do "remetente" é o título; o ícone é o selo do Cryo) seguida da
  figurinha animada; o resumo da semana é um gráfico de barras parado. Cor de destaque: `ArtColors.deep`.
- Imagens: 71 (painel do mês), 72 (Avisos e sons), 73 (lembrete do dia), 74–77 (momentos), 78–79 (compras e barra com voz),
  80–81 (fonte em 200%).

## 7. Ícones e marca

- Todos os ícones são **Material Icons, estilo Rounded** (`Icons.Rounded.*`; setas `Icons.AutoMirrored.Rounded.*`).
- Ícones de categoria: chaves em `DefaultData.categoryIcons` e desenho em `categoryIcon()` (Common.kt):
  restaurant, cart, car, bus, home, bolt, water, wifi, phone, health, fitness, school, movie, game, shopping, subscriptions,
  spa, pets, volunteer, gift, flight, receipt, coffee, gas, baby, build, work, laptop, sell, trending, undo, redeem, savings,
  debt, money, star, more. Cada um tem uma descrição em português para leitores de tela.
- **Ícone do app (G4, 1.5)** (ícone adaptativo, `res/drawable/ic_launcher_*.xml`): fundo com o gradiente da marca e uma onda
  clara bem suave; na frente, o **C quadrado** (hexágono aberto, traço de 8 com pontas redondas) **dourado** (`#FFD866 → #F0A81E`),
  com **espessura** (três camadas `#B9780A` deslocadas para baixo, como uma moeda vista de lado) e um **fio de luz** claro nas
  arestas de cima. **Sem a estrela** (até a 1.4 o C era branco com uma estrela de quatro pontas, que lembra o símbolo de "recurso
  de IA"). Escolhido em 07/11/2026 pela pesquisa de psicologia da atenção: um ponto quente sobre o azul puxa o olho, e o C
  continua o que as pessoas já conhecem.
- Versões: **monocromático** só com o C (ícones temáticos do Android 13+); **notificação** (`ic_notification`) só com o C,
  branco; **`ic_cryo_badge`** o ícone completo dentro do app (apresentação, bloqueio, Sobre); **`ic_cryo_mark`** só o C dourado
  com volume (banner da loja).
- Armadilha: o leitor de vetores do Compose desloca os desenhos que vêm depois de um `<clip-path>`. Por isso o `ic_cryo_badge`
  desenha o fundo arredondado como um caminho, sem `clip-path`.
- **Ícones por cor (1.8, DS-ICO-06)**: o mesmo C dourado sobre o degradê de cada cor pronta (claridades 31 → 68, como o Gelo;
  no Âmbar e no Coral, perto do dourado, mais fundo: 24 → 50 e 27 → 56). O de **Natal**: verde-pinheiro com flocos de neve e
  um **gorro vermelho** no C. O de **Réveillon**: azul-noite com fogos nos cantos. Gerados por `tools/icones/make_icons.py`
  (o fundo `ic_launcher_background_<cor>`, o ícone adaptativo `mipmap-anydpi-v26/ic_launcher_<cor>` e o selo
  `ic_cryo_badge_<cor>`, com a camada monocromática de sempre). Cada um é um `activity-alias` no manifesto (`LauncherRosa`...);
  só um fica ligado (`data/AppIcons.kt`). O selo de dentro do app e o dos avisos seguem o ícone ligado. Imagem 143.

<p>
  <img src="../app/screenshots/143_icones.png" width="420" alt="Os 12 ícones do Cryo: as 10 cores, o de Natal e o de Réveillon">
</p>

- **Datas festivas (1.8, RF-FES)**: tudo desenhado em Canvas (`ui/components/Festive.kt`), com as cores da festa
  (`FestiveColors`, iguais em qualquer tema). **Enfeites** numa faixa de 22 dp na margem de baixo do cabeçalho do Início (longe
  do saldo e dos cantos arredondados): no Natal, pinheiros com a estrela dourada, balas, um bastão de doce e presentes, e
  flocos de neve pelo fundo; no Réveillon, corações, presentes, duas pessoinhas abraçadas e estrelinhas. O **Papai Noel**
  (o trenó vermelho com friso e patim dourados, o saco de presentes, o gorro e o braço acenando, duas renas com chifres, a da
  frente com o nariz vermelho, e um rastro dourado) atravessa a faixa entre o "Olá" e o saldo em 4 s, com um leve sobe e
  desce, ao contrário em árabe e hebraico. Os **fogos**: quatro estouros de 14 raios em 3 s, cada um subindo num fio antes.
  Nada pega o toque. Imagens 145–148.

<p>
  <img src="../fastlane/metadata/android/en-US/images/icon.png" width="96" alt="Ícone do Cryo">
  <img src="../fastlane/metadata/android/pt-BR/images/featureGraphic.png" width="420" alt="Imagem de destaque da loja">
</p>

## 8. Gráficos

Todos em `ui/components/Charts.kt`, desenhados em Canvas com as cores do tema:

- **Previsão do mês** (`ForecastChart`): linha do saldo; cheia até hoje, **tracejada** na projeção; o valor do fim do mês fica
  verde se fecha no azul e vermelho se fecha no vermelho. Com o motor (1.5), a projeção ganha a **faixa** (área clara: 8 em
  cada 10 cenários) e a linha tracejada é o mais provável.
- **Próximos meses** (`ProjectionChart`, 1.5): saldo das contas por 3, 6 ou 12 meses, faixa e linha do mais provável; o dia mais
  apertado ganha um ponto (vermelho se negativo).
- **Nota de saúde** (`ScoreRing`, 1.5): anel de 0 a 100.
- **Calendário de calor** (`HeatmapCalendar`): um quadradinho por dia, nas **cores da temperatura** (1.7, DS-COR-06,
  `CryoTheme.heat`): sem gasto no tom do cartão; azul-claro (até metade da mediana dos dias com gasto do mês), azul (até a
  mediana), amarelo (até 1,5×), laranja (até 2,5×) e vermelho (acima). Cada cor tem a sua cor de número (contraste de 4,5:1
  ou mais), no claro e no escuro, e não segue o papel de parede (é significado). Legenda com as seis cores de "Menos" a
  "Mais"; as iniciais da semana vêm da língua do app (`weekInitials`).
- **Fluxo do dinheiro** (1.7, RF-ANA-09): uma caixa só (`FlowBox`) com o seletor **Barras | Funil**, as três caixinhas
  Entrou, Saiu e Sobrou num tom mais claro de dentro (`CryoTheme.depth.grouped`, sem sombra dentro de sombra) e a dica
  "Toque numa parte…". **Barras** (`FlowBars`): de onde veio e para onde foi, uma linha por parte com o nome, o valor, a
  porcentagem, a barra e a setinha (só nas que levam a algum lugar). **Funil** (`FlowFunnel`, refeito na 1.7 depois da
  DLA: "cara de funil mesmo, saltado e clicável"): de onde o dinheiro veio em pílulas no alto (tocáveis); embaixo, o funil
  **escorre** de cima para baixo: a boca é "O dinheiro do mês" (o total) e cada faixa estreita pelo que saiu para um
  destino, até "Sobrou" (a boca nunca fica menor que 24% da largura). Cada faixa tem 46 dp, a cor da parte em degradê, o
  lado mais escuro, um fio de luz em cima e a sombra do cartão (o "saltado"); afunda um pouco ao toque. O nome e o valor de
  cada faixa ficam ao lado, e o funil toma a largura que sobra (42% a 56%). No escuro, a boca fica mais funda para não
  ofuscar. Espelhado em árabe e hebraico. Com "Esconder valores", nenhum valor aparece nem é lido (ERR-068).
- **Gastos por categoria** (`DonutChart`) com `LegendDot`; **últimos 6 meses** (`MonthBarsChart`).

## 9. Como escrever (voz e tom)

- Base em português do Brasil (traduzida nas outras 9 línguas no mesmo commit; em francês com "vous", em alemão com "du"), falando com **"você"**, frases curtas, palavras do dia a dia ("conta fixa", não "recorrência";
  "fatura", não "statement"). Sem termos técnicos na tela (nada de "JSON", "SAF", "sandbox", exceto no modo desenvolvedor).
- **Erro = o que aconteceu + o que fazer**: "Não consegui abrir esse arquivo. Tente baixar de novo ou escolher outro."
- **Aviso explica a consequência**: "Para o gasto não contar duas vezes (as compras já estão no cartão), registre como pagamento do cartão."
- **Botão = verbo** que diz o que acontece: "Importar 11 movimentações", "Escolher arquivo", "Desfazer importação", "Salvar".
- **Confirmação**: título pergunta ("Apagar tudo?"), texto diz o que acontece ("Não dá para desfazer."), botão repete o verbo ("Apagar tudo").
- **Plural certo**: "1 movimentação" / "2 movimentações", "1 toque" / "2 toques", "Entrou" / "Entraram".
- **Dinheiro**: `R$ 1.234,56`; com sinal: `+ R$ 10,00` e `− R$ 10,00` (sinal de menos de verdade, espaço que não quebra).
  Resumido em gráficos: `R$ 1,2 mil`. Escondido: `R$ ••••`. Tudo em `domain/Format.kt` (`Money`, `Dates`).
- **Datas**: "Segunda-feira, 5 de outubro" (cabeçalhos), "05/10" (listas do ano atual), "05/10/2025" (outros anos),
  "vence em 5 dias", "hoje", "amanhã".
- Mensagens rápidas (snackbar) curtas: "Backup salvo", "Planilha exportada", "Categoria arquivada".

## 10. Acessibilidade

- Todo botão só com ícone tem `contentDescription` ("Ajustes", "Voltar", "Registrar", "Mais opções").
- Títulos de seção marcados como cabeçalho (`semantics { heading() }`).
- Interruptores e caixas de marcar com `toggleable` na linha inteira e descrição do estado.
- Valor escondido é lido como "Valor escondido".
- Contraste: as cores de significado foram escolhidas com bom contraste no claro e no escuro; nunca só cor para dizer algo.
- Textos crescem com a fonte do sistema; valores usam auto-ajuste em vez de cortar.
- "Remover animações" do Android: tudo aparece direto no estado final, inclusive o passeio (ACS-08). As ilustrações do passeio
  são decorativas para o leitor de tela (o título e o texto dizem tudo).

## 11. Telas atuais

| | | |
|---|---|---|
| <img src="visual/inicio.png" width="220"><br>Início | <img src="visual/registro-rapido.png" width="220"><br>Registro rápido (confere antes de salvar) | <img src="visual/novo-lancamento.png" width="220"><br>Novo lançamento |
| <img src="visual/extrato.png" width="220"><br>Extrato | <img src="visual/planejar-orcamentos.png" width="220"><br>Planejar › Orçamentos | <img src="visual/planejar-contas-fixas.png" width="220"><br>Planejar › Contas fixas |
| <img src="visual/planejar-metas.png" width="220"><br>Planejar › Metas | <img src="visual/carteira.png" width="220"><br>Carteira | <img src="visual/cartao.png" width="220"><br>Cartão e faturas |
| <img src="visual/analises.png" width="220"><br>Análises | <img src="visual/dividas.png" width="220"><br>Dívidas | <img src="visual/divida-detalhe.png" width="220"><br>Detalhe da dívida |
| <img src="visual/ajustes.png" width="220"><br>Ajustes | <img src="visual/backup-automatico.png" width="220"><br>Backup automático | <img src="visual/backup-encontrado.png" width="220"><br>Backup encontrado |
| <img src="visual/boas-vindas.png" width="220"><br>Boas-vindas | <img src="visual/inicio-escuro.png" width="220"><br>Tema escuro | <img src="visual/inicio-material-you.png" width="220"><br>Material You |
| <img src="visual/central-de-avisos.png" width="220"><br>Central de avisos (1.6) | <img src="visual/orcamento-geral.png" width="220"><br>Orçamento Geral (1.6) | <img src="visual/ajustes-voz.png" width="220"><br>Ajustes › Voz (1.6) |
| <img src="visual/analises-funil.png" width="220"><br>Fluxo do dinheiro: o Funil (1.7) | <img src="visual/calendario-temperatura.png" width="220"><br>Calendário de temperatura (1.7) | <img src="visual/organizar-tela.png" width="220"><br>Organizar esta tela (1.7) |
| <img src="visual/ajustes-bloqueio.png" width="220"><br>Bloquear de novo e modo privacidade (1.7) | <img src="visual/widget.png" width="220"><br>Widget, nos três tamanhos (1.7) | <img src="visual/widget-editar.png" width="220"><br>Editar o widget (1.7) |
| <img src="visual/calculadora.png" width="220"><br>A calculadora no campo de valor (2.0) | <img src="visual/escolher-o-icone.png" width="220"><br>Escolher o ícone, com um emoji (2.0) | <img src="visual/categorias-sugeridas.png" width="220"><br>Categorias sugeridas (2.0) |
| <img src="visual/me-devem.png" width="220"><br>"Me devem" (2.0) | <img src="visual/aprender-demonstracao.png" width="220"><br>"Aprender o Cryo": a demonstração (2.0) | <img src="visual/aprender-demonstracao-fim.png" width="220"><br>O fim da demonstração (2.0) |

**Motor financeiro (1.5)**: os números vêm com a explicação de onde saíram e, quando são previsão, com a faixa (8 em cada 10
cenários). A nota de saúde usa verde (Bem/Ótima), âmbar (Em construção) e vermelho (Atenção), sempre com a palavra junto.

| | | |
|---|---|---|
| <img src="visual/saude-financeira.png" width="220"><br>Saúde financeira | <img src="visual/recorrencias.png" width="220"><br>O que se repete | <img src="visual/plano-dividas.png" width="220"><br>Plano para quitar |

**Previsor (1.5)**: toda previsão diz de onde veio e se já foi conferida ("Conferida no seu passado: acertou em 10 de 12 meses").
Os modelos aparecem com nomes do dia a dia ("a média dos últimos 3 meses", "este trecho do mês, nos meses passados"), nunca com o
nome técnico, e só os que pesaram 15% ou mais. Chance de passar do limite só aparece a partir de 5%, e em âmbar só a partir de 50%.
Investimento: "Se continuar como foi", sempre com a frase de que é o passado projetado, não promessa; a rentabilidade da projeção é
"o investimento em si", para não ser confundida com o rendimento real (TIR) logo acima.

| | | |
|---|---|---|
| <img src="visual/previsao-conferida.png" width="220"><br>Previsão conferida | <img src="visual/orcamentos-fechamento.png" width="220"><br>Orçamentos: como fecha o mês | <img src="visual/investimento-projecao.png" width="220"><br>Se continuar como foi |

**Pedidos de quem usa (1.5)**: a escolha da fatura mostra o total de cada mês e as já pagas, para quem está pondo o
histórico antigo; a previsão responde em uma frase (verde quando a conta não fica negativa, vermelho quando fica); a conta
fixa que não é mensal muda os próprios rótulos ("Valor de cada parcela", "Vence no dia") e só pede o preço à vista quando
há parcelas.

| | | |
|---|---|---|
| <img src="visual/escolher-a-fatura.png" width="220"><br>Escolher a fatura | <img src="visual/previsao-saldo-minimo.png" width="220"><br>Saldo mínimo previsto | <img src="visual/conta-fixa-anual.png" width="220"><br>Conta fixa anual em parcelas |

**Perfil, guia e cartão (1.5)**: a bolinha do Início é um botão (48 dp) e abre o painel do perfil; "Todos os ajustes" fica à vista
sem rolar. O guia fala pouco: um cartão acima da barra de abas, com o ícone do assunto, uma ou duas frases e os botões. Desde a
2.0 são três: "Agora não" (texto), "Ir para" (contornado; o antigo "Me mostra") e, quando a lição tem demonstração, "Me mostra
como" com o ▶, o principal (`CryoButton`); sem demonstração, "Ir para" é o principal (seção 6.2c). O destaque escurece o resto e
contorna o ponto com um anel na cor principal; um toque fecha. Em "Aprender o Cryo", o que a pessoa já usa ganha o visto na cor principal (nunca verde: verde é
dinheiro que entra). Na tela do cartão, "Nova compra" continua sendo a ação cheia; "Estorno" e "Ajustar total" são contornadas.

| | | |
|---|---|---|
| <img src="visual/perfil.png" width="220"><br>Perfil | <img src="visual/perfil-editar.png" width="220"><br>Editar perfil | <img src="visual/guia-dica.png" width="220"><br>Dica do guia |
| <img src="visual/guia-destaque.png" width="220"><br>"Ir para": o destaque | <img src="visual/aprender-o-cryo.png" width="220"><br>Aprender o Cryo | <img src="visual/cartao-estorno-ajuste.png" width="220"><br>Cartão: estorno e ajustar total |

**Como usar o Cryo (passeio, 1.4)**: cada página anima a ilustração e para no quadro final (aqui, o final).

| | | | | |
|---|---|---|---|---|
| <img src="visual/passeio-1.png" width="150"><br>Registrar | <img src="visual/passeio-2.png" width="150"><br>Previsão | <img src="visual/passeio-3.png" width="150"><br>Cartões | <img src="visual/passeio-4.png" width="150"><br>Planejar | <img src="visual/passeio-5.png" width="150"><br>Privacidade |

**Importar extrato (1.3)**

| | | |
|---|---|---|
| <img src="visual/importar-inicio.png" width="220"><br>Começo | <img src="visual/importar-conferencia.png" width="220"><br>Conferência (conta) | <img src="visual/importar-fatura.png" width="220"><br>Conferência (fatura) |
| <img src="visual/importar-linha.png" width="220"><br>Conferir uma linha | <img src="visual/importar-colunas.png" width="220"><br>Escolher colunas | <img src="visual/importar-senha.png" width="220"><br>PDF com senha |
| <img src="visual/importar-pronto.png" width="220"><br>Pronto (com saldo) | | |

**Modo desenvolvedor (1.3)**

| | | |
|---|---|---|
| <img src="visual/modo-desenvolvedor.png" width="220"><br>Modo desenvolvedor | <img src="visual/relatorio-anonimo.png" width="220"><br>Relatório anônimo | <img src="visual/modo-teste.png" width="220"><br>Modo de teste (faixa) |

## 12. Página da loja (F-Droid)

Em `fastlane/metadata/android/<língua>/` (as 10 línguas): título, descrição curta e completa, changelogs por `versionCode` e
6 telas em `images/phoneScreenshots/` na própria língua e moeda (1 Início, 2 Registro rápido, 3 Análises/previsão,
4 Orçamentos, 5 Cartão, 6 Tema escuro), geradas por `StoreScreenshotsTest` (360 × 780 dp, xhdpi). Em `en-US/` também
`icon.png` (512 px) e `featureGraphic.png` (1024 × 500, gradiente da marca + C dourado + "Cryo" + slogan), gerados por `StoreAssetsTest`
(`pt-BR/` tem o próprio banner). As mesmas telas aparecem no README de cada língua (RF-LNG-09):
`./gradlew testDebugUnitTest --tests '*StoreScreenshotsTest' --tests '*StoreAssetsTest' -PstoreAssets=true`.

## 13. Conferir o visual sem celular

1. Toda tela nova ganha um teste de imagem (em `ScreensTest` ou no teste de fluxo dela) com `captureRoboImage`.
2. Rodar `./gradlew testDebugUnitTest` e abrir `app/screenshots/`.
3. Conferir em claro, escuro e Material You (o `ScreensTest` tem os três), na largura de 393 dp (celular comum).
4. Ao mudar algo grande, atualizar as imagens de `docs/visual/` (versão reduzida, 540 px de largura) e, se for uma tela da loja,
   as do fastlane.
