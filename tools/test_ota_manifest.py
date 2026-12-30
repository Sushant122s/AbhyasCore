import base64
import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

TOOLS_DIR = Path(__file__).resolve().parent
REPO_ROOT = TOOLS_DIR.parent
sys.path.insert(0, str(TOOLS_DIR))
import build_ota_manifest as bom  # noqa: E402


class OtaManifestBuilderTests(unittest.TestCase):

    def test_catalog_payload_contains_no_signature_fields_and_envelope_wraps_exact_bytes(self):
        sample_manifest = {
            "packId": "test_pack",
            "examId": "ssc_cgl_t1",
            "version": "1.0.0",
            "versionCode": 1,
            "sha256": "a" * 64,
        }
        payload = bom.build_catalog_payload(
            sample_manifest,
            "https://example.org/packs/test_pack.zip",
            expires_at="2028-01-01T00:00:00Z",
        )
        self.assertNotIn("signatureKeyId", payload)
        self.assertNotIn("signatureBase64", payload)
        self.assertEqual(payload["catalogVersion"], 1)
        self.assertEqual(len(payload["packs"]), 1)

        payload_bytes = json.dumps(
            payload, sort_keys=True, separators=(",", ":"), ensure_ascii=False
        ).encode("utf-8")
        envelope = bom.build_unsigned_envelope(payload_bytes)
        self.assertEqual(envelope["schema"], bom.OTA_ENVELOPE_SCHEMA_V1)
        self.assertEqual(envelope["signatureKeyId"], "")
        self.assertEqual(envelope["signatureBase64"], "")
        decoded = base64.b64decode(envelope["payloadBase64"], validate=True)
        self.assertEqual(decoded, payload_bytes)
        decoded_json = json.loads(decoded.decode("utf-8"))
        self.assertNotIn("signatureKeyId", decoded_json)
        self.assertNotIn("signatureBase64", decoded_json)

    def test_catalog_payload_rejects_non_https_download_url(self):
        with self.assertRaises(ValueError):
            bom.build_catalog_payload({"packId": "p"}, "http://example.org/p.zip")

    def test_cli_blocks_draft_pack_without_allow_draft(self):
        draft_pack = REPO_ROOT / "content-packs" / "ssc-cgl-vertical-slice"
        with tempfile.TemporaryDirectory() as tmp:
            out_path = Path(tmp) / "payload.json"
            proc = subprocess.run(
                [
                    sys.executable,
                    str(TOOLS_DIR / "build_ota_manifest.py"),
                    "content-catalog",
                    "--pack", str(draft_pack),
                    "--download-url", "https://example.org/ssc-cgl.zip",
                    "--out", str(out_path),
                ],
                capture_output=True,
                text=True,
            )
            self.assertNotEqual(proc.returncode, 0)
            self.assertIn("BLOCKED", proc.stdout)
            self.assertFalse(out_path.exists())

    def test_cli_allow_draft_emits_canonical_payload_and_envelope(self):
        draft_pack = REPO_ROOT / "content-packs" / "ssc-cgl-vertical-slice"
        with tempfile.TemporaryDirectory() as tmp:
            out_payload = Path(tmp) / "payload.json"
            out_env = Path(tmp) / "envelope.json"
            proc = subprocess.run(
                [
                    sys.executable,
                    str(TOOLS_DIR / "build_ota_manifest.py"),
                    "content-catalog",
                    "--pack", str(draft_pack),
                    "--download-url", "https://example.org/ssc-cgl.zip",
                    "--allow-draft",
                    "--out", str(out_payload),
                    "--envelope-out", str(out_env),
                ],
                capture_output=True,
                text=True,
            )
            self.assertEqual(proc.returncode, 0, msg=proc.stdout + proc.stderr)
            raw_bytes = out_payload.read_bytes()
            env = json.loads(out_env.read_text(encoding="utf-8"))
            self.assertEqual(env["schema"], bom.OTA_ENVELOPE_SCHEMA_V1)
            self.assertEqual(base64.b64decode(env["payloadBase64"], validate=True), raw_bytes)
            parsed = json.loads(raw_bytes.decode("utf-8"))
            self.assertNotIn("signatureKeyId", parsed)
            self.assertNotIn("signatureBase64", parsed)


if __name__ == "__main__":
    unittest.main()
