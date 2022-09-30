@echo off
rem --- BEGIN SECTION FOR CONFIGURING VARIABLES

rem --- Global variables
set file_converter=file_converter_tool\file-converter.jar
set log=-log electionEvents\%eeAlias%\logs\%~n0_%eeAlias%.log
set generateElectoralAuthorities=-eauth

rem Input parameters
set p12Param=-p12Path %1%
set trustedCaPathParam=-intCaPath %2%

rem 1_before_import
set AP_election_import=%out%\AP_election_import_%eeAlias%.json


rem ----------------------------------------------------------------------------------------


@echo on
java -jar %file_converter% -action election_import -eVconfig_in %configurationFilePath% -output %AP_election_import% %generateElectoralAuthorities% %log% %p12Param% %trustedCaPathParam%

@echo off
goto end

:end
