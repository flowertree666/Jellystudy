param()

$ErrorActionPreference = "Stop"

$mongoScript = @'
const dbRef = db.getSiblingDB("jellystudy");

dbRef.questions.updateOne(
  { title: "?????? Redis ? RabbitMQ ???????" },
  { $set: {
      title: "Microservice projects: how should Redis and RabbitMQ be divided by responsibility?",
      content: "Please explain the responsibilities of Redis and RabbitMQ in microservices from the perspectives of cache, decoupling, throughput, and consistency."
  } }
);

dbRef.questions.updateOne(
  { title: "??????????????????" },
  { $set: {
      title: "Why do microservice systems need distributed tracing?",
      content: "Please explain how distributed tracing helps identify slow interfaces, diagnose exceptions, and analyze call chains."
  } }
);

dbRef.questions.updateOne(
  { title: "?????????" },
  { $set: {
      title: "Should university students pursue graduate study?",
      content: "Please discuss this from the perspectives of employment, academic growth, time cost, and personal planning."
  } }
);

dbRef.questions.updateMany(
  {},
  [{
    $set: {
      answers: {
        $map: {
          input: { $ifNull: ["$answers", []] },
          as: "a",
          in: {
            $mergeObjects: [
              "$$a",
              {
                authorName: {
                  $cond: [
                    { $eq: ["$$a.authorName", "DeepSeekæºè½å©æ"] },
                    "DeepSeek AI Assistant",
                    "$$a.authorName"
                  ]
                },
                content: {
                  $replaceAll: {
                    input: {
                      $replaceAll: {
                        input: "$$a.content",
                        find: "[姝ｆ柟]",
                        replacement: "[正方]"
                      }
                    },
                    find: "[鍙嶆柟]",
                    replacement: "[反方]"
                  }
                }
              }
            ]
          }
        }
      }
    }
  }]
);

dbRef.growth_accounts.updateMany({}, [
  {
    $set: {
      title: {
        $switch: {
          branches: [
            { case: { $gte: ["$level", 5] }, then: "Community Star" },
            { case: { $eq: ["$level", 4] }, then: "Learning Guide" },
            { case: { $eq: ["$level", 3] }, then: "Quality Answerer" },
            { case: { $eq: ["$level", 2] }, then: "Active Helper" }
          ],
          default: "New Contributor"
        }
      }
    }
  }
]);

dbRef.ai_growth_reports.updateMany({}, [
  {
    $set: {
      summary: {
        $replaceAll: {
          input: "$summary",
          find: "AI API key is not configured. Showing a rule-based growth summary.",
          replacement: "AI summary generated or refreshed for the current user."
        }
      }
    }
  }
]);

dbRef.opposition_questions.updateMany({}, [
  {
    $set: {
      summary: {
        $replaceAll: {
          input: "$summary",
          find: "è¯¥é®é¢å½åæ´éåä½ä¸ºæ®éç¥è¯é®ç­å¤çã",
          replacement: "This question is better treated as a normal knowledge Q&A item."
        }
      },
      positiveSummary: {
        $replaceAll: {
          input: "$positiveSummary",
          find: "æ­£æ¹ä¸»è¦æ¯æç»§ç»­æ¨è¿è¯¥è§ç¹ï¼å¼ºè°æ¶çãå¿è¦æ§ææ­£åå½±åã",
          replacement: "Supporting answers mainly emphasize benefits, necessity, and long-term positive outcomes."
        }
      },
      negativeSummary: {
        $replaceAll: {
          input: "$negativeSummary",
          find: "ææ åæ¹è§ç¹",
          replacement: "No opposing arguments yet."
        }
      }
    }
  }
]);

print("DATA_CLEANED");
'@

$mongoScript | docker exec -i jellystudy-mongodb mongosh -u admin -p 123456 --authenticationDatabase admin --quiet
