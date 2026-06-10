CREATE TABLE reviews (
                         id BIGSERIAL PRIMARY KEY,
                         project_id BIGINT NOT NULL,
                         reviewer_id BIGINT NOT NULL,
                         rating INT NOT NULL,
                         comment TEXT,
                         created_at TIMESTAMP NOT NULL,
                         CONSTRAINT fk_review_project FOREIGN KEY (project_id) REFERENCES projects(id),
                         CONSTRAINT fk_review_reviewer FOREIGN KEY (reviewer_id) REFERENCES users(id)
);