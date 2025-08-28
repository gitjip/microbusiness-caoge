// MicroBusinessClient.java - 客户端
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class MicroBusinessClient {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    
    public void connect(String serverAddress, int port) throws IOException {
        socket = new Socket(serverAddress, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);
        
        System.out.println("已连接到服务器: " + serverAddress + ":" + port);
    }
    
    public void disconnect() throws IOException {
        if (socket != null) socket.close();
        if (in != null) in.close();
        if (out != null) out.close();
    }
    
    public String sendRequest(String request) throws IOException {
        out.println(request);
        return in.readLine();
    }
    
    public static void main(String[] args) {
        MicroBusinessClient client = new MicroBusinessClient();
        Scanner scanner = new Scanner(System.in);
        
        try {
            client.connect("localhost", 8888);
            
            while (true) {
                System.out.println("\n请选择操作:");
                System.out.println("1. 查看商品列表");
                System.out.println("2. 添加商品到购物车");
                System.out.println("3. 结算");
                System.out.println("4. 退出");
                
                String choice = scanner.nextLine();
                
                switch (choice) {
                    case "1":
                        String response = client.sendRequest("1001");
                        System.out.println("商品列表:");
                        // 解析响应并显示商品列表
                        if (response.startsWith("2001:")) {
                            String[] products = response.substring(5).split(";");
                            for (String productStr : products) {
                                String[] details = productStr.split(",");
                                if (details.length >= 4) {
                                    System.out.println(details[0] + ". " + details[1] + 
                                                      " - ¥" + details[2] + 
                                                      " (库存: " + details[3] + ")");
                                }
                            }
                        } else {
                            System.out.println("获取商品列表失败: " + response);
                        }
                        break;
                        
                    case "2":
                        System.out.print("请输入商品ID: ");
                        String productId = scanner.nextLine();
                        response = client.sendRequest("1002" + productId);
                        System.out.println("添加结果: " + response);
                        break;
                        
                    case "3":
                        response = client.sendRequest("1003");
                        System.out.println("结算结果: " + response);
                        break;
                        
                    case "4":
                        System.out.println("谢谢使用!");
                        return;
                        
                    default:
                        System.out.println("无效选择，请重新输入");
                }
            }
        } catch (IOException e) {
            System.out.println("客户端异常: " + e.getMessage());
        } finally {
            try {
                client.disconnect();
            } catch (IOException e) {
                System.out.println("关闭连接异常: " + e.getMessage());
            }
            scanner.close();
        }
    }
}