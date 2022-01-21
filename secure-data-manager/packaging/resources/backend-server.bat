@echo off
rem Backend server startup and shutdown

setlocal

rem Set local environment variables
set "SDM_HOME=%cd%"
set "JAVA_HOME=%SDM_HOME%\${openjdk-jre.version}"
set "JRE_HOME=%SDM_HOME%\${openjdk-jre.version}"
set "keystore_location=%SDM_HOME%\sdm\config\keystore"

rem Read and extract server port from sdm properties
set "SDM_PROPERTIES_FILE=%SDM_HOME%\sdm\sdmConfig\sdm.properties"
for /F "eol=# delims== tokens=1,*" %%a in (%SDM_PROPERTIES_FILE%) do (
    if "%%a"=="server.port" if NOT "%%b"=="" set SDM_SERVER_PORT=%%b
)
if "%SDM_SERVER_PORT%" == "" goto errorPort
rem Create SDM backend service with server port
set "SDM_SERVER_SERVICE=sdm-backend-%SDM_SERVER_PORT%"


rem Get action "startup" or "shutdown"
if ""%1""=="""" goto errorAction
if ""%1""==""startup"" goto startupServers
if ""%1""==""shutdown"" goto shutdownServers

:errorPort
echo Missing port definitions properties in %SDM_PROPERTIES_FILE%
goto :end

:errorAction
echo Missing action argument startup or shutdown
goto :end

:startupServers
rem Run Spring boot backend server
start "%SDM_SERVER_SERVICE%" %JAVA_HOME%\bin\java -Duser.home=%SDM_HOME% -jar %SDM_HOME%\sdm\sdm-backend.jar --server.port=%SDM_SERVER_PORT%
goto end

:shutdownServers
rem Shutdown Spring boot backend server
taskkill /FI "WindowTitle eq %SDM_SERVER_SERVICE%*" /T /F
goto end

:end
