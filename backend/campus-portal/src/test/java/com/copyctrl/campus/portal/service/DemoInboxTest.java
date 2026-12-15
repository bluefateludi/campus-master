package com.copyctrl.campus.portal.service;

import com.copyctrl.model.CampUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static com.copyctrl.campus.common.constant.RedisConstant.*;
import static org.junit.jupiter.api.Assertions.*;

class DemoInboxTest {
    // 单连接临时表和独立 Redis 键前缀，不依赖或改写当前账号。
    @Test
    @EnabledIfEnvironmentVariable(named = "CAMPUS_TEST_JDBC", matches = "jdbc:mysql://(localhost|127[.]0[.]0[.]1):.*")
    void freshAccountRestartAndReadState() throws Exception {
        SingleConnectionDataSource source = new SingleConnectionDataSource(System.getenv("CAMPUS_TEST_JDBC"),
                System.getenv("CAMPUS_TEST_USER"), System.getenv("MYSQL_PWD"), true);
        LettuceConnectionFactory factory = new LettuceConnectionFactory("localhost", 6379);
        factory.afterPropertiesSet();
        StringRedisTemplate redis = new StringRedisTemplate(factory);
        String prefix = "test:demo:" + UUID.randomUUID() + ":";
        Set<String> keys = new HashSet<>();
        redis.setKeySerializer(new StringRedisSerializer() {
            @Override
            public byte[] serialize(String key) {
                keys.add(key);
                return super.serialize(prefix + key);
            }
        });
        try {
            JdbcTemplate db = new JdbcTemplate(source);
            db.execute("CREATE TEMPORARY TABLE camp_user (id INT PRIMARY KEY, name VARCHAR(20), openid VARCHAR(64))");
            db.execute("CREATE TEMPORARY TABLE camp_follow (user_id INT, follow INT)");
            String seed = new String(Files.readAllBytes(Paths.get("../../database/campus-seed.sql")), "UTF-8");
            for (String table : Arrays.asList("camp_demo_contact", "camp_demo_inbox")) {
                int begin = seed.indexOf("CREATE TABLE IF NOT EXISTS " + table);
                db.execute(seed.substring(begin, seed.indexOf(';', begin)).replace("CREATE TABLE IF NOT EXISTS", "CREATE TEMPORARY TABLE"));
            }
            int insert = seed.indexOf("INSERT INTO camp_demo_contact");
            db.execute(seed.substring(insert, seed.indexOf(';', insert)));
            db.execute("INSERT INTO camp_user SELECT peer_id,'demo',CONCAT('shrek_seed_u',peer_id) FROM camp_demo_contact");
            db.execute("INSERT INTO camp_user VALUES (300,'student','test-student')");
            DemoInbox demo = new DemoInbox(db, redis, new TransactionTemplate(new DataSourceTransactionManager(source)));
            CampUser user = new CampUser();
            user.setId(300);
            user.setOpenid("test-student");
            demo.onLogin(user);
            assertTrue(keys.isEmpty());
            ReflectionTestUtils.setField(demo, "enabled", true);
            demo.onLogin(user);
            demo.initialize(300);
            assertEquals(7, db.queryForObject("SELECT COUNT(*) FROM camp_follow", Integer.class));
            assertEquals(new HashSet<>(Arrays.asList("101", "102", "105")), redis.opsForSet().members(USER_FRIEND + 300));
            assertEquals(4L, redis.opsForSet().size(USER_IS_FOLLOWED + 300));
            assertEquals(3L, redis.opsForZSet().size(MESSAGE_USER_NOT_READ + 300));
            assertEquals(3L, redis.opsForZSet().size(MESSAGE_ALL + "101300"));
            assertEquals(2L, redis.opsForZSet().size(MESSAGE_ALL + "102300"));
            assertEquals(2L, redis.opsForZSet().size(MESSAGE_ALL + "105300"));

            demo.markRead("300", "101");
            db.update("DELETE FROM camp_follow WHERE user_id=300 AND follow=105");
            redis.delete(new HashSet<>(keys));
            demo.initialize(300);
            assertEquals(1L, redis.opsForZSet().size(MESSAGE_USER_NOT_READ + 300));
            assertEquals(3L, redis.opsForZSet().size(MESSAGE_ALL + "101300"));
            assertFalse(redis.opsForSet().isMember(USER_FRIEND + 300, "105"));
        } finally {
            if (!keys.isEmpty()) redis.delete(new HashSet<>(keys));
            factory.destroy();
            source.destroy();
        }
    }
}
