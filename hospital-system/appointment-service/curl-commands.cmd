REM Windows Command Prompt examples; each curl.exe invocation is a single line.
REM Default base URL: http://localhost:8080
REM Update sample IDs and payload values for your local data.
REM Create appointment
curl.exe --include --request POST --header "Content-Type: application/json" --data-raw "{\"patientId\":1,\"doctorId\":2,\"scheduledAt\":\"2026-12-20T10:30:00\"}" "http://localhost:8080/api/appointments/createAppointment"
REM Get appointment
curl.exe --include "http://localhost:8080/api/appointments/1"
