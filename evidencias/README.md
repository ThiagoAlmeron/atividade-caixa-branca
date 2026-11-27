# Evidências de execução

Saídas reais geradas por `sh testes/executar_testes.sh` (OpenJDK 21.0.13, Linux), em 27/11/2026.

| Arquivo | Conteúdo | Resumo |
|---|---|---|
| `saida_testes_original.txt` | Suíte `TestesOriginal` sobre `original/` | 25 casos, 16 passaram, 9 falharam (DF01–DF09: defeitos confirmados) |
| `saida_testes_revisado.txt` | Suíte `TestesRevisado` sobre `revisado/` | 27 casos, 27 passaram, 0 falharam |

Para reproduzir, execute na raiz do repositório `sh testes/executar_testes.sh` (Linux/macOS/Git Bash) ou `testes\executar_testes.bat` (Windows); os dois arquivos são regravados a cada execução.
Nenhum dado sensível é registrado: as entradas são valores fictícios de pedidos.
