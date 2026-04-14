## ADDED Requirements

### Requirement: Chat completion endpoint

The system SHALL provide an HTTP endpoint that accepts a user message and returns an assistant reply for the local-life customer support scenario.

#### Scenario: Reply when model configured

- **WHEN** client sends a message and OpenAI credentials are configured
- **THEN** the system returns a generated reply that may use retrieved knowledge context

#### Scenario: Graceful behavior when OpenAI not configured

- **WHEN** OpenAI credentials are not configured
- **THEN** the system returns a clear error or fallback message without leaking secrets

### Requirement: Knowledge retrieval from PostgreSQL

The system SHALL store retrievable knowledge chunks in PostgreSQL with pgvector-compatible embeddings for similarity search.

#### Scenario: Retrieval augments answer

- **WHEN** relevant knowledge chunks exist with embeddings and a user asks a matching question
- **THEN** the system SHALL prefer content from retrieved chunks when constructing the prompt to the language model
