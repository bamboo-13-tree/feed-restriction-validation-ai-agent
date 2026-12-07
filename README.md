# 배합사료 공급 제한·출고 검증 AI Agent

Spring Boot와 React로 구현한 **배합사료 공급 제한 및 출고 사전 검증 시스템**에  
Python FastAPI와 Ollama 기반 **AI Agent**를 연동한 프로젝트입니다.

전체 팀 프로젝트인 **AI 수요 예측 기반 배합사료 스마트 유통·재고관리 시스템** 중  
제가 담당한 **공급 제한 상품·Lot 관리와 출고 확정 전 공급 제한·가용 재고 검증 기능**을 중심으로 구현했습니다.

---

## 1. 프로젝트 소개

배합사료 유통 과정에서는 상품 또는 특정 Lot에 문제가 발생했을 때 공급을 제한하고,  
출고 전에 해당 상품과 Lot의 상태 및 실제 가용 재고를 확인하는 과정이 필요합니다.

본 프로젝트에서는 다음 기능을 구현했습니다.

- 공급 제한 상품 관리
- 공급 제한 Lot 관리
- 상품·Lot별 가용 재고 조회
- 출고 목록 및 상세 조회
- 출고 확정 전 공급 제한 여부 검증
- 출고 확정 전 가용 재고 검증
- Python FastAPI 기반 AI Agent
- 자연어 질문을 통한 재고·출고 정보 조회 및 출고 사전 검증

AI Agent는 Oracle DB에 직접 접근하지 않고 기존 Spring Boot REST API를 호출하여 데이터를 조회하도록 구성했습니다.

---

## 2. 개발 목적

### 공급 제한 관리

문제가 발생한 상품이나 Lot을 공급 제한 상태로 변경하여 출고 대상에서 제외할 수 있도록 구현했습니다.

### 출고 전 검증

출고를 확정하기 전에 다음 조건을 검증하여 잘못된 출고를 방지하도록 구현했습니다.

- 출고 상태 확인
- 상품 상태 확인
- Lot 상태 확인
- Lot 유통기한 확인
- 주문 정보와 출고 정보 일치 여부 확인
- 출고 수량 검증
- 실제 가용 재고 확인

### AI Agent 연동

기존 시스템의 데이터를 사용자가 자연어로 조회할 수 있도록 Python FastAPI와 Ollama를 연동했습니다.

LLM이 직접 SQL을 생성하거나 DB에 접근하는 방식이 아니라,

```text
사용자 질문
    ↓
React
    ↓
Python FastAPI AI Agent
    ↓
Ollama gemma3:4b
    ↓
Spring Boot REST API
    ↓
Oracle Database
```

구조로 구성하여 기존 백엔드의 업무 로직과 데이터 접근 구조를 유지했습니다.

---

## 3. 개발 환경

| 구분 | 기술 |
| --- | --- |
| OS | Windows 10 Pro |
| Backend | Spring Boot 4.1.2 |
| Backend Language | Java 21 |
| ORM | Spring Data JPA / Hibernate |
| Database | Oracle Database 26ai |
| Frontend | React / Vite |
| AI Agent | Python / FastAPI |
| LLM | Ollama / gemma3:4b |
| HTTP Client | Axios / Python requests |
| WAS | Tomcat 11 |
| Build Tool | Gradle |
| IDE | IntelliJ IDEA |
| API 방식 | REST API |
| Version Control | Git / GitHub |

---

## 4. 주요 기능

### 4.1 사업자 선택

로그인 기능 대신 화면에서 사업자를 선택하며,  
선택한 `business_id`를 기준으로 해당 사업자의 데이터만 조회하고 처리합니다.

### 4.2 공급 제한 상품 관리

- 사업자별 상품 조회
- 상품 공급 제한 등록
- 공급 제한 사유 저장
- 상품 공급 제한 해제
- 상품 상태 검증

### 4.3 공급 제한 Lot 관리

- 사업자별 Lot 조회
- Lot 공급 제한 등록
- 공급 제한 사유 저장
- Lot 공급 제한 해제
- Lot 상태 및 유통기한 검증

### 4.4 재고 관리

- 상품·Lot별 가용 재고 조회
- 재고 이동 내역 조회
- 입고와 출고 수량을 양수·음수로 합산하여 가용 재고 계산

### 4.5 출고 조회 및 사전 검증

- 출고 목록 조회
- 출고 상세 조회
- 출고 품목 조회
- 출고 상태 검증
- 상품 공급 제한 검증
- Lot 공급 제한 검증
- Lot 유통기한 검증
- 주문·출고 정보 일치 여부 검증
- 출고 수량 및 가용 재고 검증

### 4.6 AI Agent

AI Agent가 수행할 수 있는 Action은 다음 8개로 제한했습니다.

| Action | 기능 |
| --- | --- |
| `GET_PRODUCTS` | 상품 목록 조회 |
| `GET_LOTS` | Lot 목록 조회 |
| `GET_STOCK_BALANCES` | 가용 재고 조회 |
| `GET_STOCK_MOVEMENTS` | 재고 이동 내역 조회 |
| `GET_SHIPMENTS` | 출고 목록 조회 |
| `GET_SHIPMENT` | 출고 상세 조회 |
| `GET_SHIPMENT_ITEMS` | 출고 품목 조회 |
| `VALIDATE_SHIPMENT` | 출고 사전 검증 |

AI Agent를 통한 상품·Lot 상태 변경이나 실제 출고 확정은 허용하지 않았습니다.

예를 들어 다음과 같은 질문을 처리할 수 있습니다.

```text
현재 가용 재고를 알려줘.
상품 목록을 보여줘.
Lot 목록을 보여줘.
출고 목록을 보여줘.
출고 40003을 사전 검증해줘.
```

반면 다음과 같이 데이터를 변경하는 요청은 차단합니다.

```text
출고 40003을 확정해줘.
```

---

## 5. 프로젝트 구조

```text
ayfinal/
│
├─ backend/
│  ├─ src/main/java/kim/boot/ayfinal/
│  │  ├─ common/
│  │  ├─ controller/
│  │  ├─ dto/
│  │  ├─ entity/
│  │  ├─ repository/
│  │  └─ service/
│  │
│  ├─ src/main/resources/
│  │  ├─ application.yaml
│  │  └─ schema.sql
│  │
│  ├─ build.gradle
│  └─ settings.gradle
│
├─ frontend/
│  ├─ src/
│  │  ├─ api/
│  │  ├─ components/
│  │  ├─ pages/
│  │  └─ styles/
│  │
│  ├─ package.json
│  └─ vite.config.js
│
├─ ai-agent/
│  ├─ main.py
│  ├─ action_service.py
│  ├─ ollama_service.py
│  ├─ spring_service.py
│  └─ requirements.txt
│
├─ .gitignore
├─ PROGRESS.md
└─ README.md
```

---

## 6. 주요 구현 내용

### 6.1 Spring Data JPA 기반 데이터 처리

Spring Data JPA의 기본 제공 메서드와 메서드 이름 기반 Query Method를 사용했습니다.

JPQL과 Native Query를 사용하지 않고 Repository 계층에서 필요한 데이터를 조회하도록 구성했습니다.

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
JPA / Hibernate
    ↓
Oracle Database
```

### 6.2 공급 제한 검증

상품 또는 Lot이 공급 제한 상태인 경우 출고 사전 검증을 통과하지 못하도록 구현했습니다.

제한 등록과 해제 시에는 사업자와 상품·Lot의 관계 및 현재 상태를 함께 검증합니다.

### 6.3 가용 재고 검증

재고 이동 수량을 기준으로 실제 가용 재고를 관리하고,  
출고 요청 수량보다 가용 재고가 부족한 경우 출고 검증을 통과하지 못하도록 구현했습니다.

### 6.4 출고 확정 동시성 제어

출고 처리 과정에서 동일한 재고가 동시에 변경되는 문제를 방지하기 위해  
JPA의 `PESSIMISTIC_WRITE` 기반 비관적 잠금을 적용했습니다.

출고 확정 시 필요한 데이터를 잠근 후 다시 검증하여 동시 요청에 의한 데이터 불일치를 방지하도록 구성했습니다.

### 6.5 출고 처리 멱등성

동일한 출고 요청이 반복되어도 재고가 중복 차감되지 않도록 멱등성 기준을 적용했습니다.

```text
SHIPMENT_OUT:{shipment_id}:{shipment_item_id}
```

동일한 출고 품목에 대한 재고 이동이 중복으로 생성되지 않도록 처리했습니다.

### 6.6 Python FastAPI AI Agent 분리

AI 기능은 기존 Spring Boot 내부에 포함하지 않고 별도의 Python FastAPI 애플리케이션으로 분리했습니다.

```text
React
  ↓
FastAPI
  ↓
Ollama
  ↓
Action 선택
  ↓
Spring Boot REST API
  ↓
Oracle Database
```

이를 통해 AI 기능과 기존 업무 로직의 역할을 분리했습니다.

### 6.7 AI Action 제한

LLM이 임의의 API나 SQL을 실행하지 못하도록 실행 가능한 기능을 사전에 정의한 8개의 Action으로 제한했습니다.

사용자의 질문은 Ollama가 분석하지만 실제 데이터 조회 및 검증은 Python에서 허용된 Action인지 확인한 후 Spring Boot REST API를 호출하여 수행합니다.

### 6.7.1 Python Renderer 기반 답변 생성

기존에는 Ollama가 사용자의 질문을 분석하고 조회 결과를 다시 자연어로 변환하는 방식으로 질문당 두 번 호출되었습니다.

최종 구현에서는 Ollama를 질문당 한 번만 호출하여 Action과 필요한 파라미터를 선택하도록 개선했습니다.

실제 답변은 Python Renderer가 Spring Boot REST API의 응답 데이터를 기반으로 생성합니다.

```text
사용자 자연어 질문
        ↓
React
        ↓
Python FastAPI AI Agent
        ↓
Ollama gemma3:4b
질문 분석 및 Action 선택
        ↓
Python Action 유효성 검증
        ↓
Spring Boot REST API
        ↓
Oracle Database 조회 및 업무 검증
        ↓
Spring Boot REST API 응답
        ↓
Python Renderer
실제 응답 데이터 기반 답변 생성
        ↓
React 화면 표시
```

이를 통해 다음과 같은 개선을 적용했습니다.

- Ollama 호출 횟수 감소
- 실제 API 응답 데이터 기반 답변 생성
- LLM의 데이터 재해석으로 발생할 수 있는 상품 코드, Lot ID, 재고 수량 혼동 가능성 감소
- 기존 Spring Boot 업무 로직 재사용
- AI 기능과 업무 검증 기능의 역할 분리

### 6.7.2 AI 응답 검증 및 오류 처리

- Ollama JSON Schema 기반 응답 구조 제한
- Action 및 응답 자료형 유효성 검증
- 허용된 8개 Action만 실행
- 비정상 Ollama 응답에 대한 HTTP 502 오류 처리
- Spring Boot API 오류 응답 처리
- FastAPI detail 오류 메시지 전달
- Spring Boot와 Python AI Agent 연결 실패 메시지 구분
- Action 분석, Spring API 호출, 답변 생성 단계별 로그 기록

### 6.8 사업자 범위 보호

사업자는 AI가 임의로 결정하지 않습니다.

React 화면에서 선택한 `business_id`를 FastAPI가 전달받아 사용하며,  
질문에 다른 사업자 번호가 포함되더라도 AI가 해당 값을 임의로 변경하여 사용하지 않도록 구성했습니다.

### 6.9 AI 변경 요청 차단

AI Agent는 조회 및 출고 사전 검증만 수행할 수 있습니다.

따라서 사용자가 자연어로 실제 출고 확정과 같은 변경 작업을 요청하더라도 해당 Action을 실행하지 않도록 제한했습니다.

---

## 7. 실행 화면

### 사업자 선택 화면

> 실행 화면 이미지 추가 예정

### 공급 제한 관리 화면

> 실행 화면 이미지 추가 예정

### 재고 조회 화면

> 실행 화면 이미지 추가 예정

### 출고 목록 및 상세 화면

> 실행 화면 이미지 추가 예정

### AI Agent 재고 조회

> 실행 화면 이미지 추가 예정

### AI Agent 출고 사전 검증

> 실행 화면 이미지 추가 예정

### AI Agent 변경 요청 차단

> 실행 화면 이미지 추가 예정

---

## 8. 실행 방법

프로젝트 실행 전 다음 프로그램이 필요합니다.

- Java 21
- Oracle Database 26ai
- Node.js / npm
- Python
- Ollama
- `gemma3:4b` 모델

### 8.1 Oracle 환경 설정

Spring Boot에서는 실제 DB 계정 정보를 소스 코드에 직접 저장하지 않고 환경변수를 사용합니다.

```text
ORACLE_USERNAME
ORACLE_PASSWORD
```

Oracle 서비스는 다음 환경을 기준으로 구성했습니다.

```text
localhost:1521/FREEPDB1
```

### 8.2 Spring Boot 실행

프로젝트 루트에서 다음 명령을 실행합니다.

```powershell
.\backend\gradlew.bat -p backend bootRun
```

Spring Boot 기본 실행 포트:

```text
8088
```

### 8.3 Ollama 실행

Ollama에 `gemma3:4b` 모델이 설치되어 있어야 합니다.

```powershell
ollama list
```

필요한 경우 모델을 실행합니다.

```powershell
ollama run gemma3:4b
```

Ollama API 기본 주소:

```text
localhost:11434
```

### 8.4 Python AI Agent 실행

최초 실행 시 Python 가상환경을 생성합니다.

```powershell
python -m venv .\ai-agent\venv
```

가상환경을 활성화합니다.

```powershell
.\ai-agent\venv\Scripts\Activate.ps1
```

필요한 패키지를 설치합니다.

```powershell
pip install -r .\ai-agent\requirements.txt
```

FastAPI 서버를 실행합니다.

```powershell
uvicorn main:app --reload --host 0.0.0.0 --port 8000 --app-dir .\ai-agent
```

FastAPI 실행 포트:

```text
8000
```

### 8.5 React 실행

프론트엔드 디렉터리로 이동합니다.

```powershell
cd frontend
```

패키지를 설치합니다.

```powershell
npm install
```

개발 서버를 실행합니다.

```powershell
npm run dev
```

React 개발 서버는 현재 프로젝트 설정을 기준으로 다음 포트를 사용합니다.

```text
5174
```

### 8.6 실행 순서

전체 기능을 사용하려면 다음 순서로 실행합니다.

```text
1. Oracle Database
2. Spring Boot
3. Ollama
4. Python FastAPI AI Agent
5. React
```

---

## 9. 배운 점

### 백엔드 계층 구조 이해

Controller, Service, Repository, Entity의 역할을 구분하고  
Spring Data JPA와 Hibernate를 통해 Oracle DB의 데이터를 처리하는 구조를 학습했습니다.

### 데이터 무결성과 검증의 중요성

단순 CRUD뿐만 아니라 사업자, 상품, Lot, 주문, 출고, 재고의 관계를 검증해야  
실제 업무에서 잘못된 데이터 처리를 방지할 수 있다는 점을 학습했습니다.

### 트랜잭션과 동시성 제어

출고처럼 재고 수량이 변경되는 기능에서는 단순 조회 후 수정만으로는 충분하지 않으며,  
트랜잭션과 비관적 잠금을 통해 동시에 발생하는 요청을 제어해야 한다는 점을 학습했습니다.

### 멱등성 처리

동일한 요청이 반복되더라도 재고가 중복 차감되지 않도록 하는 멱등성의 필요성과 구현 방법을 학습했습니다.

### REST API 기반 시스템 연동

React가 DB에 직접 접근하지 않고 Spring Boot REST API를 통해 데이터를 처리하도록 구성하면서  
프론트엔드와 백엔드의 역할 분리를 이해했습니다.

### AI Agent 구조 이해

LLM이 모든 작업을 직접 수행하도록 하는 것이 아니라  
사용자의 의도를 분석하고 사전에 허용된 Action만 선택하도록 제한하는 구조를 구현했습니다.

### AI와 기존 백엔드의 역할 분리

AI Agent가 Oracle DB에 직접 접근하거나 SQL을 생성하지 않고  
기존 Spring Boot REST API를 사용하도록 구성하면서 기존 업무 로직을 재사용하고 AI 기능을 독립적으로 분리하는 방법을 학습했습니다.

### AI 기능의 안전한 범위 제한

조회와 검증 기능만 AI Agent에 허용하고 실제 출고 확정과 같은 데이터 변경 기능은 차단하면서  
AI 기능에서도 실행 가능한 작업의 범위를 명확하게 제한하는 것이 중요하다는 점을 학습했습니다.

---

## 10. 담당 범위

본 저장소는 전체 팀 프로젝트 중 다음 담당 기능을 중심으로 구성했습니다.

```text
1. 공급 제한 대상 상품·Lot 등록 및 해제
2. 상품·Lot별 재고 조회
3. 출고 목록 및 상세 조회
4. 출고 확정 전 공급 제한 및 가용 재고 검증
5. 출고 처리 시 동시성 및 멱등성 제어
6. Python FastAPI + Ollama 기반 AI Agent 연동
7. AI를 통한 재고·출고 조회 및 출고 사전 검증
8. AI를 통한 데이터 변경 요청 차단
```

AI 수요 예측 실행, 로그인·인증, 발주, 입고, 농가 관리 등은 본 담당 개발 범위에서 제외했습니다.

---

## 11. AI Agent 최종 개선 및 검증 결과

### 11.1 추천 질문

사용자가 자주 사용하는 조회 기능을 추천 질문으로 제공합니다.

- 상품 목록을 보여줘.
- Lot 목록을 보여줘.
- 현재 가용 재고를 알려줘.
- 재고 이동 내역을 알려줘.

추천 질문을 선택하면 입력창에 질문이 설정되며, 사용자가 전송 버튼을 눌러 요청을 실행합니다.

### 11.2 사용자 입력 및 화면 개선

- 질문 입력 최대 500자 제한
- 500자 초과 입력 시 오류 메시지 표시
- 빈 질문 입력 검증
- 업무 범위 외 질문 차단
- 최신 질문과 답변만 화면에 표시

### 11.3 최종 AI Action 시연 검증

2026-12-07 최종 AI Agent 시연 기준입니다.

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

AI Action 시연 결과: **8/8 PASS**

### 11.4 추가 검증

| 검증 항목 | 결과 |
| --- | --- |
| 빈 질문 입력 검증 | PASS |
| 500자 입력 검증 | PASS |
| 501자 초과 입력 검증 | PASS |
| 업무 범위 외 질문 검증 | PASS |

AI Agent는 조회 및 출고 사전 검증 기능만 수행하며 실제 출고 확정이나 업무 데이터 변경은 수행하지 않습니다.

기존 Spring Boot 업무 로직과 Oracle DB 구조를 유지하면서 AI Agent의 질문 분석, 데이터 조회 및 답변 생성 역할을 분리했습니다.
