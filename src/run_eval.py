#!/usr/bin/env python3
"""RAG Retrieval Evaluation — Large Scale"""
import urllib.request, json, time, random
from collections import defaultdict

BASE = 'http://localhost:8080'

docs = {
    "doc-ai-ml.txt": """
机器学习是人工智能的核心分支，通过算法使计算机从数据中自动学习规律和模式。
监督学习需要标注数据，包括分类和回归两类主要任务。
无监督学习不需要标注，用于聚类、降维和异常检测等场景。
半监督学习结合少量标注数据和大量无标注数据进行训练。
迁移学习可以将一个领域的知识迁移到另一个相关领域。
集成学习方法如随机森林和XGBoost通过组合多个弱学习器来提升性能。
特征工程是机器学习中的关键步骤，包括特征选择、特征提取和特征构造。
过拟合是机器学习的常见问题，正则化和交叉验证是主要解决方案。
深度学习使用多层神经网络，包括CNN用于图像、RNN用于序列、Transformer用于NLP。
强化学习通过智能体与环境交互获得奖励信号来学习最优策略。
机器学习在推荐系统、风控、医疗诊断、自动驾驶等领域广泛应用。
模型的评估指标包括准确率、精确率、召回率、F1分数和AUC-ROC曲线。
""",
    "doc-database.txt": """
关系型数据库使用SQL语言进行数据操作，核心概念包括表、行、列和主键外键约束。
ACID事务特性——原子性确保事务要么全部成功要么全部回滚。
一致性保证事务前后数据库从一种合法状态转换到另一种合法状态。
隔离性控制并发事务之间的互相影响，包含四种隔离级别。
持久性确保事务一旦提交，即使系统崩溃也不会丢失数据。
MySQL是最流行的开源关系型数据库，支持InnoDB和MyISAM等存储引擎。
PostgreSQL以其标准合规性和扩展性著称，支持JSON、全文搜索和地理空间数据。
索引是数据库性能优化的核心，B+树索引支持范围查询，哈希索引只支持等值查询。
慢查询日志用于发现性能瓶颈，EXPLAIN命令分析查询执行计划。
数据库连接池技术管理数据库连接的生命周期，减少连接创建开销。
分库分表是处理海量数据的常用架构方案，包括垂直拆分和水平拆分。
NoSQL数据库包括MongoDB文档数据库、Redis键值存储、Neo4j图数据库。
""",
    "doc-networks.txt": """
OSI七层模型将网络通信分为物理层、数据链路层、网络层、传输层、会话层、表示层和应用层。
TCP协议提供面向连接的可靠传输，通过三次握手建立连接，四次挥手断开连接。
UDP协议提供无连接的不可靠传输，适用于实时视频、DNS查询等对延迟敏感的场景。
HTTP是基于TCP的应用层协议，HTTP1支持持久连接，HTTP2支持多路复用，HTTP3基于QUIC协议。
HTTPS在HTTP基础上增加TLS加密层，使用证书和公私钥体系保证通信安全。
DNS域名系统将域名解析为IP地址，采用分层树状结构和缓存机制提高解析效率。
CDN内容分发网络将静态资源缓存到边缘节点，减少用户访问延迟。
负载均衡将请求分发到多个后端服务器，常用算法包括轮询、最少连接和加权分发。
网络安全威胁包括DDoS攻击、SQL注入、XSS跨站脚本和CSRF跨站请求伪造。
防火墙通过规则过滤进出网络的数据包，IDS系统检测和阻止入侵行为。
RESTful API设计原则：使用HTTP方法表示操作、资源URL表示实体、无状态通信。
""",
    "doc-cloud-native.txt": """
Docker容器技术将应用及其依赖打包成轻量级镜像，实现环境一致性和快速部署。
Kubernetes是容器编排平台，管理容器的调度、扩缩容、服务发现和负载均衡。
Pod是Kubernetes最小调度单元，一个Pod可以包含一个或多个紧密耦合的容器。
Service为Pod提供稳定的网络访问入口，支持ClusterIP、NodePort和LoadBalancer类型。
微服务架构将单体应用拆分为多个独立的服务，每个服务独立开发部署和伸缩。
服务网格如Istio处理微服务间的通信、流量管理、安全和可观测性。
CICD持续集成持续部署流水线自动化代码构建、测试和部署过程。
GitOps使用Git仓库作为声明式基础设施和应用配置的唯一数据源。
云原生监控体系包括Prometheus采集指标、Grafana可视化、Elasticsearch日志收集。
Serverless架构无需管理服务器，按实际调用量计费，适合事件驱动场景。
Helm是Kubernetes的包管理器，使用Chart模板定义应用部署配置。
基础设施即代码使用Terraform或Pulumi等工具声明式管理云资源。
""",
    "doc-programming.txt": """
Python是一门解释型、动态类型的编程语言，语法简洁易读，拥有丰富的第三方库生态。
Java是静态类型、面向对象的编程语言，以JVM跨平台和强大的企业级框架著称。
Go语言由Google开发，原生支持并发编程，编译速度快，适合构建高性能网络服务。
Rust以内存安全和零成本抽象著称，没有垃圾回收器，适合系统编程和高性能场景。
TypeScript是JavaScript的超集，增加了静态类型检查，提升了大型前端项目的可维护性。
设计模式是软件开发的最佳实践，包括创建型模式、结构型模式和行为型模式三大类。
SOLID原则指导面向对象设计：单一职责、开闭原则、里氏替换、接口隔离、依赖反转。
Git是分布式版本控制工具，分支管理模型包括GitFlow、GitHub Flow和Trunk-Based开发。
单元测试验证代码最小单元的正确性，TDD测试驱动开发强调先写测试再写实现。
软件架构模式包括分层架构、微服务架构、事件驱动架构和CQRS命令查询职责分离。
敏捷开发强调迭代交付、持续反馈和团队协作，Scrum和Kanban是两种主流框架。
DevOps文化打破开发与运维的壁垒，通过自动化工具链实现快速可靠的软件交付。
""",
    "doc-security.txt": """
信息安全三要素CIA：机密性确保信息不被未授权访问、完整性防止信息被篡改、可用性保证信息可被授权用户访问。
对称加密使用相同密钥加解密，AES是目前最广泛使用的对称加密算法。
非对称加密使用公钥加密私钥解密，RSA和ECC是常用的非对称加密算法。
数字签名用于验证信息的来源和完整性，基于非对称加密的逆向使用。
哈希算法如SHA-256将任意长度数据映射为固定长度摘要，用于密码存储和数据完整性校验。
OAuth2是授权框架，允许第三方应用获取有限的资源访问权限，不暴露用户密码。
JWT令牌包含头部、载荷和签名三部分，用于无状态的身份认证和信息传递。
SQL注入攻击通过在输入中嵌入恶意SQL语句来操纵数据库，参数化查询是主要防御手段。
XSS攻击将恶意脚本注入网页，分为反射型、存储型和DOM型三类。
CSRF攻击利用用户已登录的身份执行未授权的操作，防御手段包括CSRF Token和SameSite Cookie。
零信任安全模型假设内网和外网都不安全，每次访问都需要认证和授权。
安全开发生命周期在软件开发的各个阶段融入安全实践，从需求分析到部署运维。
""",
}

queries = [
    # AI/ML (7)
    {"query": "什么是监督学习？", "relevant": ["监督学习需要标注数据"], "doc": "doc-ai-ml.txt"},
    {"query": "深度学习使用什么网络？", "relevant": ["CNN", "RNN", "Transformer"], "doc": "doc-ai-ml.txt"},
    {"query": "模型评估指标有哪些？", "relevant": ["准确率", "精确率", "召回率", "F1分数", "AUC-ROC"], "doc": "doc-ai-ml.txt"},
    {"query": "如何解决过拟合？", "relevant": ["正则化", "交叉验证"], "doc": "doc-ai-ml.txt"},
    {"query": "强化学习如何学习？", "relevant": ["智能体与环境交互获得奖励信号"], "doc": "doc-ai-ml.txt"},
    {"query": "集成学习方法有哪些？", "relevant": ["随机森林", "XGBoost"], "doc": "doc-ai-ml.txt"},
    {"query": "迁移学习是什么？", "relevant": ["将一个领域的知识迁移到另一个相关领域"], "doc": "doc-ai-ml.txt"},
    # Database (6)
    {"query": "ACID的四个特性", "relevant": ["原子性", "一致性", "隔离性", "持久性"], "doc": "doc-database.txt"},
    {"query": "MySQL和PostgreSQL的区别", "relevant": ["MySQL", "PostgreSQL"], "doc": "doc-database.txt"},
    {"query": "B+树索引和哈希索引的区别", "relevant": ["B+树索引支持范围查询", "哈希索引只支持等值查询"], "doc": "doc-database.txt"},
    {"query": "什么是分库分表？", "relevant": ["垂直拆分", "水平拆分"], "doc": "doc-database.txt"},
    {"query": "数据库连接池的作用", "relevant": ["管理数据库连接的生命周期"], "doc": "doc-database.txt"},
    {"query": "有哪些NoSQL数据库类型？", "relevant": ["MongoDB", "Redis", "Neo4j"], "doc": "doc-database.txt"},
    # Networks (6)
    {"query": "TCP和UDP的区别是什么？", "relevant": ["面向连接", "可靠传输", "无连接", "不可靠传输"], "doc": "doc-networks.txt"},
    {"query": "HTTP各版本的特点", "relevant": ["持久连接", "多路复用", "QUIC"], "doc": "doc-networks.txt"},
    {"query": "DNS的作用是什么？", "relevant": ["域名解析为IP地址"], "doc": "doc-networks.txt"},
    {"query": "常见网络安全威胁有哪些？", "relevant": ["DDoS攻击", "SQL注入", "XSS", "CSRF"], "doc": "doc-networks.txt"},
    {"query": "HTTPS如何保证安全？", "relevant": ["TLS加密层", "证书"], "doc": "doc-networks.txt"},
    {"query": "RESTful API设计原则", "relevant": ["HTTP方法表示操作", "无状态通信"], "doc": "doc-networks.txt"},
    # Cloud Native (6)
    {"query": "Kubernetes的核心概念", "relevant": ["Pod", "Service", "调度"], "doc": "doc-cloud-native.txt"},
    {"query": "什么是Docker容器？", "relevant": ["应用及其依赖打包成轻量级镜像"], "doc": "doc-cloud-native.txt"},
    {"query": "微服务架构的优势", "relevant": ["独立服务", "独立开发部署"], "doc": "doc-cloud-native.txt"},
    {"query": "什么是服务网格？", "relevant": ["Istio", "微服务间的通信"], "doc": "doc-cloud-native.txt"},
    {"query": "Serverless的特点", "relevant": ["无需管理服务器", "按实际调用量计费"], "doc": "doc-cloud-native.txt"},
    {"query": "Helm是什么？", "relevant": ["Kubernetes的包管理器"], "doc": "doc-cloud-native.txt"},
    # Programming (6)
    {"query": "Go语言的特点", "relevant": ["并发编程", "编译速度快"], "doc": "doc-programming.txt"},
    {"query": "Rust语言的优势", "relevant": ["内存安全", "零成本抽象"], "doc": "doc-programming.txt"},
    {"query": "SOLID原则有哪些？", "relevant": ["单一职责", "开闭原则", "里氏替换", "接口隔离", "依赖反转"], "doc": "doc-programming.txt"},
    {"query": "设计模式分类", "relevant": ["创建型模式", "结构型模式", "行为型模式"], "doc": "doc-programming.txt"},
    {"query": "单元测试和TDD的关系", "relevant": ["先写测试再写实现"], "doc": "doc-programming.txt"},
    {"query": "Python和Java的区别", "relevant": ["解释型", "动态类型", "静态类型"], "doc": "doc-programming.txt"},
    # Security (6)
    {"query": "信息安全三要素是什么？", "relevant": ["机密性", "完整性", "可用性"], "doc": "doc-security.txt"},
    {"query": "对称和非对称加密的区别", "relevant": ["AES", "RSA", "ECC"], "doc": "doc-security.txt"},
    {"query": "JWT令牌的结构", "relevant": ["头部", "载荷", "签名"], "doc": "doc-security.txt"},
    {"query": "如何防御SQL注入？", "relevant": ["参数化查询"], "doc": "doc-security.txt"},
    {"query": "XSS攻击类型", "relevant": ["反射型", "存储型", "DOM型"], "doc": "doc-security.txt"},
    {"query": "零信任安全模型的核心思想", "relevant": ["内网和外网都不安全", "每次访问都需要认证"], "doc": "doc-security.txt"},
    # Cross-topic (4)
    {"query": "Transformer在哪些领域有应用？", "relevant": ["Transformer用于NLP"], "doc": "doc-ai-ml.txt"},
    {"query": "数据库事务隔离级别有哪些？", "relevant": ["四种隔离级别"], "doc": "doc-database.txt"},
    {"query": "Kubernetes中的Pod是什么？", "relevant": ["最小调度单元"], "doc": "doc-cloud-native.txt"},
    {"query": "Git有哪些分支管理模型？", "relevant": ["GitFlow", "GitHub Flow", "Trunk-Based"], "doc": "doc-programming.txt"},
    # Negative queries (4) — out of domain
    {"query": "冥王星的大气成分是什么？", "relevant": ["__NONE__"], "doc": ""},
    {"query": "如何制作意大利面？", "relevant": ["__NONE__"], "doc": ""},
    {"query": "2026年世界杯在哪里举办？", "relevant": ["__NONE__"], "doc": ""},
    {"query": "世界上最深的海沟是哪个？", "relevant": ["__NONE__"], "doc": ""},
]

# Upload
print(f"Uploading {len(docs)} documents...")
for fname, content in docs.items():
    boundary = f'----FB{random.randint(100000,999999)}'
    body = content.strip().encode('utf-8')
    header = f'--{boundary}\r\nContent-Disposition: form-data; name="file"; filename="{fname}"\r\nContent-Type: text/plain\r\n\r\n'.encode()
    footer = f'\r\n--{boundary}--\r\n'.encode()
    data = header + body + footer
    req = urllib.request.Request(f'{BASE}/api/documents/upload',
        data=data, headers={'Content-Type': f'multipart/form-data; boundary={boundary}'})
    resp = urllib.request.urlopen(req)
    r = json.loads(resp.read())
    print(f'  {fname}: {r["segmentCount"]} segments')

print(f'\nWaiting for async embedding...')
time.sleep(20)

# Prepare eval
testCases = []
for q in queries:
    testCases.append({
        "query": q["query"],
        "relevantSegments": q["relevant"],
        "documents": [q["doc"]] if q["doc"] else []
    })

evalReq = {"topK": 15, "testCases": testCases}
data = json.dumps(evalReq).encode('utf-8')

print(f'Running evaluation: {len(testCases)} queries...\n')
req = urllib.request.Request(f'{BASE}/api/eval/run',
    data=data, headers={'Content-Type': 'application/json'})
resp = urllib.request.urlopen(req, timeout=120)
result = json.loads(resp.read())
m = result['metrics']
details = result['details']

positive = [d for d in details if d['totalRelevant'] > 0]
negative = [d for d in details if d['totalRelevant'] == 0]

print('=' * 70)
print('  RAG Retrieval Evaluation Report — Large Scale')
print('=' * 70)
print(f'  Total queries:          {len(details)}')
print(f'  Positive (w/ ground truth): {len(positive)}')
print(f'  Negative (out-of-domain):   {len(negative)}')
print(f'  Documents:              {len(docs)}')
print()
print('  ── Aggregate Metrics ──')
print(f'  Hit Rate@5:             {m["hitRate"]:.2%}')
print(f'  Recall@5:               {m["recall"]:.2%}')
print(f'  MRR:                    {m["mrr"]:.4f}')
print(f'  NDCG@5:                 {m["ndcg"]:.4f}')
print()

# By topic
by_topic = defaultdict(lambda: {"hits": 0, "total": 0})
for i, d in enumerate(details):
    doc = queries[i]["doc"] or "negative"
    by_topic[doc]["total"] += 1
    if d['hit']: by_topic[doc]["hits"] += 1

print('  ── Hit Rate by Document ──')
for doc, stats in sorted(by_topic.items()):
    if doc == "negative": continue
    print(f'  {doc:30s}  {stats["hits"]}/{stats["total"]}  ({stats["hits"]/stats["total"]:.0%})')

if "negative" in by_topic:
    ns = by_topic["negative"]
    print(f'  {"(negative/out-of-domain)":30s}  false-hits: {ns["hits"]}/{ns["total"]}')

print()
print('  ── Per-Query Detail ──')
for i, d in enumerate(positive):
    status = 'HIT' if d['hit'] else 'MISS'
    qtext = queries[i]["query"]
    print(f'  [{status}] {qtext[:50]:50s}  RR={d["reciprocalRank"]:.2f}  Rec={d["retrievedRelevant"]}/{d["totalRelevant"]}')

print()
print('=' * 70)
print('  Analysis')
print('=' * 70)

# Low recall analysis
low_recall = [d for d in positive if d['retrievedRelevant'] < d['totalRelevant'] and d['totalRelevant'] > 1]
print(f'  Low-recall queries (multi-relevant): {len(low_recall)}/{len(positive)}')
if low_recall:
    print(f'  Average recall on these: {sum(d["retrievedRelevant"]/d["totalRelevant"] for d in low_recall)/len(low_recall):.0%}')

zero_recall = [d for d in positive if d['retrievedRelevant'] == 0]
print(f'  Zero-recall queries:                {len(zero_recall)}')

# MRR distribution
mrr_1 = sum(1 for d in positive if d['reciprocalRank'] >= 1.0)
mrr_half = sum(1 for d in positive if 0.5 <= d['reciprocalRank'] < 1.0)
mrr_low = sum(1 for d in positive if 0 < d['reciprocalRank'] < 0.5)
mrr_zero = sum(1 for d in positive if d['reciprocalRank'] == 0)
print(f'  MRR=1.0 (rank#1):  {mrr_1}/{len(positive)}')
print(f'  MRR>=0.5 (rank#2):  {mrr_half}/{len(positive)}')
print(f'  MRR<0.5 (rank>2):   {mrr_low}/{len(positive)}')
print(f'  MRR=0 (not found):  {mrr_zero}/{len(positive)}')

print()
print('  Recommendations:')
if m["recall"] < 0.8:
    print('  - Increase top-K to improve recall for multi-relevant queries')
    print('  - Consider adding reranker for better ranking of multiple matches')
if m["mrr"] < 0.9:
    print('  - Tune chunking strategy (reduce segment overlap)')
if "negative" in by_topic and by_topic["negative"]["hits"] > 0:
    print('  - Add similarity threshold to filter irrelevant results')

print('=' * 70)
