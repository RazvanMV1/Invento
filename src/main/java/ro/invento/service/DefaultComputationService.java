package ro.invento.service;

import org.springframework.stereotype.Service;
import ro.invento.domain.Money;
import ro.invento.domain.Sale;
import ro.invento.domain.SaleLine;
import ro.invento.domain.StoreStock;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

@Service
public final class DefaultComputationService implements ComputationService {
    private final ValidationService validation;

    public DefaultComputationService(ValidationService validation) {
        this.validation = validation;
    }

    @Override
    public Money lineTotal(SaleLine line) {
        validation.validate(line);
        return new Money(line.unitPrice().amount().multiply(BigDecimal.valueOf(line.quantity())));
    }

    @Override
    public Money saleTotal(Sale sale) {
        validation.validate(sale);
        return new Money(sale.lines().stream().map(this::lineTotal).map(Money::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    @Override
    public List<StoreStock> replenishmentView(Collection<StoreStock> stocks) {
        stocks.forEach(validation::validate);
        return stocks.stream().filter(s -> s.quantity() <= s.minimumQuantity()).toList();
    }
}
