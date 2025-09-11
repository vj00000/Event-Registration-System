-- Sample data for H2 database (development mode)
-- This will be executed after Hibernate creates the schema

-- Insert admin user (password: admin123)
INSERT INTO users (username, email, password, first_name, last_name, enabled, created_at, updated_at) 
VALUES ('admin', 'admin@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVMFvK', 'Admin', 'User', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert regular user (password: admin123)
INSERT INTO users (username, email, password, first_name, last_name, enabled, created_at, updated_at) 
VALUES ('john_doe', 'john@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVMFvK', 'John', 'Doe', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert user authorities
INSERT INTO authorities (user_id, authority) VALUES (1, 'ROLE_ADMIN');
INSERT INTO authorities (user_id, authority) VALUES (1, 'ROLE_USER');
INSERT INTO authorities (user_id, authority) VALUES (2, 'ROLE_USER');

-- Insert sample events
INSERT INTO events (name, description, event_date, location, max_capacity, current_registrations, registration_fee, created_by, created_at, updated_at, is_active)
VALUES ('Spring Boot Workshop', 'Learn the fundamentals of Spring Boot development', '2024-12-15 10:00:00', 'Tech Center, Room 101', 50, 0, 25.00, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true);

INSERT INTO events (name, description, event_date, location, max_capacity, current_registrations, registration_fee, created_by, created_at, updated_at, is_active)
VALUES ('Java Microservices Conference', 'Explore microservices architecture with Java', '2024-12-20 09:00:00', 'Convention Center, Hall A', 200, 0, 75.00, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true);

INSERT INTO events (name, description, event_date, location, max_capacity, current_registrations, registration_fee, created_by, created_at, updated_at, is_active)
VALUES ('React Frontend Bootcamp', 'Master React for modern web development', '2024-12-25 14:00:00', 'Innovation Hub, Lab 2', 30, 0, 50.00, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true);