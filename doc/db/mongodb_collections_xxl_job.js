db.xxl_job_user.createIndex({ username: 1 }, { unique: true });
db.xxl_job_registry.createIndex({ registryGroup: 1, registryKey: 1, registryValue: 1 }, { unique: true });
db.xxl_job_registry.createIndex({ updateTime: 1 });
db.xxl_job_registry.createIndex({ registryValue: 1 });
db.xxl_job_info.createIndex({ triggerStatus: 1, triggerNextTime: 1 });
db.xxl_job_info.createIndex({ jobGroup: 1 });
db.xxl_job_log.createIndex({ triggerTime: -1, _id: -1 });
db.xxl_job_log.createIndex({ jobId: 1, triggerTime: -1, _id: -1 });
db.xxl_job_log.createIndex({ jobGroup: 1, triggerTime: -1, _id: -1 });
db.xxl_job_log.createIndex({ alarmStatus: 1, _id: 1 });
db.xxl_job_log.createIndex({ triggerCode: 1, handleCode: 1, triggerTime: 1 });
db.xxl_job_logglue.createIndex({ jobId: 1, updateTime: -1, _id: -1 });
db.xxl_job_log_report.createIndex({ triggerDay: 1 }, { unique: true });

db.xxl_job_sequence.updateOne({ _id: "xxl_job_user" }, { $max: { value: NumberLong("1") } }, { upsert: true });
db.xxl_job_user.updateOne(
    { username: "admin" },
    { $setOnInsert: { _id: NumberInt(1), password: "e10adc3949ba59abbe56e057f20f883e", role: 1 } },
    { upsert: true }
);

// Install the sample job only on an empty installation.
if (!db.xxl_job_group.findOne() && !db.xxl_job_info.findOne()) {
    const sampleTime = ISODate("2018-11-03T14:21:31Z");
    for (const collection of ["xxl_job_group", "xxl_job_info"]) {
        db.xxl_job_sequence.updateOne({ _id: collection }, { $max: { value: NumberLong("1") } }, { upsert: true });
    }
    db.xxl_job_group.insertOne({
        _id: NumberInt(1), appname: "xxl-job-executor-sample", title: "示例执行器",
        addressType: NumberInt(0), addressList: null, updateTime: sampleTime
    });
    db.xxl_job_info.insertOne({
        _id: NumberInt(1), jobGroup: NumberInt(1), jobDesc: "测试任务1",
        addTime: sampleTime, updateTime: sampleTime, author: "XXL", alarmEmail: "",
        scheduleType: "CRON", scheduleConf: "0 0 0 * * ? *", misfireStrategy: "DO_NOTHING",
        executorRouteStrategy: "FIRST", executorHandler: "demoJobHandler", executorParam: "",
        executorBlockStrategy: "SERIAL_EXECUTION", executorTimeout: NumberInt(0), executorFailRetryCount: NumberInt(0),
        glueType: "BEAN", glueSource: "", glueRemark: "GLUE代码初始化", glueUpdatetime: sampleTime,
        childJobId: "", triggerStatus: NumberInt(0), triggerLastTime: NumberLong("0"), triggerNextTime: NumberLong("0")
    });
}
