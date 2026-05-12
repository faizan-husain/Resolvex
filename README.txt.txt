GLOBALX INCIDENT MANAGEMENT SYSTEM

Tech Stack
------------
Backend: Java Spring Boot
Frontend: HTML CSS JavaScript Bootstrap
Database: MySQL

Setup Steps
------------

1. Create database in MySQL

CREATE DATABASE ims_db;

2. use database/db script (where all the db code)

Run ims_db.sql file in your system

3. Update application.properties

spring.datasource.username=your_username
spring.datasource.password=your_password

4. Run backend

Run GlobalxImsApplication.java

5. Open frontend

Open login.html in browser


Test Users
-----------

CREATE FIRST USER AS AN ADMIN VIA (POSTMAN) 
Admin
email: admin@ims.com
password: test123

then create another users via ADMIN Portal -> USER MANAGEMENT


Modules Implemented
--------------------
✔ Login - Logout
✔ Incident Reporting
✔ Incident Assignment
✔ Investigation
✔ Risk Assessment
✔ CAPA Management
✔ SLA Tracking
✔ Audit Logs
✔ MIS Reports
✔ Role Based Access

New Modules Implemented
--------------------
✔ Dashboard role-based
✔ User Management (ADMIN)
✔ Departments (ADMIN)