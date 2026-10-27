SUMMARY = "Bluetooth test/debug tool"
DESCRIPTION = "Install prebuilt Bluetooth tools and resources to /opt/btd"
LICENSE = "CLOSED"

SRC_URI = "${SYNA_SRC_APPLICATION}"

SRCREV = "${SYNA_SRCREV_APPLICATION}"

PV = "git${SRCPV}"

COMPATIBLE_MACHINE = "syna"

S = "${WORKDIR}/${SYNA_SOURCE_PREFIX}/application/btd"

RDEPENDS:${PN} += "libatomic"

FILES:${PN} = " \
    /opt/btd \
"

INSANE_SKIP:${PN} = "ldflags dev-so already-stripped"
INHIBIT_PACKAGE_STRIP = "1"
INHIBIT_SYSROOT_STRIP = "1"

SOLIBS = ".so"
FILES_SOLIBSDEV = ""

do_install() {
    install -d ${D}/opt/btd

    install -m 0755 ${S}/bluetoothtbd ${D}/opt/btd/bluetoothtbd
    install -m 0755 ${S}/bluetoothtbd_socketclient ${D}/opt/btd/bluetoothtbd_socketclient
    install -m 0755 ${S}/btd_api_client.py ${D}/opt/btd/btd_api_client.py
    install -m 0755 ${S}/btd_api_service ${D}/opt/btd/btd_api_service
    install -m 0644 ${S}/bt_stack.conf ${D}/opt/btd/bt_stack.conf

    cp -r --no-preserve=ownership ${S}/gen ${D}/opt/btd/gen

    chown -R root:root ${D}
}
