(function () {
  const TEXT = {
    growthTab: "\u6210\u957f\u4e2d\u5fc3",
    eyebrow: "\u6210\u957f\u4e2d\u5fc3",
    title: "\u77e5\u8bc6\u6210\u957f\u4e2d\u5fc3",
    lead: "\u4ece\u6210\u957f\u8bb0\u5f55\u3001\u5fae\u7ae0\u3001\u4efb\u52a1\u548c\u77e5\u8bc6\u6811\u63a8\u8350\u4e2d\uff0c\u7ec4\u5efa\u4f60\u7684\u5b66\u4e60\u8def\u5f84\u3002",
    load: "\u67e5\u8be2\u6210\u957f",
    rebuild: "\u91cd\u65b0\u751f\u6210 AI \u62a5\u544a",
    totalPoints: "\u603b\u79ef\u5206",
    level: "\u6210\u957f\u7b49\u7ea7",
    titleLabel: "\u6210\u957f\u79f0\u53f7",
    activeDays: "\u6d3b\u8dc3\u5929\u6570",
    aiReport: "AI \u6210\u957f\u62a5\u544a",
    aiReportSub: "\u57fa\u4e8e\u793e\u533a\u884c\u4e3a\u81ea\u52a8\u751f\u6210",
    focus: "\u5b66\u4e60\u805a\u7126\u5efa\u8bae",
    focusSub: "\u628a\u6210\u957f\u884c\u4e3a\u81ea\u7136\u6620\u5c04\u5230\u77e5\u8bc6\u6811",
    recommend: "\u63a8\u8350\u77e5\u8bc6\u70b9",
    recommendSub: "\u6839\u636e\u6210\u957f\u8bb0\u5f55\u4e0e\u6d4f\u89c8\u5386\u53f2\u63a8\u8350",
    records: "\u6210\u957f\u8bb0\u5f55",
    recordsSub: "\u6700\u8fd1 10 \u6761\u6210\u957f\u6d41\u6c34",
    treePreview: "\u63a8\u8350\u77e5\u8bc6\u6811\u9884\u89c8",
    openTree: "\u8fdb\u5165\u8bdd\u9898\u6811\u89c6\u56fe",
    childNodes: "\u5f53\u524d\u77e5\u8bc6\u70b9\u5b50\u8282\u70b9",
    relatedQuestions: "\u76f8\u5173\u95ee\u9898\u63a8\u8350",
    tasks: "\u6210\u957f\u4efb\u52a1",
    badges: "\u5fae\u7ae0\u4e0e\u6210\u5c31",
    leaderboard: "\u6210\u957f\u6392\u884c\u699c",
    summary: "\u4e92\u52a9\u6570\u636e\u6982\u89c8",
    userIdLabel: "\u7528\u6237 ID",
    currentRecommend: "\u5f53\u524d\u63a8\u8350",
    course: "\u8bfe\u7a0b",
    reason: "\u63a8\u8350\u539f\u56e0",
    unlocked: "\u5df2\u89e3\u9501",
    progress: "\u8fdb\u5ea6",
    noReport: "\u8bf7\u5148\u52a0\u8f7d\u6210\u957f\u7528\u6237\u3002",
    noFocus: "\u6682\u65e0\u805a\u7126\u5efa\u8bae\u3002",
    noRecommend: "\u6682\u65e0\u63a8\u8350\u77e5\u8bc6\u70b9\u3002",
    noRecords: "\u6682\u65e0\u6210\u957f\u8bb0\u5f55\u3002",
    noSelected: "\u70b9\u51fb\u63a8\u8350\u77e5\u8bc6\u70b9\u540e\uff0c\u8fd9\u91cc\u4f1a\u663e\u793a\u5b83\u7684\u6811\u9884\u89c8\u3002",
    noChildren: "\u8be5\u77e5\u8bc6\u70b9\u6682\u65e0\u5b50\u8282\u70b9\u3002",
    noRelated: "\u6682\u65e0\u76f8\u5173\u95ee\u9898\u3002",
    noTasks: "\u6682\u65e0\u6210\u957f\u4efb\u52a1\u3002",
    noBadges: "\u6682\u65e0\u5fae\u7ae0\u6570\u636e\u3002",
    noRank: "\u6682\u65e0\u6392\u884c\u699c\u6570\u636e\u3002",
    ask: "\u63d0\u95ee",
    answer: "\u56de\u7b54",
    like: "\u83b7\u8d5e",
    comment: "\u8bc4\u8bba"
  };

  const TASK_TYPE = { DAILY: "\u6bcf\u65e5", WEEKLY: "\u6bcf\u5468" };
  const TASK_STATUS = { COMPLETED: "\u5df2\u5b8c\u6210", IN_PROGRESS: "\u8fdb\u884c\u4e2d" };
  const BADGE_NAME = {
    "Question Starter": "\u63d0\u95ee\u542f\u822a\u8005",
    "Helpful Answerer": "\u7b54\u7591\u80fd\u624b",
    "Quality Contributor": "\u4f18\u8d28\u5171\u5efa\u8005",
    "Rising Star": "\u6210\u957f\u65b0\u661f",
    "New Contributor": "\u65b0\u624b\u8d21\u732e\u8005",
    "Community Star": "\u793e\u533a\u4e4b\u661f",
    "Learning Guide": "\u5b66\u4e60\u9886\u822a\u8005",
    "Quality Answerer": "\u4f18\u8d28\u7b54\u4e3b",
    "Active Helper": "\u6d3b\u8dc3\u4e92\u52a9\u8005"
  };
  const BADGE_DESC = {
    "Create 1 question": "\u53d1\u5e03 1 \u4e2a\u95ee\u9898",
    "Answer 5 questions": "\u56de\u7b54 5 \u4e2a\u95ee\u9898",
    "Receive 10 likes": "\u83b7\u5f97 10 \u4e2a\u70b9\u8d5e",
    "Reach 20 growth points": "\u7d2f\u8ba1\u83b7\u5f97 20 \u70b9\u6210\u957f\u503c"
  };
  const TASK_NAME = {
    "Answer 2 questions today": "\u4eca\u65e5\u56de\u7b54 2 \u4e2a\u95ee\u9898",
    "Receive 5 likes this week": "\u672c\u5468\u83b7\u5f97 5 \u4e2a\u70b9\u8d5e"
  };

  function text(id, value) {
    const el = document.getElementById(id);
    if (el) el.textContent = value;
  }

  function findCardHeading(containerId, heading) {
    const host = document.getElementById(containerId);
    if (!host) return;
    const card = host.closest('.side-card');
    if (!card) return;
    const h3 = card.querySelector('h3');
    if (h3) h3.textContent = heading;
  }

  function findSectionHeading(containerId, heading, subheading) {
    const host = document.getElementById(containerId);
    if (!host) return;
    const head = host.previousElementSibling;
    if (!head || !head.classList.contains('section-head')) return;
    const h3 = head.querySelector('h3');
    const span = head.querySelector('span');
    if (h3) h3.textContent = heading;
    if (span && subheading) span.textContent = subheading;
  }

  function escapeHtml(value) {
    return String(value ?? '')
      .replaceAll('&', '&amp;')
      .replaceAll('<', '&lt;')
      .replaceAll('>', '&gt;')
      .replaceAll('"', '&quot;')
      .replaceAll("'", '&#39;');
  }

  function renderTaskList() {
    const host = document.getElementById('growth-task-list');
    const tasks = window.state?.growthTasks || [];
    if (!host) return;
    if (!tasks.length) {
      host.innerHTML = `<div class="empty-state compact-empty">${TEXT.noTasks}</div>`;
      return;
    }
    host.innerHTML = tasks.map((task) => `
      <article class="growth-task-item">
        <strong>${escapeHtml(TASK_NAME[task.taskName] || task.taskName || '')}</strong>
        <span>${TASK_TYPE[task.taskType] || task.taskType || ''} / ${task.currentValue}/${task.targetValue}</span>
        <p>\u5956\u52b1 ${task.rewardPoints} \u5206 / \u72b6\u6001 ${TASK_STATUS[task.status] || task.status || ''}</p>
      </article>
    `).join('');
  }

  function renderBadgeList() {
    const host = document.getElementById('growth-badge-list');
    const badges = window.state?.growthBadges || [];
    if (!host) return;
    if (!badges.length) {
      host.innerHTML = `<div class="empty-state compact-empty">${TEXT.noBadges}</div>`;
      return;
    }
    host.querySelectorAll('*').forEach(() => {});
    host.innerHTML = badges.map((badge) => `
      <article class="growth-badge-item ${badge.unlocked ? 'unlocked' : 'locked'}">
        <div class="badge-medallion"><div class="badge-art">${window.badgeArt ? window.badgeArt(badge) : ''}</div><div class="badge-shine"></div></div>
        <div class="badge-body">
          <strong>${escapeHtml(BADGE_NAME[badge.badgeName] || badge.badgeName || '')}</strong>
          <span>${escapeHtml(BADGE_DESC[badge.badgeDescription] || badge.badgeDescription || '')}</span>
          <p>${badge.unlocked ? TEXT.unlocked : `${TEXT.progress} ${badge.progress}/${badge.target}`}</p>
        </div>
      </article>
    `).join('');
  }

  function renderLeaderboard() {
    const host = document.getElementById('growth-leaderboard-list');
    const rows = window.state?.growthLeaderboard || [];
    if (!host) return;
    if (!rows.length) {
      host.innerHTML = `<div class="empty-state compact-empty">${TEXT.noRank}</div>`;
      return;
    }
    host.innerHTML = rows.map((item) => `
      <article class="growth-rank-item">
        <strong>#${item.rank} ${escapeHtml(item.userName || item.userId || '')}</strong>
        <span>${escapeHtml(item.title || '')}</span>
        <p>${item.totalPoints} \u5206 / Lv.${item.level} / ${TEXT.answer} ${item.answerCreatedCount} / ${TEXT.like} ${item.likedAnswerCount}</p>
      </article>
    `).join('');
  }

  function renderGrowthSummary() {
    const summary = window.state?.growthSummary;
    if (!summary) {
      const empty = `<div class="empty-state">${TEXT.noReport}</div>`;
      const emptyCompact = `<div class="empty-state compact-empty">${TEXT.noRecords}</div>`;
      const noFocus = `<div class="empty-state">${TEXT.noFocus}</div>`;
      text('growth-total-points', '0');
      text('growth-level', 'Lv.1');
      text('growth-title', '\u65b0\u624b\u8d21\u732e\u8005');
      text('growth-active-days', '0');
      const report = document.getElementById('growth-ai-report');
      const focus = document.getElementById('growth-learning-focus');
      const records = document.getElementById('growth-record-list');
      const summaryBox = document.getElementById('growth-activity-summary');
      if (report) report.innerHTML = empty;
      if (focus) focus.innerHTML = noFocus;
      if (records) records.innerHTML = emptyCompact;
      if (summaryBox) summaryBox.innerHTML = '';
      return;
    }
    text('growth-total-points', String(summary.totalPoints ?? 0));
    text('growth-level', `Lv.${summary.level ?? 1}`);
    text('growth-title', summary.title || '\u65b0\u624b\u8d21\u732e\u8005');
    text('growth-active-days', String(summary.activeDays ?? 0));
    const report = document.getElementById('growth-ai-report');
    const focus = document.getElementById('growth-learning-focus');
    const records = document.getElementById('growth-record-list');
    const metrics = document.getElementById('growth-activity-summary');
    if (report) {
      report.innerHTML = `
        <div class="growth-report-section"><span class="growth-report-label">AI \u603b\u7ed3</span><p>${escapeHtml(summary.aiSummary || TEXT.noReport)}</p></div>
        <div class="growth-report-section"><span class="growth-report-label">\u4f18\u52bf\u5206\u6790</span><p>${escapeHtml(summary.advantageAnalysis || TEXT.noReport)}</p></div>
        <div class="growth-report-section"><span class="growth-report-label">\u6539\u8fdb\u5efa\u8bae</span><p>${escapeHtml(summary.improvementAdvice || TEXT.noReport)}</p></div>
      `;
    }
    if (focus) {
      focus.innerHTML = `<div class="growth-report-section"><span class="growth-report-label">${TEXT.growthFocusTitle}</span><p>${escapeHtml(summary.learningFocus || TEXT.noFocus)}</p></div>`;
    }
    if (records) {
      const rows = summary.recentRecords || [];
      records.innerHTML = rows.length
        ? rows.map((record) => `
            <article class="growth-record-item">
              <strong>${escapeHtml(record.eventType || '')}</strong>
              <span>+${record.pointsDelta} \u5206</span>
              <p>${escapeHtml(record.description || '')}</p>
              <small>${escapeHtml(record.createdAt || '')}</small>
            </article>
          `).join('')
        : `<div class="empty-state compact-empty">${TEXT.noRecords}</div>`;
    }
    if (metrics) {
      metrics.innerHTML = `
        <div class="growth-mini-metric"><span>${TEXT.ask}</span><strong>${summary.questionCreatedCount ?? 0}</strong></div>
        <div class="growth-mini-metric"><span>${TEXT.answer}</span><strong>${summary.answerCreatedCount ?? 0}</strong></div>
        <div class="growth-mini-metric"><span>${TEXT.like}</span><strong>${summary.likedAnswerCount ?? 0}</strong></div>
        <div class="growth-mini-metric"><span>${TEXT.comment}</span><strong>${summary.commentCount ?? 0}</strong></div>
      `;
    }
  }

  function renderRecommendationPreview() {
    const selected = window.state?.growthSelectedRecommendation;
    const preview = document.getElementById('growth-selected-knowledge-point');
    const children = document.getElementById('growth-topic-children-list');
    const related = document.getElementById('growth-related-question-list');
    if (preview) {
      preview.innerHTML = selected
        ? `
            <div class="growth-mini-metric"><span>${TEXT.currentRecommend}</span><strong>${escapeHtml(selected.knowledgePointName || '')}</strong></div>
            <div class="growth-mini-metric"><span>${TEXT.course}</span><strong>${escapeHtml(selected.courseName || TEXT.noKp)}</strong></div>
            <div class="growth-mini-metric"><span>${TEXT.reason}</span><strong>${escapeHtml(selected.recommendationReason || '')}</strong></div>
          `
        : `<div class="empty-state compact-empty">${TEXT.noSelected}</div>`;
    }
    if (children) {
      const nodes = window.state?.growthTopicChildren || [];
      children.innerHTML = nodes.length
        ? nodes.map((node) => `
            <button class="mini-question" type="button">
              <strong>${escapeHtml(node.knowledgePointName || '')}</strong>
              <span>\u5c42\u7ea7 ${node.depth} / \u6392\u5e8f ${node.sortOrder}</span>
            </button>
          `).join('')
        : `<div class="empty-state compact-empty">${TEXT.noChildren}</div>`;
    }
    if (related) {
      const rows = window.state?.growthRelatedQuestions || [];
      related.innerHTML = rows.length
        ? rows.map((question) => `
            <button class="mini-question" type="button">
              <strong>${escapeHtml(question.title || '')}</strong>
              <span>${question.stats?.answerCount ?? 0} \u4e2a\u56de\u7b54 / \u70ed\u5ea6 ${question.stats?.hotScore ?? 0}</span>
            </button>
          `).join('')
        : `<div class="empty-state compact-empty">${TEXT.noRelated}</div>`;
    }
  }

  function patchStructure() {
    text('growth-tab', TEXT.growthTab);
    const hero = document.querySelector('#growth-view .growth-hero');
    if (hero) {
      const eyebrow = hero.querySelector('.eyebrow');
      const title = hero.querySelector('h2');
      const lead = hero.querySelector('.growth-hero-copy');
      if (eyebrow) eyebrow.textContent = TEXT.eyebrow;
      if (title) title.textContent = TEXT.title;
      if (lead) lead.textContent = TEXT.lead;
    }
    const form = document.querySelector('#growth-view .growth-user-form');
    if (form) {
      const label = form.querySelector('label');
      if (label) label.textContent = TEXT.userIdLabel;
    }
    const buttonLoad = document.getElementById('growth-load-btn');
    if (buttonLoad) buttonLoad.textContent = TEXT.load;
    const buttonRebuild = document.getElementById('growth-rebuild-btn');
    if (buttonRebuild) buttonRebuild.textContent = TEXT.rebuild;
    const stats = document.querySelectorAll('#growth-view .growth-summary-grid .growth-stat-card span');
    if (stats[0]) stats[0].textContent = TEXT.totalPoints;
    if (stats[1]) stats[1].textContent = TEXT.level;
    if (stats[2]) stats[2].textContent = TEXT.titleLabel;
    if (stats[3]) stats[3].textContent = TEXT.activeDays;
    findSectionHeading('growth-ai-report', TEXT.aiReport, TEXT.aiReportSub);
    findSectionHeading('growth-learning-focus', TEXT.focus, TEXT.focusSub);
    findSectionHeading('growth-recommendation-list', TEXT.recommend, TEXT.recommendSub);
    findSectionHeading('growth-record-list', TEXT.records, TEXT.recordsSub);
    findCardHeading('growth-selected-knowledge-point', TEXT.treePreview);
    findCardHeading('growth-topic-children-list', TEXT.childNodes);
    findCardHeading('growth-related-question-list', TEXT.relatedQuestions);
    findCardHeading('growth-task-list', TEXT.tasks);
    findCardHeading('growth-badge-list', TEXT.badges);
    findCardHeading('growth-leaderboard-list', TEXT.leaderboard);
    findCardHeading('growth-activity-summary', TEXT.summary);
    text('growth-open-topic-tree-btn', TEXT.openTree);
  }

  function rerender() {
    patchStructure();
    renderGrowthSummary();
    renderTaskList();
    renderBadgeList();
    renderLeaderboard();
    renderRecommendationPreview();
  }

  window.addEventListener('DOMContentLoaded', () => {
    rerender();
    const observer = new MutationObserver(() => rerender());
    observer.observe(document.getElementById('growth-view') || document.body, { childList: true, subtree: true });
  }, { once: true });
})();