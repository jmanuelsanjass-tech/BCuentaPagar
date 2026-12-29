@echo off
REM Script interactivo para subir cambios a GitHub

@echo off
setlocal

REM Cambiar al directorio del proyecto
cd /d "D:\NET2026\cuentas-por-pagar\BCuentaPagar\demo"
if errorlevel 1 goto error

REM Verificar rama main
git checkout main
if errorlevel 1 goto error

REM Verificar estado del repositorio
git status

REM Agregar todos los cambios
echo === Agregando cambios ===
git add -A
if errorlevel 1 goto error

REM Pedir mensaje de commit
set /p "commitmsg=Escribe el mensaje de commit: "

REM Mensaje predeterminado
if "%commitmsg%"=="" set "commitmsg=Actualizacion forzada del proyecto"

REM Crear commit
git diff --cached --quiet
if errorlevel 1 (
    git commit -m "%commitmsg%"
    if errorlevel 1 goto error
) else (
    echo No hay cambios nuevos para confirmar.
)

REM Forzar subida a GitHub
echo === Forzando subida a GitHub ===
git push git@github.com:jmanuelsanjass-tech/BCuentaPagar.git main --force
if errorlevel 1 goto error

echo.
echo === Proyecto actualizado correctamente en GitHub ===
pause
exit /b 0

:error
echo.
echo ERROR: No se pudo completar la operacion.
pause
exit /b 1
