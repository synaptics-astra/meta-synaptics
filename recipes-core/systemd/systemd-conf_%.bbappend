FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

SRC_URI += "file://40-syna-boot-status.conf"

do_install:append() {
    install -D -m 0644 ${WORKDIR}/40-syna-boot-status.conf \
        ${D}${systemd_unitdir}/system.conf.d/40-syna-boot-status.conf
}
