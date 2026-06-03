# 🏗️ Architecture Diagrams

## 1. High-Level System Architecture

```
┌────────────────────────────────────────────────────────────┐
│                     CLIENT (Postman/curl)                  │
│                                                            │
│  POST /api/payments/international                         │
│  Headers: X-OTP: 123456                                  │
└────────────────────┬─────────────────────────────────────┘
                     │
                     ↓
┌────────────────────────────────────────────────────────────┐
│           SPRING BOOT APPLICATION                         │
│                                                            │
│  ┌──────────────────────────────────────────────────┐    │
│  │         Layer 1: HTTP Endpoint                  │    │
│  │     PaymentController                           │    │
│  │  ┌─────────────────────────────────────────┐   │    │
│  │  │ POST /domestic                          │   │    │
│  │  │ POST /international                     │   │    │
│  │  │ POST /refund                            │   │    │
│  │  └─────────────────────────────────────────┘   │    │
│  └──────────────────┬───────────────────────────────┘    │
│                     │                                     │
│                     ↓                                     │
│  ┌──────────────────────────────────────────────────┐    │
│  │         Layer 2: AOP Aspect (Security)          │    │
│  │  ┌──────────────────┐  ┌──────────────────┐    │    │
│  │  │ OtpAuthentication│  │ManagerApproval   │    │    │
│  │  │     Aspect       │  │    Aspect        │    │    │
│  │  │                  │  │                  │    │    │
│  │  │ Check X-OTP      │  │ Check X-Role     │    │    │
│  │  │ = "123456"       │  │ = "MANAGER"      │    │    │
│  │  └──────────────────┘  └──────────────────┘    │    │
│  │   @annotation(RequireOtp) @annotation(Manager) │    │
│  └──────────────────┬───────────────────────────────┘    │
│                     │                                     │
│                     ↓                                     │
│  ┌──────────────────────────────────────────────────┐    │
│  │      Layer 3: Service (Business Logic)           │    │
│  │     PaymentService                              │    │
│  │  ┌──────────────────────────────────────┐       │    │
│  │  │ ✓ processDomesticPayment()           │       │    │
│  │  │ ✓ @RequireOtp                        │       │    │
│  │  │   processInternationalPayment()      │       │    │
│  │  │ ✓ @RequireManagerApproval            │       │    │
│  │  │   processRefund()                    │       │    │
│  │  │                                      │       │    │
│  │  │ NO if-else security logic here       │       │    │
│  │  └──────────────────────────────────────┘       │    │
│  └──────────────────┬───────────────────────────────┘    │
│                     │                                     │
│                     ↓                                     │
│  ┌──────────────────────────────────────────────────┐    │
│  │      Layer 4: Exception Handling                │    │
│  │  ┌────────────────────────────────────────┐    │    │
│  │  │ GlobalExceptionHandler                 │    │    │
│  │  │ - InvalidOtpException → 401            │    │    │
│  │  │ - InsufficientPermissionException → 403│    │    │
│  │  │ - ValidationException → 400            │    │    │
│  │  └────────────────────────────────────────┘    │    │
│  └──────────────────┬───────────────────────────────┘    │
│                     │                                     │
└─────────────────────┼─────────────────────────────────────┘
                     │
                     ↓
          HTTP Response (200/400/401/403)
                     │
                     ↓
           CLIENT receives response
```

---

## 2. AOP Pointcut Execution Flow

```
Method Call Sequence
─────────────────────

@RequireOtp annotation on processInternationalPayment()
   │
   ├─ Pointcut matches: @annotation(RequireOtp)
   │
   ├─ Aspect triggered
   │
   ├─ @Before advice executes
   │   ├─ Get HTTP request context
   │   ├─ Extract X-OTP header
   │   ├─ Validate OTP == "123456"
   │   │
   │   ├─ If Valid:
   │   │   └─ Continue to method execution
   │   │
   │   └─ If Invalid:
   │       └─ Throw InvalidOtpException (stops execution)
   │
   ├─ Service method executes (if validation passed)
   │   └─ Return Transaction
   │
   └─ Controller sends response
```

---

## 3. Security Check Flow (International Payment)

```
POST /api/payments/international
│
├─ Headers: X-OTP: 123456
│
├─ PaymentController intercepts
│  └─ Calls: paymentService.processInternationalPayment(200, "USD")
│
├─ Spring AOP detects @RequireOtp annotation
│  └─ Triggers: OtpAuthenticationAspect.validateOtp()
│
├─ Aspect checks:
│  ├─ Header X-OTP exists?
│  │  └─ NO: throw InvalidOtpException(401)
│  │  └─ YES: continue
│  │
│  └─ Header value == "123456"?
│     └─ NO: throw InvalidOtpException(401)
│     └─ YES: allow method execution
│
├─ Service method executes
│  └─ Creates new Transaction
│
├─ Returns Transaction to Controller
│
├─ Controller builds response
│  └─ HTTP 200 + JSON
│
└─ Client receives success
```

---

## 4. Validation Flow (Refund Request)

```
POST /api/payments/refund
│
├─ Body: {"transactionCode": "TXN999' OR '1'='1", "amount": 100}
│
├─ Spring MVC receives request
│  └─ Maps JSON to RefundRequest DTO
│
├─ @Valid annotation triggers validation
│  └─ Checks @Pattern on transactionCode
│
├─ Regex Pattern Evaluation: ^TXN\d{3,10}$
│  ├─ Input: "TXN999' OR '1'='1"
│  ├─ Check: ^TXN ✓ (starts with TXN)
│  ├─ Check: \d{3,10} ✗ (contains special chars ' and =)
│  └─ Result: INVALID
│
├─ Spring catches validation error
│  └─ Throws MethodArgumentNotValidException
│
├─ GlobalExceptionHandler catches it
│  └─ Returns HTTP 400 + error JSON
│  {
│    "error": "VALIDATION_ERROR",
│    "fieldErrors": {
│      "transactionCode": "Transaction code phải có định dạng TXN + 3-10 chữ số"
│    }
│  }
│
└─ Client receives error
```

---

## 5. Component Interaction Diagram

```
┌─────────────┐
│  Client     │
│ (Postman)   │
└──────┬──────┘
       │
       │ HTTP Request
       │
       ↓
┌──────────────────────┐
│  PaymentController   │ [5]
│  - @RestController   │
│  - @RequestMapping   │
│  - 3 endpoints       │
└──────┬───────────────┘
       │
       │ Calls service method
       │
       ↓
┌──────────────────────┐
│  PaymentService      │ [13]
│  - No security       │
│  - 3 methods         │
│  - With @annotation  │
└──────┬───────────────┘
       │
       │ Method has @RequireOtp?
       │ Method has @RequireManagerApproval?
       │
       ├─── YES ──→ ┌──────────────────────────┐
       │            │  OtpAuthenticationAspect │ [3]
       │            │  @Before                 │
       │            │  Validate OTP            │
       │            └──────────────────────────┘
       │                     │
       │                     ↓ (if valid)
       │
       ├─── YES ──→ ┌──────────────────────────┐
       │            │ ManagerApprovalAspect    │ [4]
       │            │ @Before                  │
       │            │ Validate Role            │
       │            └──────────────────────────┘
       │                     │
       │                     ↓ (if valid)
       │
       ├─── NO  ──→ Continue
       │
       ↓ (if all checks passed)
Service method executes
       │
       ↓
┌──────────────────────┐
│  Transaction Entity  │ [9]
│  - Created           │
└──────┬───────────────┘
       │
       ↓
┌──────────────────────────┐
│  PaymentController       │
│  - Builds response       │
└──────┬───────────────────┘
       │
       │ Exception?
       │
       ├─── YES ──→ ┌──────────────────────────┐
       │            │ GlobalExceptionHandler   │ [12]
       │            │ - Catches exceptions     │
       │            │ - Returns error JSON     │
       │            │ - Sets HTTP status       │
       │            └──────────────────────────┘
       │
       ├─── NO  ──→ HTTP 200 + Transaction JSON
       │
       ↓
┌─────────────┐
│  Client     │
│  receives   │
│  response   │
└─────────────┘
```

---

## 6. Annotation Processing Timeline

```
Application Startup
    │
    ├─ @EnableAspectJAutoProxy detects Aspects
    │
    ├─ Scans for @Aspect classes
    │  └─ OtpAuthenticationAspect
    │  └─ ManagerApprovalAspect
    │
    ├─ Parses pointcuts
    │  └─ @annotation(RequireOtp)
    │  └─ @annotation(RequireManagerApproval)
    │
    ├─ Creates proxy objects for Service
    │  └─ Wraps PaymentService with AOP proxies
    │
    └─ Ready for requests
         │
         ├─ Request 1: /domestic
         │  └─ No @annotation → No interception
         │  └─ Direct service call
         │
         ├─ Request 2: /international
         │  └─ Method has @RequireOtp
         │  └─ Pointcut matches
         │  └─ Aspect intercepts
         │  └─ Validates OTP
         │  └─ Then service executes
         │
         └─ Request 3: /refund
            └─ Method has @RequireManagerApproval
            └─ Pointcut matches
            └─ Aspect intercepts
            └─ Validates Manager role
            └─ Then service executes
```

---

## 7. Request-Response Flow (Success Case)

```
CLIENT                  CONTROLLER              ASPECT              SERVICE
  │                         │                    │                    │
  │─ HTTP Request ────────→ │                    │                    │
  │  POST /international     │                    │                    │
  │  X-OTP: 123456          │                    │                    │
  │                         │                    │                    │
  │                         │─ Call method ────→ │                    │
  │                         │                    │ @Before            │
  │                         │                    │─ Check OTP         │
  │                         │                    │─ Valid? YES        │
  │                         │                    │                    │
  │                         │                    │─ Call method ────→ │
  │                         │                    │                    │
  │                         │                    │                    │ Process
  │                         │                    │                    │ Payment
  │                         │                    │                    │
  │                         │                    │ ← Return ────────  │
  │                         │ ← Return ────────  │                    │
  │                         │ Transaction        │                    │
  │                         │                    │                    │
  │ ← HTTP 200 + JSON ────  │                    │                    │
  │   {"data": {...}}       │                    │                    │
```

---

## 8. Request-Response Flow (Error Case)

```
CLIENT                  CONTROLLER              ASPECT              HANDLER
  │                         │                    │                    │
  │─ HTTP Request ────────→ │                    │                    │
  │  POST /international     │                    │                    │
  │  (No X-OTP header)       │                    │                    │
  │                         │                    │                    │
  │                         │─ Call method ────→ │                    │
  │                         │                    │ @Before            │
  │                         │                    │─ Check OTP         │
  │                         │                    │─ Missing? ERROR    │
  │                         │                    │ throw Exception ── │
  │                         │                    │                    │
  │                         │                    │                    │ @ExceptionHandler
  │                         │                    │                    │ Build error response
  │                         │                    │ ← Caught ────────  │
  │                         │ ← Exception        │                    │
  │                         │ (HTTP 401)         │                    │
  │ ← HTTP 401 + JSON ────  │                    │                    │
  │   {"error": {...}}      │                    │                    │
```

---

## 9. Multi-Layer Validation

```
Incoming Request
    │
    ├─ Layer 1: HTTP Validation
    │  └─ Content-Type: application/json?
    │
    ├─ Layer 2: JSON Parsing
    │  └─ Valid JSON format?
    │
    ├─ Layer 3: DTO Validation (@Valid, @Pattern)
    │  └─ RefundRequest.transactionCode matches ^TXN\d{3,10}$?
    │
    ├─ Layer 4: AOP Security Check (@Before)
    │  ├─ @RequireOtp → Check X-OTP header
    │  └─ @RequireManagerApproval → Check X-Role header
    │
    ├─ Layer 5: Service Business Logic
    │  └─ Create and return Transaction
    │
    └─ Layer 6: Response Formatting
       └─ Build JSON response with HTTP status code
```

---

## 10. Exception Handling Chain

```
InvalidOtpException
    ↓
GlobalExceptionHandler.handleInvalidOtpException()
    ├─ Status: 401 Unauthorized
    ├─ Error code: INVALID_OTP
    ├─ Message: from exception
    └─ Return: ResponseEntity with JSON

InsufficientPermissionException
    ↓
GlobalExceptionHandler.handleInsufficientPermissionException()
    ├─ Status: 403 Forbidden
    ├─ Error code: INSUFFICIENT_PERMISSION
    ├─ Message: from exception
    └─ Return: ResponseEntity with JSON

MethodArgumentNotValidException
    ↓
GlobalExceptionHandler.handleValidationException()
    ├─ Status: 400 Bad Request
    ├─ Error code: VALIDATION_ERROR
    ├─ Field errors: detailed validation failures
    └─ Return: ResponseEntity with JSON

Generic Exception
    ↓
GlobalExceptionHandler.handleGenericException()
    ├─ Status: 500 Internal Server Error
    ├─ Error code: INTERNAL_SERVER_ERROR
    ├─ Message: from exception
    └─ Return: ResponseEntity with JSON
```

---

## Summary

- **Layer 1:** HTTP endpoints receive requests
- **Layer 2:** AOP aspects intercept and validate
- **Layer 3:** Service executes pure business logic
- **Layer 4:** Responses are formatted and returned
- **Error Handling:** Global handler catches all exceptions
- **Security:** Custom annotations + regex validation
