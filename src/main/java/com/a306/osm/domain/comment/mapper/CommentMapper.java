package com.a306.osm.domain.comment.mapper;

import com.a306.osm.domain.comment.dto.request.CommentCreateRequest;
import com.a306.osm.domain.comment.dto.response.CommentCreateResponse;
import com.a306.osm.domain.comment.dto.response.CommentListResponse;
import com.a306.osm.domain.comment.dto.response.CommentResponse;
import com.a306.osm.domain.comment.dto.response.CommentUpdateResponse;
import com.a306.osm.domain.comment.entity.Comment;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.user.entity.User;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * Comment 도메인의 Entity와 DTO 간 변환을 담당하는 MapStruct 매퍼
 *
 * @Mapping 어노테이션 사용 정책:
 * - 단순 Entity ↔ DTO 변환: @Mapping으로 명시적 매핑
 * - 복잡한 로직 (권한 계산, 페이지네이션): default method 사용
 * - 헬퍼 메서드: private default method 사용
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface CommentMapper {

    @Mapping(target = "commentId", source = "comment.id")
    @Mapping(target = "content", source = "comment.content")
    @Mapping(target = "nickname", source = "comment.nickname")
    @Mapping(target = "depth", source = "comment.depth")
    @Mapping(target = "groupOrder", source = "comment.groupOrder")
    @Mapping(target = "author", expression = "java(mapAuthorInfo(comment.getUser()))")
    @Mapping(target = "createdAt", source = "comment.createdAt")
    @Mapping(target = "updatedAt", source = "comment.updatedAt")
    @Mapping(target = "canEdit", expression = "java(comment.canUserModify(currentUser))")
    @Mapping(target = "canDelete", expression = "java(comment.canUserDelete(currentUser))")
    CommentResponse toCommentResponse(Comment comment, User currentUser);

    @Mapping(target = "commentId", source = "id")
    @Mapping(target = "createdAt", source = "createdAt")
    CommentCreateResponse toCommentCreateResponse(Comment comment);

    @Mapping(target = "commentId", source = "id")
    @Mapping(target = "updatedAt", source = "updatedAt")
    CommentUpdateResponse toCommentUpdateResponse(Comment comment);

    @Mapping(target = "comments", expression = "java(mapCommentResponses(comments, currentUser))")
    @Mapping(target = "pagination", expression = "java(mapPaginationInfo(comments, offset, limit, totalCount))")
    CommentListResponse toCommentListResponse(List<Comment> comments, User currentUser,
                                            int offset, int limit, long totalCount);

    default CommentResponse.AuthorInfo mapAuthorInfo(User user) {
        if (Objects.isNull(user)) {
            return new CommentResponse.AuthorInfo(null, "알 수 없음", null);
        }
        return new CommentResponse.AuthorInfo(
                user.getId(),
                user.getNickname(),
                user.getImageUrl()
        );
    }

    default List<CommentResponse> mapCommentResponses(List<Comment> comments, User currentUser) {
        return comments.stream()
                .map(comment -> toCommentResponse(comment, currentUser))
                .collect(Collectors.toList());
    }

    default CommentListResponse.PaginationInfo mapPaginationInfo(List<Comment> comments,
                                                               int offset, int limit, long totalCount) {
        return new CommentListResponse.PaginationInfo(
                offset,
                comments.size(),
                totalCount,
                (offset + limit) < totalCount
        );
    }

    default Comment fromCreateRequest(CommentCreateRequest request, User user, Product product) {
        return Comment.createRootComment(
                request.content(),
                user.getNickname(),
                user,
                product
        );
    }

    default Comment fromCreateRequestAsReply(CommentCreateRequest request, User user,
                                           Product product, Comment parentComment) {
        return Comment.createReplyComment(
                request.content(),
                user.getNickname(),
                user,
                product,
                parentComment
        );
    }
}