import json
import os
from typing import List, Dict, Any, Optional
import chromadb
from chromadb.config import Settings
from sentence_transformers import SentenceTransformer
import logging

from app.core.logging import log as logger


class VectorStore:
    """벡터 저장소 관리 클래스"""

    def __init__(self, persist_directory: str = "./chroma_db"):
        self.persist_directory = persist_directory
        self.embedding_model = SentenceTransformer('jhgan/ko-sbert-multitask')
        self.client = None
        self.profanity_collection = None
        self.policy_collection = None

        self._initialize_chroma()
        logger.info("[VectorStore] 벡터 저장소 초기화 완료")

    def _initialize_chroma(self):
        """ChromaDB 클라이언트 초기화"""
        try:
            self.client = chromadb.PersistentClient(
                path=self.persist_directory,
                settings=Settings(anonymized_telemetry=False)
            )

            # 욕설 컬렉션 생성 또는 가져오기 (임베딩 함수 비활성화)
            self.profanity_collection = self.client.get_or_create_collection(
                name="profanity_words",
                metadata={"description": "Korean profanity words collection"},
                embedding_function=None  # 직접 임베딩 제공
            )

            # 정책 문서 컬렉션 생성 또는 가져오기 (임베딩 함수 비활성화)
            self.policy_collection = self.client.get_or_create_collection(
                name="policy_documents",
                metadata={"description": "Service policy documents collection"},
                embedding_function=None  # 직접 임베딩 제공
            )

            logger.info("[VectorStore] ChromaDB 클라이언트 초기화 성공")

        except Exception as e:
            logger.error(f"[VectorStore] ChromaDB 초기화 실패: {e}")
            raise

    def load_profanity_data(self, json_file_path: str) -> bool:
        """욕설 데이터를 JSON 파일에서 로드하여 벡터 DB에 저장"""
        try:
            with open(json_file_path, 'r', encoding='utf-8') as f:
                data = json.load(f)

            words = data.get('words', [])

            # 이미 데이터가 있는지 확인
            existing_count = self.profanity_collection.count()
            if existing_count > 0:
                logger.info(f"[VectorStore] 이미 {existing_count}개의 욕설 데이터가 존재함")
                return True

            # 임베딩 생성
            logger.info(f"[VectorStore] {len(words)}개 욕설 단어 임베딩 생성 중...")
            embeddings = self.embedding_model.encode(words)

            # ChromaDB에 저장
            ids = [f"profanity_{i}" for i in range(len(words))]
            metadatas = [{"word": word, "type": "profanity"} for word in words]

            self.profanity_collection.add(
                embeddings=embeddings.tolist(),
                documents=words,
                metadatas=metadatas,
                ids=ids
            )

            logger.info(f"[VectorStore] {len(words)}개 욕설 데이터 저장 완료")
            return True

        except Exception as e:
            logger.error(f"[VectorStore] 욕설 데이터 로드 실패: {e}")
            return False

    def load_policy_documents(self, policy_file_path: str) -> bool:
        """정책 문서를 로드하여 청크 단위로 벡터 DB에 저장"""
        try:
            with open(policy_file_path, 'r', encoding='utf-8') as f:
                content = f.read()

            # 이미 데이터가 있는지 확인
            existing_count = self.policy_collection.count()
            if existing_count > 0:
                logger.info(f"[VectorStore] 이미 {existing_count}개의 정책 문서 청크가 존재함")
                return True

            # 문서를 섹션별로 분할
            chunks = self._split_policy_document(content)

            if not chunks:
                logger.warning("[VectorStore] 정책 문서 청크가 비어있음")
                return False

            # 임베딩 생성
            logger.info(f"[VectorStore] {len(chunks)}개 정책 문서 청크 임베딩 생성 중...")
            embeddings = self.embedding_model.encode(chunks)

            # ChromaDB에 저장
            ids = [f"policy_chunk_{i}" for i in range(len(chunks))]
            metadatas = [{"chunk_id": i, "type": "policy"} for i in range(len(chunks))]

            self.policy_collection.add(
                embeddings=embeddings.tolist(),
                documents=chunks,
                metadatas=metadatas,
                ids=ids
            )

            logger.info(f"[VectorStore] {len(chunks)}개 정책 문서 청크 저장 완료")
            return True

        except Exception as e:
            logger.error(f"[VectorStore] 정책 문서 로드 실패: {e}")
            return False

    def _split_policy_document(self, content: str) -> List[str]:
        """정책 문서를 의미 있는 청크로 분할"""
        chunks = []

        # 섹션별로 분할 (## 또는 ### 기준)
        sections = content.split('\n## ')
        for i, section in enumerate(sections):
            if i > 0:  # 첫 번째는 제목이므로 제외
                section = '## ' + section

            # 긴 섹션은 하위 섹션으로 추가 분할
            if len(section) > 1000:
                subsections = section.split('\n### ')
                for j, subsection in enumerate(subsections):
                    if j > 0:
                        subsection = '### ' + subsection
                    if subsection.strip():
                        chunks.append(subsection.strip())
            else:
                if section.strip():
                    chunks.append(section.strip())

        # 빈 청크 제거
        chunks = [chunk for chunk in chunks if len(chunk.strip()) > 50]

        return chunks

    def search_similar_profanity(self, text: str, threshold: float = 0.95, n_results: int = 5) -> List[Dict[str, Any]]:
        """유사한 욕설 검색"""
        try:
            # 입력 텍스트 임베딩
            query_embedding = self.embedding_model.encode([text])

            # 유사도 검색
            results = self.profanity_collection.query(
                query_embeddings=query_embedding.tolist(),
                n_results=n_results,
                include=['documents', 'distances', 'metadatas']
            )

            # 결과 정리
            similar_words = []
            if results['documents'] and len(results['documents'][0]) > 0:
                for i, (doc, distance, metadata) in enumerate(zip(
                    results['documents'][0],
                    results['distances'][0],
                    results['metadatas'][0]
                )):
                    similarity = 1 - distance  # distance를 similarity로 변환
                    if similarity >= threshold:
                        similar_words.append({
                            'word': doc,
                            'similarity': similarity,
                            'metadata': metadata
                        })

            return similar_words

        except Exception as e:
            logger.error(f"[VectorStore] 욕설 유사도 검색 실패: {e}")
            return []

    def search_relevant_policy(self, text: str, n_results: int = 3) -> List[Dict[str, Any]]:
        """관련 정책 문서 검색"""
        try:
            # 입력 텍스트 임베딩
            query_embedding = self.embedding_model.encode([text])

            # 관련 정책 문서 검색
            results = self.policy_collection.query(
                query_embeddings=query_embedding.tolist(),
                n_results=n_results,
                include=['documents', 'distances', 'metadatas']
            )

            # 결과 정리
            relevant_policies = []
            if results['documents'] and len(results['documents'][0]) > 0:
                for doc, distance, metadata in zip(
                    results['documents'][0],
                    results['distances'][0],
                    results['metadatas'][0]
                ):
                    relevant_policies.append({
                        'content': doc,
                        'relevance_score': 1 - distance,
                        'metadata': metadata
                    })

            return relevant_policies

        except Exception as e:
            logger.error(f"[VectorStore] 정책 문서 검색 실패: {e}")
            return []

    def get_collection_stats(self) -> Dict[str, int]:
        """컬렉션 통계 반환"""
        try:
            return {
                'profanity_count': self.profanity_collection.count(),
                'policy_count': self.policy_collection.count()
            }
        except Exception as e:
            logger.error(f"[VectorStore] 통계 조회 실패: {e}")
            return {'profanity_count': 0, 'policy_count': 0}