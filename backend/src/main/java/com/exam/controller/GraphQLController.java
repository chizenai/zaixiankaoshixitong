package com.exam.controller;

import com.exam.common.Result;
import com.exam.dto.GraphQLQueryDTO;
import com.exam.service.GraphQLService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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
        return Result.success(Map.of(
            "entities", new String[]{
                "question", "exam", "user", "examRecord", 
                "examTemplate", "questionCategory", "operationLog", "requestLog"
            },
            "description", "支持的实体类型，可通过 /api/graphql/query 进行灵活查询"
        ));
    }
    
    @GetMapping("/schema/{entity}")
    @PreAuthorize("isAuthenticated()")
    public Result<Map<String, Object>> getEntitySchema(@PathVariable String entity) {
        Map<String, Map<String, String>> schemas = Map.of(
            "question", Map.of(
                "id", "Long - 题目ID",
                "title", "String - 题目标题",
                "type", "Integer - 题目类型(1单选2多选3判断4填空5简答6论述)",
                "categoryId", "Long - 分类ID",
                "categoryName", "String - 分类名称",
                "options", "String - 选项(JSON格式)",
                "answer", "String - 答案",
                "analysis", "String - 解析",
                "difficulty", "Integer - 难度(1简单2中等3困难)",
                "score", "Integer - 分值",
                "creatorId", "Long - 创建者ID",
                "creatorName", "String - 创建者名称",
                "createTime", "LocalDateTime - 创建时间",
                "updateTime", "LocalDateTime - 更新时间"
            ),
            "exam", Map.of(
                "id", "Long - 考试ID",
                "name", "String - 考试名称",
                "templateId", "Long - 试卷模板ID",
                "templateName", "String - 试卷模板名称",
                "startTime", "LocalDateTime - 开始时间",
                "endTime", "LocalDateTime - 结束时间",
                "duration", "Integer - 考试时长(分钟)",
                "totalScore", "Integer - 总分",
                "passScore", "Integer - 及格分",
                "status", "Integer - 状态",
                "createTime", "LocalDateTime - 创建时间"
            ),
            "user", Map.of(
                "id", "Long - 用户ID",
                "username", "String - 用户名",
                "nickname", "String - 昵称",
                "email", "String - 邮箱",
                "phone", "String - 手机号",
                "role", "Integer - 角色(1管理员2教师3学生)",
                "status", "Integer - 状态",
                "createTime", "LocalDateTime - 创建时间"
            ),
            "examRecord", Map.of(
                "id", "Long - 记录ID",
                "examId", "Long - 考试ID",
                "userId", "Long - 用户ID",
                "username", "String - 用户名",
                "score", "Integer - 得分",
                "totalScore", "Integer - 总分",
                "isPassed", "Integer - 是否通过",
                "startTime", "LocalDateTime - 开始时间",
                "submitTime", "LocalDateTime - 提交时间",
                "createTime", "LocalDateTime - 创建时间"
            ),
            "examTemplate", Map.of(
                "id", "Long - 模板ID",
                "name", "String - 模板名称",
                "categoryId", "Long - 分类ID",
                "totalScore", "Integer - 总分",
                "passScore", "Integer - 及格分",
                "duration", "Integer - 时长(分钟)",
                "creatorId", "Long - 创建者ID",
                "createTime", "LocalDateTime - 创建时间"
            ),
            "questionCategory", Map.of(
                "id", "Long - 分类ID",
                "name", "String - 分类名称",
                "parentId", "Long - 父分类ID",
                "sortOrder", "Integer - 排序",
                "createTime", "LocalDateTime - 创建时间"
            ),
            "operationLog", Map.of(
                "id", "Long - 日志ID",
                "userId", "Long - 用户ID",
                "username", "String - 用户名",
                "module", "String - 模块",
                "operation", "String - 操作",
                "method", "String - 方法名",
                "params", "String - 参数",
                "time", "Long - 耗时(ms)",
                "ip", "String - IP地址",
                "userAgent", "String - User-Agent",
                "status", "Integer - 状态(1成功0失败)",
                "errorMsg", "String - 错误信息",
                "createTime", "LocalDateTime - 创建时间"
            ),
            "requestLog", Map.of(
                "id", "Long - 日志ID",
                "traceId", "String - 追踪ID",
                "requestUri", "String - 请求路径",
                "requestMethod", "String - 请求方法",
                "requestParams", "String - 请求参数",
                "requestBody", "String - 请求体",
                "responseStatus", "Integer - 响应状态码",
                "responseBody", "String - 响应体",
                "executionTime", "Long - 执行时间(ms)",
                "ip", "String - IP地址",
                "userAgent", "String - User-Agent",
                "userId", "Long - 用户ID",
                "username", "String - 用户名",
                "errorMsg", "String - 错误信息",
                "createTime", "LocalDateTime - 创建时间"
            )
        );
        
        Map<String, String> schema = schemas.get(entity);
        if (schema == null) {
            return Result.error("未知的实体类型: " + entity);
        }
        
        return Result.success(Map.of(
            "entity", entity,
            "fields", schema,
            "example", buildExampleQuery(entity)
        ));
    }
    
    private Map<String, Object> buildExampleQuery(String entity) {
        return Map.of(
            "entity", entity,
            "fields", new String[]{"id", "name", "createTime"},
            "where", Map.of(
                "id", Map.of("gt", 0)
            ),
            "orderBy", new Object[]{
                Map.of("field", "createTime", "direction", "DESC")
            },
            "pageNum", 1,
            "pageSize", 10
        );
    }
}
