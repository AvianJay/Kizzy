"""Install the private Android SDK for trusted builds without logging its source."""

import base64
from binascii import Error as Base64Error
from http.client import HTTPException
import os
from pathlib import Path
import shutil
import ssl
from urllib.error import HTTPError, URLError
from urllib.parse import urlsplit
from urllib.request import HTTPSHandler, HTTPRedirectHandler, build_opener
from zipfile import BadZipFile, ZipFile


DESTINATION = Path("app/libs/discord_partner_sdk.aar")


class InstallError(Exception):
    """Only pass locally defined messages to this exception, never remote input."""


class HttpsOnlyRedirect(HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        if urlsplit(newurl).scheme != "https":
            raise InstallError("The AAR download redirects to a non-HTTPS URL.")
        return super().redirect_request(req, fp, code, msg, headers, newurl)


def fetch(source, temp):
    if source.lower().startswith("https://"):
        opener = build_opener(HttpsOnlyRedirect(), HTTPSHandler(context=ssl.create_default_context()))
        try:
            with opener.open(source, timeout=90) as response, temp.open("wb") as output:
                shutil.copyfileobj(response, output)
                return response.headers.get_content_type() == "text/html"
        except HTTPError as error:
            raise InstallError(f"The download server returned HTTP {error.code}. Use a direct URL the runner can access without logging in.") from None
        except URLError as error:
            if isinstance(error.reason, ssl.SSLCertVerificationError):
                raise InstallError("The AAR host's HTTPS certificate could not be verified.") from None
            raise InstallError("The runner could not connect to the AAR host.") from None
        except (TimeoutError, HTTPException):
            raise InstallError("The AAR download timed out or ended early.") from None
        except ValueError:
            raise InstallError("The HTTPS download URL is malformed.") from None

    try:
        temp.write_bytes(base64.b64decode("".join(source.split()), validate=True))
    except Base64Error:
        raise InstallError("Expected a direct HTTPS download URL or base64-encoded AAR.") from None
    return False


def validate(temp, html_response):
    try:
        with ZipFile(temp) as aar:
            names = set(aar.namelist())
            module = "prefab/modules/discord_partner_sdk/"
            if not {"AndroidManifest.xml", "classes.jar"} <= names:
                raise InstallError("The downloaded ZIP is not an Android AAR. Use the AAR inside the SDK download, not the full SDK archive.")
            if not {"prefab/prefab.json", module + "module.json"} <= names:
                raise InstallError("The downloaded AAR does not contain the Discord Social SDK Prefab package.")
            if not any(name.startswith(module + "libs/android.") and name.endswith("/abi.json") for name in names):
                raise InstallError("The downloaded AAR is missing Discord Social SDK ABI metadata.")
            if aar.testzip() is not None:
                raise InstallError("The downloaded AAR is corrupted.")
    except BadZipFile:
        if html_response:
            raise InstallError("The download URL returned a web page, not the AAR. Use the direct file URL, not a share or sign-in page.") from None
        raise InstallError("The download did not return a valid AAR (ZIP archive).") from None


def install(source):
    DESTINATION.parent.mkdir(parents=True, exist_ok=True)
    temp = DESTINATION.with_suffix(".download")
    try:
        html_response = fetch(source, temp)
        validate(temp, html_response)
        temp.replace(DESTINATION)
    finally:
        temp.unlink(missing_ok=True)


if __name__ == "__main__":
    source = os.environ.get("DISCORD_SDK_AAR", "").strip()
    if not source:
        raise SystemExit("::error::Set the DISCORD_SDK_AAR Actions secret before building an SDK-enabled APK.")
    try:
        install(source)
    except InstallError as error:
        raise SystemExit(f"::error::{error}") from None
    except Exception:
        # Raw HTTP or decoder exceptions can include the signed URL, headers, or body.
        raise SystemExit("::error::Unexpected error while installing the Discord Social SDK AAR.") from None
