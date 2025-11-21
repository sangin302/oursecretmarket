package com.a306.osm.global.client.profanity.service;

import com.a306.osm.global.client.profanity.dto.ContentFilterResponse;

public interface ProfanityDetectionService {

    /**
     * 주어진 텍스트에 욕설/비속어가 포함되어 있는지 감지
     *
     * @param title   검사할 제목
     * @param content 검사할 내용
     * @return 욕설 감지 결과 (욕설 포함 여부, 이유, 카테고리 등)
     */
    ContentFilterResponse detectProfanity(String title, String content);
}