---
name: astra-recipe-review
description: Review Astra Yocto recipes, bbappends, classes, and layer configuration for dependency, packaging, override, source, licensing, and layer activation mistakes. Use for metadata reviews and edits; task failure diagnosis follows the layer's troubleshooting workflow.
---

# Astra recipe and layer review

Read the owning layer's `AGENTS.md` and source-discovery guide. Identify the
active release, machine, distro, selected recipe, and matching appends. Use
the release's official documentation; this layer currently declares
Scarthgap in `conf/layer.conf`, which must be rechecked after upgrades.
Keep customer guidance free of internal source mappings and release details.

## Review effective metadata

Use `bitbake-layers show-recipes <recipe>`, `show-appends`, and `show-layers`
in the initialized build shell. Read includes, inherited classes, and appends
before attributing a value to one file. Use `bitbake-getvar -r <recipe> VAR`
or `bitbake -e <recipe>` to inspect effective values and their assignment
history. A textual match alone does not prove an append or override is active.

Review the parts affected by the change:

- `DEPENDS` names build-time recipe providers; `RDEPENDS:${PN}` names runtime
  packages. Build-time host tools generally need a native provider. Check
  existing classes before adding dependencies they already supply.
- `IMAGE_INSTALL` names packages. Confirm package splits and actual contents
  with `PACKAGES`, `FILES:*`, `${D}`, and `oe-pkgdata-util`; installing files
  does not guarantee that the intended package or image contains them.
- Use the active release's override syntax. Keep necessary spaces in
  `:append`/`:prepend` values and check operator ordering. For appended
  local files, verify `FILESEXTRAPATHS`, immediate expansion, and its trailing
  colon against the actual patch/file search path.
- Check `SRC_URI`, checksums, branches, revisions, and unpack paths. With
  multiple Git sources, inspect named `SRCREV_*` and `SRCREV_FORMAT`.
  Preserve the project's revision policy rather than inserting `${AUTOREV}`
  to work around an unresolved source revision.
- Confirm `LICENSE` and `LIC_FILES_CHKSUM` against source license text. A
  changed checksum requires understanding the license change, not only
  replacing a value. Review patch applicability and upstream status.
- Install into `${D}` using target path variables and declared build tools.
  Check sysroot and cross-compilation behavior before using host binaries.
  Investigate QA messages before adding `INSANE_SKIP` exemptions.
- Review `BBFILES`, `BBFILE_COLLECTIONS`, `LAYERDEPENDS`, and
  `LAYERSERIES_COMPAT`. This layer's optional integrations use
  `BBFILES_DYNAMIC`; confirm the required collection is enabled before
  editing a dynamic-layer recipe. Priority alone does not determine all
  provider/version choices; inspect the active preferences.

For kernel or nested driver patches, follow the layer's kernel guide and
verify the owning Git repository and patch queue. Keep downstream customer
changes in the customer's layer unless the request targets this layer.

## Validate and report

Build the affected recipe after checking effective metadata. For packaging
changes, inspect package data and build the affected image when integration
is in scope. Confirm lasting metadata works without a temporary workspace
override. Run available layer checks supported by the active release and
project, choosing machines affected by the change.

When a full build is blocked and the question is limited to override logic,
isolated BitBake parser checks can provide narrower evidence. Use the active
checkout's BitBake library and representative data stores with declared
machine override tokens and relevant base values. For a `.bbappend`, the
Scarthgap parser supports `BBHandler.handle(path, data, True)` from
`bb.parse.parse_py`; this treats the append as included metadata.

Check affected machines and unaffected controls, including package
architecture, selected install-function additions, and default/custom
configuration values. Record the supplied base values: a minimal data store
does not establish the full recipe, inherited configuration or layer
activation. Report these checks separately from recipe builds, package QA
and image validation; keep normal build validation as the integration step.

Report findings with file locations, active metadata evidence, user-visible
impact, and a focused fix. Distinguish confirmed findings from assumptions
and list the checks actually completed. If no build environment is available,
state the remaining validation rather than treating static review as a build.

Official references for Scarthgap:

- [Variable glossary](https://docs.yoctoproject.org/scarthgap/ref-manual/variables.html)
- [Layer development](https://docs.yoctoproject.org/scarthgap/dev-manual/layers.html)
