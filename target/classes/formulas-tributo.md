---
titulo: Fórmulas de Tributo — cadastro, sintaxe, funções e ordem de resolução (versão complementada pelo PO)
dominio: Motor Fiscal TOTVS
sistemas: [fiscal-motor-configurador, fiscal-calculating]
documentos_fiscais: [NFe, CTe, NFSe, CIOT]
biblioteca_avaliacao: exp4j
palavras_chave: [IPI, ICMS, ISS, INSS, IRRF, SEST, SENAT, PIS, COFINS, IBS, CBS, cenario fiscal, cadastro de tributo, tela formula de tributo, simular formula, formula, composicaoFormula, palavra reservada, funcao, SE, E, TRIBUTO, aliquota, base de calculo, valor do imposto, COMPONENTE_FRETE, CATEGORIA_COMPONENTE, ALIQUOTA_TRIBUTO, ALIQUOTA_ICMS, ALIQUOTA_CADASTRO, CIOT, retencao, teto mensal, reforma tributaria, traducao de formula, resolucao de formula, memoria de calculo]
---

# Fórmulas de Tributo no Motor Fiscal

> **Sobre esta versão.** É o documento do time, **mantido integralmente**, com complementos do PO (domínio de negócio) e ajustes de pontos já decididos. O que foi acrescentado ou alterado está marcado como **[Complemento PO]** ou **[Ajuste PO]**. Onde o conteúdo técnico original não pôde ser confirmado pelo PO, ele foi mantido como está e sinalizado.
>
> Data da versão: 2026-11-24.

Este documento explica como uma fórmula de tributo é cadastrada no **fiscal-motor-configurador** e como ela é traduzida e resolvida pelo **fiscal-calculating** do Motor Fiscal. Cada seção foi escrita para ser lida de forma independente.

O documento tem três partes:
- **Parte 1 – Guia do usuário:** passo a passo nas telas e receitas prontas por tributo, para quem vai configurar.
- **Parte 2 – Referência técnica:** sintaxe, palavras reservadas, funções e ordem de resolução.
- **Parte 3 – Complemento de domínio [Complemento PO]:** regras de negócio, Reforma Tributária, CIOT em profundidade, decisões do PO e pontos em aberto.

---
---

# Parte 1 – Guia do usuário

## Passo a passo: como configurar o cálculo de um tributo nas telas do Motor Fiscal

O cálculo de um tributo depende de quatro cadastros ligados entre si:

```
Fórmula de Tributo (base)  ─┐
                            ├─> Tributo ──> Cenário Fiscal ──> cálculo do documento
Fórmula de Tributo (valor) ─┘
```

**1. Criar a fórmula da base de cálculo.**
- Menu **Configurador → Fórmula de Tributo → Incluir**.
- Informe **Nome** (sem espaços e sem os sinais `/ * - + ;`, por exemplo `BASE_IPI`), **Descrição** e **Destino da Redução**.
- Monte a **Composição da Fórmula** clicando nos operadores e nas variáveis do painel lateral.
- Use **Simular** para testar com valores fictícios. Depois salve.

**2. Criar a fórmula do valor do tributo.**
- Repita o passo 1 com outro nome (por exemplo `VALOR_IPI`).
- Para reaproveitar a base, insira a fórmula da base pela seção **Fórmulas** do painel lateral (por exemplo `BASE_IPI * ALIQUOTA_TRIBUTO / 100`).

**3. Criar ou editar o Tributo.**
- Menu **Configurador → Tributo**.
- Informe o **Tipo de Tributo** (por exemplo IPI).
- Em **Fórmula Base de Cálculo**, selecione a fórmula do passo 1.
- Em **Fórmula Valor Tributo**, selecione a fórmula do passo 2.
- Preencha **Alíquota** quando a fórmula usar `ALIQUOTA_TRIBUTO` (veja a próxima seção).
- Ajuste os demais campos, como Código de Tributação, Arredonda/Trunca e Números Decimais.

**4. Vincular o Tributo ao Cenário Fiscal.**
- Menu **Configurador → Cenário Fiscal**: inclua o Tributo no cenário que se aplica à operação.
- **Só os tributos do cenário escolhido para a operação são calculados.**

> **[Complemento PO] Caminhos de menu.** Nas telas, o caminho completo é **Configurador de Tributos > Fórmula de Tributo**, **Configurador de Tributos > Tributo** e **Configurador de Tributos > Cenário Fiscal**. O cadastro de componentes fica em **Cadastros > Componentes**. O campo de CST do Tributo chama-se **Código Situação Tributária (CST)**.

> **[Complemento PO] Fórmula Global e fórmula de Grupo.** Em **Tributo** e **Fórmula de Tributo**, o registro **Global** é só um modelo demonstrativo. Ele não pode ser vinculado a Tributo de Grupo nem a Cenário Fiscal de cliente. Para usar, **copie** a fórmula Global e salve como Grupo. Um Tributo de Grupo só enxerga fórmulas de Grupo. Isso é uma exceção ao comportamento dos outros cadastros (Alíquota, Território, Natureza da Operação), nos quais o Global é consumido diretamente.

> **[Complemento PO] Quem enxerga o quê.** Cada cliente (tenant) vê só as próprias fórmulas, mais os modelos Globais. Fórmulas de um cliente nunca aparecem para outro.

## De onde vem a alíquota: ALIQUOTA_TRIBUTO e ALIQUOTA_ICMS

- **`ALIQUOTA_TRIBUTO`** usa **apenas** o campo **Alíquota** do cadastro do Tributo. Se esse campo estiver vazio ou zerado, a função retorna **0** e o imposto sai **zerado, sem erro**. Use-a para tributos de alíquota fixa por tributo, como IPI, PIS e COFINS.
- **`ALIQUOTA_ICMS`**:
  - se o campo **Alíquota** do Tributo estiver preenchido (maior que zero), usa esse valor;
  - caso contrário, busca no cadastro de **Alíquotas** pela origem e destino (país, estado, cidade) e pelo tipo de tributo.
  - Use-a quando a alíquota varia por UF ou município, como ICMS e ISS.
- **No cálculo da NFe**, a alíquota informada no resultado vem de `ALIQUOTA_ICMS` quando o tipo de tributo contém "ICMS", e de `ALIQUOTA_TRIBUTO` nos demais tributos.
- Alíquotas entram na fórmula como **percentual**: divida por 100 (`* ALIQUOTA_TRIBUTO / 100`).

> **[Complemento PO] Ordem de prioridade da alíquota** (vale para `ALIQUOTA_ICMS` e `ALIQUOTA_CADASTRO`):
> 1. Alíquota informada direto no Tributo (diferente de zero).
> 2. Alíquota de **Grupo** no Cadastro de Alíquotas.
> 3. Alíquota **Global** no Cadastro de Alíquotas.
> 4. Se nada for encontrado, **erro de cálculo** e a operação não é processada.
>
> **Alíquota zero no Tributo não significa isento.** Zero é o sinal para buscar no Cadastro de Alíquotas (nas variáveis que fazem essa busca). Isento é tratado pelo CST.
>
> **Vigência.** O Cadastro de Alíquotas tem data de início e fim. A alíquota usada é a vigente na data da operação. Para vigência sem fim, o padrão é `31/12/2099`. Para planejar mudança de alíquota, cadastre duas alíquotas com os mesmos critérios e datas consecutivas.
>
> **Origem e destino.** No Cadastro de Alíquotas, a opção `Todos` em estado ou cidade vale para qualquer valor e tem menor especificidade que um estado ou cidade informado.

## Receita: fórmula de IPI na NFe

- **Fórmula base** — nome sugerido `BASE_IPI`:
  ```
  PRODUTO_QUANTIDADE * PRODUTO_VALOR_UNITARIO
  ```
- **Fórmula valor** — nome sugerido `VALOR_IPI`:
  ```
  BASE_IPI * ALIQUOTA_TRIBUTO / 100
  ```
- **Tributo IPI:** preencher o campo **Alíquota** com a alíquota do IPI do produto (TIPI).

**Limitação importante:** a legislação costuma incluir na base do IPI o frete, o seguro e outras despesas acessórias. **O motor de NFe não tem funções para frete, seguro, outras despesas nem desconto.** Ele só oferece `PRODUTO_QUANTIDADE`, `PRODUTO_VALOR_UNITARIO`, `ALIQUOTA_ICMS` e `ALIQUOTA_TRIBUTO`. Hoje não é possível compor essa base completa por fórmula na NFe. Confirme a regra com a equipe fiscal.

> **[Complemento PO] Escopo da NF-e.** A NF-e está no escopo da IA, mas ainda **não tem especificação de domínio** no manual do Motor. Trate as receitas de NF-e como orientação técnica, sem parecer fiscal.

## Receita: fórmula de ICMS na NFe

- **Fórmula base** — nome sugerido `BASE_ICMS`:
  ```
  PRODUTO_QUANTIDADE * PRODUTO_VALOR_UNITARIO
  ```
- **Fórmula valor** — nome sugerido `VALOR_ICMS`:
  ```
  BASE_ICMS * ALIQUOTA_ICMS / 100
  ```
- **Alíquota:** deixe o campo Alíquota do Tributo vazio para usar o cadastro de **Alíquotas** por UF de origem e destino, ou preencha para fixar o valor.
- **Redução de base:** pode ser feita na própria fórmula, por exemplo `PRODUTO_QUANTIDADE * PRODUTO_VALOR_UNITARIO * ( 1 - 0.20 )`.
- **Mesma limitação do IPI:** não há funções para frete, seguro, outras despesas ou desconto na NFe.

## Receita: fórmulas com condição na NFe (SE)

Exemplo — base com desconto de 10% para quantidade acima de 10:

```
SE ( PRODUTO_QUANTIDADE > 10 ; PRODUTO_QUANTIDADE * PRODUTO_VALOR_UNITARIO * 0.9 ; PRODUTO_QUANTIDADE * PRODUTO_VALOR_UNITARIO )
```

`SE` funciona na NFe e no CIOT. **Hoje não funciona em CT-e/NFS-e.**

> **[Ajuste técnico, 2026-11-24] SE em CT-e e NFS-e.** A decisão do PO era tratar `SE`, `E` e os comparadores como válidos em qualquer documento. A verificação no código do fiscal-calculating mostrou que os motores de CT-e e NFS-e (`FormulaBaseCalculoServiceImpl` e `FormulaValorImpostoServiceImpl`) **não registram** `SE`, `E` nem os comparadores no exp4j, e não trocam `;` por `,`. Uma fórmula com `SE` ou comparador em CT-e/NFS-e **falha no cálculo**. Até que o suporte seja implementado, a IA **não deve sugerir** `SE`, `E` nem comparadores em CT-e/NFS-e. O uso confirmado é na NF-e e no CIOT.

## Receita: ICMS e ISS no CTe/NFSe com componentes de frete

- **Fórmula base** — por componente:
  ```
  COMPONENTE_FRETE[FRETE_PESO] + COMPONENTE_FRETE[PEDAGIO]
  ```
- **Fórmula base** — por categoria de componente:
  ```
  CATEGORIA_COMPONENTE[categoria;ALIQUOTA_ICMS]
  ```
- **Fórmula valor:**
  ```
  BASE_ICMS_CTE * ALIQUOTA_ICMS / 100
  ```
- Os códigos e categorias aparecem no painel lateral da tela (seções **Componente de Frete** e **Categoria**). Eles vêm do cadastro **Cadastros > Componentes**.
- **Use uma única alíquota por fórmula** (`ALIQUOTA_TRIBUTO`, `ALIQUOTA_CADASTRO` ou `ALIQUOTA_ICMS`). O motor substitui apenas a primeira encontrada, nesta prioridade.
- **`SE`, `E` e comparadores não funcionam hoje em CTe/NFSe** (ver ajuste técnico acima).

> **[Complemento PO] Formas de declarar componentes** (CT-e e NFS-e):
>
> | Forma | Sintaxe | Observação |
> |---|---|---|
> | Por componente | `COMPONENTE_FRETE[codigo]` | Cada novo componente exige ajuste manual na fórmula |
> | Por categoria | `CATEGORIA_COMPONENTE[categoria]` | Agrupa vários componentes. A categoria **não é obrigatória** no componente: um componente sem categoria não entra na soma |
> | Todos | `COMPONENTES[]` | Soma de **todos** os componentes enviados na requisição |
>
> **Alíquota embutida ("por dentro").** Para embutir o imposto na própria base, acrescente `;ALIQUOTA_TRIBUTO` na declaração: `CATEGORIA_COMPONENTE[FRETE;ALIQUOTA_TRIBUTO] + CATEGORIA_COMPONENTE[PEDAGIO;ALIQUOTA_TRIBUTO]`. Sem isso, a base é a soma simples dos componentes (fórmula "direta") e a alíquota só entra na fórmula de valor.
>
> **Componentes do cliente.** Os componentes são criados no TMS Comercial e integrados ao Motor. O **Código** do componente deve ser idêntico ao enviado pelo TMS Operacional na requisição. A **Descrição** do componente tem limite de **15 caracteres**, porque vai para o XML do CT-e. Na NFS-e, os componentes servem de base do cálculo, mas **não aparecem** no documento enviado à prefeitura.
>
> **Hífen no código.** O hífen dentro de `[ ]` quebra a fórmula (ver dicas abaixo). Como os componentes vêm do TMS Comercial, confira se o código não tem hífen antes de usar o componente por código. Alternativa: usar `CATEGORIA_COMPONENTE` ou `COMPONENTES[]`.
>
> **Quando o CT-e ou a NFS-e é decidido.** Quem decide se a operação sai como CT-e ou NFS-e é o **Cenário Fiscal** (campo Modelo Documento), não o sistema de origem. Por isso, a fórmula pertence ao cenário do documento certo.

## Receita: retenções do CIOT (INSS, IRRF, SEST, SENAT)

> **[Ajuste PO]** O ISS **não faz parte** do CIOT. Os impostos do CIOT são **INSS, SEST, SENAT e IRRF**. A variável `ALIQUOTA_ISS_TRANSPORTE` listada pelo time técnico não deve ser orientada. Em cada fórmula, use a **variável de alíquota do próprio imposto**. A variável `ALIQUOTA_GENERICA` aparece na memória de cálculo como rótulo interno e não é a orientação ao usuário.

Todo imposto do CIOT tem **duas fórmulas** (base e valor).

- **Base de cálculo** (exemplo do SEST, 20% do frete):
  ```
  VALOR_FRETE * 0.2
  ```
  Nome sugerido: `BASECALCULO_SEST_TRANSPORTE`.
- **Valor do tributo** (SEST):
  ```
  BASECALCULO_SEST_TRANSPORTE * ( ALIQUOTA_SEST_TRANSPORTE / 100 )
  ```
  Nome sugerido: `VALOR_SEST_TRANSPORTE`.
- **Com redução** (a conferir, ver pendência na Parte 3):
  ```
  VALOR_FRETE * ( 1 - PERCENTUAL_REDUCAO / 100 ) * ALIQUOTA_SEST_TRANSPORTE / 100
  ```
- **Com teto** (exemplo genérico):
  ```
  SE ( BASECALCULO_SEST_TRANSPORTE * ( ALIQUOTA_SEST_TRANSPORTE / 100 ) > 500 ; 500 ; BASECALCULO_SEST_TRANSPORTE * ( ALIQUOTA_SEST_TRANSPORTE / 100 ) )
  ```
- As retenções do CIOT também dependem do cadastro **Retenção de Tributos**.

> **[Complemento PO]** Mais detalhes do CIOT (INSS por faixa, teto mensal com acumulado, IRRF) estão na Parte 3, seção "CIOT em profundidade".

## Usando a tela Fórmula de Tributo: dicas e cuidados

- **Ao salvar a composição, a tela insere espaços** automaticamente em volta de `+ - * / ( )`.
- **A tela não insere espaços em volta de `;`, `^`, `>`, `<`, `==`, `<>`.** Digite esses itens já com espaço.
- **Não use `^` (potência).** A ajuda da tela lista esse operador, mas o motor de cálculo o trata como nome de fórmula e o cálculo falha.
- **Não use hífen (`-`) em códigos de componente de frete** usados dentro de `[ ]`. A tela separa o hífen como operador e a função quebra.
- **O botão Simular só testa a matemática.** Ele substitui as variáveis pelos valores digitados e calcula a expressão pura. Não valida se as funções existem para o documento, nem `SE` ou comparadores. **Uma simulação bem-sucedida não garante que o cálculo real funcione.**
- **O nome da fórmula nunca pode conter os sinais `/`, `*`, `-`, `+` e `;`.** O motor entende esses sinais como operação matemática. Use `_` para separar palavras.
- **Valores com casa decimal sempre com ponto**, nunca vírgula (`0.2`, não `0,2`).
- **O nome da fórmula não pode ter espaços** e não deve ser parte do nome de outra fórmula usada junto (evite `BASE` e `BASE_IPI` na mesma fórmula).

> **[Complemento PO]** Mais dicas de negócio:
> - **O nome da fórmula é livre.** `BASECALCULO_` e `BASE_CALCULO_` são só sugestões. O que vale é **usar exatamente o mesmo nome** na definição e na referência. Sufixos como `_DIRETA`, `_EMBUTIDA`, `_INTEGRAL` e `_SE` são descritivos e não mudam o cálculo.
> - **Renomear uma fórmula** que é citada por outra faz o cálculo falhar. Antes de renomear, ajuste quem a referencia. A **Auditoria** (menu `...` da fórmula) mostra quem renomeou, quando, e de qual nome para qual.
> - **Excluir uma fórmula não é bloqueado**, mesmo que ela esteja ligada a Tributos. O sistema não avisa. Excluir uma fórmula em uso interrompe o cálculo dos Tributos que a usam. Confira os vínculos antes.
> - **Alterar uma fórmula vale para as próximas operações.** Documentos já emitidos não são recalculados.
> - **Fórmula Global não é editável** pelo cliente.

## Checklist antes de colocar uma fórmula em produção

- [ ] Sei para qual documento é (NFe, CTe, NFSe, CIOT) e usei só funções desse documento.
- [ ] Cada item da fórmula está separado por espaço.
- [ ] A composição tem de 5 a 3000 caracteres, contando os espaços.
- [ ] Usei **ponto** como separador decimal.
- [ ] Os nomes das fórmulas não têm os sinais `/ * - + ;` nem espaços.
- [ ] Nenhum nome de fórmula (ou de tributo em `TRIBUTO[...]`) está contido em outro usado na mesma fórmula.
- [ ] Criei a fórmula de base e a de valor, e as duas estão vinculadas ao Tributo.
- [ ] Se usei `ALIQUOTA_TRIBUTO`, o campo **Alíquota** do Tributo está preenchido.
- [ ] O Tributo está no Cenário Fiscal correto.
- [ ] A fórmula e o Tributo são de **Grupo** (não Global).
- [ ] Não há referência circular entre fórmulas.
- [ ] Não usei `^`, nem `SE`, `E` ou comparadores em CTe/NFSe.
- [ ] No CIOT, usei a variável de alíquota do próprio imposto.
- [ ] Conferi o resultado na memória de cálculo de um documento de teste (não só no Simular).
- [ ] Alíquotas e composição da base foram confirmadas pela equipe fiscal ou contábil.

---

# Parte 2 – Referência técnica

---

## Visão geral: quem cadastra e quem resolve a fórmula de tributo

- O **fiscal-motor-configurador** apenas **armazena** a fórmula de tributo como texto livre, no campo `composicaoFormula` da entidade `FormulaTributo`.
- O **fiscal-calculating** **traduz** a fórmula: troca palavras reservadas (funções e nomes de outras fórmulas) por números. Depois **resolve** a expressão numérica com a biblioteca **exp4j**.
- Existe um motor de resolução diferente para cada tipo de documento fiscal: NFe, CTe/NFSe e CIOT. Por isso **as funções disponíveis mudam conforme o documento**.

| Motor | Classe no fiscal-calculating | Uso |
|---|---|---|
| NFe | `FormulaNFeServiceImpl` | Nota Fiscal eletrônica |
| CTe/NFSe – Base de cálculo | `FormulaBaseCalculoServiceImpl` | Base de cálculo (VBC) de CTe e NFSe |
| CTe/NFSe – Valor do imposto | `FormulaValorImpostoServiceImpl` | Valor do tributo de CTe e NFSe |
| CTe/NFSe – Alíquota | `FormulaAliquotaServiceImpl` | Busca de alíquota de CTe e NFSe |
| CIOT | `FormulaCiotServiceImpl` | Retenções de transporte (INSS, IRRF, SEST, SENAT) |
| Legado | `FormulaServiceImpl` | Motor genérico antigo |

> **[Complemento PO] Quais fluxos usam fórmula.** Passam pelo Cenário Fiscal e usam fórmula de tributo: **CT-e, NFS-e e CIOT**. O **MDF-e não calcula imposto**, não passa pelo Cenário Fiscal e não usa fórmula. O **CIOT calcula mas não gera documento**: o Motor devolve o cálculo ao Financeiro, e o envio ao Fisco é da Suíte Logística.

---

## Cadastro da fórmula de tributo no fiscal-motor-configurador

A entidade `FormulaTributo` (tabela `formula_tributo`) tem os campos abaixo.

| Campo | Tipo | Obrigatório | Regra |
|---|---|---|---|
| `id` | UUID | gerado | — |
| `nome` | texto | sim | Único, sem diferenciar maiúsculas/minúsculas, entre registros não excluídos. **É o identificador usado para referenciar a fórmula dentro de outra fórmula.** |
| `descricao` | texto | não | — |
| `percentualMVA` | decimal ≥ 0 | não | Margem de valor agregado |
| `percentualReducao` | decimal ≥ 0 | não | Se for maior que zero, o valor do imposto no CTe/NFSe é calculado com e sem redução |
| `destinoReducao` | enum | sim | `OUTRAS` ou `ISENTO` |
| `composicaoFormula` | texto | não | Entre 5 e 3000 caracteres. É a fórmula em si. |

Regras importantes do cadastro:

- **A sintaxe da fórmula não é validada no cadastro.** A API só valida o tamanho. Erros de escrita só aparecem no momento do cálculo, como `RegraNegocioException` ("Erro ao calcular toExpression...").
- Ao alterar ou excluir uma fórmula, o configurador publica uma mensagem no Pub/Sub (`FormulaTributoPublisher`) para invalidar o cache de fórmulas no fiscal-calculating.
- O fiscal-calculating busca fórmulas referenciadas pelo nome exato, via `GET /formula-tributo/nome/{nome}` (`buscarPorNomeIdentico`).
- Um **Tributo** aponta para duas fórmulas:
  - `formulaBaseCalculo`: fórmula da **base de cálculo** (VBC).
  - `formulaTributo`: fórmula do **valor do imposto**.
- A tabela `formula_variavel` (entidade `FormulaVariavel`, com nome/valor/descrição) **não é lida por nenhum motor de cálculo**. Cadastrar uma variável ali não a torna utilizável numa fórmula.

> **[Complemento PO] Campos do formulário, em linguagem de tela.** *Nome* e *Descrição* são obrigatórios na tela (o manual do Motor trata a Descrição como obrigatória). *Percentual MVA* é usado em ICMS interestadual. *Percentual de Redução* reduz a base. *Destino da Redução* só habilita com redução preenchida e define em qual coluna do livro fiscal o valor abatido vai: **Outras** ou **Isento**. Toda fórmula pode ser **copiada** (menu `...`) para servir de ponto de partida.
>
> **Integração por API.** Cadastro, edição e exclusão também podem ser feitos por API em JSON.

---

## Sintaxe da fórmula: como o texto é quebrado em palavras (tokenização)

O motor quebra a `composicaoFormula` **somente por espaço simples** (`split(" ")`). Cada pedaço é chamado de "palavra".

**Regra de ouro: todo operador, parêntese, número, função e nome de fórmula precisa estar separado por espaço.**

| Escrita | Resultado |
|---|---|
| `( PRODUTO_QUANTIDADE * PRODUTO_VALOR_UNITARIO )` | ✅ Correto |
| `(PRODUTO_QUANTIDADE * PRODUTO_VALOR_UNITARIO)` | ❌ O motor procura uma fórmula chamada `(PRODUTO_QUANTIDADE` |
| `BASE*2` | ❌ O motor procura uma fórmula chamada `BASE*2` |
| `BASE * 2` | ✅ Correto |
| `COMPONENTE_FRETE[FRETE;ALIQUOTA_ICMS]` | ✅ Parâmetros entre colchetes, separados por `;` e **sem espaço** |
| `COMPONENTE_FRETE[FRETE; ALIQUOTA_ICMS]` | ❌ O espaço quebra a função em duas palavras |

O separador decimal de números é **ponto**: `1.5`, não `1,5`. *(Confirmado pelo PO em 2026-11-24, vale para todos os casos.)*

---

## Palavras reservadas: como o motor classifica cada palavra da fórmula

A classificação é feita por `FuncaoUtils.isPalavraReservada`.

**Não são palavras reservadas.** Estes itens vão direto para a expressão matemática:

- Operadores aritméticos: `+` `-` `*` `/`
- Parênteses: `(` `)`
- Separadores: `,` `;`
- Comparadores: `==` `<>` `>` `>=` `<` `<=` (e combinações de `<>=!`)
- As palavras `SE` e `E`
- Números: `10`, `0.5`, `1.25`

**Todo o resto é palavra reservada** e passa por uma de duas resoluções:

1. **Função.** Se a palavra está no enum de funções, ela é executada e trocada pelo número retornado. O nome é comparado sem diferenciar maiúsculas; o que vem entre `[ ]` é ignorado na identificação e usado como parâmetro.
2. **Nome de outra fórmula de tributo.** Se não é função, o motor busca no configurador uma `FormulaTributo` com esse `nome`, resolve a fórmula dela recursivamente e troca a palavra pelo resultado.

Se a palavra não é função nem nome de fórmula existente, o cálculo falha com "Formula de Tributo não encontrada com o nome: X".

---

## Funções disponíveis no motor de NFe

Enum: `FuncaoNFeEnum`. Classe do motor: `FormulaNFeServiceImpl`.

| Função | Retorno |
|---|---|
| `PRODUTO_VALOR_UNITARIO` | Valor unitário do produto da NFe |
| `PRODUTO_QUANTIDADE` | Quantidade do produto da NFe |
| `ALIQUOTA_ICMS` | Alíquota de ICMS encontrada para a operação |
| `ALIQUOTA_TRIBUTO` | Alíquota do tributo |

Também são suportados:

- a condicional `SE ( condicao ; valor_se_verdadeiro ; valor_se_falso )`;
- os comparadores `==` `<>` `>` `>=` `<` `<=`.

A função `E` **não** está registrada no motor de NFe.

---

## Funções disponíveis no motor de CTe e NFSe

Enum: `FuncaoCteNfseEnum`. Classes: `FormulaBaseCalculoServiceImpl`, `FormulaValorImpostoServiceImpl` e `FormulaAliquotaServiceImpl`.

| Função | Parâmetros | Retorno |
|---|---|---|
| `PRODUTO_VALOR_UNITARIO` | — | Valor unitário do produto |
| `PRODUTO_QUANTIDADE` | — | Quantidade do produto |
| `ALIQUOTA_ICMS` | — | Alíquota de ICMS |
| `ALIQUOTA_TRIBUTO` | — | Alíquota do tributo |
| `ALIQUOTA_CADASTRO` | — | Alíquota cadastrada |
| `ALIQUOTA_ISS` | — | Alíquota de ISS *(incluída por decisão do PO, 2026-11-24; não aplica a priorização; fonte pendente, GAP-006)* |
| `ALIQUOTA_INSS` | — | Alíquota de INSS *(incluída por decisão do PO, 2026-11-24; não aplica a priorização; fonte pendente, GAP-006)* |
| `COMPONENTE_FRETE[...]` | `codigo;...` separados por `;` | Valor de um componente de frete pelo código |
| `CATEGORIA_COMPONENTE[...]` | `categoria;...` | Soma de componentes por categoria |
| `COMPONENTES[...]` | parâmetros separados por `;` | Valor de todos os componentes |
| `TRIBUTO[param]` | um parâmetro | Valor de outro tributo, considerando origem, destino e cenário |

Regras específicas de CTe/NFSe:

- **`SE`, `E` e comparadores não funcionam hoje em CTe/NFSe.** Os motores de CT-e/NFS-e não os registram no exp4j, e uma fórmula condicional falha no cálculo. *(Ajuste técnico, 2026-11-24: a decisão do PO de tratá-los como válidos foi revista após verificação no código.)*
- **`ALIQUOTA_ISS` e `ALIQUOTA_INSS`** podem ser usadas em CTe/NFSe, direcionadas ao imposto indicado no nome (decisão do PO, 2026-11-24). Elas **não aplicam a priorização** de alíquota (Tributo, Grupo, Global). A fonte exata do percentual segue pendente (GAP-006).
- No motor de valor do imposto, se uma função de componente recebe só um parâmetro, o motor completa sozinho com a alíquota atual e com `false`.

---

## Funções disponíveis no motor de CIOT

Enum: `FuncaoCiotEnum`. Classe do motor: `FormulaCiotServiceImpl`.

| Função | Retorno |
|---|---|
| `ALIQUOTA_ISS_TRANSPORTE` | Alíquota de ISS transporte *(existe no motor, mas o ISS não faz parte do CIOT; não orientar)* |
| `ALIQUOTA_SEST_TRANSPORTE` | Alíquota de SEST |
| `ALIQUOTA_SENAT_TRANSPORTE` | Alíquota de SENAT |
| `ALIQUOTA_INSS_TRANSPORTE` | Alíquota de INSS transporte |
| `ALIQUOTA_IRRF_TRANSPORTE` | Alíquota de IRRF transporte |
| `ALIQUOTA_GENERICA` | Escolhe a alíquota pelo tipo do tributo. *(Rótulo interno que aparece na memória de cálculo. Para o usuário, orientar a variável do imposto.)* |
| `VALOR_FRETE` | Valor do frete |
| `VALOR_ACUMULADO_RETENCAO_IRRF` | Valor acumulado de retenções de IRRF |
| `PERCENTUAL_REDUCAO` | Percentual de redução do tributo |
| `VALOR_ACUM_DESCONTO` | Valor acumulado de descontos |
| `TRIBUTO[param]` | Valor de outro tributo *(em implementação no CIOT; pode ser usada nas orientações, decisão do PO, 2026-11-24)* |

O CIOT suporta:

- `SE ( condicao ; verdadeiro ; falso )`;
- `E ( a ; b )`, que retorna 1 quando os dois argumentos valem 1 e 0 caso contrário;
- os comparadores `==` `<>` `>` `>=` `<` `<=`.

No CIOT, qualquer palavra que não esteja no `FuncaoCiotEnum` é tratada como nome de fórmula.

> **[Complemento PO] Significado de negócio das variáveis do CIOT.**
>
> | Variável | O que é, em linguagem de negócio |
> |---|---|
> | `VALOR_FRETE` | Valor do frete enviado pelo Financeiro (`valorFrete`). É o ponto de partida da base de todos os impostos do CIOT |
> | `VALOR_ACUM_DESCONTO` | Quanto **já foi retido** (descontado) daquele motorista, daquele imposto, no mês. Vem do controle de Retenção de Tributos (por Ator + Tipo de Tributo + mês) |
> | `VALOR_ACUMULADO_RETENCAO_IRRF` | **Valor bruto acumulado** do IRRF no mês, incluindo o acumulado externo (valores de outros softwares). **Não é sinônimo** de `VALOR_ACUM_DESCONTO` |
> | `PERCENTUAL_REDUCAO` | Percentual de redução aplicado à base do IRRF |

---

## Condicionais e comparadores: SE, E, ==, <>, >, >=, <, <=

- Os comparadores retornam **1** (verdadeiro) ou **0** (falso).
- `SE ( c ; v ; f )` retorna `v` se `c == 1`, senão retorna `f`.
- `E ( a ; b )` retorna 1 só se `a == 1` e `b == 1`. Existe apenas no CIOT.
- O separador de argumentos na fórmula é `;`. Antes da avaliação, os motores de NFe e CIOT trocam `;` por `,`.
- Os comparadores têm precedência menor que a aritmética: `A + 1 > B * 2` faz as contas primeiro e compara depois.
- Os comparadores só funcionam, hoje, nos motores de **NFe** e **CIOT**. Em CT-e/NFS-e, falham no cálculo.

Exemplo de fórmula de CIOT:

```
SE ( VALOR_FRETE > 1000 ; VALOR_FRETE * ALIQUOTA_INSS_TRANSPORTE / 100 ; 0 )
```

Exemplo com `E`, só no CIOT:

```
SE ( E ( VALOR_FRETE > 0 ; PERCENTUAL_REDUCAO < 100 ) ; VALOR_FRETE * ( 1 - PERCENTUAL_REDUCAO / 100 ) ; 0 )
```

> **[Complemento PO] Como ler um SE encadeado.** Um `SE` dentro de outro é uma cascata de faixas: o sistema testa a primeira condição. Se for verdadeira, aplica o resultado e para. Se for falsa, testa a próxima, e assim por diante, até o último resultado ("padrão"). A **ordem importa**: a primeira condição verdadeira vence. Escreva as faixas em sequência, sem buraco entre elas.

---

## Ordem de resolução da fórmula (passo a passo)

O algoritmo é o mesmo em todos os motores (`toExpression`):

1. A fórmula é recebida como texto. No CTe/NFSe, antes de tudo, o nome da alíquota é pré-substituído (veja a seção sobre alíquota).
2. O texto é quebrado por espaço em palavras.
3. As palavras são percorridas **da esquerda para a direita**.
4. Cada palavra reservada é tratada assim:
   - se é função, é executada e vira número;
   - se é nome de outra fórmula, essa fórmula é buscada e resolvida **recursivamente, em profundidade** (a fórmula filha é resolvida inteira antes de seguir) e vira número.
5. O número substitui **todas** as ocorrências da palavra no texto (`replaceAll(palavra, valor + " ")`).
6. Ao fim, o texto só tem números e operadores. Esse texto vai para o exp4j, que avalia com a precedência matemática: parênteses > unário > `*` `/` > `+` `-` > comparadores.
7. O resultado é arredondado para **2 casas decimais com HALF_EVEN** (arredondamento bancário).

**Arredondamento intermediário:** cada fórmula filha é arredondada para 2 casas **antes** de entrar na fórmula mãe. Com várias fórmulas aninhadas, o arredondamento se acumula.

A **memória de cálculo** (`memoriaCalculo`) registra a fórmula original, a fórmula traduzida (já com números) e o resultado. É o principal recurso para depurar uma fórmula.

> **[Complemento PO] Arredondamento (decisão do PO, 2026-11-24).** No CT-e, o Motor arredonda a 2 casas cada valor individualmente, por componente, e o documento é a soma dos valores arredondados. Ex.: base do IBS/CBS por componente `293.93 + 14.28 + 490.02 = 798.23`; sobre o total seria `798.24`, e o `798.23` está correto. O total do tributo é apurado sobre a base total (CBS `798.23 * 0.9 / 100 = 7.18`), enquanto a soma dos componentes pode dar `7.19`. **A diferença de 1 centavo é esperada**: o TMS a aceita e o Fisco recebe só o total do tributo. Ao explicar uma diferença de centavos, a IA deve citar esse arredondamento por componente e **não tratar como erro**.

---

## Ordem de resolução entre etapas no CTe/NFSe: alíquota, base de cálculo e valor do imposto

O cálculo de um tributo de CTe/NFSe segue esta ordem:

1. **Alíquota.** É encontrada pelo `CalculadoraAliquotaCTeImpl` / `FormulaAliquotaServiceImpl`.
2. **Base de cálculo (VBC).** Resolve a fórmula `formulaBaseCalculo` do tributo (`CalculadoraBaseCalculoCTeImpl` → `FormulaBaseCalculoServiceImpl`). Os componentes usados ficam guardados junto da base.
3. **Valor do imposto.** Resolve a fórmula `formulaTributo` do tributo (`CalculadoraValorImpostoCTeImpl` → `FormulaValorImpostoServiceImpl`) e recebe os componentes da etapa anterior.
4. **Redução.** Se `percentualReducao` da fórmula for maior que zero, o valor é calculado duas vezes: uma com redução e uma sem (valor original).

### Pré-substituição da alíquota no CTe/NFSe

Antes de traduzir a fórmula, o motor troca o nome da alíquota pelo valor já encontrado. Ele escolhe **apenas a primeira** que a fórmula contiver, nesta prioridade:

1. `ALIQUOTA_TRIBUTO`
2. `ALIQUOTA_CADASTRO`
3. `ALIQUOTA_ICMS`

Se a fórmula de base de cálculo não citar nenhuma alíquota, o motor usa a alíquota citada na fórmula do valor do imposto. **Recomendação:** use um único tipo de alíquota por fórmula.

---

## Composição de fórmulas: uma fórmula usando outra

Para reaproveitar uma fórmula, escreva o **nome exato** dela dentro de outra fórmula. Exemplo com duas fórmulas cadastradas:

- `VALOR_MERCADORIA` = `PRODUTO_QUANTIDADE * PRODUTO_VALOR_UNITARIO`
- `BASE_ICMS` = `VALOR_MERCADORIA * ( 1 - 0.2 )`

Ao resolver `BASE_ICMS`, o motor resolve `VALOR_MERCADORIA` primeiro, arredonda para 2 casas, substitui o nome pelo valor e então calcula.

Regras para nomes de fórmulas referenciadas:

- O nome **não pode conter espaço**.
- O nome **não deve conter caracteres especiais de expressão regular** (`. + * ? ( ) { } | ^ $ \`), porque a substituição usa `replaceAll`.
- **Um nome não deve estar contido em outro nome usado na mesma fórmula.** Com `BASE` e `BASE_ICMS` na mesma fórmula, a substituição de `BASE` corrompe `BASE_ICMS`.
- **Não crie referência circular** (A usa B e B usa A). Não há detecção de ciclo e o cálculo termina em estouro de pilha (StackOverflowError).
- O nome **não pode coincidir com o nome de uma função** (por exemplo `PRODUTO_QUANTIDADE`), porque a função tem prioridade.

> **[Complemento PO] Regras de nome na orientação ao usuário (decisão do PO, 2026-11-24).** O Sistema **não valida o nome ao salvar**: o erro só aparece no cálculo, e o usuário precisa ajustar o nome. Por isso a IA deve **sempre conferir os nomes que sugere** e alertar quando o usuário propuser um nome que descumpra as regras acima. Além do nome contido em outro (ex.: `BASECALCULO_IBSCBS` e `BASECALCULO_IBSCBS_ICMS17` na mesma fórmula), vale lembrar que as **mesmas regras valem para o nome do tributo dentro de `TRIBUTO[...]`**. Ao sugerir nomes, use prefixos que se diferenciem desde o início (`BASE_ICMS` e `VALOR_ICMS`).

> **[Complemento PO] Uma base pode servir a várias fórmulas de valor.** Por exemplo, uma única base de ISS pode alimentar fórmulas de valor diferentes, conforme a alíquota ou o tratamento aplicado.

---

## Erros comuns e armadilhas ao escrever fórmulas de tributo

| Sintoma | Causa provável | Correção |
|---|---|---|
| "Formula de Tributo não encontrada com o nome: X" | Falta espaço entre os itens, erro de digitação, ou a palavra não é função naquele motor | Separar tudo por espaço e conferir o nome |
| "Função X não encontrada!" | A palavra existe no `FuncaoEnum` genérico mas não no enum do motor do documento (ex.: `COMPONENTE_FRETE` na NFe, `BASE_CALCULO_ISS_TRANSPORTE` no CTe) | Usar só as funções do motor daquele documento |
| Erro de expressão com `SE` ou `>` no CTe/NFSe | Os motores de CT-e/NFS-e não registram `SE`, `E` nem comparadores | Não usar condicionais em CT-e/NFS-e. Se a regra exigir condição, acionar o time técnico |
| Valor levemente diferente do esperado | Arredondamento a 2 casas por componente e por etapa (comportamento esperado, decisão do PO, 2026-11-24) | Explicar a diferença de centavos; não tratar como erro |
| Cálculo trava ou estoura a pilha | Referência circular entre fórmulas | Remover o ciclo |
| `abs`, `sqrt`, `floor` etc. não funcionam | Toda palavra fora da lista de não reservadas é tratada como nome de fórmula | Não usar funções nativas do exp4j |
| Erro com função de parâmetro | Espaço dentro de `[ ]` ou separador errado | Usar `FUNCAO[a;b]`, sem espaço e com `;` |
| Erro ao usar `^` | O `^` não está na lista de itens não reservados e é tratado como nome de fórmula, embora a ajuda da tela o liste | Não usar potência; multiplicar explicitamente |
| Simulação na tela funciona, cálculo real falha | O Simular só avalia a matemática com valores digitados; não valida funções por documento, `SE` nem comparadores | Testar com um documento real e conferir a memória de cálculo |
| Imposto sai zerado sem erro | `ALIQUOTA_TRIBUTO` com o campo Alíquota do Tributo vazio retorna 0 | Preencher a Alíquota no cadastro do Tributo |
| Imposto não aparece no documento | Tributo não vinculado ao Cenário Fiscal da operação | Incluir o Tributo no Cenário Fiscal |
| Nome trocado de forma estranha na fórmula traduzida | Um nome de fórmula (ou de tributo em `TRIBUTO[...]`) está contido em outro. O cálculo retorna erro | Usar nomes que não se contenham, com prefixos distintos |
| **[Complemento PO]** Cálculo falha com um nome de fórmula | O nome tem espaço, `/ * - + ;` ou caracteres especiais | Usar só letras, números e `_` |
| **[Complemento PO]** Embutido não fecha como esperado | Escrita manual `( 1 - ALIQUOTA / 100 )` em vez de `;ALIQUOTA_...` no componente | Usar `;ALIQUOTA_CADASTRO` dentro da declaração do componente |
| **[Complemento PO]** Cálculo falha com número decimal | Uso de vírgula como separador | Usar ponto (`0.2`) |
| **[Complemento PO]** Cálculo falha depois de renomear uma fórmula | Outra fórmula ainda cita o nome antigo | Ajustar quem referencia. Consultar a Auditoria da fórmula |
| **[Complemento PO]** Imposto de CIOT parou de ser retido para um motorista | Teto mensal já atingido no controle de Retenção de Tributos | Conferir o acumulado do ator no mês |
| **[Complemento PO]** Cálculo de um tributo sumiu depois de excluir uma fórmula | A exclusão não é bloqueada mesmo com vínculos | Restaurar a fórmula (nova inclusão com o mesmo nome) e vincular de novo |
| **[Complemento PO]** Operação de CT-e/NFS-e cai em tributação inesperada | Outro Cenário Fiscal foi eleito (território, tomador ou classe fiscal) | Conferir a seleção do cenário antes de culpar a fórmula |
| **[Ajuste técnico]** Tributo de CIOT falha ao calcular a alíquota | No CIOT, o motor escolhe a alíquota de todo tributo pelo nome do Tipo de Tributo e só reconhece exatamente `INSS`, `SEST`, `SENAT` e `IRRF`. Os tipos vêm da carga inicial do sistema e raramente mudam, mas um tipo renomeado (ex.: `Inss`, `INSS AUTONOMO`) deixa de ser reconhecido | Conferir o nome do Tipo de Tributo do tributo que falhou |
| **[Ajuste técnico]** Tributo de ICMS na NF-e sem alíquota de ICMS no resultado ou fora dos totais de ICMS | Na NF-e, o motor só trata como ICMS o Tipo de Tributo cujo nome contém "ICMS" | Conferir o nome do Tipo de Tributo |
| **[Complemento PO]** Componente não entra na base | Componente sem categoria numa fórmula por `CATEGORIA_COMPONENTE`, ou código diferente do enviado pelo TMS | Conferir categoria e código do componente |

---

## Exemplos de fórmulas de tributo válidas

Valor da mercadoria (NFe ou CTe/NFSe):

```
PRODUTO_QUANTIDADE * PRODUTO_VALOR_UNITARIO
```

Valor do imposto com alíquota (NFe):

```
( PRODUTO_QUANTIDADE * PRODUTO_VALOR_UNITARIO ) * ALIQUOTA_ICMS / 100
```

Base de cálculo com componente de frete (CTe/NFSe):

```
COMPONENTE_FRETE[FRETE_PESO] + COMPONENTE_FRETE[PEDAGIO]
```

Condicional na NFe:

```
SE ( PRODUTO_QUANTIDADE > 10 ; PRODUTO_VALOR_UNITARIO * 0.9 ; PRODUTO_VALOR_UNITARIO )
```

Retenção com teto no CIOT (SEST, teto de 500):

```
SE ( BASECALCULO_SEST_TRANSPORTE * ( ALIQUOTA_SEST_TRANSPORTE / 100 ) > 500 ; 500 ; BASECALCULO_SEST_TRANSPORTE * ( ALIQUOTA_SEST_TRANSPORTE / 100 ) )
```

---

# Parte 3 – Complemento de domínio [Complemento PO]

## 1. Cenário Fiscal: quando a fórmula é usada

O Cenário Fiscal é quem decide **quais tributos são calculados** na operação. Uma fórmula só roda se o Tributo dela estiver no cenário eleito.

A seleção do cenário tem três fases:

1. **Validação básica:** só cenários **ativos** e do **tipo** da operação (Entrada, Saída ou CIOT).
2. **Território e tomador:** cruza origem, destino, tomador, condição de contribuinte do ICMS e entidade governamental.
3. **Desempate por classes fiscais:** só quando mais de um cenário sobra. Pesos: **Estabelecimento 9, Ator 5, Produto 2, Natureza da Operação 1**. A maior soma vence.

Para o CT-e e a NFS-e, o cenário também define o **tipo de documento** (campo Modelo Documento). Isso não é automático: o usuário precisa cadastrar os territórios e o cenário com o modelo desejado.

> **Cenário não fica gravado no documento.** Excluir um cenário não altera documentos já emitidos, só as próximas operações.

## 2. Tributo: campos que afetam a fórmula

| Campo do Tributo | Efeito |
|---|---|
| **Fórmula Base de Cálculo** e **Fórmula Valor Tributo** | As duas fórmulas deste documento |
| **Alíquota Tributo** | Se maior que zero, é a alíquota usada. Zero manda buscar no Cadastro de Alíquotas (nas variáveis que fazem essa busca) |
| **Imposto Retido** e **Responsável pela Retenção** | Indica retenção e quem retém (Tomador ou Adquirente) |
| **Ação no Total do Documento** | **Somar**, **Subtrair** (retenções e descontos) ou **Não Aplicar** (calcula sem alterar o total) |
| **Classificação Tributária** | Só para IBS e CBS. Fornece o `cClassTrib` |

Um tributo **vinculado a cenário não pode ser excluído**. O sistema lista os cenários na mensagem.

## 3. Reforma Tributária: IBS e CBS no CT-e

IBS-UF, IBS-Município e CBS são calculados **por fora**. A base não carrega o próprio imposto. Há **dois modelos de base** em uso, e cada cliente adota um deles para todos os cálculos.

### Modelo A — base reduzida por PIS/COFINS

A base parte do valor original dos componentes e aplica **redução de 9,25%** (PIS 1,65% + COFINS 7,60%). O ICMS tem base própria ("por dentro"), sem relação com a base do IBS/CBS.

```
CATEGORIA_COMPONENTE[Frete] + CATEGORIA_COMPONENTE[Pedagio] + CATEGORIA_COMPONENTE[Adicional]
```

com **Percentual de Redução = 9.25** na fórmula.

Exemplo (2026, frete `1795.59`): base do IBS/CBS `1629.50`; IBS-UF 0,1% = `1.63`; IBS-Município 0% = `0.00`; CBS 0,9% = `14.67`. O ICMS (12% por dentro) soma no total.

### Modelo B — base líquida de ICMS

A base subtrai o ICMS apurado pelo próprio Motor, usando `TRIBUTO[...]`.

```
COMPONENTES[] - TRIBUTO[ICMS_CST_000_NAO_DESTACADO]
```

Valor do tributo:

```
BASECALCULO_IBSCBS * ( ALIQUOTA_CADASTRO / 100 )
```

Exemplo (2026, frete `850.00`): ICMS não destacado `102.00` (não soma no total); base do IBS/CBS `748.00`; IBS-UF `0.75`; IBS-Município `0.00`; CBS `6.73`.

Segundo exemplo (2026, frete `850.00`, ICMS de 17%, cenário "SC - SC ICMS 17"), com os nomes reais do cliente:

| Fórmula ou tributo | Texto | Resultado |
|---|---|---|
| Base do ICMS não destacado (por fora, sem alíquota) | `COMPONENTES[]` | `850.00` |
| Valor do ICMS (`ICMS_CST_000_NAO_DESTACADO_17`) | `BASECALCULO_ICMS_NAO_DESTACADO * ( ALIQUOTA_ICMS / 100 )` | `144.50` |
| Base do IBS/CBS | `COMPONENTES[] - TRIBUTO[ICMS_CST_000_NAO_DESTACADO_17]` | `850.0 - 144.5 = 705.50` |
| Valor do IBS/CBS | `BASECALCULO_IBSCBS_ICMS17 * ( ALIQUOTA_CADASTRO / 100 )` | IBS-UF `0.71`, IBS-Município `0.00`, CBS `6.35` |

Nenhum dos quatro soma no total do documento (`vtotDfe` e `vprest` ficam em `850.00`). A base por fora não tem alíquota; ela entra só na fórmula de valor. Com um só componente não há diferença de centavos.

Aqui há **dependência de ordem**: o ICMS é calculado antes, porque a base do IBS/CBS consome o resultado dele.

| Aspecto | Modelo A | Modelo B |
|---|---|---|
| Retirado da base do IBS/CBS | PIS/COFINS (9,25%) | ICMS apurado |
| Como aparece | Redução de base, sem rótulo | Subtração explícita por `TRIBUTO[...]` |
| Base do ICMS | Frete com ICMS embutido | Frete cru |
| ICMS soma no total? | Sim | Não (não destacado) |

**Regras comuns:**
- Em 2026, as alíquotas de transição são IBS-UF `0,1%`, IBS-Município `0%` e CBS `0,9%`.
- IBS e CBS saem com **Ação no Total do Documento = Não Aplicar** e não somam no total em 2026.
- O IBS e a CBS exigem **Classificação Tributária** (`cClassTrib`) no Tributo.
- A virada de 2027 (fim de PIS/COFINS) exige que o **cliente revise a própria parametrização**. O produto não faz isso sozinho.
- **Referência circular** entre ICMS e IBS/CBS não é permitida (o ICMS não pode depender do IBS/CBS).

## 4. CIOT em profundidade

**Para que serve.** O Motor calcula as **retenções do transportador autônomo** a partir do valor do frete e devolve ao Financeiro, que desconta o valor no pagamento do motorista. O Motor não gera documento do CIOT. O envio dos dados do CIOT ao Fisco é da Suíte Logística.

**Impostos:** INSS, SEST, SENAT e IRRF. Cada um tem duas fórmulas (base e valor). O ISS não faz parte.

**Origem da alíquota:**

| Modelo | Impostos | Como a alíquota é determinada |
|---|---|---|
| **Fixa** | SEST, SENAT | Percentual no cadastro do Tributo |
| **Por faixa** | INSS, IRRF | Faixas progressivas (alíquota-faixa), com teto e deduções |

O campo `servicoTransporte` da requisição define a origem da alíquota do **INSS**: `true` usa a alíquota fixa do Tributo; `false` usa a alíquota-faixa. O IRRF **sempre** usa a alíquota-faixa.

**Exemplo canônico (SEST), `valorFrete` 1785.01:**

```
# Base: BASECALCULO_SEST_TRANSPORTE
VALOR_FRETE * 0.2                      → 357.00

# Valor: VALOR_SEST_TRANSPORTE
BASECALCULO_SEST_TRANSPORTE * ( ALIQUOTA_SEST_TRANSPORTE / 100 )   → 357.00 * 1.5% = 5.35
```

SENAT é idêntico, com alíquota `1.0` (`3.57`). Na **memória de cálculo**, a alíquota aparece como `ALIQUOTA_GENERICA`. Isso é só o rótulo interno e está correto.

**INSS com teto mensal controlado pela fórmula** (cliente com alíquota fixa de 11% e teto de 932.31):

```
# Base: BASECALCULO_INSS
VALOR_FRETE * 0.2

# Valor: VALOR_INSS
SE ( VALOR_ACUM_DESCONTO >= 932.31 ; 0 ; SE ( ( ( BASECALCULO_INSS * 0.11 ) + VALOR_ACUM_DESCONTO ) > 932.31 ; 932.31 - VALOR_ACUM_DESCONTO ; BASECALCULO_INSS * 0.11 ) )
```

Leitura: se o acumulado já bateu o teto, retorna zero; se a operação estourar o teto, retorna só o que falta; senão, retorna o INSS cheio. Assim, a soma das retenções do mês nunca passa do teto.

**IRRF (alíquota-faixa):**

```
# Base: BASECALCULO_IRRF_TRANSPORTE
( ( VALOR_ACUMULADO_RETENCAO_IRRF + VALOR_FRETE ) - ( PERCENTUAL_REDUCAO / 100 ) ) * 0.1

# Valor: VALOR_IRRF_TRANSPORTE
( BASECALCULO_IRRF_TRANSPORTE * ( ALIQUOTA_IRRF_TRANSPORTE / 100 ) ) - VALOR_ACUM_DESCONTO
```

O IRRF parte de **10%** do frete (os outros usam 20%). As deduções da faixa (`deducaoFaixa` e `deducaoPorDependente`) **não aparecem na fórmula**: são aplicadas pela mecânica da alíquota-faixa. O número de dependentes vem do cadastro do Ator.

**IRRF por tabela progressiva com SE (alternativa).** Permite refletir a segunda redução do IRRF para recebimentos entre 5.000,01 e 7.350,00:

```
SE ( BASECALCULO_IRRF <= 5000 ; 0 ; SE ( BASECALCULO_IRRF <= 7350 ; ( BASECALCULO_IRRF * 0.275 ) - 908.07 - ( 978.62 - ( 0.133145 * BASECALCULO_IRRF ) ) ; ( BASECALCULO_IRRF * 0.275 ) - 908.07 ) )
```

A redução adicional zera exatamente em 7.350,00, sem degrau na transição. **Limitações:** a alíquota vira um número fixo na conta (não aparece como variável na memória de cálculo) e **não há dedução por dependente**.

**Ação da chamada (`tipoAcao`):**

| Ação | Efeito no controle de retenções |
|---|---|
| `SIMULACAO` | Só calcula e retorna. Não grava |
| `GERACAO` | Calcula e **grava** a retenção. Repetir o mesmo transporte do mesmo ator gera erro de duplicidade |
| `CANCELAMENTO` | Estorna (exclusão lógica). A movimentação deixa de contar no acumulado |

**Controle de retenções.** Acumula por **Ator + Tipo de Tributo + mês**. É daí que vem `VALOR_ACUM_DESCONTO`. O **acumulado externo** (valores de outros softwares) só entra no cálculo do **IRRF**.

**Resposta.** O cálculo é assíncrono: a resposta chega na URL de retorno informada na requisição, inclusive os erros de negócio. `valorReceber` = valor do frete menos a soma dos impostos retidos.

**Pré-requisitos do cálculo do CIOT:** Ator (por código externo), cidades de origem e destino cadastradas, Tributos ativos, Cenário Fiscal do tipo CIOT, fórmulas de base e valor e alíquotas-faixa vigentes na data do transporte.

## 5. Memória de cálculo e monitoramento

A memória de cálculo fica em **Monitoramento > Operação**. Alterna a fórmula escrita ("Traduzindo") e a fórmula já com valores ("Resolvendo"). Para investigar, filtre pelo **ID da Operação** ou pelo **Código Externo**. Para CIOT, filtre pelo modelo `CI`. No CIOT, o `codigoExterno` do payload é o **número do fechamento no Financeiro**.

Exemplo (ISS, fórmula direta):

```
Traduzindo Alíquota: ALIQUOTA_TRIBUTO
Resolvendo Alíquota: 2.00
Traduzindo fórmula da Base de Cálculo: CATEGORIA_COMPONENTE[FRETE] + CATEGORIA_COMPONENTE[PEDAGIO]
Resolvendo fórmula da Base de Cálculo: 15.0 + 0.0
Resultado Base de Cálculo: 15.00
Resolvendo fórmula do Valor do Tributo: 15.00 * ( 2.00 / 100 )
Resultado do cálculo do Valor do Tributo: 0.30
```

Na alíquota embutida, o log mostra o valor já substituído: `CATEGORIA_COMPONENTE[FRETE;2.00]`.

## 6. Auditoria da fórmula

A Fórmula de Tributo é auditada (menu `...` da fórmula e **Monitoramento > Auditoria**, entidade "Fórmula de Tributo"). São acompanhados: Nome, Descrição, Composição da Fórmula, Percentual MVA, Percentual de Redução e Destino da Redução. Exclusões só aparecem em **Monitoramento > Auditoria**. A auditoria responde "quem mudou a composição ou renomeou, quando e de quê para quê".

## 7. Decisões do PO (2026-11-24)

| Tema | Decisão |
|---|---|
| `SE`, `E` e comparadores | Devem valer para qualquer documento. Funcionam na NF-e e no CIOT. **Ajuste técnico (2026-11-24): hoje não funcionam em CT-e/NFS-e**; o suporte depende de implementação |
| NF-e | Fica no escopo da IA, fora do manual do Motor |
| Separador decimal | Ponto em todos os casos |
| Alíquota no CIOT | A IA orienta a variável do imposto |
| Papel da IA | Apenas sugere |
| ISS no CIOT | Não faz parte do CIOT (decisão de 2026-11-10) |
| Exclusão de fórmula vinculada | Sem bloqueio nem aviso (decisão de 2026-11-16) |

## 8. Pontos em aberto (a IA não deve afirmar)

| Ponto | O que a IA diz hoje |
|---|---|
| `SE`, `E` e comparadores em CT-e/NFS-e | Não funcionam hoje (verificado no código, 2026-11-24). Não orientar o uso. A implementação do suporte está pendente de decisão |
| Referência circular | "O sistema não impede. Evite." |
| Arredondamento a 2 casas por componente | Comportamento esperado. Explicar como causa de diferença de 1 centavo entre o total do tributo e a soma dos componentes |
| `PERCENTUAL_REDUCAO` | Pode já devolver o percentual dividido por 100. Se for o caso, o `/ 100` escrito na fórmula divide duas vezes. A confirmar |
| Fonte da alíquota de `ALIQUOTA_ISS` e `ALIQUOTA_INSS` em CT-e/NFS-e | Podem ser orientadas (decisão do PO). Não aplicam a priorização Tributo, Grupo, Global. Não afirmar de onde leem o percentual (GAP-006) |
| IBS/CBS: a composição é igual para qualquer CST e `cClassTrib`? | Não afirmar. Seguir os modelos A e B |
| Precedência entre ajuste manual na tela de Retenção de Tributos e gravação pela API | Não afirmar |
| Enquadramento da faixa do INSS/IRRF e aplicação do teto da faixa | Não afirmar. Se o teto da faixa deve limitar o INSS é ponto em aberto |
| Regra de reutilização de fórmula entre Grupos | Não afirmar |

## 9. Glossário [Complemento PO]

| Termo | Significado |
|---|---|
| **Base de cálculo** | Valor sobre o qual o imposto incide |
| **Valor do tributo** | Resultado de aplicar a alíquota sobre a base |
| **CST** | Código de Situação Tributária |
| **cClassTrib** | Classificação tributária do IBS e da CBS |
| **Tenant** | Cada cliente, com dados isolados |
| **Global / Grupo** | Registro padrão da administração central / registro do próprio cliente |
| **Cenário Fiscal** | Conjunto de regras que define quais tributos se aplicam à operação |
| **Memória de cálculo** | Passo a passo da resolução, em Monitoramento > Operação |
| **Alíquota-faixa** | Cadastro de faixas progressivas com alíquota, teto e deduções (INSS e IRRF) |
| **Retenção de Tributos** | Controle dos valores retidos, por Ator, Tipo de Tributo e mês |
| **Por dentro / por fora** | Imposto embutido na própria base / imposto fora da base |

---

## Perguntas frequentes sobre fórmulas de tributo

**Como cadastro uma fórmula de tributo?**
Pela API `/formula-tributo` do fiscal-motor-configurador, ou pela tela **Configurador de Tributos > Fórmula de Tributo**. Informe `nome`, `destinoReducao` e `composicaoFormula` (entre 5 e 3000 caracteres) e, se precisar, `percentualMVA` e `percentualReducao`.

**O cadastro valida se a fórmula está correta?**
Não. Só o tamanho é validado. A fórmula é interpretada somente no cálculo, no fiscal-calculating.

**Qual é o separador entre os itens da fórmula?**
Espaço simples. Todo operador, parêntese, número, função e nome de fórmula precisa estar separado por espaço.

**Posso usar `-`, `+`, `*`, `/` ou `;` no nome de uma fórmula?**

Não. O motor entende esses sinais como operação matemática. Use só letras, números e `_` (ex.: `BASE_ICMS`, não `BASE-ICMS`).

**Qual é o separador decimal?**
Ponto (`0.2`). Nunca vírgula.

**Qual é o separador de parâmetros de função e de argumentos do SE?**
Ponto e vírgula (`;`), sem espaços dentro dos colchetes.

**Posso usar SE em fórmula de CTe ou NFSe?**
Hoje não. `SE` e os comparadores funcionam na NF-e e no CIOT, e `E` só no CIOT. Os motores de CT-e e NFS-e não os registram, e a fórmula falha no cálculo.

**Como uma fórmula usa outra?**
Escrevendo o nome exato da outra fórmula como uma palavra. A fórmula referenciada é resolvida antes, recursivamente.

**Em que ordem a fórmula é resolvida?**
1. Pré-substituição da alíquota (só no CTe/NFSe).
2. Palavras da esquerda para a direita.
3. Fórmulas aninhadas em profundidade, cada uma arredondada para 2 casas.
4. Avaliação matemática final no exp4j.
5. Arredondamento HALF_EVEN para 2 casas.

**Em que ordem os valores de um tributo são calculados no CTe/NFSe?**
Alíquota, depois base de cálculo (`formulaBaseCalculo`), depois valor do imposto (`formulaTributo`). Com redução, o valor é calculado com e sem redução.

**A tabela formula_variavel funciona como variável na fórmula?**
Não. Nenhum motor de cálculo a consulta.

**Preciso fazer uma fórmula de IPI. Como faço?**
Na NFe, siga quatro passos:
1. Crie a fórmula de base `BASE_IPI` = `PRODUTO_QUANTIDADE * PRODUTO_VALOR_UNITARIO`.
2. Crie a fórmula de valor `VALOR_IPI` = `BASE_IPI * ALIQUOTA_TRIBUTO / 100`.
3. Vincule as duas ao Tributo IPI e preencha o campo Alíquota do Tributo.
4. Inclua o Tributo no Cenário Fiscal.

Observação: o motor de NFe não tem funções para frete, seguro e outras despesas, então a base completa exigida por lei não pode ser composta por fórmula.

**Preciso fazer uma fórmula de ICMS. Como faço?**
Na NFe, use a base `BASE_ICMS` = `PRODUTO_QUANTIDADE * PRODUTO_VALOR_UNITARIO` e o valor `VALOR_ICMS` = `BASE_ICMS * ALIQUOTA_ICMS / 100`. Com o campo Alíquota do Tributo vazio, a alíquota vem do cadastro de Alíquotas por origem e destino. No CTe/NFSe, a base costuma usar `COMPONENTE_FRETE[...]` ou `CATEGORIA_COMPONENTE[...]`.

**Qual a diferença entre ALIQUOTA_TRIBUTO e ALIQUOTA_ICMS?**
- `ALIQUOTA_TRIBUTO` usa só o campo Alíquota do Tributo e retorna 0 se ele estiver vazio.
- `ALIQUOTA_ICMS` usa o campo Alíquota do Tributo se estiver preenchido; senão, busca no cadastro de Alíquotas por origem, destino e tipo de tributo.

**Posso usar frete, seguro ou desconto numa fórmula de NFe?**
Não. O motor de NFe só oferece `PRODUTO_QUANTIDADE`, `PRODUTO_VALOR_UNITARIO`, `ALIQUOTA_ICMS` e `ALIQUOTA_TRIBUTO`. Componentes de frete só existem no CTe/NFSe, e `VALOR_FRETE` só existe no CIOT.

**Se a simulação da tela deu certo, a fórmula está correta?**
Não necessariamente. O Simular só calcula a expressão com os valores digitados. Ele não valida se as funções existem para o documento nem se `SE` e comparadores são suportados.

**Posso usar potência (^)?**
Não. Apesar de aparecer na ajuda da tela, o motor de cálculo não reconhece `^` e o cálculo falha.

**Como depurar uma fórmula?**
Pela memória de cálculo (Monitoramento > Operação) e pelos logs "Traduzindo formula" e "Resolvendo calculo" do fiscal-calculating. Eles mostram a fórmula original e a fórmula já com os números.

**[Complemento PO] Posso usar uma fórmula Global no meu Tributo?**
Não. A fórmula Global é só um modelo. Copie-a para criar uma fórmula de Grupo e vincule a de Grupo ao Tributo.

**[Complemento PO] Qual fórmula uso para IBS e CBS no CT-e?**
Depende do modelo de base adotado pelo cliente: **A** (redução de 9,25% de PIS/COFINS) ou **B** (subtraindo o ICMS com `TRIBUTO[...]`). Pergunte qual modelo o cliente usa. A virada de 2027 exige revisão pelo cliente.

**[Complemento PO] Como limito a retenção mensal de um imposto do CIOT?**
Duas formas: pelo teto da alíquota-faixa (INSS e IRRF) ou controlando o teto na própria fórmula de valor com `SE` e `VALOR_ACUM_DESCONTO` (exemplo do INSS na Parte 3).

**[Complemento PO] O CIOT calcula ISS?**
Não. O CIOT calcula INSS, SEST, SENAT e IRRF.

**[Complemento PO] A IA cria a fórmula por mim?**
Não. A IA apenas sugere a fórmula. A criação e o vínculo ao Tributo e ao Cenário Fiscal são feitos pelo usuário na tela.

**[Complemento PO] Por que o imposto de um documento mudou depois que alterei a fórmula?**
A alteração vale para as **próximas** operações. Documentos já emitidos não são recalculados. Use a Auditoria da fórmula para ver quem mudou, quando e o quê.
