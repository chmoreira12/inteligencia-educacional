-- Synthetic subset of standard Moodle 4.5 core tables; not a complete Moodle schema.
-- Only the named fields are modeled. No real records, credentials or private schema.
USE moodle_fixture;
CREATE TABLE mdl_course_categories (
    id BIGINT PRIMARY KEY, name VARCHAR(255) NOT NULL, parent BIGINT NOT NULL, visible TINYINT NOT NULL
);
CREATE TABLE mdl_course (
    id BIGINT PRIMARY KEY, category BIGINT NOT NULL, fullname VARCHAR(254) NOT NULL,
    shortname VARCHAR(255) NOT NULL, visible TINYINT NOT NULL, startdate BIGINT NOT NULL,
    enddate BIGINT NOT NULL, INDEX(category)
);
CREATE TABLE mdl_enrol (
    id BIGINT PRIMARY KEY, courseid BIGINT NOT NULL, enrol VARCHAR(20) NOT NULL,
    status BIGINT NOT NULL, password VARCHAR(50), INDEX(courseid)
);
CREATE TABLE mdl_user (
    id BIGINT PRIMARY KEY, deleted TINYINT NOT NULL, suspended TINYINT NOT NULL,
    username VARCHAR(100) NOT NULL, password VARCHAR(255) NOT NULL
);
CREATE TABLE mdl_user_enrolments (
    id BIGINT PRIMARY KEY, status BIGINT NOT NULL, enrolid BIGINT NOT NULL, userid BIGINT NOT NULL,
    timestart BIGINT NOT NULL, timeend BIGINT NOT NULL, timecreated BIGINT NOT NULL,
    UNIQUE KEY (enrolid, userid), INDEX(userid)
);
CREATE TABLE mdl_course_completions (
    id BIGINT PRIMARY KEY, userid BIGINT NOT NULL, course BIGINT NOT NULL,
    timeenrolled BIGINT NOT NULL, timestarted BIGINT NOT NULL, timecompleted BIGINT,
    UNIQUE KEY (userid, course), INDEX(course)
);

INSERT INTO mdl_course_categories VALUES (1,'Categoria Alfa',0,1),(2,'Categoria Beta',0,1);
INSERT INTO mdl_course VALUES
 (2,1,'Curso Alfa','ALFA',1,1704067200,0),
 (3,1,'Curso Beta','BETA',1,1735689600,0),
 (4,2,'Curso Gama','GAMA',1,1767225600,0);
INSERT INTO mdl_enrol VALUES
 (10,2,'manual',0,'SYNTHETIC_NOT_A_SECRET'),
 (11,2,'self',0,NULL),(12,3,'manual',0,NULL),(13,4,'manual',0,NULL);
INSERT INTO mdl_user VALUES
 (101,0,0,'synthetic-101','SYNTHETIC_NOT_A_PASSWORD'),
 (102,0,0,'synthetic-102','SYNTHETIC_NOT_A_PASSWORD'),
 (103,0,0,'synthetic-103','SYNTHETIC_NOT_A_PASSWORD'),
 (104,0,1,'synthetic-104','SYNTHETIC_NOT_A_PASSWORD');
INSERT INTO mdl_user_enrolments VALUES
 (1,0,10,101,1704067200,2147483647,1704067200),
 (2,0,11,101,1704067200,2147483647,1704067200),
 (3,0,10,102,1704067200,2147483647,1704067200),
 (4,0,12,102,1735689600,2147483647,1735689600),
 (5,0,12,103,1735689600,2147483647,1735689600),
 (6,1,13,104,1767225600,2147483647,1767225600),
 (7,0,13,101,1767225600,2147483647,1767225600);
INSERT INTO mdl_course_completions VALUES
 (1,101,2,1704067200,1704067200,1706745600),
 (2,102,2,1704067200,1704067200,NULL),
 (3,102,3,1735689600,1735689600,1738368000),
 (4,103,3,1735689600,1735689600,1738368000),
 (5,101,4,1767225600,1767225600,NULL);

-- Fixed demo credential; never reuse on an institutional server.
CREATE USER 'fixture_reader'@'%' IDENTIFIED BY 'fixture-reader-only';
GRANT SELECT (id,name,parent,visible) ON moodle_fixture.mdl_course_categories TO 'fixture_reader'@'%';
GRANT SELECT (id,category,fullname,shortname,visible,startdate,enddate) ON moodle_fixture.mdl_course TO 'fixture_reader'@'%';
GRANT SELECT (id,courseid,enrol,status) ON moodle_fixture.mdl_enrol TO 'fixture_reader'@'%';
GRANT SELECT (id,deleted,suspended) ON moodle_fixture.mdl_user TO 'fixture_reader'@'%';
GRANT SELECT (id,status,enrolid,userid,timestart,timeend,timecreated) ON moodle_fixture.mdl_user_enrolments TO 'fixture_reader'@'%';
GRANT SELECT (id,userid,course,timeenrolled,timestarted,timecompleted) ON moodle_fixture.mdl_course_completions TO 'fixture_reader'@'%';
