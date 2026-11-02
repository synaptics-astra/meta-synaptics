FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI += " \
    file://bluealsa-override.conf \
    file://0001-Bluetooth-bluealsa-Add-Synaptics-company-ID.patch \
    file://0002-a-backport-of-upstream-BlueALSA-commit-5466efc-Fix-t.patch \
"

do_install:append() {
    install -d ${D}${systemd_system_unitdir}/bluealsa.service.d
    install -m 0644 ${WORKDIR}/bluealsa-override.conf ${D}${systemd_system_unitdir}/bluealsa.service.d/override.conf
}

FILES:${PN} += "${systemd_system_unitdir}/bluealsa.service.d/override.conf"