import requests

# Spring Boot 서버 주소
SPRING_BOOT_URL = "http://localhost:8088"

# API 요청 대기 시간
TIMEOUT = 10


# GET 요청 공통 함수
def get_api(endpoint: str):

    # Spring Boot API 호출
    response = requests.get(
        f"{SPRING_BOOT_URL}{endpoint}",
        timeout=TIMEOUT
    )

    # HTTP 오류 확인
    response.raise_for_status()

    # JSON 데이터 반환
    return response.json()


# POST 요청 공통 함수
def post_api(endpoint: str):

    # Spring Boot API 호출
    response = requests.post(
        f"{SPRING_BOOT_URL}{endpoint}",
        timeout=TIMEOUT
    )

    # HTTP 오류 확인
    response.raise_for_status()

    # JSON 데이터 반환
    return response.json()


# 사업자 목록 조회
def get_businesses():
    return get_api("/api/businesses")


# 상품 목록 조회
def get_products(business_id: int):
    return get_api(f"/api/businesses/{business_id}/products")


# Lot 목록 조회
def get_lots(business_id: int):
    return get_api(f"/api/businesses/{business_id}/lots")


# 재고 현황 조회
def get_stock_balances(business_id: int):
    return get_api(f"/api/businesses/{business_id}/stock-balances")


# 재고 이동 내역 조회
def get_stock_movements(business_id: int):
    return get_api(f"/api/businesses/{business_id}/stock-movements")


# 출고 목록 조회
def get_shipments(business_id: int):
    return get_api(f"/api/businesses/{business_id}/shipments")


# 출고 상세 조회
def get_shipment(business_id: int, shipment_id: int):
    return get_api(
        f"/api/businesses/{business_id}/shipments/{shipment_id}"
    )


# 출고 품목 조회
def get_shipment_items(business_id: int, shipment_id: int):
    return get_api(
        f"/api/businesses/{business_id}/shipments/{shipment_id}/items"
    )


# 출고 사전 검증
def validate_shipment(business_id: int, shipment_id: int):
    return post_api(
        f"/api/businesses/{business_id}/shipments/{shipment_id}/validate"
    )