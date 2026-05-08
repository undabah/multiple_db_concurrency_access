package com.netflix.queryregistry.repository.elastic;

import com.netflix.queryregistry.model.Content;
import com.netflix.queryregistry.repository.ContentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Elasticsearch implementasyonu.
 *
 * Gerçek projede buraya ElasticsearchClient inject edilir.
 * Bu class'ı doldurmak için sadece bu dosyaya dokunman yeterli —
 * QueryConfig, QueryRegistry, Service, Controller hiçbiri değişmez.
 */
@Repository
@Profile("elastic")
public class ElasticContentRepository implements ContentRepository {

    private static final Logger log = LoggerFactory.getLogger(ElasticContentRepository.class);

    // Gerçek projede: private final ElasticsearchClient client;

    @Override
    public List<Content> findById(Long id) {
        log.info("[Elastic] findById: {}", id);
        // Örnek Elasticsearch sorgusu:
        //
        // SearchRequest request = SearchRequest.of(s -> s
        //     .index("content")
        //     .query(q -> q.term(t -> t.field("id").value(id)))
        // );
        // return client.search(request, Content.class)
        //     .hits().hits().stream()
        //     .map(Hit::source)
        //     .toList();

        return List.of(); // implement et
    }

    @Override
    public List<Content> findByGenre(String genre) {
        log.info("[Elastic] findByGenre: {}", genre);
        // SearchRequest request = SearchRequest.of(s -> s
        //     .index("content")
        //     .query(q -> q.match(m -> m.field("genre").query(genre)))
        //     .sort(so -> so.field(f -> f.field("release_date").order(SortOrder.Desc)))
        // );
        return List.of(); // implement et
    }

    @Override
    public List<Content> topByWatchCount(int limit) {
        log.info("[Elastic] topByWatchCount limit: {}", limit);
        // SearchRequest request = SearchRequest.of(s -> s
        //     .index("content")
        //     .sort(so -> so.field(f -> f.field("watch_count").order(SortOrder.Desc)))
        //     .size(limit)
        // );
        return List.of(); // implement et
    }

    @Override
    public List<Content> newReleases(int limit) {
        log.info("[Elastic] newReleases limit: {}", limit);
        // SearchRequest request = SearchRequest.of(s -> s
        //     .index("content")
        //     .query(q -> q.range(r -> r
        //         .field("release_date")
        //         .gte(JsonData.of("now-30d/d"))
        //     ))
        //     .sort(so -> so.field(f -> f.field("release_date").order(SortOrder.Desc)))
        //     .size(limit)
        // );
        return List.of(); // implement et
    }

    @Override
    public List<Content> watchedByUser(Long userId, int limit) {
        log.info("[Elastic] watchedByUser userId: {}, limit: {}", userId, limit);
        // SearchRequest request = SearchRequest.of(s -> s
        //     .index("watch_history")
        //     .query(q -> q.term(t -> t.field("user_id").value(userId)))
        //     .sort(so -> so.field(f -> f.field("watched_at").order(SortOrder.Desc)))
        //     .size(limit)
        // );
        return List.of(); // implement et
    }
}
