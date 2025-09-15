#ifndef HTTP_API_SERVER_H
#define HTTP_API_SERVER_H

#include <string>
#include <memory>
#include <thread>
#include <atomic>
#include <json/json.h>
#include <httplib.h>
#include "MicroBusinessClient.h"

class HttpApiServer {
private:
    std::unique_ptr<httplib::Server> server;
    std::unique_ptr<MicroBusinessClient> businessClient;
    std::thread serverThread;
    std::atomic<bool> running;
    int port;
    std::string javaServerAddress;
    int javaServerPort;

public:
    HttpApiServer(int httpPort = 8082, const std::string& javaAddr = "127.0.0.1", int javaPort = 8080);
    ~HttpApiServer();

    bool start();
    void stop();
    bool isRunning() const;

private:
    // 初始化路由
    void setupRoutes();
    
    // 用户认证相关
    void handleLogin(const httplib::Request& req, httplib::Response& res);
    void handleRegister(const httplib::Request& req, httplib::Response& res);
    void handleLogout(const httplib::Request& req, httplib::Response& res);
    void handleUserInfo(const httplib::Request& req, httplib::Response& res);

    // 产品相关
    void handleGetProducts(const httplib::Request& req, httplib::Response& res);
    void handleGetCategories(const httplib::Request& req, httplib::Response& res);
    void handleGetProductsByCategory(const httplib::Request& req, httplib::Response& res);

    // 购物车相关
    void handleGetCart(const httplib::Request& req, httplib::Response& res);
    void handleAddToCart(const httplib::Request& req, httplib::Response& res);
    void handleUpdateCart(const httplib::Request& req, httplib::Response& res);
    void handleRemoveFromCart(const httplib::Request& req, httplib::Response& res);
    void handleCheckout(const httplib::Request& req, httplib::Response& res);
    void handleCalculateDiscount(const httplib::Request& req, httplib::Response& res);

    // 管理员相关
    void handleAdminStats(const httplib::Request& req, httplib::Response& res);
    void handleAdminUsers(const httplib::Request& req, httplib::Response& res);
    void handleAdminProducts(const httplib::Request& req, httplib::Response& res);
    void handleAdminLogs(const httplib::Request& req, httplib::Response& res);
    void handleUpdateUserRole(const httplib::Request& req, httplib::Response& res);
    void handleResetPassword(const httplib::Request& req, httplib::Response& res);
    void handleDeleteUser(const httplib::Request& req, httplib::Response& res);
    void handleAddProduct(const httplib::Request& req, httplib::Response& res);
    void handleUpdateProduct(const httplib::Request& req, httplib::Response& res);
    void handleDeleteProduct(const httplib::Request& req, httplib::Response& res);

    // 促销相关
    void handleGetPromotionInfo(const httplib::Request& req, httplib::Response& res);
    void handleSetPromotion(const httplib::Request& req, httplib::Response& res);
    void handleClearPromotion(const httplib::Request& req, httplib::Response& res);

    // 工具方法
    void setCorsHeaders(httplib::Response& res);
    Json::Value createErrorResponse(const std::string& message, int code = 400);
    Json::Value createSuccessResponse(const Json::Value& data = Json::Value());
    std::string getUsernameFromSession(const httplib::Request& req);
    bool validateSession(const httplib::Request& req);
    
    // 数据转换方法
    Json::Value productToJson(const Product& product);
    Json::Value cartItemToJson(const CartItem& item);
    Json::Value userInfoToJson(const UserInfo& user);
    Json::Value orderToJson(const Order& order);
    Json::Value promotionInfoToJson(const PromotionInfo& promo);
    Json::Value databaseStatsToJson(const DatabaseStats& stats);
};

#endif // HTTP_API_SERVER_H