package com.microbusiness.server;

import com.microbusiness.model.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 会话管理器
 */
public class SessionManager {
    private static final Logger logger = LogManager.getLogger(SessionManager.class);
    private static final SessionManager INSTANCE = new SessionManager();
    
    // 会话存储：sessionId -> SessionInfo
    private final ConcurrentMap<String, SessionInfo> sessions = new ConcurrentHashMap<>();
    
    // 会话超时时间（毫秒）- 30分钟
    private static final long SESSION_TIMEOUT = 30 * 60 * 1000;
    
    private SessionManager() {}
    
    public static SessionManager getInstance() {
        return INSTANCE;
    }
    
    /**
     * 创建会话
     * @param user 用户
     * @return 会话ID
     */
    public String createSession(User user) {
        String sessionId = UUID.randomUUID().toString();
        SessionInfo sessionInfo = new SessionInfo(user.getId(), user.getUsername(), System.currentTimeMillis());
        sessions.put(sessionId, sessionInfo);
        
        logger.info("Created session for user: " + user.getUsername() + ", sessionId: " + sessionId);
        return sessionId;
    }
    
    /**
     * 验证会话
     * @param sessionId 会话ID
     * @param userId 用户ID
     * @return 是否有效
     */
    public boolean validateSession(String sessionId, int userId) {
        if (sessionId == null) {
            return false;
        }
        
        SessionInfo sessionInfo = sessions.get(sessionId);
        if (sessionInfo == null) {
            logger.warn("Session not found: " + sessionId);
            return false;
        }
        
        // 检查会话是否过期
        if (System.currentTimeMillis() - sessionInfo.getCreateTime() > SESSION_TIMEOUT) {
            sessions.remove(sessionId);
            logger.info("Session expired and removed: " + sessionId);
            return false;
        }
        
        // 检查用户ID是否匹配
        if (sessionInfo.getUserId() != userId) {
            logger.warn("User ID mismatch for session: " + sessionId);
            return false;
        }
        
        // 更新最后访问时间
        sessionInfo.setLastAccessTime(System.currentTimeMillis());
        return true;
    }
    
    /**
     * 移除会话
     * @param sessionId 会话ID
     */
    public void removeSession(String sessionId) {
        if (sessionId != null) {
            SessionInfo removed = sessions.remove(sessionId);
            if (removed != null) {
                logger.info("Removed session: " + sessionId + " for user: " + removed.getUsername());
            }
        }
    }
    
    /**
     * 获取会话信息
     * @param sessionId 会话ID
     * @return 会话信息
     */
    public SessionInfo getSessionInfo(String sessionId) {
        return sessions.get(sessionId);
    }
    
    /**
     * 清理过期会话
     */
    public void cleanExpiredSessions() {
        long currentTime = System.currentTimeMillis();
        sessions.entrySet().removeIf(entry -> {
            boolean expired = currentTime - entry.getValue().getCreateTime() > SESSION_TIMEOUT;
            if (expired) {
                logger.info("Cleaning expired session: " + entry.getKey());
            }
            return expired;
        });
    }
    
    /**
     * 获取活跃会话数量
     * @return 会话数量
     */
    public int getActiveSessionCount() {
        return sessions.size();
    }
    
    /**
     * 会话信息内部类
     */
    public static class SessionInfo {
        private final int userId;
        private final String username;
        private final long createTime;
        private long lastAccessTime;
        
        public SessionInfo(int userId, String username, long createTime) {
            this.userId = userId;
            this.username = username;
            this.createTime = createTime;
            this.lastAccessTime = createTime;
        }
        
        public int getUserId() {
            return userId;
        }
        
        public String getUsername() {
            return username;
        }
        
        public long getCreateTime() {
            return createTime;
        }
        
        public long getLastAccessTime() {
            return lastAccessTime;
        }
        
        public void setLastAccessTime(long lastAccessTime) {
            this.lastAccessTime = lastAccessTime;
        }
    }
}