package com.ediso.practice.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

public class QuestionDTO {

    public static class Save {
        private Long id;

        @NotNull(message = "请选择学科")
        private Long subjectId;

        @NotEmpty(message = "请至少选择一个知识点")
        private List<Long> knowledgePointIds;

        @NotBlank(message = "题型不能为空")
        private String type;

        @NotBlank(message = "题干不能为空")
        private String content;

        private List<String> options;

        @NotBlank(message = "答案不能为空")
        private String answer;

        private String analysis;

        @NotNull(message = "难度不能为空")
        @Min(value = 1, message = "难度取值 1~3")
        @Max(value = 3, message = "难度取值 1~3")
        private Integer difficulty;

        /** 1 启用 0 禁用，默认启用 */
        private Integer status;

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

        public List<Long> getKnowledgePointIds() {
            return knowledgePointIds;
        }

        public void setKnowledgePointIds(List<Long> knowledgePointIds) {
            this.knowledgePointIds = knowledgePointIds;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public List<String> getOptions() {
            return options;
        }

        public void setOptions(List<String> options) {
            this.options = options;
        }

        public String getAnswer() {
            return answer;
        }

        public void setAnswer(String answer) {
            this.answer = answer;
        }

        public String getAnalysis() {
            return analysis;
        }

        public void setAnalysis(String analysis) {
            this.analysis = analysis;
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
    }
}
