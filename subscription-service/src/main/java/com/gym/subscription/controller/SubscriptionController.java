package com.gym.subscription.controller;

import com.gym.common.security.UserContext;
import com.gym.subscription.entity.Plan;
import com.gym.subscription.entity.Subscription;
import com.gym.subscription.service.SubscriptionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class SubscriptionController {

    private final SubscriptionService service;

    public SubscriptionController(SubscriptionService service) {
        this.service = service;
    }

    // ---- plans ----

    @GetMapping("/plans")
    public List<Plan> listPlans() {
        return service.listPlans();
    }

    @PostMapping("/plans")
    public ResponseEntity<Plan> createPlan(@RequestBody Plan plan) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createPlan(plan));
    }

    @PutMapping("/plans/{id}")
    public Plan updatePlan(@PathVariable Long id, @RequestBody Plan plan) {
        return service.updatePlan(id, plan);
    }

    @DeleteMapping("/plans/{id}")
    public Map<String, String> deactivatePlan(@PathVariable Long id) {
        service.deactivatePlan(id);
        return Map.of("message", "Plan " + id + " deactivated");
    }

    // ---- subscriptions ----

    @PostMapping("/subscriptions")
    public ResponseEntity<Subscription> subscribe(@RequestBody Map<String, Long> body) {
        Subscription s = service.subscribe(UserContext.requireUserId(), body.get("planId"));
        return ResponseEntity.status(HttpStatus.CREATED).body(s);
    }

    @PutMapping("/subscriptions/{id}/renew")
    public Subscription renew(@PathVariable Long id) {
        return service.renewSubscription(id, UserContext.requireUserId());
    }

    @PutMapping("/subscriptions/{id}/cancel")
    public Subscription cancel(@PathVariable Long id) {
        return service.cancelSubscription(id, UserContext.requireUserId());
    }

    @GetMapping("/subscriptions/me")
    public Subscription myStatus() {
        return service.getSubscriptionStatus(UserContext.requireUserId());
    }

    @GetMapping("/subscriptions")
    public List<Subscription> listAll() {
        return service.listSubscriptions();
    }

    /** Internal: used by the booking check (SubscriptionExpiryAspect). */
    @GetMapping("/subscriptions/member/{memberId}/active")
    public boolean isActive(@PathVariable Long memberId) {
        return service.isSubscriptionActive(memberId);
    }

    /** Internal: used by the Notification Service. */
    @GetMapping("/subscriptions/expiring")
    public List<Subscription> expiring(@RequestParam(defaultValue = "3") int days) {
        return service.getExpiringSubscriptions(days);
    }
}