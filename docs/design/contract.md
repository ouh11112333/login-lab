# POST /login — BL-1.1
## 1 Input
HTTPS JSON: account (1..32), password (8..64), remember (boolean). Length in UTF-16 code units. Reject blank values. Only a service-level fixture is implemented.
## 2 Credentials (FR-01)
200 OK: token, ttlSeconds. 400 ACCOUNT / PASSWORD. 401 INVALID for unknown account or bad password. 503 UNAVAILABLE if the credential store is offline. No stack traces.
## 3 Lock (FR-02)
On failure 5 lock for 900 seconds. Return 423 LOCKED with seconds remaining. No extension. At expiry, reset count before validation. Reset count on success.
## 4 Lifetime (FR-03)
Token TTL 1800 or 604800 seconds when remember is true. Client persistence outside test scope.
## 5 Quality
Store salted PBKDF2 values; time service calls without network. Test blank input and offline path.

## 6 Captcha (FR-04 / CR-01)
Client supplies captchaId and answer. A trusted verifier returns captchaOk. Reject incorrect, missing or expired challenges as CAPTCHA before accessing the store. Never trust a client boolean.
