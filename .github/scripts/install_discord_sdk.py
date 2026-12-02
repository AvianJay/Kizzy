"""Install the private Android SDK for trusted builds without logging its source."""

import base64
import os
from pathlib import Path
import shutil
import ssl
from urllib.parse import urlsplit
from urllib.request import HTTPSHandler, HTTPRedirectHandler, build_opener
from zipfile import ZipFile


DESTINATION = Path("app/libs/discord_partner_sdk.aar")


class HttpsOnlyRedirect(HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        if urlsplit(newurl).scheme != "https":
            raise ValueError("HTTPS required")
        return super().redirect_request(req, fp, code, msg, headers, newurl)


def install(source):
    DESTINATION.parent.mkdir(parents=True, exist_ok=True)
    temp = DESTINATION.with_suffix(".download")
    try:
        if source.startswith("https://"):
            opener = build_opener(HttpsOnlyRedirect(), HTTPSHandler(context=ssl.create_default_context()))
            with opener.open(source, timeout=90) as response, temp.open("wb") as output:
                shutil.copyfileobj(response, output)
        else:
            temp.write_bytes(base64.b64decode("".join(source.split()), validate=True))
        with ZipFile(temp) as aar:
            names = set(aar.namelist())
            module = "prefab/modules/discord_partner_sdk/"
            if not {"AndroidManifest.xml", "classes.jar", "prefab/prefab.json", module + "module.json"} <= names:
                raise ValueError("Not a Discord Social SDK Android AAR")
            if not any(name.startswith(module + "libs/android.") and name.endswith("/abi.json") for name in names):
                raise ValueError("Missing Discord Social SDK ABI metadata")
            if aar.testzip() is not None:
                raise ValueError("Corrupted AAR")
        temp.replace(DESTINATION)
    finally:
        temp.unlink(missing_ok=True)


if __name__ == "__main__":
    source = os.environ.get("DISCORD_SDK_AAR", "").strip()
    if not source:
        raise SystemExit("::error::Set the DISCORD_SDK_AAR Actions secret before building an SDK-enabled APK.")
    try:
        install(source)
    except Exception:
        # An HTTP or decoder exception may contain the signed URL or other secret input.
        raise SystemExit("::error::Could not install the Discord Social SDK AAR. Check the secret and verify the archive.") from None
