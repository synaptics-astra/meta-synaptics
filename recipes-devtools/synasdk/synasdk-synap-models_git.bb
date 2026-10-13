DESCRIPTION = "SyNAP models"
SECTION = "devtools"
LICENSE = "CLOSED"
LICENSE_FLAGS = "Synaptics-EULA"
PR = "r2"

inherit allarch

COMPATIBLE_MACHINE = "syna"

SRC_URI = "${SYNA_SRC_SYNAP_RELEASE}"

SRCREV = "${SYNA_SRCREV_SYNAP_RELEASE}"

PV = "${SYNAP_VERSION}+git${SRCPV}"

S = "${WORKDIR}/${SYNA_SOURCE_PREFIX}/synap/release"

MODELS_DIR:dolphin = "dolphin"
MODELS_DIR:platypus = "platypus"
MODELS_DIR:myna2 = "myna2"
MODELS_DIR:klamath = "klamath"

FILES:${PN} = "${datadir}/synap/models"
FILES:${PN} += "${datadir}/synap/vxk"

INSANE_SKIP:${PN} += "buildpaths"

# Replace -mcpu=cortex-a55+crypto with the equivalent -march so that
# IREE's per-file -march flags (armv8.2-a+fp16fml, etc.) don't conflict.
TARGET_CFLAGS := "${@d.getVar('TARGET_CFLAGS').replace('-mcpu=cortex-a55+crypto', '-march=armv8.2-a+crypto')}"
TARGET_CXXFLAGS := "${@d.getVar('TARGET_CXXFLAGS').replace('-mcpu=cortex-a55+crypto', '-march=armv8.2-a+crypto')}"

do_install () {

    install -m 0755 -d ${D}${datadir}/synap/models

    if [ -d ${S}/models/${MODELS_DIR}/ ]; then
        cp -R --no-dereference --preserve=mode,links -v ${S}/models/${MODELS_DIR}/* ${D}${datadir}/synap/models
    else
        touch ${D}${datadir}/synap/models/placeholder
    fi

    if [ -d ${S}/vxk/${MODELS_DIR} ]; then
        install -m 0755 -d ${D}${datadir}/synap/vxk
        cp -R --no-dereference --preserve=mode,links -v ${S}/vxk/${MODELS_DIR}/* ${D}${datadir}/synap/vxk
    fi
}
