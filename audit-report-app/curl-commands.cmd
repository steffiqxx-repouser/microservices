REM Windows Command Prompt examples; each curl.exe invocation is a single line.
REM Default base URL: http://localhost:8080
REM Update sample IDs and payload values for your local data.
REM Get application version
curl.exe --include "http://localhost:8080/api/version"
REM Open login page
curl.exe --include "http://localhost:8080/login"
REM View reports
curl.exe --include "http://localhost:8080/reports"
