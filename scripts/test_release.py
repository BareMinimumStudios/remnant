import json
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest
from zipfile import ZipFile

from prepare_release import ICON, ROOT, TARGETS, loaders_for, validate_tag, verify
from release_targets import resolve


class ArtifactChecks(unittest.TestCase):
    def test_fabric_metadata_and_icon(self):
        with TemporaryDirectory() as temp:
            path = Path(temp) / "remnant.jar"
            metadata = {"id": "remnant", "version": "3.1.0",
                        "depends": {"minecraft": ">=26.4 <26.4.1"}}
            with ZipFile(path, "w") as jar:
                jar.write(ROOT / "src/main/resources" / ICON, ICON)
                jar.writestr("LICENSE", "test")
                jar.writestr("net/bms/remnant/api/PlayerLedger.class", "api")
                jar.writestr("net/bms/remnant/RemnantFabricEntrypoint.class", "entry")
                jar.writestr("fabric.mod.json", json.dumps(metadata))
            verify(path, "26.4", "fabric", "3.1.0")
            with self.assertRaises(ValueError):
                verify(path, "26.4.1", "fabric", "3.1.0")
            with self.assertRaises(ValueError):
                verify(path, "26.4", "fabric", "3.0.1")
            with self.assertRaises(KeyError):
                verify(path, "26.4", "neoforge", "3.1.0")


    def test_loader_pairs(self):
        self.assertIn("1.20.1", TARGETS)
        for mc in TARGETS:
            expected = "forge" if mc == "1.20.1" else "neoforge"
            self.assertEqual(loaders_for(mc), ("fabric", expected))
            with self.assertRaisesRegex(ValueError, "Unsupported loader"):
                verify(None, mc, "neoforge" if expected == "forge" else "forge", "3.1.0")


    def test_release_selection(self):
        for mc in TARGETS:
            java = {"1.20.1": 17, "1.21.1": 21}.get(mc, 25)
            for loader in loaders_for(mc):
                self.assertEqual(resolve(mc, loader), (java, (loader,)))
            with self.assertRaises(SystemExit):
                resolve(mc, "neoforge" if mc == "1.20.1" else "forge")
        with self.assertRaises(SystemExit):
            resolve("all")

    def test_release_tags(self):
        validate_tag("v3.1.0", "3.1.0", "1.21.1")
        for mc in TARGETS:
            validate_tag(f"v3.1.0+{mc}", "3.1.0", mc)
            for tag in (f"v3.0.0+{mc}", f"v3.1.0+{mc}-fabric", "v3.1.0+unknown"):
                with self.assertRaises(ValueError):
                    validate_tag(tag, "3.1.0", mc)
            if mc != "1.21.1":
                with self.assertRaises(ValueError):
                    validate_tag("v3.1.0", "3.1.0", mc)
