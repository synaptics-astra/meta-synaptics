import os
import subprocess
import time
from collections import namedtuple

def check_command(command, output):
    if output:
        print(f"Command '{command}' output: {output}")

def run_command(command):
    try:
        result = subprocess.run(command, shell=True, capture_output=True, text=True, timeout=5)
        if result.returncode != 0:
            print(f"[ERROR] Command failed: {command}")
            print(f"stderr: {result.stderr.strip()}")
            return ""
        return result.stdout.strip()
    except subprocess.TimeoutExpired:
        print(f"[ERROR] Command timed out: {command}")
        return ""
    except FileNotFoundError:
        print(f"[ERROR] Command not found: {command}")
        return ""

def flush_ipv6(interface="wlan0"):
    print(f"[IPv6] Flushing stale IPv6 state on {interface}...")
    run_command(f"ip -6 addr flush dev {interface} scope global")
    run_command(f"ip -6 route flush dev {interface}")
    run_command(f"sysctl -w net.ipv6.conf.{interface}.disable_ipv6=1")
    time.sleep(1)
    run_command(f"sysctl -w net.ipv6.conf.{interface}.disable_ipv6=0")
    print(f"[IPv6] Flush complete on {interface}.")

def is_authenticated():
    status_output = run_command("wpa_cli -i wlan0 status")
    return "wpa_state=COMPLETED" in status_output

# --- WPA supplicant security profiles ---------------------------------------
# Table-driven security selection. Each profile describes how to build the
# wpa_supplicant network block for a given auth type.
#   name        : label used in logs
#   match       : predicate (auth, psk) -> bool; first matching profile wins
#   key_mgmt    : value for the key_mgmt= line
#   ieee80211w  : PMF level (None omits the line; 1 = optional, 2 = required)
#   psk_style   : "none"   -> no psk line (open network)
#                 "raw"    -> psk=<hash>        (PSK hash, unquoted)
#                 "quoted" -> psk="<password>"  (SAE, plain password)
#
# To support a new auth/PMF combination, add ONE line to SECURITY_PROFILES.
# Order matters: profiles are evaluated top to bottom, so put more specific
# matches before the generic WPA-PSK fallback at the end.
SecurityProfile = namedtuple(
    "SecurityProfile", ["name", "match", "key_mgmt", "ieee80211w", "psk_style"]
)

# Mapping of RSN "Authentication suites" -> wpa_supplicant settings:
#   Authentication suites   RSN Capabilities   key_mgmt                  ieee80211w
#   PSK                     0x0000 (no MFP)    WPA-PSK                   0
#   PSK + SHA-256           MFP-capable        WPA-PSK WPA-PSK-SHA256    1
#   SAE                     MFP-required       SAE                       2
#   PSK + SAE               MFP-capable        WPA-PSK SAE               1
SECURITY_PROFILES = [
    SecurityProfile(
        "OPEN",
        lambda auth, psk: psk == "",
        "NONE",
        None,
        "none"
    ),

    SecurityProfile(
        "SAE",
        lambda auth, psk: "SAE" in auth and "PSK" not in auth,
        "SAE",
        2,
        "quoted"
    ),

    SecurityProfile(
        "PSK-SAE",
        lambda auth, psk: "SAE" in auth and "PSK" in auth,
        "WPA-PSK SAE",
        1,
        "quoted"      # <-- changed from raw
    ),

    SecurityProfile(
        "PSK-SHA256",
        lambda auth, psk: "SHA-256" in auth or "SHA256" in auth,
        "WPA-PSK WPA-PSK-SHA256",
        1,
        "raw"
    ),

    SecurityProfile(
        "WPA-PSK",
        lambda auth, psk: True,
        "WPA-PSK",
        0,
        "raw"
    ),
]

def _select_security_profile(auth, psk):
    for profile in SECURITY_PROFILES:
        if profile.match(auth, psk):
            return profile
    return SECURITY_PROFILES[-1]

def _build_wpa_config(ssid, psk, profile):
    lines = [
        "ctrl_interface=/var/run/wpa_supplicant",
        "ctrl_interface_group=0",
        "update_config=1",
        "network={",
        f'    ssid="{ssid}"',
    ]
    if profile.psk_style == "raw":
        lines.append(f"    psk={psk}")
    elif profile.psk_style == "quoted":
        lines.append(f'    psk="{psk}"')
    lines.append(f"    key_mgmt={profile.key_mgmt}")
    lines.append("    scan_ssid=1")
    if profile.ieee80211w is not None:
        lines.append(f"    ieee80211w={profile.ieee80211w}")
    lines.append("}")
    return "\n".join(lines) + "\n"

def wifi_connection(ssid, psk, auth, password):
    run_command("ifconfig wlan0 up")
    run_command("killall udhcpc")
    run_command("killall wpa_supplicant")
    print("Creating the WPA Supplicant configuration directory...")
    os.makedirs("/etc/wpa_supplicant", exist_ok=True)
    result = subprocess.run("iw dev | awk '$1==\"Interface\"{print $2}' | head -n 1",
                            shell=True, capture_output=True, text=True)
    if result.returncode != 0 or not result.stdout.strip():
        print("[ERROR] Failed to detect wireless interface.")
        return False
    interface = result.stdout.strip()
    config_file = f"/etc/wpa_supplicant/wpa_supplicant-{interface}.conf"
    profile = _select_security_profile(auth, psk)
    print(f"[AUTH] {profile.name} network for '{ssid}' (auth='{auth}')")
    config_content = _build_wpa_config(ssid, psk, profile)
    print("config file: ", config_content)
    with open(config_file, "w") as f:
        f.write(config_content)
    print("Restarting the wpa_supplicant service...")
    run_command("systemctl restart wpa_supplicant@wlan0.service")
    retries = 0
    print(run_command("iw dev wlan0 link"))
    while not is_authenticated():
        if retries >= 5:
            print("Error: Failed to authenticate with the network.")
            return False
        print("Waiting for authentication...")
        time.sleep(4)
        retries += 1

    flush_ipv6(interface)

    with open("/etc/wifi_gui_connected", "w") as f:
        f.write("gui:true\n")
    run_command(f"udhcpc -i {interface}")
    return True
