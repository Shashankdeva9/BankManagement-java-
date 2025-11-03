# Banking System ER Diagram


```
┌─────────────────────┐
│      USERS          │
├─────────────────────┤
│ PK user_id          │
│    username         │
│    password_hash    │
│    email            │
│    full_name        │
│    phone            │
│    is_admin         │
│    is_active        │
│    created_at       │
│    updated_at       │
└──────────┬──────────┘
           │
           │ 1
           │
           │ N
┌──────────┴──────────┐
│     ACCOUNTS        │
├─────────────────────┤
│ PK account_id       │
│ FK user_id          │
│    account_number   │
│    account_type     │
│    balance          │
│    is_active        │
│    created_at       │
│    updated_at       │
└──────┬──────┬───────┘
       │      │
       │ 1    │ 1
       │      │
       │ N    │ N
┌──────┴──────┴───────┐
│   TRANSACTIONS      │
├─────────────────────┤
│ PK transaction_id   │
│ FK from_account_id  │
│ FK to_account_id    │
│    transaction_type │
│    amount           │
│    description      │
│    status           │
│    transaction_date │
└─────────────────────┘

┌─────────────────────┐
│ DEPOSIT_REQUESTS    │
├─────────────────────┤
│ PK request_id       │
│ FK user_id          │
│ FK account_id       │
│ FK processed_by     │
│    amount           │
│    status           │
│    request_date     │
│    processed_date   │
│    admin_notes      │
└─────────────────────┘
           │
           │ N
           │
           │ 1
┌──────────┴──────────┐
│      USERS          │
│  (processed_by)     │
└─────────────────────┘

┌─────────────────────┐
│   AUDIT_LOGS        │
├─────────────────────┤
│ PK log_id           │
│ FK user_id          │
│    action           │
│    entity_type      │
│    entity_id        │
│    details          │
│    ip_address       │
│    created_at       │
└─────────────────────┘
```

## Relationships

1. **USERS → ACCOUNTS** (1:N)
   - One user can have multiple accounts
   - Each account belongs to one user

2. **ACCOUNTS → TRANSACTIONS** (1:N)
   - One account can have multiple transactions (as sender or receiver)
   - Each transaction involves one or two accounts

3. **USERS → DEPOSIT_REQUESTS** (1:N)
   - One user can create multiple deposit requests
   - Each deposit request belongs to one user

4. **ACCOUNTS → DEPOSIT_REQUESTS** (1:N)
   - One account can have multiple deposit requests
   - Each deposit request is for one account

5. **USERS → DEPOSIT_REQUESTS (processed_by)** (1:N)
   - One admin can process multiple deposit requests
   - Each processed request is handled by one admin

6. **USERS → AUDIT_LOGS** (1:N)
   - One user can have multiple audit log entries
   - Each log entry is associated with one user

## Key Constraints

- **Users**: username and email must be unique
- **Accounts**: account_number must be unique, balance >= 0
- **Transactions**: amount > 0
- **Deposit_Requests**: amount > 0, status in ('PENDING', 'APPROVED', 'REJECTED')

## Indexes

- username, email (USERS)
- account_number, user_id (ACCOUNTS)
- from_account_id, to_account_id, transaction_date, status (TRANSACTIONS)
- status, user_id, request_date (DEPOSIT_REQUESTS)
- user_id, created_at, action (AUDIT_LOGS)
