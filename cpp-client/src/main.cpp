#include "../include/MicroBusinessClient.h"
#include <iostream>
#include <iomanip>
#include <cstdlib>
#include <limits>
#include <sstream>
#include <spdlog/spdlog.h>

void displayProducts(const std::vector<Product>& products) {
    std::cout << "\n=== 商品列表 ===" << std::endl;
    std::cout << std::left << std::setw(5) << "ID" 
              << std::setw(20) << "名称" 
              << std::setw(10) << "价格" 
              << std::setw(10) << "库存" 
              << std::setw(15) << "分类" 
              << std::endl;
    std::cout << "------------------------------------------------------------" << std::endl;
    
    for (const auto& product : products) {
        std::cout << std::left << std::setw(5) << product.id 
                  << std::setw(20) << product.name 
                  << std::setw(10) << product.price 
                  << std::setw(10) << product.stock 
                  << std::setw(15) << product.category 
                  << std::endl;
    }
}

void displayCart(const std::vector<CartItem>& cartItems) {
    std::cout << "\n=== 购物车 ===" << std::endl;
    if (cartItems.empty()) {
        std::cout << "购物车为空" << std::endl;
        return;
    }
    
    double total = 0.0;
    std::cout << std::left << std::setw(5) << "ID" 
              << std::setw(20) << "名称" 
              << std::setw(10) << "单价" 
              << std::setw(10) << "数量" 
              << std::setw(10) << "小计" 
              << std::endl;
    std::cout << "------------------------------------------------------------" << std::endl;
    
    for (const auto& item : cartItems) {
        std::cout << std::left << std::setw(5) << item.productId 
                  << std::setw(20) << item.productName 
                  << std::setw(10) << item.price 
                  << std::setw(10) << item.quantity 
                  << std::setw(10) << item.subtotal 
                  << std::endl;
        total += item.subtotal;
    }
    
    std::cout << "------------------------------------------------------------" << std::endl;
    std::cout << "总计: " << total << std::endl;
}

void displayOrder(const Order& order) {
    std::cout << "\n=== 订单详情 ===" << std::endl;
    std::cout << "订单号: " << order.id << std::endl;
    std::cout << "总金额: " << order.totalAmount << std::endl;
    std::cout << "折扣金额: " << order.discountAmount << std::endl;
    std::cout << "最终金额: " << order.finalAmount << std::endl;
    std::cout << "状态: " << order.status << std::endl;
    
    std::cout << "\n订单商品:" << std::endl;
    std::cout << std::left << std::setw(5) << "ID" 
              << std::setw(20) << "名称" 
              << std::setw(10) << "单价" 
              << std::setw(10) << "数量" 
              << std::endl;
    std::cout << "------------------------------------------------------------" << std::endl;
    
    for (const auto& item : order.items) {
        std::cout << std::left << std::setw(5) << item.productId 
                  << std::setw(20) << item.productName 
                  << std::setw(10) << item.price 
                  << std::setw(10) << item.quantity 
                  << std::endl;
    }
}

void displayPromotionInfo(const PromotionInfo& info) {
    std::cout << "\n=== 当前促销信息 ===" << std::endl;
    std::cout << "策略名称: " << info.strategyName << std::endl;
    std::cout << "策略描述: " << info.strategyDescription << std::endl;
    std::cout << "管理权限: " << (info.canManage ? "有" : "无") << std::endl;
}

void displayAdminResult(const AdminOperationResult& result) {
    if (result.success) {
        std::cout << "✅ 操作成功: " << result.message << std::endl;
    } else {
        std::cout << "❌ 操作失败: " << result.message << std::endl;
    }
}

void showAdminMenu(MicroBusinessClient& client) {
    while (true) {
        // 清屏
        system("cls");
        
        std::cout << "=== 管理员控制面板 ===" << std::endl;
        std::cout << "1. 查看当前促销信息" << std::endl;
        std::cout << "2. 设置全场折扣" << std::endl;
        std::cout << "3. 设置满减优惠" << std::endl;
        std::cout << "4. 设置第二件折扣" << std::endl;
        std::cout << "5. 清除促销策略" << std::endl;
        std::cout << "6. 返回主菜单" << std::endl;
        std::cout << "请选择操作: ";
        
        int choice;
        if (!(std::cin >> choice)) {
            clearInputBuffer();
            std::cout << "输入无效，请输入数字!" << std::endl;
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
                        std::cout << "\n注意: 您可能没有管理员权限!" << std::endl;
                    }
                } catch (const std::exception& e) {
                    std::cout << "获取促销信息失败: " << e.what() << std::endl;
                    spdlog::error("获取促销信息异常: {}", e.what());
                }
                spdlog::debug("管理员完成查看促销信息操作");
                pauseForUser();
                break;
            }
            case 2: { // 设置全场折扣
                double discountRate;
                std::cout << "请输入折扣率（0-1之间，例如0.8表示8折）: ";
                if (std::cin >> discountRate) {
                    clearInputBuffer();
                    try {
                        spdlog::info("管理员设置全场折扣: {}", discountRate);
                        auto result = client.setDiscountStrategy(discountRate);
                        displayAdminResult(result);
                    } catch (const std::exception& e) {
                        std::cout << "设置折扣策略失败: " << e.what() << std::endl;
                        spdlog::error("设置折扣策略异常: {}", e.what());
                    }
                } else {
                    clearInputBuffer();
                    std::cout << "输入无效!" << std::endl;
                    spdlog::warn("管理员输入无效折扣率");
                }
                spdlog::debug("管理员完成全场折扣设置操作");
                pauseForUser();
                break;
            }
            case 3: { // 设置满减优惠
                double threshold, reduction;
                std::cout << "请输入满减门槛金额: ";
                if (std::cin >> threshold) {
                    std::cout << "请输入减免金额: ";
                    if (std::cin >> reduction) {
                        clearInputBuffer();
                        try {
                            spdlog::info("管理员设置满减策略: 满{} 减{}", threshold, reduction);
                            auto result = client.setFullReductionStrategy(threshold, reduction);
                            displayAdminResult(result);
                        } catch (const std::exception& e) {
                            std::cout << "设置满减策略失败: " << e.what() << std::endl;
                            spdlog::error("设置满减策略异常: {}", e.what());
                        }
                    } else {
                        clearInputBuffer();
                        std::cout << "减免金额输入无效!" << std::endl;
                        spdlog::warn("管理员输入无效减免金额");
                    }
                } else {
                    clearInputBuffer();
                    std::cout << "门槛金额输入无效!" << std::endl;
                    spdlog::warn("管理员输入无效门槛金额");
                }
                spdlog::debug("管理员完成满减策略设置操作");
                pauseForUser();
                break;
            }
            case 4: { // 设置第二件折扣
                double discountRate;
                std::cout << "请输入第二件折扣率（0-1之间，例如0.5表示半价）: ";
                if (std::cin >> discountRate) {
                    clearInputBuffer();
                    try {
                        spdlog::info("管理员设置第二件折扣: {}", discountRate);
                        auto result = client.setSecondItemDiscountStrategy(discountRate);
                        displayAdminResult(result);
                    } catch (const std::exception& e) {
                        std::cout << "设置第二件折扣策略失败: " << e.what() << std::endl;
                        spdlog::error("设置第二件折扣策略异常: {}", e.what());
                    }
                } else {
                    clearInputBuffer();
                    std::cout << "输入无效!" << std::endl;
                    spdlog::warn("管理员输入无效第二件折扣率");
                }
                spdlog::debug("管理员完成第二件折扣设置操作");
                pauseForUser();
                break;
            }
            case 5: { // 清除促销策略
                std::cout << "确认清除所有促销策略? (y/n): ";
                char confirm;
                std::cin >> confirm;
                clearInputBuffer();
                
                if (confirm == 'y' || confirm == 'Y') {
                    try {
                        spdlog::info("管理员清除促销策略");
                        auto result = client.clearPromotion();
                        displayAdminResult(result);
                    } catch (const std::exception& e) {
                        std::cout << "清除促销策略失败: " << e.what() << std::endl;
                        spdlog::error("清除促销策略异常: {}", e.what());
                    }
                } else {
                    std::cout << "已取消操作!" << std::endl;
                    spdlog::info("管理员取消清除促销策略操作");
                }
                spdlog::debug("管理员完成清除促销策略操作");
                pauseForUser();
                break;
            }
            case 6: // 返回主菜单
                return;
            default:
                std::cout << "无效选择!" << std::endl;
                spdlog::warn("管理员选择无效菜单项: {}", choice);
                spdlog::debug("管理员菜单操作完成");
                pauseForUser();
                break;
        }
    }
}

void clearInputBuffer() {
    std::cin.clear();
    std::cin.ignore(std::numeric_limits<std::streamsize>::max(), '\n');
}

void pauseForUser() {
    std::cout << "\n按回车键继续...";
    std::cin.get();
}

void showPromotions(MicroBusinessClient& client) {
    try {
        auto info = client.getCurrentPromotionInfo();
        displayPromotionInfo(info);
        
        std::cout << "\n=== 促销活动详情 ===" << std::endl;
        std::cout << "当前系统中的促销策略信息如下：" << std::endl;
        
        if (info.strategyName.empty() || info.strategyName == "无促销") {
            std::cout << "暂无促销活动" << std::endl;
        } else {
            std::cout << "策略类型: " << info.strategyName << std::endl;
            std::cout << "策略详情: " << info.strategyDescription << std::endl;
            
            // 根据不同策略类型提供详细说明
            if (info.strategyName.find("折扣") != std::string::npos) {
                std::cout << "\n💡 使用说明:" << std::endl;
                std::cout << "   - 所有商品都享受折扣优惠" << std::endl;
                std::cout << "   - 结算时会自动应用折扣" << std::endl;
            } else if (info.strategyName.find("满减") != std::string::npos) {
                std::cout << "\n💡 使用说明:" << std::endl;
                std::cout << "   - 购物车总金额达到门槛时自动减免" << std::endl;
                std::cout << "   - 结算时会显示减免金额" << std::endl;
            } else if (info.strategyName.find("第二件") != std::string::npos) {
                std::cout << "\n💡 使用说明:" << std::endl;
                std::cout << "   - 相同商品第二件及以后享受折扣" << std::endl;
                std::cout << "   - 购买多个相同商品时自动计算优惠" << std::endl;
            }
        }
        
        std::cout << "\n提示: 促销优惠会在结算时自动应用，无需手动操作" << std::endl;
        
    } catch (const std::exception& e) {
        std::cout << "获取促销信息失败: " << e.what() << std::endl;
        spdlog::error("获取促销信息异常: {}", e.what());
    }
    pauseForUser();
}

void displayDatabaseStats(const DatabaseStats& stats) {
    std::cout << "\n=== 数据库统计信息 ===" << std::endl;
    std::cout << "用户统计:" << std::endl;
    std::cout << "  总用户数: " << stats.totalUsers << std::endl;
    std::cout << "  管理员数: " << stats.adminUsers << std::endl;
    std::cout << "  普通用户: " << (stats.totalUsers - stats.adminUsers) << std::endl;
    
    std::cout << "\n商品统计:" << std::endl;
    std::cout << "  总商品数: " << stats.totalProducts << std::endl;
    std::cout << "  总库存量: " << stats.totalStock << std::endl;
    
    std::cout << "\n分类统计:" << std::endl;
    for (const auto& category : stats.categoryStats) {
        std::cout << "  " << category.first << ": " << category.second << " 个商品" << std::endl;
    }
    
    std::cout << "\n订单统计:" << std::endl;
    std::cout << "  总订单数: " << stats.totalOrders << std::endl;
    std::cout << "  总营业额: ¥" << std::fixed << std::setprecision(2) << stats.totalRevenue << std::endl;
    
    std::cout << "\n订单状态统计:" << std::endl;
    for (const auto& status : stats.orderStatusStats) {
        std::cout << "  " << status.first << ": " << status.second << " 个订单" << std::endl;
    }
}

void displayUserList(const std::vector<UserInfo>& users) {
    std::cout << "\n=== 最近用户列表 ===" << std::endl;
    if (users.empty()) {
        std::cout << "暂无用户数据" << std::endl;
        return;
    }
    
    std::cout << std::left << std::setw(5) << "ID" 
              << std::setw(15) << "用户名" 
              << std::setw(25) << "邮箱" 
              << std::setw(10) << "角色" 
              << std::setw(10) << "状态" 
              << std::setw(20) << "注册时间" 
              << std::endl;
    std::cout << "-------------------------------------------------------------------------------------" << std::endl;
    
    for (const auto& user : users) {
        std::cout << std::left << std::setw(5) << user.id 
                  << std::setw(15) << user.username 
                  << std::setw(25) << user.email 
                  << std::setw(10) << user.role 
                  << std::setw(10) << user.status 
                  << std::setw(20) << user.createdAt.substr(0, 19) // 只显示日期和时间部分
                  << std::endl;
    }
}

void displayProductSales(const std::vector<ProductSalesInfo>& products) {
    std::cout << "\n=== 热门商品统计 ===" << std::endl;
    if (products.empty()) {
        std::cout << "暂无商品数据" << std::endl;
        return;
    }
    
    std::cout << std::left << std::setw(5) << "ID" 
              << std::setw(20) << "商品名称" 
              << std::setw(10) << "价格" 
              << std::setw(8) << "库存" 
              << std::setw(12) << "分类" 
              << std::setw(8) << "销量" 
              << std::endl;
    std::cout << "------------------------------------------------------------------------" << std::endl;
    
    for (const auto& product : products) {
        std::cout << std::left << std::setw(5) << product.id 
                  << std::setw(20) << product.name 
                  << std::setw(10) << std::fixed << std::setprecision(2) << product.price 
                  << std::setw(8) << product.stock 
                  << std::setw(12) << product.category 
                  << std::setw(8) << product.totalSold 
                  << std::endl;
    }
}

void showAdminMainMenu(MicroBusinessClient& client) {
    while (true) {
        // 清屏
        system("cls");
        
        std::cout << "=== 管理员系统主界面 ===" << std::endl;
        std::cout << "1. 促销策略管理" << std::endl;
        std::cout << "2. 数据库统计信息" << std::endl;
        std::cout << "3. 用户管理信息" << std::endl;
        std::cout << "4. 商品销售统计" << std::endl;
        std::cout << "5. 注销登录" << std::endl;
        std::cout << "6. 退出系统" << std::endl;
        std::cout << "请选择操作: ";
        
        int choice;
        if (!(std::cin >> choice)) {
            clearInputBuffer();
            std::cout << "输入无效，请输入数字!" << std::endl;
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
                } catch (const std::exception& e) {
                    std::cout << "促销策略管理异常: " << e.what() << std::endl;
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
                } catch (const std::exception& e) {
                    std::cout << "获取数据库统计信息失败: " << e.what() << std::endl;
                    spdlog::error("获取数据库统计信息异常: {}", e.what());
                }
                spdlog::debug("管理员完成数据库统计信息查看");
                pauseForUser();
                break;
            }
            case 3: { // 用户管理信息
                try {
                    spdlog::debug("管理员查看用户列表");
                    auto users = client.getRecentUsers(20);
                    displayUserList(users);
                } catch (const std::exception& e) {
                    std::cout << "获取用户列表失败: " << e.what() << std::endl;
                    spdlog::error("获取用户列表异常: {}", e.what());
                }
                spdlog::debug("管理员完成用户列表查看");
                pauseForUser();
                break;
            }
            case 4: { // 商品销售统计
                try {
                    spdlog::debug("管理员查看商品销售统计");
                    auto products = client.getPopularProducts(15);
                    displayProductSales(products);
                } catch (const std::exception& e) {
                    std::cout << "获取商品销售统计失败: " << e.what() << std::endl;
                    spdlog::error("获取商品销售统计异常: {}", e.what());
                }
                spdlog::debug("管理员完成商品销售统计查看");
                pauseForUser();
                break;
            }
            case 5: { // 注销登录
                client.logout();
                std::cout << "管理员注销成功!" << std::endl;
                spdlog::info("管理员注销登录");
                spdlog::debug("管理员注销操作完成");
                pauseForUser();
                return;
            }
            case 6: { // 退出系统
                client.logout();
                std::cout << "谢谢使用管理员系统!" << std::endl;
                spdlog::info("管理员退出系统");
                exit(0);
            }
            default:
                std::cout << "无效选择!" << std::endl;
                spdlog::warn("管理员选择无效菜单项: {}", choice);
                pauseForUser();
                break;
        }
    }
}

int main() {
    spdlog::info("微商系统客户端启动");
    
    std::string serverAddress = "127.0.0.1";
    int serverPort = 8080;
    
    MicroBusinessClient client(serverAddress, serverPort);
    
    while (true) {
        // 清屏
        system("cls");
        
        std::cout << "=== 微商系统客户端 ===" << std::endl;
        
        // 根据登录状态显示不同菜单
        if (client.hasActiveSession()) {
            std::cout << "1. 注销登录" << std::endl;
            std::cout << "2. 浏览商品" << std::endl;
            std::cout << "3. 查看购物车" << std::endl;
            std::cout << "4. 全部结算" << std::endl;
            std::cout << "5. 选择性结算" << std::endl;
            std::cout << "6. 查看促销活动" << std::endl;
            std::cout << "7. 退出" << std::endl;
        } else {
            std::cout << "1. 用户登录" << std::endl;
            std::cout << "2. 管理员登录" << std::endl;
            std::cout << "3. 注册" << std::endl;
            std::cout << "4. 退出" << std::endl;
        }
        
        std::cout << "请选择操作: ";
        
        int choice;
        if (!(std::cin >> choice)) {
            clearInputBuffer();
            std::cout << "输入无效，请输入数字!" << std::endl;
            spdlog::warn("用户输入无效选择");
            pauseForUser();
            continue;
        }
        clearInputBuffer();
        
        if (!client.hasActiveSession()) {
            // 未登录状态的菜单处理
            switch (choice) {
                case 1: { // 用户登录
                    std::string username, password;
                    std::cout << "用户名: ";
                    std::getline(std::cin, username);
                    std::cout << "密码: ";
                    std::getline(std::cin, password);
                    
                    spdlog::info("用户尝试登录: {}", username);
                    if (client.login(username, password)) {
                        std::cout << "用户登录成功!" << std::endl;
                        spdlog::info("用户登录成功: {}", username);
                    } else {
                        std::cout << "登录失败!" << std::endl;
                        spdlog::warn("用户登录失败: {}", username);
                    }
                    spdlog::debug("用户登录操作完成，等待用户确认");
                    pauseForUser();
                    break;
                }
                case 2: { // 管理员登录
                    std::string username, password;
                    std::cout << "管理员用户名: ";
                    std::getline(std::cin, username);
                    std::cout << "管理员密码: ";
                    std::getline(std::cin, password);
                    
                    spdlog::info("管理员尝试登录: {}", username);
                    if (client.login(username, password)) {
                        std::cout << "管理员登录成功!" << std::endl;
                        spdlog::info("管理员登录成功: {}", username);
                        
                        // 直接进入管理员界面
                        try {
                            showAdminMainMenu(client);
                        } catch (const std::exception& e) {
                            std::cout << "管理员系统异常: " << e.what() << std::endl;
                            spdlog::error("管理员系统异常: {}", e.what());
                            spdlog::debug("管理员系统异常处理完成");
                            pauseForUser();
                        }
                    } else {
                        std::cout << "管理员登录失败!" << std::endl;
                        spdlog::warn("管理员登录失败: {}", username);
                        spdlog::debug("管理员登录失败处理完成");
                        pauseForUser();
                    }
                    break;
                }
                case 3: { // 注册
                    std::string username, password, email;
                    std::cout << "用户名: ";
                    std::getline(std::cin, username);
                    std::cout << "密码: ";
                    std::getline(std::cin, password);
                    std::cout << "邮箱: ";
                    std::getline(std::cin, email);
                    
                    spdlog::info("用户尝试注册: {}", username);
                    if (client.registerUser(username, password, email)) {
                        std::cout << "注册成功!" << std::endl;
                        spdlog::info("用户注册成功: {}", username);
                    } else {
                        std::cout << "注册失败!" << std::endl;
                        spdlog::warn("用户注册失败: {}", username);
                    }
                    spdlog::debug("用户注册操作完成，等待用户确认");
                    pauseForUser();
                    break;
                }
                case 4: // 退出
                    std::cout << "谢谢使用!" << std::endl;
                    spdlog::info("客户端正常退出");
                    return 0;
                default:
                    std::cout << "无效选择!" << std::endl;
                    spdlog::warn("用户选择无效菜单项: {}", choice);
                    pauseForUser();
                    break;
            }
        } else {
            // 已登录状态的菜单处理
            switch (choice) {
                case 1: { // 注销登录
                    client.logout();
                    std::cout << "注销成功!" << std::endl;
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
                            std::cout << "\n是否要添加商品到购物车? (y/n): ";
                            char addChoice;
                            std::cin >> addChoice;
                            clearInputBuffer();
                            
                            if (addChoice == 'y' || addChoice == 'Y') {
                                int productId;
                                std::cout << "请输入要添加的商品ID: ";
                                if (std::cin >> productId) {
                                    clearInputBuffer();
                                    spdlog::debug("用户选择添加商品到购物车: ID {}", productId);
                                    if (client.addToCart(productId)) {
                                        std::cout << "添加成功!" << std::endl;
                                    } else {
                                        std::cout << "添加失败!" << std::endl;
                                    }
                                } else {
                                    clearInputBuffer();
                                    std::cout << "输入无效!" << std::endl;
                                    spdlog::warn("用户输入无效商品ID");
                                }
                            }
                        }
                    } catch (const std::exception& e) {
                        std::cout << "获取商品列表失败: " << e.what() << std::endl;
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
                            std::cout << "\n购物车操作:" << std::endl;
                            std::cout << "1. 修改数量" << std::endl;
                            std::cout << "2. 移除商品" << std::endl;
                            std::cout << "3. 返回主菜单" << std::endl;
                            std::cout << "请选择: ";
                            
                            int cartChoice;
                            if (std::cin >> cartChoice) {
                                clearInputBuffer();
                                
                                if (cartChoice == 1) {
                                    int productId, quantity;
                                    std::cout << "请输入商品ID: ";
                                    if (std::cin >> productId) {
                                        std::cout << "请输入新数量: ";
                                        if (std::cin >> quantity) {
                                            clearInputBuffer();
                                            spdlog::info("用户修改购物车商品: ID {}, 新数量 {}", productId, quantity);
                                            if (client.updateCartItem(productId, quantity)) {
                                                std::cout << "修改成功!" << std::endl;
                                            } else {
                                                std::cout << "修改失败!" << std::endl;
                                            }
                                        } else {
                                            clearInputBuffer();
                                            std::cout << "输入无效!" << std::endl;
                                            spdlog::warn("用户输入无效数量");
                                        }
                                    } else {
                                        clearInputBuffer();
                                        std::cout << "输入无效!" << std::endl;
                                        spdlog::warn("用户输入无效商品ID");
                                    }
                                } else if (cartChoice == 2) {
                                    int productId;
                                    std::cout << "请输入要移除的商品ID: ";
                                    if (std::cin >> productId) {
                                        clearInputBuffer();
                                        spdlog::info("用户移除购物车商品: ID {}", productId);
                                        if (client.removeFromCart(productId)) {
                                            std::cout << "移除成功!" << std::endl;
                                        } else {
                                            std::cout << "移除失败!" << std::endl;
                                        }
                                    } else {
                                        clearInputBuffer();
                                        std::cout << "输入无效!" << std::endl;
                                        spdlog::warn("用户输入无效商品ID");
                                    }
                                }
                            } else {
                                clearInputBuffer();
                                std::cout << "输入无效!" << std::endl;
                                spdlog::warn("用户在购物车操作中输入无效选择");
                            }
                        }
                    } catch (const std::exception& e) {
                        std::cout << "获取购物车失败: " << e.what() << std::endl;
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
                            std::cout << "全部结算成功!" << std::endl;
                            spdlog::info("全部结算成功，订单ID: {}", order.id);
                        } else {
                            std::cout << "全部结算失败!" << std::endl;
                            spdlog::warn("全部结算失败");
                        }
                    } catch (const std::exception& e) {
                        std::cout << "全部结算失败: " << e.what() << std::endl;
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
                            std::cout << "购物车为空，无法进行选择性结算!" << std::endl;
                            spdlog::warn("选择性结算失败：购物车为空");
                            pauseForUser();
                            break;
                        }
                        
                        // 显示购物车
                        displayCart(cartItems);
                        
                        std::cout << "\n=== 选择性结算 ===" << std::endl;
                        std::cout << "请选择要结算的商品（格式：商品ID:数量,商品ID:数量...）" << std::endl;
                        std::cout << "例如：1:2,3:1 表示商品1结算2个，商品3结算1个" << std::endl;
                        std::cout << "输入选择: ";
                        
                        std::string input;
                        std::getline(std::cin, input);
                        
                        if (input.empty()) {
                            std::cout << "未输入任何选择!" << std::endl;
                            spdlog::warn("选择性结算：用户未输入任何选择");
                            pauseForUser();
                            break;
                        }
                        
                        // 解析用户输入
                        std::map<int, int> selectedItems;
                        std::stringstream ss(input);
                        std::string pair;
                        bool parseError = false;
                        
                        while (std::getline(ss, pair, ',')) {
                            size_t colonPos = pair.find(':');
                            if (colonPos == std::string::npos) {
                                std::cout << "输入格式错误: " << pair << std::endl;
                                parseError = true;
                                break;
                            }
                            
                            try {
                                int productId = std::stoi(pair.substr(0, colonPos));
                                int quantity = std::stoi(pair.substr(colonPos + 1));
                                
                                if (productId <= 0 || quantity <= 0) {
                                    std::cout << "商品ID和数量必须大于0: " << pair << std::endl;
                                    parseError = true;
                                    break;
                                }
                                
                                selectedItems[productId] = quantity;
                            } catch (const std::exception& e) {
                                std::cout << "数字格式错误: " << pair << std::endl;
                                parseError = true;
                                break;
                            }
                        }
                        
                        if (parseError || selectedItems.empty()) {
                            std::cout << "输入解析失败，请检查格式!" << std::endl;
                            spdlog::warn("选择性结算：输入解析失败");
                            pauseForUser();
                            break;
                        }
                        
                        // 显示选择的商品
                        std::cout << "\n选择的商品:" << std::endl;
                        for (const auto& item : selectedItems) {
                            std::cout << "商品ID: " << item.first << ", 数量: " << item.second << std::endl;
                        }
                        
                        std::cout << "\n确认选择性结算? (y/n): ";
                        char confirm;
                        std::cin >> confirm;
                        clearInputBuffer();
                        
                        if (confirm == 'y' || confirm == 'Y') {
                            spdlog::info("用户确认选择性结算，选择商品数量: {}", selectedItems.size());
                            auto order = client.checkoutSelected(selectedItems);
                            if (order.id > 0) {
                                displayOrder(order);
                                std::cout << "选择性结算成功!" << std::endl;
                                spdlog::info("选择性结算成功，订单ID: {}", order.id);
                            } else {
                                std::cout << "选择性结算失败!" << std::endl;
                                spdlog::warn("选择性结算失败");
                            }
                        } else {
                            std::cout << "已取消选择性结算!" << std::endl;
                        }
                        
                    } catch (const std::exception& e) {
                        std::cout << "选择性结算失败: " << e.what() << std::endl;
                        spdlog::error("选择性结算异常: {}", e.what());
                    }
                    pauseForUser();
                    break;
                }
                case 6: { // 查看促销活动
                    try {
                        spdlog::info("用户查看促销活动");
                        showPromotions(client);
                    } catch (const std::exception& e) {
                        std::cout << "查看促销活动异常: " << e.what() << std::endl;
                        spdlog::error("查看促销活动异常: {}", e.what());
                        pauseForUser();
                    }
                    break;
                }
                case 7: // 退出
                    client.logout();
                    std::cout << "谢谢使用!" << std::endl;
                    spdlog::info("客户端退出");
                    return 0;
                default:
                    std::cout << "无效选择!" << std::endl;
                    spdlog::warn("用户选择无效菜单项: {}", choice);
                    pauseForUser();
                    break;
            }
        }
    }
    
    return 0;
}