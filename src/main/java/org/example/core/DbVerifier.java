package org.example.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class DbVerifier {

    private static final Logger logger = LoggerFactory.getLogger(DbVerifier.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void insertAuditLog(String username, String action) {
        jdbcTemplate.update(
                "INSERT INTO audit_log (username, action) VALUES (?, ?)",
                username, action
        );
        logger.info("Inserted audit log: user={}, action={}", username, action);
    }

    public boolean hasRecentAuditLog(String username, String action, int withinSeconds) {
        String sql = """
                     SELECT COUNT(*) FROM audit_log\s
                     WHERE username = ? AND action = ?\s
                       AND timestamp >= DATEADD('SECOND', -?, CURRENT_TIMESTAMP)
                """;
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username, action, withinSeconds);
        boolean found = count != null && count > 0;
        logger.debug("Audit log check: user={}, action={}, within={}s → {}", username, action, withinSeconds, found);
        return found;
    }

    public List<Map<String, Object>> getRecentEntries(int limit) {
        String sql = "SELECT * FROM audit_log ORDER BY timestamp DESC LIMIT ?";
        return jdbcTemplate.queryForList(sql, limit);
    }
}
