# Copyright 2020, Beechwoods Software, Inc.
# Copyright 2021, Synaptics Incorporated

DESCRIPTION = "Linux Kernel for Synaptics STB SoCs"
SECTION = "kernel"
LICENSE = "GPLv2"
LIC_FILES_CHKSUM = "file://COPYING;md5=6bc538ed5bd9a7fc9398086aedcd7e46"

INITRAMFS_IMAGE = "core-image-initramfs-boot"

require recipes-kernel/linux/linux-yocto.inc

EXTRA_KERNEL_CONFIGME_DEPENDS = ""
do_kernel_configme[depends] += "${EXTRA_KERNEL_CONFIGME_DEPENDS}"
do_bundle_initramfs[depends] += "core-image-initramfs-boot:do_image_complete"

# No extensions to the linux kernel version
LINUX_VERSION_EXTENSION = ""

KERNEL_DEVICETREE = "${SYNA_KERNEL_DTS_FILE}  \
                     ${SYNA_KERNEL_DTBO_FILE} \
                     "
KERNEL_DEVICETREE:slxnand:append = " ${SYNA_KERNEL_RESCUE_DTS_FILE} \
                                     ${SYNA_KERNEL_DTS_FILE}"

KERNEL_DTC_FLAGS += "-@"

COMPATIBLE_MACHINE = "syna"

DEPENDS:append = " lz4-native"
DEPENDS:append:syna = " \
    synasdk-tools-native \
    synasdk-security-native \
    synasdk-config-native \
    vim-native \
"

CMDLINE_EMMC_BOOT = "net.ifnames=0 console=ttyS0,115200 rootwait rootfstype=ext4"
CMDLINE_EARLY_BOOT = "shell earlycon console=ttyS0,115200 rootwait rootfstype=ext4"
CMDLINE_NAND_BOOT = "console=ttyS0,115200 ro rootfstype=ubifs ubi.mtd=rootfs root=/dev/ubi0_0 rootwait"
CMDLINE_EMMC_BOOT:slxusb = "${CMDLINE_EARLY_BOOT}"
CMDLINE_EMMC_BOOT:slxspi = "${CMDLINE_EARLY_BOOT}"
CMDLINE_EMMC_BOOT:slxnand = "${CMDLINE_NAND_BOOT}"
CMDLINE_EMMC_BOOT:append = "${@bb.utils.contains('KGDB_ENABLE', '1', ' kgdboc=ttyS0,115200', '', d)}"
CMDLINE_EMMC_BOOT:append = "${@bb.utils.contains('KGDB_WAIT', '1', ' kgdbwait', '', d)}"

# Set the verbosity of kernel messages during runtime
# You can define CMDLINE_DEBUG in your local.conf or distro.conf to override this behaviour
# Possible values: "quiet", "debug" or ""
# Defaults to "" because "debug" is very noisy with systemd
CMDLINE_DEBUG ?= ""
CMDLINE_EMMC_BOOT:append = " ${CMDLINE_DEBUG}"

CMDLINE:syna = "${CMDLINE_EMMC_BOOT}"

inherit syna-security syna-kernel-driver-patches
require recipes-devtools/synasdk/synasdk-config.inc

do_compile:append() {

    unset DTC_FLAGS;

    for dtbf in ${SYNA_KERNEL_DTBO_FILE}; do
        dtb=`normalize_dtb "$dtbf"`
        oe_runmake $dtb CC="${KERNEL_CC} $cc_extra " LD="${KERNEL_LD}" ${KERNEL_EXTRA_ARGS}
    done
}


do_deploy:append() {

    dtb_name=${SYNA_KERNEL_DTS_FILE}
    dtb_name=${dtb_name##*/}
    dtb_name=${dtb_name%%.*}
    echo "dtb_name = $dtb_name"

    . ${CONFIG_FILE}

    . ${CHIP_RC_FILE}

    security_tools_path="${STAGING_DIR_NATIVE}${prefix}/libexec/syna/"
    security_keys_path="${STAGING_DATADIR_NATIVE}/syna/keys/${syna_chip_name}/${syna_chip_rev}"

    # Compress the kernel with lz4
    cat ${DEPLOYDIR}/${KERNEL_IMAGETYPE}-initramfs-${MACHINE}.bin | lz4 -f -9 -B4 > ${D}/boot/${KERNEL_IMAGETYPE}-${PV}.lz4
    # Combine Kernel Image and Device Tree in a single image
    genimg -n boot -V 0 -v 0 -i LNXB -d ${D}/boot/${KERNEL_IMAGETYPE}-${PV}.lz4 -i LDTB -d ${D}/boot/${dtb_name}.dtb -o ${DEPLOYDIR}/lz4Image-dtb.${dtb_name}
    # Pack with mkbootimg
    mkbootimg --kernel ${DEPLOYDIR}/lz4Image-dtb.${dtb_name} --cmdline "${CMDLINE}" --base 0x05000000 --output ${DEPLOYDIR}/linux_bootimgs_raw.bin
    # Generate Secure Image
    if [ "is${CONFIG_GENX_ENABLE}" = "isy" ]; then
        ${security_tools_path}in_extras.py "LINUX_KERNEL" ${DEPLOYDIR}/in_linux_kernel.bin 0x00000001
        #call internal function
        genx_secure_image "LINUX_KERNEL" "ree" ${DEPLOYDIR}/in_linux_kernel.bin 0x0 ${DEPLOYDIR}/linux_bootimgs_raw.bin ${DEPLOYDIR}/linux_bootimgs_en.bin
    else
        gen_secure_image --code-type=5 --add-custk-store=0 --add-ersak-store=0 --chip-name=${syna_chip_name} --chip-rev=${syna_chip_rev} --market-id=`printf 0x%x ${syna_chip_mid}` --workdir-security-tools=${security_tools_path} --workdir-security-keys=${security_keys_path}  --input-file=${DEPLOYDIR}/linux_bootimgs_raw.bin --output-file=${DEPLOYDIR}/linux_bootimgs_en.bin
    fi
    # Generate subimg
    if [ "is${CONFIG_NO_PREPEND_IMG_INFO}" = "isy" ]; then
        cp ${DEPLOYDIR}/linux_bootimgs_en.bin ${DEPLOYDIR}/linux_bootimgs.subimg
    else
        prepend_image_info.sh ${DEPLOYDIR}/linux_bootimgs_en.bin ${DEPLOYDIR}/linux_bootimgs.subimg
    fi
    # Cleanup intermediate files
    rm -f ${DEPLOYDIR}/lz4Image-dtb.${dtb_name} ${DEPLOYDIR}/lz4Image-dtb.${dtb_name}.header ${DEPLOYDIR}/linux_bootimgs_raw.bin ${DEPLOYDIR}/linux_bootimgs_en.bin
}

# Kernel modules for Platypus and Dolphin
# berlin_bm, vpu, syna_drm, pvrsrvkm, bcmdhd, ovp_v4l2, tsp drivers are loaded by systemd-udevd-kernel.socket
# without MODULE_DEVICE_TABLE in module source, will not be auto loaded by udev
KERNEL_MODULE_AUTOLOAD:append = " \
    rpi-panel-attiny-regulator \
    edt-ft5x06 \
    panel-waveshare-dsi \
    waveshare-panel-regulator \
    panel-waveshare-dsi-v2 \
    goodix_ts \
    synadhd103 \
    synadhd591 \
    synadhd361 \
"

KERNEL_MODULE_AUTOLOAD:append = "${@bb.utils.contains('DISTRO_FEATURES', 'smp', ' m2m', '', d)}"

KERNEL_MODULE_AUTOLOAD:append:dolphin = " \
    isp \
    vvcam_vb \
    vvcam_isp \
    vvcam_video \
    vvcam_isp_subdev \
    hrx_v4l2 \
"

KERNEL_MODULE_AUTOLOAD:append:klamath = " syna_drm "

KERNEL_MODULE_PROBECONF:append = "syna_drm "
KERNEL_MODULE_PROBECONF:append = "pvrsrvkm "
KERNEL_MODULE_PROBECONF:append = "vpu "
KERNEL_MODULE_PROBECONF:append = "${@bb.utils.contains('DISTRO_FEATURES', 'smp', 'm2m', '', d)}"

module_conf_syna_drm = "softdep syna_drm pre: berlin_bm rpi-panel-attiny-regulator panel-waveshare-dsi waveshare-panel-regulator panel-waveshare-dsi-v2 goodix_ts${@'\n'}options syna_drm hdmi_preferred_mode=1920x1080"
module_conf_pvrsrvkm = "softdep pvrsrvkm pre: syna_drm"

module_conf_vpu = "softdep vpu pre: berlin_bm"
module_conf_m2m = "${@bb.utils.contains('DISTRO_FEATURES', 'smp', 'softdep m2m pre: berlin_bm tsp', '', d)}"
