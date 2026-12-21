@echo off
chcp 65001 >nul
setlocal
title FreshMarket - preparar el servidor

echo ==============================================
echo   FreshMarket - preparar servidor (XAMPP)
echo ==============================================
echo.

set "XAMPP=C:\xampp"
if not exist "%XAMPP%\htdocs" (
  echo No encuentro XAMPP en %XAMPP%
  set /p XAMPP=Escribe la ruta donde esta instalado XAMPP, por ejemplo D:\xampp: 
)
if not exist "%XAMPP%\mysql\bin\mysql.exe" (
  echo.
  echo [ERROR] No encuentro mysql.exe en %XAMPP%\mysql\bin
  echo Comprueba que XAMPP esta instalado y la ruta es correcta.
  pause
  exit /b 1
)

echo [1/2] Copiando la API a %XAMPP%\htdocs\freshmarket_api ...
robocopy "%~dp0backend_php" "%XAMPP%\htdocs\freshmarket_api" /E /NFL /NDL /NJH /NJS /NP >nul
if %errorlevel% geq 8 (
  echo [ERROR] No se ha podido copiar la carpeta backend_php.
  pause
  exit /b 1
)
echo       OK

echo [2/2] Creando la base de datos freshmarket_db ...
"%XAMPP%\mysql\bin\mysql.exe" -u root --default-character-set=utf8mb4 < "%~dp0backend_php\freshmarket_db.sql"
if errorlevel 1 (
  echo.
  echo [ERROR] No se ha podido importar la base de datos.
  echo  - Esta MySQL arrancado en el panel de XAMPP?
  echo  - Si tu MySQL tiene contrasena para root, importa a mano
  echo    backend_php\freshmarket_db.sql desde phpMyAdmin.
  pause
  exit /b 1
)
echo       OK

echo.
echo Listo. Prueba en el navegador:
echo   http://localhost/freshmarket_api/productos.php
echo Si sale un JSON con productos, ya puedes abrir el proyecto en Android Studio.
echo.
start "" "http://localhost/freshmarket_api/productos.php"
pause
