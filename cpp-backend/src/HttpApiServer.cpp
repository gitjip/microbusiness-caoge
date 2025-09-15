#include "HttpApiServer.h"
#include <iostream>
#include <sstream>
#include <iomanip>
#include <spdlog/spdlog.h>

HttpApiServer::HttpApiServer(int httpPort, const std::string& javaAddr, int javaPort)
    : port(httpPort), javaServerAddress(javaAddr), javaServerPort(javaPort), running(false) {
    
    server = std::make_unique<httplib::Server>();
    businessClient = std::make_unique<MicroBusinessClient>(javaServerAddress, javaServerPort);
    
    spdlog::info("HTTP API服务器初始化完成，端口: {}, Java服务器: {}:{}", 
                 port, javaServerAddress, javaServerPort);
}

HttpApiServer::~HttpApiServer() {
    stop();
}

bool HttpApiServer::start() {
    if (running) {
        spdlog::warn("HTTP API服务器已在运行");
        return false;
    }

    // 连接到Java服务器
    if (!businessClient->connectToServer()) {
        spdlog::error("无法连接到Java服务器 {}:{}", javaServerAddress, javaServerPort);
        return false;
    }

    setupRoutes();
    
    running = true;
    
    // 在单独线程中启动服务器
    serverThread = std::thread([this]() {
        spdlog::info("HTTP API服务器启动在端口: {}", port);
        spdlog::info("Vue3前端可访问: http://localhost:{}/api/", port);
        
        if (!server->listen("0.0.0.0", port)) {
            spdlog::error("HTTP API服务器启动失败");
            running = false;
        }
    });

    // 等待一下确保服务器启动
    std::this_thread::sleep_for(std::chrono::milliseconds(500));
    
    return running;
}

void HttpApiServer::stop() {
    if (running) {
        running = false;
        
        if (server) {
            server->stop();
        }
        
        if (serverThread.joinable()) {
            serverThread.join();
        }
        
        if (businessClient) {
            businessClient->disconnectFromServer();
        }
        
        spdlog::info("HTTP API服务器已停止");
    }
}

bool HttpApiServer::isRunning() const {
    return running;
}

void HttpApiServer::setupRoutes() {
    // 设置CORS中间件
    server->set_pre_routing_handler([this](const httplib::Request& req, httplib::Response& res) {
        setCorsHeaders(res);
        return httplib::Server::HandlerResponse::Unhandled;
    });

    // 处理OPTIONS请求（CORS预检）
    server->Options("/.*", [this](const httplib::Request& req, httplib::Response& res) {
        setCorsHeaders(res);
        return;
    });

    // 用户认证路由
    server->Post("/api/login", [this](const httplib::Request& req, httplib::Response& res) {
        handleLogin(req, res);
    });
    
    server->Post("/api/register", [this](const httplib::Request& req, httplib::Response& res) {
        handleRegister(req, res);
    });
    
    server->Post("/api/logout", [this](const httplib::Request& req, httplib::Response& res) {
        handleLogout(req, res);
    });
    
    server->Get("/api/user/info", [this](const httplib::Request& req, httplib::Response& res) {
        handleUserInfo(req, res);
    });

    // 产品路由
    server->Get("/api/products", [this](const httplib::Request& req, httplib::Response& res) {
        handleGetProducts(req, res);
    });
    
    server->Get("/api/categories", [this](const httplib::Request& req, httplib::Response& res) {
        handleGetCategories(req, res);
    });

    // 购物车路由
    server->Get("/api/cart", [this](const httplib::Request& req, httplib::Response& res) {
        handleGetCart(req, res);
    });
    
    server->Post("/api/cart/add", [this](const httplib::Request& req, httplib::Response& res) {
        handleAddToCart(req, res);
    });
    
    server->Put("/api/cart/update", [this](const httplib::Request& req, httplib::Response& res) {
        handleUpdateCart(req, res);
    });
    
    server->Delete("/api/cart/remove", [this](const httplib::Request& req, httplib::Response& res) {
        handleRemoveFromCart(req, res);
    });
    
    server->Post("/api/cart/checkout", [this](const httplib::Request& req, httplib::Response& res) {
        handleCheckout(req, res);
    });
    
    server->Post("/api/cart/calculate-discount", [this](const httplib::Request& req, httplib::Response& res) {
        handleCalculateDiscount(req, res);
    });

    // 管理员路由
    server->Get("/api/admin/stats", [this](const httplib::Request& req, httplib::Response& res) {
        handleAdminStats(req, res);
    });
    
    server->Get("/api/admin/users", [this](const httplib::Request& req, httplib::Response& res) {
        handleAdminUsers(req, res);
    });
    
    server->Get("/api/admin/products", [this](const httplib::Request& req, httplib::Response& res) {
        handleAdminProducts(req, res);
    });
    
    server->Get("/api/admin/logs", [this](const httplib::Request& req, httplib::Response& res) {
        handleAdminLogs(req, res);
    });

    // 促销路由
    server->Get("/api/promotion/info", [this](const httplib::Request& req, httplib::Response& res) {
        handleGetPromotionInfo(req, res);
    });

    spdlog::info("HTTP API路由设置完成");
}

void HttpApiServer::handleLogin(const httplib::Request& req, httplib::Response& res) {
    try {
        Json::Value requestData;
        Json::Reader reader;
        
        if (!reader.parse(req.body, requestData)) {
            res.status = 400;
            res.set_content(createErrorResponse("无效的JSON格式").toStyledString(), "application/json");
            return;
        }

        std::string username = requestData["username"].asString();
        std::string password = requestData["password"].asString();

        spdlog::info("登录请求: {}", username);

        if (businessClient->login(username, password)) {
            Json::Value response = createSuccessResponse();
            response["sessionToken"] = businessClient->getSessionId(); // 使用现有的sessionId作为token
            
            UserInfo userInfo = businessClient->getCurrentUserInfo();
            response["user"] = userInfoToJson(userInfo);
            
            res.set_content(response.toStyledString(), "application/json");
            spdlog::info("用户 {} 登录成功", username);
        } else {
            res.status = 401;
            res.set_content(createErrorResponse("用户名或密码错误").toStyledString(), "application/json");
            spdlog::warn("用户 {} 登录失败", username);
        }
    } catch (const std::exception& e) {
        res.status = 500;
        res.set_content(createErrorResponse("服务器内部错误").toStyledString(), "application/json");
        spdlog::error("登录处理异常: {}", e.what());
    }
}

void HttpApiServer::handleRegister(const httplib::Request& req, httplib::Response& res) {
    try {
        Json::Value requestData;
        Json::Reader reader;
        
        if (!reader.parse(req.body, requestData)) {
            res.status = 400;
            res.set_content(createErrorResponse("无效的JSON格式").toStyledString(), "application/json");
            return;
        }

        std::string username = requestData["username"].asString();
        std::string password = requestData["password"].asString();
        std::string email = requestData["email"].asString();

        spdlog::info("注册请求: {}, 邮箱: {}", username, email);

        if (businessClient->registerUser(username, password, email)) {
            Json::Value response = createSuccessResponse();
            response["message"] = "注册成功";
            
            res.set_content(response.toStyledString(), "application/json");
            spdlog::info("用户 {} 注册成功", username);
        } else {
            res.status = 400;
            res.set_content(createErrorResponse("注册失败，用户名或邮箱可能已存在").toStyledString(), "application/json");
            spdlog::warn("用户 {} 注册失败", username);
        }
    } catch (const std::exception& e) {
        res.status = 500;
        res.set_content(createErrorResponse("服务器内部错误").toStyledString(), "application/json");
        spdlog::error("注册处理异常: {}", e.what());
    }
}

void HttpApiServer::handleLogout(const httplib::Request& req, httplib::Response& res) {
    try {
        businessClient->logout();
        
        Json::Value response = createSuccessResponse();
        response["message"] = "退出登录成功";
        
        res.set_content(response.toStyledString(), "application/json");
        spdlog::info("用户退出登录");
    } catch (const std::exception& e) {
        res.status = 500;
        res.set_content(createErrorResponse("服务器内部错误").toStyledString(), "application/json");
        spdlog::error("退出登录处理异常: {}", e.what());
    }
}

void HttpApiServer::handleUserInfo(const httplib::Request& req, httplib::Response& res) {
    try {
        if (!validateSession(req)) {
            res.status = 401;
            res.set_content(createErrorResponse("未授权访问").toStyledString(), "application/json");
            return;
        }

        UserInfo userInfo = businessClient->getCurrentUserInfo();
        Json::Value response = createSuccessResponse(userInfoToJson(userInfo));
        
        res.set_content(response.toStyledString(), "application/json");
    } catch (const std::exception& e) {
        res.status = 500;
        res.set_content(createErrorResponse("服务器内部错误").toStyledString(), "application/json");
        spdlog::error("获取用户信息异常: {}", e.what());
    }
}

void HttpApiServer::handleGetProducts(const httplib::Request& req, httplib::Response& res) {
    try {
        std::vector<Product> products = businessClient->getProductList();
        
        Json::Value productsArray(Json::arrayValue);
        for (const auto& product : products) {
            productsArray.append(productToJson(product));
        }
        
        res.set_content(productsArray.toStyledString(), "application/json");
        spdlog::debug("返回商品列表，数量: {}", products.size());
    } catch (const std::exception& e) {
        res.status = 500;
        res.set_content(createErrorResponse("服务器内部错误").toStyledString(), "application/json");
        spdlog::error("获取商品列表异常: {}", e.what());
    }
}

void HttpApiServer::handleGetCategories(const httplib::Request& req, httplib::Response& res) {
    try {
        std::vector<std::string> categories = businessClient->getCategories();
        
        Json::Value categoriesArray(Json::arrayValue);
        for (const auto& category : categories) {
            categoriesArray.append(category);
        }
        
        res.set_content(categoriesArray.toStyledString(), "application/json");
        spdlog::debug("返回分类列表，数量: {}", categories.size());
    } catch (const std::exception& e) {
        res.status = 500;
        res.set_content(createErrorResponse("服务器内部错误").toStyledString(), "application/json");
        spdlog::error("获取分类列表异常: {}", e.what());
    }
}

void HttpApiServer::handleGetCart(const httplib::Request& req, httplib::Response& res) {
    try {
        if (!validateSession(req)) {
            res.status = 401;
            res.set_content(createErrorResponse("未授权访问").toStyledString(), "application/json");
            return;
        }

        std::vector<CartItem> cartItems = businessClient->getCart();
        
        Json::Value cartArray(Json::arrayValue);
        for (const auto& item : cartItems) {
            cartArray.append(cartItemToJson(item));
        }
        
        res.set_content(cartArray.toStyledString(), "application/json");
        spdlog::debug("返回购物车内容，数量: {}", cartItems.size());
    } catch (const std::exception& e) {
        res.status = 500;
        res.set_content(createErrorResponse("服务器内部错误").toStyledString(), "application/json");
        spdlog::error("获取购物车异常: {}", e.what());
    }
}

void HttpApiServer::handleAddToCart(const httplib::Request& req, httplib::Response& res) {
    try {
        if (!validateSession(req)) {
            res.status = 401;
            res.set_content(createErrorResponse("未授权访问").toStyledString(), "application/json");
            return;
        }

        Json::Value requestData;
        Json::Reader reader;
        
        if (!reader.parse(req.body, requestData)) {
            res.status = 400;
            res.set_content(createErrorResponse("无效的JSON格式").toStyledString(), "application/json");
            return;
        }

        int productId = requestData["productId"].asInt();

        if (businessClient->addToCart(productId)) {
            Json::Value response = createSuccessResponse();
            response["message"] = "添加到购物车成功";
            
            res.set_content(response.toStyledString(), "application/json");
            spdlog::info("商品 {} 添加到购物车成功", productId);
        } else {
            res.status = 400;
            res.set_content(createErrorResponse("添加到购物车失败").toStyledString(), "application/json");
            spdlog::warn("商品 {} 添加到购物车失败", productId);
        }
    } catch (const std::exception& e) {
        res.status = 500;
        res.set_content(createErrorResponse("服务器内部错误").toStyledString(), "application/json");
        spdlog::error("添加到购物车异常: {}", e.what());
    }
}

// 继续实现其他处理方法...
void HttpApiServer::handleAdminStats(const httplib::Request& req, httplib::Response& res) {
    try {
        if (!validateSession(req)) {
            res.status = 401;
            res.set_content(createErrorResponse("未授权访问").toStyledString(), "application/json");
            return;
        }

        DatabaseStats stats = businessClient->getDatabaseStats();
        Json::Value response = createSuccessResponse(databaseStatsToJson(stats));
        
        res.set_content(response.toStyledString(), "application/json");
        spdlog::debug("返回数据库统计信息");
    } catch (const std::exception& e) {
        res.status = 500;
        res.set_content(createErrorResponse("服务器内部错误").toStyledString(), "application/json");
        spdlog::error("获取统计信息异常: {}", e.what());
    }
}

// 工具方法实现
void HttpApiServer::setCorsHeaders(httplib::Response& res) {
    res.set_header("Access-Control-Allow-Origin", "*");
    res.set_header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
    res.set_header("Access-Control-Allow-Headers", "Content-Type, Authorization, Session-Token");
}

Json::Value HttpApiServer::createErrorResponse(const std::string& message, int code) {
    Json::Value response;
    response["success"] = false;
    response["message"] = message;
    response["code"] = code;
    return response;
}

Json::Value HttpApiServer::createSuccessResponse(const Json::Value& data) {
    Json::Value response;
    response["success"] = true;
    if (!data.isNull()) {
        response["data"] = data;
    }
    return response;
}

bool HttpApiServer::validateSession(const httplib::Request& req) {
    auto sessionHeader = req.get_header_value("Session-Token");
    return !sessionHeader.empty() && businessClient->hasActiveSession();
}

Json::Value HttpApiServer::productToJson(const Product& product) {
    Json::Value json;
    json["id"] = product.id;
    json["name"] = product.name;
    json["price"] = product.price;
    json["stock"] = product.stock;
    json["category"] = product.category;
    json["description"] = product.description;
    return json;
}

Json::Value HttpApiServer::cartItemToJson(const CartItem& item) {
    Json::Value json;
    json["productId"] = item.productId;
    json["productName"] = item.productName;
    json["price"] = item.price;
    json["quantity"] = item.quantity;
    json["subtotal"] = item.subtotal;
    return json;
}

Json::Value HttpApiServer::userInfoToJson(const UserInfo& user) {
    Json::Value json;
    json["id"] = user.id;
    json["username"] = user.username;
    json["email"] = user.email;
    json["role"] = user.role;
    json["status"] = user.status;
    json["createdAt"] = user.createdAt;
    return json;
}

Json::Value HttpApiServer::databaseStatsToJson(const DatabaseStats& stats) {
    Json::Value json;
    json["totalUsers"] = stats.totalUsers;
    json["adminUsers"] = stats.adminUsers;
    json["totalProducts"] = stats.totalProducts;
    json["totalStock"] = stats.totalStock;
    json["totalOrders"] = stats.totalOrders;
    json["totalRevenue"] = stats.totalRevenue;
    return json;
}

// 缺失的处理方法实现
void HttpApiServer::handleUpdateCart(const httplib::Request& req, httplib::Response& res) {
    try {
        Json::Value requestData;
        Json::Reader reader;
        
        if (!reader.parse(req.body, requestData)) {
            res.status = 400;
            res.set_content(createErrorResponse("无效的JSON格式").toStyledString(), "application/json");
            return;
        }

        if (!validateSession(req)) {
            res.status = 401;
            res.set_content(createErrorResponse("用户未登录").toStyledString(), "application/json");
            return;
        }

        int productId = requestData["productId"].asInt();
        int quantity = requestData["quantity"].asInt();

        if (businessClient->updateCartItem(productId, quantity)) {
            res.set_content(createSuccessResponse().toStyledString(), "application/json");
            spdlog::info("购物车更新成功: 商品ID {}, 数量 {}", productId, quantity);
        } else {
            res.status = 400;
            res.set_content(createErrorResponse("更新购物车失败").toStyledString(), "application/json");
            spdlog::warn("购物车更新失败: 商品ID {}, 数量 {}", productId, quantity);
        }
    } catch (const std::exception& e) {
        res.status = 500;
        res.set_content(createErrorResponse("服务器内部错误").toStyledString(), "application/json");
        spdlog::error("更新购物车异常: {}", e.what());
    }
}

void HttpApiServer::handleRemoveFromCart(const httplib::Request& req, httplib::Response& res) {
    try {
        Json::Value requestData;
        Json::Reader reader;
        
        if (!reader.parse(req.body, requestData)) {
            res.status = 400;
            res.set_content(createErrorResponse("无效的JSON格式").toStyledString(), "application/json");
            return;
        }

        if (!validateSession(req)) {
            res.status = 401;
            res.set_content(createErrorResponse("用户未登录").toStyledString(), "application/json");
            return;
        }

        int productId = requestData["productId"].asInt();

        if (businessClient->removeFromCart(productId)) {
            res.set_content(createSuccessResponse().toStyledString(), "application/json");
            spdlog::info("从购物车移除商品成功: 商品ID {}", productId);
        } else {
            res.status = 400;
            res.set_content(createErrorResponse("移除商品失败").toStyledString(), "application/json");
            spdlog::warn("从购物车移除商品失败: 商品ID {}", productId);
        }
    } catch (const std::exception& e) {
        res.status = 500;
        res.set_content(createErrorResponse("服务器内部错误").toStyledString(), "application/json");
        spdlog::error("移除购物车商品异常: {}", e.what());
    }
}

void HttpApiServer::handleCheckout(const httplib::Request& req, httplib::Response& res) {
    try {
        if (!validateSession(req)) {
            res.status = 401;
            res.set_content(createErrorResponse("用户未登录").toStyledString(), "application/json");
            return;
        }

        Json::Value requestData;
        Json::Reader reader;
        
        if (req.body.empty() || !reader.parse(req.body, requestData)) {
            // 全部结算
            Order order = businessClient->checkout();
            Json::Value response = createSuccessResponse();
            response["order"] = orderToJson(order);
            res.set_content(response.toStyledString(), "application/json");
            spdlog::info("购物车结算成功");
        } else {
            // 选择性结算
            std::map<int, int> selectedItems;
            if (requestData.isMember("selectedItems") && requestData["selectedItems"].isObject()) {
                const Json::Value& items = requestData["selectedItems"];
                for (const auto& key : items.getMemberNames()) {
                    selectedItems[std::stoi(key)] = items[key].asInt();
                }
            }
            
            Order order = businessClient->checkoutSelected(selectedItems);
            Json::Value response = createSuccessResponse();
            response["order"] = orderToJson(order);
            res.set_content(response.toStyledString(), "application/json");
            spdlog::info("选择性结算成功");
        }
    } catch (const std::exception& e) {
        res.status = 500;
        res.set_content(createErrorResponse("结算失败").toStyledString(), "application/json");
        spdlog::error("结算异常: {}", e.what());
    }
}

void HttpApiServer::handleCalculateDiscount(const httplib::Request& req, httplib::Response& res) {
    try {
        if (!validateSession(req)) {
            res.status = 401;
            res.set_content(createErrorResponse("用户未登录").toStyledString(), "application/json");
            return;
        }

        Json::Value requestData;
        Json::Reader reader;
        
        if (!reader.parse(req.body, requestData)) {
            res.status = 400;
            res.set_content(createErrorResponse("无效的JSON格式").toStyledString(), "application/json");
            return;
        }

        // 这里应该调用计算折扣的方法，暂时返回当前促销信息
        PromotionInfo promo = businessClient->getCurrentPromotionInfo();
        Json::Value response = createSuccessResponse();
        response["promotion"] = promotionInfoToJson(promo);
        res.set_content(response.toStyledString(), "application/json");
        spdlog::info("计算折扣成功");
    } catch (const std::exception& e) {
        res.status = 500;
        res.set_content(createErrorResponse("计算折扣失败").toStyledString(), "application/json");
        spdlog::error("计算折扣异常: {}", e.what());
    }
}

void HttpApiServer::handleAdminUsers(const httplib::Request& req, httplib::Response& res) {
    try {
        if (!validateSession(req)) {
            res.status = 401;
            res.set_content(createErrorResponse("用户未登录").toStyledString(), "application/json");
            return;
        }

        std::vector<UserInfo> users = businessClient->getUserManagementInfo();
        Json::Value usersArray(Json::arrayValue);
        for (const auto& user : users) {
            usersArray.append(userInfoToJson(user));
        }
        
        Json::Value response = createSuccessResponse();
        response["users"] = usersArray;
        res.set_content(response.toStyledString(), "application/json");
        spdlog::info("获取用户管理信息成功，用户数: {}", users.size());
    } catch (const std::exception& e) {
        res.status = 500;
        res.set_content(createErrorResponse("获取用户信息失败").toStyledString(), "application/json");
        spdlog::error("获取用户管理信息异常: {}", e.what());
    }
}

void HttpApiServer::handleAdminProducts(const httplib::Request& req, httplib::Response& res) {
    try {
        if (!validateSession(req)) {
            res.status = 401;
            res.set_content(createErrorResponse("用户未登录").toStyledString(), "application/json");
            return;
        }

        std::vector<ProductSalesInfo> products = businessClient->getPopularProducts();
        Json::Value productsArray(Json::arrayValue);
        for (const auto& product : products) {
            Json::Value productJson;
            productJson["id"] = product.id;
            productJson["name"] = product.name;
            productJson["price"] = product.price;
            productJson["stock"] = product.stock;
            productJson["category"] = product.category;
            productJson["totalSold"] = product.totalSold;
            productsArray.append(productJson);
        }
        
        Json::Value response = createSuccessResponse();
        response["products"] = productsArray;
        res.set_content(response.toStyledString(), "application/json");
        spdlog::info("获取商品管理信息成功，商品数: {}", products.size());
    } catch (const std::exception& e) {
        res.status = 500;
        res.set_content(createErrorResponse("获取商品信息失败").toStyledString(), "application/json");
        spdlog::error("获取商品管理信息异常: {}", e.what());
    }
}

void HttpApiServer::handleAdminLogs(const httplib::Request& req, httplib::Response& res) {
    try {
        if (!validateSession(req)) {
            res.status = 401;
            res.set_content(createErrorResponse("用户未登录").toStyledString(), "application/json");
            return;
        }

        // 获取数据库统计信息作为日志数据的一部分
        DatabaseStats stats = businessClient->getDatabaseStats();
        Json::Value response = createSuccessResponse();
        response["stats"] = databaseStatsToJson(stats);
        response["message"] = "日志统计信息";
        res.set_content(response.toStyledString(), "application/json");
        spdlog::info("获取管理员日志统计成功");
    } catch (const std::exception& e) {
        res.status = 500;
        res.set_content(createErrorResponse("获取日志信息失败").toStyledString(), "application/json");
        spdlog::error("获取管理员日志异常: {}", e.what());
    }
}

void HttpApiServer::handleGetPromotionInfo(const httplib::Request& req, httplib::Response& res) {
    try {
        PromotionInfo promo = businessClient->getCurrentPromotionInfo();
        Json::Value response = createSuccessResponse();
        response["promotion"] = promotionInfoToJson(promo);
        res.set_content(response.toStyledString(), "application/json");
        spdlog::info("获取促销信息成功");
    } catch (const std::exception& e) {
        res.status = 500;
        res.set_content(createErrorResponse("获取促销信息失败").toStyledString(), "application/json");
        spdlog::error("获取促销信息异常: {}", e.what());
    }
}

// 数据转换方法实现
Json::Value HttpApiServer::orderToJson(const Order& order) {
    Json::Value json;
    json["orderId"] = order.id;
    json["totalAmount"] = order.totalAmount;
    json["discountAmount"] = order.discountAmount;
    json["finalAmount"] = order.finalAmount;
    json["status"] = order.status;
    
    Json::Value itemsArray(Json::arrayValue);
    for (const auto& item : order.items) {
        Json::Value itemJson;
        itemJson["productId"] = item.productId;
        itemJson["productName"] = item.productName;
        itemJson["price"] = item.price;
        itemJson["quantity"] = item.quantity;
        itemsArray.append(itemJson);
    }
    json["items"] = itemsArray;
    
    return json;
}

Json::Value HttpApiServer::promotionInfoToJson(const PromotionInfo& promo) {
    Json::Value json;
    json["strategyName"] = promo.strategyName;
    json["strategyDescription"] = promo.strategyDescription;
    json["canManage"] = promo.canManage;
    return json;
}