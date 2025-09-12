// src/shared/utils/commentUtils.ts

import type { RawComment, CommentNode } from "../../features/products/types/comment.model";


export function buildCommentTree(list: RawComment[]): CommentNode[] {
    const sorted = [...list].sort((a, b) => {
        if (a.groupOrder !== b.groupOrder) return a.groupOrder - b.groupOrder;
        return new Date(a.createdAt).getTime() - new Date(b.createdAt).getTime();
    });

    const map = new Map<number, CommentNode>();
    const roots: CommentNode[] = [];

    for (const c of sorted) {
        const node: CommentNode = { ...c, children: [] };
        map.set(c.id, node);
    }

    for (const c of sorted) {
        const node = map.get(c.id)!;
        if (c.parentId && map.has(c.parentId)) {
            map.get(c.parentId)!.children.push(node);
        } else {
            roots.push(node);
        }
    }

    return roots;
}

export function avatarInitial(nickname?: string): string {
    if (!nickname) return '🙂';
    return nickname.trim().charAt(0).toUpperCase();
}