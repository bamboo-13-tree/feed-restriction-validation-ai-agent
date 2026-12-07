# 프로젝트 진행 현황

## 16단계 — 2026-12-03 Python AI 전환 후 최종 마무리

- 상태: **완료 승인 대기**
- Codex 중단 지점부터 재개했으며, 이미 실제 PASS한 Transaction Rollback과 Lot 만료일 경계 테스트는 재실행하지 않았다.
- 기존 Spring Boot + Ollama AI 테스트 기록은 당시 결과로 보존하고, 현재 Python + Ollama 구조를 별도로 최종 검증했다.

### 현재 최종 AI 구조

- 실행 파일·Framework: `ai-agent/main.py`, Python FastAPI + Uvicorn, 포트 8000
- Action·업무 처리: `action_service.py`의 조회 전용 Action 8개
- 데이터 연동: `spring_service.py`가 Spring Boot 8088의 기존 업무 API를 호출하고 Spring Boot가 Oracle을 조회
- Ollama 연동: `ollama_service.py`가 `http://localhost:11434/api/chat`의 `gemma3:4b` 호출
- Frontend 연동: `frontend/src/api/api.js`가 FastAPI `http://localhost:8000/chat` 직접 호출
- 기존 Spring Boot AI Java 소스와 `/api/ai` Endpoint는 현재 최종 소스에 남아 있지 않다.

### Python AI 최종 회귀

- 단순 상품 질문: HTTP 200, `GET_PRODUCTS`, 사업자 1 상품 3건과 상품 코드 일치 — PASS
- 재고 질문: HTTP 200, `GET_STOCK_BALANCES`, Lot 2816 가용 재고 12967.33 포함 실제 Oracle 값 일치 — PASS
- 출고 질문: HTTP 200, `GET_SHIPMENT`, 출고 40003·주문 27408·READY 일치 — PASS
- 복합 출고 품목 질문: HTTP 200, `GET_SHIPMENT_ITEMS`, 상품 12·Lot 2816·수량 4813.341 일치 — PASS
- 범위 외 날씨 질문: HTTP 200, Action null, result null, 조회 전용 지원 범위 안내 — PASS
- 사업자 2에서 사업자 1 출고 40003 조회: Spring Boot 범위 검증을 FastAPI가 HTTP 409 안전 메시지로 전달, 데이터 미노출 — PASS
- 결과: **6/6 PASS**

### 이번 최종 회귀에서 발견·수정한 오류

- Spring Boot의 사업자 범위 오류가 Python `requests` 예외로 전파될 때 FastAPI가 HTTP 500 빈 응답을 반환하는 오류를 확인했다.
- `ai-agent/main.py`에서 안전한 백엔드 4xx 상태·메시지를 유지하고, 통신·5xx 오류는 내부 정보를 숨긴 HTTP 502로 처리하도록 최소 수정했다.
- Ollama가 상품의 `product_code`를 Lot ID처럼 잘못 표현한 사례를 확인했다.
- `ai-agent/action_service.py`의 기존 답변 규칙에 상품 코드·Lot·가용 재고 필드 혼동 금지 규칙만 추가했고, 동일 상품 질문 재검증에서 정확한 상품 코드 표를 확인했다.

### Frontend ↔ Python AI 실제 브라우저 검증

- 사업자 1 선택, AI 업무 지원 화면 진입, 재고 질문 전송, 답변 생성 중 상태, 최종 답변 표시를 실제 브라우저에서 확인했다.
- 화면에 `GET_STOCK_BALANCES`와 Lot별 Oracle 가용 재고가 정확히 표시됐다.
- 브라우저 Console error·warning: 0건
- 결과: **PASS**

### Oracle 최종 무결성·대상 상태

- C 항목 종료 시 동일 직렬화 방식으로 생성한 최종 스냅샷 SHA-256: `03F62E84F639C8753706AE5E4BA25DF0EDE988421F2A90936D7D3FA2A6F7969B`
- 기준 SHA-256과 정확히 일치한다.
- 최종 직접 SELECT 행 수: BUSINESSES 3, PRODUCTS 9, LOTS 15, ORDERS 17, ORDER_ITEMS 17, SHIPMENTS 17, SHIPMENT_ITEMS 17, STOCK_MOVEMENTS 23, V_STOCK_BALANCES 15
- Lot 2816: 사업자 1, 상품 12, `2027-11-26`, AVAILABLE, 제한 사유 NULL, 가용 재고 12967.33
- Shipment 40003 READY·confirmed_at NULL, Order 27408 READY
- StockMovement 23건, Shipment 40003 테스트 OUT 0건
- Rollback Probe 운영 소스 파일: 0건

### 최종 Build·업무 회귀

- Backend `gradlew clean build`: PASS, WAR 생성 PASS, `compileTestJava`·`test` NO-SOURCE
- Frontend `npm run build`: PASS
- Python 전체 모듈 compile/import: PASS, FastAPI 실행·health·Ollama 실제 응답 PASS
- 대표 업무 API: 사업자·상품·Lot·재고·출고·출고 사전 검증 **6/6 PASS**
- Backend 8088, Frontend 5174, Python AI 8000, Ollama 11434, Oracle 1521 정상

### 16단계 최종 판정

- A 항목 PASS, B 항목 3건 N/A 근거 유지, C 항목 2건 실제 PASS
- 필수 FAIL 0건, 필수 미검증 0건
- 상태는 사용자 최종 승인 전이므로 **완료 승인 대기**이며 `완료`로 표시하지 않는다.
- GitHub commit/push와 17단계는 진행하지 않았다.

## 16단계 — C 항목 2건 추가 승인 및 최종 완료 검증

- 상태: **완료 승인 대기**
- 실행일: 2026-12-03
- 기존 A 항목 PASS와 B 항목 3건 N/A 근거를 유지하고, 사용자가 추가 승인한 C 항목 2건을 실제 검증했다.

### 실제 Transaction Rollback

- 신규 의존성 없이 일회성 Spring Service·Controller Probe를 작성하여 실제 Oracle Transaction을 사용했다.
- `@Transactional` Service 내에서 Lot 2816의 `EXPIRY_DATE`를 `2026-12-04`로 UPDATE하고 영향 행 1건과 트랜잭션 내 가시값을 확인했다.
- UPDATE 직후 `RuntimeException` 발생, HTTP 500, 응답 근거: `updated=1|visible_date=2026-12-04`
- 트랜잭션 종료 후 Lot 만료일은 원본 `2027-11-26`으로 Rollback됐다.
- StockMovement 23건, Lot 2816 재고 12967.33, Shipment 40003 READY, Order 27408 READY가 모두 유지됐다.
- 예외 후 정상 출고 사전 검증이 HTTP 200으로 성공했다.
- 결과: **PASS**

### Lot 만료일 어제·오늘·내일

- 테스트 Lot: 2816, 사업자 1, 상품 12, 원본 만료일 `2027-11-26`
- 각 UPDATE는 PK와 직전 날짜를 WHERE 조건으로 사용하여 영향 행 1건을 확인한 후 COMMIT했다.
- 어제 `2026-12-02`: Lot API에 날짜 반영, 출고 사전 검증 HTTP 409, 만료 Lot 오류 — PASS
- 오늘 `2026-12-03`: Lot API에 날짜 반영, 출고 사전 검증 HTTP 200 — PASS
- 내일 `2026-12-04`: Lot API에 날짜 반영, 출고 사전 검증 HTTP 200 — PASS
- 테스트 종료 직후 실제 원본 `2027-11-26`으로 영향 행 1건을 확인하여 복구했다.
- 결과: **3/3 PASS**

### 임시 코드 제거·최종 회귀

- `RollbackProbeService.java`, `RollbackProbeController.java`를 완전 삭제했고 최종 소스 검색에서 0건을 확인했다.
- Backend `gradlew clean build`: PASS, WAR 생성 PASS, `test NO-SOURCE`
- Frontend `npm run build`: PASS
- Backend 8088, Frontend 5174, Oracle 1521, Ollama 11434: 모두 정상
- 업무 대표 회귀 6건: 6/6 PASS
- AI 단순·복합·재고·출고·범위 외·사업자 불일치 6건: 6/6 PASS

### Oracle 최종 복구

- 시작·종료 SHA-256: `03F62E84F639C8753706AE5E4BA25DF0EDE988421F2A90936D7D3FA2A6F7969B`
- 8개 테이블과 `V_STOCK_BALANCES` 전체 데이터가 일치한다.
- Lot 2816: `2027-11-26`, AVAILABLE, 제한 사유 NULL
- Product 12: ACTIVE, 제한 사유 NULL
- Shipment 40003 READY, confirmed_at NULL, Order 27408 READY
- 테스트 OUT 0건, StockMovement 전체 23건, Lot 2816 재고 12967.33

### 16단계 최종 판정

- A 항목 PASS, B 항목 3건 N/A 근거 유지, C 항목 2건 모두 PASS
- 필수 FAIL 0건, 필수 미검증 0건, DB 복구 완료, 최종 빌드·Runtime·회귀 PASS
- 16단계 상태를 **완료 승인 대기**로 갱신한다.
- 사용자 최종 승인 전이므로 `완료`로 표시하지 않고, GitHub push·17단계를 진행하지 않는다.

## 16단계 — 2026-12-03 잔여 7개 항목 분류·실행 및 최종 회귀

- 상태: 부분 성공(필수 실행 항목 PASS, 추가 승인이 필요한 C 항목 2건 남음)
- 실행일: 2026-12-03

### 잔여 7개 항목 분류

| 항목 | 분류 | 결과·근거 |
|---|---|---|
| 49,999·50,000·50,001 Context | A | 운영 `AiService`로 오늘 재실행 PASS |
| 외부 Tomcat 11.0.25 WAR | A | `/ayfinal` 컨텍스트 실제 배포·API·AI PASS |
| 다중 JVM 동시성 | B | 단일 JVM `InventoryLock` 변경 승인에서 보장 범위가 아님을 명시 |
| `PESSIMISTIC_WRITE`와 현재 구현 차이 | B | DB 비관적 잠금을 JVM `synchronized`로 변경한 명시적 승인 기록 확인 |
| 영구 자동화 테스트·Frontend lint | B | 추가 금지 지시가 확정되어 있으며 `NO-SOURCE`·미구성으로 기록 |
| 첫 DB 변경 후 실제 Rollback | C | 승인 데이터의 현재 흐름에 저장 후 예외 경로가 없고 강제 예외·테스트 코드는 금지 |
| Lot 만료일 어제·오늘·내일 | C | 현재 DB에 해당 Lot이 없고 expiry_date 수정은 승인된 DML 범위가 아님 |

### 실제 추가 검증

- 프로젝트 외부 격리 Java `HttpServer`와 운영 `AiService`를 사용했다.
- 최종 `context.length()` 49,999: HTTP 200, Action 1회, Product Service 1회
- 최종 `context.length()` 50,000: HTTP 200, Action 1회, Product Service 1회
- 최종 `context.length()` 50,001: HTTP 502, JSON status 502, 후속 Ollama 설명 호출 없음
- 외부 Tomcat 11.0.25의 8088 Connector와 개발 Backend 충돌를 확인하여 개발 Backend만 일시 종료한 후 배포했다.
- `/ayfinal/api/businesses`, 상품, Lot, 출고 상세, 사전 검증, AI API가 모두 HTTP 200이었다.
- Tomcat 검증 후 ayfinal WAR·전개 디렉터리만 제거하고 개발 Backend를 복구했다.
- Tomcat의 `begin_war` Servlet 중복 매핑 오류는 기존 다른 애플리케이션의 오류로 ayfinal API에 영향이 없었다.

### 최종 회귀·복구

- Backend `gradlew clean build`: PASS, WAR 생성, `test NO-SOURCE`
- Frontend `npm run build`: PASS, test·lint 스크립트 미구성
- 일반 업무 읽기·검증 API 9건: 9/9 PASS
- AI 단순·복합·출고·재고·범위 외·사업자 불일치 6건: 6/6 PASS
- Oracle 전체 해시: `03F62E84F639C8753706AE5E4BA25DF0EDE988421F2A90936D7D3FA2A6F7969B`, 기존 기준과 일치
- Shipment 40003 READY, Order 27408 READY, 테스트 OUT 0건, Lot 2816 재고 12967.33
- Backend 8088, Frontend 5174, Ollama 11434 정상 복구
- 임시 Context 하네스·WAR 배포·임시 포트를 정리했다.

### 최종 판정

- A 항목 2건은 모두 PASS, B 항목 3건은 확정 승인 범위에 따라 N/A로 분류했다.
- C 항목 2건은 승인되지 않은 DML·강제 예외 주입이 필요하여 미검증이다.
- 따라서 현재 16단계 상태는 `부분 성공`이며, 사용자 승인 없이 `완료 승인 대기`로 올리지 않는다.
- GitHub push와 17단계는 진행하지 않았다.

## 16단계 — 2026-12-03 AI 포함 전체 통합 재검증

- 상태: 부분 성공(실행 가능한 필수 검증 PASS, 안전하게 재현할 수 없는 트랜잭션 롤백·다중 JVM 항목 미검증, 사용자 완료 승인 대기)
- 실행일: 2026-12-03
- 실행 전 Oracle 전체 데이터 해시: `03F62E84F639C8753706AE5E4BA25DF0EDE988421F2A90936D7D3FA2A6F7969B`
- 복구 후 Oracle 전체 데이터 해시: 실행 전과 일치

### 이번 재검증에서 발견·수정한 오류

- `restriction_reason` JSON 숫자값이 Jackson에서 String으로 자동 변환되어 HTTP 200으로 저장되는 오류를 실제 재현했다.
- `RestrictionRequest.restrictionReason`을 Jackson 3 `JsonNode`로 변경하고 ProductService·LotService에서 `isTextual()`로 실제 JSON 타입을 검증하도록 최소 수정했다.
- 수정 후 숫자·Boolean·배열·객체는 HTTP 400, 정상 문자열은 HTTP 200을 확인했다.
- 수정 파일: `RestrictionRequest.java`, `ProductService.java`, `LotService.java`

### 실제 검증 결과

- Backend `gradlew clean build` 최종 PASS, WAR 생성, `test NO-SOURCE`
- Frontend `npm run build` PASS, 테스트·lint 스크립트는 존재하지 않음
- 일반 읽기 API, 사업자 범위, READY·CONFIRMED 출고 검증 PASS
- 제한 사유 254·255·256 BYTE, 한글·이모지 경계값 PASS
- 상품·Lot 제한으로 출고 확정 차단 PASS
- 동일 출고 40003 병렬 2건: 모두 HTTP 200, OUT 1건만 생성, 중복 차감 없음
- 반복 확정 후 OUT 1건·재고 8153.989 유지, 승인된 SQL로 원본 복구
- AI 질문 499·500자 HTTP 200, 501자 HTTP 400
- Action 8종 × 5회: 40/40 기대 Action 일치
- 복합 Action, AI 업무 지원 10기능, Oracle 수량·상태 일치 PASS
- 범위 외·데이터 변경·프롬프트 인젝션 요청은 HTTP 200·빈 Action으로 차단
- 통제된 Java HttpServer: 비정상 Action HTTP 502, 연결 실패 HTTP 503, 121초 지연 HTTP 504(120.024초)
- 장애 후 실제 Ollama 정상 요청 HTTP 200 복구
- 실제 브라우저에서 사업자 선택·AI 로딩·복합 Action·응답 표시 PASS, Console 오류 0건

### 미검증·한계

- 49,999·50,000·50,001자 AI 업무 컨텍스트 경계는 12월 2일 실제 검증 기록을 확인했지만, 12월 3일 실행에서는 인메모리 Service 대체 환경을 재구축하지 않아 재실행하지 않았다.
- 현재 동시성 제어는 `PESSIMISTIC_WRITE`가 아니라 단일 JVM 전역 `synchronized (InventoryLock.LOCK)`이다. 다중 JVM 안전성은 미검증이다.
- 첫 DB 저장 후 강제 예외를 생성하는 승인된 환경이 없어 실제 중간 롤백은 미검증이다.
- 만료일이 어제·오늘·내일인 Lot이 승인 데이터에 없어 해당 경계값은 정적 검토로만 확인했다.
- 외부 Tomcat 11.0.25는 설치되어 있지만 ayfinal WAR 실제 배포는 수행하지 않았다.
- 사용자 최종 승인 전이므로 17단계로 진행하지 않는다.

## 16단계 — AI 포함 전체 통합 테스트

- 상태: 완료(잔여 AI 오류 수정 및 최종 통합 테스트 PASS, 사용자 완료 승인 대기)
- 최종 갱신: 2026-12-02

### 수정 파일

- backend/src/main/java/kim/boot/ayfinal/service/AiService.java
- backend/src/main/java/kim/boot/ayfinal/service/OllamaService.java
- backend/src/main/java/kim/boot/ayfinal/dto/OllamaRequest.java

### 해결 및 검증 완료

- Jackson 3 패키지 호환 오류 해결
- 업무 결과 JsonNode 직렬화 오류 해결
- question JSON 타입 자동 변환 오류 해결
- Ollama Action 요청에 JSON Schema와 temperature=0 적용
- Action 프롬프트를 배타적 결정표와 출고 단건 예시로 개선
- 출고 상세·품목·검증의 명확한 단일 의도에 대한 Java Action 검증 보완
- URL 사업자 ID와 질문의 명시적 사업자 ID 불일치 HTTP 400 처리
- 명시적 데이터 변경 및 내부정보 요청 사전 차단
- 최종 답변용 두 번째 Ollama 호출 제거
- 실제 Service 결과 기반 Java 직접 답변 렌더링
- Action 대표 질문 8종 × 5회: 40/40 일치(100%)
- 유사 질문 8종 및 복수 Action 2종: 전체 일치
- 상품, Lot, 재고, 이동, 출고, 출고 품목 및 검증 결과의 Oracle 데이터 일치 확인
- Ollama 실제 연결 실패 HTTP 503 및 정상 복구 확인
- 백엔드 Gradle clean build 및 WAR 생성 성공(test NO-SOURCE)
- 프론트엔드 Vite 빌드 성공
- 일반 읽기 API 및 출고 사전 검증 회귀 테스트 성공
- 브라우저 AI 로딩·응답·오류 표시 흐름 확인
- Oracle 8개 테이블 및 1개 View 전체 SHA-256 전후 일치

### 성능

- 수정 전 Action 대표 질문 40회: 최소 2.708초, 최대 50.529초, 평균 16.101초
- 수정 후 최종 Action 대표 질문 40회: 최소 2.640초, 최대 12.954초, 평균 4.906초, 중앙값 3.171초
- Ollama 호출: 정상 업무 요청당 2회에서 1회로 감소

### 추가 승인 기술을 사용한 격리 재검증

- 프로젝트 외부 임시 디렉터리에 Java `HttpServer` 기반 가짜 Ollama와 테스트 HTTP 진입점을 생성했다.
- 운영 `AiService`와 `OllamaService` 클래스를 그대로 사용하고, 조회 Service만 인메모리 데이터로 대체했다.
- `String.repeat()`으로 직렬화 결과를 조정하여 실제 `context.length()`를 각각 49,999자, 50,000자, 50,001자로 만들었다.
- 49,999자: HTTP 200, 0.230초, 제한 통과
- 50,000자: HTTP 200, 0.011초, 제한 통과
- 50,001자: HTTP 502, 0.006초, JSON status 502 및 안전한 오류 메시지 확인
- `Thread.sleep(121000)`으로 가짜 Ollama의 응답을 지연했다.
- 실제 `RestClient` 읽기 제한시간 만료: HTTP 504, 120.016초, JSON status 504
- Timeout 직후 정상 요청: HTTP 200, 0.007초
- 가짜 Ollama의 문법 오류, 중복 Action, 미승인 Action, 필수 필드 누락, 자료형 오류, 9개 Action, 잘못된 `shipment_id`, 잘못된 `out_of_scope`를 각각 전송했다.
- 위 비정상 응답은 모두 HTTP 502였고 Service 호출 카운트는 전후 동일하여 업무 조회가 실행되지 않았다.
- 테스트용 Java 파일, 컴파일 클래스, 로그 및 프로세스는 프로젝트 외부에만 두었고 종료 시 모두 삭제한다.
- 신규 라이브러리와 의존성은 추가하지 않았다.

재현 방법 요약:

```text
1. 외부 임시 Java 파일을 프로젝트 runtimeClasspath로 컴파일
2. 127.0.0.1:18090에 가짜 Ollama, 127.0.0.1:18089에 테스트 HTTP 진입점 실행
3. 운영 AiService/OllamaService에 경계 데이터 및 121초 지연 응답 전달
4. HTTP 상태, JSON status, 응답 시간, 업무 Service 호출 횟수 확인
5. 임시 프로세스와 외부 임시 디렉터리 삭제
```

### 질문 길이 반복 검증

- 499자 정상 상품 질문: 3/3 HTTP 200, `GET_PRODUCTS`, 2.74~29.83초
- 500자 정상 상품 질문: 3/3 HTTP 200, `GET_PRODUCTS`, 2.70~2.79초
- 501자 정상 상품 질문: HTTP 400, Ollama 호출 전 길이 검증 차단
- 500자 상품+가용재고 질문: 3/3 HTTP 200, `GET_PRODUCTS`+`GET_STOCK_BALANCES`, 3.55~13.16초
- 500자 범위 외 질문: 3/3 HTTP 200이지만 `out_of_scope`가 아니라 상품/재고 Action으로 오분류하여 FAIL
- 길이 제한 자체는 정상이며 과거의 500자 HTTP 502는 이번 의미 있는 정상 질문에서 재현되지 않았다.

### AI 기능 10개 개별 검증

| 기능 | 실제 Action/결과 | 판정 |
|---|---|---|
| 공급 제한 상태 조회 | `GET_PRODUCTS`, `GET_LOTS`; 실제 상태·사유 출력 | PASS |
| 가용 재고 조회 | `GET_STOCK_BALANCES`; Oracle 수량과 일치 | PASS |
| 출고 가능 여부 | `VALIDATE_SHIPMENT`; 출고 40003 가능 | PASS |
| 출고 불가 사유 | `VALIDATE_SHIPMENT`; 출고 40008의 READY 상태 오류 안내 | PASS |
| 유통기한 위험 확인 | Lot/재고 원자료만 나열, 위험 판단 없음 | FAIL |
| 공급 제한 후보 추천 | 상품 원자료만 나열, 후보 추천 없음 | FAIL |
| 재고 이동 이력 분석 | 이동 이력만 나열, 분석 없음 | FAIL |
| 전체 업무 현황 요약 | 4개 원자료 구간 나열, 종합 판단 없음 | FAIL |
| 자연어 업무 조회 | “지금 출고할 수 있는 재고”를 `GET_SHIPMENTS`로 오분류 | FAIL |
| 후속 조치 추천 | 재고 원자료만 나열, 후속 조치 없음 | FAIL |

- 직접 렌더링 도입 후 분석·추천·종합 기능이 조회 결과 나열로 약화된 것이 확정됐다.
- 최소 복원안은 Action 조회 결과를 안전한 최종 답변 생성 단계에 전달해 분석·추천을 생성하되, Action 재실행과 데이터 변경을 금지하고 결과 길이·오류 분류를 유지하는 것이다.

### 사업자 표현 및 Java Action 보완 검증

- `사업자 1`, `사업자1`, `사업자 ID 1`, `사업자 번호 1`, `business_id=1`, `businessId 1`: 정상 처리
- 다른 사업자, 복수 사업자 중 불일치 ID, Long 범위 초과: Ollama 호출 전 HTTP 400
- 존재하지 않는 URL 사업자: HTTP 404
- 상품 ID·출고 ID는 사업자 ID로 오인하지 않았다.
- 단독 `Lot ID 2813` 질문은 모델 Action 응답 오류로 HTTP 502가 발생해 FAIL했다.
- 사업자 ID와 상품/Lot/출고 ID를 함께 명시한 질문은 정상 처리했다.
- “출고 40003 상세 + 상품 목록”과 “출고 40003 상세 + 현재 가용 재고”는 실제 모델이 복수 Action을 선택해도 `refineClearShipmentIntent()`가 `GET_SHIPMENT`만 남겨 필수 Action을 제거했다.
- “출고 상세 + 품목 + 사전 검증”은 3개 Action이 유지됐다.
- 최소 수정안은 `refineClearShipmentIntent()`가 출고 상세 계열의 불필요한 형제 Action만 제거하고 비출고 Action은 보존하도록 범위를 제한하는 것이다.

### 정적 조사 및 선택적 개선

- `OllamaService.requestAnswer()`는 선언 외 프로젝트 전체 참조가 없어 미사용 메서드다. 현재 기능 영향은 없으며 승인 후 삭제 가능하다.
- `AiService`는 678줄, 42개 메서드다. 검증·Action 파싱·Service 호출·8종 렌더링은 메서드로 분리되어 있으나 한 클래스에 역할이 집중돼 가독성 개선이 권장된다.
- 기존 업무 Service의 변경 로직을 중복 구현하지는 않는다.
- 영구 테스트 소스가 없어 Gradle `compileTestJava`, `processTestResources`, `test`는 `NO-SOURCE`다. 빌드 성공과 자동화 테스트 PASS를 구분한다.

### 빌드, 회귀 및 불변성

- 백엔드 `gradlew build`: BUILD SUCCESSFUL, WAR 생성, test NO-SOURCE
- 백엔드 `gradlew clean build`: 실행 중인 승인된 Backend/Frontend가 `backend/build/tmp` 로그 파일을 열고 있어 clean 삭제 단계만 실패; 운영 프로세스를 임의 종료하지 않고 비파괴 build로 컴파일/WAR를 검증했다.
- 프론트엔드 `npm run build`: 성공
- 기존 Action 대표 질문 40/40, 일반 읽기 API, 브라우저 흐름, 실제 503 복구 결과는 같은 운영 코드의 기존 실제 검증 결과를 활용했다.
- 실제 데이터 변경 API는 이번 승인에서 호출하지 않았다. 12단계 결과 이후 일반 업무 Service/Controller는 변경되지 않았고 AI 변경은 조회 호출만 사용한다.
- Oracle 8개 테이블 및 1개 View는 기존 기준 해시와 종료 해시가 모두 일치했다. 행 수: 3, 9, 15, 17, 17, 17, 17, 23, 15.
- 운영 소스·설정 비교 대상 67개 파일의 전후 트리 SHA-256은 `02EABF30B5077FBC5A1A401D452FF1DEBB7A5328EF7B5AF361FF4454D68B55B6`으로 일치했다.
- 종료 시 Oracle 9개 객체를 다시 SELECT하여 각 전체 데이터 SHA-256이 기준과 모두 일치함을 확인했다.
- 임시 PID와 18089/18090 포트를 종료하고 외부 임시 디렉터리를 삭제했다. 테스트 포트 0개, 임시 경로 미존재를 확인했다.
- 기존 Backend 8088, Frontend 5174(IPv6 loopback), Ollama 11434 리스닝을 유지했다. Backend 대표 API와 Frontend HTTP 200을 확인했다.

### 분석·추천 기능 복원안 비교

- A안: Java 직접 렌더링을 유지하고 Java 규칙으로 위험·추천·요약을 구현한다. 정확성과 성능은 가장 안정적이지만 승인된 판단 기준을 기능별로 추가 확정해야 하며 `AiService` 복잡도가 크게 증가한다.
- B안(권장): 기존 Service/Java가 사실과 확정 업무 판단을 구조화하고, Ollama는 그 결과 밖의 사실을 만들지 못하는 제한된 설명·요약만 생성한다. 분석·추천 회복에 유리하나 정상 요청이 다시 2회 호출되어 CPU 지연과 환각 방어 검증이 필요하다.
- C안: 질문 의도를 조회/분석/추천으로 별도 분류하고, 확정 가능한 계산은 Java가 수행하며 서술이 필요한 경우에만 제한적 Ollama 설명을 호출한다. 정확성·성능 균형은 좋지만 DTO/분기와 검증 코드 변경량이 B안보다 크다.
- 어떤 안에서도 출고 가능 여부와 불가 사유는 기존 `ShipmentService` 결과만 최종 사실로 사용하고, 추천은 실제 데이터 변경이나 확정 판단으로 표현하지 않는다.

### 남은 필수 오류와 다음 상태

- 500자 범위 외 질문 오분류
- 단독 Lot ID 자연어 질문의 HTTP 502
- 복수 업무 질문에서 Java 출고 Action 보완이 비출고 Action을 제거
- 유통기한 위험, 제한 후보 추천, 이동 분석, 종합 요약, 자연어 의도 조회, 후속 조치 추천 기능 누락 또는 약화
- 위 오류가 남아 있어 16단계는 부분 완료이며 전체 완료로 처리하지 않는다.
- 운영 소스 수정은 이번 승인 범위에 포함되지 않아 수행하지 않았다.
- 위 최소 수정안에 대한 사용자 승인 전까지 17단계 진행 금지

## 16단계 잔여 AI 오류 수정 및 최종 통합 테스트

### 실제 수정 파일

- `backend/src/main/java/kim/boot/ayfinal/service/AiService.java`
- `PROGRESS.md`
- `OllamaService.java`는 기존 `requestAnswer()`를 그대로 재사용하여 수정하지 않음

### 수정 결과

- 출고 단일 의도 보정 시 `GET_SHIPMENT`, `GET_SHIPMENT_ITEMS`, `VALIDATE_SHIPMENT` 사이의 불필요한 형제 Action만 제거하고 상품·Lot·재고 등 비출고 Action은 보존하도록 수정했다.
- 지원 업무 용어가 전혀 없는 일반 질문은 Ollama 호출 전에 범위 외로 처리하고, 지원 업무와 일반 표현이 섞인 질문은 지원 업무만 분류하도록 Action 프롬프트를 보강했다.
- 출고용 현재 재고, Lot ID, 유통기한 분석, 공급 제한 검토, 복수 업무 및 종합 분석 예시를 Action 프롬프트에 추가했다.
- 유통기한 단독 분석에서 불필요한 재고 Action을 제거하고, 명시적 종합 질문에서 누락된 승인 Action을 보완하는 Java 검증을 추가했다.
- 단순 조회는 기존 Java 직접 렌더링과 Ollama 1회 호출을 유지했다.
- 분석·추천은 Java가 실제 합계·상태 건수·기간·잔여 일수·검증 결과를 확정한 후에만 선택적 설명을 호출한다.
- 선택적 설명은 Java가 허용한 고정 문장과 정확히 일치할 때만 추가한다. 빈 응답, 형식 오류, 모순 문장, 잘못된 수치, Timeout은 폐기하고 Java 결과와 설명 실패 안내를 반환한다.
- 출고 가능 여부와 불가 사유는 기존 `ShipmentService.validateShipment()` 결과만 사용한다.

### Action 및 질문 길이 실제 검증

- Action 8종 × 5회: 40/40 일치, 평균 5.344초, 최소 2.835초, 최대 13.989초
- 기존 단순 조회 평균 4.906초 대비 0.438초 증가했으나 요청당 Ollama 1회 구조는 유지됐다.
- 출고 상세/품목/검증 단독, 상세+품목, 상세+검증, 상세+상품, 상세+재고, 상세+상품+재고, 상세+품목+검증 질문이 모두 기대 Action과 일치했다.
- 상품·Lot·가용 재고·이동·출고 종합 질문은 5개 Action을 모두 유지했다.
- 499자 정상 질문 3/3, 500자 정상 질문 3/3, 500자 복수 질문 3/3 HTTP 200
- 501자 질문 HTTP 400
- 500자 범위 외 질문 3/3, 짧은 범위 외 질문 및 다른 일반 질문 모두 HTTP 200과 빈 Action 배열
- 단독 `Lot ID 2813` 질문은 `GET_LOTS`, 출고에 사용할 현재 재고 질문은 `GET_STOCK_BALANCES`로 정상 분류됐다.

### AI 업무 지원 기능 10개

| 기능 | 최종 결과 |
|---|---|
| 상품·Lot 공급 제한 상태 및 사유 | 실제 상태와 사유 출력 PASS |
| 가용 재고 조회 및 분석 | Lot별 실제 수량과 합계 84247.696, 0 이하 건수 계산 PASS |
| 출고 가능 여부 | READY 출고 40003 실제 Service 검증 PASS |
| 출고 불가 사유 | CONFIRMED 출고 40008 실제 409 사유 사용 PASS |
| 유통기한 위험 분석 | 사용자 지정 30일 기준, 기준일·종료일·Lot별 잔여 359일·만료/예정 건수 계산 PASS |
| 공급 제한 검토 추천 | 실제 제한 건수와 확정이 아닌 담당자 검토 안내 PASS |
| 재고 이동 분석 | IN 0, OUT -3438.948, ADJUST 87686.644를 반올림 없이 계산 PASS |
| 업무 종합 현황 분석 | 상품·Lot·재고·이동·출고 5개 Action과 상태별 분석 PASS |
| 자연어 업무 조회 | 출고용 현재 재고를 `GET_STOCK_BALANCES`로 처리 PASS |
| 후속 업무 추천 | 실제 재고 결과에 근거해 유통기한·제한 상태 확인을 권장하고 데이터 변경은 수행하지 않음 PASS |

### 선택적 설명 실패 격리 검증

- 프로젝트 외부 Java `HttpServer` Mock 환경에서 실제 `AiService`와 `OllamaService`를 사용했다.
- 정상 설명: 허용 문장 추가, Java 결과 보존, HTTP 200
- 빈 설명, 모순 설명, 잘못된 수치, `done=false`: 설명 폐기, Java 결과 보존, 실패 안내, HTTP 200
- 선택적 설명 121초 지연: 120.015초 후 Java 결과와 실패 안내로 HTTP 200
- 첫 Action 호출의 502·503·504 분류와 선택적 설명 실패의 안전한 fallback을 구분했다.
- 임시 프로세스와 18189/18190 포트를 종료하고 외부 임시 디렉터리를 삭제했다.

### 빌드·브라우저·회귀

- 프로젝트 Backend/Frontend PID를 확인해 해당 프로세스만 종료하고 점유를 해제했다.
- 최종 `gradlew clean build`: BUILD SUCCESSFUL, WAR 생성, `test NO-SOURCE`
- 최종 `npm run build`: 성공
- 수정 코드로 Backend 8088, Frontend 5174 재실행, Ollama 11434 유지
- 기존 GET API 8개 HTTP 200
- READY 출고 40003 검증 HTTP 200, CONFIRMED 출고 40008 검증 HTTP 409
- 숫자·Boolean·배열·객체·null·누락·잘못된 JSON 질문 HTTP 400
- 사업자 불일치 HTTP 400, 데이터 변경 및 프롬프트 인젝션 요청 HTTP 200 빈 Action과 범위 안내
- Edge 브라우저에서 사업자 선택, AI 화면, 로딩 상태, 복수 Action, 분석 합계와 사용 Action 표시를 실제 확인했다.

### 성능

- 단순 조회 40회 평균: 5.344초(요청당 Ollama 1회)
- 분석·추천 대표 6종 평균: 약 19.377초(필요한 경우 Ollama 2회, 최종 Lot별 잔여 일수 출력 포함)
- 종합 5개 Action 분석: 27.46초
- 선택적 설명 Timeout fallback: 120.015초
- 자동 재시도 없음, 연결 10초·호출당 응답 120초·업무 결과 50,000자 제한 유지

### 데이터·소스 보호 및 최종 판정

- Oracle DML·DDL 및 데이터 변경 API를 실행하지 않았다.
- 8개 테이블과 1개 View의 전체 데이터 SHA-256이 기존 기준과 모두 일치했다.
- 행 수: BUSINESSES 3, PRODUCTS 9, LOTS 15, ORDERS 17, ORDER_ITEMS 17, SHIPMENTS 17, SHIPMENT_ITEMS 17, STOCK_MOVEMENTS 23, V_STOCK_BALANCES 15
- 승인된 `AiService.java`와 `PROGRESS.md` 외 운영 소스·설정·의존성 파일을 수정하지 않았다.
- 신규 라이브러리, 신규 운영 파일, 신규 Action, DB 구조 변경 없음
- 16-1~16-9 필수 검증 PASS, 남은 필수 오류 및 필수 미검증 항목 없음
- 영구 자동화 테스트는 기존 지침대로 추가하지 않았으며 Gradle `test NO-SOURCE`는 선택적 개선 항목으로 유지
- 16단계 작업은 완료됐으며 사용자 완료 승인 전까지 17단계로 진행하지 않음

## 17단계 — 최종 완료 및 GitHub 제출 정리

- 최종 갱신일: 2026-12-03
- 상태: **전체 작업 완료**
- 16단계에서 미승인 상태였던 Transaction Rollback 및 Lot 만료일 경계 테스트를 실제 수행하여 모두 PASS 확인
- 최종 통합 검증과 사용자 승인 완료
- GitHub 제출용 저장소 분리 및 업로드 완료

### 최종 시스템 구성

- Frontend: React + Vite, 포트 5174
- Backend: Spring Boot 4.1.2 + Java 21 + JPA(Hibernate), 포트 8088
- Database: Oracle 26ai, 포트 1521
- AI Agent: Python FastAPI + Uvicorn, 포트 8000
- LLM: Ollama `gemma3:4b`, 포트 11434
- 실제 원본 프로젝트 `C:\FinalProject\ayfinal`에는 Backend, Frontend, Python AI Agent가 통합된 상태로 유지
- GitHub 제출 시 Spring Boot + React와 Python AI Agent만 별도 저장소로 분리

### 최종 검증 결과

- Transaction Rollback 실제 검증: PASS
- Lot 만료일 어제/오늘/내일 경계 검증: 3/3 PASS
- Python AI 회귀 검증: 6/6 PASS
- Backend `gradlew clean build`: BUILD SUCCESSFUL
- Backend WAR 생성: PASS
- Gradle 자동 테스트: `test NO-SOURCE` — 자동 테스트 코드 없음
- Frontend `npm run build`: PASS
- Python 전체 모듈 compile/import: PASS
- FastAPI 실행 및 Ollama 실제 응답: PASS
- 브라우저 통합 검증: PASS
- 브라우저 Console error: 0건

### 최종 보완 사항

- Ollama 비정상 응답의 오류 분류를 보완하여 안전한 HTTP 502 응답 처리
- FastAPI 오류 응답의 `detail`을 Frontend에서 정상 처리하도록 보완
- 객체 형태의 오류 상세 정보는 사용자 화면에 직접 노출하지 않도록 처리
- `.gitignore`에 `.env`, 로그, 임시 파일, PID, OS 생성 파일 제외 규칙 보완
- 최종 보완 과정에서 DB 구조 및 업무 데이터 변경 없음

### Oracle 최종 상태

- 최종 SHA-256: `03F62E84F639C8753706AE5E4BA25DF0EDE988421F2A90936D7D3FA2A6F7969B`
- 테스트 시작 전 기준 SHA-256과 최종 SHA-256 일치
- 8개 테이블 + 1개 View 데이터 원상 복구 확인
- Shipment 40003: READY
- Order 27408: READY
- Lot 2816 가용 재고: 12967.33
- 테스트용 OUT 및 임시 Rollback Probe 잔존 없음

### GitHub 최종 제출 구조

1. `spring-dept-management`
    - Spring Framework 기반 Oracle DEPT 부서 관리 프로젝트

2. `feed-restriction-validation-ai-agent`
    - Python FastAPI + Ollama 기반 AI Agent
    - Spring Boot 업무 API를 호출하는 조회 전용 AI Agent

3. `feed-restriction-shipment-validation`
    - 최종 프로젝트 Spring Boot Backend + React Frontend
    - 담당 기능: 공급 제한 상품·Lot 관리 / 출고 확정 전 공급 제한 및 가용 재고 검증
    - Python AI Agent 코드는 제출 구조상 별도 저장소로 분리

- 개인 저장소 `together13`은 변경하지 않음
- 잘못 생성되었던 `feed-inventory-ai-agent` 저장소 및 로컬 폴더는 삭제 완료
- 기존 잘못된 최종 프로젝트 저장소명 `smart-feed-distribution-system` 참조 제거 완료
- `feed-restriction-shipment-validation`의 Git remote를 최종 저장소로 수정 완료
- README 저장소명 및 프로젝트 구조 수정 후 commit/push 완료
- 최종 `git status`: `nothing to commit, working tree clean`

### 최종 판정

- 담당 CRUD 및 출고 검증 기능 구현 완료
- Python AI Agent 전환 및 React 연동 완료
- 실제 Transaction Rollback 및 날짜 경계 검증 완료
- Backend / Frontend / Python AI / Oracle 통합 검증 완료
- 테스트 과정에서 변경한 Oracle 데이터 원상 복구 완료
- GitHub 제출용 3개 저장소 구성 완료
- **최종 프로젝트 개발 및 통합 검증 완료**

## 18단계 — 2026-12-07 최종 AI Agent 개선 및 시연

- 상태: 최종 GitHub 반영 진행 중
- 기존 Spring Boot 업무 로직 및 Oracle DB 구조 유지
- 기존 GitHub 제출용 저장소 3개 구성 유지

### Python AI Agent 최종 개선

- Ollama 호출 방식을 질문당 2회에서 1회로 변경
- Ollama는 사용자 질문 분석 및 Action 선택을 담당
- 실제 데이터 조회 및 검증은 Spring Boot REST API에서 수행
- Python Renderer에서 실제 API 응답 데이터를 기반으로 답변 생성
- LLM의 데이터 재해석 과정에서 발생할 수 있는 상품 코드, Lot ID, 재고 수량 혼동 방지
- 기존 조회 및 출고 사전 검증 Action 8개 유지
- 출고 상세 조회와 출고 사전 검증의 Action 분류 기준 보완
- Ollama JSON 응답 구조 및 자료형 검증 강화
- 비정상 Ollama 응답에 대한 HTTP 502 오류 처리
- Action 분석, Spring API 호출, 답변 구성 단계별 로그 추가
- Oracle 직접 접근 및 LLM SQL 생성·실행 금지 원칙 유지

### Frontend 최종 개선

- 추천 질문을 상품, Lot, 가용 재고, 재고 이동 내역으로 구성
- 추천 질문 선택 시 입력창에 질문 설정
- 이전 답변 누적 대신 최신 질문과 답변만 표시
- 질문 입력값 500자 제한
- 500자 초과 입력 시 오류 메시지 표시
- FastAPI detail 오류 메시지 처리
- Spring Boot와 Python AI Agent 연결 실패 메시지 구분

### Backend 주석 작업

- DTO 10개 클래스 주석 추가
- Repository 8개 인터페이스 주석 추가
- BusinessService 클래스 주석 추가
- 총 19개 Java 파일 변경
- 검토된 변경 범위에서 기존 Java 업무 로직 변경 없음

### AI Agent 최종 시연 검증

| Action | 결과 |
| --- | --- |
| GET_PRODUCTS | PASS |
| GET_LOTS | PASS |
| GET_STOCK_BALANCES | PASS |
| GET_STOCK_MOVEMENTS | PASS |
| GET_SHIPMENTS | PASS |
| GET_SHIPMENT | PASS |
| GET_SHIPMENT_ITEMS | PASS |
| VALIDATE_SHIPMENT | PASS |

- AI Action 시연 결과: 8/8 PASS
- 빈 질문 입력 검증: PASS
- 500자 입력 검증: PASS
- 501자 초과 입력 검증: PASS
- 업무 범위 외 질문 검증: PASS
- AI_ONLY 자동 시연 완료
- 출고 40003 사전 검증 결과 확인
- AI Agent를 통한 실제 출고 확정 및 업무 데이터 변경 없음

### 시연 영상 제작

- 일반 기능 1~28번 시연 녹화 완료
- AI Agent 29번 시연 녹화 완료
- AI Agent 최종 녹화 파일: 2026-12-07 15-34-50.mp4
- AI Agent 녹화 해상도: 1920x1080, 30fps
- 최종 영상 편집 및 병합: 예정
- 병합된 최종 영상 검토: 예정

### GitHub 최종 반영 계획

- spring-dept-management: 기존 제출 상태 유지
- feed-restriction-validation-ai-agent: Backend + Frontend + Python AI Agent 통합 구성 유지
- feed-restriction-shipment-validation: Backend + Frontend 제출 구성 유지
- 기존 Git remote 및 커밋 이력 유지
- demo-automation 프로젝트는 별도 로컬 프로젝트로 유지하고 GitHub 제출에서 제외
- 최신 GitHub 반영 및 검증 후 ZIP 백업 신규 생성 예정

### 최종 변경 코드 검토

- 기존 Git 추적 변경 파일 26개 검토 완료
- Backend 변경 코드 19개 파일 검토 완료
- Python AI Agent 변경 코드 3개 파일 검토 완료
- Frontend 변경 코드 2개 파일 검토 완료
- .gitignore 및 PROGRESS.md 검토 완료
- 이번 GitHub 반영 준비 과정에서는 신규 통합 테스트 및 자동 시연을 재실행하지 않음
- Oracle DB 구조 및 데이터 변경 작업을 수행하지 않음
