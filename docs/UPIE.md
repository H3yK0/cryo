# LA — UPIE: Unified Personal Intelligence Engine

> **Transcrição em texto do documento do Hanry** ("LA — UPIE", 31 páginas, PDF entregue em 03/12/2026), guardada a pedido
> dele ("pode guardar ele, será necessário") para a 2.0 (PRD, fim da seção 11.1e). O PDF não entra no repositório: a regra
> ERR-010 (`docs/ERROS.md`) não deixa nenhum `.pdf` no git, para nenhum extrato escapar. O texto, as tabelas e o desenho
> foram tirados do PDF sem mudar nada; as referências a versões ("1.9", "PRD 3.23") são as do documento, escrito sobre o
> PRD 3.23: a UPIE passou para a **2.0** (decisão do Hanry, 03/12/2026).

**Motor Unificado de Inteligência Pessoal**

- Projeto: Cryo
- Base documental: PRD 3.23
- Referência de implementação: Cryo 1.7 e backup de desenvolvimento 1.8
- Versão de planejamento: 1.9 — proposta complementar, sujeita à DLA
- Natureza: Evolução do motor financeiro, do classificador e do sistema de importação
- Plataforma: Android · Kotlin · Processamento local/offline
- Licença: AGPL-3.0-or-later

## 1. Apresentação

A UPIE (Unified Personal Intelligence Engine) será o sistema de inteligência responsável por interpretar, reconhecer e classificar movimentações financeiras no Cryo, aprendendo progressivamente com os dados e as correções confirmadas pelo usuário.

Sua finalidade principal não é conversar com o usuário, gerar textos ou simplesmente prever seus hábitos.

A UPIE deverá compreender o significado financeiro das movimentações registradas e importadas, mesmo quando as descrições forem abreviadas, ambíguas, diferentes entre instituições financeiras ou apresentadas em outros idiomas.

O sistema deverá reconhecer relações entre descrições, estabelecimentos, pessoas, contas e operações financeiras, utilizando o histórico confirmado do próprio usuário.

Com isso, o Cryo deverá reduzir progressivamente a necessidade de classificação manual de movimentações repetidas ou semelhantes.

Princípio central: o Cryo deverá aprender a entender o que aconteceu com o dinheiro, e não apenas memorizar como uma movimentação foi escrita.

## 2. Objetivo principal

Desenvolver um sistema inteligente, incremental, explicável e local que consiga:

1. Interpretar semanticamente movimentações financeiras.
2. Identificar a natureza de cada operação.
3. Reconhecer estabelecimentos, pessoas e instituições.
4. Relacionar descrições diferentes à mesma entidade.
5. Identificar a direção do fluxo financeiro.
6. Distinguir transferências entre contas próprias de transferências para terceiros.
7. Reconhecer aplicações, resgates, pagamentos, recebimentos e demais operações.
8. Sugerir categorias com base no histórico e no contexto.
9. Aprender com confirmações e correções do usuário.
10. Aplicar o conhecimento adquirido em importações futuras.
11. Funcionar em diferentes países, idiomas, moedas e sistemas de pagamento.
12. Preservar a integridade do livro-razão e dos cálculos financeiros existentes.

## 3. Princípios arquiteturais

A UPIE deverá respeitar integralmente os princípios já estabelecidos no PRD.

| Princípio | Regra |
|---|---|
| Localidade | Todo processamento ocorre no dispositivo. |
| Independência | Não depende de serviços externos ou proprietários. |
| Explicabilidade | Cada classificação deve possuir evidências compreensíveis. |
| Determinismo | Os mesmos dados e a mesma memória devem produzir resultados consistentes. |
| Aprendizagem | O conhecimento evolui com confirmações e correções explícitas. |
| Segurança | Nenhuma informação financeira sensível deve vazar. |
| Integridade | O classificador não substitui o registro financeiro confirmado. |
| Compatibilidade | Deve aproveitar as estruturas e funcionalidades já existentes. |
| Internacionalização | O núcleo não depende de idioma, país ou sistema de pagamento específico. |
| Eficiência | Aprendizagem incremental, baixo consumo de memória e processamento rápido. |

A UPIE deverá seguir também o princípio PRI-05: os algoritmos devem ser explicáveis, auditáveis e justificáveis.

Não será implementada como chatbot, LLM ou inteligência artificial de caixa-preta.

## 4. Arquitetura geral

A UPIE será organizada em dois motores coordenados:

- FinancialEngine: responsável pela interpretação dos registros financeiros confirmados, estatísticas, projeções e cálculos.
- PersonalLearningEngine: responsável por reconhecer padrões individuais, aprender relações semânticas e melhorar as classificações.

Um orquestrador central, `UnifiedEngine`, coordenará os dois.

### 4.1 Estrutura conceitual

```
                  CRYO
                    │
                 ▼
        UnifiedEngine (UPIE)
                 │
      ┌─────────┴─────────┐
      ▼                     ▼
FinancialEngine     PersonalLearningEngine
      │                     │
      │           ┌────────┼─────────┐
      │           ▼         ▼         ▼
      │        Semantic Entity     Feedback
      │        Classifier Resolver Processor
      │           │         │         │
      └──────────┴────────┴─────────┘
                 │
                 ▼
        Interpretação integrada
                 │
                 ▼
      Importação / Registro / Revisão
                 │
                 ▼
        Confirmação do usuário
                 │
                 ▼
          Memória de aprendizagem
```

### 4.2 Componentes

#### 4.2.1 UnifiedEngine

Orquestrador central.

Responsabilidades:

- Receber dados dos fluxos de importação e registro.
- Coordenar os motores financeiro e de aprendizagem.
- Consultar o histórico do usuário.
- Gerenciar as etapas de interpretação.
- Avaliar confiança e conflitos.
- Entregar sugestões ao aplicativo.
- Preservar a separação entre interpretação e gravação financeira.

#### 4.2.2 FinancialEngine

Motor financeiro existente.

Deverá continuar responsável por:

- Estatísticas financeiras.
- Recorrências.
- Previsões e projeções.
- Saúde financeira.
- Análise de investimentos.
- Dívidas e juros.
- Metas.
- Ritmo de categorias.
- Demais cálculos previstos no RF-MOT e no RF-PRV.

A UPIE não deverá duplicar essas funcionalidades nem substituir seus resultados por previsões probabilísticas do classificador.

#### 4.2.3 PersonalLearningEngine

Motor de aprendizagem individual.

Responsabilidades:

- Aprender com correções confirmadas.
- Reconhecer padrões individuais.
- Identificar apelidos e abreviações.
- Aprender associações entre entidades e descrições.
- Identificar particularidades dos extratos.
- Atualizar classificações futuras.
- Registrar evidências e confiança.
- Corrigir associações contraditórias.

#### 4.2.4 SemanticTransactionClassifier

Classificador semântico de movimentações.

Responsabilidades:

- Interpretar a natureza financeira.
- Determinar a direção do fluxo.
- Reconhecer o tipo de operação.
- Identificar a entidade envolvida.
- Sugerir a categoria.
- Avaliar o contexto.
- Identificar ambiguidades.

#### 4.2.5 EntityResolver

Reconhecedor de entidades.

Responsabilidades:

- Relacionar descrições diferentes ao mesmo estabelecimento ou destinatário.
- Reconhecer nomes abreviados.
- Aprender apelidos.
- Diferenciar entidades com nomes semelhantes.
- Considerar instituição e contexto de origem.
- Manter associações confirmadas pelo usuário.

#### 4.2.6 AccountResolver

Reconhecedor de contas.

Responsabilidades:

- Consultar as contas cadastradas no Cryo.
- Identificar a conta de origem.
- Identificar possíveis contas de destino.
- Reconhecer transferências entre contas próprias.
- Distinguir contas próprias de contrapartes externas.
- Relacionar movimentações correspondentes entre extratos.

#### 4.2.7 LocalFinancialLexicon

Camada de terminologia financeira internacional.

Responsabilidades:

- Reconhecer termos financeiros em diferentes idiomas.
- Identificar sistemas locais de pagamento.
- Reconhecer nomenclaturas bancárias.
- Relacionar expressões locais a conceitos semânticos comuns.
- Permitir a inclusão de novos idiomas e países.

#### 4.2.8 FeedbackProcessor

Processador de aprendizagem.

Responsabilidades:

- Registrar confirmações.
- Registrar correções de categoria.
- Registrar correções de natureza financeira.
- Registrar correções de titularidade.
- Atualizar associações e classificadores.
- Evitar reaprendizagem duplicada.
- Reverter ou corrigir conhecimentos quando necessário.

#### 4.2.9 ConfidenceEvaluator

Avaliador de confiança.

Responsabilidades:

- Medir a confiança de cada dimensão.
- Identificar evidências conflitantes.
- Determinar quando sugerir ou perguntar.
- Impedir classificações automáticas inseguras.
- Fornecer justificativas compreensíveis.

#### 4.2.10 MemoryRepository

Repositório da memória de aprendizagem.

Responsabilidades:

- Armazenar associações e características necessárias.
- Manter o conhecimento persistente.
- Controlar versões.
- Permitir redefinição da aprendizagem.
- Preservar o isolamento dos dados de teste.
- Proteger as informações armazenadas.

## 5. Modelo semântico das movimentações

A UPIE não deverá tratar a classificação como uma única escolha.

Cada movimentação deverá ser interpretada em dimensões independentes.

### 5.1 Dimensões obrigatórias

| Dimensão | Pergunta respondida |
|---|---|
| Operação | O que aconteceu? |
| Natureza financeira | Qual é o significado financeiro da operação? |
| Direção | O dinheiro entrou, saiu ou foi movimentado internamente? |
| Origem | De qual conta ou instrumento saiu? |
| Destino | Para qual conta, entidade ou contraparte foi? |
| Titularidade | A conta de destino pertence ao usuário? |
| Entidade | Quem recebeu, enviou ou processou a operação? |
| Categoria | Em qual categoria do Cryo ela deve ser classificada? |
| Contexto | Quais informações anteriores ajudam a interpretar o lançamento? |

Essas dimensões deverão ser avaliadas separadamente.

Exemplo: a UPIE pode reconhecer que uma movimentação é uma transferência bancária, mas ainda não saber se o destinatário é uma conta própria ou de terceiro.

Nesse caso, a operação foi identificada, mas sua consequência financeira ainda não foi determinada com segurança.

### 5.2 Vocabulário semântico interno

A UPIE deverá utilizar conceitos internos estáveis, independentes dos nomes exibidos na interface.

Entre os conceitos possíveis:

- Despesa.
- Receita.
- Transferência interna.
- Aplicação financeira.
- Resgate financeiro.
- Rendimento.
- Pagamento de dívida.
- Recebimento de empréstimo.
- Pagamento de fatura.
- Estorno.
- Reembolso.
- Tarifa bancária.
- Saque.
- Depósito.
- Ajuste de saldo.

A lista deverá ser compatibilizada com os tipos e regras já existentes no Cryo.

Não criar novos tipos de movimentação quando um tipo existente já representar corretamente a operação.

## 6. Reconhecimento semântico e aprendizagem de descrições

Este será um dos núcleos mais importantes da UPIE.

### 6.1 Problema

Uma mesma entidade pode aparecer em extratos com descrições diferentes.

Exemplo:

Primeira movimentação:

- DÉBITO SUPERMERCADO BOCA QUENTE
- R$ 120,00.

O Cryo reconhece:

- Entidade: Supermercado Boca Quente.
- Natureza: despesa.
- Categoria: Alimentação / Mercado.

Movimentação posterior:

- TRANSFERÊNCIA PIX SUPBOCAQ
- R$ 19,90.

O sistema deverá perceber que SUPBOCAQ pode ser uma abreviação do estabelecimento já conhecido.

Se houver evidências suficientes, deverá sugerir a mesma entidade e categoria.

A associação deverá considerar o histórico confirmado, a instituição de origem, os termos encontrados e demais atributos disponíveis.

O valor, sozinho, nunca será suficiente para reconhecer uma entidade.

### 6.2 Aprendizagem por correção

Fluxo:

1. O usuário importa uma movimentação.
2. O Cryo não reconhece a descrição.
3. O usuário identifica o estabelecimento.
4. O usuário confirma a natureza e a categoria, quando necessário.
5. A UPIE registra a associação.
6. Em outra importação, identifica uma descrição equivalente.
7. O sistema reaproveita o conhecimento.
8. Se houver dúvida, solicita confirmação.

A aprendizagem deverá ser individual e vinculada ao perfil de dados do próprio usuário.

### 6.3 Tipos de associação

O sistema deverá conseguir aprender:

- Descrição original → entidade.
- Descrição abreviada → entidade.
- Nome comercial → nome conhecido.
- Variação de escrita → entidade.
- Entidade → categoria habitual.
- Entidade → natureza habitual da operação.
- Descrição bancária → operação financeira.
- Identificador da contraparte → entidade.
- Banco de origem → padrão de descrição.

Uma associação não deverá ser universal quando só for válida em determinada instituição, conta ou contexto.

### 6.4 Prevenção de associações incorretas

Não reconhecer automaticamente entidades somente por:

- Valor semelhante.
- Palavra genérica em comum.
- Nome parcialmente coincidente.
- Data próxima.
- Categoria anteriormente utilizada.

O sistema deverá considerar a possibilidade de estabelecimentos diferentes possuírem nomes parecidos.

## 7. Classificação de natureza financeira e categoria

A UPIE deverá distinguir a natureza da movimentação da categoria escolhida pelo usuário.

Exemplos:

Descrição                               Natureza esperada       Categoria

Compra em supermercado                  Despesa                 Alimentação / Mercado

Pagamento de aluguel                    Despesa                 Moradia

Salário recebido                        Receita                 Salário

Aplicação RDB                           Aplicação               Investimentos

Resgate RDB                             Resgate                 Investimentos

Tarifa bancária                         Despesa                 Tarifas

Transferência entre contas próprias     Transferência interna   Sem despesa ou receita

Transferência para terceiro             Saída / despesa         Categoria conforme o contexto

A categoria não poderá determinar sozinha a natureza financeira.

Uma categoria escolhida anteriormente não autoriza o sistema a alterar a operação sem evidências suficientes.

### 7.1 Aplicações e resgates

A UPIE deverá reconhecer operações de investimento e utilizar os tipos já existentes, quando aplicáveis:

- `INVEST_IN`.
- `INVEST_OUT`.

Exemplo:

APLICAÇÃO RDB — 500,00

Interpretação:

- Operação: aplicação financeira.
- Direção: saída da conta de origem.
- Tipo Cryo: aplicação.
- Efeito: movimentação para investimento.
- Não classificar como despesa comum.

RESGATE RDB — 200,00

Interpretação:

- Operação: resgate financeiro.
- Direção: entrada na conta de destino.
- Tipo Cryo: resgate.
- Efeito: retorno de recursos investidos.
- Não classificar como salário ou receita recorrente.

A associação ao investimento específico deverá utilizar o cadastro existente ou solicitar identificação quando necessário.

Não inventar um investimento ou rendimento com base apenas na descrição do extrato.

## 8. Transferências e titularidade das contas

Este requisito deverá aproveitar a funcionalidade já existente no Cryo.

O RF-CON-05 determina que transferências entre contas não sejam contabilizadas como despesas ou receitas.

A estrutura atual de movimentações já contempla `accountId` e `toAccountId`, além do tipo `TRANSFER`.

A UPIE deverá aprender a direcionar corretamente as movimentações importadas para essa estrutura.

### 8.1 Contas próprias

As contas cadastradas na Carteira do Cryo representam as contas financeiras do usuário.

O sistema deverá consultar esse cadastro antes de classificar uma transferência.

Não será necessário criar uma estrutura concorrente de contas.

A UPIE deverá utilizar os identificadores internos das contas e os dados disponíveis, como nome, instituição, tipo, moeda e informações de identificação presentes no cadastro ou no extrato.

O modelo atual não possui um campo explícito de titularidade. Portanto, a regra inicial deverá considerar como próprias as contas cadastradas na Carteira, sem presumir que uma contraparte externa também pertence ao usuário.

Se futuramente houver suporte a contas compartilhadas ou de terceiros cadastradas na Carteira, essa regra deverá ser revista.

### 8.2 Transferência entre contas próprias

Exemplo:

- Conta A: conta corrente do usuário.
- Conta B: poupança do usuário.
- Valor: R$ 500,00.

Interpretação:

- Origem: Conta A.
- Destino: Conta B.
- Tipo: `TRANSFER`.
- Saída na Conta A: R$ 500,00.
- Entrada na Conta B: R$ 500,00.
- Efeito no patrimônio consolidado: neutro.
- Despesa: não.
- Receita: não.

A UPIE deverá identificar a conta de destino e relacionar as duas pontas sempre que os dados permitirem.

### 8.3 Transferência para terceiros

Exemplo:

- Origem: conta corrente do usuário.
- Destinatário: outra pessoa.
- Valor: R$ 150,00.

Interpretação:

- Origem: conta própria.
- Destino: contraparte externa.
- Natureza: saída financeira.
- Tipo Cryo: `EXPENSE`, conforme o contexto e a categoria aplicável.
- Efeito: redução dos recursos do usuário.

A movimentação não deverá ser registrada como transferência interna apenas porque o banco a descreveu como transferência.

O destinatário deverá ser tratado como entidade ou contraparte, não como uma conta própria do Cryo.

A categoria poderá ser aprendida a partir de movimentações anteriores ou confirmada pelo usuário.

### 8.4 Titularidade inconclusiva

Se o sistema não conseguir determinar se o destino pertence ao usuário, deverá perguntar.

Exemplo:

"O Cryo identificou uma transferência para uma conta que ainda não reconhece. Essa conta também é sua?"

Respostas possíveis:

- Sim, é minha conta.
- Não, pertence a outra pessoa.
- Não sei / identificar depois.

A resposta deverá alimentar a memória de aprendizagem.

Não presumir titularidade com base apenas em nomes, valores ou instituições iguais.

### 8.5 Correspondência entre as duas pontas

Quando houver extratos de mais de uma conta, a UPIE deverá procurar a movimentação correspondente.

Critérios possíveis:

- Valor.
- Moeda.
- Data e horário.
- Conta de origem.
- Conta de destino.
- Identificador bancário da operação.
- Descrição.
- Instituição financeira.

Diferenças de horário, nomenclatura ou data de processamento não deverão impedir uma associação legítima.

A associação deverá possuir confiança própria.

Se houver mais de uma possibilidade, não escolher arbitrariamente.

A UPIE deverá reutilizar a funcionalidade de transferência existente e evitar duplicar os lançamentos.

### 8.6 Transferência para conta própria não cadastrada

Se o usuário confirmar que uma conta de destino é sua, mas ela ainda não estiver cadastrada, o Cryo deverá permitir identificá-la ou cadastrá-la conforme o fluxo existente.

Enquanto isso não ocorrer, a UPIE não deverá tratar a operação como despesa definitiva apenas por não encontrar a conta no cadastro.

## 9. Internacionalização financeira

A UPIE deverá funcionar independentemente do idioma, país ou sistema de pagamentos.

O Pix será somente um exemplo brasileiro.

A mesma inteligência deverá reconhecer os meios de pagamento e transferência utilizados nos países suportados pelo Cryo.

### 9.1 Sistemas locais

Exemplos ilustrativos:

| Região | Sistemas e nomenclaturas |
|---|---|
| Brasil | Pix, TED, DOC e transferências bancárias |
| Estados Unidos | ACH, Zelle e wire transfer |
| Reino Unido | Faster Payments e BACS |
| União Europeia | SEPA Credit Transfer e SEPA Instant |
| Índia | UPI e IMPS |
| Outros países | Sistemas locais conforme suporte futuro |

A lista não é fechada.

A UPIE não deverá interpretar automaticamente todos esses termos como despesa ou receita.

Eles representam informações sobre o meio ou a operação utilizada. A natureza financeira dependerá da origem, destino, titularidade e contexto.

### 9.2 LocalFinancialLexicon

A camada de terminologia deverá conter conceitos semânticos independentes das traduções.

Exemplo conceitual:

- `PAYMENT_TRANSFER`.
- `INCOMING_TRANSFER`.
- `OUTGOING_TRANSFER`.
- `CASH_WITHDRAWAL`.
- `CASH_DEPOSIT`.
- `INVESTMENT_APPLICATION`.
- `INVESTMENT_REDEMPTION`.
- `BANK_FEE`.

Cada idioma poderá fornecer seus próprios termos, expressões e abreviações para esses conceitos.

A inclusão de um idioma não deverá exigir alterações no núcleo financeiro.

### 9.3 Separação entre idioma, país e moeda

O sistema deverá distinguir:

- Idioma da interface.
- País ou região da instituição financeira.
- Idioma do extrato.
- Moeda da conta.
- Moeda principal do Cryo.
- Formato regional de datas e números.

Essas informações não são intercambiáveis.

Um usuário poderá utilizar o Cryo em português, manter uma conta em dólar e importar um extrato de uma instituição americana.

A UPIE deverá interpretar o documento conforme suas características, sem presumir que a língua do aplicativo determina a origem do extrato.

### 9.4 Idiomas atuais e futuros

A base deverá contemplar as 14 línguas previstas no PRD:

- Português do Brasil.
- Inglês.
- Espanhol.
- Coreano.
- Italiano.
- Alemão.
- Hindi.
- Chinês simplificado.
- Japonês.
- Francês.
- Russo.
- Ucraniano.
- Árabe.
- Hebraico.

Novos idiomas deverão ser incorporados por recursos localizados, sem duplicação de algoritmos.

Deverão ser respeitadas as particularidades de escrita, acentuação, radicalização, direção de leitura e codificação dos extratos.

## 10. Integração com o importador de extratos

A importação será o principal ponto de atuação da UPIE.

A inteligência deverá atuar sobre o fluxo já existente, preservando a conferência e a autorização do usuário.

### 10.1 Formatos existentes

O PRD já prevê:

- OFX SGML e XML.
- CSV.
- XLSX.
- XLS em formato HTML.
- PDF baseado em texto.

A UPIE deverá receber os dados estruturados produzidos pelos leitores existentes.

Não deverá reimplementar os leitores nem substituir as regras de interpretação dos formatos.

### 10.2 Pipeline de interpretação

1. Leitura do arquivo.
2. Extração dos dados.
3. Identificação da conta ou cartão de destino.
4. Normalização da descrição.
5. Identificação da instituição e do contexto regional, quando disponíveis.
6. Reconhecimento da operação financeira.
7. Reconhecimento de entidades.
8. Identificação da titularidade e das contas envolvidas.
9. Classificação da natureza financeira.
10. Sugestão de categoria.
11. Avaliação independente de confiança.
12. Apresentação na conferência.
13. Confirmação ou correção pelo usuário.
14. Gravação pelo fluxo de importação existente.
15. Atualização da memória com os feedbacks válidos.

A UPIE não deverá substituir:

- RF-IMP-05: escolha de colunas quando houver dúvida.
- RF-IMP-09: conferência e edição das movimentações.
- RF-IMP-10: identificação de importações já realizadas.
- RF-IMP-11: identificação de possíveis duplicidades.
- RF-IMP-12 e RF-IMP-13: pagamentos e faturas.
- RF-IMP-14: desfazer importação.
- RF-IMP-15 e RF-IMP-24: conferência e ajuste de saldo.
- RF-IMP-19: processamento local.

### 10.3 Preservação da descrição original

A descrição original deverá ser preservada.

A descrição normalizada e a entidade reconhecida serão informações auxiliares.

A UPIE não poderá substituir silenciosamente o texto original do extrato por uma interpretação própria.

## 11. Integração com XPENC — planejamento 1.9

O PRD já prevê a importação do backup JSON e CSV do XPENC na 1.9.

Essa funcionalidade deverá continuar sendo tratada como um leitor de origem específico, integrado à conferência de importação.

O XPENC fornece informações como:

- Contas.
- Categorias.
- Movimentações.
- Tipo: entrada, saída ou transferência.
- Valor.
- Conta.
- Categoria.
- Data.
- Nota.

A UPIE deverá aproveitar essas informações sem reinterpretar desnecessariamente os dados que já estejam explícitos.

Exemplos:

- Uma movimentação identificada como transferência deverá preservar essa informação.
- Uma entrada ou saída explicitamente definida deverá ser preservada, salvo inconsistência identificada e apresentada ao usuário.
- Contas e categorias ausentes deverão seguir a proposta de criação durante a conferência, respeitando a decisão do usuário.

O leitor XPENC não deverá se tornar um classificador separado.

Ele deverá alimentar o mesmo modelo interno de movimentações utilizado pelos demais importadores.

A UPIE poderá auxiliar na identificação de equivalências entre contas, categorias e entidades, mas não deverá mesclar dados automaticamente sem confirmação.

O formato real do arquivo de exemplo deverá ser obtido e analisado antes da implementação definitiva do leitor.

## 12. Estratégia de aprendizagem

A UPIE deverá aprender de forma incremental.

Não deverá precisar retreinar um modelo completo sempre que o usuário corrigir uma movimentação.

### 12.1 Eventos que geram aprendizagem

| Evento | Aprendizagem |
|---|---|
| Correção de categoria | Sim |
| Correção de natureza financeira | Sim |
| Identificação de estabelecimento | Sim |
| Confirmação de entidade | Sim |
| Correção de titularidade | Sim |
| Confirmação de conta própria | Sim |
| Rejeição de associação | Sim, como evidência negativa |
| Sugestão não confirmada | Não |
| Sugestão ignorada | Não presumir confirmação |

### 12.2 Aprendizagem contextual

A UPIE deverá considerar o contexto da correção.

Uma mesma entidade poderá aparecer em operações diferentes.

Exemplo:

- Compra presencial em estabelecimento.
- Transferência Pix para o estabelecimento.
- Reembolso recebido do estabelecimento.

O reconhecimento da entidade não deverá forçar todas essas operações a receberem a mesma natureza financeira.

A associação entidade → categoria habitual será uma evidência, não uma regra absoluta.

### 12.3 Aprendizagem temporal

O sistema poderá considerar informações recentes com maior peso, seguindo a lógica do RF-MOT-12.

Deverá reconhecer que hábitos e relações podem mudar.

Exemplo:

- Um estabelecimento muda de nome.
- Uma pessoa troca de conta.
- Uma conta deixa de pertencer ao usuário.
- Uma movimentação anteriormente recorrente deixa de ocorrer.

Associações antigas não deverão ser consideradas eternamente válidas.

### 12.4 Correções e reversões

O sistema deverá:

- Identificar correções posteriores.
- Evitar reaprender o mesmo evento.
- Reverter associações invalidadas.
- Resolver conflitos entre evidências.
- Preservar o histórico de decisões necessárias à auditoria.
- Evitar aprender com movimentações desfeitas como se continuassem válidas.

Cada evento deverá possuir identificação estável e processamento idempotente.

## 13. Algoritmos e tecnologias

A implementação deverá priorizar Kotlin puro e recursos nativos.

### 13.1 Camadas de interpretação

Camada 1 — Regras determinísticas

Reconhece padrões explícitos e seguros:

- Aplicação.
- Resgate.
- Transferência.
- Pagamento.
- Estorno.
- Tarifas.
- Identificadores bancários conhecidos.
- Associações exatas confirmadas.

Camada 2 — Normalização e reconhecimento textual

- Normalização Unicode.
- Tratamento de acentos.
- Normalização de espaços e pontuação.
- Tokens.
- Abreviações.
- Distância de edição.
- Similaridade textual.
- Reconhecimento de expressões localizadas.

Camada 3 — Reconhecimento de entidades

- Apelidos aprendidos.
- Associações por instituição.
- Variações de nomes.
- Identificadores de contrapartes.
- Evidências positivas e negativas.

Camada 4 — Classificação probabilística

Evolução do classificador bayesiano existente.

Poderá avaliar:

- Naive Bayes incremental.
- Regressão logística com SGD.
- Estatísticas de frequência.
- Peso temporal.
- Classificação contextual.

Camada 5 — Contexto financeiro

- Contas próprias.
- Transferências correspondentes.
- Investimentos.
- Cartões.
- Dívidas.
- Recorrências.
- Categorias e correções anteriores.

### 13.2 Algoritmos candidatos

Avaliar a utilização de:

- Naive Bayes incremental.
- Similaridade por tokens.
- Distância de edição.
- Hashes de tokens e n-gramas.
- Welford.
- EWMA.
- Mediana e MAD.
- Regressão logística online.

A adoção deverá ser justificada por testes.

Não é obrigatório implementar todos.

### 13.3 Tecnologias descartadas

Não utilizar:

- LiteRT.
- TensorFlow.
- Redes neurais.
- Modelos de linguagem.
- Serviços externos de IA.
- Serviços em nuvem.
- Bibliotecas proprietárias.
- Telemetria financeira.

Nenhuma dependência nova deverá ser adicionada sem auditoria e decisão registrada.

## 14. Confiança e comportamento autônomo

A confiança deverá ser avaliada por dimensão.

Exemplo:

| Dimensão | Confiança |
|---|---|
| Operação: transferência | 98% |
| Direção: saída | 99% |
| Entidade: Supermercado Boca Quente | 91% |
| Titularidade do destino: própria | 35% |
| Categoria: Alimentação | 89% |

Nesse exemplo, o Cryo sabe que houve uma transferência de saída, mas não sabe se o destino pertence ao usuário.

Portanto, não poderá transformar a movimentação em despesa nem em transferência interna sem resolver a titularidade.

### 14.1 Política de confiança

| Situação | Comportamento |
|---|---|
| Evidência exata e previamente confirmada | Reutilizar a associação |
| Alta confiança e sem conflito | Sugerir com destaque |
| Confiança intermediária | Apresentar sugestão para confirmação |
| Baixa confiança | Solicitar classificação |
| Evidências conflitantes | Apresentar a dúvida |
| Titularidade desconhecida | Não decidir entre transferência interna e saída externa |
| Operação financeira ambígua | Não efetivar uma classificação automática |

O limite de 60% do RF-MOT-12 deverá ser preservado como referência do classificador atual, mas não será automaticamente adotado para todas as dimensões.

A DLA deverá aprovar limites próprios após os testes.

### 14.2 Sugestão não é autorização

A UPIE poderá preencher sugestões durante a conferência, mas não deverá:

- Importar movimentações sem a seleção prevista no RF-IMP-09.
- Alterar categorias escolhidas manualmente.
- Converter uma movimentação em transferência interna sem evidência suficiente.
- Criar contas ou investimentos por inferência.
- Alterar saldos por conta própria.

A gravação continuará obedecendo ao fluxo de confirmação do Cryo.

## 15. Explicabilidade

Toda sugestão relevante deverá possuir uma justificativa interna.

Exemplos:

"Reconhecido como Supermercado Boca Quente porque esta descrição abreviada já foi associada ao estabelecimento em movimentações confirmadas."

"Identificado como transferência interna porque a conta de destino corresponde a outra conta cadastrada na sua Carteira."

"Identificado como aplicação financeira pelo padrão da operação e pela associação com um investimento cadastrado."

A explicação deverá ser simples e não revelar dados desnecessários.

Não apresentar porcentagens de confiança como se fossem garantias absolutas.

## 16. Segurança e privacidade

A UPIE deverá respeitar os requisitos RF-SEG existentes.

### 16.1 Memória persistente

O RF-SEG-02 determina atualmente que os resultados do motor permaneçam em memória e que a pequena quantidade persistida utilize HMAC-SHA256.

A UPIE introduz uma necessidade nova: persistir conhecimento semântico reutilizável.

Será necessário revisar formalmente esse requisito antes de implementar a memória.

### 16.2 Proteção dos dados

A proposta deverá avaliar:

- HMAC-SHA256 para identificadores e características que não precisem ser recuperados em texto.
- Proteção por chave do Android Keystore.
- Criptografia dos atributos que precisem ser recuperáveis.
- Persistência mínima.
- Separação entre dados originais e memória derivada.
- Exclusão da memória de aprendizagem.
- Controle de versão e migração.

Limitação importante: HMAC não permite recuperar o texto original nem realizar busca aproximada diretamente sobre ele.

Para reconhecimento textual, poderá ser necessário gerar representações protegidas de tokens ou n-gramas, ou utilizar armazenamento criptografado dos atributos estritamente necessários.

Essa decisão deverá ser documentada e testada contra os critérios do RF-SEG-02.

### 16.3 Regras obrigatórias

- Nenhuma descrição financeira em logs.
- Nenhuma comunicação externa.
- Nenhum treinamento na nuvem.
- Nenhuma telemetria.
- Nenhum dado real em testes.
- Nenhuma memória compartilhada entre modo real e modo de teste.
- Nenhuma dependência de rede.
- Nenhuma informação sensível desprotegida.

O RF-SEG-01, RF-SEG-03, RF-SEG-04, RF-SEG-07 e RF-SEG-08 deverão continuar respeitados.

## 17. Banco de dados e compatibilidade

A estrutura atual já possui:

- `Account`.
- `Tx`.
- `Category`.
- `Investment`.
- `CreditCard`.
- `importKey`.
- `accountId`.
- `toAccountId`.
- `investmentId`.

A UPIE deverá aproveitar essas entidades.

Não criar tabelas paralelas para representar contas, categorias ou movimentações que já existem.

Entretanto, a memória persistente poderá exigir novas estruturas específicas, por exemplo:

- Associações de entidades.
- Apelidos.
- Evidências de classificação.
- Relações entre descrições e operações.
- Eventos de aprendizagem.
- Identificadores protegidos.
- Versão da memória.

Os nomes e o formato definitivos dependerão da auditoria do banco atual.

Qualquer alteração deverá seguir PRC-04:

- Migração.
- Teste de migração.
- Schema exportado.
- Compatibilidade com backups anteriores.
- Testes de restauração.
- Preservação dos dados existentes.

Não alterar o banco de dados apenas para acomodar uma arquitetura teórica. Persistir somente o que for comprovadamente necessário.

## 18. Integração com os requisitos do PRD

| Requisito | Integração prevista |
|---|---|
| RF-CON-05 | Reutilizar transferências internas existentes |
| RF-MOT-12 | Evoluir o classificador bayesiano existente |
| RF-MOT-15 | Preservar os 500 testes de garantia |
| RF-MOT-13 | Respeitar desempenho e processamento fora da interface |
| RF-CFX-04 | Reaproveitar aprendizagem de apelidos |
| RF-IMP-01 a 04 | Receber dados dos leitores existentes |
| RF-IMP-05 | Preservar escolha de colunas |
| RF-IMP-09 | Apresentar sugestões na conferência |
| RF-IMP-10 e 11 | Preservar identificação de duplicidades |
| RF-IMP-12 e 13 | Preservar regras de faturas |
| RF-IMP-14 | Permitir desfazer importações integralmente |
| RF-IMP-19 | Manter tudo no dispositivo |
| RF-IMP-21 | Respeitar internacionalização dos extratos |
| RF-IMP-23 | Preservar identificação e exclusão por lote |
| RF-IMP-24 | Não interferir no ajuste de saldo |
| RF-SEG-01 e 02 | Revisar proteção e persistência da memória |
| RF-SEG-07 | Não registrar dados financeiros em logs |
| RF-SEG-08 | Preservar as decisões sobre banco de dados |
| RF-LNG-01 a 11 | Suportar as 14 línguas e futuras expansões |
| RF-MOE-01 a 07 | Respeitar moedas e formatos regionais |
| RF-DEV-02 e 03 | Isolamento integral do modo de teste |
| PRC-04 | Migrações, testes e definição de pronto |
| PRC-07 | Auditoria e aprovação de dependências |
| PRC-11 | Desenvolvimento somente após aprovação da DLA |

### 18.1 XPENC na 1.9

O importador XPENC deverá alimentar o mesmo pipeline de importação e o mesmo modelo de dados, preservando os tipos explícitos do arquivo.

A UPIE poderá auxiliar no reconhecimento de entidades e equivalências, sem substituir os dados originais nem criar classificações concorrentes.

## 19. Interface e experiência

A inteligência deverá trabalhar nos fluxos que o usuário já conhece.

Não deverá criar uma tela complexa de treinamento.

A principal experiência será durante a conferência de extratos.

A tela deverá mostrar:

- Descrição original.
- Entidade reconhecida.
- Natureza financeira.
- Categoria sugerida.
- Conta de origem e destino, quando aplicável.
- Explicação curta, quando necessária.
- Possibilidade de corrigir e confirmar.

O sistema deverá evitar perguntas repetidas quando já houver conhecimento confiável.

A experiência deverá ser traduzida nas línguas do Cryo, respeitando os requisitos de internacionalização.

## 20. Desempenho e recursos

A UPIE deverá ser leve.

Metas:

- Nenhum serviço permanente.
- Nenhum processo de aprendizagem contínuo em segundo plano.
- Aprendizagem incremental.
- Consultas indexadas.
- Processamento fora da linha principal da interface.
- Memória temporária liberada após o processamento.
- Nenhum retreinamento completo.
- Capacidade de processar extratos com milhares de movimentações.

A implementação deverá respeitar o RF-MOT-13 e não comprometer o limite de desempenho já estabelecido para o motor financeiro.

O tamanho adicional do APK e o consumo de RAM deverão ser medidos em builds reais.

Estimativas anteriores de tamanho e memória não constituem critérios de aceite até serem verificadas.

## 21. Testes obrigatórios

A UPIE deverá possuir testes unitários, testes de integração e testes de regressão.

### 21.1 Reconhecimento semântico

1. Reconhecer um estabelecimento por descrição completa.
2. Reconhecer o mesmo estabelecimento por abreviação.
3. Reconhecer variações entre bancos.
4. Evitar confundir estabelecimentos semelhantes.
5. Aprender com correções confirmadas.
6. Respeitar rejeições anteriores.
7. Não aprender com sugestões não confirmadas.
8. Corrigir associações após alterações posteriores.

### 21.2 Natureza financeira

1. Reconhecer despesa.
2. Reconhecer receita.
3. Reconhecer aplicação.
4. Reconhecer resgate.
5. Distinguir rendimento de resgate.
6. Distinguir pagamento de dívida de recebimento de empréstimo.
7. Não classificar aplicação como despesa de consumo.
8. Não classificar resgate como receita recorrente.
9. Reconhecer tarifa e encargos.

### 21.3 Transferências

1. Identificar transferência entre duas contas próprias.
2. Identificar transferência para terceiro.
3. Não contabilizar transferência interna como receita.
4. Não contabilizar transferência interna como despesa.
5. Classificar transferência externa como saída conforme o contexto.
6. Solicitar confirmação de titularidade quando necessário.
7. Aprender a titularidade confirmada.
8. Reconhecer as duas pontas de uma transferência.
9. Evitar duplicidade.
10. Não associar movimentações apenas por valor semelhante.

### 21.4 Internacionalização

1. Reconhecer diferentes nomenclaturas bancárias.
2. Interpretar descrições em diferentes idiomas.
3. Distinguir idioma da interface e origem do extrato.
4. Respeitar moedas e formatos regionais.
5. Reconhecer termos financeiros localizados.
6. Adicionar um idioma sem alterar o núcleo.
7. Testar escritas da direita para a esquerda.
8. Testar abreviações e codificações regionais.

### 21.5 Importação e integridade

1. Preservar a descrição original.
2. Preservar identificadores de importação.
3. Não duplicar movimentações.
4. Preservar pagamentos e faturas.
5. Preservar os saldos.
6. Desfazer a importação sem deixar aprendizagem inválida.
7. Preservar o modo de teste separado.
8. Não alterar movimentações escolhidas manualmente.
9. Preservar o funcionamento do XPENC.
10. Preservar os 500 testes de garantia do motor financeiro.

## 22. Métricas de qualidade

A avaliação deverá ser separada por dimensão.

| Dimensão | Indicadores |
|---|---|
| Natureza financeira | Precisão, revocação e taxa de correção |
| Direção | Acerto de entrada, saída e movimentação interna |
| Entidade | Reconhecimento correto e falsos agrupamentos |
| Categoria | Acurácia da primeira sugestão e correções |
| Titularidade | Identificação de contas próprias e terceiros |
| Confiança | Calibração e abstenção correta |
| Aprendizagem | Redução de correções repetidas |
| Desempenho | Tempo de processamento e consumo de memória |

O RF-MOT-12 estabelece 85% ou mais de acerto em movimentações separadas para teste, com sugestão a partir de 60% de certeza.

Esses critérios deverão ser preservados para o classificador existente.

A UPIE deverá acrescentar métricas específicas para natureza, entidade, direção e titularidade.

Não definir novos limites arbitrários antes de construir uma base de testes representativa.

## 23. Fases de implementação

Fase 1 — Auditoria técnica

- Auditar RF-MOT-12.
- Auditar RF-CFX-04.
- Auditar o importador.
- Auditar a funcionalidade de transferências.
- Auditar o modelo de investimentos.
- Auditar o banco de dados.
- Identificar estruturas reutilizáveis.
- Mapear lacunas.
- Documentar os impactos no PRD.

Entrega: relatório técnico de arquitetura atual e plano de evolução.

Fase 2 — Fundação semântica

- Definir o modelo semântico.
- Definir identificadores de operações.
- Criar normalização de descrições.
- Definir o vocabulário financeiro.
- Criar o avaliador de confiança.
- Implementar testes determinísticos.

Entrega: núcleo de interpretação sem aprendizagem persistente.

Fase 3 — Reconhecimento de entidades

- Implementar EntityResolver.
- Evoluir a aprendizagem de apelidos.
- Reconhecer descrições abreviadas.
- Diferenciar entidades semelhantes.
- Considerar o contexto bancário.

Entrega: reconhecimento reutilizável de entidades.

Fase 4 — Transferências e titularidade

- Integrar AccountResolver.
- Consultar as contas existentes.
- Reconhecer contas próprias.
- Identificar transferências externas.
- Associar as duas pontas quando disponíveis.
- Reutilizar `TRANSFER`, `accountId` e `toAccountId`.
- Integrar os tipos financeiros existentes.

Entrega: interpretação correta de transferências e operações relacionadas.

Fase 5 — Aprendizagem incremental e memória

- Integrar feedback.
- Persistir associações protegidas.
- Resolver conflitos.
- Implementar reversões.
- Garantir isolamento real/teste.
- Implementar versionamento e migração, se necessários.

Entrega: memória semântica local e incremental.

Fase 6 — Internacionalização

- Implementar LocalFinancialLexicon.
- Criar estruturas de vocabulário localizadas.
- Integrar os 14 idiomas atuais.
- Permitir expansão futura.
- Testar terminologias e sistemas locais.

Entrega: núcleo independente de idioma e país.

Fase 7 — Integração com importadores

- Integrar OFX, CSV, XLSX, XLS HTML e PDF.
- Integrar XPENC conforme a LA3 aprovada para 1.9.
- Preservar os leitores existentes.
- Apresentar sugestões na conferência.
- Integrar confirmação e correção.

Entrega: UPIE funcionando nos fluxos reais de importação.

Fase 8 — Validação e auditoria

- Testes unitários.
- Testes de integração.
- Testes de regressão.
- Testes com dados sintéticos internacionais.
- Backtests.
- Testes de segurança.
- Medição de desempenho e RAM.
- Auditoria de dependências.
- Verificação da compilação reproduzível.

Entrega: relatório de conformidade e versão candidata.

## 24. Critérios de definição de pronto

A UPIE somente estará concluída quando:

- O sistema interpretar a natureza financeira das movimentações.
- Reconhecer entidades e descrições equivalentes.
- Aprender com correções confirmadas.
- Distinguir transferências próprias de transferências para terceiros.
- Reutilizar as estruturas financeiras existentes.
- Reconhecer aplicações e resgates.
- Funcionar com terminologias financeiras internacionais.
- Respeitar os 14 idiomas atuais e permitir expansão.
- Integrar-se aos importadores existentes.
- Preservar o fluxo de conferência.
- Preservar a integridade do livro-razão.
- Não alterar saldos por inferência.
- Não duplicar movimentações.
- Respeitar os requisitos de segurança.
- Preservar os testes de garantia.
- Não adicionar dependências não aprovadas.
- Continuar local, offline e compatível com o F-Droid.

## 25. Decisões pendentes para aprovação da DLA

1. Escopo da 1.9: a UPIE será incluída na 1.9 como evolução do importador e classificador, ou terá uma versão própria posterior para evitar sobrecarregar o escopo já aprovado?
2. Autonomia: quais dimensões poderão ser sugeridas automaticamente e quais sempre precisarão de confirmação?
3. Titularidade: contas cadastradas na Carteira serão consideradas próprias por definição? A proposta inicial é sim, respeitando uma futura evolução para contas compartilhadas.
4. Transferência externa: confirmar que transferências para terceiros serão registradas como saídas/despesas, com categoria apropriada, salvo quando outra natureza financeira específica estiver identificada.
5. Memória: aprovar a revisão do RF-SEG-02 para permitir aprendizagem persistente protegida, mantendo o princípio de não armazenar descrições e valores em texto aberto no repositório de inteligência.
6. Internacionalização: aprovar a camada LocalFinancialLexicon como estrutura extensível, independente das traduções da interface.
7. Aprendizagem: confirmações explícitas e correções serão as fontes principais de aprendizagem; sugestões ignoradas não serão tratadas como confirmação.
8. XPENC: o leitor continuará respeitando os tipos explícitos do arquivo, utilizando a UPIE somente para auxiliar no reconhecimento de equivalências e entidades.

## 26. Decisão arquitetural final

A UPIE deverá transformar o Cryo em um aplicativo capaz de compreender progressivamente as movimentações financeiras de cada usuário.

Seu foco principal será a interpretação semântica e contextual dos registros, especialmente os importados de extratos bancários.

Ela deverá aprender:

- Como cada instituição descreve suas operações.
- Como estabelecimentos aparecem nos extratos.
- Quais abreviações representam as mesmas entidades.
- Quais contas pertencem ao usuário.
- Quando uma transferência é interna.
- Quando o dinheiro saiu para outra pessoa.
- Como aplicações, resgates e outras operações financeiras são representados.
- Como o usuário costuma classificar suas movimentações.

A inteligência deverá ser individual, incremental, local e explicável.

O FinancialEngine continuará responsável pelos cálculos e pela verdade financeira dos registros.

O PersonalLearningEngine aprenderá e fornecerá evidências.

O UnifiedEngine coordenará ambos.

A UPIE não deverá apenas ajudar o Cryo a calcular melhor. Deverá permitir que ele compreenda melhor cada movimentação, aprenda com o usuário e reduza continuamente o trabalho manual, sem comprometer a precisão financeira ou a privacidade.
