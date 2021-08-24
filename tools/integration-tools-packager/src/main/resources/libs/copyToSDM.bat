@echo off

setlocal enabledelayedexpansion

set eeId=%1%
set eeAlias=%2%
set sdmPath=%3%

rem Check that we have a non-blank Election Event Alias
if "%eeId%"=="" (
    @echo Empty Election Event Id. >> %sdmPath%\logs\copyToSDM.log
    @echo 105 1>&2
    goto end
)

rem Check that we have a non-blank Election Event Id
if "%eeAlias%"=="" (
    @echo Empty Election Event Alias. >> %sdmPath%\logs\copyToSDM.log
    @echo 105 1>&2
    goto end
)

rem Check that we have a non-blank SDM Path
if "%sdmPath%"=="" (
    @echo Empty SDM path. >> %sdmPath%\logs\copyToSDM.log
    @echo 105 1>&2
    goto end
)

rem Copy input folder to SDM customer folder
if exist "%sdmPath%\integration\electionEvents\%eeAlias%\input\configuration-anonymized.xml" (
  robocopy "%sdmPath%\integration\electionEvents\%eeAlias%\input" "%sdmPath%\config\%eeId%\CUSTOMER\input" "configuration-anonymized.xml" /log+:%sdmPath%\logs\copyToSDM.log
  if ERRORLEVEL 8 (@echo 108 1>&2 & @goto end)
)

if exist "%sdmPath%\integration\electionEvents\%eeAlias%\input\configuration-anonymized.xml.p7" (
  robocopy "%sdmPath%\integration\electionEvents\%eeAlias%\input" "%sdmPath%\config\%eeId%\CUSTOMER\input" "configuration-anonymized.xml.p7" /log+:%sdmPath%\logs\copyToSDM.log
  if ERRORLEVEL 8 (@echo 108 1>&2 & @goto end)
)

rem Copy output folder to SDM customer folder
robocopy "%sdmPath%\integration\electionEvents\%eeAlias%\output" "%sdmPath%\config\%eeId%\CUSTOMER\output" /S /E /log+:%sdmPath%\logs\copyToSDM.log
if ERRORLEVEL 8 (@echo 108 1>&2 & @goto end)

@echo 200

:end
@echo.
