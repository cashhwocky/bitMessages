#!/usr/bin/env bash
# Read-only prerequisites check. No root, installation, role changes, or IMS registration.
set -euo pipefail
command -v adb >/dev/null || { echo "adb is required"; exit 1; }
adb get-state >/dev/null
echo "Android SDK: $(adb shell getprop ro.build.version.sdk | tr -d '\r')"
echo "Device: $(adb shell getprop ro.product.device | tr -d '\r')"
features="$(adb shell pm list features | tr -d '\r')"
for feature in android.hardware.telephony.ims android.hardware.telephony.ims.singlereg; do
    if grep -Fxq "feature:$feature" <<< "$features"; then
        printf '%s: advertised\n' "$feature"
    else
        printf '%s: not advertised\n' "$feature"
    fi
done
echo "bitMessages package locations (if installed):"
adb shell pm path com.bitdroid.messages || true
echo "Default SMS role holder:"
adb shell cmd role holders android.app.role.SMS 2>/dev/null || echo "Role query unavailable"
echo "AOSP source availability:"
root="${1:-$HOME/android/lineage}"
sample="$root/packages/services/Telephony/testapps/TestRcsApp"
if [ -d "$sample" ]; then
    find "$sample" -name Android.bp -o -name SimpleRcsClient.java -o -name RegistrationControllerImpl.java -o -name StaticConfigProvisioningController.java -o -name MinimalCpmChatService.java
else
    echo "TestRcsApp not present at $sample"
fi
echo "Feature declarations alone do not establish actual RCS registration or carrier support."
