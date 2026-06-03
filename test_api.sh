#!/bin/bash

# ============================================================
# TESTING SCRIPT - Multi-National Payment Gateway
# ============================================================

BASE_URL="http://localhost:8080/api/payments"
ECHO_COLOR='\033[0;36m'
SUCCESS_COLOR='\033[0;32m'
ERROR_COLOR='\033[0;31m'
NC='\033[0m' # No Color

echo -e "${ECHO_COLOR}========================================${NC}"
echo -e "${ECHO_COLOR}Multi-National Payment Gateway Test${NC}"
echo -e "${ECHO_COLOR}========================================${NC}\n"

# Test 1: Thanh toán nội địa (Không yêu cầu bảo mật)
echo -e "${ECHO_COLOR}[TEST 1] Thanh toán nội địa - Không yêu cầu bảo mật${NC}"
echo "Command:"
echo "curl -X POST $BASE_URL/domestic -H 'Content-Type: application/json' -d '{\"amount\": 500000, \"currency\": \"VND\"}'"
echo ""
curl -X POST $BASE_URL/domestic \
  -H "Content-Type: application/json" \
  -d '{"amount": 500000, "currency": "VND"}' \
  | python -m json.tool
echo -e "\n${SUCCESS_COLOR}✓ Test 1 hoàn tất${NC}\n"

# Test 2a: Thanh toán quốc tế - Với OTP hợp lệ
echo -e "${ECHO_COLOR}[TEST 2a] Thanh toán quốc tế - Với OTP hợp lệ (123456)${NC}"
echo "Command:"
echo "curl -X POST $BASE_URL/international -H 'X-OTP: 123456' -H 'Content-Type: application/json' -d '{\"amount\": 200, \"currency\": \"USD\"}'"
echo ""
curl -X POST $BASE_URL/international \
  -H "Content-Type: application/json" \
  -H "X-OTP: 123456" \
  -d '{"amount": 200, "currency": "USD"}' \
  | python -m json.tool
echo -e "\n${SUCCESS_COLOR}✓ Test 2a hoàn tất${NC}\n"

# Test 2b: Thanh toán quốc tế - Không có Header X-OTP
echo -e "${ECHO_COLOR}[TEST 2b] Thanh toán quốc tế - Không có Header X-OTP (Lỗi 401)${NC}"
echo "Command:"
echo "curl -X POST $BASE_URL/international -H 'Content-Type: application/json' -d '{\"amount\": 200, \"currency\": \"USD\"}'"
echo ""
curl -X POST $BASE_URL/international \
  -H "Content-Type: application/json" \
  -d '{"amount": 200, "currency": "USD"}' \
  | python -m json.tool
echo -e "\n${ERROR_COLOR}✗ Test 2b hoàn tất - Kỳ vọng lỗi 401${NC}\n"

# Test 2c: Thanh toán quốc tế - OTP không khớp
echo -e "${ECHO_COLOR}[TEST 2c] Thanh toán quốc tế - OTP không khớp (Lỗi 401)${NC}"
echo "Command:"
echo "curl -X POST $BASE_URL/international -H 'X-OTP: 999999' -H 'Content-Type: application/json' -d '{\"amount\": 200, \"currency\": \"USD\"}'"
echo ""
curl -X POST $BASE_URL/international \
  -H "Content-Type: application/json" \
  -H "X-OTP: 999999" \
  -d '{"amount": 200, "currency": "USD"}' \
  | python -m json.tool
echo -e "\n${ERROR_COLOR}✗ Test 2c hoàn tất - Kỳ vọng lỗi 401${NC}\n"

# Test 3a: Hoàn tiền - Với quyền MANAGER
echo -e "${ECHO_COLOR}[TEST 3a] Hoàn tiền - Với quyền MANAGER${NC}"
echo "Command:"
echo "curl -X POST $BASE_URL/refund -H 'X-Role: MANAGER' -H 'Content-Type: application/json' -d '{\"transactionCode\": \"TXN123456\", \"amount\": 100}'"
echo ""
curl -X POST $BASE_URL/refund \
  -H "Content-Type: application/json" \
  -H "X-Role: MANAGER" \
  -d '{"transactionCode": "TXN123456", "amount": 100}' \
  | python -m json.tool
echo -e "\n${SUCCESS_COLOR}✓ Test 3a hoàn tất${NC}\n"

# Test 3b: Hoàn tiền - Không có Header X-Role
echo -e "${ECHO_COLOR}[TEST 3b] Hoàn tiền - Không có Header X-Role (Lỗi 403)${NC}"
echo "Command:"
echo "curl -X POST $BASE_URL/refund -H 'Content-Type: application/json' -d '{\"transactionCode\": \"TXN123456\", \"amount\": 100}'"
echo ""
curl -X POST $BASE_URL/refund \
  -H "Content-Type: application/json" \
  -d '{"transactionCode": "TXN123456", "amount": 100}' \
  | python -m json.tool
echo -e "\n${ERROR_COLOR}✗ Test 3b hoàn tất - Kỳ vọng lỗi 403${NC}\n"

# Test 3c: Hoàn tiền - Role không phải MANAGER
echo -e "${ECHO_COLOR}[TEST 3c] Hoàn tiền - Role không phải MANAGER (Lỗi 403)${NC}"
echo "Command:"
echo "curl -X POST $BASE_URL/refund -H 'X-Role: USER' -H 'Content-Type: application/json' -d '{\"transactionCode\": \"TXN123456\", \"amount\": 100}'"
echo ""
curl -X POST $BASE_URL/refund \
  -H "Content-Type: application/json" \
  -H "X-Role: USER" \
  -d '{"transactionCode": "TXN123456", "amount": 100}' \
  | python -m json.tool
echo -e "\n${ERROR_COLOR}✗ Test 3c hoàn tất - Kỳ vọng lỗi 403${NC}\n"

# Test 3d: Hoàn tiền - transactionCode không hợp lệ (SQL Injection attempt)
echo -e "${ECHO_COLOR}[TEST 3d] Hoàn tiền - transactionCode không hợp lệ (SQL Injection) - Lỗi 400${NC}"
echo "Command:"
echo "curl -X POST $BASE_URL/refund -H 'X-Role: MANAGER' -H 'Content-Type: application/json' -d '{\"transactionCode\": \"TXN999' OR '1'='1\", \"amount\": 100}'"
echo ""
curl -X POST $BASE_URL/refund \
  -H "Content-Type: application/json" \
  -H "X-Role: MANAGER" \
  -d "{\"transactionCode\": \"TXN999' OR '1'='1\", \"amount\": 100}" \
  | python -m json.tool
echo -e "\n${ERROR_COLOR}✗ Test 3d hoàn tất - Kỳ vọng lỗi 400 (Validation Error)${NC}\n"

# Test 3e: Hoàn tiền - transactionCode không theo định dạng TXN
echo -e "${ECHO_COLOR}[TEST 3e] Hoàn tiền - transactionCode không theo định dạng TXN - Lỗi 400${NC}"
echo "Command:"
echo "curl -X POST $BASE_URL/refund -H 'X-Role: MANAGER' -H 'Content-Type: application/json' -d '{\"transactionCode\": \"INVALID\", \"amount\": 100}'"
echo ""
curl -X POST $BASE_URL/refund \
  -H "Content-Type: application/json" \
  -H "X-Role: MANAGER" \
  -d '{"transactionCode": "INVALID", "amount": 100}' \
  | python -m json.tool
echo -e "\n${ERROR_COLOR}✗ Test 3e hoàn tất - Kỳ vọng lỗi 400 (Validation Error)${NC}\n"

echo -e "${ECHO_COLOR}========================================${NC}"
echo -e "${ECHO_COLOR}Tất cả test đã hoàn tất${NC}"
echo -e "${ECHO_COLOR}========================================${NC}"
