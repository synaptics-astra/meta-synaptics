DESCRIPTION = "Inclusion of hardware revision and fw_env.config"
LICENSE = "CLOSED"

FW_ENV_CONFIG = "fw_env_${MACHINE}.config"
FW_ENV_CONFIG:klamath = "fw_env_klamath.config"

# klamath (sl261x) has an extra sysmgr partition, so the env lives in p6 instead of p5
FW_ENV_RESCUE_CONFIG = "fw_env_rescue.config"
FW_ENV_RESCUE_CONFIG:klamath = "fw_env_rescue_klamath.config"
FW_ENV_RESCUE_CONFIG:sl261xnand = "fw_env_rescue.config"

SRC_URI = "file://hwrevision \
           file://${FW_ENV_CONFIG} \
           file://${FW_ENV_RESCUE_CONFIG} \
           file://www"

do_install() {
    install -d ${D}${sysconfdir}
    install -m 0644 ${WORKDIR}/hwrevision ${D}${sysconfdir}/hwrevision
    if [ "${ENABLE_RESCUE_MODE}" = "1" ]; then
        install -m 0644 ${WORKDIR}/${FW_ENV_RESCUE_CONFIG} ${D}${sysconfdir}/fw_env.config
    else
        install -m 0644 ${WORKDIR}/${FW_ENV_CONFIG} ${D}${sysconfdir}/fw_env.config
    fi
    install -d ${D}${sysconfdir}/www
    cp -r ${WORKDIR}/www/* ${D}${sysconfdir}/www/
    sed -i -e 's,@MACHINE@,'${MACHINE}',g' \
        ${D}${sysconfdir}/hwrevision
}
