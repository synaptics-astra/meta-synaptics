# Keep the Klamath worker limit out of tune-shared packages.
PACKAGE_ARCH:klamath = "${MACHINE_ARCH}"

# Downstream configurations can override the measured default.
SYNA_UDEV_CHILDREN_MAX ??= "4"

do_install:append:klamath() {
    printf '\n# Limit device-event contention on SL261x (Klamath).\nchildren_max=%s\n' \
        '${SYNA_UDEV_CHILDREN_MAX}' >> ${D}${sysconfdir}/udev/udev.conf
}
