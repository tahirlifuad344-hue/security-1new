CREATE TABLE IF NOT EXISTS guards (
    id BIGINT NOT NULL AUTO_INCREMENT,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    father_name VARCHAR(100) NOT NULL,
    birth_date DATE NOT NULL,
    education_level VARCHAR(10) NOT NULL,
    acceptance_date DATE NOT NULL,
    supervisor_eligible BOOLEAN NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS posts (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    required_count INT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_posts_name (name)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS duty_assignments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    duty_date DATE NOT NULL,
    role VARCHAR(20) NOT NULL,
    guard_id BIGINT NOT NULL,
    post_id BIGINT NULL,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_duty_assignments_guard FOREIGN KEY (guard_id) REFERENCES guards (id),
    CONSTRAINT fk_duty_assignments_post FOREIGN KEY (post_id) REFERENCES posts (id),
    UNIQUE KEY uk_guard_date (guard_id, duty_date)
) ENGINE=InnoDB;
