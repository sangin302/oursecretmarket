# 📋 테스트 가이드

## 🎯 테스트 목적
- **기존 로직이 로컬에서도 잘 돌아가는가?** 를 확인
- 코드 수정 후에도 핵심 기능들이 정상 작동하는지 보장

## 📊 현재 테스트 현황 (7개)

### ✅ **MonitoringService 테스트 (4개)**
| 테스트 | 목적 | 상태 |
|--------|------|------|
| `test_record_summary_metrics` | 메트릭 기록 기능 | ✅ 통과 |
| `test_get_realtime_stats` | 실시간 카운터 확인 | ✅ 통과 |
| `test_reset_counters` | 카운터 리셋 기능 | ✅ 통과 |
| `test_cleanup_old_metrics` | 오래된 데이터 정리 | ✅ 통과 |

### ✅ **SummaryConfigService 테스트 (3개)**
| 테스트 | 목적 | 상태 |
|--------|------|------|
| `test_get_default_config` | 기본 설정 조회 | ✅ 통과 |
| `test_update_config` | 설정 업데이트 | ✅ 통과 |
| `test_reset_to_defaults` | 기본값 복원 | ✅ 통과 |

## 🔧 각 기능별 상세 설명

### 1. 📊 **메트릭 기록** - 뉴스 처리 데이터 수집

**목적**: 뉴스 요약 처리할 때마다 성능 데이터를 기록해서 나중에 분석

**테스트 코드 확인 방법**:
```python
def test_record_summary_metrics(self, monitoring_service, sample_metrics):
    # 3개의 메트릭 데이터를 시스템에 기록
    for metric in sample_metrics:
        monitoring_service.record_summary(metric)
    
    # 확인: 3개 다 저장되었나?
    assert len(monitoring_service.metrics) == 3
    assert monitoring_service.counters["total_requests"] == 3
    assert monitoring_service.counters["textrank_requests"] == 2
    assert monitoring_service.counters["ai_requests"] == 1
```

**실제 데이터 예시**:
```python
metric = SummaryMetrics(
    method="textrank",           # 어떤 방식으로 요약?
    status="success",            # 성공/실패?
    duration=2.5,               # 몇 초 걸렸나?
    input_length=1000,          # 원문 글자 수
    output_length=150,          # 요약문 글자 수
    category="SECURITIES"       # 뉴스 카테고리
)
```

### 2. 🔢 **카운터 관리** - 실시간 집계

**목적**: 실시간으로 처리 건수를 세어서 대시보드에서 확인

**테스트 코드 확인 방법**:
```python
def test_reset_counters(self, monitoring_service, sample_metrics):
    # 3건 처리 후 카운터 확인
    assert monitoring_service.counters["total_requests"] == 3
    
    # 카운터 리셋
    monitoring_service.reset_counters()
    
    # 확인: 카운터는 0이지만 메트릭 데이터는 그대로 유지
    assert monitoring_service.counters["total_requests"] == 0
    assert len(monitoring_service.metrics) == 3  # 데이터는 유지
```

**카운터 종류**:
```python
counters = {
    "total_requests": 100,        # 총 요청 수
    "textrank_requests": 60,      # TextRank 요청 수
    "ai_requests": 40,            # AI 요청 수
    "textrank_success": 55,       # TextRank 성공 수
    "ai_success": 35,             # AI 성공 수
    "textrank_failure": 5         # TextRank 실패 수
}
```

### 3. ⚙️ **설정 관리** - 시스템 동작 제어

**목적**: 운영 중에 AI 온도, 토큰 수 등 설정을 변경할 수 있게

**테스트 코드 확인 방법**:
```python
def test_update_config(self, config_service):
    # 설정 변경 요청
    new_config = {
        "ai": {"temperature": 0.5, "max_tokens": 800},
        "textrank": {"max_sentences": 4}
    }
    
    # 설정 적용
    updated_config = config_service.update_config(new_config)
    
    # 확인: 변경이 제대로 적용되었나?
    assert updated_config.ai["temperature"] == 0.5
    assert updated_config.ai["max_tokens"] == 800
    assert updated_config.textrank["max_sentences"] == 4
```

**설정 구조**:
```python
config = {
    "mode": "ai_preferred",       # AI 우선 모드 (고정)
    "ai": {
        "temperature": 0.3,       # AI 창의성 (0.0~1.0)
        "max_tokens": 1000,       # 최대 토큰 수
        "model": "gpt-5-mini"     # 모델명
    },
    "textrank": {
        "max_sentences": 3,       # 최대 문장 수
        "max_features": 1000,     # 특성 수
        "min_sentence_length": 15 # 최소 문장 길이
    }
}
```

### 4. 🧹 **데이터 정리** - 오래된 메트릭 삭제

**목적**: 시간이 지나면 오래된 성능 데이터를 자동 삭제해서 메모리 절약

**테스트 코드 확인 방법**:
```python
def test_cleanup_old_metrics(self, monitoring_service):
    # 8일 전 데이터와 1시간 전 데이터 추가
    old_metric.timestamp = now - timedelta(days=8)    # 오래된 것
    recent_metric.timestamp = now - timedelta(hours=1) # 최근 것
    
    # 7일 이상 된 데이터 정리
    cleaned_count = monitoring_service.cleanup_old_metrics(days=7)
    
    # 확인: 1개 삭제되고 1개 남았나?
    assert cleaned_count == 1
    assert len(monitoring_service.metrics) == 1
```

## 🧪 **테스트 실행 방법**

### **전체 테스트**
```bash
python -m pytest tests/test_news_crawler/test_monitoring.py -v
```

### **개별 테스트**
```bash
# 메트릭 기록 테스트
python -m pytest "tests/test_news_crawler/test_monitoring.py::TestMonitoringService::test_record_summary_metrics" -v

# 설정 관리 테스트
python -m pytest "tests/test_news_crawler/test_monitoring.py::TestSummaryConfigService::test_update_config" -v
```

### **테스트 목록 확인**
```bash
python -m pytest tests/test_news_crawler/test_monitoring.py --collect-only
```

## 🎯 **테스트 결과 해석**

### **✅ 성공 시**
```
tests/test_news_crawler/test_monitoring.py::TestMonitoringService::test_record_summary_metrics PASSED [14%]
```
→ 메트릭 기록 기능이 정상 작동

### **❌ 실패 시**
```
tests/test_news_crawler/test_monitoring.py::TestMonitoringService::test_record_summary_metrics FAILED [14%]
AssertionError: assert 2 == 3
```
→ 메트릭이 예상과 다르게 기록됨, 코드 확인 필요

## 💡 **테스트의 가치**

1. **🛡️ 안전한 코드 수정**: 기능을 바꿔도 기존 동작이 보장됨
2. **🐛 버그 조기 발견**: 문제를 배포 전에 미리 발견
3. **📖 문서 역할**: 테스트 코드가 실제 사용법을 보여줌
4. **🚀 자신감**: 모든 테스트 통과 시 안전하게 배포 가능