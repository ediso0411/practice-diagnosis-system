package com.ediso.practice.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 练习相关请求参数
 */
public class PracticeDTO {

    public static class Start {
        @NotNull(message = "请选择学科")
        private Long subjectId;

        /** 知识点 ID 列表，为空表示整个学科 */
        private List<Long> knowledgePointIds;

        @NotNull(message = "请选择题量")
        @Min(value = 1, message = "题量至少 1 题")
        @Max(value = 50, message = "题量最多 50 题")
        private Integer count;

        /** 难度：1 易 2 中 3 难，为空表示不限 */
        private Integer difficulty;

        /** RANDOM / WRONG / DIAGNOSIS，默认 RANDOM */
        private String mode;

        public Long getSubjectId() {
            return subjectId;
        }

        public void setSubjectId(Long subjectId) {
            this.subjectId = subjectId;
        }

        public List<Long> getKnowledgePointIds() {
            return knowledgePointIds;
        }

        public void setKnowledgePointIds(List<Long> knowledgePointIds) {
            this.knowledgePointIds = knowledgePointIds;
        }

        public Integer getCount() {
            return count;
        }

        public void setCount(Integer count) {
            this.count = count;
        }

        public Integer getDifficulty() {
            return difficulty;
        }

        public void setDifficulty(Integer difficulty) {
            this.difficulty = difficulty;
        }

        public String getMode() {
            return mode;
        }

        public void setMode(String mode) {
            this.mode = mode;
        }
    }

    public static class Answer {
        @NotNull(message = "题目项 ID 不能为空")
        private Long itemId;

        private String userAnswer;

        private Integer spendTime;

        public Long getItemId() {
            return itemId;
        }

        public void setItemId(Long itemId) {
            this.itemId = itemId;
        }

        public String getUserAnswer() {
            return userAnswer;
        }

        public void setUserAnswer(String userAnswer) {
            this.userAnswer = userAnswer;
        }

        public Integer getSpendTime() {
            return spendTime;
        }

        public void setSpendTime(Integer spendTime) {
            this.spendTime = spendTime;
        }
    }

    public static class Recommend {
        @NotNull(message = "请选择学科")
        private Long subjectId;

        @Min(value = 1, message = "题量至少 1 题")
        @Max(value = 50, message = "题量最多 50 题")
        private Integer count = 10;

        public Long getSubjectId() {
            return subjectId;
        }

        public void setSubjectId(Long subjectId) {
            this.subjectId = subjectId;
        }

        public Integer getCount() {
            return count;
        }

        public void setCount(Integer count) {
            this.count = count;
        }
    }

    public static class WrongPractice {
        @NotNull(message = "请选择学科")
        private Long subjectId;

        @Min(value = 1, message = "题量至少 1 题")
        @Max(value = 50, message = "题量最多 50 题")
        private Integer count = 10;

        public Long getSubjectId() {
            return subjectId;
        }

        public void setSubjectId(Long subjectId) {
            this.subjectId = subjectId;
        }

        public Integer getCount() {
            return count;
        }

        public void setCount(Integer count) {
            this.count = count;
        }
    }
}
