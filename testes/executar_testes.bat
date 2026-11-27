@echo off
REM Compila e executa as duas suites. Requisito: JDK 17 ou superior.
REM Uso (na raiz do repositorio): testes\executar_testes.bat
chcp 65001 > nul
cd /d "%~dp0.."
if exist build rmdir /s /q build
mkdir build\original build\revisado 2> nul
if not exist evidencias mkdir evidencias

echo ^>^> Compilando e executando a suite do ORIGINAL
javac -encoding UTF-8 -d build\original original\ProcessadorPedidos.java testes\Verificador.java testes\TestesOriginal.java || exit /b 1
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp build\original TestesOriginal > evidencias\saida_testes_original.txt
type evidencias\saida_testes_original.txt

echo ^>^> Compilando e executando a suite do REVISADO
javac -encoding UTF-8 -d build\revisado revisado\pedidos\*.java testes\Verificador.java testes\TestesRevisado.java || exit /b 1
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp build\revisado TestesRevisado > evidencias\saida_testes_revisado.txt
set RC=%ERRORLEVEL%
type evidencias\saida_testes_revisado.txt
exit /b %RC%
