# Linux kernel work in the Astra Yocto layer

Start with [source discovery](source-discovery.md) and inspect the selected
`recipes-kernel/linux/linux-syna_*.bb` plus `linux-syna.inc`. The machine
include `conf/machine/include/syna-tiny.inc` defaults `virtual/kernel` to
`linux-syna`; confirm the active provider and recipe in the build shell.

## Identify the Git repository

`linux-syna` fetches the main kernel from `${SYNA_SRC_LINUX_6_12}` and the
Synaptics drivers from `${SYNA_SRC_LINUX_6_12_MODULES}`. The public mappings
in `conf/syna-sources-git.conf` place the second repository under
`drivers/synaptics` in the kernel source tree. Check the Git root of the
specific file before preparing a patch. The kernel metadata cache is another
`SRC_URI` entry and is not either Synaptics source repository.

Linux DTS, shared `.dtsi`, and overlay `.dtso` files belong to the main
kernel repository under `arch/arm64/boot/dts/synaptics/`. The machine
configuration selects the compiled DTB through `SYNA_KERNEL_DTS_FILE` and
overlays through `SYNA_KERNEL_DTBO_FILE`.

## Put patches in the right queue

An ordinary `file://` patch for the main kernel follows the kernel recipe's
normal patch flow. For a change owned by the separate Synaptics driver Git
repository, generate a patch relative to that repository root, for example
with `git format-patch`, and add it to a `.bbappend` in your layer:

```bitbake
FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"
SRC_URI += "file://0001-fix-driver.patch;patchdir=drivers/synaptics"
```

Place the patch under the corresponding `${PN}` directory next to the
`.bbappend`. `classes/syna-kernel-driver-patches.bbclass` applies patches with
that `patchdir` to the nested Git repository after the main kernel patch
queue. Review patches emitted by `devtool`; do not assume a nested-repository
commit was converted to a patch for the correct Git root. Verify the final
layer without a `devtool` override, including a fresh `do_patch` when patch
placement changed.

## Trace configuration and output

- The active `conf/machine/*.conf` selects `SYNA_KERNEL_CONFIG_FILE`,
  `SYNA_KERNEL_DTS_FILE`, and any `SYNA_KERNEL_DTBO_FILE`. The recipe uses a
  layer-supplied defconfig when present and otherwise sets `KBUILD_DEFCONFIG`
  to the source-tree defconfig. It also adds `.cfg` fragments conditionally
  through `SRC_URI`.
- `linux-syna.inc` builds the selected device tree overlays and includes
  the rescue device tree for NAND machine overrides. It bundles
  `core-image-initramfs-boot` and deploys a secured `linux_bootimgs.subimg`.
  Build `linux-syna` and check deploy output when changing a defconfig,
  device tree, boot argument, or kernel packaging.

Inspect the effective values for the chosen machine before changing metadata:

```sh
bitbake-getvar -r linux-syna SRC_URI
bitbake-getvar -r linux-syna S
bitbake-getvar -r linux-syna SYNA_KERNEL_CONFIG_FILE
bitbake-getvar -r linux-syna SYNA_KERNEL_DTS_FILE
bitbake-getvar -r linux-syna SYNA_KERNEL_DTBO_FILE
```

## Investigate driver boot delays

Trace module autoload entries, device aliases, probe results, and power-up
waits together. Multiple Wi-Fi variants can be intentional when the fitted
module is unknown; preserve the configured hardware support when reducing
boot delays.

For SDIO drivers, successful `sdio_register_driver()` registration does not
prove that a supported device was found: registration can succeed when all
matching probes reject the card with `-ENODEV`. Inspect the probe outcomes
before waiting for a successful device notification. Distinguish an observed
unsupported card from a card that has not enumerated yet. Skip settling
delays or success-notification waits only when the observed hardware is
confirmed incompatible; preserve the normal path for supported or unseen
cards. If the decision depends on probes completing during registration,
account for asynchronous probing and callback lifetime explicitly.

Validate each configured variant on its supported hardware when possible.
Report untested variants and verify that the working driver still loads and
the interface operates after the timing change.

When an SDK checkout is available, its
`build/docs/agents/board-boot-debug.md` describes serial/reset capture,
boot identity checks, systemd timing without `systemd-analyze`, and isolated
module experiments. Locate that checkout rather than assuming a sibling
directory exists. A focused module experiment does not establish normal
recipe or image integration; finish with the selected recipe and final
source revision as described above.

## Trace Linux device trees

The [Astra documentation sources](https://github.com/synaptics-astra/doc)
provide the [Yocto developer guide](https://synaptics-astra.github.io/doc/v/latest/yocto.html)
for machine types and the [Linux user guide](https://synaptics-astra.github.io/doc/v/latest/linux/)
for device trees and runtime overlays. Check the active machine configuration
for exact build inputs. These are the default eMMC board selections in this
layer; USB, SPI, XSPI, NAND, and other boards can differ.

| Machine | Linux board `.dts` | SoC `.dtsi` include |
| --- | --- | --- |
| `sl1620` (Myna2) | `myna2-rdk.dts` | `myna2.dtsi` |
| `sl1640` (Platypus) | `platypus-rdk.dts` | `platypus.dtsi` |
| `sl1680` (Dolphin) | `dolphin-rdk.dts` | `dolphin.dtsi` |
| `sl2611` | `sl2611-rdk.dts` | `sl2611.dtsi` |
| `sl2615` | `sl2615-rdk.dts` | `sl2615.dtsi` |
| `sl2619` | `sl2619-rdk.dts` | `sl2619.dtsi` |
| `sl2619-coralboard` | `sl2619-coralboard.dts` | `sl2619.dtsi` |

For example, `sl2619-rdk.dts` includes `sl2619.dtsi` and
`sl261x-rdk-common.dtsi`; the CoralBoard has its own board DTS and common
include. Inspect the include chain before changing a shared `.dtsi`, and
build every affected machine. NAND machine files also select a rescue DTB
with `SYNA_KERNEL_RESCUE_DTS_FILE`. Check its effective value when relevant:

```sh
bitbake-getvar -r linux-syna SYNA_KERNEL_RESCUE_DTS_FILE
```

The Astra Linux user guide describes selecting a compiled overlay at runtime
with U-Boot's `dtbo` environment variable. Building an overlay alone does not
select it at boot.
