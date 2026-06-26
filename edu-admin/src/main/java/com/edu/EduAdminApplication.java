package com.edu;

//import com.baomidou.mybatisplus.extension.spring.MybatisPlusPropertiesCustomizer;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 教育管理系统后端服务主启动类
 * 负责启动Spring Boot应用，扫描Mapper接口并初始化应用上下文
 */
@SpringBootApplication
// 扫描Mapper接口所在包，使MyBatis能够自动注册Mapper实现
@MapperScan("com.edu.mapper")
public class EduAdminApplication {
    
    /**
     * 应用入口方法
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(EduAdminApplication.class, args);
    }

}