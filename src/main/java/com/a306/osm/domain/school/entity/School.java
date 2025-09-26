package com.a306.osm.domain.school.entity;

import com.a306.osm.domain.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "schools")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class School {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", columnDefinition = "SMALLINT")
    private Integer id;

    @Column(name = "name", length = 50)
    private String name;

    @Column(name = "city", length = 50, nullable = false)
    private String city;

    @Column(name = "bool_middle", nullable = false)
    private boolean boolMiddle;

    @Column(name = "students_num", columnDefinition = "SMALLINT", nullable = false)
    private int studentsNum;

    @Column(name = "total_tax", nullable = false)
    private long totalTax;

    @OneToMany(mappedBy = "school")
    private List<User> users = new ArrayList<>();

    @Builder
    public School(final Integer id, final String name, final String city, final boolean boolMiddle) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.boolMiddle = boolMiddle;
        this.studentsNum = 0;
        this.totalTax = 0L;
    }

    public void increaseTotalTax(final int amount) {
        this.totalTax += amount;
    }
}
