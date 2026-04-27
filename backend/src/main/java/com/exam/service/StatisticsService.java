package com.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.common.Result;
import com.exam.entity.*;
import com.exam.mapper.*;
import com.exam.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsService {
    
    private final ExamRecordMapper examRecordMapper;
    private final AnswerRecordMapper answerRecordMapper;
    private final WrongQuestionMapper wrongQuestionMapper;
    private final QuestionMapper questionMapper;
    private final ExamMapper examMapper;
    private final UserMapper userMapper;
    
    public Result<List<ExamRecord>> getPersonalRecords(UserPrincipal user) {
        try {
            List<ExamRecord> records = examRecordMapper.selectList(
                    new LambdaQueryWrapper<ExamRecord>()
                            .eq(ExamRecord::getUserId, user.getUserId())
                            .eq(ExamRecord::getStatus, 2)
                            .orderByDesc(ExamRecord::getSubmitTime)
            );
            
            for (ExamRecord record : records) {
                try {
                    Exam exam = examMapper.selectById(record.getExamId());
                    if (exam != null) {
                        record.setUsername(exam.getName());
                    }
                } catch (Exception e) {
                    // Ignore individual record errors
                }
            }
            
            return Result.success(records);
        } catch (Exception e) {
            return Result.success(java.util.Collections.emptyList());
        }
    }
    
    public Result<Map<String, Object>> getExamDetail(Long examRecordId, UserPrincipal user) {
        ExamRecord record = examRecordMapper.selectById(examRecordId);
        if (record == null) {
            return Result.error("考试记录不存在");
        }
        
        if (!record.getUserId().equals(user.getUserId()) && !user.isTeacher()) {
            return Result.error(403, "无权查看此记录");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("record", record);
        
        Exam exam = examMapper.selectById(record.getExamId());
        result.put("exam", exam);
        
        List<AnswerRecord> answerRecords = answerRecordMapper.selectList(
                new LambdaQueryWrapper<AnswerRecord>()
                        .eq(AnswerRecord::getExamRecordId, examRecordId)
        );
        
        List<Long> questionIds = answerRecords.stream()
                .map(AnswerRecord::getQuestionId)
                .collect(Collectors.toList());
        
        if (!questionIds.isEmpty()) {
            List<Question> questions = questionMapper.selectBatchIds(questionIds);
            Map<Long, Question> questionMap = questions.stream()
                    .collect(Collectors.toMap(Question::getId, q -> q));
            
            List<Map<String, Object>> detailList = new ArrayList<>();
            for (AnswerRecord ar : answerRecords) {
                Map<String, Object> detail = new HashMap<>();
                detail.put("answerRecord", ar);
                detail.put("question", questionMap.get(ar.getQuestionId()));
                detailList.add(detail);
            }
            result.put("details", detailList);
        }
        
        return Result.success(result);
    }
    
    public Result<Map<String, Object>> getRanking(Long examId, UserPrincipal user) {
        List<ExamRecord> records = examRecordMapper.selectList(
                new LambdaQueryWrapper<ExamRecord>()
                        .eq(ExamRecord::getExamId, examId)
                        .eq(ExamRecord::getStatus, 2)
                        .orderByDesc(ExamRecord::getScore)
        );
        
        Map<String, Object> result = new HashMap<>();
        
        List<Map<String, Object>> ranking = new ArrayList<>();
        for (int i = 0; i < records.size(); i++) {
            ExamRecord record = records.get(i);
            Map<String, Object> item = new HashMap<>();
            item.put("rank", i + 1);
            item.put("userId", record.getUserId());
            item.put("username", record.getUsername());
            item.put("score", record.getScore());
            item.put("totalScore", record.getTotalScore());
            item.put("isPassed", record.getIsPassed());
            
            User u = userMapper.selectById(record.getUserId());
            if (u != null) {
                item.put("nickname", u.getNickname());
            }
            
            ranking.add(item);
            
            if (record.getUserId().equals(user.getUserId())) {
                result.put("myRank", i + 1);
                result.put("myScore", record.getScore());
            }
        }
        
        result.put("ranking", ranking);
        result.put("totalCount", records.size());
        
        return Result.success(result);
    }
    
    public Result<Map<String, Object>> getClassStatistics(Long classId, Long examId) {
        List<ExamRecord> records = examRecordMapper.selectList(
                new LambdaQueryWrapper<ExamRecord>()
                        .eq(ExamRecord::getExamId, examId)
                        .eq(ExamRecord::getStatus, 2)
        );
        
        Map<String, Object> result = new HashMap<>();
        
        int totalCount = records.size();
        result.put("totalCount", totalCount);
        
        if (totalCount == 0) {
            return Result.success(result);
        }
        
        double avgScore = records.stream()
                .mapToInt(ExamRecord::getScore)
                .average()
                .orElse(0);
        result.put("avgScore", Math.round(avgScore * 100.0) / 100.0);
        
        int maxScore = records.stream()
                .mapToInt(ExamRecord::getScore)
                .max()
                .orElse(0);
        result.put("maxScore", maxScore);
        
        int minScore = records.stream()
                .mapToInt(ExamRecord::getScore)
                .min()
                .orElse(0);
        result.put("minScore", minScore);
        
        long passCount = records.stream()
                .filter(r -> r.getIsPassed() != null && r.getIsPassed() == 1)
                .count();
        result.put("passCount", passCount);
        result.put("passRate", Math.round((double) passCount / totalCount * 10000.0) / 100.0);
        
        Map<String, Integer> scoreSegments = new LinkedHashMap<>();
        scoreSegments.put("0-59", 0);
        scoreSegments.put("60-69", 0);
        scoreSegments.put("70-79", 0);
        scoreSegments.put("80-89", 0);
        scoreSegments.put("90-100", 0);
        
        for (ExamRecord record : records) {
            int score = record.getScore();
            if (score < 60) {
                scoreSegments.put("0-59", scoreSegments.get("0-59") + 1);
            } else if (score < 70) {
                scoreSegments.put("60-69", scoreSegments.get("60-69") + 1);
            } else if (score < 80) {
                scoreSegments.put("70-79", scoreSegments.get("70-79") + 1);
            } else if (score < 90) {
                scoreSegments.put("80-89", scoreSegments.get("80-89") + 1);
            } else {
                scoreSegments.put("90-100", scoreSegments.get("90-100") + 1);
            }
        }
        result.put("scoreSegments", scoreSegments);
        
        return Result.success(result);
    }
    
    public Result<Map<String, Object>> getWrongQuestionAnalysis(UserPrincipal user) {
        try {
            List<WrongQuestion> wrongQuestions = wrongQuestionMapper.selectList(
                    new LambdaQueryWrapper<WrongQuestion>()
                            .eq(WrongQuestion::getUserId, user.getUserId())
                            .orderByDesc(WrongQuestion::getWrongCount)
            );
            
            Map<String, Object> result = new HashMap<>();
            result.put("totalWrong", wrongQuestions.size());
            
            long masteredCount = wrongQuestions.stream()
                    .filter(w -> w.getIsMastered() != null && w.getIsMastered() == 1)
                    .count();
            result.put("masteredCount", masteredCount);
            
            if (!wrongQuestions.isEmpty()) {
                List<Long> questionIds = wrongQuestions.stream()
                        .map(WrongQuestion::getQuestionId)
                        .collect(Collectors.toList());
                
                List<Question> questions = questionMapper.selectBatchIds(questionIds);
                Map<Long, Question> questionMap = questions.stream()
                        .collect(Collectors.toMap(Question::getId, q -> q));
                
                Map<String, Integer> typeDistribution = new HashMap<>();
                Map<String, Integer> knowledgeDistribution = new HashMap<>();
                Map<String, Integer> difficultyDistribution = new HashMap<>();
                
                for (WrongQuestion wq : wrongQuestions) {
                    Question q = questionMap.get(wq.getQuestionId());
                    if (q != null) {
                        String typeName = getQuestionTypeName(q.getType());
                        typeDistribution.put(typeName, typeDistribution.getOrDefault(typeName, 0) + 1);
                        
                        if (q.getKnowledgePoint() != null) {
                            knowledgeDistribution.put(q.getKnowledgePoint(), 
                                    knowledgeDistribution.getOrDefault(q.getKnowledgePoint(), 0) + wq.getWrongCount());
                        }
                        
                        String diffName = getDifficultyName(q.getDifficulty());
                        difficultyDistribution.put(diffName, difficultyDistribution.getOrDefault(diffName, 0) + 1);
                    }
                }
                
                result.put("typeDistribution", typeDistribution);
                result.put("knowledgeDistribution", knowledgeDistribution);
                result.put("difficultyDistribution", difficultyDistribution);
                
                List<Map<String, Object>> weakPoints = knowledgeDistribution.entrySet().stream()
                        .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                        .limit(5)
                        .map(e -> {
                            Map<String, Object> item = new HashMap<>();
                            item.put("knowledgePoint", e.getKey());
                            item.put("wrongCount", e.getValue());
                            return item;
                        })
                        .collect(Collectors.toList());
                result.put("weakKnowledgePoints", weakPoints);
            }
            
            return Result.success(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("totalWrong", 0);
            result.put("masteredCount", 0);
            return Result.success(result);
        }
    }
    
    public Result<Map<String, Object>> getPersonalScoreTrend(UserPrincipal user, int days) {
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusDays(days);
        
        List<ExamRecord> records = examRecordMapper.selectList(
                new LambdaQueryWrapper<ExamRecord>()
                        .eq(ExamRecord::getUserId, user.getUserId())
                        .eq(ExamRecord::getStatus, 2)
                        .ge(ExamRecord::getSubmitTime, startTime)
                        .orderByAsc(ExamRecord::getSubmitTime)
        );
        
        Map<String, Object> result = new HashMap<>();
        
        List<Map<String, Object>> trendData = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        
        for (ExamRecord record : records) {
            Map<String, Object> item = new HashMap<>();
            Exam exam = examMapper.selectById(record.getExamId());
            
            item.put("examId", record.getExamId());
            item.put("examName", exam != null ? exam.getName() : "未知考试");
            item.put("date", record.getSubmitTime() != null ? record.getSubmitTime().format(formatter) : "");
            item.put("score", record.getScore());
            item.put("totalScore", record.getTotalScore());
            item.put("scoreRate", record.getTotalScore() > 0 
                    ? Math.round((double) record.getScore() / record.getTotalScore() * 10000.0) / 100.0 
                    : 0);
            item.put("isPassed", record.getIsPassed());
            
            trendData.add(item);
        }
        
        result.put("trendData", trendData);
        result.put("totalExams", records.size());
        
        if (!records.isEmpty()) {
            double avgScore = records.stream()
                    .mapToInt(ExamRecord::getScore)
                    .average()
                    .orElse(0);
            result.put("avgScore", Math.round(avgScore * 100.0) / 100.0);
            
            int maxScore = records.stream()
                    .mapToInt(ExamRecord::getScore)
                    .max()
                    .orElse(0);
            result.put("maxScore", maxScore);
            
            int minScore = records.stream()
                    .mapToInt(ExamRecord::getScore)
                    .min()
                    .orElse(0);
            result.put("minScore", minScore);
        }
        
        return Result.success(result);
    }
    
    public Result<Map<String, Object>> getClassScoreTrend(Long classId, Long examTemplateId, int days) {
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusDays(days);
        
        List<Exam> exams = examMapper.selectList(
                new LambdaQueryWrapper<Exam>()
                        .eq(examTemplateId != null, Exam::getTemplateId, examTemplateId)
                        .ge(Exam::getCreateTime, startTime)
                        .orderByAsc(Exam::getCreateTime)
        );
        
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> trendData = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        
        for (Exam exam : exams) {
            List<ExamRecord> records = examRecordMapper.selectList(
                    new LambdaQueryWrapper<ExamRecord>()
                            .eq(ExamRecord::getExamId, exam.getId())
                            .eq(ExamRecord::getStatus, 2)
            );
            
            if (!records.isEmpty()) {
                Map<String, Object> item = new HashMap<>();
                item.put("examId", exam.getId());
                item.put("examName", exam.getName());
                item.put("date", exam.getCreateTime() != null ? exam.getCreateTime().format(formatter) : "");
                
                double avgScore = records.stream()
                        .mapToInt(ExamRecord::getScore)
                        .average()
                        .orElse(0);
                item.put("avgScore", Math.round(avgScore * 100.0) / 100.0);
                
                int maxScore = records.stream()
                        .mapToInt(ExamRecord::getScore)
                        .max()
                        .orElse(0);
                item.put("maxScore", maxScore);
                
                int minScore = records.stream()
                        .mapToInt(ExamRecord::getScore)
                        .min()
                        .orElse(0);
                item.put("minScore", minScore);
                
                long passCount = records.stream()
                        .filter(r -> r.getIsPassed() != null && r.getIsPassed() == 1)
                        .count();
                item.put("passRate", Math.round((double) passCount / records.size() * 10000.0) / 100.0);
                item.put("totalCount", records.size());
                
                trendData.add(item);
            }
        }
        
        result.put("trendData", trendData);
        result.put("totalExams", trendData.size());
        
        return Result.success(result);
    }
    
    public Result<Map<String, Object>> getExamAnalysis(Long examId) {
        List<ExamRecord> records = examRecordMapper.selectList(
                new LambdaQueryWrapper<ExamRecord>()
                        .eq(ExamRecord::getExamId, examId)
                        .eq(ExamRecord::getStatus, 2)
        );
        
        Map<String, Object> result = new HashMap<>();
        
        Exam exam = examMapper.selectById(examId);
        result.put("exam", exam);
        
        if (records.isEmpty()) {
            result.put("totalParticipants", 0);
            return Result.success(result);
        }
        
        result.put("totalParticipants", records.size());
        
        List<AnswerRecord> allAnswerRecords = answerRecordMapper.selectList(
                new LambdaQueryWrapper<AnswerRecord>()
                        .eq(AnswerRecord::getExamId, examId)
        );
        
        Set<Long> questionIds = allAnswerRecords.stream()
                .map(AnswerRecord::getQuestionId)
                .collect(Collectors.toSet());
        
        List<Question> questions = questionMapper.selectBatchIds(new ArrayList<>(questionIds));
        Map<Long, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getId, q -> q));
        
        Map<Long, QuestionAnalysis> questionAnalysisMap = new HashMap<>();
        
        for (Long questionId : questionIds) {
            QuestionAnalysis qa = new QuestionAnalysis();
            qa.setQuestionId(questionId);
            qa.setQuestion(questionMap.get(questionId));
            
            List<AnswerRecord> answersForQuestion = allAnswerRecords.stream()
                    .filter(ar -> ar.getQuestionId().equals(questionId))
                    .collect(Collectors.toList());
            
            qa.setTotalCount(answersForQuestion.size());
            
            long correctCount = answersForQuestion.stream()
                    .filter(ar -> ar.getIsCorrect() != null && ar.getIsCorrect() == 1)
                    .count();
            qa.setCorrectCount((int) correctCount);
            
            qa.setCorrectRate(qa.getTotalCount() > 0 
                    ? Math.round((double) correctCount / qa.getTotalCount() * 10000.0) / 100.0 
                    : 0);
            
            double avgScore = answersForQuestion.stream()
                    .mapToInt(ar -> ar.getUserScore() != null ? ar.getUserScore() : 0)
                    .average()
                    .orElse(0);
            qa.setAvgScore(Math.round(avgScore * 100.0) / 100.0);
            
            Map<String, Integer> optionDistribution = new HashMap<>();
            for (AnswerRecord ar : answersForQuestion) {
                String userAnswer = ar.getUserAnswer();
                if (userAnswer != null) {
                    optionDistribution.put(userAnswer, optionDistribution.getOrDefault(userAnswer, 0) + 1);
                }
            }
            qa.setOptionDistribution(optionDistribution);
            
            questionAnalysisMap.put(questionId, qa);
        }
        
        List<QuestionAnalysis> questionAnalyses = new ArrayList<>(questionAnalysisMap.values());
        questionAnalyses.sort((qa1, qa2) -> Double.compare(qa1.getCorrectRate(), qa2.getCorrectRate()));
        
        result.put("questionAnalyses", questionAnalyses);
        
        List<QuestionAnalysis> difficultQuestions = questionAnalyses.stream()
                .filter(qa -> qa.getCorrectRate() < 40)
                .collect(Collectors.toList());
        result.put("difficultQuestions", difficultQuestions);
        
        List<QuestionAnalysis> easyQuestions = questionAnalyses.stream()
                .filter(qa -> qa.getCorrectRate() > 80)
                .collect(Collectors.toList());
        result.put("easyQuestions", easyQuestions);
        
        Map<String, Object> difficultySummary = new HashMap<>();
        Map<String, Integer> typeCorrectCounts = new HashMap<>();
        Map<String, Integer> typeTotalCounts = new HashMap<>();
        
        for (QuestionAnalysis qa : questionAnalyses) {
            Question q = qa.getQuestion();
            if (q != null) {
                String typeName = getQuestionTypeName(q.getType());
                typeCorrectCounts.put(typeName, typeCorrectCounts.getOrDefault(typeName, 0) + qa.getCorrectCount());
                typeTotalCounts.put(typeName, typeTotalCounts.getOrDefault(typeName, 0) + qa.getTotalCount());
            }
        }
        
        Map<String, Double> typeAvgCorrectRate = new HashMap<>();
        for (String type : typeTotalCounts.keySet()) {
            int total = typeTotalCounts.get(type);
            int correct = typeCorrectCounts.get(type);
            typeAvgCorrectRate.put(type, total > 0 
                    ? Math.round((double) correct / total * 10000.0) / 100.0 
                    : 0);
        }
        
        difficultySummary.put("typeCorrectCounts", typeCorrectCounts);
        difficultySummary.put("typeTotalCounts", typeTotalCounts);
        difficultySummary.put("typeAvgCorrectRate", typeAvgCorrectRate);
        result.put("difficultySummary", difficultySummary);
        
        double overallCorrectRate = questionAnalyses.stream()
                .mapToDouble(QuestionAnalysis::getCorrectRate)
                .average()
                .orElse(0);
        result.put("overallCorrectRate", Math.round(overallCorrectRate * 100.0) / 100.0);
        
        return Result.success(result);
    }
    
    private String getQuestionTypeName(Integer type) {
        return switch (type) {
            case 1 -> "单选题";
            case 2 -> "多选题";
            case 3 -> "判断题";
            case 4 -> "填空题";
            case 5 -> "简答题";
            case 6 -> "论述题";
            default -> "其他";
        };
    }
    
    private String getDifficultyName(Integer difficulty) {
        return switch (difficulty) {
            case 1 -> "简单";
            case 2 -> "中等";
            case 3 -> "困难";
            default -> "未知";
        };
    }
    
    @lombok.Data
    public static class QuestionAnalysis {
        private Long questionId;
        private Question question;
        private Integer totalCount;
        private Integer correctCount;
        private Double correctRate;
        private Double avgScore;
        private Map<String, Integer> optionDistribution;
    }
}
