CREATE TABLE IF NOT EXISTS ledger_entry (
                                            transaction_id VARCHAR(50) PRIMARY KEY,
    amount NUMERIC(19,2) NOT NULL,
    currency VARCHAR(3) NOT NULL
    );
CREATE TABLE IF NOT EXISTS recon_result (
                                            event_id VARCHAR(50) PRIMARY KEY,
    transaction_id VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL
    );