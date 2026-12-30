#!/usr/bin/env python3
"""Builds canonical unsigned OTA metadata payloads and signed envelope templates.
NEVER generates fake signing credentials or commits private keys.

Signing workflow (offline, using real ECDSA P-256 keypair):
  1. Generate payload + unsigned envelope template:
     python tools/build_ota_manifest.py content-catalog \\
       --pack content-packs/<approved_pack> \\
       --download-url https://<host>/<pack>.zip \\
       --out payload.json \\
       --envelope-out envelope.json
  2. Sign the EXACT raw bytes of payload.json offline:
     SIG=$(openssl dgst -sha256 -sign offline_ota_private.pem -binary payload.json | base64 -w0)
  3. Populate signatureKeyId & signatureBase64 in envelope.json without altering payloadBase64.
     (Verifier decodes payloadBase64 -> exact payloadBytes and verifies SHA256withECDSA over them.)
"""
import argparse
import base64
import hashlib
import json
import sys
from datetime import datetime, timezone
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import content_validator as cv  # noqa: E402

OTA_ENVELOPE_SCHEMA_V1 = "abhyascore-ota-envelope-v1"


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(8192), b""):
            h.update(chunk)
    return h.hexdigest()


def build_app_release_manifest(
    apk_path: Path,
    version_code: int,
    version_name: str,
    min_supported: int,
    apk_url: str,
    notes: str,
    prerelease: bool,
) -> dict:
    if not apk_url.startswith("https://"):
        raise ValueError("apk_url MUST use https://")
    return {
        "latestVersionCode": version_code,
        "latestVersionName": version_name,
        "minSupportedVersionCode": min_supported,
        "releaseNotes": notes,
        "apkDownloadUrl": apk_url,
        "apkSha256": sha256_file(apk_path),
        "expectedSignerSha256": "",
        "publishedAt": datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
        "isPrerelease": prerelease,
    }


def build_catalog_payload(manifest: dict, download_url: str, expires_at: str = "") -> dict:
    """Builds the inner catalog payload JSON (strictly NO signature fields inside)."""
    if not download_url.startswith("https://"):
        raise ValueError("download_url MUST use https://")
    return {
        "catalogVersion": 1,
        "generatedAt": datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
        "expiresAt": expires_at,
        "packs": [{"manifest": manifest, "downloadUrl": download_url}],
    }


def build_unsigned_envelope(payload_bytes: bytes, signature_key_id: str = "", signature_base64: str = "") -> dict:
    """Wraps exact payload bytes in the abhyascore-ota-envelope-v1 detached-signature envelope."""
    return {
        "schema": OTA_ENVELOPE_SCHEMA_V1,
        "payloadBase64": base64.b64encode(payload_bytes).decode("ascii"),
        "signatureKeyId": signature_key_id,
        "signatureBase64": signature_base64,
    }


def main() -> int:
    parser = argparse.ArgumentParser(description="Build canonical AbhyasCore OTA metadata JSON")
    sub = parser.add_subparsers(dest="cmd", required=True)

    p_app = sub.add_parser("app-release", help="Generate separate App Binary Update manifest")
    p_app.add_argument("--apk", type=Path, required=True)
    p_app.add_argument("--version-code", type=int, required=True)
    p_app.add_argument("--version-name", required=True)
    p_app.add_argument("--min-supported", type=int, default=1)
    p_app.add_argument("--url", required=True)
    p_app.add_argument("--notes", default="")
    p_app.add_argument("--prerelease", action="store_true")
    p_app.add_argument("--out", type=Path, required=True)

    p_cat = sub.add_parser("content-catalog", help="Generate unsigned Content OTA payload + optional envelope")
    p_cat.add_argument("--pack", type=Path, required=True)
    p_cat.add_argument("--download-url", required=True)
    p_cat.add_argument("--expires-at", default="")
    p_cat.add_argument("--allow-draft", action="store_true", help="Testing only — never use for production")
    p_cat.add_argument("--out", type=Path, required=True)
    p_cat.add_argument("--envelope-out", type=Path, help="Optional unsigned abhyascore-ota-envelope-v1 wrapper")

    args = parser.parse_args()
    if args.cmd == "app-release":
        data = build_app_release_manifest(
            args.apk, args.version_code, args.version_name,
            args.min_supported, args.url, args.notes, args.prerelease,
        )
        args.out.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
        print(f"Wrote app release manifest -> {args.out}")
        return 0

    if not args.download_url.startswith("https://"):
        print("ERROR: --download-url MUST use https://")
        return 1
    errs, _ = cv.validate_pack(args.pack, production=not args.allow_draft)
    if errs:
        print(f"BLOCKED: pack failed validation ({len(errs)} error(s))")
        for e in errs[:10]:
            print(f"  - {e}")
        return 1
    manifest = json.loads((args.pack / "manifest.json").read_text(encoding="utf-8"))
    payload = build_catalog_payload(manifest, args.download_url, expires_at=args.expires_at)
    # Canonical UTF-8 payload bytes (deterministic key order, no trailing whitespace variance)
    payload_bytes = json.dumps(payload, sort_keys=True, separators=(",", ":"), ensure_ascii=False).encode("utf-8")
    args.out.write_bytes(payload_bytes)
    print(f"Wrote canonical unsigned catalog payload -> {args.out} ({len(payload_bytes)} bytes)")
    if args.envelope_out:
        envelope = build_unsigned_envelope(payload_bytes)
        args.envelope_out.write_text(json.dumps(envelope, indent=2) + "\n", encoding="utf-8")
        print(f"Wrote unsigned envelope template -> {args.envelope_out} (sign payload offline before hosting!)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
