IMAGE_INSTALL:append = " \
    android-tools \
    android-tools-adbd \
    ncm-gadget-conf-configfs \
    iperf2 \
    iperf3 \
    ethtool \
    init-ifupdown \
    net-tools \
    tcpdump \
    pciutils \
    iputils \
    zip \
    networkmanager \
    networkmanager-nmcli \
"

IMAGE_INSTALL:append:platypus = " \
    pulseaudio \
"

IMAGE_INSTALL:append:dolphin = " \
    pulseaudio \
"

IMAGE_INSTALL:append:myna2 = " \
    pulseaudio \
"

IMAGE_INSTALL:append = " \
    evtest \
"

IMAGE_INSTALL:remove = " \
    ofono \
    connman \
    connman-gnome \
    connman-conf \
    packagegroup-core-tools-testapps \
"

PACKAGE_EXCLUDE:append = " \
    ofono \
    connman \
    connman-gnome \
    connman-conf \
    connman-client \
    connman-tools \
    packagegroup-core-tools-testapps \
"

#Fix me
#ROOTFS_POSTPROCESS_COMMAND in android-tools bb file does not work
#Add it here to workaround it
android_tools_enable_devmode() {
    touch ${IMAGE_ROOTFS}/etc/usb-debugging-enabled
}
ROOTFS_POSTPROCESS_COMMAND += "android_tools_enable_devmode; "

BAD_RECOMMENDATIONS += "busybox-syslog"
