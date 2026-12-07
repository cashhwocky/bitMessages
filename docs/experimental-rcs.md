# Pixel-specific native RCS experiment

Based on the 0.8.0 Nothing redesign. The Settings diagnostic checks the Android device feature, provisioning permission, default SMS subscription's carrier flag, and protected Shannon chat Binder. It does not send messages or initiate provisioning. Stable SMS/MMS is unchanged.

Disassembly confirms Shannon's native chat interface and the Android client-configuration implementation. The latter returns early when the effective IMS single-registration carrier flag is false. The live ROM appears to lack the extracted Pixel CarrierSettings profiles; whether the stock AT&T profiles enable single registration is not yet known.

Next: verify the stock carrier policy and legitimate ROM authorization, obtain exact version-matched Binder method signatures, then verify registration and build send/receive on a controlled test device. No package spoofing, carrier-policy overrides, firmware changes, or network identity changes are included. No RCS support is claimed until real exchange is verified.
