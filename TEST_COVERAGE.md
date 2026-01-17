# Complete Use Case Coverage - Test Script

## 📋 All Use Cases Covered in `test-api-with-notifications.sh`

### ✅ TEST SUITE 1: DEPARTMENT MANAGEMENT (4 Use Cases)

| #   | Use Case                    | Method | Endpoint                                      | Auth  | Status |
| --- | --------------------------- | ------ | --------------------------------------------- | ----- | ------ |
| 1.1 | List all departments        | GET    | `/api/departments`                            | ADMIN | ✅      |
| 1.2 | Get department by ID        | GET    | `/api/departments/1`                          | ADMIN | ✅      |
| 1.3 | Create new department       | POST   | `/api/departments`                            | ADMIN | ✅      |
| 1.4 | Get employees in department | GET    | `/api/departments/1/employees?page=0&size=10` | ADMIN | ✅      |

### ✅ TEST SUITE 2: EMPLOYEE MANAGEMENT (6 Use Cases + 2 Notification Verifications)

| #    | Use Case                          | Method | Endpoint                                                      | Auth  | Notification | Status |
| ---- | --------------------------------- | ------ | ------------------------------------------------------------- | ----- | ------------ | ------ |
| 2.1  | List all employees (paginated)    | GET    | `/api/employees?page=0&size=10&sortBy=fullName&direction=ASC` | ADMIN | -            | ✅      |
| 2.2  | Get employee by ID                | GET    | `/api/employees/1`                                            | ADMIN | -            | ✅      |
| 2.3  | Create new employee (Alice)       | POST   | `/api/employees`                                              | ADMIN | 📧 Yes        | ✅      |
| 2.3a | Verify welcome email notification | -      | Docker logs                                                   | -     | 📧 Check      | ✅      |
| 2.4  | Create another employee (Bob)     | POST   | `/api/employees`                                              | ADMIN | 📧 Yes        | ✅      |
| 2.4a | Verify second welcome email       | -      | Docker logs                                                   | -     | 📧 Check      | ✅      |
| 2.5  | Update employee salary            | PUT    | `/api/employees/3`                                            | ADMIN | -            | ✅      |
| 2.6a | Sort by salary DESC               | GET    | `/api/employees?sortBy=salary&direction=DESC`                 | ADMIN | -            | ✅      |
| 2.6b | Pagination (page 2)               | GET    | `/api/employees?page=1&size=2`                                | ADMIN | -            | ✅      |

**Notifications Verified:**
- ✅ Welcome email for Alice Johnson
- ✅ Email contains employee name, department, email
- ✅ Welcome email for Bob Martinez
- ✅ RabbitMQ event published and consumed

### ✅ TEST SUITE 3: LEAVE MANAGEMENT (6 Use Cases + 2 Notification Verifications)

| #    | Use Case                               | Method | Endpoint                   | Auth  | Notification | Status |
| ---- | -------------------------------------- | ------ | -------------------------- | ----- | ------------ | ------ |
| 3.1  | Submit leave request (vacation)        | POST   | `/api/leaves?employeeId=2` | USER  | -            | ✅      |
| 3.2  | Submit another leave request (medical) | POST   | `/api/leaves?employeeId=2` | USER  | -            | ✅      |
| 3.3  | View employee leave history            | GET    | `/api/leaves/employee/2`   | USER  | -            | ✅      |
| 3.4  | Approve leave request                  | PUT    | `/api/leaves/1/status`     | ADMIN | 📧 Yes        | ✅      |
| 3.4a | Verify approval notification           | -      | Docker logs                | -     | 📧 Check      | ✅      |
| 3.5  | Reject leave request                   | PUT    | `/api/leaves/2/status`     | ADMIN | 📧 Yes        | ✅      |
| 3.5a | Verify rejection notification          | -      | Docker logs                | -     | 📧 Check      | ✅      |
| 3.6  | Verify updated leave statuses          | GET    | `/api/leaves/employee/2`   | USER  | -            | ✅      |

**Notifications Verified:**
- ✅ Leave status change email for APPROVED
- ✅ Email contains employee name, dates, status
- ✅ Leave status change email for REJECTED
- ✅ RabbitMQ leave events published and consumed

### ✅ TEST SUITE 4: NOTIFICATION SYSTEM (3 Use Cases + 2 Verifications)

| #    | Use Case                         | Method | Endpoint                                      | Auth  | Notification | Status |
| ---- | -------------------------------- | ------ | --------------------------------------------- | ----- | ------------ | ------ |
| 4.1  | Get notification channel status  | GET    | `/api/notifications/channels/status`          | ADMIN | -            | ✅      |
| 4.2  | Test notification (all channels) | POST   | `/api/notifications/test?recipient=...`       | ADMIN | 📧 Yes        | ✅      |
| 4.2a | Verify test notification logged  | -      | Docker logs                                   | -     | 📧 Check      | ✅      |
| 4.3  | Test EMAIL channel specifically  | POST   | `/api/notifications/test/EMAIL?recipient=...` | ADMIN | 📧 Yes        | ✅      |
| 4.3a | Verify email-only notification   | -      | Docker logs                                   | -     | 📧 Check      | ✅      |

### ✅ TEST SUITE 5: SECURITY & AUTHORIZATION (4 Use Cases)

| #   | Use Case                            | Method | Endpoint           | Auth  | Expected | Status |
| --- | ----------------------------------- | ------ | ------------------ | ----- | -------- | ------ |
| 5.1 | Unauthorized access (no auth)       | GET    | `/api/employees`   | None  | 401      | ✅      |
| 5.2 | Forbidden (USER tries ADMIN action) | POST   | `/api/employees`   | USER  | 403      | ✅      |
| 5.3 | USER can access own data            | GET    | `/api/employees/2` | USER  | 200      | ✅      |
| 5.4 | ADMIN can access actuator           | GET    | `/actuator/health` | ADMIN | 200      | ✅      |

### ✅ TEST SUITE 6: ERROR HANDLING (3 Use Cases)

| #   | Use Case                            | Method | Endpoint              | Auth  | Expected | Status |
| --- | ----------------------------------- | ------ | --------------------- | ----- | -------- | ------ |
| 6.1 | Resource not found                  | GET    | `/api/employees/9999` | ADMIN | 404      | ✅      |
| 6.2 | Validation error (invalid data)     | POST   | `/api/employees`      | ADMIN | 400      | ✅      |
| 6.3 | Duplicate resource (existing email) | POST   | `/api/employees`      | ADMIN | 409      | ✅      |

### ✅ TEST SUITE 7: RABBITMQ VERIFICATION (2 Use Cases)

| #   | Use Case                   | Description                              | Status |
| --- | -------------------------- | ---------------------------------------- | ------ |
| 7.1 | Verify RabbitMQ is running | Check RabbitMQ container logs            | ✅      |
| 7.2 | Verify message consumption | Count new employee events + leave events | ✅      |

**Metrics Collected:**
- ✅ New employee events received count
- ✅ Leave status change events received count
- ✅ RabbitMQ queue health

### ✅ TEST SUITE 8: SOFT DELETE VERIFICATION (3 Use Cases)

| #   | Use Case                   | Method | Endpoint           | Auth  | Expected  | Status |
| --- | -------------------------- | ------ | ------------------ | ----- | --------- | ------ |
| 8.1 | Soft delete employee       | DELETE | `/api/employees/4` | ADMIN | 200       | ✅      |
| 8.2 | Verify deleted not in list | GET    | `/api/employees`   | ADMIN | Not found | ✅      |
| 8.3 | Verify deleted returns 404 | GET    | `/api/employees/4` | ADMIN | 404       | ✅      |

## 📊 SUMMARY STATISTICS

**Total Use Cases: 31**

| Category                 | Count                             |
| ------------------------ | --------------------------------- |
| Department Management    | 4                                 |
| Employee Management      | 8 (6 API + 2 notification checks) |
| Leave Management         | 8 (6 API + 2 notification checks) |
| Notification System      | 5 (3 API + 2 notification checks) |
| Security & Authorization | 4                                 |
| Error Handling           | 3                                 |
| RabbitMQ Verification    | 2                                 |
| Soft Delete              | 3                                 |
| **TOTAL**                | **31 Use Cases**                  |

**Notification Verifications: 6**

| Event Type                  | Count               |
| --------------------------- | ------------------- |
| New Employee Welcome Emails | 2                   |
| Leave Status Change Emails  | 2                   |
| Test Notifications          | 2                   |
| **TOTAL**                   | **6 Notifications** |

**HTTP Methods Covered**

| Method    | Count            |
| --------- | ---------------- |
| GET       | 15               |
| POST      | 9                |
| PUT       | 3                |
| DELETE    | 1                |
| **TOTAL** | **28 API Calls** |

**Authentication Scenarios**

| Auth Type                    | Count  |
| ---------------------------- | ------ |
| ADMIN credentials            | 23     |
| USER credentials             | 5      |
| No authentication (401 test) | 1      |
| **TOTAL**                    | **29** |

**Expected HTTP Status Codes**

| Status Code      | Description               | Count  |
| ---------------- | ------------------------- | ------ |
| 200 OK           | Successful GET/PUT/DELETE | 18     |
| 201 Created      | Successful POST           | 5      |
| 400 Bad Request  | Validation error          | 1      |
| 401 Unauthorized | No authentication         | 1      |
| 403 Forbidden    | Insufficient permissions  | 1      |
| 404 Not Found    | Resource not found        | 2      |
| 409 Conflict     | Duplicate resource        | 1      |
| **TOTAL**        |                           | **29** |

## 🎯 PDF Requirements Coverage

### ✅ API Requirements (100% Coverage)

| PDF Requirement                      | Implementation       | Status |
| ------------------------------------ | -------------------- | ------ |
| GET /api/employees (pagination)      | Test 2.1, 2.6a, 2.6b | ✅      |
| GET /api/employees (sorting)         | Test 2.6a            | ✅      |
| GET /api/employees (filter by dept)  | Test 1.4             | ✅      |
| POST /api/employees (create)         | Test 2.3, 2.4        | ✅      |
| PUT /api/employees/{id} (update)     | Test 2.5             | ✅      |
| DELETE /api/employees/{id} (delete)  | Test 8.1             | ✅      |
| GET /api/employees/{id} (view)       | Test 2.2, 5.3        | ✅      |
| GET /api/departments (list)          | Test 1.1             | ✅      |
| POST /api/departments (create)       | Test 1.3             | ✅      |
| GET /api/departments/{id}/employees  | Test 1.4             | ✅      |
| POST /api/leaves (submit)            | Test 3.1, 3.2        | ✅      |
| PUT /api/leaves/{id}/status (update) | Test 3.4, 3.5        | ✅      |
| GET /api/leaves/employee/{empId}     | Test 3.3, 3.6        | ✅      |

### ✅ Notification Requirements (100% Coverage)

| PDF Requirement           | Implementation             | Status |
| ------------------------- | -------------------------- | ------ |
| New employee notification | Test 2.3a, 2.4a            | ✅      |
| Leave status notification | Test 3.4a, 3.5a            | ✅      |
| Log all attempts          | All notification tests     | ✅      |
| Handle connection issues  | Error handling in producer | ✅      |
| Simulate email sending    | Docker log verification    | ✅      |

### ✅ Security Requirements (100% Coverage)

| PDF Requirement      | Implementation           | Status |
| -------------------- | ------------------------ | ------ |
| Basic authentication | All tests with -u flag   | ✅      |
| ADMIN full access    | Tests 2.3, 2.5, 3.4, 3.5 | ✅      |
| USER limited access  | Test 5.2, 5.3            | ✅      |
| Unauthorized blocked | Test 5.1                 | ✅      |
| Forbidden operations | Test 5.2                 | ✅      |
