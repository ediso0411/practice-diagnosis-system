package com.ediso.practice.vo;

import java.util.List;

/**
 * 管理员统计视图
 */
public class StatsVO {

    public static class DayTrend {
        private String date;
        private Long practiceCount;
        private Long activeUsers;

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public Long getPracticeCount() {
            return practiceCount;
        }

        public void setPracticeCount(Long practiceCount) {
            this.practiceCount = practiceCount;
        }

        public Long getActiveUsers() {
            return activeUsers;
        }

        public void setActiveUsers(Long activeUsers) {
            this.activeUsers = activeUsers;
        }
    }

    public static class Overview {
        private Long userCount;
        private Long questionCount;
        private Long practiceCount;
        private Long activeUsers7d;
        private List<DayTrend> trend;

        public Long getUserCount() {
            return userCount;
        }

        public void setUserCount(Long userCount) {
            this.userCount = userCount;
        }

        public Long getQuestionCount() {
            return questionCount;
        }

        public void setQuestionCount(Long questionCount) {
            this.questionCount = questionCount;
        }

        public Long getPracticeCount() {
            return practiceCount;
        }

        public void setPracticeCount(Long practiceCount) {
            this.practiceCount = practiceCount;
        }

        public Long getActiveUsers7d() {
            return activeUsers7d;
        }

        public void setActiveUsers7d(Long activeUsers7d) {
            this.activeUsers7d = activeUsers7d;
        }

        public List<DayTrend> getTrend() {
            return trend;
        }

        public void setTrend(List<DayTrend> trend) {
            this.trend = trend;
        }
    }

    public static class QuestionStat {
        private Long questionId;
        private String content;
        private String subjectName;
        private String type;
        private Integer difficulty;
        private Integer status;
        private Long answerCount;
        private Long correctCount;
        /** 正确率 0~100，无作答时为 null */
        private Double correctRate;

        public Long getQuestionId() {
            return questionId;
        }

        public void setQuestionId(Long questionId) {
            this.questionId = questionId;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public String getSubjectName() {
            return subjectName;
        }

        public void setSubjectName(String subjectName) {
            this.subjectName = subjectName;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public Integer getDifficulty() {
            return difficulty;
        }

        public void setDifficulty(Integer difficulty) {
            this.difficulty = difficulty;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }

        public Long getAnswerCount() {
            return answerCount;
        }

        public void setAnswerCount(Long answerCount) {
            this.answerCount = answerCount;
        }

        public Long getCorrectCount() {
            return correctCount;
        }

        public void setCorrectCount(Long correctCount) {
            this.correctCount = correctCount;
        }

        public Double getCorrectRate() {
            return correctRate;
        }

        public void setCorrectRate(Double correctRate) {
            this.correctRate = correctRate;
        }
    }

    public static class SubjectStat {
        private Long subjectId;
        private String subjectName;
        private Long practiceCount;
        private Double avgScoreRate;

        public Long getSubjectId() {
            return subjectId;
        }

        public void setSubjectId(Long subjectId) {
            this.subjectId = subjectId;
        }

        public String getSubjectName() {
            return subjectName;
        }

        public void setSubjectName(String subjectName) {
            this.subjectName = subjectName;
        }

        public Long getPracticeCount() {
            return practiceCount;
        }

        public void setPracticeCount(Long practiceCount) {
            this.practiceCount = practiceCount;
        }

        public Double getAvgScoreRate() {
            return avgScoreRate;
        }

        public void setAvgScoreRate(Double avgScoreRate) {
            this.avgScoreRate = avgScoreRate;
        }
    }
}
