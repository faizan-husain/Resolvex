CREATE DATABASE ims_db;
use ims_db;

-- 1)roles table
create table roles (
    role_id int primary key auto_increment,
    role_name varchar(50) not null
);

insert into roles(role_name)values("REPORTER");
insert into roles(role_name)values("COMPLIANCE");
insert into roles(role_name)values("ADMIN");
insert into roles(role_name)values("INVESTIGATOR");
insert into roles(role_name)values("RISK MANAGER");
insert into roles(role_name)values("AUDITOR");

select * from roles;

-- 2)departments table
create table departments(
	department_id int primary key auto_increment,
    department_name varchar(50) not null
);

INSERT INTO departments (department_name) VALUES
('IT'),
('Operations'),
('Compliance'),
('Finance'),
('Legal');

select * from departments;


-- 3)users table (FK to role_id, department_id)
create table users(
	user_id int primary key auto_increment,
    name varchar(100),
    email varchar(100) unique,
    role_id int,
    department_id int,
    status varchar(30),
    foreign key(role_id) references roles(role_id),
    foreign key(department_id) references departments(department_id)
);

ALTER TABLE users
ADD COLUMN password varchar(255);

update users set status = "ACTIVE" where user_id = 16;





select * from users;






-- 4)incident_master table
create table incident_master(
	incident_id int primary key auto_increment,
    title varchar(200),
    description text,
    incident_datetime datetime,
    reported_datetime datetime,
    source varchar(50),
    category varchar(50),
    department_id int,
    location varchar(100),
    severity_initial varchar(30),
    reported_by int,
    status varchar(30),
    created_at timestamp default current_timestamp,
    foreign key(department_id) references departments(department_id),
    foreign key(reported_by) references users(user_id)
    );
    
select * from incident_master;

update incident_master set status = 'INVESTIGATED' where incident_id = 7;







-- 5)incident_risk_assessment
CREATE TABLE incident_risk_assessment (
    assessment_id INT PRIMARY KEY AUTO_INCREMENT,
    incident_id INT,
    impact_level VARCHAR(30),
    likelihood_level VARCHAR(30),
    risk_score INT,
    risk_rating VARCHAR(30),
    regulatory_impact VARCHAR(30),
    financial_impact DECIMAL(15,2),
    reputational_impact VARCHAR(30),
    assessed_by INT,
    assessed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (incident_id) REFERENCES incident_master(incident_id),
    FOREIGN KEY (assessed_by) REFERENCES users(user_id)
);
select * from incident_risk_assessment;





    
    
-- 6)incident_investigation table
create table incident_investigation(
	investigation_id int primary key auto_increment,
	incident_id int,
	assigned_to int,
	start_date date,
	end_date date,
	root_couse_category varchar(50),
	root_couse_description text,
	interim_controls text,
	status varchar(30),
	foreign key(incident_id) references incident_master(incident_id),
	foreign key(assigned_to) references users(user_id)
);

select * from incident_investigation;
    
    
-- 7)incident_capa table    
create table incident_capa(
	capa_id int primary key auto_increment,
    incident_id int,
    action_type varchar(50),
    action_description text,
    owner_id int,
    target_date date,
    actual_date date,
    status varchar(30),
    foreign key(incident_id) references incident_master(incident_id),
    foreign key(owner_id) references users(user_id)
);

select * from incident_capa;






-- 8)incident_sla table
create table incident_sla(
	sla_id int primary key auto_increment,
    incident_id int,
    sla_start date,
    sla_end date,
    breached_flag varchar(20),
    escalation_level varchar(30),
    foreign key(incident_id) references incident_master(incident_id)
);

select * from incident_sla;

update incident_sla set breached_flag = 'YES' , escalation_level = 'L1' where sla_id = 3;





-- 9)incident_closure table
create table incident_closure(
	closure_id int primary key auto_increment,
    incident_id int,
    closure_summary text,
    closure_date date,
    approved_by int,
    effectiveness_review_flag varchar(20),
    foreign key(incident_id) references incident_master(incident_id),
    foreign key(approved_by) references users(user_id)
);

select * from incident_closure;

-- 10)incident_audit_log table
create table incident_audit_log(
	log_id int primary key auto_increment,
    incident_id int,
    action varchar(200),
    performed_by int,
    performed_at timestamp default current_timestamp,
    remarks text,
    foreign key(incident_id) references incident_master(incident_id),
    foreign key(performed_by) references users(user_id)
);

select * from incident_audit_log;




-- must be 10 tables
show tables;



