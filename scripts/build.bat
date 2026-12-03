@echo off
rem Compile src\ into build\classes (protk.dat points Creo there).
rem Safe to re-run; restart Creo (or stop/start the app in Auxiliary Applications) to pick up changes.
setlocal
call "%~dp0config.bat"
if not defined CREO_COMMON (echo ERROR: Creo not found. Run check_env.bat & exit /b 1)
if not defined JDK_BIN (echo ERROR: no JDK/javac found. Run check_env.bat & exit /b 1)
if not defined JAVA_RELEASE (echo ERROR: could not detect Creo's Java version. Set CT_JAVA_RELEASE in scripts\config.bat & exit /b 1)

echo Building for Java %JAVA_RELEASE% against %CREO_COMMON%\text\java
if exist "%ROOT%\build\classes" rmdir /s /q "%ROOT%\build\classes"
mkdir "%ROOT%\build\classes"

"%JDK_BIN%\javac.exe" --release %JAVA_RELEASE% -encoding UTF-8 -Xlint:-options ^
  -cp "%CREO_CP%" -sourcepath "%ROOT%\src" -d "%ROOT%\build\classes" ^
  "%ROOT%\src\com\creotools\Main.java"
if errorlevel 1 (
  echo.
  echo BUILD FAILED. Copy everything above and paste it back to Claude.
  exit /b 1
)
echo.
echo BUILD OK: %ROOT%\build\classes
exit /b 0
