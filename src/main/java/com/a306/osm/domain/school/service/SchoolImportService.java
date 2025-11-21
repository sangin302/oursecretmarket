package com.a306.osm.domain.school.service;

import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.school.repository.SchoolRepository;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchoolImportService {

    private final SchoolRepository schoolRepository;

    public void importSchoolsFromCsv(String filePath) {
        log.info("학교 데이터 CSV import 시작: {}", filePath);
        int totalLines = 0;
        int importedCount = 0;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new ClassPathResource(filePath).getInputStream(),
                        StandardCharsets.UTF_8))) {
            String line;

            while ((line = br.readLine()) != null) {
                totalLines++;
                if (totalLines == 1) {
                    log.debug("헤더 행 건너뛰기: {}", line);
                    continue;
                }

                String[] fields = line.split(",");
                if (fields.length < 6) {
                    continue;
                }

                String schoolName = fields[3].trim();
                String schoolType = fields[5].trim();
                String city = fields[6].trim();

                if (!schoolType.equals("중학교") && !schoolType.equals("고등학교")) {
                    continue;
                }

                boolean boolMiddle = "중학교".equals(schoolType);
                School school = School.builder()
                        .name(schoolName)
                        .city(city)
                        .boolMiddle(boolMiddle)
                        .build();
                schoolRepository.save(school);
                importedCount++;
            }

            log.info("✅ 학교 데이터 CSV import 완료! 총 {}개 라인 중 {}개 학교 import 성공.", totalLines, importedCount);
        } catch (IOException e) {
            log.error("CSV 파일 읽기 실패: {}", e.getMessage(), e);
        }
    }
}
