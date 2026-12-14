import java.sql.Connection;
import java.sql.DriverManager;

public class TestDB {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/fitness_app_db" +
                "?useSSL=false&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true";
        String username = "root";
        String password = "skam8211haha@AB";  // ← 改成你自己的密码

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, username, password);
            if (conn != null) {
                System.out.println("✅ 数据库连接成功！");
                System.out.println("数据库：" + conn.getMetaData().getDatabaseProductName());
                System.out.println("版本：" + conn.getMetaData().getDatabaseProductVersion());
                conn.close();
            }
        } catch (ClassNotFoundException e) {
            System.out.println("❌ 驱动没找到，jar包没导入成功");
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("❌ 连接失败");
            e.printStackTrace();
        }
    }
}