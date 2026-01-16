import com.hao.mvc.MyDispatcherServlet;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;

/**
 * 应用启动类
 * 使用内嵌Tomcat启动Web服务器
 */
public class Application {
    
    public static void main(String[] args) {
        try {
            System.out.println("========== 启动 MySpring MVC 框架 ==========");
            
            // 1. 创建Tomcat实例
            Tomcat tomcat = new Tomcat();
            tomcat.setPort(8081);  // 改成8081端口
            tomcat.getConnector();  // 初始化连接器
            
            // 2. 创建Web应用上下文
            String contextPath = "";  // 上下文路径（空表示根路径）
            String docBase = new File(".").getAbsolutePath();  // 文档根目录
            Context context = tomcat.addContext(contextPath, docBase);
            
            // 3. 创建并注册DispatcherServlet
            System.out.println("正在初始化 MyDispatcherServlet...");
            MyDispatcherServlet dispatcherServlet = new MyDispatcherServlet();
            
            // 4. 将DispatcherServlet包装成HttpServlet并注册到Tomcat
            Tomcat.addServlet(context, "dispatcherServlet", new HttpServlet() {
                @Override
                protected void service(HttpServletRequest req, HttpServletResponse resp) 
                        throws ServletException, IOException {
                    // 所有请求都交给MyDispatcherServlet处理
                    dispatcherServlet.doDispatch(req, resp);
                }
            });
            
            // 5. 配置URL映射：所有请求都由DispatcherServlet处理
            context.addServletMappingDecoded("/*", "dispatcherServlet");
            
            // 6. 启动Tomcat
            System.out.println("正在启动 Tomcat 服务器...");
            tomcat.start();
            
            System.out.println("========== 启动成功！==========");
            System.out.println("服务器地址: http://localhost:8081");
            System.out.println("测试链接:");
            System.out.println("  - http://localhost:8081/user/hello");
            System.out.println("  - http://localhost:8081/user/get?id=123");
            System.out.println("  - http://localhost:8081/user/save?name=张三&age=25");
            System.out.println("按 Ctrl+C 停止服务器");
            System.out.println("=====================================");
            
            // 7. 保持服务器运行
            tomcat.getServer().await();
            
        } catch (Exception e) {
            System.err.println("启动失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
