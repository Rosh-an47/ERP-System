DROP DATABASE IF EXISTS university_auth;
DROP DATABASE IF EXISTS university_erp;

CREATE DATABASE university_auth;
CREATE DATABASE university_erp;

USE university_auth;

CREATE TABLE users_auth (
    user_id VARCHAR(10) PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    role ENUM('STUDENT', 'INSTRUCTOR', 'ADMIN') NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    failed_attempts INT DEFAULT 0,
    last_login TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(10)
);

CREATE TABLE password_history (
    history_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(10) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    changed_by VARCHAR(10),
    FOREIGN KEY (user_id) REFERENCES users_auth(user_id) ON DELETE CASCADE
);

USE university_erp;

CREATE TABLE students (
    user_id VARCHAR(10) PRIMARY KEY,
    roll_no VARCHAR(20) UNIQUE NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    program VARCHAR(50) NOT NULL,
    year INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE instructors (
    user_id VARCHAR(10) PRIMARY KEY,
    employee_id VARCHAR(20) UNIQUE NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE courses (
    code VARCHAR(10) PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    credits INT NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sections (
    section_id VARCHAR(10) PRIMARY KEY,
    course_code VARCHAR(10) NOT NULL,
    instructor_id VARCHAR(10) NOT NULL,
    day_time VARCHAR(50) NOT NULL,
    room VARCHAR(20) NOT NULL,
    capacity INT NOT NULL,
    current_enrollment INT DEFAULT 0,
    semester VARCHAR(20) NOT NULL,
    year INT NOT NULL,
    registration_deadline DATE NOT NULL,
    drop_deadline DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (course_code) REFERENCES courses(code),
    FOREIGN KEY (instructor_id) REFERENCES instructors(user_id)
);

CREATE TABLE enrollments (
    enrollment_id VARCHAR(10) PRIMARY KEY,
    student_id VARCHAR(10) NOT NULL,
    section_id VARCHAR(10) NOT NULL,
    enrollment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('REGISTERED', 'DROPPED', 'COMPLETED') DEFAULT 'REGISTERED',
    FOREIGN KEY (student_id) REFERENCES students(user_id),
    FOREIGN KEY (section_id) REFERENCES sections(section_id),
    UNIQUE KEY unique_enrollment (student_id, section_id)
);

CREATE TABLE grade_components (
    component_id VARCHAR(10) PRIMARY KEY,
    section_id VARCHAR(10) NOT NULL,
    name VARCHAR(50) NOT NULL,
    weight DECIMAL(5,2) NOT NULL,
    full_marks DECIMAL(5,2) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (section_id) REFERENCES sections(section_id) ON DELETE CASCADE,
    UNIQUE KEY unique_component (section_id, name)
);

CREATE TABLE grades (
    grade_id VARCHAR(10) PRIMARY KEY,
    enrollment_id VARCHAR(10) NOT NULL,
    component_id VARCHAR(10) NOT NULL,
    score DECIMAL(5,2) NOT NULL,
    entered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id) ON DELETE CASCADE,
    FOREIGN KEY (component_id) REFERENCES grade_components(component_id) ON DELETE CASCADE,
    UNIQUE KEY unique_grade (enrollment_id, component_id)
);

CREATE TABLE settings (
    setting_key VARCHAR(50) PRIMARY KEY,
    setting_value VARCHAR(100) NOT NULL,
    description TEXT,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

USE university_auth;

INSERT INTO users_auth (user_id, username, role, password_hash, status) VALUES
('U001', 'admin', 'ADMIN', '$2a$10$jfRF8f9/U9iiILzBj3zvoORC3Js8XJste5tMo9NEEzqzI/COoZWeS', 'ACTIVE'),
('U002', 'instructor', 'INSTRUCTOR', '$2a$10$J0vRnJhkm5wdzzxG9OYEFuEjwWRD5afGlObW0cr.EaeQVu/cjOpS.', 'ACTIVE'),
('U003', 'student', 'STUDENT', '$2a$10$JytpvR6CvqHAyCNuzqjlJu8uR1i/cAO8cNgAvOM/aRGa1bU7JrELe', 'ACTIVE'),
('P101', 'sambuddho', 'INSTRUCTOR', '$2a$10$C.2TngrL/Bv8LfgkryG0pelK8pFpa.ywLKsZHnEBVnNNJvn2.HFLO', 'ACTIVE'),
('P102', 'pankaj', 'INSTRUCTOR', '$2a$10$C.2TngrL/Bv8LfgkryG0pelK8pFpa.ywLKsZHnEBVnNNJvn2.HFLO', 'ACTIVE'),
('P103', 'vivek', 'INSTRUCTOR', '$2a$10$C.2TngrL/Bv8LfgkryG0pelK8pFpa.ywLKsZHnEBVnNNJvn2.HFLO', 'ACTIVE'),
('P104', 'subhajit', 'INSTRUCTOR', '$2a$10$C.2TngrL/Bv8LfgkryG0pelK8pFpa.ywLKsZHnEBVnNNJvn2.HFLO', 'ACTIVE'),
('P105', 'anoop', 'INSTRUCTOR', '$2a$10$C.2TngrL/Bv8LfgkryG0pelK8pFpa.ywLKsZHnEBVnNNJvn2.HFLO', 'ACTIVE'),
('P106', 'anmol', 'INSTRUCTOR', '$2a$10$C.2TngrL/Bv8LfgkryG0pelK8pFpa.ywLKsZHnEBVnNNJvn2.HFLO', 'ACTIVE'),
('P107', 'prahllad', 'INSTRUCTOR', '$2a$10$C.2TngrL/Bv8LfgkryG0pelK8pFpa.ywLKsZHnEBVnNNJvn2.HFLO', 'ACTIVE'),
('P108', 'sanjit', 'INSTRUCTOR', '$2a$10$C.2TngrL/Bv8LfgkryG0pelK8pFpa.ywLKsZHnEBVnNNJvn2.HFLO', 'ACTIVE'),
('P109', 'sujay', 'INSTRUCTOR', '$2a$10$C.2TngrL/Bv8LfgkryG0pelK8pFpa.ywLKsZHnEBVnNNJvn2.HFLO', 'ACTIVE'),
('P110', 'tammam', 'INSTRUCTOR', '$2a$10$C.2TngrL/Bv8LfgkryG0pelK8pFpa.ywLKsZHnEBVnNNJvn2.HFLO', 'ACTIVE'),
('U004', 'piyush', 'STUDENT', '$2a$10$RUz6.v3tmXTCzLOHPWmjc.4.pP0x.vYBeS3p5JbhzyJicxXdH9fUK', 'ACTIVE'),
('U005', 'punjani', 'STUDENT', '$2a$10$RUz6.v3tmXTCzLOHPWmjc.4.pP0x.vYBeS3p5JbhzyJicxXdH9fUK', 'ACTIVE'),
('U006', 'aishwarya', 'STUDENT', '$2a$10$RUz6.v3tmXTCzLOHPWmjc.4.pP0x.vYBeS3p5JbhzyJicxXdH9fUK', 'ACTIVE'),
('U007', 'lakshya', 'STUDENT', '$2a$10$RUz6.v3tmXTCzLOHPWmjc.4.pP0x.vYBeS3p5JbhzyJicxXdH9fUK', 'ACTIVE'),
('U008', 'yash', 'STUDENT', '$2a$10$RUz6.v3tmXTCzLOHPWmjc.4.pP0x.vYBeS3p5JbhzyJicxXdH9fUK', 'ACTIVE'),
('U009', 'arnav', 'STUDENT', '$2a$10$RUz6.v3tmXTCzLOHPWmjc.4.pP0x.vYBeS3p5JbhzyJicxXdH9fUK', 'ACTIVE');

USE university_erp;

INSERT INTO instructors (user_id, employee_id, full_name, department) VALUES
('P101', 'EMP001', 'Sambuddho Chakraverty', 'Computer Science'),
('P102', 'EMP002', 'Pankaj Jalote', 'Computer Science'),
('P103', 'EMP003', 'Vivek Kumar', 'Computer Science'),
('P104', 'EMP004', 'Subhajit Ghosechoudhary', 'Mathematics'),
('P105', 'EMP005', 'Anoop Ratn', 'HCD'),
('P106', 'EMP006', 'Anmol Shrivastava', 'HCD'),
('P107', 'EMP007', 'Prahllad Deb', 'Mathematics'),
('P108', 'EMP008', 'Sanjit Kaul', 'Mathematics'),
('P109', 'EMP009', 'Sujay Deb', 'ECE'),
('P110', 'EMP010', 'Tammam Tillo', 'ECE');

INSERT INTO students (user_id, roll_no, full_name, program, year) VALUES
('U004', '2024414', 'Piyush Kumar Sah', 'CSAM', 2),
('U005', '2024545', 'Punjani RezaAbbas', 'CSAI', 2),
('U006', '2024050', 'Aishwarya Soni', 'CSD', 2),
('U007', '2024120', 'Lakshya', 'CSD', 2),
('U008', '2024490', 'Yash Dev', 'ECE', 2),
('U009', '2024499', 'Arnav Gupta', 'CSD', 2);

INSERT INTO courses (code, title, credits, description) VALUES
('CSE101', 'Introduction to Programming', 4, 'Fundamentals of programming and problem solving using Python and basic algorithms'),
('MTH101', 'Mathematics I - Linear Algebra', 4, 'Vector spaces, linear transformations, matrices, eigenvalues and eigenvectors'),
('DES101', 'Design Drawing & Visualization', 4, 'Fundamental principles of design, drawing techniques and visual communication'),
('COM101', 'Communication Skills', 2, 'Developing effective verbal and written communication skills for academic and professional contexts'),
('ENV101', 'Environmental Sciences', 2, 'Introduction to environmental systems, sustainability and ecological principles'),
('CSE201', 'Advanced Programming', 4, 'Object-oriented programming, design patterns and software development methodologies'),
('CSE203', 'Data Structures and Algorithms', 4, 'Analysis and design of fundamental data structures and algorithm complexity'),
('MTH201', 'Mathematics II - Probability & Statistics', 4, 'Probability theory, statistical inference, hypothesis testing and data analysis'),
('DES201', 'Design Process and Perspectives', 4, 'Design thinking methodologies, user-centered design and creative problem solving'),
('COM201', 'Technical Communication', 2, 'Professional technical writing, documentation and presentation skills'),
('CSE301', 'Operating Systems', 4, 'Process management, memory management, file systems and OS architecture'),
('CSE303', 'Computer Organization', 4, 'Digital logic, processor design, memory hierarchy and computer architecture'),
('DES301', 'Visual Design & Communication', 4, 'Advanced visual design principles, typography and digital media communication'),
('MTH301', 'Mathematics III - Multivariate Calculus', 4, 'Calculus of functions of several variables, partial derivatives and multiple integrals'),
('HCI301', 'Introduction to HCI', 4, 'Human-computer interaction principles, usability testing and user interface design'),
('CSE401', 'Algorithm Design and Analysis', 4, 'Advanced algorithm design techniques, complexity analysis and optimization methods'),
('CSE403', 'Database Management Systems', 4, 'Relational database design, SQL, normalization and transaction processing'),
('DES401', 'Prototyping Interactive Systems', 4, 'Rapid prototyping techniques for interactive systems and user experience design'),
('ECE401', 'Digital Circuits', 4, 'Boolean algebra, combinational and sequential logic design, digital system design'),
('MTH401', 'Discrete Mathematics', 4, 'Set theory, graph theory, combinatorics and mathematical logic'),
('CSE501', 'Computer Networks', 4, 'Network architectures, protocols, routing algorithms and network security'),
('CSE503', 'Organization Perspectives Systems', 4, 'System design perspectives, organizational context and enterprise architecture'),
('DES501', 'Design of Interactive Systems', 4, 'Advanced interactive system design, evaluation methods and user experience research'),
('MTH501', 'Mathematics IV - ODE/PDE', 4, 'Ordinary and partial differential equations, boundary value problems and applications'),
('CSE505', 'Research Methods in Social Science and Design', 4, 'Research methodologies, experimental design and data analysis for social sciences');

INSERT INTO sections (section_id, course_code, instructor_id, day_time, room, capacity, current_enrollment, semester, year, registration_deadline, drop_deadline) VALUES
('SEC1001', 'CSE101', 'P102', 'Mon-Wed 10:00-11:30', 'C101', 150, 0, 'Semester 1', 2024, '2024-08-30', '2024-11-15'),
('SEC1002', 'MTH101', 'P104', 'Tue-Thu 09:00-10:30', 'C102', 120, 0, 'Semester 1', 2024, '2024-08-30', '2024-11-15'),
('SEC1003', 'DES101', 'P105', 'Mon-Wed 14:00-15:30', 'C201', 100, 0, 'Semester 1', 2024, '2024-08-30', '2024-11-15'),
('SEC1004', 'COM101', 'P106', 'Fri 10:00-12:00', 'C11', 200, 0, 'Semester 1', 2024, '2024-08-30', '2024-11-15'),
('SEC1005', 'ENV101', 'P103', 'Thu 13:00-15:00', 'C01', 180, 0, 'Semester 1', 2024, '2024-08-30', '2024-11-15'),
('SEC2001', 'CSE201', 'P101', 'Mon-Wed 11:00-12:30', 'C21', 160, 0, 'Semester 2', 2024, '2024-01-30', '2024-04-15'),
('SEC2002', 'CSE203', 'P103', 'Tue-Thu 10:00-11:30', 'A-006', 140, 0, 'Semester 2', 2024, '2024-01-30', '2024-04-15'),
('SEC2003', 'MTH201', 'P107', 'Mon-Wed 09:00-10:30', 'A-007', 130, 0, 'Semester 2', 2024, '2024-01-30', '2024-04-15'),
('SEC2004', 'DES201', 'P106', 'Tue-Thu 14:00-15:30', 'C211', 110, 0, 'Semester 2', 2024, '2024-01-30', '2024-04-15'),
('SEC2005', 'TCOM201', 'P105', 'Fri 09:00-11:00', 'C212', 170, 0, 'Semester 2', 2024, '2024-01-30', '2024-04-15'),
('SEC3001', 'CSE301', 'P102', 'Mon-Wed 13:00-14:30', 'C210', 150, 0, 'Semester 3', 2024, '2024-08-30', '2024-11-15'),
('SEC3002', 'CSE303', 'P109', 'Tue-Thu 11:00-12:30', 'C101', 120, 0, 'Semester 3', 2024, '2024-08-30', '2024-11-15'),
('SEC3003', 'DES301', 'P106', 'Mon-Wed 15:00-16:30', 'C102', 100, 0, 'Semester 3', 2024, '2024-08-30', '2024-11-15'),
('SEC3004', 'MTH301', 'P108', 'Tue-Thu 13:00-14:30', 'C201', 140, 0, 'Semester 3', 2024, '2024-08-30', '2024-11-15'),
('SEC3005', 'HCI301', 'P105', 'Fri 13:00-15:00', 'C11', 160, 0, 'Semester 3', 2024, '2024-08-30', '2024-11-15'),
('SEC4001', 'CSE401', 'P101', 'Mon-Wed 10:00-11:30', 'C01', 130, 0, 'Semester 4', 2024, '2024-01-30', '2024-04-15'),
('SEC4002', 'CSE403', 'P103', 'Tue-Thu 09:00-10:30', 'C21', 150, 0, 'Semester 4', 2024, '2024-01-30', '2024-04-15'),
('SEC4003', 'DES401', 'P106', 'Mon-Wed 14:00-15:30', 'A-006', 120, 0, 'Semester 4', 2024, '2024-01-30', '2024-04-15'),
('SEC4004', 'ECE401', 'P110', 'Tue-Thu 15:00-16:30', 'A-007', 140, 0, 'Semester 4', 2024, '2024-01-30', '2024-04-15'),
('SEC4005', 'MTH401', 'P104', 'Fri 10:00-12:00', 'C211', 160, 0, 'Semester 4', 2024, '2024-01-30', '2024-04-15'),
('SEC5001', 'CSE501', 'P109', 'Mon-Wed 11:00-12:30', 'C212', 150, 0, 'Semester 5', 2024, '2024-08-30', '2024-11-15'),
('SEC5002', 'CSE503', 'P102', 'Tue-Thu 10:00-11:30', 'C210', 130, 0, 'Semester 5', 2024, '2024-08-30', '2024-11-15'),
('SEC5003', 'DES501', 'P105', 'Mon-Wed 13:00-14:30', 'C101', 120, 0, 'Semester 5', 2024, '2024-08-30', '2024-11-15'),
('SEC5004', 'MTH501', 'P107', 'Tue-Thu 14:00-15:30', 'C102', 140, 0, 'Semester 5', 2024, '2024-08-30', '2024-11-15'),
('SEC5005', 'CSE505', 'P101', 'Fri 14:00-16:00', 'C201', 110, 0, 'Semester 5', 2024, '2024-08-30', '2024-11-15');

INSERT INTO enrollments (enrollment_id, student_id, section_id) VALUES
('ENR1001', 'U004', 'SEC2001'),
('ENR1002', 'U004', 'SEC2002'),
('ENR1003', 'U004', 'SEC3001'),
('ENR1004', 'U004', 'SEC4001'),

('ENR1005', 'U005', 'SEC2001'),
('ENR1006', 'U005', 'SEC2003'),
('ENR1007', 'U005', 'SEC3004'),

('ENR1008', 'U006', 'SEC2002'),
('ENR1009', 'U006', 'SEC2004'),
('ENR1010', 'U006', 'SEC3003'),
('ENR1011', 'U006', 'SEC4003'),

('ENR1012', 'U007', 'SEC2001'),
('ENR1013', 'U007', 'SEC2005'),
('ENR1014', 'U007', 'SEC3002'),

('ENR1015', 'U008', 'SEC2003'),
('ENR1016', 'U008', 'SEC3002'),
('ENR1017', 'U008', 'SEC4004'),
('ENR1018', 'U008', 'SEC5001'),

('ENR1019', 'U009', 'SEC2004'),
('ENR1020', 'U009', 'SEC3001'),
('ENR1021', 'U009', 'SEC4002');

INSERT INTO settings (setting_key, setting_value, description) VALUES
('maintenance_mode', 'false', 'System maintenance mode - true blocks non-admin operations'),
('current_semester', 'Semester 2', 'Currently active academic semester'),
('academic_year', '2024', 'Current academic year'),
('max_courses_per_student', '6', 'Maximum number of courses a student can enroll in'),
('min_courses_per_student', '2', 'Minimum number of courses a student should enroll in');

UPDATE sections s
SET current_enrollment = (
    SELECT COUNT(*) 
    FROM enrollments e 
    WHERE e.section_id = s.section_id AND e.status = 'REGISTERED'
);