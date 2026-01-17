# API Usage Examples

Complete guide with cURL examples and expected responses for all API endpoints in the Employee Management System.

---

## 📑 Table of Contents

- [Authentication](#-authentication)
- [Employee Management](#-employee-management)
- [Department Management](#-department-management)
- [Leave Management](#-leave-management)
- [Notification System](#-notification-system)
- [Actuator Endpoints](#-actuator-endpoints-monitoring)
- [Error Responses](#-error-responses)
- [Advanced Examples](#-advanced-examples)

---

## 🔐 Authentication

All examples use **HTTP Basic Authentication**:

```bash
-u username:password
```

### Default Credentials

| Username | Password   | Role  | Purpose                                |
| -------- | ---------- | ----- | -------------------------------------- |
| `admin`  | `admin123` | ADMIN | Full system access                     |
| `user`   | `user123`  | USER  | Limited access (linked to employee #2) |

---

## 👥 Employee Management

### 1. List All Employees (Paginated)

**Request:**

```bash
curl -u admin:admin123 "http://localhost:8080/api/employees?page=0&size=10&sortBy=fullName&direction=ASC"
```

**Response (200 OK):**

```json
{
  "success": true,
  "message": "Employees retrieved successfully",
  "data": {
    "content": [
      {
        "id": 2,
        "fullName": "Jane Smith",
        "email": "jane.smith@example.com",
        "departmentId": 2,
        "departmentName": "Human Resources",
        "salary": 75000.00,
        "joiningDate": "2023-06-10"
      },
      {
        "id": 1,
        "fullName": "John Doe",
        "email": "john.doe@example.com",
        "departmentId": 1,
        "departmentName": "Engineering",
        "salary": 85000.00,
        "joiningDate": "2023-01-15"
      }
    ],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 10,
      "sort": {
        "sorted": true,
        "unsorted": false,
        "empty": false
      },
      "offset": 0,
      "paged": true,
      "unpaged": false
    },
    "totalElements": 2,
    "totalPages": 1,
    "last": true,
    "size": 10,
    "number": 0,
    "first": true,
    "numberOfElements": 2,
    "empty": false
  },
  "timestamp": "2026-01-17T03:00:00"
}
```

---

### 2. Get Single Employee

**Request:**

```bash
curl -u admin:admin123 http://localhost:8080/api/employees/1
```

**Response (200 OK):**

```json
{
  "success": true,
  "message": "Employee retrieved successfully",
  "data": {
    "id": 1,
    "fullName": "John Doe",
    "email": "john.doe@example.com",
    "departmentId": 1,
    "departmentName": "Engineering",
    "salary": 85000.00,
    "joiningDate": "2023-01-15"
  },
  "timestamp": "2026-01-17T03:00:00"
}
```

---

### 3. Create Employee

**Request:**

```bash
curl -u admin:admin123 -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Alice Johnson",
    "email": "alice.johnson@example.com",
    "departmentId": 1,
    "salary": 90000.00,
    "joiningDate": "2026-01-17"
  }'
```

**Response (201 Created):**

```json
{
  "success": true,
  "message": "Employee created successfully",
  "data": {
    "id": 3,
    "fullName": "Alice Johnson",
    "email": "alice.johnson@example.com",
    "departmentId": 1,
    "departmentName": "Engineering",
    "salary": 90000.00,
    "joiningDate": "2026-01-17"
  },
  "timestamp": "2026-01-17T03:00:00"
}
```

**Side Effects:**
- ✅ Employee saved to PostgreSQL
- ✅ RabbitMQ event published to `ems.new.employee.queue`
- ✅ Consumer processes notification
- ✅ Email simulation logged

**Verify in logs:**

```bash
docker-compose logs app | grep "Received new employee event"
# Output: 📧 Received new employee event for: Alice Johnson (alice.johnson@example.com)
```

---

### 4. Update Employee

**Request:**

```bash
curl -u admin:admin123 -X PUT http://localhost:8080/api/employees/3 \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Alice Johnson",
    "email": "alice.johnson@example.com",
    "departmentId": 1,
    "salary": 95000.00,
    "joiningDate": "2026-01-17"
  }'
```

**Response (200 OK):**

```json
{
  "success": true,
  "message": "Employee updated successfully",
  "data": {
    "id": 3,
    "fullName": "Alice Johnson",
    "email": "alice.johnson@example.com",
    "departmentId": 1,
    "departmentName": "Engineering",
    "salary": 95000.00,
    "joiningDate": "2026-01-17"
  },
  "timestamp": "2026-01-17T03:00:00"
}
```

**Side Effects:**
- ✅ Employee updated in PostgreSQL
- ✅ Redis cache evicted for this employee

---

### 5. Delete Employee (Soft Delete)

**Request:**

```bash
curl -u admin:admin123 -X DELETE http://localhost:8080/api/employees/3
```

**Response (200 OK):**

```json
{
  "success": true,
  "message": "Employee deleted successfully",
  "data": null,
  "timestamp": "2026-01-17T03:00:00"
}
```

**Side Effects:**
- ✅ Employee marked as `deleted=true` in database
- ✅ `deletedAt` timestamp set
- ✅ Redis cache evicted
- ❌ Employee NOT physically removed (soft delete)

**Verify:**

```bash
# Employee won't appear in list anymore
curl -u admin:admin123 http://localhost:8080/api/employees/3
# Response: 404 Not Found
```

---

### 6. Get Employees by Department

**Request:**

```bash
curl -u admin:admin123 "http://localhost:8080/api/departments/1/employees?page=0&size=10"
```

**Response (200 OK):**

```json
{
  "success": true,
  "message": "Department employees retrieved successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "fullName": "John Doe",
        "email": "john.doe@example.com",
        "departmentId": 1,
        "departmentName": "Engineering",
        "salary": 85000.00,
        "joiningDate": "2023-01-15"
      }
    ],
    "totalElements": 1,
    "totalPages": 1,
    "size": 10,
    "number": 0
  },
  "timestamp": "2026-01-17T03:00:00"
}
```

---

## 🏢 Department Management

### 1. List All Departments

**Request:**

```bash
curl -u admin:admin123 http://localhost:8080/api/departments
```

**Response (200 OK):**

```json
{
  "success": true,
  "message": "Departments retrieved successfully",
  "data": [
    {
      "id": 1,
      "name": "Engineering",
      "location": "Bangalore"
    },
    {
      "id": 2,
      "name": "Human Resources",
      "location": "Mumbai"
    },
    {
      "id": 3,
      "name": "Marketing",
      "location": "Delhi"
    }
  ],
  "timestamp": "2026-01-17T03:00:00"
}
```

**Note:** Results are cached in Redis for performance.

---

### 2. Get Department by ID

**Request:**

```bash
curl -u admin:admin123 http://localhost:8080/api/departments/1
```

**Response (200 OK):**

```json
{
  "success": true,
  "message": "Department retrieved successfully",
  "data": {
    "id": 1,
    "name": "Engineering",
    "location": "Bangalore"
  },
  "timestamp": "2026-01-17T03:00:00"
}
```

---

### 3. Create Department

**Request:**

```bash
curl -u admin:admin123 -X POST http://localhost:8080/api/departments \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Finance",
    "location": "Delhi"
  }'
```

**Response (201 Created):**

```json
{
  "success": true,
  "message": "Department created successfully",
  "data": {
    "id": 4,
    "name": "Finance",
    "location": "Delhi"
  },
  "timestamp": "2026-01-17T03:00:00"
}
```

**Side Effects:**
- ✅ Department saved to PostgreSQL
- ✅ Redis cache evicted for departments list

---

## 📅 Leave Management

### 1. Submit Leave Request

**Request (as USER):**

```bash
curl -u user:user123 -X POST "http://localhost:8080/api/leaves?employeeId=2" \
  -H "Content-Type: application/json" \
  -d '{
    "startDate": "2026-02-01",
    "endDate": "2026-02-05",
    "reason": "Family vacation"
  }'
```

**Response (201 Created):**

```json
{
  "success": true,
  "message": "Leave request submitted successfully",
  "data": {
    "id": 1,
    "employeeId": 2,
    "employeeName": "Jane Smith",
    "startDate": "2026-02-01",
    "endDate": "2026-02-05",
    "status": "PENDING",
    "reason": "Family vacation",
    "submittedAt": "2026-01-17T03:00:00"
  },
  "timestamp": "2026-01-17T03:00:00"
}
```

**Validation:**
- ✅ Start date must be in the future
- ✅ End date must be after start date
- ✅ Reason is required

---

### 2. Get Employee Leaves

**Request (as USER):**

```bash
curl -u user:user123 http://localhost:8080/api/leaves/employee/2
```

**Response (200 OK):**

```json
{
  "success": true,
  "message": "Leave requests retrieved successfully",
  "data": [
    {
      "id": 1,
      "employeeId": 2,
      "employeeName": "Jane Smith",
      "startDate": "2026-02-01",
      "endDate": "2026-02-05",
      "status": "PENDING",
      "reason": "Family vacation",
      "submittedAt": "2026-01-17T03:00:00"
    }
  ],
  "timestamp": "2026-01-17T03:00:00"
}
```

---

### 3. Approve Leave (ADMIN Only)

**Request:**

```bash
curl -u admin:admin123 -X PUT http://localhost:8080/api/leaves/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "APPROVED"}'
```

**Response (200 OK):**

```json
{
  "success": true,
  "message": "Leave status updated successfully",
  "data": {
    "id": 1,
    "employeeId": 2,
    "employeeName": "Jane Smith",
    "startDate": "2026-02-01",
    "endDate": "2026-02-05",
    "status": "APPROVED",
    "reason": "Family vacation",
    "submittedAt": "2026-01-17T03:00:00",
    "approvedAt": "2026-01-17T03:05:00"
  },
  "timestamp": "2026-01-17T03:05:00"
}
```

**Side Effects:**
- ✅ Leave status updated in PostgreSQL
- ✅ RabbitMQ event published to `ems.leave.status.queue`
- ✅ Consumer processes notification
- ✅ Email simulation logged

**Verify in logs:**

```bash
docker-compose logs app | grep "Leave request"
# Output: 📧 Leave request APPROVED for employee: Jane Smith
```

---

### 4. Reject Leave (ADMIN Only)

**Request:**

```bash
curl -u admin:admin123 -X PUT http://localhost:8080/api/leaves/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "REJECTED"}'
```

**Response (200 OK):**

```json
{
  "success": true,
  "message": "Leave status updated successfully",
  "data": {
    "id": 1,
    "employeeId": 2,
    "employeeName": "Jane Smith",
    "startDate": "2026-02-01",
    "endDate": "2026-02-05",
    "status": "REJECTED",
    "reason": "Family vacation",
    "submittedAt": "2026-01-17T03:00:00",
    "rejectedAt": "2026-01-17T03:06:00"
  },
  "timestamp": "2026-01-17T03:06:00"
}
```

---

## 🔔 Notification System

### 1. Get Channel Status

**Request:**

```bash
curl -u admin:admin123 http://localhost:8080/api/notifications/channels/status
```

**Response (200 OK):**

```json
{
  "success": true,
  "message": "Notification channel status retrieved",
  "data": {
    "EMAIL": true,
    "SMS": false,
    "PUSH": false
  },
  "timestamp": "2026-01-17T03:00:00"
}
```

**Interpretation:**
- ✅ **EMAIL**: Enabled (simulated)
- ❌ **SMS**: Disabled
- ❌ **PUSH**: Disabled

---

### 2. Test Notification

**Request:**

```bash
curl -u admin:admin123 -X POST "http://localhost:8080/api/notifications/test?recipient=test@example.com&subject=Test&content=Hello%20World"
```

**Response (200 OK):**

```json
{
  "success": true,
  "message": "Test notification sent successfully",
  "data": null,
  "timestamp": "2026-01-17T03:00:00"
}
```

**Check logs:**

```bash
docker-compose logs app | grep "EMAIL SIMULATION"
# Output:
# ═══════════════════════════════════════════════════════════
# 📧 EMAIL SIMULATION
# ═══════════════════════════════════════════════════════════
# To: test@example.com
# Subject: Test
# Content: Hello World
# ═══════════════════════════════════════════════════════════
```

---

## 📊 Actuator Endpoints (Monitoring)

### 1. Health Check

**Request:**

```bash
curl -u admin:admin123 http://localhost:8080/actuator/health
```

**Response (200 OK):**

```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "PostgreSQL",
        "validationQuery": "isValid()"
      }
    },
    "diskSpace": {
      "status": "UP",
      "details": {
        "total": 500000000000,
        "free": 250000000000,
        "threshold": 10485760,
        "exists": true
      }
    },
    "ping": {
      "status": "UP"
    },
    "rabbit": {
      "status": "UP",
      "details": {
        "version": "3.13.0"
      }
    },
    "redis": {
      "status": "UP",
      "details": {
        "version": "7.0.0"
      }
    }
  }
}
```

---

### 2. Application Info

**Request:**

```bash
curl -u admin:admin123 http://localhost:8080/actuator/info
```

**Response (200 OK):**

```json
{
  "app": {
    "name": "Employee Management System",
    "description": "EMS with Message Queue and Docker Support",
    "version": "1.0.0",
    "author": "Abhishek"
  }
}
```

---

### 3. Metrics

**Request:**

```bash
curl -u admin:admin123 http://localhost:8080/actuator/metrics
```

**Response (200 OK):**

```json
{
  "names": [
    "jvm.memory.used",
    "jvm.memory.max",
    "jvm.threads.live",
    "http.server.requests",
    "system.cpu.usage",
    "process.uptime"
  ]
}
```

**Get specific metric:**

```bash
curl -u admin:admin123 http://localhost:8080/actuator/metrics/http.server.requests
```

---

## ❌ Error Responses

### 1. Validation Error (400 Bad Request)

**Request:**

```bash
curl -u admin:admin123 -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "",
    "email": "invalid-email",
    "departmentId": 1
  }'
```

**Response (400 Bad Request):**

```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "fullName": "Full name is required",
    "email": "Email must be valid",
    "salary": "Salary is required",
    "joiningDate": "Joining date is required"
  },
  "timestamp": "2026-01-17T03:00:00"
}
```

---

### 2. Resource Not Found (404 Not Found)

**Request:**

```bash
curl -u admin:admin123 http://localhost:8080/api/employees/999
```

**Response (404 Not Found):**

```json
{
  "success": false,
  "message": "Employee not found with id: 999",
  "data": null,
  "timestamp": "2026-01-17T03:00:00"
}
```

---

### 3. Unauthorized (401 Unauthorized)

**Request (wrong password):**

```bash
curl -u admin:wrongpassword http://localhost:8080/api/employees
```

**Response (401 Unauthorized):**

```json
{
  "timestamp": "2026-01-17T03:00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Unauthorized",
  "path": "/api/employees"
}
```

---

### 4. Forbidden (403 Forbidden)

**Request (USER trying to create employee):**

```bash
curl -u user:user123 -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Test User",
    "email": "test@test.com",
    "departmentId": 1,
    "salary": 50000,
    "joiningDate": "2026-01-17"
  }'
```

**Response (403 Forbidden):**

```json
{
  "success": false,
  "message": "Access denied: Access Denied",
  "data": null,
  "timestamp": "2026-01-17T03:00:00"
}
```

---

### 5. Duplicate Resource (409 Conflict)

**Request:**

```bash
curl -u admin:admin123 -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "John Doe",
    "email": "john.doe@example.com",
    "departmentId": 1,
    "salary": 80000,
    "joiningDate": "2026-01-17"
  }'
```

**Response (409 Conflict):**

```json
{
  "success": false,
  "message": "Employee already exists with email: john.doe@example.com",
  "data": null,
  "timestamp": "2026-01-17T03:00:00"
}
```

---

## 🔍 Advanced Examples

### Sorting Employees

**By name (ascending):**

```bash
curl -u admin:admin123 "http://localhost:8080/api/employees?sortBy=fullName&direction=ASC"
```

**By joining date (descending):**

```bash
curl -u admin:admin123 "http://localhost:8080/api/employees?sortBy=joiningDate&direction=DESC"
```

**By salary (descending):**

```bash
curl -u admin:admin123 "http://localhost:8080/api/employees?sortBy=salary&direction=DESC"
```

**By department name:**

```bash
curl -u admin:admin123 "http://localhost:8080/api/employees?sortBy=department&direction=ASC"
```

---

### Pagination Examples

**First page (10 items):**

```bash
curl -u admin:admin123 "http://localhost:8080/api/employees?page=0&size=10"
```

**Second page:**

```bash
curl -u admin:admin123 "http://localhost:8080/api/employees?page=1&size=10"
```

**Large page size:**

```bash
curl -u admin:admin123 "http://localhost:8080/api/employees?page=0&size=50"
```

---

### Combined Sorting and Pagination

**Get top 5 highest paid employees:**

```bash
curl -u admin:admin123 "http://localhost:8080/api/employees?page=0&size=5&sortBy=salary&direction=DESC"
```

**Get newest employees:**

```bash
curl -u admin:admin123 "http://localhost:8080/api/employees?page=0&size=10&sortBy=joiningDate&direction=DESC"
```

---

### Testing Complete Workflow

**1. Create employee → 2. Submit leave → 3. Approve leave:**

```bash
# Step 1: Create employee
EMPLOYEE_RESPONSE=$(curl -s -u admin:admin123 -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Test Employee",
    "email": "test@example.com",
    "departmentId": 1,
    "salary": 75000,
    "joiningDate": "2026-01-17"
  }')

echo "Employee created: $EMPLOYEE_RESPONSE"

# Step 2: Submit leave (wait a moment for async processing)
sleep 2

LEAVE_RESPONSE=$(curl -s -u user:user123 -X POST "http://localhost:8080/api/leaves?employeeId=2" \
  -H "Content-Type: application/json" \
  -d '{
    "startDate": "2026-02-10",
    "endDate": "2026-02-15",
    "reason": "Medical leave"
  }')

echo "Leave submitted: $LEAVE_RESPONSE"

# Step 3: Approve leave
sleep 1

APPROVE_RESPONSE=$(curl -s -u admin:admin123 -X PUT http://localhost:8080/api/leaves/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "APPROVED"}')

echo "Leave approved: $APPROVE_RESPONSE"

# Step 4: Check logs for notifications
docker-compose logs app | tail -20
```

---

### Verifying RabbitMQ Integration

**1. Create employee and check RabbitMQ:**

```bash
# Create employee
curl -u admin:admin123 -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "RabbitMQ Test",
    "email": "rabbitmq@test.com",
    "departmentId": 1,
    "salary": 60000,
    "joiningDate": "2026-01-17"
  }'

# Wait for async processing
sleep 2

# Check application logs for consumer
docker-compose logs app | grep "Received new employee event"

# Check RabbitMQ Management UI
# Open: http://localhost:15672 (guest/guest123)
# Navigate to Queues → ems.new.employee.queue
# Should show message was consumed (Ready: 0)
```

---

### Verifying Redis Caching

**1. First request (cache miss):**

```bash
time curl -u admin:admin123 http://localhost:8080/api/departments
# Note the time taken
```

**2. Second request (cache hit):**

```bash
time curl -u admin:admin123 http://localhost:8080/api/departments
# Should be faster (served from Redis)
```

**3. Clear cache by creating department:**

```bash
curl -u admin:admin123 -X POST http://localhost:8080/api/departments \
  -H "Content-Type: application/json" \
  -d '{"name": "Sales", "location": "Chennai"}'

# Next request will be cache miss again
time curl -u admin:admin123 http://localhost:8080/api/departments
```

---

## 📝 Notes

### Response Format

All successful responses follow this structure:

```json
{
  "success": true,
  "message": "Operation description",
  "data": { /* response data */ },
  "timestamp": "2026-01-17T03:00:00"
}
```

All error responses follow this structure:

```json
{
  "success": false,
  "message": "Error description",
  "data": { /* error details or null */ },
  "timestamp": "2026-01-17T03:00:00"
}
```

### HTTP Status Codes

| Code | Meaning               | When Used                   |
| ---- | --------------------- | --------------------------- |
| 200  | OK                    | Successful GET, PUT, DELETE |
| 201  | Created               | Successful POST             |
| 400  | Bad Request           | Validation error            |
| 401  | Unauthorized          | Invalid credentials         |
| 403  | Forbidden             | Insufficient permissions    |
| 404  | Not Found             | Resource doesn't exist      |
| 409  | Conflict              | Duplicate resource          |
| 500  | Internal Server Error | Unexpected error            |

---

**End of API Examples**

For interactive testing, use:
- **Swagger UI**: http://localhost:8080/swagger-ui/index.html
- **Postman Collection**: Import `POSTMAN_COLLECTION.json`
