SUMMARY = "TORQ IREE host tools (native) - extracted from torq_runtime wheel v2.3.0"
LICENSE = "Apache-2.0-with-LLVM-exception"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/Apache-2.0;md5=89aea4e17d99a7cacdbeed46a0096b10"

SRC_URI = "https://github.com/synaptics-torq/torq-compiler/releases/download/v2.3.0/torq_runtime-2.3.0-cp312-cp312-manylinux_2_39_x86_64.whl;name=runtime_wheel;subdir=wheel_contents;downloadfilename=torq_runtime-2.3.0-x86_64.zip"

SRC_URI[runtime_wheel.sha256sum] = "62998ab18edf59c53362d7ea250664ebb5d3fe02b271529f936dca58deb3af4c"

PV = "2.3.0"
S = "${WORKDIR}/wheel_contents"

inherit native

PROVIDES += "torq-hosttools-native"
PN = "torq-hosttools-native"

do_install() {
    install -d ${D}${bindir}/iree

    install -m 0755 ${S}/iree/_runtime_libs/iree-c-embed-data ${D}${bindir}/iree/
    install -m 0755 ${S}/iree/_runtime_libs/iree-flatcc-cli ${D}${bindir}/iree/
}

INSANE_SKIP:${PN} = "already-stripped ldflags"