package cn.telmochan.antopen.news.service;

import cn.telmochan.antopen.news.config.ScheduleConfig;
import cn.telmochan.antopen.news.model.NewsItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NewsScheduleService {

    private static final Logger logger = LoggerFactory.getLogger(NewsScheduleService.class);

    private final ScheduleConfig scheduleConfig;
    private final NewsCollectorService newsCollectorService;
    private final FeishuPushService feishuPushService;

    public NewsScheduleService(ScheduleConfig scheduleConfig,
                               NewsCollectorService newsCollectorService,
                               FeishuPushService feishuPushService) {
        this.scheduleConfig = scheduleConfig;
        this.newsCollectorService = newsCollectorService;
        this.feishuPushService = feishuPushService;
    }

    @Scheduled(cron = "${schedule.cron:0 0 9 * * ?}")
    public void scheduledCollectAndPush() {
        if (!scheduleConfig.isEnabled()) {
            logger.info("定时任务未启用");
            return;
        }

        logger.info("===== 定时要闻收集任务开始 =====");
        collectAndPush();
        logger.info("===== 定时要闻收集任务结束 =====");
    }

    public boolean collectAndPush() {
        try {
            List<NewsItem> allNews = newsCollectorService.collectAllNews();
            if (allNews.isEmpty()) {
                logger.info("未收集到任何新闻");
                return false;
            }
            return feishuPushService.pushNews(allNews);
        } catch (Exception e) {
            logger.error("要闻收集并推送失败: {}", e.getMessage(), e);
            return false;
        }
    }
}
