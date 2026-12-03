import json

from spring_service import (
    get_products,
    get_lots,
    get_stock_balances,
    get_stock_movements,
    get_shipments,
    get_shipment,
    get_shipment_items,
    validate_shipment
)


# AI Agent에서 사용할 Action 목록
ACTIONS = [
    "GET_PRODUCTS",
    "GET_LOTS",
    "GET_STOCK_BALANCES",
    "GET_STOCK_MOVEMENTS",
    "GET_SHIPMENTS",
    "GET_SHIPMENT",
    "GET_SHIPMENT_ITEMS",
    "VALIDATE_SHIPMENT"
]


# Action별 설명
ACTION_DESCRIPTIONS = {
    "GET_PRODUCTS": "사업자의 상품 목록 조회",
    "GET_LOTS": "사업자의 Lot 목록 조회",
    "GET_STOCK_BALANCES": "사업자의 Lot별 가용 재고 현황 조회",
    "GET_STOCK_MOVEMENTS": "사업자의 재고 이동 내역 조회",
    "GET_SHIPMENTS": "사업자의 출고 목록 조회",
    "GET_SHIPMENT": "특정 출고의 상세 정보 조회",
    "GET_SHIPMENT_ITEMS": "특정 출고의 품목 목록 조회",
    "VALIDATE_SHIPMENT": "특정 출고의 사전 검증"
}


# Action 이름 유효성 검사
def is_valid_action(action: str) -> bool:
    return action in ACTIONS


# Ollama AI 응답에 사용할 JSON Schema
ACTION_SCHEMA = {
    "type": "object",
    "properties": {
        "supported": {
            "type": "boolean"
        },
        "action": {
            "anyOf": [
                {
                    "type": "string",
                    "enum": ACTIONS
                },
                {
                    "type": "null"
                }
            ]
        },
        "shipment_id": {
            "anyOf": [
                {"type": "integer"},
                {"type": "null"}
            ]
        }
    },
    "required": [
        "supported",
        "action",
        "shipment_id"
    ],
    "additionalProperties": False
}


# Action 실행 함수
def execute_action(action_data: dict):

    # AI 분석 결과에서 값 추출
    action = action_data.get("action")
    business_id = action_data.get("business_id")
    shipment_id = action_data.get("shipment_id")

    # Action 이름 검증
    if not is_valid_action(action):
        raise ValueError("허용되지 않은 Action입니다.")

    # 사업자 ID 검증
    if (
            isinstance(business_id, bool)
            or not isinstance(business_id, int)
            or business_id <= 0
    ):
        raise ValueError("올바른 사업자 ID가 필요합니다.")

    # Action별 실행 함수 연결
    action_functions = {
        "GET_PRODUCTS": get_products,
        "GET_LOTS": get_lots,
        "GET_STOCK_BALANCES": get_stock_balances,
        "GET_STOCK_MOVEMENTS": get_stock_movements,
        "GET_SHIPMENTS": get_shipments
    }

    # 출고 ID가 필요한 Action 처리
    if action in [
        "GET_SHIPMENT",
        "GET_SHIPMENT_ITEMS",
        "VALIDATE_SHIPMENT"
    ]:

        # 출고 ID 검증
        if (
                isinstance(shipment_id, bool)
                or not isinstance(shipment_id, int)
                or shipment_id <= 0
        ):
            raise ValueError("올바른 출고 ID가 필요합니다.")

        # 출고 상세 조회
        if action == "GET_SHIPMENT":
            return get_shipment(business_id, shipment_id)

        # 출고 품목 조회
        if action == "GET_SHIPMENT_ITEMS":
            return get_shipment_items(business_id, shipment_id)

        # 출고 사전 검증
        if action == "VALIDATE_SHIPMENT":
            return validate_shipment(business_id, shipment_id)

    # 일반 조회 Action 실행
    return action_functions[action](business_id)


# 사용자 질문 통합 처리 함수
def process_question(business_id: int, question: str):

    # 화면에서 전달받은 사업자 ID 검증
    if (
            isinstance(business_id, bool)
            or not isinstance(business_id, int)
            or business_id <= 0
    ):
        raise ValueError("올바른 사업자 ID가 필요합니다.")

    # 질문 입력값 검증
    if not isinstance(question, str) or not question.strip():
        raise ValueError("질문을 입력해주세요.")

    # Ollama 함수 호출
    from ollama_service import analyze_action, generate_response

    # AI가 질문을 분석하여 Action 선택
    action_data = analyze_action(question)

    # 화면에서 선택한 사업자 ID를 Action 실행 정보에 추가
    action_data["business_id"] = business_id

    # 지원하지 않는 요청 차단
    if action_data.get("supported") is not True:
        return {
            "question": question,
            "action": None,
            "business_id": business_id,
            "shipment_id": action_data.get("shipment_id"),
            "result": None,
            "answer": "지원하지 않는 요청입니다. 조회 및 출고 사전 검증 기능만 사용할 수 있습니다."
        }

    # 선택된 Action 실행
    result = execute_action(action_data)

    # 실제 조회 결과를 JSON 문자열로 변환
    result_json = json.dumps(
        result,
        ensure_ascii=False,
        indent=2
    )

    # 자연어 답변 생성을 위한 프롬프트
    answer_prompt = f"""
당신은 배합사료 공급제한 및 출고검증 AI Agent입니다.

사용자의 질문과 실제 데이터 조회 결과를 바탕으로
정확하고 이해하기 쉬운 한국어 답변을 작성하세요.

[사용자 질문]
{question}

[실행된 Action]
{action_data["action"]}

[실제 데이터 조회 결과]
{result_json}

[답변 작성 규칙]
1. 실제 조회 결과에 포함된 정보만 사용하세요.
2. 존재하지 않는 수량이나 정보를 만들어내지 마세요.
3. 수량과 식별 번호를 정확하게 표시하세요.
4. 여러 건의 데이터는 목록이나 표 형태로 정리하세요.
5. 조회 결과가 비어 있으면 데이터가 없다고 안내하세요.
6. 질문과 관계없는 설명은 추가하지 마세요.
7. 한국어로 답변하세요.
8. product_id는 "상품 ID"라고 표현하세요.
9. lot_id는 "Lot ID"라고 표현하세요.
10. available_quantity는 "가용 재고"라고 표현하세요.
11. "제품 ID", "배치 ID"라는 표현은 사용하지 마세요.
"""

    # Ollama를 이용하여 자연어 답변 생성
    answer = generate_response(answer_prompt)

    # 최종 결과 반환
    return {
        "question": question,
        "action": action_data["action"],
        "business_id": business_id,
        "shipment_id": action_data["shipment_id"],
        "result": result,
        "answer": answer
    }