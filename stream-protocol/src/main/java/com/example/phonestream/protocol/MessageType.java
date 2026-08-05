package com.example.phonestream.protocol;

/** Message identifiers; gesture payloads are reserved and are not implemented yet. */
public final class MessageType {
    public static final byte SESSION_CHALLENGE = 1;
    public static final byte SESSION_HELLO = 2;
    public static final byte SESSION_ACCEPTED = 3;
    public static final byte CAPABILITIES = 4;
    public static final byte VIDEO_CONFIG = 5;
    public static final byte VIDEO_KEY_FRAME = 6;
    public static final byte VIDEO_DELTA_FRAME = 7;
    public static final byte REQUEST_KEY_FRAME = 8;
    public static final byte PING = 9;
    public static final byte PONG = 10;
    public static final byte STOP = 11;
    public static final byte RESERVED_GESTURE = 32;

    private MessageType() {
    }
}
