# Customer and open-source source changes

This workflow is for a downstream developer who builds published Astra
sources and maintains customizations in their own Yocto layer. Start in an
initialized build shell and ensure the customer layer is in `bblayers.conf`.

1. Identify the active recipe and all source entries using
   [source discovery](source-discovery.md). Check for an existing workspace
   override with `devtool status`.
2. Run `devtool modify <recipe>`. Inspect the workspace source tree and Git
   roots before editing, especially when a recipe fetches nested repositories.
3. Make a focused change, then run `devtool build <recipe>` or
   `bitbake <recipe>`. Run a broader image build when integration requires it.
4. Commit the source changes in the relevant workspace Git repository.
   `devtool` generates patches from commits; uncommitted edits can be omitted.
5. For an ordinary single-repository recipe, run
   `devtool update-recipe <recipe> -a <path-to-customer-layer>` to create or
   update a `.bbappend` and patches in the customer layer. Review the
   generated files and patch paths. If the recipe has nested repositories or
   unusual patch handling, verify the generated patch applies to the intended
   source; do not assume the ordinary flow covers it.
6. Once the customer layer contains the final change, reset the workspace
   override with `devtool reset <recipe>`. Rebuild the recipe with the customer
   layer enabled and confirm the change is present. Keep the customer layer's
   patch and `.bbappend` under version control.

Changes intended for an upstream source repository or for `meta-synaptics`
itself need the owning project's review workflow. Do not submit edits from
`tmp/work` or rely on a workspace-only result as the final artifact.

See the [Yocto Project devtool guide](https://docs.yoctoproject.org/scarthgap/singleindex.html)
for command options supported by the project's Yocto release.
