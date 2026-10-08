# Astra Yocto layer: working guide

This repository contains the `meta-synaptics` Yocto layer for Synaptics
Astra. In a multi-repository checkout, the checkout root and source
repositories have their own Git histories. These instructions apply to changes
in this layer.

## Start with the active build

- Identify the build directory, `MACHINE`, and active layers before changing a
  recipe. From the Yocto checkout root, source
  `meta-synaptics/setup/setup-environment` to create or enter a public build.
  The setup script changes the current directory to the build directory.
- In an initialized build shell, use `bitbake-layers show-recipes <recipe>` and
  `bitbake-getvar -r <recipe> FILE`, `SRC_URI`, `S`, and `WORKDIR` to find the
  selected recipe and source. Check `devtool status` for a workspace override.
- Recipe metadata in this layer is versioned. Sources under `tmp/work` and
  `workspace/sources` are build or development copies; their paths depend on
  the active configuration. Follow [source discovery](docs/agents/source-discovery.md)
  before deciding where a final change belongs.

For U-Boot or its device tree, read the
[U-Boot guide](docs/agents/u-boot.md) before editing sources.

## Choose the contribution path

- For a customer or open-source change, use the
  [customer workflow](docs/agents/customer-workflow.md). Put customer changes
  and patches in the customer's own layer unless the task explicitly targets
  this upstream layer or another source repository.
- For kernel, driver, or Linux device tree work, read the
  [Linux kernel guide](docs/agents/linux-kernel.md) before editing sources.
- Do not treat a successful edit in `tmp/work` as a deliverable. Validate the
  final patch, metadata change, or source commit through the normal recipe
  build after removing any temporary `devtool` override.

## Validate the affected scope

For recipe, append, class, or layer configuration reviews, read
[astra-recipe-review](agent-skills/astra-recipe-review/SKILL.md). It covers
dependency types, package ownership, overrides, source and license metadata,
and dynamic-layer activation. Use the active release's documentation.

For metadata changes, inspect the effective recipe variables, build the
affected recipe, and check the final diff. For source changes, build through
`devtool` while developing, then build again from the final layer or source
revision. Escalate to an image build when the change affects integration or
image contents. Report which build directory and `MACHINE` were tested.

## Improve this guidance as you work

When a task reveals a verified, reusable fact that would save another
developer time, capture it in this repository. Examples include a source
ownership rule, a working build or validation command, a `devtool` exception,
or a correction to these instructions. Keep brief rules in `AGENTS.md` and
longer procedures in `docs/agents/`. When a finding corrects or improves a
skill's workflow, update the relevant skill under `agent-skills/` instead
of duplicating its procedure in the guide. Keep the change focused on the
verified finding; add a new skill only when a distinct reusable workflow
needs one. Edit tracked originals rather than manifest-installed copies.
Include the command or metadata that
verified the fact. Do not add one-off logs, local paths, credentials, or
unverified guesses. All guidance here must be suitable for customers.

If the fact is clear, make the documentation edit with the task and point it
out for review. If the right wording depends on the engineer's knowledge,
suggest one concrete addition and its target file, then ask for the missing
detail. Skip the prompt when the task yielded nothing reusable.
