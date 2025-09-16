package com.a306.osm.domain.school.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "schools")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class School {

    @Id
    @Column(name = "id", columnDefinition = "SMALLINT")
    private Integer id;

    @Column(name = "name", length = 50)
    private String name;

    @Column(name = "bool_middle", nullable = false)
    private boolean boolMiddle;

    @Column(name = "students_num", columnDefinition = "SMALLINT", nullable = false)
    private int studentsNum;

    @Column(name = "total_tax", nullable = false)
    private int totalTax;
}
