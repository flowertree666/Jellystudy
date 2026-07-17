const db = db.getSiblingDB('jellystudy');

function d(value) {
  return new Date(value);
}

function upsert(collection, doc) {
  db.getCollection(collection).replaceOne({ _id: doc._id }, doc, { upsert: true });
}

function upsertMany(collection, docs) {
  docs.forEach(doc => upsert(collection, doc));
}

function deleteByUser(collection, userId) {
  db.getCollection(collection).deleteMany({ userId });
}

function deleteByParentIds(collection, parentIds) {
  db.getCollection(collection).deleteMany({ parentKnowledgePointId: { $in: parentIds } });
}

const knowledgePoints = [
  {
    _id: 'kp-ms-001',
    code: 'CN-MS-001',
    name: '微服务架构',
    courseId: 'course-distributed-001',
    courseName: '分布式系统实战',
    description: '理解微服务拆分、调用链路和服务治理的基础知识点。',
    difficulty: 3,
    prerequisiteIds: [],
    questionCount: 6,
    createdAt: d('2026-06-01T09:00:00+08:00'),
    updatedAt: d('2026-06-16T09:00:00+08:00')
  },
  {
    _id: 'kp-ms-002',
    code: 'CN-MS-002',
    name: '服务注册与发现',
    courseId: 'course-distributed-001',
    courseName: '分布式系统实战',
    description: '服务在多实例环境中如何注册、发现和负载均衡。',
    difficulty: 3,
    prerequisiteIds: ['kp-ms-001'],
    questionCount: 3,
    createdAt: d('2026-06-02T09:00:00+08:00'),
    updatedAt: d('2026-06-16T09:00:00+08:00')
  },
  {
    _id: 'kp-ms-003',
    code: 'CN-MS-003',
    name: '配置中心',
    courseId: 'course-distributed-001',
    courseName: '分布式系统实战',
    description: '统一管理多环境配置并支持动态刷新。',
    difficulty: 3,
    prerequisiteIds: ['kp-ms-001'],
    questionCount: 2,
    createdAt: d('2026-06-03T09:00:00+08:00'),
    updatedAt: d('2026-06-16T09:00:00+08:00')
  },
  {
    _id: 'kp-trace-001',
    code: 'CN-TRACE-001',
    name: '分布式链路追踪',
    courseId: 'course-distributed-001',
    courseName: '分布式系统实战',
    description: '通过 traceId 将一次请求在多服务之间串起来。',
    difficulty: 4,
    prerequisiteIds: ['kp-ms-001'],
    questionCount: 4,
    createdAt: d('2026-06-04T09:00:00+08:00'),
    updatedAt: d('2026-06-16T09:00:00+08:00')
  },
  {
    _id: 'kp-redis-001',
    code: 'CN-REDIS-001',
    name: 'Redis 缓存设计',
    courseId: 'course-backend-001',
    courseName: '后端性能优化',
    description: '使用 Redis 处理热点数据、会话和读多写少场景。',
    difficulty: 3,
    prerequisiteIds: [],
    questionCount: 5,
    createdAt: d('2026-06-01T09:30:00+08:00'),
    updatedAt: d('2026-06-16T09:00:00+08:00')
  },
  {
    _id: 'kp-redis-002',
    code: 'CN-REDIS-002',
    name: '缓存穿透与击穿',
    courseId: 'course-backend-001',
    courseName: '后端性能优化',
    description: '理解缓存穿透、击穿、雪崩的差异与应对策略。',
    difficulty: 4,
    prerequisiteIds: ['kp-redis-001'],
    questionCount: 4,
    createdAt: d('2026-06-02T09:30:00+08:00'),
    updatedAt: d('2026-06-16T09:00:00+08:00')
  },
  {
    _id: 'kp-rmq-001',
    code: 'CN-RMQ-001',
    name: 'RabbitMQ 消息队列',
    courseId: 'course-backend-001',
    courseName: '后端性能优化',
    description: '了解消息队列的生产、消费、确认和重试机制。',
    difficulty: 3,
    prerequisiteIds: [],
    questionCount: 4,
    createdAt: d('2026-06-01T10:00:00+08:00'),
    updatedAt: d('2026-06-16T09:00:00+08:00')
  },
  {
    _id: 'kp-rmq-002',
    code: 'CN-RMQ-002',
    name: '死信队列',
    courseId: 'course-backend-001',
    courseName: '后端性能优化',
    description: '用死信队列处理消息过期、拒绝和超时场景。',
    difficulty: 4,
    prerequisiteIds: ['kp-rmq-001'],
    questionCount: 2,
    createdAt: d('2026-06-03T10:00:00+08:00'),
    updatedAt: d('2026-06-16T09:00:00+08:00')
  },
  {
    _id: 'kp-growth-001',
    code: 'CN-GROWTH-001',
    name: '学习成长规划',
    courseId: 'course-growth-001',
    courseName: '学习方法论',
    description: '帮助学生将学习、输出和复盘串成成长闭环。',
    difficulty: 2,
    prerequisiteIds: [],
    questionCount: 2,
    createdAt: d('2026-06-05T10:00:00+08:00'),
    updatedAt: d('2026-06-16T09:00:00+08:00')
  }
];

const questions = [
  {
    _id: 'q-cn-001',
    title: '在微服务项目里，Redis 和 RabbitMQ 应该怎么分工？',
    content: '最近在做一个课程项目，后端拆成多个服务之后，我想知道 Redis 和 RabbitMQ 应该分别放在什么场景里使用，怎样设计才更合理。',
    authorId: 'u-growth',
    authorName: '张晨',
    courseId: 'course-distributed-001',
    courseName: '分布式系统实战',
    tags: ['微服务', 'Redis', 'RabbitMQ', '架构设计'],
    knowledgePointIds: ['kp-ms-001', 'kp-redis-001', 'kp-rmq-001'],
    knowledgePoints: [
      { knowledgePointId: 'kp-ms-001', knowledgePointName: '微服务架构' },
      { knowledgePointId: 'kp-redis-001', knowledgePointName: 'Redis 缓存设计' },
      { knowledgePointId: 'kp-rmq-001', knowledgePointName: 'RabbitMQ 消息队列' }
    ],
    likedUserIds: ['u-lihua', 'u-wangqi', 'u-chenyu', 'u-helper-1'],
    likeCount: 4,
    evaluation: {
      recordId: 'eval-q-cn-001',
      model: 'deepseek-chat',
      extractedKnowledgePoints: ['微服务架构', 'Redis 缓存设计', 'RabbitMQ 消息队列'],
      difficultyLevel: 'INTERMEDIATE',
      rationale: '问题围绕微服务的缓存和消息解耦设计，适合作为综合型实践题。',
      evaluatedAt: d('2026-06-15T11:00:00+08:00')
    },
    answers: [
      {
        answerId: 'ans-cn-001-1',
        parentAnswerId: null,
        rootAnswerId: 'ans-cn-001-1',
        path: '/ans-cn-001-1',
        level: 1,
        replyToAnswerId: null,
        replyToAuthorId: null,
        replyToAuthorName: null,
        authorId: 'u-lihua',
        authorName: '李华',
        content: '我一般会把 Redis 用在热点查询和会话数据上，把 RabbitMQ 用在异步任务、削峰和服务解耦上。',
        deleted: false,
        likedUserIds: ['u-growth', 'u-chenyu'],
        likeCount: 2,
        accepted: true,
        evaluation: {
          recordId: 'eval-a-cn-001-1',
          model: 'deepseek-chat',
          scoreType: 'HUNDRED_POINT',
          score: 92,
          rationale: '回答结构清晰，能区分两种中间件的定位。',
          evaluatedAt: d('2026-06-15T11:10:00+08:00')
        },
        createdAt: d('2026-06-14T09:00:00+08:00'),
        updatedAt: d('2026-06-15T11:10:00+08:00')
      }
    ],
    comments: [
      {
        commentId: 'cmt-cn-001-1',
        targetType: 'QUESTION',
        targetId: 'q-cn-001',
        parentCommentId: null,
        rootCommentId: 'cmt-cn-001-1',
        path: '/cmt-cn-001-1',
        level: 1,
        authorId: 'u-wangqi',
        authorName: '王琦',
        content: '这个问题很适合结合课程设计来讲。',
        deleted: false,
        likedUserIds: ['u-growth'],
        likeCount: 1,
        createdAt: d('2026-06-15T09:20:00+08:00'),
        updatedAt: d('2026-06-15T09:20:00+08:00')
      }
    ],
    stats: {
      rootAnswerCount: 1,
      answerCount: 1,
      answerReplyCount: 0,
      commentCount: 1,
      totalSupportCount: 7,
      hotScore: 18,
      recommendationScore: 22
    },
    status: 'OPEN',
    createdAt: d('2026-06-13T09:00:00+08:00'),
    updatedAt: d('2026-06-15T11:10:00+08:00')
  },
  {
    _id: 'q-cn-002',
    title: 'Redis 缓存穿透、击穿、雪崩分别是什么？',
    content: '我想把 Redis 常见面试和实战问题整理一下，缓存穿透、击穿、雪崩这三个概念总是容易混淆。',
    authorId: 'u-lihua',
    authorName: '李华',
    courseId: 'course-backend-001',
    courseName: '后端性能优化',
    tags: ['Redis', '缓存', '性能优化'],
    knowledgePointIds: ['kp-redis-001', 'kp-redis-002'],
    knowledgePoints: [
      { knowledgePointId: 'kp-redis-001', knowledgePointName: 'Redis 缓存设计' },
      { knowledgePointId: 'kp-redis-002', knowledgePointName: '缓存穿透与击穿' }
    ],
    likedUserIds: ['u-growth', 'u-wangqi', 'u-chenyu', 'u-helper-2', 'u-helper-3'],
    likeCount: 5,
    evaluation: {
      recordId: 'eval-q-cn-002',
      model: 'deepseek-chat',
      extractedKnowledgePoints: ['Redis 缓存设计', '缓存穿透与击穿'],
      difficultyLevel: 'INTERMEDIATE',
      rationale: '问题聚焦于缓存策略边界，适合作为专题梳理题。',
      evaluatedAt: d('2026-06-15T12:00:00+08:00')
    },
    answers: [
      {
        answerId: 'ans-cn-002-1',
        parentAnswerId: null,
        rootAnswerId: 'ans-cn-002-1',
        path: '/ans-cn-002-1',
        level: 1,
        replyToAnswerId: null,
        replyToAuthorId: null,
        replyToAuthorName: null,
        authorId: 'u-growth',
        authorName: '张晨',
        content: '穿透是查不到的数据反复打到数据库，击穿是热点 key 失效瞬间大量请求打到数据库，雪崩是大量 key 同时失效。',
        deleted: false,
        likedUserIds: ['u-lihua', 'u-chenyu', 'u-helper-4'],
        likeCount: 3,
        accepted: true,
        evaluation: {
          recordId: 'eval-a-cn-002-1',
          model: 'deepseek-chat',
          scoreType: 'HUNDRED_POINT',
          score: 95,
          rationale: '回答准确区分了三种常见缓存问题。',
          evaluatedAt: d('2026-06-15T12:10:00+08:00')
        },
        createdAt: d('2026-06-12T08:40:00+08:00'),
        updatedAt: d('2026-06-15T12:10:00+08:00')
      },
      {
        answerId: 'ans-cn-002-2',
        parentAnswerId: null,
        rootAnswerId: 'ans-cn-002-2',
        path: '/ans-cn-002-2',
        level: 1,
        replyToAnswerId: null,
        replyToAuthorId: null,
        replyToAuthorName: null,
        authorId: 'u-wangqi',
        authorName: '王琦',
        content: '我会把这三者分别配合布隆过滤器、热点预热和随机过期时间来处理。',
        deleted: false,
        likedUserIds: ['u-growth'],
        likeCount: 1,
        accepted: false,
        createdAt: d('2026-06-13T15:20:00+08:00'),
        updatedAt: d('2026-06-13T15:20:00+08:00')
      }
    ],
    comments: [
      {
        commentId: 'cmt-cn-002-1',
        targetType: 'ANSWER',
        targetId: 'ans-cn-002-1',
        parentCommentId: null,
        rootCommentId: 'cmt-cn-002-1',
        path: '/cmt-cn-002-1',
        level: 1,
        authorId: 'u-helper-5',
        authorName: '助教小林',
        content: '建议把这三个概念再配一个业务例子。',
        deleted: false,
        likedUserIds: [],
        likeCount: 0,
        createdAt: d('2026-06-15T12:30:00+08:00'),
        updatedAt: d('2026-06-15T12:30:00+08:00')
      }
    ],
    stats: {
      rootAnswerCount: 2,
      answerCount: 2,
      answerReplyCount: 0,
      commentCount: 1,
      totalSupportCount: 9,
      hotScore: 24,
      recommendationScore: 28
    },
    status: 'OPEN',
    createdAt: d('2026-06-12T08:00:00+08:00'),
    updatedAt: d('2026-06-15T12:10:00+08:00')
  },
  {
    _id: 'q-cn-003',
    title: 'RabbitMQ 的死信队列适合解决什么问题？',
    content: '我想整理 RabbitMQ 的课堂笔记，死信队列、延迟队列和重试机制之间的关系一直不太清楚。',
    authorId: 'u-wangqi',
    authorName: '王琦',
    courseId: 'course-backend-001',
    courseName: '后端性能优化',
    tags: ['RabbitMQ', '消息队列', '重试'],
    knowledgePointIds: ['kp-rmq-001', 'kp-rmq-002'],
    knowledgePoints: [
      { knowledgePointId: 'kp-rmq-001', knowledgePointName: 'RabbitMQ 消息队列' },
      { knowledgePointId: 'kp-rmq-002', knowledgePointName: '死信队列' }
    ],
    likedUserIds: ['u-growth', 'u-lihua'],
    likeCount: 2,
    answers: [
      {
        answerId: 'ans-cn-003-1',
        parentAnswerId: null,
        rootAnswerId: 'ans-cn-003-1',
        path: '/ans-cn-003-1',
        level: 1,
        replyToAnswerId: null,
        replyToAuthorId: null,
        replyToAuthorName: null,
        authorId: 'u-growth',
        authorName: '张晨',
        content: '死信队列通常用来接住过期、拒绝或超过重试次数的消息，便于统一处理异常场景。',
        deleted: false,
        likedUserIds: ['u-wangqi'],
        likeCount: 1,
        accepted: true,
        createdAt: d('2026-06-14T11:40:00+08:00'),
        updatedAt: d('2026-06-14T11:40:00+08:00')
      }
    ],
    comments: [],
    stats: {
      rootAnswerCount: 1,
      answerCount: 1,
      answerReplyCount: 0,
      commentCount: 0,
      totalSupportCount: 3,
      hotScore: 11,
      recommendationScore: 17
    },
    status: 'OPEN',
    createdAt: d('2026-06-14T10:00:00+08:00'),
    updatedAt: d('2026-06-14T11:40:00+08:00')
  },
  {
    _id: 'q-cn-004',
    title: '分布式链路追踪为什么能帮助排查微服务问题？',
    content: '当一个请求经过多个服务时，链路追踪到底能帮我们定位哪些问题？我想把它和课程项目日志分析结合起来理解。',
    authorId: 'u-growth',
    authorName: '张晨',
    courseId: 'course-distributed-001',
    courseName: '分布式系统实战',
    tags: ['链路追踪', '微服务', '日志'],
    knowledgePointIds: ['kp-trace-001', 'kp-ms-001'],
    knowledgePoints: [
      { knowledgePointId: 'kp-trace-001', knowledgePointName: '分布式链路追踪' },
      { knowledgePointId: 'kp-ms-001', knowledgePointName: '微服务架构' }
    ],
    likedUserIds: ['u-lihua', 'u-wangqi', 'u-chenyu'],
    likeCount: 3,
    answers: [
      {
        answerId: 'ans-cn-004-1',
        parentAnswerId: null,
        rootAnswerId: 'ans-cn-004-1',
        path: '/ans-cn-004-1',
        level: 1,
        replyToAnswerId: null,
        replyToAuthorId: null,
        replyToAuthorName: null,
        authorId: 'u-lihua',
        authorName: '李华',
        content: '它能把一次请求的全链路串起来，帮助我们快速定位是哪个服务、哪次调用、哪个接口慢了。',
        deleted: false,
        likedUserIds: ['u-growth'],
        likeCount: 1,
        accepted: true,
        createdAt: d('2026-06-13T09:40:00+08:00'),
        updatedAt: d('2026-06-13T09:40:00+08:00')
      }
    ],
    comments: [
      {
        commentId: 'cmt-cn-004-1',
        targetType: 'QUESTION',
        targetId: 'q-cn-004',
        parentCommentId: null,
        rootCommentId: 'cmt-cn-004-1',
        path: '/cmt-cn-004-1',
        level: 1,
        authorId: 'u-helper-6',
        authorName: '助教小孙',
        content: '可以把 traceId 和日志模板一起展示。',
        deleted: false,
        likedUserIds: ['u-growth'],
        likeCount: 1,
        createdAt: d('2026-06-15T10:10:00+08:00'),
        updatedAt: d('2026-06-15T10:10:00+08:00')
      }
    ],
    stats: {
      rootAnswerCount: 1,
      answerCount: 1,
      answerReplyCount: 0,
      commentCount: 1,
      totalSupportCount: 6,
      hotScore: 16,
      recommendationScore: 20
    },
    status: 'OPEN',
    createdAt: d('2026-06-13T10:00:00+08:00'),
    updatedAt: d('2026-06-15T10:10:00+08:00')
  }
];

const growthAccounts = [
  {
    _id: 'u-growth',
    userId: 'u-growth',
    userName: '张晨',
    totalPoints: 168,
    level: 4,
    title: '学习领航者',
    weeklyPoints: 48,
    monthlyPoints: 120,
    acceptedAnswerCount: 3,
    likedAnswerCount: 13,
    commentCount: 6,
    questionCreatedCount: 4,
    answerCreatedCount: 8,
    activeDays: 18,
    updatedAt: d('2026-06-16T08:40:00+08:00')
  },
  {
    _id: 'u-lihua',
    userId: 'u-lihua',
    userName: '李华',
    totalPoints: 132,
    level: 4,
    title: '内容组织者',
    weeklyPoints: 35,
    monthlyPoints: 92,
    acceptedAnswerCount: 2,
    likedAnswerCount: 9,
    commentCount: 5,
    questionCreatedCount: 3,
    answerCreatedCount: 6,
    activeDays: 12,
    updatedAt: d('2026-06-16T08:20:00+08:00')
  },
  {
    _id: 'u-wangqi',
    userId: 'u-wangqi',
    userName: '王琦',
    totalPoints: 96,
    level: 3,
    title: '互动达人',
    weeklyPoints: 28,
    monthlyPoints: 65,
    acceptedAnswerCount: 1,
    likedAnswerCount: 6,
    commentCount: 7,
    questionCreatedCount: 2,
    answerCreatedCount: 4,
    activeDays: 9,
    updatedAt: d('2026-06-16T08:10:00+08:00')
  },
  {
    _id: 'u-chenyu',
    userId: 'u-chenyu',
    userName: '陈雨',
    totalPoints: 58,
    level: 2,
    title: '成长新秀',
    weeklyPoints: 16,
    monthlyPoints: 32,
    acceptedAnswerCount: 0,
    likedAnswerCount: 3,
    commentCount: 2,
    questionCreatedCount: 1,
    answerCreatedCount: 2,
    activeDays: 6,
    updatedAt: d('2026-06-16T08:00:00+08:00')
  }
];

const growthRecords = [
  {
    _id: 'gr-u-growth-001',
    userId: 'u-growth',
    eventType: 'QUESTION_CREATED',
    pointsDelta: 3,
    description: '围绕微服务架构、Redis 和 RabbitMQ 发起提问',
    sourceId: 'q-cn-001',
    sourceModule: 'question-app',
    questionId: 'q-cn-001',
    knowledgePointIds: ['kp-ms-001', 'kp-redis-001', 'kp-rmq-001'],
    knowledgePointNames: ['微服务架构', 'Redis 缓存设计', 'RabbitMQ 消息队列'],
    createdAt: d('2026-06-13T09:00:00+08:00')
  },
  {
    _id: 'gr-u-growth-002',
    userId: 'u-growth',
    eventType: 'ANSWER_CREATED',
    pointsDelta: 5,
    description: '围绕 Redis 缓存穿透问题发表回答',
    sourceId: 'ans-cn-002-1',
    sourceModule: 'question-app',
    questionId: 'q-cn-002',
    knowledgePointIds: ['kp-redis-001', 'kp-redis-002'],
    knowledgePointNames: ['Redis 缓存设计', '缓存穿透与击穿'],
    createdAt: d('2026-06-13T12:20:00+08:00')
  },
  {
    _id: 'gr-u-growth-003',
    userId: 'u-growth',
    eventType: 'ANSWER_LIKED',
    pointsDelta: 2,
    description: 'Redis 回答获得认可',
    sourceId: 'ans-cn-002-1',
    sourceModule: 'question-app',
    questionId: 'q-cn-002',
    knowledgePointIds: ['kp-redis-001', 'kp-redis-002'],
    knowledgePointNames: ['Redis 缓存设计', '缓存穿透与击穿'],
    createdAt: d('2026-06-14T09:30:00+08:00')
  },
  {
    _id: 'gr-u-growth-004',
    userId: 'u-growth',
    eventType: 'COMMENT_CREATED',
    pointsDelta: 1,
    description: '围绕 RabbitMQ 死信队列发表讨论',
    sourceId: 'cmt-cn-003-1',
    sourceModule: 'question-app',
    questionId: 'q-cn-003',
    knowledgePointIds: ['kp-rmq-001', 'kp-rmq-002'],
    knowledgePointNames: ['RabbitMQ 消息队列', '死信队列'],
    createdAt: d('2026-06-14T11:50:00+08:00')
  },
  {
    _id: 'gr-u-growth-005',
    userId: 'u-growth',
    eventType: 'QUESTION_CREATED',
    pointsDelta: 3,
    description: '围绕分布式链路追踪发起提问',
    sourceId: 'q-cn-004',
    sourceModule: 'question-app',
    questionId: 'q-cn-004',
    knowledgePointIds: ['kp-trace-001', 'kp-ms-001'],
    knowledgePointNames: ['分布式链路追踪', '微服务架构'],
    createdAt: d('2026-06-15T10:00:00+08:00')
  },
  {
    _id: 'gr-u-growth-006',
    userId: 'u-growth',
    eventType: 'ANSWER_CREATED',
    pointsDelta: 5,
    description: '围绕缓存穿透与击穿发表回答',
    sourceId: 'ans-cn-002-2',
    sourceModule: 'question-app',
    questionId: 'q-cn-002',
    knowledgePointIds: ['kp-redis-001', 'kp-redis-002'],
    knowledgePointNames: ['Redis 缓存设计', '缓存穿透与击穿'],
    createdAt: d('2026-06-15T11:30:00+08:00')
  },
  {
    _id: 'gr-u-growth-007',
    userId: 'u-growth',
    eventType: 'ANSWER_LIKED',
    pointsDelta: 2,
    description: '链路追踪回答获得认可',
    sourceId: 'ans-cn-004-1',
    sourceModule: 'question-app',
    questionId: 'q-cn-004',
    knowledgePointIds: ['kp-trace-001', 'kp-ms-001'],
    knowledgePointNames: ['分布式链路追踪', '微服务架构'],
    createdAt: d('2026-06-15T12:00:00+08:00')
  },
  {
    _id: 'gr-u-growth-008',
    userId: 'u-growth',
    eventType: 'COMMENT_CREATED',
    pointsDelta: 1,
    description: '围绕微服务架构发表评论',
    sourceId: 'cmt-cn-001-1',
    sourceModule: 'question-app',
    questionId: 'q-cn-001',
    knowledgePointIds: ['kp-ms-001', 'kp-redis-001', 'kp-rmq-001'],
    knowledgePointNames: ['微服务架构', 'Redis 缓存设计', 'RabbitMQ 消息队列'],
    createdAt: d('2026-06-15T12:30:00+08:00')
  }
];

const aiGrowthReports = [
  {
    _id: 'agr-u-growth-001',
    userId: 'u-growth',
    reportType: 'PERSONAL',
    summary: '张晨近两周围绕微服务、Redis 和消息队列的讨论最活跃，学习方向清晰。',
    advantageAnalysis: '能够围绕课程项目提出结构化问题，并对中间件分工有较强的理解意愿。',
    improvementAdvice: '建议继续沿着微服务架构、缓存策略和链路追踪深入补齐系统设计能力。',
    modelName: 'mock-growth-model',
    createdAt: d('2026-06-15T12:40:00+08:00')
  }
];

const topicTreeNodes = [
  {
    _id: 'ttn-ms-001',
    parentKnowledgePointId: 'kp-ms-001',
    parentKnowledgePointName: '微服务架构',
    knowledgePointId: 'kp-ms-002',
    knowledgePointName: '服务注册与发现',
    depth: 1,
    sortOrder: 1,
    generatedBy: 'seed',
    aiReason: '微服务入门时最先需要掌握的基础能力。',
    createdAt: d('2026-06-15T09:00:00+08:00')
  },
  {
    _id: 'ttn-ms-002',
    parentKnowledgePointId: 'kp-ms-001',
    parentKnowledgePointName: '微服务架构',
    knowledgePointId: 'kp-ms-003',
    knowledgePointName: '配置中心',
    depth: 1,
    sortOrder: 2,
    generatedBy: 'seed',
    aiReason: '分布式系统下动态配置管理的重要组成。',
    createdAt: d('2026-06-15T09:05:00+08:00')
  },
  {
    _id: 'ttn-ms-003',
    parentKnowledgePointId: 'kp-ms-001',
    parentKnowledgePointName: '微服务架构',
    knowledgePointId: 'kp-trace-001',
    knowledgePointName: '分布式链路追踪',
    depth: 1,
    sortOrder: 3,
    generatedBy: 'seed',
    aiReason: '微服务环境中排查性能和调用问题的关键能力。',
    createdAt: d('2026-06-15T09:10:00+08:00')
  },
  {
    _id: 'ttn-redis-001',
    parentKnowledgePointId: 'kp-redis-001',
    parentKnowledgePointName: 'Redis 缓存设计',
    knowledgePointId: 'kp-redis-002',
    knowledgePointName: '缓存穿透与击穿',
    depth: 1,
    sortOrder: 1,
    generatedBy: 'seed',
    aiReason: '缓存设计的高频实战问题。',
    createdAt: d('2026-06-15T09:15:00+08:00')
  },
  {
    _id: 'ttn-rmq-001',
    parentKnowledgePointId: 'kp-rmq-001',
    parentKnowledgePointName: 'RabbitMQ 消息队列',
    knowledgePointId: 'kp-rmq-002',
    knowledgePointName: '死信队列',
    depth: 1,
    sortOrder: 1,
    generatedBy: 'seed',
    aiReason: '用于处理消息失败和重试场景。',
    createdAt: d('2026-06-15T09:20:00+08:00')
  }
];

deleteByUser('growth_records', 'u-growth');
deleteByUser('growth_accounts', 'u-growth');
deleteByUser('ai_growth_reports', 'u-growth');
deleteByParentIds('topic_tree_nodes', ['kp-ms-001', 'kp-redis-001', 'kp-rmq-001']);

db.getCollection('knowledge_points').dropIndexes();
upsertMany('knowledge_points', knowledgePoints);
upsertMany('questions', questions);
upsertMany('growth_accounts', growthAccounts);
upsertMany('growth_records', growthRecords);
upsertMany('ai_growth_reports', aiGrowthReports);
upsertMany('topic_tree_nodes', topicTreeNodes);

printjson({
  knowledgePoints: knowledgePoints.length,
  questions: questions.length,
  growthAccounts: growthAccounts.length,
  growthRecords: growthRecords.length,
  aiGrowthReports: aiGrowthReports.length,
  topicTreeNodes: topicTreeNodes.length
});
