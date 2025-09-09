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

void clearInputBuffer() {
    std::cin.clear();
    std::cin.ignore(std::numeric_limits<std::streamsize>::max(), '\n');
}

void pauseForUser() {
    std::cout << "\n按回车键继续...";
    std::cin.get();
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
            std::cout << "6. 退出" << std::endl;
        } else {
            std::cout << "1. 登录" << std::endl;
            std::cout << "2. 注册" << std::endl;
            std::cout << "3. 退出" << std::endl;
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
                case 1: { // 登录
                    std::string username, password;
                    std::cout << "用户名: ";
                    std::getline(std::cin, username);
                    std::cout << "密码: ";
                    std::getline(std::cin, password);
                    
                    spdlog::info("用户尝试登录: {}", username);
                    if (client.login(username, password)) {
                        std::cout << "登录成功!" << std::endl;
                        spdlog::info("用户登录成功: {}", username);
                    } else {
                        std::cout << "登录失败!" << std::endl;
                        spdlog::warn("用户登录失败: {}", username);
                    }
                    pauseForUser();
                    break;
                }
                case 2: { // 注册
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
                    pauseForUser();
                    break;
                }
                case 3: // 退出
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
                case 6: // 退出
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