#!/usr/bin/env bash
#
# setup-cline-omniroute.sh
#
# Automatically installs Cline CLI (if missing) and configures it to use
# OmniRoute as its provider, with one switchable profile per model.
#
# Usage:
#   chmod +x setup-cline-omniroute.sh
#   ./setup-cline-omniroute.sh
#
# Optional env overrides:
#   OMNIROUTE_API_KEY   (default: the key baked in below)
#   OMNIROUTE_BASE_URL  (default: http://localhost:20128/v1)
#   DEFAULT_MODEL_LABEL (default: auto-coding)

set -euo pipefail

API_KEY="${OMNIROUTE_API_KEY:-sk-faa09f665f7f934e-3ebc42-03893366}"
BASE_URL="${OMNIROUTE_BASE_URL:-http://localhost:20128/v1}"
DEFAULT_MODEL_LABEL="${DEFAULT_MODEL_LABEL:-auto-coding}"

echo "==> Checking prerequisites"

# 1. Check Node.js version
if ! command -v node >/dev/null 2>&1; then
  echo "ERROR: Node.js is not installed. Install Node 20+ from https://nodejs.org and re-run this script."
  exit 1
fi
NODE_MAJOR="$(node -v | sed -E 's/^v([0-9]+).*/\1/')"
if [ "$NODE_MAJOR" -lt 20 ]; then
  echo "ERROR: Node.js 20+ required, found $(node -v)."
  exit 1
fi
echo "    Node $(node -v) OK"

# 2. Check OmniRoute is reachable before doing anything else
echo "==> Checking OmniRoute is reachable at $BASE_URL"
if ! curl -sf "$BASE_URL/models" -H "Authorization: Bearer $API_KEY" -o /tmp/omniroute-models.json; then
  echo "ERROR: Could not reach OmniRoute at $BASE_URL/models."
  echo "       Make sure the OmniRoute server is running (e.g. 'omniroute') and the API key is correct."
  exit 1
fi
echo "    OmniRoute reachable, $(node -e "console.log(JSON.parse(require('fs').readFileSync('/tmp/omniroute-models.json')).data.length)") models visible"

# 3. Install Cline CLI if missing
if ! command -v cline >/dev/null 2>&1; then
  echo "==> Cline CLI not found, installing..."
  npm install -g --allow-scripts=cline,protobufjs cline
else
  echo "==> Cline CLI already installed ($(cline version 2>/dev/null || echo 'version check skipped'))"
fi

# 4. macOS-only: fix known code-signing SIGKILL issue on fresh installs
if [[ "$(uname)" == "Darwin" ]]; then
  CLINE_BIN="$(npm root -g)/cline/bin/.cline"
  if [ -f "$CLINE_BIN" ]; then
    echo "==> Re-signing Cline binary (macOS Gatekeeper workaround)"
    xattr -cr "$CLINE_BIN" 2>/dev/null || true
    codesign --force --deep --sign - "$CLINE_BIN" 2>/dev/null || true
  fi
fi

# 5. Define model catalog (label -> OmniRoute model id)
# Portable "label|model" list: macOS ships bash 3.2 (no associative arrays)
MODELS_LIST="
auto|auto/smart
auto-coding|auto/coding
auto-fast|auto/fast
auto-cheap|auto/cheap
deepseek-flash|cfp/deepseek-ai/deepseek-v4-flash-0731
deepseek-pro|cfp/deepseek-ai/deepseek-v4-pro-0813
glm-flash|auto/glm
gemini-flash|gemini/gemini-3.1-flash-lite
gemini-flash-preview|gemini/gemini-3-flash-preview
claude-haiku|kr/claude-haiku-4.5
claude-sonnet|kr/claude-sonnet-4.5
deepseek-3.2|kr/deepseek-3.2
glm-5|kr/glm-5
minimax-m2.5|kr/minimax-m2.5
qwen3-coder|kr/qwen3-coder-next
"

echo "==> Writing a Cline config profile per model"
DEFAULT_MODEL_ID=""
while IFS='|' read -r label model; do
  [ -z "$label" ] && continue
  dir="$HOME/.cline-$label"
  mkdir -p "$dir/data"

  cat > "$dir/data/globalState.json" << EOF
{
  "apiProvider": "openai",
  "openAiBaseUrl": "$BASE_URL",
  "openAiModelId": "$model"
}
EOF

  cat > "$dir/data/secrets.json" << EOF
{
  "openAiApiKey": "$API_KEY"
}
EOF

  echo "    [$label] -> $model  (~/.cline-$label)"
  [ "$label" = "$DEFAULT_MODEL_LABEL" ] && DEFAULT_MODEL_ID="$model"
done << EOF
$MODELS_LIST
EOF

# 6. Set the default ~/.cline profile to the chosen default model
if [ -z "$DEFAULT_MODEL_ID" ]; then
  echo "WARNING: DEFAULT_MODEL_LABEL='$DEFAULT_MODEL_LABEL' not found in catalog, defaulting to 'auto-coding'"
  DEFAULT_MODEL_LABEL="auto-coding"
  DEFAULT_MODEL_ID="auto/coding"
fi
mkdir -p "$HOME/.cline/data"
cp "$HOME/.cline-$DEFAULT_MODEL_LABEL/data/globalState.json" "$HOME/.cline/data/globalState.json"
cp "$HOME/.cline-$DEFAULT_MODEL_LABEL/data/secrets.json" "$HOME/.cline/data/secrets.json"
echo "==> Default 'cline' command set to use: $DEFAULT_MODEL_LABEL ($DEFAULT_MODEL_ID)"

# 7. Smoke test
echo "==> Running smoke test against default profile"
if cline -y "reply with just the word ok" >/tmp/cline-smoke-test.log 2>&1; then
  echo "    Smoke test passed."
else
  echo "WARNING: Smoke test failed. Check /tmp/cline-smoke-test.log for details."
fi

cat << 'EOF'

==> Done.

Default usage (routes through the model set as DEFAULT_MODEL_LABEL):
  cline "your task here"

Use a specific model for one task:
  cline --config ~/.cline-claude-sonnet "your task here"
  cline --config ~/.cline-deepseek-flash "your task here"
  cline --config ~/.cline-auto-coding "your task here"

Full list of profiles created:
  auto, auto-coding, auto-fast, auto-cheap, deepseek-flash, deepseek-pro,
  glm-flash, gemini-flash, gemini-flash-preview, claude-haiku, claude-sonnet,
  deepseek-3.2, glm-5, minimax-m2.5, qwen3-coder

EOF
