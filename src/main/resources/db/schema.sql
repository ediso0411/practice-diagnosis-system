-- 基于SpringBoot的在线练习与学习诊断系统 数据库结构
CREATE DATABASE IF NOT EXISTS practice_diagnosis DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE practice_diagnosis;

DROP TABLE IF EXISTS practice_item;
DROP TABLE IF EXISTS practice_record;
DROP TABLE IF EXISTS wrong_question;
DROP TABLE IF EXISTS knowledge_mastery;
DROP TABLE IF EXISTS diagnosis_report;
DROP TABLE IF EXISTS question_knowledge_point;
DROP TABLE IF EXISTS question;
DROP TABLE IF EXISTS knowledge_point;
DROP TABLE IF EXISTS subject;
DROP TABLE IF EXISTS sys_notice;
DROP TABLE IF EXISTS sys_log;
DROP TABLE IF EXISTS sys_user;

-- 用户表
CREATE TABLE sys_user (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    password    VARCHAR(100) NOT NULL COMMENT '密码（BCrypt 加密）',
    nickname    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    email       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像',
    role        VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色：USER/ADMIN',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1正常 0禁用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '用户表';

-- 学科表
CREATE TABLE subject (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(50)  NOT NULL COMMENT '学科名称',
    description VARCHAR(255) DEFAULT NULL COMMENT '描述',
    sort        INT          NOT NULL DEFAULT 0 COMMENT '排序',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '学科表';

-- 知识点表
CREATE TABLE knowledge_point (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    subject_id  BIGINT       NOT NULL COMMENT '学科ID',
    parent_id   BIGINT       NOT NULL DEFAULT 0 COMMENT '父级ID，0为顶级',
    name        VARCHAR(50)  NOT NULL COMMENT '知识点名称',
    description VARCHAR(255) DEFAULT NULL COMMENT '描述',
    sort        INT          NOT NULL DEFAULT 0 COMMENT '排序',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_kp_subject (subject_id),
    INDEX idx_kp_parent (parent_id)
) COMMENT '知识点表';

-- 题目表
CREATE TABLE question (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    subject_id    BIGINT       NOT NULL COMMENT '学科ID',
    type          VARCHAR(20)  NOT NULL COMMENT '题型：SINGLE/MULTIPLE/JUDGE/FILL',
    content       TEXT         NOT NULL COMMENT '题干',
    options       TEXT         DEFAULT NULL COMMENT '选项 JSON 数组',
    answer        VARCHAR(255) NOT NULL COMMENT '标准答案',
    analysis      TEXT         DEFAULT NULL COMMENT '解析',
    difficulty    TINYINT      NOT NULL DEFAULT 2 COMMENT '难度：1易 2中 3难',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1启用 0禁用',
    creator_id    BIGINT       DEFAULT NULL COMMENT '创建人ID',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_q_subject (subject_id),
    INDEX idx_q_type (type),
    INDEX idx_q_difficulty (difficulty)
) COMMENT '题目表';

-- 题目-知识点关联表（多对多）
CREATE TABLE question_knowledge_point (
    id                BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    question_id       BIGINT NOT NULL COMMENT '题目ID',
    knowledge_point_id BIGINT NOT NULL COMMENT '知识点ID',
    UNIQUE KEY uk_q_kp (question_id, knowledge_point_id),
    INDEX idx_qkp_kp (knowledge_point_id)
) COMMENT '题目知识点关联表';

-- 练习记录表
CREATE TABLE practice_record (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    user_id       BIGINT       NOT NULL COMMENT '用户ID',
    subject_id    BIGINT       NOT NULL COMMENT '学科ID',
    mode          VARCHAR(20)  NOT NULL DEFAULT 'RANDOM' COMMENT '模式：RANDOM/WRONG/DIAGNOSIS',
    total_count   INT          NOT NULL DEFAULT 0 COMMENT '题目总数',
    correct_count INT          NOT NULL DEFAULT 0 COMMENT '正确题数',
    score         DECIMAL(8,2) NOT NULL DEFAULT 0 COMMENT '得分',
    total_score   DECIMAL(8,2) NOT NULL DEFAULT 0 COMMENT '满分',
    duration      INT          NOT NULL DEFAULT 0 COMMENT '作答时长（秒）',
    status        VARCHAR(20)  NOT NULL DEFAULT 'DOING' COMMENT '状态：DOING/SUBMITTED',
    start_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '开始时间',
    submit_time   DATETIME     DEFAULT NULL COMMENT '交卷时间',
    INDEX idx_pr_user (user_id),
    INDEX idx_pr_subject (subject_id),
    INDEX idx_pr_status (status)
) COMMENT '练习记录表';

-- 练习题目明细表
CREATE TABLE practice_item (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    record_id   BIGINT        NOT NULL COMMENT '练习记录ID',
    question_id BIGINT        NOT NULL COMMENT '题目ID',
    user_answer VARCHAR(500)  DEFAULT NULL COMMENT '用户答案',
    is_correct  TINYINT       DEFAULT NULL COMMENT '是否正确：1是 0否，未判分为 NULL',
    score       DECIMAL(8,2)  DEFAULT NULL COMMENT '得分',
    spend_time  INT           NOT NULL DEFAULT 0 COMMENT '耗时（秒）',
    sort        INT           NOT NULL DEFAULT 0 COMMENT '题目顺序',
    INDEX idx_pi_record (record_id),
    INDEX idx_pi_question (question_id)
) COMMENT '练习题目明细表';

-- 错题本表
CREATE TABLE wrong_question (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    user_id         BIGINT   NOT NULL COMMENT '用户ID',
    question_id     BIGINT   NOT NULL COMMENT '题目ID',
    wrong_count     INT      NOT NULL DEFAULT 1 COMMENT '答错次数',
    mastered        TINYINT  NOT NULL DEFAULT 0 COMMENT '是否已掌握：1是 0否',
    last_wrong_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最近答错时间',
    create_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_wq_user_question (user_id, question_id),
    INDEX idx_wq_user (user_id)
) COMMENT '错题本表';

-- 知识点掌握度表
CREATE TABLE knowledge_mastery (
    id                 BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    user_id            BIGINT        NOT NULL COMMENT '用户ID',
    knowledge_point_id BIGINT        NOT NULL COMMENT '知识点ID',
    mastery            DECIMAL(5,2)  NOT NULL DEFAULT 0 COMMENT '掌握度 0~100',
    answer_count       INT           NOT NULL DEFAULT 0 COMMENT '答题数',
    correct_count      INT           NOT NULL DEFAULT 0 COMMENT '正确数',
    update_time        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_km_user_kp (user_id, knowledge_point_id),
    INDEX idx_km_user (user_id)
) COMMENT '知识点掌握度表';

-- 学情诊断报告表
CREATE TABLE diagnosis_report (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    user_id        BIGINT       NOT NULL COMMENT '用户ID',
    subject_id     BIGINT       NOT NULL COMMENT '学科ID',
    mastery_score  DECIMAL(5,2) DEFAULT NULL COMMENT '总体掌握度',
    weak_points    TEXT         DEFAULT NULL COMMENT '薄弱知识点 JSON',
    suggestion     TEXT         DEFAULT NULL COMMENT '学习建议',
    period_start   DATETIME     DEFAULT NULL COMMENT '统计周期开始',
    period_end     DATETIME     DEFAULT NULL COMMENT '统计周期结束',
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
    INDEX idx_dr_user (user_id),
    INDEX idx_dr_subject (subject_id)
) COMMENT '学情诊断报告表';

-- 系统公告表
CREATE TABLE sys_notice (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    title       VARCHAR(100) NOT NULL COMMENT '标题',
    content     TEXT         NOT NULL COMMENT '内容',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1发布 0下架',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '系统公告表';

-- 操作日志表
CREATE TABLE sys_log (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT       DEFAULT NULL COMMENT '操作人ID',
    operation   VARCHAR(255) DEFAULT NULL COMMENT '操作描述',
    method      VARCHAR(255) DEFAULT NULL COMMENT '处理方法',
    params      VARCHAR(500) DEFAULT NULL COMMENT '请求参数',
    ip          VARCHAR(64)  DEFAULT NULL COMMENT 'IP地址',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_log_user (user_id)
) COMMENT '操作日志表';
