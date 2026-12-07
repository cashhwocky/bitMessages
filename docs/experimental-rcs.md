# Experimental native RCS

This branch adds an opt-in local connection probe to Settings. It is not a working RCS client yet and it does not depend on Google Messages. The existing SMS/MMS transport is untouched.

## Evidence
The Pixel 10 Shannon APK's onBind implementation returns ChatServiceImpl for IChatService, and separate GSMA file transfer, capability and service interfaces. Its manifest protects the service with BIND_IMS_SERVICE and GSMA providers with com.gsma.services.permission.RCS. The current user APK lacks those grants. The observed subscription has no ready Android RCS feature controller; carrier provisioning is unverified.

The probe checks default SMS role, service availability and actual permissions before binding. It compares the returned Binder descriptor, then unbinds. It never sends messages, changes IMS configuration, or treats local binding as network registration.

## Next milestones
1. Verify the ROM-authorized integration route with the ROM maintainer, including narrow permissions and client compatibility. Do not disable Android permission enforcement.
2. Obtain exact version-specific interface signatures, parcel layouts and transaction IDs or a supported SDK. Do not guess Binder calls.
3. Confirm carrier provisioning and live RCS registration; test using a consenting recipient.
4. Add an isolated RCS transport and database; expose actual delivery/read events, opt-in read receipts and typing indicators. Never silently retry a message via SMS after an ambiguous RCS send.
5. Verify reaction protocol support and interoperable incoming/outgoing reactions before exposing them as RCS features.
6. Verify send, receive, fallback, privacy, and no Google Messages installation on a test device.

No phone configuration or partition changes are included in this branch.
