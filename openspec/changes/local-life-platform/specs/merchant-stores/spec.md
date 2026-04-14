## ADDED Requirements

### Requirement: Public store listing

The system SHALL expose a paginated or bounded list of merchant stores visible to unauthenticated clients.

#### Scenario: List stores

- **WHEN** client requests the store list without authentication
- **THEN** the system returns available store summaries including identifier and display fields

### Requirement: Public store detail

The system SHALL expose detailed information for a single store by identifier.

#### Scenario: Get existing store

- **WHEN** client requests detail for an existing store id
- **THEN** the system returns the store details

#### Scenario: Unknown store not found

- **WHEN** client requests detail for a non-existent store id
- **THEN** the system responds with not found

### Requirement: Merchant may create a store

The system SHALL allow a user with merchant role to create a store record associated with that user.

#### Scenario: Merchant creates store

- **WHEN** an authenticated merchant submits valid store data
- **THEN** the system persists the store and returns its identifier

#### Scenario: Non-merchant cannot create store

- **WHEN** a user without merchant role attempts to create a store
- **THEN** the system rejects the request with a forbidden error
