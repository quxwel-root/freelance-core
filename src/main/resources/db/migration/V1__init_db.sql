-- 1. Таблиця користувачів
CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       email VARCHAR(50) NOT NULL UNIQUE,
                       password VARCHAR(100) NOT NULL,
                       username VARCHAR(50) NOT NULL,
                       role VARCHAR(20) NOT NULL,
                       account_type VARCHAR(20) NOT NULL,
                       created_at TIMESTAMP NOT NULL
);
CREATE TABLE projects (
                          id BIGSERIAL PRIMARY KEY,
                          title VARCHAR(255) NOT NULL,
                          description TEXT NOT NULL,
                          budget DECIMAL(10, 2) NOT NULL,
                          client_id BIGINT NOT NULL,
                          created_at TIMESTAMP NOT NULL,
                          CONSTRAINT fk_client FOREIGN KEY (client_id) REFERENCES users(id)
);
CREATE TABLE bids (
                      id BIGSERIAL PRIMARY KEY,
                      project_id BIGINT NOT NULL,
                      freelancer_id BIGINT NOT NULL,
                      amount DECIMAL(10, 2) NOT NULL,
                      cover_letter TEXT NOT NULL,
                      created_at TIMESTAMP NOT NULL,
                      CONSTRAINT fk_project FOREIGN KEY (project_id) REFERENCES projects(id),
                      CONSTRAINT fk_freelancer FOREIGN KEY (freelancer_id) REFERENCES users(id)
);