#!/usr/bin/env python3
"""Builds unsigned canonical OTA metadata templates (Content Catalog + separate App Release).
NEVER generates fake signing credentials. Sign offline using OpenSSL ECDSA P-256:
  openssl dgst -sha256 -sign offline_ota_private.pem -binary content_catalog.json | base64 -w0
"""
import argparse
import hashlib
import json
import sys
from datetime import datetime, timezone
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import content_validator as cv  # noqa: E402


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(8192), b""):
            h.update(chunk)
    return h.hexdigest()


def build_app_release_manifest(apk_path: Path, version_code: int, version_name: str, min_supported: int, apk_url: str, notes: str, prerelease: bool) -> dict:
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

    p_cat = sub.add_parser("content-catalog", help="Generate Content OTA catalog (strictly production-gated unless --allow-draft)")
    p_cat.add_argument("--pack", type=Path, required=True)
    p_cat.add_argument("--download-url", required=True)
    p_cat.add_argument("--allow-draft", action="store_true", help="Testing only — never use for production")
    p_cat.add_argument("--out", type=Path, required=True)

    args = parser.parse_args()
    if args.cmd == "app-release":
        data = build_app_release_manifest(
            args.apk, args.version_code, args.version_name,
            args.min_supported, args.url, args.notes, args.prerelease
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
    catalog = {
        "catalogVersion": 1,
        "generatedAt": datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
        "expiresAt": "",
        "signatureKeyId": "",
        "signatureBase64": "",
        "packs": [{"manifest": manifest, "downloadUrl": args.download_url}],
    }
    args.out.write_text(json.dumps(catalog, indent=2) + "\n", encoding="utf-8")
    print(f"Wrote unsigned content catalog -> {args.out} (sign offline before hosting!)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
