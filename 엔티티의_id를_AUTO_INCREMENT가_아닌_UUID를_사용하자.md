# 1. 보안성

- `1, 2, 3…`처럼 순차적인 숫자는 ID 유추가 가능
- 외부에서 **서비스 규모 추정**이 가능해지는 문제 발생
    - → **UUID 사용으로 예측 방지**

---

# 2. 타입 크기 비교

| 타입 | 크기 |
| --- | --- |
| UUID 문자열 | 36바이트 |
| `BIGINT` | 8바이트 |
| `BINARY(16)` | 16바이트 (UUID를 16진수로 저장 가능) |

---

# 3. UUID를 PK로 바로 쓰지 말아야 하는 이유

## 3.1. 문제점

- `UUID v4`는 랜덤값 → 데이터가 **비순차적으로 저장**
- → **INSERT 시 정렬 비용 증가 → 성능 저하**
    
    ![](https://i.imgur.com/xSR8F0y.png)
    

## 3.2. 해결 방안

- DB의 기본 키(PK)는 `AUTO_INCREMENT` 같은 **순차 값**으로 지정
- UUID는 **별도 컬럼 + 보조 인덱스**로 활용

```sql
CREATE TABLE my_entity(
  pk BIGINT AUTO_INCREMENT PRIMARY KEY, -- DB PK
  id BINARY(16) NON NULL -- Entity ID
);
 
CREATE UNIQUE INDEX idx_my_entity_id on my_entity (id);
```

---

# 4. 결론

## 4.1. 운영 시 장점

운영 중 특정 데이터를 조회할 때,

- **UUID만 사용할 경우**: 유선상으로 전달하기 번거로움
- **PK + UUID** 병행 시 → 운영팀은 PK로, 개발팀은 UUID로 소통 가능

## 4.2. 주의점: 참조 기준 일관성

- PK와 UUID를 **혼용하면 참조 기준이 모호해질 수 있음**
    - 테이블 A는 PK를 참조, 테이블 B는 UUID를 참조 → **복잡성 증가**
- → **명확한 기준 수립 필수**

---

## 4.3. 정리: 실무 적용 시 전략

- **DB PK**: 순차적 `AUTO_INCREMENT` 사용 → 성능 및 운영 편의
- **엔티티 ID**: UUID (BINARY(16)) 사용 + 유니크 인덱스
- **애플리케이션 내**:
    - DB 모델과 도메인 모델 **명확히 분리**
    - UUID는 **비즈니스 ID**로, PK는 **DB 식별자**로 역할 분담

---

# 5. 결론

- **UUID(id)**: 외부에 노출되는 식별자
    - API 요청/응답, URL 경로 등에 사용
    - 예: `GET /users/6f3e95a1-2a14-4785-bf0e-47ef2c0a9b7f`
- **PK(pk)**: 내부 로직 전용 식별자
    - DB 조인, 정렬, 참조(FK) 등에 사용
    - 예: `JOIN`, `ORDER BY`, 외래 키 연결 등

```java
// Controller
@GetMapping("/users/{id}")
public UserResponse getUser(@PathVariable UUID id) {
    return userService.getUserById(id); // UUID 기반 조회
}
```

```sql
-- 내부 DB에서는 보통 다음처럼 보조 인덱스를 통해 UUID 조회
SELECT * FROM users WHERE id = UNHEX('6f3e95a1-2a14-4785-bf0e-47ef2c0a9b7f');
```

> UUID는 외부 노출용, PK는 내부 최적화용으로 분리하여 사용
> 

---

[엔티티의 id를 AUTO_INCREMENT가 아닌 UUID를 사용하고자 할 때는](https://devs0n.tistory.com/87)
