# bitMessages RCS research

**Status: prerequisites only. No RCS messages can be sent or received by this branch.** No application code, dependencies, permissions, release workflow, or SMS/MMS routing have been changed.

## Candidate transport

AOSP's Android 17 TestRcsApp includes a basic RCS client and a chat library. Its ChatManager uses SimpleRcsClient, StaticConfigProvisioningController, RegistrationControllerImpl, MinimalCpmChatService and SimpleChatSession. These are research starting points, not a carrier-certified production client. GrapheneOS announced a working proof of concept on November 21, 2026, but stated it does not plan to publish that prototype; its initial implementation requires sandboxed Google Play and OS changes.

* [Android IMS single registration documentation](https://source.android.com/docs/core/connect/ims-single-registration)
* [Android 17 QPR2 TestRcsApp source](https://android.googlesource.com/platform/packages/services/Telephony/+/android17-qpr2-release/testapps/TestRcsApp/)
* [AOSP ChatManager sample](https://android.googlesource.com/platform/packages/services/Telephony/+/b3291bb1f4771d86ff4954d365703a232eb177bb/testapps/TestRcsApp/TestApp/src/com/google/android/sample/rcsclient/util/ChatManager.java)
* [GrapheneOS RCS tracker](https://github.com/GrapheneOS/Messaging/issues/44)

## First checkpoint

Connect a test device via USB debugging and run:

```sh
bash tools/rcs-check.sh ~/android/lineage
```

This reports only basic platform and package metadata and availability of the sample source. It does not activate RCS, query contacts, access message bodies, change the default SMS role, access SIM identifiers, or modify the device.

Single-registration transport requires privileged OS integration, default SMS role, functioning vendor IMS SIP delegation and carrier-compatible provisioning. An advertised feature or permission alone is not sufficient. Do not patch carrier config, spoof device identity, disable security checks, change modem firmware or replace the primary phone's working IMS service to force a result.

## Integration gates

1. Confirm platform feature support and obtain the matching AOSP sample and build definitions. Inspect dependencies and licenses before importing any code.
2. In a separate controlled test environment, establish legitimately provisioned registration and verify SIP delegation; do not switch the primary device's SMS app for initial experiments.
3. Prove two-way text exchange with a consenting test recipient using an independent RCS client, not SMS/MMS. Validate disconnect, retry and message identity.
4. Only then implement a transport abstraction in bitMessages. Keep RCS and SMS/MMS protocol state distinct; do not silently downgrade or double-send an uncertain RCS send. Preserve SIM selection and incoming message handling.
5. Implement receipt state and capabilities, then media, groups, and interoperable MLS encryption. Never display an encryption indicator without verified cryptographic state.

AT&T/Google provisioning compatibility remains unverified. This branch is not a release candidate.
