# Do not pollute the initrd image with rootfs features
IMAGE_FEATURES = ""

LICENSE = "MIT"

inherit core-image

deltask do_rootfs do_image

# This recipe is only a configuration carrier and has no rootfs.  Disable the
# inherited SPDX task, which otherwise expects rootfs-packages.json from
# do_rootfs.
do_create_rootfs_spdx[noexec] = "1"
do_create_image_spdx[noexec] = "1"
do_create_image_sbom_spdx[noexec] = "1"
