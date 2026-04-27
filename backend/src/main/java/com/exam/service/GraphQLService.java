package com.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.Result;
import com.exam.dto.GraphQLQueryDTO;
import com.exam.entity.*;
import com.exam.mapper.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class GraphQLService {
    
    private final QuestionMapper questionMapper;
    private final ExamMapper examMapper;
    private final UserMapper userMapper;
    private final ExamRecordMapper examRecordMapper;
    private final ExamTemplateMapper examTemplateMapper;
    private final QuestionCategoryMapper questionCategoryMapper;
    private final OperationLogMapper operationLogMapper;
    private final RequestLogMapper requestLogMapper;
    
    private final ObjectMapper objectMapper;
    
    private static final Map<String, EntityInfo> ENTITY_MAP = new HashMap<>();
    
    static {
        ENTITY_MAP.put("question", new EntityInfo(Question.class, "id", "title"));
        ENTITY_MAP.put("exam", new EntityInfo(Exam.class, "id", "name"));
        ENTITY_MAP.put("user", new EntityInfo(User.class, "id", "username"));
        ENTITY_MAP.put("examRecord", new EntityInfo(ExamRecord.class, "id", "examId"));
        ENTITY_MAP.put("examTemplate", new EntityInfo(ExamTemplate.class, "id", "name"));
        ENTITY_MAP.put("questionCategory", new EntityInfo(QuestionCategory.class, "id", "name"));
        ENTITY_MAP.put("operationLog", new EntityInfo(OperationLog.class, "id", "operation"));
        ENTITY_MAP.put("requestLog", new EntityInfo(RequestLog.class, "id", "requestUri"));
    }
    
    public Result<Object> query(GraphQLQueryDTO queryDTO) {
        String entityName = queryDTO.getEntity();
        if (!StringUtils.hasText(entityName)) {
            return Result.error("实体名称不能为空");
        }
        
        EntityInfo entityInfo = ENTITY_MAP.get(entityName);
        if (entityInfo == null) {
            return Result.error("不支持的实体: " + entityName);
        }
        
        return switch (entityName) {
            case "question" -> queryQuestions(queryDTO);
            case "exam" -> queryExams(queryDTO);
            case "user" -> queryUsers(queryDTO);
            case "examRecord" -> queryExamRecords(queryDTO);
            case "examTemplate" -> queryExamTemplates(queryDTO);
            case "questionCategory" -> queryQuestionCategories(queryDTO);
            case "operationLog" -> queryOperationLogs(queryDTO);
            case "requestLog" -> queryRequestLogs(queryDTO);
            default -> Result.error("未实现的查询: " + entityName);
        };
    }
    
    private Result<Object> queryQuestions(GraphQLQueryDTO queryDTO) {
        Page<Question> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        QueryWrapper<Question> wrapper = new QueryWrapper<>();
        
        applyWhereCondition(wrapper, queryDTO.getWhere(), Question.class);
        applyOrderBy(wrapper, queryDTO.getOrderBy(), Question.class);
        wrapper.orderByDesc("create_time");
        
        Page<Question> result = questionMapper.selectPage(page, wrapper);
        
        List<Map<String, Object>> filteredRecords = result.getRecords().stream()
            .map(record -> filterFields(record, queryDTO.getFields(), Question.class))
            .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("records", filteredRecords);
        response.put("total", result.getTotal());
        response.put("pageNum", result.getCurrent());
        response.put("pageSize", result.getSize());
        response.put("pages", result.getPages());
        
        return Result.success(response);
    }
    
    private Result<Object> queryExams(GraphQLQueryDTO queryDTO) {
        Page<Exam> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        QueryWrapper<Exam> wrapper = new QueryWrapper<>();
        
        applyWhereCondition(wrapper, queryDTO.getWhere(), Exam.class);
        applyOrderBy(wrapper, queryDTO.getOrderBy(), Exam.class);
        wrapper.orderByDesc("create_time");
        
        Page<Exam> result = examMapper.selectPage(page, wrapper);
        
        List<Map<String, Object>> filteredRecords = result.getRecords().stream()
            .map(record -> filterFields(record, queryDTO.getFields(), Exam.class))
            .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("records", filteredRecords);
        response.put("total", result.getTotal());
        response.put("pageNum", result.getCurrent());
        response.put("pageSize", result.getSize());
        response.put("pages", result.getPages());
        
        return Result.success(response);
    }
    
    private Result<Object> queryUsers(GraphQLQueryDTO queryDTO) {
        Page<User> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        
        applyWhereCondition(wrapper, queryDTO.getWhere(), User.class);
        applyOrderBy(wrapper, queryDTO.getOrderBy(), User.class);
        wrapper.orderByDesc("create_time");
        
        Page<User> result = userMapper.selectPage(page, wrapper);
        
        List<Map<String, Object>> filteredRecords = result.getRecords().stream()
            .peek(user -> user.setPassword(null))
            .map(record -> filterFields(record, queryDTO.getFields(), User.class))
            .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("records", filteredRecords);
        response.put("total", result.getTotal());
        response.put("pageNum", result.getCurrent());
        response.put("pageSize", result.getSize());
        response.put("pages", result.getPages());
        
        return Result.success(response);
    }
    
    private Result<Object> queryExamRecords(GraphQLQueryDTO queryDTO) {
        Page<ExamRecord> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        QueryWrapper<ExamRecord> wrapper = new QueryWrapper<>();
        
        applyWhereCondition(wrapper, queryDTO.getWhere(), ExamRecord.class);
        applyOrderBy(wrapper, queryDTO.getOrderBy(), ExamRecord.class);
        wrapper.orderByDesc("create_time");
        
        Page<ExamRecord> result = examRecordMapper.selectPage(page, wrapper);
        
        List<Map<String, Object>> filteredRecords = result.getRecords().stream()
            .map(record -> filterFields(record, queryDTO.getFields(), ExamRecord.class))
            .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("records", filteredRecords);
        response.put("total", result.getTotal());
        response.put("pageNum", result.getCurrent());
        response.put("pageSize", result.getSize());
        response.put("pages", result.getPages());
        
        return Result.success(response);
    }
    
    private Result<Object> queryExamTemplates(GraphQLQueryDTO queryDTO) {
        Page<ExamTemplate> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        QueryWrapper<ExamTemplate> wrapper = new QueryWrapper<>();
        
        applyWhereCondition(wrapper, queryDTO.getWhere(), ExamTemplate.class);
        applyOrderBy(wrapper, queryDTO.getOrderBy(), ExamTemplate.class);
        wrapper.orderByDesc("create_time");
        
        Page<ExamTemplate> result = examTemplateMapper.selectPage(page, wrapper);
        
        List<Map<String, Object>> filteredRecords = result.getRecords().stream()
            .map(record -> filterFields(record, queryDTO.getFields(), ExamTemplate.class))
            .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("records", filteredRecords);
        response.put("total", result.getTotal());
        response.put("pageNum", result.getCurrent());
        response.put("pageSize", result.getSize());
        response.put("pages", result.getPages());
        
        return Result.success(response);
    }
    
    private Result<Object> queryQuestionCategories(GraphQLQueryDTO queryDTO) {
        Page<QuestionCategory> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        QueryWrapper<QuestionCategory> wrapper = new QueryWrapper<>();
        
        applyWhereCondition(wrapper, queryDTO.getWhere(), QuestionCategory.class);
        applyOrderBy(wrapper, queryDTO.getOrderBy(), QuestionCategory.class);
        wrapper.orderByDesc("create_time");
        
        Page<QuestionCategory> result = questionCategoryMapper.selectPage(page, wrapper);
        
        List<Map<String, Object>> filteredRecords = result.getRecords().stream()
            .map(record -> filterFields(record, queryDTO.getFields(), QuestionCategory.class))
            .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("records", filteredRecords);
        response.put("total", result.getTotal());
        response.put("pageNum", result.getCurrent());
        response.put("pageSize", result.getSize());
        response.put("pages", result.getPages());
        
        return Result.success(response);
    }
    
    private Result<Object> queryOperationLogs(GraphQLQueryDTO queryDTO) {
        Page<OperationLog> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        QueryWrapper<OperationLog> wrapper = new QueryWrapper<>();
        
        applyWhereCondition(wrapper, queryDTO.getWhere(), OperationLog.class);
        applyOrderBy(wrapper, queryDTO.getOrderBy(), OperationLog.class);
        wrapper.orderByDesc("create_time");
        
        Page<OperationLog> result = operationLogMapper.selectPage(page, wrapper);
        
        List<Map<String, Object>> filteredRecords = result.getRecords().stream()
            .map(record -> filterFields(record, queryDTO.getFields(), OperationLog.class))
            .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("records", filteredRecords);
        response.put("total", result.getTotal());
        response.put("pageNum", result.getCurrent());
        response.put("pageSize", result.getSize());
        response.put("pages", result.getPages());
        
        return Result.success(response);
    }
    
    private Result<Object> queryRequestLogs(GraphQLQueryDTO queryDTO) {
        Page<RequestLog> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        QueryWrapper<RequestLog> wrapper = new QueryWrapper<>();
        
        applyWhereCondition(wrapper, queryDTO.getWhere(), RequestLog.class);
        applyOrderBy(wrapper, queryDTO.getOrderBy(), RequestLog.class);
        wrapper.orderByDesc("create_time");
        
        Page<RequestLog> result = requestLogMapper.selectPage(page, wrapper);
        
        List<Map<String, Object>> filteredRecords = result.getRecords().stream()
            .map(record -> filterFields(record, queryDTO.getFields(), RequestLog.class))
            .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("records", filteredRecords);
        response.put("total", result.getTotal());
        response.put("pageNum", result.getCurrent());
        response.put("pageSize", result.getSize());
        response.put("pages", result.getPages());
        
        return Result.success(response);
    }
    
    @SuppressWarnings("unchecked")
    private <T> void applyWhereCondition(QueryWrapper<T> wrapper, Map<String, Object> where, Class<T> entityClass) {
        if (where == null || where.isEmpty()) {
            return;
        }
        
        Set<String> entityFields = Arrays.stream(entityClass.getDeclaredFields())
            .map(Field::getName)
            .collect(Collectors.toSet());
        
        for (Map.Entry<String, Object> entry : where.entrySet()) {
            String field = entry.getKey();
            Object value = entry.getValue();
            
            if (!entityFields.contains(field)) {
                continue;
            }
            
            String columnName = camelToUnderline(field);
            
            if (value instanceof Map) {
                Map<String, Object> opMap = (Map<String, Object>) value;
                for (Map.Entry<String, Object> opEntry : opMap.entrySet()) {
                    String operator = opEntry.getKey();
                    Object opValue = opEntry.getValue();
                    
                    try {
                        applyOperator(wrapper, columnName, operator, opValue);
                    } catch (Exception e) {
                        log.warn("应用查询条件失败: field={}, operator={}", field, operator, e);
                    }
                }
            } else {
                try {
                    if (value instanceof Collection) {
                        wrapper.in(columnName, (Collection<?>) value);
                    } else if (value != null) {
                        wrapper.eq(columnName, value);
                    }
                } catch (Exception e) {
                    log.warn("应用查询条件失败: field={}", field, e);
                }
            }
        }
    }
    
    private <T> void applyOperator(QueryWrapper<T> wrapper, String columnName, String operator, Object value) {
        switch (operator.toLowerCase()) {
            case "eq" -> wrapper.eq(columnName, value);
            case "ne" -> wrapper.ne(columnName, value);
            case "gt" -> wrapper.gt(columnName, value);
            case "gte", "ge" -> wrapper.ge(columnName, value);
            case "lt" -> wrapper.lt(columnName, value);
            case "lte", "le" -> wrapper.le(columnName, value);
            case "like" -> wrapper.like(columnName, value);
            case "in" -> {
                if (value instanceof Collection) {
                    wrapper.in(columnName, (Collection<?>) value);
                }
            }
            case "between" -> {
                if (value instanceof List && ((List<?>) value).size() >= 2) {
                    List<?> list = (List<?>) value;
                    wrapper.between(columnName, list.get(0), list.get(1));
                }
            }
            default -> wrapper.eq(columnName, value);
        }
    }
    
    private String camelToUnderline(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (Character.isUpperCase(c)) {
                sb.append('_').append(Character.toLowerCase(c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
    
    private <T> void applyOrderBy(QueryWrapper<T> wrapper, 
                                    List<GraphQLQueryDTO.OrderBy> orderByList, 
                                    Class<T> entityClass) {
        if (orderByList == null || orderByList.isEmpty()) {
            return;
        }
        
        Set<String> entityFields = Arrays.stream(entityClass.getDeclaredFields())
            .map(Field::getName)
            .collect(Collectors.toSet());
        
        for (GraphQLQueryDTO.OrderBy orderBy : orderByList) {
            String field = orderBy.getField();
            if (!entityFields.contains(field)) {
                continue;
            }
            
            String columnName = camelToUnderline(field);
            
            if ("desc".equalsIgnoreCase(orderBy.getDirection())) {
                wrapper.orderByDesc(columnName);
            } else {
                wrapper.orderByAsc(columnName);
            }
        }
    }
    
    private <T> Map<String, Object> filterFields(T entity, List<String> fields, Class<T> entityClass) {
        if (entity == null) {
            return Collections.emptyMap();
        }
        
        Map<String, Object> result = new LinkedHashMap<>();
        
        try {
            Map<String, Object> entityMap = objectMapper.convertValue(entity, Map.class);
            
            if (fields == null || fields.isEmpty()) {
                return entityMap;
            }
            
            for (String field : fields) {
                if (entityMap.containsKey(field)) {
                    result.put(field, entityMap.get(field));
                }
            }
            
        } catch (Exception e) {
            log.warn("字段过滤失败", e);
            try {
                return objectMapper.convertValue(entity, Map.class);
            } catch (Exception ex) {
                return Collections.emptyMap();
            }
        }
        
        return result;
    }
    
    private record EntityInfo(Class<?> clazz, String idField, String nameField) {}
}
