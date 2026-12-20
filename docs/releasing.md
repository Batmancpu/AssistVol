# Signing and publishing

Keep the AssistVol PKCS12 and its password file private and separate. Never stage either file. The only public signing material is the certificate and the signature delta.

1. Increase both version fields in app/build.gradle.kts and push main. Wait for the candidate workflow to pass. Download the candidate artifact for that exact commit and unpack it outside the repository. Check the unsigned APK SHA-256 against the Actions log.
2. With Android build tools on PATH, run `bash ci/sign.sh RUN_ID /path/to/unsigned.apk /private/assistvol.p12 /private/password-file`. Check the signer against the pinned fingerprint in the publish workflow.
3. Commit only the updated release directory. It contains the candidate ID, checksum and a binary Git diff with the public APK signature. The publish workflow checks the source revision, reconstructs the signed APK, verifies its hash, signer and manifest, then exercises the real tile in Android before publication.
4. Verify the normal release and signed APK using the published checksum. If the candidate expires before publication, rebuild it and sign the new bytes. Never silently generate a replacement key.
