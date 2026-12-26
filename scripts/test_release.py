import json
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest
from zipfile import ZipFile

from prepare_release import ICON, ROOT, verify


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
