-- 初始化种子数据：学科、知识点、示例题目、公告
-- 说明：管理员账号（admin/admin123）与演示账号（demo/123456）由后端启动时 DataInitializer 自动创建
USE practice_diagnosis;

-- 学科
INSERT INTO subject (id, name, description, sort, status) VALUES
(1, 'Java程序设计', 'Java 基础语法、面向对象、集合、异常与多线程', 1, 1),
(2, '数据结构', '线性表、树、排序与查找算法', 2, 1),
(3, '数据库原理', 'SQL 查询、事务与索引', 3, 1);

-- 知识点（树形：学科 -> 章节 -> 知识点）
INSERT INTO knowledge_point (id, subject_id, parent_id, name, description, sort) VALUES
(10, 1, 0, '基础语法', NULL, 1),
(11, 1, 10, '数据类型与运算符', '基本数据类型、引用类型与运算符', 1),
(12, 1, 10, '流程控制', '分支与循环语句', 2),
(13, 1, 0, '面向对象', NULL, 2),
(14, 1, 13, '类与对象', '类的定义、构造方法与对象创建', 1),
(15, 1, 13, '继承与多态', '继承、重写与多态', 2),
(16, 1, 0, '集合框架', NULL, 3),
(17, 1, 16, 'List与Map', 'ArrayList、HashMap 等常用集合', 1),
(18, 1, 0, '异常处理', '异常分类与 try-catch-finally', 4),
(19, 1, 0, '多线程', '线程创建与同步', 5),
(20, 2, 0, '线性表', NULL, 1),
(21, 2, 20, '数组与链表', '顺序存储与链式存储', 1),
(22, 2, 20, '栈与队列', '栈和队列的特性及应用', 2),
(23, 2, 0, '树', NULL, 2),
(24, 2, 23, '二叉树', '二叉树性质与遍历', 1),
(25, 2, 0, '排序算法', NULL, 3),
(26, 2, 25, '快速排序', '快速排序原理与复杂度', 1),
(27, 2, 0, '查找算法', NULL, 4),
(28, 2, 27, '二分查找', '二分查找的前提与复杂度', 1),
(30, 3, 0, 'SQL语言', NULL, 1),
(31, 3, 30, 'SELECT查询', '基础查询、分组与筛选', 1),
(32, 3, 30, '连接查询', '内连接、外连接', 2),
(33, 3, 0, '事务', NULL, 2),
(34, 3, 33, '事务隔离级别', '事务特性与隔离级别', 1),
(35, 3, 0, '索引', NULL, 3),
(36, 3, 35, 'B+树索引', '索引数据结构与优化', 1);

-- 题目：Java程序设计
INSERT INTO question (id, subject_id, type, content, options, answer, analysis, difficulty, status, creator_id) VALUES
(1, 1, 'SINGLE', '下列哪个是 Java 的基本数据类型？', '["String","int","Integer","Array"]', 'B', 'int 是基本数据类型；String、Integer、Array 都是引用类型，其中 Integer 是 int 的包装类。', 1, 1, 1),
(2, 1, 'JUDGE', 'Java 中 int 类型占 4 个字节。', NULL, '对', 'Java 中 int 固定占 4 个字节（32 位），与平台无关。', 1, 1, 1),
(3, 1, 'SINGLE', '以下哪个语句可以立即跳出当前循环？', '["continue","break","return","exit"]', 'B', 'break 用于跳出当前循环；continue 跳过本次循环；return 结束方法。', 1, 1, 1),
(4, 1, 'MULTIPLE', '下列属于 Java 循环结构的有？', '["for 循环","while 循环","do-while 循环","switch 语句"]', 'ABC', 'switch 是分支选择结构，不是循环结构。', 2, 1, 1),
(5, 1, 'SINGLE', '在 Java 中创建对象时自动调用的是？', '["构造方法","静态方法","普通方法","析构方法"]', 'A', 'new 创建对象时调用构造方法完成初始化。', 2, 1, 1),
(6, 1, 'JUDGE', '构造方法可以声明返回值类型。', NULL, '错', '构造方法不能声明返回值类型，且方法名必须与类名相同。', 2, 1, 1),
(7, 1, 'SINGLE', '下列体现运行时多态的是？', '["方法重载","方法重写","成员变量隐藏","构造方法重载"]', 'B', '方法重写（Override）在运行时根据对象实际类型确定调用哪个方法，体现运行时多态。', 2, 1, 1),
(8, 1, 'MULTIPLE', '关于 Java 继承，下列说法正确的有？', '["Java 类只支持单继承","子类可以直接访问父类的 private 成员","子类构造方法会先调用父类构造方法","final 类不能被继承"]', 'ACD', 'private 成员只能在本类中访问，子类需要通过父类提供的 public/protected 方法间接访问，故 B 错误。', 3, 1, 1),
(9, 1, 'SINGLE', 'ArrayList 底层的数据结构是？', '["链表","数组","哈希表","红黑树"]', 'B', 'ArrayList 底层基于动态数组实现，支持随机访问；LinkedList 底层才是链表。', 2, 1, 1),
(10, 1, 'FILL', 'HashMap 中键不允许重复，通过键的 ____ 方法计算哈希值。', NULL, 'hashCode|hashcode', 'HashMap 通过 key 的 hashCode() 计算哈希值，再结合 equals() 判断键是否相等。', 2, 1, 1),
(11, 1, 'SINGLE', '下列哪个异常属于受检异常（编译时必须处理）？', '["NullPointerException","ArrayIndexOutOfBoundsException","IOException","ClassCastException"]', 'C', 'IOException 属于受检异常，必须捕获或声明抛出；其余均为运行时异常。', 1, 1, 1),
(12, 1, 'JUDGE', 'finally 块中的代码在 try 块发生异常时仍会被执行。', NULL, '对', '无论是否发生异常，finally 块都会执行（除非 JVM 退出等极端情况）。', 2, 1, 1),
(13, 1, 'SINGLE', '实现 Runnable 接口后需要重写的方法是？', '["start()","run()","sleep()","wait()"]', 'B', '实现 Runnable 接口需要重写 run() 方法，线程执行逻辑写在该方法中。', 2, 1, 1),
(14, 1, 'MULTIPLE', '下列关于 synchronized 的说法正确的有？', '["可以修饰实例方法","可以修饰静态方法","可以修饰代码块","可以修饰成员变量"]', 'ABC', 'synchronized 可以修饰方法（实例/静态）和代码块，不能修饰成员变量。', 3, 1, 1);

INSERT INTO question_knowledge_point (question_id, knowledge_point_id) VALUES
(1, 11), (2, 11), (3, 12), (4, 12), (5, 14), (6, 14), (7, 15), (8, 15),
(9, 17), (10, 17), (11, 18), (12, 18), (13, 19), (14, 19);

-- 题目：数据结构
INSERT INTO question (id, subject_id, type, content, options, answer, analysis, difficulty, status, creator_id) VALUES
(21, 2, 'SINGLE', '在长度为 n 的数组中，访问第 i 个元素的时间复杂度是？', '["O(1)","O(log n)","O(n)","O(n^2)"]', 'A', '数组支持随机存取，通过下标可直接定位元素，时间复杂度为 O(1)。', 1, 1, 1),
(22, 2, 'JUDGE', '单链表只能从头结点开始依次访问结点。', NULL, '对', '单链表每个结点只保存后继指针，只能顺序访问，无法随机存取。', 2, 1, 1),
(23, 2, 'SINGLE', '栈的特点是？', '["先进先出","后进先出","随机存取","按优先级出队"]', 'B', '栈是后进先出（LIFO）的线性表；队列才是先进先出（FIFO）。', 1, 1, 1),
(24, 2, 'MULTIPLE', '下列可以用栈实现的应用有？', '["括号匹配","表达式求值","函数调用栈","广度优先搜索"]', 'ABC', '广度优先搜索通常借助队列实现，其余均可借助栈实现。', 2, 1, 1),
(25, 2, 'SINGLE', '一棵二叉树第 i 层（根为第 1 层）最多有多少个结点？', '["i","2i","2^(i-1)","2^i"]', 'C', '二叉树第 i 层最多有 2^(i-1) 个结点，这是二叉树的基本性质。', 1, 1, 1),
(26, 2, 'MULTIPLE', '关于二叉树的遍历，下列说法正确的有？', '["前序遍历先访问根结点","中序遍历中根结点在左右子树之间","后序遍历最后访问根结点","层次遍历借助队列实现"]', 'ABCD', '前序：根左右；中序：左根右；后序：左右根；层次遍历使用队列逐层访问。', 2, 1, 1),
(27, 2, 'SINGLE', '快速排序的平均时间复杂度是？', '["O(n)","O(n log n)","O(n^2)","O(log n)"]', 'B', '快速排序平均时间复杂度为 O(n log n)，最坏情况下（如已有序且选取端点为主元）退化为 O(n^2)。', 2, 1, 1),
(28, 2, 'JUDGE', '快速排序是一种稳定的排序算法。', NULL, '错', '快速排序在划分过程中会交换不相邻元素，可能改变相同元素的相对次序，因此不稳定。', 3, 1, 1),
(29, 2, 'SINGLE', '二分查找要求线性表必须满足？', '["有序且顺序存储","无序且链式存储","有序但只能链式存储","任意存储结构均可"]', 'A', '二分查找需要随机访问中间元素，因此要求顺序存储且元素有序。', 2, 1, 1),
(30, 2, 'FILL', '在长度为 n 的有序数组中进行二分查找，时间复杂度为 ____。', NULL, 'O(log n)|O(logn)|logn', '每次查找将区间缩小一半，时间复杂度为 O(log n)。', 2, 1, 1);

INSERT INTO question_knowledge_point (question_id, knowledge_point_id) VALUES
(21, 21), (22, 21), (23, 22), (24, 22), (25, 24), (26, 24), (27, 26), (28, 26), (29, 28), (30, 28);

-- 题目：数据库原理
INSERT INTO question (id, subject_id, type, content, options, answer, analysis, difficulty, status, creator_id) VALUES
(41, 3, 'SINGLE', '查询 student 表中所有记录的正确 SQL 是？', '["SELECT * FROM student","SELECT ALL student","GET * FROM student","SELECT student FROM *"]', 'A', 'SELECT * FROM 表名 用于查询表中所有列和所有行。', 1, 1, 1),
(42, 3, 'SINGLE', '对分组后的结果进行筛选应使用哪个子句？', '["WHERE","HAVING","GROUP BY","ORDER BY"]', 'B', 'WHERE 在分组前过滤行，HAVING 在 GROUP BY 分组后对组进行筛选。', 2, 1, 1),
(43, 3, 'SINGLE', '左连接（LEFT JOIN）返回的结果是？', '["只返回左表匹配的行","左表全部行加上右表匹配的行，未匹配的右表列为 NULL","右表全部行加上左表匹配的行","两表匹配行的并集"]', 'B', 'LEFT JOIN 以左表为主表，返回左表全部记录，右表无匹配时对应列补 NULL。', 2, 1, 1),
(44, 3, 'MULTIPLE', '下列属于 SQL 连接查询类型的有？', '["INNER JOIN","LEFT JOIN","RIGHT JOIN","FULL OUTER JOIN"]', 'ABCD', 'INNER JOIN、LEFT JOIN、RIGHT JOIN、FULL OUTER JOIN 都是标准 SQL 的连接类型。', 2, 1, 1),
(45, 3, 'SINGLE', 'MySQL InnoDB 的默认事务隔离级别是？', '["READ UNCOMMITTED","READ COMMITTED","REPEATABLE READ","SERIALIZABLE"]', 'C', 'InnoDB 默认隔离级别为 REPEATABLE READ（可重复读），并通过 MVCC 与间隙锁避免幻读。', 2, 1, 1),
(46, 3, 'MULTIPLE', '事务的 ACID 特性包括？', '["原子性","一致性","隔离性","持久性"]', 'ABCD', 'ACID 即 Atomicity（原子性）、Consistency（一致性）、Isolation（隔离性）、Durability（持久性）。', 3, 1, 1),
(47, 3, 'SINGLE', 'MySQL InnoDB 索引底层主要使用的数据结构是？', '["B+树","二叉搜索树","哈希表","红黑树"]', 'A', 'InnoDB 使用 B+树作为索引结构，非叶子结点只存键，叶子结点存放数据且通过链表相连，适合范围查询。', 2, 1, 1),
(48, 3, 'JUDGE', '在 MySQL 中，为经常作为查询条件的列建立索引通常可以提高查询效率。', NULL, '对', '索引可以避免全表扫描，加快定位数据的速度，但会增加写入与存储开销。', 2, 1, 1);

INSERT INTO question_knowledge_point (question_id, knowledge_point_id) VALUES
(41, 31), (42, 31), (43, 32), (44, 32), (45, 34), (46, 34), (47, 36), (48, 36);

-- 系统公告
INSERT INTO sys_notice (id, title, content, status) VALUES
(1, '欢迎使用在线练习与学习诊断系统', '注册登录后即可选择学科与知识点开始练习。每次交卷后系统会自动判分、更新错题本，并基于知识点掌握度生成学情诊断报告与学习建议。', 1),
(2, '如何获得更准确的学情诊断？', '每个知识点建议至少完成 3 道题以上，样本越多、练习越近，掌握度计算越准确。诊断报告中的薄弱知识点可一键生成推荐专项练习。', 1);
