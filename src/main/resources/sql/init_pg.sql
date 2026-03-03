
CREATE TABLE IF NOT EXISTS welfare_package (
    id SERIAL PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    description VARCHAR(255) DEFAULT NULL,
    total_stock INT NOT NULL DEFAULT 0,
    start_time TIMESTAMP DEFAULT NULL,
    end_time TIMESTAMP DEFAULT NULL
);

CREATE TABLE IF NOT EXISTS welfare_order (
    order_id VARCHAR(64) PRIMARY KEY,
    user_id BIGINT NOT NULL,
    package_id BIGINT NOT NULL,
    address VARCHAR(255) DEFAULT NULL,
    create_time TIMESTAMP DEFAULT NULL,
    status INT DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_user_pkg ON welfare_order (user_id, package_id);

CREATE TABLE IF NOT EXISTS welfare_order_error (
    id SERIAL PRIMARY KEY,
    order_id VARCHAR(64),
    user_id BIGINT,
    package_id BIGINT,
    address VARCHAR(255),
    error_msg VARCHAR(255),
    payload TEXT,
    create_time TIMESTAMP
);

-- Insert data
INSERT INTO welfare_package (id, title, description, total_stock, start_time, end_time) 
VALUES (1001, '新手福利大礼包', '包含代金券和实物奖品', 100, NOW(), NOW() + INTERVAL '7 days')
ON CONFLICT (id) DO NOTHING;
