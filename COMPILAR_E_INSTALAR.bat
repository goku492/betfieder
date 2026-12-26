@echo off
cd /d "%~dp0"
where java >nul 2>nul
if errorlevel 1 if not defined JAVA_HOME (
  echo No se encontro Java. Instala el JDK 21 desde https://adoptium.net y vuelve a abrir este archivo.
  pause
  exit /b 1
)
echo Compilando el mod. La primera vez tarda bastante y necesita internet. No cierres esta ventana.
call gradlew.bat build > compilacion.log 2>&1
if errorlevel 1 (
  echo.
  echo La compilacion fallo. Envia el archivo compilacion.log para corregirlo.
  pause
  exit /b 1
)
if not exist "%APPDATA%\.minecraft\mods" mkdir "%APPDATA%\.minecraft\mods"
copy /y "build\libs\betfiender-1.0.0.jar" "%APPDATA%\.minecraft\mods\"
if errorlevel 1 (
  echo No se pudo copiar el mod a la carpeta mods.
  pause
  exit /b 1
)
echo.
echo Listo. Abre Minecraft con el perfil NeoForge 1.21.1.
pause
