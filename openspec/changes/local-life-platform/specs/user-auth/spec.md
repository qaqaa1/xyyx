## ADDED Requirements

### Requirement: User registration with email and password

The system SHALL allow a new user to register with a unique email and a password. The password SHALL be stored using a one-way cryptographic hash.

#### Scenario: Successful registration

- **WHEN** client sends valid email and password to the registration endpoint
- **THEN** the system creates a user account and returns success without exposing the password hash

#### Scenario: Duplicate email rejected

- **WHEN** client sends an email that already exists
- **THEN** the system rejects the request with a client error and does not create a duplicate account

### Requirement: User login issues JWT

The system SHALL authenticate a user by email and password and SHALL return a signed JWT for subsequent API access.

#### Scenario: Successful login

- **WHEN** client sends correct email and password
- **THEN** the system returns a JWT that identifies the user and their role

#### Scenario: Invalid credentials rejected

- **WHEN** client sends incorrect email or password
- **THEN** the system rejects the request with an authentication error

### Requirement: Protected API access

The system SHALL require a valid JWT for endpoints marked as protected except for explicitly public routes (e.g. health, auth register/login, public store listing).

#### Scenario: Request with valid token allowed

- **WHEN** client calls a protected endpoint with a valid Bearer token
- **THEN** the system processes the request in the context of the authenticated user

#### Scenario: Request without token rejected

- **WHEN** client calls a protected endpoint without a Bearer token
- **THEN** the system responds with an authentication error
