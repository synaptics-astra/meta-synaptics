# Astra Yocto checkout: agent guide

This file is copied to `AGENTS.md` at the root of a `repo` checkout by the
checkout manifest. Its tracked source is
`meta-synaptics/docs/agents/checkout-root.md`; edit that source rather than
the copied file.

A `repo` checkout contains separate Git repositories. The checkout root and
BitBake's `tmp/work` are not source repositories. A task can involve several
layers or fetched source repositories, so identify the owner before editing.

## Find the owning project

1. Identify the active build directory, `MACHINE`, and enabled layers. In an
   initialized build shell, use `bitbake-layers show-layers` and
   `bitbake-layers show-recipes <recipe>` when a recipe is known.
2. For the selected recipe, inspect `bitbake-getvar -r <recipe> FILE`,
   `SRC_URI`, `S`, and `WORKDIR`. Check `devtool status` for a workspace
   override. Source entries can point to different Git repositories.
3. Read `AGENTS.md` in every layer or source repository relevant to the task.
   Follow its links to the applicable topic guide in `docs/agents/`. If the
   owner is still unclear, inspect the recipe, its includes and appends, and
   the Git root of the affected source file.
4. Make lasting changes in the owning source repository or appropriate layer.
   Validate the final revision through the selected recipe without a temporary
   workspace override. Report the tested build directory, `MACHINE`, recipe,
   and source revision.

When a task reveals a verified rule that would help future work, add it to
the relevant repository's guidance. Keep customer-facing guidance suitable
for publication; keep repository-specific details in their owning repository.
