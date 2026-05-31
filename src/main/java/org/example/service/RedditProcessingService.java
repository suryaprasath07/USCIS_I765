package org.example.service;

import org.example.model.ExtractInfoResponse;
import org.example.model.PremiumInfoResponse;
import org.example.model.RedditPost;
import org.example.respository.RedditPostRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Service
public class RedditProcessingService {

    private final RedditPostRepository repository;
    private final LlmService llmService;
    private final RedditDataExtractionService dataService;

    private static final Logger log = LoggerFactory.getLogger(RedditProcessingService.class);

    public RedditProcessingService(
            RedditPostRepository repository,
            LlmService llmService,
            RedditDataExtractionService dataService) {
        this.repository = repository;
        this.llmService = llmService;
        this.dataService = dataService;
    }

    public void runPipeline() {
        List<Map<String, String>> data = this.dataService.extractData();

        ExecutorService executor = Executors.newFixedThreadPool(2);

        List<CompletableFuture<Void>> futures = data.stream()
                .map(mappedData -> CompletableFuture.runAsync(() -> processPost(mappedData), executor))
                .collect(Collectors.toList());

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        executor.shutdown();
    }

    private void processPost(Map<String, String> mappedData) {
        String author    = mappedData.get("author");
        String createdAt = mappedData.get("created");
        String content   = buildContent(mappedData);

        LocalDate postDate = parseDate(createdAt);
        if (postDate == null) return;

        if (repository.existsByUsernameAndPostDate(author, postDate)) return;

        if (!llmService.isApplicationInfo(content)) return;

        ExtractInfoResponse info        = llmService.extractInformation(content);
        PremiumInfoResponse premiumInfo = llmService.extractPremiumInformation(content);

        RedditPost post = buildRedditPost(author, content, postDate, info, premiumInfo);
        repository.save(post);
    }

    private String buildContent(Map<String, String> mappedData) {
        return mappedData.entrySet().stream()
                .map(e -> e.getKey() + ": " + e.getValue())
                .collect(Collectors.joining("\n"));
    }

    private LocalDate parseDate(String created) {
        try {
            return LocalDateTime.parse(created, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                    .toLocalDate();
        } catch (DateTimeParseException e) {
            log.warn("Could not parse date: {}", created);
            return null;
        }
    }

    private RedditPost buildRedditPost(
            String author,
            String content,
            LocalDate postDate,
            ExtractInfoResponse info,
            PremiumInfoResponse premiumInfo) {

        RedditPost post = new RedditPost();

        post.setUsername(author);
        post.setPostDate(postDate);
        post.setContent(content);
        post.setApplicationReceived(info.getApplicationReceived());

        post.setApplicationType(info.getApplicationType());
        post.setApplicationStatus(info.getApplicationStatus());
        post.setAppliedDate(info.getAppliedDate());
        post.setRfe(info.getRfe());
        post.setBiometricsRequested(info.getBiometricsRequested());
        post.setBiometricsCompleted(info.getBiometricsCompleted());
        post.setApplicationApproved(info.getApplicationApproved());

        post.setPremiumInfoEnum(premiumInfo.getPremiumInfoEnum());

        if (premiumInfo.getPremiumDate() != null) {
            post.setPremiumDate(parseDate(premiumInfo.getPremiumDate()));
        }

        return post;
    }
}
