REM Windows Command Prompt examples; each curl.exe invocation is a single line.
REM Default base URL: http://localhost:8081
REM Update sample IDs and payload values for your local data.
REM List patients
curl.exe --include "http://localhost:8081/api/patients"
REM Get patient
curl.exe --include "http://localhost:8081/api/patients/1"
