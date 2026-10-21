# Find the source that an Astra Yocto recipe actually builds

An Astra Yocto build can use a `repo` checkout of independent Git
repositories. BitBake fetches source specified by recipes into a build
directory; `devtool` may override a recipe with a separate workspace
source tree. Never infer a source location from the recipe name or a
previous build's `tmp/work` path.

From an initialized build shell, start with:

```sh
bitbake-layers show-recipes <recipe>
bitbake-getvar -r <recipe> FILE
bitbake-getvar -r <recipe> SRC_URI
bitbake-getvar -r <recipe> S
bitbake-getvar -r <recipe> WORKDIR
devtool status
```

`devtool status` can initialize a missing workspace and add its layer to
`conf/bblayers.conf`. Inspect the configuration before and after running it;
preserve existing workspace content and remove only diagnostic additions
when no workspace override is intended.

`FILE` identifies the selected recipe. Read its `require`, `include`, and
`.bbappend` files before changing metadata. `SRC_URI` identifies every fetched
source and patch. `S` is the source directory used by the recipe; `WORKDIR` is
the recipe's temporary work area. The final values can depend on `MACHINE`,
overrides, and which layers are enabled. If a variable's value is surprising,
use `bitbake -e <recipe>` to inspect its assignment history.

This layer maps source variables in `conf/syna-sources-git.conf` to
published Git repositories. The effective recipe configuration determines
which sources the current build uses.

Some recipes fetch more than one Git repository into one source tree. For
example, inspect the selected `recipes-kernel/linux/linux-syna_*.bb`
recipe before editing `linux-syna`: the main kernel and `drivers/synaptics`
have separate source entries. Check the Git root of the specific file and the
recipe's patch handling. A patch against the main kernel repository does
not automatically become a patch against a nested driver repository. Follow
the [kernel guide](linux-kernel.md) for the supported driver patch syntax.

Before finishing, answer these questions in the change description:

1. Which recipe and machine were built?
2. Which source entry and Git repository owns the changed file?
3. Where will the lasting change live: a source repository, this layer, or a
   downstream layer?
4. Did the final build use that lasting change without a workspace override?
