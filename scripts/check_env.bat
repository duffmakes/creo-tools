@echo off
rem M0: collect facts about this PC's Creo + Java setup.
rem Writes check_env_output.txt in the project folder. Paste that file back to Claude.
setlocal
call "%~dp0config.bat"
set "OUT=%ROOT%\check_env_output.txt"
call :main > "%OUT%" 2>&1
type "%OUT%"
echo.
echo ===== Saved to %OUT% =====
pause
exit /b 0

:main
echo ===== creo-tools check_env  %DATE% %TIME% =====
ver
echo.
echo ----- Project folder -----
echo %ROOT%
echo "%ROOT%"| find " " >nul && echo WARNING: project path contains a space. Move it to e.g. C:\creo-tools
echo.
echo ----- Creo installs under C:\Program Files\PTC -----
dir /b /ad "C:\Program Files\PTC" 2>nul
echo.
echo ----- Chosen settings (override in scripts\config.bat) -----
echo CREO_COMMON  = %CREO_COMMON%
echo CREO_JAVA    = %CREO_JAVA%
echo JAVA_RELEASE = %JAVA_RELEASE%
echo JDK_BIN      = %JDK_BIN%
echo.
if not defined CREO_COMMON (
  echo ERROR: no Creo install found. Set CT_CREO_COMMON in scripts\config.bat
  exit /b 0
)
echo ----- Creo version files -----
dir /b "%CREO_COMMON%\.." 2>nul
echo.
echo ----- Toolkit jars in text\java -----
dir /b "%CREO_COMMON%\text\java" 2>nul
echo.
echo ----- Toolkit folders (otk, jlink) -----
dir /b /ad "%CREO_COMMON%\otk" 2>nul
dir /b /ad "%CREO_COMMON%\jlink" 2>nul
dir /b /s /ad "%CREO_COMMON%\otk\otk_java*" 2>nul
echo.
echo ----- Bundled Java -----
if defined CREO_JAVA "%CREO_JAVA%" -version
echo.
echo ----- JDK (javac) -----
if defined JDK_BIN ("%JDK_BIN%\javac.exe" -version) else (echo No javac found. Install a JDK, version %JAVA_RELEASE% or newer, e.g. Eclipse Temurin.)
echo.
echo ----- Al6061 material files -----
where /r "%CREO_COMMON%\text" *6061*.mtl 2>nul
echo.
echo ----- Existing protk.dat / creotk.dat files -----
where /r "%CREO_COMMON%\text" protk.dat creotk.dat 2>nul
echo.
echo ----- config.pro / config.sup files and relevant options -----
for %%F in ("%CREO_COMMON%\text\config.pro" "%CREO_COMMON%\text\config.sup" "%USERPROFILE%\config.pro" "%USERPROFILE%\Documents\config.pro" "%HOMEDRIVE%%HOMEPATH%\config.pro") do (
  if exist %%F (
    echo [%%~fF]
    findstr /i /c:"pro_material_dir" /c:"toolkit_registry_file" /c:"jlink" /c:"otk_java" /c:"java_" %%F
  )
)
echo.
echo ----- API signatures (javap) -----
if not defined JDK_BIN (
  echo skipped: no JDK
  exit /b 0
)
for %%C in (
  com.ptc.pfc.pfcGlobal.pfcGlobal
  com.ptc.pfc.pfcSession.Session
  com.ptc.pfc.pfcSession.BaseSession
  com.ptc.pfc.pfcCommand.UICommand
  com.ptc.pfc.pfcCommand.DefaultUICommandActionListener
  com.ptc.pfc.pfcUI.pfcUI
  com.ptc.pfc.pfcUI.MessageDialogOptions
  com.ptc.pfc.pfcUI.MessageDialogType
  com.ptc.pfc.pfcModel.Model
  com.ptc.pfc.pfcModel.ModelType
  com.ptc.pfc.pfcModel.ModelDescriptor
  com.ptc.pfc.pfcSolid.Solid
  com.ptc.pfc.pfcPart.Part
  com.ptc.pfc.pfcPart.Material
  com.ptc.pfc.pfcPart.Materials
  com.ptc.pfc.pfcFeature.Feature
  com.ptc.pfc.pfcFeature.Features
  com.ptc.pfc.pfcFeature.FeatureType
  com.ptc.pfc.pfcFeature.FeatureStatus
  com.ptc.pfc.pfcComponentFeat.ComponentFeat
) do (
  echo [%%C]
  "%JDK_BIN%\javap.exe" -cp "%CREO_CP%" %%C 2>&1 | findstr /i /c:"class " /c:"interface " /c:"error" /c:"UICreateCommand" /c:"UIShowMessageDialog" /c:"GetCurrentModel" /c:"GetModelFromDescr" /c:"ConfigOption(" /c:"GetProESession" /c:"Designate" /c:"OnCommand" /c:"MessageDialogOptions_Create" /c:"SetMessageDialogType" /c:"SetDialogLabel" /c:"MESSAGE_INFO" /c:"MESSAGE_ERROR" /c:"GetFileName" /c:"GetInstanceName" /c:"GetType" /c:"_MDL_PART" /c:"_MDL_ASSEMBLY" /c:"ListFeaturesByType" /c:"FEATTYPE_COMPONENT;" /c:"GetStatus" /c:"_FEAT_ACTIVE" /c:"GetModelDescr" /c:"CurrentMaterial" /c:"RetrieveMaterial" /c:"ListMaterials" /c:"GetName()" /c:"getarraysize" /c:"getValue" /c:" get(int)"
)
exit /b 0
