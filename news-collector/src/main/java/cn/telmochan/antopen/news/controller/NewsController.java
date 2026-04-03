package cn.telmochan.antopen.news.controller;

import cn.telmochan.antopen.news.model.NewsItem;
import cn.telmochan.antopen.news.model.WebResponse;
import cn.telmochan.antopen.news.service.NewsCollectorService;
import cn.telmochan.antopen.news.service.NewsScheduleService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/news")
public class NewsController {

    private final NewsCollectorService newsCollectorService;
    private final NewsScheduleService newsScheduleService;

    public NewsController(NewsCollectorService newsCollectorService,
                          NewsScheduleService newsScheduleService) {
        this.newsCollectorService = newsCollectorService;
        this.newsScheduleService = newsScheduleService;
    }

    @GetMapping("/collect")
    public WebResponse<List<NewsItem>> collectNews() {
        List<NewsItem> newsList = newsCollectorService.collectAllNews();
        return WebResponse.ok(newsList);
    }

    @PostMapping("/push")
    public WebResponse<String> pushNews() {
        boolean success = newsScheduleService.collectAndPush();
        if (success) {
            return WebResponse.ok("推送成功");
        }
        return WebResponse.fail("推送失败，请检查配置和日志");
    }
}
