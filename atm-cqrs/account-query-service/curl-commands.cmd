REM Windows Command Prompt examples; each curl.exe invocation is a single line.
REM Default base URL: http://localhost:8082
REM Update sample IDs and payload values for your local data.
REM Get account balance
curl.exe --include "http://localhost:8082/api/accounts/1/balance"
