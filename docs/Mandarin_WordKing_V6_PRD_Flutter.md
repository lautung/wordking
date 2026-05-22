# Mandarin WordKing V6 PRD — Flutter 中文背词 App

> 版本：V6 Markdown Edition  
> 产品方向：面向美国、欧洲等非中文母语用户的 Flutter 中文背词与练习工具  
> 参考方向：国内背英文 App 的任务式背词、复习巩固、智能抗遗忘、随身听、听写、AI 学习助手等产品机制  
> PRD 语言：中文，供产品、设计、研发团队使用  
> 用户界面语言：English-first，中文只作为学习内容出现  

---

## 1. 产品概述

### 1.1 产品名称

**Mandarin WordKing**

备选名称：

- Chinese WordKing
- Mandarin Recite
- Hanzi Wordbook
- Mandarin Mastery

### 1.2 产品定位

Mandarin WordKing 是一款使用 Flutter 开发的移动端优先中文学习 App，面向零基础或初中级中文学习者，帮助用户通过每日背词、智能复习、听写、随身听、字形写字、成语学习和 AI 练习，建立稳定的中文词汇、听力、拼音、声调和汉字识别能力。

### 1.3 一句话定位

> A daily Mandarin vocabulary and practice app for beginners, combining wordbooks, smart review, dictation, audio listening, handwriting, idioms, and AI coaching.

中文解释：

> 一款面向外国用户的中文背词工具，通过词书、每日计划、智能复习、听写、随身听、字形写字、成语词典和 AI 学习助手，帮助用户持续学习中文。

### 1.4 产品核心原则

1. **English-first UI**  
   界面语言必须以英文为主，不能让不懂中文的用户被中文菜单阻挡。

2. **Chinese as learning content**  
   中文只作为学习对象出现，每个中文内容必须配套拼音、英文释义、发音和上下文。

3. **Daily task loop first**  
   产品主线不是内容浏览，而是每日学习任务：Learn → Review → Practice → Stats。

4. **Tool over content feed**  
   本产品优先是背词工具，不是文化内容社区。Explore 只是增强模块。

5. **Mandarin-specific practice**  
   中文学习必须覆盖拼音、声调、汉字、字形、笔顺、听写、成语，而不是简单复制英语背词逻辑。

---

## 2. 目标用户

### 2.1 核心用户

| 用户类型 | 描述 | 核心需求 |
|---|---|---|
| 零基础学习者 | 不认识汉字，可能只知道 ni hao | 需要英文界面、拼音、发音、简单词汇 |
| HSK 初级学习者 | 准备 HSK 1-3 | 需要标准词书、每日计划、复习机制 |
| 旅行中文学习者 | 准备去中国旅游 | 需要实用词句、听力、场景短语 |
| 中文兴趣学习者 | 对中国文化、成语、汉字感兴趣 | 需要轻量文化解释和字形学习 |
| 自律型背词用户 | 喜欢打卡、数据、目标感 | 需要统计、提醒、连续学习机制 |

### 2.2 地区重点

- 美国
- 加拿大
- 英国
- 法国
- 德国
- 西班牙
- 意大利
- 北欧国家
- 澳大利亚

### 2.3 用户痛点

1. 中文界面看不懂，导致学习 App 门槛过高。
2. 汉字、拼音、声调、意思之间的关系难以建立。
3. 背完词容易忘，没有有效复习机制。
4. 很多中文学习产品过度课程化，缺少每日任务感。
5. 学了词不会听、不会写、不会在句子里用。
6. 没有清晰数据反馈，不知道自己是否进步。
7. 缺少提醒机制，容易中断学习。

---

## 3. 产品目标

### 3.1 MVP 目标

在第一版中完成一个可用的中文背词闭环：

1. 用户可选择词书。
2. 用户可设置每日背词数。
3. 用户每天可学习新词。
4. 用户可复习到期词。
5. 用户可进行听写、随身听、拼音和汉字练习。
6. 用户可查看学习数据。
7. 用户可设置学习提醒。
8. 用户可使用 AI 进行基础口语、听力和造句辅助。

### 3.2 产品成功指标

| 指标 | 目标 |
|---|---|
| D1 留存 | ≥ 35% |
| D7 留存 | ≥ 15% |
| 每日任务完成率 | ≥ 45% |
| 提醒开启率 | ≥ 30% |
| 日均学习词数 | ≥ 15 |
| 日均复习完成率 | ≥ 50% |
| 听写功能使用率 | ≥ 20% |
| 随身听使用率 | ≥ 15% |
| 7 日连续学习用户占比 | ≥ 10% |

---

## 4. 产品形态

### 4.1 技术形态

- Flutter 移动端优先
- 支持 Android
- 支持 iOS
- 支持 Flutter Web 作为补充
- 后端建议使用 REST API 或 GraphQL
- 数据库建议 PostgreSQL / MySQL
- 本地缓存建议 SQLite / Isar / Hive
- 音频缓存支持离线播放

### 4.2 端侧优先级

| 平台 | 优先级 | 说明 |
|---|---|---|
| Android | P0 | 全球安卓用户覆盖广，适合先发 |
| iOS | P0 | 欧美用户重要平台 |
| Flutter Web | P1 | 用于官网体验、管理后台或轻量学习 |
| Tablet | P2 | 后续适配 |

---

## 5. 信息架构

### 5.1 底部导航

产品底部使用 5 个主 Tab：

| Tab | 英文名称 | 作用 |
|---|---|---|
| 1 | Learn | 每日背词主入口 |
| 2 | Practice | 练习巩固 |
| 3 | AI | AI 学习助手 |
| 4 | Explore | 拓展阅读、文化、对话 |
| 5 | Me | 数据、提醒、设置 |

### 5.2 页面层级

```text
App
├── Onboarding
│   ├── Language Level
│   ├── Learning Goal
│   ├── Wordbook Selection
│   ├── Daily Goal Setup
│   └── Reminder Setup
├── Learn
│   ├── Learn Home
│   ├── Word Learning Session
│   ├── Review Session
│   ├── Wordbook Detail
│   ├── Listen Mode
│   └── Search Dictionary
├── Practice
│   ├── Mistake Review
│   ├── Dictation
│   ├── Tone Practice
│   ├── Pinyin Practice
│   ├── Character Writing
│   ├── Radical Practice
│   ├── Sentence Practice
│   └── Idiom Practice
├── AI
│   ├── Speaking Coach
│   ├── Listening Lab
│   ├── Sentence Builder
│   ├── Grammar Guide
│   ├── Character Coach
│   ├── Idiom Explainer
│   └── Travel Dialogue
├── Explore
│   ├── Short Readings
│   ├── Culture Bites
│   ├── City Dialogues
│   ├── Idiom Stories
│   └── Travel Chinese
└── Me
    ├── Stats
    ├── Study Calendar
    ├── Reminder Settings
    ├── Daily Goal Settings
    ├── Wordbook Settings
    ├── Favorites
    ├── Membership
    └── Help & Feedback
```

---

## 6. 核心用户路径

### 6.1 新用户首次使用路径

1. 进入 App。
2. 选择母语或界面语言，默认 English。
3. 选择中文水平：
   - I know zero Chinese
   - I know pinyin
   - I know some words
   - I am preparing for HSK
4. 选择学习目标：
   - Daily Chinese
   - HSK
   - Travel Chinese
   - Characters & Writing
   - Culture & Idioms
5. 选择词书：
   - HSK 1
   - HSK 2
   - Travel Chinese
   - Daily Life Chinese
6. 设置每日背词数：
   - 10
   - 20
   - 30
   - 50
   - Custom
7. 设置学习提醒：
   - Morning
   - Lunch break
   - Evening
   - Custom time
8. 进入 Learn Home。

### 6.2 每日学习路径

1. 打开 App。
2. 查看今日任务：
   - Learn new words
   - Review due words
3. 点击 Learn。
4. 完成词卡学习。
5. 完成小测。
6. 进入 Review。
7. 做智能复习。
8. 查看今日数据。
9. 完成打卡。

### 6.3 碎片学习路径

1. 打开 Listen Mode。
2. 选择今日词 / 难词 / 收藏词。
3. 后台播放中文、拼音和英文释义。
4. 用户通勤、走路、睡前可听。
5. 播放记录进入统计。

### 6.4 写字练习路径

1. 进入 Practice。
2. 点击 Character Writing。
3. 选择今日新字或难字。
4. 查看字形拆解、偏旁、笔顺。
5. 用户描红或手写。
6. 系统识别笔顺和字形准确度。
7. 写字数据进入统计。

---

## 7. 功能需求

## 7.1 Learn Home 首页

### 7.1.1 目标

首页是每日学习任务中心，让用户明确知道今天要背多少词、复习多少词、已经坚持几天、当前词书进度如何。

### 7.1.2 页面元素

| 模块 | 内容 |
|---|---|
| Search Bar | Search Chinese, pinyin, or English |
| Streak Card | Learning streak: 21 days |
| Data Summary | Seen / Learned / Mastered |
| Current Wordbook | HSK 1 / Travel Chinese / Daily Chinese |
| Progress Bar | 434 / 570 words |
| Main CTA | Learn 20 Words |
| Review CTA | Review 35 Words |
| Quick Tools | Listen Mode, Wordbook, Speed Review, Dictation, Character Writing |
| Reminder Banner | Study reminder status |
| Bottom Nav | Learn / Practice / AI / Explore / Me |

### 7.1.3 交互规则

1. 点击 Search Bar 进入查词页。
2. 点击当前词书卡片进入词书详情。
3. 点击 Learn 进入新词学习 Session。
4. 点击 Review 进入复习 Session。
5. 点击 Quick Tools 跳转对应工具。
6. 若今日任务完成，主 CTA 改为 “Practice More”。
7. 若用户连续学习中断，显示恢复提示。

### 7.1.4 状态

| 状态 | 页面表现 |
|---|---|
| 新用户无词书 | 显示 Choose your first wordbook |
| 今日未开始 | 显示 Learn X Words / Review Y Words |
| 今日进行中 | 显示完成进度 |
| 今日已完成 | 显示 Completed Today |
| 有过期复习 | Review CTA 高亮 |
| 未开启提醒 | 显示 Set reminder banner |

---

## 7.2 Word Learning Session 背词流程

### 7.2.1 目标

让用户通过卡片式流程学习中文词语，并建立“拼音-汉字-发音-英文意义-例句”的关联。

### 7.2.2 学习卡内容

每张词卡至少包含：

| 字段 | 示例 |
|---|---|
| Chinese | 谢谢 |
| Pinyin | xiè xie |
| Meaning | thank you |
| Audio | 标准普通话发音 |
| Tone Info | 4th tone + neutral tone |
| Example Chinese | 谢谢你。 |
| Example Pinyin | xiè xie nǐ. |
| Example Meaning | Thank you. |
| Tags | HSK 1, Daily |
| Difficulty | Easy / Medium / Hard |

### 7.2.3 学习步骤

每个词推荐采用 4 步：

1. Show meaning and audio
2. Recognize pinyin
3. Recognize Chinese characters
4. Quick quiz

### 7.2.4 按钮

- I know this
- Still learning
- Play audio
- Add to favorites
- Show example
- Practice writing

### 7.2.5 记忆评分

系统为每个词维护 memory_score：

| 分数 | 含义 |
|---|---|
| 0-40 | Weak |
| 41-70 | Learning |
| 71-90 | Familiar |
| 91-100 | Mastered |

用户答错降低分数，答对提高分数。分数影响复习时间。

---

## 7.3 Smart Review 智能抗遗忘

### 7.3.1 目标

根据记忆曲线、答题记录、错误率、学习时间，自动安排复习任务。

### 7.3.2 复习来源

- 今日新学词
- 到期复习词
- 错题词
- 低记忆分词
- 长时间未复习词
- 用户收藏词

### 7.3.3 复习题型

- See pinyin, choose meaning
- See Chinese, choose meaning
- See meaning, choose Chinese
- Hear audio, choose meaning
- Hear audio, type pinyin
- Fill missing character
- Sentence usage

### 7.3.4 抗遗忘图

页面展示未来 5 天复习压力：

| 字段 | 说明 |
|---|---|
| Today due | 今日待复习 |
| Tomorrow due | 明日预计复习 |
| Weak words | 低记忆分词 |
| Mastered words | 已掌握词 |
| Review load | 每日复习柱状图 |

### 7.3.5 复习调度规则

简化版规则：

```text
if answer_wrong:
    next_review = today + 10 minutes
    memory_score -= 15

if answer_hard:
    next_review = today + 1 day
    memory_score += 3

if answer_good:
    next_review = today + interval * 2
    memory_score += 8

if answer_easy:
    next_review = today + interval * 3
    memory_score += 12
```

---

## 7.4 Wordbook 单词本

### 7.4.1 目标

集中管理用户所有词汇，支持按状态、词书、标签、难度筛选。

### 7.4.2 分类

- All Words
- New Words
- Learning
- Mastered
- Weak Words
- Favorites
- Custom Words
- Idioms
- Characters

### 7.4.3 筛选条件

- Wordbook
- HSK Level
- Part of speech
- Memory strength
- Last reviewed
- Favorite
- Has handwriting
- Has audio

### 7.4.4 词条详情

词条详情包含：

- 中文
- 拼音
- 英文释义
- 词性
- 音频
- 例句
- 字形拆解
- 近义词
- 反义词
- 常见搭配
- 用户笔记
- 学习记录
- 错题记录

---

## 7.5 Dictation 单词听写

### 7.5.1 目标

训练用户听音识别中文、拼音和汉字。

### 7.5.2 模式

| 模式 | 输入方式 |
|---|---|
| Listen and choose meaning | 选择英文释义 |
| Listen and type pinyin | 输入拼音 |
| Listen and type characters | 输入汉字 |
| Listen and choose characters | 选择汉字 |
| Sentence dictation | 听句子填空 |

### 7.5.3 评分维度

- 拼音是否正确
- 声调是否正确
- 汉字是否正确
- 是否漏字
- 是否错字
- 响应时间

### 7.5.4 错误处理

1. 答错后播放正确发音。
2. 显示正确拼音和汉字。
3. 标记为 weak word。
4. 加入近期复习。

---

## 7.6 Listen Mode 随身听

### 7.6.1 目标

让用户在不看屏幕的情况下复习词汇。

### 7.6.2 播放列表

- Today’s words
- Review words
- Weak words
- Favorites
- Travel Chinese
- HSK wordbook
- Idioms

### 7.6.3 播放内容

每个词播放顺序可配置：

1. Chinese audio
2. Pinyin
3. English meaning
4. Example sentence
5. Pause
6. Repeat

### 7.6.4 设置项

- Repeat count
- Playback speed
- Show screen on/off
- Auto next
- Background play
- Download offline audio
- English before Chinese / Chinese before English

### 7.6.5 数据统计

记录：

- 听词数量
- 听力时长
- 完整播放率
- 跳过次数
- 重播次数
- 加入收藏次数

---

## 7.7 Character Writing 字形写字

### 7.7.1 目标

帮助用户学习汉字字形、偏旁、部件和笔顺，而不是只记图片形状。

### 7.7.2 页面内容

以汉字 “好” 为例：

| 内容 | 示例 |
|---|---|
| Character | 好 |
| Pinyin | hǎo |
| Meaning | good |
| Structure | left-right structure |
| Radicals | 女 + 子 |
| Stroke count | 6 |
| Stroke order | 横撇、撇点、撇、横撇、竖钩、横 |
| Example word | 你好 |
| Example sentence | 你好！ |

### 7.7.3 练习模式

- Stroke order animation
- Trace character
- Write from memory
- Choose correct radical
- Build character from components
- Compare similar characters

### 7.7.4 评分维度

- 笔顺正确率
- 字形相似度
- 部件位置
- 笔画完整度
- 完成时间

---

## 7.8 Idiom Dictionary 成语词典

### 7.8.1 目标

为中高级用户提供成语学习工具，同时补充中国文化理解。

### 7.8.2 成语卡内容

以 “画蛇添足” 为例：

| 字段 | 示例 |
|---|---|
| Idiom | 画蛇添足 |
| Pinyin | huà shé tiān zú |
| Literal meaning | draw a snake and add feet |
| Real meaning | to ruin something by adding unnecessary details |
| Level | Intermediate |
| Story | 简短英文故事 |
| Example | 你的解释太多了，有点画蛇添足。 |
| Culture note | 成语来源于中国古代寓言 |

### 7.8.3 功能

- 搜索成语
- 收藏成语
- 今日成语
- 成语故事
- 成语例句
- 成语听写
- 成语挑战
- AI 成语解释

---

## 7.9 AI Tutor

### 7.9.1 目标

AI 作为学习增强工具，不替代主背词流程，而是帮助用户练听、说、读、写和理解。

### 7.9.2 功能入口

| 功能 | 说明 |
|---|---|
| AI Speaking Coach | 练习中文发音和声调 |
| AI Listening Lab | 生成听力练习 |
| AI Reading Helper | 简化中文短文，解释生词 |
| AI Sentence Builder | 用已学词造句 |
| AI Writing Tutor | 批改用户中文句子 |
| AI Grammar Guide | 解释中文语法 |
| AI Character Coach | 解释汉字结构 |
| AI Idiom Explainer | 解释成语 |
| AI Travel Dialogue | 模拟旅游对话 |

### 7.9.3 AI 约束

1. AI 回复默认使用英文解释。
2. 中文句子必须配拼音和英文释义。
3. 对零基础用户不能直接输出长段中文。
4. AI 生成内容必须基于用户已学词优先。
5. AI 对话中出现新词时，要标注 “new word”。

---

## 7.10 Explore 拓展

### 7.10.1 目标

为用户提供阅读、文化、旅行、对话和成语拓展内容，但不作为主学习路径。

### 7.10.2 内容类型

- Short Chinese Stories
- Daily Life Dialogues
- Travel Chinese
- Culture Bites
- City Dialogues
- Idiom Stories
- HSK Reading
- Food & Ordering Chinese

### 7.10.3 内容卡规则

每张内容卡必须包含：

- 英文标题
- 难度标签
- 预计学习时间
- 包含词汇数
- 相关词书
- 可学习词汇
- 收藏按钮

---

## 7.11 Stats 数据统计

### 7.11.1 目标

让用户感知进步，帮助用户调整学习计划。

### 7.11.2 核心数据

| 数据 | 说明 |
|---|---|
| Seen words | 见过的词 |
| Learned words | 学过的词 |
| Mastered words | 掌握的词 |
| Streak days | 连续学习天数 |
| Today learned | 今日新学 |
| Today reviewed | 今日复习 |
| Accuracy | 答题正确率 |
| Dictation accuracy | 听写正确率 |
| Tone accuracy | 声调正确率 |
| Writing accuracy | 写字正确率 |
| Listening minutes | 随身听分钟数 |
| Weak words | 薄弱词 |
| Due tomorrow | 明日待复习 |

### 7.11.3 数据页面

- Overview
- Weekly Report
- Monthly Report
- Calendar Heatmap
- Memory Strength
- Skill Breakdown
- Wordbook Progress

### 7.11.4 周报内容

每周生成学习周报：

- Total study days
- Words learned
- Words mastered
- Weakest skill
- Best skill
- Most difficult words
- Suggested next goal

---

## 7.12 Study Reminder 学习提醒

### 7.12.1 目标

提升每日打开率和连续学习率。

### 7.12.2 提醒类型

| 类型 | 说明 |
|---|---|
| Fixed reminder | 固定时间提醒 |
| Smart reminder | 根据用户习惯智能提醒 |
| Streak protection | 即将断签提醒 |
| Review due reminder | 到期复习提醒 |
| Weekly report reminder | 周报提醒 |
| Listen mode reminder | 通勤时间随身听提醒 |

### 7.12.3 设置项

- Reminder on/off
- Reminder time
- Reminder days
- Quiet hours
- Reminder tone
- Message style
- Smart reminder on/off

### 7.12.4 提醒文案示例

英文界面文案：

- Your Chinese words are waiting.
- Review 12 words before they fade.
- Keep your 21-day streak alive.
- 5 minutes of Mandarin today?
- Time for Listen Mode.

---

## 8. 词书体系

### 8.1 MVP 词书

| 词书 | 词量 | 目标用户 |
|---|---:|---|
| HSK 1 | 500 左右 | 零基础 |
| HSK 2 | 700 左右 | 初级 |
| Travel Chinese | 300 | 旅行用户 |
| Daily Life Chinese | 500 | 日常表达 |
| Survival Chinese | 200 | 快速入门 |
| Common Characters | 300 | 汉字学习 |
| Beginner Idioms | 100 | 成语兴趣用户 |

### 8.2 词条数据字段

```json
{
  "id": "word_001",
  "simplified": "谢谢",
  "traditional": "謝謝",
  "pinyin": "xiè xie",
  "meaning_en": "thank you",
  "part_of_speech": "phrase",
  "hsk_level": 1,
  "audio_url": "https://example.com/audio/xiexie.mp3",
  "example_zh": "谢谢你。",
  "example_pinyin": "xiè xie nǐ.",
  "example_en": "Thank you.",
  "tags": ["daily", "greeting"],
  "characters": ["谢", "谢"],
  "difficulty": "easy"
}
```

---

## 9. 数据模型

### 9.1 用户表 users

| 字段 | 类型 | 说明 |
|---|---|---|
| id | string | 用户 ID |
| email | string | 邮箱 |
| display_name | string | 昵称 |
| native_language | string | 母语 |
| ui_language | string | 界面语言 |
| chinese_level | string | 中文水平 |
| daily_goal | int | 每日背词数 |
| timezone | string | 时区 |
| created_at | datetime | 创建时间 |

### 9.2 词书表 wordbooks

| 字段 | 类型 | 说明 |
|---|---|---|
| id | string | 词书 ID |
| title | string | 词书名称 |
| description | string | 说明 |
| level | string | 难度 |
| word_count | int | 词量 |
| category | string | HSK / Travel / Daily |
| cover_url | string | 封面 |

### 9.3 词表 words

| 字段 | 类型 | 说明 |
|---|---|---|
| id | string | 词 ID |
| simplified | string | 简体 |
| traditional | string | 繁体 |
| pinyin | string | 拼音 |
| meaning_en | string | 英文释义 |
| part_of_speech | string | 词性 |
| hsk_level | int | HSK 等级 |
| audio_url | string | 音频 |
| example_zh | string | 中文例句 |
| example_pinyin | string | 例句拼音 |
| example_en | string | 例句英文 |

### 9.4 用户词汇进度 user_word_progress

| 字段 | 类型 | 说明 |
|---|---|---|
| user_id | string | 用户 ID |
| word_id | string | 词 ID |
| status | string | new / learning / mastered |
| memory_score | int | 记忆分 |
| correct_count | int | 正确次数 |
| wrong_count | int | 错误次数 |
| last_reviewed_at | datetime | 上次复习 |
| next_review_at | datetime | 下次复习 |
| is_favorite | bool | 是否收藏 |
| is_weak | bool | 是否薄弱 |

### 9.5 学习会话 study_sessions

| 字段 | 类型 | 说明 |
|---|---|---|
| id | string | 会话 ID |
| user_id | string | 用户 ID |
| session_type | string | learn / review / dictation / writing |
| started_at | datetime | 开始 |
| ended_at | datetime | 结束 |
| words_count | int | 词数 |
| correct_count | int | 正确数 |
| wrong_count | int | 错误数 |
| duration_seconds | int | 时长 |

### 9.6 提醒表 reminders

| 字段 | 类型 | 说明 |
|---|---|---|
| id | string | 提醒 ID |
| user_id | string | 用户 ID |
| reminder_type | string | fixed / smart / streak |
| time | string | 时间 |
| days_of_week | string[] | 周几 |
| enabled | bool | 是否开启 |
| quiet_start | string | 免打扰开始 |
| quiet_end | string | 免打扰结束 |

---

## 10. 埋点设计

### 10.1 基础事件

| 事件名 | 触发时机 |
|---|---|
| app_open | 打开 App |
| onboarding_start | 开始引导 |
| onboarding_complete | 完成引导 |
| wordbook_selected | 选择词书 |
| daily_goal_set | 设置每日词数 |
| reminder_enabled | 开启提醒 |
| learn_session_start | 开始背词 |
| learn_session_complete | 完成背词 |
| review_session_start | 开始复习 |
| review_session_complete | 完成复习 |
| word_answered | 单词答题 |
| word_favorited | 收藏单词 |
| dictation_start | 开始听写 |
| dictation_complete | 完成听写 |
| listen_mode_start | 开始随身听 |
| listen_mode_complete | 结束随身听 |
| writing_practice_start | 开始写字 |
| ai_tool_opened | 打开 AI 工具 |
| stats_viewed | 查看统计 |

### 10.2 关键分析指标

- 新用户选择词书转化率
- 每日背词完成率
- 每日复习完成率
- D1 / D7 / D30 留存
- 提醒开启率
- 通知点击率
- 听写功能使用率
- 写字功能使用率
- AI 功能使用率
- 付费转化率

---

## 11. Flutter 技术方案

### 11.1 推荐架构

```text
Flutter App
├── presentation
│   ├── pages
│   ├── widgets
│   └── view_models
├── domain
│   ├── entities
│   ├── use_cases
│   └── repositories
├── data
│   ├── api
│   ├── local
│   ├── models
│   └── repositories_impl
└── core
    ├── routing
    ├── theme
    ├── analytics
    ├── notifications
    ├── audio
    └── utils
```

### 11.2 状态管理

推荐方案：

- Riverpod
- Bloc
- Provider

建议 MVP 使用 **Riverpod**，结构清晰且适合模块化。

### 11.3 路由

推荐：

- go_router

示例路由：

```text
/
/onboarding
/learn
/learn/session
/review/session
/practice
/practice/dictation
/practice/writing
/ai
/explore
/me
/me/stats
/me/reminders
```

### 11.4 本地能力

| 能力 | 推荐方案 |
|---|---|
| 本地数据库 | Isar / SQLite |
| Key-value | SharedPreferences |
| 音频播放 | just_audio |
| 后台播放 | audio_service |
| 本地通知 | flutter_local_notifications |
| 语音识别 | speech_to_text |
| TTS | flutter_tts 或云 TTS |
| 手写识别 | 自研 Canvas + 后端识别 |
| 图表 | fl_chart |

### 11.5 离线能力

MVP 离线范围：

- 已下载词书
- 已缓存音频
- 最近学习记录
- 待同步学习数据
- 随身听播放列表

---

## 12. 非功能需求

### 12.1 性能

- App 冷启动 ≤ 3 秒
- 首页加载 ≤ 1 秒
- 单词卡切换无明显卡顿
- 音频播放延迟 ≤ 500ms
- 本地词库搜索 ≤ 300ms

### 12.2 可用性

- 零基础用户 3 分钟内完成首次背词
- 所有中文必须配拼音和英文释义
- 所有核心功能需要可从底部导航 2 次点击内到达

### 12.3 可访问性

- 支持大字号
- 支持高对比度
- 支持屏幕阅读器标签
- 音频按钮足够大
- 手写区域需要防误触

### 12.4 国际化

MVP 默认 English UI。后续支持：

- French
- German
- Spanish
- Italian
- Japanese
- Korean

---

## 13. 商业化设计

### 13.1 免费版

- HSK 1 部分词书
- 每日基础背词
- 基础复习
- 部分听写
- 部分随身听
- 基础统计

### 13.2 Premium

- 全部词书
- AI Tutor
- 高级数据统计
- 智能抗遗忘
- 离线音频
- 字形写字高级评分
- 成语词典完整版
- 自定义词书

### 13.3 会员入口

- Me 页面会员卡
- 学习完成页推荐
- AI 功能次数用完后推荐
- 高级统计页推荐
- 离线下载时推荐

---

## 14. MVP 范围

### 14.1 P0 功能

| 功能 | 是否进入 MVP |
|---|---|
| Onboarding | 是 |
| 词书选择 | 是 |
| 每日背词数设置 | 是 |
| Learn Home | 是 |
| 新词学习 | 是 |
| 智能复习基础版 | 是 |
| 单词本 | 是 |
| 单词听写基础版 | 是 |
| 随身听基础版 | 是 |
| 数据统计基础版 | 是 |
| 学习提醒 | 是 |
| Me 页面 | 是 |

### 14.2 P1 功能

| 功能 | 说明 |
|---|---|
| Character Writing | 可做基础描红版 |
| AI Speaking Coach | 可做 MVP 轻量版 |
| Explore | 可做静态内容版 |
| Idiom Dictionary | 可先做 100 个基础成语 |
| 周报 | 可后置 |

### 14.3 P2 功能

- 高级手写识别
- AI 语音评分
- 社交排行榜
- 组队学习
- 拍照识字
- 自定义 AI 课程
- 原生平板适配

---

## 15. 里程碑

### Phase 1：MVP 原型与基础架构，2-3 周

- Flutter 项目搭建
- 底部导航
- Onboarding
- Learn Home
- 基础词卡
- 本地词库结构

### Phase 2：背词与复习闭环，3-5 周

- 新词学习
- Review Session
- 记忆分模型
- 单词本
- 学习记录
- 首页进度

### Phase 3：工具增强，3-4 周

- Dictation
- Listen Mode
- Reminder
- Stats
- Wordbook detail

### Phase 4：AI 与写字，4-6 周

- AI Tutor 基础功能
- Character Writing 基础版
- Idiom Dictionary
- Explore 内容

### Phase 5：上线准备，2-3 周

- 埋点
- 性能优化
- 多端测试
- 应用商店素材
- 隐私协议和用户协议

---

## 16. 风险与应对

| 风险 | 说明 | 应对 |
|---|---|---|
| 中文对零基础太难 | 用户可能被汉字吓退 | 默认拼音优先，英文解释充足 |
| 功能过多 | MVP 复杂度高 | P0 聚焦背词、复习、统计、提醒 |
| AI 成本高 | 语音和文本生成成本可能高 | AI 先做次数限制和轻量功能 |
| 手写识别难 | 字形评分技术复杂 | MVP 先做描红和笔顺动画 |
| 音频资源成本 | 高质量 TTS 或真人音频成本 | 先用 TTS，核心词后续真人录音 |
| 留存不足 | 用户可能几天后流失 | 强化提醒、连续学习、可见进步 |

---

## 17. 页面原型说明

### 17.1 Learn Home

参考国内背词 App 首页结构，但 UI 使用英文：

- Search Chinese, pinyin, or English
- Learning Streak
- Seen / Learned / Mastered
- Current Wordbook
- Learn X Words
- Review Y Words
- Quick Tools
- Bottom Navigation

### 17.2 Practice

宫格入口：

- Mistake Review
- Dictation
- Tone Practice
- Pinyin Quiz
- Character Writing
- Sentence Practice
- Idiom Challenge
- Speed Review

### 17.3 AI

宫格入口：

- AI Speaking Coach
- AI Listening Lab
- AI Reading Helper
- AI Sentence Builder
- AI Writing Tutor
- AI Grammar Guide
- Character Coach
- Idiom Explainer

### 17.4 Explore

内容卡入口：

- Short Stories
- Travel Dialogues
- Culture Bites
- City Chinese
- Idiom Stories
- HSK Reading

### 17.5 Me

- User profile
- Membership
- My Stats
- Study Calendar
- Wordbook Settings
- Reminder Settings
- Daily Goal
- Help & Feedback

---

## 18. UI 文案原则

### 18.1 界面文案

使用英文：

- Learn
- Practice
- AI
- Explore
- Me
- Wordbook
- Listen Mode
- Dictation
- Character Writing
- Study Reminder
- Daily Goal
- Smart Review

### 18.2 学习内容展示

每个中文学习项必须使用如下结构：

```text
谢谢
xiè xie
thank you

Example:
谢谢你。
xiè xie nǐ.
Thank you.
```

### 18.3 禁止事项

1. 不允许出现只有汉字、没有拼音和英文解释的学习内容。
2. 不允许用中文作为主要导航。
3. 不允许把文化内容做成大段中文文章。
4. 不允许给零基础用户默认展示复杂句子。
5. 不允许把 AI 回答变成中文沉浸式聊天，除非用户主动选择高级模式。

---

## 19. 验收标准

### 19.1 MVP 验收

1. 新用户可完成引导并选择词书。
2. 用户可设置每日背词数。
3. 用户可完成新词学习。
4. 用户可完成复习。
5. 用户可查看单词本。
6. 用户可完成基础听写。
7. 用户可使用随身听播放词汇。
8. 用户可查看基础数据统计。
9. 用户可设置学习提醒。
10. 所有用户界面为英文。
11. 所有中文学习内容都有拼音和英文释义。

### 19.2 Flutter 验收

1. Android 和 iOS 均可运行。
2. 底部 5 个 Tab 路由正常。
3. 学习记录可本地保存。
4. 离线状态可查看已缓存词书。
5. 通知权限流程可用。
6. 音频可播放和暂停。
7. 基础埋点可上报。

---

## 20. 总结

Mandarin WordKing V6 的核心不是做一个“中文文化展示 App”，而是做一个面向外国人的中文背词工具。

它的主线是：

```text
Choose Wordbook
→ Set Daily Goal
→ Learn New Words
→ Smart Review
→ Practice Skills
→ Track Progress
→ Keep Streak
```

它的差异化是：

1. 借鉴成熟背英文 App 的任务式学习结构。
2. 坚持 English-first UI，降低外国用户门槛。
3. 针对中文特点加入拼音、声调、汉字、字形、听写、成语。
4. 用数据统计和学习提醒提升留存。
5. 用 AI Tutor 增强听说读写练习。
