package com.site.ai_service.config;

import com.site.ai_service.entity.CustomerOrder;
import com.site.ai_service.repo.CustomerOrderRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Loads the dataset (customer_orders.csv) into the database (ai_db.customer_orders)
// the first time the service starts. If the table already has rows, it does nothing.
@Component
public class DatasetLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatasetLoader.class);

    private final CustomerOrderRepo customerOrderRepo;
    private final Resource dataset;

    // dataset.location is set in config-repo/ai-service.yml
    public DatasetLoader(CustomerOrderRepo customerOrderRepo,
                         @Value("${dataset.location:classpath:dataset/customer_orders.csv}") Resource dataset) {
        this.customerOrderRepo = customerOrderRepo;
        this.dataset = dataset;
    }

    @Override
    public void run(String... args) throws Exception {
        if (this.customerOrderRepo.count() > 0) {
            log.info("ai_db.customer_orders already has {} rows, dataset not loaded again",
                    this.customerOrderRepo.count());
            return;
        }

        List<CustomerOrder> orders = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(this.dataset.getInputStream(), StandardCharsets.UTF_8))) {

            reader.readLine();   // skip the header line

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                // order_id,customer_id,customer_name,product_name,quantity,price,order_date
                String[] f = line.split(",");
                orders.add(new CustomerOrder(
                        Long.parseLong(f[0].trim()),
                        Long.parseLong(f[1].trim()),
                        f[2].trim(),
                        f[3].trim(),
                        Integer.parseInt(f[4].trim()),
                        Double.parseDouble(f[5].trim()),
                        LocalDate.parse(f[6].trim())));
            }
        }

        this.customerOrderRepo.saveAll(orders);
        log.info("Loaded {} orders from the dataset into ai_db.customer_orders", orders.size());
    }
}
