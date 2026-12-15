package com.copyctrl.campus.portal.service;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.copyctrl.campus.common.domain.Message;
import com.copyctrl.model.CampUser;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.copyctrl.campus.common.constant.RedisConstant.*;

/** 仅在导入 campus-seed.sql 的库中启用。 */
@Component
public class DemoInbox implements ApplicationRunner {
    private final JdbcTemplate db;
    private final StringRedisTemplate redis;
    private final TransactionTemplate transaction;
    private boolean enabled;

    public DemoInbox(JdbcTemplate db, StringRedisTemplate redis, TransactionTemplate transaction) {
        this.db = db;
        this.redis = redis;
        this.transaction = transaction;
    }

    @Override
    public void run(ApplicationArguments args) {
        enabled = db.queryForObject("SELECT COUNT(*) FROM information_schema.tables " +
                "WHERE table_schema = DATABASE() AND table_name IN ('camp_demo_contact','camp_demo_inbox')",
                Integer.class) == 2;
        if (!enabled) return;
        for (Integer id : db.queryForList("SELECT id FROM camp_user WHERE openid NOT LIKE 'shrek%'", Integer.class)) {
            initialize(id);
        }
    }

    public void onLogin(CampUser user) {
        if (enabled && !user.getOpenid().startsWith("shrek")) initialize(user.getId());
    }

    void initialize(int uid) {
        List<CampUser> peers = db.query("SELECT u.* FROM camp_user u JOIN camp_demo_contact c ON u.id=c.peer_id " +
                "WHERE u.openid=CONCAT('shrek_seed_u',u.id)", new BeanPropertyRowMapper<>(CampUser.class));
        for (CampUser peer : peers) {
            int id = peer.getId();
            redis.opsForHash().put(ID_OPENID, String.valueOf(id), peer.getOpenid());
            redis.opsForValue().setIfAbsent(USER_KEY + peer.getOpenid(), JSONUtil.toJsonStr(peer));
            String history = MESSAGE_ALL + Math.min(uid, id) + Math.max(uid, id);
            JSONArray messages = JSONUtil.parseArray(db.queryForObject(
                    "SELECT messages FROM camp_demo_contact WHERE peer_id=?", String.class, id));
            boolean hasHistory = Boolean.TRUE.equals(redis.hasKey(history));
            // 用唯一键记录首次分配。以后只读取现有关系，尊重用户的取关操作。
            transaction.executeWithoutResult(status -> {
                int added = db.update("INSERT IGNORE INTO camp_demo_inbox (user_id,peer_id,started_ms) VALUES (?,?,?)",
                        uid, id, System.currentTimeMillis());
                if (added == 1) {
                    follow(id, uid);
                    if (!messages.isEmpty()) follow(uid, id);
                    // 兼容之前通过本地脚本导入并已读的会话。
                    if (hasHistory && redis.opsForZSet().range(MESSAGE_USER_NOT_READ + uid, 0, -1)
                            .stream().noneMatch(raw -> String.valueOf(id).equals(JSONUtil.parseObj(raw).getStr("fromId")))) {
                        markRead(String.valueOf(uid), String.valueOf(id));
                    }
                }
            });
            boolean follows = restoreFollow(uid, id);
            boolean followed = restoreFollow(id, uid);
            if (follows && followed) {
                redis.opsForSet().add(USER_FRIEND + uid, String.valueOf(id));
                redis.opsForSet().add(USER_FRIEND + id, String.valueOf(uid));
                if (!messages.isEmpty() && !hasHistory) {
                    restoreMessages(uid, id, history, messages);
                }
            }
        }
    }

    private void follow(int from, int to) {
        if (!isFollowing(from, to)) {
            db.update("INSERT INTO camp_follow (user_id,follow) VALUES (?,?)", from, to);
        }
    }

    private boolean isFollowing(int from, int to) {
        return db.queryForObject("SELECT COUNT(*) FROM camp_follow WHERE user_id=? AND follow=?",
                Integer.class, from, to) > 0;
    }

    private boolean restoreFollow(int from, int to) {
        if (!isFollowing(from, to)) return false;
        redis.opsForSet().add(USER_FOLLOW + from, String.valueOf(to));
        redis.opsForSet().add(USER_IS_FOLLOWED + to, String.valueOf(from));
        return true;
    }

    private void restoreMessages(int uid, int peer, String history, JSONArray rows) {
        db.query("SELECT started_ms,is_read FROM camp_demo_inbox WHERE user_id=? AND peer_id=?", rs -> {
            for (int i = 0; i < rows.size(); i++) {
                JSONObject row = rows.getJSONObject(i);
                long time = rs.getLong("started_ms") - TimeUnit.MINUTES.toMillis(row.getLong("minutes"));
                if (time <= System.currentTimeMillis() - DAYS) continue;
                Message message = new Message();
                message.setFromId(String.valueOf(peer));
                message.setToId(String.valueOf(uid));
                message.setMessageType("4");
                message.setMessage(row.getStr("text"));
                message.setTime(new Date(time));
                String json = JSONUtil.toJsonStr(message);
                redis.opsForZSet().add(history, json, time);
                if (!rs.getBoolean("is_read") && row.getBool("unread", false)) {
                    redis.opsForZSet().add(MESSAGE_USER_NOT_READ + uid, json, time);
                }
            }
        }, uid, peer);
    }

    public void markRead(String uid, String peer) {
        if (enabled) db.update("UPDATE camp_demo_inbox SET is_read=1 WHERE user_id=? AND peer_id=?", uid, peer);
    }
}
