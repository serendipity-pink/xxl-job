SET XACT_ABORT ON;
SET QUOTED_IDENTIFIER ON;
BEGIN TRANSACTION;

DECLARE @schema_name sysname = SCHEMA_NAME();

CREATE TABLE xxl_job_info
(
    id                        integer IDENTITY(2,1),
    job_group                 integer      NOT NULL,
    name                      nvarchar(255) NOT NULL,
    add_time                  datetime2(3)             NULL,
    update_time               datetime2(3)             NULL,
    author                    nvarchar(64)           NULL,
    alarm_email               nvarchar(255)          NULL,
    schedule_type             nvarchar(50)  NOT NULL DEFAULT 'NONE',
    schedule_conf             nvarchar(128)          NULL,
    misfire_strategy          nvarchar(50)  NOT NULL DEFAULT 'DO_NOTHING',
    executor_route_strategy   nvarchar(50)           NULL,
    executor_handler          nvarchar(255)          NULL,
    executor_param            nvarchar(max)          NULL,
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

EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'主键ID', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'id';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'执行器主键ID', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'job_group';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'执行器名称', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'name';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'创建时间', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'add_time';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'更新时间', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'update_time';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'作者', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'author';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'报警邮件', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'alarm_email';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'调度类型', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'schedule_type';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'调度配置，值含义取决于调度类型', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'schedule_conf';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'调度过期策略', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'misfire_strategy';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'执行器路由策略', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'executor_route_strategy';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'任务handler', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'executor_handler';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'任务参数', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'executor_param';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'阻塞处理策略', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'executor_block_strategy';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'任务执行超时时间，单位秒', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'executor_timeout';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'失败重试次数', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'executor_fail_retry_count';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'GLUE类型', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'glue_type';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'GLUE源代码', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'glue_source';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'GLUE备注', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'glue_remark';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'GLUE更新时间', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'glue_updatetime';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'子任务ID，多个逗号分隔', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'child_jobid';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'调度状态：0-停止，1-运行', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'trigger_status';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'上次调度时间', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'trigger_last_time';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'下次调度时间', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_info', @level2type=N'COLUMN', @level2name=N'trigger_next_time';

CREATE TABLE xxl_job_log
(
    id                        bigint IDENTITY(1,1),
    job_group                 integer  NOT NULL,
    job_id                    integer  NOT NULL,
    executor_address          nvarchar(255)      NULL,
    executor_handler          nvarchar(255)      NULL,
    executor_param            nvarchar(max)      NULL,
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

EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'主键ID', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log', @level2type=N'COLUMN', @level2name=N'id';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'执行器主键ID', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log', @level2type=N'COLUMN', @level2name=N'job_group';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'任务，主键ID', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log', @level2type=N'COLUMN', @level2name=N'job_id';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'执行器地址，本次执行的地址', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log', @level2type=N'COLUMN', @level2name=N'executor_address';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'任务handler', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log', @level2type=N'COLUMN', @level2name=N'executor_handler';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'任务参数', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log', @level2type=N'COLUMN', @level2name=N'executor_param';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'任务分片参数，格式如 1/2', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log', @level2type=N'COLUMN', @level2name=N'executor_sharding_param';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'失败重试次数', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log', @level2type=N'COLUMN', @level2name=N'executor_fail_retry_count';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'调度-时间', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log', @level2type=N'COLUMN', @level2name=N'trigger_time';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'调度-结果', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log', @level2type=N'COLUMN', @level2name=N'trigger_code';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'调度-日志', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log', @level2type=N'COLUMN', @level2name=N'trigger_msg';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'执行-时间', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log', @level2type=N'COLUMN', @level2name=N'handle_time';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'执行-状态', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log', @level2type=N'COLUMN', @level2name=N'handle_code';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'执行-日志', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log', @level2type=N'COLUMN', @level2name=N'handle_msg';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'告警状态：0-默认、-1=锁定状态、1-无需告警、2-告警成功、3-告警失败', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log', @level2type=N'COLUMN', @level2name=N'alarm_status';

CREATE TABLE xxl_job_log_report
(
    id            integer IDENTITY(1,1),
    trigger_day   datetime2(3)        NULL,
    running_count integer NOT NULL DEFAULT 0,
    suc_count     integer NOT NULL DEFAULT 0,
    fail_count    integer NOT NULL DEFAULT 0,
    update_time   datetime2(3)        NULL,
    PRIMARY KEY (id)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'主键ID', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log_report', @level2type=N'COLUMN', @level2name=N'id';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'调度-时间', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log_report', @level2type=N'COLUMN', @level2name=N'trigger_day';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'运行中-日志数量', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log_report', @level2type=N'COLUMN', @level2name=N'running_count';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'执行成功-日志数量', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log_report', @level2type=N'COLUMN', @level2name=N'suc_count';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'执行失败-日志数量', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log_report', @level2type=N'COLUMN', @level2name=N'fail_count';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'更新时间', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_log_report', @level2type=N'COLUMN', @level2name=N'update_time';

CREATE UNIQUE INDEX i_trigger_day ON xxl_job_log_report (trigger_day) WHERE trigger_day IS NOT NULL;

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

EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'主键ID', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_logglue', @level2type=N'COLUMN', @level2name=N'id';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'任务，主键ID', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_logglue', @level2type=N'COLUMN', @level2name=N'job_id';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'GLUE类型', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_logglue', @level2type=N'COLUMN', @level2name=N'glue_type';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'GLUE源代码', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_logglue', @level2type=N'COLUMN', @level2name=N'glue_source';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'GLUE备注', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_logglue', @level2type=N'COLUMN', @level2name=N'glue_remark';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'创建时间', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_logglue', @level2type=N'COLUMN', @level2name=N'add_time';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'更新时间', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_logglue', @level2type=N'COLUMN', @level2name=N'update_time';

CREATE TABLE xxl_job_registry
(
    id             bigint IDENTITY(1,1),
    registry_group nvarchar(50)  NOT NULL,
    registry_key   nvarchar(255) NOT NULL,
    registry_value nvarchar(255) NOT NULL,
    update_time    datetime2(3) NULL,
    PRIMARY KEY (id),
    UNIQUE (registry_group, registry_key, registry_value)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'主键ID', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_registry', @level2type=N'COLUMN', @level2name=N'id';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'注册类型', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_registry', @level2type=N'COLUMN', @level2name=N'registry_group';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'注册名称', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_registry', @level2type=N'COLUMN', @level2name=N'registry_key';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'注册地址', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_registry', @level2type=N'COLUMN', @level2name=N'registry_value';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'更新时间', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_registry', @level2type=N'COLUMN', @level2name=N'update_time';

CREATE TABLE xxl_job_group
(
    id           integer IDENTITY(2,1),
    app_name     nvarchar(64) NOT NULL,
    name         nvarchar(64) NOT NULL,
    address_type smallint    NOT NULL DEFAULT 0,
    address_list nvarchar(max),
    access_token nvarchar(255),
    update_time  datetime2(3)            NULL,
    PRIMARY KEY (id)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'主键ID', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_group', @level2type=N'COLUMN', @level2name=N'id';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'执行器AppName', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_group', @level2type=N'COLUMN', @level2name=N'app_name';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'执行器名称', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_group', @level2type=N'COLUMN', @level2name=N'name';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'执行器地址类型：0=自动注册、1=手动录入', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_group', @level2type=N'COLUMN', @level2name=N'address_type';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'执行器地址列表，多地址逗号分隔', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_group', @level2type=N'COLUMN', @level2name=N'address_list';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'执行器AccessToken', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_group', @level2type=N'COLUMN', @level2name=N'access_token';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'更新时间', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_group', @level2type=N'COLUMN', @level2name=N'update_time';

CREATE TABLE xxl_job_user
(
    id         integer IDENTITY(2,1),
    username   nvarchar(50) NOT NULL,
    password   nvarchar(100) NOT NULL,
    token      nvarchar(100) NULL,
    role       smallint    NOT NULL,
    permission nvarchar(255) NULL,
    PRIMARY KEY (id),
    UNIQUE (username)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'主键ID', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_user', @level2type=N'COLUMN', @level2name=N'id';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'账号', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_user', @level2type=N'COLUMN', @level2name=N'username';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'密码加密信息', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_user', @level2type=N'COLUMN', @level2name=N'password';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'登录token', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_user', @level2type=N'COLUMN', @level2name=N'token';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'角色：0-普通用户、1-管理员', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_user', @level2type=N'COLUMN', @level2name=N'role';
EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'权限：执行器ID列表，多个逗号分割', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_user', @level2type=N'COLUMN', @level2name=N'permission';

CREATE UNIQUE INDEX i_app_name ON xxl_job_group (app_name);

CREATE TABLE xxl_job_lock
(
    lock_name nvarchar(50) NOT NULL,
    PRIMARY KEY (lock_name)
);

EXEC sys.sp_addextendedproperty @name=N'MS_Description', @value=N'锁名称', @level0type=N'SCHEMA', @level0name=@schema_name, @level1type=N'TABLE', @level1name=N'xxl_job_lock', @level2type=N'COLUMN', @level2name=N'lock_name';

CREATE INDEX i_trigger_time ON xxl_job_log (trigger_time);
CREATE INDEX i_handle_code ON xxl_job_log (handle_code);
CREATE INDEX i_job_group ON xxl_job_log (job_group);
CREATE INDEX i_job_id ON xxl_job_log (job_id);
CREATE INDEX i_alarm_status ON xxl_job_log (alarm_status);

SET IDENTITY_INSERT xxl_job_group ON;
INSERT INTO xxl_job_group(id, app_name, name, address_type, address_list, access_token, update_time)
    VALUES (1, N'xxl-job-executor-sample', N'通用执行器Sample', 0,  NULL, N'default_token', SYSDATETIME()),
           (2, N'xxl-job-executor-sample-ai', N'AI执行器Sample', 0, NULL, N'default_token', SYSDATETIME());
SET IDENTITY_INSERT xxl_job_group OFF;

SET IDENTITY_INSERT xxl_job_info ON;
INSERT INTO xxl_job_info(id, job_group, name, add_time, update_time, author, alarm_email,
                           schedule_type, schedule_conf, misfire_strategy, executor_route_strategy,
                           executor_handler, executor_param, executor_block_strategy, executor_timeout,
                           executor_fail_retry_count, glue_type, glue_source, glue_remark, glue_updatetime,
                           child_jobid)
VALUES (1, 1, N'示例任务01', SYSDATETIME(), SYSDATETIME(), N'XXL', N'', N'CRON', N'0 0 0 * * ? *',
        N'DO_NOTHING', N'FIRST', N'demoJobHandler', N'', N'SERIAL_EXECUTION', 0, 0, N'BEAN', N'', N'GLUE代码初始化',
        SYSDATETIME(), N''),
       (2, 2, N'Ollama示例任务', SYSDATETIME(), SYSDATETIME(), N'XXL', N'', N'NONE', N'',
        N'DO_NOTHING', N'FIRST', N'ollamaJobHandler', N'{
    "input": "Java实现二叉树层序遍历",
    "prompt": "你是一个研发工程师，擅长解决技术类问题。",
    "model": "qwen3.5:0.8b"
}', N'SERIAL_EXECUTION', 0, 0, N'BEAN', N'', N'GLUE代码初始化',
        SYSDATETIME(), N''),
       (3, 2, N'Dify示例任务', SYSDATETIME(), SYSDATETIME(), N'XXL', N'', N'NONE', N'',
        N'DO_NOTHING', N'FIRST', N'difyWorkflowJobHandler', N'{
    "inputs":{
        "input":"查询班级各学科前三名"
    },
    "user": "xxl-job",
    "baseUrl": "http://localhost/v1",
    "apiKey": "app-OUVgNUOQRIMokfmuJvBJoUTN"
}', N'SERIAL_EXECUTION', 0, 0, N'BEAN', N'', N'GLUE代码初始化',
        SYSDATETIME(), N''),
       (4, 2, N'OpenClaw示例任务', SYSDATETIME(), SYSDATETIME(), N'XXL', N'', N'NONE', N'',
        N'DO_NOTHING', N'FIRST', N'openClawJobHandler', N'{
    "input": "查看下上海今天得天气，给出出游建议",
    "prompt": "你是一个出游助手，擅长做旅游规划"
}', N'SERIAL_EXECUTION', 0, 0, N'BEAN', N'', N'GLUE代码初始化',
        SYSDATETIME(), N'');
SET IDENTITY_INSERT xxl_job_info OFF;

SET IDENTITY_INSERT xxl_job_user ON;
INSERT INTO xxl_job_user(id, username, password, role, permission)
VALUES (1, N'admin', N'8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 1, NULL);
SET IDENTITY_INSERT xxl_job_user OFF;

INSERT INTO xxl_job_lock (lock_name)
VALUES (N'schedule_lock');

COMMIT;
