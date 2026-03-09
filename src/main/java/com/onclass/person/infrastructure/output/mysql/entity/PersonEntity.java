package com.onclass.person.infrastructure.output.mysql.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("persons")
public class PersonEntity {

    @Id
    private Long id;

    @Column("email")
    private String email;

    @Column("normalized_email")
    private String normalizedEmail;

    @Column("enrolled_bootcamp_ids")
    private String enrolledBootcampIds;

}
