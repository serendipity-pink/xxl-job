package com.xxl.job.admin.dao;

import com.mongodb.MongoSecurityException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.xxl.job.admin.XxlJobAdminApplication;
import com.xxl.job.admin.core.model.*;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.testcontainers.containers.Container;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class AdminDatabaseIT {
    private static final Path DATABASE_SCRIPTS = Paths.get(System.getProperty("databaseScripts", "../doc/db"));
    private static final String DATABASE = "xxl_job";
    private static final String PASSWORD = "XxlJobTest2026!";

    @Test
    void sqlServer() throws Exception {
        try (GenericContainer<?> server = new GenericContainer<>("mcr.microsoft.com/mssql/server:2022-latest")
                .withEnv("ACCEPT_EULA", "Y")
                .withEnv("MSSQL_PID", "Developer")
                .withEnv("MSSQL_SA_PASSWORD", PASSWORD)
                .withExposedPorts(1433)
                .waitingFor(Wait.forLogMessage(".*SQL Server is now ready for client connections.*\\n", 1)
                        .withStartupTimeout(Duration.ofMinutes(4)))) {
            server.start();
            Container.ExecResult ready = server.execInContainer("bash", "-c",
                    "for attempt in {1..30}; do /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa "
                            + "-P \"$MSSQL_SA_PASSWORD\" -C -l 1 -b -Q 'SELECT 1' && exit 0; sleep 1; done; exit 1");
            assertEquals(0, ready.getExitCode(), ready.getStderr());
            String endpoint = "jdbc:sqlserver://" + server.getHost() + ":" + server.getMappedPort(1433)
                    + ";encrypt=true;trustServerCertificate=true;databaseName=";
            try (Connection master = DriverManager.getConnection(endpoint + "master", "sa", PASSWORD);
                 java.sql.Statement statement = master.createStatement()) {
                statement.execute("CREATE DATABASE " + DATABASE);
            }
            verifyJdbc(endpoint + DATABASE, "sa", "sqlserver_tables_xxl_job.sql");
        }
    }

    @Test
    void oracle() throws Exception {
        try (GenericContainer<?> server = new GenericContainer<>("gvenzl/oracle-free:23-slim-faststart")
                .withCreateContainerCmdModifier(cmd -> cmd.getHostConfig().withMemory(2L * 1024 * 1024 * 1024))
                .withEnv("ORACLE_PASSWORD", PASSWORD)
                .withEnv("APP_USER", DATABASE)
                .withEnv("APP_USER_PASSWORD", PASSWORD)
                .withExposedPorts(1521)
                .waitingFor(Wait.forLogMessage(".*DATABASE IS READY TO USE!.*\\n", 1)
                        .withStartupTimeout(Duration.ofMinutes(5)))) {
            server.start();
            verifyJdbc("jdbc:oracle:thin:@//" + server.getHost() + ":" + server.getMappedPort(1521)
                    + "/FREEPDB1", DATABASE, "oracle_tables_xxl_job.sql");
        }
    }

    @Test
    void mysql() throws Exception {
        try (GenericContainer<?> server = new GenericContainer<>("mysql:8.0")
                .withEnv("MYSQL_ROOT_PASSWORD", PASSWORD)
                .withEnv("MYSQL_ROOT_HOST", "%")
                .withEnv("MYSQL_DATABASE", DATABASE)
                .withExposedPorts(3306)
                .waitingFor(Wait.forLogMessage(".*ready for connections.*port: 3306.*\n", 1))) {
            server.start();
            verifyJdbc("jdbc:mysql://" + server.getHost() + ":" + server.getMappedPort(3306)
                    + "/" + DATABASE + "?allowPublicKeyRetrieval=true&useSSL=false", "root", "mysql_tables_xxl_job.sql");
        }
    }

    @Test
    void mongodb() throws Exception {
        try (GenericContainer<?> server = new GenericContainer<>("mongo:7.0.16")
                .withEnv("MONGO_INITDB_ROOT_USERNAME", "test-admin")
                .withEnv("MONGO_INITDB_ROOT_PASSWORD", PASSWORD)
                .withExposedPorts(27017)
                .waitingFor(Wait.forLogMessage(".*Waiting for connections.*\\n", 2))) {
            server.start();
            String script = new String(Files.readAllBytes(DATABASE_SCRIPTS.resolve("mongodb_collections_xxl_job.js")),
                    StandardCharsets.UTF_8);
            Container.ExecResult initialization = server.execInContainer("mongosh", "--quiet",
                    "--username", "test-admin", "--password", PASSWORD, "--authenticationDatabase", "admin",
                    "--eval", "db = db.getSiblingDB('" + DATABASE + "');\n" + script);
            assertEquals(0, initialization.getExitCode(), initialization.getStderr() + initialization.getStdout());
            String endpoint = "@" + server.getHost() + ":" + server.getMappedPort(27017)
                    + "/" + DATABASE + "?authSource=admin";
            try (MongoClient client = MongoClients.create("mongodb://test-admin:wrong" + endpoint)) {
                assertThrows(MongoSecurityException.class,
                        () -> client.getDatabase(DATABASE).getCollection("xxl_job_user").find().first());
            }
            try (ConfigurableApplicationContext admin = startAdmin("--spring.profiles.active=mongodb",
                    "--XXL_JOB_MONGODB_URI=mongodb://test-admin:XxlJobTest2026%21" + endpoint)) {
                verifyStorage(admin);
                verifyMongoQueries(admin);
                verifyConcurrentClaim(admin.getBean(XxlJobInfoDao.class));
                verifyConcurrentRenewal(admin.getBean(XxlJobRegistryDao.class));
            }
        }
    }

    private void verifyConcurrentRenewal(XxlJobRegistryDao registry) throws Exception {
        Date now = new Date();
        Date earlier = new Date(now.getTime() - 1000);
        String address = "http://concurrent-executor:9999/";
        ExecutorService workers = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<Integer> first = workers.submit(() -> {
                start.await();
                return registry.registrySaveOrUpdate("EXECUTOR", "concurrent-it", address, earlier);
            });
            Future<Integer> second = workers.submit(() -> {
                start.await();
                return registry.registrySaveOrUpdate("EXECUTOR", "concurrent-it", address, now);
            });
            start.countDown();
            assertEquals(1, first.get(10, TimeUnit.SECONDS).intValue());
            assertEquals(1, second.get(10, TimeUnit.SECONDS).intValue());
            List<XxlJobRegistry> registrations = registry.findAll(30, now);
            assertEquals(1, registrations.stream().filter(row -> address.equals(row.getRegistryValue())).count());
            assertTrue(registrations.stream().anyMatch(row -> address.equals(row.getRegistryValue())
                    && (now.equals(row.getUpdateTime()) || earlier.equals(row.getUpdateTime()))));
        } finally {
            workers.shutdownNow();
        }
    }

    private void verifyMongoQueries(ConfigurableApplicationContext admin) {
        MongoTemplate mongo = admin.getBean(MongoTemplate.class);
        assertEquals(1, mongo.getCollection("xxl_job_user").find(new Document("username", "admin"))
                .first().getInteger("_id").intValue());

        XxlJobUserDao users = admin.getBean(XxlJobUserDao.class);
        XxlJobUser user = new XxlJobUser();
        user.setUsername("literal.*");
        users.save(user);
        assertEquals(1, users.pageListCount(0, 1, ".*", -1));
        assertEquals(user.getId(), users.pageList(0, 1, ".*", -1).get(0).getId());

        XxlJobGroupDao groups = admin.getBean(XxlJobGroupDao.class);
        assertEquals("database-it", groups.findByAddressType(0).get(0).getAppname());

        XxlJobLogDao logs = admin.getBean(XxlJobLogDao.class);
        Date time = new Date();
        XxlJobLog first = saveLog(logs, 0, 4321, time, 200);
        XxlJobLog second = saveLog(logs, 0, 4321, time, 200);
        assertEquals(second.getId(), logs.pageList(0, 1, 0, 4321, time, time, 1).get(0).getId());
        assertEquals(Arrays.asList(first.getId()), logs.findClearLogIds(0, 4321, time, 1, 10));
    }

    private void verifyJdbc(String url, String username, String script) throws Exception {
        try (Connection connection = DriverManager.getConnection(url, username, PASSWORD)) {
            ScriptUtils.executeSqlScript(connection, new EncodedResource(
                    new FileSystemResource(DATABASE_SCRIPTS.resolve(script)), StandardCharsets.UTF_8));
        }
        try (ConfigurableApplicationContext admin = startAdmin("--spring.datasource.url=" + url,
                "--spring.datasource.username=" + username, "--spring.datasource.password=" + PASSWORD)) {
            verifyStorage(admin);
            if ("oracle_tables_xxl_job.sql".equals(script)) {
                verifyOracleRegistryCleanup(admin.getBean(XxlJobRegistryDao.class));
            }
        }
    }

    private void verifyOracleRegistryCleanup(XxlJobRegistryDao registry) {
        Date now = new Date();
        List<Integer> expired = registry.findDead(30, now);
        assertEquals(1, expired.size());
        List<Integer> ids = new ArrayList<>();
        for (int id = -1000; id < 0; id++) {
            ids.add(id);
        }
        ids.addAll(expired);
        assertEquals(1, registry.removeDead(ids));
        assertTrue(registry.findDead(30, now).isEmpty());
    }

    private ConfigurableApplicationContext startAdmin(String... arguments) {
        String[] options = Arrays.copyOf(arguments, arguments.length + 1);
        options[arguments.length] = "--server.port=0";
        return new SpringApplicationBuilder(XxlJobAdminApplication.class)
                .run(options);
    }

    private void verifyStorage(ConfigurableApplicationContext admin) {
        XxlJobUserDao users = admin.getBean(XxlJobUserDao.class);
        assertEquals(1, users.loadByUserName("admin").getRole());
        XxlJobUser user = new XxlJobUser();
        user.setUsername("database-it");
        user.setPassword("test");
        users.save(user);
        assertTrue(user.getId() > 1);
        assertEquals(user.getId(), users.pageList(0, 1, "database-it", 0).get(0).getId());

        XxlJobGroupDao groups = admin.getBean(XxlJobGroupDao.class);
        XxlJobGroup group = new XxlJobGroup();
        group.setAppname("database-it");
        group.setTitle("集成测试");
        groups.save(group);
        assertTrue(group.getId() > 0);
        assertEquals("集成测试", groups.pageList(0, 1, "database-it", null).get(0).getTitle());

        XxlJobInfoDao jobs = admin.getBean(XxlJobInfoDao.class);
        XxlJobInfo job = newJob(group.getId(), 0, 0);
        jobs.save(job);
        assertTrue(job.getId() > 0);
        job.setJobDesc("updated database-it job");
        Date createdAt = jobs.loadById(job.getId()).getAddTime();
        job.setAddTime(new Date(0));
        assertEquals(1, jobs.update(job));
        assertEquals(job.getJobDesc(), jobs.loadById(job.getId()).getJobDesc());
        assertEquals(createdAt, jobs.loadById(job.getId()).getAddTime());
        assertEquals(job.getId(), jobs.pageList(0, 1, group.getId(), 0, "updated", null, null).get(0).getId());

        XxlJobRegistryDao registry = admin.getBean(XxlJobRegistryDao.class);
        Date now = new Date();
        registry.registrySaveOrUpdate("EXECUTOR", "database-it", "http://executor:9999/", new Date(now.getTime() - 60000));
        registry.registrySaveOrUpdate("EXECUTOR", "database-it", "http://executor:9999/", now);
        List<XxlJobRegistry> registrations = registry.findAll(30, now);
        assertEquals(1, registrations.size());
        assertEquals("http://executor:9999/", registrations.get(0).getRegistryValue());
        assertTrue(registry.findDead(30, now).isEmpty());
        registry.registrySaveOrUpdate("EXECUTOR", "database-it", "http://executor:9999/", new Date(now.getTime() - 60000));
        assertTrue(registry.findAll(30, now).isEmpty());

        verifyLogs(admin, group.getId(), job.getId());
        assertEquals(1, jobs.delete(job.getId()));
        assertNull(jobs.loadById(job.getId()));
    }

    private void verifyLogs(ConfigurableApplicationContext admin, int groupId, int jobId) {
        XxlJobLogDao logs = admin.getBean(XxlJobLogDao.class);
        Date firstTime = new Date(System.currentTimeMillis() / 1000 * 1000);
        XxlJobLog older = saveLog(logs, groupId, jobId, firstTime, 500);
        XxlJobLog newer = saveLog(logs, groupId, jobId, new Date(firstTime.getTime() + 1000), 200);
        assertEquals(newer.getId(), logs.pageList(0, 1, groupId, jobId, null, null, 1).get(0).getId());
        assertEquals(older.getId(), logs.findFailJobLogIds(10).get(0));
        assertEquals(1, logs.updateAlarmStatus(older.getId(), 0, 1));
        assertEquals(0, logs.updateAlarmStatus(older.getId(), 0, 2));
        assertEquals("2", String.valueOf(logs.findLogReport(firstTime, newer.getTriggerTime()).get("triggerDayCount")));
        assertEquals(Arrays.asList(older.getId()), logs.findClearLogIds(groupId, jobId, null, 1, 10));
        assertEquals(1, logs.clearLog(Arrays.asList(older.getId())));
        assertNull(logs.load(older.getId()));

        XxlJobLogGlueDao glue = admin.getBean(XxlJobLogGlueDao.class);
        XxlJobLogGlue version = new XxlJobLogGlue();
        version.setJobId(jobId);
        version.setGlueSource("source");
        version.setGlueRemark("version");
        version.setUpdateTime(firstTime);
        glue.save(version);
        assertTrue(version.getId() > 0);
        assertEquals("source", glue.findByJobId(jobId).get(0).getGlueSource());

        XxlJobLogReportDao reports = admin.getBean(XxlJobLogReportDao.class);
        XxlJobLogReport report = new XxlJobLogReport();
        report.setTriggerDay(firstTime);
        report.setSucCount(3);
        reports.save(report);
        assertTrue(report.getId() > 0);
        XxlJobLogReport duplicate = new XxlJobLogReport();
        duplicate.setTriggerDay(firstTime);
        duplicate.setSucCount(5);
        assertThrows(org.springframework.dao.DuplicateKeyException.class, () -> reports.save(duplicate));
        assertEquals(3, reports.queryLogReport(firstTime, firstTime).get(0).getSucCount());
    }

    private XxlJobLog saveLog(XxlJobLogDao logs, int groupId, int jobId, Date time, int handleCode) {
        XxlJobLog log = new XxlJobLog();
        log.setJobGroup(groupId);
        log.setJobId(jobId);
        log.setTriggerTime(time);
        log.setTriggerCode(200);
        log.setHandleCode(handleCode);
        logs.save(log);
        assertTrue(log.getId() > 0);
        return log;
    }

    private void verifyConcurrentClaim(XxlJobInfoDao jobs) throws Exception {
        long scheduledTime = System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1);
        XxlJobInfo job = newJob(1, 1, scheduledTime);
        jobs.save(job);
        XxlJobInfo first = jobs.scheduleJobQuery(scheduledTime, 10).get(0);
        XxlJobInfo second = jobs.scheduleJobQuery(scheduledTime, 10).get(0);
        first.setTriggerNextTime(scheduledTime + 1000);
        second.setTriggerNextTime(scheduledTime + 2000);
        ExecutorService schedulers = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<Boolean> firstClaim = schedulers.submit(() -> {
                start.await();
                return jobs.claimSchedule(first, scheduledTime);
            });
            Future<Boolean> secondClaim = schedulers.submit(() -> {
                start.await();
                return jobs.claimSchedule(second, scheduledTime);
            });
            start.countDown();
            boolean firstWon = firstClaim.get(10, TimeUnit.SECONDS);
            assertNotEquals(firstWon, secondClaim.get(10, TimeUnit.SECONDS));
            assertEquals(firstWon ? first.getTriggerNextTime() : second.getTriggerNextTime(),
                    jobs.loadById(job.getId()).getTriggerNextTime());
        } finally {
            schedulers.shutdownNow();
        }
    }

    private XxlJobInfo newJob(int groupId, int status, long nextTime) {
        XxlJobInfo job = new XxlJobInfo();
        job.setJobGroup(groupId);
        job.setJobDesc("database-it job");
        job.setScheduleType("FIX_RATE");
        job.setScheduleConf("1");
        job.setMisfireStrategy("DO_NOTHING");
        job.setGlueType("BEAN");
        job.setTriggerStatus(status);
        job.setTriggerNextTime(nextTime);
        return job;
    }
}
