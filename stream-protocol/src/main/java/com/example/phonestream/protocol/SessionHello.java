package com.example.phonestream.protocol;

/** Authentication response sent before any capability, media, or control message. */
public final class SessionHello {
    private static final int MINIMUM_PROOF_BYTES = 16;

    private final int protocolVersion;
    private final byte[] authenticationProof;

    public SessionHello(int protocolVersion, byte[] authenticationProof) {
        if (protocolVersion <= 0) {
            throw new IllegalArgumentException("protocolVersion must be positive");
        }
        if (authenticationProof == null || authenticationProof.length < MINIMUM_PROOF_BYTES) {
            throw new IllegalArgumentException("authenticationProof is too short");
        }
        this.protocolVersion = protocolVersion;
        this.authenticationProof = authenticationProof.clone();
    }

    public int getProtocolVersion() {
        return protocolVersion;
    }

    public byte[] getAuthenticationProof() {
        return authenticationProof.clone();
    }
}
