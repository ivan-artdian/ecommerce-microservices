package com.ecommerce.review.adapter.out.persistence.document;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "rating_summaries")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RatingSummaryDocument {

    @Id
    private String productId;
    private long reviewCount;
    private long ratingSum;
}
