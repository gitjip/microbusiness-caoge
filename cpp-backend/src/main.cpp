#include "../include/HttpApiServer.h"
#include <iostream>
#include <signal.h>
#include <spdlog/spdlog.h>
#include <spdlog/sinks/stdout_color_sinks.h>
#include <spdlog/sinks/rotating_file_sink.h>

std::unique_ptr<HttpApiServer> apiServer;

void signalHandler(int signal) {
    spdlog::info("接收到信号 {}, 正在关闭服务器...", signal);
    if (apiServer) {
        apiServer->stop();
    }
    exit(0);
}

int main() {
    // 初始化日志系统
    try {
        auto console_sink = std::make_shared<spdlog::sinks::stdout_color_sink_mt>();
        auto file_sink = std::make_shared<spdlog::sinks::rotating_file_sink_mt>(
            "D:/business_system0/logs/cpp-backend.log", 1024*1024*5, 3);
        
        std::vector<spdlog::sink_ptr> sinks {console_sink, file_sink};
        auto logger = std::make_shared<spdlog::logger>("cpp-backend", sinks.begin(), sinks.end());
        
        logger->set_level(spdlog::level::debug);
        logger->flush_on(spdlog::level::info);
        spdlog::set_default_logger(logger);
        
        spdlog::info("C++ Backend HTTP API服务器启动中...");
    } catch (const std::exception& e) {
        std::cerr << "日志系统初始化失败: " << e.what() << std::endl;
        return 1;
    }

    // 设置信号处理
    signal(SIGINT, signalHandler);
    signal(SIGTERM, signalHandler);

    try {
        // 创建HTTP API服务器
        // 端口8082，连接到Java服务器localhost:8080
        apiServer = std::make_unique<HttpApiServer>(8082, "127.0.0.1", 8080);
        
        if (!apiServer->start()) {
            spdlog::error("HTTP API服务器启动失败");
            return 1;
        }

        spdlog::info("=================================================");
        spdlog::info("C++ Backend HTTP API服务器启动成功！");
        spdlog::info("端口: 8082");
        spdlog::info("Vue3前端访问地址: http://localhost:8082/api/");
        spdlog::info("连接Java服务器: 127.0.0.1:8080");
        spdlog::info("日志文件: D:/business_system0/logs/cpp-backend.log");
        spdlog::info("=================================================");
        spdlog::info("按 Ctrl+C 停止服务器");

        // 保持主线程运行
        while (apiServer->isRunning()) {
            std::this_thread::sleep_for(std::chrono::seconds(1));
        }

    } catch (const std::exception& e) {
        spdlog::error("服务器运行异常: {}", e.what());
        return 1;
    }

    spdlog::info("C++ Backend HTTP API服务器已退出");
    return 0;
}