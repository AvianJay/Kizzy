
<div align="center">
    <img src="https://user-images.githubusercontent.com/68665948/207296272-d1985003-1681-4df4-b8ea-ca71f2043f89.png">
</div>
<br>


<div align="center">
<img src="https://img.shields.io/badge/Minimum%20SDK-27-%23?&style=flat-square&color=5b5ef7">


<img src="https://img.shields.io/github/downloads/AvianJay/Kizzy/total?&style=flat-square&color=5b5ef7">


<a href="https://github.com/AvianJay/Kizzy/releases">
<img alt="Release" src="https://img.shields.io/github/v/release/AvianJay/Kizzy?include_prereleases&&style=flat-square&color=5b5ef7&display_name=release">
</a>


<img src="https://img.shields.io/github/actions/workflow/status/AvianJay/Kizzy/build.yml?branch=master?&style=flat-square&color=5b5ef7">


<img src="https://img.shields.io/badge/kotlin-5b5ef7.svg?logo=kotlin&logoColor=white&style=flat-square">


<img src="https://img.shields.io/badge/Android_Studio-5b5ef7?logo=android-studio&logoColor=white&style=flat-square">


<img src="https://dcbadge.vercel.app/api/shield/888890990956511263?style=flat-square&compact=true">


<a href="https://discord.gg/vUPc7zzpV5">
<img src="https://dcbadge.vercel.app/api/server/vUPc7zzpV5">
</a>
</div>


<div align="center">
<h1>Kizzy</h1>
<h4>A Discord Rich Presence manager for Android.
</h4>
<p>
<img src="https://user-images.githubusercontent.com/68665948/207303492-c537af75-0d63-49e9-91c5-97114d974883.png" width=60%/>
</p>
</div>

## System Requirements
- OS: Android 8.1 through 14 *(note: Android 14 may have some bugs with experimental features.)* <br />
- RAM: 3GB minimum <br />
*(please keep in mind all systems are different and may have their own bugs. create an [issue](https://github.com/dead8309/Kizzy/issues/new/choose) if you find a bug.)*

## Quickstart
Check out our [QuickStart Guide](https://kizzydocs.vercel.app/quickstart/install)




## Download

This is AvianJay's unofficial Social SDK fork of [upstream Kizzy](https://github.com/dead8309/Kizzy). Download this fork's experimental builds from its own Releases page. They are debug-signed and may require a fresh installation if replacing a differently signed build.

> **Warning**
> If you're thinking about downloading a Kizzy clone or app from any third-party service (other than the ones listed in our repository), think again! We can't be held responsible for any issues that may arise with your account as a result. Stay safe and stick to our trusted download links for the genuine app.

Kizzy uses the Discord Social SDK (1.10+) to publish Rich Presence through the Discord app on the same device. Install Discord and sign in there; Kizzy does not require a separate login, OAuth authorization, or a user token.


<a href="https://github.com/AvianJay/Kizzy/releases">
<img src="https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white"
     alt="Download from GitHub"
     height="60">
</a>




## Screenshots
<div>
<img width="30%" alt="Slice 1" src="https://user-images.githubusercontent.com/68665948/207300844-a6177a86-250b-4d2e-b21b-b6bdb431a414.png">
<img width="30%" alt="Slice 2" src="https://user-images.githubusercontent.com/68665948/207301097-f83b31d0-26f7-4e1e-8e77-bd16bfdd0eda.png">
<img width="30%" alt="Slice 3" src="https://user-images.githubusercontent.com/68665948/207301272-9e40dae9-9fd5-4c41-894f-0d5da1ccbe1e.png">
<img width="30%" alt="Slice 4" src="https://user-images.githubusercontent.com/68665948/207301298-e82d934d-4ca2-4d52-ae21-9d54cf66e353.png">
<img width="30%" alt="Slice 5" src="https://user-images.githubusercontent.com/68665948/207301309-f4a23b58-c687-44c4-8506-695ed5c0ff5d.png">
<img width="30%" alt="Slice 6" src="https://user-images.githubusercontent.com/68665948/207301334-f923ac6e-9d75-4280-a820-e5397fcf0d5a.png">
</div>




## Features


- [x] Clickable buttons
- [x] Detects current Running app
- [x] Detects Current Playing media
- [x] Optional timestamps
- [x] Save/Load presence configs
- [x] Material You theme
- [x] Translations
- [x] Easy [Setup](https://kizzydocs.vercel.app/quickstart/post_install) 
- [x] 300+ Predefined presets
- [x] Create custom configs with your own images and links
- [x] Preview RPC in the app itself
- [x] Runs in background even when screen is off
- [x] Gif support
- [x] External Url support (meaning you can give a url which points to an image on the web and discord will show it!)
- [x] Use Images from Gallery


## Getting Started
Read the Setup Guide from
[![DOCS](https://kizzydocs.vercel.app/api/og?title=Kizzy+Docs)](https://kizzydocs.vercel.app)




## Build
For building the app locally
> Prerequisites:
- Android Studio
- Familiarity with Gradle, Kotlin, Jetpack Compose

> Clone the project
```console
git clone https://github.com/dead8309/Kizzy.git
```
### Build with Discord Rich Presence

1. Enable the Social SDK for your application in the [Discord Developer Portal](https://discord.com/developers/applications) and download the C++ SDK, version 1.10 or later. Place its `discord_partner_sdk.aar` in `app/libs/` (not in Git).
2. Install Android SDK 36, NDK `28.2.13676358`, and CMake `3.22.1`, then run `./gradlew :app:assembleDebug -PrequireDiscordSdk=true`. Without the AAR, a plain debug build compiles but cannot publish Rich Presence.
3. In Kizzy's RPC settings, set the **Application ID** to your registered Discord application ID if you are not using Kizzy's default ID. In Discord, allow sharing your activity status.

The SDK does not change your Discord online status or spoof the originating device. Old saved presets can still be loaded, but their gateway-only status, platform, and streaming URL fields are ignored. Public image URLs and registered app asset keys can be used directly. Ordinary Discord CDN attachment URLs are wrapped using the fork's `dccdngen.avianjay.sbs` refresh service, which redirects to refreshed Discord URLs. The relay receives the original attachment URL, including any signing parameters. Imgur, external URLs, stable Discord assets, and ephemeral attachments are not relayed. Deleted attachments and old unsupported proxy-only image paths may still need replacing.

### GitHub Actions

Create the repository Actions secret **`DISCORD_SDK_AAR`**. Use a private HTTPS download URL for the AAR, or for a Discord SDK ZIP containing one `discord_partner_sdk.aar` (for example, a pre-signed object URL valid at build time). Raw AARs normally exceed GitHub's 48 KB secret limit; base64 is supported only if the encoded file fits. Do not commit the AAR or paste the URL into workflow YAML.

Pushes to `master` and manually dispatched builds require the secret and upload the SDK-enabled APK. Pull requests never receive the secret and only compile the SDK-less build.

## Translate
See [Contribute for Translation](https://github.com/dead8309/Kizzy/issues/2#issue-1370365856)

## Credits
✨ [Read You](https://github.com/Ashinch/ReadYou) and [Seal](https://github.com/JunkFood02/Seal) for Ui Components

✨ [Material Color Utilities](https://github.com/material-foundation/material-color-utilities)

✨ [Rich-Presence-U](https://github.com/ninstar/Rich-Presence-U) for Nintendo and Wii U games data

✨ [Logra](https://github.com/wingio/Logra) for logs ui

✨ [Xbox-Rich-Presence-Discord](https://github.com/MrCoolAndroid/Xbox-Rich-Presence-Discord) for Xbox games data

✨ [Monet](https://github.com/Kyant0/Monet) for Material3 palettes

## Licence 
**Kizzy** is an open source project under the GNU GPL 3.0 Open Source License ①, which allows you to use, reference, and modify the source code of **Kizzy** for free, but does not allow the modified and derived code to be distributed and sold as closed-source commercial software. For details, please see the full GNU GPL 3.0 Open Source License ②.

See [Terms Of Service](https://github.com/dead8309/Kizzy/blob/2bd547217688d91e5ee12a294faed477e9d4fa08/TERMS_OF_SERVICE.md) for more info

<!-- GitAds-Verify: NL8NC5HUT8U5FABBUO26JCE583GNYS6M -->
