package com.ecommerce.search.repository;

import com.ecommerce.search.entity.ProductIndex;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductSearchRepository extends ElasticsearchRepository<ProductIndex, String> {

    Page<ProductIndex> findByActiveTrue(Pageable pageable);

    Page<ProductIndex> findByCategoryAndActiveTrue(String category, Pageable pageable);
}
