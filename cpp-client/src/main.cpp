#include "../include/MicroBusinessClient.h"
#include <iostream>
#include <iomanip>
#include <cstdlib>
#include <limits>
#include <sstream>
#include <spdlog/spdlog.h>

using namespace std;

void displayProducts(const vector<Product>& products) {
    cout << "\n=== 商品列表 ===" << endl;
    cout << left << setw(5) << "ID" 
              << setw(20) << "名称" 
              << setw(10) << "价格" 
              << setw(10) << "库存" 
              << setw(15) << "分类" 
              << endl;
    cout << "------------------------------------------------------------" << endl;
    
    for (const auto& product : products) {
        cout << left << setw(5) << product.id 
                  << setw(20) << product.name 
                  << setw(10) << product.price 
                  << setw(10) << product.stock 
                  << setw(15) << product.category 
                  << endl;
    }
}

void displayCart(const vector<CartItem>& cartItems) {
    cout << "\n=== 购物车 ===" << endl;
    if (cartItems.empty()) {
        cout << "购物车为空" << endl;
        return;
    }
    
    double total = 0.0;
    cout << left << setw(5) << "ID" 
              << setw(20) << "名称" 
              << setw(10) << "单价" 
              << setw(10) << "数量" 
              << setw(10) << "小计" 
              << endl;
    cout << "------------------------------------------------------------" << endl;
    
    for (const auto& item : cartItems) {
        cout << left << setw(5) << item.productId 
                  << setw(20) << item.productName 
                  << setw(10) << item.price 
                  << setw(10) << item.quantity 
                  << setw(10) << item.subtotal 
                  << endl;
        total += item.subtotal;
    }
    
    cout << "------------------------------------------------------------" << endl;
    cout << "总计: " << total << endl;
}

void displayOrder(const Order& order) {
    cout << "\n=== 订单详情 ===" << endl;
    cout << "订单号: " << order.id << endl;
    cout << "总金额: " << order.totalAmount << endl;
    cout << "折扣金额: " << order.discountAmount << endl;
    cout << "最终金额: " << order.finalAmount << endl;
    cout << "状态: " << order.status << endl;
    
    cout << "\n订单商品:" << endl;
    cout << left << setw(5) << "ID" 
              << setw(20) << "名称" 
              << setw(10) << "单价" 
              << setw(10) << "数量" 
              << endl;
    cout << "------------------------------------------------------------" << endl;
    
    for (const auto& item : order.items) {
        cout << left << setw(5) << item.productId 
                  << setw(20) << item.productName 
                  << setw(10) << item.price 
                  << setw(10) << item.quantity 
                  << endl;
    }
}

void displayPromotionInfo(const PromotionInfo& info) {
    cout << "\n=== 当前促销信息 ===" << endl;
    cout << "策略名称: " << info.strategyName << endl;
    cout << "策略描述: " << info.strategyDescription << endl;
    cout << "管理权限: " << (info.canManage ? "有" : "无") << endl;
}

void displayAdminResult(const AdminOperationResult& result) {
    if (result.success) {
        cout << "✅ 操作成功: " << result.message << endl;
    } else {
        cout << "❌ 操作失败: " << result.message << endl;
    }
}

void showAdminMenu(MicroBusinessClient& client) {
    while (true) {
        // 清屏
        system("cls");
        
        cout << "=== 管理员控制面板 ===" << endl;
        cout << "1. 查看当前促销信息" << endl;
        cout << "2. 设置全场折扣" << endl;
        cout << "3. 设置满减优惠" << endl;
        cout << "4. 设置第二件折扣" << endl;
        cout << "5. 清除促销策略" << endl;
        cout << "6. 返回主菜单" << endl;
        cout << "请选择操作: ";
        
        int choice;
        if (!(cin >> choice)) {
            clearInputBuffer();
            cout << "输入无效，请输入数字!" << endl;
            spdlog::warn("管理员菜单输入无效选择");
            pauseForUser();
            continue;
        }
        clearInputBuffer();
        
        switch (choice) {
            case 1: { // 查看当前促销信息
                try {
                    spdlog::debug("管理员查看促销信息");
                    auto info = client.getCurrentPromotionInfo();
                    displayPromotionInfo(info);
                    
                    if (!info.canManage) {
                        cout << "\n注意: 您可能没有管理员权限!" << endl;
                    }
                } catch (const exception& e) {
                    cout << "获取促销信息失败: " << e.what() << endl;
                    spdlog::error("获取促销信息异常: {}", e.what());
                }
                spdlog::debug("管理员完成查看促销信息操作");
                pauseForUser();
                break;
            }
            case 2: { // 设置全场折扣
                double discountRate;
                cout << "请输入折扣率（0-1之间，例如0.8表示8折）: ";
                if (cin >> discountRate) {
                    clearInputBuffer();
                    try {
                        spdlog::info("管理员设置全场折扣: {}", discountRate);
                        auto result = client.setDiscountStrategy(discountRate);
                        displayAdminResult(result);
                    } catch (const exception& e) {
                        cout << "设置折扣策略失败: " << e.what() << endl;
                        spdlog::error("设置折扣策略异常: {}", e.what());
                    }
                } else {
                    clearInputBuffer();
                    cout << "输入无效!" << endl;
                    spdlog::warn("管理员输入无效折扣率");
                }
                spdlog::debug("管理员完成全场折扣设置操作");
                pauseForUser();
                break;
            }
            case 3: { // 设置满减优惠
                double threshold, reduction;
                cout << "请输入满减门槛金额: ";
                if (cin >> threshold) {
                    cout << "请输入减免金额: ";
                    if (cin >> reduction) {
                        clearInputBuffer();
                        try {
                            spdlog::info("管理员设置满减策略: 满{} 减{}", threshold, reduction);
                            auto result = client.setFullReductionStrategy(threshold, reduction);
                            displayAdminResult(result);
                        } catch (const exception& e) {
                            cout << "设置满减策略失败: " << e.what() << endl;
                            spdlog::error("设置满减策略异常: {}", e.what());
                        }
                    } else {
                        clearInputBuffer();
                        cout << "减免金额输入无效!" << endl;
                        spdlog::warn("管理员输入无效减免金额");
                    }
                } else {
                    clearInputBuffer();
                    cout << "门槛金额输入无效!" << endl;
                    spdlog::warn("管理员输入无效门槛金额");
                }
                spdlog::debug("管理员完成满减策略设置操作");
                pauseForUser();
                break;
            }
            case 4: { // 设置第二件折扣
                double discountRate;
                cout << "请输入第二件折扣率（0-1之间，例如0.5表示半价）: ";
                if (cin >> discountRate) {
                    clearInputBuffer();
                    try {
                        spdlog::info("管理员设置第二件折扣: {}", discountRate);
                        auto result = client.setSecondItemDiscountStrategy(discountRate);
                        displayAdminResult(result);
                    } catch (const exception& e) {
                        cout << "设置第二件折扣策略失败: " << e.what() << endl;
                        spdlog::error("设置第二件折扣策略异常: {}", e.what());
                    }
                } else {
                    clearInputBuffer();
                    cout << "输入无效!" << endl;
                    spdlog::warn("管理员输入无效第二件折扣率");
                }
                spdlog::debug("管理员完成第二件折扣设置操作");
                pauseForUser();
                break;
            }
            case 5: { // 清除促销策略
                cout << "确认清除所有促销策略? (y/n): ";
                char confirm;
                cin >> confirm;
                clearInputBuffer();
                
                if (confirm == 'y' || confirm == 'Y') {
                    try {
                        spdlog::info("管理员清除促销策略");
                        auto result = client.clearPromotion();
                        displayAdminResult(result);
                    } catch (const exception& e) {
                        cout << "清除促销策略失败: " << e.what() << endl;
                        spdlog::error("清除促销策略异常: {}", e.what());
                    }
                } else {
                    cout << "已取消操作!" << endl;
                    spdlog::info("管理员取消清除促销策略操作");
                }
                spdlog::debug("管理员完成清除促销策略操作");
                pauseForUser();
                break;
            }
            case 6: // 返回主菜单
                return;
            default:
                cout << "无效选择!" << endl;
                spdlog::warn("管理员选择无效菜单项: {}", choice);
                spdlog::debug("管理员菜单操作完成");
                pauseForUser();
                break;
        }
    }
}

void clearInputBuffer() {
    cin.clear();
    cin.ignore(numeric_limits<streamsize>::max(), '\n');
}

void pauseForUser() {
    cout << "\n按回车键继续...";
    cin.get();
}

void showPromotions(MicroBusinessClient& client) {
    try {
        auto info = client.getCurrentPromotionInfo();
        displayPromotionInfo(info);
        
        cout << "\n=== 促销活动详情 ===" << endl;
        cout << "当前系统中的促销策略信息如下：" << endl;
        
        if (info.strategyName.empty() || info.strategyName == "无促销") {
            cout << "暂无促销活动" << endl;
        } else {
            cout << "策略类型: " << info.strategyName << endl;
            cout << "策略详情: " << info.strategyDescription << endl;
            
            // 根据不同策略类型提供详细说明
            if (info.strategyName.find("折扣") != string::npos) {
                cout << "\n💡 使用说明:" << endl;
                cout << "   - 所有商品都享受折扣优惠" << endl;
                cout << "   - 结算时会自动应用折扣" << endl;
            } else if (info.strategyName.find("满减") != string::npos) {
                cout << "\n💡 使用说明:" << endl;
                cout << "   - 购物车总金额达到门槛时自动减免" << endl;
                cout << "   - 结算时会显示减免金额" << endl;
            } else if (info.strategyName.find("第二件") != string::npos) {
                cout << "\n💡 使用说明:" << endl;
                cout << "   - 相同商品第二件及以后享受折扣" << endl;
                cout << "   - 购买多个相同商品时自动计算优惠" << endl;
            }
        }
        
        cout << "\n提示: 促销优惠会在结算时自动应用，无需手动操作" << endl;
        
    } catch (const exception& e) {
        cout << "获取促销信息失败: " << e.what() << endl;
        spdlog::error("获取促销信息异常: {}", e.what());
    }
    pauseForUser();
}

void displayDatabaseStats(const DatabaseStats& stats) {
    cout << "\n=== 数据库统计信息 ===" << endl;
    cout << "用户统计:" << endl;
    cout << "  总用户数: " << stats.totalUsers << endl;
    cout << "  管理员数: " << stats.adminUsers << endl;
    cout << "  普通用户: " << (stats.totalUsers - stats.adminUsers) << endl;
    
    cout << "\n商品统计:" << endl;
    cout << "  总商品数: " << stats.totalProducts << endl;
    cout << "  总库存量: " << stats.totalStock << endl;
    
    cout << "\n分类统计:" << endl;
    for (const auto& category : stats.categoryStats) {
        cout << "  " << category.first << ": " << category.second << " 个商品" << endl;
    }
    
    cout << "\n订单统计:" << endl;
    cout << "  总订单数: " << stats.totalOrders << endl;
    cout << "  总营业额: ¥" << fixed << setprecision(2) << stats.totalRevenue << endl;
    
    cout << "\n订单状态统计:" << endl;
    for (const auto& status : stats.orderStatusStats) {
        cout << "  " << status.first << ": " << status.second << " 个订单" << endl;
    }
}

void displayUserList(const vector<UserInfo>& users) {
    cout << "\n=== 用户管理信息 ===" << endl;
    if (users.empty()) {
        cout << "暂无用户数据" << endl;
        return;
    }
    
    cout << left << setw(5) << "ID" 
              << setw(12) << "用户名" 
              << setw(25) << "邮箱" 
              << setw(8) << "角色" 
              << setw(8) << "状态" 
              << setw(20) << "注册时间"
              << setw(20) << "最后登录"
              << setw(8) << "登录次数"
              << setw(12) << "活跃状态"
              << endl;
    cout << "------------------------------------------------------------------------------------------------------------------------" << endl;
    
    for (const auto& user : users) {
        // 处理最后登录时间显示
        string lastLogin = user.lastLoginAt;
        if (lastLogin == "从未登录") {
            lastLogin = "从未登录";
        } else if (lastLogin.length() > 19) {
            lastLogin = lastLogin.substr(0, 19); // 只显示日期和时间部分
        }
        
        cout << left << setw(5) << user.id 
                  << setw(12) << user.username 
                  << setw(25) << user.email 
                  << setw(8) << user.role 
                  << setw(8) << user.status 
                  << setw(20) << user.createdAt.substr(0, 19) // 只显示日期和时间部分
                  << setw(20) << lastLogin
                  << setw(8) << user.loginCount
                  << setw(12) << user.activityStatus
                  << endl;
    }
}

void displayProductSales(const vector<ProductSalesInfo>& products) {
    cout << "\n=== 热门商品统计 ===" << endl;
    if (products.empty()) {
        cout << "暂无商品数据" << endl;
        return;
    }
    
    cout << left << setw(5) << "ID" 
              << setw(20) << "商品名称" 
              << setw(10) << "价格" 
              << setw(8) << "库存" 
              << setw(12) << "分类" 
              << setw(8) << "销量" 
              << endl;
    cout << "------------------------------------------------------------------------" << endl;
    
    for (const auto& product : products) {
        cout << left << setw(5) << product.id 
                  << setw(20) << product.name 
                  << setw(10) << fixed << setprecision(2) << product.price 
                  << setw(8) << product.stock 
                  << setw(12) << product.category 
                  << setw(8) << product.totalSold 
                  << endl;
    }
}

void showAdminMainMenu(MicroBusinessClient& client) {
    while (true) {
        // 清屏
        system("cls");
        
        cout << "=== 管理员系统主界面 ===" << endl;
        cout << "1. 促销策略管理" << endl;
        cout << "2. 数据库统计信息" << endl;
        cout << "3. 用户管理信息" << endl;
        cout << "4. 商品销售统计" << endl;
        cout << "5. 注销登录" << endl;
        cout << "6. 退出系统" << endl;
        cout << "请选择操作: ";
        
        int choice;
        if (!(cin >> choice)) {
            clearInputBuffer();
            cout << "输入无效，请输入数字!" << endl;
            spdlog::warn("管理员主菜单输入无效选择");
            pauseForUser();
            continue;
        }
        clearInputBuffer();
        
        switch (choice) {
            case 1: { // 促销策略管理
                try {
                    spdlog::info("管理员进入促销策略管理");
                    showAdminMenu(client);
                } catch (const exception& e) {
                    cout << "促销策略管理异常: " << e.what() << endl;
                    spdlog::error("促销策略管理异常: {}", e.what());
                    pauseForUser();
                }
                break;
            }
            case 2: { // 数据库统计信息
                try {
                    spdlog::debug("管理员查看数据库统计信息");
                    auto stats = client.getDatabaseStats();
                    displayDatabaseStats(stats);
                } catch (const exception& e) {
                    cout << "获取数据库统计信息失败: " << e.what() << endl;
                    spdlog::error("获取数据库统计信息异常: {}", e.what());
                }
                spdlog::debug("管理员完成数据库统计信息查看");
                pauseForUser();
                break;
            }
            case 3: { // 用户管理信息
                try {
                    spdlog::debug("管理员查看用户管理信息");
                    auto users = client.getUserManagementInfo(20);  // 使用新的详细方法
                    displayUserList(users);
                } catch (const exception& e) {
                    cout << "获取用户管理信息失败: " << e.what() << endl;
                    spdlog::error("获取用户管理信息异常: {}", e.what());
                }
                spdlog::debug("管理员完成用户管理信息查看");
                pauseForUser();
                break;
            }
            case 4: { // 商品销售统计
                try {
                    spdlog::debug("管理员查看商品销售统计");
                    auto products = client.getPopularProducts(15);
                    displayProductSales(products);
                } catch (const exception& e) {
                    cout << "获取商品销售统计失败: " << e.what() << endl;
                    spdlog::error("获取商品销售统计异常: {}", e.what());
                }
                spdlog::debug("管理员完成商品销售统计查看");
                pauseForUser();
                break;
            }
            case 5: { // 注销登录
                client.logout();
                cout << "管理员注销成功!" << endl;
                spdlog::info("管理员注销登录");
                spdlog::debug("管理员注销操作完成");
                pauseForUser();
                return;
            }
            case 6: { // 退出系统
                client.logout();
                cout << "谢谢使用管理员系统!" << endl;
                spdlog::info("管理员退出系统");
                exit(0);
            }
            default:
                cout << "无效选择!" << endl;
                spdlog::warn("管理员选择无效菜单项: {}", choice);
                pauseForUser();
                break;
        }
    }
}

int main() {
    spdlog::info("微商系统客户端启动");
    
    string serverAddress = "127.0.0.1";
    int serverPort = 8080;
    
    MicroBusinessClient client(serverAddress, serverPort);
    
    while (true) {
        // 清屏
        system("cls");
        
        cout << "=== 微商系统客户端 ===" << endl;
        
        // 根据登录状态显示不同菜单
        if (client.hasActiveSession()) {
            cout << "1. 注销登录" << endl;
            cout << "2. 浏览商品" << endl;
            cout << "3. 查看购物车" << endl;
            cout << "4. 全部结算" << endl;
            cout << "5. 选择性结算" << endl;
            cout << "6. 查看促销活动" << endl;
            cout << "7. 退出" << endl;
        } else {
            cout << "1. 用户登录" << endl;
            cout << "2. 管理员登录" << endl;
            cout << "3. 注册" << endl;
            cout << "4. 退出" << endl;
        }
        
        cout << "请选择操作: ";
        
        int choice;
        if (!(cin >> choice)) {
            clearInputBuffer();
            cout << "输入无效，请输入数字!" << endl;
            spdlog::warn("用户输入无效选择");
            pauseForUser();
            continue;
        }
        clearInputBuffer();
        
        if (!client.hasActiveSession()) {
            // 未登录状态的菜单处理
            switch (choice) {
                case 1: { // 用户登录
                    string username, password;
                    cout << "用户名: ";
                    getline(cin, username);
                    cout << "密码: ";
                    getline(cin, password);
                    
                    spdlog::info("用户尝试登录: {}", username);
                    if (client.login(username, password)) {
                        cout << "用户登录成功!" << endl;
                        spdlog::info("用户登录成功: {}", username);
                    } else {
                        cout << "登录失败!" << endl;
                        spdlog::warn("用户登录失败: {}", username);
                    }
                    spdlog::debug("用户登录操作完成，等待用户确认");
                    pauseForUser();
                    break;
                }
                case 2: { // 管理员登录
                    string username, password;
                    cout << "管理员用户名: ";
                    getline(cin, username);
                    cout << "管理员密码: ";
                    getline(cin, password);
                    
                    spdlog::info("管理员尝试登录: {}", username);
                    if (client.login(username, password)) {
                        cout << "管理员登录成功!" << endl;
                        spdlog::info("管理员登录成功: {}", username);
                        
                        // 直接进入管理员界面
                        try {
                            showAdminMainMenu(client);
                        } catch (const exception& e) {
                            cout << "管理员系统异常: " << e.what() << endl;
                            spdlog::error("管理员系统异常: {}", e.what());
                            spdlog::debug("管理员系统异常处理完成");
                            pauseForUser();
                        }
                    } else {
                        cout << "管理员登录失败!" << endl;
                        spdlog::warn("管理员登录失败: {}", username);
                        spdlog::debug("管理员登录失败处理完成");
                        pauseForUser();
                    }
                    break;
                }
                case 3: { // 注册
                    string username, password, email;
                    cout << "用户名: ";
                    getline(cin, username);
                    cout << "密码: ";
                    getline(cin, password);
                    cout << "邮箱: ";
                    getline(cin, email);
                    
                    spdlog::info("用户尝试注册: {}", username);
                    if (client.registerUser(username, password, email)) {
                        cout << "注册成功!" << endl;
                        spdlog::info("用户注册成功: {}", username);
                    } else {
                        cout << "注册失败!" << endl;
                        spdlog::warn("用户注册失败: {}", username);
                    }
                    spdlog::debug("用户注册操作完成，等待用户确认");
                    pauseForUser();
                    break;
                }
                case 4: // 退出
                    cout << "谢谢使用!" << endl;
                    spdlog::info("客户端正常退出");
                    return 0;
                default:
                    cout << "无效选择!" << endl;
                    spdlog::warn("用户选择无效菜单项: {}", choice);
                    pauseForUser();
                    break;
            }
        } else {
            // 已登录状态的菜单处理
            switch (choice) {
                case 1: { // 注销登录
                    client.logout();
                    cout << "注销成功!" << endl;
                    spdlog::info("用户注销登录");
                    spdlog::debug("用户注销操作完成，等待用户确认");
                    pauseForUser();
                    break;
                }
                case 2: { // 浏览商品
                    try {
                        spdlog::debug("用户浏览商品列表");
                        auto products = client.getProductList();
                        displayProducts(products);
                        
                        if (!products.empty()) {
                            cout << "\n是否要添加商品到购物车? (y/n): ";
                            char addChoice;
                            cin >> addChoice;
                            clearInputBuffer();
                            
                            if (addChoice == 'y' || addChoice == 'Y') {
                                int productId;
                                cout << "请输入要添加的商品ID: ";
                                if (cin >> productId) {
                                    clearInputBuffer();
                                    spdlog::debug("用户选择添加商品到购物车: ID {}", productId);
                                    if (client.addToCart(productId)) {
                                        cout << "添加成功!" << endl;
                                    } else {
                                        cout << "添加失败!" << endl;
                                    }
                                } else {
                                    clearInputBuffer();
                                    cout << "输入无效!" << endl;
                                    spdlog::warn("用户输入无效商品ID");
                                }
                            }
                        }
                    } catch (const exception& e) {
                        cout << "获取商品列表失败: " << e.what() << endl;
                        spdlog::error("获取商品列表异常: {}", e.what());
                    }
                    pauseForUser();
                    break;
                }
                case 3: { // 查看购物车
                    try {
                        spdlog::debug("用户查看购物车");
                        auto cartItems = client.getCart();
                        displayCart(cartItems);
                        
                        if (!cartItems.empty()) {
                            cout << "\n购物车操作:" << endl;
                            cout << "1. 修改数量" << endl;
                            cout << "2. 移除商品" << endl;
                            cout << "3. 返回主菜单" << endl;
                            cout << "请选择: ";
                            
                            int cartChoice;
                            if (cin >> cartChoice) {
                                clearInputBuffer();
                                
                                if (cartChoice == 1) {
                                    int productId, quantity;
                                    cout << "请输入商品ID: ";
                                    if (cin >> productId) {
                                        cout << "请输入新数量: ";
                                        if (cin >> quantity) {
                                            clearInputBuffer();
                                            spdlog::info("用户修改购物车商品: ID {}, 新数量 {}", productId, quantity);
                                            if (client.updateCartItem(productId, quantity)) {
                                                cout << "修改成功!" << endl;
                                            } else {
                                                cout << "修改失败!" << endl;
                                            }
                                        } else {
                                            clearInputBuffer();
                                            cout << "输入无效!" << endl;
                                            spdlog::warn("用户输入无效数量");
                                        }
                                    } else {
                                        clearInputBuffer();
                                        cout << "输入无效!" << endl;
                                        spdlog::warn("用户输入无效商品ID");
                                    }
                                } else if (cartChoice == 2) {
                                    int productId;
                                    cout << "请输入要移除的商品ID: ";
                                    if (cin >> productId) {
                                        clearInputBuffer();
                                        spdlog::info("用户移除购物车商品: ID {}", productId);
                                        if (client.removeFromCart(productId)) {
                                            cout << "移除成功!" << endl;
                                        } else {
                                            cout << "移除失败!" << endl;
                                        }
                                    } else {
                                        clearInputBuffer();
                                        cout << "输入无效!" << endl;
                                        spdlog::warn("用户输入无效商品ID");
                                    }
                                }
                            } else {
                                clearInputBuffer();
                                cout << "输入无效!" << endl;
                                spdlog::warn("用户在购物车操作中输入无效选择");
                            }
                        }
                    } catch (const exception& e) {
                        cout << "获取购物车失败: " << e.what() << endl;
                        spdlog::error("购物车操作异常: {}", e.what());
                    }
                    pauseForUser();
                    break;
                }
                case 4: { // 全部结算
                    try {
                        spdlog::info("用户开始全部结算");
                        auto order = client.checkout();
                        if (order.id > 0) {
                            displayOrder(order);
                            cout << "全部结算成功!" << endl;
                            spdlog::info("全部结算成功，订单ID: {}", order.id);
                        } else {
                            cout << "全部结算失败!" << endl;
                            spdlog::warn("全部结算失败");
                        }
                    } catch (const exception& e) {
                        cout << "全部结算失败: " << e.what() << endl;
                        spdlog::error("全部结算异常: {}", e.what());
                    }
                    pauseForUser();
                    break;
                }
                case 5: { // 选择性结算
                    try {
                        spdlog::info("用户开始选择性结算");
                        auto cartItems = client.getCart();
                        if (cartItems.empty()) {
                            cout << "购物车为空，无法进行选择性结算!" << endl;
                            spdlog::warn("选择性结算失败：购物车为空");
                            pauseForUser();
                            break;
                        }
                        
                        // 显示购物车
                        displayCart(cartItems);
                        
                        cout << "\n=== 选择性结算 ===" << endl;
                        cout << "请选择要结算的商品（格式：商品ID:数量,商品ID:数量...）" << endl;
                        cout << "例如：1:2,3:1 表示商品1结算2个，商品3结算1个" << endl;
                        cout << "输入选择: ";
                        
                        string input;
                        getline(cin, input);
                        
                        if (input.empty()) {
                            cout << "未输入任何选择!" << endl;
                            spdlog::warn("选择性结算：用户未输入任何选择");
                            pauseForUser();
                            break;
                        }
                        
                        // 解析用户输入
                        map<int, int> selectedItems;
                        stringstream ss(input);
                        string pair;
                        bool parseError = false;
                        
                        while (getline(ss, pair, ',')) {
                            size_t colonPos = pair.find(':');
                            if (colonPos == string::npos) {
                                cout << "输入格式错误: " << pair << endl;
                                parseError = true;
                                break;
                            }
                            
                            try {
                                int productId = stoi(pair.substr(0, colonPos));
                                int quantity = stoi(pair.substr(colonPos + 1));
                                
                                if (productId <= 0 || quantity <= 0) {
                                    cout << "商品ID和数量必须大于0: " << pair << endl;
                                    parseError = true;
                                    break;
                                }
                                
                                selectedItems[productId] = quantity;
                            } catch (const exception& e) {
                                cout << "数字格式错误: " << pair << endl;
                                parseError = true;
                                break;
                            }
                        }
                        
                        if (parseError || selectedItems.empty()) {
                            cout << "输入解析失败，请检查格式!" << endl;
                            spdlog::warn("选择性结算：输入解析失败");
                            pauseForUser();
                            break;
                        }
                        
                        // 显示选择的商品
                        cout << "\n选择的商品:" << endl;
                        for (const auto& item : selectedItems) {
                            cout << "商品ID: " << item.first << ", 数量: " << item.second << endl;
                        }
                        
                        cout << "\n确认选择性结算? (y/n): ";
                        char confirm;
                        cin >> confirm;
                        clearInputBuffer();
                        
                        if (confirm == 'y' || confirm == 'Y') {
                            spdlog::info("用户确认选择性结算，选择商品数量: {}", selectedItems.size());
                            auto order = client.checkoutSelected(selectedItems);
                            if (order.id > 0) {
                                displayOrder(order);
                                cout << "选择性结算成功!" << endl;
                                spdlog::info("选择性结算成功，订单ID: {}", order.id);
                            } else {
                                cout << "选择性结算失败!" << endl;
                                spdlog::warn("选择性结算失败");
                            }
                        } else {
                            cout << "已取消选择性结算!" << endl;
                        }
                        
                    } catch (const exception& e) {
                        cout << "选择性结算失败: " << e.what() << endl;
                        spdlog::error("选择性结算异常: {}", e.what());
                    }
                    pauseForUser();
                    break;
                }
                case 6: { // 查看促销活动
                    try {
                        spdlog::info("用户查看促销活动");
                        showPromotions(client);
                    } catch (const exception& e) {
                        cout << "查看促销活动异常: " << e.what() << endl;
                        spdlog::error("查看促销活动异常: {}", e.what());
                        pauseForUser();
                    }
                    break;
                }
                case 7: // 退出
                    client.logout();
                    cout << "谢谢使用!" << endl;
                    spdlog::info("客户端退出");
                    return 0;
                default:
                    cout << "无效选择!" << endl;
                    spdlog::warn("用户选择无效菜单项: {}", choice);
                    pauseForUser();
                    break;
            }
        }
    }
    
    return 0;
}