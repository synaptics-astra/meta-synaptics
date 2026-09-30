# U-Boot work in the Astra Yocto layer

Start with [source discovery](source-discovery.md) in the active build shell.
The machine include `conf/machine/include/syna-tiny.inc` defaults
`virtual/bootloader` to `syna-u-boot`, but `syna-bootloader_git.bb` also
provides that virtual target. Confirm the selected provider and recipe before
editing. The relevant metadata is in
`recipes-bsp/syna-bootloader/syna-u-boot_git.bb`.

## Find the source and configuration

- `syna-u-boot` fetches `${SYNA_SRC_UBOOT}` and `${SYNA_SRC_TEE}`. The public
  source mappings are in `conf/syna-sources-git.conf`. The recipe's `S` points
  into `boot/u-boot`; the TEE source is a separate fetch entry. Check the Git
  root of each changed file rather than treating the combined work tree as one
  repository.
- The active `conf/machine/*.conf` selects `UBOOT_MACHINE` (the defconfig)
  and `UBOOT_DTS_FILE`. The recipe requires Yocto's
  `recipes-bsp/u-boot/u-boot-configure.inc`, which configures U-Boot from
  `UBOOT_MACHINE`. Its compile task passes `UBOOT_DTS_FILE` as `EXT_DTB`.
- Machine overrides set `ASTRA_BOOT_TYPE` for USB, SPI, XSPI, or NAND boot.
  Check the effective value before diagnosing a different deploy output.
- U-Boot device trees live under `arch/arm/dts/` in the U-Boot source
  repository. Check the active machine selection before changing a board
  DTS. A Linux DTS change does not change the U-Boot tree.

```sh
bitbake-getvar -r syna-u-boot SRC_URI
bitbake-getvar -r syna-u-boot S
bitbake-getvar -r syna-u-boot UBOOT_MACHINE
bitbake-getvar -r syna-u-boot UBOOT_DTS_FILE
bitbake-getvar -r syna-u-boot ASTRA_BOOT_TYPE
```

## Make and validate a change

For U-Boot source changes, use the [customer workflow](customer-workflow.md)
and make sure the generated patch targets the U-Boot Git root. A change to a
machine's selected defconfig or device tree may instead require a source patch
and a matching machine configuration change.

Build `syna-u-boot` for the affected machine, then inspect the recipe's deploy
output. The recipe generates `bootloader_nopreload.subimg` from the secured
U-Boot binary. USB boot also produces `manifest.yaml`; other boot types
produce partition metadata. A successful `u-boot.bin` compile alone does not
check these deploy steps. Rebuild from the final source revision or customer
layer after removing a `devtool` override.

## Trace U-Boot board selection

The [Astra documentation sources](https://github.com/synaptics-astra/doc)
provide the [Yocto developer guide](https://synaptics-astra.github.io/doc/v/latest/yocto.html)
for machine types. These are the default eMMC U-Boot DTB selections in this
layer; USB, SPI, XSPI, NAND, and other boards can differ.

| Machine | U-Boot DTB |
| --- | --- |
| `sl1620` (Myna2) | `myna2-rdk.dtb` |
| `sl1640` (Platypus) | `platypus-rdk.dtb` |
| `sl1680` (Dolphin) | `dolphin-rdk.dtb` |
| `sl2611` | `klamath-rdk.dtb` |
| `sl2615` | `klamath-rdk.dtb` |
| `sl2619` | `klamath-rdk.dtb` |
| `sl2619-coralboard` | `klamath-coralboard.dtb` |

The recipe passes `arch/arm/dts/${UBOOT_DTS_FILE}` as `EXT_DTB`. Check the
selected `UBOOT_MACHINE` and `UBOOT_DTS_FILE` for the target machine and boot
type. A shared DTB can affect several machines; build each affected target.
