#/*******************************************************************************
#*
#*             Copyright 2020, Beechwoods Software, Inc.
#*
#*******************************************************************************/

SOC_FAMILY = "syna"
include conf/machine/include/soc-family.inc

SERIAL_CONSOLES = "115200;ttyS0"

IMAGE_CLASSES += "image_synaimg"
# image_wic_synasd is only active if "wic" is added to IMAGE_FSTYPES.
IMAGE_CLASSES += "image_wic_synasd"
IMAGE_FSTYPES ?= "synaimg"

KERNEL_IMAGETYPE ?= "Image"

MACHINE_FEATURES += "apm usbhost keyboard vfat alsa"

MACHINE_EXTRA_RRECOMMENDS += " \
    kernel-modules \
    kernel-firmware-sdsd8997-combo-v4 \
    linux-firmware-syna \
    resize-helper \
"

# Synaptics BSP default providers
PREFERRED_PROVIDER_virtual/bootloader ?= "syna-u-boot"
PREFERRED_PROVIDER_virtual/kernel ?= "linux-syna"
