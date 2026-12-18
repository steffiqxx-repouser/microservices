REM Windows Command Prompt examples; each curl.exe invocation is a single line.
REM Default base URL: http://localhost:8080
REM Update sample IDs and payload values for your local data.
REM Submit document upload request
curl.exe --include --request POST "http://localhost:8080/documents?filename=example.pdf"
