@echo off
rem ============================================================================
rem  Shared settings for check_env.bat, build.bat and install.bat.
rem  Leave a value blank to auto-detect it. Fill one in if detection picks wrong.
rem  Example:  set "CT_CREO_COMMON=C:\Program Files\PTC\Creo 10.0.2.0\Common Files"
rem ============================================================================
set "CT_CREO_COMMON="
set "CT_JDK_BIN="
set "CT_JAVA_RELEASE="
rem ============================================================================

set "ROOT=%~dp0.."
for %%R in ("%ROOT%") do set "ROOT=%%~fR"

rem --- Creo "Common Files" folder (highest-sorting Creo under Program Files\PTC) ---
set "CREO_COMMON=%CT_CREO_COMMON%"
if defined CREO_COMMON goto :have_common
for /d %%D in ("C:\Program Files\PTC\Creo *") do if exist "%%~fD\Common Files\text\java" set "CREO_COMMON=%%~fD\Common Files"
:have_common

rem --- Java bundled with Creo (the JVM that runs our code) ---
set "CREO_JAVA="
if not defined CREO_COMMON goto :have_creo_java
for /f "delims=" %%J in ('where /r "%CREO_COMMON%" java.exe 2^>nul') do if not defined CREO_JAVA set "CREO_JAVA=%%J"
:have_creo_java

rem --- JDK used to compile (needs javac) ---
set "JDK_BIN=%CT_JDK_BIN%"
if defined JDK_BIN goto :have_jdk
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JDK_BIN=%JAVA_HOME%\bin"
if defined JDK_BIN goto :have_jdk
for /f "delims=" %%J in ('where javac 2^>nul') do if not defined JDK_BIN set "JDK_BIN=%%~dpJ"
:have_jdk
if defined JDK_BIN if "%JDK_BIN:~-1%"=="\" set "JDK_BIN=%JDK_BIN:~0,-1%"

rem --- Java release to compile for = major version of Creo's bundled Java ---
set "JAVA_RELEASE=%CT_JAVA_RELEASE%"
if defined JAVA_RELEASE goto :have_release
if not defined CREO_JAVA goto :have_release
"%CREO_JAVA%" -version 2> "%TEMP%\ct_jver.txt"
set "CT_VER="
for /f "usebackq tokens=3" %%V in ("%TEMP%\ct_jver.txt") do if not defined CT_VER set "CT_VER=%%~V"
if not defined CT_VER goto :have_release
for /f "tokens=1,2 delims=." %%a in ("%CT_VER%") do if "%%a"=="1" (set "JAVA_RELEASE=%%b") else (set "JAVA_RELEASE=%%a")
:have_release

rem --- Classpath: every jar Creo ships for Java toolkits ---
set "CREO_CP="
if not defined CREO_COMMON goto :have_cp
for %%J in ("%CREO_COMMON%\text\java\*.jar") do call set "CREO_CP=%%CREO_CP%%;%%~fJ"
:have_cp
exit /b 0
