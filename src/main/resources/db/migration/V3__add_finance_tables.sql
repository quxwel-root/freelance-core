
CREATE TABLE wallets (
                         id BIGSERIAL PRIMARY KEY,
                         user_id BIGINT NOT NULL UNIQUE,
                         balance DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
                         hold_balance DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
                         CONSTRAINT fk_wallet_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE transactions (
                              id BIGSERIAL PRIMARY KEY,
                              wallet_id BIGINT NOT NULL,
                              amount DECIMAL(12, 2) NOT NULL,
                              type VARCHAR(20) NOT NULL,
                              created_at TIMESTAMP NOT NULL,
                              CONSTRAINT fk_transaction_wallet FOREIGN KEY (wallet_id) REFERENCES wallets(id)
);

CREATE INDEX idx_wallets_user_id ON wallets(user_id);