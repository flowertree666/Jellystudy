const state = {
    questions: [],
    selectedQuestion: null,
    hottestQuestion: null,
    hottestQuestions: [],
    topAnswers: [],
    recommendations: [],
    knowledgePoints: [],
    knowledgePointQuestions: [],
    selectedKnowledgePointIds: []
};

const $ = (id) => document.getElementById(id);

const api = {
    async get(path) {
        const response = await fetch(path);
        if (!response.ok) {
            throw new Error(await response.text() || `请求失败：${response.status}`);
        }
        return response.json();
    },
    async post(path, body) {
        const response = await fetch(path, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(body)
        });
        if (!response.ok) {
            throw new Error(await response.text() || `请求失败：${response.status}`);
        }
        return response.json();
    },
    async put(path, body) {
        const response = await fetch(path, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(body)
        });
        if (!response.ok) {
            throw new Error(await response.text() || `请求失败：${response.status}`);
        }
        return response.json();
    },
    async delete(path, body) {
        const options = { method: "DELETE" };
        if (body !== undefined) {
            options.headers = { "Content-Type": "application/json" };
            options.body = JSON.stringify(body);
        }
        const response = await fetch(path, options);
        if (!response.ok) {
            throw new Error(await response.text() || `请求失败：${response.status}`);
        }
        if (response.status === 204) {
            return null;
        }
        const text = await response.text();
        return text ? JSON.parse(text) : null;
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

const LOAD_TEST_TAG = "LOAD_TEST";

function isLoadTestQuestion(question) {
    const tags = question?.tags || [];
    return Array.isArray(tags) && tags.includes(LOAD_TEST_TAG);
}

function filterLoadTestQuestions(questions) {
    return (questions || []).filter(question => !isLoadTestQuestion(question));
}

function isLoadTestKnowledgePoint(knowledgePoint) {
    const code = knowledgePoint?.code || "";
    return typeof code === "string" && code.startsWith("LOAD-KP-");
}

function showToast(message) {
    const toast = $("toast");
    toast.textContent = message;
    toast.classList.add("show");
    clearTimeout(showToast.timer);
    showToast.timer = setTimeout(() => toast.classList.remove("show"), 2600);
}

function formatStatus(status) {
    const map = {
        OPEN: "开放中",
        CLOSED: "已关闭",
        ARCHIVED: "已归档"
    };
    return map[status] || status || "未知";
}

function renderHome() {
    $("home-view").classList.add("active-view");
    $("detail-view").classList.remove("active-view");
    $("home-tab").classList.add("active");
}

function renderDetailView() {
    $("home-view").classList.remove("active-view");
    $("detail-view").classList.add("active-view");
    $("home-tab").classList.remove("active");
    window.scrollTo({ top: 0, behavior: "smooth" });
}

function renderStats(total) {
    $("total-questions").textContent = total;
    renderHotQuestions();
    $("top-answer-title").textContent = state.topAnswers[0]?.questionTitle || "暂无";
}

function buildHottestQuestions(questions, hottestQuestion) {
    const byId = new Map();
    if (hottestQuestion?.id) {
        byId.set(hottestQuestion.id, hottestQuestion);
    }
    questions.forEach(question => {
        if (question?.id) {
            byId.set(question.id, question);
        }
    });

    return [...byId.values()]
        .sort((left, right) => {
            const hotDiff = (right.stats?.hotScore ?? 0) - (left.stats?.hotScore ?? 0);
            if (hotDiff !== 0) {
                return hotDiff;
            }
            const supportDiff = (right.stats?.totalSupportCount ?? right.likeCount ?? 0) - (left.stats?.totalSupportCount ?? left.likeCount ?? 0);
            if (supportDiff !== 0) {
                return supportDiff;
            }
            return Date.parse(right.updatedAt || "") - Date.parse(left.updatedAt || "");
        })
        .slice(0, 3);
}

function renderHotQuestions() {
    const container = $("hot-question-list");
    if (!state.hottestQuestions.length) {
        container.innerHTML = `<strong class="empty-hot">暂无</strong>`;
        return;
    }

    container.innerHTML = state.hottestQuestions.map((question, index) => `
        <button class="hot-question-item" type="button" data-hot-question-id="${escapeHtml(question.id)}">
            <span class="hot-rank">${index + 1}</span>
            <span class="hot-question-name">${escapeHtml(question.title)}</span>
            <span class="hot-score">热度 ${question.stats?.hotScore ?? 0}</span>
        </button>
    `).join("");
}

function questionMeta(question) {
    const stats = question.stats || {};
    return `
        <div class="meta-row">
            <span class="meta-pill">${formatStatus(question.status)}</span>
            <span class="meta-pill">${stats.answerCount ?? 0} 个回答</span>
            <span class="meta-pill">${stats.commentCount ?? 0} 条评论</span>
            <span class="meta-pill">${stats.totalSupportCount ?? 0} 次点赞</span>
            <span class="meta-pill">热度 ${stats.hotScore ?? 0}</span>
        </div>
    `;
}

function questionTags(question) {
    const tags = question.tags || [];
    const items = tags.map(item => `#${item}`).filter(Boolean);

    if (!items.length) {
        return "";
    }

    return `
        <div class="tag-row">
            ${items.map(item => `<span class="tag-pill">${escapeHtml(item)}</span>`).join("")}
        </div>
    `;
}

function questionKnowledgePoints(question) {
    const knowledgePoints = question.knowledgePoints || [];
    const names = knowledgePoints
        .map(item => item.knowledgePointName || item.name)
        .filter(Boolean);

    if (!names.length) {
        return "";
    }

    return `
        <div class="knowledge-row">
            ${names.map(name => `<span class="knowledge-pill">知识点：${escapeHtml(name)}</span>`).join("")}
        </div>
    `;
}

function renderQuestionFeed() {
    $("feed-count").textContent = `${state.questions.length} 个问题`;

    if (!state.questions.length) {
        $("question-feed").innerHTML = `<div class="empty-state">暂无问题，请先通过接口或数据库添加问题。</div>`;
        return;
    }

    $("question-feed").innerHTML = state.questions.map(question => `
        <article class="question-item" data-question-id="${escapeHtml(question.id)}">
            <h3 class="question-title">${escapeHtml(question.title)}</h3>
            <p class="question-content">${escapeHtml(question.content)}</p>
            ${questionKnowledgePoints(question)}
            ${questionTags(question)}
            ${questionMeta(question)}
        </article>
    `).join("");
}

function renderTopAnswers() {
    if (!state.topAnswers.length) {
        $("top-answer-list").innerHTML = `<div class="empty-state">暂无高赞回答</div>`;
        return;
    }

    $("top-answer-list").innerHTML = state.topAnswers.slice(0, 3).map(answer => `
        <button class="mini-answer" type="button" data-top-answer-question-id="${escapeHtml(answer.questionId)}">
            <strong>${escapeHtml(answer.questionTitle)}</strong>
            <p>${escapeHtml(answer.content)}</p>
            <span class="meta-pill">${answer.likeCount ?? 0} 次点赞</span>
        </button>
    `).join("");
}

function renderMiniQuestionList(containerId, questions, emptyText) {
    const container = $(containerId);
    if (!questions.length) {
        container.innerHTML = `<div class="empty-state compact-empty">${emptyText}</div>`;
        return;
    }

    container.innerHTML = questions.slice(0, 5).map(question => `
        <button class="mini-question" type="button" data-mini-question-id="${escapeHtml(question.id)}">
            <strong>${escapeHtml(question.title)}</strong>
            <span>${question.stats?.answerCount ?? 0} 个回答 · 热度 ${question.stats?.hotScore ?? 0}</span>
        </button>
    `).join("");
}

function renderRecommendations() {
    renderMiniQuestionList("recommendation-list", state.recommendations, "暂无推荐问题");
}

function knowledgePointLabel(item) {
    const countText = item.questionCount ? ` · ${item.questionCount}题` : "";
    const courseText = item.courseName ? ` · ${item.courseName}` : "";
    return `${item.name || "未命名知识点"}${courseText}${countText}`;
}

function renderQuestionKnowledgeSelect(open) {
    const button = $("question-knowledge-toggle");
    const menu = $("question-knowledge-menu");
    const selectedBox = $("question-knowledge-selected");
    const selectedIds = new Set(state.selectedKnowledgePointIds);
    const selectedItems = state.knowledgePoints.filter(item => selectedIds.has(item.id));

    if (!state.knowledgePoints.length) {
        button.textContent = "暂无已有知识点，可在下方手动输入新增";
        button.disabled = true;
        button.setAttribute("aria-expanded", "false");
        menu.hidden = true;
        menu.innerHTML = "";
        selectedBox.innerHTML = "";
        return;
    }

    button.disabled = false;
    button.textContent = selectedItems.length
        ? `已选择 ${selectedItems.length} 个知识点`
        : "请选择已有知识点";
    button.setAttribute("aria-expanded", String(Boolean(open)));
    menu.hidden = !open;
    menu.innerHTML = state.knowledgePoints.map(item => {
        const selected = selectedIds.has(item.id);
        const meta = [
            item.code ? `编码：${item.code}` : "",
            item.courseName || "",
            `${item.questionCount ?? 0} 个相关问题`
        ].filter(Boolean).join(" · ");

        return `
            <button class="knowledge-option${selected ? " selected" : ""}" type="button" data-knowledge-option-id="${escapeHtml(item.id)}">
                <span>
                    <span class="knowledge-option-name">${escapeHtml(item.name || "未命名知识点")}</span>
                    <span class="knowledge-option-meta">${escapeHtml(meta)}</span>
                </span>
                <span class="knowledge-check">${selected ? "已选" : "选择"}</span>
            </button>
        `;
    }).join("");
    selectedBox.innerHTML = selectedItems.map(item => `
        <span class="knowledge-pill">已选：${escapeHtml(item.name || "未命名知识点")}</span>
    `).join("");
}

function toggleQuestionKnowledgePoint(knowledgePointId) {
    if (!knowledgePointId) {
        return;
    }
    const selectedIds = new Set(state.selectedKnowledgePointIds);
    if (selectedIds.has(knowledgePointId)) {
        selectedIds.delete(knowledgePointId);
    } else {
        selectedIds.add(knowledgePointId);
    }
    state.selectedKnowledgePointIds = [...selectedIds];
    renderQuestionKnowledgeSelect(true);
}

function renderKnowledgePointOptions() {
    const select = $("knowledge-point-filter");
    if (!state.knowledgePoints.length) {
        select.innerHTML = `<option value="">暂无知识点可查询</option>`;
        select.disabled = true;
        $("knowledge-point-query-btn").disabled = true;
        renderQuestionKnowledgeSelect(false);
        return;
    }

    select.disabled = false;
    $("knowledge-point-query-btn").disabled = false;
    const options = state.knowledgePoints.map(item => `
        <option value="${escapeHtml(item.id)}">${escapeHtml(knowledgePointLabel(item))}</option>
    `).join("");
    select.innerHTML = `
        <option value="">请选择知识点</option>
        ${options}
    `;
    const availableIds = new Set(state.knowledgePoints.map(item => item.id));
    state.selectedKnowledgePointIds = state.selectedKnowledgePointIds.filter(id => availableIds.has(id));
    renderQuestionKnowledgeSelect(false);
}

function renderKnowledgePointQuestions() {
    renderMiniQuestionList("knowledge-point-question-list", state.knowledgePointQuestions, "请选择或输入知识点后查询");
}

function parseTextList(value) {
    return String(value || "")
        .split(/[,，;；、\n\r]+/)
        .map(item => item.trim())
        .filter(Boolean);
}

function parseTags(value) {
    return parseTextList(value);
}

function parseKnowledgePointNames(value) {
    return parseTextList(value);
}

function selectedQuestionKnowledgePointIds() {
    return [...new Set(state.selectedKnowledgePointIds)]
        .filter(Boolean);
}

function renderQuestionDetail(question) {
    const stats = question.stats || {};
    $("question-detail").innerHTML = `
        <h2 class="detail-title">${escapeHtml(question.title)}</h2>
        <p class="detail-content">${escapeHtml(question.content)}</p>
        ${questionKnowledgePoints(question)}
        ${questionTags(question)}
        ${questionMeta(question)}
        <div class="question-actions">
            <button class="action-btn support-btn" type="button" data-support-type="QUESTION" data-target-id="${escapeHtml(question.id)}">
                赞同问题 · ${question.likeCount ?? 0}
            </button>
            <button class="action-btn light-btn" type="button" data-cancel-support-type="QUESTION" data-target-id="${escapeHtml(question.id)}">
                取消点赞
            </button>
            <button class="action-btn light-btn" type="button" data-question-action="edit">
                修改问题
            </button>
            <button class="action-btn danger-btn" type="button" data-question-action="delete">
                删除问题
            </button>
        </div>
        <div class="detail-stat-row">
            <div class="detail-stat"><span>回答数</span><strong>${stats.answerCount ?? 0}</strong></div>
            <div class="detail-stat"><span>评论数</span><strong>${stats.commentCount ?? 0}</strong></div>
            <div class="detail-stat"><span>总点赞</span><strong>${stats.totalSupportCount ?? 0}</strong></div>
            <div class="detail-stat"><span>推荐值</span><strong>${stats.recommendationScore ?? 0}</strong></div>
        </div>
    `;
}

function renderParentAnswerOptions(question) {
    const answers = question.answers || [];
    const options = answers
        .filter(answer => !answer.deleted)
        .map(answer => {
            const prefix = "　".repeat(Math.max((answer.level || 1) - 1, 0));
            return `<option value="${escapeHtml(answer.answerId)}">${prefix}回复 ${escapeHtml(answer.authorName)}：${escapeHtml(answer.content).slice(0, 28)}</option>`;
        })
        .join("");

    $("parent-answer-id").innerHTML = `<option value="">作为顶层回答发布</option>${options}`;
}

function commentsByAnswer(question) {
    return (question.comments || [])
        .filter(comment => comment.targetType === "ANSWER")
        .sort((left, right) => (left.path || "").localeCompare(right.path || ""))
        .reduce((groups, comment) => {
            const targetId = comment.targetId;
            if (!groups[targetId]) {
                groups[targetId] = [];
            }
            groups[targetId].push(comment);
            return groups;
        }, {});
}

function renderAnswerComments(comments) {
    if (!comments.length) {
        return `<div class="comment-empty">还没有评论，可以针对这条回答补充一句。</div>`;
    }

    return comments.map(comment => {
        const level = comment.level || 1;
        const depth = Math.min(Math.max(level - 1, 0), 6);
        const nestedClass = level > 1 ? " nested-comment" : "";
        const commentActions = comment.deleted
            ? ""
            : `
                <button class="comment-action support-btn" type="button" data-support-type="COMMENT" data-target-id="${escapeHtml(comment.commentId)}">
                    点赞评论 · ${comment.likeCount ?? 0}
                </button>
                <button class="comment-action" type="button" data-cancel-support-type="COMMENT" data-target-id="${escapeHtml(comment.commentId)}">
                    取消点赞
                </button>
                <button class="comment-action reply-comment-btn" type="button">回复</button>
                <button class="comment-action" type="button" data-comment-action="edit" data-comment-id="${escapeHtml(comment.commentId)}">
                    修改
                </button>
                <button class="comment-action danger-link" type="button" data-comment-action="delete" data-comment-id="${escapeHtml(comment.commentId)}">
                    删除
                </button>
            `;

        return `
            <div class="comment-item${nestedClass}"
                 style="--comment-depth: ${depth}"
                 title="点击回复这条评论"
                 data-reply-comment-id="${escapeHtml(comment.commentId)}"
                 data-answer-id="${escapeHtml(comment.targetId)}"
                 data-comment-author="${escapeHtml(comment.authorName || "匿名用户")}">
                <div class="comment-head">
                    <span class="comment-author">${escapeHtml(comment.authorName || "匿名用户")}</span>
                    <span class="comment-level">第 ${level} 层评论</span>
                </div>
                <p class="comment-content">${escapeHtml(comment.content)}</p>
                <div class="comment-actions">${commentActions}</div>
            </div>
        `;
    }).join("");
}

function answerCreatedTime(answer) {
    const timestamp = Date.parse(answer.createdAt || answer.updatedAt || "");
    return Number.isNaN(timestamp) ? 0 : timestamp;
}

function sortAnswersForDisplay(answers) {
    const indexedAnswers = answers.map((answer, index) => ({ answer, index }));
    const newestItems = [...indexedAnswers]
        .sort((left, right) => answerCreatedTime(right.answer) - answerCreatedTime(left.answer) || left.index - right.index)
        .slice(0, 2);
    const newestKeys = new Set(newestItems.map(item => item.answer.answerId || `index-${item.index}`));
    const remainingItems = indexedAnswers
        .filter(item => !newestKeys.has(item.answer.answerId || `index-${item.index}`))
        .sort((left, right) => {
            const likeDiff = (right.answer.likeCount ?? 0) - (left.answer.likeCount ?? 0);
            if (likeDiff !== 0) {
                return likeDiff;
            }
            return answerCreatedTime(right.answer) - answerCreatedTime(left.answer) || left.index - right.index;
        });

    return [...newestItems, ...remainingItems].map(item => item.answer);
}

function renderAnswers(question) {
    const answers = question.answers || [];
    const visibleAnswers = answers.filter(answer => !answer.deleted || answer.content);
    const sortedAnswers = sortAnswersForDisplay(visibleAnswers);
    const answerComments = commentsByAnswer(question);
    $("answer-count").textContent = `${visibleAnswers.length} 个回答`;
    renderParentAnswerOptions(question);

    if (!visibleAnswers.length) {
        $("answer-list").innerHTML = `<div class="empty-state">这个问题还没有回答，来发布第一条回答吧。</div>`;
        return;
    }

    $("answer-list").innerHTML = sortedAnswers.map(answer => {
        const level = answer.level || 1;
        const replyClass = level > 1 ? " reply" : "";
        const replyNote = level > 1
            ? `<div class="reply-note">回复 ${escapeHtml(answer.replyToAuthorName || "上一条回答")} · 第 ${level} 层</div>`
            : "";
        const comments = answerComments[answer.answerId] || [];
        const answerActions = answer.deleted
            ? ""
            : `
                <div class="answer-actions">
                    <button class="action-btn support-btn" type="button" data-support-type="ANSWER" data-target-id="${escapeHtml(answer.answerId)}">
                        赞同回答 · ${answer.likeCount ?? 0}
                    </button>
                    <button class="action-btn light-btn" type="button" data-cancel-support-type="ANSWER" data-target-id="${escapeHtml(answer.answerId)}">
                        取消点赞
                    </button>
                    <button class="action-btn light-btn" type="button" data-comment-focus="${escapeHtml(answer.answerId)}">
                        写评论
                    </button>
                    <button class="action-btn light-btn" type="button" data-answer-action="edit" data-answer-id="${escapeHtml(answer.answerId)}">
                        修改回答
                    </button>
                    <button class="action-btn danger-btn" type="button" data-answer-action="delete" data-answer-id="${escapeHtml(answer.answerId)}">
                        删除回答
                    </button>
                </div>
                <section class="comments-block">
                    <div class="comments-title">
                        <strong>回答评论</strong>
                        <span>${comments.length} 条评论</span>
                    </div>
                    <div class="comment-list">
                        ${renderAnswerComments(comments)}
                    </div>
                    <form class="comment-form" data-answer-id="${escapeHtml(answer.answerId)}">
                        <input name="parentCommentId" type="hidden" value="">
                        <div class="reply-target" hidden>
                            <span class="reply-target-label"></span>
                            <button class="comment-action cancel-reply-btn" type="button" data-cancel-reply>取消回复</button>
                        </div>
                        <div class="comment-author-row">
                            <input name="authorId" type="text" value="u-web-comment" placeholder="评论人 ID" required>
                            <input name="authorName" type="text" value="网页评论用户" placeholder="评论人姓名" required>
                        </div>
                        <textarea name="content" rows="2" placeholder="针对这条回答写评论" required></textarea>
                        <button class="primary-btn compact-btn" type="submit">发布评论</button>
                    </form>
                </section>
            `;

        return `
            <article class="answer-item${replyClass}">
                <div class="answer-head">
                    <span class="answer-author">${escapeHtml(answer.authorName)}</span>
                    <span class="meta-pill">${answer.likeCount ?? 0} 次点赞</span>
                </div>
                ${replyNote}
                <p class="answer-content">${escapeHtml(answer.content)}</p>
                <div class="meta-row">
                    <span class="meta-pill">回答 ID：${escapeHtml(answer.answerId)}</span>
                    <span class="meta-pill">层级：${level}</span>
                </div>
                ${answerActions}
            </article>
        `;
    }).join("");
}

function findCommentForm(answerId) {
    return Array.from(document.querySelectorAll(".comment-form"))
        .find(form => form.dataset.answerId === answerId);
}

function resetCommentReply(commentForm) {
    if (!commentForm) {
        return;
    }
    commentForm.elements.parentCommentId.value = "";
    const replyTarget = commentForm.querySelector(".reply-target");
    const replyLabel = commentForm.querySelector(".reply-target-label");
    const textarea = commentForm.querySelector("textarea");
    if (replyTarget) {
        replyTarget.hidden = true;
    }
    if (replyLabel) {
        replyLabel.textContent = "";
    }
    if (textarea) {
        textarea.placeholder = "针对这条回答写评论";
    }
}

function activateCommentReply(commentItem) {
    const commentForm = findCommentForm(commentItem.dataset.answerId);
    if (!commentForm) {
        return;
    }

    const authorName = commentItem.dataset.commentAuthor || "匿名用户";
    commentForm.elements.parentCommentId.value = commentItem.dataset.replyCommentId;
    const replyTarget = commentForm.querySelector(".reply-target");
    const replyLabel = commentForm.querySelector(".reply-target-label");
    const textarea = commentForm.querySelector("textarea");

    if (replyLabel) {
        replyLabel.textContent = `正在回复 ${authorName} 的评论`;
    }
    if (replyTarget) {
        replyTarget.hidden = false;
    }
    if (textarea) {
        textarea.placeholder = `回复 ${authorName}：`;
        textarea.focus();
    }
    showToast(`正在回复 ${authorName} 的评论`);
}

function applyUpdatedQuestion(updatedQuestion) {
    state.selectedQuestion = updatedQuestion;
    renderQuestionDetail(updatedQuestion);
    renderAnswers(updatedQuestion);
}

async function refreshSelectedQuestion() {
    if (!state.selectedQuestion?.id) {
        return null;
    }
    const updatedQuestion = await api.get(`/api/questions/${state.selectedQuestion.id}/detail`);
    applyUpdatedQuestion(updatedQuestion);
    return updatedQuestion;
}

function findSelectedAnswer(answerId) {
    return (state.selectedQuestion?.answers || []).find(answer => answer.answerId === answerId);
}

function findSelectedComment(commentId) {
    return (state.selectedQuestion?.comments || []).find(comment => comment.commentId === commentId);
}

function promptRequired(label, currentValue) {
    const value = window.prompt(label, currentValue ?? "");
    if (value === null) {
        return null;
    }
    const trimmed = value.trim();
    if (!trimmed) {
        showToast(`${label}不能为空`);
        return null;
    }
    return trimmed;
}

async function supportTarget(targetType, targetId) {
    if (!state.selectedQuestion?.id) {
        showToast("请先选择问题");
        return;
    }
    if (!targetType || !targetId) {
        showToast("点赞目标不完整");
        return;
    }

    const updatedQuestion = await api.post(`/api/questions/${state.selectedQuestion.id}/supports`, {
        targetType,
        targetId,
        userId: "u-web-like"
    });
    applyUpdatedQuestion(updatedQuestion);
    await loadDashboard();
}

async function cancelSupportTarget(targetType, targetId) {
    if (!state.selectedQuestion?.id) {
        showToast("请先选择问题");
        return;
    }
    if (!targetType || !targetId) {
        showToast("取消点赞目标不完整");
        return;
    }

    const updatedQuestion = await api.delete(`/api/questions/${state.selectedQuestion.id}/supports`, {
        targetType,
        targetId,
        userId: "u-web-like"
    });
    applyUpdatedQuestion(updatedQuestion);
    await loadDashboard();
}

async function updateSelectedQuestion() {
    const question = state.selectedQuestion;
    if (!question?.id) {
        showToast("请先选择问题");
        return;
    }

    const title = promptRequired("请输入新的问题标题", question.title);
    if (title === null) {
        return;
    }
    const content = promptRequired("请输入新的问题内容", question.content);
    if (content === null) {
        return;
    }
    const tagText = window.prompt("请输入标签，多个标签用逗号分隔", (question.tags || []).join("，"));
    if (tagText === null) {
        return;
    }
    const knowledgePointIds = question.knowledgePointIds || [];
    let knowledgePointNames = [];
    if (!knowledgePointIds.length) {
        const knowledgeText = window.prompt("该问题暂无知识点，请补充至少一个知识点", "");
        if (knowledgeText === null) {
            return;
        }
        knowledgePointNames = parseKnowledgePointNames(knowledgeText);
        if (!knowledgePointNames.length) {
            showToast("问题必须至少关联一个知识点");
            return;
        }
    }

    const updatedQuestion = await api.put(`/api/questions/${question.id}`, {
        operatorUserId: question.authorId,
        title,
        content,
        courseId: question.courseId || "",
        courseName: question.courseName || "",
        knowledgePointIds,
        knowledgePointNames,
        tags: parseTags(tagText),
        status: question.status || "OPEN"
    });
    applyUpdatedQuestion(updatedQuestion);
    await loadDashboard();
}

async function deleteSelectedQuestion() {
    const question = state.selectedQuestion;
    if (!question?.id) {
        showToast("请先选择问题");
        return;
    }
    if (!window.confirm("确定要删除这个问题吗？删除后会设置为 DELETED，不会物理删除。")) {
        return;
    }

    await api.delete(`/api/questions/${question.id}?operatorUserId=${encodeURIComponent(question.authorId)}`);
    state.selectedQuestion = null;
    renderHome();
    await loadDashboard();
}

async function updateAnswer(answerId) {
    const answer = findSelectedAnswer(answerId);
    if (!answer) {
        showToast("未找到回答");
        return;
    }

    const content = promptRequired("请输入新的回答内容", answer.content);
    if (content === null) {
        return;
    }

    const updatedQuestion = await api.put(`/api/questions/${state.selectedQuestion.id}/answers/${answerId}`, {
        operatorUserId: answer.authorId,
        content
    });
    applyUpdatedQuestion(updatedQuestion);
    await loadDashboard();
}

async function deleteAnswer(answerId) {
    const answer = findSelectedAnswer(answerId);
    if (!answer) {
        showToast("未找到回答");
        return;
    }
    if (!window.confirm("确定要删除这条回答吗？删除后会保留结构并显示为已删除。")) {
        return;
    }

    await api.delete(`/api/questions/${state.selectedQuestion.id}/answers/${answerId}?operatorUserId=${encodeURIComponent(answer.authorId)}`);
    await refreshSelectedQuestion();
    await loadDashboard();
}

async function updateComment(commentId) {
    const comment = findSelectedComment(commentId);
    if (!comment) {
        showToast("未找到评论");
        return;
    }

    const content = promptRequired("请输入新的评论内容", comment.content);
    if (content === null) {
        return;
    }

    const updatedQuestion = await api.put(`/api/questions/${state.selectedQuestion.id}/comments/${commentId}`, {
        operatorUserId: comment.authorId,
        content
    });
    applyUpdatedQuestion(updatedQuestion);
    await loadDashboard();
}

async function deleteComment(commentId) {
    const comment = findSelectedComment(commentId);
    if (!comment) {
        showToast("未找到评论");
        return;
    }
    if (!window.confirm("确定要删除这条评论吗？删除后会保留评论结构。")) {
        return;
    }

    await api.delete(`/api/questions/${state.selectedQuestion.id}/comments/${commentId}?operatorUserId=${encodeURIComponent(comment.authorId)}`);
    await refreshSelectedQuestion();
    await loadDashboard();
}

async function openQuestion(questionId) {
    const question = await api.get(`/api/questions/${questionId}/detail`);
    state.selectedQuestion = question;
    renderQuestionDetail(question);
    renderAnswers(question);
    renderDetailView();
}

async function openMiniQuestion(questionId) {
    if (!questionId) {
        return;
    }
    try {
        await openQuestion(questionId);
    } catch (error) {
        showToast(`问题详情加载失败：${error.message}`);
    }
}

async function loadKnowledgePointQuestions() {
    const knowledgePointId = $("knowledge-point-filter").value;
    const keyword = $("knowledge-point-search-text").value.trim();
    if (!knowledgePointId && !keyword) {
        state.knowledgePointQuestions = [];
        renderKnowledgePointQuestions();
        showToast("请先选择知识点，或输入知识点名称/编码");
        return;
    }

    try {
        if (knowledgePointId) {
            state.knowledgePointQuestions = await api.get(`/api/questions/knowledge-points/${knowledgePointId}`);
        } else {
            state.knowledgePointQuestions = await api.get(`/api/questions/knowledge-points/search?keyword=${encodeURIComponent(keyword)}`);
        }
        renderKnowledgePointQuestions();
        showToast(state.knowledgePointQuestions.length ? "知识点相关问题已加载" : "没有找到相关问题");
    } catch (error) {
        state.knowledgePointQuestions = [];
        renderKnowledgePointQuestions();
        showToast(`知识点相关问题加载失败：${error.message}`);
    }
}

async function loadDashboard() {
    try {
        const [questions, count, hottest, topAnswers, recommendations, knowledgePoints] = await Promise.all([
            api.get("/api/questions"),
            api.get("/api/questions/statistics/count"),
            api.get("/api/questions/statistics/hottest").catch(() => null),
            api.get("/api/questions/statistics/top-answers?limit=5").catch(() => []),
            api.get("/api/questions/recommendations").catch(() => []),
            api.get("/api/knowledge-points").catch(() => [])
        ]);

        const visibleQuestions = filterLoadTestQuestions(questions);
        const visibleHottest = isLoadTestQuestion(hottest) ? null : hottest;
        const visibleRecommendations = filterLoadTestQuestions(recommendations);
        const visibleKnowledgePoints = (knowledgePoints || []).filter(item => !isLoadTestKnowledgePoint(item));

        state.questions = visibleQuestions;
        state.hottestQuestions = buildHottestQuestions(visibleQuestions, visibleHottest);
        state.hottestQuestion = state.hottestQuestions[0] || visibleHottest;
        state.topAnswers = topAnswers;
        state.recommendations = visibleRecommendations;
        state.knowledgePoints = visibleKnowledgePoints;

        renderStats(count.totalQuestions ?? visibleQuestions.length);
        renderQuestionFeed();
        renderTopAnswers();
        renderRecommendations();
        renderKnowledgePointOptions();
        renderKnowledgePointQuestions();
    } catch (error) {
        showToast(`数据加载失败：${error.message}`);
        $("question-feed").innerHTML = `<div class="empty-state">数据加载失败，请确认 MongoDB 已启动并连接到 27017。</div>`;
    }
}

function bindEvents() {
    $("home-tab").addEventListener("click", renderHome);
    $("back-btn").addEventListener("click", renderHome);
    $("refresh-btn").addEventListener("click", async () => {
        await loadDashboard();
        showToast("首页数据已刷新");
    });
    $("scroll-feed-btn").addEventListener("click", () => {
        $("question-feed").scrollIntoView({ behavior: "smooth", block: "start" });
    });

    $("question-knowledge-toggle").addEventListener("click", event => {
        event.stopPropagation();
        renderQuestionKnowledgeSelect($("question-knowledge-menu").hidden);
    });

    $("question-knowledge-menu").addEventListener("click", event => {
        event.stopPropagation();
        const option = event.target.closest("[data-knowledge-option-id]");
        if (!option) {
            return;
        }
        toggleQuestionKnowledgePoint(option.dataset.knowledgeOptionId);
    });

    document.addEventListener("click", event => {
        if (!event.target.closest("#question-knowledge-select")) {
            renderQuestionKnowledgeSelect(false);
        }
    });

    $("recommendation-list").addEventListener("click", event => {
        const item = event.target.closest("[data-mini-question-id]");
        openMiniQuestion(item?.dataset.miniQuestionId);
    });

    $("knowledge-point-query-btn").addEventListener("click", loadKnowledgePointQuestions);
    $("knowledge-point-search-btn").addEventListener("click", async () => {
        $("knowledge-point-filter").value = "";
        await loadKnowledgePointQuestions();
    });
    $("knowledge-point-search-text").addEventListener("keydown", async event => {
        if (event.key === "Enter") {
            event.preventDefault();
            $("knowledge-point-filter").value = "";
            await loadKnowledgePointQuestions();
        }
    });

    $("knowledge-point-filter").addEventListener("change", async event => {
        if (event.target.value) {
            $("knowledge-point-search-text").value = "";
            await loadKnowledgePointQuestions();
        } else {
            state.knowledgePointQuestions = [];
            renderKnowledgePointQuestions();
        }
    });

    $("knowledge-point-question-list").addEventListener("click", event => {
        const item = event.target.closest("[data-mini-question-id]");
        openMiniQuestion(item?.dataset.miniQuestionId);
    });

    $("question-form").addEventListener("submit", async event => {
        event.preventDefault();
        const knowledgePointIds = selectedQuestionKnowledgePointIds();
        const knowledgePointNames = parseKnowledgePointNames($("question-knowledge-new").value);
        if (!knowledgePointIds.length && !knowledgePointNames.length) {
            showToast("发布问题前请至少选择或输入一个知识点");
            $("question-knowledge-new").focus();
            return;
        }

        const payload = {
            title: $("question-title").value.trim(),
            content: $("question-content").value.trim(),
            authorId: $("question-author-id").value.trim(),
            authorName: $("question-author-name").value.trim(),
            courseId: "",
            courseName: "",
            knowledgePointIds,
            knowledgePointNames,
            tags: parseTags($("question-tags").value)
        };

        const submitButton = event.submitter;
        if (submitButton) {
            submitButton.disabled = true;
        }

        try {
            const createdQuestion = await api.post("/api/questions", payload);
            $("question-title").value = "";
            $("question-content").value = "";
            state.selectedKnowledgePointIds = [];
            $("question-knowledge-new").value = "";
            $("question-tags").value = "";
            await loadDashboard();
            showToast("问题发布成功，已添加到问题列表");
            $("question-feed").scrollIntoView({ behavior: "smooth", block: "start" });
        } catch (error) {
            showToast(`发布问题失败：${error.message}`);
        } finally {
            if (submitButton) {
                submitButton.disabled = false;
            }
        }
    });

    $("question-feed").addEventListener("click", async event => {
        const item = event.target.closest("[data-question-id]");
        if (!item) {
            return;
        }
        try {
            await openQuestion(item.dataset.questionId);
        } catch (error) {
            showToast(`问题详情加载失败：${error.message}`);
        }
    });

    $("hot-question-card").addEventListener("click", async event => {
        const item = event.target.closest("[data-hot-question-id]");
        if (!item) {
            if (!state.hottestQuestions.length) {
                showToast("暂无最热问题");
            }
            return;
        }
        if (!item.dataset.hotQuestionId) {
            showToast("暂无最热问题");
            return;
        }
        await openQuestion(item.dataset.hotQuestionId);
    });

    $("top-answer-card").addEventListener("click", async () => {
        const topAnswer = state.topAnswers[0];
        if (!topAnswer?.questionId) {
            showToast("暂无高赞回答");
            return;
        }
        await openQuestion(topAnswer.questionId);
    });

    $("top-answer-list").addEventListener("click", async event => {
        const item = event.target.closest("[data-top-answer-question-id]");
        if (!item?.dataset.topAnswerQuestionId) {
            return;
        }
        try {
            await openQuestion(item.dataset.topAnswerQuestionId);
        } catch (error) {
            showToast(`高赞回答对应问题加载失败：${error.message}`);
        }
    });

    $("question-detail").addEventListener("click", async event => {
        const questionActionButton = event.target.closest("[data-question-action]");
        if (questionActionButton) {
            try {
                if (questionActionButton.dataset.questionAction === "edit") {
                    await updateSelectedQuestion();
                    showToast("问题修改成功");
                } else if (questionActionButton.dataset.questionAction === "delete") {
                    await deleteSelectedQuestion();
                    showToast("问题删除成功");
                }
            } catch (error) {
                showToast(`操作失败：${error.message}`);
            }
            return;
        }

        const cancelSupportButton = event.target.closest("[data-cancel-support-type]");
        if (cancelSupportButton) {
            cancelSupportButton.disabled = true;
            try {
                await cancelSupportTarget(cancelSupportButton.dataset.cancelSupportType, cancelSupportButton.dataset.targetId);
                showToast("已取消点赞");
            } catch (error) {
                cancelSupportButton.disabled = false;
                showToast(`取消点赞失败：${error.message}`);
            }
            return;
        }

        const supportButton = event.target.closest("[data-support-type]");
        if (!supportButton) {
            return;
        }

        supportButton.disabled = true;
        try {
            await supportTarget(supportButton.dataset.supportType, supportButton.dataset.targetId);
            showToast("问题点赞成功");
        } catch (error) {
            supportButton.disabled = false;
            showToast(`点赞失败：${error.message}`);
        }
    });

    $("answer-list").addEventListener("click", async event => {
        const cancelSupportButton = event.target.closest("[data-cancel-support-type]");
        if (cancelSupportButton) {
            cancelSupportButton.disabled = true;
            try {
                await cancelSupportTarget(cancelSupportButton.dataset.cancelSupportType, cancelSupportButton.dataset.targetId);
                showToast("已取消点赞");
            } catch (error) {
                cancelSupportButton.disabled = false;
                showToast(`取消点赞失败：${error.message}`);
            }
            return;
        }

        const supportButton = event.target.closest("[data-support-type]");
        if (supportButton) {
            supportButton.disabled = true;
            try {
                await supportTarget(supportButton.dataset.supportType, supportButton.dataset.targetId);
                showToast("点赞成功");
            } catch (error) {
                supportButton.disabled = false;
                showToast(`点赞失败：${error.message}`);
            }
            return;
        }

        const answerActionButton = event.target.closest("[data-answer-action]");
        if (answerActionButton) {
            try {
                if (answerActionButton.dataset.answerAction === "edit") {
                    await updateAnswer(answerActionButton.dataset.answerId);
                    showToast("回答修改成功");
                } else if (answerActionButton.dataset.answerAction === "delete") {
                    await deleteAnswer(answerActionButton.dataset.answerId);
                    showToast("回答删除成功");
                }
            } catch (error) {
                showToast(`回答操作失败：${error.message}`);
            }
            return;
        }

        const commentActionButton = event.target.closest("[data-comment-action]");
        if (commentActionButton) {
            try {
                if (commentActionButton.dataset.commentAction === "edit") {
                    await updateComment(commentActionButton.dataset.commentId);
                    showToast("评论修改成功");
                } else if (commentActionButton.dataset.commentAction === "delete") {
                    await deleteComment(commentActionButton.dataset.commentId);
                    showToast("评论删除成功");
                }
            } catch (error) {
                showToast(`评论操作失败：${error.message}`);
            }
            return;
        }

        const cancelReplyButton = event.target.closest("[data-cancel-reply]");
        if (cancelReplyButton) {
            const commentForm = cancelReplyButton.closest(".comment-form");
            resetCommentReply(commentForm);
            commentForm?.querySelector("textarea")?.focus();
            return;
        }

        const focusButton = event.target.closest("[data-comment-focus]");
        if (focusButton) {
            const commentForm = findCommentForm(focusButton.dataset.commentFocus);
            resetCommentReply(commentForm);
            commentForm?.querySelector("textarea")?.focus();
            return;
        }

        const commentItem = event.target.closest("[data-reply-comment-id]");
        if (commentItem) {
            activateCommentReply(commentItem);
        }
    });

    $("answer-list").addEventListener("submit", async event => {
        const commentForm = event.target.closest(".comment-form");
        if (!commentForm) {
            return;
        }
        event.preventDefault();
        if (!state.selectedQuestion?.id) {
            showToast("请先选择问题");
            return;
        }

        const payload = {
            targetType: "ANSWER",
            targetId: commentForm.dataset.answerId,
            parentCommentId: commentForm.elements.parentCommentId.value || null,
            authorId: commentForm.elements.authorId.value.trim(),
            authorName: commentForm.elements.authorName.value.trim(),
            content: commentForm.elements.content.value.trim()
        };

        try {
            const updatedQuestion = await api.post(`/api/questions/${state.selectedQuestion.id}/comments`, payload);
            state.selectedQuestion = updatedQuestion;
            renderQuestionDetail(updatedQuestion);
            renderAnswers(updatedQuestion);
            await loadDashboard();
            showToast(payload.parentCommentId ? "回复评论发布成功" : "评论发布成功");
        } catch (error) {
            showToast(`评论发布失败：${error.message}`);
        }
    });

    $("answer-form").addEventListener("submit", async event => {
        event.preventDefault();
        if (!state.selectedQuestion?.id) {
            showToast("请先选择问题");
            return;
        }

        const payload = {
            authorId: $("answer-author-id").value.trim(),
            authorName: $("answer-author-name").value.trim(),
            parentAnswerId: $("parent-answer-id").value || null,
            content: $("answer-content").value.trim()
        };

        try {
            const updatedQuestion = await api.post(`/api/questions/${state.selectedQuestion.id}/answers`, payload);
            state.selectedQuestion = updatedQuestion;
            $("answer-content").value = "";
            $("parent-answer-id").value = "";
            renderQuestionDetail(updatedQuestion);
            renderAnswers(updatedQuestion);
            await loadDashboard();
            showToast("回答发布成功");
        } catch (error) {
            showToast(`发布失败：${error.message}`);
        }
    });
}

async function init() {
    bindEvents();
    await loadDashboard();
}

init();
