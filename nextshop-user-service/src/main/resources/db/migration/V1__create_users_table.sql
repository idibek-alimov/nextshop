CREATE TABLE IF NOT EXISTS users (
                                     id BIGSERIAL PRIMARY KEY,
                                     username VARCHAR(50) UNIQUE,
                                     email VARCHAR(100) UNIQUE,
                                     password_hash VARCHAR(255),
                                     first_name VARCHAR(50),
                                     last_name VARCHAR(50),
                                     phone_number VARCHAR(20) UNIQUE NOT NULL,
                                     role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
                                     status VARCHAR(20) NOT NULL DEFAULT 'PENDING_VERIFICATION',
                                     email_verified BOOLEAN NOT NULL DEFAULT FALSE,
                                     phone_verified BOOLEAN NOT NULL DEFAULT FALSE,
                                     failed_login_attempts INTEGER NOT NULL DEFAULT 0,
                                     account_locked_until TIMESTAMP,
                                     last_login_at TIMESTAMP,
                                     created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     created_by VARCHAR(50),
                                     updated_by VARCHAR(50)
);

-- Create indexes
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_phone ON users(phone_number);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_status ON users(status);

-- Create trigger for updated_at
CREATE OR REPLACE FUNCTION update_updated_at_column()
    RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Insert default admin user (password: admin123)
-- Admin needs a phone number now, using a dummy one
INSERT INTO users (username, email, password_hash, first_name, last_name, phone_number, role, status, email_verified, phone_verified)
VALUES ('admin', 'admin@nextshop.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
        'Admin', 'User', '+1234567890', 'ADMIN', 'ACTIVE', true, true);