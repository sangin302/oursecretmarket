package com.a306.osm.global.config;

import com.a306.osm.domain.school.repository.SchoolRepository;
import com.a306.osm.domain.school.service.SchoolImportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class DataInitializerConfig {

    @Bean
    CommandLineRunner run(SchoolImportService schoolImportService, SchoolRepository schoolRepository) {
        return args -> {
            if (schoolRepository.count() == 0) { // ✅ 테이블이 비어있을 때만 실행
                schoolImportService.importSchoolsFromCsv("data/schools.csv");
            } else {
                log.warn("schools 테이블이 이미 데이터로 채워져 있습니다. import 생략.");
            }
        };
    }
}
