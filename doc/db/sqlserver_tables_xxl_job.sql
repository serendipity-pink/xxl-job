SET XACT_ABORT ON;
BEGIN TRANSACTION;

CREATE TABLE xxl_job_info
(
    id                        integer IDENTITY(2,1),
    job_group                 integer      NOT NULL,
    job_desc                  nvarchar(255) NOT NULL,
    add_time                  datetime2(3)             NULL,
    update_time               datetime2(3)             NULL,
    author                    nvarchar(64)           NULL,
    alarm_email               nvarchar(255)          NULL,
    schedule_type             nvarchar(50)  NOT NULL DEFAULT 'NONE',
    schedule_conf             nvarchar(128)          NULL,
    misfire_strategy          nvarchar(50)  NOT NULL DEFAULT 'DO_NOTHING',
    executor_route_strategy   nvarchar(50)           NULL,
    executor_handler          nvarchar(255)          NULL,
    executor_param            nvarchar(512)          NULL,
    executor_block_strategy   nvarchar(50)           NULL,
    executor_timeout          integer      NOT NULL DEFAULT 0,
    executor_fail_retry_count integer      NOT NULL DEFAULT 0,
    glue_type                 nvarchar(50)  NOT NULL,
    glue_source               nvarchar(max),
    glue_remark               nvarchar(128)          NULL,
    glue_updatetime           datetime2(3)             NULL,
    child_jobid               nvarchar(255)          NULL,
    trigger_status            smallint     NOT NULL DEFAULT 0,
    trigger_last_time         bigint       NOT NULL DEFAULT 0,
    trigger_next_time         bigint       NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
);

CREATE TABLE xxl_job_log
(
    id                        bigint IDENTITY(1,1),
    job_group                 integer  NOT NULL,
    job_id                    integer  NOT NULL,
    executor_address          nvarchar(255)      NULL,
    executor_handler          nvarchar(255)      NULL,
    executor_param            nvarchar(512)      NULL,
    executor_sharding_param   nvarchar(20)       NULL,
    executor_fail_retry_count integer  NOT NULL DEFAULT 0,
    trigger_time              datetime2(3)         NULL,
    trigger_code              integer  NOT NULL,
    trigger_msg               nvarchar(max),
    handle_time               datetime2(3)         NULL,
    handle_code               integer  NOT NULL,
    handle_msg                nvarchar(max),
    alarm_status              smallint NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
);

CREATE TABLE xxl_job_log_report
(
    id            integer IDENTITY(1,1),
    trigger_day   datetime2(3)        NULL,
    running_count integer NOT NULL DEFAULT 0,
    suc_count     integer NOT NULL DEFAULT 0,
    fail_count    integer NOT NULL DEFAULT 0,
    update_time   datetime2(3)        NULL,
    PRIMARY KEY (id),
    UNIQUE (trigger_day)
);

CREATE TABLE xxl_job_logglue
(
    id          integer IDENTITY(1,1),
    job_id      integer      NOT NULL,
    glue_type   nvarchar(50) NULL,
    glue_source nvarchar(max),
    glue_remark nvarchar(128) NOT NULL,
    add_time    datetime2(3)   NULL,
    update_time datetime2(3)   NULL,
    PRIMARY KEY (id)
);

CREATE TABLE xxl_job_registry
(
    id             integer IDENTITY(1,1),
    registry_group nvarchar(50)  NOT NULL,
    registry_key   nvarchar(255) NOT NULL,
    registry_value nvarchar(255) NOT NULL,
    update_time    datetime2(3) NULL,
    PRIMARY KEY (id),
    UNIQUE (registry_group, registry_key, registry_value)
);

CREATE TABLE xxl_job_group
(
    id           integer IDENTITY(2,1),
    app_name     nvarchar(64) NOT NULL,
    title        nvarchar(12) NOT NULL,
    address_type smallint    NOT NULL DEFAULT 0,
    address_list nvarchar(max),
    update_time  datetime2(3)            NULL,
    PRIMARY KEY (id)
);

CREATE TABLE xxl_job_user
(
    id         integer IDENTITY(2,1),
    username   nvarchar(50) NOT NULL,
    password   nvarchar(50) NOT NULL,
    role       smallint    NOT NULL,
    permission nvarchar(255) NULL,
    PRIMARY KEY (id),
    UNIQUE (username)
);

CREATE TABLE xxl_job_lock
(
    lock_name nvarchar(50) NOT NULL,
    PRIMARY KEY (lock_name)
);

SET IDENTITY_INSERT xxl_job_group ON;
INSERT INTO xxl_job_group(id, app_name, title, address_type, address_list, update_time)
VALUES (1, 'xxl-job-executor-sample', N'示例执行器', 0, NULL, '2018-11-03 22:21:31');
SET IDENTITY_INSERT xxl_job_group OFF;


SET IDENTITY_INSERT xxl_job_info ON;
INSERT INTO xxl_job_info(id, job_group, job_desc, add_time, update_time, author, alarm_email,
                           schedule_type, schedule_conf, misfire_strategy, executor_route_strategy,
                           executor_handler, executor_param, executor_block_strategy, executor_timeout,
                           executor_fail_retry_count, glue_type, glue_source, glue_remark, glue_updatetime,
                           child_jobid)
VALUES (1, 1, N'测试任务1', '2018-11-03 22:21:31', '2018-11-03 22:21:31', 'XXL', '', 'CRON', '0 0 0 * * ? *',
        'DO_NOTHING', 'FIRST', 'demoJobHandler', '', 'SERIAL_EXECUTION', 0, 0, 'BEAN', '', N'GLUE代码初始化',
        '2018-11-03 22:21:31', '');
SET IDENTITY_INSERT xxl_job_info OFF;


SET IDENTITY_INSERT xxl_job_user ON;
INSERT INTO xxl_job_user(id, username, password, role, permission)
VALUES (1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', 1, NULL);
SET IDENTITY_INSERT xxl_job_user OFF;


INSERT INTO xxl_job_lock (lock_name)
VALUES ('schedule_lock');

CREATE INDEX i_trigger_time ON xxl_job_log (trigger_time);
CREATE INDEX i_handle_code ON xxl_job_log (handle_code);
CREATE INDEX i_jobid_jobgroup ON xxl_job_log (job_id, job_group);

COMMIT;
