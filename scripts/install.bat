@echo off
rem Writes protk.dat (tells Creo how to load the app) and build\generated.properties
rem (where al6061.mtl lives). Does NOT edit any Creo config file; prints what to do next.
setlocal
call "%~dp0config.bat"
if not defined CREO_COMMON (echo ERROR: Creo not found. Run check_env.bat & exit /b 1)
if not exist "%ROOT%\build\classes\com\creotools\Main.class" (echo ERROR: run build.bat first & exit /b 1)
echo "%ROOT%"| find " " >nul && (echo ERROR: project path "%ROOT%" contains a space. Move it to e.g. C:\creo-tools & exit /b 1)

rem --- material folder: prefer Legacy-Materials\al6061.mtl, else first al6061.mtl found ---
set "MATDIR="
for /f "delims=" %%M in ('where /r "%CREO_COMMON%\text" al6061.mtl 2^>nul ^| findstr /i "Legacy"') do if not defined MATDIR set "MATDIR=%%~dpM"
if not defined MATDIR for /f "delims=" %%M in ('where /r "%CREO_COMMON%\text" al6061.mtl 2^>nul') do if not defined MATDIR set "MATDIR=%%~dpM"
if defined MATDIR set "MATDIR=%MATDIR:~0,-1%"
if defined MATDIR set "MATDIR=%MATDIR:\=/%"
if not defined MATDIR echo WARNING: al6061.mtl not found under %CREO_COMMON%\text. Set material_dir in creo-tools.properties.

> "%ROOT%\build\generated.properties" (
  echo # Written by install.bat. Edit creo-tools.properties instead to override.
  echo material_dir=%MATDIR%
)

> "%ROOT%\protk.dat" (
  echo name creo_tools
  echo startup java
  echo toolkit object
  echo java_app_class com.creotools.Main
  echo java_app_start start
  echo java_app_stop stop
  echo java_app_classpath %ROOT%\build\classes
  echo text_dir %ROOT%\text
  echo allow_stop TRUE
  echo delay_start FALSE
  echo end
)

echo.
echo Wrote %ROOT%\protk.dat
type "%ROOT%\protk.dat"
echo.
echo Wrote %ROOT%\build\generated.properties  (material_dir=%MATDIR%)
echo.
echo NEXT STEPS
echo  Quick test (no config change):
echo    Creo ^> Tools ^> Auxiliary Applications ^> Register ^> pick %ROOT%\protk.dat ^> Start
echo  Load it every time Creo starts: add this line to your config.pro, then restart Creo:
echo    toolkit_registry_file %ROOT%\protk.dat
echo  Then: File ^> Options ^> Customize Ribbon, find the "Creo Tools" commands, add them to a group.
exit /b 0
