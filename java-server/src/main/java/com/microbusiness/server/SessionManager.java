package com.microbusiness.server;

import com.microbusiness.model.User;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {
    private static SessionManager instance;
    private Map<String, Session> sessions;
    
    private SessionManager() {
        sessions = new ConcurrentHashMap<>(); // 使用线程安全的Map
    }

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    
    public String createSession(User user) {
        String sessionId = generateSessionId();
        Session session = new Session(sessionId, user.getId(), System.currentTimeMillis());
        sessions.put(sessionId, session);
        return sessionId;
    }
    
    public boolean validateSession(String sessionId, int userId) {
        Session session = sessions.get(sessionId);
        if (session == null) {
            return false;
        }
        
        // 检查会话是否过期（30分钟）
        long currentTime = System.currentTimeMillis();
        if (currentTime - session.getCreationTime() > 30 * 60 * 1000) {
            sessions.remove(sessionId);
            return false;
        }
        
        // 更新最后访问时间
        session.setLastAccessTime(currentTime);
        return session.getUserId() == userId;
    }
    
    public void removeSession(String sessionId) {
        sessions.remove(sessionId);
    }
    
    public int getUserId(String sessionId) {
        Session session = sessions.get(sessionId);
        return session != null ? session.getUserId() : -1;
    }
    
    /**
     * 清理过期会话
     */
    public void cleanupExpiredSessions() {
        long currentTime = System.currentTimeMillis();
        sessions.entrySet().removeIf(entry -> {
            Session session = entry.getValue();
            return currentTime - session.getCreationTime() > 30 * 60 * 1000;
        });
    }

    /**
     * 获取活跃会话数量
     */
    public int getActiveSessionCount() {
        cleanupExpiredSessions();
        return sessions.size();
    }
    
    private String generateSessionId() {
        return UUID.randomUUID().toString();
    }
    
    private static class Session {
        private String sessionId;
        private int userId;
        private long creationTime;
        private long lastAccessTime;
        
        public Session(String sessionId, int userId, long creationTime) {
            this.sessionId = sessionId;
            this.userId = userId;
            this.creationTime = creationTime;
            this.lastAccessTime = creationTime;
        }
        
        public String getSessionId() {
            return sessionId;
        }
        
        public int getUserId() {
            return userId;
        }
        
        public long getCreationTime() {
            return creationTime;
        }
        
        public long getLastAccessTime() {
            return lastAccessTime;
        }
        
        public void setLastAccessTime(long lastAccessTime) {
            this.lastAccessTime = lastAccessTime;
        }
    }
}