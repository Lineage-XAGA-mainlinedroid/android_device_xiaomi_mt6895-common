#include <aidl/android/hardware/soundtrigger3/BnSoundTriggerHw.h>
#include <aidl/android/media/soundtrigger/Properties.h>

namespace aidl::android::hardware::soundtrigger3 {

using ::aidl::android::media::soundtrigger::ModelParameter;
using ::aidl::android::media::soundtrigger::ModelParameterRange;
using ::aidl::android::media::soundtrigger::PhraseSoundModel;
using ::aidl::android::media::soundtrigger::Properties;
using ::aidl::android::media::soundtrigger::RecognitionConfig;
using ::aidl::android::media::soundtrigger::SoundModel;

class __attribute__((visibility("default"))) SoundTriggerHw : public BnSoundTriggerHw {
public:
    SoundTriggerHw();
    ~SoundTriggerHw() override;

    ::ndk::ScopedAStatus getProperties(Properties* out) override {
        *out = Properties{};
        return ::ndk::ScopedAStatus::ok();
    }
    ::ndk::ScopedAStatus registerGlobalCallback(
            const std::shared_ptr<ISoundTriggerHwGlobalCallback>&) override {
        return ::ndk::ScopedAStatus::ok();
    }
    ::ndk::ScopedAStatus loadSoundModel(const SoundModel&,
            const std::shared_ptr<ISoundTriggerHwCallback>&, int32_t* out) override {
        *out = -1;
        return ::ndk::ScopedAStatus::ok();
    }
    ::ndk::ScopedAStatus loadPhraseSoundModel(const PhraseSoundModel&,
            const std::shared_ptr<ISoundTriggerHwCallback>&, int32_t* out) override {
        *out = -1;
        return ::ndk::ScopedAStatus::ok();
    }
    ::ndk::ScopedAStatus unloadSoundModel(int32_t) override {
        return ::ndk::ScopedAStatus::ok();
    }
    ::ndk::ScopedAStatus startRecognition(int32_t, int32_t, int32_t,
            const RecognitionConfig&) override {
        return ::ndk::ScopedAStatus::ok();
    }
    ::ndk::ScopedAStatus stopRecognition(int32_t) override {
        return ::ndk::ScopedAStatus::ok();
    }
    ::ndk::ScopedAStatus forceRecognitionEvent(int32_t) override {
        return ::ndk::ScopedAStatus::ok();
    }
    ::ndk::ScopedAStatus queryParameter(int32_t, ModelParameter,
            std::optional<ModelParameterRange>* out) override {
        *out = std::nullopt;
        return ::ndk::ScopedAStatus::ok();
    }
    ::ndk::ScopedAStatus getParameter(int32_t, ModelParameter, int32_t* out) override {
        *out = 0;
        return ::ndk::ScopedAStatus::ok();
    }
    ::ndk::ScopedAStatus setParameter(int32_t, ModelParameter, int32_t) override {
        return ::ndk::ScopedAStatus::ok();
    }
};

SoundTriggerHw::SoundTriggerHw() {}
SoundTriggerHw::~SoundTriggerHw() {}

}  // namespace aidl::android::hardware::soundtrigger3
