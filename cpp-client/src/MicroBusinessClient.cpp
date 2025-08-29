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
}

MicroBusinessClient::~MicroBusinessClient() {
    disconnectFromServer();
}

bool MicroBusinessClient::connectToServer() {
    if (sockfd != -1) {
        std::cout << "Already connected to server." << std::endl;
        return true;
    }
    
    // 创建socket
    sockfd = socket(AF_INET, SOCK_STREAM, 0);
    if (sockfd == -1) {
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
    
    std::string fullRequest = request;
    if (!sessionId.empty()) {
        fullRequest = sessionId + ":" + request;
    }
    
    if (send(sockfd, fullRequest.c_str(), fullRequest.length(), 0) < 0) {
        std::cerr << "Send failed." << std::endl;
        disconnectFromServer();
        return false;
    }
    
    return true;
}

std::string MicroBusinessClient::receiveResponse() {
    char buffer[BUFFER_SIZE] = {0};
    std::string response;
    
    int valread = recv(sockfd, buffer, BUFFER_SIZE, 0);
    if (valread < 0) {
        std::cerr << "Read failed." << std::endl;
        disconnectFromServer();
        return "";
    }
    
    response = std::string(buffer, valread);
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
    std::string request = "1009" + username + "," + password;
    if (!sendRequest(request)) {
        return false;
    }
    
    std::string response = receiveResponse();
    std::string data = parseResponse(response);
    
    if (data.empty()) {
        return false;
    }
    
    // 假设响应格式为 "2009:sessionId"
    size_t colonPos = response.find(':');
    if (colonPos != std::string::npos && response.substr(0, colonPos) == "2009") {
        sessionId = response.substr(colonPos + 1);
        isLoggedIn = true;
        std::cout << "Login successful. Session ID: " << sessionId << std::endl;
        return true;
    }
    
    return false;
}

bool MicroBusinessClient::registerUser(const std::string& username, const std::string& password, const std::string& email) {
    std::string request = "1010" + username + "," + password + "," + email;
    if (!sendRequest(request)) {
        return false;
    }
    
    std::string response = receiveResponse();
    std::string data = parseResponse(response);
    
    if (data.empty()) {
        return false;
    }
    
    // 假设响应格式为 "2010:success message"
    size_t colonPos = response.find(':');
    if (colonPos != std::string::npos && response.substr(0, colonPos) == "2010") {
        std::cout << "Registration successful: " << response.substr(colonPos + 1) << std::endl;
        return true;
    }
    
    return false;
}

void MicroBusinessClient::logout() {
    isLoggedIn = false;
    sessionId.clear();
    std::cout << "Logged out." << std::endl;
}

std::vector<Product> MicroBusinessClient::getProductList() {
    std::vector<Product> products;
    
    if (!sendRequest("1001")) {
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
    
    std::string request = "1008" + category;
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
    
    if (!sendRequest("1007")) {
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
    std::string request = "1002" + std::to_string(productId);
    if (!sendRequest(request)) {
        return false;
    }
    
    std::string response = receiveResponse();
    std::string data = parseResponse(response);
    
    if (data.empty()) {
        return false;
    }
    
    // 假设响应格式为 "20020001:success message"
    size_t colonPos = response.find(':');
    if (colonPos != std::string::npos && response.substr(0, colonPos) == "20020001") {
        std::cout << "Product added to cart: " << response.substr(colonPos + 1) << std::endl;
        return true;
    }
    
    return false;
}

std::vector<CartItem> MicroBusinessClient::getCart() {
    std::vector<CartItem> cartItems;
    
    if (!sendRequest("1003")) {
        return cartItems;
    }
    
    std::string response = receiveResponse();
    std::string data = parseResponse(response);
    
    if (data.empty()) {
        return cartItems;
    }
    
    // 解析JSON格式的购物车数据
    Json::Value root;
    Json::Reader reader;
    
    if (reader.parse(data, root)) {
        for (const auto& itemJson : root) {
            CartItem item;
            item.productId = itemJson["productId"].asInt();
            item.productName = itemJson["productName"].asString();
            item.price = itemJson["price"].asDouble();
            item.quantity = itemJson["quantity"].asInt();
            item.subtotal = itemJson["subtotal"].asDouble();
            
            cartItems.push_back(item);
        }
    }
    
    return cartItems;
}

bool MicroBusinessClient::updateCartItem(int productId, int quantity) {
    std::string request = "1004" + std::to_string(productId) + "," + std::to_string(quantity);
    if (!sendRequest(request)) {
        return false;
    }
    
    std::string response = receiveResponse();
    std::string data = parseResponse(response);
    
    if (data.empty()) {
        return false;
    }
    
    // 假设响应格式为 "2004:success message"
    size_t colonPos = response.find(':');
    if (colonPos != std::string::npos && response.substr(0, colonPos) == "2004") {
        std::cout << "Cart updated: " << response.substr(colonPos + 1) << std::endl;
        return true;
    }
    
    return false;
}

bool MicroBusinessClient::removeFromCart(int productId) {
    std::string request = "1005" + std::to_string(productId);
    if (!sendRequest(request)) {
        return false;
    }
    
    std::string response = receiveResponse();
    std::string data = parseResponse(response);
    
    if (data.empty()) {
        return false;
    }
    
    // 假设响应格式为 "2005:success message"
    size_t colonPos = response.find(':');
    if (colonPos != std::string::npos && response.substr(0, colonPos) == "2005") {
        std::cout << "Product removed from cart: " << response.substr(colonPos + 1) << std::endl;
        return true;
    }
    
    return false;
}

Order MicroBusinessClient::checkout() {
    Order order;
    
    if (!sendRequest("1006")) {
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