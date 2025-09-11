-- H2 compatible sample data for development and testing

-- Insert sample users (passwords are BCrypt encoded for 'admin123')
INSERT INTO users (username, email, password, first_name, last_name, enabled, created_at, updated_at) 
VALUES 
  ('admin', 'admin@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVMFvK', 'Admin', 'User', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO users (username, email, password, first_name, last_name, enabled, created_at, updated_at) 
VALUES 
  ('john_doe', 'john@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVMFvK', 'John', 'Doe', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO users (username, email, password, first_name, last_name, enabled, created_at, updated_at) 
VALUES 
  ('jane_smith', 'jane@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVMFvK', 'Jane', 'Smith', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert user authorities
INSERT INTO authorities (user_id, authority) 
VALUES 
  ((SELECT id FROM users WHERE username = 'admin'), 'ROLE_ADMIN');

INSERT INTO authorities (user_id, authority) 
VALUES 
  ((SELECT id FROM users WHERE username = 'admin'), 'ROLE_USER');

INSERT INTO authorities (user_id, authority) 
VALUES 
  ((SELECT id FROM users WHERE username = 'john_doe'), 'ROLE_USER');

INSERT INTO authorities (user_id, authority) 
VALUES 
  ((SELECT id FROM users WHERE username = 'jane_smith'), 'ROLE_USER');

-- Insert sample events
INSERT INTO events (name, description, event_date, location, max_capacity, current_registrations, registration_fee, created_by, created_at, updated_at, is_active)
VALUES 
  ('Spring Boot Workshop', 'Learn the fundamentals of Spring Boot development', '2024-12-15 10:00:00', 'Tech Center, Room 101', 50, 0, 25.00, (SELECT id FROM users WHERE username = 'admin'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true);

INSERT INTO events (name, description, event_date, location, max_capacity, current_registrations, registration_fee, created_by, created_at, updated_at, is_active)
VALUES 
  ('Java Microservices Conference', 'Explore microservices architecture with Java', '2024-12-20 09:00:00', 'Convention Center, Hall A', 200, 0, 75.00, (SELECT id FROM users WHERE username = 'admin'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true);

INSERT INTO events (name, description, event_date, location, max_capacity, current_registrations, registration_fee, created_by, created_at, updated_at, is_active)
VALUES 
  ('React Frontend Bootcamp', 'Master React for modern web development', '2024-12-25 14:00:00', 'Innovation Hub, Lab 2', 30, 0, 50.00, (SELECT id FROM users WHERE username = 'john_doe'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true);

INSERT INTO events (name, description, event_date, location, max_capacity, current_registrations, registration_fee, created_by, created_at, updated_at, is_active)
VALUES 
  ('Database Design Fundamentals', 'Learn database design principles and best practices', '2025-01-10 13:00:00', 'University Campus, Room 205', 40, 0, 30.00, (SELECT id FROM users WHERE username = 'jane_smith'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true);

INSERT INTO events (name, description, event_date, location, max_capacity, current_registrations, registration_fee, created_by, created_at, updated_at, is_active)
VALUES 
  ('DevOps with Docker & Kubernetes', 'Container orchestration and deployment strategies', '2025-01-15 11:00:00', 'Cloud Center, Auditorium', 75, 0, 100.00, (SELECT id FROM users WHERE username = 'admin'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true);
