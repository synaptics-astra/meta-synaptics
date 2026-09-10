# Apply kernel patches that target the separately fetched Synaptics driver
# repository.  kernel-yocto intentionally excludes SRC_URI patches with a
# patchdir from its main kernel patch queue, since that queue is tied to the
# main kernel Git repository.
#
# Consumers can use the standard patchdir syntax from a bbappend:
#
#   SRC_URI += "file://0001-customize-driver.patch;patchdir=drivers/synaptics"
#
# Patches must be generated relative to the driver repository root.

SYNA_KERNEL_DRIVER_PATCHDIR ?= "drivers/synaptics"

python syna_apply_kernel_driver_patches() {
    import os

    import bb.fetch2
    import bb.process
    import oe.patch

    configured_patchdir = os.path.normpath(
        d.getVar("SYNA_KERNEL_DRIVER_PATCHDIR") or "drivers/synaptics"
    )

    if os.path.isabs(configured_patchdir) or configured_patchdir == ".." or configured_patchdir.startswith(".." + os.sep):
        bb.fatal("SYNA_KERNEL_DRIVER_PATCHDIR must be a directory below S")

    source_dir = os.path.realpath(d.getVar("S"))
    target_dir = os.path.realpath(os.path.join(source_dir, configured_patchdir))

    try:
        if os.path.commonpath([source_dir, target_dir]) != source_dir:
            bb.fatal("SYNA_KERNEL_DRIVER_PATCHDIR resolves outside S: %s" % target_dir)
    except ValueError:
        bb.fatal("SYNA_KERNEL_DRIVER_PATCHDIR resolves outside S: %s" % target_dir)

    driver_patches = []
    for patch_url in oe.patch.src_patches(d):
        _, _, local, _, _, parameters = bb.fetch.decodeurl(patch_url)
        patchdir = parameters.get("patchdir")
        if patchdir and os.path.normpath(patchdir) == configured_patchdir:
            driver_patches.append((local, parameters))

    if not driver_patches:
        return

    if not os.path.isdir(target_dir):
        bb.fatal(
            "Synaptics kernel driver patch directory does not exist: %s" % target_dir
        )

    try:
        repo_root, _ = bb.process.run(
            ["git", "rev-parse", "--show-toplevel"],
            cwd=target_dir,
            shell=False,
        )
    except bb.process.ExecutionError as error:
        bb.fatal(
            "Cannot locate the Git repository containing %s:\n%s"
            % (target_dir, error)
        )

    repo_root = os.path.realpath(repo_root.strip())
    directory_option = None
    if repo_root != target_dir:
        try:
            if os.path.commonpath([repo_root, target_dir]) != repo_root:
                bb.fatal(
                    "Driver patch directory %s is outside its Git repository %s"
                    % (target_dir, repo_root)
                )
        except ValueError:
            bb.fatal(
                "Driver patch directory %s is outside its Git repository %s"
                % (target_dir, repo_root)
            )
        directory_option = "--directory=%s" % os.path.relpath(target_dir, repo_root)

    for patch_file, parameters in driver_patches:
        patch_name = parameters.get("patchname") or os.path.basename(patch_file)
        strip_level = parameters.get("striplevel", "1")

        reverse_check = [
            "git", "apply", "--reverse", "--check", "-p%s" % strip_level
        ]
        if directory_option:
            reverse_check.append(directory_option)
        reverse_check.append(patch_file)

        try:
            bb.process.run(reverse_check, cwd=repo_root, shell=False)
        except bb.process.ExecutionError:
            pass
        else:
            bb.note(
                "Synaptics kernel driver patch '%s' is already applied; skipping"
                % patch_name
            )
            continue

        bb.note(
            "Applying Synaptics kernel driver patch '%s' in %s"
            % (patch_name, target_dir)
        )

        command = ["git"]
        patch_user = d.getVar("PATCH_GIT_USER_NAME")
        patch_email = d.getVar("PATCH_GIT_USER_EMAIL")
        if patch_user:
            command.extend(["-c", "user.name=%s" % patch_user])
        if patch_email:
            command.extend(["-c", "user.email=%s" % patch_email])
        command.extend([
            "am", "-3", "--keep-cr", "--no-scissors", "-p%s" % strip_level
        ])
        if directory_option:
            command.append(directory_option)
        command.append(patch_file)

        try:
            bb.process.run(command, cwd=repo_root, shell=False)
        except bb.process.ExecutionError as error:
            try:
                bb.process.run(
                    ["git", "am", "--abort"], cwd=repo_root, shell=False
                )
            except bb.process.ExecutionError:
                pass
            bb.fatal(
                "Applying Synaptics kernel driver patch '%s' in %s failed:\n%s"
                % (patch_name, target_dir, error)
            )
}

# kernel-yocto applies the main repository's queue in do_patch.  Process the
# separately owned driver paths immediately afterwards and before configuration.
do_patch[postfuncs] += "syna_apply_kernel_driver_patches"
