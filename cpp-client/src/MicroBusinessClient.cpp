#include "MicroBusinessClient.h"
#include <iostream>
#include <sstream>
#include <cstring>
#include <json/json.h>
#include <winsock2.h>
#include <ws2tcpip.h>
#include <spdlog/spdlog.h>
#include <spdlog/sinks/rotating_file_sink.h>
#include <spdlog/sinks/stdout_color_sinks.h>
#pragma comment(lib, "ws2_32.lib")

#define BUFFER_SIZE 65536  // 增加到64KB以处理大的JSON响应
using namespace std;

MicroBusinessClient::MicroBusinessClient(const string& address, int port) 
    : serverAddress(address), serverPort(port), sockfd(-1), isLoggedIn(false) {
    
    // 初始化当前用户信息
    currentUser.id = 0;
    currentUser.username = "";
    currentUser.email = "";
    currentUser.phoneNumber = "";
    currentUser.role = "";
    currentUser.status = "";
    currentUser.createdAt = "";
    
    // 初始化客户端日志记录器
    try {
        // 确保logs目录存在 - 使用绝对路径
        string logDir = "D:/business_system0/logs";
        string logFile = logDir + "/client.log";
        
        #ifdef _WIN32
        CreateDirectoryA(logDir.c_str(), NULL);
        #else
        mkdir(logDir.c_str(), 0755);
        #endif
        
        // 创建文件日志记录器 - 使用绝对路径
        auto file_sink = make_shared<spdlog::sinks::rotating_file_sink_mt>(
            logFile, 1024*1024*5, 3);
        
        // 设置日志格式
        file_sink->set_pattern("[%Y-%m-%d %H:%M:%S.%e] [%l] [client] %v");
        
        // 创建只输出到文件的日志记录器
        auto logger = make_shared<spdlog::logger>("client", file_sink);
        
        // 设置日志级别
        logger->set_level(spdlog::level::debug);
        logger->flush_on(spdlog::level::info);
        
        // 注册为默认日志记录器
        spdlog::set_default_logger(logger);
        
        spdlog::info("客户端日志系统初始化成功");
        spdlog::debug("日志文件路径: {}", logFile);
        
        // 强制刷新确保日志写入
        logger->flush();
        
        cout << "日志系统初始化完成，日志文件：" << logFile << endl;
        
    } catch (const spdlog::spdlog_ex& ex) {
        cerr << "日志初始化失败: " << ex.what() << endl;
        
        // 备选方案：使用控制台输出
        auto console_sink = make_shared<spdlog::sinks::stdout_color_sink_mt>();
        console_sink->set_pattern("[%Y-%m-%d %H:%M:%S.%e] [%l] [client] %v");
        auto console_logger = make_shared<spdlog::logger>("client", console_sink);
        console_logger->set_level(spdlog::level::debug);
        spdlog::set_default_logger(console_logger);
        
        spdlog::warn("使用控制台日志作为备选方案");
    }
    
    // 初始化WSA
    WSADATA wsaData;
    if (WSAStartup(MAKEWORD(2,2), &wsaData) != 0) {
        spdlog::error("WSAStartup 初始化失败");
        cerr << "WSAStartup failed." << endl;
    } else {
        spdlog::info("WSA网络库初始化成功");
    }
}

MicroBusinessClient::~MicroBusinessClient() {
    spdlog::info("客户端正在关闭...");
    disconnectFromServer();
    WSACleanup();
    spdlog::info("客户端关闭完成");
}

bool MicroBusinessClient::connectToServer() {
    if (sockfd != -1) {
        spdlog::debug("已经连接到服务器，复用现有连接");
        return true;
    }
    
    spdlog::info("正在连接到服务器 {}:{}", serverAddress, serverPort);
    
    sockfd = socket(AF_INET, SOCK_STREAM, 0);
    if (sockfd == INVALID_SOCKET) {
        spdlog::error("创建套接字失败");
        cerr << "连接服务器失败" << endl;
        return false;
    }
    
    struct sockaddr_in server;
    server.sin_family = AF_INET;
    server.sin_port = htons(serverPort);
    
    if (inet_pton(AF_INET, serverAddress.c_str(), &server.sin_addr) <= 0) {
        spdlog::error("服务器地址无效: {}", serverAddress);
        cerr << "服务器地址无效" << endl;
        closesocket(sockfd);
        sockfd = -1;
        return false;
    }
    
    if (connect(sockfd, (struct sockaddr*)&server, sizeof(server)) < 0) {
        spdlog::error("连接服务器失败: {}:{}", serverAddress, serverPort);
        cerr << "连接服务器失败" << endl;
        closesocket(sockfd);
        sockfd = -1;
        return false;
    }
    
    spdlog::info("成功连接到服务器 {}:{}", serverAddress, serverPort);
    return true;
}

bool MicroBusinessClient::disconnectFromServer() {
    if (sockfd != -1) {
        spdlog::info("断开与服务器的连接");
        closesocket(sockfd);
        sockfd = -1;
        isLoggedIn = false;
        sessionId.clear();
        spdlog::debug("连接状态已重置");
        return true;
    }
    return false;
}

bool MicroBusinessClient::sendRequest(const string& request) {
    if (sockfd == -1 && !connectToServer()) {
        spdlog::error("发送请求失败：无法连接到服务器");
        return false;
    }
    
    string fullRequest = request;
    if (!sessionId.empty() && isLoggedIn && request.substr(0, 4) != "1009" && request.substr(0, 4) != "1010") {
        fullRequest = sessionId + ":" + request;
        spdlog::debug("发送带会话ID的请求: {}", request.substr(0, 4));
    } else {
        spdlog::debug("发送请求: {}", request.substr(0, 4));
    }
    
    fullRequest += "\n";
    
    int result = send(sockfd, fullRequest.c_str(), fullRequest.length(), 0);
    if (result < 0) {
        spdlog::error("发送请求失败，断开连接");
        disconnectFromServer();
        return false;
    }
    
    spdlog::debug("请求发送成功，发送字节数: {}", result);
    return true;
}

string MicroBusinessClient::receiveResponse() {
    string fullResponse;
    char buffer[BUFFER_SIZE] = {0};
    
    while (true) {
        int valread = recv(sockfd, buffer, BUFFER_SIZE - 1, 0);
        if (valread <= 0) {
            spdlog::error("接收响应失败，断开连接");
            cout << "与服务器的连接已断开,请重新登录" << endl;
            disconnectFromServer();
            return "";
        }
        
        buffer[valread] = '\0';  // 确保字符串终止
        fullResponse.append(buffer, valread);
        
        // 检查是否包含完整的消息（以换行符结尾）
        size_t newlinePos = fullResponse.find('\n');
        if (newlinePos != string::npos) {
            // 找到完整消息，截取到换行符前
            string response = fullResponse.substr(0, newlinePos);
            
            // 移除可能的回车符
            if (!response.empty() && response.back() == '\r') {
                response.pop_back();
            }
            
            spdlog::debug("收到服务器响应，总字节数: {}", response.length());
            return response;
        }
        
        // 防止无限循环，如果响应过大，记录警告
        if (fullResponse.length() > 1024 * 1024) {  // 1MB限制
            spdlog::warn("响应数据过大，可能存在协议错误");
            break;
        }
    }
    
    // 如果没有找到换行符，返回收到的数据
    if (!fullResponse.empty() && fullResponse.back() == '\r') {
        fullResponse.pop_back();
    }
    
    spdlog::debug("收到服务器响应，总字节数: {}", fullResponse.length());
    return fullResponse;
}

string MicroBusinessClient::parseResponse(const string& response) {
    size_t colonPos = response.find(':');
    if (colonPos == string::npos) {
        return response;
    }
    
    string code = response.substr(0, colonPos);
    string data = response.substr(colonPos + 1);
    
    if (code == "400" || code == "500") {
        return "";
    }
    
    return data;
}

bool MicroBusinessClient::login(const string& username, const string& password) {
    spdlog::info("用户登录请求: {}", username);
    
    string request = "1009:" + username + "," + password;
    if (!sendRequest(request)) {
        spdlog::error("登录请求发送失败: {}", username);
        return false;
    }
    
    string response = receiveResponse();
    
    size_t colonPos = response.find(':');
    if (colonPos != string::npos && response.substr(0, colonPos) == "2009") {
        sessionId = response.substr(colonPos + 1);
        isLoggedIn = true;
        
        // 登录成功后获取用户信息
        getCurrentUserInfo();
        
        string userPrefix = getUserLogPrefix();
        spdlog::info("{} 用户登录成功: {}", userPrefix, username);
        spdlog::debug("获得会话ID: {}", sessionId.substr(0, 8) + "...");
        return true;
    }
    
    spdlog::warn("用户登录失败: {}", username);
    return false;
}

bool MicroBusinessClient::registerUser(const string& username, const string& password, const string& email) {
    spdlog::info("用户注册请求: {}, 邮箱: {}", username, email);
    
    string request = "1010:" + username + "," + password + "," + email;
    if (!sendRequest(request)) {
        spdlog::error("注册请求发送失败: {}", username);
        return false;
    }
    
    string response = receiveResponse();
    
    size_t colonPos = response.find(':');
    if (colonPos != string::npos && response.substr(0, colonPos) == "2010") {
        spdlog::info("用户注册成功: {}", username);
        return true;
    }
    
    spdlog::warn("用户注册失败: {}", username);
    return false;
}

void MicroBusinessClient::logout() {
    if (isLoggedIn) {
        string userPrefix = getUserLogPrefix();
        spdlog::info("{} 用户注销登录", userPrefix);
        
        isLoggedIn = false;
        sessionId.clear();
        
        // 清空用户信息
        currentUser.id = 0;
        currentUser.username = "";
        currentUser.email = "";
        currentUser.phoneNumber = "";
        currentUser.role = "";
        currentUser.status = "";
        currentUser.createdAt = "";
    }
}

vector<Product> MicroBusinessClient::getProductList() {
    string userPrefix = getUserLogPrefix();
    spdlog::debug("{} 获取商品列表请求", userPrefix);
    vector<Product> products;
    
    if (!sendRequest("1001:")) {
        spdlog::error("{} 获取商品列表请求发送失败", userPrefix);
        return products;
    }
    
    string response = receiveResponse();
    if (response.empty()) {
        spdlog::warn("{} 获取商品列表响应为空", userPrefix);
        return products;
    }
    
    spdlog::debug("收到原始响应: {}", response.substr(0, 200) + (response.length() > 200 ? "..." : ""));
    
    string data = parseResponse(response);
    
    if (data.empty()) {
        spdlog::warn("解析后的商品列表响应为空");
        return products;
    }
    
    spdlog::debug("解析后的JSON数据长度: {}", data.length());
    spdlog::debug("JSON数据前200字符: {}", data.substr(0, 200) + (data.length() > 200 ? "..." : ""));
    
    Json::Value root;
    Json::Reader reader;
    
    if (reader.parse(data, root)) {
        spdlog::debug("JSON解析成功，商品数量: {}", root.size());
        
        for (const auto& productJson : root) {
            Product product;
            try {
                product.id = productJson["id"].asInt();
                product.name = productJson["name"].asString();
                product.price = productJson["price"].asDouble();
                product.stock = productJson["stock"].asInt();
                product.description = productJson["description"].asString();
                product.category = productJson["category"].asString();
                product.imageUrl = productJson["image_url"].asString();
                products.push_back(product);
                // spdlog::debug("成功解析商品: {} (ID: {})", product.name, product.id);
            } catch (const exception& e) {
                spdlog::error("解析商品JSON时出错: {}", e.what());
                continue;
            }
        }
        spdlog::info("成功获取商品列表，商品数量: {}", products.size());
    } else {
        spdlog::error("解析商品列表JSON数据失败");
        spdlog::error("JSON解析错误: {}", reader.getFormattedErrorMessages());
        spdlog::debug("失败的JSON数据: {}", data);
    }
    
    return products;
}

vector<Product> MicroBusinessClient::getProductsByCategory(const string& category) {
    spdlog::debug("获取分类商品列表请求: {}", category);
    vector<Product> products;
    
    string request = "1008:" + category;
    if (!sendRequest(request)) {
        spdlog::error("获取分类商品请求发送失败: {}", category);
        return products;
    }
    
    string response = receiveResponse();
    string data = parseResponse(response);
    
    if (data.empty()) {
        spdlog::warn("获取分类商品响应为空: {}", category);
        return products;
    }
    
    Json::Value root;
    Json::Reader reader;
    
    if (reader.parse(data, root)) {
        for (const auto& productJson : root) {
            Product product;
            product.id = productJson["id"].asInt();
            product.name = productJson["name"].asString();
            product.price = productJson["price"].asDouble();
            product.stock = productJson["stock"].asInt();
            product.description = productJson["description"].asString();
            product.category = productJson["category"].asString();
            product.imageUrl = productJson["imageUrl"].asString();
            
            products.push_back(product);
        }
        spdlog::info("成功获取分类商品列表: {}, 商品数量: {}", category, products.size());
    } else {
        spdlog::error("解析分类商品JSON数据失败: {}", category);
    }
    
    return products;
}

vector<string> MicroBusinessClient::getCategories() {
    spdlog::debug("获取商品分类列表请求");
    vector<string> categories;
    
    if (!sendRequest("1007:")) {
        spdlog::error("获取分类列表请求发送失败");
        return categories;
    }
    
    string response = receiveResponse();
    string data = parseResponse(response);
    
    if (data.empty()) {
        spdlog::warn("获取分类列表响应为空");
        return categories;
    }
    
    Json::Value root;
    Json::Reader reader;
    
    if (reader.parse(data, root)) {
        for (const auto& category : root) {
            categories.push_back(category.asString());
        }
        spdlog::info("成功获取分类列表，分类数量: {}", categories.size());
    } else {
        spdlog::error("解析分类列表JSON数据失败");
    }
    
    return categories;
}

bool MicroBusinessClient::addToCart(int productId) {
    string userPrefix = getUserLogPrefix();
    spdlog::info("{} 添加商品到购物车: 商品ID {}", userPrefix, productId);
    
    string request = "1002:" + to_string(productId);
    if (!sendRequest(request)) {
        spdlog::error("{} 添加购物车请求发送失败: 商品ID {}", userPrefix, productId);
        return false;
    }
    
    string response = receiveResponse();
    
    size_t colonPos = response.find(':');
    if (colonPos != string::npos) {
        string responseCode = response.substr(0, colonPos);
        if (responseCode == "2002") {
            spdlog::info("{} 商品添加到购物车成功: 商品ID {}", userPrefix, productId);
            return true;
        } else {
            spdlog::warn("{} 商品添加到购物车失败: 商品ID {}, 响应码: {}", userPrefix, productId, responseCode);
        }
    }
    
    return false;
}

vector<CartItem> MicroBusinessClient::getCart() {
    string userPrefix = getUserLogPrefix();
    spdlog::debug("{} 获取购物车内容请求", userPrefix);
    vector<CartItem> cartItems;
    
    if (!sendRequest("1003:")) {
        spdlog::error("{} 获取购物车请求发送失败", userPrefix);
        return cartItems;
    }
    
    string response = receiveResponse();
    
    if (response.empty()) {
        spdlog::warn("获取购物车响应为空");
        return cartItems;
    }
    
    size_t colonPos = response.find(':');
    if (colonPos == string::npos) {
        spdlog::error("购物车响应格式错误");
        return cartItems;
    }
    
    string responseCode = response.substr(0, colonPos);
    string data = response.substr(colonPos + 1);
    
    if (responseCode != "2003" || data.empty()) {
        spdlog::warn("获取购物车失败，响应码: {}", responseCode);
        return cartItems;
    }
    
    Json::Value root;
    Json::Reader reader;
    
    if (reader.parse(data, root) && root.isObject()) {
        if (root.isMember("items") && root["items"].isArray()) {
            const Json::Value& items = root["items"];
            
            for (const auto& itemJson : items) {
                CartItem item;
                
                if (itemJson.isMember("product") && itemJson["product"].isObject()) {
                    const Json::Value& product = itemJson["product"];
                    item.productId = product["id"].asInt();
                    item.productName = product["name"].asString();
                    item.price = product["price"].asDouble();
                }
                
                item.quantity = itemJson["quantity"].asInt();
                item.subtotal = item.price * item.quantity;
                
                cartItems.push_back(item);
            }
            spdlog::info("成功获取购物车内容，商品数量: {}", cartItems.size());
        }
    } else {
        spdlog::error("解析购物车JSON数据失败");
    }
    
    return cartItems;
}

bool MicroBusinessClient::updateCartItem(int productId, int quantity) {
    spdlog::info("更新购物车商品: 商品ID {}, 数量 {}", productId, quantity);
    
    string request = "1004:" + to_string(productId) + "," + to_string(quantity);
    if (!sendRequest(request)) {
        spdlog::error("更新购物车请求发送失败: 商品ID {}", productId);
        return false;
    }
    
    string response = receiveResponse();
    
    size_t colonPos = response.find(':');
    if (colonPos != string::npos && response.substr(0, colonPos) == "2004") {
        spdlog::info("购物车商品更新成功: 商品ID {}", productId);
        return true;
    }
    
    spdlog::warn("购物车商品更新失败: 商品ID {}", productId);
    return false;
}

bool MicroBusinessClient::removeFromCart(int productId) {
    spdlog::info("从购物车移除商品: 商品ID {}", productId);
    
    string request = "1005:" + to_string(productId);
    if (!sendRequest(request)) {
        spdlog::error("移除购物车商品请求发送失败: 商品ID {}", productId);
        return false;
    }
    
    string response = receiveResponse();
    
    size_t colonPos = response.find(':');
    if (colonPos != string::npos && response.substr(0, colonPos) == "2005") {
        spdlog::info("商品从购物车移除成功: 商品ID {}", productId);
        return true;
    }
    
    spdlog::warn("商品从购物车移除失败: 商品ID {}", productId);
    return false;
}

Order MicroBusinessClient::checkout() {
    string userPrefix = getUserLogPrefix();
    spdlog::info("{} 开始结算购物车", userPrefix);
    Order order;
    
    if (!sendRequest("1006:")) {
        spdlog::error("{} 结算请求发送失败", userPrefix);
        return order;
    }
    
    string response = receiveResponse();
    string data = parseResponse(response);
    
    if (data.empty()) {
        spdlog::warn("结算响应为空");
        return order;
    }
    
    Json::Value root;
    Json::Reader reader;
    
    if (reader.parse(data, root)) {
        order.id = root["id"].asInt();
        order.totalAmount = root["totalAmount"].asDouble();
        order.discountAmount = root["discountAmount"].asDouble();
        order.finalAmount = root["finalAmount"].asDouble();
        order.status = root["status"].asString();
        
        for (const auto& itemJson : root["items"]) {
            OrderItem item;
            item.productId = itemJson["productId"].asInt();
            item.productName = itemJson["productName"].asString();
            item.price = itemJson["price"].asDouble();
            item.quantity = itemJson["quantity"].asInt();
            
            order.items.push_back(item);
        }
        
        spdlog::info("结算成功，订单ID: {}, 最终金额: {}", order.id, order.finalAmount);
    } else {
        spdlog::error("解析结算响应JSON数据失败");
    }
    
    return order;
}

Order MicroBusinessClient::checkoutSelected(const map<int, int>& selectedItems) {
    spdlog::info("开始选择性结算，选择商品数量: {}", selectedItems.size());
    Order order;
    
    if (selectedItems.empty()) {
        spdlog::warn("选择性结算失败：未选择任何商品");
        return order;
    }
    
    // 构建请求数据：productId1:quantity1,productId2:quantity2,...
    string requestData;
    bool first = true;
    for (const auto& item : selectedItems) {
        if (!first) {
            requestData += ",";
        }
        requestData += to_string(item.first) + ":" + to_string(item.second);
        first = false;
        spdlog::debug("选择商品: ID={}, 数量={}", item.first, item.second);
    }
    
    string request = "1011:" + requestData;
    spdlog::debug("发送选择性结算请求，数据: {}", requestData);
    
    if (!sendRequest(request)) {
        spdlog::error("选择性结算请求发送失败");
        return order;
    }
    
    string response = receiveResponse();
    
    if (response.empty()) {
        spdlog::warn("选择性结算响应为空");
        return order;
    }
    
    size_t colonPos = response.find(':');
    if (colonPos == string::npos) {
        spdlog::error("选择性结算响应格式错误");
        return order;
    }
    
    string responseCode = response.substr(0, colonPos);
    string data = response.substr(colonPos + 1);
    
    if (responseCode != "2006") {
        spdlog::warn("选择性结算失败，响应码: {}, 错误信息: {}", responseCode, data);
        return order;
    }
    
    if (data.empty()) {
        spdlog::warn("选择性结算响应数据为空");
        return order;
    }
    
    Json::Value root;
    Json::Reader reader;
    
    if (reader.parse(data, root)) {
        order.id = root["id"].asInt();
        order.totalAmount = root["totalAmount"].asDouble();
        order.discountAmount = root["discountAmount"].asDouble();
        order.finalAmount = root["finalAmount"].asDouble();
        order.status = root["status"].asString();
        
        if (root.isMember("items") && root["items"].isArray()) {
            for (const auto& itemJson : root["items"]) {
                OrderItem item;
                item.productId = itemJson["productId"].asInt();
                item.productName = itemJson["productName"].asString();
                item.price = itemJson["price"].asDouble();
                item.quantity = itemJson["quantity"].asInt();
                
                order.items.push_back(item);
            }
        }
        
        spdlog::info("选择性结算成功，订单ID: {}, 最终金额: {}, 订单项数量: {}", 
                    order.id, order.finalAmount, order.items.size());
    } else {
        spdlog::error("解析选择性结算响应JSON数据失败");
    }
    
    return order;
}

AdminOperationResult MicroBusinessClient::setDiscountStrategy(double discountRate) {
    string userPrefix = getUserLogPrefix();
    spdlog::info("{} 设置全场折扣策略: 折扣率 {}", userPrefix, discountRate);
    AdminOperationResult result;
    result.success = false;
    
    if (discountRate < 0 || discountRate > 1) {
        result.message = "折扣率必须在0-1之间";
        spdlog::warn("{} 设置折扣策略失败: {}", userPrefix, result.message);
        return result;
    }
    
    string request = "1012:" + to_string(discountRate);
    if (!sendRequest(request)) {
        result.message = "请求发送失败";
        spdlog::error("{} 设置折扣策略请求发送失败", userPrefix);
        return result;
    }
    
    string response = receiveResponse();
    if (response.empty()) {
        result.message = "服务器无响应";
        spdlog::warn("设置折扣策略响应为空");
        return result;
    }
    
    size_t colonPos = response.find(':');
    if (colonPos != string::npos) {
        string responseCode = response.substr(0, colonPos);
        string message = response.substr(colonPos + 1);
        
        if (responseCode == "2012") {
            result.success = true;
            result.message = message;
            spdlog::info("设置折扣策略成功: {}", message);
        } else {
            result.message = message;
            spdlog::warn("设置折扣策略失败: {}", message);
        }
    }
    
    return result;
}

AdminOperationResult MicroBusinessClient::setFullReductionStrategy(double threshold, double reduction) {
    spdlog::info("设置满减策略: 满 {} 减 {}", threshold, reduction);
    AdminOperationResult result;
    result.success = false;
    
    if (threshold <= 0 || reduction <= 0) {
        result.message = "门槛金额和减免金额必须大于0";
        spdlog::warn("设置满减策略失败: {}", result.message);
        return result;
    }
    
    if (reduction >= threshold) {
        result.message = "减免金额必须小于满减门槛";
        spdlog::warn("设置满减策略失败: {}", result.message);
        return result;
    }
    
    string request = "1013:" + to_string(threshold) + "," + to_string(reduction);
    if (!sendRequest(request)) {
        result.message = "请求发送失败";
        spdlog::error("设置满减策略请求发送失败");
        return result;
    }
    
    string response = receiveResponse();
    if (response.empty()) {
        result.message = "服务器无响应";
        spdlog::warn("设置满减策略响应为空");
        return result;
    }
    
    size_t colonPos = response.find(':');
    if (colonPos != string::npos) {
        string responseCode = response.substr(0, colonPos);
        string message = response.substr(colonPos + 1);
        
        if (responseCode == "2013") {
            result.success = true;
            result.message = message;
            spdlog::info("设置满减策略成功: {}", message);
        } else {
            result.message = message;
            spdlog::warn("设置满减策略失败: {}", message);
        }
    }
    
    return result;
}

AdminOperationResult MicroBusinessClient::setSecondItemDiscountStrategy(double discountRate) {
    spdlog::info("设置第二件折扣策略: 折扣率 {}", discountRate);
    AdminOperationResult result;
    result.success = false;
    
    if (discountRate < 0 || discountRate > 1) {
        result.message = "折扣率必须在0-1之间";
        spdlog::warn("设置第二件折扣策略失败: {}", result.message);
        return result;
    }
    
    string request = "1014:" + to_string(discountRate);
    if (!sendRequest(request)) {
        result.message = "请求发送失败";
        spdlog::error("设置第二件折扣策略请求发送失败");
        return result;
    }
    
    string response = receiveResponse();
    if (response.empty()) {
        result.message = "服务器无响应";
        spdlog::warn("设置第二件折扣策略响应为空");
        return result;
    }
    
    size_t colonPos = response.find(':');
    if (colonPos != string::npos) {
        string responseCode = response.substr(0, colonPos);
        string message = response.substr(colonPos + 1);
        
        if (responseCode == "2014") {
            result.success = true;
            result.message = message;
            spdlog::info("设置第二件折扣策略成功: {}", message);
        } else {
            result.message = message;
            spdlog::warn("设置第二件折扣策略失败: {}", message);
        }
    }
    
    return result;
}

AdminOperationResult MicroBusinessClient::clearPromotion() {
    spdlog::info("清除促销策略");
    AdminOperationResult result;
    result.success = false;
    
    if (!sendRequest("1015:")) {
        result.message = "请求发送失败";
        spdlog::error("清除促销策略请求发送失败");
        return result;
    }
    
    string response = receiveResponse();
    if (response.empty()) {
        result.message = "服务器无响应";
        spdlog::warn("清除促销策略响应为空");
        return result;
    }
    
    size_t colonPos = response.find(':');
    if (colonPos != string::npos) {
        string responseCode = response.substr(0, colonPos);
        string message = response.substr(colonPos + 1);
        
        if (responseCode == "2015") {
            result.success = true;
            result.message = message;
            spdlog::info("清除促销策略成功: {}", message);
        } else {
            result.message = message;
            spdlog::warn("清除促销策略失败: {}", message);
        }
    }
    
    return result;
}

PromotionInfo MicroBusinessClient::getCurrentPromotionInfo() {
    spdlog::debug("获取当前促销信息");
    PromotionInfo info;
    info.canManage = false;
    
    if (!sendRequest("1016:")) {
        spdlog::error("获取促销信息请求发送失败");
        info.strategyName = "获取失败";
        info.strategyDescription = "请求发送失败";
        return info;
    }
    
    string response = receiveResponse();
    if (response.empty()) {
        spdlog::warn("获取促销信息响应为空");
        info.strategyName = "获取失败";
        info.strategyDescription = "服务器无响应";
        return info;
    }
    
    size_t colonPos = response.find(':');
    if (colonPos != string::npos) {
        string responseCode = response.substr(0, colonPos);
        string data = response.substr(colonPos + 1);
        
        if (responseCode == "2016" && !data.empty()) {
            Json::Value root;
            Json::Reader reader;
            
            if (reader.parse(data, root)) {
                info.strategyName = root.get("strategyName", "未知").asString();
                info.strategyDescription = root.get("strategyDescription", "无描述").asString();
                info.canManage = root.get("canManage", false).asBool();
                
                spdlog::info("获取促销信息成功: {}", info.strategyName);
            } else {
                spdlog::error("解析促销信息JSON失败");
                info.strategyName = "解析失败";
                info.strategyDescription = "JSON格式错误";
            }
        } else {
            spdlog::warn("获取促销信息失败: {}", data);
            info.strategyName = "获取失败";
            info.strategyDescription = data;
        }
    }
    
    return info;
}

bool MicroBusinessClient::isConnected() const {
    return sockfd != -1;
}

bool MicroBusinessClient::hasActiveSession() const {
    return isLoggedIn && !sessionId.empty();
}

DatabaseStats MicroBusinessClient::getDatabaseStats() {
    spdlog::info("获取数据库统计信息");
    DatabaseStats stats;
    
    if (!sendRequest("1017:")) {
        spdlog::error("获取数据库统计信息请求发送失败");
        return stats;
    }
    
    string response = receiveResponse();
    if (response.empty()) {
        spdlog::warn("获取数据库统计信息响应为空");
        return stats;
    }
    
    size_t colonPos = response.find(':');
    if (colonPos != string::npos) {
        string responseCode = response.substr(0, colonPos);
        string data = response.substr(colonPos + 1);
        
        if (responseCode == "2017" && !data.empty()) {
            Json::Value root;
            Json::Reader reader;
            
            if (reader.parse(data, root)) {
                stats.totalUsers = root.get("totalUsers", 0).asInt();
                stats.adminUsers = root.get("adminUsers", 0).asInt();
                stats.totalProducts = root.get("totalProducts", 0).asInt();
                stats.totalStock = root.get("totalStock", 0).asInt();
                stats.totalOrders = root.get("totalOrders", 0).asInt();
                stats.totalRevenue = root.get("totalRevenue", 0.0).asDouble();
                
                // 解析分类统计
                if (root.isMember("categoryStats") && root["categoryStats"].isObject()) {
                    const Json::Value& categoryStats = root["categoryStats"];
                    for (const auto& key : categoryStats.getMemberNames()) {
                        stats.categoryStats[key] = categoryStats[key].asInt();
                    }
                }
                
                // 解析订单状态统计
                if (root.isMember("orderStatusStats") && root["orderStatusStats"].isObject()) {
                    const Json::Value& orderStatusStats = root["orderStatusStats"];
                    for (const auto& key : orderStatusStats.getMemberNames()) {
                        stats.orderStatusStats[key] = orderStatusStats[key].asInt();
                    }
                }
                
                spdlog::info("获取数据库统计信息成功");
            } else {
                spdlog::error("解析数据库统计信息JSON失败");
            }
        } else {
            spdlog::warn("获取数据库统计信息失败: {}", data);
        }
    }
    
    return stats;
}

vector<UserInfo> MicroBusinessClient::getRecentUsers(int limit) {
    spdlog::info("获取最近用户列表，限制数量: {}", limit);
    vector<UserInfo> users;
    
    string request = "1018:" + to_string(limit);
    if (!sendRequest(request)) {
        spdlog::error("获取用户列表请求发送失败");
        return users;
    }
    
    string response = receiveResponse();
    if (response.empty()) {
        spdlog::warn("获取用户列表响应为空");
        return users;
    }
    
    size_t colonPos = response.find(':');
    if (colonPos != string::npos) {
        string responseCode = response.substr(0, colonPos);
        string data = response.substr(colonPos + 1);
        
        if (responseCode == "2018" && !data.empty()) {
            Json::Value root;
            Json::Reader reader;
            
            if (reader.parse(data, root) && root.isArray()) {
                for (const auto& userJson : root) {
                    UserInfo user;
                    user.id = userJson.get("id", 0).asInt();
                    user.username = userJson.get("username", "").asString();
                    user.email = userJson.get("email", "").asString();
                    user.role = userJson.get("role", "").asString();
                    user.status = userJson.get("status", "").asString();
                    user.createdAt = userJson.get("createdAt", "").asString();
                    user.lastLoginAt = userJson.get("lastLoginAt", "从未登录").asString();
                    user.daysSinceLogin = userJson.get("daysSinceLogin", -1).asInt();
                    user.activityStatus = userJson.get("activityStatus", "未知").asString();
                    user.loginCount = userJson.get("loginCount", 0).asInt();
                    
                    users.push_back(user);
                }
                spdlog::info("获取用户列表成功，用户数量: {}", users.size());
            } else {
                spdlog::error("解析用户列表JSON失败");
            }
        } else {
            spdlog::warn("获取用户列表失败: {}", data);
        }
    }
    
    return users;
}

vector<UserInfo> MicroBusinessClient::getUserManagementInfo(int limit) {
    spdlog::info("获取用户管理信息，限制数量: {}", limit);
    vector<UserInfo> users;
    
    string request = "1021:" + to_string(limit);
    if (!sendRequest(request)) {
        spdlog::error("获取用户管理信息请求发送失败");
        return users;
    }
    
    string response = receiveResponse();
    if (response.empty()) {
        spdlog::warn("获取用户管理信息响应为空");
        return users;
    }
    
    size_t colonPos = response.find(':');
    if (colonPos != string::npos) {
        string responseCode = response.substr(0, colonPos);
        string data = response.substr(colonPos + 1);
        
        if (responseCode == "2021" && !data.empty()) {
            Json::Value root;
            Json::Reader reader;
            
            if (reader.parse(data, root) && root.isArray()) {
                for (const auto& userJson : root) {
                    UserInfo user;
                    user.id = userJson.get("id", 0).asInt();
                    user.username = userJson.get("username", "").asString();
                    user.email = userJson.get("email", "").asString();
                    user.role = userJson.get("role", "").asString();
                    user.status = userJson.get("status", "").asString();
                    user.createdAt = userJson.get("createdAt", "").asString();
                    user.lastLoginAt = userJson.get("lastLoginAt", "从未登录").asString();
                    user.daysSinceLogin = userJson.get("daysSinceLogin", -1).asInt();
                    user.activityStatus = userJson.get("activityStatus", "未知").asString();
                    user.loginCount = userJson.get("loginCount", 0).asInt();
                    
                    users.push_back(user);
                }
                spdlog::info("获取用户管理信息成功，用户数量: {}", users.size());
            } else {
                spdlog::error("解析用户管理信息JSON失败");
            }
        } else {
            spdlog::warn("获取用户管理信息失败: {}", data);
        }
    }
    
    return users;
}

vector<ProductSalesInfo> MicroBusinessClient::getPopularProducts(int limit) {
    spdlog::info("获取热门商品列表，限制数量: {}", limit);
    vector<ProductSalesInfo> products;
    
    string request = "1019:" + to_string(limit);
    if (!sendRequest(request)) {
        spdlog::error("获取商品列表请求发送失败");
        return products;
    }
    
    string response = receiveResponse();
    if (response.empty()) {
        spdlog::warn("获取商品列表响应为空");
        return products;
    }
    
    size_t colonPos = response.find(':');
    if (colonPos != string::npos) {
        string responseCode = response.substr(0, colonPos);
        string data = response.substr(colonPos + 1);
        
        if (responseCode == "2019" && !data.empty()) {
            Json::Value root;
            Json::Reader reader;
            
            if (reader.parse(data, root) && root.isArray()) {
                for (const auto& productJson : root) {
                    ProductSalesInfo product;
                    product.id = productJson.get("id", 0).asInt();
                    product.name = productJson.get("name", "").asString();
                    product.price = productJson.get("price", 0.0).asDouble();
                    product.stock = productJson.get("stock", 0).asInt();
                    product.category = productJson.get("category", "").asString();
                    product.totalSold = productJson.get("totalSold", 0).asInt();
                    
                    products.push_back(product);
                }
                spdlog::info("获取商品列表成功，商品数量: {}", products.size());
            } else {
                spdlog::error("解析商品列表JSON失败");
            }
        } else {
            spdlog::warn("获取商品列表失败: {}", data);
        }
    }
    
    return products;
}

UserInfo MicroBusinessClient::getCurrentUserInfo() {
    spdlog::debug("获取当前用户信息");
    
    if (!sendRequest("1020:")) {
        spdlog::error("获取当前用户信息请求发送失败");
        return currentUser;
    }
    
    string response = receiveResponse();
    if (response.empty()) {
        spdlog::warn("获取当前用户信息响应为空");
        return currentUser;
    }
    
    size_t colonPos = response.find(':');
    if (colonPos != string::npos) {
        string responseCode = response.substr(0, colonPos);
        string data = response.substr(colonPos + 1);
        
        if (responseCode == "2020" && !data.empty()) {
            Json::Value root;
            Json::Reader reader;
            
            if (reader.parse(data, root)) {
                currentUser.id = root.get("id", 0).asInt();
                currentUser.username = root.get("username", "").asString();
                currentUser.email = root.get("email", "").asString();
                currentUser.phoneNumber = root.get("phoneNumber", "").asString();
                currentUser.role = root.get("role", "user").asString();
                currentUser.status = root.get("status", "active").asString();
                currentUser.createdAt = root.get("createdAt", "").asString();
                
                spdlog::info("获取当前用户信息成功: 用户名={}, 电话={}", 
                           currentUser.username, currentUser.phoneNumber);
            } else {
                spdlog::error("解析当前用户信息JSON失败");
            }
        } else {
            spdlog::warn("获取当前用户信息失败: {}", data);
        }
    }
    
    return currentUser;
}

string MicroBusinessClient::getUserLogPrefix() const {
    if (isLoggedIn && !currentUser.username.empty()) {
        if (!currentUser.phoneNumber.empty()) {
            return "[用户" + currentUser.phoneNumber + "(" + currentUser.username + ")]";
        } else {
            return "[用户" + currentUser.username + "]";
        }
    }
    return "[未登录用户]";
}

std::string MicroBusinessClient::getSessionId() const {
    return sessionId;
}