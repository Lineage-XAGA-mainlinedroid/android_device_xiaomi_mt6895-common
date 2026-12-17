#include <aidl/vendor/mediatek/hardware/audio/BnMtkAudio.h>

namespace aidl::vendor::mediatek::hardware::audio {

class __attribute__((visibility("default"))) MtkAudio : public BnMtkAudio {
public:
    MtkAudio();
    ~MtkAudio() override;

    ::ndk::ScopedAStatus setAudioParameterChangedCallback(
            const std::shared_ptr<IAudioParameterChangedCallback>&, int32_t,
            Result* out) override {
        *out = Result::OK;
        return ::ndk::ScopedAStatus::ok();
    }
    ::ndk::ScopedAStatus clearAudioParameterChangedCallback(int32_t, Result* out) override {
        *out = Result::OK;
        return ::ndk::ScopedAStatus::ok();
    }
};

MtkAudio::MtkAudio() {}
MtkAudio::~MtkAudio() {}

}  // namespace aidl::vendor::mediatek::hardware::audio
