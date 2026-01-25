package tj.nextshop.catalog.adapter.in.rest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchCriteria {
    private String query;
    private String categoryId;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private List<String> tags;
    private String sortBy;
    private String sortOrder;
}