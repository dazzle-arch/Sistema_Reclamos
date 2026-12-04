@echo off
chcp 65001 >nul
title Sistema de Reclamos

cd /d "%~dp0backend"

:: 1. Crear backend\.env si no existe
if not exist ".env" (
    if exist ".env.example" (
        copy ".env.example" ".env" >nul
        echo [AVISO] Se creo backend\.env desde .env.example.
        echo Configura DB_PASSWORD con tu clave de PostgreSQL, guarda y vuelve a ejecutar este archivo.
        notepad ".env"
        pause
        exit /b 0
    ) else (
        echo [ERROR] No se encontro backend\.env ni backend\.env.example.
        pause
        exit /b 1
    )
)

:: 2. Cargar variables de entorno desde backend\.env
for /f "usebackq eol=# tokens=1,* delims==" %%a in (".env") do (
    if not "%%a"=="" set "%%a=%%b"
)

:: 3. Buscar el .jar; si no existe, compilarlo automaticamente
set "JAR_FILE="
for %%f in ("target\*.jar") do (
    echo %%f | findstr /i /v "original" >nul && set "JAR_FILE=%%f"
)

if "%JAR_FILE%"=="" (
    echo Compilando el proyecto por primera vez...
    call mvnw.cmd clean package -DskipTests
    if errorlevel 1 (
        echo [ERROR] Fallo la compilacion con Maven.
        pause
        exit /b 1
    )
    for %%f in ("target\*.jar") do (
        echo %%f | findstr /i /v "original" >nul && set "JAR_FILE=%%f"
    )
)

:: 4. Abrir el navegador y arrancar el servidor
echo Iniciando sistema... El navegador se abrira en unos segundos.
start "" cmd /c "timeout /t 8 /nobreak >nul && start http://localhost:8080"
java -jar "%JAR_FILE%"

pause