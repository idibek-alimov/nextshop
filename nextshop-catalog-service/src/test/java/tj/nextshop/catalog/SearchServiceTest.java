//package tj.nextshop.catalog;
//
//import tj.nextshop.catalog.application.port.out.ProductRepository;
//import tj.nextshop.catalog.application.service.SearchService;
//import tj.nextshop.catalog.domain.model.Product;
//import tj.nextshop.catalog.domain.model.ProductStatus;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageImpl;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//
//import java.math.BigDecimal;
//import java.util.Collections;
//import java.util.List;
//import java.util.Map;
//
//import static org.assertj.core.api.Assertions.assertThat;
//import static org.mockito.Mockito.verify;
//import static org.mockito.Mockito.when;
//
//@ExtendWith(MockitoExtension.class)
//class SearchServiceTest {
//
//    @Mock
//    private ProductRepository productRepository;
//
//    @InjectMocks
//    private SearchService searchService;
//
//    @Test
//    void searchProducts_ShouldDelegateToRepository() {
//        // Given
//        String query = "laptop";
//        Pageable pageable = PageRequest.of(0, 10);
//        Page<Product> expectedPage = new PageImpl<>(Collections.emptyList());
//
//        when(productRepository.searchByName(query, ProductStatus.ACTIVE, pageable))
//                .thenReturn(expectedPage);
//
//        // When
//        Page<Product> result = searchService.searchProducts(query, pageable);
//
//        // Then
//        assertThat(result).isSameAs(expectedPage);
//        verify(productRepository).searchByName(query, ProductStatus.ACTIVE, pageable);
//    }
//
//    @Test
//    void searchByPriceRange_ShouldDelegateToRepository() {
//        // Given
//        BigDecimal min = BigDecimal.ZERO;
//        BigDecimal max = BigDecimal.TEN;
//        Pageable pageable = PageRequest.of(0, 10);
//        Page<Product> expectedPage = new PageImpl<>(Collections.emptyList());
//
//        when(productRepository.findByPriceRange(min, max, ProductStatus.ACTIVE, pageable))
//                .thenReturn(expectedPage);
//
//        // When
//        Page<Product> result = searchService.searchByPriceRange(min, max, pageable);
//
//        // Then
//        assertThat(result).isSameAs(expectedPage);
//        verify(productRepository).findByPriceRange(min, max, ProductStatus.ACTIVE, pageable);
//    }
//
//    @Test
//    void searchByTags_ShouldDelegateToRepository() {
//        // Given
//        List<String> tags = List.of("electronics", "gadget");
//        Pageable pageable = PageRequest.of(0, 10);
//        Page<Product> expectedPage = new PageImpl<>(Collections.emptyList());
//
//        when(productRepository.findByTags(tags, ProductStatus.ACTIVE, pageable))
//                .thenReturn(expectedPage);
//
//        // When
//        Page<Product> result = searchService.searchByTags(tags, pageable);
//
//        // Then
//        assertThat(result).isSameAs(expectedPage);
//        verify(productRepository).findByTags(tags, ProductStatus.ACTIVE, pageable);
//    }
//
//    @Test
//    void advancedSearch_ShouldRouteToSimpleSearch_WhenQueryPresent() {
//        // Given
//        Map<String, Object> criteria = Map.of("query", "phone");
//        Pageable pageable = PageRequest.of(0, 10);
//        Page<Product> expectedPage = new PageImpl<>(Collections.emptyList());
//
//        when(productRepository.searchByName("phone", ProductStatus.ACTIVE, pageable))
//                .thenReturn(expectedPage);
//
//        // When
//        Page<Product> result = searchService.advancedSearch(criteria, pageable);
//
//        // Then
//        assertThat(result).isSameAs(expectedPage);
//        verify(productRepository).searchByName("phone", ProductStatus.ACTIVE, pageable);
//    }
//}
