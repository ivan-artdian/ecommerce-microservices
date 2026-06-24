package com.ecommerce.search.service;

import com.ecommerce.search.dto.SearchResponse;
import com.ecommerce.search.entity.ProductIndex;
import com.ecommerce.search.repository.ProductSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.StringQuery;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductSearchService {

    private final ProductSearchRepository searchRepository;
    private final ElasticsearchOperations elasticsearchOperations;

    public Page<SearchResponse> searchProducts(String query, String category,
                                                BigDecimal minPrice, BigDecimal maxPrice,
                                                Pageable pageable) {
        if (query != null && !query.isBlank()) {
            return fullTextSearch(query, category, minPrice, maxPrice, pageable);
        }
        if (category != null && !category.isBlank()) {
            return searchRepository.findByCategoryAndActiveTrue(category, pageable)
                    .map(SearchResponse::from);
        }
        return searchRepository.findByActiveTrue(pageable).map(SearchResponse::from);
    }

    private Page<SearchResponse> fullTextSearch(String query, String category,
                                                  BigDecimal minPrice, BigDecimal maxPrice,
                                                  Pageable pageable) {
        StringBuilder mustClauses = new StringBuilder();
        mustClauses.append("""
            {"multi_match": {"query": "%s", "fields": ["name^3", "description", "tags"], "type": "best_fields"}}
            """.formatted(query.replace("\"", "\\\"")));

        StringBuilder filterClauses = new StringBuilder("""
            {"term": {"active": true}}
            """);

        if (category != null && !category.isBlank()) {
            filterClauses.append(",").append("""
                {"term": {"category": "%s"}}
                """.formatted(category));
        }

        if (minPrice != null || maxPrice != null) {
            StringBuilder range = new StringBuilder("{\"range\": {\"price\": {");
            if (minPrice != null) range.append("\"gte\": %s".formatted(minPrice));
            if (minPrice != null && maxPrice != null) range.append(", ");
            if (maxPrice != null) range.append("\"lte\": %s".formatted(maxPrice));
            range.append("}}}");
            filterClauses.append(",").append(range);
        }

        String queryJson = """
            {"bool": {"must": [%s], "filter": [%s]}}
            """.formatted(mustClauses, filterClauses);

        SearchHits<ProductIndex> hits = elasticsearchOperations.search(
                new StringQuery(queryJson, pageable), ProductIndex.class);

        return org.springframework.data.support.PageableExecutionUtils.getPage(
                hits.getSearchHits().stream().map(h -> SearchResponse.from(h.getContent())).toList(),
                pageable,
                hits::getTotalHits
        );
    }

    public void indexProduct(ProductIndex productIndex) {
        log.info("Indexing product id={}", productIndex.getId());
        searchRepository.save(productIndex);
    }

    public void removeProduct(String productId) {
        searchRepository.deleteById(productId);
    }
}
