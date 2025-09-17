"""
요약 설정 관리 서비스
TextRank, AI 요약 설정 및 동적 구성 관리
"""
import logging
from typing import Dict, Any, Optional
from dataclasses import dataclass, asdict


logger = logging.getLogger(__name__)


# 요약 방식: AI 우선, TextRank 폴백
SUMMARY_MODE = "ai_preferred"


@dataclass
class TextRankConfig:
    """TextRank 설정"""
    max_features: int = 1000
    ngram_range: tuple = (1, 2)
    min_sentence_length: int = 15
    max_sentences: int = 3
    damping: float = 0.85
    max_iter: int = 100
    tolerance: float = 1e-6


@dataclass
class AIConfig:
    """AI 요약 설정"""
    model: str = "gpt-5-mini"
    max_tokens: int = 1000
    temperature: float = 0.3
    max_retries: int = 2
    timeout: float = 30.0
    enable_fallback: bool = True


@dataclass
class SummaryLimits:
    """요약 길이 제한"""
    min_input_length: int = 50
    max_input_length: int = 3000
    min_output_length: int = 10
    max_output_length: int = 500
    target_summary_length: tuple = (400, 500)


@dataclass
class QualityThresholds:
    """품질 임계값"""
    min_compression_ratio: float = 0.1  # 최소 압축률
    max_compression_ratio: float = 0.8  # 최대 압축률
    min_readability_score: float = 0.6  # 가독성 점수
    similarity_threshold: float = 0.3   # 원문과의 유사도


class SummaryConfigService:
    """요약 설정 관리 서비스"""
    
    def __init__(self):
        # 기본 설정
        self.textrank_config = TextRankConfig()
        self.ai_config = AIConfig()
        self.limits = SummaryLimits()
        self.quality_thresholds = QualityThresholds()
        
        # 카테고리별 설정
        self.category_configs = {}
        
        # 실험적 설정 (A/B 테스트용)
        self.experimental_configs = {}
        
        logger.info("요약 설정 서비스 초기화 완료 - AI 우선, TextRank 폴백")
    
    def get_mode(self) -> str:
        """현재 요약 모드 반환"""
        return SUMMARY_MODE
    
    def get_config(self):
        """설정 객체 반환 (하위 호환성을 위해)"""
        class Config:
            def __init__(self, parent_service):
                self.mode = SUMMARY_MODE
                self.textrank = {
                    "max_sentences": parent_service.textrank_config.max_sentences,
                    "max_features": parent_service.textrank_config.max_features,
                    "min_sentence_length": parent_service.textrank_config.min_sentence_length
                }
                self.ai = {
                    "temperature": parent_service.ai_config.temperature,
                    "max_tokens": parent_service.ai_config.max_tokens,
                    "model": parent_service.ai_config.model
                }
        
        return Config(self)
    
    def update_config(self, config_dict: Dict[str, Any]):
        """설정 업데이트 (하위 호환성을 위해)"""
        # AI 설정 업데이트
        if "ai" in config_dict:
            self.update_ai_config(config_dict["ai"])
        
        # TextRank 설정 업데이트  
        if "textrank" in config_dict:
            self.update_textrank_config(config_dict["textrank"])
        
        return self.get_config()
    
    def get_textrank_config(self, category: str = None) -> TextRankConfig:
        """TextRank 설정 조회"""
        if category and category in self.category_configs:
            return self.category_configs[category].get("textrank", self.textrank_config)
        return self.textrank_config
    
    def update_textrank_config(self, config: Dict[str, Any], category: str = None):
        """TextRank 설정 업데이트"""
        if category:
            if category not in self.category_configs:
                self.category_configs[category] = {}
            
            # 기존 설정과 병합
            current = asdict(self.category_configs[category].get("textrank", self.textrank_config))
            current.update(config)
            self.category_configs[category]["textrank"] = TextRankConfig(**current)
            logger.info(f"카테고리 {category} TextRank 설정 업데이트: {config}")
        else:
            # 전역 설정 업데이트
            current = asdict(self.textrank_config)
            current.update(config)
            self.textrank_config = TextRankConfig(**current)
            logger.info(f"전역 TextRank 설정 업데이트: {config}")
    
    def get_ai_config(self, category: str = None) -> AIConfig:
        """AI 설정 조회"""
        if category and category in self.category_configs:
            return self.category_configs[category].get("ai", self.ai_config)
        return self.ai_config
    
    def update_ai_config(self, config: Dict[str, Any], category: str = None):
        """AI 설정 업데이트"""
        if category:
            if category not in self.category_configs:
                self.category_configs[category] = {}
            
            current = asdict(self.category_configs[category].get("ai", self.ai_config))
            current.update(config)
            self.category_configs[category]["ai"] = AIConfig(**current)
            logger.info(f"카테고리 {category} AI 설정 업데이트: {config}")
        else:
            current = asdict(self.ai_config)
            current.update(config)
            self.ai_config = AIConfig(**current)
            logger.info(f"전역 AI 설정 업데이트: {config}")
    
    def get_limits(self) -> SummaryLimits:
        """요약 제한 설정 조회"""
        return self.limits
    
    def update_limits(self, config: Dict[str, Any]):
        """요약 제한 설정 업데이트"""
        current = asdict(self.limits)
        current.update(config)
        self.limits = SummaryLimits(**current)
        logger.info(f"요약 제한 설정 업데이트: {config}")
    
    def get_quality_thresholds(self) -> QualityThresholds:
        """품질 임계값 조회"""
        return self.quality_thresholds
    
    def update_quality_thresholds(self, config: Dict[str, Any]):
        """품질 임계값 업데이트"""
        current = asdict(self.quality_thresholds)
        current.update(config)
        self.quality_thresholds = QualityThresholds(**current)
        logger.info(f"품질 임계값 업데이트: {config}")
    
    def validate_input(self, text: str) -> tuple[bool, str]:
        """입력 텍스트 검증"""
        if not text or not text.strip():
            return False, "텍스트가 비어있습니다"
        
        text_length = len(text.strip())
        
        if text_length < self.limits.min_input_length:
            return False, f"텍스트가 너무 짧습니다 (최소 {self.limits.min_input_length}자)"
        
        if text_length > self.limits.max_input_length:
            return False, f"텍스트가 너무 깁니다 (최대 {self.limits.max_input_length}자)"
        
        return True, "입력 검증 통과"
    
    def validate_output(self, summary: str, original_text: str) -> tuple[bool, str]:
        """출력 요약 검증"""
        if not summary or not summary.strip():
            return False, "요약이 비어있습니다"
        
        summary_length = len(summary.strip())
        original_length = len(original_text.strip())
        
        if summary_length < self.limits.min_output_length:
            return False, f"요약이 너무 짧습니다 (최소 {self.limits.min_output_length}자)"
        
        if summary_length > self.limits.max_output_length:
            return False, f"요약이 너무 깁니다 (최대 {self.limits.max_output_length}자)"
        
        # 압축률 검증
        compression_ratio = summary_length / original_length
        if compression_ratio < self.quality_thresholds.min_compression_ratio:
            return False, f"압축률이 너무 낮습니다 ({compression_ratio:.2%})"
        
        if compression_ratio > self.quality_thresholds.max_compression_ratio:
            return False, f"압축률이 너무 높습니다 ({compression_ratio:.2%})"
        
        return True, "출력 검증 통과"
    
    def get_all_configs(self) -> Dict[str, Any]:
        """모든 설정 조회"""
        return {
            "mode": SUMMARY_MODE,
            "textrank": asdict(self.textrank_config),
            "ai": asdict(self.ai_config),
            "limits": asdict(self.limits),
            "quality_thresholds": asdict(self.quality_thresholds),
            "category_configs": {
                category: {
                    "textrank": asdict(configs.get("textrank", self.textrank_config)),
                    "ai": asdict(configs.get("ai", self.ai_config))
                }
                for category, configs in self.category_configs.items()
            }
        }
    
    def reset_to_defaults(self):
        """기본 설정으로 리셋"""
        logger.info("요약 설정을 기본값으로 리셋합니다")
        self.textrank_config = TextRankConfig()
        self.ai_config = AIConfig()
        self.limits = SummaryLimits()
        self.quality_thresholds = QualityThresholds()
        self.category_configs.clear()
        self.experimental_configs.clear()
    
    def enable_experiment(self, experiment_name: str, config: Dict[str, Any]):
        """실험 설정 활성화"""
        self.experimental_configs[experiment_name] = config
        logger.info(f"실험 '{experiment_name}' 활성화: {config}")
    
    def disable_experiment(self, experiment_name: str):
        """실험 설정 비활성화"""
        if experiment_name in self.experimental_configs:
            del self.experimental_configs[experiment_name]
            logger.info(f"실험 '{experiment_name}' 비활성화")
    
    # 테스트 호환성을 위한 별칭 메서드들
    def validate_input_text(self, text: str) -> tuple[bool, str]:
        """입력 텍스트 검증 (별칭)"""
        return self.validate_input(text)
    
    def validate_output_summary(self, summary: str, original_text: str = "") -> tuple[bool, str]:
        """출력 요약 검증 (별칭)"""
        if not original_text:
            # original_text가 없으면 기본 검증만 수행
            if not summary or not summary.strip():
                return False, "요약이 비어있습니다"
            
            summary_length = len(summary.strip())
            if summary_length < self.limits.min_output_length:
                return False, f"요약이 너무 짧습니다 (최소 {self.limits.min_output_length}자)"
            
            if summary_length > self.limits.max_output_length:
                return False, f"요약이 너무 깁니다 (최대 {self.limits.max_output_length}자)"
            
            return True, "출력 검증 통과"
        else:
            return self.validate_output(summary, original_text)


# 싱글톤 인스턴스
config_service = SummaryConfigService()
