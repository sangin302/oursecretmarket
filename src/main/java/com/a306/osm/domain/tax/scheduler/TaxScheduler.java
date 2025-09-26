package com.a306.osm.domain.tax.scheduler;

import com.a306.osm.domain.tax.entity.TaxBracket;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class TaxScheduler {

    private final UserRepository userRepository;

    @Transactional
    @Scheduled(cron = "0 0 0 1 * *") // 매월 1일 자정
    public void resetTaxBrackets() {
        List<User> users = userRepository.findAll();
        for (User user : users) {
            user.updateTaxBracket(TaxBracket.BRACKET_1);
            user.resetMonthlyQuizIncome();
        }
    }
}
