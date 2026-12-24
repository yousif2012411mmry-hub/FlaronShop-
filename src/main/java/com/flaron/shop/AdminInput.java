package com.flaron.shop;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AdminInput {
    public enum Action { NEW_CATEGORY, NEW_PRODUCT, CATEGORY_NAME, CATEGORY_SLOT, PRODUCT_NAME, PRODUCT_AMOUNT, PRODUCT_BUY_PRICE, PRODUCT_SELL_PRICE, PRODUCT_SLOT }
    public static class Request {
        private final Action action;
        private final String categoryId;
        private final String productId;
        private final String material;
        public Request(Action action, String categoryId, String productId, String material) {
            this.action = action; this.categoryId = categoryId; this.productId = productId; this.material = material;
        }
        public Action getAction() { return action; }
        public String getCategoryId() { return categoryId; }
        public String getProductId() { return productId; }
        public String getMaterial() { return material; }
    }
    private final Map<UUID, Request> requests = new HashMap<UUID, Request>();
    public void begin(UUID player, Request request) { requests.put(player, request); }
    public Request get(UUID player) { return requests.get(player); }
    public void clear(UUID player) { requests.remove(player); }
}
