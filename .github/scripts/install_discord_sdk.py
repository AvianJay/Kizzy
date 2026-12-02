"""Install the private Android SDK for trusted builds without logging its source."""

import base64
from binascii import Error as Base64Error
from http.client import HTTPException
import os
from pathlib import Path, PurePosixPath
import re
import shutil
import ssl
from urllib.error import HTTPError, URLError
from urllib.parse import urlsplit
from urllib.request import HTTPSHandler, HTTPRedirectHandler, Request, build_opener
from zipfile import BadZipFile, ZipFile


DESTINATION = Path("app/libs/discord_partner_sdk.aar")
USER_AGENT = "Kizzy-CI/1.0 (GitHub Actions build download)"
MAX_NESTED_AAR_BYTES = 512 * 1024 * 1024


class InstallError(Exception):
    """Only pass locally defined messages to this exception, never remote input."""


class HttpsOnlyRedirect(HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        if urlsplit(newurl).scheme != "https":
            raise InstallError("The AAR download redirects to a non-HTTPS URL.")
        return super().redirect_request(req, fp, code, msg, headers, newurl)


def http_error_message(error):
    # Never log the URL, request headers, response body, or redirect locations.
    headers = error.headers or {}
    cf_ray = headers.get("cf-ray", "")
    cf_error_code = headers.get("cf-error-code", "")
    diagnostics = []
    if headers.get("cf-mitigated") == "challenge":
        diagnostics.append("Cloudflare challenge")
    if re.fullmatch(r"[0-9]{4}", cf_error_code):
        diagnostics.append(f"Cloudflare error {cf_error_code}")
    if re.fullmatch(r"[a-fA-F0-9]{16}(?:-[A-Z]{3})?", cf_ray):
        diagnostics.append(f"CF-Ray {cf_ray}")
    summary = f"The download server returned HTTP {error.code}."
    if diagnostics:
        summary += " " + "; ".join(diagnostics) + "."
    return summary + " Verify that the runner is authorized to access the direct AAR download URL."


def fetch(source, temp):
    if source.lower().startswith("https://"):
        opener = build_opener(HttpsOnlyRedirect(), HTTPSHandler(context=ssl.create_default_context()))
        try:
            request = Request(source, headers={"User-Agent": USER_AGENT})
            with opener.open(request, timeout=90) as response, temp.open("wb") as output:
                shutil.copyfileobj(response, output)
                return response.headers.get_content_type() == "text/html"
        except HTTPError as error:
            raise InstallError(http_error_message(error)) from None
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
            if "AndroidManifest.xml" not in names:
                raise InstallError("The Android AAR is missing its root AndroidManifest.xml.")
            if "classes.dex" in names:
                raise InstallError("The download is an Android APK, not the Discord SDK AAR.")
            if not {"prefab/prefab.json", module + "module.json"} <= names:
                raise InstallError("The downloaded AAR does not contain the Discord Social SDK Prefab package.")
            if not any(name.startswith(module + "libs/android.") and name.endswith("/abi.json") for name in names):
                raise InstallError("The downloaded AAR is missing Discord Social SDK ABI metadata.")
            if "classes.jar" not in names and not any(name.startswith("libs/") and name.endswith(".jar") for name in names):
                raise InstallError("The Discord AAR has Prefab metadata but no JAR with the Android SDK classes.")
            if aar.testzip() is not None:
                raise InstallError("The downloaded AAR is corrupted.")
    except BadZipFile:
        if html_response:
            raise InstallError("The download URL returned a web page, not the AAR. Use the direct file URL, not a share or sign-in page.") from None
        raise InstallError("The download did not return a valid AAR (ZIP archive).") from None


def select_aar(download, extracted, html_response):
    try:
        with ZipFile(download) as archive:
            names = set(archive.namelist())
            if "AndroidManifest.xml" in names and "prefab/prefab.json" in names:
                return download
            candidates = [
                entry for entry in archive.infolist()
                if not entry.is_dir() and PurePosixPath(entry.filename).name == DESTINATION.name
            ]
            if not candidates:
                if "AndroidManifest.xml" in names:
                    return download
                raise InstallError("The downloaded ZIP does not contain discord_partner_sdk.aar (the Android SDK).")
            if len(candidates) > 1:
                raise InstallError("The downloaded ZIP contains multiple Discord SDK AARs. Use a direct URL to the intended AAR.")
            entry = candidates[0]
            if entry.file_size > MAX_NESTED_AAR_BYTES:
                raise InstallError("The AAR inside the downloaded ZIP exceeds the supported size.")
            # Copy only the expected entry to a fixed path; never extract archive paths.
            with archive.open(entry) as source, extracted.open("wb") as output:
                shutil.copyfileobj(source, output)
            return extracted
    except BadZipFile:
        # Report HTML, non-ZIP data or a broken outer archive using existing safe diagnostics.
        validate(download, html_response)
        raise InstallError("The downloaded SDK archive is corrupted.") from None


def install(source):
    DESTINATION.parent.mkdir(parents=True, exist_ok=True)
    temp = DESTINATION.with_suffix(".download")
    extracted = DESTINATION.with_suffix(".extracted")
    try:
        html_response = fetch(source, temp)
        aar = select_aar(temp, extracted, html_response)
        validate(aar, html_response=False)
        aar.replace(DESTINATION)
        print("Installed the Discord Social SDK Android AAR" + (" from the SDK ZIP." if aar == extracted else "."))
    finally:
        temp.unlink(missing_ok=True)
        extracted.unlink(missing_ok=True)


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
