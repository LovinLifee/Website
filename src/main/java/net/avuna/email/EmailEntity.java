package net.avuna.email;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnTransformer;

@Entity
@Getter
@Setter
@Table(name="subscriber_email_list")
public class EmailEntity {

    @Id
    @Column(nullable = false)
    private Integer id;

    @ColumnTransformer(write = "LOWER(?)")
    @Column(nullable = false, unique = true)
    private String email;

}
