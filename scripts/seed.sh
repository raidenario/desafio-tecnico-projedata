#!/bin/bash

BASE_URL="${API_URL:-http://localhost:8080}"

echo "============================================"
echo "  POPULAR BANCO DE DADOS"
echo "  Endpoint: $BASE_URL"
echo "============================================"
echo ""

create_material() {
    local name=$1
    local qty=$2
    local response
    response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/api/raw-materials" \
        -H "Content-Type: application/json" \
        -d "{\"name\": \"$name\", \"stockQuantity\": $qty}")
    local code=$(echo "$response" | tail -1)
    local body=$(echo "$response" | sed '$d')
    if [ "$code" -ge 200 ] && [ "$code" -lt 300 ]; then
        local id=$(echo "$body" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)
        echo "  Criando matéria-prima: $name ($qty)... OK (ID: $id)" >&2
        echo "$id"
    else
        echo "  Criando matéria-prima: $name ($qty)... ERRO ($code)" >&2
        echo ""
    fi
}

create_product() {
    local name=$1
    local value=$2
    local response
    response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/api/products" \
        -H "Content-Type: application/json" \
        -d "{\"name\": \"$name\", \"value\": $value, \"rawMaterials\": []}")
    local code=$(echo "$response" | tail -1)
    local body=$(echo "$response" | sed '$d')
    if [ "$code" -ge 200 ] && [ "$code" -lt 300 ]; then
        local id=$(echo "$body" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)
        echo "  Criando produto: $name (R$ $value)... OK (ID: $id)" >&2
        echo "$id"
    else
        echo "  Criando produto: $name (R$ $value)... ERRO ($code)" >&2
        echo ""
    fi
}

add_material_to_product() {
    local product_id=$1
    local material_id=$2
    local qty=$3
    echo -n "    Associando material $material_id ao produto $product_id (qtd: $qty)... "
    local code
    code=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$BASE_URL/api/products/$product_id/raw-materials" \
        -H "Content-Type: application/json" \
        -d "{\"rawMaterialId\": $material_id, \"quantity\": $qty}")
    if [ "$code" -ge 200 ] && [ "$code" -lt 300 ]; then
        echo "OK"
    else
        echo "ERRO ($code)"
    fi
}

echo "[1/3] Criando matérias-primas..."
echo "--------------------------------------------"
M1=$(create_material "Chapa de Aço Carbono 2mm" 1500.00)
M2=$(create_material "Tubo de Alumínio 50mm" 850.50)
M3=$(create_material "Parafuso Sextavado M8" 5000.00)
M4=$(create_material "Cabo de Cobre 2.5mm (Metros)" 2000.00)
M5=$(create_material "Tinta Epóxi Branca (Litros)" 120.00)
M6=$(create_material "Motor Monofásico 1/2 HP" 10.00)
M7=$(create_material "Rolamento 6204" 30.00)
M8=$(create_material "Borracha de Vedação (Metros)" 350.00)
M9=$(create_material "Disjuntor 10A" 40.00)
M10=$(create_material "Conector Sindal" 400.00)
echo ""

echo "[2/3] Criando produtos..."
echo "--------------------------------------------"
P1=$(create_product "Painel Elétrico Padrão" 1250.00)
P2=$(create_product "Gabinete Metálico 800x600" 850.50)
P3=$(create_product "Bancada de Trabalho 2m" 1500.00)
P4=$(create_product "Esteira Transportadora 3m" 5400.00)
P5=$(create_product "Suporte de Parede Articulado" 120.00)
echo ""

echo "[3/3] Associando matérias-primas aos produtos..."
echo "--------------------------------------------"

echo "  Painel Elétrico Padrão:"
add_material_to_product "$P1" "$M1" 2.5
add_material_to_product "$P1" "$M4" 15.0
add_material_to_product "$P1" "$M9" 4.0
add_material_to_product "$P1" "$M10" 10.0

echo "  Gabinete Metálico:"
add_material_to_product "$P2" "$M1" 4.0
add_material_to_product "$P2" "$M5" 0.5
add_material_to_product "$P2" "$M3" 16.0
add_material_to_product "$P2" "$M8" 2.5

echo "  Bancada de Trabalho:"
add_material_to_product "$P3" "$M1" 6.0
add_material_to_product "$P3" "$M3" 24.0
add_material_to_product "$P3" "$M5" 1.0

echo "  Esteira Transportadora:"
add_material_to_product "$P4" "$M6" 1.0
add_material_to_product "$P4" "$M7" 8.0
add_material_to_product "$P4" "$M1" 15.0

echo "  Suporte de Parede:"
add_material_to_product "$P5" "$M2" 1.2
add_material_to_product "$P5" "$M3" 8.0
echo ""

echo "============================================"
echo "  DADOS POPULADOS COM SUCESSO"
echo "============================================"
