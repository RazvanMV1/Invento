package ro.invento.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "transfer_lines")
public class TransferLine extends DocumentLine {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transfer_id")
    private TransferStock transferStock;

    protected TransferLine() {
    }

    public TransferLine(Product product, int quantity) {
        super(product, quantity);
    }

    void setTransferStock(TransferStock transferStock) {
        this.transferStock = transferStock;
    }

    public TransferStock getTransferStock() {
        return transferStock;
    }
}

