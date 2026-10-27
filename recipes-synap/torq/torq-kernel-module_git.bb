SUMMARY = "Synaptics TORQ kernel module"
DESCRIPTION = "Out-of-tree kmod built against the staged kernel for SL26xx"

LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://${WORKDIR}/COPYING;md5=6bc538ed5bd9a7fc9398086aedcd7e46"

SRC_URI = "git://github.com/synaptics-torq/torq-compiler.git;protocol=https;branch=v2.3;name=torq_driver;submodules=1;subpath=runtime/torq_hw/hal/SL2610;destsuffix=git/runtime/torq_hw/hal/SL2610"
SRC_URI += "file://COPYING"

SRCREV_torq_driver = "1e4bbce9e65667eb523bface27a00ced8549d671"


PV = "2.3.0+git${SRCPV}"

S = "${WORKDIR}/git/runtime/torq_hw/hal/SL2610"
B = "${WORKDIR}/build"

inherit module

do_configure[cleandirs] = "${B}"

EXTRA_OEMAKE = "\
  -C ${STAGING_KERNEL_DIR} M=${S}"

MODULES_MODULE_SYMVERS_LOCATION = "."
do_compile:append() {
    install -d ${B}
    [ -f ${S}/Module.symvers ] || touch ${S}/Module.symvers
    [ -f ${B}/Module.symvers ] || ln -s ${S}/Module.symvers ${B}/Module.symvers
}

do_install:append() {
    if [ -f ${D}${includedir}/torq-kernel-module/Module.symvers ]; then
        sed -i -e "s|${TMPDIR}||g" ${D}${includedir}/torq-kernel-module/Module.symvers
    fi
    rm -f ${D}/lib/modules/${KERNEL_VERSION}/extra/modules.order.* || true
}

RPROVIDES:${PN} += "kernel-module-syna_npu"
KERNEL_MODULE_AUTOLOAD:append = " syna_npu"
KERNEL_MODULE_PROBECONF:append = " syna_npu"

COMPATIBLE_MACHINE = "syna"
