package com.gym.subscription;

import com.gym.common.config.CommonConfig;
import com.gym.subscription.entity.Plan;
import com.gym.subscription.repository.PlanRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import(CommonConfig.class)
public class SubscriptionServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SubscriptionServiceApplication.class, args);
    }

    /** Creates the three default plans. */
    @Bean
    CommandLineRunner createPlans(PlanRepository plans) {
        return args -> {
            if (plans.count() == 0) {
                plans.save(plan("Monthly", 30, 300.0));
                plans.save(plan("Quarterly", 90, 800.0));
                plans.save(plan("Yearly", 365, 2800.0));
            }
        };
    }

    private Plan plan(String name, int days, double price) {
        Plan p = new Plan();
        p.setName(name);
        p.setDurationDays(days);
        p.setPrice(price);
        p.setActive(true);
        return p;
    }
}