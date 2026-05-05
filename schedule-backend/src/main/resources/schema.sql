DROP TABLE IF EXISTS schedules;
DROP TABLE IF EXISTS oncalls;
DROP TABLE IF EXISTS fixed_shift_periods;
DROP TABLE IF EXISTS fixed_shifts;
DROP TABLE IF EXISTS groups;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account VARCHAR(255)
);

CREATE TABLE groups (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255),
    name_en VARCHAR(255),
    group_code VARCHAR(255),
    group_owner BIGINT,
    group_type VARCHAR(255),
    business_type VARCHAR(255),
    business_sub_type VARCHAR(255),
    description VARCHAR(1024),
    remark VARCHAR(1024),
    enterprise_id VARCHAR(255),
    product_tree_level INT,
    product_tree_code VARCHAR(2048),
    product_tree_name VARCHAR(2048),
    member_ids VARCHAR(2048)
);

CREATE TABLE fixed_shifts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    shift_name VARCHAR(255),
    remark VARCHAR(1024)
);

CREATE TABLE fixed_shift_periods (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fixed_shift_id BIGINT NOT NULL,
    period_name VARCHAR(255),
    start_time TIME,
    end_time TIME
);

CREATE TABLE oncalls (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    schedule_type VARCHAR(64),
    shift_type VARCHAR(64),
    group_id BIGINT,
    group_code VARCHAR(255),
    product_tree_level INT,
    product_tree_code VARCHAR(2048),
    product_tree_name VARCHAR(2048),
    business_type VARCHAR(255),
    name VARCHAR(255),
    remark VARCHAR(1024),
    enterprise_id VARCHAR(255),
    creator BIGINT,
    fixed_shift_id BIGINT,
    fixed_shift_name VARCHAR(255),
    dates VARCHAR(2048),
    fixed_responsible_men_json VARCHAR(4096),
    flex_durations_json VARCHAR(4096),
    admin_ids VARCHAR(2048),
    app_ids VARCHAR(2048),
    legacy_imported BOOLEAN,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE schedules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    oncall_id BIGINT,
    start_timestamp TIMESTAMP,
    end_timestamp TIMESTAMP,
    schedule_type VARCHAR(64),
    shift_type VARCHAR(64),
    shift_name VARCHAR(255),
    period_name VARCHAR(255),
    group_id BIGINT,
    group_code VARCHAR(255),
    business_type VARCHAR(255),
    name VARCHAR(255),
    remark VARCHAR(1024),
    app_ids VARCHAR(2048),
    enterprise_id VARCHAR(255),
    first_responsible_man BIGINT,
    first_man_type VARCHAR(255),
    second_responsible_man BIGINT,
    second_man_type VARCHAR(255),
    admin_ids VARCHAR(2048),
    creator BIGINT,
    product_tree_level INT,
    product_tree_code VARCHAR(2048),
    product_tree_name VARCHAR(2048)
);
