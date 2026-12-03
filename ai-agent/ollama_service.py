import requests
import json

from action_service import ACTION_SCHEMA, ACTION_DESCRIPTIONS


# Ollama API 주소
OLLAMA_URL = "http://localhost:11434/api/chat"

# 사용할 AI 모델
MODEL_NAME = "gemma3:4b"


# Ollama에 질문을 전달하고 AI 응답 반환
def generate_response(prompt: str) -> str:

    # Ollama API에 POST 요청
    response = requests.post(
        OLLAMA_URL,
        json={
            "model": MODEL_NAME,
            "messages": [
                {
                    "role": "user",
                    "content": prompt
                }
            ],
            "stream": False,
            "options": {
                "temperature": 0
            }
        },
        timeout=120
    )

    # HTTP 오류 확인
    response.raise_for_status()

    # JSON 응답 추출
    result = response.json()

    # AI 답변 반환
    return result["message"]["content"]


# 사용자 질문을 분석하여 Action 선택
def analyze_action(question: str) -> dict:

    # AI에게 전달할 시스템 지침
    system_prompt = f"""
당신은 배합사료 공급제한 및 출고검증 AI Agent입니다.

사용자의 질문을 분석하여 적절한 Action을 선택하세요.

사용 가능한 Action:
{json.dumps(ACTION_DESCRIPTIONS, ensure_ascii=False)}

규칙:
1. 질문이 허용된 8개 Action 중 하나에 해당하면 supported를 true로 설정하세요.
2. 질문이 허용된 8개 Action으로 처리할 수 없으면 supported를 false로 설정하세요.
3. supported가 true이면 질문의 의도에 가장 적합한 Action을 선택하세요.
4. supported가 false이면 action은 null로 설정하세요.
5. 상품 조회, Lot 조회, 재고 조회, 재고 이동 조회, 출고 조회, 출고 품목 조회, 출고 사전 검증만 허용됩니다.
6. 출고 확정, 상품 또는 Lot의 제한 등록·변경·해제 등 데이터를 변경하는 요청은 허용하지 않습니다.
7. shipment_id가 필요한 Action이면 질문에서 출고 ID를 추출하세요.
8. shipment_id가 필요하지 않으면 null을 사용하세요.
9. 질문에 없는 숫자를 shipment_id로 추측하지 마세요.
10. 사업자 ID는 분석하거나 결정하지 마세요.
11. 설명이나 다른 문장을 추가하지 말고 JSON으로만 응답하세요.
"""

    # Ollama API에 Action 분석 요청
    response = requests.post(
        OLLAMA_URL,
        json={
            "model": MODEL_NAME,
            "messages": [
                {
                    "role": "system",
                    "content": system_prompt
                },
                {
                    "role": "user",
                    "content": question
                }
            ],
            "format": ACTION_SCHEMA,
            "stream": False,
            "options": {
                "temperature": 0
            }
        },
        timeout=120
    )

    # HTTP 오류 확인
    response.raise_for_status()

    # Ollama 응답 추출
    result = response.json()

    # AI가 생성한 JSON 문자열 추출
    content = result["message"]["content"]

    # JSON 문자열을 Python 딕셔너리로 변환
    action_data = json.loads(content)

    # Action 분석 결과 반환
    return action_data