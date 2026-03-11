#!/bin/bash

BASE_URL="${API_URL:-http://localhost:8080}"

echo "============================================"
echo "  LIMPAR BANCO DE DADOS"
echo "  Endpoint: $BASE_URL"
echo "============================================"
echo ""

echo "[1/2] Removendo produtos (e suas associações)..."
echo "--------------------------------------------"
PRODUCTS=$(curl -s "$BASE_URL/api/products")
PRODUCT_IDS=$(echo "$PRODUCTS" | grep -o '"id":[0-9]*' | cut -d: -f2)

if [ -z "$PRODUCT_IDS" ]; then
    echo "  Nenhum produto encontrado."
else
    for id in $PRODUCT_IDS; do
        echo -n "  Excluindo produto ID $id... "
        code=$(curl -s -o /dev/null -w "%{http_code}" -X DELETE "$BASE_URL/api/products/$id")
        if [ "$code" -ge 200 ] && [ "$code" -lt 300 ]; then
            echo "OK"
        else
            echo "ERRO ($code)"
        fi
    done
fi
echo ""

echo "[2/2] Removendo matérias-primas..."
echo "--------------------------------------------"
MATERIALS=$(curl -s "$BASE_URL/api/raw-materials")
MATERIAL_IDS=$(echo "$MATERIALS" | grep -o '"id":[0-9]*' | cut -d: -f2)

if [ -z "$MATERIAL_IDS" ]; then
    echo "  Nenhuma matéria-prima encontrada."
else
    for id in $MATERIAL_IDS; do
        echo -n "  Excluindo matéria-prima ID $id... "
        code=$(curl -s -o /dev/null -w "%{http_code}" -X DELETE "$BASE_URL/api/raw-materials/$id")
        if [ "$code" -ge 200 ] && [ "$code" -lt 300 ]; then
            echo "OK"
        else
            echo "ERRO ($code)"
        fi
    done
fi
echo ""

echo "============================================"
echo "  DADOS LIMPOS COM SUCESSO"
echo "============================================"
