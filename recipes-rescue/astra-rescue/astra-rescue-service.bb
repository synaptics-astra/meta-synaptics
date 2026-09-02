DESCRIPTION = "Install astra-rescue service in target rootfs"
LICENSE = "CLOSED"

python __anonymous() {
    if d.getVar("ENABLE_RESCUE_MODE") != "1":
        raise bb.parse.SkipRecipe("astra-rescue is disabled (ENABLE_RESCUE_MODE != 1)")
}

inherit allarch systemd

RDEPENDS:${PN}:append:sl261xnand = " mtd-utils-ubifs"

SRC_URI += "file://astra-rescue.service \
	    file://rescue-handler"

# Ensure it produces a package
PACKAGES = "${PN}"

do_compile[noexec] = "1"

do_install() {
    # Install the script into /etc
    install -d ${D}${sysconfdir}
    install -m 0755 ${UNPACKDIR}/rescue-handler ${D}${sysconfdir}/rescue-handler

    device="/dev/mmcblk0p2"
    if [ "${MACHINE}" = "sl2619nand" ]; then
        device="/dev/ubi0_1"
    fi
    # Install systemd service
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/astra-rescue.service ${D}${systemd_system_unitdir}/
    sed -i -e "s,@DEVICE@,${device},g" ${D}${systemd_system_unitdir}/astra-rescue.service
}

# Ensure files go into the main package
FILES:${PN} = "${systemd_system_unitdir}/astra-rescue.service ${sysconfdir}/rescue-handler"

# Skip QA warnings about FHS non-standard paths
INSANE_SKIP:${PN} += "installed-vs-shipped"

# Enable systemd service
SYSTEMD_SERVICE:${PN} = "astra-rescue.service"
