package com.exam.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.entity.Question;
import com.exam.entity.QuestionCategory;
import com.exam.mapper.QuestionCategoryMapper;
import com.exam.mapper.QuestionMapper;
import com.exam.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class QuestionImportExportService {
    
    private final QuestionMapper questionMapper;
    private final QuestionCategoryMapper categoryMapper;
    
    private static final String[] EXCEL_HEADERS = {
        "分类", "题型", "题目内容", "选项A", "选项B", "选项C", "选项D", 
        "答案", "解析", "难度", "知识点", "分数"
    };
    
    private static final Map<Integer, String> TYPE_MAP = Map.of(
        1, "单选题",
        2, "多选题",
        3, "判断题",
        4, "填空题",
        5, "简答题",
        6, "论述题"
    );
    
    private static final Map<String, Integer> TYPE_REVERSE_MAP = Map.of(
        "单选题", 1,
        "多选题", 2,
        "判断题", 3,
        "填空题", 4,
        "简答题", 5,
        "论述题", 6
    );
    
    private static final Map<Integer, String> DIFFICULTY_MAP = Map.of(
        1, "简单",
        2, "中等",
        3, "困难"
    );
    
    private static final Map<String, Integer> DIFFICULTY_REVERSE_MAP = Map.of(
        "简单", 1,
        "中等", 2,
        "困难", 3
    );
    
    @Transactional
    public Map<String, Object> importFromExcel(MultipartFile file, UserPrincipal user) throws IOException {
        List<Question> questions = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;
        
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            
            Map<String, Long> categoryCache = new HashMap<>();
            List<QuestionCategory> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<QuestionCategory>()
            );
            categories.forEach(c -> categoryCache.put(c.getName(), c.getId()));
            
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                try {
                    Question question = parseQuestionFromRow(row, categoryCache, user);
                    if (question != null) {
                        questions.add(question);
                        successCount++;
                    }
                } catch (Exception e) {
                    failCount++;
                    errors.add("第" + (i + 1) + "行: " + e.getMessage());
                    log.error("解析第{}行失败: {}", i + 1, e.getMessage());
                }
            }
            
            questions.forEach(questionMapper::insert);
            
        } catch (Exception e) {
            log.error("导入Excel失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("totalCount", successCount + failCount);
        result.put("errors", errors);
        return result;
    }
    
    private Question parseQuestionFromRow(Row row, Map<String, Long> categoryCache, UserPrincipal user) {
        Question question = new Question();
        
        String categoryName = getCellValueAsString(row.getCell(0));
        if (categoryName != null && !categoryName.isEmpty()) {
            Long categoryId = categoryCache.get(categoryName);
            if (categoryId != null) {
                question.setCategoryId(categoryId);
                question.setCategoryName(categoryName);
            }
        }
        
        String typeName = getCellValueAsString(row.getCell(1));
        if (typeName != null && TYPE_REVERSE_MAP.containsKey(typeName)) {
            question.setType(TYPE_REVERSE_MAP.get(typeName));
        } else {
            question.setType(1);
        }
        
        question.setTitle(getCellValueAsString(row.getCell(2)));
        if (question.getTitle() == null || question.getTitle().isEmpty()) {
            throw new IllegalArgumentException("题目内容不能为空");
        }
        
        if (question.getType() == 1 || question.getType() == 2) {
            List<Map<String, String>> options = new ArrayList<>();
            String[] labels = {"A", "B", "C", "D"};
            for (int j = 0; j < 4; j++) {
                String content = getCellValueAsString(row.getCell(3 + j));
                if (content != null && !content.isEmpty()) {
                    Map<String, String> opt = new HashMap<>();
                    opt.put("label", labels[j]);
                    opt.put("content", content);
                    options.add(opt);
                }
            }
            if (!options.isEmpty()) {
                question.setOptions(JSON.toJSONString(options));
            }
        }
        
        question.setAnswer(getCellValueAsString(row.getCell(7)));
        if (question.getAnswer() == null || question.getAnswer().isEmpty()) {
            throw new IllegalArgumentException("答案不能为空");
        }
        
        question.setAnalysis(getCellValueAsString(row.getCell(8)));
        
        String difficultyName = getCellValueAsString(row.getCell(9));
        if (difficultyName != null && DIFFICULTY_REVERSE_MAP.containsKey(difficultyName)) {
            question.setDifficulty(DIFFICULTY_REVERSE_MAP.get(difficultyName));
        } else {
            question.setDifficulty(1);
        }
        
        question.setKnowledgePoint(getCellValueAsString(row.getCell(10)));
        
        String scoreStr = getCellValueAsString(row.getCell(11));
        if (scoreStr != null && !scoreStr.isEmpty()) {
            try {
                question.setScore(Integer.parseInt(scoreStr));
            } catch (NumberFormatException e) {
                question.setScore(1);
            }
        } else {
            question.setScore(1);
        }
        
        question.setCreatorId(user.getUserId());
        question.setCreatorName(user.getUsername());
        
        return question;
    }
    
    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toString();
                }
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }
    
    public void exportToExcel(List<Long> questionIds, HttpServletResponse response) throws IOException {
        List<Question> questions;
        
        if (questionIds == null || questionIds.isEmpty()) {
            questions = questionMapper.selectList(
                new LambdaQueryWrapper<Question>()
                    .orderByDesc(Question::getCreateTime)
            );
        } else {
            questions = questionMapper.selectBatchIds(questionIds);
        }
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("题目列表");
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle contentStyle = createContentStyle(workbook);
            
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < EXCEL_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(EXCEL_HEADERS[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 4000);
            }
            
            int rowNum = 1;
            for (Question question : questions) {
                Row row = sheet.createRow(rowNum++);
                
                setCellValue(row, 0, question.getCategoryName(), contentStyle);
                setCellValue(row, 1, TYPE_MAP.getOrDefault(question.getType(), "未知"), contentStyle);
                setCellValue(row, 2, question.getTitle(), contentStyle);
                
                if (question.getType() == 1 || question.getType() == 2) {
                    try {
                        List<com.alibaba.fastjson2.JSONObject> options = JSON.parseArray(question.getOptions(), com.alibaba.fastjson2.JSONObject.class);
                        for (int j = 0; j < 4; j++) {
                            if (options != null && j < options.size()) {
                                setCellValue(row, 3 + j, options.get(j).getString("content"), contentStyle);
                            } else {
                                setCellValue(row, 3 + j, "", contentStyle);
                            }
                        }
                    } catch (Exception e) {
                        for (int j = 0; j < 4; j++) {
                            setCellValue(row, 3 + j, "", contentStyle);
                        }
                    }
                } else {
                    for (int j = 0; j < 4; j++) {
                        setCellValue(row, 3 + j, "", contentStyle);
                    }
                }
                
                setCellValue(row, 7, question.getAnswer(), contentStyle);
                setCellValue(row, 8, question.getAnalysis(), contentStyle);
                setCellValue(row, 9, DIFFICULTY_MAP.getOrDefault(question.getDifficulty(), "未知"), contentStyle);
                setCellValue(row, 10, question.getKnowledgePoint(), contentStyle);
                setCellValue(row, 11, question.getScore() != null ? question.getScore().toString() : "1", contentStyle);
            }
            
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            String fileName = URLEncoder.encode("题目列表_" + System.currentTimeMillis() + ".xlsx", StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName);
            
            try (OutputStream outputStream = response.getOutputStream()) {
                workbook.write(outputStream);
                outputStream.flush();
            }
        }
    }
    
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        
        return style;
    }
    
    private CellStyle createContentStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setWrapText(true);
        return style;
    }
    
    private void setCellValue(Row row, int cellIndex, String value, CellStyle style) {
        Cell cell = row.createCell(cellIndex);
        cell.setCellValue(value != null ? value : "");
        cell.setCellStyle(style);
    }
    
    @Transactional
    public Map<String, Object> importFromWord(MultipartFile file, UserPrincipal user) throws IOException {
        List<Question> questions = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;
        
        try (XWPFDocument document = new XWPFDocument(file.getInputStream())) {
            Map<String, Long> categoryCache = new HashMap<>();
            List<QuestionCategory> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<QuestionCategory>()
            );
            categories.forEach(c -> categoryCache.put(c.getName(), c.getId()));
            
            List<XWPFParagraph> paragraphs = document.getParagraphs();
            List<XWPFTable> tables = document.getTables();
            
            if (!tables.isEmpty()) {
                for (XWPFTable table : tables) {
                    try {
                        Question question = parseQuestionFromTable(table, categoryCache, user);
                        if (question != null) {
                            questions.add(question);
                            successCount++;
                        }
                    } catch (Exception e) {
                        failCount++;
                        errors.add("表格解析失败: " + e.getMessage());
                        log.error("解析表格失败", e);
                    }
                }
            } else {
                Question currentQuestion = null;
                StringBuilder currentContent = new StringBuilder();
                int questionType = 1;
                
                for (XWPFParagraph paragraph : paragraphs) {
                    String text = paragraph.getText().trim();
                    
                    if (text.startsWith("【单选题】") || text.startsWith("【多选题】") || 
                        text.startsWith("【判断题】") || text.startsWith("【填空题】") ||
                        text.startsWith("【简答题】") || text.startsWith("【论述题】")) {
                        
                        if (currentQuestion != null && currentContent.length() > 0) {
                            currentQuestion.setTitle(currentContent.toString().trim());
                            if (currentQuestion.getTitle() != null && !currentQuestion.getTitle().isEmpty()) {
                                questions.add(currentQuestion);
                                successCount++;
                            }
                        }
                        
                        currentQuestion = new Question();
                        currentContent = new StringBuilder();
                        
                        if (text.startsWith("【单选题】")) {
                            questionType = 1;
                            text = text.substring("【单选题】".length());
                        } else if (text.startsWith("【多选题】")) {
                            questionType = 2;
                            text = text.substring("【多选题】".length());
                        } else if (text.startsWith("【判断题】")) {
                            questionType = 3;
                            text = text.substring("【判断题】".length());
                        } else if (text.startsWith("【填空题】")) {
                            questionType = 4;
                            text = text.substring("【填空题】".length());
                        } else if (text.startsWith("【简答题】")) {
                            questionType = 5;
                            text = text.substring("【简答题】".length());
                        } else if (text.startsWith("【论述题】")) {
                            questionType = 6;
                            text = text.substring("【论述题】".length());
                        }
                        
                        currentQuestion.setType(questionType);
                        currentQuestion.setCreatorId(user.getUserId());
                        currentQuestion.setCreatorName(user.getUsername());
                        currentQuestion.setDifficulty(1);
                        currentQuestion.setScore(1);
                        
                        if (!text.isEmpty()) {
                            currentContent.append(text);
                        }
                    } else if (text.startsWith("答案：") || text.startsWith("答案:")) {
                        if (currentQuestion != null) {
                            String answer = text.substring(text.indexOf("：") + 1).trim();
                            currentQuestion.setAnswer(answer);
                        }
                    } else if (text.startsWith("解析：") || text.startsWith("解析:")) {
                        if (currentQuestion != null) {
                            String analysis = text.substring(text.indexOf("：") + 1).trim();
                            currentQuestion.setAnalysis(analysis);
                        }
                    } else if (text.startsWith("A、") || text.startsWith("A.") || 
                               text.startsWith("B、") || text.startsWith("B.") ||
                               text.startsWith("C、") || text.startsWith("C.") ||
                               text.startsWith("D、") || text.startsWith("D.")) {
                        if (currentQuestion != null && (currentQuestion.getType() == 1 || currentQuestion.getType() == 2)) {
                            String optionsJson = currentQuestion.getOptions();
                            List<com.alibaba.fastjson2.JSONObject> options;
                            try {
                                options = JSON.parseArray(optionsJson, com.alibaba.fastjson2.JSONObject.class);
                            } catch (Exception e) {
                                options = new ArrayList<>();
                            }
                            
                            Map<String, String> opt = new HashMap<>();
                            opt.put("label", text.substring(0, 1));
                            opt.put("content", text.substring(2).trim());
                            
                            com.alibaba.fastjson2.JSONObject jsonOpt = new com.alibaba.fastjson2.JSONObject();
                            jsonOpt.putAll(opt);
                            options.add(jsonOpt);
                            currentQuestion.setOptions(JSON.toJSONString(options));
                        }
                    } else if (currentQuestion != null && !text.isEmpty()) {
                        if (currentContent.length() > 0) {
                            currentContent.append("\n");
                        }
                        currentContent.append(text);
                    }
                }
                
                if (currentQuestion != null && currentContent.length() > 0) {
                    currentQuestion.setTitle(currentContent.toString().trim());
                    if (currentQuestion.getTitle() != null && !currentQuestion.getTitle().isEmpty()) {
                        questions.add(currentQuestion);
                        successCount++;
                    }
                }
            }
            
            questions.forEach(questionMapper::insert);
            
        } catch (Exception e) {
            log.error("导入Word失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("totalCount", successCount + failCount);
        result.put("errors", errors);
        return result;
    }
    
    private Question parseQuestionFromTable(XWPFTable table, Map<String, Long> categoryCache, UserPrincipal user) {
        Question question = new Question();
        question.setCreatorId(user.getUserId());
        question.setCreatorName(user.getUsername());
        question.setDifficulty(1);
        question.setScore(1);
        question.setType(1);
        
        List<XWPFTableRow> rows = table.getRows();
        for (int i = 0; i < rows.size(); i++) {
            XWPFTableRow row = rows.get(i);
            List<XWPFTableCell> cells = row.getTableCells();
            
            if (cells.size() >= 2) {
                String key = cells.get(0).getText().trim();
                String value = cells.get(1).getText().trim();
                
                switch (key) {
                    case "题型":
                    case "题目类型":
                        if (TYPE_REVERSE_MAP.containsKey(value)) {
                            question.setType(TYPE_REVERSE_MAP.get(value));
                        }
                        break;
                    case "分类":
                    case "题库分类":
                        if (categoryCache.containsKey(value)) {
                            question.setCategoryId(categoryCache.get(value));
                            question.setCategoryName(value);
                        }
                        break;
                    case "题目":
                    case "题目内容":
                    case "题干":
                        question.setTitle(value);
                        break;
                    case "选项":
                    case "题目选项":
                        if ((question.getType() == 1 || question.getType() == 2) && !value.isEmpty()) {
                            List<Map<String, String>> options = new ArrayList<>();
                            String[] optArr = value.split("\n");
                            for (String opt : optArr) {
                                if (opt.length() >= 2) {
                                    Map<String, String> option = new HashMap<>();
                                    option.put("label", opt.substring(0, 1));
                                    option.put("content", opt.substring(2).trim());
                                    options.add(option);
                                }
                            }
                            if (!options.isEmpty()) {
                                question.setOptions(JSON.toJSONString(options));
                            }
                        }
                        break;
                    case "答案":
                    case "正确答案":
                        question.setAnswer(value);
                        break;
                    case "解析":
                    case "答案解析":
                        question.setAnalysis(value);
                        break;
                    case "难度":
                    case "难易程度":
                        if (DIFFICULTY_REVERSE_MAP.containsKey(value)) {
                            question.setDifficulty(DIFFICULTY_REVERSE_MAP.get(value));
                        }
                        break;
                    case "知识点":
                    case "考点":
                        question.setKnowledgePoint(value);
                        break;
                    case "分数":
                    case "分值":
                        try {
                            question.setScore(Integer.parseInt(value));
                        } catch (NumberFormatException e) {
                            question.setScore(1);
                        }
                        break;
                }
            }
        }
        
        if (question.getTitle() == null || question.getTitle().isEmpty()) {
            throw new IllegalArgumentException("题目内容不能为空");
        }
        if (question.getAnswer() == null || question.getAnswer().isEmpty()) {
            throw new IllegalArgumentException("答案不能为空");
        }
        
        return question;
    }
}
