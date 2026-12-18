REM Windows Command Prompt examples; each curl.exe invocation is a single line.
REM Default base URL: http://localhost:8082
REM Update sample IDs and payload values for your local data.
REM Create appointment through gateway
curl.exe --include --request POST --header "Content-Type: application/json" --data-raw "{\"patientId\":1,\"doctorId\":2,\"scheduledAt\":\"2026-12-20T10:30:00\"}" "http://localhost:8082/api/appointments/createAppointment"
REM Get appointment through gateway
curl.exe --include "http://localhost:8082/api/appointments/1"
REM List patients through gateway
curl.exe --include "http://localhost:8082/api/patients"
REM Get patient through gateway
curl.exe --include "http://localhost:8082/api/patients/1"
