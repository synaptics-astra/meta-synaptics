FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI += " \
    file://0001-linux-dri-skip-check-for-mali.patch \
    file://0002-wayland-drm-render-node-fallback-card0.patch \
"

PACKAGECONFIG:append:klamath = " mali"
PACKAGECONFIG:remove:klamath = "upower"
PACKAGECONFIG[mali] = "is_mali=true,,synasdk-gpu-mali"

CHROMIUM_EXTRA_ARGS:append:klamath = " \
    --use-gl=angle \
    --use-angle=gles-egl \
    --ignore-gpu-blocklist \
    --enable-gpu-rasterization \
    --disable-features=WebGPU,Vulkan \
"
