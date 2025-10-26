# CURL Commands to Create/Update Jobs

## Server Configuration
- Port: 9999
- Base URL: http://localhost:9999
- Endpoint: POST /api/jobs
- Dummy API: http://localhost:9999/fam/api (GET/POST)

## Important Notes
- **API URL Unique Constraint**: Each API URL can only have ONE job record. If you create a job with an existing API URL, it will UPDATE the existing job instead of creating a new one.
- Response codes:
  - `201 Created` - New job was created
  - `200 OK` - Existing job was updated

---

## 1. Create Job - Every 1 Second (GET)
```bash
curl -X POST http://localhost:9999/fam/api/jobs \
  -H "Content-Type: application/json" \
  -d '{
    "schedule": "*/1 * * * * *",
    "api": "http://localhost:9999/fam/dummy/api",
    "type": "ATLEAST_ONCE",
    "httpMethod": "GET"
  }'
```

## 2. Create Job - Every 30 Seconds (GET)
```bash
curl -X POST http://localhost:9999/fam/api/jobs \
  -H "Content-Type: application/json" \
  -d '{
    "schedule": "*/30 * * * * *",
    "api": "http://localhost:9999/fam/dummy/api1",
    "type": "ATMOST_ONCE",
    "httpMethod": "GET"
  }'
```

## 3. Create Job - Every 1 Minute (GET)
```bash
curl -X POST http://localhost:9999/fam/api/jobs \
  -H "Content-Type: application/json" \
  -d '{
    "schedule": "0 */1 * * * *",
    "api": "http://localhost:9999/fam/dummy/api2",
    "type": "EXACTLY_ONCE",
    "httpMethod": "GET"
  }'
```

---

## Additional Examples with POST Requests

### 4. Job - Every 1 Second with POST Request
```bash
curl -X POST http://localhost:9999/fam/api/jobs \
  -H "Content-Type: application/json" \
  -d '{
    "schedule": "*/1 * * * * *",
    "api": "http://localhost:9999/fam/dummy/api3",
    "type": "ATLEAST_ONCE",
    "httpMethod": "POST",
    "requestBody": "{\"message\":\"Testing every second\",\"jobId\":\"job-1\"}"
  }'
```


### 5. Job - Every 1 Minute with POST Request
```bash
curl -X POST http://localhost:9999/fam/api/jobs \
  -H "Content-Type: application/json" \
  -d '{
    "schedule": "0 */1 * * * *",
    "api": "http://localhost:9999/fam/dummy/api4",
    "type": "EXACTLY_ONCE",
    "httpMethod": "POST",
    "requestBody": "{\"message\":\"Testing every minute\",\"jobId\":\"job-3\"}"
  }'
```

---

## Notes:
- **Schedule Format**: `seconds minutes hours dayOfMonth month dayOfWeek`
  - `*/1 * * * * *` → Every 1 second
  - `*/30 * * * * *` → Every 30 seconds
  - `0 */1 * * * *` → Every 1 minute
  - `0 */5 * * * *` → Every 5 minutes
  - `0 0 */2 * * *` → Every 2 hours

- **Type Options**:
  - `ATLEAST_ONCE` - Job will be executed at least once
  - `ATMOST_ONCE` - Job will be executed at most once
  - `EXACTLY_ONCE` - Job will be executed exactly once

- **HTTP Methods**: GET, POST, PUT, DELETE
- **requestBody**: Optional, used when making POST/PUT requests

