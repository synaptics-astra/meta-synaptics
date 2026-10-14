SUMMARY = "Install hwrevision and fw_env.configfile to /etc of rescue image"
LICENSE = "CLOSED"

# klamath (sl261x) has an extra sysmgr partition, so the env lives in p6 instead of p5
FW_ENV_CONFIG = "fw_env.config"
FW_ENV_CONFIG:klamath = "fw_env_rescue_klamath.config"
FW_ENV_CONFIG:sl261xnand = "fw_env.config"

SRC_URI = "file://${FW_ENV_CONFIG} \
           file://hwrevision"

PACKAGES = "${PN}"

do_install() {
    install -d ${D}${sysconfdir}
    install -m 0644 ${WORKDIR}/${FW_ENV_CONFIG} ${D}${sysconfdir}/fw_env.config
    install -m 0644 ${WORKDIR}/hwrevision ${D}${sysconfdir}/hwrevision
    sed -i -e "s,@MACHINE@,${MACHINE},g" ${D}${sysconfdir}/hwrevision
}

