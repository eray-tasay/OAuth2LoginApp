CREATE TABLE IF NOT EXISTS users (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(100),
    nickname VARCHAR(100),
    password VARCHAR(250),
    provider VARCHAR(25),
    UNIQUE (username, provider)
);
