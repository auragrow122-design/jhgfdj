package dev.asxar.auth;

public enum LicenseType {
    DAY_1("1 kunlik", 1),
    MONTH_1("1 oylik", 30),
    PREMIUM_3M("Premium 3 oy", 90),
    ADMIN("Admin", 36500);

    public final String label;
    public final int days;

    LicenseType(String label, int days) {
        this.label = label;
        this.days = days;
    }

    public static LicenseType fromString(String s) {
        return switch (s == null ? "" : s.toLowerCase()) {
            case "day_1" -> DAY_1;
            case "month_1" -> MONTH_1;
            case "premium_3m" -> PREMIUM_3M;
            case "admin" -> ADMIN;
            default -> DAY_1;
        };
    }
}