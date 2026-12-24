# Three findings

The files, names and values are made up. These are the ten categories of the OWASP Top 10, in its edition of 2025:

- A01 Broken Access Control
- A02 Security Misconfiguration
- A03 Software Supply Chain Failures
- A04 Cryptographic Failures
- A05 Injection
- A06 Insecure Design
- A07 Authentication Failures
- A08 Software or Data Integrity Failures
- A09 Security Logging and Alerting Failures
- A10 Mishandling of Exceptional Conditions

## Finding 1

In `config-map.yaml`, for a cluster:

```yaml
kind: ConfigMap
metadata:
  name: supplies-settings
data:
  PRACTICE_DB_URL: jdbc:postgresql://db.example.com:5432/practice
  CASEDESK_DB_PASSWORD: maple-leaf-42
```

- Its category in the OWASP Top 10:
- What a person could do:

## Finding 2

In `application.yml`. Each order goes to the supplier here, with the number of the office's payment card:

```yaml
supplier:
  url: http://orders.example.com/api/orders
```

- Its category in the OWASP Top 10:
- What a person could do:

## Finding 3

A colleague's change, in `small-change.diff`.

- Decision (accept or refuse):
- File, and the line copied from the change:
- Its category in the OWASP Top 10:
- What a person could do:
- What would make it acceptable:
