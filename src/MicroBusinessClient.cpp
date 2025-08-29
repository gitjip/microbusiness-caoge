#include <iostream>
#include <string>
#include <vector>
#include <winsock2.h>
#include <ws2tcpip.h>

#pragma comment(lib, "ws2_32.lib")

using namespace std;

class MicroBusinessClient {
private:
    SOCKET sock;
    sockaddr_in serverAddr;
    
public:
    MicroBusinessClient() : sock(INVALID_SOCKET) {
        WSADATA wsaData;
        if (WSAStartup(MAKEWORD(2, 2), &wsaData) != 0) {
            cerr << "WSAStartup failed: " << WSAGetLastError() << endl;
            exit(1);
        }
    }
    
    ~MicroBusinessClient() {
        disconnect();
        WSACleanup();
    }
    
    bool connect(const string& serverAddress, int port) {
        // 创建socket
        sock = socket(AF_INET, SOCK_STREAM, IPPROTO_TCP);
        if (sock == INVALID_SOCKET) {
            cerr << "Socket creation failed: " << WSAGetLastError() << endl;
            return false;
        }
        
        // 设置服务器地址
        serverAddr.sin_family = AF_INET;
        serverAddr.sin_port = htons(port);
        inet_pton(AF_INET, serverAddress.c_str(), &serverAddr.sin_addr);
        
        // 连接服务器
        if (::connect(sock, (sockaddr*)&serverAddr, sizeof(serverAddr)) == SOCKET_ERROR) {
            cerr << "Connect failed: " << WSAGetLastError() << endl;
            closesocket(sock);
            sock = INVALID_SOCKET;
            return false;
        }
        
        cout << "已连接到服务器: " << serverAddress << ":" << port << endl;
        return true;
    }
    
    void disconnect() {
        if (sock != INVALID_SOCKET) {
            closesocket(sock);
            sock = INVALID_SOCKET;
        }
    }
    
    string sendRequest(const string& request) {
        if (sock == INVALID_SOCKET) {
            return "错误: 未连接到服务器";
        }
        
        // 发送请求
        if (send(sock, request.c_str(), request.length(), 0) == SOCKET_ERROR) {
            return "错误: 发送请求失败: " + to_string(WSAGetLastError());
        }
        
        // 接收响应
        char buffer[4096];
        int bytesReceived = recv(sock, buffer, sizeof(buffer) - 1, 0);
        if (bytesReceived == SOCKET_ERROR) {
            return "错误: 接收响应失败: " + to_string(WSAGetLastError());
        }
        
        buffer[bytesReceived] = '\0';
        return string(buffer);
    }
    
    void displayProducts() {
        string response = sendRequest("1001");
        
        if (response.substr(0, 4) == "2001") {
            cout << "\n商品列表:" << endl;
            cout << "==========================================" << endl;
            
            string productsData = response.substr(5);
            size_t pos = 0;
            while ((pos = productsData.find(';')) != string::npos) {
                string productStr = productsData.substr(0, pos);
                productsData.erase(0, pos + 1);
                
                vector<string> parts;
                size_t partPos = 0;
                while ((partPos = productStr.find(',')) != string::npos) {
                    parts.push_back(productStr.substr(0, partPos));
                    productStr.erase(0, partPos + 1);
                }
                parts.push_back(productStr);
                
                if (parts.size() >= 5) {
                    cout << "ID: " << parts[0] << endl;
                    cout << "名称: " << parts[1] << endl;
                    cout << "价格: ¥" << parts[2] << endl;
                    cout << "库存: " << parts[3] << endl;
                    cout << "描述: " << parts[4] << endl;
                    cout << "------------------------------------------" << endl;
                }
            }
        } else {
            cout << "获取商品列表失败: " << response << endl;
        }
    }
    
    void addToCart() {
        int productId;
        cout << "请输入要添加的商品ID: ";
        cin >> productId;
        cin.ignore(); // 清除输入缓冲区
        
        string response = sendRequest("1002" + to_string(productId));
        cout << "添加结果: " << response << endl;
    }
    
    void viewCart() {
        string response = sendRequest("1003");
        
        if (response.substr(0, 4) == "2003") {
            if (response.length() > 5) {
                cout << "\n购物车内容:" << endl;
                cout << "==========================================" << endl;
                
                string cartData = response.substr(5);
                size_t pos = 0;
                while ((pos = cartData.find(';')) != string::npos) {
                    string itemStr = cartData.substr(0, pos);
                    cartData.erase(0, pos + 1);
                    
                    vector<string> parts;
                    size_t partPos = 0;
                    while ((partPos = itemStr.find(',')) != string::npos) {
                        parts.push_back(itemStr.substr(0, partPos));
                        itemStr.erase(0, partPos + 1);
                    }
                    parts.push_back(itemStr);
                    
                    if (parts.size() >= 4) {
                        cout << "ID: " << parts[0] << endl;
                        cout << "名称: " << parts[1] << endl;
                        cout << "单价: ¥" << parts[2] << endl;
                        cout << "数量: " << parts[3] << endl;
                        cout << "------------------------------------------" << endl;
                    }
                }
            } else {
                cout << "购物车为空" << endl;
            }
        } else {
            cout << "获取购物车失败: " << response << endl;
        }
    }
    
    void updateCart() {
        int productId, quantity;
        cout << "请输入要修改的商品ID: ";
        cin >> productId;
        cout << "请输入新的数量: ";
        cin >> quantity;
        cin.ignore(); // 清除输入缓冲区
        
        string response = sendRequest("1004" + to_string(productId) + "," + to_string(quantity));
        cout << "修改结果: " << response << endl;
    }
    
    void removeFromCart() {
        int productId;
        cout << "请输入要移除的商品ID: ";
        cin >> productId;
        cin.ignore(); // 清除输入缓冲区
        
        string response = sendRequest("1005" + to_string(productId));
        cout << "移除结果: " << response << endl;
    }
    
    void checkout() {
        string response = sendRequest("1006");
        cout << "结算结果: " << response << endl;
    }
};

int main() {
    MicroBusinessClient client;
    
    if (!client.connect("127.0.0.1", 8888)) {
        return 1;
    }
    
    int choice;
    do {
        cout << "\n========== 微商系统客户端 ==========" << endl;
        cout << "1. 查看商品列表" << endl;
        cout << "2. 添加商品到购物车" << endl;
        cout << "3. 查看购物车" << endl;
        cout << "4. 修改购物车商品数量" << endl;
        cout << "5. 从购物车移除商品" << endl;
        cout << "6. 结算" << endl;
        cout << "0. 退出" << endl;
        cout << "请选择操作: ";
        
        cin >> choice;
        cin.ignore(); // 清除输入缓冲区
        
        switch (choice) {
            case 1:
                client.displayProducts();
                break;
            case 2:
                client.addToCart();
                break;
            case 3:
                client.viewCart();
                break;
            case 4:
                client.updateCart();
                break;
            case 5:
                client.removeFromCart();
                break;
            case 6:
                client.checkout();
                break;
            case 0:
                cout << "谢谢使用!" << endl;
                break;
            default:
                cout << "无效选择，请重新输入" << endl;
        }
    } while (choice != 0);
    
    return 0;
}