# Collaboration Service Endpoints Documentation

This document outlines all the REST API endpoints available in the **Collaboration Service**, routed via the **API Gateway**. 

Since the Gateway is configured with `spring.cloud.gateway.discovery.locator.enabled=true` and `spring.cloud.gateway.discovery.locator.lower-case-service-id=true`, each route is prefixed with the service name in lowercase: `/collaboration-service`.

> **Note on Authentication:** Currently, the system hardcodes `doctorId = 1L` for internal testing on the backend. In production, requests should include standard authorization tokens (e.g., `Authorization: Bearer <token>`). For endpoints that accept a body, the `Content-Type: application/json` header is required.

---

## 1. Contextual Comment API
**Base Path:** `/collaboration-service/api/comments`
Handles comments made natively within patient records or other contextual areas.

### Create a Comment
- **Method:** `POST`
- **Endpoint:** `/collaboration-service/api/comments`
- **Headers:** 
  - `Content-Type: application/json`
- **Body:**
```json
{
  "content": "string (required, max 5000 chars)",
  "referenceType": "string (required, e.g., FILE, REPORT, ANALYSIS)",
  "referenceId": "string (optional)",
  "medicalRecordId": 123,
  "mentionedDoctorIds": [1, 2, 3]
}
```

### Get Comments by Reference
- **Method:** `GET`
- **Endpoint:** `/collaboration-service/api/comments?type={type}&referenceId={referenceId}`
- **Headers:** *None*
- **Body:** *None*

### Get Comments by Medical Record
- **Method:** `GET`
- **Endpoint:** `/collaboration-service/api/comments/medical-record/{medicalRecordId}`
- **Headers:** *None*
- **Body:** *None*

### Get a Specific Comment
- **Method:** `GET`
- **Endpoint:** `/collaboration-service/api/comments/{id}`
- **Headers:** *None*
- **Body:** *None*

### Partially Update a Comment
- **Method:** `PATCH`
- **Endpoint:** `/collaboration-service/api/comments/{id}`
- **Headers:** 
  - `Content-Type: application/json`
- **Body (only include fields you want to update):**
```json
{
  "content": "string (optional, max 5000 chars)",
  "addMentionedDoctorIds": [4, 5],
  "removeMentionedDoctorIds": [1]
}
```

### Delete a Comment
- **Method:** `DELETE`
- **Endpoint:** `/collaboration-service/api/comments/{id}`
- **Headers:** *None*
- **Body:** *None*

---

## 2. Mention API
**Base Path:** `/collaboration-service/api/mentions`
Handles notifications/alerts when a staff member is tagged or mentioned in a comment.

### Add Mentions to a Comment
- **Method:** `POST`
- **Endpoint:** `/collaboration-service/api/mentions`
- **Headers:** 
  - `Content-Type: application/json`
- **Body:**
```json
{
  "commentId": 123,
  "doctorIds": [1, 2, 3] 
}
```

### Get Mentions for a Specific Comment
- **Method:** `GET`
- **Endpoint:** `/collaboration-service/api/mentions/comment/{commentId}`
- **Headers:** *None*
- **Body:** *None*

### Get Mentions for Current User
- **Method:** `GET`
- **Endpoint:** `/collaboration-service/api/mentions/my`
- **Headers:** *None*
- **Body:** *None*

### Get Unread Mentions Count
- **Method:** `GET`
- **Endpoint:** `/collaboration-service/api/mentions/unread-count`
- **Headers:** *None*
- **Body:** *None*

### Mark a Mention as Read
- **Method:** `PATCH`
- **Endpoint:** `/collaboration-service/api/mentions/{mentionId}/read`
- **Headers:** *None*
- **Body:** *None*
