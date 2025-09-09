# 기본 로깅 설정

import logging

# asctime : 현재시간 / levelname : 로그 레벨(INFO, WARNING, ERROR 등) / message : 로그 메시지
logging.basicConfig(level=logging.INFO, format="[%(asctime)s] %(levelname)s: %(message)s")
log = logging.getLogger("sedaily_rss")
