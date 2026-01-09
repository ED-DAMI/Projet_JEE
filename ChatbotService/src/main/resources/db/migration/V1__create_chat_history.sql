CREATE TABLE IF NOT EXISTS chat_history (
                              id VARCHAR(36) PRIMARY KEY,
                              conversation_id VARCHAR(36) NOT NULL,
                              content TEXT,
                              metadata JSON,
                              created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);