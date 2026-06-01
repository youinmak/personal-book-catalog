#!/usr/bin/env bash
set -euo pipefail

check_tool() {
  if ! command -v "$1" &> /dev/null; then
    echo "Error: $1 is not installed."
    exit 1
  fi
}

check_tool "curl"
check_tool "ssh-keygen"

usage() {
  cat <<'USAGE'
Usage: scripts/prepare-local.sh [--project-id <id>] [--ssh-username <user>] [--ssh-key-file <path>] [--ssh-cidr <cidr>] [--force]

Creates a local SSH key if needed and writes terraform.tfvars for this Mac.

Defaults:
  --ssh-username  current local user
  --ssh-key-file  ~/.ssh/personal-book-catalog-gcp
  --ssh-cidr      detected public IPv4 /32
USAGE
}

expand_path() {
  local path="$1"

  case "${path}" in
    "~")
      echo "${HOME}"
      ;;
    "~/"*)
      echo "${HOME}/${path#~/}"
      ;;
    *)
      echo "${path}"
      ;;
  esac
}

PROJECT_ID="${PERSONAL_GCP_PROJECT_ID:-}"
SSH_USERNAME="${GCP_SSH_USERNAME:-$(whoami)}"
SSH_KEY_FILE="${GCP_SSH_KEY_FILE:-${HOME}/.ssh/personal-book-catalog-gcp}"
SSH_CIDR=""
FORCE="false"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
INFRA_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"

while [[ $# -gt 0 ]]; do
  case "$1" in
    --project-id)
      if [[ $# -lt 2 ]]; then
        echo "--project-id requires a value."
        exit 1
      fi
      PROJECT_ID="$2"
      shift
      ;;
    --ssh-username)
      if [[ $# -lt 2 ]]; then
        echo "--ssh-username requires a value."
        exit 1
      fi
      SSH_USERNAME="$2"
      shift
      ;;
    --ssh-key-file)
      if [[ $# -lt 2 ]]; then
        echo "--ssh-key-file requires a value."
        exit 1
      fi
      SSH_KEY_FILE="$2"
      shift
      ;;
    --ssh-cidr)
      if [[ $# -lt 2 ]]; then
        echo "--ssh-cidr requires a value."
        exit 1
      fi
      SSH_CIDR="$2"
      shift
      ;;
    --force)
      FORCE="true"
      ;;
    -h|--help)
      usage
      exit 0
      ;;
    *)
      echo "Unknown argument: $1"
      usage
      exit 1
      ;;
  esac
  shift
done

if [[ -z "${PROJECT_ID}" ]]; then
  echo "Set PERSONAL_GCP_PROJECT_ID or pass --project-id."
  exit 1
fi

SSH_KEY_FILE="$(expand_path "${SSH_KEY_FILE}")"
SSH_PUBLIC_KEY_FILE="${SSH_KEY_FILE}.pub"
TFVARS_FILE="${INFRA_DIR}/terraform.tfvars"

if [[ -f "${TFVARS_FILE}" && "${FORCE}" != "true" ]]; then
  echo "${TFVARS_FILE} already exists. Re-run with --force to replace it."
  exit 1
fi

if [[ -z "${SSH_CIDR}" ]]; then
  PUBLIC_IP="$(curl -4 -fsS https://api.ipify.org || true)"
  if [[ -z "${PUBLIC_IP}" ]]; then
    echo "Could not detect public IP. Pass --ssh-cidr, for example --ssh-cidr 198.51.100.10/32."
    exit 1
  fi
  SSH_CIDR="${PUBLIC_IP}/32"
fi

mkdir -p "$(dirname "${SSH_KEY_FILE}")"
chmod 700 "$(dirname "${SSH_KEY_FILE}")"

if [[ ! -f "${SSH_KEY_FILE}" ]]; then
  ssh-keygen -t ed25519 -f "${SSH_KEY_FILE}" -C "${SSH_USERNAME}@personal-book-catalog" -N ""
fi

if [[ ! -f "${SSH_PUBLIC_KEY_FILE}" ]]; then
  ssh-keygen -y -f "${SSH_KEY_FILE}" > "${SSH_PUBLIC_KEY_FILE}"
fi

cat > "${TFVARS_FILE}" <<EOF
ssh_username        = "${SSH_USERNAME}"
ssh_public_key_path = "${SSH_PUBLIC_KEY_FILE}"
ssh_allowed_cidr    = "${SSH_CIDR}"
EOF

cat <<EOF
Prepared ${TFVARS_FILE}.

Use these exports from the repository root before deploying:
export PERSONAL_GCP_PROJECT_ID="${PROJECT_ID}"
export GCP_SSH_USERNAME="${SSH_USERNAME}"
export GCP_SSH_KEY_FILE="${SSH_KEY_FILE}"
EOF
