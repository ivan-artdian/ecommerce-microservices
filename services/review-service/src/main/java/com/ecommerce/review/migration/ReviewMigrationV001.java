package com.ecommerce.review.migration;

import io.mongock.api.annotations.ChangeUnit;
import io.mongock.api.annotations.Execution;
import io.mongock.api.annotations.RollbackExecution;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;

@ChangeUnit(id = "review-migration-v001", order = "001", author = "review-service")
public class ReviewMigrationV001 {

    @Execution
    public void createIndexes(MongoTemplate mongoTemplate) {
        mongoTemplate.indexOps("reviews")
                .ensureIndex(new Index().on("productId", Sort.Direction.ASC));
        mongoTemplate.indexOps("reviews")
                .ensureIndex(new Index().on("userId", Sort.Direction.ASC));
        mongoTemplate.indexOps("reviews")
                .ensureIndex(new Index()
                        .on("productId", Sort.Direction.ASC)
                        .on("createdAt", Sort.Direction.DESC));
    }

    @RollbackExecution
    public void rollback(MongoTemplate mongoTemplate) {
        mongoTemplate.indexOps("reviews").dropAllIndexes();
    }
}
