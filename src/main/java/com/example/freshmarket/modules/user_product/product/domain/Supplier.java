package com.example.freshmarket.modules.user_product.product.domain;

import com.example.freshmarket.common.entity.BaseEntity;
import com.example.freshmarket.common.entity.BaseMutableTimeEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "supplier")
@AttributeOverride(name = "id", column = @Column(name = "supplier_id"))
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(onlyExplicitlyIncluded = true)
public class Supplier extends BaseMutableTimeEntity {

    @ToString.Include
    @NotNull
    @Size(max = 100)
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Size(max = 100)
    @Column(name = "contact", length = 100)
    private String contact;
}