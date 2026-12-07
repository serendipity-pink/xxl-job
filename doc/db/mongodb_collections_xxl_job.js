const nameCollation = { locale: "en", strength: 1 };
db.xxl_job_user.createIndex({ username: 1 }, { name: "username_ci", unique: true, collation: nameCollation });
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
    { $setOnInsert: { _id: NumberInt(1), password: "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92", role: 1 } },
    { upsert: true, collation: nameCollation }
);

db.xxl_job_group.createIndex({ appname: 1 }, { name: "appname_ci", unique: true, collation: nameCollation });
db.xxl_job_lock.updateOne({ _id: "schedule_lock" }, { $setOnInsert: { version: NumberLong("0") } }, { upsert: true });

const session = db.getMongo().startSession();
try {
    const database = session.getDatabase(db.getName());
    session.withTransaction(() => {
        if (database.xxl_job_group.findOne() || database.xxl_job_info.findOne()) {
            return;
        }
        const sampleTime = new Date();
        database.xxl_job_group.insertMany([
    {
        "_id": 1,
        "appname": "xxl-job-executor-sample",
        "name": "通用执行器Sample",
        "addressType": 0,
        "addressList": null,
        "accessToken": "default_token",
        "updateTime": sampleTime
    },
    {
        "_id": 2,
        "appname": "xxl-job-executor-sample-ai",
        "name": "AI执行器Sample",
        "addressType": 0,
        "addressList": null,
        "accessToken": "default_token",
        "updateTime": sampleTime
    }
]);
        database.xxl_job_info.insertMany([
    {
        "_id": 1,
        "jobGroup": 1,
        "name": "示例任务01",
        "addTime": sampleTime,
        "updateTime": sampleTime,
        "author": "XXL",
        "alarmEmail": "",
        "scheduleType": "CRON",
        "scheduleConf": "0 0 0 * * ? *",
        "misfireStrategy": "DO_NOTHING",
        "executorRouteStrategy": "FIRST",
        "executorHandler": "demoJobHandler",
        "executorParam": "",
        "executorBlockStrategy": "SERIAL_EXECUTION",
        "executorTimeout": 0,
        "executorFailRetryCount": 0,
        "glueType": "BEAN",
        "glueSource": "",
        "glueRemark": "GLUE代码初始化",
        "glueUpdatetime": sampleTime,
        "triggerStatus": 0,
        "triggerLastTime": NumberLong("0"),
        "triggerNextTime": NumberLong("0"),
        "childJobId": ""
    },
    {
        "_id": 2,
        "jobGroup": 2,
        "name": "Ollama示例任务",
        "addTime": sampleTime,
        "updateTime": sampleTime,
        "author": "XXL",
        "alarmEmail": "",
        "scheduleType": "NONE",
        "scheduleConf": "",
        "misfireStrategy": "DO_NOTHING",
        "executorRouteStrategy": "FIRST",
        "executorHandler": "ollamaJobHandler",
        "executorParam": "{\n    \"input\": \"Java实现二叉树层序遍历\",\n    \"prompt\": \"你是一个研发工程师，擅长解决技术类问题。\",\n    \"model\": \"qwen3.5:0.8b\"\n}",
        "executorBlockStrategy": "SERIAL_EXECUTION",
        "executorTimeout": 0,
        "executorFailRetryCount": 0,
        "glueType": "BEAN",
        "glueSource": "",
        "glueRemark": "GLUE代码初始化",
        "glueUpdatetime": sampleTime,
        "triggerStatus": 0,
        "triggerLastTime": NumberLong("0"),
        "triggerNextTime": NumberLong("0"),
        "childJobId": ""
    },
    {
        "_id": 3,
        "jobGroup": 2,
        "name": "Dify示例任务",
        "addTime": sampleTime,
        "updateTime": sampleTime,
        "author": "XXL",
        "alarmEmail": "",
        "scheduleType": "NONE",
        "scheduleConf": "",
        "misfireStrategy": "DO_NOTHING",
        "executorRouteStrategy": "FIRST",
        "executorHandler": "difyWorkflowJobHandler",
        "executorParam": "{\n    \"inputs\":{\n        \"input\":\"查询班级各学科前三名\"\n    },\n    \"user\": \"xxl-job\",\n    \"baseUrl\": \"http://localhost/v1\",\n    \"apiKey\": \"app-OUVgNUOQRIMokfmuJvBJoUTN\"\n}",
        "executorBlockStrategy": "SERIAL_EXECUTION",
        "executorTimeout": 0,
        "executorFailRetryCount": 0,
        "glueType": "BEAN",
        "glueSource": "",
        "glueRemark": "GLUE代码初始化",
        "glueUpdatetime": sampleTime,
        "triggerStatus": 0,
        "triggerLastTime": NumberLong("0"),
        "triggerNextTime": NumberLong("0"),
        "childJobId": ""
    },
    {
        "_id": 4,
        "jobGroup": 2,
        "name": "OpenClaw示例任务",
        "addTime": sampleTime,
        "updateTime": sampleTime,
        "author": "XXL",
        "alarmEmail": "",
        "scheduleType": "NONE",
        "scheduleConf": "",
        "misfireStrategy": "DO_NOTHING",
        "executorRouteStrategy": "FIRST",
        "executorHandler": "openClawJobHandler",
        "executorParam": "{\n    \"input\": \"查看下上海今天得天气，给出出游建议\",\n    \"prompt\": \"你是一个出游助手，擅长做旅游规划\"\n}",
        "executorBlockStrategy": "SERIAL_EXECUTION",
        "executorTimeout": 0,
        "executorFailRetryCount": 0,
        "glueType": "BEAN",
        "glueSource": "",
        "glueRemark": "GLUE代码初始化",
        "glueUpdatetime": sampleTime,
        "triggerStatus": 0,
        "triggerLastTime": NumberLong("0"),
        "triggerNextTime": NumberLong("0"),
        "childJobId": ""
    }
]);
        database.xxl_job_sequence.updateOne({ _id: "xxl_job_group" }, { $max: { value: NumberLong("2") } }, { upsert: true });
        database.xxl_job_sequence.updateOne({ _id: "xxl_job_info" }, { $max: { value: NumberLong("4") } }, { upsert: true });
    });
} finally {
    session.endSession();
}
