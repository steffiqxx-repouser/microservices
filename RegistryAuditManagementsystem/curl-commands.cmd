REM Windows Command Prompt examples; each curl.exe invocation is a single line.
REM Default base URL: http://localhost:8080
REM Update sample IDs and payload values for your local data.
REM List employees
curl.exe --include "http://localhost:8080/api/employees"
REM Get employee
curl.exe --include "http://localhost:8080/api/employees/1"
REM Create employee
curl.exe --include --request POST --header "Content-Type: application/json" --data-raw "{\"name\":\"Alex Morgan\",\"email\":\"alex.morgan@example.test\",\"department\":\"Engineering\"}" "http://localhost:8080/api/employees"
REM Update employee
curl.exe --include --request PUT --header "Content-Type: application/json" --data-raw "{\"name\":\"Alex Morgan\",\"email\":\"alex.morgan@example.test\",\"department\":\"Platform\"}" "http://localhost:8080/api/employees/1"
REM Delete employee
curl.exe --include --request DELETE "http://localhost:8080/api/employees/1"
REM Actuator health
curl.exe --include "http://localhost:8080/actuator/health"
