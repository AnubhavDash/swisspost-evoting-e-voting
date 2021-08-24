@echo off
setlocal enabledelayedexpansion

if "%1%"=="" goto help

rem Check the USB is available
if not exist %1% (
    @echo USB not available at the provided Drive letter.
    goto end
)

set usbDrive=%1%
set batchPath=%~dp0

rem Get the eeAlias
set eeAliasFile=%batchPath%eeAlias

rem Check eeAlias file
if not exist "%eeAliasFile%" (
	@echo.
	@echo eeAlias file is not present in the current directory
	goto end
)
set /p eeAlias=< %eeAliasFile%
rem Check eeAlias file is not empty
if "%eeAlias%"=="" (
	@echo.
	@echo eeAlias file is empty
	goto end
)

rem Create the folder to copy in USB
set usbSDMFolder=%usbDrive%\%eeAlias%
if exist %usbSDMFolder% (
        @echo.
    	@echo Election Folders exits in USB. Check them.
    	@echo USBs Actually Connected.
        @goto end
)

robocopy %batchPath% "%usbSDMFolder%" /S /E /XF copyToUsb.log /log+:%batchPath%\logs\copyToUsb.log
if ERRORLEVEL 8 (@echo Some files could not be copied & @goto end)
@echo Succesful copy
goto end

:help
@echo copyToUsb.bat USB_DRIVE_Letter_with_:
goto end

:end
@echo.