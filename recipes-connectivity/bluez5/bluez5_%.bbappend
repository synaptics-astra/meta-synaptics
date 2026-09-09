#/*******************************************************************************
#*
#*             Copyright 2021, Beechwoods Software, Inc.
#*
#*******************************************************************************/

FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI:append = " \
    file://0001-change-service-type-to-notify-for-syna.patch \
    file://0001-enable-userspace-hid-syna.patch \
    file://0001-disable-bond-check-for-syna.patch \
    file://0001-BlueZ-Add-A2DP-high-priority-VSC.patch \
"
