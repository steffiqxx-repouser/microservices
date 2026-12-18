REM Windows Command Prompt examples; each curl.exe invocation is a single line.
REM Default base URL: http://localhost:8081
REM Update sample IDs and payload values for your local data.
REM Withdraw from account
curl.exe --include --request POST "http://localhost:8081/api/accounts/1/withdraw?amount=10.00"
