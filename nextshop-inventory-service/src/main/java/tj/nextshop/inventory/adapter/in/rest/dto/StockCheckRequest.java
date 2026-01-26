package tj.nextshop.inventory.adapter.in.rest.dto;


import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockCheckRequest {

    @NotEmpty(message = "Product IDs are required")
    private List<String> productIds;
}

