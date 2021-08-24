@echo off
setlocal enabledelayedexpansion

if "%1%"=="" goto help

set eeToImportPath=%1%

if not exist "%eeToImportPath%" (
@echo.
@echo %eeToImportPath% not available.
goto end
)

rem Get the eeAlias
set eeAliasFile=%eeToImportPath%\eeAlias

rem Check eeAlias file
if not exist "%eeAliasFile%" (
@echo.
@echo eeAlias file is not present in the source directory
goto end
)
set /p eeAlias=< %eeAliasFile%
rem Check eeAlias file is not empty
if "%eeAlias%"=="" (
@echo.
@echo eeAlias file is empty
goto end
)

set batchPath=%~dp0
rem Create %electionEventsPath%%eeAlias% directories on target path if they do not exists
set electionEventsPath=%batchPath%..\electionEvents
if not exist "%electionEventsPath%" (
	mkdir "%electionEventsPath%"
)

set sourceFolder=%electionEventsPath%\%eeAlias%
if not exist sourceFolder (
	mkdir "%sourceFolder%"
)

robocopy %eeToImportPath% "%sourceFolder%" /S /E /XF copyFromUsb.log /log+:%eeToImportPath%\logs\copyFromUsb.log
if ERRORLEVEL 8 (@echo Some files could not be copied & @goto end)
@echo Succesful copy
goto end

:help
@echo copyFromUsb.bat path_to_ee_to_import(Letter_USB:\ee_alias)
goto end

:end
@echo.