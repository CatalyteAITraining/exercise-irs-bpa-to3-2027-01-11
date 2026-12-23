# A payment on case 9042

## Step 1. The drawing

```text
+---------+      +--------- application server ----------+      +----------+
| browser | <--> | controller <-> service <-> repository | <--> | database |
+---------+      +---------------------------------------+      +----------+
```

## Step 2. There and back

1. browser: sends POST /cases/9042/payments with the amount 250.00
2. controller: reads the case number and the amount, finds their form right, and calls the service
3. service: asks the repository for case 9042, because a payment needs a case
4. repository: sends the SQL that looks for the row
5. database: looks for case 9042 and finds no row
6. repository: hands up "nothing found"
7. service: decides that a payment needs a case, and refuses it
8. controller: turns the refusal into 404 and writes the response
9. browser: tells the case worker that there is no case 9042

## Step 3. The two messages

The request:

```text
POST /cases/9042/payments HTTP/1.1
Authorization: Bearer token-of-W07
Content-Type: application/json

{"amount": "250.00"}
```

The response:

```text
HTTP/1.1 404 Not Found
Content-Type: application/json

{"error": "there is no case 9042"}
```

## Step 4. Who refuses it

Layer: service

Decided on line: 7

Status code written on line: 8

Because: on line 7 it knows from the repository that case 9042 does not exist, and on line 3 it had only a case number whose form was right.

## Step 5. Where each thing is kept

The case: the database, because it must still be there after every restart, for everyone who looks.

Who is asking: the request, because the server keeps nothing between requests, so each one carries it in its Authorization header.

A half-typed amount: the browser, because nothing has been sent, so no other part knows about it.

## Step 6. Payments as a service of their own

Gain: The team that owns payments can release a change to them without releasing the case application.

Cost: To refuse a payment on case 9042, the payment service must ask the case application over the network, and that call can fail.

## Finished early?

Status code: 500

Because: the repository notices first, when it cannot reach the database, and the request itself is fine, so the fault is the server's.
