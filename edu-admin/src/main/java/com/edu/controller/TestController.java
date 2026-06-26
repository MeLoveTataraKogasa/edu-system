package com.edu.controller;

import com.edu.util.R;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 测试控制器
 * 用于测试数据库连接和基本功能
 */
@RestController
@RequestMapping("/api/test")
public class TestController {
    
    private final JdbcTemplate jdbcTemplate;

    public TestController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 测试数据库连接
     * @return 数据库测试结果
     */
    @GetMapping("/db")
    public R<Object> testDbConnection() {
        try {
            // 测试数据库连接
            String sql = "SELECT 1 as test";
            List<Map<String, Object>> result = jdbcTemplate.queryForList(sql);
            if (result != null && !result.isEmpty()) {
                return R.success("数据库连接成功");
            } else {
                return R.fail(500, "数据库连接失败");
            }
        } catch (Exception e) {
            return R.fail(500, "数据库连接异常: " + e.getMessage());
        }
    }

    /**
     * 查询用户表数据
     * @return 用户列表
     */
    @GetMapping("/users")
    public R<List<Map<String, Object>>> getUsers() {
        try {
            String sql = "SELECT id, username, real_name, role FROM user LIMIT 10";
            List<Map<String, Object>> users = jdbcTemplate.queryForList(sql);
            return R.success(users);
        } catch (Exception e) {
            return R.fail(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 测试新增数据
     * @return 新增结果
     */
    @GetMapping("/add")
    public R<Object> testAdd() {
        try {
            String sql = "INSERT INTO college (college_name, college_code) VALUES (?, ?)";
            int result = jdbcTemplate.update(sql, "测试学院", "TEST" + System.currentTimeMillis());
            if (result > 0) {
                return R.success("新增成功");
            } else {
                return R.fail(500, "新增失败");
            }
        } catch (Exception e) {
            return R.fail(500, "新增异常: " + e.getMessage());
        }
    }
}