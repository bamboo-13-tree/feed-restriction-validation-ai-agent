import json
import logging

from requests import HTTPError, RequestException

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


logger = logging.getLogger("uvicorn.error")


def safe_log_message(error: Exception) -> str:
    if isinstance(error, HTTPError):
        response = error.response
        if response is not None:
            return f"HTTP request failed status={response.status_code}"
        return "HTTP request failed without response"

    if isinstance(error, RequestException):
        return "HTTP communication failed"

    if error.__class__.__name__ == "OllamaResponseError":
        return "Ollama response validation failed"

    if isinstance(error, ValueError):
        return "request validation failed"

    return "unexpected processing error"


def log_stage_failure(stage: str, error: Exception, action=None):
    action_text = f" action={action}" if action is not None else ""
    logger.error(
        "[AI] %s FAIL%s exception=%s message=%s",
        stage,
        action_text,
        error.__class__.__name__,
        safe_log_message(error)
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


def require_field(data: dict, field: str):
    if not isinstance(data, dict) or field not in data:
        raise TypeError(f"Renderer required field is missing: {field}")
    return data[field]


def display_value(value) -> str:
    return "-" if value is None else str(value)


def render_list(title: str, result: list, line_renderer) -> str:
    if not isinstance(result, list):
        raise TypeError("Renderer expected a list response")
    if not result:
        return f"{title}\n\n조회 결과가 없습니다."
    lines = [title, ""]
    lines.extend(line_renderer(item) for item in result)
    return "\n".join(lines)


def render_products(result) -> str:
    return render_list(
        "상품 목록입니다.",
        result,
        lambda item: (
            f"- 상품 ID: {require_field(item, 'product_id')}"
            f" / 상품명: {display_value(require_field(item, 'product_name'))}"
            f" / 상품 코드: {display_value(require_field(item, 'product_code'))}"
            f" / 상태: {display_value(require_field(item, 'status'))}"
            + (
                f" / 제한 사유: {item['restriction_reason']}"
                if require_field(item, "restriction_reason") is not None
                else ""
            )
        )
    )


def render_lots(result) -> str:
    return render_list(
        "Lot 목록입니다.",
        result,
        lambda item: (
            f"- Lot ID: {require_field(item, 'lot_id')}"
            f" / 상품 ID: {require_field(item, 'product_id')}"
            f" / Lot 번호: {display_value(require_field(item, 'lot_number'))}"
            f" / 상태: {display_value(require_field(item, 'status'))}"
            f" / 유통기한: {display_value(require_field(item, 'expiry_date'))}"
        )
    )


def render_stock_balances(result) -> str:
    return render_list(
        "현재 가용 재고입니다.",
        result,
        lambda item: (
            f"- 상품 ID: {require_field(item, 'product_id')}"
            f" / Lot ID: {require_field(item, 'lot_id')}"
            f" / 가용 재고: {require_field(item, 'available_quantity')}"
            f" / 상품 상태: {display_value(require_field(item, 'product_status'))}"
            f" / Lot 상태: {display_value(require_field(item, 'lot_status'))}"
        )
    )


def render_stock_movements(result) -> str:
    return render_list(
        "재고 이동 내역입니다.",
        result,
        lambda item: (
            f"- 이동 ID: {require_field(item, 'movement_id')}"
            f" / 상품 ID: {require_field(item, 'product_id')}"
            f" / Lot ID: {require_field(item, 'lot_id')}"
            f" / 유형: {display_value(require_field(item, 'movement_type'))}"
            f" / 증감 수량: {require_field(item, 'quantity_delta')}"
            f" / 출고 품목 ID: {display_value(require_field(item, 'shipment_item_id'))}"
            f" / 발생 시각: {display_value(require_field(item, 'occurred_at'))}"
        )
    )


def render_shipments(result) -> str:
    return render_list(
        "출고 목록입니다.",
        result,
        lambda item: (
            f"- 출고 ID: {require_field(item, 'shipment_id')}"
            f" / 주문 ID: {require_field(item, 'order_id')}"
            f" / 상태: {display_value(require_field(item, 'status'))}"
            f" / 확정 시각: {display_value(require_field(item, 'confirmed_at'))}"
        )
    )


def render_shipment(result) -> str:
    if not isinstance(result, dict):
        raise TypeError("Shipment Renderer expected an object response")
    return (
        "출고 상세 정보입니다.\n\n"
        f"- 출고 ID: {require_field(result, 'shipment_id')}\n"
        f"- 사업자 ID: {require_field(result, 'business_id')}\n"
        f"- 주문 ID: {require_field(result, 'order_id')}\n"
        f"- 상태: {display_value(require_field(result, 'status'))}\n"
        f"- 확정 시각: {display_value(require_field(result, 'confirmed_at'))}\n"
        f"- 생성 시각: {display_value(require_field(result, 'created_at'))}"
    )


def render_shipment_items(result) -> str:
    return render_list(
        "출고 품목 목록입니다.",
        result,
        lambda item: (
            f"- 출고 품목 ID: {require_field(item, 'shipment_item_id')}"
            f" / 출고 ID: {require_field(item, 'shipment_id')}"
            f" / 상품 ID: {require_field(item, 'product_id')}"
            f" / Lot ID: {require_field(item, 'lot_id')}"
            f" / 수량: {require_field(item, 'quantity')}"
        )
    )


def render_shipment_validation(result) -> str:
    if not isinstance(result, dict):
        raise TypeError("Shipment validation Renderer expected an object response")
    return (
        "출고 사전 검증 결과입니다.\n\n"
        f"- 출고 ID: {require_field(result, 'shipment_id')}\n"
        f"- 검증 결과: {'출고 가능' if require_field(result, 'valid') else '출고 불가'}\n"
        f"- 품목 수: {require_field(result, 'item_count')}\n"
        f"- 메시지: {display_value(require_field(result, 'message'))}"
    )


def render_action_result(action: str, result) -> str:
    renderers = {
        "GET_PRODUCTS": render_products,
        "GET_LOTS": render_lots,
        "GET_STOCK_BALANCES": render_stock_balances,
        "GET_STOCK_MOVEMENTS": render_stock_movements,
        "GET_SHIPMENTS": render_shipments,
        "GET_SHIPMENT": render_shipment,
        "GET_SHIPMENT_ITEMS": render_shipment_items,
        "VALIDATE_SHIPMENT": render_shipment_validation
    }
    if action not in renderers:
        raise ValueError("허용되지 않은 Action입니다.")
    return renderers[action](result)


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
    from ollama_service import analyze_action

    # AI가 질문을 분석하여 Action 선택
    logger.info("[AI] ACTION_ANALYSIS START")
    try:
        action_data = analyze_action(question)
    except Exception as error:
        log_stage_failure("ACTION_ANALYSIS", error)
        raise
    logger.info(
        "[AI] ACTION_ANALYSIS SUCCESS action=%s",
        action_data.get("action")
    )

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
    action = action_data["action"]
    logger.info("[AI] SPRING_ACTION START action=%s", action)
    try:
        result = execute_action(action_data)
    except Exception as error:
        log_stage_failure("SPRING_ACTION", error, action)
        raise
    logger.info("[AI] SPRING_ACTION SUCCESS action=%s", action)

    # 실제 Spring 조회 결과를 결정적인 한국어 형식으로 렌더링
    logger.info("[AI] ANSWER_RENDER START action=%s", action)
    try:
        answer = render_action_result(action, result)
    except Exception as error:
        log_stage_failure("ANSWER_RENDER", error, action)
        raise
    logger.info("[AI] ANSWER_RENDER SUCCESS action=%s", action)

    # 최종 결과 반환
    return {
        "question": question,
        "action": action_data["action"],
        "business_id": business_id,
        "shipment_id": action_data["shipment_id"],
        "result": result,
        "answer": answer
    }
