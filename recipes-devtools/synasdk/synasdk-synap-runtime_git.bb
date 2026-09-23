DESCRIPTION = "SyNAP Runtime"
SECTION = "devtools"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=86d3f3a95c324c9479bd8986968f4327"
COMPATIBLE_MACHINE = "syna"

SRC_URI = "git://github.com/synaptics-synap/runtime.git;branch=main;protocol=https;submodules=1;name=synapruntime \
           file://synap-runtime.pc.in \
           file://0001-torq-force-cpu-allocator.patch \
           "
SRCREV_synapruntime = "5f7961cfb27a1e09ae77922753793840155264bb"

SRCREV_FORMAT = "synapruntime"

PV = "${SYNAP_VERSION}+git+${@d.getVar('SRCREV_synapruntime')[:8]}"
S = "${WORKDIR}/git"

# synap libraries are not versioned so we need to make sure they end up in the
# ${PN} package and not ${PN}-dev package
SOLIBS = ".so"
FILES_SOLIBSDEV = ""

inherit cmake

do_install:append () {
    install -d ${D}${libdir}/pkgconfig
    sed 's/@@PV@@/${PV}/g' ${WORKDIR}/synap-runtime.pc.in > ${WORKDIR}/synap-runtime.pc
    install -m 0644 ${WORKDIR}/synap-runtime.pc ${D}${libdir}/pkgconfig/synap-runtime.pc
}

NPU_DEPENDS = "synasdk-synap-prebuilts"
DEPENDS:klamath = " torq-runtime"
DEPENDS:platypus = "${NPU_DEPENDS}"
DEPENDS:dolphin = "${NPU_DEPENDS}"
DEPENDS:append:aarch64 = " tensorflow-lite"

# IREE API compatibility: newer IREE renamed IREE_WHOLE_BUFFER -> IREE_HAL_WHOLE_BUFFER
# and moved iree_allocator_system() behind IREE_ALLOCATOR_SYSTEM_CTL guard
# (implementation is iree_allocator_libc_ctl in libiree_runtime_unified)
CXXFLAGS:append:klamath = " -DIREE_ALLOCATOR_SYSTEM_CTL=iree_allocator_libc_ctl -DIREE_WHOLE_BUFFER=IREE_HAL_WHOLE_BUFFER"

EXTRA_OECMAKE = "\
  -DVSSDK_DIR=${WORKDIR}/${SYNA_SOURCE_PREFIX} \
  -DCMAKE_BUILD_TYPE=Release \
  -DCMAKE_POSITION_INDEPENDENT_CODE=ON \
  -DSYNAP_SYSROOT_INCLUDEDIR=${RECIPE_SYSROOT}${includedir} \
  -DSYNAP_SYSROOT_LIBDIR=${RECIPE_SYSROOT}${libdir} \
"

EXTRA_OECMAKE:append:aarch64 = " -DENABLE_TFLITERUNTIME=ON"
EXTRA_OECMAKE:append:myna2 = " -DENABLE_EBGRUNTIME=OFF"
EXTRA_OECMAKE:append:klamath = " -DENABLE_EBGRUNTIME=OFF -DENABLE_TORQRUNTIME=ON"

INSANE_SKIP:${PN} += "already-stripped"
PACKAGES = "${PN} ${PN}-dbg ${PN}-dev ${PN}-staticdev"
