
#!/usr/bin/env bash
set -euo pipefail

# ==========================================
# Configuration
# ==========================================

VENV_DIR=".venv"
DATA_DIR="./chroma_data"
PORT=8000

echo "=========================================="
echo "       CHROMADB - STARTUP SCRIPT"
echo "=========================================="

# ==========================================
# 1. Verification de Python
# ==========================================

echo ""
echo "=== 1. Verification de Python et pip ==="

# Priorite au Python de l'environnement virtuel
if [ -f "$VENV_DIR/Scripts/python.exe" ]; then
    PYTHON_BIN="$VENV_DIR/Scripts/python.exe"

elif [ -f "$VENV_DIR/bin/python" ]; then
    PYTHON_BIN="$VENV_DIR/bin/python"

elif command -v python3 >/dev/null 2>&1; then
    PYTHON_BIN="python3"

elif command -v python >/dev/null 2>&1; then
    PYTHON_BIN="python"

else
    echo "Erreur : Python est introuvable."
    echo "Installe Python ou ajoute-le au PATH."
    exit 1
fi

"$PYTHON_BIN" --version
"$PYTHON_BIN" -m pip --version

# ==========================================
# 2. Creation de l'environnement virtuel
# ==========================================

echo ""
echo "=== 2. Creation / verification de l'environnement virtuel ==="

if [ ! -d "$VENV_DIR" ]; then
    echo "Creation de $VENV_DIR..."
    "$PYTHON_BIN" -m venv "$VENV_DIR"
else
    echo "Environnement virtuel deja present."
fi

# ==========================================
# 3. Detection du Python et ChromaDB
# ==========================================

echo ""
echo "=== 3. Configuration de l'environnement ==="

if [ -f "$VENV_DIR/Scripts/python.exe" ]; then
    VENV_PY="$VENV_DIR/Scripts/python.exe"
    VENV_CHROMA="$VENV_DIR/Scripts/chroma.exe"

elif [ -f "$VENV_DIR/bin/python" ]; then
    VENV_PY="$VENV_DIR/bin/python"
    VENV_CHROMA="$VENV_DIR/bin/chroma"

else
    echo "Erreur : Python introuvable dans $VENV_DIR."
    exit 1
fi

"$VENV_PY" --version

# ==========================================
# 4. Installation de ChromaDB
# ==========================================

echo ""
echo "=== 4. Installation / verification de ChromaDB ==="

"$VENV_PY" -m pip install --upgrade pip
"$VENV_PY" -m pip install chromadb

# ==========================================
# 5. Verification de ChromaDB
# ==========================================

echo ""
echo "=== 5. Verification de ChromaDB ==="

if [ ! -f "$VENV_CHROMA" ]; then
    echo "Erreur : Executable Chroma introuvable."
    exit 1
fi

"$VENV_CHROMA" --version || true

# ==========================================
# 6. Preparation des donnees
# ==========================================

echo ""
echo "=== 6. Preparation du dossier de donnees ==="

mkdir -p "$DATA_DIR"

echo "Dossier : $DATA_DIR"

# ==========================================
# 7. Lancement du serveur ChromaDB
# ==========================================

echo ""
echo "=== 7. Lancement de ChromaDB ==="

echo "URL       : http://localhost:$PORT"
echo "Data      : $DATA_DIR"
echo "Python    : $VENV_PY"
echo ""
echo "Appuyez sur Ctrl + C pour arreter le serveur."
echo "=========================================="

"$VENV_CHROMA" run --path "$DATA_DIR" --port "$PORT"
