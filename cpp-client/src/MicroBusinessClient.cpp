#include "MicroBusinessClient.h"
#include <iostream>
#include <sstream>
#include <cstring>
#include <json/json.h> // 假设使用jsoncpp库处理JSON数据
#include <winsock2.h>
#include <ws2tcpip.h>
#pragma comment(lib, "ws2_32.lib")

#define BUFFER_SIZE 4096

MicroBusinessClient::MicroBusinessClient(const std::string& address, int port) 
    : serverAddress(address), serverPort(port), sockfd(-1), isLoggedIn(false) {
    // 初始化WSA
    WSADATA wsaData;
    if (WSAStartup(MAKEWORD(2,2), &wsaData) != 0) {
        std::cerr << "WSAStartup failed." << std::endl;
    }
}

MicroBusinessClient::~MicroBusinessClient() {
    disconnectFromServer();
    WSACleanup(); // 添加WSA清理
}

bool MicroBusinessClient::connectToServer() {
    if (sockfd != -1) {
        std::cout << "Already connected to server." << std::endl;
        return true;
    }
    
    // 创建socket
    sockfd = socket(AF_INET, SOCK_STREAM, 0);
    if (sockfd == INVALID_SOCKET) {
        std::cerr << "Failed to create socket." << std::endl;
        return false;
    }
    
    // 设置服务器地址
    struct sockaddr_in server;
    server.sin_family = AF_INET;
    server.sin_port = htons(serverPort);
    
    if (inet_pton(AF_INET, serverAddress.c_str(), &server.sin_addr) <= 0) {
        std::cerr << "Invalid address/Address not supported." << std::endl;
        closesocket(sockfd);
        sockfd = -1;
        return false;
    }
    
    // 连接服务器
    if (connect(sockfd, (struct sockaddr*)&server, sizeof(server)) < 0) {
        std::cerr << "Connection failed." << std::endl;
        closesocket(sockfd);
        sockfd = -1;
        return false;
    }
    
    std::cout << "Connected to server successfully." << std::endl;
    return true;
}

bool MicroBusinessClient::disconnectFromServer() {
    if (sockfd != -1) {
        closesocket(sockfd);
        sockfd = -1;
        isLoggedIn = false;
        sessionId.clear();
        std::cout << "Disconnected from server." << std::endl;
        return true;
    }
    return false;
}

bool MicroBusinessClient::sendRequest(const std::string& request) {
    if (sockfd == -1 && !connectToServer()) {
        return false;
    }
    
    // 修改：只有在已登录状态下才添加sessionId前缀，且登录请求不需要sessionId
    std::string fullRequest = request;
    if (!sessionId.empty() && isLoggedIn && request.substr(0, 4) != "1009" && request.substr(0, 4) != "1010") {
        fullRequest = sessionId + ":" + request;
    }
    
    // 添加换行符，因为Java服务器使用readLine()
    fullRequest += "\n";
    
    int result = send(sockfd, fullRequest.c_str(), fullRequest.length(), 0);
    if (result < 0) {
        std::cerr << "Send failed. Error: " << WSAGetLastError() << std::endl;
        disconnectFromServer();
        return false;
    }
    
    return true;
}

std::string MicroBusinessClient::receiveResponse() {
    char buffer[BUFFER_SIZE] = {0};
    
    int valread = recv(sockfd, buffer, BUFFER_SIZE, 0);
    if (valread <= 0) {
        if (valread == 0) {
            std::cerr << "Server closed connection." << std::endl;
        } else {
            std::cerr << "Read failed. Error: " << WSAGetLastError() << std::endl;
        }
        disconnectFromServer();
        return "";
    }
    
    std::string response(buffer, valread);
    // 移除换行符
    if (!response.empty() && response.back() == '\n') {
        response.pop_back();
    }
    if (!response.empty() && response.back() == '\r') {
        response.pop_back();
    }
    
    return response;
}

std::string MicroBusinessClient::parseResponse(const std::string& response) {
    // 简单的响应解析，根据协议格式提取数据部分
    size_t colonPos = response.find(':');
    if (colonPos == std::string::npos) {
        return response;
    }
    
    std::string code = response.substr(0, colonPos);
    std::string data = response.substr(colonPos + 1);
    
    if (code == "400" || code == "500") {
        std::cerr << "Error: " << data << std::endl;
        return "";
    }
    
    return data;
}

bool MicroBusinessClient::login(const std::string& username, const std::string& password) {
    // 修改请求格式，添加分隔符
    std::string request = "1009:" + username + "," + password;
    if (!sendRequest(request)) {
        return false;
    }
    
    std::string response = receiveResponse();
    
    // 直接解析原始响应，不要先调用parseResponse
    size_t colonPos = response.find(':');
    if (colonPos != std::string::npos && response.substr(0, colonPos) == "2009") {
        sessionId = response.substr(colonPos + 1);
        isLoggedIn = true;
        std::cout << "Login successful. Session ID: " << sessionId << std::endl;
        return true;
    }
    
    // 检查错误响应
    std::string data = parseResponse(response);
    return false;
}

bool MicroBusinessClient::registerUser(const std::string& username, const std::string& password, const std::string& email) {
    // 修复：添加冒号分隔符
    std::string request = "1010:" + username + "," + password + "," + email;
    if (!sendRequest(request)) {
        return false;
    }
    
    std::string response = receiveResponse();
    
    // 假设响应格式为 "2010:success message"
    size_t colonPos = response.find(':');
    if (colonPos != std::string::npos && response.substr(0, colonPos) == "2010") {
        std::cout << "Registration successful: " << response.substr(colonPos + 1) << std::endl;
        return true;
    }
    
    std::string data = parseResponse(response);
    return false;
}

void MicroBusinessClient::logout() {
    isLoggedIn = false;
    sessionId.clear();
    std::cout << "Logged out." << std::endl;
}

std::vector<Product> MicroBusinessClient::getProductList() {
    std::vector<Product> products;
    
    // 修复：添加冒号分隔符
    if (!sendRequest("1001:")) {
        return products;
    }
    
    std::string response = receiveResponse();
    std::string data = parseResponse(response);
    
    if (data.empty()) {
        return products;
    }
    
    // 解析JSON格式的商品数据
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
    }
    
    return products;
}

std::vector<Product> MicroBusinessClient::getProductsByCategory(const std::string& category) {
    std::vector<Product> products;
    
    // 修复：添加冒号分隔符
    std::string request = "1008:" + category;
    if (!sendRequest(request)) {
        return products;
    }
    
    std::string response = receiveResponse();
    std::string data = parseResponse(response);
    
    if (data.empty()) {
        return products;
    }
    
    // 解析JSON格式的商品数据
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
    }
    
    return products;
}

std::vector<std::string> MicroBusinessClient::getCategories() {
    std::vector<std::string> categories;
    
    // 修复：添加冒号分隔符
    if (!sendRequest("1007:")) {
        return categories;
    }
    
    std::string response = receiveResponse();
    std::string data = parseResponse(response);
    
    if (data.empty()) {
        return categories;
    }
    
    // 解析JSON格式的分类数据
    Json::Value root;
    Json::Reader reader;
    
    if (reader.parse(data, root)) {
        for (const auto& category : root) {
            categories.push_back(category.asString());
        }
    }
    
    return categories;
}

bool MicroBusinessClient::addToCart(int productId) {
    std::string request = "1002:" + std::to_string(productId);
    if (!sendRequest(request)) {
        return false;
    }
    
    std::string response = receiveResponse();
    std::cout << "添加商品响应: [" << response << "]" << std::endl;
    
    // 检查响应格式
    size_t colonPos = response.find(':');
    if (colonPos != std::string::npos) {
        std::string responseCode = response.substr(0, colonPos);
        std::string message = response.substr(colonPos + 1);
        
        if (responseCode == "2002") {
            std::cout << "商品已添加到购物车: " << message << std::endl;
            return true;
        } else {
            std::cout << "添加失败，错误码: " << responseCode << ", 消息: " << message << std::endl;
            return false;
        }
    }
    
    std::cout << "响应格式错误: " << response << std::endl;
    return false;
}

std::vector<CartItem> MicroBusinessClient::getCart() {
    std::vector<CartItem> cartItems;
    
    try {
        std::cout << "发送获取购物车请求..." << std::endl;
        
        if (!sendRequest("1003:")) {
            std::cout << "发送请求失败" << std::endl;
            return cartItems;
        }
        
        std::string response = receiveResponse();
        std::cout << "收到原始响应: [" << response << "]" << std::endl;
        
        if (response.empty()) {
            std::cout << "收到空响应" << std::endl;
            return cartItems;
        }
        
        // 检查响应代码
        size_t colonPos = response.find(':');
        if (colonPos == std::string::npos) {
            std::cout << "响应格式错误，没有找到分隔符" << std::endl;
            return cartItems;
        }
        
        std::string responseCode = response.substr(0, colonPos);
        std::string data = response.substr(colonPos + 1);
        
        std::cout << "响应代码: [" << responseCode << "]" << std::endl;
        std::cout << "响应数据: [" << data << "]" << std::endl;
        
        // 检查是否是成功响应
        if (responseCode != "2003") {
            std::cout << "服务器返回错误: " << data << std::endl;
            return cartItems;
        }
        
        if (data.empty()) {
            std::cout << "购物车数据为空" << std::endl;
            return cartItems;
        }
        
        // 解析JSON格式的购物车数据
        Json::Value root;
        Json::Reader reader;
        
        if (reader.parse(data, root)) {
            std::cout << "JSON解析成功" << std::endl;
            
            // 修复：购物车返回的是对象，不是数组
            if (root.isObject()) {
                // 检查是否有items字段
                if (root.isMember("items") && root["items"].isArray()) {
                    const Json::Value& items = root["items"];
                    std::cout << "购物车商品数组大小: " << items.size() << std::endl;
                    
                    for (const auto& itemJson : items) {
                        CartItem item;
                        
                        // 根据实际的CartItem结构解析
                        if (itemJson.isMember("product") && itemJson["product"].isObject()) {
                            const Json::Value& product = itemJson["product"];
                            item.productId = product["id"].asInt();
                            item.productName = product["name"].asString();
                            item.price = product["price"].asDouble();
                        }
                        
                        item.quantity = itemJson["quantity"].asInt();
                        item.subtotal = item.price * item.quantity;
                        
                        cartItems.push_back(item);
                        std::cout << "添加商品到购物车: " << item.productName 
                                 << ", 数量: " << item.quantity 
                                 << ", 小计: " << item.subtotal << std::endl;
                    }
                } else {
                    std::cout << "购物车对象中没有items数组或items不是数组" << std::endl;
                    // 打印购物车对象的结构
                    std::cout << "购物车对象结构: " << root << std::endl;
                }
            } else {
                std::cout << "返回的数据不是JSON对象格式" << std::endl;
            }
        } else {
            std::cout << "JSON解析失败: " << reader.getFormattedErrorMessages() << std::endl;
            std::cout << "尝试解析的数据: [" << data << "]" << std::endl;
        }
    } catch (const std::exception& e) {
        std::cout << "获取购物车异常: " << e.what() << std::endl;
    }
    
    std::cout << "最终购物车商品数量: " << cartItems.size() << std::endl;
    return cartItems;
}

bool MicroBusinessClient::updateCartItem(int productId, int quantity) {
    // 修复：添加冒号分隔符
    std::string request = "1004:" + std::to_string(productId) + "," + std::to_string(quantity);
    if (!sendRequest(request)) {
        return false;
    }
    
    std::string response = receiveResponse();
    
    // 假设响应格式为 "2004:success message"
    size_t colonPos = response.find(':');
    if (colonPos != std::string::npos && response.substr(0, colonPos) == "2004") {
        std::cout << "Cart updated: " << response.substr(colonPos + 1) << std::endl;
        return true;
    }
    
    std::string data = parseResponse(response);
    return false;
}

bool MicroBusinessClient::removeFromCart(int productId) {
    // 修复：添加冒号分隔符
    std::string request = "1005:" + std::to_string(productId);
    if (!sendRequest(request)) {
        return false;
    }
    
    std::string response = receiveResponse();
    
    // 假设响应格式为 "2005:success message"
    size_t colonPos = response.find(':');
    if (colonPos != std::string::npos && response.substr(0, colonPos) == "2005") {
        std::cout << "Product removed from cart: " << response.substr(colonPos + 1) << std::endl;
        return true;
    }
    
    std::string data = parseResponse(response);
    return false;
}

Order MicroBusinessClient::checkout() {
    Order order;
    
    // 修复：添加冒号分隔符
    if (!sendRequest("1006:")) {
        return order;
    }
    
    std::string response = receiveResponse();
    std::string data = parseResponse(response);
    
    if (data.empty()) {
        return order;
    }
    
    // 解析JSON格式的订单数据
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
    }
    
    return order;
}

bool MicroBusinessClient::isConnected() const {
    return sockfd != -1;
}

bool MicroBusinessClient::hasActiveSession() const {
    return isLoggedIn && !sessionId.empty();
}