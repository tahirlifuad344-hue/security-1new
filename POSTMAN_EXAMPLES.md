# Postman payload examples

Base URL: http://localhost:8080

## Guards
POST /api/guards
```json
{
  "firstName": "Amin",
  "lastName": "Aliyev",
  "fatherName": "Adil",
  "birthDate": "1988-03-12",
  "educationLevel": "ALI",
  "acceptanceDate": "2021-06-01",
  "supervisorEligible": true
}
```

PUT /api/guards/{id}
```json
{
  "firstName": "Amin",
  "lastName": "Aliyev",
  "fatherName": "Adil",
  "birthDate": "1988-03-12",
  "educationLevel": "ALI",
  "acceptanceDate": "2021-06-01",
  "supervisorEligible": false
}
```

## Posts
POST /api/posts
```json
{
  "name": "1ci posta",
  "requiredCount": 3
}
```

PUT /api/posts/{id}
```json
{
  "name": "1ci posta",
  "requiredCount": 4
}
```

## Duty assignments
POST /api/duty-assignments
```json
{
  "dutyDate": "2026-02-25",
  "role": "GUARD",
  "guardId": 1,
  "postId": 1
}
```

POST /api/duty-assignments (supervisor)
```json
{
  "dutyDate": "2026-02-25",
  "role": "SUPERVISOR",
  "guardId": 2
}
```

PUT /api/duty-assignments/{id}
```json
{
  "dutyDate": "2026-02-26",
  "role": "GUARD",
  "guardId": 1,
  "postId": 2,
  "createdAt": "2026-02-25T10:15:00"
}
```
