// MicroBusinessServer.java - 服务端
import java.io.*;
import java.net.*;
import java.util.*;

public class MicroBusinessServer {
    private ServerSocket serverSocket;
    private ProductManager productManager;
    
    public MicroBusinessServer(int port) throws IOException {
        serverSocket = new ServerSocket(port);
        productManager = new ProductManager();
        System.out.println("服务器启动，监听端口: " + port);
    }
    
    public void start() {
        while (true) {
            try {
                Socket clientSocket = serverSocket.accept();
                System.out.println("客户端连接: " + clientSocket.getInetAddress());
                
                // 为每个客户端创建新线程
                new ClientHandler(clientSocket, productManager).start();
            } catch (IOException e) {
                System.out.println("服务器异常: " + e.getMessage());
            }
        }
    }
    
    public static void main(String[] args) {
        try {
            MicroBusinessServer server = new MicroBusinessServer(8888);
            server.start();
        } catch (IOException e) {
            System.out.println("启动服务器失败: " + e.getMessage());
        }
    }
}

class ClientHandler extends Thread {
    private Socket clientSocket;
    private ProductManager productManager;
    private ShoppingCart cart;
    
    public ClientHandler(Socket socket, ProductManager productManager) {
        this.clientSocket = socket;
        this.productManager = productManager;
        this.cart = new ShoppingCart();
    }
    
    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                System.out.println("收到客户端消息: " + inputLine);
                
                // 解析协议
                String response = processRequest(inputLine);
                
                // 发送响应
                out.println(response);
            }
        } catch (IOException e) {
            System.out.println("处理客户端请求异常: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.out.println("关闭客户端连接异常: " + e.getMessage());
            }
        }
    }
    
    private String processRequest(String request) {
        if (request.length() < 4) {
            return "400:无效请求";
        }
        
        String command = request.substring(0, 4);
        String data = request.length() > 4 ? request.substring(4) : "";
        
        switch (command) {
            case "1001": // 获取商品列表
                return processProductListRequest();
                
            case "1002": // 添加商品到购物车
                return processAddToCartRequest(data);
                
            case "1003": // 结算
                return processCheckoutRequest();
                
            default:
                return "400:未知命令";
        }
    }
    
    private String processProductListRequest() {
        StringBuilder response = new StringBuilder("2001:");
        List<Product> products = productManager.getAllProducts();
        
        for (Product product : products) {
            response.append(product.getId()).append(",")
                   .append(product.getName()).append(",")
                   .append(product.getPrice()).append(",")
                   .append(product.getStock()).append(";");
        }
        
        return response.toString();
    }
    
    private String processAddToCartRequest(String data) {
        try {
            int productId = Integer.parseInt(data);
            Product product = productManager.getProductById(productId);
            
            if (product != null && product.getStock() > 0) {
                cart.addItem(product, 1);
                return "20020001:添加成功";
            } else {
                return "400:商品不存在或库存不足";
            }
        } catch (NumberFormatException e) {
            return "400:无效的商品ID";
        }
    }
    
    private String processCheckoutRequest() {
        if (cart.getItems().isEmpty()) {
            return "400:购物车为空";
        }
        
        double total = cart.getTotalAmount();
        // 应用促销策略
        PromotionContext context = new PromotionContext(new DiscountStrategy(0.9)); // 默认9折
        double finalTotal = context.executeStrategy(cart.getItems(), total);
        
        // 更新库存
        for (CartItem item : cart.getItems()) {
            productManager.updateProductStock(item.getProduct().getId(), item.getQuantity());
        }
        
        cart.clear();
        return "2003:结算成功，原价:" + total + "，折后价:" + finalTotal;
    }
}