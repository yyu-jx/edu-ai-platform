// =============================================
// 知识图谱数据（Neo4j）— 与 MySQL 种子 seed_1stu_1tea.sql 的知识点 ID 逐字一致
// 节点 label: KnowledgePointNode（与 @Node 类名一致）
// 关系 type: RELATED_TO（与 @Relationship(type="RELATED_TO") 一致）
// relationType / relationId 作为关系属性存储
// =============================================

// ---- 高等数学知识点 ----
MERGE (n:KnowledgePointNode {name:'函数'}) ON CREATE SET n.description='变量之间的对应关系，是数学分析的基本对象。';
MERGE (n:KnowledgePointNode {name:'极限'}) ON CREATE SET n.description='描述函数在自变量趋近某值时因变量的变化趋势。';
MERGE (n:KnowledgePointNode {name:'导数'}) ON CREATE SET n.description='函数在某点处的瞬时变化率，反映函数的变化快慢。';
MERGE (n:KnowledgePointNode {name:'微分'}) ON CREATE SET n.description='函数增量的线性主部，与导数紧密相关。';
MERGE (n:KnowledgePointNode {name:'不定积分'}) ON CREATE SET n.description='求导运算的逆运算，得到原函数族。';
MERGE (n:KnowledgePointNode {name:'定积分'}) ON CREATE SET n.description='区间上函数的积分和极限，用于求面积与总量。';

// ---- 数据结构知识点 ----
MERGE (n:KnowledgePointNode {name:'线性表'}) ON CREATE SET n.description='由有限个相同类型元素构成的线性序列。';
MERGE (n:KnowledgePointNode {name:'栈'}) ON CREATE SET n.description='后进先出的线性数据结构。';
MERGE (n:KnowledgePointNode {name:'队列'}) ON CREATE SET n.description='先进先出的线性数据结构。';
MERGE (n:KnowledgePointNode {name:'二叉树'}) ON CREATE SET n.description='每个结点至多有两棵子树的树形结构。';
MERGE (n:KnowledgePointNode {name:'图'}) ON CREATE SET n.description='由顶点集合与边集合组成，用于描述网络关系。';
MERGE (n:KnowledgePointNode {name:'排序算法'}) ON CREATE SET n.description='将无序序列按关键字排为有序序列的算法。';

// ---- 计算机课程知识点 ----
MERGE (n:KnowledgePointNode {name:'进程管理'}) ON CREATE SET n.description='操作系统对进程的创建、调度与同步管理。';
MERGE (n:KnowledgePointNode {name:'内存管理'}) ON CREATE SET n.description='操作系统的内存分配、虚拟内存与分页管理。';
MERGE (n:KnowledgePointNode {name:'网络协议'}) ON CREATE SET n.description='计算机网络中各层协议的定义与作用。';
MERGE (n:KnowledgePointNode {name:'路由算法'}) ON CREATE SET n.description='网络层选择转发路径的算法，如距离向量与链路状态。';

// ---- 关系（数学）----
MATCH (a:KnowledgePointNode {name:'函数'}), (b:KnowledgePointNode {name:'极限'})
MERGE (a)-[:RELATED_TO {relationType:'PREREQUISITE_OF', relationId:'函数_极限'}]->(b);
MATCH (a:KnowledgePointNode {name:'极限'}), (b:KnowledgePointNode {name:'导数'})
MERGE (a)-[:RELATED_TO {relationType:'PREREQUISITE_OF', relationId:'极限_导数'}]->(b);
MATCH (a:KnowledgePointNode {name:'导数'}), (b:KnowledgePointNode {name:'微分'})
MERGE (a)-[:RELATED_TO {relationType:'HAS_A', relationId:'导数_微分'}]->(b);
MATCH (a:KnowledgePointNode {name:'导数'}), (b:KnowledgePointNode {name:'不定积分'})
MERGE (a)-[:RELATED_TO {relationType:'APPLIED_IN', relationId:'导数_不定积分'}]->(b);
MATCH (a:KnowledgePointNode {name:'不定积分'}), (b:KnowledgePointNode {name:'定积分'})
MERGE (a)-[:RELATED_TO {relationType:'PREREQUISITE_OF', relationId:'不定积分_定积分'}]->(b);

// ---- 关系（数据结构）----
MATCH (a:KnowledgePointNode {name:'线性表'}), (b:KnowledgePointNode {name:'栈'})
MERGE (a)-[:RELATED_TO {relationType:'REFINES_OF', relationId:'线性表_栈'}]->(b);
MATCH (a:KnowledgePointNode {name:'线性表'}), (b:KnowledgePointNode {name:'队列'})
MERGE (a)-[:RELATED_TO {relationType:'REFINES_OF', relationId:'线性表_队列'}]->(b);
MATCH (a:KnowledgePointNode {name:'线性表'}), (b:KnowledgePointNode {name:'二叉树'})
MERGE (a)-[:RELATED_TO {relationType:'REFINES_OF', relationId:'线性表_二叉树'}]->(b);
MATCH (a:KnowledgePointNode {name:'二叉树'}), (b:KnowledgePointNode {name:'图'})
MERGE (a)-[:RELATED_TO {relationType:'SIMILAR_TO', relationId:'二叉树_图'}]->(b);
MATCH (a:KnowledgePointNode {name:'二叉树'}), (b:KnowledgePointNode {name:'排序算法'})
MERGE (a)-[:RELATED_TO {relationType:'APPLIED_IN', relationId:'二叉树_排序算法'}]->(b);
MATCH (a:KnowledgePointNode {name:'图'}), (b:KnowledgePointNode {name:'排序算法'})
MERGE (a)-[:RELATED_TO {relationType:'APPLIED_IN', relationId:'图_排序算法'}]->(b);
