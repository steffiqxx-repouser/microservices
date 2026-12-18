REM Windows Command Prompt examples; each curl.exe invocation is a single line.
REM Default base URL: http://localhost:8082
REM Update sample IDs and payload values for your local data.
REM Get indexing status
curl.exe --include "http://localhost:8082/api/indexing/00000000-0000-4000-8000-000000000001"
REM Actuator health
curl.exe --include "http://localhost:8082/actuator/health"
REM Actuator info
curl.exe --include "http://localhost:8082/actuator/info"
REM Actuator metrics
curl.exe --include "http://localhost:8082/actuator/metrics"
