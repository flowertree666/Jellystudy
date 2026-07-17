param(
    [string]$BaseUrl = "http://localhost:8082"
)

$ErrorActionPreference = "Stop"

function Invoke-JsonRequest {
    param(
        [string]$Method,
        [string]$Uri,
        [object]$Body = $null
    )

    if ($null -ne $Body) {
        $json = $Body | ConvertTo-Json -Depth 10
        return Invoke-RestMethod -Method $Method -Uri $Uri -ContentType "application/json" -Body $json
    }

    return Invoke-RestMethod -Method $Method -Uri $Uri
}

function Ensure-KnowledgePoint {
    param(
        [string]$Code,
        [string]$Name,
        [string]$CourseId,
        [string]$CourseName,
        [string]$Description,
        [int]$Difficulty,
        [string[]]$PrerequisiteIds = @()
    )

    $search = Invoke-RestMethod -Uri "$BaseUrl/api/knowledge-points/search?keyword=$([uri]::EscapeDataString($Name))"
    $matched = $search | Where-Object { $_.name -eq $Name } | Select-Object -First 1
    if ($null -ne $matched) {
        return $matched
    }

    return Invoke-JsonRequest -Method Post -Uri "$BaseUrl/api/knowledge-points" -Body @{
        code = $Code
        name = $Name
        courseId = $CourseId
        courseName = $CourseName
        description = $Description
        difficulty = $Difficulty
        prerequisiteIds = $PrerequisiteIds
    }
}

function Find-QuestionByTitle {
    param([string]$Title)
    $questions = Invoke-RestMethod -Uri "$BaseUrl/api/questions"
    return $questions | Where-Object { $_.title -eq $Title } | Select-Object -First 1
}

function Ensure-Question {
    param(
        [string]$Title,
        [string]$Content,
        [string]$AuthorId,
        [string]$AuthorName,
        [string[]]$KnowledgePointNames,
        [string[]]$Tags
    )

    $existing = Find-QuestionByTitle -Title $Title
    if ($null -ne $existing) {
        return $existing
    }

    return Invoke-JsonRequest -Method Post -Uri "$BaseUrl/api/questions" -Body @{
        title = $Title
        content = $Content
        authorId = $AuthorId
        authorName = $AuthorName
        courseId = ""
        courseName = ""
        knowledgePointNames = $KnowledgePointNames
        tags = $Tags
    }
}

function Add-Answer {
    param(
        [string]$QuestionId,
        [string]$AuthorId,
        [string]$AuthorName,
        [string]$Content,
        [string]$ParentAnswerId = $null
    )

    return Invoke-JsonRequest -Method Post -Uri "$BaseUrl/api/questions/$QuestionId/answers" -Body @{
        authorId = $AuthorId
        authorName = $AuthorName
        parentAnswerId = $ParentAnswerId
        content = $Content
    }
}

function Add-Comment {
    param(
        [string]$QuestionId,
        [string]$TargetType,
        [string]$TargetId,
        [string]$AuthorId,
        [string]$AuthorName,
        [string]$Content,
        [string]$ParentCommentId = $null
    )

    return Invoke-JsonRequest -Method Post -Uri "$BaseUrl/api/questions/$QuestionId/comments" -Body @{
        targetType = $TargetType
        targetId = $TargetId
        parentCommentId = $ParentCommentId
        authorId = $AuthorId
        authorName = $AuthorName
        content = $Content
    }
}

function Support-Target {
    param(
        [string]$QuestionId,
        [string]$TargetType,
        [string]$TargetId,
        [string]$UserId
    )

    return Invoke-JsonRequest -Method Post -Uri "$BaseUrl/api/questions/$QuestionId/supports" -Body @{
        targetType = $TargetType
        targetId = $TargetId
        userId = $UserId
    }
}

$kpMicroservice = Ensure-KnowledgePoint -Code "MS-001" -Name "Microservice" -CourseId "SE-001" -CourseName "Software Engineering" -Description "Microservice architecture basics." -Difficulty 3
$kpRedis = Ensure-KnowledgePoint -Code "MS-002" -Name "Redis" -CourseId "SE-001" -CourseName "Software Engineering" -Description "Redis cache and data structures." -Difficulty 3
$kpRabbit = Ensure-KnowledgePoint -Code "MS-003" -Name "RabbitMQ" -CourseId "SE-001" -CourseName "Software Engineering" -Description "RabbitMQ messaging and queueing." -Difficulty 3
$kpTrace = Ensure-KnowledgePoint -Code "MS-004" -Name "Distributed Tracing" -CourseId "SE-001" -CourseName "Software Engineering" -Description "Distributed tracing and observability." -Difficulty 4

$questionArchitecture = Ensure-Question `
    -Title "微服务项目中 Redis 和 RabbitMQ 应该如何分工？" `
    -Content "请结合缓存、消息解耦、系统吞吐和一致性场景说明 Redis 与 RabbitMQ 在微服务中的职责分工。" `
    -AuthorId "u-student-a" `
    -AuthorName "学生甲" `
    -KnowledgePointNames @("Microservice", "Redis", "RabbitMQ") `
    -Tags @("microservice", "redis", "rabbitmq")

$questionTracing = Ensure-Question `
    -Title "为什么微服务系统要做分布式链路追踪？" `
    -Content "请解释链路追踪在排查慢接口、定位异常和调用分析中的作用。" `
    -AuthorId "u-student-b" `
    -AuthorName "学生乙" `
    -KnowledgePointNames @("Distributed Tracing", "Microservice") `
    -Tags @("trace", "observability")

$questionDebate = Ensure-Question `
    -Title "大学生该不该考研？" `
    -Content "请从就业、学术提升、时间成本和个人规划角度展开讨论。" `
    -AuthorId "u-student-c" `
    -AuthorName "学生丙" `
    -KnowledgePointNames @("Microservice") `
    -Tags @("debate", "career")

$architectureAnswer = Add-Answer -QuestionId $questionArchitecture.id -AuthorId "u-helper-a" -AuthorName "助教甲" -Content "Redis 更适合高频缓存、会话共享和热点数据读取；RabbitMQ 更适合异步削峰、任务解耦和可靠消息投递。"
$traceAnswer = Add-Answer -QuestionId $questionTracing.id -AuthorId "u-helper-b" -AuthorName "助教乙" -Content "分布式链路追踪可以把一次请求跨多个服务的调用串起来，帮助开发者快速定位慢点和异常传播路径。"
$debateSupport = Add-Answer -QuestionId $questionDebate.id -AuthorId "u-debate-support" -AuthorName "SupportSpeaker" -Content "[SUPPORT] I think university students should consider graduate study because it deepens expertise and expands career opportunities."
$debateOppose = Add-Answer -QuestionId $questionDebate.id -AuthorId "u-debate-oppose" -AuthorName "OpposeSpeaker" -Content "[OPPOSE] I think university students should make a pragmatic choice instead of treating graduate study as the default path."

Add-Comment -QuestionId $questionArchitecture.id -TargetType "QUESTION" -TargetId $questionArchitecture.id -AuthorId "u-reviewer-a" -AuthorName "评论员甲" -Content "这个问题很适合结合项目实践来回答。"
Add-Comment -QuestionId $questionDebate.id -TargetType "ANSWER" -TargetId $debateSupport.answers[0].answerId -AuthorId "u-reviewer-b" -AuthorName "评论员乙" -Content "正方观点可以再补充就业门槛变化这一点。"

Support-Target -QuestionId $questionArchitecture.id -TargetType "QUESTION" -TargetId $questionArchitecture.id -UserId "u-like-1"
Support-Target -QuestionId $questionArchitecture.id -TargetType "ANSWER" -TargetId $architectureAnswer.answers[0].answerId -UserId "u-like-2"
Support-Target -QuestionId $questionDebate.id -TargetType "ANSWER" -TargetId $debateSupport.answers[0].answerId -UserId "u-like-3"
Support-Target -QuestionId $questionDebate.id -TargetType "ANSWER" -TargetId $debateOppose.answers[0].answerId -UserId "u-like-4"

$generatedTopicChildren = Invoke-JsonRequest -Method Post -Uri "$BaseUrl/api/topic-tree/$($kpMicroservice.id)/children/generate"
$oppositionAnalysis = Invoke-JsonRequest -Method Post -Uri "$BaseUrl/api/opposition/questions/$($questionDebate.id)/analyze"
$oppositionSummary = Invoke-RestMethod -Uri "$BaseUrl/api/opposition/questions/$($questionDebate.id)/summary"
$growthSummary = Invoke-RestMethod -Uri "$BaseUrl/api/growth/users/u-student-c/summary"

[PSCustomObject]@{
    ArchitectureQuestionId = $questionArchitecture.id
    TraceQuestionId = $questionTracing.id
    DebateQuestionId = $questionDebate.id
    TopicTreeChildrenGenerated = ($generatedTopicChildren | Measure-Object).Count
    OppositionDetected = $oppositionAnalysis.opposition
    GrowthPointsForDebateAuthor = $growthSummary.totalPoints
} | ConvertTo-Json -Depth 6 | Write-Output
