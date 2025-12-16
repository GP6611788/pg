import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class JdbcCRUD {
    // 1. 配置JDBC连接参数
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/testdb?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String JDBC_USER = "root";
    private static final String JDBC_PASSWORD = "ROOT"; // 密码

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            // 打印功能菜单
            System.out.println("\n===== 数据库操作菜单 =====");
            System.out.println("1. 查询user表所有数据");
            System.out.println("2. 新增数据到user表");
            System.out.println("3. 退出程序");
            System.out.print("请输入操作编号（1/2/3）：");
            int choice = scanner.nextInt();
            scanner.nextLine(); // 吸收换行符，避免后续输入异常

            switch (choice) {
                case 1:
                    queryUserTable(); // 执行查询
                    break;
                case 2:
                    insertUserByInput(scanner); // 执行新增
                    break;
                case 3:
                    System.out.println("程序已退出！");
                    scanner.close();
                    System.exit(0);
                default:
                    System.out.println("输入错误，请选择1/2/3！");
            }
        }
    }

    /**
     * 功能1：查询user表所有数据并打印到控制台
     */
    private static void queryUserTable() {
        // 使用try-with-resources自动关闭资源（Connection/PreparedStatement/ResultSet）
        try (
                // 建立数据库连接
                Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
                // 预编译查询SQL（防SQL注入）
                PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM user ORDER BY id");
                // 执行查询，获取结果集
                ResultSet rs = pstmt.executeQuery()
        ) {
            System.out.println("\n===== user表数据 =====");
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                // 根据字段名获取数据
                int id = rs.getInt("id");
                String name = rs.getString("name");
                int age = rs.getInt("age");
                String email = rs.getString("email");
                // 控制台打印数据
                System.out.printf("ID：%d，姓名：%s，年龄：%d，邮箱：%s%n", id, name, age, email);
            }
            if (!hasData) {
                System.out.println("表中暂无数据！");
            }
        } catch (Exception e) {
            System.err.println("查询数据失败：");
            e.printStackTrace();
        }
    }

    /**
     * 功能2：键盘输入数据，新增到user表
     * @param scanner 键盘输入对象（复用避免重复创建）
     */
    private static void insertUserByInput(Scanner scanner) {
        // 1. 键盘获取用户输入
        System.out.println("\n===== 新增用户数据 =====");
        System.out.print("请输入姓名：");
        String name = scanner.nextLine().trim();
        System.out.print("请输入年龄：");
        int age = scanner.nextInt();
        scanner.nextLine(); // 吸收换行符
        System.out.print("请输入邮箱：");
        String email = scanner.nextLine().trim();
        // try-with-resources自动关闭连接和预编译对象
        try (
                Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
                // 预编译插入SQL（?为占位符，防SQL注入）
                PreparedStatement pstmt = conn.prepareStatement("INSERT INTO user(name, age, email) VALUES (?, ?, ?)")
        ) {
            pstmt.setString(1, name);
            pstmt.setInt(2, age);
            pstmt.setString(3, email);
            // 执行插入，返回受影响的行数
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("数据新增成功！");
            } else {
                System.out.println("数据新增失败！");
            }
        } catch (Exception e) {
            System.err.println("新增数据失败（可能原因：邮箱重复/参数错误）：");
            e.printStackTrace();
        }
    }
}
