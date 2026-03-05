package addy.test1.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StatementEntry(LocalDateTime createdAt, String type, BigDecimal amount, BigDecimal balanceAfter) {
}