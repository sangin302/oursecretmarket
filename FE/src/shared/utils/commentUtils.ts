// src/shared/utils/commentUtils.ts

import type { RawComment, CommentNode } from '../../features/products/types/comment.model';

export function buildCommentTree(list: RawComment[] | null | undefined): CommentNode[] {
  if (!list || !Array.isArray(list)) {
    return [];
  }

  // 우선 생성 시간으로 정렬 (오래된 것부터)
  const sorted = [...list].sort((a, b) => {
    return new Date(a.createdAt).getTime() - new Date(b.createdAt).getTime();
  });

  const roots: CommentNode[] = [];
  const allNodes = new Map<number, CommentNode>();

  // 모든 노드를 생성하고 맵에 저장
  for (const comment of sorted) {
    const node: CommentNode = { ...comment, children: [] };
    allNodes.set(comment.commentId, node);
  }

  // 부모-자식 관계 설정
  for (const comment of sorted) {
    const node = allNodes.get(comment.commentId)!;

    if (comment.depth === 1) {
      // 원댓글인 경우 루트에 추가
      roots.push(node);
    } else if (comment.depth === 2) {
      // 대댓글인 경우, 가장 가까운 이전 원댓글을 부모로 설정
      let parent: CommentNode | null = null;

      // 이 댓글보다 먼저 생성된 원댓글들 중 가장 최근 것을 찾기
      for (let i = sorted.length - 1; i >= 0; i--) {
        const potentialParent = sorted[i];
        if (
          potentialParent.depth === 1 &&
          new Date(potentialParent.createdAt).getTime() < new Date(comment.createdAt).getTime()
        ) {
          parent = allNodes.get(potentialParent.commentId)!;
          break;
        }
      }

      if (parent) {
        parent.children.push(node);
      } else {
        // 부모를 찾을 수 없는 경우 루트에 추가
        roots.push(node);
      }
    }
  }

  // 최종 결과를 groupOrder 기준으로 정렬
  return roots.sort((a, b) => {
    if (a.groupOrder !== b.groupOrder) return a.groupOrder - b.groupOrder;
    return new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime(); // 최신순
  });
}

export function avatarInitial(nickname?: string): string {
  if (!nickname) return '🙂';
  return nickname.trim().charAt(0).toUpperCase();
}
