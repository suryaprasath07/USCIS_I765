package org.example.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class RedditDataExtractionService {

    private final WebClient webClient;

    private static final Logger log = LoggerFactory.getLogger(RedditDataExtractionService.class);

    public RedditDataExtractionService(WebClient.Builder builder) {
        this.webClient = builder
                .baseUrl("https://www.reddit.com")
                .defaultHeader(
                        HttpHeaders.USER_AGENT,
                        "java:org.example.redditextractor:v1.0 (by /u/your_reddit_username)")
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(10 * 1024 * 1024)) // 10MB
                .build();
    }

    public List<Map<String, String>> extractData() {
        String response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/r/f1visa/comments/1r6p9k0/optstem_opt_processing_timelines_megathread/.json")
                        .queryParam("limit", 100)
                        .build())
                .retrieve()
                .bodyToMono(String.class)
                .block();

        List<Map<String, String>> allComments = new ArrayList<>();
        List<String> moreIds = new ArrayList<>();

        parseChildren(response, allComments, moreIds);
        fetchMoreComments(moreIds, allComments);

        log.info("Total comments fetched: {}", allComments.size());
        return allComments;
    }

    private void parseChildren(String json, List<Map<String, String>> results, List<String> moreIds) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(json);
            JsonNode children = root.get(1).path("data").path("children");

            for (JsonNode child : children) {
                String kind = child.path("kind").asText();

                if ("t1".equals(kind)) {
                    JsonNode data = child.path("data");
                    Map<String, String> comment = new HashMap<>();
                    String author = data.path("author").asText("");
                    String body   = data.path("body").asText("");
                    String created = convertTimestamp(data.path("created").asLong());

                    comment.put("author", author);
                    comment.put("body", body);
                    comment.put("created", created);

                    log.info("Parsed comment -> author={}, bodyPreview={}, timeStamp={}",
                            author,
                            body.length() > 50 ? body.substring(0, 50) + "..." : body,
                            created
                    );
                    results.add(comment);
                } else if ("more".equals(kind)) {
                    for (JsonNode id : child.path("data").path("children")) {
                        moreIds.add(id.asText());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Failed to parse children", e);
        }
    }

    private void fetchMoreComments(List<String> ids, List<Map<String, String>> results) {
        int batchSize = 100;
        for (int i = 0; i < ids.size(); i += batchSize) {
            List<String> batch = ids.subList(i, Math.min(i + batchSize, ids.size()));
            String children = String.join(",", batch);
            log.info("Fetching batch {} with {} children IDs", (i / batchSize) + 1, batch.size());
            log.debug("Children IDs: {}", children);

            try {
                String response = webClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/api/morechildren.json")
                                .queryParam("link_id", "t3_1r6p9k0")
                                .queryParam("children", children)
                                .queryParam("api_type", "json")
                                .build())
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();

                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(response);
                JsonNode things = root.path("json").path("data").path("things");

                for (JsonNode thing : things) {
                    if ("t1".equals(thing.path("kind").asText())) {
                        JsonNode data = thing.path("data");

                        String author = data.path("author").asText("");
                        String body   = data.path("body").asText("");
                        String ts = convertTimestamp(data.path("created").asLong());

                        Map<String, String> comment = new HashMap<>();
                        comment.put("author", author);
                        comment.put("body", body);
                        comment.put("created", ts);

                        log.info("MoreComment -> author={}, bodyPreview={}, timeStamp={}",
                                author,
                                body.length() > 50 ? body.substring(0, 50) + "..." : body,
                                ts
                        );

                        results.add(comment);
                    }
                }

                log.info("Fetched {} more comments (batch {}/{})", things.size(), (i / batchSize) + 1, (ids.size() / batchSize) + 1);
                Thread.sleep(1000);

            } catch (Exception e) {
                log.warn("Failed to fetch more comments for batch starting at {}", i, e);
            }
        }
    }

    private String convertTimestamp(long epochSeconds) {
        return Instant.ofEpochSecond(epochSeconds)
                .atZone(ZoneId.of("America/New_York"))
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

}
