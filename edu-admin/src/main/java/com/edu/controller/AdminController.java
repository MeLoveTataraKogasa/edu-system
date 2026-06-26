package com.edu.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.entity.*;
import com.edu.mapper.*;
import com.edu.util.R;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AdminController {
    
    private final UserMapper userMapper;
    private final MajorMapper majorMapper;
    private final ClassMapper classMapper;
    private final CourseMapper courseMapper;
    private final CourseSelectMapper courseSelectMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    public AdminController(UserMapper userMapper, MajorMapper majorMapper, 
                          ClassMapper classMapper, CourseMapper courseMapper,
                          CourseSelectMapper courseSelectMapper, BCryptPasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.majorMapper = majorMapper;
        this.classMapper = classMapper;
        this.courseMapper = courseMapper;
        this.courseSelectMapper = courseSelectMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/users")
    public R<Map<String, Object>> getUsers(@RequestParam(defaultValue = "1") Integer page,
                                           @RequestParam(defaultValue = "10") Integer size) {
        Page<User> pageInfo = new Page<>(page, size);
        userMapper.selectPage(pageInfo, null);
        
        Map<String, Object> response = new HashMap<>();
        response.put("records", pageInfo.getRecords());
        response.put("total", pageInfo.getTotal());
        response.put("size", pageInfo.getSize());
        response.put("current", pageInfo.getCurrent());
        return R.success(response);
    }

    @PostMapping("/user")
    public R<Map<String, Object>> addUser(@RequestBody Map<String, Object> params) {
        String username = (String) params.get("username");
        String password = (String) params.get("password");
        String realName = (String) params.get("realName");
        String role = (String) params.get("role");
        
        if (username == null || username.trim().isEmpty()) {
            return R.fail(400, "用户名不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            return R.fail(400, "密码不能为空");
        }
        if (realName == null || realName.trim().isEmpty()) {
            return R.fail(400, "真实姓名不能为空");
        }
        if (role == null || role.trim().isEmpty()) {
            return R.fail(400, "角色不能为空");
        }
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        if (userMapper.selectCount(wrapper) > 0) {
            return R.fail(400, "用户名已存在");
        }
        
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRealName(realName);
        user.setRole(role);
        
        if (params.get("majorId") != null) {
            user.setMajorId(((Number) params.get("majorId")).longValue());
        }
        if (params.get("classId") != null) {
            user.setClassId(((Number) params.get("classId")).longValue());
        }
        
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("role", user.getRole());
        result.put("createTime", user.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        
        return R.success(result);
    }

    @GetMapping("/majors")
    public R<List<Major>> getMajors() {
        return R.success(majorMapper.selectList(null));
    }

    @PostMapping("/major")
    public R<Map<String, Object>> addMajor(@RequestBody Map<String, Object> params) {
        String name = (String) params.get("name");
        String code = (String) params.get("code");
        
        if (name == null || name.trim().isEmpty()) {
            return R.fail(400, "专业名称不能为空");
        }
        if (code == null || code.trim().isEmpty()) {
            return R.fail(400, "专业代码不能为空");
        }
        
        LambdaQueryWrapper<Major> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Major::getCode, code);
        if (majorMapper.selectCount(wrapper) > 0) {
            return R.fail(400, "专业代码已存在");
        }
        
        Major major = new Major();
        major.setName(name);
        major.setCode(code);
        major.setCreateTime(LocalDateTime.now());
        
        majorMapper.insert(major);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", major.getId());
        result.put("name", major.getName());
        result.put("code", major.getCode());
        result.put("createTime", major.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        
        return R.success(result);
    }

    @GetMapping("/courses")
    public R<List<Course>> getCourses() {
        return R.success(courseMapper.selectList(null));
    }

    @PostMapping("/course")
    public R<Map<String, Object>> addCourse(@RequestBody Map<String, Object> params) {
        String name = (String) params.get("name");
        String code = (String) params.get("code");
        Integer credit = params.get("credit") != null ? ((Number) params.get("credit")).intValue() : null;
        Long teacherId = params.get("teacherId") != null ? ((Number) params.get("teacherId")).longValue() : null;
        String teacherName = (String) params.get("teacherName");
        
        if (name == null || name.trim().isEmpty()) {
            return R.fail(400, "课程名称不能为空");
        }
        if (code == null || code.trim().isEmpty()) {
            return R.fail(400, "课程代码不能为空");
        }
        if (credit == null) {
            return R.fail(400, "学分不能为空");
        }
        
        if (teacherId == null && (teacherName == null || teacherName.trim().isEmpty())) {
            return R.fail(400, "授课教师不能为空");
        }
        
        if (teacherId == null && teacherName != null && !teacherName.trim().isEmpty()) {
            LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.eq(User::getRealName, teacherName.trim())
                       .eq(User::getRole, "teacher");
            User teacher = userMapper.selectOne(userWrapper);
            if (teacher != null) {
                teacherId = teacher.getId();
            }
        }
        
        if (teacherId == null) {
            return R.fail(400, "未找到指定的授课教师");
        }
        
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Course::getCode, code);
        if (courseMapper.selectCount(wrapper) > 0) {
            return R.fail(400, "课程代码已存在");
        }
        
        Course course = new Course();
        course.setName(name);
        course.setCode(code);
        course.setCredit(credit);
        course.setTeacherId(teacherId);
        course.setMaxStudent(params.get("maxStudent") != null ? ((Number) params.get("maxStudent")).intValue() : 50);
        course.setCreateTime(LocalDateTime.now());
        
        courseMapper.insert(course);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", course.getId());
        result.put("name", course.getName());
        result.put("code", course.getCode());
        result.put("credit", course.getCredit());
        result.put("teacherId", course.getTeacherId());
        result.put("teacherName", teacherName);
        result.put("maxStudent", course.getMaxStudent());
        result.put("createTime", course.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        
        return R.success(result);
    }

    @PostMapping("/score")
    public R<Map<String, Object>> addScore(@RequestBody Map<String, Object> params) {
        Long studentId = params.get("studentId") != null ? ((Number) params.get("studentId")).longValue() : null;
        Long courseId = params.get("courseId") != null ? ((Number) params.get("courseId")).longValue() : null;
        Double score = params.get("score") != null ? ((Number) params.get("score")).doubleValue() : null;
        
        if (studentId == null) {
            return R.fail(400, "学生ID不能为空");
        }
        if (courseId == null) {
            return R.fail(400, "课程ID不能为空");
        }
        if (score == null) {
            return R.fail(400, "成绩不能为空");
        }
        
        LambdaQueryWrapper<CourseSelect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseSelect::getStudentId, studentId)
               .eq(CourseSelect::getCourseId, courseId);
            
        CourseSelect existing = courseSelectMapper.selectOne(wrapper);
        
        if (existing != null) {
            existing.setScore(BigDecimal.valueOf(score));
            courseSelectMapper.updateById(existing);
        } else {
            CourseSelect cs = new CourseSelect();
            cs.setStudentId(studentId);
            cs.setCourseId(courseId);
            cs.setScore(BigDecimal.valueOf(score));
            cs.setCreateTime(LocalDateTime.now());
            courseSelectMapper.insert(cs);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("studentId", studentId);
        result.put("courseId", courseId);
        result.put("score", score);
        
        return R.success(result);
    }

    @PostMapping("/select")
    public R<Map<String, Object>> selectCourse(@RequestBody Map<String, Object> params) {
        Long studentId = params.get("studentId") != null ? ((Number) params.get("studentId")).longValue() : null;
        Long courseId = params.get("courseId") != null ? ((Number) params.get("courseId")).longValue() : null;
        
        if (studentId == null) {
            studentId = 1L;
        }
        if (courseId == null) {
            return R.fail(400, "课程ID不能为空");
        }
        
        LambdaQueryWrapper<CourseSelect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseSelect::getStudentId, studentId)
               .eq(CourseSelect::getCourseId, courseId);
            
        if (courseSelectMapper.selectCount(wrapper) > 0) {
            return R.fail(400, "该学生已选此课程");
        }
        
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            return R.fail(400, "课程不存在");
        }
        
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseSelect::getCourseId, courseId);
        long count = courseSelectMapper.selectCount(wrapper);
        
        if (count >= course.getMaxStudent()) {
            return R.fail(400, "该课程已达最大选课人数");
        }
        
        CourseSelect cs = new CourseSelect();
        cs.setStudentId(studentId);
        cs.setCourseId(courseId);
        cs.setCreateTime(LocalDateTime.now());
        courseSelectMapper.insert(cs);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", cs.getId());
        result.put("studentId", studentId);
        result.put("courseId", courseId);
        
        return R.success(result);
    }

    @PostMapping("/student/course")
    public R<Map<String, Object>> studentSelectCourse(@RequestBody Map<String, Object> params) {
        Long courseId = params.get("courseId") != null ? ((Number) params.get("courseId")).longValue() : null;
        
        if (courseId == null) {
            return R.fail(400, "课程ID不能为空");
        }
        
        Long studentId = 1L;
        
        LambdaQueryWrapper<CourseSelect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseSelect::getStudentId, studentId)
               .eq(CourseSelect::getCourseId, courseId);
            
        if (courseSelectMapper.selectCount(wrapper) > 0) {
            return R.fail(400, "该学生已选此课程");
        }
        
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            return R.fail(400, "课程不存在");
        }
        
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseSelect::getCourseId, courseId);
        long count = courseSelectMapper.selectCount(wrapper);
        
        if (count >= course.getMaxStudent()) {
            return R.fail(400, "该课程已达最大选课人数");
        }
        
        CourseSelect cs = new CourseSelect();
        cs.setStudentId(studentId);
        cs.setCourseId(courseId);
        cs.setCreateTime(LocalDateTime.now());
        courseSelectMapper.insert(cs);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", cs.getId());
        result.put("studentId", studentId);
        result.put("courseId", courseId);
        
        return R.success(result);
    }
}