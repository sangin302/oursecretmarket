//package com.a306.osm.global.utils;
//
//import java.util.Arrays;
//import java.util.List;
//
///**
// * 이미지 URL String ↔ List 변환 유틸리티 클래스
// */
//public class ImageUtils {
//
//    private static final String DELIMITER = ",";
//
//    /**
//     * 쉼표로 구분된 이미지 URL 문자열을 List로 변환합니다.
//     *
//     * @param images 쉼표로 구분된 이미지 URL 문자열
//     * @return 이미지 URL 목록
//     */
//    public static List<String> stringToImageList(final String images) {
//        if (images == null || images.trim().isEmpty()) {
//            return List.of();
//        }
//        return Arrays.stream(images.split(DELIMITER))
//                .map(String::trim)
//                .filter(url -> !url.isEmpty())
//                .toList();
//    }
//
//    /**
//     * 이미지 URL 목록을 쉼표로 구분된 문자열로 변환합니다.
//     *
//     * @param images 이미지 URL 목록
//     * @return 쉼표로 구분된 이미지 URL 문자열
//     */
//    public static String imageListToString(final List<String> images) {
//        if (images == null || images.isEmpty()) {
//            return "";
//        }
//        return String.join(DELIMITER, images);
//    }
//}