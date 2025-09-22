// src/pages/news/NewsPage.tsx
import * as React from 'react';
import { DndProvider } from 'react-dnd';
import { HTML5Backend } from 'react-dnd-html5-backend';
import { TouchBackend } from 'react-dnd-touch-backend';
import { DraggableNewsList } from '../../features/news/components/DraggableNewsList';
import { DroppableNewsCard } from '../../features/news/components/DroppableNewsCard';
import type { NewsArticle, NewsFilter } from '../../features/news/types/News';
import { NewsFilters } from '../../features/news/components/NewsFilters';
import { NewsGrid } from '../../features/news/components/NewsGrid';
import ImageWithFallback from '../../features/news/components/ImageWithFallback';
import { X } from 'lucide-react';
import { useNewsStore } from '../../features/news/stores/useNewsStore';
// import { getRandomNews, getCategoryNews } from '../../features/news/services/news.service'; // 테스트 중에는 주석 처리
// import type {
//   RandomNewsResponse,
//   CategoryNewsResponse,
// } from '../../features/news/services/news.service'; // 테스트 중에는 주석 처리

export function NewsPage() {
  const [filter, setFilter] = React.useState<NewsFilter>({
    category: 'all',
  });
  const { favoriteIds, addFavorite, removeFavorite } = useNewsStore();

  // API 데이터 상태
  const [carouselNews, setCarouselNews] = React.useState<NewsArticle[]>([]);
  const [gridNews, setGridNews] = React.useState<NewsArticle[]>([]);
  const [, setPagination] = React.useState({
    currentPage: 0,
    totalPages: 0,
    totalItems: 0,
    itemsPerPage: 6,
  });
  const [, setIsLoading] = React.useState(true);

  // 테스트용 더미 데이터 로드
  const loadCarouselNews = React.useCallback(() => {
    // 캐러셀용 더미 데이터 (6개로 증가)
    const dummyCarouselNews: NewsArticle[] = [
      {
        id: 'carousel-1',
        title: '🔥 [속보] 코스피 연일 최고치 경신, 3300선 돌파',
        summary:
          '코스피가 연일 최고치를 경신하며 3300선을 돌파했습니다. 외국인 순매수와 기관 매수세가 지속되면서 상승세를 이어가고 있습니다.',
        category: 'SECURITIES',
        newsDate: '2024-12-29T15:30:00Z',
        newsUrl: 'https://example.com/carousel-1',
        imageURL:
          'https://images.unsplash.com/photo-1611974789855-9c2a0a7236a3?w=800&h=400&fit=crop',
        createdAt: '2024-12-29T15:30:00Z',
        source: '연합뉴스',
        viewCount: 12543,
        likeCount: 234,
        isBreaking: true,
      },
      {
        id: 'carousel-2',
        title: '💰 비트코인 10만 달러 돌파 임박, 암호화폐 시장 들썩',
        summary:
          '비트코인이 9만 8천 달러를 넘어서며 10만 달러 돌파를 앞두고 있습니다. 기관 투자자들의 관심이 집중되고 있습니다.',
        category: 'SECURITIES',
        newsDate: '2024-12-29T14:45:00Z',
        newsUrl: 'https://example.com/carousel-2',
        imageURL:
          'https://images.unsplash.com/photo-1621761191319-c6fb62004040?w=800&h=400&fit=crop',
        createdAt: '2024-12-29T14:45:00Z',
        source: '코인데스크',
        viewCount: 8765,
        likeCount: 189,
        isCrucial: true,
      },
      {
        id: 'carousel-3',
        title: '🌏 2025년 경제전망 "성장률 2.8% 예상"',
        summary:
          '내년 한국 경제 성장률이 2.8%에 달할 것이라는 전망이 나왔습니다. 수출 회복과 내수 증가가 주요 동력이 될 것으로 예상됩니다.',
        category: 'ECONOMIES',
        newsDate: '2024-12-29T13:20:00Z',
        newsUrl: 'https://example.com/carousel-3',
        imageURL: 'https://images.unsplash.com/photo-1556155092-490a1ba16284?w=800&h=400&fit=crop',
        createdAt: '2024-12-29T13:20:00Z',
        source: '한국경제',
        viewCount: 6432,
        likeCount: 145,
        isLive: true,
      },
      {
        id: 'carousel-4',
        title: '🏦 한국은행 기준금리 인하 검토, 경기 부양 효과 기대',
        summary:
          '한국은행이 기준금리 인하를 검토하고 있다고 발표했습니다. 침체된 경기 부양을 위한 통화정책 완화가 예상됩니다.',
        category: 'ECONOMIES',
        newsDate: '2024-12-29T12:10:00Z',
        newsUrl: 'https://example.com/carousel-4',
        imageURL: 'https://images.unsplash.com/photo-1559526324-4b87b5e36e44?w=800&h=400&fit=crop',
        createdAt: '2024-12-29T12:10:00Z',
        source: '조선일보',
        viewCount: 4521,
        likeCount: 98,
        isBreaking: true,
      },
      {
        id: 'carousel-5',
        title: '🚗 현대차 전기차 신모델 출시, 1회 충전 700km 주행',
        summary:
          '현대자동차가 1회 충전으로 700km 주행이 가능한 새로운 전기차 모델을 출시한다고 발표했습니다. 배터리 기술의 혁신이 돋보입니다.',
        category: 'SECURITIES',
        newsDate: '2024-12-29T11:25:00Z',
        newsUrl: 'https://example.com/carousel-5',
        imageURL:
          'https://images.unsplash.com/photo-1593941707882-a5bac6861d75?w=800&h=400&fit=crop',
        createdAt: '2024-12-29T11:25:00Z',
        source: '머니투데이',
        viewCount: 7834,
        likeCount: 156,
        isCrucial: true,
      },
      {
        id: 'carousel-6',
        title: '🏘️ 서울 재건축 아파트 분양가 급등, 9억원 돌파',
        summary:
          '서울 강남권 재건축 아파트의 분양가가 9억원을 돌파했습니다. 건설비 상승과 높은 토지비가 주요 원인으로 분석됩니다.',
        category: 'REAL_ESTATES',
        newsDate: '2024-12-29T10:40:00Z',
        newsUrl: 'https://example.com/carousel-6',
        imageURL:
          'https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=800&h=400&fit=crop',
        createdAt: '2024-12-29T10:40:00Z',
        source: '부동산뉴스',
        viewCount: 6123,
        likeCount: 87,
        isLive: true,
      },
    ];
    setCarouselNews(dummyCarouselNews);
  }, []);

  // 그리드용 더미 데이터 로드
  const loadGridNews = React.useCallback((category: string) => {
    setIsLoading(true);

    // 그리드용 더미 데이터 (6개)
    const dummyGridNews: NewsArticle[] = [
      {
        id: 'grid-1',
        title: '테슬라 주가 급등, 일론 머스크 "완전자율주행 출시 임박"',
        summary:
          '테슬라 주가가 급등하고 있습니다. 일론 머스크 CEO가 완전자율주행 기술의 상용화가 임박했다고 발표했습니다.',
        category: 'SECURITIES',
        newsDate: '2024-12-29T12:15:00Z',
        newsUrl: 'https://example.com/grid-1',
        imageURL: 'https://images.unsplash.com/photo-1560958089-b8a1929cea89?w=600&h=300&fit=crop',
        createdAt: '2024-12-29T12:15:00Z',
        source: 'TechCrunch',
        viewCount: 5432,
        likeCount: 98,
      },
      {
        id: 'grid-2',
        title: '삼성전자 신형 갤럭시 출시, 글로벌 스마트폰 시장 기대',
        summary:
          '삼성전자가 신형 갤럭시 시리즈를 출시한다고 발표했습니다. AI 기능이 대폭 강화된 것이 특징입니다.',
        category: 'SECURITIES',
        newsDate: '2024-12-29T11:30:00Z',
        newsUrl: 'https://example.com/grid-2',
        imageURL:
          'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=600&h=300&fit=crop',
        createdAt: '2024-12-29T11:30:00Z',
        source: '전자신문',
        viewCount: 4321,
        likeCount: 87,
      },
      {
        id: 'grid-3',
        title: 'K-뷰티 해외 진출 확대, 연매출 100억 달러 돌파',
        summary: 'K-뷰티 브랜드들의 해외 진출이 가속화되면서 연매출이 100억 달러를 돌파했습니다.',
        category: 'ECONOMIES',
        newsDate: '2024-12-29T10:45:00Z',
        newsUrl: 'https://example.com/grid-3',
        imageURL:
          'https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=600&h=300&fit=crop',
        createdAt: '2024-12-29T10:45:00Z',
        source: '매일경제',
        viewCount: 3210,
        likeCount: 76,
      },
      {
        id: 'grid-4',
        title: '서울 아파트 매매가격 3개월 연속 하락세',
        summary:
          '서울 아파트 매매가격이 3개월 연속 하락세를 기록했습니다. 고금리와 공급 증가가 주요 원인으로 분석됩니다.',
        category: 'REAL_ESTATES',
        newsDate: '2024-12-29T09:20:00Z',
        newsUrl: 'https://example.com/grid-4',
        imageURL:
          'https://images.unsplash.com/photo-1564013799919-ab600027ffc6?w=600&h=300&fit=crop',
        createdAt: '2024-12-29T09:20:00Z',
        source: '부동산114',
        viewCount: 2987,
        likeCount: 65,
      },
      {
        id: 'grid-5',
        title: '미국 Fed 금리 동결, 국내 증시에 호재로 작용',
        summary:
          '미국 연방준비제도가 기준금리를 동결하기로 결정했습니다. 국내 증시에는 호재로 작용할 것으로 예상됩니다.',
        category: 'ECONOMIES',
        newsDate: '2024-12-29T08:30:00Z',
        newsUrl: 'https://example.com/grid-5',
        imageURL:
          'https://images.unsplash.com/photo-1521897258701-21e2a01f5e8b?w=600&h=300&fit=crop',
        createdAt: '2024-12-29T08:30:00Z',
        source: 'WSJ',
        viewCount: 2654,
        likeCount: 54,
      },
      {
        id: 'grid-6',
        title: '전세 시장 급변, 반전세·월세 전환 늘어나',
        summary:
          '전세 시장에 급변이 일어나고 있습니다. 반전세나 월세로의 전환이 크게 늘어나며 임대차 시장 구조가 변화하고 있습니다.',
        category: 'REAL_ESTATES',
        newsDate: '2024-12-29T07:45:00Z',
        newsUrl: 'https://example.com/grid-6',
        imageURL: 'https://images.unsplash.com/photo-1560518883-ce09059eeffa?w=600&h=300&fit=crop',
        createdAt: '2024-12-29T07:45:00Z',
        source: '부동산114',
        viewCount: 1987,
        likeCount: 43,
      },
    ];

    // 카테고리 필터링
    let filteredNews = dummyGridNews;
    if (category !== 'all') {
      filteredNews = dummyGridNews.filter((article) => article.category === category);
    }

    setGridNews(filteredNews);
    setPagination({
      currentPage: 0,
      totalPages: Math.ceil(filteredNews.length / 6),
      totalItems: filteredNews.length,
      itemsPerPage: 6,
    });
    setIsLoading(false);
  }, []);

  // 초기 데이터 로드
  React.useEffect(() => {
    loadCarouselNews();
    loadGridNews(filter.category);
  }, [loadCarouselNews, loadGridNews, filter.category]);

  // 필터 변경 시 그리드 데이터 다시 로드
  React.useEffect(() => {
    loadGridNews(filter.category);
  }, [filter.category, loadGridNews]);

  // 기존 Mock 데이터를 임시로 유지 (하위 호환성을 위해)
  const mockArticles = React.useMemo(
    () => [
      {
        id: '1',
        title: '코스닥, 2024년 들어 +201.91% 급등... 투자자들 관심 집중',
        summary:
          '코스닥 지수가 올해 들어 200% 이상 상승하며 투자자들의 높은 관심을 받고 있습니다. 기술주를 중심으로 한 강세가 지속되고 있으며, 전문가들은 신중한 접근을 권고하고 있습니다.',
        content: '코스닥 지수가 2024년 들어 201.91% 급등하며...',
        imageUrl: 'https://images.unsplash.com/photo-1567619863607-cb9e8f595a95',
        images: [
          'https://images.unsplash.com/photo-1567619863607-cb9e8f595a95',
          'https://images.unsplash.com/photo-1559526314-593bc073d938',
        ],
        source: '머니투데이',
        author: '김기자',
        publishedAt: '2024-12-29T14:30:00Z',
        category: 'SECURITIES',
        tags: ['코스닥', '주식', '투자'],
        isBreaking: true,
        viewCount: 15420,
        likeCount: 342,
        isCrucial: true,
      },
      {
        id: '2',
        title: '한 달간 OECD 34위→21위로 뛰어 역대 최고 성과',
        summary:
          'OECD 경제전망 지수에서 한국이 34위에서 21위로 13계단 상승하며 역대 최고 성과를 기록했습니다. 수출 증가와 내수 회복이 주요 요인으로 분석됩니다.',
        content: 'OECD 경제전망 지수에서 한국이...',
        imageUrl: 'https://images.unsplash.com/photo-1651341050677-24dba59ce0fd',
        source: '연합뉴스',
        author: '이기자',
        publishedAt: '2024-12-29T13:15:00Z',
        category: 'ECONOMIES',
        tags: ['OECD', '경제지표', '성장'],
        isLive: true,
        viewCount: 8924,
        likeCount: 156,
      },
      {
        id: '3',
        title: '[키워드] 선비 정신의 투자법... 이것 하나만',
        summary:
          '전통적인 선비 정신을 현대 투자에 접목한 새로운 투자 철학이 주목받고 있습니다. 장기적 관점과 원칙 중심의 투자 방식이 핵심입니다.',
        content: '선비 정신을 바탕으로 한 투자법...',
        imageUrl: 'https://images.unsplash.com/photo-1642522029691-029b5a432954',
        source: '한국경제',
        author: '박기자',
        publishedAt: '2024-12-29T12:45:00Z',
        category: 'ECONOMIES',
        tags: ['투자철학', '장기투자'],
        viewCount: 5621,
        likeCount: 89,
      },
      {
        id: '4',
        title: '코스피 14.47원(0.45%) 오른 3219.59 마감',
        summary:
          '코스피가 전일 대비 14.47원(0.45%) 상승한 3219.59로 거래를 마감했습니다. 외국인 매수세가 지수 상승을 이끌었습니다.',
        content: '코스피 지수가 상승 마감...',
        imageUrl: 'https://images.unsplash.com/photo-1590286162167-70fb467846ae',
        source: 'KBS',
        author: '최기자',
        publishedAt: '2024-12-29T11:30:00Z',
        category: 'SECURITIES',
        tags: ['코스피', '주식시장'],
        viewCount: 12453,
        likeCount: 198,
      },
      {
        id: '5',
        title: '[자문위] 뒤가 위기 직면 현재, 금융위·충남 엑스펜다',
        summary:
          '금융위원회와 충청남도가 엑스펜다 사태 해결을 위한 공동 대응에 나섰습니다. 투자자 보호 방안 마련이 시급한 상황입니다.',
        content: '금융위원회와 충청남도의 공동 대응...',
        imageUrl: 'https://images.unsplash.com/photo-1567619863607-cb9e8f595a95',
        source: '서울경제',
        author: '정기자',
        publishedAt: '2024-12-29T10:20:00Z',
        category: 'REAL_ESTATES',
        tags: ['금융위', '정책'],
        viewCount: 3421,
        likeCount: 45,
      },
      {
        id: '6',
        title: 'BYD 출고 SUV "벌벌떨어진" 4490만원...재낙 시작',
        summary:
          'BYD(비야디)의 새로운 SUV 모델이 4490만원의 파격적인 가격으로 출시되며 전기차 시장에 새로운 변화를 예고하고 있습니다.',
        content: 'BYD SUV 모델의 가격 경쟁력...',
        imageUrl: 'https://images.unsplash.com/photo-1651341050677-24dba59ce0fd',
        source: '오토타임즈',
        author: '김기자',
        publishedAt: '2024-12-29T09:15:00Z',
        category: 'ECONOMIES',
        tags: ['BYD', '전기차', '자동차'],
        viewCount: 8765,
        likeCount: 234,
      },
      {
        id: '7',
        title: '"돈 안 우기들이 올리온다"...中 무시진 감정 하향에 놓음가·\'참울\'',
        summary:
          '중국의 경제 정책 변화로 인한 시장 불안감이 확산되고 있습니다. 투자자들은 신중한 접근이 필요한 시점입니다.',
        content: '중국 경제 정책의 변화와 시장 영향...',
        imageUrl: 'https://images.unsplash.com/photo-1642522029691-029b5a432954',
        source: '아시아투데이',
        author: '홍기자',
        publishedAt: '2024-12-29T08:45:00Z',
        category: 'ECONOMIES',
        tags: ['중국', '경제정책'],
        viewCount: 6543,
        likeCount: 87,
      },
      {
        id: '8',
        title: "최고 가존 1도만 올라도...소비체감기 0.06%p '명성'",
        summary:
          '기온 상승이 소비자 체감 경기에 미치는 영향에 대한 연구 결과가 발표되었습니다. 1도 상승 시 0.06%p의 영향을 미치는 것으로 나타났습니다.',
        content: '기온과 소비 심리의 상관관계...',
        imageUrl: 'https://images.unsplash.com/photo-1590286162167-70fb467846ae',
        source: '머니위크',
        author: '이기자',
        publishedAt: '2024-12-29T08:00:00Z',
        category: 'ECONOMIES',
        tags: ['소비심리', '경제지표'],
        viewCount: 2341,
        likeCount: 32,
      },
    ],
    [],
  );

  // 전체 기사 맵 (ID → 기사) : 드롭존은 필터와 무관하게 보이도록 전체에서 찾습니다.
  const allArticles = React.useMemo(() => {
    return [...carouselNews, ...gridNews, ...mockArticles];
  }, [carouselNews, gridNews, mockArticles]);

  const allById = React.useMemo(
    () => new Map<string, NewsArticle>(allArticles.map((a: any) => [a.id, a])),
    [allArticles],
  );

  // 화면 리스트(필터/검색 반영) - 이제 그리드 뉴스를 사용
  const filteredArticles = React.useMemo(() => {
    return [...gridNews];
  }, [gridNews]);

  // 저장된 ID들 → 기사 객체들
  const favoriteArticles = favoriteIds
    .map((id: string) => allById.get(id))
    .filter(Boolean) as NewsArticle[];

  // 클릭
  const handleArticleClick = (article: NewsArticle) => {
    console.log('기사 클릭:', article.title);
  };

  // 드롭 핸들러: 즐겨찾기 추가
  const handleFavoriteArticleDrop = (article: NewsArticle | null) => {
    if (article) {
      addFavorite(article.id);
    }
  };

  // 즐겨찾기 제거 핸들러
  const handleRemoveFavorite = (articleId: string) => {
    removeFavorite(articleId);
  };

  // 모바일/데스크톱 백엔드
  const isTouchDevice = typeof window !== 'undefined' && 'ontouchstart' in window;
  const backend = isTouchDevice ? TouchBackend : HTML5Backend;
  const backendOptions = isTouchDevice
    ? { enableTouchEvents: true, enableMouseEvents: true, delayTouchStart: 120 }
    : undefined;

  return (
    <DndProvider backend={backend as any} options={backendOptions as any}>
      <div className="bg-gray-50 pt-[var(--navbar-h,64px)]">
        {/* 본문 */}
        <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
          <div className="grid grid-cols-1 gap-6 lg:grid-cols-9">
            {/* 중앙: 필터 + 그리드 - 넓어진 공간 사용 */}
            <div className="lg:col-span-6">
              <NewsFilters filter={filter} onFilterChange={setFilter} />
              <NewsGrid articles={filteredArticles} onArticleClick={handleArticleClick} />
            </div>

            {/* 우측: 드롭존 + 사이드바 - 넓어진 공간 사용 */}
            <div className="lg:col-span-3">
              <div className="space-y-6 lg:sticky lg:top-20">
                <div className="bg-brand-main-50 mt-4 rounded-lg border border-brand-main-400 p-4">
                  <div className="flex items-center gap-2 text-brand-main-700">
                    <span className="text-lg">💡</span>
                    <div>
                      <p className="text-brand-main-600 text-sm font-medium">드래그 앤 드롭 기능</p>
                      <p className="text-xs">
                        캐러셀과 목록의 기사를 드래그해서 위 카드에 저장하세요!
                      </p>
                    </div>
                  </div>
                </div>
                <div className="space-y-4">
                  {/* 즐겨찾기 드롭존 */}
                  <DroppableNewsCard
                    title={`⭐ 즐겨찾기 (${favoriteArticles.length}/5)`}
                    description={
                      favoriteArticles.length >= 5
                        ? '최대 5개까지만 저장 가능합니다'
                        : '중요한 기사를 드래그해서 저장하세요'
                    }
                    onArticleDrop={handleFavoriteArticleDrop}
                    droppedArticle={null}
                    isMaxReached={favoriteArticles.length >= 5}
                  />

                  {/* 저장된 즐겨찾기 목록 - 고정 높이와 스크롤 */}
                  {favoriteArticles.length > 0 && (
                    <div className="space-y-2">
                      <h3 className="text-sm font-semibold text-gray-900">저장된 즐겨찾기</h3>
                      <div className="max-h-64 space-y-2 overflow-y-auto">
                        {favoriteArticles.map((article, index) => (
                          <div
                            key={article.id}
                            className="group relative rounded-lg border border-gray-200 bg-white p-2 shadow-sm transition-all hover:shadow-md"
                          >
                            <div className="flex items-start gap-2">
                              <div className="text-brand-main-600 flex h-5 w-5 items-center justify-center rounded-full bg-brand-main-400 text-xs font-medium">
                                {index + 1}
                              </div>

                              {/* 썸네일 이미지 - 축소 */}
                              <div className="h-10 w-14 flex-shrink-0 overflow-hidden rounded">
                                <ImageWithFallback
                                  src={article.imageURL || article.imageUrl || ''}
                                  alt={article.title}
                                  className="h-full w-full object-cover"
                                  fallback={
                                    <div className="flex h-full w-full items-center justify-center bg-gray-100 text-xs text-gray-400">
                                      📰
                                    </div>
                                  }
                                  showSkeleton={false}
                                />
                              </div>

                              <div className="min-w-0 flex-1">
                                <h4 className="line-clamp-2 text-xs font-medium text-gray-900">
                                  {article.title}
                                </h4>
                                <p className="mt-1 text-xs text-gray-500">
                                  {article.source || '뉴스'}
                                </p>
                              </div>
                              <button
                                onClick={() => handleRemoveFavorite(article.id)}
                                aria-label="즐겨찾기 제거"
                                title="제거"
                                className="pointer-events-none inline-flex h-6 w-6 items-center justify-center rounded-full border border-red-200 bg-white/90 text-red-600 opacity-0 shadow-sm backdrop-blur transition-all duration-200 ease-out hover:bg-red-50 hover:text-red-700 hover:shadow focus:outline-none focus-visible:ring-2 focus-visible:ring-red-400 focus-visible:ring-offset-2 group-hover:pointer-events-auto group-hover:opacity-100"
                              >
                                <X className="h-3.5 w-3.5" strokeWidth={2.5} />
                                <span className="sr-only">즐겨찾기 제거</span>
                              </button>
                            </div>
                          </div>
                        ))}
                      </div>
                    </div>
                  )}
                </div>
              </div>
            </div>
          </div>
          {/* 주요 뉴스 섹션 - 상단으로 이동 */}
          <div className="mb-8">
            <DraggableNewsList
              articles={carouselNews}
              title="주요 뉴스 (드래그 가능)"
              favoriteIds={favoriteIds}
            />
          </div>
        </div>
      </div>
    </DndProvider>
  );
}

export default NewsPage;
