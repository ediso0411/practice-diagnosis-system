package com.ediso.practice.vo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 学情诊断相关视图
 */
public class DiagnosisVO {

    public static class KpMasteryVO {
        private Long kpId;
        private String name;
        private Double mastery;
        private Integer answerCount;
        private Integer correctCount;
        /** GOOD / WEAK / INSUFFICIENT */
        private String status;

        public Long getKpId() {
            return kpId;
        }

        public void setKpId(Long kpId) {
            this.kpId = kpId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Double getMastery() {
            return mastery;
        }

        public void setMastery(Double mastery) {
            this.mastery = mastery;
        }

        public Integer getAnswerCount() {
            return answerCount;
        }

        public void setAnswerCount(Integer answerCount) {
            this.answerCount = answerCount;
        }

        public Integer getCorrectCount() {
            return correctCount;
        }

        public void setCorrectCount(Integer correctCount) {
            this.correctCount = correctCount;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    public static class Overview {
        private Long subjectId;
        private String subjectName;
        /** 总体掌握度（0~100），无数据时为 null */
        private Double masteryScore;
        private Boolean hasData;
        private Integer insufficientCount;
        private List<KpMasteryVO> kpList;
        private List<KpMasteryVO> weakPoints;
        private String suggestion;
        private LocalDateTime reportTime;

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

        public Double getMasteryScore() {
            return masteryScore;
        }

        public void setMasteryScore(Double masteryScore) {
            this.masteryScore = masteryScore;
        }

        public Boolean getHasData() {
            return hasData;
        }

        public void setHasData(Boolean hasData) {
            this.hasData = hasData;
        }

        public Integer getInsufficientCount() {
            return insufficientCount;
        }

        public void setInsufficientCount(Integer insufficientCount) {
            this.insufficientCount = insufficientCount;
        }

        public List<KpMasteryVO> getKpList() {
            return kpList;
        }

        public void setKpList(List<KpMasteryVO> kpList) {
            this.kpList = kpList;
        }

        public List<KpMasteryVO> getWeakPoints() {
            return weakPoints;
        }

        public void setWeakPoints(List<KpMasteryVO> weakPoints) {
            this.weakPoints = weakPoints;
        }

        public String getSuggestion() {
            return suggestion;
        }

        public void setSuggestion(String suggestion) {
            this.suggestion = suggestion;
        }

        public LocalDateTime getReportTime() {
            return reportTime;
        }

        public void setReportTime(LocalDateTime reportTime) {
            this.reportTime = reportTime;
        }
    }

    public static class TrendVO {
        private LocalDateTime submitTime;
        private Double score;
        private Double totalScore;
        /** 得分率 0~100 */
        private Double scoreRate;

        public LocalDateTime getSubmitTime() {
            return submitTime;
        }

        public void setSubmitTime(LocalDateTime submitTime) {
            this.submitTime = submitTime;
        }

        public Double getScore() {
            return score;
        }

        public void setScore(Double score) {
            this.score = score;
        }

        public Double getTotalScore() {
            return totalScore;
        }

        public void setTotalScore(Double totalScore) {
            this.totalScore = totalScore;
        }

        public Double getScoreRate() {
            return scoreRate;
        }

        public void setScoreRate(Double scoreRate) {
            this.scoreRate = scoreRate;
        }
    }

    public static class ReportVO {
        private Long id;
        private Long subjectId;
        private String subjectName;
        private Double masteryScore;
        private List<KpMasteryVO> weakPoints;
        private String suggestion;
        private LocalDateTime createTime;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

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

        public Double getMasteryScore() {
            return masteryScore;
        }

        public void setMasteryScore(Double masteryScore) {
            this.masteryScore = masteryScore;
        }

        public List<KpMasteryVO> getWeakPoints() {
            return weakPoints;
        }

        public void setWeakPoints(List<KpMasteryVO> weakPoints) {
            this.weakPoints = weakPoints;
        }

        public String getSuggestion() {
            return suggestion;
        }

        public void setSuggestion(String suggestion) {
            this.suggestion = suggestion;
        }

        public LocalDateTime getCreateTime() {
            return createTime;
        }

        public void setCreateTime(LocalDateTime createTime) {
            this.createTime = createTime;
        }
    }
}
