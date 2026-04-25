#  Order & Inventory System

---

##  Approach & Design Decisions

This system processes customer orders against available product inventory while ensuring correctness, consistency, and safe stock updates.

### Key design decisions:
- Used **HashMap for fast product lookup (O(1))**
- Merged duplicate order items before processing
- Ensured all validations happen before stock update (atomic operation)
- Handled edge cases like invalid product, empty order, and insufficient stock
- Returned structured success and error responses

---

#  Section 1 — Order & Inventory Implementation Logic

### ✔ What the system does

The system first checks whether the order is empty. Then it validates if each product exists in inventory and whether sufficient stock is available.

Duplicate items in the order are merged before processing to avoid redundant calculations.

Only after all validations pass is the stock updated, ensuring an atomic and consistent operation. If any validation fails, the process stops and an error response is returned.

---

###  Edge Cases Handled
- Product not found in inventory  
- Requested quantity exceeds available stock  
- Duplicate product entries in a single order  
- Empty order submission  
- Invalid quantity (≤ 0)  

---

#  Section 2 — Warehouse Allocation Problem

##  Allocation Plan

### Given:
- Warehouse A: P1 = 5, P2 = 10  
- Warehouse B: P1 = 10, P2 = 5  
- Order: P1 = 8, P2 = 6  

---

###  Allocation

**P1 (8 units):**
- Warehouse A → 5 units  
- Warehouse B → 3 units  

**P2 (6 units):**
- Warehouse B → 5 units  
- Warehouse A → 1 unit  

---

###  Strategy Used

I prioritize minimizing shipment splits while ensuring full order fulfillment.

Since no single warehouse can fully satisfy demand, I distribute items based on available stock. I use one warehouse first and fulfill the remaining quantity from the other, ensuring efficient and simple logistics.

---

###  Assumptions
- Partial shipments are allowed  
- Both warehouses have similar cost and delivery speed  
- No priority difference between warehouses  
- Inventory data is accurate and real-time  
- Full order must be completed (no partial delivery allowed)  

---

#  Section 3 — System Performance & Reasoning

---

##  Q1 — Throughput Calculation

- Each order takes 2 seconds  
- System processes 5 orders in parallel  

### Calculation:
- 5 / 2 = 2.5 orders/sec  
- 2.5 × 60 = **150 orders/minute**

✔ Final Answer: **150 orders/min**

---

##  Q2 — Overload Scenario (300 orders/min)

When incoming load (300/min) exceeds system capacity (150/min), the system becomes overloaded.

Requests begin to queue, leading to increasing latency. If unmanaged, this can result in timeouts, slow responses, and possible system degradation under sustained load.

---

##  Q3 — Improvement Suggestion

I would introduce a **message queue system (Kafka or RabbitMQ)** with worker-based processing.

### Why this helps:
- Smooths traffic spikes  
- Decouples request intake from processing  
- Enables horizontal scaling of workers  
- Prevents system overload during peak traffic  

---

#  Assumptions (General System)

- Inventory data is consistent and updated in real time  
- Orders are either fully processed or rejected (no partial fulfillment)  
- System prioritizes correctness over speed in conflict cases  
- Concurrent requests may occur in real-world usage  

---

#  How to Run

```bash
javac src/InventorySystem.java
java src.InventorySystem