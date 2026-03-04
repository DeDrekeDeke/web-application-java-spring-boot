package ee.taltech.iti0302_backend.payload;

public record BalanceUpdate(Long offset, Boolean isForCard) {
    public BalanceUpdate(Long offset) {
        this(offset, false);
    }
}
