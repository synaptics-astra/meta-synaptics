do_install:append() {
  sed -i -e 's/DROPBEAR_EXTRA_ARGS=\"/DROPBEAR_EXTRA_ARGS=\" -W 4194304 /' ${D}${sysconfdir}/default/dropbear
}
