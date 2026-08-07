SUMMARY = "Arm GNU Toolchain - AArch32 target with hard float (arm-linux-gnueabihf)"
LICENSE = "GPL-3.0-with-GCC-exception & GPL-3.0-only"

COMPATIBLE_HOST = "x86_64.*-linux"

FILES:${PN} = "${libexecdir} ${bindir}"

inherit native

INHIBIT_SYSROOT_STRIP = "1"
INHIBIT_PACKAGE_STRIP = "1"
INHIBIT_PACKAGE_DEBUG_SPLIT = "1"
INHIBIT_DEFAULT_DEPS = "1"

LIC_FILES_CHKSUM = "file://${WORKDIR}/EULA.md;md5=f07de3fe6d9f27b0f84627a7bd4bbc4d"

SRC_URI = " \
    https://gitlab.arm.com/api/v4/projects/tooling%2Fgnu-toolchains-for-arm/packages/generic/gnu-toolchain/13.3.rel1/arm-gnu-toolchain-13.3.rel1-x86_64-arm-none-linux-gnueabihf.tar.xz;name=gcc \
    https://gitlab.arm.com/tooling/gnu-toolchains-for-arm/-/raw/releases/13.3.rel1/EULA.md \
"

SRC_URI[sha256sum] = "f625e9c49c44c6c508cde1a5f148029b136a35a1fc1d607172a2028a5dfa2f8b"
SRC_URI[gcc.md5sum] = "6fac3bed7c4624f7d11cf70e1ed96332"
SRC_URI[eula.md5sum] = "f07de3fe6d9f27b0f84627a7bd4bbc4d"

S = "${WORKDIR}/arm-gnu-toolchain-${PV}-x86_64-arm-none-linux-gnueabihf"

do_install() {
    install -d ${D}${bindir} ${D}${libexecdir}/${BP}/
    cp -r ${S}/. ${D}${libexecdir}/${BP}

    # Symlink all executables into bindir
    for f in ${D}${libexecdir}/${BP}/bin/*; do
        ln -rs $f ${D}${bindir}/$(basename $f)
    done
}
