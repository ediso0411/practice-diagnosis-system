package com.ediso.practice.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 基础数据（学科、知识点、公告、用户管理）请求参数
 */
public class BasicDTO {

    public static class SubjectSave {
        private Long id;
        @NotBlank(message = "学科名称不能为空")
        @Size(max = 50, message = "学科名称最多 50 个字符")
        private String name;
        @Size(max = 255, message = "描述最多 255 个字符")
        private String description;
        private Integer sort;
        private Integer status;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Integer getSort() {
            return sort;
        }

        public void setSort(Integer sort) {
            this.sort = sort;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }
    }

    public static class KnowledgePointSave {
        private Long id;
        @NotNull(message = "请选择学科")
        private Long subjectId;
        /** 父级 ID，0 表示顶级 */
        private Long parentId;
        @NotBlank(message = "知识点名称不能为空")
        @Size(max = 50, message = "知识点名称最多 50 个字符")
        private String name;
        @Size(max = 255, message = "描述最多 255 个字符")
        private String description;
        private Integer sort;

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

        public Long getParentId() {
            return parentId;
        }

        public void setParentId(Long parentId) {
            this.parentId = parentId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Integer getSort() {
            return sort;
        }

        public void setSort(Integer sort) {
            this.sort = sort;
        }
    }

    public static class NoticeSave {
        private Long id;
        @NotBlank(message = "标题不能为空")
        @Size(max = 100, message = "标题最多 100 个字符")
        private String title;
        @NotBlank(message = "内容不能为空")
        private String content;
        private Integer status;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }
    }

    public static class UserSave {
        private Long id;
        @Size(min = 3, max = 20, message = "用户名长度需在 3~20 位之间")
        private String username;
        @Size(min = 6, max = 32, message = "密码长度需在 6~32 位之间")
        private String password;
        @Size(max = 30, message = "昵称最多 30 个字符")
        private String nickname;
        private String email;
        private String role;
        private Integer status;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getNickname() {
            return nickname;
        }

        public void setNickname(String nickname) {
            this.nickname = nickname;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }
    }

    public static class ResetPassword {
        @NotBlank(message = "新密码不能为空")
        @Size(min = 6, max = 32, message = "密码长度需在 6~32 位之间")
        private String password;

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
