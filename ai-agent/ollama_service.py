import requests
import json

from action_service import ACTION_SCHEMA, ACTION_DESCRIPTIONS


# Ollama 응답 형식 오류를 사용자 입력 오류와 구분
class OllamaResponseError(Exception):
    pass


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

    try:
        # JSON 응답 및 AI 답변 구조 검증
        result = response.json()
        content = result["message"]["content"]

        if not isinstance(content, str) or not content.strip():
            raise OllamaResponseError
    except (ValueError, KeyError, TypeError) as error:
        raise OllamaResponseError from error

    # AI 답변 반환
    return content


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
12. GET_SHIPMENT는 특정 출고의 상태 필드를 포함한 상세 정보를 단순 조회하는 Action입니다.
13. VALIDATE_SHIPMENT는 특정 출고가 업무 규칙상 실제로 출고 가능한지 사전 검증하는 Action입니다.
14. 질문에 '상태'라는 단어가 있어도 출고 가능 여부, 출고할 수 있는지, 출고해도 되는지 또는 검증 통과 여부를 묻는 의도라면 GET_SHIPMENT가 아니라 VALIDATE_SHIPMENT를 선택하세요.
15. 다음 의도 구분 예시를 따르세요.
    - "출고 번호 40003의 정보를 알려줘." -> GET_SHIPMENT
    - "출고 번호 40003의 상태를 알려줘." -> GET_SHIPMENT
    - "출고 번호 40003의 품목을 알려줘." -> GET_SHIPMENT_ITEMS
    - "출고 번호 40003은 출고 가능한 상태야?" -> VALIDATE_SHIPMENT
    - "출고 번호 12345를 출고해도 돼?" -> VALIDATE_SHIPMENT
16. 예시에 있는 출고 ID는 분류 예시일 뿐이며, 실제 shipment_id는 사용자 질문에서 추출하세요.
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

    try:
        # Ollama 응답 및 Action JSON 구조 추출
        result = response.json()
        content = result["message"]["content"]
        action_data = json.loads(content)

        if not isinstance(action_data, dict):
            raise OllamaResponseError

        if set(action_data.keys()) != {
            "supported",
            "action",
            "shipment_id"
        }:
            raise OllamaResponseError

        supported = action_data["supported"]
        action = action_data["action"]
        shipment_id = action_data["shipment_id"]

        if not isinstance(supported, bool):
            raise OllamaResponseError

        if action is not None and action not in ACTION_DESCRIPTIONS:
            raise OllamaResponseError

        if (
                shipment_id is not None
                and (
                    isinstance(shipment_id, bool)
                    or not isinstance(shipment_id, int)
                )
        ):
            raise OllamaResponseError
    except (ValueError, KeyError, TypeError) as error:
        raise OllamaResponseError from error

    # Action 분석 결과 반환
    return action_data
