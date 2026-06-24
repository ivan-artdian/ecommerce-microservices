package com.ecommerce.product.adapter.out.persistence.migration;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.IndexOptions;
import io.mongock.api.annotations.ChangeUnit;
import io.mongock.api.annotations.Execution;
import io.mongock.api.annotations.RollbackExecution;
import org.bson.Document;

@ChangeUnit(id = "product-migration-v001", order = "001", author = "ecommerce")
public class ProductMigrationV001 {

    @Execution
    public void createProductCollection(MongoDatabase database) {
        database.createCollection("products");

        MongoCollection<Document> products = database.getCollection("products");

        // Index on category for filtering
        products.createIndex(
                new Document("category", 1),
                new IndexOptions().name("idx_products_category")
        );

        // Index on active for filtering active products
        products.createIndex(
                new Document("active", 1),
                new IndexOptions().name("idx_products_active")
        );

        // Compound index: category + active (most common query)
        products.createIndex(
                new Document("category", 1).append("active", 1),
                new IndexOptions().name("idx_products_category_active")
        );

        // Text index for basic text search (Elasticsearch handles heavy search)
        products.createIndex(
                new Document("name", "text").append("description", "text"),
                new IndexOptions().name("idx_products_text")
        );
    }

    @RollbackExecution
    public void rollback(MongoDatabase database) {
        database.getCollection("products").drop();
    }
}
