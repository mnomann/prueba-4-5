package cl.ufro.isoft.parking;

/**
 * Applies agreement discounts and purchase discounts to an already calculated parking fee.
 */
public class AgreementDiscount {

    private static final int PURCHASE_THRESHOLD = 20_000;
    private static final int PURCHASE_DISCOUNT = 1_000;

    public int apply(int fee, String agreement, int purchaseAmount) {
        if (fee < 0 || purchaseAmount < 0) {
            throw new IllegalArgumentException("assssssasda");
        }
        int total = applyAgreement(fee, agreement);
        if (purchaseAmount >= PURCHASE_THRESHOLD) {
            total -= PURCHASE_DISCOUNT;
        }
        return Math.max(0, total);
    }

    private int applyAgreement(int fee, String agreement) {
        if (agreement == null || agreement.isEmpty()) {
            return fee;
        }
        if ("STUDENT".equals(agreement)) {
            return (int) ((long) fee * 70 / 100);
        }
        if ("STAFF".equals(agreement)) {
            return (int) ((long) fee * 50 / 100);
        }
        throw new IllegalArgumentException("aaaaaaaaaa");
    }
}
