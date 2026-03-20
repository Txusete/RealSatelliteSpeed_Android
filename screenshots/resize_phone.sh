#!/bin/bash
# Redimensiona screenshots a les mides de Phone requerides per Google Play Store
# Ús: posa els screenshots originals a Original/ i executa aquest script

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
INPUT_DIR="$SCRIPT_DIR/"
OUTPUT_DIR="$SCRIPT_DIR/resized"

mkdir -p "$OUTPUT_DIR"

# Google Play Store phone screenshot sizes + feature graphic
SIZES=(
    "phone_16x9_1080x1920  1080 1920"
    "phone_9x16_1080x1920  1080 1920"
    "feature_graphic_1024x500 1024 500"
)

for INPUT_FILE in "$INPUT_DIR"/*.png "$INPUT_DIR"/*.jpg; do
    [ -f "$INPUT_FILE" ] || continue
    EXT="${INPUT_FILE##*.}"
    FILENAME=$(basename "$INPUT_FILE" ".$EXT")

    echo "📸 Processing: $FILENAME.$EXT"

    for SIZE_ENTRY in "${SIZES[@]}"; do
        NAME=$(echo "$SIZE_ENTRY" | awk '{print $1}')
        WIDTH=$(echo "$SIZE_ENTRY" | awk '{print $2}')
        HEIGHT=$(echo "$SIZE_ENTRY" | awk '{print $3}')

        OUTPUT_FILE="$OUTPUT_DIR/${FILENAME}_${NAME}.png"
        sips -z "$HEIGHT" "$WIDTH" "$INPUT_FILE" --out "$OUTPUT_FILE" > /dev/null 2>&1
        echo "   ✅ ${NAME} → ${WIDTH}x${HEIGHT}px"
    done
done

echo ""
echo "✅ Done! Phone screenshots saved to: $OUTPUT_DIR"

