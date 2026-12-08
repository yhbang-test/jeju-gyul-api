package com.jejugyul.jeju_gyul_api.product;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "product")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    // 🔥 상품 1 : N 옵션 (3kg, 5kg, 10kg)
    @OneToMany(mappedBy = "product")
    private List<ProductOption> options = new ArrayList<>();

    protected Product() {}

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<ProductOption> getOptions() { return options; }
}