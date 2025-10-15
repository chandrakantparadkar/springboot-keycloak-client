
# Spring Boot Keycloak Client

Runs on port 8083.

## Run
```
./gradlew bootRun
```

## Test (Windows CMD)
```
curl -X POST "http://localhost:8083/api/auth/myrealm" ^
  -H "Content-Type: application/json" ^
  -d "{^"username^":^"alice^",^"password^":^"alicePassword^"}"
```
