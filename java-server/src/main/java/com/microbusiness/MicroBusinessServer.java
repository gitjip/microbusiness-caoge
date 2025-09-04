package com.microbusiness;

import com.microbusiness.server.ClientHandler;
import com.microbusiness.util.DatabaseInitializer;
import com.microbusiness.util.HibernateUtil;
import com.microbusiness.server.SessionManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class MicroBusinessServer {
    private static final Logger logger = LogManager.getLogger(MicroBusinessServer.class);
    private static final int PORT = 8080;
    private static final int MAX_THREADS = 10;
    private boolean isRunning = false;
    private ServerSocket serverSocket;
    private ExecutorService threadPool;
    private ScheduledExecutorService scheduledExecutor; // 添加定时任务执行器

    public void start() {
        try {
            // 初始化数据库
            DatabaseInitializer.initialize();
            
            // 创建线程池
            threadPool = Executors.newFixedThreadPool(MAX_THREADS);
            
            // 创建定时任务执行器
            scheduledExecutor = Executors.newScheduledThreadPool(1);
            
            // 启动会话清理任务（每10分钟执行一次）
            scheduledExecutor.scheduleAtFixedRate(() -> {
                try {
                    SessionManager.getInstance().cleanExpiredSessions();
                    logger.info("Session cleanup completed. Active sessions: " + 
                               SessionManager.getInstance().getActiveSessionCount());
                } catch (Exception e) {
                    logger.error("Error during session cleanup", e);
                }
            }, 10, 10, TimeUnit.MINUTES);
            
            // 创建服务器Socket
            serverSocket = new ServerSocket(PORT);
            isRunning = true;
            
            logger.info("MicroBusinessServer started on port " + PORT);
            logger.info("日志系统测试: 服务启动");
            
            // 接受客户端连接
            while (isRunning) {
                Socket clientSocket = serverSocket.accept();
                logger.info("New client connected: " + clientSocket.getInetAddress().getHostAddress());
                
                // 创建客户端处理器并提交到线程池
                ClientHandler clientHandler = new ClientHandler(clientSocket);
                threadPool.execute(clientHandler);
            }
        } catch (IOException e) {
            logger.error("Server error: " + e.getMessage(), e);
        } finally {
            stop();
        }
    }
    
    public void stop() {
        isRunning = false;
        
        if (scheduledExecutor != null && !scheduledExecutor.isShutdown()) {
            scheduledExecutor.shutdown();
            try {
                if (!scheduledExecutor.awaitTermination(60, TimeUnit.SECONDS)) {
                    scheduledExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduledExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            logger.error("Error closing server socket: " + e.getMessage(), e);
        }
        
        if (threadPool != null) {
            threadPool.shutdown();
        }
        
        HibernateUtil.shutdown();
        logger.info("MicroBusinessServer stopped");
    }
    
    public static void main(String[] args) {
        MicroBusinessServer server = new MicroBusinessServer();
        server.start();
    }
}