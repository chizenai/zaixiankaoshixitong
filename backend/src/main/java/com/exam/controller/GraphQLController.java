package com.exam.controller;

import com.exam.common.Result;
import com.exam.dto.GraphQLQueryDTO;
import com.exam.service.GraphQLService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/graphql")
@RequiredArgsConstructor
public class GraphQLController {
    
    private final GraphQLService graphQLService;
    
    @PostMapping("/query")
    @PreAuthorize("isAuthenticated()")
    public Result<Object> query(@RequestBody GraphQLQueryDTO queryDTO) {
        return graphQLService.query(queryDTO);
    }
    
    @GetMapping("/entities")
    @PreAuthorize("isAuthenticated()")
    public Result<Map<String, Object>> getSupportedEntities() {
        Map<String, Object> result = new HashMap<>();
        result.put("entities", new String[]{
            "question", "exam", "user", "examRecord", 
            "examTemplate", "questionCategory", "operationLog", "requestLog"
        });
        result.put("description", "支持的实体类型，可通过 /api/graphql/query 进行灵活查询");
        return Result.success(result);
    }
    
    @GetMapping("/schema/{entity}")
    @PreAuthorize("isAuthenticated()")
    public Result<Map<String, Object>> getEntitySchema(@PathVariable String entity) {
        Map<String, Map<String, String>> schemas = new HashMap<>();
        
        Map<String, String> questionSchema = new HashMap<>();
        questionSchema.put("id", "Long - 题目ID");
        questionSchema.put("title", "String - 题目标题");
        questionSchema.put("type", "Integer - 题目类型(1单选2多选3判断4填空5简答6论述)");
        questionSchema.put("categoryId", "Long - 分类ID");
        questionSchema.put("categoryName", "String - 分类名称");
        questionSchema.put("options", "String - 选项(JSON格式)");
        questionSchema.put("answer", "String - 答案");
        questionSchema.put("analysis", "String - 解析");
        questionSchema.put("difficulty", "Integer - 难度(1简单2中等3困难)");
        questionSchema.put("score", "Integer - 分值");
        questionSchema.put("creatorId", "Long - 创建者ID");
        questionSchema.put("creatorName", "String - 创建者名称");
        questionSchema.put("createTime", "LocalDateTime - 创建时间");
        questionSchema.put("updateTime", "LocalDateTime - 更新时间");
        schemas.put("question", questionSchema);
        
        Map<String, String> examSchema = new HashMap<>();
        examSchema.put("id", "Long - 考试ID");
        examSchema.put("name", "String - 考试名称");
        examSchema.put("templateId", "Long - 试卷模板ID");
        examSchema.put("templateName", "String - 试卷模板名称");
        examSchema.put("startTime", "LocalDateTime - 开始时间");
        examSchema.put("endTime", "LocalDateTime - 结束时间");
        examSchema.put("duration", "Integer - 考试时长(分钟)");
        examSchema.put("totalScore", "Integer - 总分");
        examSchema.put("passScore", "Integer - 及格分");
        examSchema.put("status", "Integer - 状态");
        examSchema.put("createTime", "LocalDateTime - 创建时间");
        schemas.put("exam", examSchema);
        
        Map<String, String> userSchema = new HashMap<>();
        userSchema.put("id", "Long - 用户ID");
        userSchema.put("username", "String - 用户名");
        userSchema.put("nickname", "String - 昵称");
        userSchema.put("email", "String - 邮箱");
        userSchema.put("phone", "String - 手机号");
        userSchema.put("role", "Integer - 角色(1管理员2教师3学生)");
        userSchema.put("status", "Integer - 状态");
        userSchema.put("createTime", "LocalDateTime - 创建时间");
        schemas.put("user", userSchema);
        
        Map<String, String> examRecordSchema = new HashMap<>();
        examRecordSchema.put("id", "Long - 记录ID");
        examRecordSchema.put("examId", "Long - 考试ID");
        examRecordSchema.put("userId", "Long - 用户ID");
        examRecordSchema.put("username", "String - 用户名");
        examRecordSchema.put("score", "Integer - 得分");
        examRecordSchema.put("totalScore", "Integer - 总分");
        examRecordSchema.put("isPassed", "Integer - 是否通过");
        examRecordSchema.put("startTime", "LocalDateTime - 开始时间");
        examRecordSchema.put("submitTime", "LocalDateTime - 提交时间");
        examRecordSchema.put("createTime", "LocalDateTime - 创建时间");
        schemas.put("examRecord", examRecordSchema);
        
        Map<String, String> examTemplateSchema = new HashMap<>();
        examTemplateSchema.put("id", "Long - 模板ID");
        examTemplateSchema.put("name", "String - 模板名称");
        examTemplateSchema.put("categoryId", "Long - 分类ID");
        examTemplateSchema.put("totalScore", "Integer - 总分");
        examTemplateSchema.put("passScore", "Integer - 及格分");
        examTemplateSchema.put("duration", "Integer - 时长(分钟)");
        examTemplateSchema.put("creatorId", "Long - 创建者ID");
        examTemplateSchema.put("createTime", "LocalDateTime - 创建时间");
        schemas.put("examTemplate", examTemplateSchema);
        
        Map<String, String> questionCategorySchema = new HashMap<>();
        questionCategorySchema.put("id", "Long - 分类ID");
        questionCategorySchema.put("name", "String - 分类名称");
        questionCategorySchema.put("parentId", "Long - 父分类ID");
        questionCategorySchema.put("sortOrder", "Integer - 排序");
        questionCategorySchema.put("createTime", "LocalDateTime - 创建时间");
        schemas.put("questionCategory", questionCategorySchema);
        
        Map<String, String> operationLogSchema = new HashMap<>();
        operationLogSchema.put("id", "Long - 日志ID");
        operationLogSchema.put("userId", "Long - 用户ID");
        operationLogSchema.put("username", "String - 用户名");
        operationLogSchema.put("module", "String - 模块");
        operationLogSchema.put("operation", "String - 操作");
        operationLogSchema.put("method", "String - 方法名");
        operationLogSchema.put("params", "String - 参数");
        operationLogSchema.put("time", "Long - 耗时(ms)");
        operationLogSchema.put("ip", "String - IP地址");
        operationLogSchema.put("userAgent", "String - User-Agent");
        operationLogSchema.put("status", "Integer - 状态(1成功0失败)");
        operationLogSchema.put("errorMsg", "String - 错误信息");
        operationLogSchema.put("createTime", "LocalDateTime - 创建时间");
        schemas.put("operationLog", operationLogSchema);
        
        Map<String, String> requestLogSchema = new HashMap<>();
        requestLogSchema.put("id", "Long - 日志ID");
        requestLogSchema.put("traceId", "String - 追踪ID");
        requestLogSchema.put("requestUri", "String - 请求路径");
        requestLogSchema.put("requestMethod", "String - 请求方法");
        requestLogSchema.put("requestParams", "String - 请求参数");
        requestLogSchema.put("requestBody", "String - 请求体");
        requestLogSchema.put("responseStatus", "Integer - 响应状态码");
        requestLogSchema.put("responseBody", "String - 响应体");
        requestLogSchema.put("executionTime", "Long - 执行时间(ms)");
        requestLogSchema.put("ip", "String - IP地址");
        requestLogSchema.put("userAgent", "String - User-Agent");
        requestLogSchema.put("userId", "Long - 用户ID");
        requestLogSchema.put("username", "String - 用户名");
        requestLogSchema.put("errorMsg", "String - 错误信息");
        requestLogSchema.put("createTime", "LocalDateTime - 创建时间");
        schemas.put("requestLog", requestLogSchema);
        
        Map<String, String> schema = schemas.get(entity);
        if (schema == null) {
            return Result.error("未知的实体类型: " + entity);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("entity", entity);
        result.put("fields", schema);
        result.put("example", buildExampleQuery(entity));
        
        return Result.success(result);
    }
    
    private Map<String, Object> buildExampleQuery(String entity) {
        Map<String, Object> result = new HashMap<>();
        result.put("entity", entity);
        result.put("fields", new String[]{"id", "name", "createTime"});
        
        Map<String, Object> where = new HashMap<>();
        Map<String, Object> idCondition = new HashMap<>();
        idCondition.put("gt", 0);
        where.put("id", idCondition);
        result.put("where", where);
        
        Map<String, Object> orderByItem = new HashMap<>();
        orderByItem.put("field", "createTime");
        orderByItem.put("direction", "DESC");
        result.put("orderBy", new Object[]{orderByItem});
        
        result.put("pageNum", 1);
        result.put("pageSize", 10);
        
        return result;
    }
}
