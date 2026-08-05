package com.example.phonestream.protocol;

/** Fixed metadata that precedes every framed message on the authenticated session. */
public final class FrameHeader {
    // magic(4), version(1), type(1), flags(2), payload length(4), PTS(8), sequence(8)
    public static final int ENCODED_SIZE_BYTES = 28;

    private final byte messageType;
    private final int flags;
    private final int payloadLength;
    private final long presentationTimeUs;
    private final long sequenceNumber;

    public FrameHeader(
            byte messageType,
            int flags,
            int payloadLength,
            long presentationTimeUs,
            long sequenceNumber) {
        if (flags < 0 || flags > 0xffff) {
            throw new IllegalArgumentException("flags must fit in an unsigned short");
        }
        if (payloadLength < 0) {
            throw new IllegalArgumentException("payloadLength must be non-negative");
        }
        this.messageType = messageType;
        this.flags = flags;
        this.payloadLength = payloadLength;
        this.presentationTimeUs = presentationTimeUs;
        this.sequenceNumber = sequenceNumber;
    }

    public int getFlags() {
        return flags;
    }

    public byte getMessageType() {
        return messageType;
    }

    public int getPayloadLength() {
        return payloadLength;
    }

    public long getPresentationTimeUs() {
        return presentationTimeUs;
    }

    public long getSequenceNumber() {
        return sequenceNumber;
    }
}
