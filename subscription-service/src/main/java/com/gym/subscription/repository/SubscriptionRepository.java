package com.gym.subscription.repository;

import com.gym.subscription.entity.Subscription;
import com.gym.subscription.entity.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByMemberIdAndStatus(Long memberId, SubscriptionStatus status);

    Optional<Subscription> findFirstByMemberIdOrderByEndDateDesc(Long memberId);

    List<Subscription> findByStatusAndEndDate(SubscriptionStatus status, LocalDate endDate);
}