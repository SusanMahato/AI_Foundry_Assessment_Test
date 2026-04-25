import java.util.*;

class Product {
    String productId;
    String name;
    int stock;

    Product(String productId, String name, int stock) {
        this.productId = productId;
        this.name = name;
        this.stock = stock;
    }
}

class OrderItem {
    String productId;
    int quantity;

    OrderItem(String productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }
}

public class InventorySystem {

    public static Map<String, Object> processOrder(
            List<Product> products,
            List<OrderItem> orderItems) {

        Map<String, Object> response = new HashMap<>();

        // 1. Empty order check
        if (orderItems == null || orderItems.isEmpty()) {
            response.put("status", "error");
            response.put("message", "Order has no items");
            return response;
        }

        // 2. Convert products to map
        Map<String, Product> productMap = new HashMap<>();
        for (Product p : products) {
            productMap.put(p.productId, p);
        }

        // 3. Merge duplicate items + validate quantity
        Map<String, Integer> mergedOrder = new HashMap<>();
        for (OrderItem item : orderItems) {

            // ❌ Invalid quantity
            if (item.quantity <= 0) {
                response.put("status", "error");
                response.put("message",
                        "Invalid quantity for product " + item.productId);
                return response;
            }

            mergedOrder.put(
                item.productId,
                mergedOrder.getOrDefault(item.productId, 0) + item.quantity
            );
        }

        // 4. Validate product existence & stock
        for (Map.Entry<String, Integer> entry : mergedOrder.entrySet()) {
            String pid = entry.getKey();
            int qty = entry.getValue();

            if (!productMap.containsKey(pid)) {
                response.put("status", "error");
                response.put("message", "Product " + pid + " does not exist");
                return response;
            }

            Product product = productMap.get(pid);

            if (qty > product.stock) {
                response.put("status", "error");
                response.put("message",
                        "Insufficient stock for " + product.name +
                        " (Available: " + product.stock +
                        ", Requested: " + qty + ")");
                return response;
            }
        }

        // 5. Deduct stock
        for (Map.Entry<String, Integer> entry : mergedOrder.entrySet()) {
            Product product = productMap.get(entry.getKey());
            product.stock -= entry.getValue();
        }

        // 6. Prepare success response
        List<Map<String, Object>> updatedStock = new ArrayList<>();
        for (Product p : products) {
            Map<String, Object> item = new HashMap<>();
            item.put("product_id", p.productId);
            item.put("name", p.name);
            item.put("stock", p.stock);
            updatedStock.add(item);
        }

        response.put("status", "success");
        response.put("message", "Order processed successfully");
        response.put("updated_stock", updatedStock);

        return response;
    }
}