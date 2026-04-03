# 要闻收集助手 (News Collector)

> 定时收集 RSS 新闻源的要闻，并通过飞书自定义机器人 Webhook 推送到飞书群聊。

## 功能说明

- **多源 RSS 抓取**：支持配置多个 RSS 新闻源，灵活启用/禁用
- **飞书推送**：通过飞书自定义机器人 Webhook 推送富文本消息（带标题链接）
- **定时任务**：基于 cron 表达式的定时收集与推送
- **手动触发**：提供 HTTP 接口手动触发收集和推送
- **签名校验**：支持飞书机器人签名校验（可选）

## 快速开始

### 1. 配置飞书 Webhook

1. 在飞书中打开目标群聊
2. 点击群设置 → 群机器人 → 添加机器人 → 自定义机器人
3. 获取 Webhook 地址，格式如：`https://open.feishu.cn/open-apis/bot/v2/hook/xxxx`
4. （可选）开启签名校验，记录 secret 密钥

### 2. 修改配置文件

编辑 `src/main/resources/application.yml`：

```yaml
# 飞书推送配置
feishu:
  webhook-url: https://open.feishu.cn/open-apis/bot/v2/hook/你的webhook-token
  secret: 你的签名密钥（如开启签名校验）
  enabled: true

# 新闻源配置
news:
  max-items-per-source: 10
  rss-sources:
    - name: 36氪
      url: https://36kr.com/feed
      enabled: true
    - name: HackerNews
      url: https://hnrss.org/frontpage
      enabled: true

# 定时任务配置
schedule:
  cron: "0 0 9 * * ?"    # 每天早上9点执行
  enabled: true
```

### 3. 编译运行

```bash
cd news-collector
mvn clean package -DskipTests
java -jar target/news-collector-1.0.0.jar
```

## 常用 cron 表达式

| 表达式 | 含义 |
|--------|------|
| `0 0 9 * * ?` | 每天早上 9 点 |
| `0 0 9,18 * * ?` | 每天早上 9 点和下午 6 点 |
| `0 0 */2 * * ?` | 每 2 小时 |
| `0 30 8 * * MON-FRI` | 工作日早上 8:30 |
| `0 0 9 * * MON` | 每周一早上 9 点 |

## HTTP 接口

### 查看收集的新闻

```
GET /api/news/collect
```

返回所有配置源的最新新闻列表，用于预览。

### 手动触发推送

```
POST /api/news/push
```

立即执行一次新闻收集并推送到飞书。

## 推送效果示例

推送到飞书后，消息格式如下：

```
📰 今日要闻速递

[36氪] 某某公司完成新一轮融资  04-03 09:00
  融资详情摘要...

[HackerNews] Some Interesting Tech News  04-03 08:30
  Summary of the news...
```

## 添加自定义新闻源

在 `application.yml` 的 `news.rss-sources` 中追加即可：

```yaml
news:
  rss-sources:
    - name: 你的源名称
      url: https://example.com/rss/feed
      enabled: true
```

只要是标准 RSS/Atom 格式的 Feed 地址都可以。
