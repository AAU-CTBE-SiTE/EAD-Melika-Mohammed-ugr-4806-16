package com.site.ai_service.service;

import com.site.ai_service.entity.CustomerOrder;
import com.site.ai_service.repo.CustomerOrderRepo;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

// How the AI answers:
// 1. read every order from the database (ai_db.customer_orders, filled from the dataset)
// 2. turn them into plain text, grouped by customer, with the order count already worked out
// 3. send that text + the user's question to Ollama and return its answer
@Service
public class AiQaService {

    private static final String SYSTEM_PROMPT = """
            You answer questions about the orders of a small electronics shop.
            Use ONLY the ORDERS DATA below. Never invent customers, products or numbers.
            Rules:
            - "How many orders" means the number of orders (rows) a customer has. It is already
              counted for you as "number of orders". Do not add up the quantities for this.
            - When asked who ordered what, write each order as "<product> <quantity>",
              for example: "Customer 102 has ordered Samsung 29".
            - Always give the customer id, and the name when it helps.
            - If the data does not have the answer, say: "I can't find that in the orders data."
            Keep the answer short.

            ORDERS DATA
            %s
            """;

    private final ChatClient chatClient;
    private final CustomerOrderRepo customerOrderRepo;
    private final String model;
    private final String ollamaUrl;

    // ChatClient.Builder is created by Spring AI from the spring.ai.ollama.* settings
    public AiQaService(ChatClient.Builder chatClientBuilder,
                       CustomerOrderRepo customerOrderRepo,
                       @Value("${spring.ai.ollama.chat.options.model:llama3.2}") String model,
                       @Value("${spring.ai.ollama.base-url:http://localhost:11434}") String ollamaUrl) {
        this.chatClient = chatClientBuilder.build();
        this.customerOrderRepo = customerOrderRepo;
        this.model = model;
        this.ollamaUrl = ollamaUrl;
    }

    // ask Ollama a question about the orders
    public String ask(String question) {
        String ordersData = buildOrdersData();
        try {
            return this.chatClient.prompt()
                    .system(SYSTEM_PROMPT.formatted(ordersData))
                    .user(question)
                    .call()
                    .content();
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not get an answer from Ollama at " + this.ollamaUrl + " (model " + this.model + "). "
                            + "Is Ollama running, and did you run 'ollama pull " + this.model + "'? "
                            + "Error: " + e.getMessage(), e);
        }
    }

    // The text the AI receives, e.g.
    //   Customer 102 (Meron Tadesse) - number of orders: 2, total spent: 697600.00 ETB
    //     - order 4: Samsung 29 (quantity 29, unit price 24000.00 ETB, date 2026-11-03)
    public String buildOrdersData() {
        List<CustomerOrder> orders = this.customerOrderRepo.findAll(Sort.by("customerId", "id"));

        // group the orders by customer id (TreeMap keeps 101, 102, 103 ... in order)
        Map<Long, List<CustomerOrder>> ordersByCustomer = orders.stream()
                .collect(Collectors.groupingBy(CustomerOrder::getCustomerId, TreeMap::new, Collectors.toList()));

        StringBuilder sb = new StringBuilder();
        sb.append("Total: ").append(ordersByCustomer.size()).append(" customers, ")
                .append(orders.size()).append(" orders\n\n");

        ordersByCustomer.forEach((customerId, customerOrders) -> {
            double totalSpent = customerOrders.stream()
                    .mapToDouble(o -> o.getQuantity() * o.getPrice())
                    .sum();

            sb.append("Customer ").append(customerId)
                    .append(" (").append(customerOrders.get(0).getCustomerName()).append(")")
                    .append(" - number of orders: ").append(customerOrders.size())
                    .append(", total spent: ").append(money(totalSpent)).append(" ETB\n");

            for (CustomerOrder o : customerOrders) {
                sb.append("  - order ").append(o.getId()).append(": ")
                        .append(o.getProductName()).append(" ").append(o.getQuantity())
                        .append(" (quantity ").append(o.getQuantity())
                        .append(", unit price ").append(money(o.getPrice())).append(" ETB")
                        .append(", date ").append(o.getOrderDate()).append(")\n");
            }
            sb.append("\n");
        });

        return sb.toString();
    }

    // all rows of the dataset table
    public List<CustomerOrder> getAllOrders() {
        return this.customerOrderRepo.findAll(Sort.by("customerId", "id"));
    }

    // rows of one customer - handy for checking the AI's answer
    public List<CustomerOrder> getOrdersByCustomerId(Long customerId) {
        return this.customerOrderRepo.findByCustomerIdOrderByIdAsc(customerId);
    }

    public String getModel() {
        return this.model;
    }

    private static String money(double amount) {
        return String.format(Locale.ROOT, "%.2f", amount);
    }
}
