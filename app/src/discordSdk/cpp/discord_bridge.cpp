#include <jni.h>
#include <cstdint>
#include <optional>
#include <string>
#include <utility>

#define DISCORDPP_IMPLEMENTATION
#include "discordpp.h"

namespace {
std::optional<discordpp::Client> client;
uint64_t currentApplicationId = 0;
uint64_t revision = 0;
bool publishFailed = false;

// Java's GetStringUTFChars uses modified UTF-8. Pass real UTF-8 bytes to Discord.
std::string textAt(JNIEnv* env, jobjectArray values, jsize index) {
    if (index >= env->GetArrayLength(values)) return {};
    auto bytes = static_cast<jbyteArray>(env->GetObjectArrayElement(values, index));
    if (bytes == nullptr) return {};
    std::string text(env->GetArrayLength(bytes), '\0');
    env->GetByteArrayRegion(bytes, 0, static_cast<jsize>(text.size()),
                            reinterpret_cast<jbyte*>(text.data()));
    env->DeleteLocalRef(bytes);
    return text;
}
} // namespace

extern "C" JNIEXPORT void JNICALL
Java_com_my_kizzy_discord_DiscordSdkTransport_nativePublish(
    JNIEnv* env, jobject, jlong applicationId, jint type, jobjectArray values,
    jlong start, jlong end, jint partyCurrent, jint partyMax) {
    const auto id = static_cast<uint64_t>(applicationId);
    const auto request = ++revision;
    publishFailed = false;
    if (!client) client.emplace();
    if (id != currentApplicationId) {
        if (currentApplicationId != 0) client->ClearRichPresence();
        client->SetApplicationId(id);
        currentApplicationId = id;
    }

    discordpp::Activity activity;
    activity.SetType(static_cast<discordpp::ActivityTypes>(type));
    if (const auto name = textAt(env, values, 0); !name.empty()) activity.SetName(name);
    if (const auto details = textAt(env, values, 1); !details.empty()) activity.SetDetails(details);
    if (const auto state = textAt(env, values, 2); !state.empty()) activity.SetState(state);

    const auto largeImage = textAt(env, values, 3);
    const auto smallImage = textAt(env, values, 5);
    if (!largeImage.empty() || !smallImage.empty()) {
        discordpp::ActivityAssets assets;
        if (!largeImage.empty()) {
            assets.SetLargeImage(largeImage);
            if (const auto text = textAt(env, values, 4); !text.empty()) assets.SetLargeText(text);
        }
        if (!smallImage.empty()) {
            assets.SetSmallImage(smallImage);
            if (const auto text = textAt(env, values, 6); !text.empty()) assets.SetSmallText(text);
        }
        activity.SetAssets(assets);
    }
    if (start > 0 || end > 0) {
        discordpp::ActivityTimestamps timestamps;
        if (start > 0) timestamps.SetStart(static_cast<uint64_t>(start));
        if (end > 0) timestamps.SetEnd(static_cast<uint64_t>(end));
        activity.SetTimestamps(timestamps);
    }
    if (partyMax > 0) {
        discordpp::ActivityParty party;
        party.SetId("kizzy");
        party.SetCurrentSize(partyCurrent);
        party.SetMaxSize(partyMax);
        activity.SetParty(party);
    }
    for (jsize i = 7; i + 1 < env->GetArrayLength(values); i += 2) {
        discordpp::ActivityButton button;
        button.SetLabel(textAt(env, values, i));
        button.SetUrl(textAt(env, values, i + 1));
        activity.AddButton(button);
    }

    // RPC to the installed Discord app. Do not authorize, set a token, or call Connect().
    client->UpdateRichPresence(std::move(activity), [request](discordpp::ClientResult result) {
        if (request == revision && !result.Successful()) publishFailed = true;
    });
}

extern "C" JNIEXPORT void JNICALL
Java_com_my_kizzy_discord_DiscordSdkTransport_nativeClear(JNIEnv*, jobject) {
    ++revision;
    publishFailed = false;
    if (client) client->ClearRichPresence();
}

extern "C" JNIEXPORT void JNICALL
Java_com_my_kizzy_discord_DiscordSdkTransport_nativeRunCallbacks(JNIEnv* env, jobject transport) {
    discordpp::RunCallbacks();
    if (!publishFailed) return;
    publishFailed = false;
    jclass klass = env->GetObjectClass(transport);
    if (const auto callback = env->GetMethodID(klass, "onPublishFailed", "()V")) {
        env->CallVoidMethod(transport, callback);
    }
    env->DeleteLocalRef(klass);
}
