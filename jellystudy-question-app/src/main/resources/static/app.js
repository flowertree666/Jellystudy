const state = {
  questions: [],
  questionCount: 0,
  hottestQuestions: [],
  topAnswers: [],
  recommendations: [],
  knowledgePoints: [],
  knowledgePointQuestions: [],
  selectedQuestion: null,
  growthUserId: "u-growth",
  growthSummary: null,
  growthTasks: [],
  growthBadges: [],
  growthLeaderboard: [],
  growthRecommendations: [],
  growthSelectedRecommendation: null,
  growthTopicChildren: [],
  growthRelatedQuestions: [],
  growthTreeModalOpen: false,
  growthMuseumMode: "overview",
  topicRoots: [],
  topicChildren: [],
  selectedTopicRoot: null,
  oppositionQuestionId: null,
  oppositionAnalysis: null,
  oppositionSummary: null
};

const $ = (id) => document.getElementById(id);

const TEXT = {
  none: "\u6682\u65e0",
  unknown: "\u672a\u77e5",
  noQuestions: "\u6682\u65e0\u95ee\u9898\u6570\u636e\u3002",
  noTopAnswers: "\u6682\u65e0\u9ad8\u8d5e\u56de\u7b54\u3002",
  noRelatedQuestions: "\u6682\u65e0\u76f8\u5173\u95ee\u9898\u3002",
  noAnswers: "\u6682\u65e0\u56de\u7b54\u3002",
  noComments: "\u6682\u65e0\u8bc4\u8bba\u3002",
  noData: "\u6682\u65e0\u6570\u636e",
  noGrowthReport: "\u8bf7\u5148\u52a0\u8f7d\u6210\u957f\u7528\u6237\u3002",
  noGrowthFocus: "\u6682\u65e0\u805a\u7126\u5efa\u8bae\u3002",
  noGrowthRecords: "\u6682\u65e0\u6210\u957f\u8bb0\u5f55\u3002",
  noGrowthTasks: "\u6682\u65e0\u6210\u957f\u4efb\u52a1\u3002",
  noGrowthBadges: "\u6682\u65e0\u5fae\u7ae0\u6570\u636e\u3002",
  noGrowthLeaderboard: "\u6682\u65e0\u6392\u884c\u699c\u6570\u636e\u3002",
  noRecommendKp: "\u6682\u65e0\u63a8\u8350\u77e5\u8bc6\u70b9\u3002",
  noRecommendPreview: "\u70b9\u51fb\u63a8\u8350\u77e5\u8bc6\u70b9\u540e\uff0c\u8fd9\u91cc\u4f1a\u663e\u793a\u5b83\u7684\u6811\u9884\u89c8\u3002",
  noTopicChildren: "\u8be5\u77e5\u8bc6\u70b9\u6682\u65e0\u5b50\u8282\u70b9\u3002",
  noTopicRoots: "\u6682\u65e0\u77e5\u8bc6\u70b9\u6570\u636e\u3002",
  noOppositionSummary: "\u6682\u65e0\u5bf9\u7acb\u6458\u8981\u3002",
  chooseQuestion: "\u8bf7\u5148\u9009\u62e9\u95ee\u9898\u3002",
  chooseParent: "\u8bf7\u5148\u9009\u62e9\u7236\u77e5\u8bc6\u70b9\u3002",
  chooseOppQuestion: "\u8bf7\u5148\u9009\u62e9\u4e00\u4e2a\u95ee\u9898\u3002",
  chooseKnowledgePoint: "\u8bf7\u81f3\u5c11\u8f93\u5165\u4e00\u4e2a\u77e5\u8bc6\u70b9\u3002",
  chooseGrowthKp: "\u8bf7\u5148\u9009\u62e9\u4e00\u4e2a\u63a8\u8350\u77e5\u8bc6\u70b9\u3002",
  refreshDone: "\u9996\u9875\u6570\u636e\u5df2\u5237\u65b0\u3002",
  publishedQuestion: "\u95ee\u9898\u53d1\u5e03\u6210\u529f\u3002",
  publishedAnswer: "\u56de\u7b54\u53d1\u5e03\u6210\u529f\u3002",
  publishedComment: "\u8bc4\u8bba\u53d1\u5e03\u6210\u529f\u3002",
  likedQuestion: "\u95ee\u9898\u70b9\u8d5e\u6210\u529f\u3002",
  likedAnswer: "\u56de\u7b54\u70b9\u8d5e\u6210\u529f\u3002",
  aiAnswerDone: "AI \u56de\u7b54\u5df2\u751f\u6210\u3002",
  aiEvalDone: "\u95ee\u9898 AI \u8bc4\u6d4b\u5df2\u5237\u65b0\u3002",
  growthReportDone: "AI \u6210\u957f\u62a5\u544a\u5df2\u5237\u65b0\u3002",
  generatedChildren: "\u5b50\u77e5\u8bc6\u70b9\u5df2\u751f\u6210\u3002",
  oppositionDone: "\u5bf9\u7acb\u5206\u6790\u5b8c\u6210\u3002",
  open: "\u5f00\u653e\u4e2d",
  closed: "\u5df2\u5173\u95ed",
  archived: "\u5df2\u5f52\u6863",
  deleted: "\u5df2\u5220\u9664",
  answerCount: "\u4e2a\u56de\u7b54",
  commentCount: "\u6761\u8bc4\u8bba",
  supportCount: "\u6b21\u652f\u6301",
  hotScore: "\u70ed\u5ea6",
  daily: "\u6bcf\u65e5",
  weekly: "\u6bcf\u5468",
  completed: "\u5df2\u5b8c\u6210",
  inProgress: "\u8fdb\u884c\u4e2d",
  eventQuestion: "\u53d1\u8d77\u63d0\u95ee",
  eventAnswer: "\u53d1\u5e03\u56de\u7b54",
  eventLiked: "\u56de\u7b54\u83b7\u8d5e",
  eventComment: "\u53d1\u8868\u8bc4\u8bba",
  difficultyEasy: "\u7b80\u5355",
  difficultyMedium: "\u4e2d\u7b49",
  difficultyHard: "\u56f0\u96be",
  badgeQuestionStarter: "\u63d0\u95ee\u542f\u822a\u8005",
  badgeHelpfulAnswerer: "\u7b54\u7591\u80fd\u624b",
  badgeQualityContributor: "\u4f18\u8d28\u5171\u5efa\u8005",
  badgeRisingStar: "\u6210\u957f\u65b0\u661f",
  titleNewContributor: "\u65b0\u624b\u8d21\u732e\u8005",
  titleCommunityStar: "\u793e\u533a\u4e4b\u661f",
  titleLearningGuide: "\u5b66\u4e60\u9886\u822a\u8005",
  titleQualityAnswerer: "\u4f18\u8d28\u7b54\u4e3b",
  titleActiveHelper: "\u6d3b\u8dc3\u4e92\u52a9\u8005",
  askCount: "\u63d0\u95ee",
  answerMade: "\u56de\u7b54",
  liked: "\u83b7\u8d5e",
  commented: "\u8bc4\u8bba",
  currentRecommend: "\u5f53\u524d\u63a8\u8350",
  currentParent: "\u5f53\u524d\u7236\u77e5\u8bc6\u70b9",
  course: "\u8bfe\u7a0b",
  reason: "\u63a8\u8350\u539f\u56e0",
  taskAnswerToday: "\u4eca\u65e5\u56de\u7b54 2 \u4e2a\u95ee\u9898",
  taskLikeWeek: "\u672c\u5468\u83b7\u5f97 5 \u4e2a\u70b9\u8d5e",
  descCreate1Question: "\u53d1\u5e03 1 \u4e2a\u95ee\u9898",
  descAnswer5Questions: "\u56de\u7b54 5 \u4e2a\u95ee\u9898",
  descReceive10Likes: "\u83b7\u5f97 10 \u4e2a\u70b9\u8d5e",
  descReach20Points: "\u7d2f\u8ba1\u83b7\u5f97 20 \u70b9\u6210\u957f\u503c"
};

const TITLE_MAP = {
  "New Contributor": TEXT.titleNewContributor,
  "Community Star": TEXT.titleCommunityStar,
  "Learning Guide": TEXT.titleLearningGuide,
  "Quality Answerer": TEXT.titleQualityAnswerer,
  "Active Helper": TEXT.titleActiveHelper
};

const TASK_NAME_MAP = {
  "Answer 2 questions today": TEXT.taskAnswerToday,
  "Receive 5 likes this week": TEXT.taskLikeWeek
};

const BADGE_NAME_MAP = {
  "Question Starter": TEXT.badgeQuestionStarter,
  "Helpful Answerer": TEXT.badgeHelpfulAnswerer,
  "Quality Contributor": TEXT.badgeQualityContributor,
  "Rising Star": TEXT.badgeRisingStar
};

const BADGE_DESC_MAP = {
  "Create 1 question": TEXT.descCreate1Question,
  "Answer 5 questions": TEXT.descAnswer5Questions,
  "Receive 10 likes": TEXT.descReceive10Likes,
  "Reach 20 growth points": TEXT.descReach20Points
};

const EVENT_MAP = {
  QUESTION_CREATED: TEXT.eventQuestion,
  ANSWER_CREATED: TEXT.eventAnswer,
  ANSWER_LIKED: TEXT.eventLiked,
  COMMENT_CREATED: TEXT.eventComment
};

const api = {
  async request(path, options = {}) {
    const response = await fetch(path, options);
    if (!response.ok) {
      const text = await response.text();
      throw new Error(text || `请求失败: ${response.status}`);
    }
    if (response.status === 204) return null;
    const text = await response.text();
    return text ? JSON.parse(text) : null;
  },
  get(path) { return this.request(path); },
  post(path, body) {
    return this.request(path, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: body === undefined ? undefined : JSON.stringify(body)
    });
  }
};

function escapeHtml(value) {
  return String(value ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#39;");
}

function safeArray(value) {
  return Array.isArray(value) ? value : [];
}

function parseList(value) {
  return String(value || "")
    .split(/[,，;；\n\r]+/)
    .map((item) => item.trim())
    .filter(Boolean);
}

function showToast(message) {
  const toast = $("toast");
  toast.textContent = message;
  toast.classList.add("show");
  clearTimeout(showToast.timer);
  showToast.timer = setTimeout(() => toast.classList.remove("show"), 2600);
}

function formatTime(value) {
  if (!value) return TEXT.none;
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return String(value);
  return date.toLocaleString("zh-CN", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit"
  });
}

function formatStatus(status) {
  switch (status) {
    case "OPEN": return TEXT.open;
    case "CLOSED": return TEXT.closed;
    case "ARCHIVED": return TEXT.archived;
    case "DELETED": return TEXT.deleted;
    default: return status || TEXT.unknown;
  }
}

function formatTaskType(value) {
  return value === "WEEKLY" ? TEXT.weekly : TEXT.daily;
}

function formatTaskStatus(value) {
  return value === "COMPLETED" ? TEXT.completed : TEXT.inProgress;
}

function formatEvent(value) {
  return EVENT_MAP[value] || value || TEXT.unknown;
}

function formatDifficulty(value) {
  switch (value) {
    case "EASY": return TEXT.difficultyEasy;
    case "MEDIUM": return TEXT.difficultyMedium;
    case "HARD": return TEXT.difficultyHard;
    default: return value || TEXT.none;
  }
}

function formatTitle(value) {
  return TITLE_MAP[value] || value || TEXT.titleNewContributor;
}

function formatTaskName(value) {
  return TASK_NAME_MAP[value] || value || TEXT.none;
}

function formatBadgeName(value) {
  return BADGE_NAME_MAP[value] || value || TEXT.none;
}

function formatBadgeDescription(value) {
  return BADGE_DESC_MAP[value] || value || TEXT.none;
}

function answerStance(content) {
  if (!content) return "";
  if (content.startsWith("[SUPPORT]") || content.startsWith("[正方]")) return "正方";
  if (content.startsWith("[OPPOSE]") || content.startsWith("[反方]")) return "反方";
  return "";
}

function setActiveView(activeId, activeTabId) {
  ["home-view", "growth-view", "topic-tree-view", "opposition-view", "detail-view"].forEach((id) => {
    $(id).classList.toggle("active-view", id === activeId);
  });
  ["home-tab", "growth-tab", "topic-tree-tab", "opposition-tab"].forEach((id) => {
    $(id).classList.toggle("active", id === activeTabId);
  });
}

function renderHomeView() { setActiveView("home-view", "home-tab"); }
function triggerGrowthEntrance() {
  const growthView = $("growth-view");
  growthView.classList.remove("growth-entering");
  void growthView.offsetWidth;
  growthView.classList.add("growth-entering");
  clearTimeout(triggerGrowthEntrance.timer);
  triggerGrowthEntrance.timer = setTimeout(() => {
    growthView.classList.remove("growth-entering");
  }, 1000);
}
const GROWTH_NAV_TARGETS = {
  overview: "growth-overview-panel",
  record: "growth-record-panel",
  knowledge: "growth-knowledge-panel",
  badges: "growth-badge-panel",
  tasks: "growth-task-panel"
};
function updateGrowthMuseumNav(mode) {
  document.querySelectorAll(".growth-museum-link[data-growth-mode]").forEach((button) => {
    button.classList.toggle("is-active", button.dataset.growthMode === mode);
  });
}
function spotlightGrowthPanel(element, className) {
  if (!element) return;
  element.classList.remove(className);
  void element.offsetWidth;
  element.classList.add(className);
  clearTimeout(spotlightGrowthPanel.timerMap?.get(element));
  if (!spotlightGrowthPanel.timerMap) spotlightGrowthPanel.timerMap = new Map();
  const timer = setTimeout(() => {
    element.classList.remove(className);
    spotlightGrowthPanel.timerMap.delete(element);
  }, 1000);
  spotlightGrowthPanel.timerMap.set(element, timer);
}
function setGrowthMuseumMode(mode, options = {}) {
  const resolvedMode = GROWTH_NAV_TARGETS[mode] ? mode : "overview";
  state.growthMuseumMode = resolvedMode;
  updateGrowthMuseumNav(resolvedMode);

  const mainShell = document.querySelector(".growth-museum-main");
  const targetId = GROWTH_NAV_TARGETS[resolvedMode];
  const target = targetId ? $(targetId) : null;

  if (resolvedMode === "overview") {
    if (!options.skipScroll && mainShell) {
      mainShell.scrollIntoView({ behavior: "smooth", block: "start" });
    }
    if (!options.skipAnimation && mainShell) {
      spotlightGrowthPanel(mainShell, "growth-overview-spotlight");
    }
    return;
  }

  if (target && !options.skipScroll) {
    target.scrollIntoView({ behavior: "smooth", block: "start" });
  }
  if (target && !options.skipAnimation) {
    spotlightGrowthPanel(target, "growth-panel-spotlight");
  }
}
function renderGrowthView() {
  setActiveView("growth-view", "growth-tab");
  triggerGrowthEntrance();
  setGrowthMuseumMode("overview", { skipScroll: true, skipAnimation: false });
}
function renderTopicTreeView() { setActiveView("topic-tree-view", "topic-tree-tab"); }
function renderOppositionView() { setActiveView("opposition-view", "opposition-tab"); }
function renderDetailView() { setActiveView("detail-view", null); }

function renderKnowledgePoints(items) {
  const list = safeArray(items);
  if (!list.length) return "";
  return `<div class="knowledge-row">${list.map((item) => `<span class="knowledge-pill">${escapeHtml(item.knowledgePointName || item.name || "")}</span>`).join("")}</div>`;
}

function renderTags(tags) {
  const list = safeArray(tags);
  if (!list.length) return "";
  return `<div class="tag-row">${list.map((tag) => `<span class="tag-pill">#${escapeHtml(tag)}</span>`).join("")}</div>`;
}

function questionMeta(question) {
  const stats = question.stats || {};
  return `
    <div class="meta-row">
      <span class="meta-pill">${formatStatus(question.status)}</span>
      <span class="meta-pill">${stats.answerCount ?? 0} ${TEXT.answerCount}</span>
      <span class="meta-pill">${stats.commentCount ?? 0} ${TEXT.commentCount}</span>
      <span class="meta-pill">${stats.totalSupportCount ?? 0} ${TEXT.supportCount}</span>
      <span class="meta-pill">${TEXT.hotScore} ${stats.hotScore ?? 0}</span>
    </div>
  `;
}

function renderMiniQuestions(containerId, questions, emptyText, dataAttr = "data-mini-question-id") {
  const container = $(containerId);
  if (!questions.length) {
    container.innerHTML = `<div class="empty-state compact-empty">${emptyText}</div>`;
    return;
  }
  container.innerHTML = questions.map((question) => `
    <button class="mini-question" type="button" ${dataAttr}="${escapeHtml(question.id)}">
      <strong>${escapeHtml(question.title)}</strong>
      <span>${question.stats?.answerCount ?? 0} ${TEXT.answerCount} / ${TEXT.hotScore} ${question.stats?.hotScore ?? 0}</span>
    </button>
  `).join("");
}

function renderHotQuestions() {
  const container = $("hot-question-list");
  if (!state.hottestQuestions.length) {
    container.innerHTML = `<strong>${TEXT.noData}</strong>`;
    return;
  }
  container.innerHTML = state.hottestQuestions.map((question, index) => `
    <button class="hot-question-item" type="button" data-hot-question-id="${escapeHtml(question.id)}">
      <span class="hot-rank">${index + 1}</span>
      <span class="hot-question-name">${escapeHtml(question.title)}</span>
      <span class="hot-score">${TEXT.hotScore} ${question.stats?.hotScore ?? 0}</span>
    </button>
  `).join("");
}

function renderQuestionFeed() {
  $("feed-count").textContent = `${state.questions.length} 个问题`;
  if (!state.questions.length) {
    $("question-feed").innerHTML = `<div class="empty-state">${TEXT.noQuestions}</div>`;
    return;
  }
  $("question-feed").innerHTML = state.questions.map((question) => `
    <article class="question-item" data-question-id="${escapeHtml(question.id)}">
      <h3 class="question-title">${escapeHtml(question.title)}</h3>
      <p class="question-content">${escapeHtml(question.content)}</p>
      ${renderKnowledgePoints(question.knowledgePoints)}
      ${renderTags(question.tags)}
      ${questionMeta(question)}
    </article>
  `).join("");
}

function renderTopAnswers() {
  const container = $("top-answer-list");
  if (!state.topAnswers.length) {
    container.innerHTML = `<div class="empty-state compact-empty">${TEXT.noTopAnswers}</div>`;
    $("top-answer-title").textContent = TEXT.none;
    return;
  }
  $("top-answer-title").textContent = state.topAnswers[0].questionTitle || TEXT.none;
  container.innerHTML = state.topAnswers.map((answer) => `
    <button class="mini-answer" type="button" data-top-answer-question-id="${escapeHtml(answer.questionId)}">
      <strong>${escapeHtml(answer.questionTitle)}</strong>
      <p>${escapeHtml(answer.content)}</p>
      <span class="meta-pill">${answer.likeCount ?? 0} 个赞</span>
    </button>
  `).join("");
}

function renderKnowledgePointOptions() {
  const select = $("knowledge-point-filter");
  const options = state.knowledgePoints.map((item) => `<option value="${escapeHtml(item.id)}">${escapeHtml(item.name)}</option>`).join("");
  select.innerHTML = `<option value="">请选择知识点</option>${options}`;
}

function renderKnowledgePointQuestions() {
  renderMiniQuestions("knowledge-point-question-list", state.knowledgePointQuestions, TEXT.noRelatedQuestions);
}

function renderQuestionEvaluation(question) {
  if (!question?.evaluation) return "";
  return `
    <section class="ai-evaluation-card">
      <div class="ai-evaluation-head">
        <strong>AI 问题评测</strong>
        <span>${formatTime(question.evaluation.evaluatedAt)}</span>
      </div>
      <div class="ai-evaluation-grid">
        <div class="ai-metric"><span>难度</span><strong>${escapeHtml(formatDifficulty(question.evaluation.difficultyLevel))}</strong></div>
        <div class="ai-metric"><span>模型</span><strong>${escapeHtml(question.evaluation.model || TEXT.none)}</strong></div>
      </div>
      <p class="ai-note">${escapeHtml(question.evaluation.rationale || "")}</p>
    </section>
  `;
}

function renderAnswerEvaluation(answer) {
  if (!answer?.evaluation || answer.evaluation.score == null) return "";
  return `
    <section class="ai-answer-card">
      <div class="ai-evaluation-head">
        <strong>AI 回答评分</strong>
        <span>${formatTime(answer.evaluation.evaluatedAt)}</span>
      </div>
      <div class="ai-evaluation-grid">
        <div class="ai-metric"><span>得分</span><strong>${answer.evaluation.score}</strong></div>
        <div class="ai-metric"><span>模型</span><strong>${escapeHtml(answer.evaluation.model || TEXT.none)}</strong></div>
      </div>
      <p class="ai-note">${escapeHtml(answer.evaluation.rationale || "")}</p>
    </section>
  `;
}

function renderQuestionDetail(question) {
  const stats = question.stats || {};
  const stance = answerStance(question.content);
  $("question-detail").innerHTML = `
    <h2 class="detail-title">${escapeHtml(question.title)}</h2>
    <p class="detail-content">${escapeHtml(question.content)}</p>
    ${stance ? `<div class="tag-row"><span class="tag-pill">${stance}</span></div>` : ""}
    ${renderKnowledgePoints(question.knowledgePoints)}
    ${renderTags(question.tags)}
    ${questionMeta(question)}
    ${renderQuestionEvaluation(question)}
    <div class="detail-stat-row">
      <div class="detail-stat"><span>回答数</span><strong>${stats.answerCount ?? 0}</strong></div>
      <div class="detail-stat"><span>评论数</span><strong>${stats.commentCount ?? 0}</strong></div>
      <div class="detail-stat"><span>支持数</span><strong>${stats.totalSupportCount ?? 0}</strong></div>
      <div class="detail-stat"><span>热度值</span><strong>${stats.hotScore ?? 0}</strong></div>
    </div>
    <div class="question-actions">
      <button class="action-btn" type="button" data-question-like="${escapeHtml(question.id)}">点赞问题</button>
      <button class="action-btn ai-action-btn" type="button" data-question-ai-answer="${escapeHtml(question.id)}">生成 AI 回答</button>
      <button class="action-btn light-btn" type="button" data-question-ai-eval="${escapeHtml(question.id)}">重新 AI 评测</button>
    </div>
  `;
}

function renderCommentBlock(questionId, targetType, targetId, comments) {
  return `
    <section class="comments-block">
      <div class="comments-title">
        <strong>评论</strong>
        <span>${comments.length} 条</span>
      </div>
      <div class="comment-list">
        ${comments.length ? comments.map((comment) => `
          <article class="comment-item">
            <div class="comment-head">
              <strong class="comment-author">${escapeHtml(comment.authorName)}</strong>
              <span class="comment-level">${formatTime(comment.createdAt)}</span>
            </div>
            <p class="comment-content">${escapeHtml(comment.content)}</p>
          </article>
        `).join("") : `<div class="comment-empty">${TEXT.noComments}</div>`}
      </div>
      <form class="comment-form" data-question-id="${escapeHtml(questionId)}" data-target-type="${escapeHtml(targetType)}" data-target-id="${escapeHtml(targetId)}">
        <div class="comment-author-row">
          <input name="authorId" type="text" value="u-web-comment" placeholder="评论人 ID" required>
          <input name="authorName" type="text" value="网页评论用户" placeholder="评论人姓名" required>
        </div>
        <textarea name="content" rows="3" placeholder="请输入评论内容" required></textarea>
        <button class="primary-btn" type="submit">发布评论</button>
      </form>
    </section>
  `;
}

function renderAnswerList(question) {
  const answers = safeArray(question?.answers);
  $("answer-count").textContent = `${answers.length} 个回答`;
  if (!answers.length) {
    $("answer-list").innerHTML = `<div class="empty-state">${TEXT.noAnswers}</div>`;
    return;
  }
  const comments = safeArray(question.comments);
  const commentsByTarget = new Map();
  for (const comment of comments) {
    const key = `${comment.targetType}:${comment.targetId}`;
    if (!commentsByTarget.has(key)) commentsByTarget.set(key, []);
    commentsByTarget.get(key).push(comment);
  }
  $("answer-list").innerHTML = answers.map((answer) => {
    const stance = answerStance(answer.content);
    const answerComments = commentsByTarget.get(`ANSWER:${answer.answerId}`) || [];
    return `
      <article class="answer-item">
        <div class="answer-head">
          <div><strong class="answer-author">${escapeHtml(answer.authorName)}</strong><span class="reply-note">${formatTime(answer.createdAt)}</span></div>
          <div class="question-actions">${stance ? `<span class="tag-pill">${stance}</span>` : ""}<span class="meta-pill">${answer.likeCount ?? 0} 个赞</span></div>
        </div>
        <p class="answer-content">${escapeHtml(answer.content)}</p>
        ${renderAnswerEvaluation(answer)}
        <div class="answer-actions"><button class="action-btn" type="button" data-answer-like="${escapeHtml(answer.answerId)}">点赞回答</button></div>
        ${renderCommentBlock(question.id, "ANSWER", answer.answerId, answerComments)}
      </article>
    `;
  }).join("");
}

function badgeThemeClass(badge) {
  switch (badge?.badgeCode) {
    case "question-starter": return "badge-theme-starter";
    case "active-answerer": return "badge-theme-answerer";
    case "liked-helper": return "badge-theme-helper";
    case "community-rookie": return "badge-theme-rookie";
    default: return "badge-theme-default";
  }
}

function badgeArt(badge) {
  switch (badge?.badgeCode) {
    case "question-starter":
      return `<svg viewBox="0 0 120 120" aria-hidden="true"><defs><linearGradient id="g1" x1="0" x2="1" y1="0" y2="1"><stop offset="0%" stop-color="#1d4ed8" /><stop offset="100%" stop-color="#38bdf8" /></linearGradient></defs><rect x="18" y="24" width="84" height="58" rx="24" fill="url(#g1)"/><path d="M42 47h36M42 60h24" stroke="#fff" stroke-width="8" stroke-linecap="round"/><path d="M52 82l-2 18 16-11 14 8-1-15" fill="#fef3c7"/><circle cx="86" cy="38" r="9" fill="#facc15"/></svg>`;
    case "active-answerer":
      return `<svg viewBox="0 0 120 120" aria-hidden="true"><defs><linearGradient id="g2" x1="0" x2="1" y1="0" y2="1"><stop offset="0%" stop-color="#0f766e" /><stop offset="100%" stop-color="#34d399" /></linearGradient></defs><path d="M28 78h64a18 18 0 0 0 0-36H70l-16-16-16 16h-10a18 18 0 0 0 0 36Z" fill="url(#g2)"/><path d="M48 56h24M48 66h16" stroke="#ecfeff" stroke-width="8" stroke-linecap="round"/><path d="M66 78l-4 16-10-14" fill="#99f6e4"/></svg>`;
    case "liked-helper":
      return `<svg viewBox="0 0 120 120" aria-hidden="true"><defs><linearGradient id="g3" x1="0" x2="1" y1="0" y2="1"><stop offset="0%" stop-color="#c026d3" /><stop offset="100%" stop-color="#fb7185" /></linearGradient></defs><path d="M60 95 28 65a20 20 0 0 1 0-29 19 19 0 0 1 28 2l4 5 4-5a19 19 0 0 1 28-2 20 20 0 0 1 0 29Z" fill="url(#g3)"/><circle cx="39" cy="48" r="4" fill="#fff"/><circle cx="81" cy="48" r="4" fill="#fff"/><path d="M42 80c6-8 14-12 18-12s12 4 18 12" stroke="#fff1f2" stroke-width="6" stroke-linecap="round" fill="none"/></svg>`;
    case "community-rookie":
      return `<svg viewBox="0 0 120 120" aria-hidden="true"><defs><linearGradient id="g4" x1="0" x2="1" y1="0" y2="1"><stop offset="0%" stop-color="#f97316" /><stop offset="100%" stop-color="#facc15" /></linearGradient></defs><path d="M60 20c20 0 36 16 36 36S80 92 60 92 24 76 24 56s16-36 36-36Z" fill="url(#g4)"/><path d="M60 34 68 54h22l-18 13 7 21-19-13-19 13 7-21-18-13h22Z" fill="#fff7ed"/></svg>`;
    default:
      return `<svg viewBox="0 0 120 120" aria-hidden="true"><circle cx="60" cy="60" r="34" fill="#dbeafe"/><circle cx="60" cy="60" r="16" fill="#60a5fa"/></svg>`;
  }
}

function renderGrowthRecommendations() {
  const container = $("growth-recommendation-list");
  if (!state.growthRecommendations.length) {
    container.innerHTML = `<div class="empty-state compact-empty">${TEXT.noRecommendKp}</div>`;
    return;
  }
  container.innerHTML = state.growthRecommendations.map((item) => `
    <article class="growth-recommend-card ${state.growthSelectedRecommendation?.knowledgePointId === item.knowledgePointId ? "selected" : ""}" data-growth-recommend-id="${escapeHtml(item.knowledgePointId)}">
      <div class="growth-recommend-card-header">
        <div>
          <strong>${escapeHtml(item.knowledgePointName || "")}</strong>
          <div class="growth-recommend-course">${escapeHtml(item.courseName || TEXT.none)}</div>
        </div>
      </div>
      <div class="growth-recommend-metrics">
        <span class="growth-chip">兴趣分 ${item.interestScore ?? 0}</span>
        <span class="growth-chip">互动 ${item.interactionCount ?? 0}</span>
      </div>
      <p>${escapeHtml(item.recommendationReason || "")}</p>
    </article>
  `).join("");
}

function renderGrowthSummary() {
  const summary = state.growthSummary;
  $("growth-total-points").textContent = summary?.totalPoints ?? 0;
  $("growth-level").textContent = `Lv.${summary?.level ?? 1}`;
  $("growth-title").textContent = formatTitle(summary?.title);
  $("growth-active-days").textContent = summary?.activeDays ?? 0;

  $("growth-ai-report").innerHTML = summary ? `
    <div class="growth-report-section"><span class="growth-report-label">AI 总结</span><p>${escapeHtml(summary.aiSummary || TEXT.none)}</p></div>
    <div class="growth-report-section"><span class="growth-report-label">优势分析</span><p>${escapeHtml(summary.advantageAnalysis || TEXT.none)}</p></div>
    <div class="growth-report-section"><span class="growth-report-label">改进建议</span><p>${escapeHtml(summary.improvementAdvice || TEXT.none)}</p></div>
  ` : `<div class="empty-state">${TEXT.noGrowthReport}</div>`;

  $("growth-learning-focus").innerHTML = summary
    ? `<div class="growth-report-section"><span class="growth-report-label">学习聚焦</span><p>${escapeHtml(summary.learningFocus || TEXT.noGrowthFocus)}</p></div>`
    : `<div class="empty-state">${TEXT.noGrowthFocus}</div>`;

  $("growth-record-list").innerHTML = summary && safeArray(summary.recentRecords).length
    ? safeArray(summary.recentRecords).map((record) => `
      <article class="growth-record-item">
        <strong>${escapeHtml(formatEvent(record.eventType))}</strong>
        <span>+${record.pointsDelta} 分</span>
        <p>${escapeHtml(record.description || "")}</p>
        <small>${formatTime(record.createdAt)}</small>
      </article>
    `).join("")
    : `<div class="empty-state compact-empty">${TEXT.noGrowthRecords}</div>`;

  $("growth-activity-summary").innerHTML = summary ? `
    <div class="growth-mini-metric"><span>${TEXT.askCount}</span><strong>${summary.questionCreatedCount ?? 0}</strong></div>
    <div class="growth-mini-metric"><span>${TEXT.answerMade}</span><strong>${summary.answerCreatedCount ?? 0}</strong></div>
    <div class="growth-mini-metric"><span>${TEXT.liked}</span><strong>${summary.likedAnswerCount ?? 0}</strong></div>
    <div class="growth-mini-metric"><span>${TEXT.commented}</span><strong>${summary.commentCount ?? 0}</strong></div>
  ` : "";
}

function renderGrowthTasks() {
  $("growth-task-list").innerHTML = state.growthTasks.length
    ? state.growthTasks.map((task) => `
      <article class="growth-task-item">
        <strong>${escapeHtml(formatTaskName(task.taskName))}</strong>
        <span>${formatTaskType(task.taskType)} / ${task.currentValue}/${task.targetValue}</span>
        <p>奖励 ${task.rewardPoints} 分 / 状态 ${formatTaskStatus(task.status)}</p>
      </article>
    `).join("")
    : `<div class="empty-state compact-empty">${TEXT.noGrowthTasks}</div>`;
}

function renderGrowthBadges() {
  $("growth-badge-list").innerHTML = state.growthBadges.length
    ? state.growthBadges.map((badge) => `
      <article class="growth-badge-item ${badgeThemeClass(badge)} ${badge.unlocked ? "unlocked" : "locked"}">
        <div class="badge-medallion"><div class="badge-art">${badgeArt(badge)}</div><div class="badge-shine"></div></div>
        <div class="badge-body">
          <strong>${escapeHtml(formatBadgeName(badge.badgeName))}</strong>
          <span>${escapeHtml(formatBadgeDescription(badge.badgeDescription))}</span>
          <p>${badge.unlocked ? TEXT.unlocked : `${TEXT.progress} ${badge.progress}/${badge.target}`}</p>
        </div>
      </article>
    `).join("")
    : `<div class="empty-state compact-empty">${TEXT.noGrowthBadges}</div>`;
}

function renderGrowthLeaderboard() {
  $("growth-leaderboard-list").innerHTML = state.growthLeaderboard.length
    ? state.growthLeaderboard.map((item) => `
      <article class="growth-rank-item">
        <strong>#${item.rank} ${escapeHtml(item.userName || item.userId || "")}</strong>
        <span>${escapeHtml(formatTitle(item.title || ""))}</span>
        <p>${item.totalPoints} 分 / Lv.${item.level} / ${TEXT.answerMade} ${item.answerCreatedCount} / ${TEXT.liked} ${item.likedAnswerCount}</p>
      </article>
    `).join("")
    : `<div class="empty-state compact-empty">${TEXT.noGrowthLeaderboard}</div>`;
}

function renderGrowthSelectedKnowledge() {
  const selected = state.growthSelectedRecommendation;
  $("growth-selected-knowledge-point").innerHTML = selected
    ? `
      <div class="growth-mini-metric"><span>${TEXT.currentRecommend}</span><strong>${escapeHtml(selected.knowledgePointName || "")}</strong></div>
      <div class="growth-mini-metric"><span>${TEXT.course}</span><strong>${escapeHtml(selected.courseName || TEXT.none)}</strong></div>
      <div class="growth-mini-metric"><span>${TEXT.reason}</span><strong>${escapeHtml(selected.recommendationReason || TEXT.none)}</strong></div>
    `
    : `<div class="empty-state compact-empty">${TEXT.noRecommendPreview}</div>`;
}

function buildBinaryPreviewRows(nodes) {
  const list = safeArray(nodes).slice(0, 2);
  return list.map((node, index) => `
    <div class="growth-tree-branch ${index === 0 ? "left" : "right"}">
      <article class="growth-tree-node">
        <p class="growth-tree-node-label">子知识点 ${index + 1}</p>
        <strong>${escapeHtml(node.knowledgePointName || "")}</strong>
        <span>层级 ${node.depth ?? 1} / 排序 ${node.sortOrder ?? index + 1}</span>
        <small>${escapeHtml(node.aiReason || "围绕当前推荐知识点继续展开。")}</small>
      </article>
    </div>
  `).join("");
}

function renderGrowthTreeModal() {
  const modal = $("growth-tree-modal");
  const body = $("growth-tree-modal-body");
  if (!state.growthTreeModalOpen || !state.growthSelectedRecommendation) {
    modal.hidden = true;
    body.innerHTML = "";
    return;
  }

  const selected = state.growthSelectedRecommendation;
  const children = safeArray(state.growthTopicChildren);
  const related = safeArray(state.growthRelatedQuestions).slice(0, 4);
  const sourceSignals = safeArray(selected.sourceSignals);

  body.innerHTML = `
    <div class="growth-tree-modal-layout">
      <section class="growth-tree-modal-summary">
        <article class="growth-tree-modal-card">
          <h4>当前根知识点</h4>
          <p><strong>${escapeHtml(selected.knowledgePointName || "")}</strong></p>
          <p>课程：${escapeHtml(selected.courseName || TEXT.none)}</p>
          <p>推荐原因：${escapeHtml(selected.recommendationReason || TEXT.none)}</p>
        </article>
        <article class="growth-tree-modal-card">
          <h4>推荐来源</h4>
          <ul>
            <li>兴趣分：${selected.interestScore ?? 0}</li>
            <li>交互次数：${selected.interactionCount ?? 0}</li>
            <li>行为信号：${escapeHtml(sourceSignals.length ? sourceSignals.join(" / ") : "最近成长记录")}</li>
          </ul>
        </article>
      </section>

      <section class="growth-tree-stage">
        <div class="growth-tree-root">
          <article class="growth-tree-node root">
            <p class="growth-tree-node-label">根节点</p>
            <strong>${escapeHtml(selected.knowledgePointName || "")}</strong>
            <span>${escapeHtml(selected.courseName || TEXT.none)}</span>
            <small>${escapeHtml(selected.recommendationReason || TEXT.none)}</small>
          </article>
        </div>
        ${children.length ? `<div class="growth-tree-level">${buildBinaryPreviewRows(children)}</div>` : `<div class="growth-tree-empty">当前推荐知识点还没有可展示的子节点。</div>`}
      </section>

      <section class="growth-tree-modal-summary">
        <article class="growth-tree-modal-card">
          <h4>当前子节点</h4>
          <ul>
            ${children.length
              ? children.slice(0, 6).map((node) => `<li>${escapeHtml(node.knowledgePointName || "")}</li>`).join("")
              : "<li>暂无子节点</li>"}
          </ul>
        </article>
        <article class="growth-tree-modal-card">
          <h4>相关问题</h4>
          <ul>
            ${related.length
              ? related.map((question) => `<li>${escapeHtml(question.title || "")}</li>`).join("")
              : "<li>暂无相关问题</li>"}
          </ul>
        </article>
      </section>
    </div>
  `;

  modal.hidden = false;
}

function renderGrowthTopicChildren() {
  const nodes = state.growthTopicChildren;
  $("growth-topic-children-list").innerHTML = nodes.length
    ? nodes.map((node) => `
      <button class="mini-question" type="button" data-growth-child-id="${escapeHtml(node.knowledgePointId)}">
        <strong>${escapeHtml(node.knowledgePointName || "")}</strong>
        <span>层级 ${node.depth} / 排序 ${node.sortOrder}</span>
      </button>
    `).join("")
    : `<div class="empty-state compact-empty">${TEXT.noTopicChildren}</div>`;
}

function renderGrowthRelatedQuestions() {
  const rows = state.growthRelatedQuestions;
  $("growth-related-question-list").innerHTML = rows.length
    ? rows.map((question) => `
      <button class="mini-question" type="button" data-growth-related-question-id="${escapeHtml(question.id)}">
        <strong>${escapeHtml(question.title)}</strong>
        <span>${question.stats?.answerCount ?? 0} 个回答 / 热度 ${question.stats?.hotScore ?? 0}</span>
      </button>
    `).join("")
    : `<div class="empty-state compact-empty">${TEXT.noRelatedQuestions}</div>`;
}

function renderTopicTree() {
  $("topic-root-list").innerHTML = state.topicRoots.length
    ? state.topicRoots.map((item) => `
      <button class="mini-question" type="button" data-topic-root-id="${escapeHtml(item.knowledgePointId)}">
        <strong>${escapeHtml(item.knowledgePointName || "")}</strong>
        <span>${item.depth === 0 ? "父知识点" : "子知识点"}</span>
      </button>
    `).join("")
    : `<div class="empty-state compact-empty">${TEXT.noTopicRoots}</div>`;

  $("topic-current-root").innerHTML = state.selectedTopicRoot
    ? `<div class="growth-mini-metric"><span>${TEXT.currentParent}</span><strong>${escapeHtml(state.selectedTopicRoot.knowledgePointName || "")}</strong></div>`
    : `<div class="empty-state compact-empty">${TEXT.chooseParent}</div>`;

  $("topic-children-list").innerHTML = state.topicChildren.length
    ? state.topicChildren.map((item) => `
      <article class="growth-badge-item">
        <strong>${escapeHtml(item.knowledgePointName || "")}</strong>
        <span>层级 ${item.depth} / 排序 ${item.sortOrder}</span>
        <p>${escapeHtml(item.aiReason || "")}</p>
      </article>
    `).join("")
    : `<div class="empty-state compact-empty">${TEXT.noTopicChildren}</div>`;
}

function renderOpposition() {
  $("opposition-question-list").innerHTML = state.questions.length
    ? state.questions.slice(0, 10).map((question) => `
      <button class="mini-question" type="button" data-opposition-question-id="${escapeHtml(question.id)}">
        <strong>${escapeHtml(question.title)}</strong>
        <span>${escapeHtml(question.authorName || "")}</span>
      </button>
    `).join("")
    : `<div class="empty-state compact-empty">${TEXT.noQuestions}</div>`;

  $("opposition-analysis-card").innerHTML = state.oppositionAnalysis
    ? `
      <div class="growth-report-section"><span class="growth-report-label">AI 对立判断</span><p>${state.oppositionAnalysis.opposition ? "该问题具有明显对立关系。" : "该问题更适合普通问答。"}</p></div>
      <div class="growth-report-section"><span class="growth-report-label">判断依据</span><p>${escapeHtml(state.oppositionAnalysis.aiReason || "")}</p></div>
    `
    : `<div class="empty-state compact-empty">${TEXT.noOppositionSummary}</div>`;

  $("opposition-summary-card").innerHTML = state.oppositionSummary
    ? `
      <article class="growth-record-item"><strong>整体摘要</strong><p>${escapeHtml(state.oppositionSummary.summary || "")}</p></article>
      <article class="growth-record-item"><strong>正方摘要</strong><p>${escapeHtml(state.oppositionSummary.positiveSummary || "")}</p></article>
      <article class="growth-record-item"><strong>反方摘要</strong><p>${escapeHtml(state.oppositionSummary.negativeSummary || "")}</p></article>
    `
    : `<div class="empty-state compact-empty">${TEXT.noOppositionSummary}</div>`;
}

async function loadDashboard() {
  const [questions, count, hottest, topAnswers, recommendations, knowledgePoints] = await Promise.all([
    api.get("/api/questions").catch(() => []),
    api.get("/api/questions/statistics/count").catch(() => ({ totalQuestions: 0 })),
    api.get("/api/questions/statistics/hottest").catch(() => null),
    api.get("/api/questions/statistics/top-answers?limit=5").catch(() => []),
    api.get("/api/questions/recommendations").catch(() => []),
    api.get("/api/knowledge-points").catch(() => [])
  ]);
  state.questions = safeArray(questions);
  state.questionCount = count?.totalQuestions ?? state.questions.length;
  state.hottestQuestions = hottest ? [hottest, ...state.questions.filter((item) => item.id !== hottest.id)].slice(0, 3) : state.questions.slice(0, 3);
  state.topAnswers = safeArray(topAnswers);
  state.recommendations = safeArray(recommendations);
  state.knowledgePoints = safeArray(knowledgePoints);
  $("total-questions").textContent = state.questionCount;
  renderHotQuestions();
  renderQuestionFeed();
  renderTopAnswers();
  renderMiniQuestions("recommendation-list", state.recommendations, TEXT.noQuestions);
  renderKnowledgePointOptions();
  renderKnowledgePointQuestions();
  renderOpposition();
}

async function loadGrowthDashboard() {
  const userId = $("growth-user-id").value.trim() || "u-growth";
  state.growthUserId = userId;
  const [summary, tasks, badges, leaderboard, recommendations] = await Promise.all([
    api.get(`/api/growth/users/${encodeURIComponent(userId)}/summary`),
    api.get(`/api/growth/users/${encodeURIComponent(userId)}/tasks`),
    api.get(`/api/growth/users/${encodeURIComponent(userId)}/badges`),
    api.get("/api/growth/leaderboard?limit=10"),
    api.get(`/api/growth/users/${encodeURIComponent(userId)}/knowledge-points/recommendations?limit=6`).catch(() => [])
  ]);
  state.growthSummary = summary;
  state.growthTasks = safeArray(tasks);
  state.growthBadges = safeArray(badges);
  state.growthLeaderboard = safeArray(leaderboard);
  state.growthRecommendations = safeArray(recommendations?.length ? recommendations : summary?.recommendedKnowledgePoints);
  renderGrowthSummary();
  renderGrowthRecommendations();
  renderGrowthTasks();
  renderGrowthBadges();
  renderGrowthLeaderboard();
  if (state.growthRecommendations.length) {
    await selectGrowthKnowledgePoint(state.growthRecommendations[0], { openModal: false });
  } else {
    renderGrowthSelectedKnowledge();
    renderGrowthTopicChildren();
    renderGrowthRelatedQuestions();
  }
}

async function loadTopicRoots() {
  state.topicRoots = safeArray(await api.get("/api/topic-tree/roots"));
  renderTopicTree();
}

async function loadTopicChildren(knowledgePointId) {
  state.topicChildren = safeArray(await api.get(`/api/topic-tree/${encodeURIComponent(knowledgePointId)}/children`));
  renderTopicTree();
}

async function generateTopicChildren() {
  if (!state.selectedTopicRoot?.knowledgePointId) {
    showToast(TEXT.chooseParent);
    return;
  }
  state.topicChildren = safeArray(await api.post(`/api/topic-tree/${encodeURIComponent(state.selectedTopicRoot.knowledgePointId)}/children/generate`, {}));
  renderTopicTree();
  showToast(TEXT.generatedChildren);
}

async function analyzeOppositionQuestion(questionId) {
  state.oppositionQuestionId = questionId;
  state.oppositionAnalysis = await api.post(`/api/opposition/questions/${encodeURIComponent(questionId)}/analyze`, {});
  state.oppositionSummary = await api.get(`/api/opposition/questions/${encodeURIComponent(questionId)}/summary`);
  renderOpposition();
}

async function loadKnowledgePointQuestions() {
  const selected = $("knowledge-point-filter").value;
  const keyword = $("knowledge-point-search-text").value.trim();
  if (selected) {
    state.knowledgePointQuestions = safeArray(await api.get(`/api/questions/knowledge-points/${selected}`));
  } else if (keyword) {
    state.knowledgePointQuestions = safeArray(await api.get(`/api/questions/knowledge-points/search?keyword=${encodeURIComponent(keyword)}`));
  } else {
    state.knowledgePointQuestions = [];
  }
  renderKnowledgePointQuestions();
}

async function loadGrowthKnowledgeGraph(knowledgePointId) {
  const knowledgePointName = state.growthSelectedRecommendation?.knowledgePointName || "";
  const [children, questions] = await Promise.all([
    api.get(`/api/topic-tree/${encodeURIComponent(knowledgePointId)}/children`).catch(() => []),
    api.get(`/api/growth/users/${encodeURIComponent(state.growthUserId)}/knowledge-points/${encodeURIComponent(knowledgePointId)}/related-questions?knowledgePointName=${encodeURIComponent(knowledgePointName)}&limit=4`)
      .catch(() => api.get(`/api/questions/knowledge-points/${encodeURIComponent(knowledgePointId)}`).catch(() => []))
  ]);
  let topicChildren = safeArray(children);
  if (!topicChildren.length) {
    topicChildren = safeArray(await api.post(`/api/topic-tree/${encodeURIComponent(knowledgePointId)}/children/generate`, {}));
  }
  state.growthTopicChildren = topicChildren;
  state.growthRelatedQuestions = safeArray(questions);
  renderGrowthSelectedKnowledge();
  renderGrowthTopicChildren();
  renderGrowthRelatedQuestions();
  renderGrowthTreeModal();
}

async function selectGrowthKnowledgePoint(recommendation, options = {}) {
  state.growthSelectedRecommendation = recommendation;
  state.growthTreeModalOpen = !!options.openModal;
  await loadGrowthKnowledgeGraph(recommendation.knowledgePointId);
}

function closeGrowthTreeModal() {
  state.growthTreeModalOpen = false;
  renderGrowthTreeModal();
}

async function openGrowthTopicTree() {
  if (!state.growthSelectedRecommendation?.knowledgePointId) {
    showToast(TEXT.chooseGrowthKp);
    return;
  }
  renderTopicTreeView();
  await loadTopicRoots();
  state.selectedTopicRoot = {
    knowledgePointId: state.growthSelectedRecommendation.knowledgePointId,
    knowledgePointName: state.growthSelectedRecommendation.knowledgePointName,
    depth: 0
  };
  await loadTopicChildren(state.growthSelectedRecommendation.knowledgePointId);
}

async function openQuestion(questionId) {
  const question = await api.get(`/api/questions/${questionId}/detail?viewerUserId=${encodeURIComponent(state.growthUserId)}`);
  state.selectedQuestion = question;
  renderQuestionDetail(question);
  renderAnswerList(question);
  renderDetailView();
}

async function submitQuestion(event) {
  event.preventDefault();
  const knowledgePointNames = parseList($("question-knowledge-new").value);
  if (!knowledgePointNames.length) {
    showToast(TEXT.chooseKnowledgePoint);
    return;
  }
  const payload = {
    title: $("question-title").value.trim(),
    content: $("question-content").value.trim(),
    authorId: $("question-author-id").value.trim(),
    authorName: $("question-author-name").value.trim(),
    courseId: "",
    courseName: "",
    knowledgePointNames,
    tags: parseList($("question-tags").value)
  };
  await api.post("/api/questions", payload);
  $("question-form").reset();
  $("question-author-id").value = "u-web-question";
  $("question-author-name").value = "网页提问用户";
  await loadDashboard();
  showToast(TEXT.publishedQuestion);
}

async function submitAnswer(event) {
  event.preventDefault();
  if (!state.selectedQuestion?.id) {
    showToast(TEXT.chooseQuestion);
    return;
  }
  const stance = $("answer-stance").value;
  const payload = {
    authorId: $("answer-author-id").value.trim(),
    authorName: $("answer-author-name").value.trim(),
    parentAnswerId: $("parent-answer-id").value || null,
    content: stance ? `[${stance}] ${$("answer-content").value.trim()}` : $("answer-content").value.trim()
  };
  const updated = await api.post(`/api/questions/${state.selectedQuestion.id}/answers`, payload);
  state.selectedQuestion = updated;
  renderQuestionDetail(updated);
  renderAnswerList(updated);
  await loadDashboard();
  $("answer-content").value = "";
  $("parent-answer-id").value = "";
  $("answer-stance").value = "";
  showToast(TEXT.publishedAnswer);
}

async function submitComment(event) {
  const form = event.target.closest(".comment-form");
  if (!form) return;
  event.preventDefault();
  const payload = {
    targetType: form.dataset.targetType,
    targetId: form.dataset.targetId,
    parentCommentId: null,
    authorId: form.elements.authorId.value.trim(),
    authorName: form.elements.authorName.value.trim(),
    content: form.elements.content.value.trim()
  };
  const updated = await api.post(`/api/questions/${form.dataset.questionId}/comments`, payload);
  state.selectedQuestion = updated;
  renderQuestionDetail(updated);
  renderAnswerList(updated);
  await loadDashboard();
  form.reset();
  form.elements.authorId.value = "u-web-comment";
  form.elements.authorName.value = "网页评论用户";
  showToast(TEXT.publishedComment);
}

async function likeQuestion(questionId) {
  const updated = await api.post(`/api/questions/${questionId}/supports`, {
    targetType: "QUESTION",
    targetId: questionId,
    userId: "u-web-like"
  });
  state.selectedQuestion = updated;
  renderQuestionDetail(updated);
  renderAnswerList(updated);
  await loadDashboard();
  showToast(TEXT.likedQuestion);
}

async function likeAnswer(answerId) {
  const updated = await api.post(`/api/questions/${state.selectedQuestion.id}/supports`, {
    targetType: "ANSWER",
    targetId: answerId,
    userId: "u-web-like-answer"
  });
  state.selectedQuestion = updated;
  renderQuestionDetail(updated);
  renderAnswerList(updated);
  await loadDashboard();
  showToast(TEXT.likedAnswer);
}

async function requestAiAnswer(questionId) {
  const updated = await api.post(`/api/questions/${questionId}/ai-answer`, {});
  state.selectedQuestion = updated;
  renderQuestionDetail(updated);
  renderAnswerList(updated);
  await loadDashboard();
  showToast(TEXT.aiAnswerDone);
}

async function reEvaluateQuestion(questionId) {
  const updated = await api.post(`/api/questions/${questionId}/evaluations/question`, {});
  state.selectedQuestion = updated;
  renderQuestionDetail(updated);
  renderAnswerList(updated);
  await loadDashboard();
  showToast(TEXT.aiEvalDone);
}

function bindEvents() {
  $("home-tab").addEventListener("click", renderHomeView);
  $("growth-tab").addEventListener("click", async () => { renderGrowthView(); await loadGrowthDashboard(); });
  $("topic-tree-tab").addEventListener("click", async () => { renderTopicTreeView(); await loadTopicRoots(); });
  $("opposition-tab").addEventListener("click", () => { renderOppositionView(); renderOpposition(); });
  $("refresh-btn").addEventListener("click", async () => { await loadDashboard(); showToast(TEXT.refreshDone); });
  $("scroll-feed-btn").addEventListener("click", () => $("question-feed").scrollIntoView({ behavior: "smooth" }));
  $("question-form").addEventListener("submit", submitQuestion);
  $("answer-form").addEventListener("submit", submitAnswer);
  $("growth-load-btn").addEventListener("click", loadGrowthDashboard);
  $("growth-rebuild-btn").addEventListener("click", async () => {
    const summary = await api.post(`/api/growth/users/${encodeURIComponent($("growth-user-id").value.trim() || "u-growth")}/reports/rebuild`, {});
    state.growthSummary = summary;
    renderGrowthSummary();
    showToast(TEXT.growthReportDone);
  });
  document.querySelectorAll(".growth-museum-link[data-growth-mode]").forEach((button) => {
    button.addEventListener("click", () => setGrowthMuseumMode(button.dataset.growthMode));
  });
  $("growth-tree-modal-close").addEventListener("click", closeGrowthTreeModal);
  $("growth-tree-modal-backdrop").addEventListener("click", closeGrowthTreeModal);
  $("growth-open-topic-tree-btn").addEventListener("click", openGrowthTopicTree);
  $("topic-generate-btn").addEventListener("click", generateTopicChildren);
  $("opposition-analyze-btn").addEventListener("click", async () => {
    if (!state.oppositionQuestionId) { showToast(TEXT.chooseOppQuestion); return; }
    await analyzeOppositionQuestion(state.oppositionQuestionId);
    showToast(TEXT.oppositionDone);
  });
  $("knowledge-point-query-btn").addEventListener("click", loadKnowledgePointQuestions);
  $("knowledge-point-search-btn").addEventListener("click", loadKnowledgePointQuestions);
  $("back-btn").addEventListener("click", renderHomeView);
  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape" && state.growthTreeModalOpen) {
      closeGrowthTreeModal();
    }
  });

  $("question-feed").addEventListener("click", async (event) => {
    const item = event.target.closest("[data-question-id]");
    if (item) await openQuestion(item.dataset.questionId);
  });
  $("hot-question-list").addEventListener("click", async (event) => {
    const item = event.target.closest("[data-hot-question-id]");
    if (item) await openQuestion(item.dataset.hotQuestionId);
  });
  $("recommendation-list").addEventListener("click", async (event) => {
    const item = event.target.closest("[data-mini-question-id]");
    if (item) await openQuestion(item.dataset.miniQuestionId);
  });
  $("knowledge-point-question-list").addEventListener("click", async (event) => {
    const item = event.target.closest("[data-mini-question-id]");
    if (item) await openQuestion(item.dataset.miniQuestionId);
  });
  $("top-answer-list").addEventListener("click", async (event) => {
    const item = event.target.closest("[data-top-answer-question-id]");
    if (item) await openQuestion(item.dataset.topAnswerQuestionId);
  });
  $("growth-recommendation-list").addEventListener("click", async (event) => {
    const item = event.target.closest("[data-growth-recommend-id]");
    if (!item) return;
    const recommendation = state.growthRecommendations.find((value) => value.knowledgePointId === item.dataset.growthRecommendId);
    if (recommendation) await selectGrowthKnowledgePoint(recommendation, { openModal: true });
  });
  $("growth-topic-children-list").addEventListener("click", async (event) => {
    const item = event.target.closest("[data-growth-child-id]");
    if (!item) return;
    const child = state.growthTopicChildren.find((value) => value.knowledgePointId === item.dataset.growthChildId);
    if (child) {
      await selectGrowthKnowledgePoint({
        knowledgePointId: child.knowledgePointId,
        knowledgePointName: child.knowledgePointName,
        courseName: "",
        recommendationReason: "继续沿着子知识点深入学习"
      }, { openModal: true });
    }
  });
  $("growth-related-question-list").addEventListener("click", async (event) => {
    const item = event.target.closest("[data-growth-related-question-id]");
    if (item) await openQuestion(item.dataset.growthRelatedQuestionId);
  });
  $("topic-root-list").addEventListener("click", async (event) => {
    const item = event.target.closest("[data-topic-root-id]");
    if (!item) return;
    state.selectedTopicRoot = state.topicRoots.find((root) => root.knowledgePointId === item.dataset.topicRootId) || null;
    await loadTopicChildren(item.dataset.topicRootId);
  });
  $("opposition-question-list").addEventListener("click", async (event) => {
    const item = event.target.closest("[data-opposition-question-id]");
    if (item) await analyzeOppositionQuestion(item.dataset.oppositionQuestionId);
  });
  $("question-detail").addEventListener("click", async (event) => {
    const likeButton = event.target.closest("[data-question-like]");
    if (likeButton) { await likeQuestion(likeButton.dataset.questionLike); return; }
    const aiButton = event.target.closest("[data-question-ai-answer]");
    if (aiButton) { await requestAiAnswer(aiButton.dataset.questionAiAnswer); return; }
    const evalButton = event.target.closest("[data-question-ai-eval]");
    if (evalButton) await reEvaluateQuestion(evalButton.dataset.questionAiEval);
  });
  $("answer-list").addEventListener("click", async (event) => {
    const likeButton = event.target.closest("[data-answer-like]");
    if (likeButton) await likeAnswer(likeButton.dataset.answerLike);
  });
  $("answer-list").addEventListener("submit", submitComment);
}

async function init() {
  bindEvents();
  renderHomeView();
  await loadDashboard();
  try { await loadGrowthDashboard(); } catch (error) { console.error(error); }
}

init();
