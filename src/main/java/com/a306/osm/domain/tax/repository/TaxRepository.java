package com.a306.osm.domain.tax.repository;

import com.a306.osm.domain.tax.entity.Tax;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaxRepository extends JpaRepository<Tax, Integer> {
}
