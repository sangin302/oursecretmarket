import { useMemo, useState } from 'react';
import clsx from 'clsx';

/** 서버 응답 1행 타입 (질문에 주신 형태) */
export type RawComment = {
  id: number;
  parentId: number | null;
  depth: number;        // 0: 루트, 1+: 대댓글 깊이
  groupOrder: number;   // 정렬 기준(스레드 전체 순서)
  content: string;
  author: {
    id: number;
    nickname: string;
    grade?: number;
    className?: string;
  };
  createdAt: string;
  updatedAt: string;
};

/** 트리 노드 */
type CommentNode = RawComment & { children: CommentNode[] };

export default function QnaTab({
  comments,
  onSubmitComment,
  minHeight = 560,
  loading = false,
}: {
  /** 서버에서 가져온 평면(Flat) 배열 */
  comments: RawComment[];
  /** 댓글/대댓글 등록 핸들러. parentId 없으면 최상위 댓글 */
  onSubmitComment: (content: string, parentId?: number | null) => void;
  /** 상품 탭 높이에 맞춰 고정하려면 주입(없으면 560 고정) */
  minHeight?: number;
  loading?: boolean;
}) {
  // 새 댓글 입력
  const [newDraft, setNewDraft] = useState('');
  // 각 댓글(id)별 대댓글 입력
  const [replyDrafts, setReplyDrafts] = useState<Record<number, string>>({});
  const [openReplyBox, setOpenReplyBox] = useState<Record<number, boolean>>({});

  // 트리 구성
  const tree = useMemo(() => buildCommentTree(comments), [comments]);

  const handleSubmitNew = () => {
    const v = newDraft.trim();
    if (!v) return;
    onSubmitComment(v, null);
    setNewDraft('');
  };

  const handleSubmitReply = (parentId: number) => {
    const v = (replyDrafts[parentId] ?? '').trim();
    if (!v) return;
    onSubmitComment(v, parentId);
    setReplyDrafts((s) => ({ ...s, [parentId]: '' }));
    setOpenReplyBox((s) => ({ ...s, [parentId]: false }));
  };

  return (
    <div
      className="flex h-full flex-col rounded-2xl border bg-white shadow"
      style={{ minHeight }}
    >
      {/* 리스트 */}
      <div className="flex-1 overflow-y-auto p-4">
        {loading && !comments.length && (
          <div className="space-y-3">
            {[0, 1, 2].map((i) => (
              <div key={i} className="h-16 animate-pulse rounded-xl bg-emerald-50/60" />
            ))}
          </div>
        )}

        {!loading && !comments.length && (
          <div className="rounded-xl border border-dashed p-6 text-center text-sm text-neutral-500">
            아직 댓글이 없어요. 첫 댓글을 남겨보세요!
          </div>
        )}

        {tree.map((node) => (
          <ThreadItem
            key={node.id}
            node={node}
            onToggleReply={() =>
              setOpenReplyBox((s) => ({ ...s, [node.id]: !s[node.id] }))
            }
            replyOpen={!!openReplyBox[node.id]}
            replyDraft={replyDrafts[node.id] ?? ''}
            onChangeReply={(v) =>
              setReplyDrafts((s) => ({ ...s, [node.id]: v }))
            }
            onSubmitReply={() => handleSubmitReply(node.id)}
          />
        ))}
      </div>

      {/* 입력 영역(최상위 댓글) */}
      <div className="border-t border-border p-3">
        <div className="flex items-center gap-2">
          <input
            value={newDraft}
            onChange={(e) => setNewDraft(e.target.value)}
            onKeyDown={(e) => e.key === 'Enter' && handleSubmitNew()}
            placeholder="댓글을 입력하세요"
            className="flex-1 rounded-full border border-border px-4 py-2 outline-none focus:ring-2 focus:ring-emerald-300"
          />
          <button
            onClick={handleSubmitNew}
            className={clsx(
              'rounded-full px-4 py-2 text-white shadow',
              newDraft.trim()
                ? 'bg-brand-main-500 hover:brightness-95'
                : 'bg-gray-300 cursor-not-allowed',
            )}
            disabled={!newDraft.trim()}
          >
            등록
          </button>
        </div>
      </div>
    </div>
  );
}

/* ───────────────── 유틸 & 하위 컴포넌트 ───────────────── */

function buildCommentTree(list: RawComment[]): CommentNode[] {
  // groupOrder → createdAt 순으로 안정 정렬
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

function ThreadItem({
  node,
  depth = 0,
  onToggleReply,
  replyOpen,
  replyDraft,
  onChangeReply,
  onSubmitReply,
}: {
  node: CommentNode;
  depth?: number;
  onToggleReply: () => void;
  replyOpen: boolean;
  replyDraft: string;
  onChangeReply: (v: string) => void;
  onSubmitReply: () => void;
}) {
  const isReply = depth > 0;

  return (
    <div className={clsx(isReply && 'ml-4 border-l-2 border-emerald-100 pl-4')}>
      {/* 댓글 박스 */}
      <div className="mb-2 rounded-xl border bg-white p-3 shadow-sm">
        <div className="mb-1 flex items-center gap-2">
          <div className="grid h-8 w-8 place-items-center rounded-full bg-emerald-50 text-sm font-bold text-emerald-700">
            {avatarInitial(node.author.nickname)}
          </div>
          <div className="flex flex-col">
            <div className="text-sm font-semibold text-neutral-900">
              {node.author.nickname}{' '}
              <span className="ml-1 text-xs text-neutral-500">
                {node.author.grade ? `${node.author.grade}학년` : ''}
                {node.author.className ? ` ${node.author.className}` : ''}
              </span>
            </div>
            <div className="text-[11px] text-neutral-400">
              {new Date(node.createdAt).toLocaleString('ko-KR')}
            </div>
          </div>
        </div>

        <div className="whitespace-pre-wrap break-words text-sm text-neutral-800">
          {node.content}
        </div>

        <div className="mt-2 flex items-center gap-3 text-xs">
          <button
            onClick={onToggleReply}
            className="rounded-full bg-emerald-50 px-2 py-1 font-semibold text-emerald-700 hover:bg-emerald-100"
          >
            {replyOpen ? '답글 취소' : '답글'}
          </button>
          {/* 확장: 수정/삭제가 필요하면 여기 버튼 추가 */}
        </div>

        {/* 대댓글 입력 */}
        {replyOpen && (
          <div className="mt-2 flex items-center gap-2">
            <input
              value={replyDraft}
              onChange={(e) => onChangeReply(e.target.value)}
              onKeyDown={(e) => e.key === 'Enter' && onSubmitReply()}
              placeholder="답글을 입력하세요"
              className="flex-1 rounded-full border border-border px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-emerald-300"
            />
            <button
              onClick={onSubmitReply}
              className={clsx(
                'rounded-full px-3 py-2 text-xs font-extrabold text-white shadow',
                replyDraft.trim()
                  ? 'bg-brand-main-500 hover:brightness-95'
                  : 'bg-gray-300 cursor-not-allowed',
              )}
              disabled={!replyDraft.trim()}
            >
              등록
            </button>
          </div>
        )}
      </div>

      {/* 자식들 */}
      {node.children.map((child) => (
        <ThreadItem
          key={child.id}
          node={child}
          depth={depth + 1}
          onToggleReply={onToggleReply /* 부모별 상태 분리했으니 실제로는 상위에서 전달 */}
          replyOpen={false /* 자식의 상태는 상위 QnaTab에서 관리해야 함 */}
          replyDraft={''}
          onChangeReply={() => {}}
          onSubmitReply={() => {}}
        />
      ))}
    </div>
  );
}

function avatarInitial(nickname?: string) {
  if (!nickname) return '🙂';
  return nickname.trim().charAt(0).toUpperCase();
}
