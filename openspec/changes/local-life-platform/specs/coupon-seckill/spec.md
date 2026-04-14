## ADDED Requirements

### Requirement: Coupon templates are discoverable

The system SHALL expose coupon or coupon-template definitions that represent seckill offers with stock and time window.

#### Scenario: List templates

- **WHEN** client requests available coupon templates
- **THEN** the system returns a list including stock-related fields suitable for display

### Requirement: Seckill claim uses Redis atomicity

The system SHALL decrement seckill stock atomically in Redis before or while recording a successful claim in MySQL.

#### Scenario: Successful claim

- **WHEN** an authenticated user claims a coupon while Redis stock is greater than zero and the activity is within its valid time window
- **THEN** the system records a user coupon and reduces available stock consistently

#### Scenario: Out of stock

- **WHEN** user attempts to claim when no stock remains in Redis
- **THEN** the system rejects the claim without creating duplicate records

#### Scenario: Duplicate claim prevented

- **WHEN** the same user attempts to claim the same template again when the business rules disallow duplicates
- **THEN** the system rejects the second claim
