package com.a306.osm.domain.quiz.mapper;

import com.a306.osm.domain.news.entity.News;
import com.a306.osm.domain.quiz.dto.request.QuizResult;
import com.a306.osm.domain.quiz.dto.response.DailyQuizResponse;
import com.a306.osm.domain.quiz.dto.response.QuizWithNews;
import com.a306.osm.domain.quiz.entity.Quiz;
import com.a306.osm.domain.quiz.entity.QuizAnswer;
import com.a306.osm.domain.quiz.entity.QuizType;
import com.a306.osm.domain.user.entity.User;
import java.time.LocalDate;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        imports = { QuizType.class, LocalDate.class },
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface QuizMapper {

    @Mapping(source = "id", target = "quizId")
    @Mapping(source = "news", target = "news")
    QuizWithNews toQuizWithNews(Quiz quiz);

    @Mapping(source = "id", target = "newsId")
    QuizWithNews.RelatedNews toNewsResponse(News news);
    
    List<QuizWithNews> toQuizWithNews(List<Quiz> quizzes);

    @Mapping(source = "result.quizAnswer", target = "quizAnswer")
    @Mapping(source = "result.userAnswer", target = "userAnswer")
    @Mapping(source = "result.boolCorrect", target = "boolCorrect")
    @Mapping(source = "result.earnedSsal", target = "earnSsal")
    @Mapping(target = "solvedAt", expression = "java(LocalDate.now())")
    @Mapping(source = "user", target = "user")
    @Mapping(source = "quiz", target = "quiz")
    QuizAnswer toQuizAnswer(QuizResult result, User user, Quiz quiz);

    default List<QuizAnswer> toQuizAnswersList(List<QuizResult> results, User user, Quiz quiz) {
        return results.stream()
                .map(result -> toQuizAnswer(result, user, quiz))
                .toList();
    }
}
