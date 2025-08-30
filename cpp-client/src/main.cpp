#include "../include/MicroBusinessClient.h"
#include <iostream>
#include <iomanip>
#include <cstdlib>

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

int main() {
    std::string serverAddress = "127.0.0.1"; // 默认服务器地址
    int serverPort = 8080; // 默认服务器端口
    
    MicroBusinessClient client(serverAddress, serverPort);
    
    int choice;
    std::string username, password, email;
    
    do {
        std::cout << "\n=== 微商系统客户端 ===" << std::endl;
        std::cout << "1. 登录" << std::endl;
        std::cout << "2. 注册" << std::endl;
        std::cout << "3. 浏览商品" << std::endl;
        std::cout << "4. 查看购物车" << std::endl;
        std::cout << "5. 结算" << std::endl;
        std::cout << "6. 退出" << std::endl;
        std::cout << "请选择操作: ";
        std::cin >> choice;
        
        switch (choice) {
            case 1: {
                std::cout << "用户名: ";
                std::cin >> username;
                std::cout << "密码: ";
                std::cin >> password;
                
                if (client.login(username, password)) {
                    std::cout << "登录成功!" << std::endl;
                } else {
                    std::cout << "登录失败!" << std::endl;
                }
                break;
            }
            case 2: {
                std::cout << "用户名: ";
                std::cin >> username;
                std::cout << "密码: ";
                std::cin >> password;
                std::cout << "邮箱: ";
                std::cin >> email;
                
                if (client.registerUser(username, password, email)) {
                    std::cout << "注册成功!" << std::endl;
                } else {
                    std::cout << "注册失败!" << std::endl;
                }
                break;
            }
            case 3: {
                if (!client.hasActiveSession()) {
                    std::cout << "请先登录!" << std::endl;
                    break;
                }
                
                auto products = client.getProductList();
                displayProducts(products);
                
                int productChoice;
                std::cout << "\n1. 添加到购物车" << std::endl;
                std::cout << "2. 返回主菜单" << std::endl;
                std::cout << "请选择操作: ";
                std::cin >> productChoice;
                
                if (productChoice == 1) {
                    int productId;
                    std::cout << "请输入要添加的商品ID: ";
                    std::cin >> productId;
                    
                    if (client.addToCart(productId)) {
                        std::cout << "添加成功!" << std::endl;
                    } else {
                        std::cout << "添加失败!" << std::endl;
                    }
                }
                break;
            }
            case 4: {
                if (!client.hasActiveSession()) {
                    std::cout << "请先登录!" << std::endl;
                    break;
                }
                
                auto cartItems = client.getCart();
                displayCart(cartItems);
                
                if (!cartItems.empty()) {
                    int cartChoice;
                    std::cout << "\n1. 修改数量" << std::endl;
                    std::cout << "2. 移除商品" << std::endl;
                    std::cout << "3. 返回主菜单" << std::endl;
                    std::cout << "请选择操作: ";
                    std::cin >> cartChoice;
                    
                    if (cartChoice == 1) {
                        int productId, quantity;
                        std::cout << "请输入要修改的商品ID: ";
                        std::cin >> productId;
                        std::cout << "请输入新的数量: ";
                        std::cin >> quantity;
                        
                        if (client.updateCartItem(productId, quantity)) {
                            std::cout << "修改成功!" << std::endl;
                        } else {
                            std::cout << "修改失败!" << std::endl;
                        }
                    } else if (cartChoice == 2) {
                        int productId;
                        std::cout << "请输入要移除的商品ID: ";
                        std::cin >> productId;
                        
                        if (client.removeFromCart(productId)) {
                            std::cout << "移除成功!" << std::endl;
                        } else {
                            std::cout << "移除失败!" << std::endl;
                        }
                    }
                }
                break;
            }
            case 5: {
                if (!client.hasActiveSession()) {
                    std::cout << "请先登录!" << std::endl;
                    break;
                }
                
                auto order = client.checkout();
                displayOrder(order);
                break;
            }
            case 6:
                std::cout << "谢谢使用!" << std::endl;
                break;
            default:
                std::cout << "无效选择，请重新输入!" << std::endl;
                break;
        }
    } while (choice != 6);
    
    return 0;
}