# 기본 로깅 설정

import logging

# asctime : 현재시간 / levelname : 로그 레벨(INFO, WARNING, ERROR 등) / message : 로그 메시지
logging.basicConfig(
    level=logging.INFO,
    format="[%(asctime)s] %(levelname)s: %(message)s",
    force=True  # 기존 설정을 강제로 덮어씀
)

# 루트 로거의 레벨도 INFO로 설정
root_logger = logging.getLogger()
root_logger.setLevel(logging.INFO)

log = logging.getLogger("sedaily_rss")
log.setLevel(logging.INFO)
