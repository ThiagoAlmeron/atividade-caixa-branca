#!/usr/bin/env sh
# Compila e executa as duas suítes. Requisito: JDK 17 ou superior.
# Uso (na raiz do repositório): sh testes/executar_testes.sh
# Código de saída: 0 se a suíte REVISADA passar inteira; 1 caso contrário.
set -e
cd "$(dirname "$0")/.."
rm -rf build
mkdir -p build/original build/revisado evidencias
JAVA_OPTS="-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8"

echo ">> Compilando e executando a suíte do ORIGINAL"
javac -encoding UTF-8 -d build/original original/ProcessadorPedidos.java testes/Verificador.java testes/TestesOriginal.java
java $JAVA_OPTS -cp build/original TestesOriginal > evidencias/saida_testes_original.txt
cat evidencias/saida_testes_original.txt

echo ">> Compilando e executando a suíte do REVISADO"
javac -encoding UTF-8 -d build/revisado revisado/pedidos/*.java testes/Verificador.java testes/TestesRevisado.java
set +e
java $JAVA_OPTS -cp build/revisado TestesRevisado > evidencias/saida_testes_revisado.txt
RC=$?
set -e
cat evidencias/saida_testes_revisado.txt
exit $RC
