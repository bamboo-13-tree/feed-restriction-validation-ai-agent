from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field
from requests import HTTPError, RequestException

from action_service import process_question
from ollama_service import OllamaResponseError


# 배합사료 공급제한·출고검증 AI Agent 생성
app = FastAPI(
    title="배합사료 공급제한·출고검증 AI Agent",
    description="공급제한 상품 및 Lot 관리와 출고 검증을 지원하는 AI Agent",
    version="1.0.0"
)


# React 프론트엔드와 통신할 수 있도록 CORS 설정
app.add_middleware(
    CORSMiddleware,
    allow_origins=[
        "http://localhost:5174",
        "http://127.0.0.1:5174"
    ],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


# AI 질문 요청 데이터
class ChatRequest(BaseModel):
    business_id: int = Field(
        gt=0,
        description="화면에서 선택한 사업자 ID"
    )

    question: str = Field(
        max_length=500,
        description="AI에게 전달할 사용자 질문"
    )


# 서버 상태 확인 API
@app.get(
    "/health",
    summary="서버 상태 확인",
    description="AI Agent 서버의 실행 상태를 확인합니다.",
    tags=["서버 관리"]
)
def health_check():
    return {
        "status": "UP",
        "service": "배합사료 공급제한·출고검증 AI Agent"
    }


# AI 질문 및 답변 API
@app.post(
    "/chat",
    summary="AI 질문 및 답변",
    description="사용자의 질문을 분석하고 실제 DB 데이터를 조회하여 답변합니다.",
    tags=["AI 질의"]
)
def chat(request: ChatRequest):

    # 화면에서 선택한 사업자 ID 추출
    business_id = request.business_id

    # 사용자 질문 추출
    question = request.question

    try:
        # AI Agent 통합 서비스 호출
        result = process_question(business_id, question)

    # Ollama 응답 형식 오류를 안전한 HTTP 502로 변환
    except OllamaResponseError as error:
        raise HTTPException(
            status_code=502,
            detail="AI 응답 형식이 올바르지 않습니다."
        ) from error

    # 잘못된 사용자 입력을 HTTP 400으로 변환
    except ValueError as error:
        raise HTTPException(
            status_code=400,
            detail=str(error)
        ) from error

    # Spring Boot가 반환한 안전한 업무 오류는 상태 코드와 메시지를 유지
    except HTTPError as error:
        response = error.response

        if response is not None and 400 <= response.status_code < 500:
            try:
                message = response.json().get(
                    "message",
                    "업무 데이터를 조회할 수 없습니다."
                )
            except ValueError:
                message = "업무 데이터를 조회할 수 없습니다."

            raise HTTPException(
                status_code=response.status_code,
                detail=message
            ) from error

        raise HTTPException(
            status_code=502,
            detail="업무 데이터 서버 응답이 올바르지 않습니다."
        ) from error

    # Ollama 또는 Spring Boot 통신 오류의 내부 정보를 노출하지 않음
    except RequestException as error:
        raise HTTPException(
            status_code=502,
            detail="AI 업무 지원 서비스에 연결할 수 없습니다."
        ) from error

    # AI 분석 및 조회 결과 반환
    return result
