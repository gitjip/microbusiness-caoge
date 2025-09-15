#ifndef MICRO_BUSINESS_CLIENT_H
#define MICRO_BUSINESS_CLIENT_H

#include <string>
#include <vector>
#include <map>
// 函数声明
void clearInputBuffer();
void pauseForUser();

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

// 促销信息结构
struct PromotionInfo {
    std::string strategyName;
    std::string strategyDescription;
    bool canManage;
};

// 管理员操作结果结构
struct AdminOperationResult {
    bool success;
    std::string message;
};

// 数据库统计信息结构
struct DatabaseStats {
    int totalUsers;
    int adminUsers;
    int totalProducts;
    int totalStock;
    int totalOrders;
    double totalRevenue;
    std::map<std::string, int> categoryStats;
    std::map<std::string, int> orderStatusStats;
};

// 用户信息结构
struct UserInfo {
    int id;
    std::string username;
    std::string email;
    std::string phoneNumber;  // 新增电话号码字段
    std::string role;
    std::string status;
    std::string createdAt;
    std::string lastLoginAt;  // 最后登录时间
    int daysSinceLogin;       // 距离上次登录天数
    std::string activityStatus; // 活跃度状态
    int loginCount;           // 登录次数
};

// 商品销售信息结构
struct ProductSalesInfo {
    int id;
    std::string name;
    double price;
    int stock;
    std::string category;
    int totalSold;
};

class MicroBusinessClient {
private:
    std::string serverAddress;
    int serverPort;
    int sockfd;
    std::string sessionId;
    bool isLoggedIn;
    UserInfo currentUser;  // 新增当前用户信息
    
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
    
    // 管理员相关方法
    AdminOperationResult setDiscountStrategy(double discountRate);
    AdminOperationResult setFullReductionStrategy(double threshold, double reduction);
    AdminOperationResult setSecondItemDiscountStrategy(double discountRate);
    AdminOperationResult clearPromotion();
    PromotionInfo getCurrentPromotionInfo();
    
    // 数据库信息管理方法
    DatabaseStats getDatabaseStats();
    std::vector<UserInfo> getRecentUsers(int limit = 20);
    std::vector<UserInfo> getUserManagementInfo(int limit = 20);  // 获取详细用户管理信息
    std::vector<ProductSalesInfo> getPopularProducts(int limit = 10);
    
    // 用户信息相关方法
    UserInfo getCurrentUserInfo();
    std::string getUserLogPrefix() const;  // 获取用户日志前缀
    
    // 状态检查
    bool isConnected() const;
    bool hasActiveSession() const;
    
    // 连接管理（为HttpApiServer提供的公共接口）
    bool connectToServer();
    bool disconnectFromServer();
    std::string getSessionId() const;
};

#endif // MICRO_BUSINESS_CLIENT_H