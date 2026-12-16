package com.gym.subscription.service;

import com.gym.common.exception.AccessDeniedException;
import com.gym.common.exception.InvalidOperationException;
import com.gym.common.exception.ResourceNotFoundException;
import com.gym.common.security.RequiresRole;
import com.gym.common.security.Role;
import com.gym.subscription.client.MemberClient;
import com.gym.subscription.entity.Plan;
import com.gym.subscription.entity.Subscription;
import com.gym.subscription.entity.SubscriptionStatus;
import com.gym.subscription.repository.PlanRepository;
import com.gym.subscription.repository.SubscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class SubscriptionService {

    private final PlanRepository plans;
    private final SubscriptionRepository subscriptions;
    private final MemberClient memberClient;

    public SubscriptionService(PlanRepository plans, SubscriptionRepository subscriptions, MemberClient memberClient) {
        this.plans = plans;
        this.subscriptions = subscriptions;
        this.memberClient = memberClient;
    }

    // ---------------- plans ----------------

    /** FR5 */
    @RequiresRole({Role.MEMBER, Role.ADMIN})
    public List<Plan> listPlans() {
        return plans.findByActiveTrue();
    }

    /** FR10 */
    @RequiresRole(Role.ADMIN)
    public Plan createPlan(Plan plan) {
        checkPlan(plan);
        plan.setPlanId(null);
        plan.setActive(true);
        return plans.save(plan);
    }

    /** FR10 */
    @RequiresRole(Role.ADMIN)
    public Plan updatePlan(Long planId, Plan changes) {
        checkPlan(changes);
        Plan plan = findPlan(planId);
        plan.setName(changes.getName());
        plan.setDurationDays(changes.getDurationDays());
        plan.setPrice(changes.getPrice());
        return plans.save(plan);
    }

    /** FR10 */
    @RequiresRole(Role.ADMIN)
    public void deactivatePlan(Long planId) {
        Plan plan = findPlan(planId);
        plan.setActive(false);
        plans.save(plan);
    }

    // ---------------- subscriptions ----------------

    /** FR6 - BR1: only one ACTIVE subscription per member. */
    @RequiresRole(Role.MEMBER)
    @Transactional
    public Subscription subscribe(Long memberId, Long planId) {
        memberClient.getMember(memberId);              // service-to-service call
        Plan plan = findPlan(planId);
        if (!plan.isActive()) {
            throw new InvalidOperationException("This plan is no longer available");
        }
        refreshExpired(memberId);
        if (!subscriptions.findByMemberIdAndStatus(memberId, SubscriptionStatus.ACTIVE).isEmpty()) {
            throw new InvalidOperationException("Member already has an active subscription");
        }
        Subscription s = new Subscription();
        s.setMemberId(memberId);
        s.setPlan(plan);
        s.setStartDate(LocalDate.now());
        s.setEndDate(LocalDate.now().plusDays(plan.getDurationDays()));
        s.setStatus(SubscriptionStatus.ACTIVE);
        return subscriptions.save(s);
    }

    /** FR7 */
    @RequiresRole(Role.MEMBER)
    @Transactional
    public Subscription renewSubscription(Long subscriptionId, Long memberId) {
        refreshExpired(memberId);
        Subscription s = findOwned(subscriptionId, memberId);
        if (s.getStatus() == SubscriptionStatus.CANCELLED) {
            throw new InvalidOperationException("A cancelled subscription cannot be renewed. Please subscribe again.");
        }
        int days = s.getPlan().getDurationDays();
        if (s.getStatus() == SubscriptionStatus.ACTIVE) {
            s.setEndDate(s.getEndDate().plusDays(days));
        } else {
            if (!subscriptions.findByMemberIdAndStatus(memberId, SubscriptionStatus.ACTIVE).isEmpty()) {
                throw new InvalidOperationException("Member already has an active subscription");
            }
            s.setStartDate(LocalDate.now());
            s.setEndDate(LocalDate.now().plusDays(days));
            s.setStatus(SubscriptionStatus.ACTIVE);
        }
        return subscriptions.save(s);
    }

    /** FR8 */
    @RequiresRole(Role.MEMBER)
    public Subscription cancelSubscription(Long subscriptionId, Long memberId) {
        Subscription s = findOwned(subscriptionId, memberId);
        if (s.getStatus() == SubscriptionStatus.CANCELLED) {
            throw new InvalidOperationException("Subscription is already cancelled");
        }
        s.setStatus(SubscriptionStatus.CANCELLED);
        return subscriptions.save(s);
    }

    /** FR9 */
    @RequiresRole(Role.MEMBER)
    @Transactional
    public Subscription getSubscriptionStatus(Long memberId) {
        refreshExpired(memberId);
        return subscriptions.findFirstByMemberIdOrderByEndDateDesc(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("No subscription found for this member"));
    }

    /** Used by SubscriptionExpiryAspect: true only if ACTIVE and not past the end date. */
    @RequiresRole({Role.MEMBER, Role.ADMIN, Role.SYSTEM})
    @Transactional
    public boolean isSubscriptionActive(Long memberId) {
        refreshExpired(memberId);
        return !subscriptions.findByMemberIdAndStatus(memberId, SubscriptionStatus.ACTIVE).isEmpty();
    }

    /** Used by the Notification Service: ACTIVE subscriptions that end in exactly the given number of days. */
    @RequiresRole({Role.SYSTEM, Role.ADMIN})
    public List<Subscription> getExpiringSubscriptions(int days) {
        return subscriptions.findByStatusAndEndDate(SubscriptionStatus.ACTIVE, LocalDate.now().plusDays(days));
    }

    /** FR19 (subscriptions part) */
    @RequiresRole(Role.ADMIN)
    public List<Subscription> listSubscriptions() {
        return subscriptions.findAll();
    }

    // ---------------- helpers ----------------

    /** Marks ACTIVE subscriptions whose end date has passed as EXPIRED. */
    private void refreshExpired(Long memberId) {
        for (Subscription s : subscriptions.findByMemberIdAndStatus(memberId, SubscriptionStatus.ACTIVE)) {
            if (s.getEndDate().isBefore(LocalDate.now())) {
                s.setStatus(SubscriptionStatus.EXPIRED);
                subscriptions.save(s);
            }
        }
    }

    private void checkPlan(Plan plan) {
        if (plan.getName() == null || plan.getName().isBlank() || plan.getDurationDays() < 1 || plan.getPrice() <= 0) {
            throw new InvalidOperationException("A plan needs a name, durationDays of at least 1 and a positive price");
        }
    }

    private Plan findPlan(Long planId) {
        return plans.findById(planId).orElseThrow(() -> new ResourceNotFoundException("Plan " + planId + " not found"));
    }

    private Subscription findOwned(Long subscriptionId, Long memberId) {
        Subscription s = subscriptions.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription " + subscriptionId + " not found"));
        if (!s.getMemberId().equals(memberId)) {
            throw new AccessDeniedException("This subscription belongs to another member");
        }
        return s;
    }
}