# Atividade de Teste Caixa-Branca: Cenário 3 (Processamento de Pedidos)

**Aluno:** Thiago Fernandes Almeron de Arruda (RA 249175)
**Disciplina:** Testes de Software (Facens)
**Código-base:** `ProcessadorPedidos` (Java), métodos `calcularAcrescimo(...)` e `processar(...)`

---

## Sumário

1. [Introdução e cenário](#1-introdução-e-cenário)
2. [Instruções de execução](#2-instruções-de-execução)
3. [Análise estática](#3-análise-estática)
4. [Grafos de fluxo de controle e convenções](#4-grafos-de-fluxo-de-controle-e-convenções)
5. [Cálculo de V(G)](#5-cálculo-de-vg)
6. [Caminhos básicos independentes](#6-caminhos-básicos-independentes)
7. [Matriz de casos de teste e resultados](#7-matriz-de-casos-de-teste-e-resultados)
8. [Correções implementadas e comparação antes/depois](#8-correções-implementadas-e-comparação-antesdepois)
9. [Limitações](#9-limitações)
10. [Conclusão e referências](#10-conclusão-e-referências)

---

## 1. Introdução e cenário

O cenário 3 trata de uma classe que calcula o total de um pedido:

- soma os preços dos itens;
- aplica 10% de desconto a clientes VIP com subtotal acima de R$ 100,00;
- acrescenta uma taxa conforme a forma de pagamento: PIX sem taxa; crédito à vista com +3%; crédito parcelado com +8%.

O método `processar` chama `calcularAcrescimo`, guarda o total no atributo `ultimoTotal` e devolve o atributo `aprovado`.

O trabalho segue o roteiro caixa-branca:

1. inspeção estática do código original;
2. modelagem do fluxo de controle, cálculo da complexidade ciclomática e dos caminhos básicos;
3. testes que exercitam esses caminhos e comprovam os defeitos;
4. versão revisada com testes de regressão que comprovam as correções.

### Estrutura do repositório

```
atividade-caixa-branca/
├── original/                      # código-base sem alterações
│   └── ProcessadorPedidos.java
├── revisado/pedidos/              # versão corrigida e comentada
│   ├── ProcessadorPedidos.java
│   ├── FormaPagamento.java
│   └── ResultadoPedido.java
├── testes/                        # testes automatizados e scripts de execução
│   ├── Verificador.java           # mini-framework de testes (só JDK)
│   ├── TestesOriginal.java        # suíte do código original
│   ├── TestesRevisado.java        # suíte da versão revisada
│   ├── executar_testes.sh         # Linux/macOS
│   └── executar_testes.bat        # Windows
├── diagramas/                     # grafos: fonte (.dot) e imagens (.png/.svg)
├── evidencias/                    # saídas reais da execução dos testes
├── PLANO_DE_TESTE.xlsx            # somente a aba CAIXA BRANCA (ESTÁTICO) preenchida
└── README.md                      # este relatório
```

> **Sobre a linha 1 do original:** o código foi recebido como imagem, que começa na linha 2. A linha 1 foi mantida em branco para que a numeração do arquivo `original/ProcessadorPedidos.java` coincida exatamente com a do material da disciplina (L2 = `public class ProcessadorPedidos {` … L50 = `}`). Todas as referências "Lnn" deste relatório usam essa numeração.

---

## 2. Instruções de execução

**Requisito:** JDK 17 ou superior (`java -version`). Nenhuma biblioteca externa é necessária.

**Windows** (Prompt de Comando, na raiz do repositório):

```bat
testes\executar_testes.bat
```

**Linux / macOS / Git Bash:**

```sh
sh testes/executar_testes.sh
```

O script:

1. compila o **original** junto com `TestesOriginal` e executa;
2. compila o **revisado** junto com `TestesRevisado` e executa;
3. grava as saídas em `evidencias/saida_testes_original.txt` e `evidencias/saida_testes_revisado.txt`.

**Execução manual** (equivalente ao que o script faz):

```sh
javac -encoding UTF-8 -d build/original original/ProcessadorPedidos.java testes/Verificador.java testes/TestesOriginal.java
java -cp build/original TestesOriginal

javac -encoding UTF-8 -d build/revisado revisado/pedidos/*.java testes/Verificador.java testes/TestesRevisado.java
java -cp build/revisado TestesRevisado
```

**Resultado esperado:**

| Suíte | Casos | Passaram | Falharam | Observação |
|---|---|---|---|---|
| Original | 25 | 16 | 9 | As 9 falhas (DF01–DF09) são **esperadas**: cada uma comprova um defeito |
| Revisado | 27 | 27 | 0 | O script termina com código 1 se qualquer caso falhar |

---

## 3. Análise estática

A análise completa está na planilha **`PLANO_DE_TESTE.xlsx`, aba CAIXA BRANCA (ESTÁTICO)**. As outras abas do modelo não foram alteradas.

A aba tem 20 itens. Mantive as 8 perguntas do modelo e acrescentei 12 para cobrir os temas exigidos no roteiro. Às colunas originais (ID, ITEM, STATUS, ARTEFATO, CORREÇÕES) somei **CATEGORIA, SEVERIDADE, JUSTIFICATIVA DA SEVERIDADE e RISCO/CONSEQUÊNCIA**, pedidas no enunciado.

Resumo por severidade:

| Sev. | # | Ocorrência | Local | Teste que comprova |
|---|---|---|---|---|
| **Crítica** | 8 | `catch (RuntimeException e) {}` vazio esconde qualquer erro | L41–43 | DF01, DF02, CT-B8S |
| **Crítica** | 9 | `aprovado` nunca volta a `false`: após uma aprovação, toda chamada devolve `true` | L4, L39, L44 | DF01, DF02 |
| Alta | 5 | NPE com `pagamento == null` (L8) e `precos == null` (L28) | L8, L28 | CT-A5, CT-B7, CT-B8 |
| Alta | 10 | `default` aceita qualquer forma de pagamento; `"credito"` minúsculo escapa da taxa | L19–20 | DF03, DF04 |
| Alta | 11 | Preço negativo descartado em silêncio; pedido vazio aprovado | L28–31 | DF05, DF07 |
| Alta | 19 | Retorno não corresponde à chamada atual | L44, L48 | DF01, DF02 |
| Média | 7 | Cálculo misturado com estado do "último pedido"; pagamento como `String` | L3–4, L6 | — |
| Média | 12 | `parcelas` sem validação (0, negativo, PIX em 12x) | L13 | DF06, DF09 |
| Média | 14 | `if (total >= 0)` nunca é falso com entradas reais (código morto) | L37 | CT-B6, CT-B6S |
| Média | 16 | `double` para dinheiro (0.1 + 0.2 = 0.30000000000000004) | L3, L26–36 | DF08 |
| Média | 18 | Atributos mutáveis sem sincronização | L3–4 | — |
| Média | 20 | Falhas não deixam rastro (sem motivo nem log) | L41–43 | — |
| Baixa | 1, 3, 13, 15 | Sem Javadoc; números mágicos; limite `> 100` não documentado; redundância `PIX` = `default` | diversas | CT-B4 |
| — | 2, 4, 6, 17 | Itens conformes: nomes de classe, laço com parada, variáveis inicializadas; sem recursos externos (N/A) | — | — |

**Interação entre os dois métodos.** O defeito mais grave surge da combinação de três pontos:

- a NPE de `calcularAcrescimo` (L8) sobe para `processar`;
- o `catch` vazio a engole;
- o método devolve o `aprovado` herdado de uma chamada anterior.

O teste DF02 mostra isso: o primeiro pedido (R$ 100, PIX) é aprovado. Em seguida, um pedido **sem forma de pagamento** também é reportado como aprovado, e `getUltimoTotal()` ainda informa R$ 100, que é o valor do pedido anterior.

---

## 4. Grafos de fluxo de controle e convenções

Os grafos foram feitos em Graphviz (DOT). Os arquivos-fonte estão em `diagramas/*.dot` e as imagens em `.png` e `.svg`. Para regerar as imagens:

```sh
dot -Tpng diagramas/grafo_calcularAcrescimo.dot -o diagramas/grafo_calcularAcrescimo.png
dot -Tpng diagramas/grafo_processar.dot -o diagramas/grafo_processar.png
```

### Convenções adotadas

| Convenção | Aplicação |
|---|---|
| **Versão modelada** | Código original, antes das correções (regra 3.1) |
| **Nós** | Numerados de 1 a N; cada um indica a(s) linha(s) do original. Comandos sequenciais sem desvio ficam no mesmo nó |
| **Decisões** | Losangos amarelos. Arestas rotuladas `V`/`F` ou com o valor do `case` |
| **Entrada / saída** | Nós azuis; um único nó de saída por método (o `return`) |
| **`switch`** | Um nó de decisão com uma aresta de saída por rótulo (`"PIX"`, `"CREDITO"`, `default`). Um `switch` com *k* saídas contribui com *k − 1* decisões |
| **`break` / `return`** | `break` aparece como aresta (ou nó próprio, nó 7) que leva direto ao fim do `switch`; `return` é o nó de saída |
| **`for`** | Separado em inicialização (nó 2), teste (nó 3, inclui o **término do laço** pela aresta F) e incremento (nó 6, com aresta de volta) |
| **Condição composta** `vip && subtotal > 100` | Separada em duas decisões (nós 7 e 8) por causa do curto-circuito do `&&`. Cada condição simples conta como um predicado |
| **Exceções modeladas** | Apenas as **`NullPointerException`** alcançáveis por entrada: **e18** (`precos == null` em `precos.length`, nó 3 → catch) e **e19** (`pagamento == null` no `switch` de `calcularAcrescimo`, nó 10 → catch). Arestas vermelhas tracejadas |
| **Exceções não modeladas** | `ArrayIndexOutOfBounds` (impossível: `i` é limitado por `length`); erros de JVM (`OutOfMemoryError` etc.), que não são `RuntimeException` |
| **`try/catch`** | O bloco `try` aparece como agrupamento tracejado; o `catch` vazio é o nó 13, que segue para o `return` (e20) |
| **NPE em `calcularAcrescimo`** | Esse método não tem `try`. A NPE do nó 2 é uma saída abrupta, sem tratamento local, e **não** foi desenhada no seu próprio grafo. Ela é representada onde é tratada, como aresta e19 do grafo de `processar` |

### Grafo 1: `calcularAcrescimo(...)` (L6–L23)

![Grafo de calcularAcrescimo](diagramas/grafo_calcularAcrescimo.png)

| Nó | Linhas | Conteúdo |
|---|---|---|
| 1 | 6–7 | entrada; `acrescimo = 0` |
| 2 | 8 | `switch (pagamento)` (decisão, 3 saídas) |
| 3 | 9–11 | `case "PIX": acrescimo = 0; break;` |
| 4 | 12–13 | `case "CREDITO": if (parcelas > 1)` (decisão) |
| 5 | 14 | `acrescimo = subtotal * 0.08` |
| 6 | 16 | `acrescimo = subtotal * 0.03` |
| 7 | 18 | `break` |
| 8 | 19–20 | `default: acrescimo = 0` |
| 9 | 22 | `return acrescimo` (saída) |

Arestas (11): e1 1→2 · e2 2→3 (`"PIX"`) · e3 2→4 (`"CREDITO"`) · e4 2→8 (`default`) · e5 3→9 · e6 4→5 (V) · e7 4→6 (F) · e8 5→7 · e9 6→7 · e10 7→9 · e11 8→9.

### Grafo 2: `processar(...)` (L25–L45)

![Grafo de processar](diagramas/grafo_processar.png)

| Nó | Linhas | Conteúdo |
|---|---|---|
| 1 | 25–27 | entrada; `subtotal = 0`; início do `try` |
| 2 | 28 | `i = 0` |
| 3 | 28 | `i < precos.length` (decisão do laço; pode lançar NPE) |
| 4 | 29 | `precos[i] >= 0` (decisão) |
| 5 | 30 | `subtotal += precos[i]` |
| 6 | 28 | `i++` |
| 7 | 33 | `vip` (decisão) |
| 8 | 33 | `subtotal > 100` (decisão) |
| 9 | 34 | `subtotal = subtotal * 0.90` |
| 10 | 36 | `total = subtotal + calcularAcrescimo(...)` (pode lançar NPE) |
| 11 | 37 | `total >= 0` (decisão) |
| 12 | 38–39 | `ultimoTotal = total; aprovado = true` |
| 13 | 41–42 | `catch (RuntimeException e) { }` |
| 14 | 44 | `return aprovado` (saída) |

Arestas (20):

- **Normais (17):** e1 1→2 · e2 2→3 · e3 3→4 (V) · e4 3→7 (F, término do laço) · e5 4→5 (V) · e6 4→6 (F) · e7 5→6 · e8 6→3 (volta) · e9 7→8 (V) · e10 7→10 (F) · e11 8→9 (V) · e12 8→10 (F) · e13 9→10 · e14 10→11 · e15 11→12 (V) · e16 11→14 (F) · e17 12→14
- **Excepcionais (3):** e18 3→13 (NPE, `precos == null`) · e19 10→13 (NPE, `pagamento == null`) · e20 13→14

**Interação entre os métodos:** o nó 10 de `processar` **é** a chamada a `calcularAcrescimo`. Cada caminho de `processar` que passa pelo nó 10 percorre também um dos caminhos A1–A4 (ou a NPE do nó 2, que vira e19). A matriz de testes registra os dois caminhos em cada caso de integração (ex.: "B5 + A2").

---

## 5. Cálculo de V(G)

Fórmula: **V(G) = E − N + 2P**, com P = 1 (cada método é um único componente conectado).

| Método | N | E | P | V(G) = E − N + 2P |
|---|---|---|---|---|
| `calcularAcrescimo` | 9 | 11 | 1 | 11 − 9 + 2 = **4** |
| `processar` | 14 | 20 | 1 | 20 − 14 + 2 = **8** |

As contagens de N e E foram conferidas automaticamente nos arquivos `.dot` (9/11 e 14/20) e correspondem às figuras.

### Verificação alternativa

**`calcularAcrescimo`, por decisões:**
- `switch` com 3 saídas = 3 − 1 = 2 decisões;
- `if (parcelas > 1)` = 1 decisão;
- total: 3 decisões + 1 = **4** ✔

**`calcularAcrescimo`, por regiões:** o grafo é planar e o desenho tem 3 regiões fechadas:
- PIX | CREDITO-V;
- CREDITO-V | CREDITO-F;
- CREDITO-F | default.

Somando a região externa, são **4** ✔

**`processar`, por decisões / predicados:**

| Origem | Contribuição |
|---|---|
| Laço `for`: `i < precos.length` (nó 3) | 1 |
| `if (precos[i] >= 0)` (nó 4) | 1 |
| `vip` (nó 7) | 1 |
| `subtotal > 100` (nó 8) | 1 |
| `if (total >= 0)` (nó 11) | 1 |
| Desvio excepcional e18 (nó 3 também pode ir ao `catch`) | 1 |
| Desvio excepcional e19 (nó 10 pode ir ao `catch`) | 1 |
| **Soma + 1** | **7 + 1 = 8** ✔ |

**Convenção para o fluxo excepcional:** cada ponto que pode desviar para o `catch` ganha uma saída a mais. Por isso ele conta como uma decisão adicional. Sem modelar exceções, o grafo teria N = 14 − 1 = 13 (sem o nó 13) e E = 17, o que dá V(G) = 17 − 13 + 2 = **6**. Os dois caminhos extras (B7 e B8) são justamente os que revelam o defeito do `catch` vazio, e por isso a modelagem excepcional foi mantida.

---

## 6. Caminhos básicos independentes

O conjunto abaixo é uma **base**, e não a lista de todos os caminhos possíveis (com o laço há infinitos). Cada caminho acrescenta pelo menos uma aresta nova em relação aos anteriores, e o conjunto cobre todas as arestas.

### `calcularAcrescimo`: 4 caminhos (V(G) = 4)

| Caminho | Nós | Aresta nova | Condição de execução | Teste |
|---|---|---|---|---|
| A1 | 1-2-3-9 | e1, e2, e5 | `pagamento = "PIX"` | CT-A1 |
| A2 | 1-2-4-5-7-9 | e3, e6, e8, e10 | `pagamento = "CREDITO"` e `parcelas > 1` | CT-A2, CT-A2L |
| A3 | 1-2-4-6-7-9 | e7, e9 | `pagamento = "CREDITO"` e `parcelas ≤ 1` | CT-A3 |
| A4 | 1-2-8-9 | e4, e11 | qualquer outro texto (ex.: `"BOLETO"`) | CT-A4 |
| *(exceção)* | 1-2 ⇢ saída abrupta | — | `pagamento == null` → NPE propagada | CT-A5 |

### `processar`: 8 caminhos (V(G) = 8)

| Caminho | Nós | Aresta nova | Decisões / condição | Teste |
|---|---|---|---|---|
| B1 | 1-2-3-7-10-11-12-14 | e1, e2, e4, e10, e14, e15, e17 | laço não executa (`precos = []`), não VIP, `total ≥ 0` | CT-B1 |
| B2 | 1-2-3-**4-5-6**-3-7-10-11-12-14 | e3, e5, e7, e8 | 1 iteração com preço ≥ 0 | CT-B2 |
| B3 | 1-2-3-4-**6**-3-7-10-11-12-14 | e6 | 1 iteração com preço < 0 (ignorado) | CT-B3 |
| B4 | 1-2-3-7-**8**-10-11-12-14 | e9, e12 | VIP e `subtotal ≤ 100` | CT-B4 |
| B5 | 1-2-3-4-5-6-3-7-8-**9**-10-11-12-14 | e11, e13 | VIP e `subtotal > 100` (exige o laço) | CT-B5 |
| B6 | 1-2-3-7-10-11-**14** | e16 | `total < 0`: **inviável com entradas reais** (ver abaixo) | CT-B6 (tentativa), CT-B6S (stub) |
| B7 | 1-2-3-**13**-14 | e18, e20 | `precos == null` → NPE no nó 3 | CT-B7 |
| B8 | 1-2-3-7-10-**13**-14 | e19 | `pagamento == null` → NPE dentro de `calcularAcrescimo` | CT-B8, CT-B8S |

Arestas cobertas: 7 (B1) + 4 + 1 + 2 + 2 + 1 + 2 + 1 = **20 = E** ✔

**Iterações:** no laço, a base exige apenas "0 iterações" (B1) e "1 iteração" em cada ramo do `if` (B2, B3). Os testes de defeito usam 2 iterações (ex.: `[50, -10]`) para combinar os dois ramos num mesmo pedido.

**Caminho inviável (B6):** para chegar ao ramo falso de `total >= 0` seria preciso `subtotal + acréscimo < 0`. Isso não acontece com entradas reais, porque:
- o nó 4 só soma valores ≥ 0;
- `NaN >= 0` é falso e `-Infinity` é negativo, então ambos são descartados;
- o desconto multiplica por 0,90;
- o acréscimo é 0 ou uma fração positiva do subtotal.

O teste CT-B6 tenta com `[NaN, -Infinity]` e o pedido é aprovado com total 0, o que confirma a inviabilidade. O caminho só é exercitado com um *test double* (CT-B6S), descrito a seguir.

### Caminhos que dependem de condições difíceis de induzir (item 2.6)

| Caminho | Por que é difícil | Estratégia usada / recomendada |
|---|---|---|
| B6 (`total < 0`) | Inviável por entrada: depende de `calcularAcrescimo` devolver valor negativo | **Stub por subclasse anônima** que sobrescreve `calcularAcrescimo` e devolve `-1000.0` (CT-B6S). Isso só é possível porque o método é público e não-final |
| B8 com falha **inesperada** | Simular, por exemplo, um serviço de taxas fora do ar ou um bug futuro que lance `IllegalStateException` | **Stub que lança exceção** (CT-B8S no original; RC10 no revisado). Mostra que o original engole qualquer `RuntimeException` e que o revisado não esconde mais |
| Concorrência (item 18 da planilha) | Intercalação de threads não é determinística | Não automatizado. A estratégia seria um teste de estresse com `ExecutorService` e `CountDownLatch` sobre a mesma instância. Na versão revisada o risco foi eliminado na origem (classe sem estado) |
| B7 / B8 por entrada | Fáceis: basta passar `null` | Entrada direta (CT-B7, CT-B8) |

Em um projeto com dependências, o mesmo papel caberia a um framework de mocks (ex.: Mockito `spy` com `doReturn(-1000.0)`). Aqui usei subclasse anônima para não depender de bibliotecas externas.

---

## 7. Matriz de casos de teste e resultados

Evidência reproduzível: `testes/executar_testes.*`, com a saída real gravada em `evidencias/saida_testes_original.txt` e `evidencias/saida_testes_revisado.txt`. Cada caso imprime pré-condição, entrada, esperado e observado.

**Tipos de caso:**
- **CT:** caminho do grafo no original. O esperado é o comportamento que o código implementa.
- **DF:** defeito no original. O esperado é o comportamento **correto**; o caso falha de propósito para comprovar o defeito.
- **CR:** caminho e regras na versão revisada.
- **RC:** regressão da correção. Repete o cenário DF na versão revisada e deve passar.

### 7.1 Suíte do original (`TestesOriginal`): 25 casos, 16 passaram, 9 falharam

| ID | Método | Caminho(s) | Entrada | Pré-condição | Esperado | Observado | Situação |
|---|---|---|---|---|---|---|---|
| CT-A1 | calcularAcrescimo | A1 | `("PIX", 100, 1)` | nova instância | `0.0` | `0.0` | ✅ Passou |
| CT-A2 | calcularAcrescimo | A2 | `("CREDITO", 100, 3)` | nova instância | `8.0` | `8.0` | ✅ Passou |
| CT-A2L | calcularAcrescimo | A2 (limite) | `("CREDITO", 100, 2)` | nova instância | `8.0` | `8.0` | ✅ Passou |
| CT-A3 | calcularAcrescimo | A3 | `("CREDITO", 100, 1)` | nova instância | `3.0` | `3.0` | ✅ Passou |
| CT-A4 | calcularAcrescimo | A4 | `("BOLETO", 100, 1)` | nova instância | `0.0` | `0.0` | ✅ Passou |
| CT-A5 | calcularAcrescimo | exceção nó 2 | `(null, 100, 1)` | nova instância | NPE | NPE | ✅ Passou |
| CT-B1 | processar | B1 | `([], PIX, false, 1)` | nova instância | `true`, total 0.0 | `true`, 0.0 | ✅ Passou |
| CT-B2 | processar | B2 + A1 | `([50, 30], PIX, false, 1)` | nova instância | `true`, 80.0 | `true`, 80.0 | ✅ Passou |
| CT-B3 | processar | B3 + A1 | `([50, -10], PIX, false, 1)` | nova instância | `true`, 50.0 | `true`, 50.0 | ✅ Passou |
| CT-B4 | processar | B4 + A1 | `([50, 50], PIX, vip, 1)` (limite 100) | nova instância | `true`, 100.0 | `true`, 100.0 | ✅ Passou |
| CT-B5 | processar | B5 + A2 | `([100, 50], CREDITO, vip, 3)` | nova instância | `true`, 145.8 | `true`, 145.8 | ✅ Passou |
| CT-B6 | processar | tentativa de B6 | `([NaN, -Infinity], PIX, false, 1)` | nova instância | `true`, 0.0 (B6 inviável) | `true`, 0.0 | ✅ Passou |
| CT-B6S | processar | **B6** (stub) | `([], PIX, false, 1)` + stub acréscimo −1000 | instância com stub | `false`, 0.0 | `false`, 0.0 | ✅ Passou |
| CT-B8S | processar | B8 (stub) | `([10], PIX, false, 1)` + stub lança `IllegalStateException` | instância com stub | `false`, 0.0 | `false`, 0.0 | ✅ Passou |
| CT-B7 | processar | B7 | `(null, PIX, false, 1)` | nova instância | `false`, 0.0 | `false`, 0.0 | ✅ Passou |
| CT-B8 | processar | B8 | `([10], null, false, 1)` | nova instância | `false`, 0.0 | `false`, 0.0 | ✅ Passou |
| DF01 | processar | B2 → B7 | 1ª `([100], PIX)`; 2ª `(null, PIX)` | instância já aprovou | `false` | **`true`** | ❌ Falhou (defeito: estado preso + catch vazio) |
| DF02 | processar + calcularAcrescimo | B2 → B8 | 1ª `([100], PIX)`; 2ª `([10], null)` | instância já aprovou | `false` | **`true`** (total 100 do pedido anterior) | ❌ Falhou (defeito) |
| DF03 | processar + calcularAcrescimo | B2 + A4 | `([100], "BOLETO", false, 1)` | nova instância | `false` | **`true`** | ❌ Falhou (forma inválida aceita) |
| DF04 | processar + calcularAcrescimo | B2 + A4 | `([100], "credito", false, 1)` | nova instância | total 103.0 | **100.0** | ❌ Falhou (escapa da taxa) |
| DF05 | processar | B3 | `([50, -10], PIX, false, 1)` | nova instância | `false` | **`true`** | ❌ Falhou (preço negativo ignorado) |
| DF06 | processar + calcularAcrescimo | B2 + A3 | `([100], CREDITO, false, 0)` | nova instância | `false` | **`true`** | ❌ Falhou (parcelas 0 aceita) |
| DF07 | processar | B1 | `([], PIX, false, 1)` | nova instância | `false` | **`true`** | ❌ Falhou (pedido vazio aprovado) |
| DF08 | processar | B2 | `([0.1, 0.2], PIX, false, 1)` | nova instância | total 0.3 | **0.30000000000000004** | ❌ Falhou (double para dinheiro) |
| DF09 | processar + calcularAcrescimo | B2 + A1 | `([100], PIX, false, 12)` | nova instância | `false` | **`true`** | ❌ Falhou (PIX parcelado) |

### 7.2 Suíte do revisado (`TestesRevisado`): 27 casos, 27 passaram, 0 falharam

| ID | Método | Objetivo | Entrada | Esperado | Observado | Situação |
|---|---|---|---|---|---|---|
| CR-A1 | calcularAcrescimo | PIX | `(PIX, 100, 1)` | 0 | 0 | ✅ |
| CR-A2 | calcularAcrescimo | crédito parcelado | `(CREDITO, 100, 3)` | 8 | 8 | ✅ |
| CR-A2L | calcularAcrescimo | limite 2 parcelas | `(CREDITO, 100, 2)` | 8 | 8 | ✅ |
| CR-A3 | calcularAcrescimo | crédito à vista | `(CREDITO, 100, 1)` | 3 | 3 | ✅ |
| CR-A5 | calcularAcrescimo | forma nula | `(null, 100, 1)` | `IllegalArgumentException` | idem | ✅ |
| CR-A6 | calcularAcrescimo | subtotal negativo | `(PIX, -1, 1)` | `IllegalArgumentException` | idem | ✅ |
| CR-A7 | FormaPagamento.de | forma desconhecida | `"BOLETO"` | `IllegalArgumentException` | idem | ✅ |
| CR-B2 | processar | soma simples | `([50, 30], PIX, false, 1)` | aprovado 80.00 | aprovado 80.00 | ✅ |
| CR-B4 | processar | VIP no limite 100,00 | `([50, 50], PIX, vip, 1)` | aprovado 100.00 | aprovado 100.00 | ✅ |
| CR-B4L | processar | VIP em 100,01 | `([100.01], PIX, vip, 1)` | aprovado 90.01 | aprovado 90.01 | ✅ |
| CR-B5 | processar | VIP + crédito 3x | `([100, 50], CREDITO, vip, 3)` | aprovado 145.80 | aprovado 145.80 | ✅ |
| CR-B9 | processar | crédito à vista | `([200], CREDITO, false, 1)` | aprovado 206.00 | aprovado 206.00 | ✅ |
| CR-P12 | processar | máximo de parcelas | `([100], CREDITO, false, 12)` | aprovado 108.00 | aprovado 108.00 | ✅ |
| CR-P13 | processar | acima do máximo | `([100], CREDITO, false, 13)` | rejeitado (parcelas) | idem | ✅ |
| CR-NAN | processar | preço NaN | `([NaN], PIX, false, 1)` | rejeitado (preço inválido) | idem | ✅ |
| CR-INF | processar | preço infinito | `([Infinity], PIX, false, 1)` | rejeitado (preço inválido) | idem | ✅ |
| CR-MIN | processar | minúsculas aceitas | `([100], "pix", false, 1)` | aprovado 100.00 | aprovado 100.00 | ✅ |
| RC01 | processar | corrige DF01 | 1ª aprovada; 2ª `precos = null` | rejeitado "Pedido sem itens." | idem | ✅ |
| RC02 | processar | corrige DF02 | 1ª aprovada; 2ª `pagamento = null` | rejeitado "Forma de pagamento não informada." | idem | ✅ |
| RC03 | processar | corrige DF03 | `([100], "BOLETO")` | rejeitado "Forma de pagamento desconhecida" | idem | ✅ |
| RC04 | processar | corrige DF04 | `([100], "credito", false, 1)` | aprovado 103.00 | aprovado 103.00 | ✅ |
| RC05 | processar | corrige DF05 | `([50, -10], PIX)` | rejeitado "Preço inválido no item 1" | idem | ✅ |
| RC06 | processar | corrige DF06 | `([100], CREDITO, false, 0)` | rejeitado (parcelas) | idem | ✅ |
| RC07 | processar | corrige DF07 | `([], PIX)` | rejeitado "Pedido sem itens." | idem | ✅ |
| RC08 | processar | corrige DF08 | `([0.1, 0.2], PIX)` | aprovado 0.30 | aprovado 0.30 | ✅ |
| RC09 | processar | corrige DF09 | `([100], PIX, false, 12)` | rejeitado "PIX não aceita parcelamento." | idem | ✅ |
| RC10 | processar | erro inesperado não é escondido | stub de `calcularAcrescimo` lança `IllegalStateException` | exceção propagada | `IllegalStateException` | ✅ |

---

## 8. Correções implementadas e comparação antes/depois

O original foi preservado intacto em `original/`. A versão revisada está em `revisado/pedidos/`, e cada correção tem um comentário `// Correção (original Lnn): ...` no código.

### Principais mudanças

| Problema (item da planilha) | Correção no revisado | Comprovação |
|---|---|---|
| `catch` vazio (8) | Removido o `catch (RuntimeException)`. Só `IllegalArgumentException` de **validação** é tratada e vira `ResultadoPedido.rejeitado(motivo)`. Outros erros propagam | RC01, RC02, RC10 |
| `aprovado` preso / retorno incoerente (9, 19) | A classe ficou **sem estado**. `processar` devolve um `record ResultadoPedido(aprovado, total, motivo)` por chamada | RC01, RC02 |
| Forma de pagamento livre (10) | `enum FormaPagamento { PIX, CREDITO }` com conversão que tolera maiúsculas/espaços e rejeita valor desconhecido. `switch` expression sem `default` silencioso | RC03, RC04, CR-A7, CR-MIN |
| NPE (5) | Validação explícita de `null` com mensagem | RC01, RC02, CR-A5 |
| Preços (11) | Rejeita lista nula ou vazia e preço negativo, `NaN` ou infinito | RC05, RC07, CR-NAN, CR-INF |
| Parcelas (12) | De 1 a 12 no crédito; somente 1 no PIX | RC06, RC09, CR-P12, CR-P13 |
| Código morto `total >= 0` (14) | Removido; a garantia vem da validação da entrada | — |
| `double` para dinheiro (16) | `BigDecimal` nos cálculos e total com `setScale(2, HALF_UP)` | RC08 |
| Números mágicos, redundância, documentação (1, 3, 15) | Constantes com nome, Javadoc com as regras, cálculo dividido em métodos pequenos | revisão de código |
| Concorrência (18) | Eliminada pela ausência de atributos mutáveis | — |

**Regras de negócio preservadas:** taxas de 3% e 8%, desconto VIP de 10% somente **acima** de R$ 100,00, e acréscimo calculado sobre o subtotal já com desconto. Isso é verificado por CR-B4, CR-B4L e CR-B5, que reproduzem os mesmos valores de CT-B4 e CT-B5 do original.

**Decisões assumidas** (não especificadas no enunciado e justificadas aqui):
- máximo de 12 parcelas;
- PIX não aceita parcelamento;
- forma de pagamento desconhecida é rejeitada em vez de cobrar 0%;
- arredondamento HALF_UP para centavos.

**Mudança de API:** `processar` passou a devolver `ResultadoPedido` em vez de `boolean`, e `getUltimoTotal()` deixou de existir (o total vem no resultado). A entrada continua `double[]` + `String`, para que os mesmos cenários de teste rodem nas duas versões.

### Comparação qualitativa

| Critério | Original | Revisado |
|---|---|---|
| **Segurança / integridade** | Forma de pagamento adulterada (`"credito"`, `"BOLETO"`) aceita sem taxa | Rejeitada com motivo; só valores do enum existem |
| **Confiabilidade** | Pedido inválido pode voltar `true` com o total de outro pedido | Cada chamada é independente; resultado sempre do pedido atual |
| **Tratamento de erros** | Qualquer `RuntimeException` engolida, sem rastro | Validação explícita com motivo; erro inesperado propaga (RC10) |
| **Precisão** | `double` (0.30000000000000004) | `BigDecimal`, 2 casas |
| **Legibilidade** | Números mágicos, sem documentação, um método faz tudo | Constantes, Javadoc, métodos com responsabilidade única |
| **Testabilidade** | Estado compartilhado obriga a recriar a instância a cada teste | Sem estado; uma instância serve para todos os testes |

### Complexidade ciclomática antes × depois

Contagem por predicados (cada condição simples = 1, o `switch` com *k* saídas = *k* − 1, e cada ponto que desvia para um `catch` = 1, como na seção 5):

| Método | Original V(G) | Revisado V(G) | Comentário |
|---|---|---|---|
| `calcularAcrescimo` | 4 | 6 | +2: validação de `forma` e de `subtotal` (`null` / negativo). Switch com 2 saídas (1) + ternário de parcelas (1) |
| `processar` | 8 | 4 | Virou um orquestrador sequencial; só 3 pontos podem desviar para o `catch` |
| `somarItens` (novo) | — | 6 | lista nula/vazia (2) + laço (1) + preço não finito/negativo (2) |
| `aplicarDescontoVip` (novo) | — | 3 | `vip && subtotal > 100` (2) |
| `validarParcelas` (novo) | — | 5 | intervalo 1–12 (2) + PIX parcelado (2) |
| `FormaPagamento.de` (novo) | — | 5 | nulo/vazio (2) + laço (1) + comparação (1) |
| **Soma da classe** | **12** | **29** | |

A complexidade **total** aumentou, porque a versão revisada **valida** o que o original ignorava: cada validação é um novo caminho, e cada caminho tem teste (CR/RC). A complexidade **por método** caiu no ponto crítico: `processar` foi de 8 para 4, e nenhum método passa de 6. Isso confirma o que o roteiro antecipa: é possível melhorar o código sem reduzir V(G). O objetivo era eliminar caminhos que produziam resultado errado em silêncio, e não minimizar o número.

---

## 9. Limitações

- **Framework de testes:** no ambiente onde o trabalho foi preparado não havia acesso à rede para baixar o JUnit. Por isso os testes usam um mini-framework próprio (`testes/Verificador.java`), que roda só com o JDK. Os casos são automatizados e repetíveis, mas não há relatório de cobertura por ferramenta (ex.: JaCoCo). A cobertura de caminhos foi argumentada pela correspondência caminho ↔ teste da seção 6.
- **Execução:** as evidências em `evidencias/` vêm da execução real com OpenJDK 21 em Linux. Os scripts `.sh` e `.bat` executam exatamente os mesmos comandos.
- **Linha 1 do original:** não aparece na imagem do código-base e foi mantida em branco (ver seção 1).
- **Concorrência:** o risco foi apontado na análise estática e eliminado no revisado, mas não há teste automatizado de concorrência, por ser não determinístico.
- **Regras não especificadas:** limite de 12 parcelas, PIX somente à vista e forma desconhecida rejeitada são decisões de projeto assumidas (seção 8). Precisariam ser validadas com o "cliente" em um caso real.
- **V(G) da versão revisada:** calculado por contagem de predicados. Os grafos desenhados são apenas os do original, como exige a regra 3.1.

---

## 10. Conclusão e referências

A análise caixa-branca mostrou que o defeito mais grave do `ProcessadorPedidos` não é visível olhando um método isolado. Ele surge da **interação** entre a NPE de `calcularAcrescimo`, o `catch` vazio de `processar` e o atributo `aprovado` que nunca é reiniciado. O resultado é um pedido inválido reportado como aprovado, com o total de outro pedido.

A modelagem excepcional do grafo (V(G) = 8 em vez de 6) foi o que gerou os caminhos B7 e B8. Foram esses caminhos que levaram aos testes DF01 e DF02, que comprovam o problema. O caminho B6 é inviável com entradas reais, o que revela código morto, e só foi exercitado com um *test double*.

A versão revisada corrige todos os itens de severidade crítica, alta e média da planilha. As 9 falhas do original (DF01 a DF09) passam a ser 9 regressões verdes (RC01 a RC09), e o RC10 prova que erros inesperados não são mais escondidos.

### Referências

- McCABE, T. J. *A Complexity Measure*. IEEE Transactions on Software Engineering, SE-2, n. 4, 1976.
- PRESSMAN, R. S.; MAXIM, B. R. *Engenharia de Software: uma abordagem profissional*. 9. ed. AMGH, 2021 (cap. sobre teste caixa-branca e teste de caminho básico).
- MYERS, G. J.; SANDLER, C.; BADGETT, T. *The Art of Software Testing*. 3. ed. Wiley, 2011.
- Oracle. *Java SE 21 API: `java.math.BigDecimal`*, *`java.lang.Record`* e *switch expressions* (JEP 361).
- Graphviz: DOT Language (geração dos grafos).
