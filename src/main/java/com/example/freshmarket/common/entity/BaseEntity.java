package com.example.freshmarket.common.entity;  
  
import jakarta.persistence.*;  
import lombok.Getter;  
import org.springframework.data.annotation.CreatedDate;  
import org.springframework.data.annotation.LastModifiedDate;  
import org.springframework.data.jpa.domain.support.AuditingEntityListener;  
import java.time.LocalDateTime;  
  
@Getter  
@MappedSuperclass  
@EntityListeners(AuditingEntityListener.class)  
public abstract class BaseEntity {  
  
    @Id  
    @GeneratedValue(strategy = GenerationType.IDENTITY)  
    private Long id;  
  
    @CreatedDate  
    @Column(updatable = false)  
    private LocalDateTime createdAt;  
  
//    @LastModifiedDate
//    private LocalDateTime updatedAt;
  
    @Override  
    public boolean equals(Object o) {  
        if (this == o) return true;  
        if (!(o instanceof BaseEntity that)) return false;  
        return getId() != null && getId().equals(that.getId());  
    }  
  
    @Override  
    public int hashCode() {  
        return getClass().hashCode();  
    }  
}