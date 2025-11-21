package com.a306.osm.domain.manito.scheduler;

import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.repository.ProductRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ManitoScheduler {

    private static final String LOG_PREFIX = "[ManitoScheduler]";

    private final ProductRepository productRepository;

    @Scheduled(fixedDelay = 5 * 60 * 1000) // 5분마다 실행
//    @Scheduled(cron = "0 0 0 * * ?") // 매일 자정에 실행
    @Transactional
    public void expireManitos() {
        log.info("{} 마니또 만료 처리 스케줄러 시작", LOG_PREFIX);
        List<Product> expiredManitos = productRepository.findExpiredManitos(LocalDate.now());

        for (Product manito : expiredManitos) {
            log.info("{} 마니또 만료: id={}, toDate={}", LOG_PREFIX, manito.getId(), manito.getToDate());
            manito.softDelete();
        }
        log.info("{} 마니또 만료 처리 스케줄러 종료. 총 {}개의 마니또 만료 처리", LOG_PREFIX, expiredManitos.size());
    }
}
