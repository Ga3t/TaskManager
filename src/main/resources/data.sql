INSERT INTO users (username, email, password, role)
VALUES ('testuser', 'test@example.com', 'password123', 'USER')
    ON CONFLICT (username) DO NOTHING;