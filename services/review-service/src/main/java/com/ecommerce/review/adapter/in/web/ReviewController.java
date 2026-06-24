package com.ecommerce.review.adapter.in.web;

import com.ecommerce.review.adapter.in.web.dto.CreateReviewRequest;
import com.ecommerce.review.adapter.in.web.dto.RatingSummaryResponse;
import com.ecommerce.review.adapter.in.web.dto.ReviewResponse;
import com.ecommerce.review.application.port.in.CreateReviewUseCase;
import com.ecommerce.review.application.port.in.GetReviewsQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Review management — CQRS + Spring Cloud Stream functional style")
public class ReviewController {

    private final CreateReviewUseCase createReviewUseCase;
    private final GetReviewsQuery getReviewsQuery;
    private final ReviewResponseMapper mapper;

    @PostMapping("/products/{productId}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create review — publishes ReviewCreatedEvent via Spring Cloud Stream StreamBridge")
    public ReviewResponse createReview(@PathVariable String productId,
                                       @Valid @RequestBody CreateReviewRequest request,
                                       @AuthenticationPrincipal String userId,
                                       @RequestHeader(value = "X-User-Name", defaultValue = "Anonymous") String userName) {
        return mapper.toResponse(createReviewUseCase.createReview(
                new CreateReviewUseCase.Command(productId, userId, userName, request.rating(), request.comment())));
    }

    @GetMapping("/products/{productId}")
    @Operation(summary = "List reviews for product — read from command store")
    public Page<ReviewResponse> getReviews(@PathVariable String productId,
                                           @PageableDefault(size = 20) Pageable pageable) {
        return getReviewsQuery.getReviewsByProduct(productId, pageable).map(mapper::toResponse);
    }

    @GetMapping("/products/{productId}/summary")
    @Operation(summary = "Get aggregated rating summary — read from CQRS read model")
    public RatingSummaryResponse getRatingSummary(@PathVariable String productId) {
        return getReviewsQuery.getRatingSummary(productId)
                .map(mapper::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No reviews for product"));
    }
}
