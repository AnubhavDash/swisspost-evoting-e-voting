@echo off

if exist eeAlias (
	set /p eeAlias=<eeAlias
)

set in=%cd%\input
set out=%cd%\output

rem Electoral model
set configurationFilePath=

rem Change this variable with the name of the configuration XML file
set defaultConfigFile=configuration-anonymized.xml

rem Change this variable with the name of p12 file
set defaultP12File=integration.p12
set p12Path=%in%\%defaultP12File%

set defaultIntegrationCa=integrationCA.pem
set trustedCaPath=%in%\..\..\..\..\config\%defaultIntegrationCa%

if exist %in%\%defaultConfigFile% (
	set configurationFilePath=%in%\%defaultConfigFile%
)

if "%configurationFilePath%"=="" (
	echo Configuration file "%defaultConfigFile%" not found. Please check the name of the file
	goto end
)


rem Check parameters
if NOT "%1%"=="" goto help

pushd ..\..
@echo START File Converter Tool
call file_converter_tool\file_converter.bat %p12Path% %trustedCaPath%
@echo.
@echo END File Converter Tool
popd
goto end


:help
@echo.

@echo Run tool as 'integration.bat' without any parameter. 
goto end

:end
@echo.
pause
