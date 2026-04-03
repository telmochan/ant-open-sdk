package cn.telmochan.antopen.news.service;

import cn.telmochan.antopen.news.config.FeishuConfig;
import cn.telmochan.antopen.news.model.NewsItem;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.List;

@Service
public class FeishuPushService {

    private static final Logger logger = LoggerFactory.getLogger(FeishuPushService.class);

    private final FeishuConfig feishuConfig;

    public FeishuPushService(FeishuConfig feishuConfig) {
        this.feishuConfig = feishuConfig;
    }

    public boolean pushNews(List<NewsItem> newsList) {
        if (!feishuConfig.isEnabled()) {
            logger.info("飞书推送未启用");
            return false;
        }
        if (StringUtils.isBlank(feishuConfig.getWebhookUrl())) {
            logger.warn("飞书 Webhook URL 未配置");
            return false;
        }
        if (newsList == null || newsList.isEmpty()) {
            logger.info("没有新闻需要推送");
            return false;
        }

        try {
            String messageBody = buildRichTextMessage(newsList);
            return sendToFeishu(messageBody);
        } catch (Exception e) {
            logger.error("推送飞书消息失败: {}", e.getMessage(), e);
            return false;
        }
    }

    private String buildRichTextMessage(List<NewsItem> newsList) {
        JSONObject message = new JSONObject();

        long timestamp = System.currentTimeMillis() / 1000;

        if (StringUtils.isNotBlank(feishuConfig.getSecret())) {
            message.put("timestamp", String.valueOf(timestamp));
            message.put("sign", generateSign(timestamp, feishuConfig.getSecret()));
        }

        message.put("msg_type", "post");

        JSONObject post = new JSONObject();
        JSONObject zhCn = new JSONObject();
        zhCn.put("title", "📰 今日要闻速递");

        JSONArray content = new JSONArray();
        SimpleDateFormat sdf = new SimpleDateFormat("MM-dd HH:mm");

        for (NewsItem item : newsList) {
            JSONArray line = new JSONArray();

            JSONObject sourceTag = new JSONObject();
            sourceTag.put("tag", "text");
            sourceTag.put("text", "[" + item.getSource() + "] ");
            line.add(sourceTag);

            JSONObject titleLink = new JSONObject();
            titleLink.put("tag", "a");
            titleLink.put("text", item.getTitle());
            titleLink.put("href", item.getLink());
            line.add(titleLink);

            if (item.getPublishDate() != null) {
                JSONObject dateText = new JSONObject();
                dateText.put("tag", "text");
                dateText.put("text", "  " + sdf.format(item.getPublishDate()));
                line.add(dateText);
            }

            content.add(line);

            if (StringUtils.isNotBlank(item.getSummary())) {
                JSONArray summaryLine = new JSONArray();
                JSONObject summaryText = new JSONObject();
                summaryText.put("tag", "text");
                summaryText.put("text", "  " + item.getSummary());
                summaryLine.add(summaryText);
                content.add(summaryLine);
            }
        }

        zhCn.put("content", content);
        post.put("zh_cn", zhCn);
        message.put("content", new JSONObject().fluentPut("post", post));

        return message.toJSONString();
    }

    private boolean sendToFeishu(String messageBody) throws Exception {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(feishuConfig.getWebhookUrl());
            httpPost.setHeader("Content-Type", "application/json; charset=UTF-8");
            httpPost.setEntity(new StringEntity(messageBody, StandardCharsets.UTF_8));

            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                String responseStr = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                JSONObject result = JSON.parseObject(responseStr);

                int code = result.getIntValue("code");
                if (code == 0) {
                    logger.info("飞书消息推送成功");
                    return true;
                } else {
                    logger.error("飞书消息推送失败, code={}, msg={}", code, result.getString("msg"));
                    return false;
                }
            }
        }
    }

    private String generateSign(long timestamp, String secret) {
        try {
            String stringToSign = timestamp + "\n" + secret;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(stringToSign.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] signData = mac.doFinal(new byte[]{});
            return Base64.getEncoder().encodeToString(signData);
        } catch (Exception e) {
            logger.error("生成飞书签名失败: {}", e.getMessage(), e);
            return "";
        }
    }
}
