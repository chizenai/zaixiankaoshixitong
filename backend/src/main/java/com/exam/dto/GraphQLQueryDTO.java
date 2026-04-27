package com.exam.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class GraphQLQueryDTO {
    
    private String entity;
    
    private String query;
    
    private List<String> fields;
    
    private Map<String, Object> where;
    
    private List<OrderBy> orderBy;
    
    private Integer pageNum = 1;
    
    private Integer pageSize = 10;
    
    @Data
    public static class OrderBy {
        private String field;
        private String direction = "ASC";
    }
}
