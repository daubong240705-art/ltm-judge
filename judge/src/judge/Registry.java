package judge;

import samples.*;

record Registry(String id, String variant, int port, ProblemSpec spec, Class<?> model) {
    static Registry find(String id, String version) {
        if (!version.equals("1")) throw new IllegalArgumentException();
        return switch (id) {
            case "tcp-2206-tong-cac-so-nguyen-to" -> new Registry(id, "tcp-byte", 2206, new PrimeSum(), null);
            case "tcp-2207-phep-toan-co-ban" -> new Registry(id, "tcp-data", 2207, new Arithmetic(), null);
            case "tcp-2208-hieu-cua-hai-tap-ky-tu" -> new Registry(id, "tcp-char", 2208, new Difference(), null);
            case "tcp-2209-san-pham-tinh-giam-gia-theo-gia" -> new Registry(id, "tcp-object", 2209, new Discount(), TCP.Product.class);
            case "udp-2207-tong-cac-chu-so" -> new Registry(id, "udp-text", 2207, new DigitSum(), null);
            case "udp-2209-san-pham" -> new Registry(id, "udp-object", 2209, new RestoreProduct(), UDP.Product.class);
            default -> throw new IllegalArgumentException();
        };
    }
}
