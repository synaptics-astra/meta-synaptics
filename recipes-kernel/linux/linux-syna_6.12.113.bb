LINUX_VERSION ?= "6.12.113"
PR = "r1"

require linux-syna.inc
LIC_FILES_CHKSUM = "file://COPYING;md5=6bc538ed5bd9a7fc9398086aedcd7e46"

S = "${WORKDIR}/git"

SRC_URI = " \
    ${SYNA_SRC_LINUX_6_12} \
    file://add-full-hid-support.cfg \
    file://devmem.cfg \
    file://iptables.cfg \
    git://git.yoctoproject.org/yocto-kernel-cache;type=kmeta;name=meta;branch=yocto-6.12;destsuffix=${KMETA} \
"

SRC_URI += "${SYNA_SRC_LINUX_6_12_MODULES}"

KMETA = "kernel-meta"

SRCREV_meta = "4b64f290ab9ca1947c3848e049768421f74bf263"
SRCREV_linux_main = "${SYNA_SRCREV_LINUX_6_12}"
SRCREV_linux_drivers_synaptics = "${SYNA_SRCREV_LINUX_6_12_MODULES}"

SRC_URI += "${@bb.utils.contains('DISTRO_FEATURES', 'systemd', 'file://systemd.cfg', '', d)}"
SRC_URI += "${@bb.utils.contains('DISTRO_FEATURES', 'bluetooth', 'file://add-bcm-bt-driver.cfg', '', d)}"
SRC_URI += "${@bb.utils.contains('KGDB_ENABLE', '1', ' \
    file://0001-kgdb_Fix_incorrect_single_stepping_into_the_irq_handle.patch \
    file://debug_info.cfg \
    file://kgdb.cfg', '', d)}"
SRC_URI += "${@bb.utils.contains('DISTRO_FEATURES', 'virtualization', 'file://add-docker.cfg', '', d)}"
SRC_URI += "${@bb.utils.contains('DISTRO_FEATURES', 'selinux', 'file://selinux.cfg', '', d)}"
SRC_URI += "${@bb.utils.contains('DISTRO_FEATURES', 'smp', 'file://syna-smp.cfg', '', d)}"
SRC_URI:append:klamath = " file://0001-ov5647-add-flip-ctrls-and-1280x720p.patch"
SRC_URI:append:klamath = " file://0002-ov5647-initialize-manual-exposure-and-gain.patch"
SRC_URI:append:sl2619-coralboard = " file://gpio-led.cfg"
SRC_URI:append:sl2619-coralboard = " file://usb_ethernet_adapter.cfg"
KERNEL_EXTRA_ARGS:append = "${@bb.utils.contains('DISTRO_FEATURES', 'smp', '', 'CONFIG_SMP_OFF=y', d)}"
python () {
    # append defconfig if exists
    import os
    defconfig = d.getVar('THISDIR') + '/files/' + d.getVar('SYNA_KERNEL_CONFIG_FILE')
    if not os.path.exists(defconfig):
        d.setVar("KBUILD_DEFCONFIG", "${SYNA_KERNEL_CONFIG_FILE}")
        d.setVar("KCONFIG_MODE", "--alldefconfig")
    else :
        append_src_uri = d.getVar('SRC_URI') + " file://" + d.getVar('SYNA_KERNEL_CONFIG_FILE')
        d.setVar("SRC_URI", append_src_uri)

    # OpenBMC loads in kernel features via other mechanisms so this check
    # in the kernel-yocto.bbclass is not required
    d.setVar("KERNEL_DANGLING_FEATURES_WARN_ONLY","1")
}

python () {
    import datetime
    import time
    epoch = int(time.time())
    revision = d.getVar("SYNA_SDK_REVISION") or ""
    if revision:
        timestamp = revision.split("_")[-1]
        dt = datetime.datetime.strptime(timestamp, "%Y%m%d%H%M")
        epoch = int(dt.timestamp())
        bb.note("SOURCE_DATE_EPOCH forced from SYNA_SDK_REVISION (%s): %s" % (revision, epoch))
    else:
        bb.note("SOURCE_DATE_EPOCH set to current local time: %s" % epoch)
    d.setVar("SOURCE_DATE_EPOCH", str(epoch))
}

COMPATIBLE_MACHINE = "syna"
PACKAGE_ARCH = "${MACHINE_ARCH}"
