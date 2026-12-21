"""Independent repository/resource boundaries; Python standard library only."""
import json
import hashlib
from pathlib import Path
import re
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
ANDROID = "{http://schemas.android.com/apk/res/android}"


class ContractTests(unittest.TestCase):
    def load(self, relative):
        return json.loads((ROOT / relative).read_text(encoding="utf-8"))

    def test_example_matches_documented_schema_fields(self):
        config = self.load("config/support.example.json")
        schema = self.load("config/support.schema.json")
        self.assertEqual(set(config), set(schema["required"]))
        self.assertEqual(set(config), set(schema["properties"]))
        self.assertFalse(schema["additionalProperties"])
        self.assertEqual(config["schemaVersion"], 1)
        self.assertIs(config["supportEnabled"], False)
        self.assertIn("YOUR_USERNAME", config["supportUrl"])

    def test_pinned_wrapper_matches_official_release(self):
        wrapper = ROOT / 'gradle/wrapper/gradle-wrapper.jar'
        self.assertEqual(hashlib.sha256(wrapper.read_bytes()).hexdigest(), '55243ef57851f12b070ad14f7f5bb8302daceeebc5bce5ece5fa6edb23e1145c')
        properties = (ROOT / 'gradle/wrapper/gradle-wrapper.properties').read_text(encoding='utf-8')
        self.assertIn('distributionSha256Sum=2ab2958f2a1e51120c326cad6f385153bb11ee93b3c216c5fccebfdfbb7ec6cb', properties)

    def test_all_initial_translations_complete_and_plain(self):
        english = self.load("translations/en.json")
        for language in ["en", "de", "fr", "it", "es"]:
            localized = self.load(f"translations/{language}.json")
            self.assertEqual(set(english), set(localized), language)
            for key, value in localized.items():
                self.assertIsInstance(value, str)
                self.assertTrue(value.strip(), (language, key))
                self.assertNotRegex(value, r"<script|https?://|\{\{", (language, key))

    def test_english_copy_preserves_requested_promises(self):
        english = self.load("translations/en.json")
        self.assertEqual(english["title_game_beer"], "Free games. Free code. Optional beer.")
        self.assertEqual(english["button_beer"], "Buy me a beer")
        self.assertEqual(english["humor_beer"], "Please donate responsibly. My liver depends on it.")
        self.assertIn("entirely voluntary", english["voluntary"])
        self.assertIn("All features remain available", english["voluntary"])
        self.assertIn("privacy policy", english["external_notice"])

    def test_non_alcoholic_copy_is_available(self):
        for language in ["en", "de", "fr", "it", "es"]:
            localized = self.load(f"translations/{language}.json")
            self.assertNotEqual(localized["title_game_beer"], localized["title_game_generic"])
            for key in ["button_coffee", "button_tea", "button_heart", "title_app_generic", "appeal_app_generic"]:
                self.assertTrue(localized[key])

    def test_provider_registry_is_separate_and_complete(self):
        providers = self.load("config/providers.json")
        schema = self.load("config/support.schema.json")
        self.assertEqual(set(providers), set(schema["properties"]["supportProvider"]["enum"]))
        self.assertEqual(providers["custom"], [])
        for hosts in providers.values():
            for host in hosts:
                self.assertRegex(host, r"^(\*\.)?[a-z0-9.-]+$")
                self.assertNotIn("/", host)

    def test_native_manifests_request_no_permissions(self):
        for relative in ["android/src/main/AndroidManifest.xml", "examples/android-demo/src/main/AndroidManifest.xml"]:
            manifest = ET.parse(ROOT / relative).getroot()
            self.assertEqual(manifest.findall("uses-permission"), [], relative)
        manifest = ET.parse(ROOT / "android/src/main/AndroidManifest.xml").getroot()
        self.assertIsNone(manifest.find("application"))
        self.assertIsNone(manifest.find("queries/package"))
        self.assertEqual(len(manifest.findall("queries/intent")), 2)

    def test_original_icons_match_native_vectors(self):
        for name in ["beer", "coffee", "tea", "heart"]:
            svg = ET.parse(ROOT / f"assets/icons/{name}.svg").getroot()
            vector = ET.parse(ROOT / f"android/src/main/res/drawable/oss_support_{name}.xml").getroot()
            self.assertEqual(svg[0].attrib["d"], vector[0].attrib[ANDROID + "pathData"])
            self.assertEqual(svg.attrib["viewBox"], "0 0 24 24")

    def test_library_distributes_its_license(self):
        self.assertEqual((ROOT / 'LICENSE').read_bytes(), (ROOT / 'android/src/main/resources/META-INF/opensource-support/LICENSE').read_bytes())

    def test_no_external_runtime_dependency_declarations(self):
        gradle = (ROOT / "android/build.gradle").read_text(encoding="utf-8")
        self.assertNotRegex(gradle, r"(?m)^\s*(api|implementation|runtimeOnly)\s")
        sources = "\n".join(p.read_text(encoding="utf-8") for p in (ROOT / "android/src/main/java").rglob("*.java"))
        self.assertNotRegex(sources, r"android\.webkit|java\.net\.(URL|HttpURLConnection|Socket)\b|android\.provider\.Settings\.Secure")
        self.assertNotIn("startActivityForResult", sources)

    def test_demo_preview_is_isolated_from_real_browser(self):
        config = self.load("examples/android-demo/src/main/assets/support-preview.json")
        self.assertIn("preview-not-a-real-profile", config["supportUrl"])
        demo = (ROOT / "examples/android-demo/src/main/java/org/opensourcesupport/demo/MainActivity.java").read_text(encoding="utf-8")
        self.assertIn("uri -> false", demo)
        self.assertNotIn("new AndroidBrowserGateway", demo)

    def test_local_file_and_secret_patterns_ignored(self):
        ignore = (ROOT / ".gitignore").read_text(encoding="utf-8")
        for pattern in ["local.properties", "config/support.local.json", "*.keystore", "*.jks", "**/build/", ".cache/"]:
            self.assertIn(pattern, ignore)

    def test_required_documents_and_relative_links_exist(self):
        for name in ["ARCHITECTURE", "INTEGRATION", "CONFIGURATION", "FDROID", "PRIVACY", "SUPPORT_PROVIDERS", "BRANDING", "RELEASE_PROCESS"]:
            self.assertTrue((ROOT / f"docs/{name}.md").is_file())
        for doc in list(ROOT.glob("*.md")) + list((ROOT / "docs").glob("*.md")):
            for destination in re.findall(r"\]\(([^)]+)\)", doc.read_text(encoding="utf-8")):
                if "://" not in destination and not destination.startswith("#"):
                    self.assertTrue((doc.parent / destination.split("#")[0]).exists(), (doc.name, destination))


if __name__ == "__main__":
    unittest.main()
