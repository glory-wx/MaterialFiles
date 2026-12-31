# Material Files SMB3 interoperability test fork

Based on upstream v1.7.5. The SMB client now uses SMBJ's existing
`SmbConfig.builder().withEncryptData(true)` option, instead of a default
unencrypted client. This is a client configuration change, not a new crypto
implementation. It deliberately requires an encryption-capable server; there is
no unencrypted fallback and no server configuration change.

The APK uses application ID `me.zhanghai.android.files.smb3`, label
**Material Files SMB3**, and a separate fork signing key stored in GitHub Actions
secrets. It can coexist with the official app; settings and credentials are not
automatically imported. The build omits the upstream NONFREE Firebase blocks.

The CI test creates a disposable Samba share bound to loopback with SMB3 and
encryption required. It verifies that the upstream default client is rejected,
then verifies authentication, directory listing, upload, download and deletion
with encryption enabled. It uses throwaway CI credentials, never household
credentials or access to the home network.

CI success is not a substitute for testing on the actual Android phone and
router. Start with a non-sensitive file. This is a fork test APK, not an official
upstream release. Local review checkout was imported from the upstream source
archive; the GitHub branch retains the original upstream parent history.
