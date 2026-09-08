python __anonymous() {
    if d.getVar("ENABLE_RESCUE_MODE") == "1":
        d.appendVar("ROOTFS_POSTPROCESS_COMMAND", " remove_swupdate_init_script;")
}

remove_swupdate_init_script () {
    rm -f ${IMAGE_ROOTFS}/etc/init.d/swupdate
}

# swupdate-image only inherits image.bbclass (not core-image.bbclass), so
# "tools-debug" is never a valid IMAGE_FEATURE here even if it's set globally
# via EXTRA_IMAGE_FEATURES in local.conf.
IMAGE_FEATURES:remove = "tools-debug"

# Add extra packages to the rootfs
IMAGE_INSTALL += "kernel-modules \
	openssh \
	openssh-sshd \
	openssh-scp \
	util-linux-lsblk \
	util-linux \
	udev \
	udev-extraconf \
	swupdate-progress \
	libubootenv \
	libubootenv-bin \
	chrony \
	rescue-support \
"

VIRTUAL-RUNTIME_initscripts-swupdate = "\
        ${@bb.utils.contains('DISTRO_FEATURES', 'sysvinit', 'initscripts sysvinit', 'systemd', d)}"
VIRTUAL-RUNTIME_initscripts-swupdate-usb = 'initscripts-swupdate-usb'
IMAGE_INSTALL:remove = "initscripts sysvinit"
IMAGE_INSTALL:append = " \
        ${@bb.utils.contains('SWUPDATE_INIT', 'tiny', '${VIRTUAL-RUNTIME_initscripts-swupdate-usb}', '${VIRTUAL-RUNTIME_initscripts-swupdate}', d)} \
        "

IMAGE_INSTALL:append:sl1620 = " linux-firmware-syna"

# The NAND rescue files are installed in swupdate-image, rather than
# astra-media, for the sl261xnand machines.
IMAGE_INSTALL:append:sl261xnand = " astra-rescue-service synasdk-bootctrl"

# Add cpio.gz to image formats, forcefully
IMAGE_FSTYPES:forcevariable += " cpio.gz"
