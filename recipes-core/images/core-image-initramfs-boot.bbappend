ADBD_RPACKAGES = " initramfs-module-debug \
                   initramfs-module-setup-adbd \
                   android-tools-adbd \
                   ncm-gadget-conf-configfs \
                   android-tools-conf-configfs"

PACKAGE_INSTALL:append:slxusb = " ${ADBD_RPACKAGES}"

PACKAGE_INSTALL:remove:slxspi = "${INITRAMFS_SCRIPTS}"
PACKAGE_INSTALL:append:slxspi = " initramfs-boot"

# Need append 90-rootfs when setting NO_RECOMMENDATIONS 1
PACKAGE_INSTALL:append:slxnand = " initramfs-module-rootfs"
