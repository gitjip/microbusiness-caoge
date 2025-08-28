#include <iostream>
#include <string>
#include <vector>
#include <map>
#include <memory>
#include <ctime>
#include <mysqlx/xdevapi.h>

// 避免完全使用 using namespace mysqlx，改为选择性使用
using namespace std;
using mysqlx::Session;
using mysqlx::Error;

// 现代化的数据库连接类
class DatabaseConnector {
private:
    unique_ptr<Session> session;
    std::string connection_string;  // 明确指定 std::string
    
public:
    DatabaseConnector(const std::string& host, int port, const std::string& username, 
                     const std::string& password, const std::string& database) {
        try {
            connection_string = "mysqlx://" + username + ":" + password + 
                              "@" + host + ":" + to_string(port) + "/" + database;
            session = make_unique<Session>(connection_string);
            cout << "数据库连接成功!" << endl;
        } catch (const Error& err) {
            cout << "数据库连接失败: " << err.what() << endl;
            throw;
        }
    }
    
    ~DatabaseConnector() {
        if (session) {
            session->close();
        }
    }
    
    Session* getSession() {
        return session.get();
    }
    
    bool isConnected() const {
        return session != nullptr;
    }
};

// 商品类
class Product {
private:
    int productId;
    std::string name;           // 明确指定 std::string
    std::string description;    // 明确指定 std::string
    double price;
    double originalPrice;
    int categoryId;
    std::string imageUrl;       // 明确指定 std::string
    int stock;
    
public:
    Product(int id, const std::string& n, const std::string& desc, 
            double p, double op, int catId, const std::string& img, int s)
        : productId(id), name(n), description(desc), price(p), 
          originalPrice(op), categoryId(catId), imageUrl(img), stock(s) {}
    
    // Getters
    int getProductId() const { return productId; }
    const std::string& getName() const { return name; }
    const std::string& getDescription() const { return description; }
    double getPrice() const { return price; }
    double getOriginalPrice() const { return originalPrice; }
    int getCategoryId() const { return categoryId; }
    const std::string& getImageUrl() const { return imageUrl; }
    int getStock() const { return stock; }
    
    // Setters
    void setPrice(double newPrice) { price = newPrice; }
    void setStock(int newStock) { stock = newStock; }
    void setDescription(const std::string& newDesc) { description = newDesc; }
};

// 修复购物车类 - 使用X DevAPI
class ShoppingCart {
private:
    int userId;
    map<int, int> items;  // productId -> quantity
    
public:
    ShoppingCart(int uid) : userId(uid) {}
    
    void addItem(int productId, int quantity) {
        items[productId] += quantity;
    }
    
    void removeItem(int productId) {
        items.erase(productId);
    }
    
    void updateQuantity(int productId, int quantity) {
        if (quantity <= 0) {
            removeItem(productId);
        } else {
            items[productId] = quantity;
        }
    }
    
    const map<int, int>& getItems() const {
        return items;
    }
    
    bool isEmpty() const {
        return items.empty();
    }
    
    int getTotalItems() const {
        int total = 0;
        for (const auto& item : items) {
            total += item.second;
        }
        return total;
    }
};

// 修复商品管理类
class ProductManager {
private:
    DatabaseConnector& db;
    
public:
    ProductManager(DatabaseConnector& database) : db(database) {}
    
    bool addProduct(const Product& product) {
        try {
            auto schema = db.getSession()->getSchema("microbusiness");
            auto table = schema.getTable("products");
            
            table.insert("name", "description", "price", "original_price", 
                        "category_id", "image_url", "stock")
                 .values(product.getName(), product.getDescription(), 
                        product.getPrice(), product.getOriginalPrice(),
                        product.getCategoryId(), product.getImageUrl(), 
                        product.getStock())
                 .execute();
            
            cout << "商品添加成功!" << endl;
            return true;
        } catch (const Error& err) {
            cout << "添加商品失败: " << err.what() << endl;
            return false;
        }
    }
    
    vector<Product> getAllProducts() {
        vector<Product> products;
        try {
            auto schema = db.getSession()->getSchema("microbusiness");
            auto table = schema.getTable("products");
            
            auto result = table.select("*").execute();
            
            for (auto row : result) {
                Product product(
                    row[0].get<int>(),      // product_id
                    row[1].get<std::string>(),   // name
                    row[2].get<std::string>(),   // description
                    row[3].get<double>(),   // price
                    row[4].get<double>(),   // original_price
                    row[5].get<int>(),      // category_id
                    row[6].get<std::string>(),   // image_url
                    row[7].get<int>()       // stock
                );
                products.push_back(product);
            }
        } catch (const Error& err) {
            cout << "获取商品列表失败: " << err.what() << endl;
        }
        return products;
    }
};

// 修复用户认证类
class UserAuth {
private:
    DatabaseConnector& db;
    
public:
    UserAuth(DatabaseConnector& database) : db(database) {}
    
    bool registerUser(const std::string& username, const std::string& password, 
                     const std::string& email) {
        try {
            auto schema = db.getSession()->getSchema("microbusiness");
            auto table = schema.getTable("users");
            
            table.insert("username", "password", "email", "created_at")
                 .values(username, password, email, "NOW()")
                 .execute();
            
            cout << "用户注册成功!" << endl;
            return true;
        } catch (const Error& err) {
            cout << "用户注册失败: " << err.what() << endl;
            return false;
        }
    }
    
    int loginUser(const std::string& username, const std::string& password) {
        try {
            auto schema = db.getSession()->getSchema("microbusiness");
            auto table = schema.getTable("users");
            
            auto result = table.select("user_id")
                             .where("username = :username AND password = :password")
                             .bind("username", username)
                             .bind("password", password)
                             .execute();
            
            if (result.count() > 0) {
                auto row = result.fetchOne();
                cout << "登录成功!" << endl;
                return row[0].get<int>();
            } else {
                cout << "用户名或密码错误!" << endl;
                return -1;
            }
        } catch (const Error& err) {
            cout << "登录失败: " << err.what() << endl;
            return -1;
        }
    }
};

// 修复主函数
int main() {
    try {
        // 连接数据库
        DatabaseConnector db("localhost", 33060, "root", "password", "microbusiness");
        
        if (!db.isConnected()) {
            cout << "数据库连接失败，程序退出。" << endl;
            return 1;
        }
        
        // 初始化管理器
        ProductManager productManager(db);
        UserAuth userAuth(db);
        
        int choice;
        int currentUserId = -1;  // 当前登录用户ID
        
        while (true) {
            cout << "\n===== 微商系统 =====" << endl;
            cout << "1. 用户注册" << endl;
            cout << "2. 用户登录" << endl;
            cout << "3. 查看商品列表" << endl;
            cout << "4. 添加商品" << endl;
            cout << "0. 退出" << endl;
            cout << "请选择: ";
            cin >> choice;
            
            switch (choice) {
                case 1: {
                    std::string username, password, email;
                    cout << "请输入用户名: ";
                    cin >> username;
                    cout << "请输入密码: ";
                    cin >> password;
                    cout << "请输入邮箱: ";
                    cin >> email;
                    userAuth.registerUser(username, password, email);
                    break;
                }
                case 2: {
                    std::string username, password;
                    cout << "请输入用户名: ";
                    cin >> username;
                    cout << "请输入密码: ";
                    cin >> password;
                    currentUserId = userAuth.loginUser(username, password);
                    break;
                }
                case 3: {
                    auto products = productManager.getAllProducts();
                    cout << "\n===== 商品列表 =====" << endl;
                    for (const auto& product : products) {
                        cout << "ID: " << product.getProductId() 
                             << ", 名称: " << product.getName()
                             << ", 价格: ¥" << product.getPrice()
                             << ", 库存: " << product.getStock() << endl;
                    }
                    break;
                }
                case 4: {
                    if (currentUserId == -1) {
                        cout << "请先登录!" << endl;
                        break;
                    }
                    
                    std::string name, description, imageUrl;
                    double price, originalPrice;
                    int categoryId, stock;
                    
                    cout << "请输入商品名称: ";
                    cin >> name;
                    cout << "请输入商品描述: ";
                    cin >> description;
                    cout << "请输入商品价格: ";
                    cin >> price;
                    cout << "请输入原价: ";
                    cin >> originalPrice;
                    cout << "请输入分类ID: ";
                    cin >> categoryId;
                    cout << "请输入图片URL: ";
                    cin >> imageUrl;
                    cout << "请输入库存数量: ";
                    cin >> stock;
                    
                    Product newProduct(0, name, description, price, originalPrice, 
                                     categoryId, imageUrl, stock);
                    productManager.addProduct(newProduct);
                    break;
                }
                case 0:
                    cout << "感谢使用微商系统!" << endl;
                    return 0;
                default:
                    cout << "无效选择，请重新输入。" << endl;
            }
        }
        
    } catch (const exception& e) {
        cout << "程序运行出错: " << e.what() << endl;
        return 1;
    }
    
    return 0;
}