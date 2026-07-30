package com.aijobhunter.billing.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "subscription_plans")
public class SubscriptionPlan {

    @Id
    @Column(length = 64)
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false)
    private int maxMembers;

    @Column(nullable = false)
    private long monthlyAiTokens;

    @Column(nullable = false)
    private int maxJobSources;

    @Column(nullable = false)
    private boolean active = true;

    protected SubscriptionPlan() {
    }

    public SubscriptionPlan(String code, String name, int maxMembers, long monthlyAiTokens, int maxJobSources) {
        this.code = code;
        this.name = name;
        this.maxMembers = maxMembers;
        this.monthlyAiTokens = monthlyAiTokens;
        this.maxJobSources = maxJobSources;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getMaxMembers() {
        return maxMembers;
    }

    public long getMonthlyAiTokens() {
        return monthlyAiTokens;
    }

    public int getMaxJobSources() {
        return maxJobSources;
    }

    public boolean isActive() {
        return active;
    }
}
