@echo off

if "%1%"=="" goto missingAlias
@echo Initializing Election Event %1%
mkdir .\electionEvents\%1%
mkdir .\electionEvents\%1%\input

rem Create output folder
mkdir .\electionEvents\%1%\output

rem Copy bat files
xcopy libs\integration.bat electionEvents\%1%\ /Y
xcopy libs\copyToUsb.bat electionEvents\%1%\ /Y

@echo | set /p eeAlias="%1%" > electionEvents\eeAlias
@move electionEvents\eeAlias electionEvents\%1%\eeAlias

goto end

:missingAlias
@echo Missing Election Event alias

@echo.
@echo usage:
@echo initEE [election event alias]
goto end

:end
echo.
pause
