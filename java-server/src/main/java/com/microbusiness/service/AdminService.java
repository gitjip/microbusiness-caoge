package com.microbusiness.service;

import com.microbusiness.dao.UserDAO;
import com.microbusiness.model.User;
import com.microbusiness.util.HibernateUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.query.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员服务 - 处理管理员权限验证和促销策略管理
 */
public class AdminService {
    private static final Logger logger = LogManager.getLogger(AdminService.class);
    private PromotionService promotionService;
    
    // 可用的促销策略类型
    public enum PromotionType {
        DISCOUNT("全场折扣"),
        FULL_REDUCTION("满减优惠"),
        SECOND_ITEM_DISCOUNT("第二件半价"),
        NO_PROMOTION("无促销");
        
        private final String displayName;
        
        PromotionType(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public AdminService() {
        this.promotionService = new PromotionService();
    }
    
    public AdminService(PromotionService promotionService) {
        this.promotionService = promotionService;
    }
    
    /**
     * 验证用户是否具有管理员权限
     * @param userId 用户ID
     * @return true if user has admin rights
     */
    public boolean verifyAdminPermission(int userId) {
        try {
            User user = UserDAO.findById(userId);
            if (user == null) {
                logger.warn("用户不存在: {}", userId);
                return false;
            }
            
            boolean isAdmin = user.isAdmin();
            logger.info("用户 {} (ID: {}) 权限验证: {}", user.getUsername(), userId, 
                       isAdmin ? "管理员" : "普通用户");
            return isAdmin;
        } catch (Exception e) {
            logger.error("验证管理员权限时发生错误，用户ID: {}", userId, e);
            return false;
        }
    }
    
    /**
     * 设置全场折扣策略
     * @param userId 管理员用户ID
     * @param discountRate 折扣率 (0-1之间)
     * @return 操作结果
     */
    public AdminOperationResult setDiscountStrategy(int userId, double discountRate) {
        if (!verifyAdminPermission(userId)) {
            return AdminOperationResult.failure("权限不足，仅管理员可操作");
        }
        
        try {
            if (discountRate < 0 || discountRate > 1) {
                return AdminOperationResult.failure("折扣率必须在0-1之间");
            }
            
            promotionService.setDiscountStrategy(discountRate);
            String description = String.format("全场%.0f%%折扣", discountRate * 100);
            
            logger.info("管理员 {} 设置全场折扣策略: 折扣率 {}", userId, discountRate);
            return AdminOperationResult.success("促销策略设置成功: " + description);
        } catch (Exception e) {
            logger.error("设置全场折扣策略失败，管理员: {}, 折扣率: {}", userId, discountRate, e);
            return AdminOperationResult.failure("设置促销策略失败: " + e.getMessage());
        }
    }
    
    /**
     * 设置满减策略
     * @param userId 管理员用户ID
     * @param threshold 满减门槛
     * @param reduction 减免金额
     * @return 操作结果
     */
    public AdminOperationResult setFullReductionStrategy(int userId, double threshold, double reduction) {
        if (!verifyAdminPermission(userId)) {
            return AdminOperationResult.failure("权限不足，仅管理员可操作");
        }
        
        try {
            if (threshold <= 0) {
                return AdminOperationResult.failure("满减门槛必须大于0");
            }
            if (reduction <= 0) {
                return AdminOperationResult.failure("减免金额必须大于0");
            }
            if (reduction >= threshold) {
                return AdminOperationResult.failure("减免金额必须小于满减门槛");
            }
            
            promotionService.setFullReductionStrategy(threshold, reduction);
            String description = String.format("满%.2f减%.2f", threshold, reduction);
            
            logger.info("管理员 {} 设置满减策略: 满 {} 减 {}", userId, threshold, reduction);
            return AdminOperationResult.success("促销策略设置成功: " + description);
        } catch (Exception e) {
            logger.error("设置满减策略失败，管理员: {}, 门槛: {}, 减免: {}", userId, threshold, reduction, e);
            return AdminOperationResult.failure("设置促销策略失败: " + e.getMessage());
        }
    }
    
    /**
     * 设置第二件半价策略
     * @param userId 管理员用户ID
     * @param discountRate 第二件折扣率 (0-1之间)
     * @return 操作结果
     */
    public AdminOperationResult setSecondItemDiscountStrategy(int userId, double discountRate) {
        if (!verifyAdminPermission(userId)) {
            return AdminOperationResult.failure("权限不足，仅管理员可操作");
        }
        
        try {
            if (discountRate < 0 || discountRate > 1) {
                return AdminOperationResult.failure("折扣率必须在0-1之间");
            }
            
            promotionService.setSecondItemDiscountStrategy(discountRate);
            String description = String.format("第二件%.0f%%折扣", discountRate * 100);
            
            logger.info("管理员 {} 设置第二件折扣策略: 折扣率 {}", userId, discountRate);
            return AdminOperationResult.success("促销策略设置成功: " + description);
        } catch (Exception e) {
            logger.error("设置第二件折扣策略失败，管理员: {}, 折扣率: {}", userId, discountRate, e);
            return AdminOperationResult.failure("设置促销策略失败: " + e.getMessage());
        }
    }
    
    /**
     * 清除所有促销活动
     * @param userId 管理员用户ID
     * @return 操作结果
     */
    public AdminOperationResult clearPromotion(int userId) {
        if (!verifyAdminPermission(userId)) {
            return AdminOperationResult.failure("权限不足，仅管理员可操作");
        }
        
        try {
            // 设置为无促销策略
            promotionService.clearPromotion();
            
            logger.info("管理员 {} 清除了所有促销活动", userId);
            return AdminOperationResult.success("促销活动已清除");
        } catch (Exception e) {
            logger.error("清除促销活动失败，管理员: {}", userId, e);
            return AdminOperationResult.failure("清除促销活动失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取当前促销信息
     * @param userId 用户ID (管理员才能查看详细信息)
     * @return 促销信息
     */
    public PromotionInfo getCurrentPromotionInfo(int userId) {
        String strategyName = promotionService.getCurrentPromotionName();
        String strategyDescription = promotionService.getCurrentPromotionDescription();
        
        boolean isAdmin = verifyAdminPermission(userId);
        
        PromotionInfo info = new PromotionInfo();
        info.setStrategyName(strategyName);
        info.setStrategyDescription(strategyDescription);
        info.setCanManage(isAdmin);
        
        if (isAdmin) {
            logger.info("管理员 {} 查看当前促销信息: {}", userId, strategyDescription);
        }
        
        return info;
    }
    
    /**
     * 获取可用的促销策略类型列表
     * @param userId 管理员用户ID
     * @return 促销策略类型列表
     */
    public List<Map<String, String>> getAvailablePromotionTypes(int userId) {
        if (!verifyAdminPermission(userId)) {
            return new ArrayList<>(); // 非管理员返回空列表
        }
        
        List<Map<String, String>> types = new ArrayList<>();
        for (PromotionType type : PromotionType.values()) {
            Map<String, String> typeInfo = new HashMap<>();
            typeInfo.put("type", type.name());
            typeInfo.put("displayName", type.getDisplayName());
            types.add(typeInfo);
        }
        
        return types;
    }
    
    /**
     * 获取数据库统计信息
     * @param userId 管理员用户ID
     * @return 数据库统计信息
     */
    public DatabaseStats getDatabaseStats(int userId) {
        if (!verifyAdminPermission(userId)) {
            throw new RuntimeException("权限不足，仅管理员可查看数据库统计信息");
        }
        
        Session session = HibernateUtil.getSessionFactory().openSession();
        DatabaseStats stats = new DatabaseStats();
        
        try {
            // 用户统计
            Query<Long> userCountQuery = session.createQuery("select count(*) from User", Long.class);
            stats.setTotalUsers(userCountQuery.uniqueResult().intValue());
            
            Query<Long> adminCountQuery = session.createQuery(
                "select count(*) from User where role in ('ADMIN', 'MANAGER')", Long.class);
            stats.setAdminUsers(adminCountQuery.uniqueResult().intValue());
            
            // 新增：最近7天登录的用户数
            Query<Long> recentLoginQuery = session.createQuery(
                "select count(*) from User where lastLoginAt >= :sevenDaysAgo", Long.class);
            recentLoginQuery.setParameter("sevenDaysAgo", new java.util.Date(System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000L));
            stats.setRecentLoginUsers(recentLoginQuery.uniqueResult().intValue());
            
            // 新增：本月新注册用户数
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.set(java.util.Calendar.DAY_OF_MONTH, 1);
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
            cal.set(java.util.Calendar.MINUTE, 0);
            cal.set(java.util.Calendar.SECOND, 0);
            cal.set(java.util.Calendar.MILLISECOND, 0);
            
            Query<Long> newUsersQuery = session.createQuery(
                "select count(*) from User where createdAt >= :monthStart", Long.class);
            newUsersQuery.setParameter("monthStart", cal.getTime());
            stats.setNewUsersThisMonth(newUsersQuery.uniqueResult().intValue());
            
            // 新增：用户角色统计
            Query<Object[]> userRoleStatsQuery = session.createQuery(
                "select role, count(*) from User group by role", Object[].class);
            List<Object[]> roleResults = userRoleStatsQuery.list();
            Map<String, Integer> userRoleStats = new HashMap<>();
            for (Object[] result : roleResults) {
                userRoleStats.put(result[0].toString(), ((Long) result[1]).intValue());
            }
            stats.setUserRoleStats(userRoleStats);
            
            // 商品统计
            Query<Long> productCountQuery = session.createQuery("select count(*) from Product", Long.class);
            stats.setTotalProducts(productCountQuery.uniqueResult().intValue());
            
            Query<Long> stockQuery = session.createQuery("select sum(stock) from Product", Long.class);
            Long totalStock = stockQuery.uniqueResult();
            stats.setTotalStock(totalStock != null ? totalStock.intValue() : 0);
            
            Query<Object[]> categoryStatsQuery = session.createQuery(
                "select category, count(*) from Product group by category", Object[].class);
            List<Object[]> categoryResults = categoryStatsQuery.list();
            Map<String, Integer> categoryStats = new HashMap<>();
            for (Object[] result : categoryResults) {
                categoryStats.put((String) result[0], ((Long) result[1]).intValue());
            }
            stats.setCategoryStats(categoryStats);
            
            // 订单统计
            Query<Long> orderCountQuery = session.createQuery("select count(*) from Order", Long.class);
            stats.setTotalOrders(orderCountQuery.uniqueResult().intValue());
            
            Query<Double> revenueQuery = session.createQuery("select sum(finalAmount) from Order", Double.class);
            Double totalRevenue = revenueQuery.uniqueResult();
            stats.setTotalRevenue(totalRevenue != null ? totalRevenue : 0.0);
            
            Query<Object[]> orderStatusQuery = session.createQuery(
                "select status, count(*) from Order group by status", Object[].class);
            List<Object[]> statusResults = orderStatusQuery.list();
            Map<String, Integer> orderStatusStats = new HashMap<>();
            for (Object[] result : statusResults) {
                orderStatusStats.put((String) result[0], ((Long) result[1]).intValue());
            }
            stats.setOrderStatusStats(orderStatusStats);
            
            // 新增：今日订单统计
            java.util.Calendar today = java.util.Calendar.getInstance();
            today.set(java.util.Calendar.HOUR_OF_DAY, 0);
            today.set(java.util.Calendar.MINUTE, 0);
            today.set(java.util.Calendar.SECOND, 0);
            today.set(java.util.Calendar.MILLISECOND, 0);
            
            Query<Long> todayOrdersQuery = session.createQuery(
                "select count(*) from Order where createdAt >= :todayStart", Long.class);
            todayOrdersQuery.setParameter("todayStart", today.getTime());
            stats.setTodayOrders(todayOrdersQuery.uniqueResult().intValue());
            
            Query<Double> todayRevenueQuery = session.createQuery(
                "select sum(finalAmount) from Order where createdAt >= :todayStart", Double.class);
            todayRevenueQuery.setParameter("todayStart", today.getTime());
            Double todayRevenue = todayRevenueQuery.uniqueResult();
            stats.setTodayRevenue(todayRevenue != null ? todayRevenue : 0.0);
            
            // 新增：平均每日订单数 (最近30天)
            java.util.Date thirtyDaysAgo = new java.util.Date(System.currentTimeMillis() - 30 * 24 * 60 * 60 * 1000L);
            Query<Long> recentOrdersQuery = session.createQuery(
                "select count(*) from Order where createdAt >= :thirtyDaysAgo", Long.class);
            recentOrdersQuery.setParameter("thirtyDaysAgo", thirtyDaysAgo);
            long recentOrderCount = recentOrdersQuery.uniqueResult();
            stats.setAvgOrdersPerDay((int) (recentOrderCount / 30));
            
            // 新增：系统日志统计（如果存在系统日志表）
            try {
                Query<Long> logCountQuery = session.createQuery("select count(*) from com.microbusiness.model.SystemLog", Long.class);
                stats.setTotalSystemLogs(logCountQuery.uniqueResult().intValue());
                
                // 日志级别统计
                Query<Object[]> logLevelStatsQuery = session.createQuery(
                    "select level, count(*) from com.microbusiness.model.SystemLog group by level", Object[].class);
                List<Object[]> logResults = logLevelStatsQuery.list();
                Map<String, Integer> logLevelStats = new HashMap<>();
                for (Object[] result : logResults) {
                    logLevelStats.put((String) result[0], ((Long) result[1]).intValue());
                }
                stats.setLogLevelStats(logLevelStats);
                
                // 最近24小时错误日志数
                java.util.Date twentyFourHoursAgo = new java.util.Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000L);
                Query<Long> recentErrorLogsQuery = session.createQuery(
                    "select count(*) from com.microbusiness.model.SystemLog where level = 'ERROR' and createdAt >= :twentyFourHoursAgo", Long.class);
                recentErrorLogsQuery.setParameter("twentyFourHoursAgo", twentyFourHoursAgo);
                stats.setRecentErrorLogs(recentErrorLogsQuery.uniqueResult().intValue());
                
            } catch (Exception logEx) {
                // 如果系统日志表不存在，设置默认值
                logger.debug("系统日志表可能不存在，跳过日志统计: " + logEx.getMessage());
                stats.setTotalSystemLogs(0);
                stats.setRecentErrorLogs(0);
                stats.setLogLevelStats(new HashMap<>());
            }
            
            logger.info("管理员 {} 查看数据库统计信息", userId);
            
        } catch (Exception e) {
            logger.error("获取数据库统计信息失败，管理员: {}", userId, e);
            throw new RuntimeException("获取数据库统计信息失败: " + e.getMessage());
        } finally {
            session.close();
        }
        
        return stats;
    }
    
    /**
     * 获取最近用户列表
     * @param userId 管理员用户ID
     * @param limit 返回数量限制
     * @return 用户列表
     */
    public List<Map<String, Object>> getRecentUsers(int userId, int limit) {
        if (!verifyAdminPermission(userId)) {
            throw new RuntimeException("权限不足，仅管理员可查看用户信息");
        }
        
        Session session = HibernateUtil.getSessionFactory().openSession();
        List<Map<String, Object>> userList = new ArrayList<>();
        
        try {
            Query<Object[]> query = session.createQuery(
                "select u.id, u.username, u.email, u.role, u.createdAt, u.lastLoginAt " +
                "from User u order by u.createdAt desc", 
                Object[].class);
            query.setMaxResults(limit);
            
            List<Object[]> results = query.list();
            for (Object[] result : results) {
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", result[0]);
                userInfo.put("username", result[1]);
                userInfo.put("email", result[2]);
                userInfo.put("role", result[3].toString()); // 转换枚举为字符串
                userInfo.put("status", "active"); // 默认状态
                userInfo.put("createdAt", result[4] != null ? result[4].toString() : "未知");
                userInfo.put("lastLoginAt", result[5] != null ? result[5].toString() : "从未登录");
                userList.add(userInfo);
            }
            
            logger.info("管理员 {} 查看最近用户列表，数量: {}", userId, userList.size());
            
        } catch (Exception e) {
            logger.error("获取用户列表失败，管理员: {}", userId, e);
            throw new RuntimeException("获取用户列表失败: " + e.getMessage());
        } finally {
            session.close();
        }
        
        return userList;
    }
    
    /**
     * 获取热门商品列表
     * @param userId 管理员用户ID
     * @param limit 返回数量限制
     * @return 商品列表
     */
    public List<Map<String, Object>> getPopularProducts(int userId, int limit) {
        if (!verifyAdminPermission(userId)) {
            throw new RuntimeException("权限不足，仅管理员可查看商品信息");
        }
        
        Session session = HibernateUtil.getSessionFactory().openSession();
        List<Map<String, Object>> productList = new ArrayList<>();
        
        try {
            Query<Object[]> query = session.createQuery(
                "select p.id, p.name, p.price, p.stock, p.category, " +
                "sum(oi.quantity) as totalSold " +
                "from Product p left join OrderItem oi on p.id = oi.product.id " +
                "group by p.id, p.name, p.price, p.stock, p.category " +
                "order by totalSold desc nulls last", 
                Object[].class);
            query.setMaxResults(limit);
            
            List<Object[]> results = query.list();
            for (Object[] result : results) {
                Map<String, Object> productInfo = new HashMap<>();
                productInfo.put("id", result[0]);
                productInfo.put("name", result[1]);
                productInfo.put("price", result[2]);
                productInfo.put("stock", result[3]);
                productInfo.put("category", result[4]);
                productInfo.put("totalSold", result[5] != null ? result[5] : 0L);
                productList.add(productInfo);
            }
            
            logger.info("管理员 {} 查看热门商品列表，数量: {}", userId, productList.size());
            
        } catch (Exception e) {
            logger.error("获取商品列表失败，管理员: {}", userId, e);
            throw new RuntimeException("获取商品列表失败: " + e.getMessage());
        } finally {
            session.close();
        }
        
        return productList;
    }

    /**
     * 获取用户管理信息 - 包含详细的登录统计
     * @param userId 管理员用户ID
     * @param limit 返回数量限制
     * @return 用户管理信息列表
     */
    public List<Map<String, Object>> getUserManagementInfo(int userId, int limit) {
        if (!verifyAdminPermission(userId)) {
            throw new RuntimeException("权限不足，仅管理员可查看用户管理信息");
        }
        
        Session session = HibernateUtil.getSessionFactory().openSession();
        List<Map<String, Object>> userList = new ArrayList<>();
        
        try {
            Query<Object[]> query = session.createQuery(
                "select u.id, u.username, u.email, u.role, u.createdAt, u.lastLoginAt, " +
                "u.loginCount " +
                "from User u order by u.lastLoginAt desc nulls last, u.createdAt desc", 
                Object[].class);
            query.setMaxResults(limit);
            
            List<Object[]> results = query.list();
            java.util.Date now = new java.util.Date();
            long currentTime = now.getTime();
            
            for (Object[] result : results) {
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", result[0]);
                userInfo.put("username", result[1]);
                userInfo.put("email", result[2]);
                userInfo.put("role", result[3].toString());
                userInfo.put("createdAt", result[4] != null ? result[4].toString() : "未知");
                
                // 处理最后登录时间
                java.util.Date lastLoginAt = (java.util.Date) result[5];
                if (lastLoginAt != null) {
                    userInfo.put("lastLoginAt", lastLoginAt.toString());
                    
                    // 计算距离上次登录的天数
                    long daysSinceLogin = (currentTime - lastLoginAt.getTime()) / (24 * 60 * 60 * 1000);
                    userInfo.put("daysSinceLogin", daysSinceLogin);
                    
                    // 用户活跃度状态
                    String activityStatus;
                    if (daysSinceLogin <= 1) {
                        activityStatus = "活跃";
                    } else if (daysSinceLogin <= 7) {
                        activityStatus = "一般";
                    } else if (daysSinceLogin <= 30) {
                        activityStatus = "不活跃";
                    } else {
                        activityStatus = "长期未登录";
                    }
                    userInfo.put("activityStatus", activityStatus);
                } else {
                    userInfo.put("lastLoginAt", "从未登录");
                    userInfo.put("daysSinceLogin", -1);
                    userInfo.put("activityStatus", "从未登录");
                }
                
                // 登录次数
                userInfo.put("loginCount", result[6] != null ? result[6] : 0);
                
                // 账户状态
                userInfo.put("status", "active"); // 默认状态，可根据实际需求扩展
                
                userList.add(userInfo);
            }
            
            logger.info("管理员 {} 查看用户管理信息，数量: {}", userId, userList.size());
            
        } catch (Exception e) {
            logger.error("获取用户管理信息失败，管理员: {}", userId, e);
            throw new RuntimeException("获取用户管理信息失败: " + e.getMessage());
        } finally {
            session.close();
        }
        
        return userList;
    }

    /**
     * 管理操作结果类
     */
    public static class AdminOperationResult {
        private boolean success;
        private String message;
        
        private AdminOperationResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
        
        public static AdminOperationResult success(String message) {
            return new AdminOperationResult(true, message);
        }
        
        public static AdminOperationResult failure(String message) {
            return new AdminOperationResult(false, message);
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getMessage() {
            return message;
        }
    }
    
    /**
     * 促销信息类
     */
    public static class PromotionInfo {
        private String strategyName;
        private String strategyDescription;
        private boolean canManage;
        
        public String getStrategyName() {
            return strategyName;
        }
        
        public void setStrategyName(String strategyName) {
            this.strategyName = strategyName;
        }
        
        public String getStrategyDescription() {
            return strategyDescription;
        }
        
        public void setStrategyDescription(String strategyDescription) {
            this.strategyDescription = strategyDescription;
        }
        
        public boolean isCanManage() {
            return canManage;
        }
        
        public void setCanManage(boolean canManage) {
            this.canManage = canManage;
        }
    }
    
    /**
     * 数据库统计信息类
     */
    public static class DatabaseStats {
        private int totalUsers;
        private int adminUsers;
        private int totalProducts;
        private int totalStock;
        private Map<String, Integer> categoryStats;
        private int totalOrders;
        private double totalRevenue;
        private Map<String, Integer> orderStatusStats;
        
        // 新增的用户统计信息
        private int recentLoginUsers; // 最近7天登录的用户数
        private int newUsersThisMonth; // 本月新注册用户数
        private Map<String, Integer> userRoleStats; // 用户角色统计
        
        // 新增的日志统计信息
        private int totalSystemLogs; // 系统日志总数
        private Map<String, Integer> logLevelStats; // 日志级别统计
        private int recentErrorLogs; // 最近24小时错误日志数
        
        // 新增的订单统计信息
        private int todayOrders; // 今日订单数
        private double todayRevenue; // 今日收入
        private int avgOrdersPerDay; // 平均每日订单数
        
        public DatabaseStats() {
            this.categoryStats = new HashMap<>();
            this.orderStatusStats = new HashMap<>();
            this.userRoleStats = new HashMap<>();
            this.logLevelStats = new HashMap<>();
        }
        
        // 原有的 Getters and Setters
        public int getTotalUsers() {
            return totalUsers;
        }
        
        public void setTotalUsers(int totalUsers) {
            this.totalUsers = totalUsers;
        }
        
        public int getAdminUsers() {
            return adminUsers;
        }
        
        public void setAdminUsers(int adminUsers) {
            this.adminUsers = adminUsers;
        }
        
        public int getTotalProducts() {
            return totalProducts;
        }
        
        public void setTotalProducts(int totalProducts) {
            this.totalProducts = totalProducts;
        }
        
        public int getTotalStock() {
            return totalStock;
        }
        
        public void setTotalStock(int totalStock) {
            this.totalStock = totalStock;
        }
        
        public Map<String, Integer> getCategoryStats() {
            return categoryStats;
        }
        
        public void setCategoryStats(Map<String, Integer> categoryStats) {
            this.categoryStats = categoryStats;
        }
        
        public int getTotalOrders() {
            return totalOrders;
        }
        
        public void setTotalOrders(int totalOrders) {
            this.totalOrders = totalOrders;
        }
        
        public double getTotalRevenue() {
            return totalRevenue;
        }
        
        public void setTotalRevenue(double totalRevenue) {
            this.totalRevenue = totalRevenue;
        }
        
        public Map<String, Integer> getOrderStatusStats() {
            return orderStatusStats;
        }
        
        public void setOrderStatusStats(Map<String, Integer> orderStatusStats) {
            this.orderStatusStats = orderStatusStats;
        }
        
        // 新增的 Getters and Setters
        public int getRecentLoginUsers() {
            return recentLoginUsers;
        }
        
        public void setRecentLoginUsers(int recentLoginUsers) {
            this.recentLoginUsers = recentLoginUsers;
        }
        
        public int getNewUsersThisMonth() {
            return newUsersThisMonth;
        }
        
        public void setNewUsersThisMonth(int newUsersThisMonth) {
            this.newUsersThisMonth = newUsersThisMonth;
        }
        
        public Map<String, Integer> getUserRoleStats() {
            return userRoleStats;
        }
        
        public void setUserRoleStats(Map<String, Integer> userRoleStats) {
            this.userRoleStats = userRoleStats;
        }
        
        public int getTotalSystemLogs() {
            return totalSystemLogs;
        }
        
        public void setTotalSystemLogs(int totalSystemLogs) {
            this.totalSystemLogs = totalSystemLogs;
        }
        
        public Map<String, Integer> getLogLevelStats() {
            return logLevelStats;
        }
        
        public void setLogLevelStats(Map<String, Integer> logLevelStats) {
            this.logLevelStats = logLevelStats;
        }
        
        public int getRecentErrorLogs() {
            return recentErrorLogs;
        }
        
        public void setRecentErrorLogs(int recentErrorLogs) {
            this.recentErrorLogs = recentErrorLogs;
        }
        
        public int getTodayOrders() {
            return todayOrders;
        }
        
        public void setTodayOrders(int todayOrders) {
            this.todayOrders = todayOrders;
        }
        
        public double getTodayRevenue() {
            return todayRevenue;
        }
        
        public void setTodayRevenue(double todayRevenue) {
            this.todayRevenue = todayRevenue;
        }
        
        public int getAvgOrdersPerDay() {
            return avgOrdersPerDay;
        }
        
        public void setAvgOrdersPerDay(int avgOrdersPerDay) {
            this.avgOrdersPerDay = avgOrdersPerDay;
        }
    }
}
