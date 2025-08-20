TRUNCATE TABLE users RESTART IDENTITY CASCADE;

INSERT INTO users (username, nickname, password, provider) VALUES ('user1', 'user1', '{noop}1234', 'LOCAL');
INSERT INTO users (username, nickname, password, provider) VALUES ('user2', 'user2', '{noop}12345', 'LOCAL');
