#ifndef MICRO_BUSINESS_CLIENT_H
#define MICRO_BUSINESS_CLIENT_H

#include <string>
#include <vector>
#include <map>

// 商品信息结构
struct Product {
    int id;
    std::string name;
    double price;
    int stock;
    std::string description;
    std::string category;
    std::string imageUrl;
};

// 购物车项结构
struct CartItem {
    int productId;
    std::string productName;
    double price;
    int quantity;
    double subtotal;
};

// 订单项结构
struct OrderItem {
    int productId;
    std::string productName;
    double price;
    int quantity;
};

// 订单信息结构
struct Order {
    int id;
    double totalAmount;
    double discountAmount;
    double finalAmount;
    std::string status;
    std::vector<OrderItem> items;
};

class MicroBusinessClient {
private:
    std::string serverAddress;
    int serverPort;
    int sockfd;
    std::string sessionId;
    bool isLoggedIn;
    
    // 连接相关方法
    bool connectToServer();
    bool disconnectFromServer();
    
    // 协议相关方法
    bool sendRequest(const std::string& request);
    std::string receiveResponse();
    std::string parseResponse(const std::string& response);
    
public:
    MicroBusinessClient(const std::string& address, int port);
    ~MicroBusinessClient();
    
    // 用户相关方法
    bool login(const std::string& username, const std::string& password);
    bool registerUser(const std::string& username, const std::string& password, const std::string& email);
    void logout();
    
    // 商品相关方法
    std::vector<Product> getProductList();
    std::vector<Product> getProductsByCategory(const std::string& category);
    std::vector<std::string> getCategories();
    
    // 购物车相关方法
    bool addToCart(int productId);
    std::vector<CartItem> getCart();
    bool updateCartItem(int productId, int quantity);
    bool removeFromCart(int productId);
    
    // 订单相关方法
    Order checkout();
    Order checkoutSelected(const std::map<int, int>& selectedItems);
    
    // 状态检查
    bool isConnected() const;
    bool hasActiveSession() const;
};

#endif // MICRO_BUSINESS_CLIENT_H