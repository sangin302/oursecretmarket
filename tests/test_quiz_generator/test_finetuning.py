"""
파인튜닝 시스템 로컬 테스트
실제 OpenAI API를 사용하지 않고 기본 기능을 테스트
"""
import os
import sys
import json
from pathlib import Path
from datetime import datetime

# 프로젝트 루트를 Python 경로에 추가
project_root = Path(__file__).parent.parent.parent
sys.path.insert(0, str(project_root))

# 환경 변수 로드
from dotenv import load_dotenv
load_dotenv()

def test_finetuning_manager():
    """파인튜닝 매니저 기본 기능 테스트"""
    print("🧪 파인튜닝 매니저 테스트 시작")
    
    try:
        from app.modules.quiz_generator.finetuning_manager import FineTuningManager
        
        # 파인튜닝 매니저 초기화
        ft_manager = FineTuningManager()
        print(f"✅ 파인튜닝 매니저 초기화 성공")
        print(f"   - 현재 모델: {ft_manager.current_model}")
        print(f"   - 데이터 디렉토리: {ft_manager.base_dir}")
        
        # 데이터베이스 연결 테스트
        print("\\n📊 데이터베이스 연결 테스트...")
        history = ft_manager.get_finetuning_history()
        print(f"✅ 파인튜닝 이력 조회 성공: {len(history)}개 작업")
        
        # 성능 비교 조회
        comparison = ft_manager.get_performance_comparison()
        print(f"✅ 성능 비교 데이터 조회 성공")
        print(f"   - 현재 모델: {comparison['current_model']}")
        print(f"   - 평가된 모델 수: {len(comparison['models'])}")
        
        return True
        
    except Exception as e:
        print(f"❌ 파인튜닝 매니저 테스트 실패: {e}")
        return False

def test_training_data_preparation():
    """학습 데이터 준비 테스트 (DPO 파일 기반)"""
    print("\\n📁 학습 데이터 준비 테스트")
    
    try:
        from app.modules.quiz_generator.finetuning_manager import FineTuningManager
        from app.modules.quiz_generator.training_data_manager import TrainingDataManager
        
        ft_manager = FineTuningManager()
        training_manager = TrainingDataManager()
        
        # 테스트용 DPO 데이터 생성
        print("테스트용 DPO 데이터 생성 중...")
        today_str = datetime.now().strftime("%Y%m%d")
        
        # 실제 DPO 파일이 있는지 확인
        dpo_file = training_manager.base_dir / "dpo_pairs" / f"dpo_pairs_{today_str}.jsonl"
        
        if not dpo_file.exists():
            print(f"⚠️ DPO 파일이 없어 테스트용 더미 데이터 생성: {dpo_file}")
            dpo_file.parent.mkdir(exist_ok=True)
            
            # 더미 DPO 데이터 생성
            dummy_dpo = []
            for i in range(5):
                dummy_dpo.append({
                    "messages": [
                        {"role": "system", "content": "교육용 퀴즈 생성 전문가입니다."},
                        {"role": "user", "content": f"테스트 뉴스 {i+1}에서 퀴즈를 만들어주세요."}
                    ],
                    "rejected": [
                        {"role": "assistant", "content": f"나쁜 퀴즈 예시 {i+1}"}
                    ]
                })
            
            with open(dpo_file, 'w', encoding='utf-8') as f:
                for item in dummy_dpo:
                    f.write(json.dumps(item, ensure_ascii=False) + '\\n')
        
        # 학습 데이터 준비 테스트
        print("OpenAI 학습 형식으로 데이터 변환 중...")
        data_info = ft_manager.prepare_training_data(str(dpo_file))
        
        print(f"✅ 학습 데이터 준비 성공:")
        print(f"   - 학습 데이터: {data_info['train_count']}개")
        print(f"   - 검증 데이터: {data_info['validation_count']}개")
        print(f"   - 학습 파일: {Path(data_info['train_file']).name}")
        print(f"   - 검증 파일: {Path(data_info['validation_file']).name}")
        
        return True
        
    except Exception as e:
        print(f"❌ 학습 데이터 준비 테스트 실패: {e}")
        return False

def test_model_performance_evaluation():
    """모델 성능 평가 테스트 (실제 API 호출 없이)"""
    print("\\n📈 모델 성능 평가 테스트")
    
    try:
        from app.modules.quiz_generator.finetuning_manager import FineTuningManager, ModelPerformance
        
        ft_manager = FineTuningManager()
        
        # 테스트 케이스 생성
        test_cases = ft_manager._generate_test_cases()
        print(f"✅ 테스트 케이스 생성 성공: {len(test_cases)}개")
        
        # 더미 성능 데이터 생성 및 저장
        dummy_performance = ModelPerformance(
            model_name="test-model-v1",
            version=1,
            quiz_generation_success_rate=85.5,
            quiz_quality_score=78.2,
            json_parsing_success_rate=92.1,
            avg_response_time=2.3,
            total_quizzes_generated=50,
            date_evaluated=datetime.now(),
            notes="테스트용 더미 데이터"
        )
        
        ft_manager._save_model_performance(dummy_performance)
        print(f"✅ 더미 성능 데이터 저장 성공")
        
        # 성능 비교 조회
        comparison = ft_manager.get_performance_comparison()
        print(f"✅ 성능 비교 조회 성공")
        for model in comparison['models']:
            print(f"   - {model['model_name']}: {model['best_success_rate']:.1f}% (평가 {model['evaluation_count']}회)")
        
        return True
        
    except Exception as e:
        print(f"❌ 모델 성능 평가 테스트 실패: {e}")
        return False

def test_integration_with_quiz_service():
    """퀴즈 서비스와의 통합 테스트"""
    print("\\n🔗 퀴즈 서비스 통합 테스트")
    
    try:
        from app.modules.quiz_generator.service import NewsQuizGeneratorService
        
        service = NewsQuizGeneratorService()
        
        # 파인튜닝 상태 조회
        print("파인튜닝 상태 조회 중...")
        status = service.get_finetuning_status()
        
        print(f"✅ 파인튜닝 상태 조회 성공")
        print(f"   - 현재 모델: {status['current_model']}")
        print(f"   - 파인튜닝 이력: {len(status['finetuning_history'])}개")
        print(f"   - 평가된 모델: {len(status['performance_comparison']['models'])}개")
        
        # DPO 쌍 개수 확인 (더미 파일로)
        today_str = datetime.now().strftime("%Y%m%d")
        dpo_file = service.training_manager.base_dir / "dpo_pairs" / f"dpo_pairs_{today_str}.jsonl"
        
        if dpo_file.exists():
            should_trigger = service._should_trigger_finetuning(str(dpo_file))
            print(f"✅ 파인튜닝 트리거 조건 확인: {'충족' if should_trigger else '미충족'}")
        else:
            print("⚠️ DPO 파일이 없어 트리거 조건 확인 건너뜀")
        
        return True
        
    except Exception as e:
        print(f"❌ 퀴즈 서비스 통합 테스트 실패: {e}")
        return False

def main():
    """메인 테스트 함수"""
    print("="*60)
    print("🤖 GPT-4o 파인튜닝 시스템 로컬 테스트")
    print("="*60)
    
    # 환경 변수 확인
    print("🔍 환경 변수 확인...")
    required_vars = ['OPENAI_API_KEY', 'DB_HOST', 'DB_USERNAME', 'DB_PASSWORD', 'DB_NAME']
    missing_vars = [var for var in required_vars if not os.getenv(var)]
    
    if missing_vars:
        print(f"❌ 누락된 환경 변수: {', '.join(missing_vars)}")
        print("   .env 파일을 확인하고 필요한 환경 변수를 설정하세요.")
        return
    
    print("✅ 환경 변수 확인 완료")
    
    # 테스트 실행
    tests = [
        ("파인튜닝 매니저 기본 기능", test_finetuning_manager),
        ("학습 데이터 준비", test_training_data_preparation),
        ("모델 성능 평가", test_model_performance_evaluation),
        ("퀴즈 서비스 통합", test_integration_with_quiz_service)
    ]
    
    results = []
    for test_name, test_func in tests:
        print(f"\\n{'='*60}")
        print(f"🧪 {test_name} 테스트")
        print(f"{'='*60}")
        
        success = test_func()
        results.append((test_name, success))
    
    # 결과 요약
    print(f"\\n{'='*60}")
    print("📊 테스트 결과 요약")
    print(f"{'='*60}")
    
    for test_name, success in results:
        status = "✅ 성공" if success else "❌ 실패"
        print(f"{status} {test_name}")
    
    total_tests = len(results)
    passed_tests = sum(1 for _, success in results if success)
    success_rate = (passed_tests / total_tests) * 100
    
    print(f"\\n🎯 전체 성공률: {passed_tests}/{total_tests} ({success_rate:.1f}%)")
    
    if success_rate == 100:
        print("\\n🎉 모든 테스트가 성공했습니다!")
        print("   파인튜닝 시스템이 정상적으로 구축되었습니다.")
    else:
        print(f"\\n⚠️ {total_tests - passed_tests}개 테스트가 실패했습니다.")
        print("   로그를 확인하고 문제를 해결하세요.")

if __name__ == "__main__":
    main()

