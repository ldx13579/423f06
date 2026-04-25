package com.supermarket.entity;

public enum DiscountType {
    FIXED_AMOUNT("固定金额优惠"),
    PERCENTAGE("折扣率优惠");

    private final String description;

    DiscountType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static DiscountType fromCode(int code) {
        switch (code) {
            case 1:
                return FIXED_AMOUNT;
            case 2:
                return PERCENTAGE;
            default:
                throw new IllegalArgumentException("无效的优惠类型代码: " + code);
        }
    }

    public static DiscountType fromName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("优惠类型名称不能为空");
        }
        try {
            return DiscountType.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("无效的优惠类型名称: " + name);
        }
    }

    public static void displayOptions() {
        System.out.println("优惠类型选项：");
        for (DiscountType type : DiscountType.values()) {
            System.out.println((type.ordinal() + 1) + ". " + type.getDescription());
        }
    }
}
